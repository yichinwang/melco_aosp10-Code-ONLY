package android.bluetooth;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IBluetoothManagerCallback extends IInterface {

    void onBluetoothServiceUp(IBluetooth var1) throws RemoteException;

    void onBluetoothServiceDown() throws RemoteException;

    void onBrEdrDown() throws RemoteException;

    abstract class Stub extends Binder implements IBluetoothManagerCallback {
        public Stub() {}

        public IBinder asBinder() {
            return this;
        }
    }
}
