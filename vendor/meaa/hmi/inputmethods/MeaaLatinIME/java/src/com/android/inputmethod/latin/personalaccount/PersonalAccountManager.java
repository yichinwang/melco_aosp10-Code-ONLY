/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.personalaccount;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public final class PersonalAccountManager {

    private static final String TAG = PersonalAccountManager.class.getSimpleName();

    private final PersonalAccountListener mPersonalAccountListener = new PersonalAccountListener(this);
    private final Set<AccountChangeListener> mObservers =
            Collections.newSetFromMap(new ConcurrentHashMap<>(0));
    private final AtomicBoolean mIsInitialized = new AtomicBoolean(false);

    private IPersonalAccountListenerService mIPersonalAccountListenerService;
    private IPersonalAccountVehicleInterface mIPersonalAccountVehicleInterface;
    private Handler mUiHandler;
    private PlatformServicesManager.ServiceStateChangedCallback mServiceCallback;
    private PlatformServicesManager mPlatformServicesManager;

    private PersonalAccountManager() { }

    public static PersonalAccountManager getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init(Context context) {
        String log = String.format(Locale.US, "init(%s)", context);
        GLog.d(TAG, log);

        deInit();
        initServiceCallback();
        mPlatformServicesManager = new PlatformServicesManager(context);
        mPlatformServicesManager.subscribePersonalAccountService(mServiceCallback);

        mUiHandler = new Handler(Looper.getMainLooper());
    }

    private void initServiceCallback() {
        GLog.d(TAG, "initServiceCallback()");

        mServiceCallback = binder -> {
            GLog.w(TAG, "initServiceCallback() binder = " + binder);
            if (binder != null) {
                try {
                    mIPersonalAccountListenerService = IPersonalAccountListenerService.Stub.asInterface(binder);
                    mIPersonalAccountVehicleInterface = mIPersonalAccountListenerService.registerVehicleInterface();
                    mIPersonalAccountListenerService.registerCallBack(mPersonalAccountListener);
                    GLog.d(TAG, "initServiceCallback() SUCCESS");
                } catch (RemoteException remoteException) {
                    GLog.d(TAG, "initServiceCallback() FAILED: " + remoteException.getMessage());
                }
            } else {
                GLog.d(TAG, "initServiceCallback() FAILED: binder is null");
                mIPersonalAccountListenerService = null;
            }
        };
    }

    public void deInit() {
        GLog.d(TAG, "deInit()");
        if (mPlatformServicesManager != null && mServiceCallback != null) {
            mPlatformServicesManager.unsubscribe(mServiceCallback);
        }

        if (mIPersonalAccountListenerService != null) {
            try {
                mIPersonalAccountListenerService.unregisterCallback(mPersonalAccountListener);
            } catch (RemoteException remoteException) {
                GLog.d(TAG, "deInit() FAILED: " + remoteException.getMessage());
            }
        }
    }

    /**
     * Subscribe change PersonalAccount events. E.g. switching user
     *
     * @param observer
     */
    public void subscribePersonalAccountListener(AccountChangeListener observer) {
        String log = String.format(Locale.US, "subscribePersonalAccountListener(%s); this = %s", observer, this);
        GLog.d(TAG, log);

        if (observer == null) {
            return;
        }
        mObservers.add(observer);
        observer.onInitialized(mIsInitialized.get());
    }

    /**
     * Unsubscribe from PersonalAccount change events. E.g. switching user
     *
     * @param observer
     */
    public void unsubscribePersonalAccountListener(AccountChangeListener observer) {
        String log = String.format(Locale.US, "unsubscribePersonalAccountListener(%s); this = %s", observer, this);
        GLog.d(TAG, log);

        if (observer == null) {
            return;
        }
        mObservers.remove(observer);
    }

    public IPersonalAccountVehicleInterface getPersonalAccountVehicleInterface() {
        return mIPersonalAccountVehicleInterface;
    }

    public boolean isInitialized() {
        return mIsInitialized.get();
    }

    private void notifyStatusChanged() {
        GLog.d(TAG, "notifyStatusChanged(); this = " + this);
        mObservers.forEach(observer -> observer.onInitialized(mIsInitialized.get()));
    }

    private void notifyLanguagesLoaded() {
        GLog.d(TAG, "notifyLanguagesLoaded(); this = " + this);
        mObservers.forEach(AccountChangeListener::onLanguagesLoaded);
    }

    private static class PersonalAccountListener extends IPersonalAccountListener.Stub {
        private WeakReference<PersonalAccountManager> mRef;

        PersonalAccountListener(final PersonalAccountManager personalAccountManager) {
            mRef = new WeakReference<>(personalAccountManager);
        }

        @Override
        public void notifyPersonalAccountChange(int status) {
            String log = String.format(Locale.US, "notifyPersonalAccountChange(%d); this = %s", status, this);
            GLog.d(TAG, log);

            PersonalAccountManager personalAccountManager = mRef.get();
            if (personalAccountManager == null) {
                return;
            }
            switch (status) {
                case PersonalAccountListenerConstants.OperationStatus.ACCOUNT_SWITCHING:
                    personalAccountManager.mIsInitialized.set(false);
                    personalAccountManager.mUiHandler.post(() -> {
                        PersonalAccountManager personalAccountManager1 = mRef.get();
                        if (personalAccountManager != null) {
                            personalAccountManager1.notifyStatusChanged();
                        }
                    });
                    break;
                case PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED:
                case PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED:
                    personalAccountManager.mIsInitialized.set(true);
                    personalAccountManager.mUiHandler.post(() -> {
                        PersonalAccountManager personalAccountManager1 = mRef.get();
                        if (personalAccountManager != null) {
                            personalAccountManager1.notifyStatusChanged();
                            personalAccountManager1.notifyLanguagesLoaded();
                        }
                    });
                    break;
                case PersonalAccountListenerConstants.OperationStatus.LANGUAGE_SET_READY:
                    personalAccountManager.mUiHandler.post(() -> {
                        PersonalAccountManager personalAccountManager1 = mRef.get();
                        if (personalAccountManager != null) {
                            personalAccountManager1.notifyLanguagesLoaded();
                        }
                    });
                    break;
            }
        }
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final PersonalAccountManager sInstance = new PersonalAccountManager();
    }

    public interface AccountChangeListener {
        void onInitialized(boolean isInitialized);
        void onLanguagesLoaded();
    }
}
