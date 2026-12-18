import { useEffect, useState } from "react";

const DEFAULT_TIMEOUT = 5_000;

export function useBoolean(value: boolean) {
  const [bool, setBool] = useState<boolean>(value);

  useEffect(() => {
    const handler = () => setBool((prev) => (prev ? false : prev));
    const timeout = setTimeout(handler, DEFAULT_TIMEOUT);
    return () => clearTimeout(timeout);
  }, [bool]);

  return [bool, setBool] as const;
}
