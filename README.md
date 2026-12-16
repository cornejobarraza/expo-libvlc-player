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

Previous versions may be supported by configuring the `expo-build-properties` plugin:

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
| `localNetworkPermission`     | A string to set the `NSLocalNetworkUsageDescription` permission message on iOS. Required for sources that need local network access                                                                                                                                                                                                                                                                                                      | `"Allow $(PRODUCT_NAME) to access your local network"` |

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

| Prop               | Description                                                                                                                                          | Default     |
| ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------- | ----------- |
| `ref`              | Allows getting a ref to the component instance. See [View functions](#view-functions) for more                                                       | `undefined` |
| `source`           | Sets the player source. Set to `null` to release the player. See [`Source`](src/LibVlcPlayerView.types.ts) for more                                  |             |
| `metadata`         | Sets the metadata used for background playback controls. Defaults to the media metadata. See [`Metadata`](src/LibVlcPlayerView.types.ts) for more    | `undefined` |
| `options`          | Sets the player initialization options. See the [VideoLAN Wiki](https://wiki.videolan.org/VLC_command-line_help/) for more                           | `[]`        |
| `slaves`           | Sets the player audio and subtitle slaves. See [`Slave`](src/LibVlcPlayerView.types.ts) for more                                                     | `[]`        |
| `tracks`           | Sets the player audio, video, and subtitle tracks. See [`Tracks`](src/LibVlcPlayerView.types.ts) for more                                            | `undefined` |
| `delays`           | Sets the player audio and subtitle delays in milliseconds. See [`Delays`](src/LibVlcPlayerView.types.ts) for more                                    | `undefined` |
| `scale`            | Sets the player scaling factor                                                                                                                       | `0`         |
| `aspectRatio`      | Sets the container aspect ratio. A fallback ratio is required when set to `"auto"`. See [`VideoAspectRatio`](src/LibVlcPlayerView.types.ts) for more | `undefined` |
| `fallbackRatio`    | Sets the fallback aspect ratio. See [`VideoAspectRatio`](src/LibVlcPlayerView.types.ts) for more                                                     | `undefined` |
| `contentFit`       | Sets how the video should be scaled to fit in the container. See [`VideoContentFit`](src/LibVlcPlayerView.types.ts) for more                         | `"contain"` |
| `rate`             | Sets the player playback rate                                                                                                                        | `1`         |
| `startTime`        | Sets the player start time in milliseconds                                                                                                           | `0`         |
| `volume`           | Sets the player volume                                                                                                                               | `100`       |
| `mute`             | Sets the player volume to zero when set to `true`                                                                                                    | `false`     |
| `repeat`           | Determines whether the player should repeat                                                                                                          | `false`     |
| `autoplay`         | Determines whether the player should autoplay                                                                                                        | `true`      |
| `audioMixingMode`  | Determines how the player should interact with other audio. See [`AudioMixingMode`](src/LibVlcPlayerView.types.ts) for more                          | `"auto"`    |
| `keepScreenAwake`  | Determines whether the player should keep the screen awake                                                                                           | `true`      |
| `playInBackground` | Determines whether the player should allow background playback. Config plugin has to be configured for this to work                                  | `false`     |
| `pictureInPicture` | Determines whether the player should allow Picture-in-Picture (PiP) mode. Config plugin has to be configured for this to work                        | `false`     |

#### Callback props

| Prop                      | Description                                                  | Payload                                        |
| ------------------------- | ------------------------------------------------------------ | ---------------------------------------------- |
| `onBuffering`             | Called after the `Buffering` player event                    | [`Buffering`](src/LibVlcPlayerView.types.ts)   |
| `onPlaying`               | Called after the `Playing` player event                      |                                                |
| `onPaused`                | Called after the `Paused` player event                       |                                                |
| `onStopped`               | Called after the `Stopped` player event                      |                                                |
| `onEncounteredError`      | Called after the `EncounteredError` player event             | [`Error`](src/LibVlcPlayerView.types.ts)       |
| `onTimeChanged`           | Called after the `TimeChanged` player event                  | [`Time`](src/LibVlcPlayerView.types.ts)        |
| `onPositionChanged`       | Called after the `PositionChanged` player event              | [`Position`](src/LibVlcPlayerView.types.ts)    |
| `onSeekableChanged`       | Called after the `SeekableChanged` player event              | [`Seekable`](src/LibVlcPlayerView.types.ts)    |
| `onPausableChanged`       | Called after the `PausableChanged` player event              | [`Pausable`](src/LibVlcPlayerView.types.ts)    |
| `onLengthChanged`         | Called after the `LengthChanged` player event                | [`Length`](src/LibVlcPlayerView.types.ts)      |
| `onESAdded`               | Called after the `ESAdded` player event                      | [`MediaTracks`](src/LibVlcPlayerView.types.ts) |
| `onESDeleted`             | Called after the `ESDeleted` player event                    | [`MediaTracks`](src/LibVlcPlayerView.types.ts) |
| `onESSelected`            | Called after the `ESSelected` player event                   | [`MediaTracks`](src/LibVlcPlayerView.types.ts) |
| `onSnapshotTaken`         | Called after the `SnapshotTaken` player event                | [`Snapshot`](src/LibVlcPlayerView.types.ts)    |
| `onRecordChanged`         | Called after the `RecordChanged` player event                | [`Recording`](src/LibVlcPlayerView.types.ts)   |
| `onMetaChanged`           | Called after the `MetaChanged` media event                   | [`Metadata`](src/LibVlcPlayerView.types.ts)    |
| `onDialogDisplay`         | Called after a dialog is displayed                           | [`Dialog`](src/LibVlcPlayerView.types.ts)      |
| `onDialogProgress`        | Called after a dialog's progress is updated                  | [`Progress`](src/LibVlcPlayerView.types.ts)    |
| `onDialogCanceled`        | Called after a dialog is canceled                            |                                                |
| `onForeground`            | Called after the player enters the foreground                |                                                |
| `onBackground`            | Called after the player enters the background                |                                                |
| `onPictureInPictureStart` | Called after the player enters Picture-in-Picture (PiP) mode |                                                |
| `onPictureInPictureStop`  | Called after the player exits Picture-in-Picture (PiP) mode  |                                                |

### View functions

The `LibVlcPlayerViewRef` exposes the following functions:

| Function                  | Parameters                                                                                                                                                                                  | Description                                                                               | Returns         |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------- | --------------- |
| `play()`                  |                                                                                                                                                                                             | Starts playback of the current player                                                     | `Promise<void>` |
| `pause()`                 |                                                                                                                                                                                             | Pauses playback of the current player                                                     | `Promise<void>` |
| `stop()`                  |                                                                                                                                                                                             | Stops playback of the current player                                                      | `Promise<void>` |
| `setTime()`               | `time: number` — Must be a time in milliseconds                                                                                                                                             | Sets the time of the current player                                                       | `Promise<void>` |
| `setPosition()`           | `position: number` — Must be a position from `0` to `1`                                                                                                                                     | Sets the position of the current player                                                   | `Promise<void>` |
| `takeSnapshot()`          | `path: string` — Must be a valid directory                                                                                                                                                  | Takes a snapshot of the current media                                                     | `Promise<void>` |
| `startRecording()`        | `path: string` — Must be a valid directory                                                                                                                                                  | Starts recording the current media                                                        | `Promise<void>` |
| `stopRecording()`         |                                                                                                                                                                                             | Stops recording the current media                                                         | `Promise<void>` |
| `postAction()`            | <code>action: <a href="src/LibVlcPlayerView.types.ts">DialogAction</a></code> — Which dialog action to perform                                                                              | Posts an answer to a question dialog                                                      | `Promise<void>` |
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
