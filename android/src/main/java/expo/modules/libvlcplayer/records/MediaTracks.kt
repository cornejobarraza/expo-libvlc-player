package expo.modules.libvlcplayer.records

import expo.modules.kotlin.records.Field
import expo.modules.kotlin.records.Record
import java.io.Serializable

class MediaTracks(
  @Field val audio: List<AudioTrack> = emptyList(),
  @Field val video: List<VideoTrack> = emptyList(),
  @Field val subtitle: List<SubtitleTrack> = emptyList(),
) : Record,
  Serializable
