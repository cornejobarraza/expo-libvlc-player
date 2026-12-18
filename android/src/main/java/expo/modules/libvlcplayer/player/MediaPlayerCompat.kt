package expo.modules.libvlcplayer.player

import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.MediaPlayer

internal class MediaPlayerCompat(
  libVlc: LibVLC,
) : MediaPlayer(libVlc) {
  override fun onEventNative(
    eventType: Int,
    arg1: Long,
    arg2: Long,
    argf1: Float,
    args1: String?,
  ): MediaPlayer.Event? =
    super.onEventNative(
      if (eventType == 293) MediaPlayer.Event.RecordChanged else eventType,
      arg1,
      arg2,
      argf1,
      args1,
    )
}
