/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.page;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.IPagesUpdatedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class PagesUpdatedListenerWrapper extends IPagesUpdatedListener.Stub {

    private static final String TAG = PagesUpdatedListenerWrapper.class.getSimpleName();
    private final MainThreadExecutor mMainThreadExecutor;
    private PagesUpdatedListener mListener;

    public PagesUpdatedListenerWrapper(MainThreadExecutor mainThreadExecutor) {
        mMainThreadExecutor = mainThreadExecutor;
    }

    public void setListener(PagesUpdatedListener listener) {
        GLog.d(TAG, "setListener(); listener = " + listener);
        mListener = listener;
    }

    @Override
    public void onPagesUpdated(String pages) {
        GLog.d(TAG, "onPagesUpdated(); pages = " + pages);
        mMainThreadExecutor.execute(() -> {
            if (mListener != null) {
                GLog.d(TAG, "onPagesUpdated(); notify listener = " + mListener);
                mListener.onPagesUpdated(pages);
            }
        });
    }

    public void destroy() {
        GLog.d(TAG, "destroy(); listener = " + mListener);
        mListener = null;
    }

    public interface PagesUpdatedListener {
        void onPagesUpdated(String pages);
    }
}
