import ExpoModulesCore
import UIKit
import VLCKit

class MediaPlayer: NSObject {
  private unowned let view: LibVlcPlayerView
  private let viewID: ObjectIdentifier

  private let video: MediaPlayerDrawable = .init()
  private var picture: PictureInPictureDrawable!

  private var library: VLCLibrary?
  var mediaPlayer: VLCMediaPlayer?
  private var vlcDialogProvider: VLCDialogProvider?
  private var vlcDialog: VLCDialog?

  private var pLength: Int64?
  var userStop: Bool = false
  private var firstPlay: Bool = false
  var shouldInit: Bool = false
  private var shouldInitTime: Bool = false

  var hasVideoSize: Bool {
    let video = getVideo()
    return video.width > 0 && video.height > 0
  }

  var hasVideoTrack: Bool {
    mediaPlayer?.videoTracks.contains { track in track.isSelected } == true
  }

  private var hasMediaLength: Bool {
    let length = getLength()
    return length > 0
  }

  private var hasMediaVolume: Bool {
    let volume = mediaPlayer?.audio?.volume ?? 0
    return volume > 0
  }

  init(_ view: LibVlcPlayerView) {
    self.view = view
    viewID = ObjectIdentifier(view)
    picture = PictureInPictureDrawable(view)
    super.init()
  }

  func initPlayer() {
    if !shouldInit { return }

    if view.source != nil {
      destroyPlayer()
      createPlayer()
      MediaPlayerManager.shared.mediaPlaybackManager.updatePlaybackMetadata(view)
    } else {
      view.destroyPlayer()
    }
  }

  private func createPlayer() {
    let drawable: MediaPlayerDrawable

    if view.pictureInPicture {
      drawable = picture
    } else {
      MediaPlayerManager.shared.pictureInPictureManager.removePipView(viewID)
      drawable = video
    }

    library = VLCLibrary(options: view.options)
    mediaPlayer = VLCMediaPlayer(library: library!)
    mediaPlayer!.drawable = drawable
    mediaPlayer!.delegate = self

    vlcDialogProvider = VLCDialogProvider(
      library: library!,
      customUI: MediaPlayerConstants.dialogCustomUI
    )
    vlcDialogProvider!.customRenderer = self

    guard let source = view.source, let url = URL(string: source) else {
      view.onEncounteredError(["message": "Invalid source, media could not be set"])
      return
    }

    let media = VLCMedia(url: url)
    if !view.autoplay { media!.addOption(":start-paused") }
    mediaPlayer!.media = media
    addPlayerSlaves(view.slaves)
    mediaPlayer!.play()

    firstPlay = true
    shouldInit = false
    shouldInitTime = true

    view.subviews.forEach { subview in subview.removeFromSuperview() }
    view.addSubview(drawable)
  }

  func addPlayerSlaves(_ slaves: [Slave]) {
    if let player = mediaPlayer {
      for slave in slaves {
        let type = slave.type == "subtitle" ?
          VLCMediaPlaybackSlaveType.subtitle :
          VLCMediaPlaybackSlaveType.audio
        let source = slave.source
        let selected = slave.selected ?? false

        guard let url = URL(string: source) else {
          view.onEncounteredError(["message": "Invalid source, \(slave.type) could not be added"])
          continue
        }

        player.addPlaybackSlave(url, type: type, enforce: selected)
      }
    }
  }

  func destroyPlayer() {
    library = nil
    mediaPlayer = nil
    vlcDialogProvider = nil
    vlcDialog = nil
    pLength = nil
    userStop = false
    firstPlay = false
    shouldInit = false
    shouldInitTime = false
    MediaPlayerManager.shared.audioSessionManager.setAppropriateAudioSession()
    MediaPlayerManager.shared.keepAwakeManager.deactivate(viewID)
  }

  private func setupPlayer() {
    DispatchQueue.main.async { [weak self] in
      guard let self else { return }

      if let player = mediaPlayer {
        let initialTime = shouldInitTime ?
          view.time :
          0
        player.scaleFactor = Float(view.scale)
        player.rate = Float(view.rate)
        if initialTime > 0 { player.time = VLCTime(int: Int32(initialTime)) }

        // Negative volume workaround
        retryUntil { [weak self] _ in
          guard let self else { return true }

          mediaPlayer?.audio?.volume = Int32(view.playerVolume)

          return false
        }

        MediaPlayerManager.shared.mediaPlaybackManager.updatePlaybackPosition(
          view,
          time: initialTime > 0 ? Int64(initialTime) : nil,
          rate: Float(view.rate)
        )

        shouldInitTime = false
      }
    }
  }

  func setPlayerTracks() {
    if let player = mediaPlayer {
      func selectTrack(_ index: Int, _ type: VLCMedia.TrackType) {
        if index == -1 {
          switch type {
          case .audio: player.deselectAllAudioTracks()
          case .video: player.deselectAllVideoTracks()
          case .text: player.deselectAllTextTracks()
          default: break
          }
        } else {
          player.selectTrack(at: index, type: type)
        }
      }

      let audioTrack = view.tracks?.audio
      let videoTrack = view.tracks?.video
      let textTrack = view.tracks?.subtitle

      if let audioTrack { selectTrack(audioTrack, .audio) }
      if let videoTrack { selectTrack(videoTrack, .video) }
      if let textTrack { selectTrack(textTrack, .text) }
    }
  }

  func setPlayerDelays() {
    if let player = mediaPlayer {
      let audioDelay = view.delays?.audio
      let textDelay = view.delays?.subtitle

      if let audioDelay { player.currentAudioPlaybackDelay = NSInteger(audioDelay) }
      if let textDelay { player.currentVideoSubTitleDelay = NSInteger(textDelay) }
    }
  }

  func applyBounds() {
    setBounds(drawable: video)
    setBounds(drawable: picture)
  }

  private func setBounds(drawable: MediaPlayerDrawable) {
    drawable.transform = .identity
    drawable.frame = view.bounds
  }

  func applyContentFit() {
    setContentFit(drawable: video)
    setContentFit(drawable: picture)
  }

  private func setContentFit(drawable: MediaPlayerDrawable) {
    DispatchQueue.main.async { [weak self] in
      guard let self else { return }

      var transform: CGAffineTransform = .identity

      let video = getVideo()

      if hasVideoSize {
        let viewAspect = drawable.bounds.size.width / drawable.bounds.size.height
        let videoAspect = CGFloat(video.width) / CGFloat(video.height)

        switch view.contentFit {
        case .contain:
          // No transformation required
          break
        case .cover:
          let scale = videoAspect > viewAspect ?
            videoAspect / viewAspect :
            viewAspect / videoAspect

          transform = CGAffineTransform(scaleX: scale, y: scale)
        case .fill:
          var scaleX = 1.0
          var scaleY = 1.0

          if videoAspect > viewAspect {
            scaleY = videoAspect / viewAspect
          } else {
            scaleX = viewAspect / videoAspect
          }

          transform = CGAffineTransform(scaleX: scaleX, y: scaleY)
        }
      }

      drawable.transform = transform
    }
  }

  func withPlayer(message: String = "Player not available", _ block: (VLCMediaPlayer) -> Void) {
    if let player = mediaPlayer {
      block(player)
    } else {
      view.onEncounteredError(["message": message])
    }
  }

  func withDialog<T: VLCDialog>(_: T.Type, _ block: (T) -> Void) {
    switch vlcDialog {
    case nil:
      view.onEncounteredError(["message": "Dialog not available"])
    case let dialog as T:
      vlcDialog = nil
      block(dialog)
    default:
      view.onEncounteredError(["message": "Dialog type not available"])
    }
  }

  func startPictureInPicture() throws {
    try picture.startPictureInPicture()
  }

  func stopPictureInPicture() {
    picture.stopPictureInPicture()
  }

  private func getMediaInfo() -> MediaInfo {
    let media = getMedia()
    let video = getVideo()
    let metadata = getMetadata()

    return MediaInfo(
      media: media,
      video: video,
      metadata: metadata
    )
  }

  private func getMedia() -> Media {
    let length = Int(getLength())
    let seekable = mediaPlayer?.isSeekable ?? false
    let pausable = mediaPlayer?.canPause ?? false

    return Media(
      length: length,
      seekable: seekable,
      pausable: pausable
    )
  }

  private func getVideo() -> Video {
    guard let track = mediaPlayer?.videoTracks.first(where: { track in track.isSelected }),
          let video = track.video
    else {
      return Video()
    }

    let width = Int(video.width)
    let height = Int(video.height)
    let frameRate = video.frameRateDenominator != 0 ?
      (Double(video.frameRate) / Double(video.frameRateDenominator)).frameRound() :
      0.0
    let bitrate = Int(track.bitrate) / MediaPlayerConstants.bitsPerKilobit

    return Video(
      width: width,
      height: height,
      frameRate: frameRate,
      bitrate: bitrate
    )
  }

  func getMetadata() -> Metadata {
    guard let metaData = mediaPlayer?.media?.metaData else {
      return Metadata()
    }

    let title = metaData.title
    let artist = metaData.artist
    let album = metaData.album
    let artworkURL = metaData.artworkURL?.absoluteString

    return Metadata(
      title: title,
      artist: artist,
      album: album,
      artworkURL: artworkURL
    )
  }

  func getLength() -> Int64 {
    pLength ?? 0
  }

  private func getMediaTracks() -> MediaTracks {
    guard let player = mediaPlayer else { return MediaTracks() }

    let audios = player.audioTracks.enumerated()
    let videos = player.videoTracks.enumerated()
    let subtitles = player.textTracks.enumerated()

    let audio = audios.map { index, track in
      let audio = track.audio
      let channels = Int(audio?.channelsNumber ?? 0)
      let language = track.language ?? MediaPlayerConstants.undeterminedLanguage

      return AudioTrack(
        id: index,
        name: track.trackName,
        channels: channels,
        language: language,
        selected: track.isSelected
      )
    }
    let video = videos.map { index, track in
      let video = track.video
      let width = Int(video?.width ?? 0)
      let height = Int(video?.height ?? 0)
      let language = track.language ?? MediaPlayerConstants.undeterminedLanguage

      return VideoTrack(
        id: index,
        name: track.trackName,
        width: width,
        height: height,
        language: language,
        selected: track.isSelected
      )
    }
    let subtitle = subtitles.map { index, track in
      let language = track.language ?? MediaPlayerConstants.undeterminedLanguage

      return SubtitleTrack(
        id: index,
        name: track.trackName,
        language: language,
        selected: track.isSelected
      )
    }

    let disableAudioTrack = AudioTrack(
      id: -1,
      name: "Disable",
      selected: !audio.contains { track in track.selected }
    )
    let disableVideoTrack = VideoTrack(
      id: -1,
      name: "Disable",
      selected: !video.contains { track in track.selected }
    )
    let disableSubtitleTrack = SubtitleTrack(
      id: -1,
      name: "Disable",
      selected: !subtitle.contains { track in track.selected }
    )

    return MediaTracks(
      audio: [disableAudioTrack] + audio,
      video: [disableVideoTrack] + video,
      subtitle: [disableSubtitleTrack] + subtitle
    )
  }

  func retryUntil(
    maxRetries: Int = MediaPlayerConstants.maxRetryCount,
    retry: Int = 0,
    delay: Double = MediaPlayerConstants.retryDelayMs,
    block: @escaping (_ isLastAttempt: Bool) -> Bool
  ) {
    let isLastAttempt = retry > maxRetries
    let isDone = block(isLastAttempt)

    if !isDone, !isLastAttempt {
      let wait = retry > 0 ? delay : 0
      let nextDelay = retry > 0 ? delay * MediaPlayerConstants.expDelayMultiplier : delay
      let deadline = DispatchTime.now() + DispatchTimeInterval.milliseconds(Int(wait))

      DispatchQueue.main.asyncAfter(deadline: deadline) { [weak self] in
        self?.retryUntil(
          maxRetries: maxRetries,
          retry: retry + 1,
          delay: nextDelay,
          block: block
        )
      }
    }
  }
}

extension MediaPlayer: VLCMediaPlayerDelegate {
  func mediaPlayerStateChanged(_ newState: VLCMediaPlayerState) {
    switch newState {
    case .playing,
         .paused,
         .stopped:
      let willRepeat = newState == .stopped && view.repeat && !userStop

      if newState == .playing {
        view.onPlaying()

        if firstPlay {
          setupPlayer()
          setPlayerTracks()
          setPlayerDelays()

          retryUntil { [weak self] isLastAttempt in
            guard let self else { return true }

            if hasMediaLength || isLastAttempt {
              view.onFirstPlay(getMediaInfo())

              MediaPlayerManager.shared.mediaPlaybackManager.updatePlaybackMetadata(view)
            }

            return hasMediaLength
          }

          retryUntil { [weak self] _ in
            guard let self else { return true }

            if hasMediaVolume {
              MediaPlayerManager.shared.audioSessionManager
                .setAppropriateAudioSession()
            }

            return hasMediaVolume
          }

          retryUntil { [weak self] _ in
            guard let self else { return true }

            if hasVideoSize {
              applyContentFit()
            }

            return hasVideoSize
          }

          firstPlay = false
        }

        userStop = false
      }

      if newState == .paused {
        view.onPaused()
      }

      if newState == .stopped {
        view.onStopped()

        if willRepeat {
          view.play()
        }

        firstPlay = true
      }

      if !willRepeat {
        MediaPlayerManager.shared.mediaPlaybackManager.refreshPlaybackView(view)
      }

      MediaPlayerManager.shared.audioSessionManager.setAppropriateAudioSession()
      MediaPlayerManager.shared.keepAwakeManager.toggleKeepAwake(view)
      MediaPlayerManager.shared.pictureInPictureManager.refreshPipView(view)
      picture.updatePipState()
    case .error:
      view.onEncounteredError(["message": "Player encountered an error"])

      view.stop()
    default:
      break
    }
  }

  func mediaPlayerBufferingChanged(_ buffering: Float) {
    view.onBuffering(["value": buffering])
  }

  func mediaPlayerLengthChanged(_ length: Int64) {
    pLength = length
    picture.updatePipState()
    MediaPlayerManager.shared.mediaPlaybackManager.updatePlaybackMetadata(view)
  }

  func mediaPlayerTimeChanged(_: Notification) {
    guard let player = mediaPlayer else { return }

    view.onTimeChanged(["value": player.time.intValue])
    view.onPositionChanged(["value": player.position])

    picture.updatePipState()
  }

  func mediaPlayerTrackAdded(_: String, with _: VLCMedia.TrackType) {
    view.onESAdded(getMediaTracks())
  }

  func mediaPlayerTrackRemoved(_: String, with _: VLCMedia.TrackType) {
    view.onESDeleted(getMediaTracks())
  }

  func mediaPlayerTrackSelected(
    _ trackType: VLCMedia.TrackType,
    selectedId _: String,
    unselectedId _: String
  ) {
    if trackType == .video {
      MediaPlayerManager.shared.keepAwakeManager.toggleKeepAwake(view)
    }

    view.onESSelected(getMediaTracks())
  }

  func mediaPlayerStartedRecording(_: VLCMediaPlayer) {
    view.onRecordChanged(["path": NSNull()])
  }

  func mediaPlayer(_: VLCMediaPlayer, recordingStoppedAt url: URL?) {
    view.onRecordChanged(["path": url?.path ?? NSNull()])
  }
}

extension MediaPlayer: VLCCustomDialogRendererProtocol {
  func showError(
    withTitle title: String,
    message: String
  ) {
    vlcDialog = VLCDialog.ErrorMessage(vlcDialogProvider)

    let dialog = Dialog(
      type: "error",
      title: title,
      text: message
    )

    view.onDialogDisplay(dialog)
  }

  func showLogin(
    withTitle title: String,
    message: String,
    defaultUsername _: String?,
    askingForStorage _: Bool,
    withReference reference: NSValue
  ) {
    vlcDialog = VLCDialog.LoginDialog(vlcDialogProvider, reference)

    let dialog = Dialog(
      type: "login",
      title: title,
      text: message
    )

    view.onDialogDisplay(dialog)
  }

  func showQuestion(
    withTitle title: String,
    message: String,
    type _: VLCDialogQuestionType,
    cancel: String?,
    action1String: String?,
    action2String: String?,
    withReference reference: NSValue
  ) {
    vlcDialog = VLCDialog.QuestionDialog(vlcDialogProvider, reference)

    let dialog = Dialog(
      type: "question",
      title: title,
      text: message,
      cancelText: cancel,
      action1Text: action1String,
      action2Text: action2String
    )

    view.onDialogDisplay(dialog)
  }

  func showProgress(
    withTitle title: String,
    message: String,
    isIndeterminate _: Bool,
    position _: Float,
    cancel: String?,
    withReference reference: NSValue
  ) {
    vlcDialog = VLCDialog.ProgressDialog(vlcDialogProvider, reference)

    let dialog = Dialog(
      type: "progress",
      title: title,
      text: message,
      cancelText: cancel
    )

    view.onDialogDisplay(dialog)
  }

  func updateProgress(
    withReference _: NSValue,
    message _: String?,
    position: Float
  ) {
    view.onDialogProgress(["value": position])
  }

  func cancelDialog(withReference reference: NSValue) {
    let prevReference = (vlcDialog as? VLCDialog.Dialog)?.reference

    if prevReference == reference {
      vlcDialog = nil
      view.onDialogCanceled()
    }
  }
}

private extension Double {
  func frameRound(_ precision: Double = MediaPlayerConstants.frameRatePrecision) -> Double {
    (self * precision).rounded() / precision
  }
}
