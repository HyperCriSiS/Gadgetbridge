package nodomain.freeyourgadget.gadgetbridge.service.devices.wearosbridge;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;

import java.util.UUID;

import org.slf4j.LoggerFactory;

import nodomain.freeyourgadget.gadgetbridge.deviceevents.GBDeviceEventBatteryInfo;
import nodomain.freeyourgadget.gadgetbridge.impl.GBDevice;
import nodomain.freeyourgadget.gadgetbridge.service.btle.AbstractBTLEDeviceSupport;
import nodomain.freeyourgadget.gadgetbridge.service.btle.TransactionBuilder;
import nodomain.freeyourgadget.gadgetbridge.service.btle.actions.SetDeviceStateAction;
import nodomain.freeyourgadget.gadgetbridge.service.btle.profiles.battery.BatteryInfoProfile;

public class WearOsBridgeSupport extends AbstractBTLEDeviceSupport {
    public static final UUID BRIDGE_SERVICE = UUID.fromString("cb68aba0-2a7f-4b3b-b95d-97b90c1864d4");

    public WearOsBridgeSupport() {
        super(LoggerFactory.getLogger(WearOsBridgeSupport.class));
        addSupportedService(BRIDGE_SERVICE);
        addSupportedService(BatteryInfoProfile.SERVICE_UUID);
    }

    @Override
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        BluetoothGattCharacteristic battery =
                getCharacteristic(BatteryInfoProfile.UUID_CHARACTERISTIC_BATTERY_LEVEL);
        if (battery != null) {
            builder.read(battery);
        }
        return builder;
    }

    @Override
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (!BatteryInfoProfile.UUID_CHARACTERISTIC_BATTERY_LEVEL.equals(characteristic.getUuid())) {
            return super.onCharacteristicRead(gatt, characteristic, status);
        }
        if (status == BluetoothGatt.GATT_SUCCESS) {
            int level = WearOsBatteryLevel.decode(characteristic.getValue());
            if (level >= 0) {
                GBDeviceEventBatteryInfo event = new GBDeviceEventBatteryInfo();
                event.level = level;
                handleGBDeviceEvent(event);
            }
        }
        return true;
    }
}
