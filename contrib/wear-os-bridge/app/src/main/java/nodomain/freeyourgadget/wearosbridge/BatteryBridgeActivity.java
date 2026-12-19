package nodomain.freeyourgadget.wearosbridge;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattServer;
import android.bluetooth.BluetoothGattServerCallback;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.AdvertiseCallback;
import android.bluetooth.le.AdvertiseData;
import android.bluetooth.le.AdvertiseSettings;
import android.bluetooth.le.BluetoothLeAdvertiser;
import android.content.pm.PackageManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.ParcelUuid;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.UUID;

/** An opt-in, foreground-only battery endpoint; no Samsung APIs or account access. */
public final class BatteryBridgeActivity extends Activity {
    private static final UUID BRIDGE = UUID.fromString("cb68aba0-2a7f-4b3b-b95d-97b90c1864d4");
    private static final UUID BATTERY = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb");
    private static final UUID LEVEL = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb");
    private static final int REQUEST_PERMISSIONS = 1;

    private TextView status;
    private Button toggle;
    private Session session;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        int inset = (int) (24 * getResources().getDisplayMetrics().density);
        layout.setPadding(inset, inset, inset, inset);
        status = new TextView(this);
        status.setGravity(Gravity.CENTER);
        toggle = new Button(this);
        toggle.setOnClickListener(v -> {
            if (session != null) {
                stop("Stopped");
            } else if (hasPermissions()) {
                start();
            } else {
                requestPermissions(new String[]{Manifest.permission.BLUETOOTH_ADVERTISE,
                        Manifest.permission.BLUETOOTH_CONNECT}, REQUEST_PERMISSIONS);
            }
        });
        layout.addView(status);
        layout.addView(toggle);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);
        show("Battery only. Sharing stops when you leave this app.");
    }

    private boolean hasPermissions() {
        return checkSelfPermission(Manifest.permission.BLUETOOTH_ADVERTISE) == PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code == REQUEST_PERMISSIONS) {
            show(hasPermissions() ? "Bluetooth allowed. Tap Start." : "Bluetooth permission required.");
        }
    }

    private void start() {
        BluetoothManager manager = getSystemService(BluetoothManager.class);
        BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();
        try {
            if (adapter == null || !adapter.isEnabled()) {
                show("Enable Bluetooth on the watch.");
                return;
            }
            BluetoothLeAdvertiser advertiser = adapter.getBluetoothLeAdvertiser();
            if (advertiser == null) {
                show("This watch does not expose BLE advertising.");
                return;
            }
            Session current = new Session(advertiser);
            session = current;
            show("Starting…");
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            current.open(manager);
        } catch (IllegalStateException | SecurityException e) {
            stop("Bluetooth unavailable.");
        }
    }

    @Override
    protected void onStop() {
        stop("Stopped");
        super.onStop();
    }

    private void show(String message) {
        status.setText(message);
        toggle.setText(session == null ? "Start" : "Stop");
    }

    private void stop(String message) {
        Session previous = session;
        session = null;
        if (previous != null) {
            previous.close();
        }
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        show(message);
    }

    private final class Session {
        final BluetoothLeAdvertiser advertiser;
        BluetoothGattServer server;
        final AdvertiseCallback advertising = new AdvertiseCallback() {
            @Override
            public void onStartSuccess(AdvertiseSettings settings) {
                runOnUiThread(() -> {
                    if (session == Session.this) {
                        show("Ready. Scan in Gadgetbridge and confirm Bluetooth pairing.");
                    }
                });
            }

            @Override
            public void onStartFailure(int code) {
                runOnUiThread(() -> {
                    if (session == Session.this) {
                        stop("Advertising failed (" + code + ").");
                    }
                });
            }
        };

        Session(BluetoothLeAdvertiser advertiser) {
            this.advertiser = advertiser;
        }

        void open(BluetoothManager manager) {
            server = manager.openGattServer(BatteryBridgeActivity.this, new BluetoothGattServerCallback() {
                @Override
                public void onServiceAdded(int result, BluetoothGattService service) {
                    runOnUiThread(() -> onAdded(result, service.getUuid()));
                }

                @Override
                public void onCharacteristicReadRequest(BluetoothDevice device, int requestId,
                        int offset, BluetoothGattCharacteristic characteristic) {
                    runOnUiThread(() -> respond(device, requestId, offset, characteristic));
                }
            });
            if (server == null || !server.addService(new BluetoothGattService(BRIDGE,
                    BluetoothGattService.SERVICE_TYPE_PRIMARY))) {
                stop("Could not register the bridge service.");
            }
        }

        void onAdded(int result, UUID id) {
            if (session != this) {
                return;
            }
            if (result != BluetoothGatt.GATT_SUCCESS) {
                stop("Could not register Bluetooth service (" + result + ").");
                return;
            }
            try {
                if (BRIDGE.equals(id)) {
                    BluetoothGattService battery = new BluetoothGattService(BATTERY,
                            BluetoothGattService.SERVICE_TYPE_PRIMARY);
                    battery.addCharacteristic(new BluetoothGattCharacteristic(LEVEL,
                            BluetoothGattCharacteristic.PROPERTY_READ,
                            BluetoothGattCharacteristic.PERMISSION_READ_ENCRYPTED));
                    if (!server.addService(battery)) {
                        stop("Could not register the battery service.");
                    }
                } else if (BATTERY.equals(id)) {
                    advertiser.startAdvertising(
                            new AdvertiseSettings.Builder().setConnectable(true)
                                    .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_POWER).build(),
                            new AdvertiseData.Builder().addServiceUuid(new ParcelUuid(BRIDGE)).build(),
                            advertising);
                }
            } catch (IllegalStateException | SecurityException e) {
                stop("Bluetooth unavailable.");
            }
        }

        void respond(BluetoothDevice device, int requestId, int offset,
                BluetoothGattCharacteristic characteristic) {
            if (session != this || server == null) {
                return;
            }
            try {
                // In addition to link-level encryption, require the normal OS bond.
                if (device.getBondState() != BluetoothDevice.BOND_BONDED) {
                    server.sendResponse(device, requestId, BluetoothGatt.GATT_INSUFFICIENT_AUTHENTICATION, offset, null);
                } else if (!LEVEL.equals(characteristic.getUuid())) {
                    server.sendResponse(device, requestId, BluetoothGatt.GATT_REQUEST_NOT_SUPPORTED, offset, null);
                } else if (offset > 1 || offset < 0) {
                    server.sendResponse(device, requestId, BluetoothGatt.GATT_INVALID_OFFSET, offset, null);
                } else {
                    BatteryManager battery = getSystemService(BatteryManager.class);
                    int level = battery == null ? -1 : battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                    if (level < 0 || level > 100) {
                        server.sendResponse(device, requestId, BluetoothGatt.GATT_FAILURE, offset, null);
                    } else {
                        server.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset,
                                offset == 0 ? new byte[]{(byte) level} : new byte[0]);
                    }
                }
            } catch (SecurityException e) {
                stop("Bluetooth permission lost.");
            }
        }

        void close() {
            try {
                advertiser.stopAdvertising(advertising);
            } catch (IllegalStateException | SecurityException ignored) {
                // Bluetooth may already have been switched off.
            }
            if (server != null) {
                try {
                    server.close();
                } catch (SecurityException ignored) {
                    // Bluetooth permission may have been revoked.
                }
                server = null;
            }
        }
    }
}
