/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.account;

import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

import java.util.Locale;

import static com.mitsubishielectric.ahu.launcher.lib.common.data.account.AccountManagerImpl.INVALID_ACCOUNT_ID;

/**
 * Created by maksym.s.moroz@globallogic.com on 16.12.19.
 */

public final class AccountChangeNotifier {
    private static final String TAG = AccountChangeNotifier.class.getSimpleName();
    private static final int RETRY_DELAY = 500;
    private static final int PA_RETRY_COUNT = 5;
    private final PlatformServicesManager mPlatformServicesManager;
    private final MainThreadExecutor mMainThreadExecutor;
    private final PersonalAccountListener mPersonalAccountListener;
    private IPersonalAccountListenerService mIPersonalAccountListenerService;
    private IPersonalAccountUtilInterface mPersonalAccountUtilInterface;
    private AccountChangeListener mListener;
    private final Handler mRetryActionHandler = new Handler();
    private Runnable mRetryAction;
    private int mRetryCount;

    public AccountChangeNotifier(PlatformServicesManager platformServicesManager,
                                 MainThreadExecutor mainThreadExecutor) {
        GLog.d(TAG, "AccountChangeNotifier()");
        mPlatformServicesManager = platformServicesManager;
        mMainThreadExecutor = mainThreadExecutor;
        mPersonalAccountListener = new PersonalAccountListener();
    }

    public void setListenerAndBindToService(AccountChangeListener listener) {
        GLog.d(TAG, "setListenerAndBindToService(); listener = " + listener);
        mListener = listener;
        bindPersonalAccount(mPlatformServicesManager);
    }

    public void notifyLastModeOnResume(boolean onResume) {
        GLog.d(TAG, "notifyLastModeOnResume onResume : " + onResume);
        if (onResume) {
            checkIsPersonalAccountReady();
        } else {
            unregisterPaCallback();
        }
    }

    private void bindPersonalAccount(PlatformServicesManager platformServicesManager) {
        GLog.d(TAG, "bindPersonalAccount()");
        platformServicesManager.subscribePersonalAccountService(binder -> {
            GLog.d(TAG, "subscribePersonalAccountService() binder = " + binder);
            if (binder != null) {
                mIPersonalAccountListenerService =
                        IPersonalAccountListenerService.Stub.asInterface(binder);
                GLog.d(TAG, "mIPersonalAccountListenerService = " + mIPersonalAccountListenerService);
                try {
                    mPersonalAccountUtilInterface = mIPersonalAccountListenerService.registerUtilInterfaces();
                    checkIsPersonalAccountReady();
                } catch (RemoteException ignored) {
                    GLog.d(TAG, "Error occurred while registering a callback in the " +
                            "personal account service");
                }
            } else {
                mIPersonalAccountListenerService = null;
                mListener.onDisconnected();
            }
        });
    }

    private void checkIsPersonalAccountReady() {
        GLog.d(TAG, "checkIsPersonalAccountReady");
        mRetryCount = 0;
        if (mRetryAction == null) {
            mRetryAction = () -> {
                try {
                    if (mIPersonalAccountListenerService != null) {
                        boolean isPaInitialised = mIPersonalAccountListenerService.isPersonalAccountInitialised();
                        if (!isPaInitialised && mRetryCount < PA_RETRY_COUNT) {
                            GLog.d(TAG, "PA not ready, mRetryCount : " + mRetryCount);
                            mRetryActionHandler.postDelayed(mRetryAction, RETRY_DELAY);
                            mRetryCount++;
                        } else if (isPaInitialised) {
                            mRetryActionHandler.removeCallbacksAndMessages(null);
                            GLog.d(TAG, "PA ready,  mRetryCount : " + mRetryCount);
                            registerPaCallback();
                        } else {
                            mRetryActionHandler.removeCallbacksAndMessages(null);
                            GLog.d(TAG, "Failed to subscribe PA callback, mRetryCount: " + mRetryCount);
                        }
                    } else {
                        mRetryActionHandler.removeCallbacksAndMessages(null);
                        GLog.d(TAG, "mIPersonalAccountListenerService is null");
                    }
                } catch (RemoteException e) {
                    GLog.d(TAG, "Error occurred while registering a callback in the " +
                            "personal account service");
                }
            };
        }
        mRetryActionHandler.post(mRetryAction);
    }

    private void registerPaCallback() {
        GLog.d(TAG, "registerPaCallback");
        try {
            if (mIPersonalAccountListenerService != null) {
                mIPersonalAccountListenerService.registerCallBack(mPersonalAccountListener);
            } else {
                GLog.d(TAG, "mIPersonalAccountListenerService is null");
            }
        } catch (RemoteException e) {
            GLog.d(TAG, "Error occurred while registering a callback in the " +
                    "personal account service");
        }
    }

    private void unregisterPaCallback() {
        GLog.d(TAG, "unregisterPaCallback");
        try {
            if (mIPersonalAccountListenerService != null) {
                mIPersonalAccountListenerService.unregisterCallback(mPersonalAccountListener);
            } else {
                GLog.d(TAG, "mIPersonalAccountListenerService is null");
            }
        } catch (RemoteException e) {
            GLog.d(TAG, "Error occurred while unregistering a callback in the " +
                    "personal account service");
        }
    }

    public interface AccountChangeListener {
        void onAccountSwitching(int id);

        void onAccountLoaded(int id);

        void onAccountChanging(int id);

        void onAccountChangedViaDeletion();

        void onDisablingValetMode();

        void onClearAllData();

        void onDisconnected();
    }

    private class PersonalAccountListener extends IPersonalAccountListener.Stub {
        @Override
        public void notifyPersonalAccountChange(int status) {
            String msg = String.format(Locale.US,
                    "notifyPersonalAccountChange(); id[%d], status [%d]",
                    getCurrentAccountId(), status);
            GLog.d(TAG, msg);
            switch (status) {
                case PersonalAccountListenerConstants.OperationStatus.ACCOUNT_SWITCHING:
                case PersonalAccountListenerConstants.OperationStatus.VALET_MODE_ACTIVATED:
                case PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET:
                    process(() -> mListener.onAccountSwitching(getCurrentAccountId()));
                    break;
                case PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED:
                case PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED:
                    process(() -> mListener.onAccountLoaded(getCurrentAccountId()));
                    break;
                case PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING:
                    process(() -> mListener.onAccountChanging(getCurrentAccountId()));
                    break;
                case PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETION:
                    process(() -> mListener.onAccountChangedViaDeletion());
                    break;
                case PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL:
                    process(() -> mListener.onClearAllData());
                    break;
                case PersonalAccountListenerConstants.OperationStatus.VALET_MODE_DEACTIVATED:
                    process(() -> mListener.onDisablingValetMode());
                    break;
            }
        }

        private void process(Runnable runnable) {
            mMainThreadExecutor.execute(runnable);
        }
    }

    private int getCurrentAccountId() {
        int result = INVALID_ACCOUNT_ID;
        try {
            if (mPersonalAccountUtilInterface != null) {
                result = mPersonalAccountUtilInterface.getActiveAccountId();
            }
        } catch (RemoteException e) {
            GLog.i(TAG, "something went wrong while attempt to get account id");
        }
        return result;
    }
}
