/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.service;

import android.os.IBinder;

import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

import java.lang.reflect.Method;

public class NrvcService {
    private static final String bindablePackageName = "com.mitsubishielectric.ahu.normalrvc";
    private static final String bindableServiceName = bindablePackageName + ".NormalRVCService";

    private static NrvcService sInstance;

    private INormalRVCService mService = null;

    private NrvcService() { }

    public static NrvcService getInstance() {
        if (sInstance == null) {
            sInstance = new NrvcService();
        }

        return sInstance;
    }

    public INormalRVCService getService() {
        return mService;
    }

    public void initialize() throws Exception {
        bindToService();
    }

    private void bindToService() throws Exception {
        System.out.println("Bind to service");

        Class<?> localClass = Class.forName("android.os.ServiceManager");
        Method getService = localClass.getMethod("getService", String.class);
        Object result = getService.invoke(localClass, bindableServiceName);
        if (result == null) {
            System.out.println("Failed: Unable to bind to the service");

            return;
        }

        mService = INormalRVCService.Stub.asInterface((IBinder)result);
    }
}
