import fs from "node:fs";
import path from "node:path";

import { getPodLine } from "../podfile";

const PACKAGE_ROOT = path.resolve(__dirname, "..", "..", "..", "..");
const VLCKIT_VENDOR_DIR = path.join(PACKAGE_ROOT, "ios", "Vendor", "VLCKit");
const VLCKIT_VERSION = fs
  .readFileSync(path.join(PACKAGE_ROOT, "ios", "ExpoLibVlcPlayer.podspec"), "utf8")
  .match(/s\.dependency "VLCKit", "(.+)"/)?.[1];

describe(getPodLine, () => {
  afterEach(() => {
    jest.restoreAllMocks();
  });

  it("ships one VLCKit podspec folder, named after the version ExpoLibVlcPlayer.podspec depends on", () => {
    const folders = fs
      .readdirSync(VLCKIT_VENDOR_DIR, { withFileTypes: true })
      .filter((entry) => entry.isDirectory())
      .map((entry) => entry.name);

    expect(VLCKIT_VERSION).toBeDefined();
    expect(folders).toEqual([VLCKIT_VERSION]);
    expect(fs.existsSync(path.join(VLCKIT_VENDOR_DIR, folders[0]!, "VLCKit.podspec"))).toBe(true);
  });

  it("returns the VLCKit pod line for the given ios directory", () => {
    expect(getPodLine(path.join(PACKAGE_ROOT, "example", "ios"))).toBe(
      `  pod 'VLCKit', :podspec => '../../ios/Vendor/VLCKit/${VLCKIT_VERSION}/VLCKit.podspec'`
    );
  });

  it("points at the shipped podspec with a relative path", () => {
    const iosDir = path.resolve(PACKAGE_ROOT, "..", "..", "ios");
    const relativePath = getPodLine(iosDir).match(/:podspec => '(.+)'/)?.[1];

    expect(relativePath).toBeDefined();
    expect(path.isAbsolute(relativePath!)).toBe(false);
    expect(path.resolve(iosDir, relativePath!)).toBe(
      path.join(VLCKIT_VENDOR_DIR, VLCKIT_VERSION!, "VLCKit.podspec")
    );
  });

  it("uses the version folder and skips files next to it", () => {
    jest.spyOn(fs, "readdirSync").mockReturnValueOnce([
      { name: ".DS_Store", isDirectory: () => false },
      { name: "0.0.0", isDirectory: () => true },
    ] as any);

    expect(getPodLine(path.join(PACKAGE_ROOT, "example", "ios"))).toContain(
      "/Vendor/VLCKit/0.0.0/VLCKit.podspec'"
    );
  });
});
