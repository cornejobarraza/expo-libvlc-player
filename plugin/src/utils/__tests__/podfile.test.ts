import fs from "node:fs";
import path from "node:path";

import { getPodLine } from "../podfile";

const PACKAGE_ROOT = path.resolve(__dirname, "..", "..", "..", "..");
const PACKAGE_PODSPEC = path.join(PACKAGE_ROOT, "ios", "ExpoLibVlcPlayer.podspec");
const VLCKIT_PODSPEC = path.join(PACKAGE_ROOT, "ios", "Vendor", "VLCKit.podspec");
const VLCKIT_VERSION = fs
  .readFileSync(PACKAGE_PODSPEC, "utf8")
  .match(/s\.dependency "VLCKit", "(.+)"/)?.[1];

describe(getPodLine, () => {
  it("ships the VLCKit podspec", () => {
    expect(fs.existsSync(VLCKIT_PODSPEC)).toBe(true);
  });

  it("returns the VLCKit pod line tagged with the version for the given ios directory", () => {
    expect(VLCKIT_VERSION).toBeDefined();
    expect(getPodLine(path.join(PACKAGE_ROOT, "example", "ios"))).toBe(
      `  pod 'VLCKit', :podspec => '../../ios/Vendor/VLCKit.podspec', :tag => '${VLCKIT_VERSION}'`
    );
  });

  it("points at the shipped podspec with a relative path", () => {
    const iosDir = path.resolve(PACKAGE_ROOT, "..", "..", "ios");
    const relativePath = getPodLine(iosDir).match(/:podspec => '(.+?)'/)?.[1];

    expect(relativePath).toBeDefined();
    expect(path.isAbsolute(relativePath!)).toBe(false);
    expect(path.resolve(iosDir, relativePath!)).toBe(VLCKIT_PODSPEC);
  });
});
