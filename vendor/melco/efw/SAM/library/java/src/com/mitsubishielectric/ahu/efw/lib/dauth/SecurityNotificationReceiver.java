/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.dauth;

public final class SecurityNotificationReceiver {
    private final ISecurityNotificationCallback mSecNotificationCallback;

    static {
        System.loadLibrary("debugauth_jni");
        onNotifyInitNative();
    }

    public SecurityNotificationReceiver(ISecurityNotificationCallback dauthCb) {
        mSecNotificationCallback = dauthCb;
        createNative();
    }

    public void start() {
        startNative();
    }

    public void stop() {
        stopNative();
    }

    private void onNotify(boolean enabled, long seqId) {
        if (mSecNotificationCallback != null) {
            mSecNotificationCallback.onNotify(enabled, seqId);
        }
    }

    private native void createNative();

    private static native void onNotifyInitNative();

    private native void startNative();

    private native void stopNative();
}
