/**
 * @file ExternalInputKeyServiceInterfaceManager.java
 * @brief ExternalInputKeyServiceInterfaceManager This class creates a connection with Extended
 * service class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleControlsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.ScreenManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut.VehicleControlsShortcutModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TabId;

import java.lang.ref.WeakReference;

/**
 * @brief ExternalInputKeyServiceInterfaceManager class creates a connection with
    Extended Service class.
 */

public final class ExternalInputKeyServiceInterfaceManager extends
        IExternalInputKeyServiceListener.Stub implements ServiceConnection {

    /**
     * Instance variable for ExternalInputKeyServiceInterfaceManager.
     */
    private static ExternalInputKeyServiceInterfaceManager sInstance;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    private ExternalInputKeyManager mExtKeyManager;

    /**
     * Constant to denote binder type.
     */
    private final String mVehicleBinderType = "binderType";

    /**
     * Constant for default bundle int value.
     */
    private final int mDefaultBundleIntValue = 0;

    /**
     * Instance of VehicleSettingsPropertyPool.
     */
    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripPropertyPool mVehicleTripPropertyPool;

    private VehicleControlsPropertyPool mVehicleControlPropertyPool;

    /**
     * Instance of VehicleSettingsProperty.
     */
    private VehicleSettingsProperty mExternalInputKey;

    private VehicleControlsProperty mControlExternalInputKey;

    /**
     * Vehicle property denoting Trip ExternalInputKey.
     */
    private VehicleTripProperty mTripExternalInputKey;

    /**
     * Variable to store selected page.
     */
    private int mPageSelected = TabId.INVALID_TAB_ID;

    /**
     * Variable to store selected screen.
     */
    private int mScreenSelected = 0;

    private int mVehicleModel = 14;

    private int mScreenSize = 6;

    /**
     * Instance of VehicleMainModel.
     */
    private WeakReference<VehicleMainModel> mVehicleMainModelRef = null;


    /**
     * variable for storing  whether tune knob is subscribed or not.
     */
    private boolean mTuneKnobSubscribed = false;


    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store service bind reference counter.
     */
    private boolean mExtServiceBindStatus = false;

    /**
     * variable to hold instance of VehicleControlsShortcutModel
     */
    private VehicleControlsShortcutModel mVehicleControlShortcutModel = null;

    /**
     * Instance of Data class
     */
    private Data mData;

    /**
     * @brief Constructor of ExternalInputKeyServiceInterfaceManager class.
     */
    private ExternalInputKeyServiceInterfaceManager() {
        TraceLog.entryLog();
        mVehicleSettingsPropertyPool = VehicleSettingsPropertyPool.getInstance();
        mVehicleTripPropertyPool = VehicleTripPropertyPool.getInstance();
        mVehicleControlPropertyPool = VehicleControlsPropertyPool.getInstance();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mData = Data.getInstance();

        if (mVehicleSettingsPropertyPool != null) {
            mExternalInputKey = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.EXTERNAL_INPUT_KEY);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_EXT_INPUT_KEY_SETTING_PROPERTYPOOL_NOT_INITIALIZED);
        }

        if (mVehicleTripPropertyPool != null) {
            mTripExternalInputKey = mVehicleTripPropertyPool.getObservable(VehicleHmiConstants
                    .TripPropertyId.EXTERNAL_INPUT_KEY);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_EXT_INPUT_KEY_TRIP_PROPERTYPOOL_NOT_INITIALIZED);
        }

        if (mVehicleControlPropertyPool != null) {
            Log.d("BACK KEY", "STFA--");

            mControlExternalInputKey = mVehicleControlPropertyPool.getObservable(
                    VehicleHmiConstants
                            .SettingsPropertyId.EXTERNAL_INPUT_KEY);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_EXT_INPUT_CONTROL_PROPERTY_POOL_NOT_INITIALIZED);
        }
        TraceLog.exitLog();
    }

    /**
     * @return Instance of ExternalInputKeyServiceInterfaceManager.
     * @brief To get the Instance of ExternalInputKeyServiceInterfaceManager.
     */
    public static ExternalInputKeyServiceInterfaceManager getInstance() {
        if (sInstance == null) {
            sInstance = new ExternalInputKeyServiceInterfaceManager();
        }
        return sInstance;
    }

    /**
     * @param vehicleMainModel : Instance of VehicleMainModel.
     * @brief Get Instance of VehicleMainModel
     */
    public void addMainModelNotifyListener(VehicleMainModel vehicleMainModel) {
        TraceLog.entryLog();
        mVehicleMainModelRef = new WeakReference<>(vehicleMainModel);
        TraceLog.log(Log.INFO, "ExternalInputKeyServiceInterfaceManager:",
                "mVehicleMainModelRef is initialized");
        TraceLog.exitLog();
    }

    /**
     * @param vehicleControlShortcutModel : Instance of VehicleMainModel.
     * @brief Get Instance of VehicleMainModel
     */
    public void addMainModelNotifyListener(VehicleControlsShortcutModel vehicleControlShortcutModel) {
        TraceLog.entryLog();
        mVehicleControlShortcutModel = vehicleControlShortcutModel;
        TraceLog.exitLog();
    }

    /**
     * @param context : Context type.
     * @brief Method to Bind with Extended service through intent.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        if (mExtSrvManager == null) {
            mContext = context.getApplicationContext();
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            extSrvMngIntent.putExtra(mVehicleBinderType, mDefaultBundleIntValue);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ESM_SRV_MNGR_NULL);
            if (context.bindService(extSrvMngIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mExtServiceBindStatus = true;
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_SUCCESS);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_FAILED);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ESM_SRV_MNGR_NOT_NULL);
            if (mVehicleControlShortcutModel != null) {
                if (mExtKeyManager == null) {
                    TraceLog.log(Log.WARN, "ExternalInputKeyServiceInterfaceManager:",
                            "mExtKeyManager is null in onbindService()");
                }
                subscribeExternalKeyPress();
            } else {
                if (mVehicleMainModelRef != null && mVehicleMainModelRef.get() != null
                        && mVehicleMainModelRef.get().isVehicleHmiOpen()) {
                    subscribeExternalKeyPress();
                    //subscribeBackKeyPress();
                } else {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                            "EIKSIM - mVehicleMainModelRef : " + mVehicleMainModelRef);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Un Subscribe with External Key Press.
     */
    public void unSubscribeExternalKeyPress() {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            mTuneKnobSubscribed = false;
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_SRV_CONNECTED,
                    "unSubscribeExternalKeyPress: EXTERNAL_KEY", "TuneKnob unSubscribed");
            mExtKeyManager.unsubscribeKeyPress(EKey.BROWSE_ENTER, ExternalInputKeyServiceInterfaceManager.this);
            mExtKeyManager.unsubscribeKeyPress(EKey.TUNE_SCROLL, ExternalInputKeyServiceInterfaceManager.this);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "TuneKnob unSubscribed");
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UNSUBSCRIBE_EXT_KEY_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief unSubScribeBackPress
     */
    public void unSubScribeBackPress() {
        TraceLog.entryLog();
        int vehicleModel1 = SystemSettingsInterfaceManager
                .getInstance().getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        if (mExtKeyManager != null && vehicleModel1 == VsmServiceInterfaceConstants.VehicleModel.DS) {
            mExtKeyManager.unsubscribeKeyPress(EKey.BACK, this);
        }
        TraceLog.exitLog();
    }

    /**
     * @param applicationContext : variable of context
     * @brief Method to get the screen resolution
     */
    private int getScreenSize(Context applicationContext) {
        int screenSize;
        ScreenResolution screenResolution = ScreenResolution.getInstance(applicationContext);
        screenSize = screenResolution.getScreenSize();
        return screenSize;
    }

    /**
     * @brief Method to Subscribe with Back Key Press.
     */
    public void subscribeBackKeyPress() {
        Log.d("BACK KEY", "subscribeExternalKeyPress--");

        Log.d("BACK KEY", "subscribeExternalKeyPress--0" + mVehicleModel);
        int vehicleModel1 = SystemSettingsInterfaceManager
                .getInstance().getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        int screenSize1 = getScreenSize(mContext);
        Log.d("BACK KEY", "subscribeExternalKeyPress--" + vehicleModel1);
        Log.d("BACK KEY", "subscribeExternalKeyPress--" + screenSize1);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SUBSRIBE_BACK_KEY_PRESS,
                "subscribeBackKeyPress vehicleModel1 : " + vehicleModel1
                        + " screenSize1 : " + screenSize1);

        if (vehicleModel1 == VsmServiceInterfaceConstants.VehicleModel.DS) {

            // Registering back button action with max priority.
            KeyPriorityPair backKey = new KeyPriorityPair();
            if (mExtKeyManager == null) {
                TraceLog.log(Log.WARN, "ExternalInputKeyServiceInterfaceManager:",
                        "mExtKeyManagerd is null");
            }
            Log.d("BACK KEY", "subscribeExternalKeyPress--1");
            backKey.setKeyCode(EKey.BACK);
            backKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);
            if (mExtKeyManager != null) {
                mExtKeyManager.subscribeKeyPress(backKey,
                        ExternalInputKeyServiceInterfaceManager.this);
            }
        }
    }

    /**
     * @brief Method to Subscribe with External Key Press.
     */
    public void subscribeExternalKeyPress() {
        entryLog();

        String topActivityName = ScreenManager.getInstance().getTopActivityName();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SUBSCRIBE_EXTERNAL_KEYPRESS,
                "subscribeExternalKeyPress mTuneKnobSubscribed : "
                        + mTuneKnobSubscribed + " mPageSelected : " + mPageSelected
                        + "topActivity: " + topActivityName);
        if (topActivityName != null && topActivityName.equals(VehicleHmiConstants.PACKAGE_VEHICLE_HMI)
                && !mTuneKnobSubscribed && (mPageSelected == TabId.SETTINGS_TAB_ID
                || mPageSelected == TabId.TRIP_TAB_ID
                || mPageSelected == VehicleHmiConstants.SELECT_CONTROL_PAGE_POSITION)) {
            // Registering browse enter key press with max priority.
            KeyPriorityPair browseEnterKey = new KeyPriorityPair();
            browseEnterKey.setKeyCode(EKey.BROWSE_ENTER);
            browseEnterKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

            // Registering turn nobe rotation with max priority.
            KeyPriorityPair scrollKey = new KeyPriorityPair();
            scrollKey.setKeyCode(EKey.TUNE_SCROLL);
            scrollKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

            // Registering all the key events to external input key library.
            if (mExtKeyManager != null) {
                Log.d("BACK KEY", "subscribeExternalKeyPress--not null");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SUBSCRIBE_EXT_KEY_SRV_CONNECTED,
                        "subscribeExternalKeyPress: EXTERNAL_KEY", "TuneKnob Subscribed");

                mTuneKnobSubscribed = true;
                Runnable tuneKnobSubscribeTask = () -> {
                    int result = VehicleHmiConstants.DEFAULT_INT_VALUE;
                    do {
                        if (mExtKeyManager != null) {
                            result = mExtKeyManager.subscribeKeyPress(browseEnterKey,
                                    ExternalInputKeyServiceInterfaceManager.this);
                            mExtKeyManager.subscribeKeyPress(scrollKey,
                                    ExternalInputKeyServiceInterfaceManager.this);

                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SUBSCRIBE_EXT_KEY_MNGR_NULL);
                        }

                    } while (result != VehicleHmiConstants.DEFAULT_INT_VALUE && mTuneKnobSubscribed);
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SUBSCRIBE_EXT_KEY_SRV_CONNECTED,
                            "EXTERNAL_KEY", "TuneKnob Thread completed" + result);
                };
                Thread subscribeTuneKnobThread = new Thread(tuneKnobSubscribeTask);
                subscribeTuneKnobThread.start();
            }
        } else {
            if (mTuneKnobSubscribed && (mPageSelected != TabId.SETTINGS_TAB_ID
                    && mPageSelected != TabId.TRIP_TAB_ID && mPageSelected != VehicleHmiConstants
                    .SELECT_CONTROL_PAGE_POSITION)) {
                unSubscribeExternalKeyPress();
            } else {
                mLoggerInstance.info(VehicleHmiLogId
                                .VEHICLE_HMI_SUBSCRIBE_EXTERNAL_KEYPRESS_TUNEKNOBSUBSCRIBED,
                        "subscribeExternalKeyPress is settings or trip page, mPageSelected: "
                                + mPageSelected);
            }
        }

        exitLog();
    }

    /**
     * @brief Method to set page selected.
     */
    public void setPageSelected(int position) {
        mPageSelected = position;
        subscribeExternalKeyPress();
    }

    /**
     * @brief Method to set screen selected.
     */
    public void setHardKeyBackPress(int screen) {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "setHardKeyBackPress screen " + screen);
        mScreenSelected = screen;
    }

    /**
     * @param name    : Component name.
     * @param service : Service object.
     * @brief Method invokes when service is connected.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.entryLog();
        Log.d("BACK KEY", "onServiceConnected--");
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_CONNECTED);
        ExtSrvManager.setBinder(service);
        mExtSrvManager = ExtSrvManager.getInstance();
        IBinder externalKeyInputServiceBinder =
                mExtSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
        if (externalKeyInputServiceBinder != null) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NOT_NULL);
            ExternalInputKeyManager.setBinder(externalKeyInputServiceBinder);
            mExtKeyManager = ExternalInputKeyManager.getInstance();
            if (mVehicleControlShortcutModel != null) {
                mVehicleControlShortcutModel.onExternalKeyServiceConnected();
                subscribeExternalKeyPress();
            } else {
                if (mVehicleMainModelRef != null && mVehicleMainModelRef.get() != null
                        && mVehicleMainModelRef.get().isVehicleHmiOpen()) {
                    subscribeExternalKeyPress();
                }
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_EXT_KEY_SERVICE_BINDER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param name : Component Name.
     * @brief Method invokes when service is disconnected.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_ON_SERVICE_DISCONNECTED);
        mVehicleControlShortcutModel = null;
        TraceLog.exitLog();
    }

    /**
     * @param key      : Pressed key name.
     * @param value    : Pressed key action.
     * @param priority : pressed key priority.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     * @brief Listener method for getting external input key press notifications.
     */
    @Override
    public void onKeyCB(int key, int value, int priority) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "onKeyCB key : " + key
                        + " value : " + value + " priority : " + priority);
        Log.d("BACK KEY", "onKeyCB--" + key + "-" + value + "-" + priority);
        int tuneKnobScrollOffset = value;

        if (key == EKey.BROWSE_ENTER && tuneKnobScrollOffset == EKeyAction.PRESS) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_EXT_KEY_TUNE_KNOB_BROWSE_NOTIFIED);
            if (mPageSelected == TabId.SETTINGS_TAB_ID) {
                mExternalInputKey.setData(VehicleHmiConstants.TUNE_KNOB_BROWSE_ENTER);
            } else if (mPageSelected == TabId.TRIP_TAB_ID) {
                mTripExternalInputKey.setData(VehicleHmiConstants.TUNE_KNOB_BROWSE_ENTER);
            } else if (mPageSelected == VehicleHmiConstants.SELECT_CONTROL_PAGE_POSITION) {
                mControlExternalInputKey.setData(VehicleHmiConstants.TUNE_KNOB_BROWSE_ENTER);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Browse Key-Unknown Page");
            }
        } else if (key == EKey.TUNE_SCROLL
                && tuneKnobScrollOffset > VehicleHmiConstants.ZERO_VALUE) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "onKeyCB VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_RIGHT_NOTIFIED");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_RIGHT_NOTIFIED);

            while (tuneKnobScrollOffset > VehicleHmiConstants.ZERO_VALUE) {
                if (mPageSelected == TabId.SETTINGS_TAB_ID) {
                    mExternalInputKey.setData(VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION);

                } else if (mPageSelected == TabId.TRIP_TAB_ID) {
                    mTripExternalInputKey.setData(VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION);
                } else if (mPageSelected == VehicleHmiConstants.SELECT_CONTROL_PAGE_POSITION) {
                    mControlExternalInputKey.setData(VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Tune Scroll Right-Unknown Page");
                }
                --tuneKnobScrollOffset;
            }
        } else if (key == EKey.TUNE_SCROLL
                && tuneKnobScrollOffset < VehicleHmiConstants.ZERO_VALUE) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "onKeyCB VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_LEFT_NOTIFIED");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_EXT_KEY_TUNE_KNOB_SCROLL_LEFT_NOTIFIED);
            while (tuneKnobScrollOffset < VehicleHmiConstants.ZERO_VALUE) {
                if (mPageSelected == TabId.SETTINGS_TAB_ID) {
                    mExternalInputKey.setData(VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION);

                } else if (mPageSelected == TabId.TRIP_TAB_ID) {
                    mTripExternalInputKey.setData(VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION);
                } else if (mPageSelected == VehicleHmiConstants.SELECT_CONTROL_PAGE_POSITION) {
                    mControlExternalInputKey.setData(VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Tune Scroll Left-Unknown Page");
                }
                ++tuneKnobScrollOffset;
            }
        } else if (key == EKey.BACK
                && (tuneKnobScrollOffset == 2 || tuneKnobScrollOffset == 3)) {
            Log.d("BACK KEY", "backkey pressed--");
            if (mScreenSelected == VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.BALANCE_FADE
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.SURROUND_SOUND
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.AUTO_PLAY
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.AUTO_ON_RADIO
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.AUX_VOLUME_OFFSET
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.EQUALIZER
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.LOUDNESS
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.RADIO_OFF_WITH_DOOR
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.SPEED_ADJUSTED_VOLUME
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.VOLUME_ADJUSTMENT
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.SET_TARGET_TIRE_PRESSURE
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.SET_UP_ALL_TIRE
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.REPLACE_SIGNGLE
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.TIRE_PRESSURE_MONITOR
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.TIRE_PRESSURE_SENSOR) {
                mExternalInputKey.setData(VehicleHmiConstants.BACK_KEY_PRESS);
            } else if (mScreenSelected == VehicleHmiConstants.SettingsViewId.TIRE_PRESSURE_FILL_ALERT
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.TIRE_PRESSURE_PRESET
                    || mScreenSelected == VehicleHmiConstants.SettingsViewId.VEHICLE_CONTROL_SHORTCUT_VIEW) {
                Log.d("BACK KEY", "STFA 2--");
                mControlExternalInputKey.setData(VehicleHmiConstants.BACK_KEY_PRESS);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown value");
            }
        } else if (key == EKey.BACK) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Controlshortcut back key");
            if (mScreenSelected == VehicleHmiConstants.SettingsViewId.VEHICLE_CONTROL_SHORTCUT_VIEW) {
                mControlExternalInputKey.setData(VehicleHmiConstants.BACK_KEY_PRESS);
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown value");
        }
        TraceLog.exitLog();
    }

    /**
     * @param key : Pressed key name.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     * @brief Listener method for getting external input long key press notifications.
     */
    @Override
    public void onKeyLongPressCB(int key) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @param key : Pressed key name.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     * @brief Listener method for getting external input short key press notifications.
     */
    @Override
    public void onKeyShortPressCB(int key) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind service
     */
    public void unBindService(Context context) {
        if (context != null && mExtServiceBindStatus) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ESM_SRV_BIND_UNBIND);
            mExtSrvManager = null;
            context.unbindService(this);
            mExtServiceBindStatus = false;
            mVehicleControlShortcutModel = null;
        }
    }
}


