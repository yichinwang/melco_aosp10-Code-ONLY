package com.mitsubishielectric.ahu.efw.lib.extendedservicemanager;

import android.os.IBinder;

public class ExtSrvManager {

    private static IBinder sBinder;
    private static ExtSrvManager sExtSrvManager;

    public static void setBinder(IBinder var0) {
        sBinder = var0;
    }

    public static ExtSrvManager getInstance() {
        if (sExtSrvManager == null) {
            sExtSrvManager = new ExtSrvManager();
        }

        return sExtSrvManager;
    }

    public static void setInstance(ExtSrvManager manager) {
        sExtSrvManager = manager;
    }

    public void addService(String var1, IBinder var2) {}

    public synchronized IBinder getService(String var1) {

        return sBinder;
    }
}
