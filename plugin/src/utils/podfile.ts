import fs from "node:fs";
import path from "node:path";

const VLCKIT_VENDOR_DIR = path.resolve(__dirname, "..", "..", "..", "ios", "Vendor", "VLCKit");

export function getPodLine(dir: string): string {
  const version = fs
    .readdirSync(VLCKIT_VENDOR_DIR, { withFileTypes: true })
    .find((entry) => entry.isDirectory())!.name;
  const join = path.join(VLCKIT_VENDOR_DIR, version, "VLCKit.podspec");
  const relative = path.relative(dir, join).split(path.sep).join("/");
  return `  pod 'VLCKit', :podspec => '${relative}'`;
}
