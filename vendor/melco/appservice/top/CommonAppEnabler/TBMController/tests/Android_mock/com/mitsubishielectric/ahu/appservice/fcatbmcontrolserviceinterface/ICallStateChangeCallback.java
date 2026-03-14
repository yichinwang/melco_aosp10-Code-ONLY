
package com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface;

import android.os.IInterface;
import android.os.RemoteException;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

public interface ICallStateChangeCallback extends IInterface
{
    public class Stub implements ICallStateChangeCallback {

        private boolean mThrowOnCallStateChanged;

        public void setThrowOnCallStateChanged(boolean value) {
            mThrowOnCallStateChanged = value;
        }

        @Override
        public IBinder asBinder() {
            return null;
        }

        @Override
        public void onCallStateChanged(int callType, int callState, int callTerminateReason) throws RemoteException {
            if (callType == 1 || mThrowOnCallStateChanged) {
                throw new RemoteException();
            }
        }
    }

    public void onCallStateChanged(int callType, int callState, int callTerminateReason) throws RemoteException;
}
