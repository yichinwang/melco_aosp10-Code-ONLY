package android.bluetooth;

import java.util.Collections;
import java.util.List;

public class BluetoothA2dpSink implements BluetoothProfile, IBluetoothProfileExtension {
    public static final String ACTION_CONNECTION_STATE_CHANGED =
            "android.bluetooth.a2dp-sink.profile.action.CONNECTION_STATE_CHANGED";

    @Override
    public List<BluetoothDevice> getConnectedDevices() {
        return Collections.emptyList();
    }

    @Override
    public List<BluetoothDevice> getDevicesMatchingConnectionStates(int[] ints) {
        return Collections.emptyList();
    }

    @Override
    public int getConnectionState(BluetoothDevice bluetoothDevice) {
        return 0;
    }

    public boolean connect(BluetoothDevice device) {
        return false;
    }

    public boolean disconnect(BluetoothDevice device) {
        return false;
    }

    public void setIncomingA2dpReject(boolean reject) {}

    public void setIncomingA2dpRejectAddress(BluetoothDevice device) {}
}
