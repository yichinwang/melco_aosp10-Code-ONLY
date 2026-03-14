/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface;

import android.os.IBinder;

public interface IFcaAudioService {

    public static class Stub implements IBinder {

        @Override
        public void create() {

        }

        public static IFcaAudioService asInterface(IBinder binder) {
            if (binder == null) {
                return null;
            }
            return new IFcaAudioService() {

            };
        }

    }

}
