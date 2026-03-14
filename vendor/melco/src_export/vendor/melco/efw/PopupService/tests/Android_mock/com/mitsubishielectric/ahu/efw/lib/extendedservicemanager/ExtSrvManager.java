/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extendedservicemanager;

import android.os.IBinder;

import android.app.Service;

public class ExtSrvManager {

    public static ExtSrvManager TEST_getInstance_ret = null;
    public static IBinder TEST_getService_ret = null;
    public static Service TEST_addService_service = null;

    public static ExtSrvManager getInstance() {
        return TEST_getInstance_ret;
    }

    public static void setBinder(IBinder a) {

    }

    public void addService(String a, Service b) {
        TEST_addService_service = b;
    }

    public IBinder getService(String a) {
        return TEST_getService_ret;
    }
}