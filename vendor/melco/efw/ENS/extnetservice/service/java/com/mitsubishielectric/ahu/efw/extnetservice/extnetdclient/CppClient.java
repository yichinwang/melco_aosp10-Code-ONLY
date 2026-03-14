/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient;

class CppClient {

    static {
        System.loadLibrary("extnetdclient"); // libextnetdclient.so
    }

    static native int sendcommand(String buf);

    private CppClient() {}
}
