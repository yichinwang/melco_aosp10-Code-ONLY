/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Created by Veronika Antonenko (veronika.antonenko@globallogic.com)
 */

public class KnobServiceConnection {

    private static final String TAG = KnobServiceConnection.class.getSimpleName();

    private static final int ZERO_VALUE = 0;
    private static final int PRESSED = 1;

    private PlatformServicesManager mPlatformServicesManager;
    private RemoteListener mExternalKnobInputServiceListener;
    private PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback;
    private KnobListener mKnobListener;
    private ExternalInputKeyManager mExtKeyManager;

    public KnobServiceConnection(Context context) {
        mPlatformServicesManager = new PlatformServicesManager(context);
        mServiceStateChangedCallback = binder -> {
            GLog.d(TAG, "subscribeExternalInputKeyService binder = " + binder);
            if (binder != null && mPlatformServicesManager != null) {
                ExternalInputKeyManager.setBinder(binder);
                mExtKeyManager = ExternalInputKeyManager.getInstance();
                if (mKnobListener != null) {
                    subscribeTuneScroll();
                }
            }
        };
        mPlatformServicesManager.subscribeExternalInputKeyService(mServiceStateChangedCallback);
        mExternalKnobInputServiceListener = new RemoteListener(this);
    }

    private void subscribeTuneScroll() {
        KeyPriorityPair scrollKey = new KeyPriorityPair();
        scrollKey.setKeyCode(EKey.TUNE_SCROLL);
        scrollKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

        KeyPriorityPair browseKey = new KeyPriorityPair();
        browseKey.setKeyCode(EKey.BROWSE_ENTER);
        browseKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

        GLog.i(TAG, "subscribeTuneScroll: mExtKeyManager: " + mExtKeyManager);
        if (mExtKeyManager != null) {
            mExtKeyManager.subscribeKeyPress(scrollKey, mExternalKnobInputServiceListener);
            mExtKeyManager.subscribeKeyPress(browseKey, mExternalKnobInputServiceListener);
        } else {
            GLog.w(TAG, "ExternalInputKey service not connected");
        }
    }

    private void tuneKnobBrowserEnter() {
        if (mKnobListener != null) {
            mKnobListener.onPressEnter();
        }
    }

    private void tuneKnobLeftRotation() {
        if (mKnobListener != null) {
            mKnobListener.onMoveLeft();
        }
    }

    private void tuneKnobRightRotation() {
        if (mKnobListener != null) {
            mKnobListener.onMoveRight();
        }
    }

    public void destroy() {
        if (mPlatformServicesManager != null) {
            mPlatformServicesManager.unsubscribe(mServiceStateChangedCallback);
            mPlatformServicesManager = null;
        }
        unsubscribe();
        mExternalKnobInputServiceListener = null;
        mExtKeyManager = null;
    }

    public void subscribe(KnobListener knobListener) {
        GLog.d(TAG, "subscribe");
        mKnobListener = knobListener;
        subscribeTuneScroll();
    }

    public void unsubscribe() {
        GLog.d(TAG, String.format(Locale.US,
                "unsubscribe() mKnobListener = %s, mExtKeyManager = %s",
                mKnobListener, mExtKeyManager));
        if (mKnobListener != null) {
            if (mExtKeyManager != null) {
                mExtKeyManager.unsubscribeKeyPress(EKey.TUNE_SCROLL, mExternalKnobInputServiceListener);
                mExtKeyManager.unsubscribeKeyPress(EKey.BROWSE_ENTER, mExternalKnobInputServiceListener);
            }
            mKnobListener = null;
        }
    }

    private static class RemoteListener extends IExternalInputKeyServiceListener.Stub {

        private final WeakReference<KnobServiceConnection> mKnobServiceConnectionWeakReference;

        RemoteListener(KnobServiceConnection knobServiceConnection) {
            mKnobServiceConnectionWeakReference = new WeakReference<>(knobServiceConnection);
        }

        @Override
        public void onKeyCB(int key, int value, int priority) {
            GLog.d(TAG, String.format(Locale.US,
                    "onKeyCB: key = %d; value = %d; priority = %d", key, value, priority));
            KnobServiceConnection knobController = mKnobServiceConnectionWeakReference.get();
            if (knobController == null) {
                GLog.d(TAG, "onKeyCB: knobController == null" );
                return;
            }
            if (key == EKey.TUNE_SCROLL && value > ZERO_VALUE) {
                knobController.tuneKnobRightRotation();
            } else if (key == EKey.TUNE_SCROLL && value < ZERO_VALUE) {
                knobController.tuneKnobLeftRotation();
            } else if (key == EKey.BROWSE_ENTER && value == PRESSED) {
                knobController.tuneKnobBrowserEnter();
            } else {
                GLog.d(TAG, String.format(Locale.US,
                        "Tune knob key (%d) value (%d) are different", key, value));
            }
        }

        @Override
        public void onKeyLongPressCB(int value) throws RemoteException {

        }

        @Override
        public void onKeyShortPressCB(int key) {

        }
    }

    public interface KnobListener {
        void onMoveRight();
        void onMoveLeft();
        void onPressEnter();
    }
}
