/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.chooseshortcut;

import androidx.annotation.UiThread;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class OnChooseShortcutEvent {
    private static final String TAG = OnChooseShortcutEvent.class.getSimpleName();
    private OnChooseShortcutListener mListener;

    @UiThread
    public void set(OnChooseShortcutListener listener) {
        GLog.d(TAG, "set()");
        mListener = listener;
    }

    @UiThread
    public void clear() {
        GLog.d(TAG, "clear()");
        mListener = null;
    }

    public void onSelectShortcut(int shortcutId) {
        GLog.d(TAG, "onSelectShortcut(); shortcutId = " + shortcutId);
        mListener.onChooseShortcut(shortcutId);
    }
}