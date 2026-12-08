package expo.modules.libvlcplayer.records

import expo.modules.kotlin.records.Field
import expo.modules.kotlin.records.Record
import expo.modules.libvlcplayer.constants.MediaPlayerConstants
import java.io.Serializable

class AudioTrack(
  @Field val id: Int = 0,
  @Field val name: String = "",
  @Field val language: String = MediaPlayerConstants.UNDETERMINED_LANGUAGE,
  @Field val channels: Int = 0,
  @Field val selected: Boolean = false,
) : Record,
  Serializable
