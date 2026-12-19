# Galaxy Watch7 support: feasibility and acceptance tests

## Goal

Use a stock Galaxy Watch7 with Gadgetbridge on GrapheneOS without Galaxy Wearable or the Samsung watch plugin on the phone. A watch app that exchanges data over an existing Galaxy Wearable pairing is a partial integration, not the target.

## First milestone: pair and reconnect

Use a dedicated test watch and phone profile. Do not reset a daily-use watch just to run an experiment. Record the watch model, firmware, Wear OS version, phone build, and permissions. Keep credentials, pairing material, and personally identifying logs out of the repository.

1. Establish a stock setup baseline on the test device. Record the user-visible onboarding and reconnect results.
2. Identify a documented or otherwise legitimately available interface to the stock watch for onboarding, with the normal user confirmation intact. Ordinary Bluetooth bonding is not proof of Wear OS onboarding. If that interface is unavailable, stop before adding an advertised device type.
3. On an isolated test profile with neither Samsung companion package installed, pair a clean Watch7. Confirm setup completes, then reconnect after Bluetooth is toggled and after both devices restart.
4. Only after a real-device pass, add the Gadgetbridge device coordinator and transport implementation. In this GitHub baseline, start at `app/src/main/java/nodomain/freeyourgadget/gadgetbridge/devices/DeviceCoordinator.java` and `app/src/main/java/nodomain/freeyourgadget/gadgetbridge/service/DeviceSupportFactory.java`. Check the current Codeberg tree before developing an upstream patch.

## Feature acceptance after pairing

| Area | Acceptance |
| --- | --- |
| Connection | Paired device reconnects without the Samsung companion; forgetting it works from both sides. |
| Notifications | Deliver and dismiss a test notification; test replies only where exposed. |
| Health | With permission, sync a known test activity; repeat the sync without duplicates. |
| Watch settings | Verify which Wi-Fi and watch-face operations the stock watch exposes; do not silently claim unsupported operations. |
| Privacy | Verify what works offline and disclose any dependency on account or cloud services. |

Google's [Wear OS Data Layer API](https://developer.android.com/training/wearables/data/overview) is suitable for app-to-app communication after pairing; it is not itself an onboarding interface. Samsung's [setup documentation](https://www.samsung.com/de/support/mobile-devices/galaxy-watch-ersteinrichtung/) describes the Galaxy Wearable path. No replacement onboarding interface or device compatibility has been verified here.

## Repository status

This branch is based on the archived GitHub mirror, not current [Codeberg upstream](https://codeberg.org/Freeyourgadget/Gadgetbridge). This document does not register a device or change runtime behavior. No runtime tests have been run.
