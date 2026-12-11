spec = Pod::Specification.from_file(File.expand_path("../../../ExpoLibVlcPlayer.podspec", __dir__))
version = spec.dependencies.find { |dependency| dependency.name == "VLCKit" }.requirement.requirements.first.last.to_s

Pod::Spec.new do |s|
  s.name     = "VLCKit"
  s.version  = version
  s.summary  = "VLCKit is an Objective-C wrapper for libvlc's external interface on macOS."
  s.homepage = "https://code.videolan.org/videolan/VLCKit"
  s.license  = { type: "LGPL v2.1", file: "COPYING.txt" }
  s.authors  = { "VideoLAN" => "videolan@videolan.org" }
  s.source   = {
    http: "https://download.videolan.org/cocoapods/unstable/VLCKit-4.0-20261209-2142.zip",
    sha256: "d24dd8461168aa5a6e5f5248b0d21bd6dcf91345115c966da2edb19c8c480aa5"
  }

  s.ios.deployment_target = "15.0"
  s.tvos.deployment_target = "15.0"

  s.vendored_frameworks = "VLCKit.xcframework"
end
