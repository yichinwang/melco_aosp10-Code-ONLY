
package com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface;

import android.os.IInterface;
import android.os.RemoteException;
import android.os.IBinder;

public interface IDeviceListChangeCallback extends IInterface
{
    public class Stub implements IDeviceListChangeCallback {

        private boolean throwOnDeviceListChanged;

        public void setThrowOnDeviceListChanged(boolean value) {
            throwOnDeviceListChanged = value;
        }

        @Override
        public IBinder asBinder() {
            return null;
        }

        @Override
        public void onDeviceListChanged(String[] deviceList) throws RemoteException {
            if (deviceList == null || throwOnDeviceListChanged) {
                throw new RemoteException();
            }
        }
    }

    public void onDeviceListChanged(String[] deviceList) throws RemoteException;
}
