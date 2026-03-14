/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaEventNotificationService.aidl
package com.mitsubishielectric.ahu.appservice.fcaeventnotificationserviceinterface;

import android.os.IBinder;
import com.fca.uconnect.managers.IEventNotificationManager;

public interface IFcaEventNotificationService {

    public long get();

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
                return new IFcaEventNotificationService() {
                    @Override
                    public long get() {
                        return 0;
                    }
                };
            }
        }
    }
}
