package com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface;

import android.bluetooth.BluetoothDevice;
import android.os.IBinder;
import android.os.RemoteException;

public interface IDeviceManagerService {
    boolean acceptPairingRequest(BluetoothDevice btDevice) throws RemoteException;

    boolean setBluetoothOobInfo(String name, String mac, String linkKey, int linkKeyType);

    class Stub {
        public static IDeviceManagerService asInterface(IBinder binder) {
            return (IDeviceManagerService) binder;
        }
    }
}
