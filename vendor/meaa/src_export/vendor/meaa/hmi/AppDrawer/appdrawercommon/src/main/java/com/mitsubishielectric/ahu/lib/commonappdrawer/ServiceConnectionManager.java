/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.preference.PreferenceManager;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AudioManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.ECALL_BUTTON_VARIANT_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PNET_ECALL_BUTTON_VARIANT_KEY;

/**
 * @brief ExternalInputKeyServiceManager class creates a connection with
 * Extended Service class.
 */
public final class ServiceConnectionManager {
    private static final String TAG = ServiceConnectionManager.class.getSimpleName();

    private static final int ZERO_VALUE = 0;
    private static final int PRESSED = 1;

    private static ServiceConnectionManager sInstance;

    private ExternalInputKeyManager mExtKeyManager;
    private ExternalKnobInputCallback mCallback;
    private Runnable mBackKeyCallback;
    private SubscriptionsState mSubscriptionsStateTuneScroll = SubscriptionsState.UNSUBSCRIBE;
    private VehicleConfigManager mVehicleConfigManager;
    private final Handler mUiHandler;
    private Context mContext;
    private final AtomicBoolean mIsScreenOFF = new AtomicBoolean(false);

    private IExternalInputKeyServiceListener mExternalKnobInputServiceListener =
            new IExternalInputKeyServiceListener.Stub() {
                /**
                 * @param key      : Pressed key name.
                 * @param value    : Pressed key action.
                 * @param priority : pressed key priority.
                 * @brief Listener method for getting external input key press notifications.
                 */
                @Override
                public void onKeyCB(int key, int value, int priority) {
                    boolean isScreenOff = mIsScreenOFF.get();
                    GLog.d(TAG, "onKeyCB:" + key + "; value:" + value +
                            ";isScreenOff:" + isScreenOff);
                    if (mCallback == null || isScreenOff) {
                        return;
                    }
                    if (key == EKey.TUNE_SCROLL && value > ZERO_VALUE) {
                        mCallback.tuneKnobRightRotation();
                    } else if (key == EKey.TUNE_SCROLL && value < ZERO_VALUE) {
                        mCallback.tuneKnobLeftRotation();
                    } else if (key == EKey.BROWSE_ENTER && value == PRESSED) {
                        mCallback.tuneKnobBrowserEnter();
                    } else {
                        GLog.i(TAG, "Tune knob key value are different" + key + ",value" + value);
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

    private IExternalInputKeyServiceListener mExternalBackKeyInputServiceListener =
            new IExternalInputKeyServiceListener.Stub() {
                /**
                 * @param key      : Pressed key name.
                 * @param value    : Pressed key action.
                 * @param priority : pressed key priority.
                 * @brief Listener method for getting external input key press notifications.
                 */
                @Override
                public void onKeyCB(int key, int value, int priority) {
                    boolean isScreenOff = mIsScreenOFF.get();
                    GLog.d(TAG, "onKeyCB: key: " + key + "; value:" + value +
                            "; is ScreenOFF: " + isScreenOff);
                    if (mBackKeyCallback == null) {
                        return;
                    }
                    if (key == EKey.BACK && value == PRESSED && !isScreenOff) {
                        mUiHandler.post(mBackKeyCallback);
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

    private final ScreenOnOffListener mScreenOnOffListener = mIsScreenOFF::set;
    private final RemoteScreenOnOffListener mRemoteScreenOnOffListener =
            new RemoteScreenOnOffListener(mScreenOnOffListener);

    /**
     * @brief Constructor of ExternalInputKeyServiceManager class.
     */
    private ServiceConnectionManager() {
        mUiHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * @return Instance of ExternalInputKeyServiceManager.
     * @brief To get the Instance of ExternalInputKeyServiceManager.
     */
    public synchronized static ServiceConnectionManager getInstance() {
        if (sInstance == null) {
            sInstance = new ServiceConnectionManager();
        }
        return sInstance;
    }

    /**
     * Set ExternalInputKeyCallBack
     *
     * @param callback : ExternalInputKey type.
     */
    public void setCallback(ExternalKnobInputCallback callback) {
        if (mCallback == callback) return;
        if (mCallback != null) {
            unsubscribeExternalKey();
        } else {
            GLog.d(TAG, "unsubscribeExternalKey mCallback == null");
        }
        mCallback = callback;
        if (mCallback != null) {
            subscribeExternalKey();
        } else {
            GLog.d(TAG, "subscribeExternalKey mCallback == null");
        }
    }

    public void subscribeCallback(ExternalKnobInputCallback callback) {
        GLog.d(TAG, "subscribeCallback ExternalKnobInputCallback =" + callback);
        if (callback == null || mCallback == callback) return;
        if (mCallback != null) {
            unsubscribeExternalKey();
        } else {
            GLog.d(TAG, "unsubscribeExternalKey mCallback == null");
        }
        mCallback = callback;
        subscribeExternalKey();
    }

    public void unsubscribeCallback() {
        GLog.d(TAG, "unsubscribeCallback");
        mCallback = null;
        unsubscribeExternalKey();
    }

    /**
     * Subscribe wih a callback on the external Back Key press event
     * @param backKeyCallBack
     */
    public void subscribeBackKeyPressing(@Nullable Runnable backKeyCallBack) {
        unsubscribeBackHardButtonListener();
        mBackKeyCallback = backKeyCallBack;
        if (mBackKeyCallback != null) {
            subscribeBackHardButtonListener();
        }
    }

    public VehicleConfigManager getVehicleConfigManager() {
        return mVehicleConfigManager;
    }

    public void init(Context context) {
        mContext = context.getApplicationContext();
        initPlatformServicesManager();
    }

    private void initPlatformServicesManager() {
        PlatformServicesManager platformServicesManager = PlatformServicesManagerProvider
                .getInstance().getPlatformServicesManager();
        platformServicesManager.subscribeExternalInputKeyService(binder -> {
            GLog.d(TAG, "subscribeExternalInputKeyService binder = " + binder);
            if (binder != null) {
                ExternalInputKeyManager.setBinder(binder);
                mExtKeyManager = ExternalInputKeyManager.getInstance();
                // after disconnect subscription is restored
                if (mSubscriptionsStateTuneScroll == SubscriptionsState.SUBSCRIBE) {
                    subscribeTuneScroll();
                }
            }
        });
        platformServicesManager.subscribeVehicleConfigService(binder -> {
            GLog.d(TAG, "subscribeVehicleConfigService(): binder = " + binder);
            if (binder != null) {
                VehicleConfigManager.setReaderBinder(binder);
                mVehicleConfigManager = VehicleConfigManager.getInstance();
                VCByte mECallTypeByte = new VCByte();
                String key = VehicleConfig.isPnetCANArchitecture(mVehicleConfigManager) ?
                        PNET_ECALL_BUTTON_VARIANT_KEY : ECALL_BUTTON_VARIANT_KEY;
                mVehicleConfigManager.getByte(key, mECallTypeByte);
                GLog.d(TAG, "subscribeVehicleConfigService(): set eCall type to shared" +
                        " preferences: " + mECallTypeByte.value);
                PreferenceManager.
                        getDefaultSharedPreferences(mContext).edit()
                        .putInt(ECALL_BUTTON_VARIANT_KEY, mECallTypeByte.value).apply();
            }
        });
        platformServicesManager.subscribeAudioManager(binder -> {
            GLog.d(TAG, "subscribeAudioManager(): binder = " + binder);
            if (binder != null) {
                AudioModeManager.setBinder(binder);
                AudioManager.getInstance().init(AudioModeManager.getInstance());
            }
        });
        platformServicesManager.subscribeISMService(binder -> {
            if (binder != null) {
                IInfotainmentStateManagerService ismService =
                        IInfotainmentStateManagerService.Stub.asInterface(binder);
                try {
                    ismService.subscribeAvailability(mRemoteScreenOnOffListener);
                } catch (RemoteException e) {
                    GLog.d(TAG, "Remote exception on subscribeAvailability " +
                            e.getMessage());
                }
            }
        });
        platformServicesManager.subscribeSystemSettingsService(binder -> {
            GLog.d(TAG, "subscribeSystemSettingsService() binder = " + binder);
            if (binder == null) {
                return;
            }
            ISystemSettingServiceInterface systemSettingServiceInterface
                    = ISystemSettingServiceInterface.Stub.asInterface(binder);
            try {
                int touchBeepStatus = systemSettingServiceInterface.getStatus(
                        SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP);
                AudioManager.getInstance().setTouchBeepEnabled(touchBeepStatus == 1);
                GLog.d(TAG, "readSettings TOUCH_SCREEN_BEEP = " + touchBeepStatus);
            } catch (RemoteException e) {
                GLog.w(TAG, "readSettings error = " + e.getLocalizedMessage());
            }
            try {
                systemSettingServiceInterface.subscribe(new ISystemSettingServiceListener.Stub() {
                    @Override
                    public void notifyStatus(int kind, int value) {
                        if (kind == SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP) {
                            GLog.d(TAG, "TOUCH_SCREEN_BEEP, value=" + value);
                            AudioManager.getInstance().setTouchBeepEnabled(value == 1);
                        }
                    }
                });
            } catch (RemoteException e) {
                GLog.w(TAG, "Failed to register System Setting Service callback");
            }
        });
    }

    /**
     * @brief Method to Un Subscribe with External Key Press.
     */
    private void unsubscribeExternalKey() {
        if (mSubscriptionsStateTuneScroll == SubscriptionsState.SUBSCRIBE) {
            if (mExtKeyManager != null) {
                mExtKeyManager.unsubscribeKeyPress(EKey.TUNE_SCROLL, mExternalKnobInputServiceListener);
                mExtKeyManager.unsubscribeKeyPress(EKey.BROWSE_ENTER, mExternalKnobInputServiceListener);
                mSubscriptionsStateTuneScroll = SubscriptionsState.UNSUBSCRIBE;
            } else {
                GLog.w(TAG, "External input key service not disconnected");
            }
        }
    }

    private void subscribeExternalKey() {
        if (mSubscriptionsStateTuneScroll == SubscriptionsState.UNSUBSCRIBE) {
            subscribeTuneScroll();
        } else {
            GLog.w(TAG, "mSubscriptionsStateTuneScroll != UNSUBSCRIBE");
        }
    }

    private void subscribeTuneScroll() {
        KeyPriorityPair scrollKey = new KeyPriorityPair();
        scrollKey.setKeyCode(EKey.TUNE_SCROLL);
        scrollKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

        KeyPriorityPair browseKey = new KeyPriorityPair();
        browseKey.setKeyCode(EKey.BROWSE_ENTER);
        browseKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

        if (mExtKeyManager != null) {
            mExtKeyManager.subscribeKeyPress(scrollKey, mExternalKnobInputServiceListener);
            mExtKeyManager.subscribeKeyPress(browseKey, mExternalKnobInputServiceListener);
            mSubscriptionsStateTuneScroll = SubscriptionsState.SUBSCRIBE;
            GLog.i(TAG, "ExternalInputKey subscribeKeyPress");
        } else {
            GLog.w(TAG, "ExternalInputKey service not connected");
        }
    }

    private void subscribeBackHardButtonListener() {
        KeyPriorityPair backKey = new KeyPriorityPair();
        backKey.setKeyCode(EKey.BACK);
        backKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);
        if (mExtKeyManager != null) {
            mExtKeyManager.subscribeKeyPress(backKey, mExternalBackKeyInputServiceListener);
        }
    }

    private void unsubscribeBackHardButtonListener() {
        if (mExtKeyManager != null) {
            mExtKeyManager.unsubscribeKeyPress(EKey.BACK, mExternalBackKeyInputServiceListener);
        } else {
            GLog.w(TAG, "unsubscribeBackHardButtonListener: External input key service disconnected");
        }
    }

    /**
     * @brief Listener for pens rotation notifications.
     */
    public interface ExternalKnobInputCallback {

        /**
         * @brief Callback when rotating the knob to the right
         */
        void tuneKnobRightRotation();

        /**
         * @brief Callback when rotating the knob to the left
         */
        void tuneKnobLeftRotation();

        /**
         * @brief Callback when rotating the knob pressed
         */
        void tuneKnobBrowserEnter();
    }

    private enum SubscriptionsState {
        SUBSCRIBE,
        UNSUBSCRIBE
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
