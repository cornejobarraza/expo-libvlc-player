enum MediaPlayerConstants {
  static let playerEvents: [String] = [
    "onBuffering",
    "onPlaying",
    "onPaused",
    "onStopped",
    "onEncounteredError",
    "onDialogDisplay",
    "onDialogProgress",
    "onDialogCanceled",
    "onTimeChanged",
    "onPositionChanged",
    "onSeekableChanged",
    "onPausableChanged",
    "onLengthChanged",
    "onESAdded",
    "onESDeleted",
    "onESSelected",
    "onRecordChanged",
    "onSnapshotTaken",
    "onMetadataChanged",
    "onForeground",
    "onBackground",
    "onPictureInPictureStart",
    "onPictureInPictureStop",
  ]

  static let defaultPlayerScale: Double = 0.0
  static let defaultPlayerRate: Double = 1.0
  static let defaultPlayerTime: Int = 0
  static let minPlayerVolume: Int = 0
  static let maxPlayerVolume: Int = 100
  static let seekStepMs: Int = 10_000
  static let frameRatePrecision: Double = 1_000_000.0
  static let bitsPerKilobit: Int = 1_000
  static let undeterminedLanguage: String = "und"

  static let dialogCustomUI: Bool = true

  static let audioBackgroundMode: String = "audio"

  static let artworkTimeoutMs: Int = 8_000
  static let mediaArtworkSchemes: Set<String> = ["http", "https", "file"]

  static let retryIntervalMs: Int = 500
  static let maxRetryCount: Int = 3
}
