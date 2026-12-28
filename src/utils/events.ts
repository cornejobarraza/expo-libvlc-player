import { type NativeEvent } from "../LibVlcPlayerNativeView.types";

export function forwardNativeEvent<T>(listener?: (event: T) => void) {
  return (event: NativeEvent<T>) => {
    const { target, timeStamp, ...nativeEvent } = event.nativeEvent;
    listener?.(nativeEvent as T);
  };
}
