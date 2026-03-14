/**
 * @file VsmServiceInterfaceManager.java
 * @brief VsmServiceInterfaceManager This class creates a connection with vehicle service
 * class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH_DT25;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.ControlShortCutProvider;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.SystemPropertyKindType;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Timer;
import com.mitsubishielectric.ahu.app.vehicle.common.components.UserProfileKindType;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleTrailerLengthKeyPadFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.keysense.KeySenseKeyPadFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * @brief VsmServiceInterfaceManager class creates a connection with vehicle service class.
 */
public final class VsmServiceInterfaceManager extends IVsmServiceListener.Stub implements
        ServiceConnection {

    /**
     * Instance variable for VsmServiceInterfaceManager.
     */
    private static VsmServiceInterfaceManager sInstance;

    /**
     * Instance of VehicleSettingsProperty denoting Settings View.
     */
    private int mWorkingStatus = VsmServiceInterfaceConstants.INVALID_VALUE;


    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleSettingsProperty denoting Settings ID.
     */
    private VehicleSettingsProperty mSettingsId;

    /**
     * Instance of IVehicleServiceInterface.
     */
    private IVsmServiceInterface mVsmServiceInterface = null;

    /**
     * Instance of VehicleSettingsPropertyPool.
     */
    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool;

    /**
     * Instance of VehicleSettingsProperty.
     */
    private VehicleSettingsProperty mChangedSettingsId;

    /**
     * Instance of AddioSettingProperty.
     */
    private VehicleSettingsProperty mAudioSettingsId;

    /**
     * Instance of AddioSettingProperty.
     */
    private VehicleSettingsProperty mTirePressureSettingsId;

    /**
     * Instance of current trailer property.
     */
    private VehicleSettingsProperty mCurrentTrailerSettingsId;

    /**
     * Instance of keysenseProperty.
     */
    private VehicleSettingsProperty mKeysenseSettingsId;

    /**
     * Instance of VehicleSettingsProperty.
     */
    private VehicleSettingsProperty mKeysenseKeyPadSettingsId;

    /**
     * Instance of SystemPropertyKindType.
     */
    private SystemPropertyKindType mSystemPropertyKindType = new SystemPropertyKindType();

    /**
     * Instance of UserProfileKindType.
     */
    private UserProfileKindType mUserProfileKindType = new UserProfileKindType();

    /**
     * Instance of VehicleMainModel.
     */
    private WeakReference<VehicleMainModel> mVehicleMainModel = null;

    /**
     * Instance of VehicleSettingsProperty denoting Setting Screen Display status.
     */
    private VehicleSettingsProperty mSettingScreen;

    /**
     * Instance of VehicleSettingsProperty denoting Settings View.
     */
    private VehicleSettingsProperty mSettingsView;

    /**
     * Instance of Data class
     */
    private Data mData = Data.getInstance();

    /**
     * variable to hold current selected property name.
     */
    private int mCurrentSelectedPropertyName = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * variable to hold current selected property value.
     */
    private int mCurrentSelectedPropertyValue = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store service bind reference counter.
     */
    private boolean mVsmServiceBindStatus = false;

    /**
     * Variable to store vehicle Line.
     */
    private int mVehicleLineConfigValue;

    /**
     * Variable to store timer instance.
     */
    private Timer mVsmBindTimer = new Timer(VehicleHmiConstants.ONE_SEC) {
        @Override
        public void onTimerStopped() {
            mVsmBindTimer.stop();
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "Vsm binding mVsmServiceBindStatus: " + mVsmServiceBindStatus);
            if (!mVsmServiceBindStatus) {
                bindService(mContext);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "Vsm binding success, timer stopped");
            }
        }
    };

    /**
     * Member variable to hold the instance of timer
     */
    private Timer mSettingTimer = new Timer(VehicleHmiConstants.ONE_SEC) {
        @Override
        public void onTimerStopped() {
            mSettingTimer.stop();
            int vehicleModel = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);
            if (vehicleModel == VehicleHmiConstants.VALUE_INVALID) {
                mSettingTimer.start();
            } else {
                mVehicleLineConfigValue = vehicleModel;
                VehicleMainModel vehicleMainModel = mVehicleMainModel.get();
                if (vehicleMainModel != null) {
                    vehicleMainModel.loadControlTab();
                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_MAIN_MODEL_IS_NULL);
                }
            }
        }
    };

    /**
     * @brief Constructor of VsmServiceInterfaceManager class.
     */
    private VsmServiceInterfaceManager() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleSettingsPropertyPool = VehicleSettingsPropertyPool.getInstance();
        //Get all observable properties for Vehicle front
        if (mVehicleSettingsPropertyPool != null) {
            mChangedSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_CHANGED_SETTINGS_ID);
            mSettingScreen = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTING_DISPLAY);
            mAudioSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.AUDIO_SETTINGS);
            mTirePressureSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.AUDIO_SETTINGS);
            mKeysenseKeyPadSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_VIEW);
            mSettingsView = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_VIEW);
            mSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_ID);
            mKeysenseSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.AUDIO_SETTINGS);
            mCurrentTrailerSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.AUDIO_SETTINGS);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SETTING_PROPERTYPOOL_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @return Instance of VsmServiceInterfaceManager.
     * @brief To get the Instance of VsmServiceInterfaceManager.
     */
    public static VsmServiceInterfaceManager getInstance() {
        if (sInstance == null) {
            sInstance = new VsmServiceInterfaceManager();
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
     * Method to Bind with vehicle service through intent.
     *
     * @param context : Context type.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "bindService");
        if (mVsmServiceInterface == null) {
            Log.d(VehicleHmiConstants.TAG, "VSM biindService 1");
            Intent vehicleServiceIntent = new Intent();
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "context not null bindService");
            mContext = context.getApplicationContext();
            vehicleServiceIntent.setClassName(VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME,
                    VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME
                            + VsmServiceInterfaceConstants.VSM_SERVICE_CLASS_NAME);
            log("class name", VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME
                    + VsmServiceInterfaceConstants.VSM_SERVICE_CLASS_NAME);

            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSM_PACKAGE_NAME,
                    VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME
                            + VsmServiceInterfaceConstants.VSM_SERVICE_CLASS_NAME);

            vehicleServiceIntent.putExtra(VehicleHmiConstants.BINDER_TYPE,
                    VehicleHmiConstants.DEFAULT_INT_VALUE);
            if (context.bindService(vehicleServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_BIND_SUCCESS);
                mVsmServiceBindStatus = true;
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_BIND_FAILED);
                // Start timer to retry binding
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "Vsm binding success, timer started");
                mVsmBindTimer.start();
            }
        } else {
            Log.d(VehicleHmiConstants.TAG, "VSM biindService 2");
            VehicleMainModel vehicleMainModel = mVehicleMainModel.get();
            if (vehicleMainModel != null) {
                vehicleMainModel.onVsmServiceConnected();
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_MAIN_MODEL_IS_NULL);
            }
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
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SETSTATUS_PROPERTY_DETAIL,
                new Integer[]{propertyName, propertyValue});

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "list item propertyName  : "
                + propertyName + "settingValue : " + propertyValue);
        if (mVsmServiceInterface != null) {
            if (propertyName >= 0) {

                if (mUserProfileKindType.showSettingSavedVsmKind(propertyName)) {
                    mCurrentSelectedPropertyName = propertyName;
                    mCurrentSelectedPropertyValue = propertyValue;
                }

                try {
                    if (propertyValue >= 0) {
                        if (propertyName == VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS
                                || propertyName == VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS
                                || propertyName == VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY
                                || propertyName == VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START
                                || propertyName == VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE) {
                            mVsmServiceInterface.setStatus(propertyName, propertyValue
                                    == VehicleHmiConstants.ToggleSelection.CHECKED
                                    ? VehicleHmiConstants.ToggleSelection.NOT_CHECKED :
                                    VehicleHmiConstants.ToggleSelection.CHECKED);
                        } else if (propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETUP_BLOCKED) {
                            mVsmServiceInterface.setStatus(propertyName, propertyValue);
                        } else if (propertyName == VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS) {
                            if (getPossibleValues(propertyName) == null) {
                                propertyValue = propertyValue
                                        == VehicleHmiConstants.ToggleSelection.CHECKED
                                        ? VehicleHmiConstants.ToggleSelection.NOT_CHECKED :
                                        VehicleHmiConstants.ToggleSelection.CHECKED;
                            }
                            mVsmServiceInterface.setStatus(propertyName, propertyValue);
                        } else if (propertyName == VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING) {
                            int value = propertyValue;
                            if (value == VehicleHmiConstants.LSW_LOW_LEVEL_THREE_INDEX) {
                                int laneSenseWarningValue = getStatus(
                                        VsmServiceInterfaceConstants.Kind.PROXI_HALF_TORQUE_SENSIBILITY);
                                if (laneSenseWarningValue == VsmServiceInterfaceConstants
                                        .HalfTorqueSensibility.LEVEL_THREE) {
                                    value = VehicleHmiConstants.LSW_LOW_INDEX;
                                }
                            }
                            mVsmServiceInterface.setStatus(propertyName, value);
                        } else if (propertyName == VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH) {
                            int value = propertyValue;
                            if (value == VehicleHmiConstants.LSS_HIGH_LEVEL_THREE_INDEX) {
                                int laneSenseStrengthValue = getStatus(
                                        VsmServiceInterfaceConstants.Kind.PROXI_HALF_HMI_SETTING);
                                if (laneSenseStrengthValue == VsmServiceInterfaceConstants
                                        .HalfHmiSensibility.LEVEL_THREE) {
                                    value = VehicleHmiConstants.LSS_HIGH_INDEX;
                                }
                            }
                            mVsmServiceInterface.setStatus(propertyName, value);
                        } else if (propertyName == VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING) {
                            int value = propertyValue;
                            value = value - VehicleHmiConstants.DECREMENT_VALUE;
                            mVsmServiceInterface.setStatus(propertyName, value);
                        } else if (propertyName == VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING) {
                            int vehicleModel = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
                            if ((vehicleModel == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.D_UV)
                                    && propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                handlePebStatus(propertyValue);
                            }
                            mVsmServiceInterface.setStatus(propertyName, propertyValue);
                        } else {
                            mVsmServiceInterface.setStatus(propertyName, propertyValue);
                        }

                    } else {
                        if (propertyName == VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS
                                || propertyName == VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE
                                || propertyName == VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE
                                || propertyName == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE
                                || propertyName == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE
                                || propertyName == VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET
                                || propertyName == VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT
                                || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER) {
                            mVsmServiceInterface.setStatus(propertyName, propertyValue);
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSM_MNGR_INVALID_PROPERTYNAME);
                        }
                    }

                } catch (RemoteException exception) {
                    TraceLog.exceptionLog("VSM setStatus RemoteException : ", exception);
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSM_MNGR_SETSTATUS_EXCEPTION,
                            exception.getMessage());
                } catch (NullPointerException exception) {
                    TraceLog.exceptionLog("VSM setStatus NullPointerException : ", exception);
                    mLoggerInstance.warn(VehicleHmiLogId
                            .VEHICLE_HMI_SYS_SETTING_LIST_NULL_EXCEPTION, exception.getMessage());
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId
                        .VEHICLE_HMI_VSM_MNGR_SETSTATUS_INVALID_PROPERTY_NAME);
            }
        }

        TraceLog.exitLog();
    }

    private void handlePebStatus(int propertyValue) {
        ArrayList<SettingsListItem> settingList = new ArrayList<>();
        settingList.addAll(mVehicleSettingsPropertyPool
                .getVehicleSettingDetailList());
        ArrayList<SettingsListItem> detailList = settingList;
        for (int count = VehicleHmiConstants.DEFAULT_INT_VALUE; count < detailList.size();
             count++) {
            if (detailList.get(count).getSettingId() == VsmServiceInterfaceConstants
                    .Kind.PED_EM_BREAK_WARN_ACT) {
                if (propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    detailList.get(count).setIsEnable(false);
                } else {
                    detailList.get(count).setIsEnable(true);
                }
            }
        }
        mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
        mChangedSettingsId.setData(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT);
    }

    /**
     * @param propertyName : int - setting id.
     * @return array of possible values corresponding to property.
     * @brief Method to return the possible values
     */
    private int[] getPossibleValues(int propertyName) {
        int[] possibleValues = null;
        ArrayList<SettingsListItem> detailList = mVehicleSettingsPropertyPool
                .getVehicleSettingDetailList();
        for (SettingsListItem settingsListItem : detailList) {
            if (settingsListItem.getSettingId() == propertyName) {
                possibleValues = settingsListItem.getSettingPossibleValues();
                break;
            }
        }
        return possibleValues;
    }

    /**
     * @param propertyName : int - setting id.
     * @return array of possible values corresponding to property.
     * @brief Method to return the possible values
     */
    private void handleSettingsValueForAuxSwitches(int propertyName, int propertyValue) {
        ArrayList<SettingsListItem> settingsDetailList = mVehicleSettingsPropertyPool
                .getVehicleSettingDetailList();
        switch (propertyName) {
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE:
                for (int listIdx = 0; listIdx < settingsDetailList.size(); listIdx++) {
                    int settingId = settingsDetailList.get(listIdx).getSettingId();
                    if (settingId == VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE) {
                        if (getStatus(VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE)
                                == VehicleHmiConstants.AuxSwitchesType.LATCHING
                                && getStatus(VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE)
                                        == VehicleHmiConstants.AuxSwitchesPowerSource.IGNITION) {
                            settingsDetailList.get(listIdx).setIsEnable(true);
                        } else {
                            settingsDetailList.get(listIdx).setIsEnable(false);
                        }
                    }
                }
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailList);
                mChangedSettingsId.setData(VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE);
                handleSettingsValue(propertyName, propertyValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE:
                for (int listIdx = 0; listIdx < settingsDetailList.size(); listIdx++) {
                    int settingId = settingsDetailList.get(listIdx).getSettingId();
                    if (settingId == VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE) {
                        if (getStatus(VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE)
                                == VehicleHmiConstants.AuxSwitchesType.LATCHING
                                && getStatus(VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE)
                                        == VehicleHmiConstants.AuxSwitchesPowerSource.IGNITION) {
                            settingsDetailList.get(listIdx).setIsEnable(true);
                        } else {
                            settingsDetailList.get(listIdx).setIsEnable(false);
                        }
                    }
                }
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailList);
                mChangedSettingsId.setData(VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE);
                handleSettingsValue(propertyName, propertyValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE:
                for (int listIdx = 0; listIdx < settingsDetailList.size(); listIdx++) {
                    int settingId = settingsDetailList.get(listIdx).getSettingId();
                    if (settingId == VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE) {
                        if (getStatus(VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE)
                                == VehicleHmiConstants.AuxSwitchesType.LATCHING
                                && getStatus(VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE)
                                        == VehicleHmiConstants.AuxSwitchesPowerSource.IGNITION) {
                            settingsDetailList.get(listIdx).setIsEnable(true);
                        } else {
                            settingsDetailList.get(listIdx).setIsEnable(false);
                        }
                    }
                }
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailList);
                mChangedSettingsId.setData(VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE);
                handleSettingsValue(propertyName, propertyValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE:
                for (int listIdx = 0; listIdx < settingsDetailList.size(); listIdx++) {
                    int settingId = settingsDetailList.get(listIdx).getSettingId();
                    if (settingId == VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE) {
                        if (getStatus(VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE)
                                == VehicleHmiConstants.AuxSwitchesType.LATCHING
                                && getStatus(VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE)
                                        == VehicleHmiConstants.AuxSwitchesPowerSource.IGNITION) {
                            settingsDetailList.get(listIdx).setIsEnable(true);
                        } else {
                            settingsDetailList.get(listIdx).setIsEnable(false);
                        }
                    }
                }
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailList);
                mChangedSettingsId.setData(VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE);
                handleSettingsValue(propertyName, propertyValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE:
                for (int listIdx = 0; listIdx < settingsDetailList.size(); listIdx++) {
                    int settingId = settingsDetailList.get(listIdx).getSettingId();
                    if (settingId == VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE) {
                        if (getStatus(VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE)
                                == VehicleHmiConstants.AuxSwitchesType.LATCHING
                                && getStatus(VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE)
                                        == VehicleHmiConstants.AuxSwitchesPowerSource.IGNITION) {
                            settingsDetailList.get(listIdx).setIsEnable(true);
                        } else {
                            settingsDetailList.get(listIdx).setIsEnable(false);
                        }
                    }
                }
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailList);
                mChangedSettingsId.setData(VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE);
                handleSettingsValue(propertyName, propertyValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE:
                for (int listIdx = 0; listIdx < settingsDetailList.size(); listIdx++) {
                    int settingId = settingsDetailList.get(listIdx).getSettingId();
                    if (settingId == VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE) {
                        if (getStatus(VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE)
                                == VehicleHmiConstants.AuxSwitchesType.LATCHING
                                && getStatus(VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE)
                                        == VehicleHmiConstants.AuxSwitchesPowerSource.IGNITION) {
                            settingsDetailList.get(listIdx).setIsEnable(true);
                        } else {
                            settingsDetailList.get(listIdx).setIsEnable(false);
                        }
                    }
                }
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailList);
                mChangedSettingsId.setData(VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE);
                handleSettingsValue(propertyName, propertyValue);
                break;
            default:
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "handleSettingsValueForAuxSwitches invalid propertyName:" + propertyName);
                break;
        }
    }

    /**
     * @brief: This method is used to get camera tab availability status.
     * @return boolean: Returns Camera Tab Availability Status.
     */
    public boolean getCameraTabAvailabilityStatus() {
        boolean cameraAvialabilityStatus = true;
        try {
            if (mVsmServiceInterface != null) {
                cameraAvialabilityStatus = mVsmServiceInterface.getCameraTabAvailability();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.TAG, e);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, e.getMessage());
        }
        return cameraAvialabilityStatus;
    }

    /**
     * @brief: This method is used to get camera tab availability status.
     * @return boolean: Returns Control Tab Availability Status.
     */
    public boolean getControlTabAvailabilityStatus() {
        boolean controlTabAvailability = true;
        try {
            if (mVsmServiceInterface != null) {
                controlTabAvailability = (mVsmServiceInterface.getStatus(VsmServiceInterfaceConstants
                        .Kind.CONTROL_TAB_AVAILABILITY) == 1 ? true : false);
            } else {
                TraceLog.log(Log.WARN, "Control tab", "vsm Service is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.TAG, e);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, e.getMessage());
        }
        return controlTabAvailability;
    }


    /**
     * @param propertyName : int - setting id.
     * @return value corresponding to requested property..
     * @brief Method to set the setting list.
     */
    public int getStatus(int propertyName) {
        int propertyValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        try {
            if (mVsmServiceInterface != null) {
                propertyValue = mVsmServiceInterface.getStatus(propertyName);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.TAG, e);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, e.getMessage());
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSM_SRV_INTERFACE_MANAGER_GET_STATUS,
                new Integer[]{propertyValue, propertyName});
        return propertyValue;
    }

    /**
     * @param settingsId : int setting id.
     * @return ArrayList<SettingsListItem> : arraylist of setting Items </SettingsListItem>
     * @brief Method to get the available setting details.
     */
    public ArrayList<SettingsListItem> getSettingList(int settingsId) {

        ArrayList<SettingsListItem> settingsListItems = new ArrayList<>();
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_GET_SETTING_LIST, "VSM getSettingLst : " + settingsId);
        if (mVsmServiceInterface != null) {

            try {
                settingsListItems = (ArrayList<SettingsListItem>) mVsmServiceInterface
                        .getAvailableSettings(settingsId);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("Service connection error", remoteException);
            }
        }
        if (settingsListItems == null) {
            settingsListItems = new ArrayList<>();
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
        Log.d(VehicleHmiConstants.TAG, "VSM onServiceconnected");
        mVsmServiceInterface = IVsmServiceInterface.Stub.asInterface(service);
        try {
            mVsmServiceInterface.subscribe(this);
            VehicleMainModel vehicleMainModel = mVehicleMainModel.get();
            if (vehicleMainModel != null) {
                vehicleMainModel.onVsmServiceConnected();
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_MAIN_MODEL_IS_NULL);
            }
            updateVehicleLineConfigValue();

        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, remoteException);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SERVICE_CONNECTED_INTERFACE_EXCEPTION,
                    remoteException.getMessage());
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
        Log.d(VehicleHmiConstants.TAG, "VSM onServiceDisconnected");
        try {
            if (mVsmServiceInterface != null) {
                mVsmServiceInterface.unsubscribe(this);
            }
            mVsmServiceInterface = null;
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, remoteException);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SERVICE_DISCONNECTED_INTERFACE_EXCEPTION,
                    remoteException.getMessage());
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when service connected to updated the vehicle line value.
     */
    public void updateVehicleLineConfigValue() {
        int vehicleModel = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NOTIFY_VEHICLE_LINE_CONFIG_VALUE, mVehicleLineConfigValue);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NOTIFY_VEHICLE_MODEL, vehicleModel);
        if (vehicleModel == VehicleHmiConstants.VALUE_INVALID) {
            mSettingTimer.start();
        } else {
            mVehicleLineConfigValue = vehicleModel;
            VehicleMainModel vehicleMainModel = mVehicleMainModel.get();
            if (vehicleMainModel != null) {
                vehicleMainModel.loadControlTab();
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_MAIN_MODEL_IS_NULL);
            }
        }
    }


    /**
     * @return name : vehicle line vlaue
     * @brief Method to return the Vehicle line config value.
     */
    public int getVehicleLineConfigValue() {
        return mVehicleLineConfigValue;
    }

    /**
     * @param propertyName  : int Name of Property
     * @param propertyValue : int value of Property
     * @throws RemoteException : Remote Connection exception
     * @brief To get notification of Setting property changes
     */
    @Override
    public void notifyStatus(int propertyName, int propertyValue)
            throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                "propertyName : " + propertyName + " propertyValue : " + propertyValue);
        VehicleMainModel vehicleMainModel = mVehicleMainModel.get();
        if (propertyName == VsmServiceInterfaceConstants.Kind.SETTING_ERR_POPUP) {
            if (vehicleMainModel != null && vehicleMainModel.isVehicleHmiOpen()) {
                setStatus(propertyName, propertyValue);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "Errorpopup_else");
            }
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.IGN_CANCELABLE_POPUP_ACTION) {
            if (vehicleMainModel != null) {
                vehicleMainModel.closeIgnitionPopup();
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "Vehicle main model is null");
            }
        } else if (VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2 == propertyName) {
            mVehicleSettingsPropertyPool.setVehicleBrandConfig(propertyValue);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.RESET_SHORTCUTS_CLEAR_PERSONAL_DATA) {
            if (mContext != null) {
                ControlShortCutProvider.getInstance().resetCustomShortcuts(mContext);
            }
        } else if (!mSystemPropertyKindType.isSystemSettingKind(propertyName)) {
            int activeSettingDetailId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();

            if (mVehicleSettingsPropertyPool.getViewChangeIdList().contains(VsmServiceInterfaceConstants
                    .Kind.MY_PROFILE)) {
                setSelectedPropertyStatus(activeSettingDetailId, propertyName, propertyValue);
            }

            if (propertyName <= VehicleHmiConstants.VSM_MAX_KIND_VALUE
                    || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_LENGTH_STATUS
                    || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING
                    || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER
                    || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME
                    || propertyName == VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS
                    || propertyName == VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_COMPLETE
                    || propertyName == VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_NOT_COMPLETE
                    || propertyName == VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM
                    || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_NOT_CONFIGURED
                    || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_YES
                    || propertyName == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES_DELETE_POPUP_YES
                    || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_NO
                    || propertyName == VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY
                    || propertyName == VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING
                    || propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETUP_YES
                    || propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETTINGS
                    || propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_CLOSE_KEYPAD
                    || propertyName == VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION
                    || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_DELETE_TIRE_POPUP
                    || propertyName == VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING
                    || propertyName == VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO
                    || propertyName == VsmServiceInterfaceConstants.Kind.UNIT_SET
                    || propertyName == VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT
                    || propertyName == VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING
                    || Util.isAuxSwitchSettingsKind(propertyName)) {

                if (propertyName == VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING) {
                    int vehicleModel = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
                    if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                            || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.D_UV) {
                        handlePebStatus(propertyValue);
                    }
                }
                if (propertyName == VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT) {
                    ArrayList<SettingsListItem> settingList = new ArrayList<>();
                    settingList.addAll(mVehicleSettingsPropertyPool
                            .getVehicleSettingDetailList());
                    ArrayList<SettingsListItem> detailList = settingList;
                    for (int count = VehicleHmiConstants.DEFAULT_INT_VALUE; count < detailList.size();
                         count++) {
                        if (detailList.get(count).getSettingId() == VsmServiceInterfaceConstants
                                .Kind.REAR_SEAT_ALERT) {
                            if (propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                detailList.get(count).setSettingValue(VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                            } else {
                                detailList.get(count).setSettingValue(VehicleHmiConstants.ToggleSelection.CHECKED);
                            }
                        }
                    }
                    mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
                    mChangedSettingsId.setData(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT);
                }

                if (Util.isAuxSwitchSettingsKind(propertyName)) {
                    handleSettingsValueForAuxSwitches(propertyName, propertyValue);
                }

                if (propertyName == VsmServiceInterfaceConstants.Kind.ANTI_THEFT_STATUS) {

                    if (propertyValue == VsmServiceInterfaceConstants.AntiTheftStatus.ON) {
                        if (vehicleMainModel != null) {
                            vehicleMainModel.tripEnableStatus(false);
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                    "Vehicle main model is null");
                        }
                    } else {
                        if (vehicleMainModel != null) {
                            vehicleMainModel.tripEnableStatus(true);
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                    "Vehicle main model is null");
                        }
                    }

                } else if (propertyName == VsmServiceInterfaceConstants.Kind.REAR_CAMERA_STATUS) {

                    if (propertyValue == VsmServiceInterfaceConstants.RearCamera.ON) {
                        if (vehicleMainModel != null) {
                            vehicleMainModel.rearCameraOpened(true);
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                    "Vehicle main model is null");
                        }
                    } else {
                        if (vehicleMainModel != null) {
                            vehicleMainModel.rearCameraOpened(false);
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                    "Vehicle main model is null");
                        }
                    }

                } else if (propertyName == VsmServiceInterfaceConstants.Kind.POWER_LEVEL) {
                    setSettingValue(propertyName, propertyValue);
                } else if (propertyName == VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION) {
                    if (mSettingsId.getData() == VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION) {
                        setSettingValue(propertyName, propertyValue);
                    } else {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "notifyStatus: before timeout when come out from third level settings");
                    }
                } else if (propertyName == VsmServiceInterfaceConstants.Kind.TRIP_AVAILABILITY) {
                    if (VehicleTripServiceInterfaceManager.getInstance().getTripAvailabity()
                            == VehicleHmiConstants.INVALID_INT_VALUE) {
                        if (vehicleMainModel != null) {
                            vehicleMainModel.loadVehicleTabs();
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                    "Vehicle main model is null");
                        }
                    }
                } else if (propertyName == VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23
                        || propertyName == VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23) {
                    if (isWL23() || isDT25()) {
                        int[] settingPossibleValues = null;
                        ArrayList<SettingsListItem> tsiList =
                                getSortedSettingsDetailList(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE);
                        if (tsiList != null) {
                            for (int i = VehicleHmiConstants.DEFAULT_INT_VALUE; i < tsiList.size(); i++) {
                                int tsiSettingId = tsiList.get(i).getSettingId();
                                if (tsiSettingId == VsmServiceInterfaceConstants
                                        .Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23
                                        || tsiSettingId == VsmServiceInterfaceConstants
                                        .Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23) {
                                    settingPossibleValues = tsiList.get(i)
                                            .getSettingPossibleValues();
                                }
                            }
                        }

                        ArrayList<SettingsListItem> settingList = new ArrayList<>();
                        settingList.addAll(mVehicleSettingsPropertyPool
                                .getVehicleSettingDetailList());
                        ArrayList<SettingsListItem> detailList2 = settingList;

                        for (int i = VehicleHmiConstants.DEFAULT_INT_VALUE; i < detailList2.size(); i++) {
                            int settingId = detailList2.get(i).getSettingId();
                            if (settingId == VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23
                                    || settingId == VsmServiceInterfaceConstants
                                    .Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23) {
                                detailList2.get(i).setSettingPossibleValues(settingPossibleValues);
                                detailList2.get(i).setSettingId(propertyName);
                                detailList2.get(i).setSettingValue(propertyValue);
                            }
                        }
                        mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList2);
                        mChangedSettingsId.setData(propertyName);
                    }
                } else {
                    handleSettingsValue(propertyName, propertyValue);
                }
            } else if (propertyName > VehicleHmiConstants.VSM_MIN_DD_KIND_VALUE && propertyName
                    <= VehicleHmiConstants.VSM_MAX_DD_KIND_VALUE) {
                handleDriverDistraction(propertyName, propertyValue);
            } else if (propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE) {
                ArrayList<SettingsListItem> settingsDetailListItems = mVehicleSettingsPropertyPool
                        .getVehicleSettingDetailList();
                int activeSettingDetailsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                        .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();

                if (activeSettingDetailsId ==  VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE) {
                    for (int listIdx = 0; listIdx < settingsDetailListItems.size(); listIdx++) {
                        int settingId = settingsDetailListItems.get(listIdx).getSettingId();
                        if (getStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            if (settingId == VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE
                                    || settingId == VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE
                                    || settingId == VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME
                                    || settingId == VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME
                                    || settingId == VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING
                                    || settingId == VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY
                                    || settingId == VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT) {
                                settingsDetailListItems.get(listIdx).setIsEnable(false);
                            } else {
                                if (mWorkingStatus == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                                    settingsDetailListItems.get(listIdx).setIsEnable(true);
                                } else {
                                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "working condition is not RUN ");
                                }
                            }
                        } else {
                            if (mWorkingStatus == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                                settingsDetailListItems.get(listIdx).setIsEnable(true);
                            } else {
                                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "teenkey zero,Not RUN ");
                            }
                        }
                    }
                }
                if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.MIRRORS) {
                    for (int listIdx = 0; listIdx < settingsDetailListItems.size(); listIdx++) {
                        int settingId = settingsDetailListItems.get(listIdx).getSettingId();
                        if (propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            if (settingId == VsmServiceInterfaceConstants
                                    .Kind.LIGHT_HEADLIGHTS_WITH_WIPERS) {
                                settingsDetailListItems.get(listIdx).setIsEnable(false);
                            } else {
                                settingsDetailListItems.get(listIdx).setIsEnable(true);
                            }
                        } else {
                            settingsDetailListItems.get(listIdx).setIsEnable(true);
                        }
                    }
                }

                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "activeSettingDetailsId: " + activeSettingDetailsId
                                + "propertyName" + propertyName + "propertyValue" + propertyValue);
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
                mChangedSettingsId.setData(propertyName);

            } else if (propertyName == VsmServiceInterfaceConstants.Kind.PRNDL_DISP) {

                ArrayList<SettingsListItem> settingsDetailList = mVehicleSettingsPropertyPool
                        .getVehicleSettingDetailList();
                int activeSettingDetailsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                        .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();
                if (activeSettingDetailsId == VsmServiceInterfaceConstants.Kind.KEY_SENSE) {

                    for (int listIdx = 0; listIdx < settingsDetailList.size(); listIdx++) {
                        int settingId = settingsDetailList.get(listIdx).getSettingId();
                        if (settingId == VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED) {
                            if (getStatus(VsmServiceInterfaceConstants.Kind.PRNDL_DISP)
                                    == VehicleHmiConstants.PRNDL_DISP_P) {
                                settingsDetailList.get(listIdx).setIsEnable(true);
                            } else {
                                settingsDetailList.get(listIdx).setIsEnable(false);
                            }
                        } else {
                            settingsDetailList.get(listIdx).setIsEnable(true);
                        }
                    }
                }
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "activeSettingDetailsIdPRNDL_DISP: " + activeSettingDetailsId
                                + "propertyName" + propertyName + "propertyValue" + propertyValue);

                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailList);
                mChangedSettingsId.setData(propertyName);

            } else if (propertyName == VsmServiceInterfaceConstants.Kind.WORKING_CONDITION) {
                if (mWorkingStatus != propertyValue) {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "notifyStatus: IGN_STATUS_CHANGE " + mWorkingStatus
                                    + " New value: " + propertyValue);
                    if (mData.getMovedOtherApps()) {
                        mData.setmIsMovedOtherApps(false);
                    } else {
                        Log.d(VehicleHmiConstants.TAG, "MovedToOtherApps is FALSE");
                    }

                    ArrayList<SettingsListItem> detailList;
                    if (mSystemPropertyKindType.isSystemMainSettingKind(activeSettingDetailId)) {
                        detailList = SystemSettingsInterfaceManager.getInstance().getSettingList(activeSettingDetailId);
                    } else if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.MY_PROFILE
                            || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE
                            || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.DISPLAY
                            || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.KEY_SENSE
                            || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS
                            || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.LIGHTS) {
                        detailList = getSortedSettingsDetailList(activeSettingDetailId);
                    } else {
                        detailList = getSettingList(activeSettingDetailId);
                    }

                    if (!isDT25()) {
                        if (activeSettingDetailId
                                == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE
                                && propertyValue != VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            mTirePressureSettingsId.setData(
                                    VsmServiceInterfaceConstants.Kind.TRAILER_POWER_MODE_CHANGE, propertyValue);
                        } else {
                            if (propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                                    || propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                mTirePressureSettingsId.setData(VsmServiceInterfaceConstants.Kind
                                        .IGN_UPDATE, propertyValue);
                            } else {
                                TraceLog.log(Log.INFO, "VsmServiceInterfaceManager", "IGN_UPDATE" + propertyValue);
                            }
                        }
                    }

                    mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
                    mChangedSettingsId.setData(propertyName);
                    if (((mSettingScreen.getData() == VehicleHmiConstants.SettingScreenDisplay.ACTIVE_SCREEN)
                            || ((!getControlTabAvailabilityStatus()) && mData.getmIsVehicleResumed()))
                            && propertyValue == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
                        if (mData != null && mData.getCurrentTopActivityName() != null
                                && mData.getCurrentTopActivityName()
                                .equals(VehicleHmiConstants.VEHICLE_PACKAGE_NAME)) {
                            setStatus(VsmServiceInterfaceConstants.Kind.SHOW_IGN_OFF_POPUP,
                                    VehicleHmiConstants.DEFAULT_INT_VALUE);
                        }
                    } else if ((propertyValue == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID)
                            && mData.getmIsVehicleResumed()) {
                        Handler handler = new Handler(Looper.getMainLooper());
                        handler.postDelayed(() -> {
                            if (((mSettingScreen.getData() == VehicleHmiConstants.SettingScreenDisplay.ACTIVE_SCREEN)
                                    || ((!getControlTabAvailabilityStatus()) && mData.getmIsVehicleResumed()))
                                    && propertyValue == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
                                if (mData != null && mData.getCurrentTopActivityName() != null
                                        && mData.getCurrentTopActivityName()
                                        .equals(VehicleHmiConstants.VEHICLE_PACKAGE_NAME)) {
                                    setStatus(VsmServiceInterfaceConstants.Kind.SHOW_IGN_OFF_POPUP,
                                            VehicleHmiConstants.DEFAULT_INT_VALUE);
                                }
                            }
                        }, VehicleHmiConstants.CONST_VALUE_FIFTY);
                    } else {
                        TraceLog.log(Log.INFO, "VsmServiceInterfaceManager", "propertyValue : " + propertyValue);
                    }
                }
                mWorkingStatus = propertyValue;
            } else if (propertyName == VsmServiceInterfaceConstants.Kind
                    .VEHICLE_TRAILER_TIRE_PRESSURE_WORKING_CONDITION) {
                if (isDT25()) {
                    if (activeSettingDetailId
                            == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                        ArrayList<SettingsListItem> detailList = getSettingList(activeSettingDetailId);
                        for (int listIdx = 0; listIdx < detailList.size(); listIdx++) {
                            int settingId = detailList.get(listIdx).getSettingId();
                            if (propertyValue != VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                detailList.get(listIdx).setIsEnable(false);
                            } else {
                                if (getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_CONFIGURED)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    if (settingId == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE
                                            || settingId == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE
                                            || settingId == VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS) {
                                        detailList.get(listIdx).setIsEnable(false);
                                    } else {
                                        detailList.get(listIdx).setIsEnable(true);
                                    }
                                } else {
                                    detailList.get(listIdx).setIsEnable(true);
                                }
                            }
                        }

                        mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
                        mChangedSettingsId.setData(propertyName);
                        if (propertyValue != VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            mTirePressureSettingsId.setData(
                                    VsmServiceInterfaceConstants.Kind.TRAILER_POWER_MODE_CHANGE, propertyValue);
                            setStatus(VsmServiceInterfaceConstants.Kind.TRAILER_POWER_MODE_CHANGE,
                                    VehicleHmiConstants.DEFAULT_INT_VALUE);
                        } else {
                            if (propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                                    || propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                mTirePressureSettingsId.setData(VsmServiceInterfaceConstants.Kind
                                        .IGN_UPDATE, propertyValue);
                            } else {
                                TraceLog.log(Log.INFO, "VsmServiceInterfaceManager", "IGN_UPDATE" + propertyValue);
                            }
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "notifyStatus: Unknown VSM Kind Value");
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "notifyStatus: Unknown Property Change");
        }

        TraceLog.exitLog();
    }

    /**
     * @param activeSettingDetailId : int active setting id
     * @param propertyName          : int Name of Property
     * @param propertyValue         : int value of Property
     * @brief To set the Setting property changes
     */
    private void setSelectedPropertyStatus(int activeSettingDetailId, int propertyName, int propertyValue) {
        if ((mSettingScreen.getData() == VehicleHmiConstants.SettingScreenDisplay.ACTIVE_SCREEN
                && activeSettingDetailId == VsmServiceInterfaceConstants.Kind.MY_PROFILE)
                || (mSettingScreen.getData() == VehicleHmiConstants.SettingScreenDisplay.ACTIVE_SCREEN
                && activeSettingDetailId == VsmServiceInterfaceConstants.Kind.UNITS)) {
            if (mUserProfileKindType.showSettingSavedVsmKind(propertyName)
                    && mCurrentSelectedPropertyName == propertyName
                    && mCurrentSelectedPropertyValue == propertyValue) {
                mCurrentSelectedPropertyName = VehicleHmiConstants.INVALID_INT_VALUE;
                mCurrentSelectedPropertyValue = VehicleHmiConstants.INVALID_INT_VALUE;
                setStatus(VsmServiceInterfaceConstants.Kind.SHOW_SETTING_SAVED_POPUP,
                        VehicleHmiConstants.DEFAULT_INT_VALUE);
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSM_SETTING_SAVED_POPUP,
                        new Integer[]{propertyName, propertyValue});
            }
        }
    }

    /**
     * @param propertyName  : int Name of Property
     * @param propertyValue : int value of Property
     * @brief To set the Setting property changes
     */
    private void setSettingValue(int propertyName, int propertyValue) {
        ArrayList<SettingsListItem> settingList = new ArrayList<>(mVehicleSettingsPropertyPool
                .getVehicleSettingDetailList());
        for (int i = 0; i < settingList.size(); i++) {
            if (settingList.get(i).getSettingId() == propertyValue) {
                settingList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.CHECKED);
            } else {
                settingList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection
                        .NOT_CHECKED);
            }
        }
        mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingList);
        mChangedSettingsId.setData(propertyName);
    }

    /**
     * @param propertyType : proper id to fetch setting list.
     * @return ArrayList : settings list.
     * @brief Method to get setting list from vsm and system setting service.
     */
    public ArrayList<SettingsListItem> getSortedSettingsDetailList(int propertyType) {
        ArrayList<SettingsListItem> settingsList = getSettingList(propertyType);
        ArrayList<SettingsListItem> systemSettingsList = SystemSettingsInterfaceManager
                .getInstance().getSettingList(propertyType);
        return Util.mergeSettingListItem(settingsList, systemSettingsList);
    }

    /**
     * @brief show Keysense Settings
     */
    public void showKeysenseSettings(int settingsId) {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SHOW_KEYSENSE_SETTINGS_VSM,
                settingsId);
        ArrayList<SettingsListItem> detailList = getSortedSettingsDetailList(settingsId);
        mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
        mKeysenseKeyPadSettingsId.setData(settingsId, 0);
    }


    /**
     * @param propertyName  : Setting Id.
     * @param propertyValue : Setting value.
     * @brief Method to handle the changes in setting value.
     */
    public void handleSettingsValue(int propertyName, int propertyValue) {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSM_SRV_HANDLE_SETTING_VALUE,
                "handleSettingsValue(): Property Name:"
                        + propertyName + "Property Value:" + propertyValue);
        ArrayList<SettingsListItem> detailList = mVehicleSettingsPropertyPool
                .getVehicleSettingDetailList();

        int activeSettingDetailId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();
        int vehicleInfoSpeed
                = getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSpeed: " + vehicleInfoSpeed);


        Boolean isUpdateNeeded = false;
        if (propertyName == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND) {

            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.SURROUND_SOUND);

        } else if (propertyName == VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME) {

            mVehicleSettingsPropertyPool.setAudioSettingsValue(propertyName, propertyValue);
            mAudioSettingsId.setData(VehicleHmiConstants.SettingsViewId.SPEED_ADJUSTED_VOLUME);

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
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_COMPLETE
                || propertyName == VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_NOT_COMPLETE
                || propertyName == VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM) {
            mTirePressureSettingsId.setData(propertyName, propertyValue);
            mTirePressureSettingsId.setPropertyType(propertyValue);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_YES
                || propertyName == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES_DELETE_POPUP_YES
                || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_NO
                || propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_NOT_CONFIGURED) {
            mTirePressureSettingsId.setData(propertyName, propertyValue);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.KEYSENSE_PIN_SETUP) {
            mKeysenseSettingsId.setData(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                    VehicleHmiConstants.DEFAULT_INT_VALUE);
            mKeysenseSettingsId.setData(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                    VehicleHmiConstants.DEFAULT_INT_VALUE);
            mKeysenseSettingsId.setData(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
                    VehicleHmiConstants.DEFAULT_INT_VALUE);
            mKeysenseSettingsId.setData(VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
                    VehicleHmiConstants.DEFAULT_INT_VALUE);
            mKeysenseSettingsId.setData(VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
                    VehicleHmiConstants.DEFAULT_INT_VALUE);
            if (getStatus(VsmServiceInterfaceConstants.Kind.COUNTRY_CODE_PNET_VEHICLE)
                    == VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA) {
                mKeysenseSettingsId.setData(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                        VehicleHmiConstants.KEYSENSE_MAXIMUM_VEHICLE_SPEED_INITIAL_VALUE);
            } else {
                mKeysenseSettingsId.setData(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                        VehicleHmiConstants.KEYSENSE_MAXIMUM_VEHICLE_SPEED_INITIAL_VALUE_OTHER_THAN_USA);
            }
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER) {

            TraceLog.log(Log.INFO, "VsmServiceInterfaceManager:", "ActiveSettingsId:" + activeSettingDetailId);
            // checking whether the first value is use this trailer or not.
            if ((activeSettingDetailId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1
                || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2
                || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3
                || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4)
                && new Util().propertyToString(mContext, propertyName).equalsIgnoreCase(
                                    Util.getStringResource(mContext,
                                        UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER))) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSM_SRV_VEHICLE_SPEED,
                        getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));

                if (propertyValue == VehicleHmiConstants.ZERO_INDEX) {
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    if (propertyValue == Util.getStoredTrailerNumber(mContext, VehicleHmiConstants
                            .PREFS_KEY_TRAILER_NUMBER)) {
                        detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingValue(
                                VehicleHmiConstants.ToggleSelection.CHECKED);
                        mCurrentTrailerSettingsId.setData(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VehicleHmiConstants.ToggleSelection.CHECKED);
                        TraceLog.log(Log.INFO, "VsmServiceInterfaceManager:", "Zero Index Selected");
                        // check the vehicle speed for to enable or disable trailer setting items
                        for (int i = 0; i < detailList.size(); i++) {
                            if (detailList.get(i).getSettingId() == VsmServiceInterfaceConstants
                                    .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                                if (vehicleInfoSpeed > getSpeedConstant()) {
                                    detailList.get(i).setIsEnable(false);
                                } else {
                                    detailList.get(i).setIsEnable(true);
                                }
                            } else {
                                detailList.get(i).setIsEnable(true);
                            }
                            isUpdateNeeded = true;
                        }
                    } else {
                        detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingValue(
                                VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                        mCurrentTrailerSettingsId.setData(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                        TraceLog.log(Log.INFO, "VsmServiceInterfaceManager:", "Zero Index UnSelected");
                        for (int i = 1; i < detailList.size(); i++) {
                            detailList.get(i).setIsEnable(false);
                            isUpdateNeeded = true;
                        }
                    }
                    //detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingSubText("Trailer1");

                } else if (propertyValue == VehicleHmiConstants.FIRST_INDEX) {
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    if (propertyValue == Util.getStoredTrailerNumber(mContext, VehicleHmiConstants
                            .PREFS_KEY_TRAILER_NUMBER)) {
                        detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingValue(
                                VehicleHmiConstants.ToggleSelection.CHECKED);
                        mCurrentTrailerSettingsId.setData(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VehicleHmiConstants.ToggleSelection.CHECKED);
                        TraceLog.log(Log.INFO, "VsmServiceInterfaceManager:", "First Index Selected");

                        // check the vehicle speed for to enable or disable trailer setting items
                        for (int i = 0; i < detailList.size(); i++) {
                            if (detailList.get(i).getSettingId() == VsmServiceInterfaceConstants
                                    .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                                if (vehicleInfoSpeed > getSpeedConstant()) {
                                    detailList.get(i).setIsEnable(false);
                                } else {
                                    detailList.get(i).setIsEnable(true);
                                }
                            } else {
                                detailList.get(i).setIsEnable(true);
                            }
                            isUpdateNeeded = true;
                        }
                    } else {
                        detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingValue(
                                VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                        mCurrentTrailerSettingsId.setData(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                        TraceLog.log(Log.INFO, "VsmServiceInterfaceManager:",
                                "First Index UnSelected");
                        for (int i = 1; i < detailList.size(); i++) {
                            detailList.get(i).setIsEnable(false);
                            isUpdateNeeded = true;
                        }
                    }
                    //detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingSubText("Trailer2");

                } else if (propertyValue == VehicleHmiConstants.SECOND_INDEX) {
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    if (propertyValue == Util.getStoredTrailerNumber(mContext, VehicleHmiConstants
                            .PREFS_KEY_TRAILER_NUMBER)) {
                        detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingValue(
                                VehicleHmiConstants.ToggleSelection.CHECKED);
                        mCurrentTrailerSettingsId.setData(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VehicleHmiConstants.ToggleSelection.CHECKED);
                        TraceLog.log(Log.INFO, "VsmServiceInterfaceManager:", "Second Index Selected");
                        // check the vehicle speed for to enable or disable trailer setting items
                        for (int i = 0; i < detailList.size(); i++) {
                            if (detailList.get(i).getSettingId() == VsmServiceInterfaceConstants
                                    .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                                if (vehicleInfoSpeed > getSpeedConstant()) {
                                    detailList.get(i).setIsEnable(false);
                                } else {
                                    detailList.get(i).setIsEnable(true);
                                }
                            } else {
                                detailList.get(i).setIsEnable(true);
                            }
                            isUpdateNeeded = true;
                        }
                    } else {
                        detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingValue(
                                VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                        mCurrentTrailerSettingsId.setData(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                        TraceLog.log(Log.INFO, "VsmServiceInterfaceManager:", "Second Index UnSelected");
                        for (int i = 1; i < detailList.size(); i++) {
                            detailList.get(i).setIsEnable(false);
                            isUpdateNeeded = true;
                        }
                    }
                    //detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingSubText("Trailer3");

                } else if (propertyValue == VehicleHmiConstants.THIRD_INDEX) {
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    if (propertyValue == Util.getStoredTrailerNumber(mContext,
                            VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER)) {
                        detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingValue(
                                VehicleHmiConstants.ToggleSelection.CHECKED);
                        mCurrentTrailerSettingsId.setData(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VehicleHmiConstants.ToggleSelection.CHECKED);
                        TraceLog.log(Log.INFO, "VsmServiceInterfaceManager:", "Third Index Selected");
                        // check the vehicle speed for to enable or disable trailer setting items
                        for (int i = 0; i < detailList.size(); i++) {
                            if (detailList.get(i).getSettingId() == VsmServiceInterfaceConstants
                                    .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                                if (vehicleInfoSpeed > getSpeedConstant()) {
                                    detailList.get(i).setIsEnable(false);
                                } else {
                                    detailList.get(i).setIsEnable(true);
                                }
                            } else {
                                detailList.get(i).setIsEnable(true);
                            }
                            isUpdateNeeded = true;
                        }
                    } else {
                        detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingValue(
                                VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                        mCurrentTrailerSettingsId.setData(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSM_SRV_THIRD_INDEX_UNSELECTED);
                        for (int i = 1; i < detailList.size(); i++) {
                            detailList.get(i).setIsEnable(false);
                            isUpdateNeeded = true;
                        }
                    }
                    //detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingSubText("Trailer4");

                } else if (propertyValue == VehicleHmiConstants.INVALID_INT_VALUE) {
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mCurrentTrailerSettingsId.setData(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingValue(
                            VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSM_SRV_INVALID_INDEX);
                    for (int i = 1; i < detailList.size(); i++) {
                        detailList.get(i).setIsEnable(false);
                        isUpdateNeeded = true;
                    }

                    //detailList.get(VehicleHmiConstants.ZERO_INDEX).setSettingSubText("TrailerNone");
                } else {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "else in Cureent "
                            + "trailer data set in handlerSettings()");
                }
            } else {
                TraceLog.log(Log.WARN, "VsmServiceInterfaceManager:",
                        "Else Not Trailer i --ActiveSettingsId:" + activeSettingDetailId);
            }

        } else if (propertyName == VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO) {
            if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                for (int listIdx = 0; listIdx < detailList.size(); listIdx++) {
                    int settingId = detailList.get(listIdx).getSettingId();
                    if (getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_CONFIGURED)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                        if (settingId == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE
                                || settingId == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE
                                || settingId == VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS) {
                            detailList.get(listIdx).setIsEnable(false);
                        } else {
                            if (vehicleInfoSpeed > getSpeedConstant()) {
                                detailList.get(listIdx).setIsEnable(false);
                                detailList.get(listIdx).setRestrictionStatus(VsmServiceInterfaceConstants
                                        .JudgmentState.RESTRICTED);
                            } else {
                                detailList.get(listIdx).setIsEnable(true);
                                detailList.get(listIdx).setRestrictionStatus(VsmServiceInterfaceConstants
                                        .JudgmentState.NOT_RESTRICTED);
                            }
                        }
                    } else { // Trailer Configured
                        if (vehicleInfoSpeed > getSpeedConstant()) {
                            detailList.get(listIdx).setIsEnable(false);
                            detailList.get(listIdx).setRestrictionStatus(VsmServiceInterfaceConstants
                                    .JudgmentState.RESTRICTED);
                        } else {
                            detailList.get(listIdx).setIsEnable(true);
                            detailList.get(listIdx).setRestrictionStatus(VsmServiceInterfaceConstants
                                    .JudgmentState.NOT_RESTRICTED);
                        }
                    }
                }
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
                mChangedSettingsId.setData(propertyName);
            } else if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.KEY_SENSE) {
                for (int listIdx = 0; listIdx < detailList.size(); listIdx++) {
                    int settingId = detailList.get(listIdx).getSettingId();
                    if (settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE
                            || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND
                            || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME
                            || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME
                            || settingId == VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING
                            || settingId == VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT
                            || settingId == VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED
                            || settingId == VsmServiceInterfaceConstants
                            .Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE
                            || settingId == VsmServiceInterfaceConstants
                            .Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT
                            || settingId == VsmServiceInterfaceConstants
                            .Kind.KEYSENSE_FORWARD_COLLISION_WARNING
                            || settingId == VsmServiceInterfaceConstants
                            .Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY) {
                        if (vehicleInfoSpeed
                                > VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
                            detailList.get(listIdx).setIsEnable(false);
                        } else {
                            detailList.get(listIdx).setIsEnable(true);
                        }
                    } else {
                        Log.d(VehicleHmiConstants.TAG, "SettingID other than above "
                                + settingId);
                    }
                }
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
                mChangedSettingsId.setData(propertyName);

            } else if (VehicleTrailerLengthKeyPadFragment.sPopEnabled) {
                mChangedSettingsId.setData(VsmServiceInterfaceConstants.Kind.TRAILER_WIDTH);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Invalid Kind");
            }
        } else if (isThirdLevelSettingDetail(propertyName)) {
            isUpdateNeeded = true;
            if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME) {
                TraceLog.log(Log.INFO, "VsmServiceInterfaceManager:", "Trailer name as activeSettingsId");
                mTirePressureSettingsId.setData(propertyName, propertyValue);
            }
            for (int i = 0; i < detailList.size(); i++) {
                if (i == propertyValue) {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.CHECKED);
                } else {
                    detailList.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
                }
            }
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_LENGTH_STATUS
                && activeSettingDetailId == VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE) {
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getSettingId() == VsmServiceInterfaceConstants
                        .Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT) {
                    if (propertyValue == VsmServiceInterfaceConstants.TrailerLengthStatus.CONNECTED) {
                        detailList.get(i).setIsEnable(true);
                        isUpdateNeeded = true;
                    } else if (propertyValue == VsmServiceInterfaceConstants.TrailerLengthStatus
                            .NOT_CONNECTED) {
                        detailList.get(i).setIsEnable(false);
                        isUpdateNeeded = true;
                    } else {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "handleSettingsValue: Unknown Trailer Length Status");
                    }
                }
            }
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETUP_YES
                || propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETTINGS
                || propertyName == VsmServiceInterfaceConstants.Kind.KEY_SENSE_CLOSE_KEYPAD) {
            mKeysenseKeyPadSettingsId.setData(propertyName, propertyValue);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_DELETE_TIRE_POPUP) {
            mKeysenseKeyPadSettingsId.setData(propertyName, propertyValue);
        }  else if (propertyName == VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23) {
            if (isWL23() || isDT25()) {
                ArrayList<SettingsListItem> settingList = new ArrayList<>();
                settingList.addAll(mVehicleSettingsPropertyPool
                        .getVehicleSettingDetailList());
                ArrayList<SettingsListItem> detailList2 = settingList;
                for (int count = VehicleHmiConstants.DEFAULT_INT_VALUE; count < detailList2.size();
                     count++) {
                    if (detailList2.get(count).getSettingId() == VsmServiceInterfaceConstants
                            .Kind.REAR_SEAT_ALERT_WL23) {
                        if (propertyValue == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                            detailList2.get(count).setSettingValue(VehicleHmiConstants
                                    .ToggleSelection.NOT_CHECKED);
                        } else {
                            detailList2.get(count).setSettingValue(VehicleHmiConstants
                                    .ToggleSelection.CHECKED);
                        }
                    }
                }
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList2);
                mChangedSettingsId.setData(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23);
            }

        } else {
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getSettingId() == propertyName) {
                    int[] possibleValues = detailList.get(i).getSettingPossibleValues();
                    detailList.get(i).setSettingValue(checkAndUpdateValue(propertyName,
                            propertyValue, possibleValues));
                    if (VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER == propertyName) {
                        detailList.get(i).setRestrictionStatus(propertyValue);
                    } else {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSM_NOT_RELATED_DEVICE_MNGR);
                    }
                    isUpdateNeeded = true;
                    break;
                }
            }
        }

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
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSM_NOT_RELATED_DAY);
                    }
                }

            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSM_NOT_RELATED_MONTH);
            }

            if (propertyName == VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE) {
                ArrayList<SettingsListItem> unitList = getSettingList(VsmServiceInterfaceConstants.Kind.UNITS);

                if (unitList != null) {
                    for (int i = VehicleHmiConstants.DEFAULT_INT_VALUE; i < unitList.size(); i++) {
                        if ((unitList.get(i).getSettingId() == VsmServiceInterfaceConstants
                                .Kind.UNITS_FUEL_CONSUMPTION) && (detailList.get(i).getSettingId()
                                == VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION)) {
                            detailList.get(i).setSettingValue(unitList.get(i).getSettingValue());
                            detailList.get(i).setSettingPossibleValues(unitList.get(i).getSettingPossibleValues());
                            detailList.get(i).setIsEnable(unitList.get(i).getIsEnable());
                        }
                    }
                }
            }

            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(detailList);
            mChangedSettingsId.setData(propertyName);
        }
    }

    /**
     * @brief Method to return true if Wl23.
     */
    public boolean isWL23() {
        int modelYear = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR);
        int vehicleModel = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        boolean isWl23 = false;
        if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                && modelYear >= VsmServiceInterfaceConstants.ModelYear.TWENTYTHREE) {
            isWl23 = true;
        }
        return isWl23;
    }

    /**
     * @brief Method to return true if Wl23.
     */
    public boolean isDT25() {
        int modelYear = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR);
        int vehicleModel = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        boolean isDT25 = false;
        if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.DT
                && modelYear >= VsmServiceInterfaceConstants.ModelYear.TWENTYFIVE) {
            isDT25 = true;
        }
        return isDT25;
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
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:
            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
            case VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND:
            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
            case VsmServiceInterfaceConstants.Kind.STEER_FEEL:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:
            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX:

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

    /**
     * @param judgmentType  : Judgment Type.
     * @param judgmentState : Judgment State.
     * @brief Method to handle changes in driver distraction
     */
    public void handleDriverDistraction(int judgmentType, int judgmentState) {
        TraceLog.entryLog();

        int activeSettingDetailId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData();
        int marketArea = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " updateChangedSettingsDetails judgmentType " + judgmentType
                + " judgmentState :" + judgmentState + " activeSettingDetailId : "
                + activeSettingDetailId + " marketArea : " + marketArea);
        mVehicleSettingsPropertyPool.setJudgmentState(judgmentState);
        mVehicleSettingsPropertyPool.setJudgmentType(judgmentType);
        mData.setDriverDistraction(false);
        ArrayList<SettingsListItem> settingsDetailListItems = mVehicleSettingsPropertyPool
                .getVehicleSettingDetailList();
        if (settingsDetailListItems != null) {
            if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                return;
            }
        }

        if (KeySenseKeyPadFragment.isKeySenseOnForeground()) {
            mChangedSettingsId.setData(judgmentType,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE);
        }

        if (VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                == judgmentType && marketArea == VsmServiceInterfaceConstants.MarketAreaProxy.LATAM) {
            for (int listIdx = 0; listIdx < settingsDetailListItems.size(); listIdx++) {
                int settingId = settingsDetailListItems.get(listIdx).getSettingId();
                if (settingId == VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING
                        || settingId == VsmServiceInterfaceConstants.Kind
                        .RESET_RESTORE_APPS_USER_ACTION) {
                    settingsDetailListItems.get(listIdx).setRestrictionStatus(judgmentState);
                    if (judgmentState == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
                        settingsDetailListItems.get(listIdx).setIsEnable(false);
                    } else {
                        settingsDetailListItems.get(listIdx).setIsEnable(true);
                    }
                }
            }
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "DRIVER_DISTRACTION_JUDGEMENT_TYPE_4");
            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
            if (judgmentState == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
                mData.setDriverDistraction(true);
            }
        } else {
            int vehicleSpeedStatus
                    = getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO);

            if (settingsDetailListItems != null) {
                for (int listIdx = 0; listIdx < settingsDetailListItems.size(); listIdx++) {
                    int settingId = settingsDetailListItems.get(listIdx).getSettingId();

                    if (VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3
                            == judgmentType
                            && (settingId == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME
                            || settingId == VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE
                            || settingId == VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI
                            || settingId == VsmServiceInterfaceConstants.Kind.CHECK_FOR_SOFTWARE_UPDATES
                            || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME
                            || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.KEY_SENSE
                            || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE
                            || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME
                            || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME
                            || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND
                            || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE
                            || activeSettingDetailId == VsmServiceInterfaceConstants.Kind
                            .TRAILER_SETTING_TRAILER_TYRE_PRESSURE)) {
                        settingsDetailListItems.get(listIdx).setRestrictionStatus(judgmentState);
                        if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "inside tire pressure driver distarction");
                            if (judgmentState == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_CONFIGURED)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    if (settingId == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE
                                            || settingId == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE
                                            || settingId == VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS) {
                                        settingsDetailListItems.get(listIdx).setIsEnable(false);
                                    }
                                } else {
                                    if (vehicleSpeedStatus > getSpeedConstant()) {
                                        settingsDetailListItems.get(listIdx).setIsEnable(false);
                                    } else {
                                        settingsDetailListItems.get(listIdx).setIsEnable(true);
                                    }
                                }
                            } else {
                                if (vehicleSpeedStatus > getSpeedConstant()) {
                                    settingsDetailListItems.get(listIdx).setIsEnable(false);
                                } else {
                                    settingsDetailListItems.get(listIdx).setIsEnable(true);
                                }

                            }
                        } else if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE) {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "inside safety and driving assistance");
                            if (settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE) {
                                if (vehicleSpeedStatus
                                        > VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
                                    settingsDetailListItems.get(listIdx).setIsEnable(false);
                                } else {
                                    settingsDetailListItems.get(listIdx).setIsEnable(true);
                                }
                            }
                        } else if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES) {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "inside SOFTWARE_UPDATES");
                            if (settingId == VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI) {
                                if (vehicleSpeedStatus
                                           > VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
                                    settingsDetailListItems.get(listIdx).setIsEnable(false);
                                } else {
                                    settingsDetailListItems.get(listIdx).setIsEnable(true);
                                }
                            }
                        } else if (settingId == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME
                                || activeSettingDetailId == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME) {
                            if (vehicleSpeedStatus
                                    > VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
                                settingsDetailListItems.get(listIdx).setIsEnable(false);
                            } else {
                                settingsDetailListItems.get(listIdx).setIsEnable(true);
                            }
                        } else if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.BRAKES) {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "inside BRAKES");
                            Log.d("BRAKES", "inside BRAKES" + activeSettingDetailId + "SettingID" + settingId);
                            if (settingId == VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE) {
                                if (vehicleSpeedStatus
                                        > VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
                                    settingsDetailListItems.get(listIdx).setIsEnable(false);
                                } else {
                                    settingsDetailListItems.get(listIdx).setIsEnable(true);
                                }
                            }
                        } else if (activeSettingDetailId == VsmServiceInterfaceConstants.Kind.KEY_SENSE
                                || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME
                                || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME
                                || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE
                                || settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND) {
                            if (vehicleSpeedStatus
                                    > VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
                                settingsDetailListItems.get(listIdx).setIsEnable(false);
                            } else {
                                settingsDetailListItems.get(listIdx).setIsEnable(true);
                            }
                        } else if (judgmentState == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "inside tire pressure: judgment state:"
                                    + judgmentState);
                            if (getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_CONFIGURED)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                if (settingId == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE
                                        || settingId == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE
                                        || settingId == VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS) {
                                    settingsDetailListItems.get(listIdx).setIsEnable(false);
                                } else {
                                    if (vehicleSpeedStatus > getSpeedConstant()) {
                                        settingsDetailListItems.get(listIdx).setIsEnable(false);
                                    } else {
                                        settingsDetailListItems.get(listIdx).setIsEnable(true);
                                    }
                                }
                            } else {
                                if (vehicleSpeedStatus > getSpeedConstant()) {
                                    settingsDetailListItems.get(listIdx).setIsEnable(false);
                                } else {
                                    settingsDetailListItems.get(listIdx).setIsEnable(true);
                                }

                                if (getStatus(VsmServiceInterfaceConstants.Kind.START_TPM_PROGRAMMING)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    setStatus(VsmServiceInterfaceConstants.Kind.STOP_TPM_PROGRAMMING,
                                            VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                                }
                                mChangedSettingsId.setData(judgmentType);
                                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
                            }
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                    "handleDriverDistraction:  Judgement Type : " + judgmentType);
                        }
                        mChangedSettingsId.setData(judgmentType);
                        mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
                    } else if (VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                            == judgmentType && settingId == VsmServiceInterfaceConstants.Kind
                            .RESET_RESTORE_APPS_USER_ACTION) {
                        settingsDetailListItems.get(listIdx).setRestrictionStatus(judgmentState);
                    } else {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "handleDriverDistraction: Unknown Judgement Type");
                    }
                }
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "DRIVER_DISTRACTION_JUDGEMENT_TYPE_4_elseVSIM" + judgmentState);
                if (judgmentState == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
                    mData.setDriverDistraction(true);
                } else {
                    mData.setDriverDistraction(false);
                }
                mVehicleSettingsPropertyPool.setVehicleSettingDetailList(settingsDetailListItems);
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                        "settingsDetailListItems is null");
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSM_SETTING_LIST_ITEMS_NULL);

            }
        }
        mChangedSettingsId.setData(judgmentType);
        TraceLog.exitLog();
    }

    /**
     * @param propertyName  : Setting Id.
     * @param propertyValue : Setting Value.
     * @brief Method to Check and Update the values to HMI.
     */
    public int checkAndUpdateValue(int propertyName, int propertyValue, int[] possibleValues) {

        int value = propertyValue;
        switch (propertyName) {

            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:

                if (value == VehicleHmiConstants.ToggleSelection.CHECKED) {
                    value = VehicleHmiConstants.ToggleSelection.NOT_CHECKED;
                } else {
                    value = VehicleHmiConstants.ToggleSelection.CHECKED;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:
                if (possibleValues == null) {
                    if (value == VehicleHmiConstants.ToggleSelection.CHECKED) {
                        value = VehicleHmiConstants.ToggleSelection.NOT_CHECKED;
                    } else {
                        value = VehicleHmiConstants.ToggleSelection.CHECKED;
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:

                int laneSenseWarningValue = getStatus(
                        VsmServiceInterfaceConstants.Kind.PROXI_HALF_TORQUE_SENSIBILITY);
                if (laneSenseWarningValue == VsmServiceInterfaceConstants
                        .HalfTorqueSensibility.LEVEL_THREE && value == VehicleHmiConstants
                        .LSW_LOW_INDEX) {
                    value = VehicleHmiConstants.LSW_LOW_LEVEL_THREE_INDEX;
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:

                int laneSenseStrengthValue = getStatus(
                        VsmServiceInterfaceConstants.Kind.PROXI_HALF_HMI_SETTING);
                if (laneSenseStrengthValue == VsmServiceInterfaceConstants
                        .HalfHmiSensibility.LEVEL_THREE && value == VehicleHmiConstants
                        .LSS_HIGH_INDEX) {
                    value = VehicleHmiConstants.LSS_HIGH_LEVEL_THREE_INDEX;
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
                    mLoggerInstance.warn(VehicleHmiLogId
                            .VEHICLE_HMI_VSM_INVALID_HEADLIGHT_SENSITIVITY);
                }

                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
                value = value + VehicleHmiConstants.INCREMENT_VALUE;
                break;

            default:
                break;
        }
        return value;
    }


    /**
     * Method to unbind with vehicle service.
     */
    public void unbindService() {
        Log.d(VehicleHmiConstants.TAG, "VSM unbindService");
        if (mContext != null && mVsmServiceBindStatus) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSM_SRV_BIND_UNBIND);
            mVsmServiceInterface = null;
            mContext.unbindService(this);
            mVsmServiceBindStatus = false;
        }
    }

    /**
     * @return pinnumber : keysense pin
     * @brief Method to return the keysense status.
     */
    public int getmKeysensePinNumber() {
        TraceLog.entryLog();
        int pin = 0;
        try {
            if (mVsmServiceInterface != null) {
                pin = mVsmServiceInterface.getKeySensePinNumber();
            }

        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
            e.printStackTrace();
        }
        TraceLog.exitLog();
        return pin;
    }

    /**
     * @return name : keysense status
     * @brief Method to return the keysense pinnum.
     */
    public int getmKeySenseStatus() {
        TraceLog.entryLog();
        int status = 0;
        try {
            if (mVsmServiceInterface != null) {
                status = mVsmServiceInterface.getKeySenseStatus();
            }

        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
            e.printStackTrace();
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @return name : keysense timer remaining
     * @brief Method to return the keysense remaining time.
     */
    public int getKeySenseTimerRemaining() {
        TraceLog.entryLog();
        int status = 0;
        try {
            if (mVsmServiceInterface != null) {
                status = mVsmServiceInterface.getTimerRunningStatus();
            }

        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
            e.printStackTrace();
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to start keysense pin timer.
     */
    public void startKeysenseTimer() {
        TraceLog.entryLog();
        try {
            if (mVsmServiceInterface != null) {
                mVsmServiceInterface.startTimer();
            }

        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
            e.printStackTrace();
        }
        TraceLog.exitLog();
    }

    /**
     * @param pin input pin
     * @brief Method to compare pin.
     */
    public int comparePiN(int pin) {
        TraceLog.entryLog();
        int status = 0;
        try {
            if (mVsmServiceInterface != null) {
                status = mVsmServiceInterface.comparePIN(pin);
            }

        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
            e.printStackTrace();
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get speedConstant.
     * @return boolean : Return true if it is Aux Switch Settings kind.
     */
    public double getSpeedConstant() {
        double value;
        boolean isDT25 = isDT25();
        if (isDT25) {
            value = VEHICLE_SPEED_THREE_MPH_TO_KMPH_DT25;
        } else {
            value = VEHICLE_SPEED_THREE_MPH_TO_KMPH;
        }
        return value;
    }

    /**
     * @return int : return the status of restriction
     * @brief Method to set the brand config.
     */
    public int getJudgmentState() {
        return mVehicleSettingsPropertyPool.getJudgmentState();
    }

    /**
     * @return int  : return the status of judgement type
     * @brief Method to set the brand config.
     */
    public int getJudgmentType() {
        return mVehicleSettingsPropertyPool.getJudgmentType();
    }

}

