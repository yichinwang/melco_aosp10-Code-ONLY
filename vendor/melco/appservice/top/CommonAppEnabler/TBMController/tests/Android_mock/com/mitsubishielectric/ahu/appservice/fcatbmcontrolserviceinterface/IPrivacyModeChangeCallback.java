
package com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface;

import android.os.IInterface;
import android.os.RemoteException;
import android.os.IBinder;

public interface IPrivacyModeChangeCallback extends IInterface
{
    public class Stub implements IPrivacyModeChangeCallback {

        @Override
        public IBinder asBinder() {
            return null;
        }

        @Override
        public void onPrivacyModeChanged(boolean privacyMode) throws RemoteException {
            if (privacyMode == false) {
                throw new RemoteException();
              }
        }
    }

    public void onPrivacyModeChanged(boolean privacyMode) throws RemoteException;
}
