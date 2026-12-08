import ExpoModulesCore

struct AudioTrack: Record {
  @Field var id: Int = 0
  @Field var name: String = ""
  @Field var language: String = MediaPlayerConstants.undeterminedLanguage
  @Field var channels: Int = 0
  @Field var selected: Bool = false
}
