package android.bluetooth;

import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;

public class BluetoothManager extends Binder implements IBluetoothManager {

    public BluetoothManager() {
        IBluetooth.Stub.setDefaultImpl(new IBluetooth.Stub.Default());
    }

    @Override
    public IBluetooth registerAdapter(IBluetoothManagerCallback iBluetoothManagerCallback)
            throws RemoteException {
        return IBluetooth.Stub.getDefaultImpl();
    }

    @Override
    public void unregisterAdapter(IBluetoothManagerCallback iBluetoothManagerCallback) {}

    @Override
    public void registerStateChangeCallback(
            IBluetoothStateChangeCallback iBluetoothStateChangeCallback) {}

    @Override
    public void unregisterStateChangeCallback(
            IBluetoothStateChangeCallback iBluetoothStateChangeCallback) {}

    @Override
    public boolean isEnabled() {
        return false;
    }

    @Override
    public boolean enable(String s) {
        return false;
    }

    @Override
    public boolean enableNoAutoConnect(String s) {
        return false;
    }

    @Override
    public boolean disable(String s, boolean b) {
        return false;
    }

    @Override
    public int getState() {
        return 0;
    }

    @Override
    public IBluetoothGatt getBluetoothGatt() {
        return null;
    }

    @Override
    public boolean bindBluetoothProfileService(
            int i, IBluetoothProfileServiceConnection iBluetoothProfileServiceConnection) {
        return false;
    }

    @Override
    public void unbindBluetoothProfileService(
            int i, IBluetoothProfileServiceConnection iBluetoothProfileServiceConnection) {}

    @Override
    public String getAddress() {
        return null;
    }

    @Override
    public String getName() {
        return null;
    }

    @Override
    public boolean onFactoryReset() throws RemoteException {
        return false;
    }

    @Override
    public boolean isBleScanAlwaysAvailable() {
        return false;
    }

    @Override
    public int updateBleAppCount(IBinder iBinder, boolean b, String s) {
        return 0;
    }

    @Override
    public boolean isBleAppPresent() {
        return false;
    }

    @Override
    public boolean isHearingAidProfileSupported() throws RemoteException {
        return false;
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
