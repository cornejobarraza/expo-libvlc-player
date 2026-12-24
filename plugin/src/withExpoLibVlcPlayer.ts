import {
  AndroidConfig,
  CodeGenerator,
  IOSConfig,
  withAndroidManifest,
  withInfoPlist,
  withPodfile,
  type ConfigPlugin,
} from "expo/config-plugins";

import { getPodLine } from "./utils/podfile";

export interface WithExpoLibVlcPlayerProps {
  /**
   * A boolean to enable background playback support.
   *
   * @default undefined
   */
  supportsBackgroundPlayback?: boolean;
  /**
   * A boolean to enable Picture-in-Picture (PiP) support.
   *
   * @default undefined
   */
  supportsPictureInPicture?: boolean;
  /**
   * A string to set the `NSLocalNetworkUsageDescription` permission message.
   *
   * @note Required for sources that need local network access.
   *
   * @default "Allow $(PRODUCT_NAME) to access your local network"
   *
   * @platform ios
   */
  localNetworkPermission?: string;
}

const PLAYBACK_SERVICE_NAME = "expo.modules.libvlcplayer.utils.MediaPlaybackService";
const PLAYBACK_SERVICE_PERMISSIONS = [
  "android.permission.FOREGROUND_SERVICE",
  "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK",
];
const AUDIO_BACKGROUND_MODE = "audio";
const PIP_MANIFEST_ATTRIBUTE = "android:supportsPictureInPicture";
const LOCAL_NETWORK_USAGE = "Allow $(PRODUCT_NAME) to access your local network";
const EXPO_MODULE_TAG = "expo-libvlc-player";

const withExpoLibVlcPlayer: ConfigPlugin<WithExpoLibVlcPlayerProps> = (
  config,
  { supportsBackgroundPlayback, supportsPictureInPicture, localNetworkPermission } = {}
) => {
  withAndroidManifest(config, (config) => {
    if (typeof supportsBackgroundPlayback === "boolean") {
      const application = AndroidConfig.Manifest.getMainApplicationOrThrow(config.modResults);
      const services = (application.service ?? []).filter(
        (service) => service.$["android:name"] !== PLAYBACK_SERVICE_NAME
      );

      if (supportsBackgroundPlayback) {
        AndroidConfig.Permissions.ensurePermissions(
          config.modResults,
          PLAYBACK_SERVICE_PERMISSIONS
        );

        application.service = [
          ...services,
          {
            $: {
              "android:name": PLAYBACK_SERVICE_NAME,
              "android:exported": "false",
              "android:foregroundServiceType": "mediaPlayback",
            },
          },
        ];
      } else {
        application.service = services;
      }
    }

    if (typeof supportsPictureInPicture === "boolean") {
      const activity = AndroidConfig.Manifest.getMainActivityOrThrow(config.modResults);

      if (supportsPictureInPicture) {
        activity.$[PIP_MANIFEST_ATTRIBUTE] = "true";
      } else {
        Reflect.deleteProperty(activity.$, PIP_MANIFEST_ATTRIBUTE);
      }
    }

    return config;
  });

  withInfoPlist(config, (config) => {
    if (
      typeof supportsBackgroundPlayback === "boolean" ||
      typeof supportsPictureInPicture === "boolean"
    ) {
      const backgroundModes = config.modResults.UIBackgroundModes ?? [];
      const filteredModes = backgroundModes.filter((mode) => mode !== AUDIO_BACKGROUND_MODE);

      if (supportsBackgroundPlayback || supportsPictureInPicture) {
        config.modResults.UIBackgroundModes = [...filteredModes, AUDIO_BACKGROUND_MODE];
      } else {
        config.modResults.UIBackgroundModes = filteredModes;
      }
    }

    return config;
  });

  IOSConfig.Permissions.createPermissionsPlugin({
    NSLocalNetworkUsageDescription: LOCAL_NETWORK_USAGE,
  })(config, {
    NSLocalNetworkUsageDescription: localNetworkPermission,
  });

  withPodfile(config, (config) => {
    const podLine = getPodLine(config.modRequest.platformProjectRoot);

    config.modResults.contents = CodeGenerator.mergeContents({
      tag: EXPO_MODULE_TAG,
      src: config.modResults.contents,
      newSrc: podLine,
      anchor: /^\s*use_expo_modules!/,
      offset: 1,
      comment: "#",
    }).contents;

    return config;
  });

  return config;
};

export default withExpoLibVlcPlayer;
