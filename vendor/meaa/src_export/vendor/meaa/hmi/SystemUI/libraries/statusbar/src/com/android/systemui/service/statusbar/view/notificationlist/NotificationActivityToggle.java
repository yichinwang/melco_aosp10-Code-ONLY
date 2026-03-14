/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.view.notificationlist;

import static com.android.systemui.service.statusbar.view.notificationlist.MeaaNotificationActivity.NOTIFICATION_SHUTDOWN_EXTRA_KEY;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import androidx.lifecycle.Lifecycle;

import com.android.systemui.service.statusbar.Starter;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 */
public final class NotificationActivityToggle {
    private static final String TAG = NotificationActivityToggle.class.getSimpleName();
    private Lifecycle mActivityLifecycle;
    private final Context mContext;
    private long mClickMemory = 0;

    public NotificationActivityToggle(Context context) {
        mContext = context;
    }

    void setNotificationActivityLifecycle(Lifecycle lifecycle) {
        mActivityLifecycle = lifecycle;
    }

    public void toggleNotificationActivity() {
        boolean shouldShutdown = mActivityLifecycle != null && mActivityLifecycle
                .getCurrentState().isAtLeast(Lifecycle.State.RESUMED);

        if (mActivityLifecycle == null) {
            GLog.d(TAG, "mActivityLifecycle is not ready. Just run NotificationActivity");
        } else {
            GLog.d(TAG, "ActivityLifecycle's state is " + mActivityLifecycle.getCurrentState());
        }

        final Intent intent = new Intent(mContext, MeaaNotificationActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(NOTIFICATION_SHUTDOWN_EXTRA_KEY, shouldShutdown);

        try {
            Starter.getInstance().startActivity(mContext, intent);
        } catch (ActivityNotFoundException e) {
            GLog.w(TAG, e.getLocalizedMessage());
        }
    }
}
