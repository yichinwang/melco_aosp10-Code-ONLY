/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extendedservicemanager;

import android.os.IBinder;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeService;

public class ExtSrvManager {
    public static ExtSrvManager getInstance() {
        return null;
    }

    public static void setBinder(IBinder esmBinder) {

    }

    public IBinder getService(String cpuComService) {
        return null;
    }

    public void addService(String serviceName, IAudioModeService.Stub binder) {

    }

    public void addService(@NonNull String name, IBinder iBinder) throws IllegalArgumentException {

    }
}
