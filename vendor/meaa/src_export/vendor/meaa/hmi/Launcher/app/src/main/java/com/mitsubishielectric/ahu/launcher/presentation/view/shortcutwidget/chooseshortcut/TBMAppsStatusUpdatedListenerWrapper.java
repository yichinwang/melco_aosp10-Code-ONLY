/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.chooseshortcut;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.ITBMAppsStatusUpdatedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 */

public class TBMAppsStatusUpdatedListenerWrapper extends ITBMAppsStatusUpdatedListener.Stub {
    private static final String LOG_TAG = TBMAppsStatusUpdatedListenerWrapper.class.getSimpleName();
    private final MainThreadExecutor mMainThreadExecutor;
    private TBMAppsStatusListener mTBMAppsStatusListener;

    public TBMAppsStatusUpdatedListenerWrapper(MainThreadExecutor mainThreadExecutor) {
        mMainThreadExecutor = mainThreadExecutor;
    }

    public void setTBMAppsStatusListener(TBMAppsStatusListener tbmAppsStatusListener) {
        GLog.d(LOG_TAG, "setListener(); listener = " + tbmAppsStatusListener);
        mTBMAppsStatusListener = tbmAppsStatusListener;
    }

    @Override
    public void onAppsStatusUpdated(int newCode) {
        GLog.d(LOG_TAG, "onAppsStatusUpdated(); newCode = " + newCode);
        mMainThreadExecutor.execute(() -> {
            if (mTBMAppsStatusListener != null) {
                mTBMAppsStatusListener.onStatusUpdated(newCode);
            }
        });
    }

    public void onDestroy() {
        GLog.d(LOG_TAG, "onDestroy();");
        mTBMAppsStatusListener = null;
    }

    public interface TBMAppsStatusListener {
        void onStatusUpdated(int i);
    }
}