import { forwardNativeEvent } from "../events";

const NATIVE_PROPS = { target: 1, timeStamp: 2 };

describe(forwardNativeEvent, () => {
  it("strips target and timeStamp and keeps the rest of the event", () => {
    const listener = jest.fn();

    const metadata = { title: "Big Buck Bunny", artist: null, album: null, artworkURL: null };

    forwardNativeEvent(listener)({ nativeEvent: { ...NATIVE_PROPS, ...metadata } });

    expect(listener).toHaveBeenCalledWith(metadata);
  });

  it("calls the listener with an empty object for events without a payload", () => {
    const listener = jest.fn();

    forwardNativeEvent(listener)({ nativeEvent: { ...NATIVE_PROPS } });

    expect(listener).toHaveBeenCalledWith({});
  });

  it("does nothing without a listener", () => {
    expect(() => {
      forwardNativeEvent<{ value: number }>()({ nativeEvent: { ...NATIVE_PROPS, value: 0.5 } });
    }).not.toThrow();
  });
});
