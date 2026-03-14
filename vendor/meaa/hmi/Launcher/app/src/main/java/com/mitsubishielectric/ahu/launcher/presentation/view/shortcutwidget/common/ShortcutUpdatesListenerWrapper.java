/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.IShortcutUpdatesListener;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutUpdatesListenerWrapper extends IShortcutUpdatesListener.Stub {
    private static final String TAG = ShortcutUpdatesListenerWrapper.class.getSimpleName();
    private final MainThreadExecutor mMainThreadExecutor;
    private ShortcutUpdatesListener mListener;

    public ShortcutUpdatesListenerWrapper(MainThreadExecutor mainThreadExecutor) {
        mMainThreadExecutor = mainThreadExecutor;
    }

    public void setListener(ShortcutUpdatesListener listener) {
        mMainThreadExecutor.execute(() -> {
            GLog.d(TAG, "setListener(); listener = " + listener);
            mListener = listener;
        });
    }

    @Override
    public void onShortcutUpdated(int id) {
        GLog.d(TAG, "onShortcutUpdated(); id = " + id);
        mMainThreadExecutor.execute(() -> {
            if (mListener != null) {
                GLog.d(TAG, "onShortcutUpdated(); notify listener: " + mListener);
                mListener.onShortcutUpdated(id);
            }
        });
    }

    @Override
    public void onShortcutRemoved(int id) {
        GLog.d(TAG, "onShortcutRemoved(); id = " + id);
        mMainThreadExecutor.execute(() -> {
            if (mListener != null) {
                GLog.d(TAG, "onShortcutRemoved(); notify listener: " + mListener);
                mListener.onShortcutRemoved(id);
            }
        });
    }

    @Override
    public void onListenerRegistered() {
        GLog.d(TAG, "onListenerRegistered();");
        mMainThreadExecutor.execute(() -> {
            if (mListener != null) {
                GLog.d(TAG, "onListenerRegistered(); notify listener: " + mListener);
                mListener.onListenerRegistered();
            }
        });
    }

    public void destroy() {
        mMainThreadExecutor.execute(() -> {
            GLog.d(TAG, "destroy(); listener = " + mListener);
            mListener = null;
        });
    }

    public abstract static class ShortcutUpdatesListener {
        protected void onShortcutUpdated(int id) {

        }

        protected void onShortcutRemoved(int id) {

        }

        protected void onListenerRegistered() {

        }
    }
}
