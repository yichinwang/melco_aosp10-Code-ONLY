/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface;

import android.os.IBinder;

public interface IVoiceRecognitionService {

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
                return new IVoiceRecognitionService() {
                    @Override
                    public long get() {
                        return 0;
                    }
                };
            }
        }
    }
}
