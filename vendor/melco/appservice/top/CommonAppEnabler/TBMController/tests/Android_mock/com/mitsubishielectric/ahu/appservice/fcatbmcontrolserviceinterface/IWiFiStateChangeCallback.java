
package com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface;

import android.os.IInterface;
import android.os.RemoteException;
import android.os.IBinder;

public interface IWiFiStateChangeCallback extends IInterface
{
    public class Stub implements IWiFiStateChangeCallback {

        private boolean mDoNotThrowAtAll;

        public void setDoNotThrowAtAll(boolean value) {
            mDoNotThrowAtAll = value;
        }

        @Override
        public IBinder asBinder(){
            return null;
        }

        @Override
        public void onWiFiSSIDChanged(String ssid) throws RemoteException {
            if (mDoNotThrowAtAll) {
                return;
            }

            if (!ssid.equals("SSID")){
                throw new RemoteException();
            }
        }

        private int onWiFiPasswordChangedFlag = 0;
        @Override
        public void onWiFiPasswordChanged(String password) throws RemoteException {
            if (mDoNotThrowAtAll) {
                return;
            }

            onWiFiPasswordChangedFlag++;
            if (onWiFiPasswordChangedFlag % 2 == 0) {
                throw new RemoteException();
            }
        }

        @Override
        public void onWiFiStsChanged(int wifiSts) throws RemoteException {
            if (mDoNotThrowAtAll) {
                return;
            }

            if (wifiSts == 3) {
                throw new RemoteException();
            }
        }
    }

    public void onWiFiSSIDChanged(String ssid) throws RemoteException;

    public void onWiFiPasswordChanged(String password) throws RemoteException;

    public void onWiFiStsChanged(int wifiSts) throws RemoteException;
}
