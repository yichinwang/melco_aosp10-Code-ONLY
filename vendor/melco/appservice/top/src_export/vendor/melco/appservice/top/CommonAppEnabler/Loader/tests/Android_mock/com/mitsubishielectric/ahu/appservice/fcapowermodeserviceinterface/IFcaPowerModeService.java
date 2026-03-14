/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaPowerModeService.aidl
package com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface;

import android.os.IBinder;

public interface IFcaPowerModeService {

    boolean registerPowerStateChange();

    /**
     * Mock class for init AIDL interface
     */
    public static class Stub implements IBinder {

        /**
         * Mock of asInterface() function of AIDL
         */

        @Override
        public void create() {
        };

        public static Object asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            } else {
                return new IFcaPowerModeService() {
                    @Override
                    public boolean registerPowerStateChange() {
                        return true;
                    }
                };
            }
        }
    }
}
