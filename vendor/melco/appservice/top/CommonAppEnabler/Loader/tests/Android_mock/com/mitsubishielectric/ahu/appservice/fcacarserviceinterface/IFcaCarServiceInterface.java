/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcacarserviceinterface;

import android.os.IBinder;

public interface IFcaCarServiceInterface {

    public void mockMethod();

    /**
     * Mock class for init AIDL interface
     */
    public static class Stub implements IBinder {

        @Override
        public void create() {
        };

        public static Object asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            } else {
                return new IFcaCarServiceInterface() {
                    @Override
                    public void mockMethod() {
                    }
                };
            }
        }
    }

}
