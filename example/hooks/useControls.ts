import { useEffect, useRef, useState } from "react";

const HIDE_DELAY = 3_000;

export function useControls() {
  const [visible, setVisible] = useState<boolean>(false);

  const timeoutRef = useRef<number>(undefined);

  useEffect(() => {
    return () => {
      clearTimeout(timeoutRef.current);
    };
  }, []);

  const show = () => {
    clearTimeout(timeoutRef.current);
    setVisible(true);
    timeoutRef.current = setTimeout(hide, HIDE_DELAY);
  };

  const hide = () => {
    clearTimeout(timeoutRef.current);
    setVisible(false);
  };

  const toggle = () => {
    if (visible) {
      hide();
    } else {
      show();
    }
  };

  return { visible, show, toggle };
}
