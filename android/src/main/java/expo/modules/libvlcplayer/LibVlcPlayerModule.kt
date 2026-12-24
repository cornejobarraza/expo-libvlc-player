package expo.modules.libvlcplayer

import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition
import expo.modules.libvlcplayer.constants.MediaPlayerConstants
import expo.modules.libvlcplayer.enums.AudioMixingMode
import expo.modules.libvlcplayer.enums.VideoContentFit
import expo.modules.libvlcplayer.managers.MediaPlayerManager
import expo.modules.libvlcplayer.records.Delays
import expo.modules.libvlcplayer.records.Metadata
import expo.modules.libvlcplayer.records.PlayerProps
import expo.modules.libvlcplayer.records.Slave
import expo.modules.libvlcplayer.records.Tracks

class LibVlcPlayerModule : Module() {
  override fun definition() =
    ModuleDefinition {
      Name("ExpoLibVlcPlayer")

      Function("isPictureInPictureSupported") {
        MediaPlayerManager.pictureInPictureManager.isPictureInPictureSupported()
      }

      AsyncFunction("triggerNetworkAlert") {
        // This is a no-op on Android
      }

      OnCreate {
        MediaPlayerManager.onModuleCreate(appContext)
      }

      OnDestroy {
        MediaPlayerManager.onModuleDestroy()
      }

      OnActivityEntersForeground {
        MediaPlayerManager.onModuleForeground()
      }

      OnActivityEntersBackground {
        MediaPlayerManager.onModuleBackground()
      }

      OnUserLeavesActivity {
        MediaPlayerManager.onModuleUserLeave()
      }

      View(LibVlcPlayerView::class) {
        Events(MediaPlayerConstants.PLAYER_EVENTS)

        Prop("source") { view: LibVlcPlayerView, source: String? ->
          view.source = source
        }

        Prop("metadata") { view: LibVlcPlayerView, metadata: Metadata? ->
          view.metadata = metadata
        }

        Prop(
          "options",
          mutableListOf(),
        ) { view: LibVlcPlayerView, options: MutableList<String> ->
          view.options = options
        }

        Prop(
          "slaves",
          mutableListOf(),
        ) { view: LibVlcPlayerView, slaves: MutableList<Slave> ->
          view.slaves = slaves
        }

        Prop("tracks") { view: LibVlcPlayerView, tracks: Tracks? ->
          view.tracks = tracks
        }

        Prop("delays") { view: LibVlcPlayerView, delays: Delays? ->
          view.delays = delays
        }

        Prop(
          "scale",
          MediaPlayerConstants.DEFAULT_PLAYER_SCALE,
        ) { view: LibVlcPlayerView, scale: Double ->
          view.scale = scale
        }

        Prop(
          "contentFit",
          VideoContentFit.CONTAIN,
        ) { view: LibVlcPlayerView, contentFit: VideoContentFit ->
          view.contentFit = contentFit
        }

        Prop(
          "rate",
          MediaPlayerConstants.DEFAULT_PLAYER_RATE,
        ) { view: LibVlcPlayerView, rate: Double ->
          view.rate = rate
        }

        Prop(
          "startTime",
          MediaPlayerConstants.DEFAULT_PLAYER_TIME,
        ) { view: LibVlcPlayerView, startTime: Long ->
          view.startTime = startTime
        }

        Prop(
          "volume",
          MediaPlayerConstants.MAX_PLAYER_VOLUME,
        ) { view: LibVlcPlayerView, volume: Int ->
          view.volume = volume
        }

        Prop("mute", false) { view: LibVlcPlayerView, mute: Boolean ->
          view.mute = mute
        }

        Prop("repeat", false) { view: LibVlcPlayerView, repeat: Boolean ->
          view.repeat = repeat
        }

        Prop("autoplay", true) { view: LibVlcPlayerView, autoplay: Boolean ->
          view.autoplay = autoplay
        }

        Prop(
          "audioMixingMode",
          AudioMixingMode.AUTO,
        ) { view: LibVlcPlayerView, audioMixingMode: AudioMixingMode ->
          view.audioMixingMode = audioMixingMode
        }

        Prop("keepScreenAwake", true) { view: LibVlcPlayerView, keepScreenAwake: Boolean ->
          view.keepScreenAwake = keepScreenAwake
        }

        Prop(
          "playInBackground",
          false,
        ) { view: LibVlcPlayerView, playInBackground: Boolean ->
          view.playInBackground = playInBackground
        }

        Prop(
          "pictureInPicture",
          false,
        ) { view: LibVlcPlayerView, pictureInPicture: Boolean ->
          view.pictureInPicture = pictureInPicture
        }

        OnViewDidUpdateProps { view: LibVlcPlayerView ->
          view.initPlayer()
        }

        OnViewDestroys { view: LibVlcPlayerView ->
          view.deinit()
        }

        AsyncFunction("update") { view: LibVlcPlayerView, props: PlayerProps ->
          view.update(props)
        }

        AsyncFunction("play") { view: LibVlcPlayerView ->
          view.play()
        }

        AsyncFunction("pause") { view: LibVlcPlayerView ->
          view.pause()
        }

        AsyncFunction("stop") { view: LibVlcPlayerView ->
          view.stop()
        }

        AsyncFunction("setTime") { view: LibVlcPlayerView, time: Double ->
          view.setTime(time)
        }

        AsyncFunction("setPosition") { view: LibVlcPlayerView, position: Double ->
          view.setPosition(position)
        }

        AsyncFunction("takeSnapshot") { view: LibVlcPlayerView, path: String ->
          view.takeSnapshot(path)
        }

        AsyncFunction("startRecording") { view: LibVlcPlayerView, path: String ->
          view.startRecording(path)
        }

        AsyncFunction("stopRecording") { view: LibVlcPlayerView ->
          view.stopRecording()
        }

        AsyncFunction("postAction") { view: LibVlcPlayerView, action: Int ->
          view.postAction(action)
        }

        AsyncFunction(
          "postLogin",
        ) { view: LibVlcPlayerView, username: String, password: String?, store: Boolean? ->
          view.postLogin(username, password, store)
        }

        AsyncFunction("dismiss") { view: LibVlcPlayerView ->
          view.dismiss()
        }

        AsyncFunction("startPictureInPicture") { view: LibVlcPlayerView ->
          view.startPictureInPicture()
        }

        AsyncFunction("stopPictureInPicture") {
          // This is a no-op on Android
        }
      }
    }
}
