#!/usr/bin/env node

const fs = require("fs");
const os = require("os");
const path = require("path");

const { spawnSyncWithAutoShell } = require("./utils");

const repo_root = path.resolve(__dirname, "..");
const bumps = ["patch", "minor", "major"];

function parseArgs(argv) {
  const options = { bump: "patch", tag: null, ref: "HEAD", dryRun: false };

  const value = (i) => {
    const next = argv[i + 1];
    if (next === undefined || next.startsWith("--"))
      throw new Error(`Missing value for ${argv[i]}`);
    return next;
  };

  for (let i = 0; i < argv.length; i++) {
    if (argv[i] === "--tag") options.tag = value(i++);
    else if (argv[i] === "--ref") options.ref = value(i++);
    else if (argv[i] === "--dry-run") options.dryRun = true;
    else if (bumps.includes(argv[i])) options.bump = argv[i];
    else throw new Error(`Unknown argument: ${argv[i]}`);
  }

  return options;
}

function trackedFiles(paths) {
  if (paths.length === 0) return new Set();

  const result = git(["ls-files", "-z", "--", ...paths]);

  return new Set(result.split("\0").filter(Boolean));
}

function capture(cmd, args, options = {}) {
  const result = spawnSyncWithAutoShell(cmd, args, {
    encoding: "utf8",
    stdio: ["ignore", "pipe", "pipe"],
    ...options,
  });

  if (result.error) throw result.error;

  if (result.status !== 0) {
    const output = (result.stderr || result.stdout || "").trim();

    throw new Error(`${cmd} ${args.join(" ")} failed with exit code ${result.status}\n${output}`);
  }

  return result.stdout;
}

function git(args, options = {}) {
  return capture("git", args, { cwd: repo_root, ...options });
}

function hasChanges(diffArgs, paths) {
  return git(["diff", ...diffArgs, "--name-only", "--", ...paths]).trim().length > 0;
}

function pack(cwd, spec) {
  const args = ["pack", ...(spec ? [spec] : []), "--dry-run", "--json"];
  const stdout = capture("npm", args, { cwd, env: { ...process.env, HUSKY: "0" } });

  const jsonStart = stdout.indexOf("[");
  const data = JSON.parse(stdout.slice(jsonStart));

  return data[0].files.map((file) => file.path);
}

function packPublished(tag) {
  const pkg = require(path.join(repo_root, "package.json"));
  return pack(repo_root, `${pkg.name}@${tag.replace(/^v/, "")}`);
}

function packAtRef(ref) {
  const tmpDir = fs.mkdtempSync(path.join(os.tmpdir(), "publish-diff-"));
  git(["worktree", "add", "--detach", "--quiet", tmpDir, ref]);

  try {
    try {
      fs.symlinkSync(
        path.join(repo_root, "node_modules"),
        path.join(tmpDir, "node_modules"),
        process.platform === "win32" ? "junction" : "dir"
      );
    } catch (error) {
      console.warn(`Warning: could not link node_modules into ${tmpDir}: ${error.message}`);
    }

    return pack(tmpDir);
  } finally {
    git(["worktree", "remove", "--force", tmpDir]);
  }
}

function bump(type) {
  capture("npm", ["version", type], { stdio: "inherit" });
}

function diff(options, diffArgs) {
  if (!hasChanges(diffArgs, ["CHANGELOG.md"])) {
    throw new Error("Update CHANGELOG.md before releasing");
  }

  const tag = diffArgs[0];
  const inWorkingTree = options.ref === "HEAD";

  console.log(`Latest tag: ${tag}`);
  console.log(`Release type: ${options.bump}`);
  console.log(`Comparing against: ${options.ref}${inWorkingTree ? " (working tree)" : ""}`);

  const tagFiles = new Set(packPublished(tag));
  const refFiles = new Set(inWorkingTree ? pack(repo_root) : packAtRef(options.ref));

  const added = [...refFiles].filter((file) => !tagFiles.has(file)).sort();
  const removed = [...tagFiles].filter((file) => !refFiles.has(file)).sort();
  const common = [...tagFiles].filter((file) => refFiles.has(file)).sort();

  console.log(added.length ? "\nAdded:" : "\nNo files added");
  for (const file of added) console.log(` + ${file}`);

  console.log(removed.length ? "\nRemoved:" : "\nNo files removed");
  for (const file of removed) console.log(` - ${file}`);

  const diffPaths = [...common, ...added].sort();
  const addedTracked = inWorkingTree ? trackedFiles(added) : new Set(added);
  const untracked = new Set(added.filter((file) => !addedTracked.has(file)));

  const trackedDiffPaths = diffPaths.filter((file) => !untracked.has(file));

  const diffOutput =
    trackedDiffPaths.length > 0
      ? git(["diff", ...diffArgs, "--stat", "--", ...trackedDiffPaths])
      : "";

  if (diffOutput) {
    console.log("\nContent diff:");
    process.stdout.write(diffOutput);
  } else {
    console.log("\nNo content changes");
  }

  if (added.length > 0 || removed.length > 0) {
    console.warn("\n⚠️  Tarball contents changed");
  }
}

function main() {
  const options = parseArgs(process.argv.slice(2));

  git(["fetch", "origin", "--tags", "--force"]);
  const latestTag = git(["describe", "--tags", "--abbrev=0"]).trim();

  const tag = options.tag || latestTag;
  const diffArgs = options.ref === "HEAD" ? [tag] : [tag, options.ref];

  diff(options, diffArgs);

  if (!options.dryRun) {
    console.log("");
    bump(options.bump);
  }
}

try {
  main();
} catch (error) {
  console.error(`\n${error.message}`);
  process.exit(1);
}
