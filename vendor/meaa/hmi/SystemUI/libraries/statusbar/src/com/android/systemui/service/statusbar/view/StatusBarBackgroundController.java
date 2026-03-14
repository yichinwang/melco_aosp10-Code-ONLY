/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.view;

import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.View;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.lang.ref.WeakReference;
import java.util.Locale;

import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.StatusBarStyleEnum;

/**
 * Created by artur.menchenko@globallogic.com on 1/4/19.
 */
@SuppressWarnings({"WeakerAccess", "FieldCanBeLocal"})
public final class StatusBarBackgroundController {
    private static final String TAG = StatusBarBackgroundController.class.getSimpleName();

    private static final int MAX_ALPHA = 255;
    private static final int MSG_CHANGE_STATUS_BAR_STYLE = 100;

    private WeakReference<View> mView;
    private int mInitialAlpha;

    public StatusBarBackgroundController(View view) {
        mView = new WeakReference<>(view);
        applyStatusBarBackground();
    }

    private int getTransparency(Resources resources) {
        return resources.getInteger(hmi.common.resources.R.integer.status_bar_transparency);
    }

    private boolean isUseTransparency(Resources resources) {
        return resources.getBoolean(hmi.common.resources.R.bool.use_status_bar_transparency);
    }

    private final Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            if (msg.what == MSG_CHANGE_STATUS_BAR_STYLE) {
                changeStatusBarStyle((StatusBarStyleEnum) msg.obj);
            }
        }
    };

    public void onStatusBarPanelOffsetChanged(double offset) {
        GLog.d(TAG, String.format(Locale.US,
                "onStatusBarPanelOffsetChanged() called with: offset = [%s]", offset));
        if (mInitialAlpha < MAX_ALPHA) {
            final int factor = MAX_ALPHA - mInitialAlpha;
            final int alpha = ((int) (offset * factor) + mInitialAlpha);
            adjustBackgroundAlpha(alpha);
        }
    }

    private void applyStatusBarBackground() {
        final View view = mView.get();
        if (view == null) {
            return;
        }
        final Resources resources = view.getResources();
        final int transparency = getTransparency(resources);
        final boolean useTransparency = isUseTransparency(resources);

        mInitialAlpha = useTransparency ? transparency : MAX_ALPHA;

        GLog.d(TAG, String.format(Locale.US,
                "applyStatusBarBackground() called with: transparency = %d, useTransparency[%b]",
                transparency, useTransparency));

        adjustBackgroundAlpha(mInitialAlpha);
    }

    private void changeStatusBarStyle(StatusBarStyleEnum style) {
        int transparency = MAX_ALPHA;
        View view = mView.get();
        if (view != null) {
            final Resources resources = view.getResources();
            switch (style) {
                case THEME_DEFAULT:
                    final boolean useTransparency = isUseTransparency(resources);
                    if (!useTransparency) {
                        break;
                    }
                case THEME_TRANSPARENT:
                    transparency = getTransparency(resources);
                    break;
            }
        }
        mInitialAlpha = transparency;
        adjustBackgroundAlpha(transparency);
    }

    private void adjustBackgroundAlpha(int alpha) {
        final View view = mView.get();
        final Drawable background;
        if (view == null || (background = view.getBackground()) == null) {
            return;
        }
        background.setAlpha(alpha);
    }

    public void setStatusBarStyle(int statusBarStyle) {
        GLog.d(TAG, "setStatusBarStyle(); style = " + statusBarStyle);
        mHandler.removeMessages(MSG_CHANGE_STATUS_BAR_STYLE);
        mHandler.obtainMessage(MSG_CHANGE_STATUS_BAR_STYLE,
                StatusBarStyleEnum.getStatusBarStyle(statusBarStyle)).sendToTarget();
    }

}
