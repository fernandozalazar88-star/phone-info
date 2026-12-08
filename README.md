# Phone Info

A one-screen Android summary of the current device. Version 1.0.
No permissions requested; works fully offline.

## Shows

- Device identity
- Android version and API level
- Screen resolution and density
- Battery level and charging status
- Storage total/free and RAM

One **Refresh** button re-reads battery, storage, and RAM.

## Tech

Native Java (framework APIs only), single screen.

## Build

Requires JDK 17 and the Android SDK (platform 35, build-tools 35.0.0).

```sh
cd android && ./build-apk.sh
```

No Gradle and no AndroidX: Java is compiled against the Android framework
APIs only, then packaged with `aapt2` / `d8` / `apksigner`. If no local
debug keystore exists, the script generates one automatically.

Personal sideload build (debug-signed for your own devices) — not a
Play Store release.
