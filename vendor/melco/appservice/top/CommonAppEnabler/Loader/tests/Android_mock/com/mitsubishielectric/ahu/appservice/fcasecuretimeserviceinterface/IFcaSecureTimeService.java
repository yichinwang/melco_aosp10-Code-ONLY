/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaSecureTimeManager.aidl
package com.mitsubishielectric.ahu.appservice.fcasecuretimeserviceinterface;

import android.os.IBinder;

public interface IFcaSecureTimeService {

    public long getTimeMilli();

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
                return new IFcaSecureTimeService() {
                    @Override
                    public long getTimeMilli() {
                        return 0;
                    }
                };
            }
        }
    }
}
