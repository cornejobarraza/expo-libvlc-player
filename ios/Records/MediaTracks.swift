import ExpoModulesCore

struct MediaTracks: Record {
  @Field var audio: [AudioTrack] = .init()
  @Field var video: [VideoTrack] = .init()
  @Field var subtitle: [SubtitleTrack] = .init()
}
