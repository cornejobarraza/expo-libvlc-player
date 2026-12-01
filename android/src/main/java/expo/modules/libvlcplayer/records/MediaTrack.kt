package expo.modules.libvlcplayer.records

import expo.modules.kotlin.records.Field
import expo.modules.kotlin.records.Record
import java.io.Serializable

class MediaTrack(
  @Field val id: Int = 0,
  @Field val name: String = "",
  @Field val channels: Int? = null,
) : Record,
  Serializable
