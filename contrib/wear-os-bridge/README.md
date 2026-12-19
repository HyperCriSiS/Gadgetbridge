# Experimental Wear OS battery bridge

An opt-in proof of concept for an already set up Galaxy Watch7. A small watch app
advertises its own BLE service and offers the standard Battery Level read over
an encrypted, normally bonded Bluetooth connection. The matching experimental
Gadgetbridge device type displays the reading when it initializes. The bridge
uses no Samsung or Google Play APIs at runtime, does not transmit health data,
and has no internet permission. It runs only while its activity is visible.

This is not a replacement for watch onboarding, notification forwarding, health
sync, Wi-Fi setup, or watch-face management. Stock Watch7 BLE peripheral
behavior, address stability, and coexistence with the existing bond have not
been verified. No watch reset or change to the existing system pairing is needed
for the initial attempt.

## Build and test

With JDK 17+ and Android SDK 34 available, run from the repository root:

```sh
./gradlew :app:assembleMainlineWatchbridge :app:testMainlineWatchbridgeUnitTest --tests '*WearOsBatteryLevelTest'
./gradlew -p contrib/wear-os-bridge :app:assembleDebug
```

The phone build uses a different application ID (suffix `.watchbridge`), so
it can be tested beside the existing Gadgetbridge. Do not remove your existing
Galaxy Wearable or Gadgetbridge installation for this prototype. If Android
proposes forgetting or replacing an existing system pairing, cancel rather than
accepting that prompt.

1. Install the companion APK on an already set up watch using standard Android
   development tooling and the separate prototype build on a test phone/profile.
2. Open **GB Battery Bridge** on the watch, tap **Start**, accept the Bluetooth
   permissions, then tap **Start** again. Keep the screen on the bridge.
3. In the Gadgetbridge test build, scan for devices. Select **Wear OS Battery
   Bridge (experimental)**. Use the existing system bond if visible or confirm
   the normal OS bonding prompt on test hardware.
4. Compare the displayed charge with the watch's Settings battery reading.
   Disconnect and reconnect to trigger another read. Stop the watch app and
   verify that it no longer offers the bridge.
5. If no device appears, check whether advertising started and whether the
   scanner reported the bridge UUID. If it appears but no reading is returned,
   distinguish GATT discovery/read errors from a missing bond. Do not disable
   link encryption to make the experiment pass.

Use dedicated hardware before testing removal of a device in Android Bluetooth
settings; a system bond can be shared with Samsung's companion.
