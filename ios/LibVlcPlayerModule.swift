import ExpoModulesCore

public class LibVlcPlayerModule: Module {
  public func definition() -> ModuleDefinition {
    Name("ExpoLibVlcPlayer")

    Function("isPictureInPictureSupported") {
      MediaPlayerManager.shared.pictureInPictureManager.isPictureInPictureSupported()
    }

    AsyncFunction("triggerNetworkAlert") {
      MediaPlayerManager.shared.localNetworkManager.triggerNetworkAlert()
    }

    OnCreate {
      MediaPlayerManager.shared.onModuleCreate()
    }

    OnDestroy {
      MediaPlayerManager.shared.onModuleDestroy()
    }

    OnAppEntersForeground {
      MediaPlayerManager.shared.onModuleForeground()
    }

    OnAppEntersBackground {
      MediaPlayerManager.shared.onModuleBackground()
    }

    View(LibVlcPlayerView.self) {
      Events(MediaPlayerConstants.playerEvents)

      Prop("source") { (view: LibVlcPlayerView, source: String?) in
        view.source = source
      }

      Prop("metadata") { (view: LibVlcPlayerView, metadata: Metadata?) in
        view.metadata = metadata
      }

      Prop("options", .init()) { (view: LibVlcPlayerView, options: [String]) in
        view.options = options
      }

      Prop("slaves", .init()) { (view: LibVlcPlayerView, slaves: [Slave]) in
        view.slaves = slaves
      }

      Prop("tracks") { (view: LibVlcPlayerView, tracks: Tracks?) in
        view.tracks = tracks
      }

      Prop("delays") { (view: LibVlcPlayerView, delays: Delays?) in
        view.delays = delays
      }

      Prop("scale", MediaPlayerConstants.defaultPlayerScale) { (
        view: LibVlcPlayerView,
        scale: Double
      ) in
        view.scale = scale
      }

      Prop("contentFit", .contain) { (view: LibVlcPlayerView, contentFit: VideoContentFit) in
        view.contentFit = contentFit
      }

      Prop("rate", MediaPlayerConstants.defaultPlayerRate) { (
        view: LibVlcPlayerView,
        rate: Double
      ) in
        view.rate = rate
      }

      Prop("startTime", MediaPlayerConstants.defaultPlayerTime) { (
        view: LibVlcPlayerView,
        startTime: Int
      ) in
        view.startTime = startTime
      }

      Prop("volume", MediaPlayerConstants.maxPlayerVolume) { (
        view: LibVlcPlayerView,
        volume: Int
      ) in
        view.volume = volume
      }

      Prop("mute", false) { (view: LibVlcPlayerView, mute: Bool) in
        view.mute = mute
      }

      Prop("repeat", false) { (view: LibVlcPlayerView, repeat: Bool) in
        view.repeat = `repeat`
      }

      Prop("autoplay", true) { (view: LibVlcPlayerView, autoplay: Bool) in
        view.autoplay = autoplay
      }

      Prop("audioMixingMode", .auto) { (
        view: LibVlcPlayerView,
        audioMixingMode: AudioMixingMode
      ) in
        view.audioMixingMode = audioMixingMode
      }

      Prop("keepScreenAwake", true) { (view: LibVlcPlayerView, keepScreenAwake: Bool) in
        view.keepScreenAwake = keepScreenAwake
      }

      Prop("playInBackground", false) { (view: LibVlcPlayerView, playInBackground: Bool) in
        view.playInBackground = playInBackground
      }

      Prop("pictureInPicture", false) { (view: LibVlcPlayerView, pictureInPicture: Bool) in
        view.pictureInPicture = pictureInPicture
      }

      OnViewDidUpdateProps { (view: LibVlcPlayerView) in
        view.initPlayer()
      }

      AsyncFunction("update") { (view: LibVlcPlayerView, props: PlayerProps) in
        view.update(props)
      }

      AsyncFunction("play") { (view: LibVlcPlayerView) in
        view.play()
      }

      AsyncFunction("pause") { (view: LibVlcPlayerView) in
        view.pause()
      }

      AsyncFunction("stop") { (view: LibVlcPlayerView) in
        view.stop()
      }

      AsyncFunction("setTime") { (view: LibVlcPlayerView, time: Double) in
        view.setTime(time)
      }

      AsyncFunction("setPosition") { (view: LibVlcPlayerView, position: Double) in
        view.setPosition(position)
      }

      AsyncFunction("takeSnapshot") { (view: LibVlcPlayerView, path: String) in
        view.takeSnapshot(path)
      }

      AsyncFunction("startRecording") { (view: LibVlcPlayerView, path: String) in
        view.startRecording(path)
      }

      AsyncFunction("stopRecording") { (view: LibVlcPlayerView) in
        view.stopRecording()
      }

      AsyncFunction("postAction") { (view: LibVlcPlayerView, action: Int) in
        view.postAction(action)
      }

      AsyncFunction("postLogin") { (
        view: LibVlcPlayerView,
        username: String,
        password: String?,
        store: Bool?
      ) in
        view.postLogin(username, password, store)
      }

      AsyncFunction("dismiss") { (view: LibVlcPlayerView) in
        view.dismiss()
      }

      AsyncFunction("startPictureInPicture") { (view: LibVlcPlayerView) in
        try view.startPictureInPicture()
      }

      AsyncFunction("stopPictureInPicture") { (view: LibVlcPlayerView) in
        view.stopPictureInPicture()
      }
    }
  }
}
