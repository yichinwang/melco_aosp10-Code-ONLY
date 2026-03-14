/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaSettingsService.aidl
package com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface;

import android.os.IBinder;
import com.fca.uconnect.managers.ISettingsManager;

public interface IFcaSettingsService {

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
                return new IFcaSettingsService() {

                };
            }
        }
    }
}
