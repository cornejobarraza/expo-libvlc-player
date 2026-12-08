import AVKit
import ExpoModulesCore
import VLCKit

class MediaPlayerDrawable: UIView {
  private weak var view: LibVlcPlayerView?

  private var mediaPlayer: VLCMediaPlayer? {
    view?.mediaPlayer
  }

  private var pictureInPicture: Bool {
    view?.pictureInPicture ?? false
  }

  private weak var pipController: VLCPictureInPictureWindowControlling?

  private var avPipController: AVPictureInPictureController? {
    guard let controller = pipController as? NSObject,
          controller.responds(to: NSSelectorFromString("avPipController"))
    else { return nil }

    return controller.value(forKey: "avPipController") as? AVPictureInPictureController
  }

  init(_ view: LibVlcPlayerView) {
    self.view = view
    super.init(frame: .zero)
    backgroundColor = .black
    autoresizingMask = [.flexibleWidth, .flexibleHeight]
    isUserInteractionEnabled = false
  }

  @available(*, unavailable)
  required init?(coder _: NSCoder) {
    fatalError("init(coder:) has not been implemented")
  }

  override func layoutSubviews() {
    super.layoutSubviews()

    for subview in subviews {
      subview.frame = bounds
    }
  }

  func startPictureInPicture() throws {
    try maybeThrowPipException()
    pipController?.startPictureInPicture()
  }

  func stopPictureInPicture() {
    pipController?.stopPictureInPicture()
  }

  func updatePipState() {
    DispatchQueue.main.async { [weak self] in
      guard let self else { return }

      pipController?.invalidatePlaybackState()

      #if os(iOS)
        avPipController?.canStartPictureInPictureAutomaticallyFromInline =
          canStartPictureInPictureAutomaticallyFromInline()
      #endif
    }
  }

  private func maybeThrowPipException() throws {
    if !AVPictureInPictureController.isPictureInPictureSupported() {
      throw PictureInPictureUnsupportedException()
    } else if !pictureInPicture {
      throw PictureInPictureUnallowedException()
    }
  }
}

extension MediaPlayerDrawable: VLCPictureInPictureDrawable {
  func mediaController() -> (any VLCPictureInPictureMediaControlling)? {
    self
  }

  func pictureInPictureReady() -> ((any VLCPictureInPictureWindowControlling)?) -> Void {
    { [weak self] controller in
      guard let self else { return }

      pipController = controller

      pipController?.stateChangeEventHandler = { [weak self] isStarted in
        guard let view = self?.view else { return }

        if isStarted {
          view.onStartPictureInPicture()
        } else {
          view.onStopPictureInPicture()
        }
      }
    }
  }

  @objc func canStartPictureInPictureAutomaticallyFromInline() -> Bool {
    pictureInPicture && isMediaPlaying()
  }
}

extension MediaPlayerDrawable: VLCPictureInPictureMediaControlling {
  func play() {
    view?.play()
  }

  func pause() {
    view?.pause()
  }

  func seek(by offset: Int64, completion: (() -> Void)!) {
    view?.seekBy(offset, picture: true)
    completion?()
  }

  func mediaLength() -> Int64 {
    view?.getLength() ?? 0
  }

  func mediaTime() -> Int64 {
    mediaPlayer?.time.value?.int64Value ?? 0
  }

  func isMediaSeekable() -> Bool {
    mediaPlayer?.isSeekable == true
  }

  func isMediaPlaying() -> Bool {
    mediaPlayer?.isPlaying == true
  }
}

private final class PictureInPictureUnsupportedException: Exception, @unchecked Sendable {
  override var reason: String {
    "Picture-in-Picture (PiP) mode is not supported on this device"
  }
}

private final class PictureInPictureUnallowedException: Exception, @unchecked Sendable {
  override var reason: String {
    "Picture-in-Picture (PiP) mode must be allowed for this player"
  }
}
