/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.controller;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_SWITCHING;

/**
 * Created by Tymofii Ostafiev (tymofii.ostafiev@globallogic.com)
 */
public class PersonalAccountManager {
    private static final String TAG = PersonalAccountManager.class.getSimpleName();
    private static final int RETRY_DELAY = 500;
    private static final int PA_RETRY_COUNT = 5;

    private final List<PAStatusChangeListener> mOnPAStatusChangeListeners = new ArrayList<>();
    private PlatformServicesManager mPlatformServicesManager;
    private IPersonalAccountListenerService mPersonalAccountListenerService;
    private final Handler mRetryActionHandler = new Handler();
    private Runnable mRetryAction;

    private final AtomicBoolean mPersonalAccountReady = new AtomicBoolean(false);

    private int mRetryCount;

    private PersonalAccountManager() {
    }

    public static PersonalAccountManager getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init(PlatformServicesManager platformServicesManager) {
        GLog.d(TAG, "init(); platformServicesManager = " + platformServicesManager);
        mPlatformServicesManager = platformServicesManager;
        VehiclePowerServiceManagerHelper.getInstance()
                .subscribeVehiclePowerService(mVehiclePowerServiceListener);
    }

    public void destroy() {
        GLog.d(TAG, "destroy()");
        VehiclePowerServiceManagerHelper.getInstance()
                .unsubscribeVehiclePowerService(mVehiclePowerServiceListener);
        unsubscribePersonalAccountService();
        mOnPAStatusChangeListeners.clear();
        mPlatformServicesManager = null;
    }

    public void subscribeOnPAStatusChanged(PAStatusChangeListener l) {
        GLog.d(TAG, "subscribeOnPAStatusChanged() listener = " + l);
        mOnPAStatusChangeListeners.remove(l);
        mOnPAStatusChangeListeners.add(l);
        notifyOnReadyChanged(l);
    }

    public void unsubscribeOnPAStatusChanged(PAStatusChangeListener l) {
        GLog.d(TAG, "unsubscribeOnPAStatusChanged() listener = " + l);
        mOnPAStatusChangeListeners.remove(l);
    }

    public boolean isPersonalAccountReady() {
        GLog.d(TAG, "isPersonalAccountReady(): " + mPersonalAccountReady.get());
        return mPersonalAccountReady.get();
    }

    private void notifyOnStatusChanged(int status) {
        GLog.d(TAG, "notifyOnStatusChanged() status = " + status);
        synchronized (mOnPAStatusChangeListeners) {
            for (PAStatusChangeListener listener : mOnPAStatusChangeListeners) {
                listener.onStatusChanged(status);
            }
        }
    }

    private void notifyOnReadyChanged(PAStatusChangeListener lastAddedListener) {
        GLog.d(TAG, "notifyOnReadyChanged() isReady = " + mPersonalAccountReady.get() +
                "; lastAddedListener = " + lastAddedListener);
        synchronized (mOnPAStatusChangeListeners) {
            if (lastAddedListener == null) {
                for (PAStatusChangeListener listener : mOnPAStatusChangeListeners) {
                    listener.onReady(mPersonalAccountReady.get());
                }
            } else {
                lastAddedListener.onReady(mPersonalAccountReady.get());
            }
        }
    }

    private void setPersonalAccountReady(boolean isReady) {
        GLog.d(TAG, "setPersonalAccountReady(). isReady: " + isReady);
        mPersonalAccountReady.set(isReady);
        notifyOnReadyChanged(null);
    }

    private void subscribePersonalAccountService() {
        GLog.d(TAG, "subscribePersonalAccountService() mPlatformServicesManager: "
                + mPlatformServicesManager);
        if (mPlatformServicesManager != null) {
            mPlatformServicesManager.subscribePersonalAccountService(mPersonalAccountServiceStateCallback);
        }
    }

    private void unsubscribePersonalAccountService() {
        GLog.d(TAG, "unsubscribePersonalAccountService() mPlatformServicesManager: "
                + mPlatformServicesManager);
        setPersonalAccountReady(false);
        try {
            if (mPersonalAccountListenerService != null) {
                mPersonalAccountListenerService.unregisterCallback(mPersonalAccountListener);
            } else {
                GLog.d(TAG, "mPersonalAccountListenerService is null" );
            }
        } catch (RemoteException e) {
            GLog.d(TAG, "RemoteException: mPersonalAccountListenerService.unregisterCallback");
        }
        if (mPlatformServicesManager != null) {
            mPlatformServicesManager.unsubscribe(mPersonalAccountServiceStateCallback);
        }
    }

    private void checkIsPersonalAccountReady() {
        GLog.d(TAG, "checkIsPersonalAccountReady");
        mRetryCount = 0;
        if (mRetryAction == null) {
            mRetryAction = () -> {
                try {
                    if (mPersonalAccountListenerService != null) {
                        boolean isPaInitialised = mPersonalAccountListenerService.isPersonalAccountInitialised();
                        if (!isPaInitialised && mRetryCount < PA_RETRY_COUNT) {
                            GLog.d(TAG, "PA not ready, mRetryCount : " + mRetryCount);
                            mRetryActionHandler.postDelayed(mRetryAction, RETRY_DELAY);
                            mRetryCount++;
                        } else if (isPaInitialised) {
                            mRetryActionHandler.removeCallbacksAndMessages(null);
                            GLog.d(TAG, "PA ready,  mRetryCount : " + mRetryCount);
                            registerPaCallbacks();
                        } else {
                            mRetryActionHandler.removeCallbacksAndMessages(null);
                            GLog.d(TAG, "Failed to subscribe PA callback, mRetryCount: " + mRetryCount);
                        }
                    } else {
                        mRetryActionHandler.removeCallbacksAndMessages(null);
                        GLog.d(TAG, "mIPersonalAccountListenerService is null" );
                    }
                } catch (RemoteException e) {
                    GLog.d(TAG, "Error occurred while registering a callback in the " +
                            "personal account service");
                }
            };
        }
        mRetryActionHandler.post(mRetryAction);
    }

    private void registerPaCallbacks() {
        GLog.d(TAG, "registerPaCallbacks");
        try {
            if (mPersonalAccountListenerService != null) {
                mPersonalAccountListenerService.registerCallBack(mPersonalAccountListener);
            }  else {
                GLog.d(TAG, "mPersonalAccountListenerService is null" );
            }
        } catch (RemoteException e) {
            GLog.d(TAG, "RemoteException: mPersonalAccountListenerService.registerCallBack");
        }
    }

    private final IPersonalAccountListener mPersonalAccountListener = new IPersonalAccountListener.Stub() {
        @Override
        public void notifyPersonalAccountChange(int updateStatus) {
            GLog.d(TAG, "notifyPersonalAccountChange: " + updateStatus);
            switch (updateStatus) {
                case ACCOUNT_SWITCHING:
                    setPersonalAccountReady(false);
                    break;
                case ACCOUNT_DATA_LOADED:
                case ACCOUNT_LOADED:
                    setPersonalAccountReady(true);
                    break;
            }
            notifyOnStatusChanged(updateStatus);
        }
    };

    private final PlatformServicesManager.ServiceStateChangedCallback mPersonalAccountServiceStateCallback =
            (binder -> {
                GLog.d(TAG, "subscribePersonalAccountService binder = " + binder);
                if (binder != null) {
                    mPersonalAccountListenerService =
                            IPersonalAccountListenerService.Stub.asInterface(binder);
                    checkIsPersonalAccountReady();
                }
            });

    private final VehiclePowerServiceManagerHelper.VehiclePowerServiceListener mVehiclePowerServiceListener =
            state -> {
                GLog.d(TAG, "state = " + state);
                switch (state) {
                    case VPM_ON_APP_STOP:
                        unsubscribePersonalAccountService();
                        break;
                    case VPM_ON_APP_START:
                    case VPM_ON_APP_RESUME:
                    case VPM_ON_APP_RESTART:
                        subscribePersonalAccountService();
                        break;
                    default:
                        break;
                }
            };

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final PersonalAccountManager sInstance = new PersonalAccountManager();
    }

    public interface PAStatusChangeListener {
        void onStatusChanged(int status);
        void onReady(boolean isReady);
    }
}