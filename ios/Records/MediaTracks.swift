import ExpoModulesCore

struct MediaTracks: Record {
  @Field var audio: [AudioTrack] = .init()
  @Field var video: [MediaTrack] = .init()
  @Field var subtitle: [MediaTrack] = .init()
}
