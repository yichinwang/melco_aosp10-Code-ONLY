/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.systemwidget;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.IWidgetUpdatedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class SystemWidgetUpdatedListenerWrapper extends IWidgetUpdatedListener.Stub {
    private static final String TAG = SystemWidgetUpdatedListenerWrapper.class.getSimpleName();
    private final MainThreadExecutor mMainThreadExecutor;
    private WidgetUpdatedListener mListener;

    public SystemWidgetUpdatedListenerWrapper(MainThreadExecutor mainThreadExecutor) {
        mMainThreadExecutor = mainThreadExecutor;
    }

    public void setListener(WidgetUpdatedListener listener) {
        GLog.d(TAG, "setListener(); listener = " + listener);
        mListener = listener;
    }

    @Override
    public void onWidgetUpdated(int id) {
        GLog.d(TAG, "onWidgetUpdated(); id = " + id);
        mMainThreadExecutor.execute(() -> {
            if (mListener != null) {
                GLog.d(TAG, "onWidgetUpdated(); notify listener: " + mListener);
                mListener.onWidgetUpdated(id);
            }
        });
    }

    public void destroy() {
        GLog.d(TAG, "destroy(); listener = " + mListener);
        mListener = null;
    }

    public interface WidgetUpdatedListener {
        void onWidgetUpdated(int id);
    }
}
