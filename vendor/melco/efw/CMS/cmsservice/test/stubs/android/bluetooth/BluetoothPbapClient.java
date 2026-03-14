package android.bluetooth;

import java.util.Collections;
import java.util.List;

public class BluetoothPbapClient implements BluetoothProfile, IBluetoothProfileExtension {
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

    public boolean disconnect(BluetoothDevice device) {
        return false;
    }

    public boolean connect(BluetoothDevice device) {
        return false;
    }
}
