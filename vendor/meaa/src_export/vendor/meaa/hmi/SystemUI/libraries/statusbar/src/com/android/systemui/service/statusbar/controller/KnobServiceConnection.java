/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.controller;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.RemoteException;

import com.android.systemui.SysUiServiceProvider;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by sergii.muzychuk@globallogic.com on 05.10.21.
 *
 * As ExternalInputKeyService in current implementation keeps only one listener per pair (key, pid),
 * this class should be singleton and be used for all ExternalInputKeyService connections
 * within one process.
 */
public class KnobServiceConnection {

    private static final String TAG = KnobServiceConnection.class.getSimpleName();

    private static final int ZERO_VALUE = 0;
    private static final int RELEASE = 0;
    private static final int PRESSED = 1;

    private PlatformServicesManager mPlatformServicesManager;
    private RemoteListener mExternalKnobInputServiceListener;
    private PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback;

    private List<KnobListener> mKnobListeners = new ArrayList<>();
    private boolean mShouldResubscribeKeyListener = false;
    protected Handler mHandler;
    private HandlerThread mHT;

    private ExternalInputKeyManager mExtKeyManager;

    private KnobServiceConnection() {
    }

    public void init(Context context) {
        mHT = new HandlerThread("HT");
        mHT.start();
        mHandler = new Handler(mHT.getLooper());
        mPlatformServicesManager = SysUiServiceProvider.getComponent(context, PlatformServicesManager.class);
        mServiceStateChangedCallback = binder -> {
            GLog.d(TAG, "subscribeExternalInputKeyService binder = " + binder);
            if (binder != null && mPlatformServicesManager != null) {
                ExternalInputKeyManager.setBinder(binder);
                mHandler.post(() -> {
                    mExtKeyManager = ExternalInputKeyManager.getInstance();
                    if (mShouldResubscribeKeyListener) {
                        subscribeTuneScroll();
                    }
                });
            }
        };
        mPlatformServicesManager.subscribeExternalInputKeyService(mServiceStateChangedCallback);
        mExternalKnobInputServiceListener = new RemoteListener(this);
    }

    private void subscribeTuneScroll() {
        GLog.d(TAG, "subscribeTuneScroll: mExtKeyManager: " + mExtKeyManager +
                ";  mKnobListeners.size(): " + mKnobListeners.size());
        if (mExtKeyManager != null) {
            KeyPriorityPair scrollKey = new KeyPriorityPair();
            scrollKey.setKeyCode(EKey.TUNE_SCROLL);
            scrollKey.setKeyPrio(EKeyPriority.PRIORITY_OVERLAY);

            KeyPriorityPair browseKey = new KeyPriorityPair();
            browseKey.setKeyCode(EKey.BROWSE_ENTER);
            browseKey.setKeyPrio(EKeyPriority.PRIORITY_OVERLAY);

            mExtKeyManager.subscribeKeyPress(scrollKey, mExternalKnobInputServiceListener);
            mExtKeyManager.subscribeKeyPress(browseKey, mExternalKnobInputServiceListener);
            mShouldResubscribeKeyListener = false;
        } else {
            mShouldResubscribeKeyListener = true;
            GLog.d(TAG, "ExternalInputKey service is not connected yet " +
                    "or list of listeners is empty");
        }
    }

    private void unsubscribeKeyPress() {
        mHandler.post(() -> {
            mShouldResubscribeKeyListener = false;
            if (mExtKeyManager != null && mExternalKnobInputServiceListener != null) {
                mExtKeyManager.unsubscribeKeyPress(EKey.TUNE_SCROLL, mExternalKnobInputServiceListener);
                mExtKeyManager.unsubscribeKeyPress(EKey.BROWSE_ENTER, mExternalKnobInputServiceListener);
            }
        });
    }

    private void tuneKnobBrowserEnter() {
        // Notifying only last added listener
        mKnobListeners.get(mKnobListeners.size() - 1).onPressEnter();
    }

    private void tuneKnobReleaseEnter() {
        // Notifying only last added listener
        mKnobListeners.get(mKnobListeners.size() - 1).onReleaseEnter();
    }

    private void tuneKnobLeftRotation() {
        // Notifying only last added listener
        mKnobListeners.get(mKnobListeners.size() - 1).onMoveLeft();
    }

    private void tuneKnobRightRotation() {
        // Notifying only last added listener
        mKnobListeners.get(mKnobListeners.size() - 1).onMoveRight();
    }

    public void destroy() {
        if (mPlatformServicesManager != null) {
            mPlatformServicesManager.unsubscribe(mServiceStateChangedCallback);
            mPlatformServicesManager = null;
        }
        unsubscribeKeyPress();
        mKnobListeners.clear();
        mExternalKnobInputServiceListener = null;
        mHandler.post(() -> {
            mExtKeyManager = null;
        });
    }

    public void subscribe(KnobListener knobListener) {
        GLog.d(TAG, "subscribe");
        if (mKnobListeners.size() == 0) {
            mHandler.post(this::subscribeTuneScroll);
        }
        mKnobListeners.remove(knobListener);
        mKnobListeners.add(knobListener);
    }

    public void unsubscribe(KnobListener knobListener) {
        GLog.d(TAG, "unsubscribe: mKnobListener: " + knobListener + "; mExtKeyManager:" +
                mExtKeyManager);
        mKnobListeners.remove(knobListener);
        if (mKnobListeners.size() == 0) {
            unsubscribeKeyPress();
        }
    }

    public static KnobServiceConnection getInstance() {
        return KnobServiceConnection.LazyHolder.INSTANCE;
    }

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final KnobServiceConnection INSTANCE = new KnobServiceConnection();
    }

    private static class RemoteListener extends IExternalInputKeyServiceListener.Stub {

        private final WeakReference<KnobServiceConnection> mKnobServiceConnectionWeakReference;

        RemoteListener(KnobServiceConnection knobServiceConnection) {
            mKnobServiceConnectionWeakReference = new WeakReference<>(knobServiceConnection);
        }

        @Override
        public void onKeyCB(int key, int value, int priority) {
            GLog.d(TAG, "onKeyCB: " + key + "; value:" + value);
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
            } else if (key == EKey.BROWSE_ENTER && value == RELEASE) {
                knobController.tuneKnobReleaseEnter();
            } else {
                GLog.i(TAG, "Tune knob key value are different" + key + ",value" + value);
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
        void onReleaseEnter();
    }
}
