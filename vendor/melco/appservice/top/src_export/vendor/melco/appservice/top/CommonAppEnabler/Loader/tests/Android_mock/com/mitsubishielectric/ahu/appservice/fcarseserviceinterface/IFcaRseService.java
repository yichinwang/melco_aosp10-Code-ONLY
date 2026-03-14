/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcarseserviceinterface;

import android.os.IBinder;

public interface IFcaRseService {

    public static class Stub implements IBinder {

        @Override
        public void create() {

        }

        public static IFcaRseService asInterface(IBinder binder) {
            if (binder == null) {
                return null;
            }
            return new IFcaRseService() {

            };
        }

    }

}
