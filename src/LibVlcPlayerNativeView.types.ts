import { type Ref } from "react";
import { type ViewProps } from "react-native";

import {
  type Buffering,
  type Dialog,
  type Error,
  type Length,
  type LibVlcPlayerViewRef,
  type MediaTracks,
  type Metadata,
  type Pausable,
  type PlayerProps,
  type Position,
  type Progress,
  type Recording,
  type Seekable,
  type Snapshot,
  type Time,
} from "./LibVlcPlayerView.types";

export interface NativeEventProps {
  target: number;
  timeStamp: number;
}

export interface NativeEvent<T> {
  nativeEvent: T & NativeEventProps;
}

export type LibVlcPlayerNativeViewRef = LibVlcPlayerViewRef & {
  readonly update: (props: PlayerProps) => Promise<void>;
};

export type LibVlcPlayerNativeViewProps = ViewProps &
  Partial<PlayerProps> & {
    ref?: Ref<LibVlcPlayerNativeViewRef>;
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
