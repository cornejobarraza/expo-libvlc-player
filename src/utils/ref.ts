import { useLayoutEffect, useImperativeHandle, useRef, type Ref } from "react";

import { type LibVlcPlayerNativeViewRef } from "../LibVlcPlayerNativeView.types";
import { type LibVlcPlayerViewRef, type PlayerProps } from "../LibVlcPlayerView.types";

type PlayerRef = Ref<LibVlcPlayerViewRef> | undefined;

export function usePlayerRef(ref: PlayerRef, props: PlayerProps) {
  const nativeRef = useRef<LibVlcPlayerNativeViewRef>(null);

  useImperativeHandle(
    ref,
    (): LibVlcPlayerViewRef => ({
      play: async () => nativeRef.current?.play(),
      pause: async () => nativeRef.current?.pause(),
      stop: async () => nativeRef.current?.stop(),
      setTime: async (time) => nativeRef.current?.setTime(time),
      setPosition: async (position) => nativeRef.current?.setPosition(position),
      takeSnapshot: async (path) => nativeRef.current?.takeSnapshot(path),
      startRecording: async (path) => nativeRef.current?.startRecording(path),
      stopRecording: async () => nativeRef.current?.stopRecording(),
      postAction: async (action) => nativeRef.current?.postAction(action),
      postLogin: async (username, password, store) =>
        nativeRef.current?.postLogin(username, password, store),
      dismiss: async () => nativeRef.current?.dismiss(),
      startPictureInPicture: async () => nativeRef.current?.startPictureInPicture(),
      stopPictureInPicture: async () => nativeRef.current?.stopPictureInPicture(),
    }),
    []
  );

  useLayoutEffect(() => {
    nativeRef.current?.update(props)?.catch(() => {});
  }, [JSON.stringify(props)]);

  return nativeRef;
}
