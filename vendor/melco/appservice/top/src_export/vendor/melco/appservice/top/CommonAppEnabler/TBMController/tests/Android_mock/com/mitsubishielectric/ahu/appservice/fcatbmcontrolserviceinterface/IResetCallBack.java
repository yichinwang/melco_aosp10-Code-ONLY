package com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface;

import android.os.IInterface;
import android.os.RemoteException;
import android.os.IBinder;

import com.fca.uconnect.managers.ITBMController;

public interface IResetCallBack extends IInterface
{
    public void setThrowException(boolean doThrow);

    public class Stub implements IResetCallBack {

        public boolean throwException = false;

        @Override
        public void setThrowException(boolean doThrow) {
            throwException = doThrow;
        }

        @Override
        public IBinder asBinder(){
            return null;
        }

        @Override
        public void onResetAckReceived(final int Reset_Type) throws RemoteException{
            if(throwException) {
                throw new RemoteException();
            }
        }

        @Override
        public void onResetFail(final int Reset_Type) throws RemoteException {
            if(throwException) {
                throw new RemoteException();
            }
        }

    }
    public void onResetAckReceived(final int Reset_Type) throws RemoteException;

    public void onResetFail(final int Reset_Type) throws RemoteException;
}
