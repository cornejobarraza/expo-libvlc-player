import { requireNativeView } from "expo";
import { type ComponentType, useEffect, useState } from "react";
import { View } from "react-native";

import {
  type LibVlcPlayerViewNativeProps,
  type LibVlcPlayerViewProps,
  type MediaTracks,
  type VideoAspectRatio,
} from "./LibVlcPlayerView.types";
import { convertAspectRatio } from "./utils/aspect";
import { forwardNativeEvent } from "./utils/events";
import { convertPlayerProps } from "./utils/props";
import { usePlayerRef } from "./utils/ref";
import { parseNativeProps } from "./utils/sources";

const CHILDREN_WARNING =
  "<LibVlcPlayerView> does not support children. Render overlays as siblings with absolute positioning";

const NativeView: ComponentType<LibVlcPlayerViewNativeProps> =
  requireNativeView("ExpoLibVlcPlayer");

const LibVlcPlayerView = ({ ref, ...props }: LibVlcPlayerViewProps) => {
  const [fallbackRatio, setFallbackRatio] = useState<VideoAspectRatio>(props.fallbackRatio);
  const [videoRatio, setVideoRatio] = useState<VideoAspectRatio>(undefined);
  const [hasChildren] = useState<boolean>(props.children !== undefined);

  const nativeProps = parseNativeProps(convertPlayerProps(props));
  const nativeRef = usePlayerRef(ref, nativeProps);

  useEffect(() => {
    if (hasChildren) {
      console.warn(CHILDREN_WARNING);
    }
  }, [hasChildren]);

  const handleESSelected = (tracks: MediaTracks) => {
    const videoTrack = tracks.video.find((track) => track.selected);
    const trackRatio = videoTrack ? videoTrack.width / videoTrack.height : 0;
    const validRatio = trackRatio > 0 && trackRatio < Infinity;
    if (validRatio) setVideoRatio(trackRatio);
    props.onESSelected?.(tracks);
  };

  if (props.fallbackRatio !== fallbackRatio) {
    setFallbackRatio(props.fallbackRatio);
    setVideoRatio(undefined);
  }

  const viewRatio =
    props.aspectRatio === "auto" ? (videoRatio ?? props.fallbackRatio) : props.aspectRatio;

  return (
    <View style={[props.style, { aspectRatio: convertAspectRatio(viewRatio), overflow: "hidden" }]}>
      <NativeView
        {...props}
        {...nativeProps}
        ref={nativeRef}
        style={{ width: "100%", height: "100%" }}
        onBuffering={forwardNativeEvent(props.onBuffering)}
        onEncounteredError={forwardNativeEvent(props.onEncounteredError)}
        onTimeChanged={forwardNativeEvent(props.onTimeChanged)}
        onPositionChanged={forwardNativeEvent(props.onPositionChanged)}
        onSeekableChanged={forwardNativeEvent(props.onSeekableChanged)}
        onPausableChanged={forwardNativeEvent(props.onPausableChanged)}
        onLengthChanged={forwardNativeEvent(props.onLengthChanged)}
        onESAdded={forwardNativeEvent(props.onESAdded)}
        onESDeleted={forwardNativeEvent(props.onESDeleted)}
        onESSelected={forwardNativeEvent(handleESSelected)}
        onSnapshotTaken={forwardNativeEvent(props.onSnapshotTaken)}
        onRecordChanged={forwardNativeEvent(props.onRecordChanged)}
        onMetaChanged={forwardNativeEvent(props.onMetaChanged)}
        onDialogDisplay={forwardNativeEvent(props.onDialogDisplay)}
        onDialogProgress={forwardNativeEvent(props.onDialogProgress)}
      />
    </View>
  );
};

export default LibVlcPlayerView;
