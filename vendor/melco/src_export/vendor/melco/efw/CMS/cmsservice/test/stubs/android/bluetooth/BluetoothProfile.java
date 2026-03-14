package android.bluetooth;

import java.util.List;

public interface BluetoothProfile {
    String EXTRA_STATE = "android.bluetooth.profile.extra.STATE";
    String EXTRA_PREVIOUS_STATE = "android.bluetooth.profile.extra.PREVIOUS_STATE";
    int STATE_DISCONNECTED = 0;
    int STATE_CONNECTING = 1;
    int STATE_CONNECTED = 2;
    int STATE_DISCONNECTING = 3;
    int HEADSET = 1;
    int A2DP = 2;
    int HEALTH = 3;
    int INPUT_DEVICE = 4;
    int PAN = 5;
    int PBAP = 6;
    int GATT = 7;
    int GATT_SERVER = 8;
    int MAP = 9;
    int SAP = 10;
    int A2DP_SINK = 11;
    int AVRCP_CONTROLLER = 12;
    int HEADSET_CLIENT = 16;
    int PBAP_CLIENT = 17;
    int MAP_CLIENT = 18;
    int INPUT_HOST = 19;
    int MAX_PROFILE_ID = 20;
    int DUN = 20;
    int PRIORITY_AUTO_CONNECT = 1000;
    int PRIORITY_ON = 100;
    int PRIORITY_OFF = 0;
    int PRIORITY_UNDEFINED = -1;

    List<BluetoothDevice> getConnectedDevices();

    List<BluetoothDevice> getDevicesMatchingConnectionStates(int[] var1);

    int getConnectionState(BluetoothDevice var1);

    interface ServiceListener {
        void onServiceConnected(int var1, BluetoothProfile var2);

        void onServiceDisconnected(int var1);
    }
}
