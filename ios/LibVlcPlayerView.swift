import ExpoModulesCore
import UIKit
import VLCKit

class LibVlcPlayerView: ExpoView {
  private var player: MediaPlayer!

  var mediaPlayer: VLCMediaPlayer? {
    player.mediaPlayer
  }

  let onBuffering = EventDispatcher()
  let onPlaying = EventDispatcher()
  let onPaused = EventDispatcher()
  let onStopped = EventDispatcher()
  let onEncounteredError = EventDispatcher()
  let onTimeChanged = EventDispatcher()
  let onPositionChanged = EventDispatcher()
  let onSeekableChanged = EventDispatcher()
  let onPausableChanged = EventDispatcher()
  let onLengthChanged = EventDispatcher()
  let onESAdded = EventDispatcher()
  let onESDeleted = EventDispatcher()
  let onESSelected = EventDispatcher()
  let onSnapshotTaken = EventDispatcher()
  let onRecordChanged = EventDispatcher()
  let onMetaChanged = EventDispatcher()
  let onDialogDisplay = EventDispatcher()
  let onDialogProgress = EventDispatcher()
  let onDialogCanceled = EventDispatcher()
  let onForeground = EventDispatcher()
  let onBackground = EventDispatcher()
  let onPictureInPictureStart = EventDispatcher()
  let onPictureInPictureStop = EventDispatcher()

  required init(appContext: AppContext? = nil) {
    super.init(appContext: appContext)
    clipsToBounds = true
    player = MediaPlayer(self)
    MediaPlayerManager.shared.registerExpoView(self)
  }

  deinit {
    MediaPlayerManager.shared.unregisterExpoView(self)
    destroyPlayer()
  }

  override var bounds: CGRect {
    didSet {
      player.setBounds()
      player.setContentFit()
    }
  }

  var source: String? {
    didSet {
      if source != oldValue {
        player.shouldInit = true
      }
    }
  }

  var metadata: Metadata? {
    didSet {
      MediaPlayerManager.shared.mediaPlaybackManager.updatePlaybackMetadata(self)
    }
  }

  var options: [String] = .init() {
    didSet {
      if options != oldValue {
        player.shouldInit = true
      }
    }
  }

  var slaves: [Slave] = .init() {
    didSet {
      let newSlaves = slaves.filter { slave in
        !oldValue
          .contains { existing in existing.type == slave.type && existing.source == slave.source }
      }

      if !newSlaves.isEmpty {
        player.addPlayerSlaves(newSlaves)
      }
    }
  }

  var tracks: Tracks? {
    didSet {
      player.setPlayerTracks()
    }
  }

  var delays: Delays? {
    didSet {
      player.setPlayerDelays()
    }
  }

  var scale: Double = MediaPlayerConstants.defaultPlayerScale {
    didSet {
      mediaPlayer?.scaleFactor = Float(scale)
    }
  }

  var contentFit: VideoContentFit = .contain {
    didSet {
      player.setContentFit()
    }
  }

  var rate: Double = MediaPlayerConstants.defaultPlayerRate {
    didSet {
      let newRate = Float(rate)
      mediaPlayer?.rate = newRate
      MediaPlayerManager.shared.mediaPlaybackManager.updatePlaybackPosition(self, rate: newRate)
    }
  }

  var startTime: Int = MediaPlayerConstants.defaultPlayerTime

  var volume: Int = MediaPlayerConstants.maxPlayerVolume {
    didSet {
      if !mute {
        mediaPlayer?.audio?.volume = Int32(volume)

        let hadVolume = oldValue > 0
        let hasVolume = volume > 0

        if hadVolume != hasVolume {
          MediaPlayerManager.shared.audioSessionManager.setAppropriateAudioSession()
        }
      }
    }
  }

  var mute: Bool = false {
    didSet {
      mediaPlayer?.audio?.volume = Int32(playerVolume)
      MediaPlayerManager.shared.audioSessionManager.setAppropriateAudioSession()
    }
  }

  var playerVolume: Int {
    mute ? MediaPlayerConstants.minPlayerVolume : volume
  }

  var `repeat`: Bool = false

  var autoplay: Bool = true

  var audioMixingMode: AudioMixingMode = .auto {
    didSet {
      MediaPlayerManager.shared.audioSessionManager.setAppropriateAudioSession()
    }
  }

  var keepScreenAwake: Bool = true {
    didSet {
      MediaPlayerManager.shared.keepAwakeManager.toggleKeepAwake(self)
    }
  }

  var shouldKeepAwake: Bool {
    keepScreenAwake && mediaPlayer?.isPlaying == true && player.hasVideoTrack
  }

  var canPlayInBackground: Bool {
    playInBackground && MediaPlayerManager.shared.mediaPlaybackManager.isBackgroundPlaybackSupported
  }

  var isPlaybackView: Bool {
    canPlayInBackground && MediaPlayerManager.shared.mediaPlaybackManager.isPlaybackView(self)
  }

  var isPipView: Bool {
    MediaPlayerManager.shared.pictureInPictureManager.isPipView(self)
  }

  var playInBackground: Bool = false {
    didSet {
      if playInBackground != oldValue {
        MediaPlayerManager.shared.mediaPlaybackManager.updatePlaybackView(self)
      }
    }
  }

  var pictureInPicture: Bool = false {
    didSet {
      if pictureInPicture != oldValue {
        MediaPlayerManager.shared.pictureInPictureManager.updatePipView(self)
      }
    }
  }

  func update(_ props: PlayerProps) {
    setIfChanged(\.source, props.source)
    setIfChanged(\.metadata, props.metadata)
    setIfChanged(\.options, props.options)
    setIfChanged(\.slaves, props.slaves)
    setIfChanged(\.tracks, props.tracks)
    setIfChanged(\.delays, props.delays)
    setIfChanged(\.scale, props.scale)
    setIfChanged(\.contentFit, props.contentFit)
    setIfChanged(\.rate, props.rate)
    setIfChanged(\.startTime, props.startTime)
    setIfChanged(\.volume, props.volume)
    setIfChanged(\.mute, props.mute)
    setIfChanged(\.repeat, props.repeat)
    setIfChanged(\.autoplay, props.autoplay)
    setIfChanged(\.audioMixingMode, props.audioMixingMode)
    setIfChanged(\.keepScreenAwake, props.keepScreenAwake)
    setIfChanged(\.playInBackground, props.playInBackground)
    setIfChanged(\.pictureInPicture, props.pictureInPicture)
    initPlayer()
  }

  func initPlayer() {
    player.initPlayer()
  }

  func destroyPlayer() {
    player.stopPictureInPicture()
    player.destroyPlayer()
    MediaPlayerManager.shared.mediaPlaybackManager.removePlaybackView(ObjectIdentifier(self))
    MediaPlayerManager.shared.pictureInPictureManager.removePipView(ObjectIdentifier(self))
  }

  func getMediaMetadata() -> Metadata {
    player.getMetadata()
  }

  func getLength() -> Int64 {
    player.getLength()
  }

  func onStartPictureInPicture() {
    onPictureInPictureStart()
    MediaPlayerManager.shared.pictureInPictureManager.addPipView(self)
  }

  func onStopPictureInPicture() {
    onPictureInPictureStop()
  }

  func play() {
    player.withPlayer { mediaPlayer in
      mediaPlayer.play()
    }
  }

  func pause() {
    player.withPlayer { mediaPlayer in
      mediaPlayer.pause()
    }
  }

  func stop() {
    player.skipRepeat = true

    player.withPlayer { mediaPlayer in
      mediaPlayer.stop()
    }
  }

  func setTime(_ time: Double) {
    withSeekablePlayer { mediaPlayer in
      mediaPlayer.time = VLCTime(number: NSNumber(value: time))
      return Int64(time)
    }
  }

  func setPosition(_ position: Double) {
    withSeekablePlayer { mediaPlayer in
      mediaPlayer.position = position
      return Int64(position * Double(player.getLength()))
    }
  }

  func seekBy(_ offset: Int64, picture: Bool = false) {
    if let mediaPlayer {
      if picture {
        // AVKit skip workaround
        player.retryUntil { [weak self] _ in
          guard let self else { return true }

          if self.mediaPlayer?.state != .stopped {
            play()
          }

          return false
        }
      }

      setTime(Double((mediaPlayer.time.value?.int64Value ?? 0) + offset))
    }
  }

  private func withSeekablePlayer(_ seek: (VLCMediaPlayer) -> Int64?) {
    player.withPlayer { mediaPlayer in
      if !mediaPlayer.isSeekable {
        onEncounteredError(["message": "Media not seekable"])
        return
      }

      MediaPlayerManager.shared.mediaPlaybackManager.updatePlaybackPosition(
        self,
        time: seek(mediaPlayer)
      )
    }
  }

  func takeSnapshot(_ path: String) {
    let message = "Snapshot could not be taken"

    player.withPlayer(message: message) { mediaPlayer in
      do {
        if !player.hasVideoSize { throw Exception() }
        try saveSnapshot(path, mediaPlayer)
      } catch {
        onEncounteredError(["message": message])
      }
    }
  }

  private func saveSnapshot(_ path: String, _ player: VLCMediaPlayer) throws {
    let dateFormatter = DateFormatter()
    dateFormatter.locale = Locale(identifier: "en_US_POSIX")
    dateFormatter.dateFormat = "yyyy-MM-dd-HH'h'mm'm'ss's'"
    let timestamp = dateFormatter.string(from: Date())
    let media = player.media
    let title = media?.metaData.title ?? ""
    let nowPlaying = media?.metaData.nowPlaying ?? ""
    let fileName = "vlc-snapshot-\(timestamp)-\(title)-\(nowPlaying)".sanitizeFileName() + ".png"
    let snapshotPath = (path as NSString).appendingPathComponent(fileName)

    self.player.snapshotPaths.append(snapshotPath)
    player
      .saveVideoSnapshot(at: snapshotPath, withWidth: 0,
                         andHeight: 0) // Keep the original video size

    if !FileManager.default.fileExists(atPath: snapshotPath) {
      self.player.snapshotPaths.removeLast()
      throw Exception()
    }
  }

  func startRecording(_ path: String) {
    player.withPlayer(message: "Media could not be recorded") { mediaPlayer in
      mediaPlayer.startRecording(atPath: path)
    }
  }

  func stopRecording() {
    player.withPlayer(message: "Media could not be recorded") { mediaPlayer in
      mediaPlayer.stopRecording()
    }
  }

  func postAction(_ action: Int) {
    player.withDialog(VLCDialog.QuestionDialog.self) { dialog in
      dialog.postAction(action)
    }
  }

  func postLogin(_ username: String, _ password: String?, _ store: Bool? = false) {
    player.withDialog(VLCDialog.LoginDialog.self) { dialog in
      dialog.postLogin(username, password ?? "", store ?? false)
    }
  }

  func dismiss() {
    player.withDialog(VLCDialog.self) { dialog in
      dialog.dismiss()
    }
  }

  func startPictureInPicture() throws {
    try player.startPictureInPicture()
  }

  func stopPictureInPicture() {
    player.stopPictureInPicture()
  }
}

extension LibVlcPlayerView {
  private func setIfChanged<T: Equatable>(
    _ keyPath: ReferenceWritableKeyPath<LibVlcPlayerView, T>,
    _ value: T
  ) {
    if self[keyPath: keyPath] != value {
      self[keyPath: keyPath] = value
    }
  }
}

private extension String {
  func sanitizeFileName() -> String {
    let invalid = Set("/:\\*\"?|<>".unicodeScalars)
    let scalars = unicodeScalars.map { scalar -> Unicode.Scalar in
      scalar.value < 32 || invalid.contains(scalar) ? "_" : scalar
    }
    let sanitized = String(String.UnicodeScalarView(scalars))
    let trailingSpaces = sanitized.reversed().prefix { $0 == " " }.count

    return sanitized.dropLast(trailingSpaces) + String(repeating: "_", count: trailingSpaces)
  }
}
