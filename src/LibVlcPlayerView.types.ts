import { type Ref } from "react";
import { type ViewProps } from "react-native";

export type Source = string | number | null;

export type Asset = NonNullable<Source>;

export interface Metadata {
  title?: string | null;
  artist?: string | null;
  album?: string | null;
  artworkURL?: Asset | null;
}

export type SlaveType = "audio" | "subtitle";

export interface Slave {
  type: SlaveType;
  source: Asset;
  selected?: boolean;
}

export interface Tracks {
  /**
   * Track ID or `-1` to disable
   */
  audio?: number;
  /**
   * Track ID or `-1` to disable
   */
  video?: number;
  /**
   * Track ID or `-1` to disable
   */
  subtitle?: number;
}

export interface Delays {
  /**
   * Value in milliseconds.
   */
  audio?: number;
  /**
   * Value in milliseconds.
   */
  subtitle?: number;
}

/**
 * - `contain`: the video maintains its aspect ratio and fits inside the container, with possible letterboxing/pillarboxing.
 * - `cover`: the video maintains its aspect ratio and covers the entire container, potentially cropping some portions.
 * - `fill`: the video stretches/squeezes to completely fill the container, potentially causing distortion.
 */
export type VideoContentFit = "contain" | "cover" | "fill";

/**
 * - `mixWithOthers`: the player will mix its audio output with other apps.
 * - `duckOthers`: the player will lower the volume of other apps if any of the active players is outputting audio.
 * - `doNotMix`: the player will pause playback in other apps, even when it is muted.
 * - `auto`: the player will allow other apps to keep playing audio only when it is muted.
 */
export type AudioMixingMode = "mixWithOthers" | "duckOthers" | "doNotMix" | "auto";

export type VideoAspectRatio = `${number}:${number}` | `${number}/${number}` | number | undefined;

export interface Buffering {
  /**
   * Value from `0` to `1`.
   */
  value: number;
}

export interface Error {
  message: string;
}

export interface Time {
  /**
   * Value in milliseconds.
   */
  value: number;
}

export interface Position {
  /**
   * Value from `0` to `1`.
   */
  value: number;
}

export interface Seekable {
  value: boolean;
}

export interface Pausable {
  value: boolean;
}

export interface Length {
  /**
   * Value in milliseconds.
   */
  value: number;
}

export interface AudioTrack {
  id: number;
  name: string;
  /**
   * Language code or `"und"` when undetermined.
   */
  language: string;
  channels: number;
  selected: boolean;
}

export interface VideoTrack {
  id: number;
  name: string;
  /**
   * Language code or `"und"` when undetermined.
   */
  language: string;
  /**
   * Displayed width in pixels.
   */
  width: number;
  /**
   * Displayed height in pixels.
   */
  height: number;
  frameRate: number;
  /**
   * Value in bits per second.
   */
  bitrate: number;
  selected: boolean;
}

export interface SubtitleTrack {
  id: number;
  name: string;
  /**
   * Language code or `"und"` when undetermined.
   */
  language: string;
  selected: boolean;
}

export interface MediaTracks {
  audio: AudioTrack[];
  video: VideoTrack[];
  subtitle: SubtitleTrack[];
}

export interface Snapshot {
  /**
   * Path of the file.
   */
  path: string;
}

export interface Recording {
  /**
   * Path of the file or `null` when recording.
   */
  path: string | null;
}

export type DialogType = "error" | "login" | "question" | "progress";

export type DialogAction = 1 | 2;

export interface Dialog {
  type: DialogType;
  title: string;
  text: string;
  cancelText: string | null;
  action1Text: string | null;
  action2Text: string | null;
}

export interface Progress {
  /**
   * Value from `0` to `1`.
   */
  value: number;
}

type AspectRatioProps =
  | {
      /**
       * Sets the container aspect ratio.
       */
      aspectRatio: "auto";
      /**
       * Sets the fallback aspect ratio.
       */
      fallbackRatio: VideoAspectRatio;
    }
  | {
      /**
       * Sets the container aspect ratio. A fallback ratio is required when set to `"auto"`.
       *
       * @default undefined
       */
      aspectRatio?: VideoAspectRatio;
      /**
       * Sets the fallback aspect ratio.
       *
       * @default undefined
       */
      fallbackRatio?: never;
    };

export type LibVlcPlayerViewRef = {
  /**
   * Starts playback of the current player.
   *
   * @returns A promise which resolves to `void`
   */
  readonly play: () => Promise<void>;
  /**
   * Pauses playback of the current player.
   *
   * @returns A promise which resolves to `void`
   */
  readonly pause: () => Promise<void>;
  /**
   * Stops playback of the current player.
   *
   * @returns A promise which resolves to `void`
   */
  readonly stop: () => Promise<void>;
  /**
   * Sets the time of the current player.
   *
   * @param time - Must be a time in milliseconds
   *
   * @returns A promise which resolves to `void`
   */
  readonly setTime: (time: number) => Promise<void>;
  /**
   * Sets the position of the current player.
   *
   * @param position - Must be a position from `0` to `1`
   *
   * @returns A promise which resolves to `void`
   */
  readonly setPosition: (position: number) => Promise<void>;
  /**
   * Takes a snapshot of the current media.
   *
   * @param path - Must be a valid directory
   *
   * @returns A promise which resolves to `void`
   */
  readonly takeSnapshot: (path: string) => Promise<void>;
  /**
   * Starts recording the current media.
   *
   * @param path - Must be a valid directory
   *
   * @returns A promise which resolves to `void`
   */
  readonly startRecording: (path: string) => Promise<void>;
  /**
   * Stops recording the current media.
   *
   * @returns A promise which resolves to `void`
   */
  readonly stopRecording: () => Promise<void>;
  /**
   * Posts an answer to a question dialog.
   *
   * @param action - Which dialog action to perform
   *
   * @returns A promise which resolves to `void`
   */
  readonly postAction: (action: DialogAction) => Promise<void>;
  /**
   * Posts a username and password to a login dialog.
   *
   * @param username - Can't be empty
   * @param password - Can be empty
   * @param store - Whether to store the credentials
   *
   * @returns A promise which resolves to `void`
   */
  readonly postLogin: (username: string, password?: string, store?: boolean) => Promise<void>;
  /**
   * Dismisses the current dialog.
   *
   * @returns A promise which resolves to `void`
   */
  readonly dismiss: () => Promise<void>;
  /**
   * Enters Picture-in-Picture (PiP) mode.
   *
   * @returns A promise which resolves to `void`
   */
  readonly startPictureInPicture: () => Promise<void>;
  /**
   * Exits Picture-in-Picture (PiP) mode.
   *
   * @returns A promise which resolves to `void`
   *
   * @platform ios
   */
  readonly stopPictureInPicture: () => Promise<void>;
};

export interface PlayerProps {
  /**
   * Sets the player source. Set to `null` to release the player.
   */
  source: Source;
  /**
   * Sets the metadata used for background playback controls. Defaults to the media metadata.
   *
   * @default undefined
   */
  metadata?: Metadata;
  /**
   * Sets the player initialization options.
   *
   * @see {@link https://wiki.videolan.org/VLC_command-line_help/ VideoLAN Wiki}
   *
   * @example
   *
   * ```tsx
   * <LibVlcPlayerView
   *   {...props}
   *   options={["--network-caching=1000"]}
   * />
   * ```
   *
   * @default []
   */
  options?: string[];
  /**
   * Sets the player audio and subtitle slaves.
   *
   * @example
   *
   * ```tsx
   * <LibVlcPlayerView
   *   {...props}
   *   slaves={[
   *     {
   *       type: "subtitle",
   *       source: "file://path/to/subtitle.srt",
   *       selected: true,
   *     },
   *   ]}
   * />
   * ```
   *
   * @default []
   */
  slaves?: Slave[];
  /**
   * Sets the player audio, video, and subtitle tracks.
   *
   * @example
   *
   * ```tsx
   * <LibVlcPlayerView
   *   {...props}
   *   tracks={{
   *     audio: -1,
   *     video: 1,
   *     subtitle: 1,
   *   }}
   * />
   * ```
   *
   * @default undefined
   */
  tracks?: Tracks;
  /**
   * Sets the player audio and subtitle delays in milliseconds.
   *
   * @example
   *
   * ```tsx
   * <LibVlcPlayerView
   *   {...props}
   *   delays={{
   *     audio: 500,
   *     subtitle: 1_000,
   *   }}
   * />
   * ```
   *
   * @default undefined
   */
  delays?: Delays;
  /**
   * Sets the player scaling factor.
   *
   * @default 0
   */
  scale?: number;
  /**
   * Sets how the video should be scaled to fit in the container.
   *
   * @default "contain"
   */
  contentFit?: VideoContentFit;
  /**
   * Sets the player playback rate.
   *
   * @default 1
   */
  rate?: number;
  /**
   * Sets the player start time in milliseconds.
   *
   * @default 0
   */
  startTime?: number;
  /**
   * Sets the player volume.
   *
   * @default 100
   */
  volume?: number;
  /**
   * Sets the player volume to zero when set to `true`.
   *
   * @default false
   */
  mute?: boolean;
  /**
   * Determines whether the player should repeat.
   *
   * @default false
   */
  repeat?: boolean;
  /**
   * Determines whether the player should autoplay.
   *
   * @default true
   */
  autoplay?: boolean;
  /**
   * Determines how the player should interact with other audio.
   *
   * @default "auto"
   */
  audioMixingMode?: AudioMixingMode;
  /**
   * Determines whether the player should keep the screen awake.
   *
   * @default true
   */
  keepScreenAwake?: boolean;
  /**
   * Determines whether the player should allow background playback.
   *
   * @note Config plugin has to be configured for this to work.
   *
   * @default false
   */
  playInBackground?: boolean;
  /**
   * Determines whether the player should allow Picture-in-Picture (PiP) mode.
   *
   * @note Config plugin has to be configured for this to work.
   *
   * @default false
   */
  pictureInPicture?: boolean;
}

export type LibVlcPlayerViewProps = ViewProps &
  AspectRatioProps &
  PlayerProps & {
    /**
     * Allows getting a ref to the component instance.
     *
     * @see {@link https://react.dev/learn/referencing-values-with-refs#refs-and-the-dom React Docs}
     */
    ref?: Ref<LibVlcPlayerViewRef>;
    /**
     * Called after the `Buffering` player event.
     */
    onBuffering?: (event: Buffering) => void;
    /**
     * Called after the `Playing` player event.
     */
    onPlaying?: () => void;
    /**
     * Called after the `Paused` player event.
     */
    onPaused?: () => void;
    /**
     * Called after the `Stopped` player event.
     */
    onStopped?: () => void;
    /**
     * Called after the `EncounteredError` player event.
     */
    onEncounteredError?: (event: Error) => void;
    /**
     * Called after the `TimeChanged` player event.
     */
    onTimeChanged?: (event: Time) => void;
    /**
     * Called after the `PositionChanged` player event.
     */
    onPositionChanged?: (event: Position) => void;
    /**
     * Called after the `SeekableChanged` player event.
     */
    onSeekableChanged?: (event: Seekable) => void;
    /**
     * Called after the `PausableChanged` player event.
     */
    onPausableChanged?: (event: Pausable) => void;
    /**
     * Called after the `LengthChanged` player event.
     */
    onLengthChanged?: (event: Length) => void;
    /**
     * Called after the `ESAdded` player event.
     */
    onESAdded?: (event: MediaTracks) => void;
    /**
     * Called after the `ESDeleted` player event.
     */
    onESDeleted?: (event: MediaTracks) => void;
    /**
     * Called after the `ESSelected` player event.
     */
    onESSelected?: (event: MediaTracks) => void;
    /**
     * Called after the `SnapshotTaken` player event.
     */
    onSnapshotTaken?: (event: Snapshot) => void;
    /**
     * Called after the `RecordChanged` player event.
     */
    onRecordChanged?: (event: Recording) => void;
    /**
     * Called after the `MetaChanged` media event.
     */
    onMetaChanged?: (event: Metadata) => void;
    /**
     * Called after a dialog is displayed.
     */
    onDialogDisplay?: (event: Dialog) => void;
    /**
     * Called after a dialog's progress is updated.
     */
    onDialogProgress?: (event: Progress) => void;
    /**
     * Called after a dialog is canceled.
     */
    onDialogCanceled?: () => void;
    /**
     * Called after the player enters the foreground.
     */
    onForeground?: () => void;
    /**
     * Called after the player enters the background.
     */
    onBackground?: () => void;
    /**
     * Called after the player enters Picture-in-Picture (PiP) mode.
     */
    onPictureInPictureStart?: () => void;
    /**
     * Called after the player exits Picture-in-Picture (PiP) mode.
     */
    onPictureInPictureStop?: () => void;
  };

export interface NativeEventProps {
  target: number;
  timeStamp: number;
}

export interface NativeEvent<T> {
  nativeEvent: T & NativeEventProps;
}

/**
 * @hidden
 */
export interface LibVlcPlayerViewRefUpdate {
  readonly update: (props: PlayerProps) => Promise<void>;
}

/**
 * @hidden
 */
export type LibVlcPlayerViewNativeRef = LibVlcPlayerViewRef & LibVlcPlayerViewRefUpdate;

/**
 * @hidden
 */
export type LibVlcPlayerViewNativeProps = ViewProps &
  Partial<PlayerProps> & {
    ref?: Ref<LibVlcPlayerViewNativeRef>;
    onBuffering?: (event: NativeEvent<Buffering>) => void;
    onPlaying?: () => void;
    onPaused?: () => void;
    onStopped?: () => void;
    onEncounteredError?: (event: NativeEvent<Error>) => void;
    onTimeChanged?: (event: NativeEvent<Time>) => void;
    onPositionChanged?: (event: NativeEvent<Position>) => void;
    onSeekableChanged?: (event: NativeEvent<Seekable>) => void;
    onPausableChanged?: (event: NativeEvent<Pausable>) => void;
    onLengthChanged?: (event: NativeEvent<Length>) => void;
    onESAdded?: (event: NativeEvent<MediaTracks>) => void;
    onESDeleted?: (event: NativeEvent<MediaTracks>) => void;
    onESSelected?: (event: NativeEvent<MediaTracks>) => void;
    onSnapshotTaken?: (event: NativeEvent<Snapshot>) => void;
    onRecordChanged?: (event: NativeEvent<Recording>) => void;
    onMetaChanged?: (event: NativeEvent<Metadata>) => void;
    onDialogDisplay?: (event: NativeEvent<Dialog>) => void;
    onDialogProgress?: (event: NativeEvent<Progress>) => void;
    onDialogCanceled?: () => void;
    onForeground?: () => void;
    onBackground?: () => void;
    onPictureInPictureStart?: () => void;
    onPictureInPictureStop?: () => void;
  };
