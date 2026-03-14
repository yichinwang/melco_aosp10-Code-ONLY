/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.lang.ref.WeakReference;

/**
 * Created by Tymofii Ostafiev (tymofii.ostafiev@globallogic.com)
 */
public class RemoteOnPAStatusChangeListener extends IOnPAStatusChangeListener.Stub {
    private static final String TAG = RemoteOnPAStatusChangeListener.class.getSimpleName();

    private final WeakReference<PAStatusChangeListener> mListener;

    public RemoteOnPAStatusChangeListener(PAStatusChangeListener listener) {
        mListener = new WeakReference<>(listener);
    }

    @Override
    public void onStatusChanged(int status) {
        GLog.d(TAG, "onStatusChanged() status: " + status);
        PAStatusChangeListener listener = mListener.get();
        if (listener == null) {
            GLog.w(TAG, "Callback was killed by GC");
            return;
        }
        listener.onStatusChanged(status);
    }

    @Override
    public void onReady(boolean isReady) {
        GLog.d(TAG, "onReady() isReady: " + isReady);
        PAStatusChangeListener listener = mListener.get();
        if (listener == null) {
            GLog.w(TAG, "Callback was killed by GC");
            return;
        }
        listener.onReady(isReady);
    }

    public interface PAStatusChangeListener {
        void onStatusChanged(int status);
        void onReady(boolean isReady);
    }
}
