/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.statusbarwindows;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.AnyThread;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import com.android.systemui.service.statusbar.statusbarwindows.blackscreen.BlackScreenWindow;
import com.android.systemui.service.statusbar.statusbarwindows.blackscreen.ScreenOffWindow;
import com.android.systemui.service.statusbar.statusbarwindows.contextualtheme.ContextualThemeAnimationManager;
import com.android.systemui.service.statusbar.statusbarwindows.disclaimer.DisclaimerManager;
import com.android.systemui.service.statusbar.statusbarwindows.shutdownanimation.ShutdownAnimationManager;
import com.android.systemui.service.statusbar.statusbarwindows.splashscreen.SplashScreenManager;
import com.android.systemui.service.statusbar.statusbarwindows.startupanimation.StartupAnimationManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
import static android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
import static android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
import static android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
import static android.view.WindowManager.LayoutParams.FLAG_TOUCHABLE_WHEN_WAKING;
import static android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION;
import static android.view.WindowManager.LayoutParams.TYPE_BOOT_PROGRESS;

/**
 * Created by artur.menchenko@globallogic.com on 10/18/19.
 */
@SuppressWarnings("WeakerAccess")
final class MeaaStatusBarWindowsExecutor {
    private static final String LOG_TAG = MeaaStatusBarWindowsExecutor.class.getSimpleName();

    public static final int EXECUTOR_NO_FLAG = 0;
    public static final int EXECUTOR_BLACK_SCREEN_FLAG = 0x0000001;
    public static final int EXECUTOR_RVC_CAMERA_FLAG = 0x0000002;
    public static final int EXECUTOR_CONTEXTUAL_THEME_FLAG = 0x0000004;
    public static final int EXECUTOR_SPLASH_SCREEN_FLAG = 0x0000008;
    public static final int EXECUTOR_DISCLAIMER_FLAG = 0x0000020;
    public static final int EXECUTOR_SHUTDOWN_ANIMATION_FLAG = 0x0000040;
    public static final int EXECUTOR_STARTUP_ANIMATION_FLAG = 0x0000080;
    public static final int EXECUTOR_SCREEN_OFF_FLAG = 0x000100;
    public static final int EXECUTOR_POPUP_FLAG = 0x000200;

    private static final String PW_TOKEN = "process_windows_token";

    private static final List<Integer> sFlagsThatMustBeRescheduledIfInterrupted = Arrays.asList(
            EXECUTOR_CONTEXTUAL_THEME_FLAG,
            EXECUTOR_SPLASH_SCREEN_FLAG,
            EXECUTOR_DISCLAIMER_FLAG,
            EXECUTOR_STARTUP_ANIMATION_FLAG
    );

    private int mCurrentFlag = EXECUTOR_NO_FLAG;
    private int mStatusBarWindows;
    private final Callbacks mCallbacks;
    private final FrameLayout mSupportWindowView;
    private final SparseArray<MeaaStatusBarWindow> mStatusBarWindowsArray = new SparseArray<>();
    private final Object mProcessWindowsLock = new Object();
    private WindowManager mWindowManager;

    private final Handler mUIHandler = new Handler(Looper.getMainLooper());
    private boolean mSupportWindowViewAttached;
    private final AtomicBoolean mFullHMIEnabled = new AtomicBoolean(false);
    private final ExecutorService mSingleThreadExecutor = Executors.newSingleThreadExecutor();

    MeaaStatusBarWindowsExecutor(Context context, Callbacks callbacks) {
        if (mWindowManager == null) {
            mWindowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        }
        mCallbacks = callbacks;
        mSupportWindowView = new FrameLayout(context);
        mSupportWindowView.setBackgroundColor(Color.BLACK);
        attachSupportWindowView();
        initWindows();
    }

    @AnyThread
    void addFlag(int flag) {
        if ((mStatusBarWindows & flag) == 0) {
            //log only when flag is missing
            GLog.d(LOG_TAG, "addFlag " + getWindowsNames(flag));
        }
        synchronized (mProcessWindowsLock) {
            //do not allow to add flag when this flag already executed
            if (mCurrentFlag != flag) {
                mStatusBarWindows |= flag;
            }
            reportIfHMIVisible();
            requestProcessWindows();
        }
    }

    @AnyThread
    void removeFlag(int flag) {
        if ((mStatusBarWindows & flag) != 0) {
            //log only when flag is present
            GLog.d(LOG_TAG, "removeFlag " + getWindowsNames(flag));
        }
        synchronized (mProcessWindowsLock) {
            mStatusBarWindows &= ~flag;
            reportIfHMIVisible();
            requestProcessWindows();
        }
    }

    @AnyThread
    void enableRVC(boolean enable) {
        if (enable) {
            addFlag(EXECUTOR_RVC_CAMERA_FLAG);
        } else {
            removeFlag(EXECUTOR_RVC_CAMERA_FLAG);
        }
    }

    @AnyThread
    void enablePopup(boolean enable) {
        if (enable) {
            synchronized (mProcessWindowsLock) {
                if (mCurrentFlag == EXECUTOR_STARTUP_ANIMATION_FLAG ||
                        mCurrentFlag == EXECUTOR_SPLASH_SCREEN_FLAG ||
                        ((mCurrentFlag == EXECUTOR_NO_FLAG) && mFullHMIEnabled.get())) {
                    GLog.d(LOG_TAG, "enablePopup ignored, mCurrentFlag: "
                            + mCurrentFlag + ", nextFlagByPriority: " + getNextFlagByPriority());
                    return;
                }
            }
            addFlag(EXECUTOR_POPUP_FLAG);
        } else {
            removeFlag(EXECUTOR_POPUP_FLAG);
        }
    }

    @AnyThread
    void fullHMIEnabled(boolean enabled) {
        mFullHMIEnabled.set(enabled);
        mUIHandler.post(() -> {
            if (mCurrentFlag == EXECUTOR_RVC_CAMERA_FLAG) {
                GLog.d(LOG_TAG, "fullHMIEnabled() post. mCurrentFlag == RVC_CAMERA. Skip");
                return;
            }
            if (mFullHMIEnabled.get() && mStatusBarWindows == 0) {
                //No windows scheduled to be shown and UI should be shown
                //Detach black screen
                detachSupportWindowView();
            } else {
                attachSupportWindowView();
            }
        });
    }

    private void requestProcessWindows() {
        GLog.d(LOG_TAG, "requestProcessWindows()");
        mUIHandler.removeCallbacksAndMessages(PW_TOKEN);
        mUIHandler.postAtTime(this::processWindows, PW_TOKEN,
                100 /*almost in front of queue,
                 behind everything that is posted with 0 value*/);
    }

    private void processWindows() {
        GLog.d(LOG_TAG, "processWindows() mStatusBarWindows: "
                + getWindowsNames(mStatusBarWindows));
        mUIHandler.removeCallbacksAndMessages(PW_TOKEN);
        int currentFlag;
        int windowToTerminate = mCurrentFlag;
        synchronized (mProcessWindowsLock) {
            GLog.d(LOG_TAG, "mStatusBarWindows: " + Integer.toBinaryString(mStatusBarWindows));
            GLog.d(LOG_TAG, "mCurrentFlag " + Integer.toBinaryString(mCurrentFlag));

            if (mCurrentFlag != EXECUTOR_NO_FLAG) {
                /*  processWindows() started new cycle but current window is still active
                    This happens when new flag is added. If it is more priority flag, current window
                    will be rescheduled and new flag applied.
                    Otherwise we will stop execution thread until current window completes
                */
                if (mCurrentFlag != getNextFlagByPriority()) {
                    //new flag has higher priority than currently executed one
                    //reschedule current and start executing new

                    if ((mStatusBarWindows & EXECUTOR_RVC_CAMERA_FLAG) != 0
                            && sFlagsThatMustBeRescheduledIfInterrupted.contains(mCurrentFlag)) {
                        mStatusBarWindows |= mCurrentFlag;
                        GLog.d(LOG_TAG, "Window " + getWindowsNames(mCurrentFlag) +
                                " was interrupted and scheduled to be shown on next cycle");
                    }
                } else {
                    //current flag is still the most priority one and currently under execution
                    //do nothing
                    GLog.d(LOG_TAG, "Do nothing, most priority flag is already applied: "
                            + getWindowsNames(mCurrentFlag));
                    return;
                }
            }
            mCurrentFlag = getNextFlagByPriority();
            currentFlag = mCurrentFlag;
        }
        if (windowToTerminate != EXECUTOR_NO_FLAG) {
            terminateWindow(windowToTerminate);
        }
        GLog.d(LOG_TAG, "Executing " + getWindowsNames(currentFlag));

        switch (currentFlag) {
            case EXECUTOR_NO_FLAG:
                mSupportWindowView.setVisibility(View.VISIBLE);
                mSupportWindowView.removeAllViews();
                if (mFullHMIEnabled.get()) {
                    detachSupportWindowView();
                }
                break;
            case EXECUTOR_RVC_CAMERA_FLAG:
            case EXECUTOR_POPUP_FLAG:
                mSupportWindowView.setVisibility(View.INVISIBLE);
                break;
            default:
                mSupportWindowView.setVisibility(View.VISIBLE);
                attachView(currentFlag);
        }
    }

    private void attachView(int currentFlag) {
        attachSupportWindowView();
        MeaaStatusBarWindow window = mStatusBarWindowsArray.get(currentFlag);
        if (window == null) {
            GLog.d(LOG_TAG, "attachView() window == null");
            return;
        }
        mSupportWindowView.removeAllViews();
        window.onStart(mSupportWindowView, /*OnCompleteCallback*/ () -> {
            GLog.d(LOG_TAG, "window completed, flag=" + getWindowsNames(currentFlag));
            mStatusBarWindows &= ~currentFlag;
            windowCompleted(currentFlag);
        });
    }

    private void windowCompleted(int flag) {
        if (mCurrentFlag == flag) {
            mCurrentFlag = EXECUTOR_NO_FLAG;
        }
        requestProcessWindows();
    }

    private void attachSupportWindowView() {
        if (!mSupportWindowViewAttached) {
            GLog.d(LOG_TAG, "attachSupportWindowView()");
            mWindowManager.addView(mSupportWindowView, getOverlayWindowLayoutParams());
            mSupportWindowViewAttached = true;
            mSupportWindowView.setVisibility(View.VISIBLE);
            mCallbacks.onHMIVisible(false);
        }
    }

    private void detachSupportWindowView() {
        if (mSupportWindowViewAttached) {
            GLog.d(LOG_TAG, "detachSupportWindowView()");
            mSupportWindowView.setVisibility(View.GONE);
            mWindowManager.removeView(mSupportWindowView);
            mSupportWindowViewAttached = false;
            mCallbacks.onHMIVisible(true);
        }
    }

    private int getNextFlagByPriority() {
        if ((mStatusBarWindows & EXECUTOR_RVC_CAMERA_FLAG) != 0) {
            return EXECUTOR_RVC_CAMERA_FLAG;
        }
        if ((mStatusBarWindows & EXECUTOR_SHUTDOWN_ANIMATION_FLAG) != 0) {
            return EXECUTOR_SHUTDOWN_ANIMATION_FLAG;
        }
        if ((mStatusBarWindows & EXECUTOR_POPUP_FLAG) != 0) {
            return EXECUTOR_POPUP_FLAG;
        }
        if ((mStatusBarWindows & EXECUTOR_BLACK_SCREEN_FLAG) != 0) {
            return EXECUTOR_BLACK_SCREEN_FLAG;
        }
        if ((mStatusBarWindows & EXECUTOR_SCREEN_OFF_FLAG) != 0) {
            return EXECUTOR_SCREEN_OFF_FLAG;
        }
        if ((mStatusBarWindows & EXECUTOR_STARTUP_ANIMATION_FLAG) != 0) {
            return EXECUTOR_STARTUP_ANIMATION_FLAG;
        }
        if ((mStatusBarWindows & EXECUTOR_SPLASH_SCREEN_FLAG) != 0) {
            return EXECUTOR_SPLASH_SCREEN_FLAG;
        }
        if ((mStatusBarWindows & EXECUTOR_CONTEXTUAL_THEME_FLAG) != 0) {
            return EXECUTOR_CONTEXTUAL_THEME_FLAG;
        }
        if ((mStatusBarWindows & EXECUTOR_DISCLAIMER_FLAG) != 0) {
            return EXECUTOR_DISCLAIMER_FLAG;
        }
        return EXECUTOR_NO_FLAG;
    }

    private void terminateWindow(int windowFlag) {
        GLog.d(LOG_TAG, "terminateWindow() " + getWindowsNames(windowFlag));
        MeaaStatusBarWindow w = mStatusBarWindowsArray.get(windowFlag);
        if (w != null) {
            w.onTerminate();
            windowCompleted(windowFlag);
        }
    }

    private void reportIfHMIVisible() {
        mSingleThreadExecutor.execute(() ->
                mCallbacks.onHMIVisible(mFullHMIEnabled.get() && mStatusBarWindows == 0));
    }

    private String getWindowsNames(long value) {
        List<String> names = new ArrayList<>();

        if ((value & EXECUTOR_BLACK_SCREEN_FLAG) != 0) {
            names.add("BLACK_SCREEN");
        }
        if ((value & EXECUTOR_SCREEN_OFF_FLAG) != 0) {
            names.add("SCREEN_OFF");
        }
        if ((value & EXECUTOR_CONTEXTUAL_THEME_FLAG) != 0) {
            names.add("CONTEXTUAL_THEME");
        }
        if ((value & EXECUTOR_SPLASH_SCREEN_FLAG) != 0) {
            names.add("SPLASH_SCREEN");
        }
        if ((value & EXECUTOR_STARTUP_ANIMATION_FLAG) != 0) {
            names.add("STARTUP_ANIMATION");
        }
        if ((value & EXECUTOR_SHUTDOWN_ANIMATION_FLAG) != 0) {
            names.add("SHUTDOWN_ANIMATION");
        }
        if ((value & EXECUTOR_DISCLAIMER_FLAG) != 0) {
            names.add("DISCLAIMER");
        }
        if ((value & EXECUTOR_RVC_CAMERA_FLAG) != 0) {
            names.add("RVC_CAMERA");
        }
        if ((value & EXECUTOR_POPUP_FLAG) != 0) {
            names.add("POPUP");
        }
        if (names.isEmpty() && value != 0) {
            names.add("UNKNOWN_STATE " + value);
        } else if (names.isEmpty()) {
            names.add("NONE");
        }
        return names.toString();
    }

    private void initWindows() {
        mStatusBarWindowsArray.append(EXECUTOR_BLACK_SCREEN_FLAG, BlackScreenWindow.getInstance());
        mStatusBarWindowsArray.append(EXECUTOR_SCREEN_OFF_FLAG, ScreenOffWindow.getInstance());
        mStatusBarWindowsArray.append(EXECUTOR_CONTEXTUAL_THEME_FLAG, ContextualThemeAnimationManager.getInstance());
        mStatusBarWindowsArray.append(EXECUTOR_SPLASH_SCREEN_FLAG, SplashScreenManager.getInstance());
        mStatusBarWindowsArray.append(EXECUTOR_STARTUP_ANIMATION_FLAG, StartupAnimationManager.getInstance());
        mStatusBarWindowsArray.append(EXECUTOR_SHUTDOWN_ANIMATION_FLAG, ShutdownAnimationManager.getInstance());
        mStatusBarWindowsArray.append(EXECUTOR_DISCLAIMER_FLAG, DisclaimerManager.getInstance());
    }

    private WindowManager.LayoutParams getOverlayWindowLayoutParams() {
        int flags = FLAG_NOT_FOCUSABLE
                | FLAG_LAYOUT_NO_LIMITS
                | FLAG_TRANSLUCENT_NAVIGATION
                | FLAG_NOT_TOUCH_MODAL
                | FLAG_TOUCHABLE_WHEN_WAKING
                | FLAG_LAYOUT_IN_SCREEN;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                MATCH_PARENT, MATCH_PARENT, TYPE_BOOT_PROGRESS, flags, PixelFormat.OPAQUE);
        params.gravity = Gravity.START | Gravity.BOTTOM;
        params.flags |= WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;
        return params;
    }

    interface Callbacks {
        @AnyThread
        void onHMIVisible(boolean visible);
    }
}
