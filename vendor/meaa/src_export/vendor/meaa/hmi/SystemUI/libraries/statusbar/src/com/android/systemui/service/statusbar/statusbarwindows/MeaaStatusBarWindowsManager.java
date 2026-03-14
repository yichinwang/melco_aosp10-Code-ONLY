/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.statusbarwindows;

import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.AnyThread;

import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.statusbar.Constants;
import com.android.systemui.service.statusbar.notification.MeaaNotificationManager;
import com.android.systemui.service.statusbar.statusbarwindows.contextualtheme.ContextualThemeAnimationManager;
import com.android.systemui.service.statusbar.statusbarwindows.startupanimation.StartupAnimationManager;
import com.android.systemui.service.statusbar.utils.IsmServiceInstanceProvider;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
import static android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
import static android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
import static android.view.WindowManager.LayoutParams.TYPE_STATUS_BAR_SUB_PANEL;
import static com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindowsExecutor.Callbacks;
import static com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindowsExecutor.EXECUTOR_BLACK_SCREEN_FLAG;
import static com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindowsExecutor.EXECUTOR_CONTEXTUAL_THEME_FLAG;
import static com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindowsExecutor.EXECUTOR_DISCLAIMER_FLAG;
import static com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindowsExecutor.EXECUTOR_POPUP_FLAG;
import static com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindowsExecutor.EXECUTOR_SCREEN_OFF_FLAG;
import static com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindowsExecutor.EXECUTOR_SHUTDOWN_ANIMATION_FLAG;
import static com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindowsExecutor.EXECUTOR_SPLASH_SCREEN_FLAG;
import static com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindowsExecutor.EXECUTOR_STARTUP_ANIMATION_FLAG;
import static com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper.VehiclePowerServiceListener;
import static com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper.VehiclePowerServiceState;
import static com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper.VehiclePowerServiceState.VPM_ON_APP_RESTART;
import static com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper.VehiclePowerServiceState.VPM_ON_APP_RESUME;
import static com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper.VehiclePowerServiceState.VPM_ON_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.BLACK_SCREEN;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.CANCEL_SHUTDOWN_ANIMATION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.DISCLAIMER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.FULL_HMI;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SCREEN_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SHUTDOWN_ANIMATION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SPLASH;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.STARTUP_ANIMATION;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.ACTION_HMI_VISIBLE;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.EXTRA_HMI_VISIBLE;

/**
 * Created by artur.menchenko@globallogic.com.
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 */
public final class MeaaStatusBarWindowsManager {
    private static final String LOG_TAG = MeaaStatusBarWindowsManager.class.getSimpleName();
    private WindowManager mWindowManager;
    private State mCurrentState = new State();
    private View mStatusBarExpandedView;
    private WindowManager.LayoutParams mExpandedLp;
    private Context mContext;
    private MeaaStatusBarWindowsExecutor mExecutor;
    private final Set<Constants.PopupType> mEnabledPopups = new HashSet<>();

    private IInfotainmentStateManagerService mIsmService;
    private PlatformServicesManager mPlatformServicesManager;
    private IsmServiceInstanceProvider.ISMServiceStatusListener mISMCallback;
    private static final Handler mH = new Handler(Looper.getMainLooper());
    private boolean mThemeReady;
    private boolean mISMReady;

    public MeaaStatusBarWindowsManager(Context context) {
        mContext = context.getApplicationContext();
        if (mWindowManager == null) {
            mWindowManager = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
        }
        initServices();
        VehiclePowerServiceManagerHelper
                .getInstance().subscribeVehiclePowerService(mVehiclePowerServiceListener);
        mExecutor = new MeaaStatusBarWindowsExecutor(mContext, new Callbacks() {
            final AtomicBoolean previousHMIVisibility = new AtomicBoolean(false);
            final AtomicBoolean isFirstTimeVisible = new AtomicBoolean(false);

            @Override
            @AnyThread
            public void onHMIVisible(boolean visible) {
                if (previousHMIVisibility.get() == visible) {
                    //visibility didn't change;
                    return;
                } else {
                    previousHMIVisibility.set(visible);
                }

                if (visible && !isFirstTimeVisible.get()) {
                    isFirstTimeVisible.set(true);
                    mH.post(() -> {
                        MeaaNotificationManager.getInstance().init(mContext);
                    });
                }
                mH.post(() -> notifyWindowsChanged(visible));
                if (visible) {
                    mH.post(() -> {
                        releaseResources();
                    });
                    notifyFullHMIDisplayed();
                }
            }
        });
    }

    private void releaseResources() {
        GLog.d(LOG_TAG, "releaseResources");
        ContextualThemeAnimationManager.getInstance().release();
        StartupAnimationManager.getInstance().release();
        GLog.d(LOG_TAG, "Startup player released.");
    }

    private void notifyFullHMIDisplayed() {
        GLog.d(LOG_TAG, "fullHmiDisplayed()");
        if (mIsmService != null) {
            try {
                mIsmService.fullHmiDisplayed();
                GLog.d(LOG_TAG, "fullHmiDisplayed() - end");
            } catch (RemoteException e) {
                GLog.d(LOG_TAG, "Request to ISM failed");
            }
        } else {
            GLog.d(LOG_TAG, "mIsmService == null");
        }
    }

    private final VehiclePowerServiceListener mVehiclePowerServiceListener =
            new VehiclePowerServiceListener() {
        @Override
        public void notifyVPMState(VehiclePowerServiceState state) {
            if (state == VPM_ON_APP_RESUME || state == VPM_ON_APP_RESTART) {
                GLog.d(LOG_TAG, "mVehiclePowerServiceListener: " + state);
                if (mIsmService != null) {
                    try {
                        mIsmService.subscribeSystemUiWindowsManager(mSystemWindowsManager);
                    } catch (RemoteException e) {
                        GLog.w(LOG_TAG, "Request to ISM failed");
                    }
                }
            } else if (state == VPM_ON_APP_STOP) {
                GLog.d(LOG_TAG, "Clear all popups due to APP_STOP");
                synchronized (mEnabledPopups) {
                    mEnabledPopups.clear();
                    mExecutor.enablePopup(false);
                }
            }
        }
    };

    //listener that controls startup and shutdown sequence
    private final ISystemUiWindowsListener mSystemWindowsManager =
            new ISystemUiWindowsListener.Stub() {

                @Override
                public void showHmi(long systemUIWindows) {
                    printState(systemUIWindows);
                    processIsmState(systemUIWindows);
                }
            };

    private void processIsmState(long systemUIWindows) {
        GLog.d(LOG_TAG, "processIsmState()");

        if ((systemUIWindows & CANCEL_SHUTDOWN_ANIMATION) != 0) {
            GLog.d(LOG_TAG, "Cancel shutdown animation");
            mExecutor.removeFlag(EXECUTOR_SHUTDOWN_ANIMATION_FLAG);
            try {
                if (mIsmService != null) {
                    mIsmService.shutdownScreenDisplayEnd();
                    GLog.d(LOG_TAG, "shutdownScreenDisplayEnd()");
                } else {
                    GLog.d(LOG_TAG, "mIsmService == null");
                }
            } catch (RemoteException e) {
                GLog.d(LOG_TAG, "Request to ISM failed");
            }
        }
        if ((systemUIWindows & SHUTDOWN_ANIMATION) != 0 &&
                (systemUIWindows & CANCEL_SHUTDOWN_ANIMATION) == 0) {
            mExecutor.addFlag(EXECUTOR_SHUTDOWN_ANIMATION_FLAG);
        }
        if ((systemUIWindows & STARTUP_ANIMATION) != 0) {
            mExecutor.addFlag(EXECUTOR_STARTUP_ANIMATION_FLAG);
            mExecutor.addFlag(EXECUTOR_CONTEXTUAL_THEME_FLAG);
        } else {
            GLog.d(LOG_TAG, "Dismiss startup animation");
            mExecutor.removeFlag(EXECUTOR_STARTUP_ANIMATION_FLAG);
            mExecutor.removeFlag(EXECUTOR_CONTEXTUAL_THEME_FLAG);
        }
        if ((systemUIWindows & SPLASH) != 0) {
            GLog.d(LOG_TAG, "Show splash");
            mExecutor.addFlag(EXECUTOR_SPLASH_SCREEN_FLAG);
            mExecutor.removeFlag(EXECUTOR_POPUP_FLAG);
        }
        if ((systemUIWindows & DISCLAIMER) != 0) {
            mExecutor.addFlag(EXECUTOR_DISCLAIMER_FLAG);
        }
        if (((systemUIWindows & BLACK_SCREEN) != 0) & ((systemUIWindows & SCREEN_OFF) == 0)) {
            mExecutor.addFlag(EXECUTOR_BLACK_SCREEN_FLAG);
            //If interrupted with black screen, startup animation must not be rescheduled
            mExecutor.removeFlag(EXECUTOR_STARTUP_ANIMATION_FLAG);
            mExecutor.removeFlag(EXECUTOR_CONTEXTUAL_THEME_FLAG);
        } else {
            mExecutor.removeFlag(EXECUTOR_BLACK_SCREEN_FLAG);
        }
        if (((systemUIWindows & SCREEN_OFF) != 0) & ((systemUIWindows & BLACK_SCREEN) != 0)) {
            mExecutor.addFlag(EXECUTOR_SCREEN_OFF_FLAG);
        } else {
            mExecutor.removeFlag(EXECUTOR_SCREEN_OFF_FLAG);
        }
        mExecutor.fullHMIEnabled((systemUIWindows & FULL_HMI) != 0);
    }

    private void tryStartHMI() {
        if (!mThemeReady) {
            GLog.d(LOG_TAG, "Theme not ready");
            return;
        }
        if (!mISMReady) {
            GLog.d(LOG_TAG, "ISM not ready");
            return;
        }
        try {
            if (mIsmService != null) {
                mIsmService.readyToDisplayFullHmi();
                GLog.d(LOG_TAG, "readyToDisplayFullHmi()");
            } else {
                GLog.d(LOG_TAG, "mIsmService == null");
            }
        } catch (RemoteException e) {
            GLog.d(LOG_TAG, "Request to ISM failed");
        }
    }

    public void onThemeReady() {
        mThemeReady = true;
        tryStartHMI();
    }

    //listener that controls RVC state
    private final ISStateChangeListener mSStateModeListener = new ISStateChangeListener.Stub() {
        private EISState previousState;
        public void onISStateChange(EISState state) {
            GLog.d(LOG_TAG, "onISStateChange " + state);
            if (state == EISState.CameraRear) {
                mExecutor.enableRVC(true);
            }
            if (previousState == EISState.CameraRear && state != EISState.CameraRear) {
                mExecutor.enableRVC(false);
            }
            previousState = state;
        }
    };

    public void addExpandedStatusBarView(View expandedStatusBar) {

        mExpandedLp = new WindowManager.LayoutParams(MATCH_PARENT, MATCH_PARENT,
                TYPE_STATUS_BAR_SUB_PANEL,
                FLAG_NOT_FOCUSABLE
                        | FLAG_LAYOUT_NO_LIMITS
                        | FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT);

        mExpandedLp.flags |= WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;
        mExpandedLp.gravity = Gravity.BOTTOM;
        mExpandedLp.windowAnimations = 0;
        mExpandedLp.setTitle("ExpandedStatusBar");

        mStatusBarExpandedView = expandedStatusBar;
        mWindowManager.addView(expandedStatusBar, mExpandedLp);
    }

    public void removeExpandedStatusBarView(View expandedStatusBar) {
        mWindowManager.removeView(expandedStatusBar);
        if (mStatusBarExpandedView != null && mStatusBarExpandedView == expandedStatusBar) {
            mStatusBarExpandedView = null;
            mExpandedLp = null;
        }
    }

    public void setPanelExpanded(boolean isExpanded) {
        mCurrentState.panelExpanded = isExpanded;
        if (mStatusBarExpandedView != null) {
            mStatusBarExpandedView.setVisibility(
                    mCurrentState.panelExpanded ? View.VISIBLE : View.GONE);
            mWindowManager.updateViewLayout(mStatusBarExpandedView, mExpandedLp);
        }
    }

    private void notifyWindowsChanged(boolean visible) {
        Intent i = new Intent(ACTION_HMI_VISIBLE);
        i.putExtra(EXTRA_HMI_VISIBLE, visible);
        mContext.sendStickyBroadcast(i);
    }

    private void initServices() {
        mPlatformServicesManager =
                SysUiServiceProvider.getComponent(mContext, PlatformServicesManager.class);
        IsmServiceInstanceProvider.getInstance().subscribeISMServiceListener(
                mISMCallback = ismService -> {
            mIsmService = ismService;
            if (ismService != null) {
                GLog.d(LOG_TAG, "ISM Service connected");
                try {
                    mIsmService.subscribeSystemUiWindowsManager(mSystemWindowsManager);
                    mIsmService.subscribeSMState(mSStateModeListener);
                    mISMReady = true;
                    tryStartHMI();
                } catch (RemoteException e) {
                    GLog.d(LOG_TAG, "Request to ISM failed");
                }
            } else {
                GLog.d(LOG_TAG, "ISM Service disconnected");
            }
        });
    }

    private void printState(long state) {
        List<String> verboseStates = new ArrayList<>();
        if ((state & BLACK_SCREEN) != 0) {
            verboseStates.add("BLACK_SCREEN");
        }
        if ((state & STARTUP_ANIMATION) != 0) {
            verboseStates.add("STARTUP_ANIMATION");
        }
        if ((state & DISCLAIMER) != 0) {
            verboseStates.add("DISCLAIMER");
        }
        if ((state & FULL_HMI) != 0) {
            verboseStates.add("FULL_HMI");
        }
        if ((state & SPLASH) != 0) {
            verboseStates.add("SPLASH");
        }
        if ((state & SCREEN_OFF) != 0) {
            verboseStates.add("SCREEN_OFF");
        }
        if ((state & SHUTDOWN_ANIMATION) != 0) {
            verboseStates.add("SHUTDOWN_ANIMATION");
        }
        if ((state & CANCEL_SHUTDOWN_ANIMATION) != 0) {
            verboseStates.add("CANCEL_SHUTDOWN_ANIMATION");
        }
        GLog.d(LOG_TAG, "New state from ISM: " + Long.toBinaryString(state) + " "
                + verboseStates.toString());
    }

    public void onDestroy() {
        IsmServiceInstanceProvider.getInstance().unsubscribeISMServiceListener(mISMCallback);
        VehiclePowerServiceManagerHelper
                .getInstance().unsubscribeVehiclePowerService(mVehiclePowerServiceListener);
    }

    public void enablePopup(Constants.PopupType popupType) {
        GLog.d(LOG_TAG, "enablePopup: " + popupType);
        synchronized (mEnabledPopups) {
            if (mEnabledPopups.isEmpty()) {
                mExecutor.enablePopup(true);
            }
            mEnabledPopups.add(popupType);
        }
    }

    public void disablePopup(Constants.PopupType popupType) {
        GLog.d(LOG_TAG, "disablePopup: " + popupType);
        synchronized (mEnabledPopups) {
            mEnabledPopups.remove(popupType);
            if (mEnabledPopups.isEmpty()) {
                mExecutor.enablePopup(false);
            }
        }
    }

    private static class State {
        boolean panelExpanded;
        //some other states
    }
}
