/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface;

import android.os.IBinder;

public interface IFcaFrontCameraService {

    public static class Stub implements IBinder {

        @Override
        public void create() {

        }

        public static IFcaFrontCameraService asInterface(IBinder binder) {
            if (binder == null) {
                return null;
            }
            return new IFcaFrontCameraService() {

            };
        }

    }

}
