<p align="center">
  <img alt="VLC icon" src="example/assets/vlc.png">
</p>

<h1 align="center">LibVLC Player for Expo</h1>

<p align="center">
  <a href="https://www.npmjs.com/package/expo-libvlc-player" target="_blank">
    <img alt="npm version" src="https://img.shields.io/npm/v/expo-libvlc-player">
  </a>
</p>

<p align="center">
  <img alt="Example App" src="example/assets/app.png">
</p>

## Support for Expo SDK versions

This package targets the latest Expo SDK release. See the [Expo SDK reference](https://docs.expo.dev/versions/latest/) for more.

Previous versions may be supported by configuring the following plugin:

```json
{
  "expo": {
    "plugins": [
      [
        "expo-build-properties",
        {
          "android": {
            "compileSdkVersion": 37,
            "targetSdkVersion": 36,
            "buildToolsVersion": "37.0.0"
          },
          "ios": {
            "deploymentTarget": "16.4"
          }
        }
      ]
    ]
  }
}
```

## Installation

```sh
npm install expo-libvlc-player
```

### Bare React Native projects

Make sure to [install and configure](https://docs.expo.dev/bare/installing-expo-modules/) the `expo` package.

To enable background playback on Android, declare the media playback foreground service and its permissions in your `AndroidManifest.xml`.

```xml
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />

<application>
  <service
    android:name="expo.modules.libvlcplayer.utils.MediaPlaybackService"
    android:exported="false"
    android:foregroundServiceType="mediaPlayback" />
</application>
```

To enable Picture-in-Picture (PiP) on Android, add the `android:supportsPictureInPicture` attribute to your main activity in your `AndroidManifest.xml`.

```xml
<activity android:name=".MainActivity" android:supportsPictureInPicture="true" />
```

Add the `VLCKit` pod to the Podfile inside your app target. Replace `<version>` with the version found in `ExpoLibVlcPlayer.podspec`.

```ruby
pod 'VLCKit', :podspec => '../node_modules/expo-libvlc-player/ios/Vendor/VLCKit.podspec', :tag => '<version>'
```

To enable background playback or Picture-in-Picture (PiP) on iOS, add the `audio` mode to the `UIBackgroundModes` in your `Info.plist`.

```xml
<key>UIBackgroundModes</key>
<array>
  <string>audio</string>
</array>
```

Add the `NSLocalNetworkUsageDescription` key to your `Info.plist` for sources requiring local network access.

```xml
<key>NSLocalNetworkUsageDescription</key>
<string>Allow $(PRODUCT_NAME) to access your local network</string>
```

### Configure for Android

No additional configuration necessary.

### Configure for iOS

Run `npx pod-install` after installing the npm package.

### Configure for TV

Set the `EXPO_TV` environment variable and run prebuild to apply TV modifications.

```sh
EXPO_TV=1 npx expo prebuild
```

### Configuration in app config

Make sure to add the `expo-libvlc-player` plugin to your app config.

#### Example app.json with config plugin

```json
{
  "expo": {
    "plugins": [
      [
        "expo-libvlc-player",
        {
          "supportsBackgroundPlayback": true,
          "supportsPictureInPicture": true,
          "localNetworkPermission": "Allow $(PRODUCT_NAME) to access your local network"
        }
      ]
    ]
  }
}
```

#### Configurable properties

| Name                         | Description                                                                                                                                                                                                                                                                                                                                                                                                                              | Default                                                |
| ---------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------ |
| `supportsBackgroundPlayback` | A boolean to enable background playback support. If `true`, it declares the media playback foreground service with the `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_MEDIA_PLAYBACK` permissions on Android and adds the `audio` mode to the `UIBackgroundModes` on iOS. If `false`, it removes the service on Android and the mode on iOS unless `supportsPictureInPicture` is `true`. If `undefined`, the configuration is not modified | `undefined`                                            |
| `supportsPictureInPicture`   | A boolean to enable Picture-in-Picture (PiP) support. If `true`, it adds the `android:supportsPictureInPicture` attribute on Android and the `audio` mode to the `UIBackgroundModes` on iOS. If `false`, it removes the attribute on Android and the mode on iOS unless `supportsBackgroundPlayback` is `true`. If `undefined`, the configuration is not modified                                                                        | `undefined`                                            |
| `localNetworkPermission`     | A string to set the `NSLocalNetworkUsageDescription` permission message on iOS. For sources requiring local network access                                                                                                                                                                                                                                                                                                               | `"Allow $(PRODUCT_NAME) to access your local network"` |

## Usage

Create a basic player:

```tsx
import { LibVlcPlayerView } from "expo-libvlc-player";

return <LibVlcPlayerView source={require("./assets/bbb.mp4")} />;
```

Check for Picture-in-Picture (PiP) support:

```tsx
import LibVlcPlayerModule from "expo-libvlc-player";

LibVlcPlayerModule.isPictureInPictureSupported();
```

Trigger the local network privacy alert on iOS:

```tsx
import LibVlcPlayerModule from "expo-libvlc-player";

await LibVlcPlayerModule.triggerNetworkAlert();
```

See the [Example App](example) for additional usage.

### View props

The `LibVlcPlayerView` extends React Native `ViewProps` and accepts the following props:

| Prop               | Description                                                                                                                        | Default     |
| ------------------ | ---------------------------------------------------------------------------------------------------------------------------------- | ----------- |
| `source`           | Sets the source of the media to be played or `null` to release the player. See [`Source`](#source) for more                        |             |
| `metadata`         | Sets the metadata used for background playback controls. Defaults to the media metadata. See [`Metadata`](#metadata) for more      | `undefined` |
| `options`          | Sets the options to initialize the player with. See the [VideoLAN Wiki](https://wiki.videolan.org/VLC_command-line_help/) for more | `[]`        |
| `slaves`           | Sets the player audio and subtitle slaves. See [`Slave`](#slave) for more                                                          | `[]`        |
| `tracks`           | Sets the player audio, video, and subtitle tracks. See [`Tracks`](#tracks) for more                                                | `undefined` |
| `delays`           | Sets the player audio and subtitle delays in milliseconds. See [`Delays`](#delays) for more                                        | `undefined` |
| `scale`            | Sets the player scaling factor                                                                                                     | `0`         |
| `aspectRatio`      | Sets the container aspect ratio. Fallback ratio is required when auto                                                              | `undefined` |
| `fallbackRatio`    | Sets the fallback aspect ratio                                                                                                     | `undefined` |
| `contentFit`       | Sets how the view should be scaled to fit in the container                                                                         | `"contain"` |
| `rate`             | Sets the player playback rate                                                                                                      | `1`         |
| `time`             | Sets the initial player time in milliseconds                                                                                       | `0`         |
| `volume`           | Sets the player volume                                                                                                             | `100`       |
| `mute`             | Sets the player volume to zero when `true`                                                                                         | `false`     |
| `repeat`           | Determines whether the media should repeat once ended                                                                              | `false`     |
| `autoplay`         | Determines whether the media should autoplay once created                                                                          | `true`      |
| `audioMixingMode`  | Determines how the player will interact with other audio in the system                                                             | `"auto"`    |
| `keepScreenAwake`  | Determines whether the player should keep the screen awake during video playback                                                   | `true`      |
| `playInBackground` | Determines whether the player should allow background playback. Config plugin has to be configured for this to work                | `false`     |
| `pictureInPicture` | Determines whether the player should allow Picture-in-Picture (PiP) mode. Config plugin has to be configured for this to work      | `false`     |

#### Callback props

| Prop                      | Description                                                  | Payload                       |
| ------------------------- | ------------------------------------------------------------ | ----------------------------- |
| `onBuffering`             | Called after the `Buffering` player event                    | [`Buffering`](#buffering)     |
| `onPlaying`               | Called after the `Playing` player event                      |                               |
| `onPaused`                | Called after the `Paused` player event                       |                               |
| `onStopped`               | Called after the `Stopped` player event                      |                               |
| `onEncounteredError`      | Called after the `EncounteredError` player event             | [`Error`](#error)             |
| `onTimeChanged`           | Called after the `TimeChanged` player event                  | [`Time`](#time)               |
| `onPositionChanged`       | Called after the `PositionChanged` player event              | [`Position`](#position)       |
| `onSeekableChanged`       | Called after the `SeekableChanged` player event              | [`Seekable`](#seekable)       |
| `onPausableChanged`       | Called after the `PausableChanged` player event              | [`Pausable`](#pausable)       |
| `onLengthChanged`         | Called after the `LengthChanged` player event                | [`Length`](#length)           |
| `onESAdded`               | Called after the `ESAdded` player event                      | [`MediaTracks`](#mediatracks) |
| `onESDeleted`             | Called after the `ESDeleted` player event                    | [`MediaTracks`](#mediatracks) |
| `onESSelected`            | Called after the `ESSelected` player event                   | [`MediaTracks`](#mediatracks) |
| `onRecordChanged`         | Called after the `RecordChanged` player event                | [`Recording`](#recording)     |
| `onSnapshotTaken`         | Called after the `SnapshotTaken` player event                | [`Snapshot`](#snapshot)       |
| `onMetaChanged`           | Called after the `MetaChanged` media event                   | [`Metadata`](#metadata)       |
| `onDialogDisplay`         | Called after a dialog is displayed                           | [`Dialog`](#dialog)           |
| `onDialogProgress`        | Called after a dialog's progress is updated                  | [`Progress`](#progress)       |
| `onDialogCanceled`        | Called after a dialog is canceled                            |                               |
| `onForeground`            | Called after the player enters the foreground                |                               |
| `onBackground`            | Called after the player enters the background                |                               |
| `onPictureInPictureStart` | Called after the player enters Picture-in-Picture (PiP) mode |                               |
| `onPictureInPictureStop`  | Called after the player exits Picture-in-Picture (PiP) mode  |                               |

### View functions

The `LibVlcPlayerViewRef` exposes the following functions:

| Function                  | Parameters                                                                                                                                                                                  | Description                                                                               | Returns         |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------- | --------------- |
| `play()`                  |                                                                                                                                                                                             | Starts playback of the current player                                                     | `Promise<void>` |
| `pause()`                 |                                                                                                                                                                                             | Pauses playback of the current player                                                     | `Promise<void>` |
| `stop()`                  |                                                                                                                                                                                             | Stops playback of the current player                                                      | `Promise<void>` |
| `seek()`                  | <div><code>value: number</code> — Either a time in milliseconds or a position as a fraction</div><div><code>type?: "time" \| "position"</code> — Defaults to time</div>                     | Sets the time or position of the current player                                           | `Promise<void>` |
| `record()`                | `path?: string` — Must be a valid directory or `undefined` to stop recording                                                                                                                | Starts or stops recording the current media                                               | `Promise<void>` |
| `snapshot()`              | `path: string` — Must be a valid directory                                                                                                                                                  | Takes a snapshot of the current media                                                     | `Promise<void>` |
| `postAction()`            | `action: 1 \| 2` — Which dialog action to perform                                                                                                                                           | Posts an answer to a question dialog                                                      | `Promise<void>` |
| `postLogin()`             | <div><code>username: string</code> — Can't be empty</div><div><code>password?: string</code> — Can be empty</div><div><code>store?: boolean</code> — Whether to store the credentials</div> | Posts a username and password to a login dialog                                           | `Promise<void>` |
| `dismiss()`               |                                                                                                                                                                                             | Dismisses the current dialog                                                              | `Promise<void>` |
| `startPictureInPicture()` |                                                                                                                                                                                             | Enters Picture-in-Picture (PiP) mode. Config plugin has to be configured for this to work | `Promise<void>` |
| `stopPictureInPicture()`  |                                                                                                                                                                                             | Exits Picture-in-Picture (PiP) mode on iOS                                                | `Promise<void>` |

### Module functions

The `LibVlcPlayerModule` exposes the following functions:

| Function                        | Description                                                 | Returns         |
| ------------------------------- | ----------------------------------------------------------- | --------------- |
| `isPictureInPictureSupported()` | Checks whether the device supports Picture-in-Picture (PiP) | `boolean`       |
| `triggerNetworkAlert()`         | Attempts to trigger the local network privacy alert on iOS  | `Promise<void>` |

### Module types

#### `Source`

```ts
type Source = string | number | null;
```

#### `Asset`

```ts
type Asset = NonNullable<Source>;
```

#### `Metadata`

```ts
interface Metadata {
  title?: string | null;
  artist?: string | null;
  album?: string | null;
  artworkURL?: Asset | null;
}
```

#### `SlaveType`

```ts
type SlaveType = "audio" | "subtitle";
```

#### `Slave`

```ts
interface Slave {
  type: SlaveType;
  source: Asset;
  selected?: boolean;
}
```

#### `Tracks`

```ts
interface Tracks {
  audio?: number;
  video?: number;
  subtitle?: number;
}
```

#### `Delays`

```ts
interface Delays {
  audio?: number;
  subtitle?: number;
}
```

#### `Buffering`

```ts
interface Buffering {
  value: number;
}
```

#### `Error`

```ts
interface Error {
  message: string;
}
```

#### `Time`

```ts
interface Time {
  value: number;
}
```

#### `Position`

```ts
interface Position {
  value: number;
}
```

#### `Seekable`

```ts
interface Seekable {
  value: boolean;
}
```

#### `Pausable`

```ts
interface Pausable {
  value: boolean;
}
```

#### `Length`

```ts
interface Length {
  value: number;
}
```

#### `AudioTrack`

```ts
interface AudioTrack {
  id: number;
  name: string;
  language: string;
  channels: number;
  selected: boolean;
}
```

#### `VideoTrack`

```ts
interface VideoTrack {
  id: number;
  name: string;
  language: string;
  width: number;
  height: number;
  frameRate: number;
  bitrate: number;
  selected: boolean;
}
```

#### `SubtitleTrack`

```ts
interface SubtitleTrack {
  id: number;
  name: string;
  language: string;
  selected: boolean;
}
```

#### `MediaTracks`

```ts
interface MediaTracks {
  audio: AudioTrack[];
  video: VideoTrack[];
  subtitle: SubtitleTrack[];
}
```

#### `Recording`

```ts
interface Recording {
  path: string | null;
}
```

#### `Snapshot`

```ts
interface Snapshot {
  path: string;
}
```

#### `DialogType`

```ts
type DialogType = "error" | "login" | "question" | "progress";
```

#### `Dialog`

```ts
interface Dialog {
  type: DialogType;
  title: string;
  text: string;
  cancelText: string | null;
  action1Text: string | null;
  action2Text: string | null;
}
```

#### `Progress`

```ts
interface Progress {
  value: number;
}
```

## Contributing

Contributions are always welcome. Please raise any issues or fix them by creating a pull request.

## Development

Install [Ktlint](https://github.com/ktlint/ktlint) and [SwiftFormat](https://github.com/nicklockwood/swiftformat) for linting native code:

```sh
brew install ktlint swiftformat
```

LibVLC might not render properly on emulators or simulators. Please test on a real device.

## Disclaimer

This package is not affiliated with, endorsed by, or officially supported by VideoLAN. The VLC icon is a trademark of VideoLAN and is used here solely to indicate compatibility with these bindings:

- `libvlcjni` for Android / Android TV
- `VLCKit` for iOS / Apple TV

For official VLC products and support, please visit [videolan.org](https://www.videolan.org/).

## Credits

This package is inspired by [react-native-vlc-media-player](https://github.com/razorRun/react-native-vlc-media-player) and [expo-video](https://docs.expo.dev/versions/latest/sdk/video/).

## License

Made available under the MIT license, as found in the [LICENSE](LICENSE) file.
