import Foundation
import VLCKit

class MediaPlayerManager {
  static let shared = MediaPlayerManager()

  let localNetworkManager = LocalNetworkManager()
  let audioSessionManager = AudioSessionManager()
  let keepAwakeManager = KeepAwakeManager()
  let mediaPlaybackManager = MediaPlaybackManager()
  let pictureInPictureManager = PictureInPictureManager()

  let expoViews = NSHashTable<LibVlcPlayerView>.weakObjects()

  func registerExpoView(_ view: LibVlcPlayerView) {
    expoViews.add(view)
  }

  func unregisterExpoView(_ view: LibVlcPlayerView) {
    expoViews.remove(view)
  }

  func onModuleCreate() {
    VLCLibrary.sharedEventsConfiguration = VLCEventsLegacyConfiguration()
  }

  func onModuleDestroy() {
    for view in expoViews.allObjects {
      view.destroyPlayer()
    }
  }

  func onModuleForeground() {
    for view in expoViews.allObjects {
      view.onForeground()
    }
  }

  func onModuleBackground() {
    for view in expoViews.allObjects {
      view.onBackground()

      if !view.isPlaybackView, !view.isPipView {
        view.mediaPlayer?.pause()
      }
    }
  }
}
