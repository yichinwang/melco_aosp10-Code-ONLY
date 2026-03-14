package android.bluetooth;

public interface IBluetoothProfileExtension {
    boolean disconnect(BluetoothDevice device);

    boolean connect(BluetoothDevice device);
}
