/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.privacy;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.appservice.tbm.IErrorCallBack;
import com.mitsubishielectric.ahu.appservice.tbm.ITbmService;

import java.lang.ref.WeakReference;
import java.util.HashSet;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class PrivacyIconController {

    public static final String TAG = PrivacyIconController.class.getSimpleName();

    private ITbmService mTbmService;
    private ErrorCallBack mErrorCallBack = new ErrorCallBack(this);
    private PlatformServicesManager mPlatformServicesManager;
    private HashSet<ErrorCallbacks> mSubscribers = new HashSet<>();
    private Handler mH = new Handler(Looper.getMainLooper());

    private PrivacyIconController() {
    }

    public void init(Context context, PlatformServicesManager platformServicesManager) {
        GLog.d(TAG, "init()");
        mPlatformServicesManager = platformServicesManager;
        mPlatformServicesManager.subscribeTbmErrorsService(binder -> {
        if (binder != null) {
            mH.post(() -> {
                    GLog.d(TAG, "TbmErrorService connected");
                    mTbmService = ITbmService.Stub.asInterface(binder);
                    registerErrorCallBack();
                });
            }
        });
    }

    private void registerErrorCallBack() {
        if (mTbmService != null) {
            try {
                mTbmService.registerErrorChange(mErrorCallBack);
            } catch (RemoteException e) {
                GLog.d(TAG, "RemoteException in registerErrorCallBack()");
            }
        }
    }

    private void unregisterErrorCallBack() {
        if (mTbmService != null) {
            try {
                mTbmService.unregisterErrorChange(mErrorCallBack);
            } catch (RemoteException e) {
                GLog.d(TAG, "RemoteException in unregisterErrorCallBack()");
            }
            mErrorCallBack = null;
        }
    }

    public void subscribeErrorCallbacks(ErrorCallbacks errorCallbacks) {
        mSubscribers.add(errorCallbacks);
    }

    public void unsubscribeErrorCallbacks(ErrorCallbacks errorCallbacks) {
        mSubscribers.remove(errorCallbacks);
    }

    private void notifySubscribers(boolean gpsFailSts) {
        mSubscribers.forEach(s -> s.notifyGPSFailStsChanged(gpsFailSts));
    }

    private static class ErrorCallBack extends IErrorCallBack.Stub {

        private WeakReference<PrivacyIconController> mWeakPrivacyIconController;

        ErrorCallBack(PrivacyIconController privacyIconController) {
            super();
            GLog.d(TAG, "ErrorCallBack() privacyIconController=" + privacyIconController);
            mWeakPrivacyIconController = new WeakReference<>(privacyIconController);
        }

        @Override
        public void onGpsFailStsChanged(EFailStatus status) {
            new Handler(Looper.getMainLooper()).post(() -> {
                GLog.d(TAG, "New status onGPSFailStsChanged(): " + status);
                if (mWeakPrivacyIconController.get() != null) {
                    mWeakPrivacyIconController.get()
                            .notifySubscribers(status == EFailStatus.FAIL_STATUS_PRESENT);
                }
            });
        }

        @Override
        public void onBubFailStsChanged(EBUBFailStatus ebubFailStatus) {
            GLog.i(TAG, "BUB fail status changed to: " + ebubFailStatus);
        }

        @Override
        public void onEcallFailStsChanged(EFailStatus eFailStatus) {
            GLog.i(TAG, "Sos fail status changed to: " + eFailStatus);
        }

        @Override
        public void onWifiFailStsChanged(EFailStatus eFailStatus) {
            GLog.i(TAG, "WiFi fail status changed to: " + eFailStatus);
        }

        @Override
        public void onSystemFailStsChanged(EFailStatus eFailStatus) {
            GLog.i(TAG, "System fail status changed to: " + eFailStatus);
        }
    }

    public void onDestroy() {
        GLog.d(TAG, "onDestroy()");
        unregisterErrorCallBack();
    }

    public static PrivacyIconController getInstance() {
        return PrivacyIconController.LazyHolder.INSTANCE;
    }

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final PrivacyIconController INSTANCE = new PrivacyIconController();
    }

    public interface ErrorCallbacks {
        void notifyGPSFailStsChanged(boolean gpsFailSts);
    }
}
