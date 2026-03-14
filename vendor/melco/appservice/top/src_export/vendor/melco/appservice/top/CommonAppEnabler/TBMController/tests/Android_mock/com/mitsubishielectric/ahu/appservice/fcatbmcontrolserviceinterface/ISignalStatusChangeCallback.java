
package com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface;

import android.os.IInterface;
import android.os.RemoteException;
import android.os.IBinder;

public interface ISignalStatusChangeCallback extends IInterface
{
    public class Stub implements ISignalStatusChangeCallback {

        private boolean mThrowOnLTEStsChanged;

        private boolean mThrowOnSigStatChanged;

        public void setThrowOnLTEStsChanged(boolean value) {
            mThrowOnLTEStsChanged = value;
        }

        public void setThrowOnSigStatChanged(boolean value) {
            mThrowOnSigStatChanged = value;
        }

        @Override
        public IBinder asBinder() {
            return null;
        }

        @Override
        public void onLTEStsChanged(int lteSts) throws RemoteException {
            if (lteSts == 1 || mThrowOnLTEStsChanged) {
                throw new RemoteException();
            }
        }

        @Override
        public void onSigStatChanged(int sigStat) throws RemoteException {
            if (sigStat == 1 || mThrowOnSigStatChanged) {
                throw new RemoteException();
            }
        }
    }

    public void onLTEStsChanged(int lteSts) throws RemoteException;

    public void onSigStatChanged(int sigStat) throws RemoteException;
}
