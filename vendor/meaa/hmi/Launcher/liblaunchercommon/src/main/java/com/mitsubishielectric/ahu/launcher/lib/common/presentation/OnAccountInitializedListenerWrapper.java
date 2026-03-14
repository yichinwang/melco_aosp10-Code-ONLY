/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.IOnAccountInitializedListener;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class OnAccountInitializedListenerWrapper extends IOnAccountInitializedListener.Stub {
    private static final String TAG = OnAccountInitializedListenerWrapper.class.getSimpleName();
    private final BackgroundThreadExecutor mBackgroundThreadExecutor;
    private OnAccountInitializedListener mListener;

    public OnAccountInitializedListenerWrapper(BackgroundThreadExecutor backgroundThreadExecutor) {
        GLog.d(TAG, "OnAccountInitializedListenerWrapper()");
        mBackgroundThreadExecutor = backgroundThreadExecutor;
    }

    public void setListener(OnAccountInitializedListener listener) {
        mBackgroundThreadExecutor.execute(() -> {
            GLog.d(TAG, "setListener(); listener = " + listener);
            mListener = listener;
        });
    }

    @Override
    public void onAccountInitialized(boolean isInitialized) {
        GLog.d(TAG, "onAccountInitialized(); isInitialized = " + isInitialized);
        mBackgroundThreadExecutor.execute(() -> {
            if (mListener != null) {
                GLog.d(TAG, "onAccountInitialized(); notify listener " + mListener);
                mListener.onAccountInitialized(isInitialized);
            }
        });
    }

    @Override
    public void onAccountChanged() {
        GLog.d(TAG, "onAccountChanged()");
        mBackgroundThreadExecutor.execute(() -> {
            if (mListener != null) {
                GLog.d(TAG, "onAccountChanged(); notify listener " + mListener);
                mListener.onAccountChanged();
            }
        });
    }

    public void destroy() {
        mBackgroundThreadExecutor.execute(() -> {
            GLog.d(TAG, "destroy(); listener = " + mListener);
            mListener = null;
        });
    }

    public interface OnAccountInitializedListener {
        void onAccountInitialized(boolean isInitialized);

        void onAccountChanged();
    }
}