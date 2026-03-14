/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.controllers;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.EXTRA_TOP_TASK_PACKAGE;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.TOP_TASK_CHANGED_ACTION;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class ScrollResetController {

    private static final String TAG = ScrollResetController.class.getSimpleName();

    private Context mContext;
    private String mTopPackageName;

    private final Set<ScrollResetControllerNotifier> mSubscribers = new HashSet<>();
    private final List<String> mExceptionsList = Arrays.asList(PACKAGE_CAMERA);

    private final BroadcastReceiver mTopTaskChanged = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            onTopPackageChanged(intent.hasExtra(EXTRA_TOP_TASK_PACKAGE) ? intent.getStringExtra(EXTRA_TOP_TASK_PACKAGE): null);
        }
    };

    private void onTopPackageChanged(String topPackageName) {
        GLog.d(TAG, "onTopPackageChanged: " + topPackageName);

        if (topPackageName != null &&
                !mContext.getPackageName().equals(topPackageName) &&
                !mExceptionsList.contains(topPackageName)) {
            GLog.d(TAG, "onTopPackageChanged, inside if block " + topPackageName);
            notifySubscribers();
            mTopPackageName = topPackageName;
        }
    }

    private ScrollResetController() {}

    public static ScrollResetController getInstance() {
        return HOLDER.sInstance;
    }

    public void init(Context context) {
        mContext = context;
        GLog.d(TAG, "init()");
        mContext.registerReceiver(mTopTaskChanged, new IntentFilter(TOP_TASK_CHANGED_ACTION));
    }

    public void subscribeScrollResetNotifier(ScrollResetControllerNotifier scrollResetNotifier) {
        GLog.d(TAG, "subscribeScrollResetNotifier(): numberOfSubscribers=" + mSubscribers.size());
        mSubscribers.add(scrollResetNotifier);
    }

    public void unsubscribeScrollResetNotifier(ScrollResetControllerNotifier scrollResetNotifier) {
        GLog.d(TAG, "unsubscribeScrollResetNotifier(): numberOfSubscribers=" + mSubscribers.size());
        mSubscribers.remove(scrollResetNotifier);
    }

    public boolean shouldRestoreState() {
        return mContext.getPackageName().equals(mTopPackageName);
    }

    private void notifySubscribers() {
        GLog.d(TAG, "notifySubscribers()");
        mSubscribers.forEach(ScrollResetControllerNotifier::notifyShouldResetRecyclerViewScroll
        );
    }

    public interface ScrollResetControllerNotifier {
        void notifyShouldResetRecyclerViewScroll();
    }

    private static class HOLDER {
        @SuppressLint("StaticFieldLeak")
        private static final ScrollResetController sInstance = new ScrollResetController();
    }
}
