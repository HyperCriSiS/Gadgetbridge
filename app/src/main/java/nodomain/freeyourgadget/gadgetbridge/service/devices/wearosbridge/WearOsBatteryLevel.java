package nodomain.freeyourgadget.gadgetbridge.service.devices.wearosbridge;

/** Decodes the one-byte Battery Level characteristic defined by the BLE Battery Service. */
final class WearOsBatteryLevel {
    private WearOsBatteryLevel() {
    }

    static int decode(byte[] value) {
        if (value == null || value.length != 1) {
            return -1;
        }
        int level = value[0] & 0xff;
        return level <= 100 ? level : -1;
    }
}
