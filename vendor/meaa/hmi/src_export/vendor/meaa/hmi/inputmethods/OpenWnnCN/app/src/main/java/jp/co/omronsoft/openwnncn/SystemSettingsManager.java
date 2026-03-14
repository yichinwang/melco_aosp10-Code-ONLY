/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package jp.co.omronsoft.openwnncn;

import android.content.Context;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class SystemSettingsManager {

    public interface TouchScreenBeepSettingsChangeListener {
        void onChange(boolean isTouchScreenBeepEnabled);
    }

    private static final String TAG = SystemSettingsManager.class.getSimpleName();

    private static SystemSettingsManager sInstance;

    private boolean mIsDestroyed;

    private final Set<TouchScreenBeepSettingsChangeListener> mTouchScreenBeepObservers =
            Collections.newSetFromMap(new ConcurrentHashMap<>(0));

    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mSystemSettingsServicePlatformCallback;
    private PlatformServicesManager.ServiceStateChangedCallback mPersonalAccountPlatformCallback;

    private IPersonalAccountListenerService mPersonalAccountService;
    private PersonalAccountListener mPersonalAccountListener;
    private ISystemSettingServiceInterface mSystemSettingServiceInterface;
    private SystemSettingServiceListener mSystemSettingServiceListener;


    /**
     * Should be called for the first time at main InputMethodService onCreate() invoked
     * in order to initialized the SystemSettingsManager properly
     *
     * @param context - Application context of InputMethodService
     * @return SystemSettingsManager instance
     */
    public static SystemSettingsManager getInstance(Context context) {
        Log.d(TAG, "getInstance()");
        if (sInstance == null) {
            Log.d(TAG, "getInstance() sInstance == null, constructing");
            sInstance = new SystemSettingsManager(new PlatformServicesManager(context.getApplicationContext()));
            sInstance.subscribePersonalAccountService();
        }
        return sInstance;
    }

    /**
     * Should be called when InputMethodService onDestroy() invoked to release resources
     */
    public static void destroy() {
        Log.d(TAG, "destroy()");
        if (sInstance != null) {
            sInstance.unsubscribeSystemSettings();
            sInstance.unsubscribePersonalAccountService();
            sInstance.mPlatformServicesManager = null;
            sInstance.mIsDestroyed = true;
            sInstance = null;
        }
    }

    private SystemSettingsManager(final PlatformServicesManager platformServicesManager) {
        Log.d(TAG, "SystemSettingsManager() CONSTRUCTOR");
        mPlatformServicesManager = platformServicesManager;
    }


    private void subscribePersonalAccountService() {
        Log.d(TAG, "subscribePersonalAccountService()");
        unsubscribePersonalAccountService();
        mPersonalAccountPlatformCallback = binder -> {
            if (binder != null) {
                mPersonalAccountService = IPersonalAccountListenerService.Stub.asInterface(binder);
                mPersonalAccountListener = new PersonalAccountListener(SystemSettingsManager.this);
                try {
                    mPersonalAccountService.registerCallBack(mPersonalAccountListener);
                } catch (RemoteException e) {
                    Log.w(TAG, "subscribePersonalAccountService() -> registerCallBack() failed " + e.getMessage());
                }
            } else {
                mPersonalAccountService = null;
            }
        };
        mPlatformServicesManager.subscribePersonalAccountService(mPersonalAccountPlatformCallback);
    }

    private void unsubscribePersonalAccountService() {
        Log.d(TAG, "unsubscribePersonalAccountService()");
        if (mPersonalAccountService != null && mPersonalAccountListener != null) {
            try {
                mPersonalAccountService.unregisterCallback(mPersonalAccountListener);
            } catch (RemoteException e) {
                Log.w(TAG, "unsubscribePersonalAccountService() -> unregisterCallBack() failed " + e.getMessage());
            }
            mPersonalAccountService = null;
            mPersonalAccountListener = null;
        }

        if (mPlatformServicesManager != null && mPersonalAccountPlatformCallback != null) {
            mPlatformServicesManager.unsubscribe(mPersonalAccountPlatformCallback);
            mPersonalAccountPlatformCallback = null;
        }
    }

    private void subscribeSystemSettings() {
        Log.d(TAG, "subscribeSystemSettings()");
        unsubscribeSystemSettings();
        mSystemSettingsServicePlatformCallback = binder -> {
            Log.d(TAG, "Attempt to subscribe to SystemSettingsService " + binder);
            if (binder != null) {
                mSystemSettingServiceInterface = ISystemSettingServiceInterface.Stub.asInterface(binder);
                mSystemSettingServiceListener = new SystemSettingServiceListener(SystemSettingsManager.this);
                try {
                    mSystemSettingServiceInterface.subscribe(mSystemSettingServiceListener);
                } catch (RemoteException e) {
                    Log.w(TAG, "subscribeSystemSettings() -> registerCallBack() failed" + e.getMessage());
                }
            }
        };
        mPlatformServicesManager.subscribeSystemSettingsService(mSystemSettingsServicePlatformCallback);
    }

    private void unsubscribeSystemSettings() {
        Log.d(TAG, "unsubscribeSystemSettings()");
        if (mSystemSettingServiceInterface != null && mSystemSettingServiceListener != null) {
            try {
                mSystemSettingServiceInterface.unsubscribe(mSystemSettingServiceListener);
            } catch (RemoteException e) {
                Log.w(TAG, "subscribeSystemSettings() -> unregisterCallBack() failed" + e.getMessage());
            }
            mSystemSettingServiceInterface = null;
            mSystemSettingServiceListener = null;
        }

        if (mPlatformServicesManager != null && mSystemSettingsServicePlatformCallback != null) {
            mPlatformServicesManager.unsubscribe(mSystemSettingsServicePlatformCallback);
            mSystemSettingsServicePlatformCallback = null;
        }
    }

    public void subscribeTouchScreenBeepSettingsChangeListener(TouchScreenBeepSettingsChangeListener observer) {
        String log = String.format(Locale.US, "subscribeTouchScreenBeepSettingsChangeListener(%s); this = %s", observer, this);
        Log.d(TAG, log);

        if (observer == null) {
            return;
        }
        mTouchScreenBeepObservers.add(observer);

        if (mSystemSettingServiceInterface != null) {
            try {
                int status = mSystemSettingServiceInterface.getStatus(SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP);
                boolean isTouchScreenBeepEnabled = status == 1;
                observer.onChange(isTouchScreenBeepEnabled);
            } catch (RemoteException remoteException) {
                Log.w(TAG, "subscribeTouchScreenBeepSettingsChangeListener() -> mSystemSettingServiceInterface.getStatus() failed" + remoteException.getMessage());
            }
        }
    }

    public void unsubscribeTouchScreenBeepSettingsChangeListener(TouchScreenBeepSettingsChangeListener observer) {
        String log = String.format(Locale.US, "unsubscribeTouchScreenBeepSettingsChangeListener(%s); this = %s", observer, this);
        Log.d(TAG, log);

        if (observer == null) {
            return;
        }
        mTouchScreenBeepObservers.remove(observer);
    }

    private void notifyTouchScreenBeepStatusChanged(boolean isEnabled) {
        String logString = String.format(Locale.US, "notifyTouchScreenBeepStatusChanged(%b)", isEnabled);
        Log.d(TAG, logString);

        mTouchScreenBeepObservers.forEach(observer -> observer.onChange(isEnabled));
    }




    private static class PersonalAccountListener extends IPersonalAccountListener.Stub {
        private final WeakReference<SystemSettingsManager> mRef;

        private PersonalAccountListener(SystemSettingsManager systemSettingsManager) {
            mRef = new WeakReference<>(systemSettingsManager);
        }

        @Override
        public void notifyPersonalAccountChange(int updateStatus) {
            String logString = String.format(Locale.US, "notifyPersonalAccountChange(%d)", updateStatus);
            Log.d(TAG, logString);

            final SystemSettingsManager systemSettingsManager = mRef.get();
            if (systemSettingsManager == null) {
                Log.d(TAG, "notifyPersonalAccountChange systemSettingsManager = null");
                return;
            }

            switch (updateStatus) {
                case ACCOUNT_DATA_LOADED:
                case ACCOUNT_LOADED:
                    if (systemSettingsManager.mIsDestroyed) {
                        Log.d(TAG, "PersonalAccountListener notifyPersonalAccountChange() systemSettingsManager has been destroyed");
                        return;
                    }
                    systemSettingsManager.subscribeSystemSettings();
                    break;
            }
        }
    }

    private static class SystemSettingServiceListener extends ISystemSettingServiceListener.Stub {
        private final WeakReference<SystemSettingsManager> mRef;

        private SystemSettingServiceListener(SystemSettingsManager systemSettingsManager) {
            mRef = new WeakReference<>(systemSettingsManager);
        }

        @Override
        public void notifyStatus(int kind, int value) {
            String logString = String.format(Locale.US, "notifyStatus(%d, %d)", kind, value);
            Log.d(TAG, logString);

            final SystemSettingsManager systemSettingsManager = mRef.get();
            if (systemSettingsManager == null) {
                Log.d(TAG, "SystemSettingServiceListener notifyStatus() systemSettingsManager = null");
                return;
            }

            if (kind == SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP) {
                Log.d(TAG, "TOUCH_SCREEN_BEEP, value=" + value);
                systemSettingsManager.notifyTouchScreenBeepStatusChanged(value == 1);
            }
        }
    }
}
