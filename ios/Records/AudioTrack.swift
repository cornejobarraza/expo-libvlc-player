import ExpoModulesCore

struct AudioTrack: Record {
  @Field var id: Int = 0
  @Field var name: String = ""
  @Field var channels: Int = 0
}
