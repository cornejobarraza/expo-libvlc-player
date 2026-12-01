import ExpoModulesCore

struct SubtitleTrack: Record {
  @Field var id: Int = 0
  @Field var name: String = ""
  @Field var language: String = MediaPlayerConstants.undeterminedLanguage
  @Field var selected: Bool = false
}
