package android.bluetooth;

import android.annotation.NonNull;
import android.content.Context;
import java.util.Collections;
import java.util.Set;

public class BluetoothAdapter {
    public static final String BLUETOOTH_MANAGER_SERVICE = "bluetooth_manager";
    public static final int SCAN_MODE_CONNECTABLE_DISCOVERABLE = 2;
    public static final int SCAN_MODE_NONE = 0;
    public static final String ACTION_STATE_CHANGED =
            "android.bluetooth.adapter.action.STATE_CHANGED";
    public static final String ACTION_DISCOVERY_FINISHED =
            "android.bluetooth.adapter.action.DISCOVERY_FINISHED";
    public static final int STATE_OFF = 0;
    public static final int STATE_ON = 1;
    public static final int STATE_TURNING_ON = 2;
    public static final int STATE_TURNING_OFF = 3;
    public static final String EXTRA_STATE = "android.bluetooth.adapter.extra.STATE";
    public static final int ERROR = -1;
    private static BluetoothAdapter sInstance = new BluetoothAdapter();

    private boolean mTestResult = false;

    public static BluetoothAdapter getDefaultAdapter() {
        return sInstance;
    }

    public static void setDefaultAdapter(BluetoothAdapter adapter) {
        sInstance = adapter;
    }

    public static boolean checkBluetoothAddress(String address) {
        if (address != null && address.length() == 17) {
            for (int i = 0; i < 17; ++i) {
                char c = address.charAt(i);
                switch (i % 3) {
                    case 0:
                    case 1:
                        if ((c < '0' || c > '9') && (c < 'A' || c > 'F')) {
                            return false;
                        }
                        break;
                    case 2:
                        if (c != ':') {
                            return false;
                        }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public void setTestResult(boolean result) {
        mTestResult = result;
    }

    @NonNull
    public BluetoothDevice getRemoteDevice(String mac) {
        return new BluetoothDevice(mac);
    }

    @NonNull
    public String getName() {
        return "Bt adapter name";
    }

    @NonNull
    public String getAddress() {
        return "DE:ED:AD:01:55:22";
    }

    public Set<BluetoothDevice> getBondedDevices() {
        return Collections.emptySet();
    }

    public boolean isEnabled() {
        return mTestResult;
    }

    public boolean enable() {
        return true;
    }

    public boolean disable() {
        return true;
    }

    public boolean setScanMode(int scanMode) {
        return false;
    }

    public boolean startDiscovery() {
        return true;
    }

    public boolean isDiscovering() {
        return mTestResult;
    }

    public boolean getProfileProxy(
            Context applicationContext,
            BluetoothProfile.ServiceListener serviceListener,
            int type) {
        return true;
    }

    public <T extends BluetoothProfile> boolean closeProfileProxy(int type, T profile) {
        return true;
    }

    public int getState() {
        return 0;
    }

    public boolean setScanMode(int mode, int duration) {
        return mTestResult;
    }
}
