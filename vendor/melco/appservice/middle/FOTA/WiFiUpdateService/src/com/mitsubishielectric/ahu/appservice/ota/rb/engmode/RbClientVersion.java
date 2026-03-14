/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

public class RbClientVersion {

    static {
        System.loadLibrary("rb_update_service_jni");
    }

    private static native String getVersion();

    public static String getClientVersion() {
        return getVersion();
    }
}
