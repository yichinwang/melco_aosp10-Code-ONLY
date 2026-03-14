/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.support;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.android.systemui.SysUiServiceProvider;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;

import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.EXTRA_REMOTE_VIEW;

/**
 * Created by Oleksandr.Strelchuk@globallogic.com.
 */
public final class StatusBarViewsUpdater {
    private static final String TAG = StatusBarViewsUpdater.class.getSimpleName();
    private static final int SHOW_TIME_IN_STATUS_BAR_VALUE_LABEL = 1;
    private final String mPackageName;

    private ISystemSettingServiceInterface mSystemSettingServiceInterface;

    private boolean mIsShowClockInStatusBar = false;
    private boolean mIsCustomClockView = false;

    private final Map<String, RemoteViews> mDriverContentView = new HashMap<>();
    private final Map<String, RemoteViews> mPassengerContentView = new HashMap<>();
    private RemoteViews mTimeContentView;
    private StatusBarViewChangedListener mStatusBarViewChangedListener;
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mSSCallback;

    private Handler mH = new Handler(Looper.getMainLooper());
    private RemoteSubscription mSystemSettingServiceListener;


    public StatusBarViewsUpdater(Context context) {
        mPackageName = context.getPackageName();
        initStatusBarClock(context);
    }

    public void setStatusBarViewChangedListener(StatusBarViewChangedListener statusBarViewChangedListener) {
        GLog.d(TAG, "setStatusBarViewChangedListener: " + statusBarViewChangedListener);
        mH.post(() -> {
            mStatusBarViewChangedListener = statusBarViewChangedListener;
            mDriverContentView.forEach((k,v) -> notifyDriverViewUpdated(v, k));
            mPassengerContentView.forEach((k,v) -> notifyPassengerViewUpdated(v, k));
            notifyTimeViewUpdated(mTimeContentView);
        });
    }

    public void removeStatusBarView(String category, String slot) {
        mH.post(() -> {
            if (category != null && slot != null) {
                switch (category) {
                    case StatusBarSupport.CATEGORY_DRIVER:
                        mDriverContentView.remove(slot);
                        notifyDriverViewUpdated(null, slot);
                        break;
                    case StatusBarSupport.CATEGORY_PASSENGER:
                        mPassengerContentView.remove(slot);
                        notifyPassengerViewUpdated(null, slot);
                        break;
                }
            }
        });
    }

    public void addStatusBarTimeView(Bundle viewData, boolean show) {
        mH.post(() -> {
            RemoteViews contentView = viewData.getParcelable(EXTRA_REMOTE_VIEW);
            if (contentView == null) {
                mIsCustomClockView = false;
                GLog.d(TAG, "mIsShowClockInStatusBar=" + mIsShowClockInStatusBar + ",isSupportVisibility=" + show);
                createTimeView(show);
            } else {
                GLog.d(TAG, "add custom clock view =" + contentView);
                mTimeContentView = contentView;
                mIsCustomClockView = true;
                notifyTimeViewUpdated(contentView);
            }
        });
    }

    public void addStatusBarView(String category, String slot, Bundle viewData) {
        mH.post(() -> {
            if (category != null && slot != null) {
                final RemoteViews remoteViews = viewData.getParcelable(EXTRA_REMOTE_VIEW);
                switch (category) {
                    case StatusBarSupport.CATEGORY_DRIVER:
                        mDriverContentView.put(slot, remoteViews);
                        notifyDriverViewUpdated(remoteViews, slot);
                        break;
                    case StatusBarSupport.CATEGORY_PASSENGER:
                        mPassengerContentView.put(slot, remoteViews);
                        notifyPassengerViewUpdated(remoteViews, slot);
                        break;
                }
            }
        });
    }

    private void notifyDriverViewUpdated(RemoteViews timeRemoteViews, String slot) {
        if (mStatusBarViewChangedListener != null) {
            mStatusBarViewChangedListener.onDriverViewUpdated(timeRemoteViews, slot);
        }
    }

    private void notifyPassengerViewUpdated(RemoteViews timeRemoteViews, String slot) {
        if (mStatusBarViewChangedListener != null) {
            mStatusBarViewChangedListener.onPassengerViewUpdated(timeRemoteViews, slot);
        }
    }

    private void notifyTimeViewUpdated(RemoteViews timeRemoteViews) {
        if (mStatusBarViewChangedListener != null) {
            mStatusBarViewChangedListener.onTimeViewUpdated(timeRemoteViews, mIsCustomClockView);
        }
    }

    private void initStatusBarClock(Context context) {
        GLog.d(TAG, "initStatusBarClock");
        mPlatformServicesManager = SysUiServiceProvider
                .getComponent(context, PlatformServicesManager.class);
        mPlatformServicesManager.subscribeSystemSettingsService(mSSCallback = binder -> {
            if (binder != null) {
                mSystemSettingServiceInterface =
                        ISystemSettingServiceInterface.Stub.asInterface(binder);
                try {
                    if (mSystemSettingServiceInterface != null) {
                        mSystemSettingServiceListener = new RemoteSubscription(this);
                        mSystemSettingServiceInterface.subscribe(mSystemSettingServiceListener);

                        int valueLabels = mSystemSettingServiceInterface.getStatus(
                                SysInterfaceConstant.Kind.SHOW_TIME_IN_STATUS_BAR);
                        createTimeView(valueLabels == SHOW_TIME_IN_STATUS_BAR_VALUE_LABEL);
                    }
                } catch (RemoteException e) {
                    GLog.w(TAG, "remoteException");
                }
            }
        });
    }

    public void createTimeView(boolean isShowClockInStatusBar) {
        mIsShowClockInStatusBar = isShowClockInStatusBar;
        GLog.d(TAG, "createTimeView: mIsShowClockInStatusBar:"+ mIsShowClockInStatusBar);
        if (!mIsCustomClockView) {
            if (mIsShowClockInStatusBar) {
                mTimeContentView = new RemoteViews(mPackageName, R.layout.meaa_clock);
            } else {
                mTimeContentView = null;
            }
            GLog.d(TAG, "createTimeView: mTimeContentView:" + mTimeContentView);
            notifyTimeViewUpdated(mTimeContentView);
        }
    }

    public void onDestroy() {
        if (mPlatformServicesManager != null && mSSCallback != null) {
            mPlatformServicesManager.unsubscribe(mSSCallback);
            mPlatformServicesManager = null;
            mSSCallback = null;
        }

        if (mSystemSettingServiceInterface != null && mSystemSettingServiceListener != null) {
            try {
                mSystemSettingServiceInterface.unsubscribe(mSystemSettingServiceListener);
                mSystemSettingServiceListener = null;
            } catch (RemoteException e) {
                GLog.d(TAG, "onDestroy: RemoteException");
            }
        }
    }

    public interface StatusBarViewChangedListener {
        void onDriverViewUpdated(RemoteViews rv, String slotName);
        void onPassengerViewUpdated(RemoteViews rv, String slotName);
        void onTimeViewUpdated(RemoteViews rv, boolean isCustomView);
    }

    private static class RemoteSubscription extends ISystemSettingServiceListener.Stub {

        private WeakReference<StatusBarViewsUpdater> mStatusBarViewsUpdaterWeakReference;

        RemoteSubscription(StatusBarViewsUpdater statusBarViewsUpdater) {
            mStatusBarViewsUpdaterWeakReference = new WeakReference<>(statusBarViewsUpdater);
        }

        @Override
        public void notifyStatus(int kind, int value) throws RemoteException {
            switch (kind) {
                case SysInterfaceConstant.Kind.SHOW_TIME_IN_STATUS_BAR:
                    GLog.d(TAG, "SystemSettingServiceListener " +
                            "SHOW_TIME_IN_STATUS_BAR kind = ["
                            + kind + "], value = [" + value + "] " + this);
                    StatusBarViewsUpdater statusBarViewsUpdater = mStatusBarViewsUpdaterWeakReference.get();
                    if (statusBarViewsUpdater != null) {
                        statusBarViewsUpdater.createTimeView(value == SHOW_TIME_IN_STATUS_BAR_VALUE_LABEL);
                    } else {
                        GLog.w(TAG, "notifyStatus callback was killed by GC");
                    }
                    break;
            }
        }
    }
}
