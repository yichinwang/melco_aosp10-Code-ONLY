/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface;

import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;

public interface IFcaTbmControlService {

    class FcaTbmControlService implements IFcaTbmControlService {

    }
    // boolean getWiFiOnOff();

    /**
     * Mock class for init AIDL interface
     */
    public static class Stub implements IBinder {

        /**
         * Mock of asInterface() function of AIDL
         *
         * @param iBinder is not used in this function, it is needed for test
         *                environment
         * @return IExtSrvMngService value which will be generated in this function
         */
        @Override
        public void create() {
        };

        public static Object asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            } else {
                return new FcaTbmControlService();
            }
        }
    }
}