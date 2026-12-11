import fs from "node:fs";
import path from "node:path";

const PACKAGE_DIR = path.resolve(__dirname, "..", "..", "..", "ios");
const VLCKIT_PODSPEC = path.join(PACKAGE_DIR, "Vendor", "VLCKit.podspec");
const PACKAGE_PODSPEC = path.join(PACKAGE_DIR, "ExpoLibVlcPlayer.podspec");

export function getPodLine(dir: string): string {
  const podspec = path.relative(dir, VLCKIT_PODSPEC).split(path.sep).join("/");
  const tag = fs
    .readFileSync(PACKAGE_PODSPEC, "utf8")
    .match(/s\.dependency\s+"VLCKit",\s+"(.+?)"/)![1];

  return `  pod 'VLCKit', :podspec => '${podspec}', :tag => '${tag}'`;
}
