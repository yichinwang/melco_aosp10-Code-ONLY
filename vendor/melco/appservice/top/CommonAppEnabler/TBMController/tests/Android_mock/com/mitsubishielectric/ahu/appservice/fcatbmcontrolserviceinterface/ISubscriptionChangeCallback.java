
package com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface;

import android.os.IInterface;
import android.os.RemoteException;
import android.os.IBinder;

public interface ISubscriptionChangeCallback extends IInterface
{
    public class Stub implements ISubscriptionChangeCallback {

        private boolean mDoNotThrowAtAll;

        public void setDoNotThrowAtAll(boolean value) {
            mDoNotThrowAtAll = value;
        }

        @Override
        public IBinder asBinder(){
            return null;
        }

        @Override
        public void onConciergeChanged(boolean conciergeEnabled) throws RemoteException{
        }

        @Override
        public void onCallProvisioningChanged(boolean provisioningEnabled) throws RemoteException{
            if (mDoNotThrowAtAll) {
                return;
            }

            if (!provisioningEnabled) {
                throw new RemoteException();
            }
        }
    }

    public void onConciergeChanged(boolean conciergeEnabled) throws RemoteException;

    public void onCallProvisioningChanged(boolean provisioningEnabled) throws RemoteException;
}
