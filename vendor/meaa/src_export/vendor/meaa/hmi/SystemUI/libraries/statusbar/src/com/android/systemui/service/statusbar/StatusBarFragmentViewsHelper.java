/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Pair;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RemoteViews;
import android.widget.TextView;

import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.statusbar.meaastatusbarservice.IInfoAreaListener;
import com.android.systemui.service.statusbar.meaastatusbarservice.IMeaaStatusBarService;
import com.android.systemui.service.statusbar.meaastatusbarservice.MeaaStatusBarService;
import com.android.systemui.service.statusbar.support.StatusBarViewsUpdater;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.lang.ref.WeakReference;
import java.util.List;

import static com.android.systemui.service.statusbar.StatusBar.Constants.CUSTOM_CLOCK_VIEW;

/**
 * Created by artur.menchenko@globallogic.com.
 */
@SuppressLint("InflateParams")
public final class StatusBarFragmentViewsHelper {
    public static final String TAG = StatusBarFragmentViewsHelper.class.getSimpleName();

    private Context mContext;

    private LinearLayout mDriverNotificationView;
    private LinearLayout mPassengerNotificationView;
    private FrameLayout mInfoNotificationView;
    private FrameLayout mTimeNotificationArea;
    private TextView mInfoExternalTempTextView;
    private FrameLayout mExternalTempContainer;

    private List<Pair<String, StatusBarSlot>> mDriverSlots;
    private List<Pair<String, StatusBarSlot>> mPassengerSlots;
    private OnViewsUpdatedListener mOnViewsUpdatedListener;
    private IMeaaStatusBarService mMeaaStatusBarService;
    private StatusBarViewsUpdater mStatusBarViewsUpdater;
    private final InfoAreaListener mInfoAreaListener = new InfoAreaListener(this);
    private ServiceConnection mMeaaStatusBarServiceConnection;
    private final Handler mH = new Handler(Looper.getMainLooper());
    private View mTimeView;

    void init(Context context) {
        GLog.d(TAG, "init: " + mContext);

        initMeaaStatusBarServiceConnectionIfNeeded(context);
        if (context.equals(mContext)) {
            GLog.d(TAG, "init: skip " + mContext);
            updateInfoExternalTempTextView();
            return;
        }
        mContext = context;
        mStatusBarViewsUpdater = SysUiServiceProvider.getComponent(mContext,
                StatusBarViewsUpdater.class);
        if (mStatusBarViewsUpdater != null) {
            mStatusBarViewsUpdater.setStatusBarViewChangedListener(mStatusBarViewChangedListener);
        }
        initNotificationViews();
        initSlots();
        createSlotViewContainers(mDriverSlots, mDriverNotificationView);
        createSlotViewContainers(mPassengerSlots, mPassengerNotificationView);
    }

    public void setTimeNotificationArea(FrameLayout timeNotificationArea) {
        mTimeNotificationArea = timeNotificationArea;
    }

    void tearDown() {
        tearDownStatusBarServiceConnection();
        if (mOnViewsUpdatedListener != null) {
            mOnViewsUpdatedListener.onClearView();
        }
    }

    void onResume() {
        trySubscribeInfoAreaListener();
        if (mStatusBarViewsUpdater != null) {
            mStatusBarViewsUpdater.setStatusBarViewChangedListener(mStatusBarViewChangedListener);
        }
    }

    void onPause() {
        tryUnsubscribeInfoAreaListener();
        if (mStatusBarViewsUpdater != null) {
            mStatusBarViewsUpdater.setStatusBarViewChangedListener(null);
        }
    }

    void registerOnViewsUpdatedListener(OnViewsUpdatedListener listener) {
        mOnViewsUpdatedListener = listener;
        notifyDriverNotificationViewUpdated();
        notifyPassengerNotificationViewUpdated();
        notifyInfoNotificationViewUpdated();
        notifyTimeNotificationViewUpdated();
    }

    void updateTimeNotificationView() {
        notifyTimeNotificationViewUpdated();
    }

    private void initMeaaStatusBarServiceConnectionIfNeeded(Context context) {
        if (mMeaaStatusBarServiceConnection == null) {
            GLog.d(TAG, "initMeaaStatusBarServiceConnection()");
            Intent i = new Intent(context, MeaaStatusBarService.class);
            mMeaaStatusBarServiceConnection = new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder service) {
                    GLog.d(TAG, "IMeaaStatusBarService connected");
                    mMeaaStatusBarService = IMeaaStatusBarService.Stub.asInterface(service);
                    trySubscribeInfoAreaListener();
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {
                    GLog.d(TAG, "IMeaaStatusBarService disconnected");
                    mMeaaStatusBarService = null;
                }
            };
            context.bindService(i, mMeaaStatusBarServiceConnection, Context.BIND_AUTO_CREATE);
        }
    }

    private void tearDownStatusBarServiceConnection() {
        GLog.d(TAG, "tearDownStatusBarServiceConnection()");
        tryUnsubscribeInfoAreaListener();
        if (mMeaaStatusBarServiceConnection != null) {
            try {
                mContext.unbindService(mMeaaStatusBarServiceConnection);
            } catch (Exception ignored) {
            }
        }
        mMeaaStatusBarService = null;
        mMeaaStatusBarServiceConnection = null;
    }

    private void notifyDriverNotificationViewUpdated() {
        if (mOnViewsUpdatedListener != null && mDriverNotificationView != null) {
            mOnViewsUpdatedListener.onDriverViewUpdated(mDriverNotificationView);
        }
    }

    private void notifyPassengerNotificationViewUpdated() {
        if (mOnViewsUpdatedListener != null && mPassengerNotificationView != null) {
            mOnViewsUpdatedListener.onPassengerViewUpdated(mPassengerNotificationView);
        }
    }

    private void notifyInfoNotificationViewUpdated() {
        if (mOnViewsUpdatedListener != null && mInfoNotificationView != null) {
            mOnViewsUpdatedListener.onInfoViewUpdated(mInfoNotificationView);
        }
    }

    private void notifyTimeNotificationViewUpdated() {
        if (mOnViewsUpdatedListener != null && mTimeView != null) {
            mOnViewsUpdatedListener.onTimeViewUpdated(mTimeView);
        }
    }


    private void createSlotViewContainers(List<Pair<String, StatusBarSlot>> slotList, ViewGroup root) {
        for (Pair<String, StatusBarSlot> driverSlot : slotList) {
            final int w = driverSlot.second.getWidth();
            final int h = driverSlot.second.getHeight();
            final int marginStart = driverSlot.second.getMarginStart();
            final int marginEnd = driverSlot.second.getMarginEnd();
            final ViewGroup slotContainer = createSlotContainer(w, h, marginStart, marginEnd);
            slotContainer.setVisibility(View.INVISIBLE);
            root.addView(slotContainer);
        }
    }

    private void trySubscribeInfoAreaListener() {
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.registerInfoAreaListener(mInfoAreaListener);
                GLog.d(TAG, "trySubscribeInfoAreaListener()");
            } catch (RemoteException e) {
                GLog.w(TAG, "trySubscribeInfoAreaListener() failed");
            }
        }
    }

    private void tryUnsubscribeInfoAreaListener() {
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.unregisterInfoAreaListener(mInfoAreaListener);
                GLog.d(TAG, "tryUnsubscribeInfoAreaListener()");
            } catch (RemoteException e) {
                GLog.w(TAG, "tryUnsubscribeInfoAreaListener() failed");
            }
        }
    }

    private StatusBarViewsUpdater.StatusBarViewChangedListener mStatusBarViewChangedListener =
            new StatusBarViewsUpdater.StatusBarViewChangedListener() {
        @Override
        public void onDriverViewUpdated(RemoteViews rv, String slotName) {
            mH.post(() -> {
                ViewGroup slotContainer = (ViewGroup) mDriverNotificationView
                        .getChildAt(getSlotIndexInternal(mDriverSlots, slotName));
                slotContainer.removeAllViews();
                if (rv != null) {
                    slotContainer.setVisibility(View.VISIBLE);
                    View localContentView = rv.apply(mContext, slotContainer);
                    slotContainer.addView(localContentView,
                            new FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    Gravity.CENTER_VERTICAL));
                } else {
                    slotContainer.setVisibility(View.INVISIBLE);
                }
                notifyDriverNotificationViewUpdated();
            });
        }

        @Override
        public void onPassengerViewUpdated(RemoteViews rv, String slotName) {
            mH.post(() -> {
                ViewGroup slotContainer = (ViewGroup) mPassengerNotificationView
                        .getChildAt(getSlotIndexInternal(mPassengerSlots, slotName));
                if (slotContainer != null) {
                    slotContainer.removeAllViews();
                } else {
                    GLog.w(TAG, "onPassengerViewUpdated() onPassengerViewUpdated null");
                    return;
                }
                if (rv != null) {
                    slotContainer.setVisibility(View.VISIBLE);
                    View localContentView = rv.apply(mContext, slotContainer);
                    slotContainer.addView(localContentView,
                            new FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    Gravity.CENTER_VERTICAL));
                } else {
                    slotContainer.setVisibility(View.INVISIBLE);
                }
                notifyPassengerNotificationViewUpdated();
            });
        }

        @Override
        public void onTimeViewUpdated(RemoteViews rv, boolean isCustomView) {
            mH.post(() -> {
                if (mTimeNotificationArea != null) {
                    mTimeNotificationArea.removeAllViews();
                    if (rv != null) {
                        mTimeView = rv.apply(mContext, mTimeNotificationArea);
                        if (isCustomView) {
                            mTimeView.setTag(CUSTOM_CLOCK_VIEW);
                        }
                    }
                    notifyTimeNotificationViewUpdated();
                }
            });
        }
    };

    private static class InfoAreaListener extends IInfoAreaListener.Stub {
        private WeakReference<StatusBarFragmentViewsHelper> mRef;

        private InfoAreaListener(StatusBarFragmentViewsHelper statusBarFragmentViewsHelper) {
            mRef = new WeakReference<>(statusBarFragmentViewsHelper);
        }

        @Override
        public void onInfoViewUpdated(RemoteViews rv) {
            final StatusBarFragmentViewsHelper statusBarFragmentViewsHelper = mRef.get();
            if (statusBarFragmentViewsHelper == null) {
                return;
            }

            statusBarFragmentViewsHelper.mH.post(() -> {
                statusBarFragmentViewsHelper.mInfoNotificationView.removeAllViews();
                if (rv != null) {
                    final View localContentView = rv.apply(statusBarFragmentViewsHelper.mContext,
                            statusBarFragmentViewsHelper.mInfoNotificationView);
                    statusBarFragmentViewsHelper.mInfoNotificationView.addView(localContentView,
                            new FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT));
                }
                statusBarFragmentViewsHelper.notifyInfoNotificationViewUpdated();
            });
        }

        @Override
        public void showTemperature(String temperature) {
            final StatusBarFragmentViewsHelper statusBarFragmentViewsHelper = mRef.get();
            if (statusBarFragmentViewsHelper == null) {
                return;
            }
            statusBarFragmentViewsHelper.mH.post(() -> {
                if (temperature != null && !temperature.isEmpty()) {
                    statusBarFragmentViewsHelper.mInfoExternalTempTextView.setText(temperature);
                    if (statusBarFragmentViewsHelper.mExternalTempContainer.getParent() == null) {
                        statusBarFragmentViewsHelper.mInfoNotificationView.addView(
                                statusBarFragmentViewsHelper.mExternalTempContainer,
                                new FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT));
                    }
                } else {
                    statusBarFragmentViewsHelper.mInfoNotificationView
                            .removeView(statusBarFragmentViewsHelper.mExternalTempContainer);
                }
                statusBarFragmentViewsHelper.notifyInfoNotificationViewUpdated();
            });
        }
    };

    private ViewGroup createSlotContainer(int width, int height, int marginStart, int marginEnd) {
        final FrameLayout frameLayout = new FrameLayout(mContext);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(width, height);
        layoutParams.leftMargin = marginStart;
        layoutParams.rightMargin = marginEnd;
        frameLayout.setLayoutParams(layoutParams);
        return frameLayout;
    }

    private void initNotificationViews() {
        mDriverNotificationView = generateNotificationView();
        mPassengerNotificationView = generateNotificationView();
        mInfoNotificationView = generateInfoNotificationView();
        initInfoExternalTemp();
    }

    private void updateInfoExternalTempTextView() {
        GLog.d(TAG, "updateInfoExternalTempTextView");
        mInfoExternalTempTextView.setTypeface(mContext.getResources().getFont(hmi.common.resources.
                R.font.base_bk));

        mInfoExternalTempTextView.setTextColor(mContext.getColor(hmi.common.resources.
                R.color.color_status_bar_alert_box_active_fg_text_color_1));

    }

    private void initInfoExternalTemp() {
        mExternalTempContainer = (FrameLayout) LayoutInflater.from(mContext).inflate(
                R.layout.meaa_sb_external_temp_item, null, false);
        mInfoExternalTempTextView = (TextView) mExternalTempContainer.findViewById(R.id.ext_temp);
        if (!TextUtils.isEmpty(mInfoExternalTempTextView.getText())) {
            mInfoNotificationView.addView(mExternalTempContainer);
        }
    }

    private FrameLayout generateInfoNotificationView() {
        final FrameLayout frameLayout = new FrameLayout(mContext);
        frameLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        return frameLayout;
    }

    private void initSlots() {
        mDriverSlots = StatusBarSlotsParser
                .parseStatusBarSlots(mContext, R.xml.status_bar_driver_slots);
        mPassengerSlots = StatusBarSlotsParser
                .parseStatusBarSlots(mContext, R.xml.status_bar_passenger_slots);
    }

    private int getSlotIndexInternal(List<Pair<String, StatusBarSlot>> slotList, String slotName) {
        for (int i = 0; i < slotList.size(); i++) {
            final Pair<String, StatusBarSlot> slot = slotList.get(i);
            if (slot.first.equals(slotName)) {
                return i;
            }
        }
        return -1;
    }

    private LinearLayout generateNotificationView() {
        final LinearLayout linearLayout = new LinearLayout(mContext);
        linearLayout.setGravity(Gravity.CENTER_VERTICAL);
        linearLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return linearLayout;
    }

    public interface OnViewsUpdatedListener {
        void onDriverViewUpdated(View v);

        void onPassengerViewUpdated(View v);

        void onInfoViewUpdated(View v);

        void onTimeViewUpdated(View v);

        void onClearView();
    }
}
