/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.model;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

/*
 * Created by Oleksandr Chubenko (oleksandr.chubenko@globallogic.com) 19.01.2021
 */

public class LauncherExternalInputManager {

    private final static String TAG = LauncherExternalInputManager.class.getSimpleName();
    private final static int RELEASE_EVENT = 0;

    private Runnable mExternalBackButtonCallback;
    private final PlatformServicesManager mPlatformServicesManager;
    private final MainThreadExecutor mMainThreadExecutor;
    private IInfotainmentStateManagerService mIsmService;
    private PlatformServicesManager.ServiceStateChangedCallback mIsmCallback;
    private final AtomicBoolean mIsScreenOFF = new AtomicBoolean(false);
    private final IExternalInputKeyServiceListener mExternalInputKeyServiceListener =
            new IExternalInputKeyServiceListener.Stub() {
                /**
                 * @param key      : Pressed key name.
                 * @param value    : Pressed key action.
                 * @param priority : pressed key priority.
                 * @brief Listener method for getting external Back key press.
                 */
                @Override
                public void onKeyCB(int key, int value, int priority) {
                    boolean isScreenOff = mIsScreenOFF.get();
                    GLog.d(TAG, "onKeyCB: " + key + "; value:" + value +
                            "; is ScreenOFF: " + isScreenOff);
                    if (key == EKey.BACK && value == RELEASE_EVENT
                            && mExternalBackButtonCallback != null && !isScreenOff) {
                        mMainThreadExecutor.execute(mExternalBackButtonCallback);
                    }
                }

                @Override
                public void onKeyLongPressCB(int i) {
                }

                /**
                 * @param key : key pressed
                 * @brief Function invoked when a hard key is short pressed
                 */
                @Override
                public void onKeyShortPressCB(int key) {
                }
            };

    private final PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback = binder -> {
        if (binder != null) {
            ExternalInputKeyManager.setBinder(binder);
        }
    };

    private final ScreenOnOffListener mScreenOnOffListener = mIsScreenOFF::set;
    private final RemoteScreenOnOffListener mRemoteScreenOnOffListener =
            new RemoteScreenOnOffListener(mScreenOnOffListener);

    public LauncherExternalInputManager(PlatformServicesManager platformServicesManager) {
        mPlatformServicesManager = platformServicesManager;
        mMainThreadExecutor = new MainThreadExecutor();
    }

    public void init() {
        if (mIsmCallback == null) {
            mIsmCallback = binder -> {
                if (binder != null) {
                    mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                    try {
                        mIsmService.subscribeAvailability(mRemoteScreenOnOffListener);
                    } catch (RemoteException e) {
                        GLog.d(TAG, "Remote exception on subscribeAvailability " +
                                e.getMessage());
                    }
                }
            };
            mPlatformServicesManager.subscribeISMService(mIsmCallback);
        }
    }

    /**
     * Set Runnable that called on External back button press
     *
     * @param externalBackButtonCallback
     */
    public void setBackExternalButtonCallback(Runnable externalBackButtonCallback) {
        mExternalBackButtonCallback = externalBackButtonCallback;
        if (externalBackButtonCallback != null) {
            subscribeExternalBackButtonInput();
        } else {
            unsubscribeExternalBackButtonInput();
        }
    }

    private void subscribeExternalBackButtonInput() {
        mPlatformServicesManager.subscribeExternalInputKeyService(mServiceStateChangedCallback);
        KeyPriorityPair backKey = new KeyPriorityPair();
        backKey.setKeyCode(EKey.BACK);
        backKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);
        ExternalInputKeyManager.getInstance().subscribeKeyPress(backKey, mExternalInputKeyServiceListener);
        GLog.i(TAG, "ExternalInputKey subscribed");
    }

    private void unsubscribeExternalBackButtonInput() {
        ExternalInputKeyManager.getInstance().unsubscribeKeyPress(EKey.BACK, mExternalInputKeyServiceListener);
        GLog.i(TAG, "ExternalInputKey unsubscribed");
        mPlatformServicesManager.unsubscribe(mServiceStateChangedCallback);
    }

    public void destroy() {
        if (mIsmService != null) {
            try {
                mIsmService.unsubscribeAvailability(mRemoteScreenOnOffListener);
            } catch (RemoteException e) {
                // Ignore remote exception
            }
        }
        if (mIsmCallback != null) {
            mPlatformServicesManager.unsubscribe(mIsmCallback);
            mIsmCallback = null;
        }
    }

    private interface ScreenOnOffListener {
        void onScreenOnOffStateChange(boolean isScreenOff);
    }

    /**
     * @brief Listener class for notifying aidl broadcast from infotainment service.
     * Receives screen off / on state changes.
     */
    private static class RemoteScreenOnOffListener extends IAvailabilityChangeListener.Stub {

        private final WeakReference<ScreenOnOffListener> mScreenOnOffListener;

        public RemoteScreenOnOffListener(ScreenOnOffListener screenOnOffListener) {
            mScreenOnOffListener = new WeakReference<>(screenOnOffListener);
        }

        /**
         * @brief     Listener method for getting screen on / off state changes.
         * @param     eAvailabilityType : Key event type.
         * @param     action : Key action.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean action)
                throws RemoteException {
            GLog.d(TAG, "onAvailabilityChange");
            ScreenOnOffListener screenOnOffListener = mScreenOnOffListener.get();
            if (screenOnOffListener != null) {
                if (eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                    boolean isScreenOff = !action;
                    GLog.d(TAG, "onAvailabilityChange: is ScreenOFF: " + isScreenOff);
                    screenOnOffListener.onScreenOnOffStateChange(isScreenOff);
                } else {
                    GLog.d(TAG, "onAvailabilityChange: eAvailabilityType: " + eAvailabilityType);
                }
            }
        }
    }

}
