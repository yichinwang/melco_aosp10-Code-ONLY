package com.mitsubishielectric.ahu.lib.systemsettingserviceinterface;

import android.os.Binder;
import android.os.IBinder;

import android.os.RemoteException;


/**
* @brief ISystemSettingServiceListener  is the interface implementation of System Setting service.
*/
public class ISystemSettingServiceListener {

    public static class Stub extends ISystemSettingServiceListener implements IBinder {
        /**
         * Mock of asInterface() function of AIDL
         *
         * @param iBinder is not used in this function, it is needed for test environment
         * @return IFcaWiFiStateChange value which will be generated in this function
         */
        public static ISystemSettingServiceListener asInterface(IBinder iBinder) {
            return new ISystemSettingServiceListener();
        }
    };

    /**
     * @brief  This interface notifies the change in kind value.
     * @param  kind : Kind constant .
     * @param  value : Change kind value.
     */
    public void notifyStatus(int kind, int value) {
    }
}
