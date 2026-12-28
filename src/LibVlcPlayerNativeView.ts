import { requireNativeView } from "expo";
import { type ComponentType } from "react";

import { type LibVlcPlayerNativeViewProps } from "./LibVlcPlayerNativeView.types";

const LibVlcPlayerNativeView: ComponentType<LibVlcPlayerNativeViewProps> =
  requireNativeView("ExpoLibVlcPlayer");

export default LibVlcPlayerNativeView;
