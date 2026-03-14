/**
 * @file SystemSettingsServiceInterfaceManager.java
 * @brief SystemSettingsServiceInterfaceManager This class creates a connection with System
 * Settings service class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ramzi
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.SystemPropertyKindType;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Timer;
import com.mitsubishielectric.ahu.app.vehicle.common.components.UserProfileKindType;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant.Kind;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

/**
 * @brief SystemSettingsServiceInterfaceManager class creates a System Settings service class.
 */

public class SystemSettingsInterfaceManager extends ISystemSettingServiceListener.Stub implements
        ServiceConnection {

    /**
     * Instance variable for SystemSettingsServiceInterfaceManager.
     */
    private static SystemSettingsInterfaceManager sInstance;

    /**
     * Instance of IUtil class.
     */
    private static Util sUtil = new Util();

    /**
     * Instance of IVehicleServiceInterface.
     */
    private ISystemSettingServiceInterface mSystemSettingServiceInterface = null;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager.
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager =
            ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Instance of VehicleSettingsPropertyPool.
     */
    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool;

    /**
     * Instance of Data class
     */
    private Data mData = Data.getInstance();

    /**
     * Instance of VehicleSettingsProperty.
     */
    private VehicleSettingsProperty mChangedSettingsId;

    /**
     * Instance of VehicleSettingsProperty denoting Setting Screen Display status.
     */
    private VehicleSettingsProperty mSettingScreen;

    /**
     * Instance of SystemPropertyKindType.
     */
    private SystemPropertyKindType mSystemPropertyKindType = new SystemPropertyKindType();

    /**
     * Instance of UserProfileKindType.
     */
    private UserProfileKindType mUserProfileKindType = new UserProfileKindType();

    /**
     * Instance of AddioSettingProperty.
     */
    private VehicleSettingsProperty mAudioSettingsId;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of VehicleMainModel.
     */
    private WeakReference<VehicleMainModel> mVehicleMainModel = null;

    /**
     * Instance of VehicleMainModel.
     */
    private WeakReference<VehicleMainActivity> mVehicleMainActivityRef = null;

    /**
     * Instance of VehicleSettingsProperty denoting Settings ID.
     */
    private VehicleSettingsProperty mSettingsId;
    /**
     * variable to hold current selected property name.
     */
    private int mCurrentSelectedPropertyName = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * variable to hold current selected property value.
     */
    private int mCurrentSelectedPropertyValue = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * variable to save Display Brightness Kind constant value.
     */
    private int mDisplayBrightnessKind;

    /**
     * Variable to store service bind reference counter.
     */
    private boolean mSssServiceBindStatus = false;

    /**
     * Variable to store service bind reference counter.
     */
    private boolean mLanguageSetOne = false;

    /**
     * Instance of VehicleSettingsProperty denoting working condition status.
     */
    private int mWorkingStatus = VsmServiceInterfaceConstants.INVALID_VALUE;


    /**
     * Member variable to hold the instance of timer
     */
    private Timer mTabTimer = new Timer(VehicleHmiConstants.ONE_SEC) {
        @Override
        public void onTimerStopped() {
            mTabTimer.stop();
            if (mVehicleMainActivityRef != null && mVehicleMainActivityRef.get() != null) {
                mVehicleMainActivityRef.get().addBaseFragment();
            } else {
                TraceLog.log(Log.WARN, "SSIinterfaceManager:",
                        "Vehicle main activity weak reference is NULL");
            }
        }
    };

    /**
     * Member variable to hold package handler thread instance
     */
    private HandlerThread mPackageHandlerThread = new HandlerThread("package_thread");

    /**
     * Member variable to hold package handler instance
     */
    private Handler mPackageHandler;

    /**
     * @brief Constructor of SystemSettingsServiceInterfaceManager class.
     */
    private SystemSettingsInterfaceManager() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        mVehicleSettingsPropertyPool = VehicleSettingsPropertyPool.getInstance();

        //Get all observable properties for Vehicle front
        if (mVehicleSettingsPropertyPool != null) {
            mChangedSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_CHANGED_SETTINGS_ID);
            mSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_ID);
            mAudioSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.AUDIO_SETTINGS);
            mSettingScreen = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTING_DISPLAY);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SYS_PROPERTYPOOL_NOT_INITIALIZED);
        }

        TraceLog.exitLog();
    }

    /**
     * @return Instance of SystemSettingsServiceInterfaceManager.157
     * @brief To get the Instance of SystemSettingsServiceInterfaceManager.
     */
    public static SystemSettingsInterfaceManager getInstance() {
        if (sInstance == null) {
            sInstance = new SystemSettingsInterfaceManager();
        }
        return sInstance;
    }

    /**
     * @param vehicleMainModel : Instance of VehicleMainModel.
     * @brief Get Instance of VehicleMainModel
     */
    public void addMainModelNotifyListener(VehicleMainModel vehicleMainModel) {
        TraceLog.entryLog();
        mVehicleMainModel = new WeakReference<>(vehicleMainModel);
        TraceLog.exitLog();
    }

    /**
     * @param vehicleMainActivity : Instance of VehicleMainActivity.
     * @brief Get Instance of VehicleMainModel
     */
    public void addActivity(VehicleMainActivity vehicleMainActivity) {
        TraceLog.entryLog();
        mVehicleMainActivityRef = new WeakReference<>(vehicleMainActivity);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "SSIM -  mVehicleMainActivityRef is initialized.");
        TraceLog.exitLog();
    }

    /**
     * Method to Bind with System Settings service through intent.
     *
     * @param context : Context type.
     */
    public void bindSystemSettingsService(Context context) {
        TraceLog.entryLog();
        mContext = context.getApplicationContext();
        if (mSystemSettingServiceInterface == null) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "bindSystemSettingsService 1");
            Intent systemSettingsServiceIntent = new Intent();
            systemSettingsServiceIntent.setClassName(SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME,
                    SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                            + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);
            log("class name", SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                    + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SYS_PACKAGE_NAME,
                    SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                            + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);

            systemSettingsServiceIntent.putExtra(VehicleHmiConstants.BINDER_TYPE,
                    VehicleHmiConstants.DEFAULT_INT_VALUE);
            if (context.bindService(systemSettingsServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                log(Log.INFO, VehicleHmiConstants.TAG, "Service binding successful");
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SYS_BIND_SUCCESSFUL);
                mSssServiceBindStatus = true;
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SYS_BIND_FAILED);
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "bindSystemSettingsService 2");
            mVehicleMainModel.get().onSystemSettingServiceServiceConnected();
        }

        TraceLog.exitLog();
    }

    /**
     * @param propertyName  : int - setting id.
     * @param propertyValue : int - setting value.
     * @brief Method to set the setting list.
     */
    public void setStatus(int propertyName, int propertyValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "SSIinterfaceManager:",
                "Property name:-" + propertyName + " Property Value:-" + propertyValue);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                " HMI_APP setStatus settingId and settingValue is " + String.valueOf(propertyName)
                        + "   " + String.valueOf(propertyValue));
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_SETSTATUS_PROPERTY_DETAIL,
                new Integer[]{propertyName, propertyValue});
        try {
            if (propertyName == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
                propertyName = VsmServiceInterfaceConstants.Kind.LANGUAGE_HMI;
            } else if (mUserProfileKindType != null
                    && mUserProfileKindType.showSettingSavedSystemSettingKind(propertyName)) {
                mCurrentSelectedPropertyName = propertyName;
                mCurrentSelectedPropertyValue = propertyValue;
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "LANGUAGE_HMI");
            }
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(propertyName, propertyValue);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_SERVICE_INTERFACE_NULL);
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "SystemSettingServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.TAG, e);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SET_STATUS_REMOTE_EXCEPTION, e.getMessage());
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("setStatus", e);
            mLoggerInstance.error(VehicleHmiLogId.VEHICLE_HMI_SYS_SETTING_SETSTATUS_ILLEGAL_STATE,
                    e.getMessage());
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "Vehicle HMI sys setting setStatus illegal state " + e.getMessage());
        }

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " setStatus : "
                + propertyName + " propertyValue : " + propertyValue + " mCurrentSelectedPropertyName : "
                + mCurrentSelectedPropertyName + " mCurrentSelectedPropertyValue : "
                + mCurrentSelectedPropertyValue);
        // Resetting stored property name and property value when Settings restored to default.
        if (propertyName == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION) {
            mCurrentSelectedPropertyName = VehicleHmiConstants.INVALID_INT_VALUE;
            mCurrentSelectedPropertyValue = VehicleHmiConstants.INVALID_INT_VALUE;
        }
        TraceLog.exitLog();
    }

    /**
     * @param propertyName : int - setting id.
     * @return value corresponding to requested property..
     * @brief Method to set the setting list.
     */
    public int getStatus(int propertyName) {
        int propertyValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        try {
            if (mSystemSettingServiceInterface != null) {
                propertyValue = mSystemSettingServiceInterface.getStatus(propertyName);
                TraceLog.log("HMI_APP", "getStatus kind - " + propertyName + "propertyValue" + propertyValue);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("SSSInterfaceManager getStatus RemoteException", e);
        }
        return propertyValue;
    }

    /**
     * @brief Method to request volume level.
     */
    public void getAllVolumeLevel() {
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.getAllVolumeLevel();
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("SSSInterfaceManager getAllvolumelevel RemoteException", remoteException);
        }
    }

    /**
     * @return returns true if SystemSettingServiceInterface object is available.
     * @brief Method to check SystemSettingServiceInterface Availability.
     */
    public boolean isSystemSettingServiceInterfaceAvailable() {
        boolean isAvailable = false;
        if (mSystemSettingServiceInterface != null) {
            isAvailable = true;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "SystemSettingServiceInterface null");
        }
        return isAvailable;
    }

    /**
     * @param settingsId : int setting id.
     * @return ArrayList<SettingsListItem> : arraylist of setting Items </SettingsListItem>
     * @brief Method to get the available setting details.
     */
    public ArrayList<SettingsListItem> getSettingList(int settingsId) {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_GET_SETTING_LIST_SETTING_ID, settingsId);
        ArrayList<SettingsListItem> settingsListItems = new ArrayList<>();
        try {
            if (mSystemSettingServiceInterface != null) {
                if (settingsId == Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES) {
                    setStatus(Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES, VehicleHmiConstants.Operation.ENTER);
                }
                settingsListItems = (ArrayList<SettingsListItem>) mSystemSettingServiceInterface
                        .getAvailableSettings(settingsId);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SSS_GET_SETTING_LIST_INTERFACE_NULL);

            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Service connection error", remoteException);
            mLoggerInstance.warn(VehicleHmiLogId
                    .VEHICLE_HMI_SYS_CONNECTION_EXCEPTION, remoteException.getMessage());
        } catch (NullPointerException exception) {
            TraceLog.exceptionLog("Service interface not found", exception);
            mLoggerInstance.warn(VehicleHmiLogId
                    .VEHICLE_HMI_SYS_SETTING_LIST_NULL_EXCEPTION, exception.getMessage());
        }
        return settingsListItems;
    }

    /**
     * @param name    : Component name.
     * @param service : Service object.
     * @brief Method invokes when service is connected.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.entryLog();
        mSystemSettingServiceInterface = ISystemSettingServiceInterface.Stub.asInterface(service);
        try {
            mSystemSettingServiceInterface.subscribe(this);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Service interface not found", remoteException);
            mLoggerInstance.warn(VehicleHmiLogId
                    .VEHICLE_HMI_SYS_INTERFACE_NOT_FOUND_EXCEPTION, remoteException.getMessage());
        }
        if (mVehicleMainModel != null && mVehicleMainModel.get() != null) {
            mVehicleMainModel.get().onSystemSettingServiceServiceConnected();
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
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.unsubscribe(this);
            }
            mSystemSettingServiceInterface = null;
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Service connection error", remoteException);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SYS_DISCONNECTED_CONNECTION_EXCEPTION,
                    remoteException.getMessage());
        }

        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to get SystemSettingservice interface status
     * @return boolean status
     */
    public boolean isSystemSettingServiceInterfaceNull() {
        return (null == mSystemSettingServiceInterface) ? true : false;
    }

    /**
     * @param propertyName  : int Name of Property
     * @param propertyValue : int value of Property
     * @throws RemoteException : Remote Connection exception
     * @brief To get notification of Setting property changes
     */
    @Override
    public void notifyStatus(int propertyName, int propertyValue) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                "propertyName : " + propertyName + " propertyValue : " + propertyValue);
        if (propertyName == VsmServiceInterfaceConstants.Kind.SECOND_APP_PACKAGES_LIST) {
            if (mVehicleMainModel != null) {
                checkFcaApplication();
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "propertyValue" + propertyValue);
            }
        } else if (propertyName == SysInterfaceConstant.Kind.THEME_MODE_CHANGE_REQUEST) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getLanguageUpdated() status:- "
                    + mData.getLanguageUpdated());
            if (!mData.getLanguageUpdated()) {
                Data.getInstance().setIsThemeModeChanged(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            }
        } else if (propertyName == SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS
                || propertyName == SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS) {
            VehicleControlsInterfaceManager vehicleControlsInterfaceManager =
                    VehicleControlsInterfaceManager.getInstance();
            vehicleControlsInterfaceManager.notifyTrailerWorkingCondition(propertyName, propertyValue, mContext);

            int activeSettingDetailId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();
            if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.CAMERA
                     || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING) {
                ArrayList<SettingsListItem> settingList = new ArrayList<>();
                settingList.addAll(mVehicleSettingsPropertyPool
                        .getVehicleSettingDetailList());
                ArrayList<SettingsListItem> detailList = settingList;
                for (int i = 0; i < detailList.size(); i++) {
                    if (detailList.get(i).getSettingId() == VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA) {
                        if (propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                            detailList.get(i).setIsEnable(false);
                        } else {
                            detailList.get(i).setIsEnable(true);
                        }
                    } else {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "trailerSVCAvailability not required");
                    }
                }
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
                mChangedSettingsId.setData(propertyName);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "VehicleHMI handle property id not match");
            }
        }  else if (propertyName == VsmServiceInterfaceConstants.Kind.WORKING_CONDITION) {
            if (mWorkingStatus != propertyValue) {
                int activeSettingDetailId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                        .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();

                ArrayList<SettingsListItem> detailList = null;
                if (mSystemPropertyKindType.isSystemMainSettingKind(activeSettingDetailId)) {
                    mData.setmIsMovedOtherApps(false);
                    detailList = SystemSettingsInterfaceManager.getInstance().getSettingList(activeSettingDetailId);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Not a SysteSettingService kind");
                }

                if (detailList != null) {
                    mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
                }
                mChangedSettingsId.setData(propertyName);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mWorkingStatus not equal to propertyValue");
            }
            mWorkingStatus = propertyValue;

        } else if (propertyName == VsmServiceInterfaceConstants
            .Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES) {
            propertyValue = mSystemSettingServiceInterface
                .getStatus(VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES);
            handleSettingsValue(propertyName, propertyValue);
        } else if (propertyName == VsmServiceInterfaceConstants
            .Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES) {
            propertyValue = mSystemSettingServiceInterface
                .getStatus(VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES);
            handleSettingsValue(propertyName, propertyValue);
        } else {
            int activeSettingDetailId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();
            if (mVehicleSettingsPropertyPool.getViewChangeIdList().contains(VsmServiceInterfaceConstants
                    .Kind.MY_PROFILE)) {
                if ((mSettingScreen.getData() == VehicleHmiConstants.SettingScreenDisplay.ACTIVE_SCREEN
                        && activeSettingDetailId == VsmServiceInterfaceConstants.Kind.MY_PROFILE)
                        || (mSettingScreen.getData() == VehicleHmiConstants.SettingScreenDisplay.ACTIVE_SCREEN
                        && activeSettingDetailId == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME)
                        || (mSettingScreen.getData() == VehicleHmiConstants.SettingScreenDisplay.ACTIVE_SCREEN
                        && activeSettingDetailId == VsmServiceInterfaceConstants.Kind.LANGUAGE)
                        || (mSettingScreen.getData() == VehicleHmiConstants.SettingScreenDisplay.ACTIVE_SCREEN
                        && activeSettingDetailId == VsmServiceInterfaceConstants.Kind.AUDIO)
                        || (mSettingScreen.getData() == VehicleHmiConstants.SettingScreenDisplay.ACTIVE_SCREEN
                        && activeSettingDetailId == VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND)
                        || (mSettingScreen.getData() == VehicleHmiConstants.SettingScreenDisplay.ACTIVE_SCREEN
                        && activeSettingDetailId == VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT)) {

                    if (mUserProfileKindType.showSettingSavedSystemSettingKind(propertyName)
                            && mCurrentSelectedPropertyName == propertyName
                            && mCurrentSelectedPropertyValue == propertyValue
                            && propertyName != VsmServiceInterfaceConstants.Kind.LANGUAGE) {
                        mCurrentSelectedPropertyName = VehicleHmiConstants.INVALID_INT_VALUE;
                        mCurrentSelectedPropertyValue = VehicleHmiConstants.INVALID_INT_VALUE;
                        setStatus(VsmServiceInterfaceConstants.Kind.SHOW_SETTING_SAVED_POPUP,
                                VehicleHmiConstants.DEFAULT_INT_VALUE);
                    } else if ((propertyName == VsmServiceInterfaceConstants.Kind.LANGUAGE_ACK
                            && mCurrentSelectedPropertyName == VsmServiceInterfaceConstants.Kind.LANGUAGE
                            && mCurrentSelectedPropertyValue == propertyValue)
                            || (propertyName == VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA_ACK
                            && mCurrentSelectedPropertyName == VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA
                            && mCurrentSelectedPropertyValue == propertyValue)
                            || (propertyName == VsmServiceInterfaceConstants.Kind.VOLUME_PHONE_ACK
                            && mCurrentSelectedPropertyName == VsmServiceInterfaceConstants.Kind.VOLUME_PHONE
                            && mCurrentSelectedPropertyValue == propertyValue)
                            || (propertyName == VsmServiceInterfaceConstants.Kind.VOLUME_VOICE_ACK
                            && mCurrentSelectedPropertyName == VsmServiceInterfaceConstants.Kind.VOLUME_VOICE
                            && mCurrentSelectedPropertyValue == propertyValue)
                            || (propertyName == VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION_ACK
                            && mCurrentSelectedPropertyName == VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION
                            && mCurrentSelectedPropertyValue == propertyValue)
                            || (propertyName == VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE_ACK
                            && mCurrentSelectedPropertyName == VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE
                            && mCurrentSelectedPropertyValue == propertyValue)) {
                        mCurrentSelectedPropertyName = VehicleHmiConstants.INVALID_INT_VALUE;
                        mCurrentSelectedPropertyValue = VehicleHmiConstants.INVALID_INT_VALUE;
                        setStatus(VsmServiceInterfaceConstants.Kind.SHOW_SETTING_SAVED_POPUP,
                                VehicleHmiConstants.DEFAULT_INT_VALUE);
                    } else {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "notifyStatus: Unknown Property name");
                    }
                }
            }

            if (propertyName == VsmServiceInterfaceConstants.Kind.VALET_MODE) {
                ArrayList<SettingsListItem> detailList;
                if (mSystemPropertyKindType.isSystemMainSettingKind(activeSettingDetailId)) {
                    detailList = getSettingList(activeSettingDetailId);
                } else if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.MY_PROFILE
                        || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE
                        || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.DISPLAY
                        || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.KEY_SENSE
                        || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.RESET
                        || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS
                        || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.LIGHTS) {
                    detailList = VsmServiceInterfaceManager.getInstance()
                            .getSortedSettingsDetailList(activeSettingDetailId);
                } else {
                    detailList = VsmServiceInterfaceManager.getInstance()
                            .getSettingList(activeSettingDetailId);
                }

                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
                mChangedSettingsId.setData(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION);

            } else if (mSystemPropertyKindType.isSystemSettingKind(propertyName)
                    && (propertyName != VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON)
                    && (propertyName != VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF)
                    && (propertyName != VsmServiceInterfaceConstants.Kind.THEME_MODE)) {
                if (propertyName == VsmServiceInterfaceConstants.Kind.TBM_GPS_FAIL_STATUS) {
                    handleGpsFailStatus(propertyName, propertyValue);
                } else if (propertyName == SysInterfaceConstant.Kind.DAY_NIGHT_STATUS) {
                    handleDayNightStatus(propertyName);
                } else if (propertyName == VsmServiceInterfaceConstants.Kind.LANGUAGE_SET) {
                    handleSettingsValue(propertyName, propertyValue);
                } else if (propertyName == VsmServiceInterfaceConstants.Kind.PROXI_AUX_AVAILABILITY) {
                    handleAuxAvailabilityStatus(propertyName, propertyValue);
                } else if (propertyName <= VehicleHmiConstants.VSM_MAX_KIND_VALUE) {
                    handleSettingsValue(propertyName, propertyValue);
                } else if (propertyName == VsmServiceInterfaceConstants.Kind.SETTING_ECALL_STATUS
                        || propertyName == VsmServiceInterfaceConstants.Kind.RADIO_DAB_ALARM_RES
                        || propertyName == VsmServiceInterfaceConstants.Kind.RADIO_DAB_ALARM_REQ
                        || propertyName == VsmServiceInterfaceConstants.Kind.RADIO_DAB_ALARM_AVAILABILITY
                        || propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE
                        || propertyName == VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE
                        || propertyName == VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME
                        || propertyName == VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME
                        || propertyName == VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE
                        || propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND
                        || propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME
                        || propertyName == VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE
                        || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_TYPE

                        || propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME
                        || propertyName == VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF
                        || propertyName == VsmServiceInterfaceConstants.Kind.NOTIFICATION_SOUND) {

                    handleSettingsValue(propertyName, propertyValue);
                } else if (propertyName > VehicleHmiConstants.VSM_MIN_DD_KIND_VALUE
                        && propertyName < VehicleHmiConstants.VSM_MAX_DD_KIND_VALUE) {
                    handleDriverDistraction(propertyName, propertyValue);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Kind Value Type");
                }
            } else if (propertyName == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND_AVAILABILITY) {
                handleSettingsValue(propertyName, propertyValue);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "notifyStatus: Unknown Property kind Type");
            }

            if (propertyName == VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON
                    || propertyName == VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF) {
                handleSettingsValue(propertyName, propertyValue);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the Surround Sound availability status.
     * @param kind : Setting Id.
     * @param availStatus : Setting value.
     */
    private void handleSurroundSoundAvailability(int kind, int availStatus) {
        TraceLog.entryLog();
        Log.d("SURROUND_SOUND",
                " Surround sound availability SettingId : "
                        + kind + " status " + availStatus);
        ArrayList<SettingsListItem> settingList = new ArrayList<>();
        settingList.addAll(mVehicleSettingsPropertyPool
                .getVehicleSettingDetailList());
        ArrayList<SettingsListItem> settingsDetailListItems = settingList;
        if (!settingsDetailListItems.isEmpty()) {
            for (int listIdx = 0; listIdx < settingsDetailListItems.size(); listIdx++) {
                int settingId = settingsDetailListItems.get(listIdx).getSettingId();
                if (settingId == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND) {
                    if (availStatus == VsmServiceInterfaceConstants.CommonProxy.ABSENT) {
                        settingsDetailListItems.get(listIdx)
                                .setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                        settingsDetailListItems.get(listIdx).setIsEnable(false);
                        mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
                        mChangedSettingsId.setData(kind);
                    } else {
                        settingsDetailListItems.get(listIdx)
                                .setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
                        settingsDetailListItems.get(listIdx).setIsEnable(true);
                        mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
                        mChangedSettingsId.setData(kind);
                    }
                } else {
                    TraceLog.log(Log.INFO, "SURROUND_SOUND",
                            "handleSurroundAvailabilityStatus: Unknown kind & settingId");
                }
            }
            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
            mAudioSettingsId.setData(kind);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SYS_DETAIL_LIST_ITEM_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the AUX source availability status.
     * @param kind : Setting Id.
     * @param auxAvailStatus : Setting value.
     */
    private void handleAuxAvailabilityStatus(int kind, int auxAvailStatus) {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> settingList = new ArrayList<>();
        settingList.addAll(mVehicleSettingsPropertyPool
                .getVehicleSettingDetailList());
        ArrayList<SettingsListItem> settingsDetailListItems = settingList;
        if (!settingsDetailListItems.isEmpty()) {
            for (int listIdx = 0; listIdx < settingsDetailListItems.size(); listIdx++) {
                int settingId = settingsDetailListItems.get(listIdx).getSettingId();
                if (settingId == VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET) {
                    if (auxAvailStatus == VsmServiceInterfaceConstants.CommonProxy.ABSENT) {
                        settingsDetailListItems.get(listIdx)
                                .setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                        settingsDetailListItems.get(listIdx).setIsEnable(false);
                        mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
                        mChangedSettingsId.setData(kind);
                    } else {
                        settingsDetailListItems.get(listIdx)
                                .setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
                        settingsDetailListItems.get(listIdx).setIsEnable(true);
                        mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
                        mChangedSettingsId.setData(kind);
                    }
                } else {
                    TraceLog.log(Log.INFO, "AUX_MEDIA",
                            "handleAuxAvailabilityStatus: Unknown kind & settingId");
                }
            }
            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
            mAudioSettingsId.setData(kind);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SYS_DETAIL_LIST_ITEM_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param kind          : Setting Id.
     * @param gpsFailStatus : Setting value.
     * @brief Method to handle the Gps Fail Status.
     */
    private void handleGpsFailStatus(int kind, int gpsFailStatus) {
        ArrayList<SettingsListItem> settingList = new ArrayList<>();
        settingList.addAll(mVehicleSettingsPropertyPool.getVehicleSettingDetailList());
        final ArrayList<SettingsListItem> settingsDetailListItems = settingList;
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_GPS_FAIL_KIND, kind);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_GPS_FAIL_STATUS, gpsFailStatus);

        if (settingsDetailListItems.size() > 0) {
            for (int listIdx = 0; listIdx < settingsDetailListItems.size(); listIdx++) {
                int settingId = settingsDetailListItems.get(listIdx).getSettingId();
                if (VsmServiceInterfaceConstants.Kind.TBM_GPS_FAIL_STATUS == kind
                        && (settingId == VsmServiceInterfaceConstants.Kind.GEOLOCATION)) {
                    if (gpsFailStatus == 1) {
                        settingsDetailListItems.get(listIdx).setRestrictionStatus(
                                VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                        settingsDetailListItems.get(listIdx).setIsEnable(false);
                    } else if (gpsFailStatus == 0) {
                        settingsDetailListItems.get(listIdx).setRestrictionStatus(
                                VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
                        settingsDetailListItems.get(listIdx).setIsEnable(true);
                    } else {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "handleGpsErrorStatus: Unknown GPS Fail status");
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "handleGpsErrorStatus: Unknown GPS Fail status");
                }
            }
            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
            mChangedSettingsId.setData(kind);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SYS_DETAIL_LIST_ITEM_NULL);
        }

        TraceLog.exitLog();

    }

    /**
     * @param propertyName  : Setting Id.
     * @param propertyValue : Setting value.
     * @brief Method to handle the changes in setting value.
     */
    public void handleSettingsValue(int propertyName, int propertyValue) {
        ArrayList<SettingsListItem> settingList = new ArrayList<>();
        settingList.addAll(mVehicleSettingsPropertyPool
                .getVehicleSettingDetailList());
        ArrayList<SettingsListItem> detailList = settingList;
        TraceLog.log(Log.INFO, "SSSInterfaceManager:", "handleSettingsValue():"
                + propertyName + "Value" + propertyValue);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_HANDLE_SETTINGS_VALUE_PROPERTY_NAME_VALUE,
                new Integer[]{propertyName, propertyValue});
        Boolean isUpdateNeeded = false;
        int activeSettingId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();
        int activeViewId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                .SettingsPropertyId.VEHICLE_SETTINGS_VIEW).getData();
        if (propertyName == VsmServiceInterfaceConstants.Kind.LANGUAGE_SET
                && propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            mLanguageSetOne = true;
        }
        if (propertyName == VsmServiceInterfaceConstants.Kind.SCREEN_ON_OFF) {
            if (propertyValue == VsmServiceInterfaceConstants.ScreenStatus.OFF) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ISM_SCREEN_OFF_EVENT,
                        "EXTERNAL_KEY", "Screen OFF");
                mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
                mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
            } else if (propertyValue == VsmServiceInterfaceConstants.ScreenStatus.ON
                    && mVehicleMainModel.get().isVehicleHmiOpen()) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ISM_SCREEN_ON_EVENT,
                        "EXTERNAL_KEY", "Screen ON");
                // Subscribe EIK only when current screen is not TrailerTirePressure individual list item.
                if (!mData.getTrailerSettingOpened()) {
                    mExternalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
                    mExternalInputKeyServiceInterfaceManager.subscribeBackKeyPress();
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "handleSettingsValue: Unknown Property Value");
            }
        }
        if (propertyName == VsmServiceInterfaceConstants.Kind.LANGUAGE && mSettingsId.getData()
                == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
            for (int i = 0; i < detailList.size(); i++) {
                isUpdateNeeded = true;
                if (detailList.get(i).getSettingId() == propertyValue) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.CHECKED);
                } else {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection
                            .NOT_CHECKED);
                }
            }
        } else if (isThirdLevelSettingDetail(propertyName)) {
            isUpdateNeeded = true;
            for (int i = 0; i < detailList.size(); i++) {
                if (i == propertyValue) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.CHECKED);
                } else {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                }
            }
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION && mSettingsId.getData()
                == VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION) {
            for (int i = 0; i < detailList.size(); i++) {
                isUpdateNeeded = true;
                if (detailList.get(i).getSettingId() == propertyValue) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.CHECKED);
                } else {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection
                            .NOT_CHECKED);
                }
            }
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES) {
            for (int i = 0; i < detailList.size(); i++) {
                isUpdateNeeded = true;
                if (detailList.get(i).getSettingId() == propertyName && propertyValue
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.CHECKED);
                } else if (detailList.get(i).getSettingId()
                        == propertyName && propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                } else {
                    TraceLog.log(Log.INFO, "SSSInterfaceManager:",
                            "handleSettingsValue():: else invoked in property value settings");
                }
            }

        } else if (propertyName == VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE) {
            for (int i = 0; i < detailList.size(); i++) {
                isUpdateNeeded = true;
                if (detailList.get(i).getSettingId() == propertyName
                        && propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.CHECKED);

                } else if (detailList.get(i).getSettingId() == propertyName
                        && propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.NOT_CHECKED);

                } else {
                    TraceLog.log(Log.INFO, "SSSInterfaceManager:",
                            "handleSettingsValue():: else invoked in property value settings");
                }
            }

        } else if (propertyName == VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES) {
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getSettingId()
                        == propertyName && propertyValue
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.CHECKED);
                } else if (detailList.get(i).getSettingId()
                        == propertyName && propertyValue
                        == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                } else {
                    TraceLog.log(Log.INFO, "SSSInterfaceManager:",
                            "handleSettingsValue():: Static else invoked in property value settings");
                }
            }
            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
            mChangedSettingsId.setData(propertyName);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES) {
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getSettingId() == propertyName
                        && propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.CHECKED);
                } else if (detailList.get(i).getSettingId()
                        == propertyName && propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                } else {
                    TraceLog.log(Log.INFO, "SSSInterfaceManager:",
                            "handleSettingsValue():: dynamic else invoked in property value settings");
                }
            }
            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
            mChangedSettingsId.setData(propertyName);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF) {
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getSettingId() == propertyName
                        && propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.CHECKED);
                } else if (detailList.get(i).getSettingId()
                        == propertyName && propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                } else {
                    TraceLog.log(Log.INFO, "SSSInterfaceManager:",
                            "handleSettingsValue():: dynamic else invoked in property value settings");
                }
            }
            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
            mChangedSettingsId.setData(propertyName);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND) {
            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.SURROUND_SOUND);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME) {
            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.SPEED_ADJUSTED_VOLUME);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_TYPE) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "intefrcae manager propertyName:" + propertyName + "value:" + propertyValue);
            if (propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                propertyValue = VehicleHmiConstants.TrailerTypeValue.CONVENTIONAL;
            } else if (propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                propertyValue = VehicleHmiConstants.TrailerTypeValue.GOOSNECK;
            } else {
                propertyValue = VehicleHmiConstants.TrailerTypeValue.CONVENTIONAL;
            }
            mChangedSettingsId.setData(propertyName, propertyValue);
            return;

        } else if (propertyName == VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET) {
            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.AUX_VOLUME_OFFSET);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.AUTO_PLAY) {
            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.AUTO_PLAY);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO) {
            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.AUTO_ON_RADIO);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.LOUDNESS) {
            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.LOUDNESS);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR) {
            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.RADIO_OFF_WITH_DOOR);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SYSTEMSETTINGSMANAGER_DISPLAY_SET_THEME_VALUE,
                    propertyValue);
            isUpdateNeeded = true;
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND_AVAILABILITY) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "HandleSettingsValue Surround sound availability");
            isUpdateNeeded = true;
        } else if (activeViewId == VehicleHmiConstants.SettingsViewId.VOLUME_ADJUSTMENT
                && (propertyName == VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA
                || propertyName == VsmServiceInterfaceConstants.Kind.VOLUME_PHONE
                || propertyName == VsmServiceInterfaceConstants.Kind.VOLUME_VOICE
                || propertyName == VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION
                || propertyName == VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE)) {
            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.VOLUME_ADJUSTMENT);

        } else if (propertyName == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE) {
            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.BALANCE_FADE_BALANCE);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE) {
            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.BALANCE_FADE_FADE);

        } else if (activeViewId == VehicleHmiConstants.SettingsViewId.EQUALIZER
                && (propertyName == VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS
                || propertyName == VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE
                || propertyName == VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE)) {
            switch (propertyName) {
                case VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS:
                    mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
                    mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.EQUALIZER_BASS);
                    break;
                case VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE:
                    mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
                    mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.EQUALIZER_MIDDLE);
                    break;
                case VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE:
                    mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
                    mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.EQUALIZER_TERBLE);
                    break;
                default:
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_EQUALIZER_ID_NOT_MATCHED);
                    break;
            }

        } else if ((activeSettingId == VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS
                || activeSettingId == VsmServiceInterfaceConstants.Kind.MY_PROFILE)
                && propertyName == VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY
                && sUtil.isPnetArchitecture()) {
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getSettingId() == VsmServiceInterfaceConstants
                        .Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY) {
                    int[] optionsList = new int[]{propertyValue, 0};
                    detailList.get(i).setSettingPossibleValues(optionsList);
                    isUpdateNeeded = true;
                }
            }
        } else {
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getSettingId() == propertyName) {
                    if (propertyName == VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS) {
                        detailList.get(i).setSettingValue(Util.contains(detailList.get(i)
                                .getSettingPossibleValues(), propertyValue));
                    } else {
                        int[] possibleValues = detailList.get(i).getSettingPossibleValues();
                        detailList.get(i).setSettingValue(checkAndUpdateValue(propertyName,
                                propertyValue, possibleValues));
                    }
                    if (VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER == propertyName) {
                        if (propertyValue == SysInterfaceConstant.DEFAULT_PHONE_VALUE_TRUE) {
                            detailList.get(i).setIsEnable(true);
                        } else if (propertyValue == SysInterfaceConstant.DEFAULT_PHONE_VALUE_FALSE) {
                            detailList.get(i).setIsEnable(false);
                        }
                    } else {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NOT_RELATED_DEVICE_MANAGER);
                    }
                    isUpdateNeeded = true;
                    break;
                } else if (detailList.get(i).getSettingId() == VsmServiceInterfaceConstants.Kind
                        .ENABLE_TWO_ACTIVE_PHONES && propertyName == VsmServiceInterfaceConstants
                        .Kind.THREE_WAY_CALL_STATUS) {
                    if (propertyValue == SysInterfaceConstant.DEFAULT_PHONE_VALUE_TRUE) {
                        detailList.get(i).setIsEnable(false);
                    } else if (propertyValue == SysInterfaceConstant.DEFAULT_PHONE_VALUE_FALSE) {
                        detailList.get(i).setIsEnable(true);
                    } else {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "handleSettingsValue: 3Way Call Status-Unknown Property Value");
                    }
                    isUpdateNeeded = true;
                    break;
                } else if (detailList.get(i).getSettingId() == VsmServiceInterfaceConstants.Kind
                        .DEVICE_MAMAGER && propertyName == VsmServiceInterfaceConstants
                        .Kind.SETTING_ECALL_STATUS) {
                    if (propertyValue == SysInterfaceConstant.DEFAULT_PHONE_VALUE_FALSE) {
                        detailList.get(i).setIsEnable(false);
                    } else if (propertyValue == SysInterfaceConstant.DEFAULT_PHONE_VALUE_TRUE) {
                        detailList.get(i).setIsEnable(true);
                    } else {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "handleSettingsValue: ECall Status-Unknown Property Value");
                    }
                    isUpdateNeeded = true;
                    break;
                } else if (radioSetupResponseConstant().contains(propertyName)) {
                    handleRadioSetupResponseUpdateList(detailList, propertyName,
                            propertyValue, radioSetupConstantMap().get(propertyName));
                    isUpdateNeeded = true;
                    break;
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "handleSettingsValue: Unknown Property Name");
                }
            }
        }
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "handleSettingsValue: HMI_APP isUpdateNeeded : " + isUpdateNeeded);
        if (isUpdateNeeded) {
            if (propertyName == VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH
                    || propertyName == VsmServiceInterfaceConstants.Kind.SET_DATE_YEAR) {
                int[] options = new int[]{1, 2, 3,
                        Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH)};
                for (int count = VehicleHmiConstants.DEFAULT_INT_VALUE; count < detailList.size();
                     count++) {
                    if (detailList.get(count).getSettingId()
                            == VsmServiceInterfaceConstants.Kind.SET_DATE_DAY) {
                        detailList.get(count).setSettingPossibleValues(options);
                        int currentSettingValue = Calendar.getInstance().getActualMaximum(
                                Calendar.DAY_OF_MONTH) <= detailList.get(count).getSettingValue()
                                ? Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH) :
                                detailList.get(count).getSettingValue();
                        detailList.get(count).setSettingValue(currentSettingValue);
                        break;
                    } else {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NOT_RELATED_DATE);
                    }
                }
            } else if (propertyName == VsmServiceInterfaceConstants.Kind.DISPLAY_MODE) {
                handleDayNightStatus(propertyName);
            } else if (propertyName == VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS && detailList
                    .get(VehicleHmiConstants.ZERO_INDEX).getSettingType()
                    == VsmServiceInterfaceConstants.Kind.MY_PROFILE) {
                detailList.clear();
                detailList = VsmServiceInterfaceManager.getInstance()
                        .getSettingList(VsmServiceInterfaceConstants.Kind.MY_PROFILE);
                ArrayList<SettingsListItem> systemSettingsList = SystemSettingsInterfaceManager
                        .getInstance().getSettingList(VsmServiceInterfaceConstants.Kind.MY_PROFILE);
                detailList = Util.mergeSettingListItem(detailList, systemSettingsList);
            } else if (propertyName == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
                int activeSettingDetailId = mVehicleSettingsPropertyPool.getObservable(
                        VehicleHmiConstants.SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();
                if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.MY_PROFILE) {
                    for (int count = VehicleHmiConstants.DEFAULT_INT_VALUE; count < detailList.size();
                         count++) {
                        if (detailList.get(count).getSettingId()
                                == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
                            String deviceLocale = Locale.getDefault().toString();
                            int selectedLanguage = Util.getLanguageId(deviceLocale, mLanguageSetOne);
                            detailList.get(count).setSettingValue(selectedLanguage);
                            break;
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NOT_RELATED_LANGUAGE);
                        }
                    }
                }
            } else if (propertyName == VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS) {
                for (int count = VehicleHmiConstants.DEFAULT_INT_VALUE; count < detailList.size();
                     count++) {
                    if (detailList.get(count).getSettingId() == VsmServiceInterfaceConstants
                            .Kind.TIME_CONVERSION) {
                        if (propertyValue == VehicleHmiConstants.ToggleSelection.CHECKED) {
                            detailList.get(count).setIsEnable(false);
                        } else {
                            detailList.get(count).setIsEnable(true);
                        }
                    }
                }
                if (propertyValue == VehicleHmiConstants.ToggleSelection.CHECKED) {
                    int currentTimeFormat = getStatus(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24);
                    int currentHours = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
                    int currentMinutes = Calendar.getInstance().get(Calendar.MINUTE);
                    for (int count = VehicleHmiConstants.DEFAULT_INT_VALUE; count < detailList.size();
                         count++) {
                        switch (detailList.get(count).getSettingId()) {
                            case VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS:
                                if (currentTimeFormat == VehicleHmiConstants.ToggleSelection.NOT_CHECKED) {
                                    if (currentHours > VehicleHmiConstants.FORMAT_12) {
                                        currentHours = currentHours - VehicleHmiConstants.FORMAT_12;
                                    } else if (currentHours == VehicleHmiConstants.FORMAT_ZERO) {
                                        currentHours = VehicleHmiConstants.FORMAT_12;
                                    } else {
                                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                                "Unknown Hour Format");
                                    }
                                }
                                detailList.get(count).setSettingValue(currentHours);
                                break;
                            case VsmServiceInterfaceConstants.Kind.SET_TIME_MINUTES:
                                detailList.get(count).setSettingValue(currentMinutes);
                                break;
                            case VsmServiceInterfaceConstants.Kind.SET_DATE:
                                int[] optionsList;
                                String pattern = getSystemDatePattern();
                                if (pattern.equalsIgnoreCase(VehicleHmiConstants.DATE_FORMAT_MM_DD_YY)) {
                                    optionsList = new int[]{getMonth(), getDay(), getYear()};
                                } else if (pattern.equalsIgnoreCase(VehicleHmiConstants.DATE_FORMAT_DD_MM_YY)) {
                                    optionsList = new int[]{getDay(), getMonth(), getYear()};
                                } else if (pattern.equalsIgnoreCase(VehicleHmiConstants.DATE_FORMAT_YY_DD_MM)) {
                                    optionsList = new int[]{getYear(), getDay(), getMonth()};
                                } else {
                                    optionsList = new int[]{getDay(), getMonth(), getYear()};
                                }
                                detailList.get(count).setSettingPossibleValues(optionsList);
                                break;
                            default:
                                break;
                        }
                    }
                }
            } else if ((activeSettingId == VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE
                    || activeSettingId == VsmServiceInterfaceConstants.Kind.CLOCK_SETTINGS
                    || activeSettingId == VsmServiceInterfaceConstants.Kind.MY_PROFILE)
                    && (propertyName == SysInterfaceConstant.Kind.SET_TIME_HOURS
                    || propertyName
                    == SysInterfaceConstant.Kind.SET_TIME_MINUTES || propertyName
                    == VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24)) {
                if (activeSettingId == VsmServiceInterfaceConstants.Kind.MY_PROFILE) {
                    detailList.clear();
                    detailList = VsmServiceInterfaceManager.getInstance()
                            .getSettingList(VsmServiceInterfaceConstants.Kind.MY_PROFILE);
                    ArrayList<SettingsListItem> systemSettingsList = SystemSettingsInterfaceManager
                            .getInstance().getSettingList(VsmServiceInterfaceConstants.Kind.MY_PROFILE);
                    detailList = Util.mergeSettingListItem(detailList, systemSettingsList);
                } else {
                    detailList = getSettingList(activeSettingId);
                }
                if (propertyName == VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24) {
                    for (int count = VehicleHmiConstants.DEFAULT_INT_VALUE; count < detailList.size();
                         count++) {

                        if (detailList.get(count).getSettingId() == VsmServiceInterfaceConstants
                                .Kind.TIME_CONVERSION) {
                            if (propertyValue == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                detailList.get(count).setIsEnable(false);
                            } else {
                                detailList.get(count).setIsEnable(true);
                            }
                        }

                        if (detailList.get(count).getSettingId() == VsmServiceInterfaceConstants.Kind
                                .TIME_FORMAT_12_24) {
                            detailList.get(count).setSettingValue(propertyValue);
                        }


                    }
                }
            } else if (propertyName == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND_AVAILABILITY) {
                handleSurroundSoundAvailability(propertyName, propertyValue);
            } else if (activeSettingId == VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE
                    && propertyName == VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE) {
                if (propertyName == VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE) {
                    for (int count = VehicleHmiConstants.DEFAULT_INT_VALUE; count < detailList.size();
                         count++) {
                        if (detailList.get(count).getSettingId() == VsmServiceInterfaceConstants
                                .Kind.ACTIVE_PARK_PROX_CHIME) {
                            if (propertyValue == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                detailList.get(count).setIsEnable(false);
                            } else {
                                detailList.get(count).setIsEnable(true);
                            }
                        }

                        if (detailList.get(count).getSettingId() == VsmServiceInterfaceConstants.Kind
                                .ACTIVE_PARK_MODE) {
                            detailList.get(count).setSettingValue(propertyValue);
                        }


                    }
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Invalid property name");
            }
            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
            mChangedSettingsId.setData(propertyName);
        }
    }

    /**
     * @param propertyName : Setting Id
     * @return boolean : third level setting status
     * @brief Method to check if the setting detail is showing in third level
     */
    private boolean isThirdLevelSettingDetail(int propertyName) {
        TraceLog.entryLog();
        boolean result;
        switch (propertyName) {
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:
                if (mSettingsId.getData() == propertyName) {
                    result = true;
                } else {
                    result = false;
                }
                break;
            default:
                result = false;
                break;
        }
        TraceLog.exitLog();
        return result;
    }


    public boolean isLanguageSetOne() {
        return mLanguageSetOne;
    }

    /**
     * @param propertyName : setting Id.
     * @brief Method to handle Day Night Status.
     */
    private void handleDayNightStatus(int propertyName) {
        int activeSettingDetailId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();
        if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.DISPLAY
                || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.MY_PROFILE) {
            ArrayList<SettingsListItem> detailList = mVehicleSettingsPropertyPool
                    .getVehicleSettingDetailList();
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getSettingId() == VsmServiceInterfaceConstants.Kind
                        .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF) {
                    if (VehicleHmiConstants.FIRST_INDEX == getStatus(
                            VsmServiceInterfaceConstants.Kind.DISPLAY_MODE)) {
                        // Display mode Manual option selected.
                        if (SysInterfaceConstant.DayNightModeStatus.NIGHT == getStatus(
                                SysInterfaceConstant.Kind.DAY_NIGHT_STATUS)) {
                            detailList.get(i).setRestrictionStatus(VsmServiceInterfaceConstants
                                    .JudgmentState.RESTRICTED);
                        } else {
                            // night mode not active
                            detailList.get(i).setRestrictionStatus(VsmServiceInterfaceConstants
                                    .JudgmentState.NOT_RESTRICTED);
                        }
                    } else {
                        detailList.get(i).setRestrictionStatus(VsmServiceInterfaceConstants
                                .JudgmentState.RESTRICTED);
                    }
                } else if (detailList.get(i).getSettingId() == VsmServiceInterfaceConstants.Kind
                        .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON) {
                    if (VehicleHmiConstants.FIRST_INDEX == getStatus(
                            VsmServiceInterfaceConstants.Kind.DISPLAY_MODE)) {
                        // Display mode Manual option selected.
                        if (SysInterfaceConstant.DayNightModeStatus.NIGHT == getStatus(
                                SysInterfaceConstant.Kind.DAY_NIGHT_STATUS)) {
                            detailList.get(i).setRestrictionStatus(VsmServiceInterfaceConstants
                                    .JudgmentState.NOT_RESTRICTED);
                        } else {
                            // night mode not active
                            detailList.get(i).setRestrictionStatus(VsmServiceInterfaceConstants
                                    .JudgmentState.RESTRICTED);
                        }
                    } else {
                        detailList.get(i).setRestrictionStatus(VsmServiceInterfaceConstants
                                .JudgmentState.RESTRICTED);
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "handleDayNightStatus: Unknown Headlights Brightness STate");
                }
            }
            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
            mChangedSettingsId.setData(propertyName);
        }
    }

    /**
     * @brief Method to Clear Vehicle Main Activity instance.
     */
    public void clearMainActivityInstance() {
        if (mVehicleMainActivityRef != null) {
            mVehicleMainActivityRef = null;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "mVehicleMainActivityRef is Null");
        }
    }
    /**
     * @param judgmentType  : Judgment Type.
     * @param judgmentState : Judgment State.
     * @brief Method to handle changes in driver distraction
     */

    public void handleDriverDistraction(int judgmentType, int judgmentState) {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> settingList = new ArrayList<>();
        settingList.addAll(mVehicleSettingsPropertyPool
                .getVehicleSettingDetailList());
        final ArrayList<SettingsListItem> settingsDetailListItems = settingList;
        int activeSettingDetailId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SYS_JUDGEMENT_TYPE, judgmentType);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SYS_JUDGEMENT_STATE, judgmentState);

        if (settingsDetailListItems != null) {

            for (int listIdx = 0; listIdx < settingsDetailListItems.size(); listIdx++) {

                int settingId = settingsDetailListItems.get(listIdx).getSettingId();
                if (VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3
                        == judgmentType
                        && (settingId == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME
                        || settingId == VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE
                        || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE
                        || settingId == VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI
                        || activeSettingDetailId == VsmServiceInterfaceConstants.Kind
                        .DISPLAY_SET_THEME)) {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_DD_SETTING_ID_SETTING_DETAIL_ID,
                            new Integer[]{ settingId, activeSettingDetailId});
                    if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES) {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "inside safety and driving assistance");
                        if (settingId == VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI) {
                            if (getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO)
                                    > VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
                                settingsDetailListItems.get(listIdx).setIsEnable(false);
                            } else {
                                settingsDetailListItems.get(listIdx).setIsEnable(true);
                            }
                        }
                    } else if (settingId == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME
                        || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME) {
                        if (getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO)
                                > VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
                            settingsDetailListItems.get(listIdx).setIsEnable(false);
                        } else {
                            settingsDetailListItems.get(listIdx).setIsEnable(true);
                        }
                    }
                    settingsDetailListItems.get(listIdx).setRestrictionStatus(judgmentState);
                    mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
                    mChangedSettingsId.setData(judgmentType);
                } else if (VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                        == judgmentType && (settingId == VsmServiceInterfaceConstants.Kind
                        .RESET_RESTORE_APPS_USER_ACTION)) {
                    settingsDetailListItems.get(listIdx).setRestrictionStatus(judgmentState);
                    settingsDetailListItems.get(listIdx).setIsEnable(false);
                } else if (VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1
                        == judgmentType && settingId == VsmServiceInterfaceConstants.Kind
                        .RESET_RESTORE_APPS_USER_ACTION) {
                    settingsDetailListItems.get(listIdx).setRestrictionStatus(judgmentState);
                } else if (VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                        == judgmentType && settingId == VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE) {
                    settingsDetailListItems.get(listIdx).setRestrictionStatus(judgmentState);
                    settingsDetailListItems.get(listIdx).setIsEnable(false);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "handleDriverDistraction: Unknown Judgement Type");
                }

            }

            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
            mChangedSettingsId.setData(judgmentType);
            if (judgmentState == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
                mData.setDriverDistraction(true);
            } else {
                mData.setDriverDistraction(false);
            }

        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "settingsDetailListItems is null");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SYS_DETAIL_LIST_ITEM_NULL);
        }

        TraceLog.exitLog();

    }

    /**
     * @param propertyName   : Setting Id.
     * @param propertyValue  : Setting Value.
     * @param possibleValues : Array of possible values
     * @brief Method to Check and Update the values to HMI.
     */
    public int checkAndUpdateValue(int propertyName, int propertyValue, int[] possibleValues) {

        int value = propertyValue;
        switch (propertyName) {

            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:

                if (value == VehicleHmiConstants.ToggleSelection.CHECKED) {
                    value = VehicleHmiConstants.ToggleSelection.NOT_CHECKED;
                } else {
                    value = VehicleHmiConstants.ToggleSelection.CHECKED;
                }

                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:

                if (value == VsmServiceInterfaceConstants.ExternalLightSensorLevel
                        .LEVEL_0) {
                    value = VehicleHmiConstants.HeadLightSensitivityLevel.LEVEL_0;
                } else if (value == VsmServiceInterfaceConstants
                        .ExternalLightSensorLevel.LEVEL_1) {
                    value = VehicleHmiConstants.HeadLightSensitivityLevel.LEVEL_1;
                } else if (value == VsmServiceInterfaceConstants
                        .ExternalLightSensorLevel.LEVEL_2) {
                    value = VehicleHmiConstants.HeadLightSensitivityLevel.LEVEL_2;
                } else if (value == VsmServiceInterfaceConstants
                        .ExternalLightSensorLevel.LEVEL_3) {
                    value = VehicleHmiConstants.HeadLightSensitivityLevel.LEVEL_3;
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_HEADLIGHT_SENSITIVITY);
                }

                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:
                if (possibleValues == null) {
                    if (value == VehicleHmiConstants.ToggleSelection.CHECKED) {
                        value = VehicleHmiConstants.ToggleSelection.NOT_CHECKED;
                    } else {
                        value = VehicleHmiConstants.ToggleSelection.CHECKED;
                    }
                }
                break;
            default:
                break;
        }
        return value;
    }

    /**
     * @return String : date format.
     * @brief Method to Check system date format.
     */
    public String getSystemDatePattern() {
        Format dateFormat = android.text.format.DateFormat.getDateFormat(mContext);
        String pattern = ((SimpleDateFormat) dateFormat).toLocalizedPattern();
        String[] data = pattern.split("/");
        String systemDatePattern = "";
        for (int index = 0; index < data.length; index++) {
            String temp = data[index].toLowerCase(Locale.ENGLISH);
            boolean isFound = false;
            if (temp.contains("d")) {
                systemDatePattern += VehicleHmiConstants.DD_CONSTANT;
                isFound = true;
            } else if (temp.contains("m")) {
                systemDatePattern += VehicleHmiConstants.MM_CONSTANT;
                isFound = true;
            } else if (temp.contains("y")) {
                systemDatePattern += VehicleHmiConstants.YY_CONSTANT;
                isFound = true;
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "getSystemDatePattern: Unknown Pattern");
            }

            if (index < VehicleHmiConstants.DATE_FORMAT_INDEX && isFound) {
                systemDatePattern = String.format("%s/", systemDatePattern);
            }
        }
        return systemDatePattern;
    }

    /**
     * @return int : current System Date-Year
     * @brief Method to get the System Current Date Year.
     */
    public int getYear() {
        return Calendar.getInstance().get(Calendar.YEAR);
    }

    /**
     * @return int : System Current Date-Month
     * @brief Method to get the System Current Date Month.
     */
    public int getMonth() {
        int calendarMonth = Calendar.getInstance().get(Calendar.MONTH);
        return ++calendarMonth;
    }

    /**
     * @return int : System Current Day Of Month
     * @brief Method to get the System Current Date Day Of Month.
     */
    public int getDay() {
        return Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
    }

    /**
     * Method to unbind with vehicle service.
     *
     * @param context : Context type.
     */
    public void unbindService(Context context) {
        if (mContext != null && mSssServiceBindStatus) {
            try {
                mSssServiceBindStatus = false;
                mSystemSettingServiceInterface = null;
                mContext.unbindService(this);
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SS_SRV_UNBIND);
            } catch (IllegalArgumentException e) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SSIM_ILLEGAL_ARGUMENT_EXCEPTION, e.getMessage());
                TraceLog.exceptionLog(VehicleHmiConstants.TAG, e);
            } catch (RuntimeException e) {
                TraceLog.exceptionLog(VehicleHmiConstants.TAG, e);
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SSIM_RUN_TIME_EXCEPTION, e.getMessage());
            }
        }
        stopPackageThread();
    }

    /**
     * @return ArrayList : list of mRadioSetupList.
     * @brief Method to get the Radio Setup response list.
     */
    public ArrayList<Integer> radioSetupResponseConstant() {
        entryLog();
        ArrayList<Integer> mRadioSetupList = new ArrayList<>();
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES);
        exitLog();
        return mRadioSetupList;
    }

    /**
     * @param localDetailList : setting list.
     * @param kind            : response kind.
     * @param value           : response value
     * @param radioSetupId    : radio request id.
     * @brief Method to check and update radio setup value based on response.
     */
    private void handleRadioSetupResponseUpdateList(ArrayList<SettingsListItem> localDetailList,
                                                    int kind, int value, int radioSetupId) {
        for (int propertyId = 0; propertyId < localDetailList.size(); propertyId++) {
            if (localDetailList.get(propertyId).getSettingId() == radioSetupId) {
                int[] possibleValues = localDetailList.get(propertyId).getSettingPossibleValues();
                localDetailList.get(propertyId).setSettingValue(checkAndUpdateValue(kind, value,
                        possibleValues));
                if (localDetailList.get(propertyId).getSettingId() == SysInterfaceConstant.Kind
                        .RADIO_DAB_ANNOUNCEMENT_REQ) {
                    int categoryPosition = Util.getPositionOfItemFromList(Kind
                            .RADIO_DAB_ANNOUNCEMENT_CATEGORIES, localDetailList);
                    if (value == VsmServiceInterfaceConstants.INITIAL_VALUE
                            && categoryPosition >= VehicleHmiConstants.DEFAULT_INT_VALUE) {
                        localDetailList.get(categoryPosition).setRestrictionStatus(
                                VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                    } else if (categoryPosition >= VehicleHmiConstants.DEFAULT_INT_VALUE) {
                        localDetailList.get(categoryPosition).setRestrictionStatus(
                                VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
                    } else {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SETTING_NA_IN_LIST);
                    }
                    break;
                }
                break;
            }
        }
    }

    /**
     * @return ArrayList : list of radioSetupSettingsMap.
     * @brief Method to get the Radio Setup constant map.
     */
    public HashMap<Integer, Integer> radioSetupConstantMap() {
        entryLog();
        HashMap<Integer, Integer> radioSetupSettingsMap = new HashMap<>();
        radioSetupSettingsMap.put(Kind.RADIO_DAB_ALARM_RES, Kind.RADIO_DAB_ALARM_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_EMERGENCY_ALARM_REQ, Kind.RADIO_EMERGENCY_ALARM_RES);
        radioSetupSettingsMap.put(Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES, Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_ANNOUNCEMENT_RES, Kind.RADIO_DAB_ANNOUNCEMENT_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_ALTERNATIVE_FREQUENCY_RES, Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_REGIONAL_RES, Kind.RADIO_REGIONAL_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES, Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_FINANCIAL_REPORT_RES, Kind.RADIO_DAB_FINANCIAL_REPORT_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_NEWS_FLASH_RES, Kind.RADIO_DAB_NEWS_FLASH_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_PROGRAM_INFORMATION_RES, Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_SPECIAL_EVENT_RES, Kind.RADIO_DAB_SPECIAL_EVENT_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_SPORT_REPORT_RES, Kind.RADIO_DAB_SPORT_REPORT_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_TRANSPORT_FLASH_RES, Kind.RADIO_DAB_TRANSPORT_FLASH_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES, Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_WEATHER_FLASH_RES, Kind.RADIO_DAB_WEATHER_FLASH_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_SELECT_ALL_RES, Kind.RADIO_DAB_SELECT_ALL_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES, Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ);
        radioSetupSettingsMap.put(Kind.RADIO_DAB_SLIDESHOW_RES, Kind.RADIO_DAB_SLIDESHOW_REQ);
        exitLog();
        return radioSetupSettingsMap;
    }

    /**
     * @param propertyName : Setting kind
     * @brief Method to dynamically update set date options
     */
    private void changeDateSettings(int propertyName) {
        TraceLog.entryLog();
        try {
            if (propertyName == VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH
                    || propertyName == VsmServiceInterfaceConstants.Kind.SET_DATE_YEAR) {
                if (getStatus(VsmServiceInterfaceConstants.Kind.SET_DATE_DAY) == Calendar.getInstance()
                        .getActualMaximum(Calendar.DAY_OF_MONTH)) {
                    mSystemSettingServiceInterface.setStatus(VsmServiceInterfaceConstants.Kind.SET_DATE_DAY,
                            Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH));
                }
                ArrayList detailList = (ArrayList<SettingsListItem>) mSystemSettingServiceInterface
                        .getAvailableSettings(VsmServiceInterfaceConstants.Kind.SET_DATE);
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
                mChangedSettingsId.setData(propertyName);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(VehicleHmiConstants.TAG, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check fca app availability
     */
    private void checkFcaApplication() {
        TraceLog.entryLog();
        if (mPackageHandlerThread == null) {
            mPackageHandlerThread = new HandlerThread("package_thread");
            mPackageHandlerThread.start();
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Creating Thread!");
        } else if (mPackageHandlerThread.getState() == Thread.State.NEW) {
            mPackageHandlerThread.start();
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Thread State = NEW");
        } else if (mPackageHandlerThread.getState() == Thread.State.WAITING) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Thread State = WAITING");
        } else if (mPackageHandlerThread.getState() == Thread.State.TERMINATED) {
            mPackageHandlerThread = null;
            mPackageHandlerThread = new HandlerThread("package_thread");
            mPackageHandlerThread.start();
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Thread State = TERMINATED");
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Invalid Thread State");
        }

        mPackageHandler = new Handler(mPackageHandlerThread.getLooper());
        mPackageHandler.post(() -> {
            int facTabSize =  mVehicleMainModel.get().fcaAppAvailability().size();
            int totalTab = mVehicleMainModel.get().getTabNo();
            if (totalTab <= ((totalTab - facTabSize) + VehicleHmiConstants.DEFAULT_INT_VALUE_THREE)
                    && facTabSize > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mTabTimer.stop();
                mTabTimer.start();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel the thread
     */
    private void stopPackageThread() {
        TraceLog.entryLog();
        if (mPackageHandler != null) {
            mPackageHandler.removeCallbacks(null);
            mPackageHandler = null;
        }
        if (mPackageHandlerThread != null) {
            mPackageHandlerThread.quit();
            mPackageHandlerThread.interrupt();
            mPackageHandlerThread = null;
        }
        TraceLog.exitLog();
    }
}
