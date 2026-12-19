package nodomain.freeyourgadget.gadgetbridge.devices.wearosbridge;

import androidx.annotation.NonNull;
import nodomain.freeyourgadget.gadgetbridge.R;
import nodomain.freeyourgadget.gadgetbridge.devices.AbstractBLEDeviceCoordinator;
import nodomain.freeyourgadget.gadgetbridge.entities.DaoSession;
import nodomain.freeyourgadget.gadgetbridge.entities.Device;
import nodomain.freeyourgadget.gadgetbridge.impl.GBDevice;
import nodomain.freeyourgadget.gadgetbridge.impl.GBDeviceCandidate;
import nodomain.freeyourgadget.gadgetbridge.service.DeviceSupport;
import nodomain.freeyourgadget.gadgetbridge.service.devices.wearosbridge.WearOsBridgeSupport;

public class WearOsBridgeCoordinator extends AbstractBLEDeviceCoordinator {
    @Override
    public boolean supports(GBDeviceCandidate candidate) {
        return candidate.supportsService(WearOsBridgeSupport.BRIDGE_SERVICE);
    }

    @Override
    public boolean isExperimental() {
        return true;
    }

    @Override
    public int getBondingStyle() {
        return BONDING_STYLE_ASK;
    }

    @Override
    protected void deleteDevice(@NonNull GBDevice gbDevice, @NonNull Device device, @NonNull DaoSession session) {
        // No device-specific data is stored.
    }

    @Override
    public String getManufacturer() {
        return "Gadgetbridge";
    }

    @Override
    @NonNull
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return WearOsBridgeSupport.class;
    }

    @Override
    public int getDeviceNameResource() {
        return R.string.devicetype_wear_os_bridge;
    }
}
