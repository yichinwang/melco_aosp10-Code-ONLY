/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.controllers;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemotePAConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;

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

    private final Object mLock = new Object();
    private final RemoteCallbackList<IOnPAStatusChangeListener> mOnPAStatusChangeListeners =
            new RemoteCallbackList<>();
    private final RemoteCallbackList<IPersonalAccountConnectedProfileListener> mOnPAConnectedProfileListeners =
            new RemoteCallbackList<>();
    private PlatformServicesManager mPlatformServicesManager;
    private IPersonalAccountListenerService mPersonalAccountListenerService;
    private IPersonalAccountUtilInterface mPersonalAccountUtilInterface = null;
    private RemotePAConnectedProfileListener mRemotePAConnectedProfileListener;
    private RemotePAConnectedProfileListener.PAConnectedProfileListener mPAConnectedProfileListener;
    private Handler mRetryActionHandler = new Handler();
    private Runnable mRetryAction;

    private final AtomicBoolean mPersonalAccountReady = new AtomicBoolean(false);

    private int mRetryCount;

    private PersonalAccountManager() {
    }

    public static PersonalAccountManager getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init(Context context) {
        GLog.d(TAG, "init(); context = " + context);
        mPlatformServicesManager = new PlatformServicesManager(context);
        VehiclePowerServiceManagerHelper.getInstance()
                .unsubscribeVehiclePowerService(mVehiclePowerServiceListener);
        VehiclePowerServiceManagerHelper.getInstance()
                .subscribeVehiclePowerService(mVehiclePowerServiceListener);
    }

    public void subscribeOnPAStatusChanged(IOnPAStatusChangeListener l) {
        GLog.d(TAG, "subscribeOnPAStatusChanged() listener = " + l);
        mOnPAStatusChangeListeners.register(l);
        notifyRemoteOnReadyChanged(l);
    }

    public void unsubscribeOnPAStatusChanged(IOnPAStatusChangeListener l) {
        GLog.d(TAG, "unsubscribeOnPAStatusChanged() listener = " + l);
        if (l != null) {
            mOnPAStatusChangeListeners.unregister(l);
        }
    }

    public void subscribePAConnectedProfileListener(IPersonalAccountConnectedProfileListener l) {
        GLog.d(TAG, "subscribePAConnectedProfileListener() listener = " + l);
        mOnPAConnectedProfileListeners.register(l);
    }

    public void unsubscribePAConnectedProfileListener(IPersonalAccountConnectedProfileListener l) {
        GLog.d(TAG, "unsubscribePAConnectedProfileListener() listener = " + l);
        if (l != null) {
            mOnPAConnectedProfileListeners.unregister(l);
        }
    }

    public boolean isPersonalAccountUtilInterfaceReady() {
        return mPersonalAccountUtilInterface != null;
    }

    public void notifyKeyValueChange(int key, boolean value) throws RemoteException {
        if (mPersonalAccountUtilInterface == null) {
            GLog.d(TAG, "notifyKeyValueChange() mPersonalAccountUtilInterface is null");
            return;
        }
        mPersonalAccountUtilInterface.notifyKeyValueChange(key, value);
    }

    public void notifyProfilePropertyChangeStatus(int property, int status) throws RemoteException {
        if (mPersonalAccountUtilInterface == null) {
            GLog.d(TAG, "notifyProfilePropertyChangeStatus() mPersonalAccountUtilInterface is null");
            return;
        }
        mPersonalAccountUtilInterface.notifyProfilePropertyChangeStatus(property, status);
    }

    private void notifyRemoteOnStatusChanged(int status) {
        synchronized (mLock) {
            GLog.d(TAG, "notifyRemoteOnStatusChanged() status = " + status);
            synchronized (mOnPAStatusChangeListeners) {
                int count = mOnPAStatusChangeListeners.beginBroadcast();
                while (count > 0) {
                    count--;
                    final IOnPAStatusChangeListener callback =
                            mOnPAStatusChangeListeners.getBroadcastItem(count);
                    if (callback != null) {
                        try {
                            callback.onStatusChanged(status);
                        } catch (RemoteException e) {
                            GLog.d(TAG, "Failed to notify subscriber: " + callback);
                        }
                    }
                }
                mOnPAStatusChangeListeners.finishBroadcast();
            }
        }
    }

    private void notifyRemoteOnReadyChanged(IOnPAStatusChangeListener lastAddedCallback) {
        synchronized (mLock) {
            GLog.d(TAG, "notifyRemoteOnReadyChanged() isReady = " + mPersonalAccountReady.get() +
                    "; lastAddedCallback = " + lastAddedCallback);
            if (lastAddedCallback == null) {
                synchronized (mOnPAStatusChangeListeners) {
                    int count = mOnPAStatusChangeListeners.beginBroadcast();
                    while (count > 0) {
                        count--;
                        final IOnPAStatusChangeListener callback =
                                mOnPAStatusChangeListeners.getBroadcastItem(count);
                        if (callback != null) {
                            try {
                                callback.onReady(mPersonalAccountReady.get());
                            } catch (RemoteException e) {
                                GLog.d(TAG, "Failed to notify subscriber: " + callback);
                            }
                        }
                    }
                    mOnPAStatusChangeListeners.finishBroadcast();
                }
            } else {
                try {
                    lastAddedCallback.onReady(mPersonalAccountReady.get());
                } catch (RemoteException e) {
                    GLog.d(TAG, "Notify last subscriber failed " + e.getLocalizedMessage());
                }
            }
        }
    }

    private void notifyRemoteProfilePropertyChangeFromCloud(String profilePropertyData) {
        synchronized (mLock) {
            GLog.d(TAG, "notifyRemoteProfilePropertyChangeFromCloud() " +
                    "profilePropertyData = " + profilePropertyData);
            synchronized (mOnPAConnectedProfileListeners) {
                int count = mOnPAConnectedProfileListeners.beginBroadcast();
                while (count > 0) {
                    count--;
                    final IPersonalAccountConnectedProfileListener callback =
                            mOnPAConnectedProfileListeners.getBroadcastItem(count);
                    if (callback != null) {
                        try {
                            callback.notifyProfilePropertyChangeFromCloud(profilePropertyData);
                        } catch (RemoteException e) {
                            GLog.d(TAG, "Failed to notify subscriber: " + callback);
                        }
                    }
                }
                mOnPAConnectedProfileListeners.finishBroadcast();
            }
        }
    }

    private void notifyRemoteProfilePropertyChanges(int type) {
        synchronized (mLock) {
            GLog.d(TAG, "notifyRemoteProfilePropertyChanges() type = " + type);
            synchronized (mOnPAConnectedProfileListeners) {
                int count = mOnPAConnectedProfileListeners.beginBroadcast();
                while (count > 0) {
                    count--;
                    final IPersonalAccountConnectedProfileListener callback =
                            mOnPAConnectedProfileListeners.getBroadcastItem(count);
                    if (callback != null) {
                        try {
                            callback.notifyProfilePropertyChanges(type);
                        } catch (RemoteException e) {
                            GLog.d(TAG, "Failed to notify subscriber: " + callback);
                        }
                    }
                }
                mOnPAConnectedProfileListeners.finishBroadcast();
            }
        }
    }

    private void setPersonalAccountReady(boolean isReady) {
        GLog.d(TAG, "setPersonalAccountReady(). isReady: " + isReady);
        mPersonalAccountReady.set(isReady);
        notifyRemoteOnReadyChanged(null);
    }

    private void subscribePersonalAccountService() {
        GLog.d(TAG, "subscribePersonalAccountService()");
        mPlatformServicesManager.subscribePersonalAccountService(mPersonalAccountServiceStateCallback);
    }

    private void unsubscribePersonalAccountService() {
        GLog.d(TAG, "unsubscribePersonalAccountService()");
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
        mPersonalAccountUtilInterface = null;
        try {
            if (mPersonalAccountListenerService != null) {
                mPersonalAccountListenerService.unregisterCallbackForCloudData(
                        mRemotePAConnectedProfileListener);
            } else {
                GLog.d(TAG, "unsubscribePersonalAccountService: service is null");
            }
        } catch (RemoteException e) {
            GLog.d(TAG, "RemoteException: " +
                    "mPersonalAccountListenerService.unregisterCallbackForCloudData");
        }
        mRemotePAConnectedProfileListener = null;
        mPlatformServicesManager.unsubscribe(mPersonalAccountServiceStateCallback);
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

        try {
            if (mPersonalAccountListenerService != null) {
                mPersonalAccountUtilInterface =
                    mPersonalAccountListenerService.registerUtilInterfaces();
            }
        } catch (RemoteException e) {
            GLog.d(TAG, "RemoteException:" +
                    " mIPersonalAccountListenerService.registerUtilInterfaces");
        }

        try {
            mPAConnectedProfileListener =
                    new RemotePAConnectedProfileListener.PAConnectedProfileListener() {
                        @Override
                        public void notifyProfilePropertyChangeFromCloud(String profilePropertyData) {
                            notifyRemoteProfilePropertyChangeFromCloud(profilePropertyData);
                        }

                        @Override
                        public void notifyProfilePropertyChanges(int type) {
                            notifyRemoteProfilePropertyChanges(type);
                        }
                    };
            mRemotePAConnectedProfileListener = new RemotePAConnectedProfileListener(
                    mPAConnectedProfileListener);
            if (mPersonalAccountListenerService != null) {
                mPersonalAccountListenerService.registerCallBackForCloudData(
                        mRemotePAConnectedProfileListener);
            }
        } catch (RemoteException e) {
            GLog.d(TAG, "RemoteException:" +
                    " mPersonalAccountListenerService.registerCallBackForCloudData");
        }
    }

    private final IPersonalAccountListener mPersonalAccountListener = new IPersonalAccountListener.Stub() {
        @Override
        public void notifyPersonalAccountChange(int updateStatus) {
            GLog.d(TAG, "notifyPersonalAccountChange: " + updateStatus);
            notifyRemoteOnStatusChanged(updateStatus);
            switch (updateStatus) {
                case ACCOUNT_SWITCHING:
                    setPersonalAccountReady(false);
                    break;
                case ACCOUNT_DATA_LOADED:
                case ACCOUNT_LOADED:
                    setPersonalAccountReady(true);
                    break;
            }
        }
    };

    private final PlatformServicesManager.ServiceStateChangedCallback mPersonalAccountServiceStateCallback =
            (binder -> {
                GLog.d(TAG, "subscribePersonalAccountService binder = " + binder);
                if (binder != null) {
                    mPersonalAccountListenerService =
                            IPersonalAccountListenerService.Stub.asInterface(binder);
                    //Check Personal Account initialized state and if PA initialized, register
                    //the PA callbacks, then only ACCOUNT_LOADED callback will be notified from PA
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
}
