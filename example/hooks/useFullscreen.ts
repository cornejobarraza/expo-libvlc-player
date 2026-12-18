import {
  addOrientationChangeListener,
  getOrientationAsync,
  Orientation,
} from "expo-screen-orientation";
import { useEffect, useState } from "react";

export function useFullscreen() {
  const [orientation, setOrientation] = useState<Orientation>(Orientation.UNKNOWN);

  useEffect(() => {
    getOrientationAsync()
      .then((orientation) => setOrientation(orientation))
      .catch(() => setOrientation(Orientation.UNKNOWN));

    const subscription = addOrientationChangeListener(({ orientationInfo: { orientation } }) =>
      setOrientation(orientation)
    );

    return () => {
      subscription.remove();
    };
  }, []);

  return orientation === Orientation.LANDSCAPE_LEFT || orientation === Orientation.LANDSCAPE_RIGHT;
}
