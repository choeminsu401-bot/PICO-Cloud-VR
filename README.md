# PICO Cloud VR

An Android companion app prototype for configuring and testing a network connection to a Windows VR host for PICO 4 workflows.

## Current status

This early prototype provides:
- A screen to enter a Windows host IP address and port.
- Local saving of host settings on the Android device.
- A TCP connectivity test to the configured host.

It does **not** create a cloud PC, provide a GPU, run Windows, launch SteamVR, or replace PICO Connect / ALVR. A compatible Windows VR host with a suitable GPU and supported headset streaming software is still required. A normal Android phone cannot run full SteamVR by itself.

## Build

Open this project in Android Studio and let Gradle sync. Build the `app` configuration to create the APK.

- Package: `com.picocloudvr`
- Minimum Android version: Android 8.0 (API 26)

## Network test

Enter the host address and the TCP port of a service that is actually listening. The test only checks whether a TCP connection can be established; it does not verify VR streaming compatibility.

## Planned work

1. Host discovery and connection profiles.
2. Investigate supported streaming clients and PICO 4 compatibility.
3. Add streaming integration only after selecting a compatible host/server protocol.

## Privacy

The app stores the host and port locally using Android preferences. Do not enter passwords, access tokens, or other secrets into this prototype.
