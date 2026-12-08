import ExpoModulesCore

struct VideoTrack: Record {
  @Field var id: Int = 0
  @Field var name: String = ""
  @Field var language: String = MediaPlayerConstants.undeterminedLanguage
  @Field var width: Int = 0
  @Field var height: Int = 0
  @Field var frameRate: Double = 0.0
  @Field var bitrate: Int = 0
  @Field var selected: Bool = false
}
