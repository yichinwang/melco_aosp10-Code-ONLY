/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IHardKeyManagerService.aidl
package com.mitsubishielectric.ahu.appservice.fcasecurekeyserviceinterface;

import android.os.IBinder;

public interface IFcaSecureKeyService {

    boolean register();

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
                return new IFcaSecureKeyService() {
                    @Override
                    public boolean register() {
                        return true;
                    }
                };
            }
        }
    }
}
