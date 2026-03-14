/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HAS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HAS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HAS_REM_CB_SHOW_HMI_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SUIWS_DISPLAY_MODE_CHANGING;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.BLACK_SCREEN;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.CANCEL_SHUTDOWN_ANIMATION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.DISCLAIMER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.FULL_HMI;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SCREEN_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SHUTDOWN_ANIMATION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.SPLASH;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener.STARTUP_ANIMATION;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiMode;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * This class provides possibility to subscribe/unsubscribe to display mode status updates. It holds
 * the status and notifies it to listeners upon subscription and each time the status is changed
 */
public final class SystemUiWindowsSubscription implements ISystemUiWindowsSubscription, IHmiMode {
    private RemoteCallbackList<ISystemUiWindowsListener> mCallBackList;
    private long mDisplayMode;

    public SystemUiWindowsSubscription(RemoteCallbackList<ISystemUiWindowsListener> callbackList) {
        mCallBackList = callbackList;
    }

    @Override
    public synchronized void changeHmiMode(long displayMode) {
        if (mDisplayMode != displayMode) {
            mDisplayMode = displayMode;
            notifyAllListenersDisplayMode(displayMode);
        }
    }

    @Override
    public synchronized void subscribeISystemUiWindows(ISystemUiWindowsListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
            notifyListenerDisplayModeChange(listener, mDisplayMode);
        } else {
            MLog.w(ISM_FUNCTION_ID, HAS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeISystemUiWindowsWoNotification(
            ISystemUiWindowsListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, HAS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeSystemUiWindows(ISystemUiWindowsListener listener) {
        if (listener != null) {
            mCallBackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, HAS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    private void notifyListenerDisplayModeChange(ISystemUiWindowsListener listener, long state) {
        try {
            listener.showHmi(state);
        } catch (RemoteException e) {
            logException(HAS_REM_CB_SHOW_HMI_FAIL, e);
        }
    }

    private void notifyAllListenersDisplayMode(long state) {
        MLog.i(ISM_FUNCTION_ID, SUIWS_DISPLAY_MODE_CHANGING, displayModeToString());
        MLog.i(ISM_FUNCTION_ID, SUIWS_DISPLAY_MODE_CHANGING, shutdownAnimationToString());
        int callbackCount = mCallBackList.beginBroadcast();
        try {
            for (int i = 0; i < callbackCount; i++) {
                notifyListenerDisplayModeChange(mCallBackList.getBroadcastItem(i), state);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }

    private boolean isFlagSet(int value) {
        return (mDisplayMode & value) != 0;
    }

    private String displayModeToString() {
        return "BlackScreen "
                + isFlagSet(BLACK_SCREEN)
                + ", ScreenOff "
                + isFlagSet(SCREEN_OFF)
                + ", StartupAnim "
                + isFlagSet(STARTUP_ANIMATION)
                + ", Splash "
                + isFlagSet(SPLASH)
                + ", Disclaimer "
                + isFlagSet(DISCLAIMER)
                + ", FullHMI "
                + isFlagSet(FULL_HMI);
    }

    private String shutdownAnimationToString() {
        return "ShutdownAnim "
                + isFlagSet(SHUTDOWN_ANIMATION)
                + ", CancelShutdownAnim "
                + isFlagSet(CANCEL_SHUTDOWN_ANIMATION);
    }
}
