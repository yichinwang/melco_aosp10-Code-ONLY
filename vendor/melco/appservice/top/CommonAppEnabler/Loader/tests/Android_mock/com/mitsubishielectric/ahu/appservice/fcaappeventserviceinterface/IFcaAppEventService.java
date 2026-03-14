/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaappeventserviceinterface;

import android.os.IBinder;

public interface IFcaAppEventService {

    public static class Stub implements IBinder {

        @Override
        public void create() {

        }

        public static IFcaAppEventService asInterface(IBinder binder) {
            if (binder == null) {
                return null;
            }
            return new IFcaAppEventService() {

            };
        }

    }

}
