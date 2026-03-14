/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;

/** Wrapper for calls to native methods in JNI library. */
public class JniCallWrapperImpl implements IJniCallWrapper {

    static {
        System.loadLibrary("cmsdclient");
    }

    /** {@link IJniCallWrapper#writeRawMessage(byte[])} */
    public native void writeRawMessage(@NonNull byte[] rawMsg);

    /** {@link IJniCallWrapper#readRawMessage()} */
    @NonNull
    public native byte[] readRawMessage();
}
