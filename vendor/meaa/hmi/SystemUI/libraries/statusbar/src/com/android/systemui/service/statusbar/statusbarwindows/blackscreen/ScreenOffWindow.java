/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.statusbarwindows.blackscreen;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.Starter;
import com.android.systemui.service.statusbar.StatusBar;
import com.android.systemui.service.statusbar.utils.IsmServiceInstanceProvider;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindow;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

/**
 * Created by Pavlo Markin (pavlo.markin@globallogic.com)
 */
public class ScreenOffWindow implements MeaaStatusBarWindow {

    private static final String LOG_TAG = ScreenOffWindow.class.getSimpleName();
    private static final int DISPATCH_START_THRESHOLD_MS = 5000;
    private static final int DELAY_TO_HIDE_HINT_MS = 3000;
    private static final int DELAY_TO_SEND_BLACK_SCREEN_DISPLAYED = 100;

    private View mTouchScreenHintView;
    private ScreenOffTimeDateHandler mTimeDateHandler;
    private final Object SEND_BLACK_SCREEN_DISPLAYED_TOKEN = "send_black_screen_displayed_token";

    private final Runnable mEngModeRunnable =
            () -> dispatchStartActivityRequest(StatusBar.Constants.ENG_MODE);
    private final Runnable mDealerModeRunnable =
            () -> dispatchStartActivityRequest(StatusBar.Constants.DEALER_MODE);
    private final Runnable mHideTouchMeLabelRunnable = this::hideTouchMeLabel;

    private final ServiceButtonTouchEventHandler mDealerButtonsTouchEventHandler =
            new ServiceButtonTouchEventHandler();
    private final ServiceButtonTouchEventHandler mEngineerButtonsTouchEventHandler =
            new ServiceButtonTouchEventHandler();
    private BroadcastReceiver mTimeChangeReceiver;

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final ScreenOffWindow INSTANCE = new ScreenOffWindow();
    }

    private ScreenOffWindow() {
        super();
    }

    protected MeaaStatusBarWindow.OnCompleteCallback mOnCompleteCallback;
    protected final Handler mHandler = new Handler(Looper.getMainLooper());
    protected Context mContext;
    View mView;

    public void init(Context context) {
        mContext = context;
        mTimeDateHandler = new ScreenOffTimeDateHandler(context);
    }

    public void tearDown() {
        mTimeDateHandler.onDestroy();
        unregisterTimeChangeReceiver();
    }

    private final Runnable mBlackScreenUserDisplayedTask = () -> {
        hideTouchMeLabel();
        IInfotainmentStateManagerService ismService =
                IsmServiceInstanceProvider.getInstance().getIsmService();
        if (ismService == null) {
            GLog.d(LOG_TAG, "ismService == null");
            return;
        }
        try {
            if (mTimeDateHandler.isShowTimeDate()) {
                ismService.blackScreenDateAndTimeDisplayed();
                GLog.d(LOG_TAG, "blackScreenDateAndTimeDisplayed()");
            } else {
                ismService.blackScreenDisplayed();
                GLog.d(LOG_TAG, "blackScreenDisplayed()");
            }
        } catch (RemoteException e) {
            GLog.d(LOG_TAG, "ismService.blackScreenDisplayed() failed");
        }
    };

    private void turnOffBlackScreen() {
        mHandler.removeCallbacks(mBlackScreenUserDisplayedTask);
        requestRemoveBlackScreen();
        mDealerButtonsTouchEventHandler.resetTouchCount();
        mEngineerButtonsTouchEventHandler.resetTouchCount();
        unregisterTimeChangeReceiver();
        if (mOnCompleteCallback != null) {
            mOnCompleteCallback.complete();
        }
    }

    private void requestRemoveBlackScreen() {
        GLog.d(LOG_TAG, "requestRemoveBlackScreen()");
        IInfotainmentStateManagerService ismService =
                IsmServiceInstanceProvider.getInstance().getIsmService();
        if (ismService == null) {
            GLog.d(LOG_TAG, "ismService == null");
            return;
        }
        try {
            ismService.notifyBlackScreenState(false);
            GLog.d(LOG_TAG, "notifyBlackScreenState() false");
        } catch (RemoteException e) {
            GLog.w(LOG_TAG, "Request to ISM failed");
        }
    }

    private View.OnTouchListener getServiceModeOnTouchListener() {
        return new View.OnTouchListener() {
            final ScreenOffWindow.ServiceButtonTouchEventHandler.EndTouchEventCallback
                    endTouchEventCallback = ScreenOffWindow.this::turnOffBlackScreen;

            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (R.id.bottom_start == v.getId() || R.id.top_end == v.getId()) {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        mDealerButtonsTouchEventHandler.startTouchEvent(
                                () -> mHandler.postDelayed(mDealerModeRunnable, DISPATCH_START_THRESHOLD_MS));
                    } else if (event.getAction() == MotionEvent.ACTION_UP) {
                        mDealerButtonsTouchEventHandler.endTouchEvent(endTouchEventCallback,
                                () -> mHandler.removeCallbacks(mDealerModeRunnable));
                    }
                } else {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        mEngineerButtonsTouchEventHandler.startTouchEvent(
                                () -> mHandler.postDelayed(mEngModeRunnable, DISPATCH_START_THRESHOLD_MS));
                    } else if (event.getAction() == MotionEvent.ACTION_UP) {
                        mEngineerButtonsTouchEventHandler.endTouchEvent(endTouchEventCallback,
                                () -> mHandler.removeCallbacks(mEngModeRunnable));
                    }
                }
                return true;
            }
        };
    }

    private void dispatchStartActivityRequest(final String mode) {
        GLog.w(LOG_TAG, "dispatchStartActivityRequest() " + mode);
        Intent intent = new Intent();

        switch (mode) {
            case StatusBar.Constants.ENG_MODE:
                intent.setClassName(
                        mContext.getString(R.string.engineering_mode_package),
                        mContext.getString(R.string.engineering_mode_activity_name));
                break;
            case StatusBar.Constants.DEALER_MODE:
                intent.setClassName(
                        mContext.getString(R.string.dealer_mode_package),
                        mContext.getString(R.string.dealer_mode_activity_name));
                break;
        }
        try {
            boolean activityExists =
                    intent.resolveActivityInfo(mContext.getPackageManager(), 0) != null;
            GLog.w(LOG_TAG, "activityExists= " + activityExists);
            if (activityExists) {
                Starter.getInstance().startActivity(mContext, intent);
                turnOffBlackScreen();
            } else {
                GLog.w(LOG_TAG, "application is not found for mode= " + mode);
            }
        } catch (ActivityNotFoundException e) {
            GLog.w(LOG_TAG, "activity is not found for mode=" + mode, e);
        }
    }

    public static ScreenOffWindow getInstance() {
        return LazyHolder.INSTANCE;
    }

    @Override
    public void onStart(ViewGroup parent, OnCompleteCallback c) {
        GLog.d(LOG_TAG, "onStart()");
        mOnCompleteCallback = c;
        View view = getView(parent);
        parent.addView(view);
        if (mTimeDateHandler.isShowTimeDate()) {
            registerTimeChangeReceiver();
        }
        showTouchMeLabel();
        mHandler.postAtTime(this::sendScreenOffDisplayed, SEND_BLACK_SCREEN_DISPLAYED_TOKEN,
                SystemClock.uptimeMillis() + DELAY_TO_SEND_BLACK_SCREEN_DISPLAYED);
        mHandler.postDelayed(mBlackScreenUserDisplayedTask, DELAY_TO_HIDE_HINT_MS);
    }

    private void sendScreenOffDisplayed() {
        GLog.d(LOG_TAG, "screenOffDisplayed()");
        IInfotainmentStateManagerService ismService =
                IsmServiceInstanceProvider.getInstance().getIsmService();
        if (ismService != null) {
            try {
                ismService.screenOffDisplayed();
            } catch (RemoteException e) {
                GLog.d(LOG_TAG, e.getLocalizedMessage());
            }
        } else {
            GLog.d(LOG_TAG, "ismService == null");
        }
        GLog.d(LOG_TAG, "screenOffDisplayed() - end");
    }

    @Override
    public void onTerminate() {
        GLog.d(LOG_TAG, "onTerminate()");
        hideTouchMeLabel();
        mHandler.removeCallbacks(mBlackScreenUserDisplayedTask);
        unregisterTimeChangeReceiver();
        mHandler.removeCallbacksAndMessages(SEND_BLACK_SCREEN_DISPLAYED_TOKEN);
    }

    protected View getView(ViewGroup parent) {
        mView = LayoutInflater.from(mContext).inflate(R.layout.screen_off_layout, parent, false);
        mView.setOnClickListener(v -> {
            GLog.d(LOG_TAG, "onClick()");
            turnOffBlackScreen();
        });

        View[] engineerModeButtonViews = new View[]{
                mView.findViewById(R.id.top_start),
                mView.findViewById(R.id.bottom_end)
        };
        for (View engineerModeButtonView : engineerModeButtonViews) {
            engineerModeButtonView.setOnTouchListener(getServiceModeOnTouchListener());
        }

        View[] dealerModeButtonViews = new View[]{
                mView.findViewById(R.id.top_end),
                mView.findViewById(R.id.bottom_start)
        };
        for (View dealerModeButtonView : dealerModeButtonViews) {
            dealerModeButtonView.setOnTouchListener(getServiceModeOnTouchListener());
        }
        mTouchScreenHintView = mView.findViewById(R.id.touch_screen_hint);

        if (mTouchScreenHintView != null
                && mTouchScreenHintView instanceof TextView) {
            ((TextView) mTouchScreenHintView).setText(mView.getContext()
                    .getString(hmi.common.resources.R.string.status_bar_turned_off_screen_hint));
        }
        mTimeDateHandler.configureDateTimeAppearance(mView);
        return mView;
    }

    private void hideTouchMeLabel() {
        GLog.d(LOG_TAG, "hideTouchMeLabel()");
        if (mTouchScreenHintView != null) {
            mTouchScreenHintView.setVisibility(View.GONE);
        } else {
            GLog.d(LOG_TAG, "mTouchScreenHintView == null");
        }
    }

    private void showTouchMeLabel() {
        GLog.d(LOG_TAG, "showTouchMeLabel()");
        if (mTouchScreenHintView != null) {
            mTouchScreenHintView.setVisibility(View.VISIBLE);
        } else {
            GLog.d(LOG_TAG, "mTouchScreenHintView == null");
        }
    }

    public void showTouchMeHint() {
        showTouchMeLabel();
        mHandler.removeCallbacks(mHideTouchMeLabelRunnable);
        mHandler.postDelayed(mHideTouchMeLabelRunnable, DELAY_TO_HIDE_HINT_MS);
    }

    public void hideTouchMeHint() {
        mHandler.removeCallbacks(mHideTouchMeLabelRunnable);
        hideTouchMeLabel();
    }

    private void registerTimeChangeReceiver() {
        GLog.d(LOG_TAG, "registerTimeChangeReceiver()");
        mTimeChangeReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                mTimeDateHandler.configureDateTimeAppearance(mView);
            }
        };
        IntentFilter timeSetFilter = new IntentFilter(Intent.ACTION_TIME_CHANGED);
        timeSetFilter.addAction(Intent.ACTION_LOCALE_CHANGED);
        timeSetFilter.addAction(Intent.ACTION_TIME_TICK);
        mContext.registerReceiver(mTimeChangeReceiver, timeSetFilter);
    }

    private void unregisterTimeChangeReceiver() {
        GLog.d(LOG_TAG, "unregisterTimeChangeReceiver()");
        if (mTimeChangeReceiver != null) {
            mContext.unregisterReceiver(mTimeChangeReceiver);
            mTimeChangeReceiver = null;
        }
    }

    private static class ServiceButtonTouchEventHandler {
        private final int mThresholdTouchAmount = 2;

        private int mCurrentTouchAmount = 0;

        void startTouchEvent(StartActionCallback startActionCallback) {
            GLog.d(LOG_TAG, "startTouchEvent()");
            GLog.d(LOG_TAG, "mCurrentTouchAmount=" + mCurrentTouchAmount);
            mCurrentTouchAmount++;
            if (mCurrentTouchAmount == mThresholdTouchAmount) {
                GLog.d(LOG_TAG, "onStartAction()");
                startActionCallback.onStartAction();
            }
        }

        void endTouchEvent(EndTouchEventCallback endTouchEventCallback,
                           EndActionCallback endActionCallback) {
            GLog.d(LOG_TAG, "endTouchEvent()");
            GLog.d(LOG_TAG, "mCurrentTouchAmount=" + mCurrentTouchAmount);
            mCurrentTouchAmount--;
            if (mCurrentTouchAmount == mThresholdTouchAmount - 1) {
                GLog.d(LOG_TAG, "onEndAction()");
                endActionCallback.onEndAction();
            }
            GLog.d(LOG_TAG, "onEndTouchEvent()");
            endTouchEventCallback.onEndTouchEvent();
        }

        void resetTouchCount() {
            mCurrentTouchAmount = 0;
        }

        interface StartActionCallback {
            void onStartAction();
        }

        interface EndActionCallback {
            void onEndAction();
        }

        interface EndTouchEventCallback {
            void onEndTouchEvent();
        }
    }
}
