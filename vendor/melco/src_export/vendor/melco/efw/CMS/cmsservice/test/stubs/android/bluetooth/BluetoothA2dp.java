package android.bluetooth;

import java.util.List;

public final class BluetoothA2dp implements BluetoothProfile {
    @Override
    public List<BluetoothDevice> getConnectedDevices() {
        return null;
    }

    @Override
    public List<BluetoothDevice> getDevicesMatchingConnectionStates(int[] var1) {
        return null;
    }

    @Override
    public int getConnectionState(BluetoothDevice var1) {
        return 0;
    }

    public boolean connect(BluetoothDevice device) {
        return false;
    }

    public boolean disconnect(BluetoothDevice device) {
        return false;
    }
}
