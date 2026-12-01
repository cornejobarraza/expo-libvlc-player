import ExpoModulesCore

struct MediaTrack: Record {
  @Field var id: Int = 0
  @Field var name: String = ""
  @Field var channels: Int? = nil
}
