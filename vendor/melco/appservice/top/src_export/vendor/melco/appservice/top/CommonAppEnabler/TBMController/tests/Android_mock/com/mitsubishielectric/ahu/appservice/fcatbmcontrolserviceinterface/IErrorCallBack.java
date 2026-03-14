
package com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface;

import android.os.IInterface;
import android.os.RemoteException;
import android.os.IBinder;

public interface IErrorCallBack extends IInterface
{
    public class Stub implements IErrorCallBack {

        private boolean mDoNotThrowAtAll;

        public void setDoNotThrowAtAll(boolean value) {
            mDoNotThrowAtAll = value;
        }

        @Override
        public IBinder asBinder() {
            return null;
        }

        @Override
        public void onWiFiFailStsChanged(boolean wifiFailSts) throws RemoteException {
            if (mDoNotThrowAtAll) {
                return;
            }

            if (wifiFailSts == false) {
                throw new RemoteException();
            }
        }

        @Override
        public void onBUBFailStsChanged(int bubFailSts) throws RemoteException {
            if (mDoNotThrowAtAll) {
                return;
            }

            //BUB_FAIL_STATUS_DOWN_FAIL
            if(bubFailSts == 2) {
                throw new RemoteException();
            }
        }

        @Override
        public void onGPSFailStsChanged(boolean gpsFailSts) throws RemoteException {
            if (mDoNotThrowAtAll) {
                return;
            }

            if (gpsFailSts == false) {
                throw new RemoteException();
            }
        }

        @Override
        public void onEcallFailStsChanged(boolean sosFailSts) throws RemoteException {
            if (mDoNotThrowAtAll) {
                return;
            }

            if (sosFailSts == false){
                throw new RemoteException();
            }
        }

        @Override
        public void onSystemFailStsChanged(boolean systemFailSts) throws RemoteException {
            if (mDoNotThrowAtAll) {
                return;
            }

            if (systemFailSts == false){
                throw new RemoteException();
            }
        }
    }

    public void onWiFiFailStsChanged(boolean wifiFailSts) throws RemoteException;

    public void onBUBFailStsChanged(int bubFailSts) throws RemoteException;

    public void onGPSFailStsChanged(boolean gpsFailSts) throws RemoteException;

    public void onEcallFailStsChanged(boolean sosFailSts) throws RemoteException;

    public void onSystemFailStsChanged(boolean systemFailSts) throws RemoteException;
}
