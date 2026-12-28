# Changelog

## Unpublished

### 🛠 Breaking changes

### 🎉 New features

### 🐛 Bug fixes

### 💡 Others

## 58.0.49 - 2026-12-28

### 🛠 Breaking changes

- Removed internal types from exports

## 58.0.48 - 2026-12-27

### 🐛 Bug fixes

- Fixed video size for rotated videos
- Fixed style prop being applied twice
- Fixed player error when entering the background without a source
- Fixed audio mixing mode for muted players on Android
- Fixed volume being lost after audio ducking on Android
- Fixed playback calls after a source change on Android
- Fixed snapshots for different aspect ratios on Android

## 58.0.47 - 2026-12-26

### 💡 Others

- Updated README documentation

## 58.0.46 - 2026-12-26

### 🐛 Bug fixes

- Fixed default scale on Android

## 58.0.45 - 2026-12-24

### 💡 Others

- Updated module documentation

## 58.0.44 - 2026-12-24

### 💡 Others

- Updated README documentation

## 58.0.43 - 2026-12-23

### 🐛 Bug fixes

- Fixed recording path payload on Android
- Updated snapshot path payload

### 💡 Others

- Bumped Expo dependency to 58.1.5

## 58.0.42 - 2026-12-21

### 🐛 Bug fixes

- Fixed source after mount on Android

## 58.0.41 - 2026-12-18

### 🐛 Bug fixes

- Fixed recording event on Android

## 58.0.40 - 2026-12-18

### 🛠 Breaking changes

- Changed VideoTrack bitrate from kbps to bps

### 💡 Others

- Removed VideoTrack frameRate rounding

## 58.0.39 - 2026-12-17

### 🐛 Bug fixes

- Fixed black screen issue on iOS
- Fixed repeat logic on Android

### 💡 Others

- Upgraded VLCKit to 4.0.0-b1

## 58.0.38 - 2026-12-17

### 🐛 Bug fixes

- Fixed background playback on Android

### 💡 Others

- Bumped Expo dependency to 58.1.4

## 58.0.37 - 2026-12-16

### 💡 Others

- Refactored autoplay logic

## 58.0.36 - 2026-12-15

### 🛠 Breaking changes

- Renamed time to startTime prop
- Renamed snapshot to takeSnapshot function
- Changed record into startRecording and stopRecording functions
- Changed seek into setTime and setPosition functions

## 58.0.35 - 2026-12-14

### 🛠 Breaking changes

- Updated record path to string or null

### 🎉 New features

- Added DialogAction type

### 💡 Others

- Bumped Expo dependency to 58.1.3
- Updated README documentation

## 58.0.34 - 2026-12-13

### 💡 Others

- Updated README documentation

## 58.0.33 - 2026-12-11

### 🛠 Breaking changes

- Updated snapshot to match record path
- Renamed MetadataChanged to MetaChanged event
- Removed VLCKit podspec folder

## 58.0.32 - 2026-12-11

### 🛠 Breaking changes

- Made the config plugin required

### 🐛 Bug fixes

- Fixed Chinese subtitles not displaying on iOS

### 💡 Others

- Bumped VLCKit to 4.0.0a28

## 58.0.31 - 2026-12-09

### 🛠 Breaking changes

- Moved Video information to VideoTrack
- Dropped FirstPlay event in favor of new player events
- Changed delays from microseconds to milliseconds

### 🎉 New features

- Added SeekableChanged, PausableChanged, LengthChanged, and MetadataChanged player events

### 🐛 Bug fixes

- Fixed aspect ratio not resizing the video properly on iOS
- Fixed aspect ratio not resetting on fallback ratio change

### 💡 Others

- Bumped Expo dependency to 58.1.2

## 58.0.30 - 2026-12-02

### 🐛 Bug fixes

- Fixed content fit regression on Android

## 58.0.29 - 2026-12-02

### 💡 Others

- Bumped Expo dependency to 58.1.1
- Dropped Picture-in-Picture (PiP) initializing the player

## 58.0.28 - 2026-12-01

### 🛠 Breaking changes

- Dropped MediaTrack for AudioTrack, VideoTrack, and SubtitleTrack types

### 🎉 New features

- Added ESDeleted and ESSelected player events
- Added language and selected state to AudioTrack, VideoTrack, and SubtitleTrack
- Added width and height to VideoTrack
- Add channel count to audio tracks ([#41](https://github.com/cornejobarraza/expo-libvlc-player/pull/41) by [@ejkkan](https://github.com/ejkkan))

## 58.0.27 - 2026-11-28

### 🐛 Bug fixes

- Fixed automatic Picture-in-Picture (PiP) on Android

## 58.0.26 - 2026-11-27

### 🐛 Bug fixes

- Fixed Picture-in-Picture (PiP) aspect ratio on Android
- Fixed content fit stretching the video on iOS
- Fixed audio mixing mode options on iOS
- Fixed player error for views without a source
- Fixed volume changes after playback starts

### 💡 Others

- Removed auto aspect ratio delay
- Upgraded Expo dependency to 58.1.0

## 58.0.25 - 2026-11-25

### 💡 Others

- Updated README documentation

## 58.0.24 - 2026-11-25

### 🛠 Breaking changes

- Updated video bitrate to kilobits per second

### 🐛 Bug fixes

- Fixed video frame rate truncation

## 58.0.23 - 2026-11-24

### 💡 Others

- Refactored media ratio logic

## 58.0.22 - 2026-11-24

### 🛠 Breaking changes

- Updated buffering from percentage to fraction
- Dropped SeekTarget for value and type

## 58.0.21 - 2026-11-24

### 🛠 Breaking changes

- Renamed Target to SeekTarget type

### 🎉 New features

- Added pausable Media prop

## 58.0.20 - 2026-11-23

### 🛠 Breaking changes

- Updated seek to a Target object

## 58.0.19 - 2026-11-19

### 🛠 Breaking changes

- Renamed keepAwake to keepScreenAwake prop

### 🎉 New features

- Added Progress module type

### 💡 Others

- Updated README documentation

## 58.0.18 - 2026-11-19

### 🎉 New features

- Added keepAwake player prop

### 🐛 Bug fixes

- Fixed black screen issue on Android
- Fixed awake screen during audio playback
- Removed Picture-in-Picture delay on Android

## 58.0.17 - 2026-11-18

### 🛠 Breaking changes

- Removed isRecording payload prop

## 58.0.16 - 2026-11-17

### 🐛 Bug fixes

- Fixed compatibility issues on Android

## 58.0.15 - 2026-11-17

### 🎉 New features

- Added progress dialog

### 💡 Others

- Bumped Expo dependency to 58.0.26

## 58.0.14 - 2026-11-16

### 🛠 Breaking changes

- Renamed LibVlcSource, LibVlcAsset, and LibVlcMetadata to Source, Asset, and Metadata types

### 🎉 New features

- Added SlaveType, DialogType, and SeekType types

### 💡 Others

- Updated README documentation

## 58.0.13 - 2026-11-14

### 🐛 Bug fixes

- Fix content:// sources on Android ([#40](https://github.com/cornejobarraza/expo-libvlc-player/pull/40) by [@CharlesCoeder](https://github.com/CharlesCoeder))

## 58.0.12 - 2026-11-13

### 🐛 Bug fixes

- Fixed background repeat on Android

## 58.0.11 - 2026-11-12

### 🐛 Bug fixes

- Fixed native buffering value

### 💡 Others

- Bumped Expo dependency to 58.0.25

## 58.0.10 - 2026-11-12

### 🐛 Bug fixes

- Fixed audio mixing mode on Android
- Fixed audio focus release on Android

### 💡 Others

- Bumped Expo dependency to 58.0.24

## 58.0.9 - 2026-11-10

### 🐛 Bug fixes

- Fixed stale initial time

## 58.0.8 - 2026-11-10

### 💡 Others

- Bumped VLCKit to 4.0.0a26

## 58.0.7 - 2026-11-09

### 🐛 Bug fixes

- Fix HLS length and PiP skip on iOS ([#39](https://github.com/cornejobarraza/expo-libvlc-player/pull/39) by [@wendaf](https://github.com/wendaf))

## 58.0.6 - 2026-11-07

### 🛠 Breaking changes

- Added error when media is not seekable
- Removed LibVlcSlaveSource in favor of LibVlcAsset type

### 🎉 New features

- Add background playback support ([#37](https://github.com/cornejobarraza/expo-libvlc-player/pull/37) by [@wendaf](https://github.com/wendaf))

### 🐛 Bug fixes

- Fixed Picture-in-Picture (PiP) related crash

### 💡 Others

- Bumped Expo dependency to 58.0.23

## 58.0.5 - 2026-10-29

### 🐛 Bug fixes

- Fixed missing player error on Android

### 💡 Others

- Bumped Expo dependency to 58.0.21

## 58.0.4 - 2026-10-25

### 🐛 Bug fixes

- Fix slaves, track selection and a crash on early player release ([#38](https://github.com/cornejobarraza/expo-libvlc-player/pull/38) by [@wendaf](https://github.com/wendaf))

## 58.0.3 - 2026-10-24

### 🐛 Bug fixes

- Fixed Gradle regression

## 58.0.2 - 2026-10-24

### 💡 Others

- Fixed Gradle deprecation warnings
- Suppressed experimental coroutine warning
- Bumped Expo dependency to 58.0.19

## 58.0.1 - 2026-10-23

### 🐛 Bug fixes

- Fix ANR on Android when stopping or releasing the player ([#36](https://github.com/cornejobarraza/expo-libvlc-player/pull/36) by [@wendaf](https://github.com/wendaf))

### 💡 Others

- Bumped Expo dependency to 58.0.17

## 58.0.0 - 2026-10-16

### 🛠 Breaking changes

- Upgraded to Expo SDK 58

## 57.0.59 - 2026-10-16

### 💡 Others

- Bumped Expo dependency to 57.0.30

## 57.0.58 - 2026-10-06

### 💡 Others

- Refactored aspect ratio logic

## 57.0.57 - 2026-10-06

### 🛠 Breaking changes

- Added error for missing player or dialog

### 🎉 New features

- Added canceled dialog callback prop

## 57.0.56 - 2026-10-04

### 💡 Others

- Updated LibVlcPlayerViewProps ref to Ref type

## 57.0.55 - 2026-09-30

### 💡 Others

- Bumped VLCKit to 4.0.0a25
- Bumped Expo dependency to 57.0.26

## 57.0.54 - 2026-09-21

### 💡 Others

- Updated ignored files

## 57.0.53 - 2026-09-20

### 💡 Others

- Added missing private modifiers

## 57.0.52 - 2026-09-20

### 💡 Others

- Renamed LibVlcPlayer to MediaPlayer

## 57.0.51 - 2026-09-18

### 💡 Others

- Bumped Expo dependency to 57.0.24
- Renamed View related variables
- Required LibVlcPlayerView on iOS

## 57.0.50 - 2026-09-15

### 💡 Others

- Bumped Expo dependency to 57.0.23
- Renamed LibVlcPlayer types file
- Added player native directory

## 57.0.49 - 2026-09-14

### 💡 Others

- Refactored LibVlcPlayer out of View

## 57.0.48 - 2026-09-14

### 🐛 Bug fixes

- Restored Metadata album type

## 57.0.47 - 2026-09-14

### 🛠 Breaking changes

- Removed bad bitrate property from Media type

### 🐛 Bug fixes

- Added missing video bitrate on Android

## 57.0.46 - 2026-09-13

### 🛠 Breaking changes

- Refactored MediaInfo payload

### 💡 Others

- Reordered some module types

## 57.0.45 - 2026-09-12

### 💡 Others

- Updated README documentation

## 57.0.44 - 2026-09-12

### 💡 Others

- Reoredered some player logic

## 57.0.43 - 2026-09-11

### 💡 Others

- Fixed View functions table

## 57.0.42 - 2026-09-11

### 🐛 Bug fixes

- Fixed login password parameter

### 💡 Others

- Updated PiP exception wording
- Updated module documentation

## 57.0.41 - 2026-09-11

### 💡 Others

- Bumped Expo dependency to 57.0.22

## 57.0.40 - 2026-09-10

### 🐛 Bug fixes

- Increased auto ratio timeout delay

## 57.0.39 - 2026-09-10

### 🐛 Bug fixes

- Added missing plugin type declaration

## 57.0.38 - 2026-09-09

### 🐛 Bug fixes

- Removed bad undefined types from Dialog and MediaMetadata

## 57.0.37 - 2026-09-09

### 🐛 Bug fixes

- Fixed Double constant regression

## 57.0.36 - 2026-09-09

### 🐛 Bug fixes

- Updated negative volume workaround

## 57.0.35 - 2026-09-08

### 🐛 Bug fixes

- Fixed duplicate slaves on select change

### 💡 Others

- Bumped Expo dependency to 57.0.21
- Removed unused equatable protocols

## 57.0.34 - 2026-09-07

### 💡 Others

- Refactored content fit logic
- Reordered props for consistency

## 57.0.33 - 2026-09-04

### 💡 Others

- Bumped Expo dependency to 57.0.20

## 57.0.32 - 2026-09-04

### 💡 Others

- Updated README documentation

## 57.0.31 - 2026-09-04

### 🐛 Bug fixes

- Fixed initial negative volume on Android
- Added delay for PiP exit on Android

## 57.0.30 - 2026-09-03

### 🐛 Bug fixes

- Fixed bundled assets on Android

### 💡 Others

- Removed outdated iOS workarounds

## 57.0.29 - 2026-09-02

### 💡 Others

- Bumped Expo dependency to 57.0.19

## 57.0.28 - 2026-08-31

### 💡 Others

- Bumped VLCKit to 4.0.0a24

## 57.0.27 - 2026-08-30

### 💡 Others

- Updated config plugin JSDoc comments

## 57.0.26 - 2026-08-30

### 💡 Others

- Added indentation rules for native linters

## 57.0.25 - 2026-08-30

### 💡 Others

- Added LibVlcSource type documentation
- Removed redundant JSDoc comments

## 57.0.24 - 2026-08-30

### 💡 Others

- Updated some props documentation

## 57.0.23 - 2026-08-29

### 💡 Others

- Bumped Expo dependency to 57.0.18

## 57.0.22 - 2026-08-27

### 🛠 Breaking changes

- Added video and metadata to MediaInfo

## 57.0.21 - 2026-08-27

### 🎉 New features

- Added VideoInfo record and type

## 57.0.20 - 2026-08-26

### 💡 Others

- Removed breaking change entry

## 57.0.19 - 2026-08-26

### 💡 Others

- Upgraded libvlcjni to 4.0.0-eap29
- Bumped Expo dependency to 57.0.17

## 57.0.18 - 2026-08-26

### 🛠 Breaking changes

- Renamed Track to MediaTrack type

### 💡 Others

- Updated README documentation

## 57.0.17 - 2026-08-25

### 🛠 Breaking changes

- Removed Stopped event payload

## 57.0.16 - 2026-08-24

### 💡 Others

- Updated Delays type to interface

## 57.0.15 - 2026-08-24

### 💡 Others

- Added time units in documentation

## 57.0.14 - 2026-08-24

### 🎉 New features

- Added delays player prop

## 57.0.13 - 2026-08-24

### 🐛 Bug fixes

- Fixed missing build output

## 57.0.12 - 2026-08-24

### 🎉 New features

- Added Stopped event payload

### 💡 Others

- Bumped Expo dependency to 57.0.16

## 57.0.11 - 2026-08-23

### 🐛 Bug fixes

- Fixed slaves during player creation

## 57.0.10 - 2026-08-23

### 🎉 New features

- Added typed config plugin

## 57.0.9 - 2026-08-23

### 🐛 Bug fixes

- Fixed player ducking on Android
- Fixed PiP layout on Android

### 💡 Others

- Updated README documentation

## 57.0.8 - 2026-08-22

### 💡 Others

- Updated README documentation

## 57.0.7 - 2026-08-21

### 🐛 Bug fixes

- Fixed auto aspect ratio

## 57.0.6 - 2026-08-20

### 💡 Others

- Bumped Expo dependency to 57.0.15

## 57.0.5 - 2026-08-20

### 🛠 Breaking changes

- Removed unused LibVlcEvent type

## 57.0.4 - 2026-08-19

### 🛠 Breaking changes

- Renamed Buffering event progress to value

## 57.0.3 - 2026-08-17

### 🐛 Bug fixes

- Removed unused timeStamp property from LibVlcEvent type

### 💡 Others

- Bumped Expo dependency to 57.0.14

## 57.0.2 - 2026-08-13

### 💡 Others

- Updated README documentation

## 57.0.1 - 2026-08-11

### 💡 Others

- Bumped Expo dependency to 57.0.12

## 57.0.0 - 2026-08-09

### 🛠 Breaking changes

- Bumped iOS and tvOS deployment target to 16.4

### 💡 Others

- Major version now tracks the Expo SDK release it supports
