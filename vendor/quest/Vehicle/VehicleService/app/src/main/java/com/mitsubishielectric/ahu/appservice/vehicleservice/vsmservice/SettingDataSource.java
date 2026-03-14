/**
 * @file SettingDataSource.java
 * @brief Contains stub for vehicle properties.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.JudgmentState;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @brief SettingDataSource.java : contains stub for vehicle properties.
 */
public class SettingDataSource implements ISettingDataSource {

    /**
     * Instance variable for VsmServiceInterfaceManager.
     */
    private static SettingDataSource sInstance = new SettingDataSource();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Variable of type ArrayList<SettingsListItem> for SettingDetailsList </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mSettingDetailsList = new ArrayList<>();

    /**
     * Variable of type ArrayList<SettingsListItem> for UnitDetailListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mUnitDetailListItems = new ArrayList<>();

    /**
     * Variable of type ArrayList<SettingsListItem> for MirrorWiperDetailListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mMirrorWiperDetailListItems = new ArrayList<>();

    /**
     * Variable of type ArrayList<SettingsListItem> for DlDetailListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mDlDetailListItems = new ArrayList<>();

    /**
     * Variable of type ArrayList<SettingsListItem> for SdSettingsDetailListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mSdSettingsDetailListItems = new ArrayList<>();

    /**
     * Variable of type ArrayList<SettingsListItem> for AccessibilityListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mAccessibilityListItems = new ArrayList<>();

    /**
     * Variable of type ArrayList<SettingsListItem> for KeySenseListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mKeySenseListItems = new ArrayList<>();
    /**
     * Variable of type ArrayList<SettingsListItem> for TrailerSettingsListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mTrailerSettingsListItems = new ArrayList<>();
    /**
     * Variable of type ArrayList<SettingsListItem> for TrailerSettingscurrentListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mTrailerSettingsCurrentListItems = new ArrayList<>();
    /**
     * Variable of type ArrayList<SettingsListItem> for TrailerSettingsNAmeListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mTrailerSettingsNamesListItems = new ArrayList<>();
    /**
     * Variable of type ArrayList<SettingsListItem> for TrailerSettingsBrakingListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mTrailerSettingsBrakingListItems = new ArrayList<>();
    /**
     * Variable of type ArrayList<SettingsListItem> for TrailerSettingsTOWNavListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mTrailerSettingsTowNavListItems = new ArrayList<>();
    /**
     * Variable of type ArrayList<SettingsListItem> for TirePressureSettingsListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mTirePressureSettingsListItems = new ArrayList<>();
    /**
     * Variable of type ArrayList<SettingsListItem> for SetupAllTiresListItems </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mSetupAllTiresListItems = new ArrayList<>();
    /**
     * Variable of type ArrayList<SettingsListItem> for BrakesListItems </SettingsListItem>
     */

    private ArrayList<SettingsListItem> mBrakesListItems = new ArrayList<>();

    /**
     * Variable of type ArrayList<SettingsListItem> for KeyOffOptionsListItems </SettingsListItem>
     */

    private ArrayList<SettingsListItem> mKeyOffOptionsListItems = new ArrayList<>();

    /**
     * Variable of type ArrayList<SettingsListItem> for SuspensionListItems </SettingsListItem>
     */

    private ArrayList<SettingsListItem> mSuspensionListItems = new ArrayList<>();

    /**
     * Variable of type ArrayList<SettingsListItem> for DnaMessageListItems </SettingsListItem>
     */

    private ArrayList<SettingsListItem> mDnaMessageListItems = new ArrayList<>();

    /**
     * Variable of type ArrayList<SettingsListItem> for Main List </SettingsListItem>
     */
    private ArrayList<SettingsListItem> mMainSettingList = new ArrayList<SettingsListItem>();

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = null;

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private int mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Member variable to store the instance of Power Level Working Mode Status.
     */
    private int mPowerLevelWorkingModeStatus =
        VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Member variable to store the instance of Epb Working Mode Status.
     */
    private int mEpbWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Member variable to store the features with available vehicle models.
     */
    private HashMap<Integer, ArrayList<Integer>> mFeaturesWithVehicleModelsMap;
    private Object mJudgementValue;

    /**
     * Costructor of SettingDataSource.
     */
    private SettingDataSource() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mFeaturesWithVehicleModelsMap = mUtil.featuresMapWithVehicleModels();
    }

    /**
     * @return Instance of VsmServiceInterfaceManager.
     * @brief To get the Instance of VsmServiceInterfaceManager.
     */
    public static SettingDataSource getInstance() {
        return sInstance;
    }

    /**
     * @param propertyValueMap : setting property value
     * @brief Method to set property value map.
     */
    public void setPropertyValueMap(HashMap<Integer, Integer> propertyValueMap) {
        mPropertyValueMap = propertyValueMap;
    }

    /**
     * @param workingModeStatus : status of working condition
     * @brief Method to update working status.
     */
    public void updateWorkingCondition(int workingModeStatus) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_UPDATE_WORKING_CONDITION, workingModeStatus);
        mWorkingModeStatus = workingModeStatus;
    }

    /**
     * @param powerLevelWorkingModeStatus : status of power level working condition
     * @brief Method to update poer level working status.
     */
    public void updatePowerLevelWorkingCondition(int powerLevelWorkingModeStatus) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_UPDATE_POWER_LEVEL_WORKING_CONDITION,
            powerLevelWorkingModeStatus);
        mPowerLevelWorkingModeStatus = powerLevelWorkingModeStatus;
    }

    /**
     * @param settingId : intSettingDataStub
     * @return List<SettingsListItem> : List of Setting items </SettingsListItem>
     * @brief Get info of available setting based on vehicle config
     */
    @Override
    public ArrayList<SettingsListItem> getAvailableSettings(int settingId) {

        TraceLog.entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_GET_AVAILABLE_SETTING,
            settingId);
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.MAIN_SETTINGS:
                mSettingDetailsList = getSettingList();
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING:
                if (getTrailerConfigurationStatus()) {
                    mSettingDetailsList = getTrailerSettings();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1:
                if (getTrailerConfigurationStatus()) {
                    mSettingDetailsList = geTrailerOneSettings();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2:
                if (getTrailerConfigurationStatus()) {
                    mSettingDetailsList = geTrailerTwoSettings();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3:
                if (getTrailerConfigurationStatus()) {
                    mSettingDetailsList = geTrailerThreeSettings();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4:
                if (getTrailerConfigurationStatus()) {
                    mSettingDetailsList = geTrailerFourSettings();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME:
                mSettingDetailsList = getTrailerSettingsNameList();
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING:
                mSettingDetailsList = getTrailerSettingsBrakingList();
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV:
                mSettingDetailsList = getTrailerSettingsTowNavList();
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE:
                mSettingDetailsList = getTirePressureSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_SENSE:
                mSettingDetailsList = getKeySenseSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES:
                mSettingDetailsList = getNumberOfAxlesTires();
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS:
                mSettingDetailsList = getUnitSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE:
                mSettingDetailsList = getSafetyAndDrivingAssistanceSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.ACCESSIBILITY_SETTINGS:
                mSettingDetailsList = getAccessibilitySettings();
                break;

            case VsmServiceInterfaceConstants.Kind.MIRRORS:
                mSettingDetailsList = getMirrorAndWiperSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHTS:
                mSettingDetailsList = getLightSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.BRAKES:
                mSettingDetailsList = getBrakeSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK:
                mSettingDetailsList = getDoorsAndLocksSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS:
                mSettingDetailsList = getKeyOffOptionsSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION:
                mSettingDetailsList = getSuspensionSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.DNA_MESSAGE_MAIN:
                mSettingDetailsList = getDnaMessageSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING:
                mSettingDetailsList = getAutomaticEmergencyBreakingSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING:
                mSettingDetailsList = getAutomaticEmergencyBreakingSettingsForSafety();
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT:
                mSettingDetailsList = getActiveLaneSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.MY_PROFILE:
                mSettingDetailsList = getMyProfileItems();
                break;

            case VsmServiceInterfaceConstants.Kind.HIGHWAY_ASSIST:
                mSettingDetailsList = getHighwayAssistSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE:
                mSettingDetailsList = getLaneSenseSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SEATS_COMFORT:
                mSettingDetailsList = getSeatsComfortSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION:
                mSettingDetailsList = getEvConsumptionSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL:
                mSettingDetailsList = getPowerLevelSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
                mSettingDetailsList = getSoundHornWithLockSettings();
                break;

            case Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
                mSettingDetailsList = getTrafficSignAssistWarningSettings();
                break;

            case Kind.SUSPENSION_AUXILIARY_MODE:
                mSettingDetailsList = getAuxiliaryModeSettings();
                break;

            case Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH:
                mSettingDetailsList = getSteeringAssistStrengthSettings();
                break;

            case Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
                mSettingDetailsList = getVibrationStrengthSettings();
                break;

            case Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY:
                mSettingDetailsList = getActiveLaneSensitivitySettings();
                break;

            case Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
                mSettingDetailsList = getActiveLaneManagementSettings();
                break;

            case Kind.SAFETY_BLIND_SPOT_ALERT:
                mSettingDetailsList = getBlindSpotAlertSettings();
                break;

            case Kind.SAFETY_LANE_SENSE_WARNING:
                mSettingDetailsList = getLaneSenseWarningSettings();
                break;

            case Kind.SAFETY_LANE_SENSE_STRENGTH:
                mSettingDetailsList = getLaneSenseStrengthSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
                mSettingDetailsList = getNewSpeedZoneIndicationSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
                mSettingDetailsList = getAutoOnDriverComfortSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
                mSettingDetailsList = getPressureUnitSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
                mSettingDetailsList = getFuelConsumptionSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
                mSettingDetailsList = getForwardCollisionWarningSettingsList();
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
                mSettingDetailsList = getForwardCollisionSensitivitySettingsList();
                break;

            case Kind.PED_EM_BREAK_WARN_ACT:
                mSettingDetailsList = getPedestrianEmergencySettingsList();
                break;

            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
                mSettingDetailsList = getPowerUnitSettingsList();
                break;

            case VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
                mSettingDetailsList = getAutoShowOffRoadSettingsList();
                break;

            case VsmServiceInterfaceConstants.Kind.DISPLAY:
                mSettingDetailsList = getDisplaySettingList();
                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
                mSettingDetailsList = getMirrorRainSensor();
                break;

            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:
                mSettingDetailsList = getKeySenseForwardCollisionSensitivitySettingsList();
                break;

            case VsmServiceInterfaceConstants.Kind.STEER_FEEL:
                mSettingDetailsList = getSteeringfeel();
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:
                mSettingDetailsList = getIntelligentSpeedLimiter();
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
                mSettingDetailsList = getRemoteDoorUnlock();
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:
                mSettingDetailsList = getPassiveEntrySelectionList();
                break;

            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:
                mSettingDetailsList = getThirdRowPowerLkt();
                break;

            case VsmServiceInterfaceConstants.Kind.AUX_SWITCHES:
                mSettingDetailsList = getAuxSwitchSettings();
                break;

            case VsmServiceInterfaceConstants.Kind.AUX_ONE:
                mSettingDetailsList = getAuxOneSettings();
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_TWO:
                mSettingDetailsList = getAuxTwoSettings();
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_THREE:
                mSettingDetailsList = getAuxThreeSettings();
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR:
                mSettingDetailsList = getAuxFourSettings();
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE:
                mSettingDetailsList = getAuxFiveSettings();
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_SIX:
                mSettingDetailsList = getAuxSixSettings();
                break;
            default:
                TraceLog.log(VehicleServiceConstants.TAG,
                    "setting id does not exist");
                break;
        }
        TraceLog.exitLog();
        ArrayList<SettingsListItem> settingList;
        if (mSettingDetailsList != null) {
            settingList = (ArrayList<SettingsListItem>) mSettingDetailsList.clone();
        } else {
            settingList = null;
        }
        return settingList;
    }


    /**
     * @return SettingsListItem: Mirror rain sensor Setting List Items.
     * @brief Method to get Display Settings item list.
     */
    private ArrayList<SettingsListItem> getMirrorRainSensor() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> rainSensorList = new ArrayList<>();
        rainSensorList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_OFF,
            VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        rainSensorList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_AUTO_1,
            VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        rainSensorList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_AUTO_2,
            VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < rainSensorList.size()) {
            rainSensorList.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return rainSensorList;
    }

    /**
     * @return SettingsListItem: Steering feel Setting List Items.
     * @brief Method to get Steering feel Settings item list.
     */
    private ArrayList<SettingsListItem> getSteeringfeel() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> steerFeelList = new ArrayList<>();
        steerFeelList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SteeringFeel.NORMAL,
            VsmServiceInterfaceConstants.Kind.STEER_FEEL,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        steerFeelList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SteeringFeel.SPORT,
            VsmServiceInterfaceConstants.Kind.STEER_FEEL,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        steerFeelList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SteeringFeel.COMFORT,
            VsmServiceInterfaceConstants.Kind.STEER_FEEL,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.STEER_FEEL);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < steerFeelList.size()) {
            steerFeelList.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return steerFeelList;
    }

    /**
     * @return SettingsListItem: Steering feel Setting List Items.
     * @brief Method to get Steering feel Settings item list.
     */
    private ArrayList<SettingsListItem> getIntelligentSpeedLimiter() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> intelligentSpeedLimiterList = new ArrayList<>();
        intelligentSpeedLimiterList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.IntelligentSpeedLimit.CONFIRMATION,
            VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        intelligentSpeedLimiterList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.IntelligentSpeedLimit.AUTOMATIC,
            VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < intelligentSpeedLimiterList.size()) {
            intelligentSpeedLimiterList.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return intelligentSpeedLimiterList;
    }

    /**
     * @return SettingsListItem: Steering feel Setting List Items.
     * @brief Method to get Remote door unlock Settings item list.
     */
    private ArrayList<SettingsListItem> getRemoteDoorUnlock() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> remoteDoorUnlockList = new ArrayList<>();
        remoteDoorUnlockList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.RemoteDoorUnlock.SOUND_REMOTE_DOOR_UNLOCK_DRIVER,
            VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        remoteDoorUnlockList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.RemoteDoorUnlock.SOUND_REMOTE_DOOR_UNLOCK_ALL,
            VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < remoteDoorUnlockList.size()) {
            remoteDoorUnlockList.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return remoteDoorUnlockList;
    }

    /**
     * @return SettingsListItem: Passive Entry Selection Setting List Items.
     * @brief Method to get Passive Entry Selection Settings item list.
     */
    private ArrayList<SettingsListItem> getPassiveEntrySelectionList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> passiveEntrySelectionList = new ArrayList<>();
        passiveEntrySelectionList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.PASSIVE_ENTRY_SELECTION_OFF,
            VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        passiveEntrySelectionList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.PASSIVE_ENTRY_SELECTION_APPROACH_DOOR,
            VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        passiveEntrySelectionList.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.PASSIVE_ENTRY_SELECTION_ALL_DOORS,
            VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < passiveEntrySelectionList.size()) {
            passiveEntrySelectionList.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return passiveEntrySelectionList;
    }

    /**
     * Method to add setting to main list
     */
    private void addToMainList(SettingsListItem settingsListItem) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleServiceLogId.SET_DATA_SOURCE_ADD_TO_MAIN_LIST);
        if (getAvailableSettings(settingsListItem.getSettingId()).size()
            > VsmServiceConstants.DEFAULT_INT_VALUE) {
            mMainSettingList.add(settingsListItem);
            mLoggerInstance.info(VehicleServiceLogId.SET_DATA_SOURCE_LIST_ADDED);
        }
        TraceLog.exitLog();
    }

    /**
     * @return SettingsListItem: Display Setting List Items.
     * @brief Method to get Display Settings item list.
     */
    private ArrayList<SettingsListItem> getDisplaySettingList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> displaySettingList = new ArrayList<>();

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants
            .Kind.READY_TO_DRIVE_POP_UP)) {
            SettingsListItem readyToDrivePopup = new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.READY_TO_DRIVE_POP_UP,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP),
                null, getWorkingCondition());
            readyToDrivePopup.setSettingIndex(VsmServiceInterfaceConstants.DisplaySettingIndex.READY_TO_DRIVE_POP_UP);
            displaySettingList.add(readyToDrivePopup);
        }

        int autoShowOffRoadStatus = FeatureSetServiceManager.getInstance()
            .getVsmIntFeature(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD);
        int[] optionsList = {};
        if (autoShowOffRoadStatus > VsmServiceInterfaceConstants.AutoshowOffRoadStatus.ZERO) {

            if (autoShowOffRoadStatus == VsmServiceInterfaceConstants.AutoshowOffRoadStatus.ONE) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.DispalyAutoShowOff.FORWARD_FACING_CAMERA,
                    VsmServiceInterfaceConstants.DispalyAutoShowOff.OFF};
            } else if (autoShowOffRoadStatus == VsmServiceInterfaceConstants.AutoshowOffRoadStatus.TWO) {
                int screenSize = VsmServiceManager.getInstance().screenSize();
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    optionsList = null;
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.DispalyAutoShowOff.OFF,
                        VsmServiceInterfaceConstants.DispalyAutoShowOff.FORWARD_FACING_CAMERA,
                        VsmServiceInterfaceConstants.DispalyAutoShowOff.OFF_ROAD_PAGES};
                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "DISPLAY SETTINGS, VALUE :" + autoShowOffRoadStatus);
            }
            displaySettingList.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                VsmServiceInterfaceConstants.Kind.DISPLAY,
                getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD),
                optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.DisplaySettingIndex
                .DISPLAY_AUTOSHOW_OFF_ROAD));

        }

        int screenSize = VsmServiceManager.getInstance().screenSize();
        if ((screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants
                .Kind.UNIT_SET)) {

                optionsList = new int[]{
                    VsmServiceInterfaceConstants.DisplayUntisUnit.METRIC,
                    VsmServiceInterfaceConstants.DisplayUntisUnit.US};

                SettingsListItem unitSetList = new SettingsListItem(VsmServiceInterfaceConstants.Kind.UNIT_SET,
                    VsmServiceInterfaceConstants.Kind.DISPLAY,
                    getStatus(VsmServiceInterfaceConstants.Kind.UNIT_SET),
                    optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants.DisplaySettingIndex.DISPLAY_UNITS);

                displaySettingList.add(unitSetList);
            } else {

                if (getUnitSettings().size() > VehicleServiceConstants.DEFAULT_INT_VALUE) {

                    SettingsListItem unitsMainList = new SettingsListItem(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.DISPLAY,
                        VsmServiceConstants.DEFAULT_SETTING_VALUE, null, getWorkingCondition(),
                        VsmServiceInterfaceConstants.DisplaySettingIndex.UNITS);

                    displaySettingList.add(unitsMainList);
                }
            }
        }

        TraceLog.exitLog();
        return displaySettingList;
    }

    /**
     * @return SettingsListItem: ArrayList.
     * @brief Method to get Settings item list.
     */
    private ArrayList<SettingsListItem> getSettingList() {

        TraceLog.entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_GET_WORKING_CONDITION, getWorkingCondition());
        mMainSettingList.clear();
        int[] optionsList = {};
        if (isFeatureAvailable(Kind.TRAILER_MAIN_SETTING)) {
            if (getTrailerConfigurationStatus()) {
                final SettingsListItem trailer =
                    new SettingsListItem(VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING,
                        VsmServiceConstants.DEFAULT_SETTING_TYPE,
                        VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
                trailer.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.TRAILER);
                addToMainList(trailer);
            }
        }


        final SettingsListItem lights =
            new SettingsListItem(VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceConstants.DEFAULT_SETTING_TYPE,
                VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        lights.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.LIGHTS);
        final SettingsListItem units =
            new SettingsListItem(VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceConstants.DEFAULT_SETTING_TYPE,
                VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        units.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.UNITS);
        final SettingsListItem mirrors =
            new SettingsListItem(VsmServiceInterfaceConstants.Kind.MIRRORS,
                VsmServiceConstants.DEFAULT_SETTING_TYPE,
                VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        mirrors.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.MIRRORS);
        final SettingsListItem doors =
            new SettingsListItem(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceConstants.DEFAULT_SETTING_TYPE,
                VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        doors.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.DOORS_AND_LOCK);

        final SettingsListItem safety = new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
            VsmServiceConstants.DEFAULT_SETTING_TYPE,
            VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        safety.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.SAFETY_AND_ASSISTANCE);

        final SettingsListItem accessibility =
            new SettingsListItem(VsmServiceInterfaceConstants.Kind
                .ACCESSIBILITY_SETTINGS, VsmServiceConstants.DEFAULT_SETTING_TYPE,
                VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        accessibility.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.ACCESSIBILITY_SETTINGS);

        if (isFeatureAvailable(Kind.KEY_SENSE)) {
            final SettingsListItem keysense =
                new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                    VsmServiceConstants.DEFAULT_SETTING_TYPE,
                    VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
            keysense.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.KEY_SENSE);
            keysense.setRestrictionStatus(getStatus(
                VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3));
            addToMainList(keysense);
        }

        final SettingsListItem brakes =
            new SettingsListItem(VsmServiceInterfaceConstants.Kind.BRAKES,
                VsmServiceConstants.DEFAULT_SETTING_TYPE,
                VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        brakes.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.BRAKES);
        final SettingsListItem suspension =
            new SettingsListItem(VsmServiceInterfaceConstants.Kind.SUSPENSION,
                VsmServiceConstants.DEFAULT_SETTING_TYPE,
                VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        suspension.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.SUSPENSION);
        int featureValue = FeatureSetServiceManager.getInstance()
                .getAuxFeatureValue();
        if (featureValue != VsmServiceInterfaceConstants.AuxSwitchTypeFeature.ABSENT) {
            final SettingsListItem auxSwitches =
                    new SettingsListItem(VsmServiceInterfaceConstants.Kind.AUX_SWITCHES,
                            VsmServiceConstants.DEFAULT_SETTING_TYPE,
                            VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
            auxSwitches.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.AUX_SWITCHES);
            addToMainList(auxSwitches);
        }
        final SettingsListItem keyOffOption =
            new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                VsmServiceConstants.DEFAULT_SETTING_TYPE,
                VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        keyOffOption.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.KEY_OFF_OPTIONS);
        final SettingsListItem dnaMessage =
            new SettingsListItem(VsmServiceInterfaceConstants.Kind.DNA_MESSAGE_MAIN,
                VsmServiceConstants.DEFAULT_SETTING_TYPE,
                VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        dnaMessage.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.DNA_MESSAGE_MAIN);
        final SettingsListItem myProfile =
            new SettingsListItem(VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                VsmServiceConstants.DEFAULT_SETTING_TYPE,
                VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        myProfile.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.MY_PROFILE);


        //int isAvailabile = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_START);
        final SettingsListItem seatsComfort =
            new SettingsListItem(VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                VsmServiceConstants.DEFAULT_SETTING_TYPE,
                VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition());
        seatsComfort.setSettingIndex(VsmServiceInterfaceConstants.SettingMainListIndex.SEATS_COMFORT);


        int clusterDisplayTypeValue = getStatus(VsmServiceInterfaceConstants
            .Kind.PROXI_CLUSTER_DISPLAY_TYPE);

        int vehicleLineConfiguration = getStatus(
            VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);

        int screenSize = VsmServiceManager.getInstance().screenSize();
        if (!(screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
            if ((vehicleLineConfiguration != VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA
                || (vehicleLineConfiguration == VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA
                && clusterDisplayTypeValue != VsmServiceInterfaceConstants.ClusterDisplayType.BASE_DISPLAY))
                && getUnitSettings().size() > VehicleServiceConstants.DEFAULT_INT_VALUE) {
                units.setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                mMainSettingList.add(units);
            }
        }
        addToMainList(safety);
        addToMainList(mirrors);
        addToMainList(brakes);
        addToMainList(doors);
        addToMainList(seatsComfort);
        addToMainList(lights);
        addToMainList(keyOffOption);
        addToMainList(myProfile);
        addToMainList(suspension);
        addToMainList(accessibility);
        addToMainList(dnaMessage);
        TraceLog.exitLog();
        ArrayList<SettingsListItem> mainSettingList;
        if (mMainSettingList != null) {
            mainSettingList = (ArrayList<SettingsListItem>) mMainSettingList.clone();
        } else {
            mainSettingList = null;
        }
        return mainSettingList;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Trailer Settings list item list.
     */
    private ArrayList<SettingsListItem> getTrailerSettings() {
        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> trailerSettingsListItems = new ArrayList<>();
        optionsList = new int[]{};
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA,
                VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING, getStatus(VsmServiceInterfaceConstants
                .Kind.TRAILER_SURROUND_CAMERA), optionsList,
                getTrailerSettingWorkingCondition(VehicleServiceConstants.DEFAULT_INT_VALUE),
                VsmServiceInterfaceConstants.TrailerSettingCurrentListIndex.TRAILER_SETTING_SURROUND_CAMERA));
        }
        trailerSettingsListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
            VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER1));
        trailerSettingsListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
            VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER2));
        trailerSettingsListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
            VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER3));
        trailerSettingsListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
            VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER4));
        mTrailerSettingsListItems = trailerSettingsListItems;
        ArrayList<SettingsListItem> availableListItems = new ArrayList<SettingsListItem>();
        availableListItems.addAll(mTrailerSettingsListItems);
        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Tire Pressure Settings list item list.
     */
    private ArrayList<SettingsListItem> getTirePressureSettings() {
        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> tirePressureSettingsListItems = new ArrayList<>();
        optionsList = new int[]{};
        tirePressureSettingsListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
            getStatus(VsmServiceInterfaceConstants
                .Kind.SET_UP_ALL_TIRES), optionsList, getTirePressureWorkingCondition(),
            VsmServiceInterfaceConstants
                .TirePressureSettingListIndex.SET_UP_ALL_TIRES));

        tirePressureSettingsListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
            getStatus(VsmServiceInterfaceConstants
                .Kind.REPLACE_SINGLE_TIRE), optionsList, getTirePressureConfigStatus(),
            VsmServiceInterfaceConstants
                .TirePressureSettingListIndex.REPLACE_SINGLE_TIRE));

        tirePressureSettingsListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
            getStatus(VsmServiceInterfaceConstants
                .Kind.SET_TARGET_TIRE_PRESSURE), optionsList, getTirePressureConfigStatus(),
            VsmServiceInterfaceConstants
                .TirePressureSettingListIndex.SET_TARGET_TIRE_PRESSURE));

        tirePressureSettingsListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
            getStatus(VsmServiceInterfaceConstants
                .Kind.DELETE_TIRE_SETTINGS), optionsList, getTirePressureConfigStatus(),
            VsmServiceInterfaceConstants
                .TirePressureSettingListIndex.DELETE_TIRE_SETTINGS));

        mTirePressureSettingsListItems = tirePressureSettingsListItems;
        ArrayList<SettingsListItem> availableListItems = new ArrayList<SettingsListItem>();
        availableListItems.addAll(mTirePressureSettingsListItems);

        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Current Settings list item list.
     */
    private ArrayList<SettingsListItem> geTrailerOneSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> trailerSettingsListItems = new ArrayList<>();
        optionsList = new int[]{};
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_CURRENT_TRAILER));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_BRAKING), optionsList,
                getTrailerSettingWorkingCondition(VehicleServiceConstants.DEFAULT_INT_VALUE),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_BRAKING));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TRAILER_NAME), optionsList,
                getTrailerSettingWorkingCondition(VehicleServiceConstants.DEFAULT_INT_VALUE),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_NAME));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants
                .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE), optionsList,
                getTrailerTirePressureWorkingCondition(VehicleServiceConstants.DEFAULT_INT_VALUE),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_TYRE_PRESSURE));
        }
        if (false) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TOW_NAV), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TOW_NAV));
        }
        if (false) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_REVERSE_STREEING));
        }
        mTrailerSettingsListItems = trailerSettingsListItems;
        ArrayList<SettingsListItem> availableListItems = new ArrayList<SettingsListItem>();
        availableListItems.addAll(mTrailerSettingsListItems);
        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Current Settings list item list.
     */
    private ArrayList<SettingsListItem> geTrailerTwoSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> trailerSettingsListItems = new ArrayList<>();
        optionsList = new int[]{};
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind
                .TRAILER_SETTING_CURRENT_TRAILER)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_CURRENT_TRAILER));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_BRAKING), optionsList,
                getTrailerSettingWorkingCondition(VehicleServiceConstants.INITIAL_VALUE_ONE),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_BRAKING));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TRAILER_NAME), optionsList,
                getTrailerSettingWorkingCondition(VehicleServiceConstants.INITIAL_VALUE_ONE),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_NAME));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind
                .TRAILER_SETTING_TRAILER_TYRE_PRESSURE)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE), optionsList,
                getTrailerTirePressureWorkingCondition(VehicleServiceConstants.INITIAL_VALUE_ONE),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_TYRE_PRESSURE));
        }
        if (false) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TOW_NAV), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TOW_NAV));
        }
        if (false) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                getStatus(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_REVERSE_STREEING), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_REVERSE_STREEING));
        }
        mTrailerSettingsListItems = trailerSettingsListItems;
        ArrayList<SettingsListItem> availableListItems = new ArrayList<SettingsListItem>();
        availableListItems.addAll(mTrailerSettingsListItems);
        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Current Settings list item list.
     */
    private ArrayList<SettingsListItem> geTrailerThreeSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> trailerSettingsListItems = new ArrayList<>();
        optionsList = new int[]{};
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3),
                optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_CURRENT_TRAILER));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING), optionsList,
                getTrailerSettingWorkingCondition(VehicleServiceConstants.INITIAL_VALUE_TWO),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_BRAKING));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TRAILER_NAME), optionsList,
                getTrailerSettingWorkingCondition(VehicleServiceConstants.INITIAL_VALUE_TWO),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_NAME));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE), optionsList,
                getTrailerTirePressureWorkingCondition(VehicleServiceConstants.INITIAL_VALUE_TWO),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_TYRE_PRESSURE));
        }
        if (false) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TOW_NAV), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TOW_NAV));
        }
        if (false) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_REVERSE_STREEING));
        }
        mTrailerSettingsListItems = trailerSettingsListItems;
        ArrayList<SettingsListItem> availableListItems = new ArrayList<SettingsListItem>();
        availableListItems.addAll(mTrailerSettingsListItems);
        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Current Settings list item list.
     */
    private ArrayList<SettingsListItem> geTrailerFourSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> trailerSettingsListItems = new ArrayList<>();
        optionsList = new int[]{};
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_CURRENT_TRAILER));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING), optionsList,
                getTrailerSettingWorkingCondition(VehicleServiceConstants.INITIAL_VALUE_THREE),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_BRAKING));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TRAILER_NAME), optionsList,
                getTrailerSettingWorkingCondition(VehicleServiceConstants.INITIAL_VALUE_THREE),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_NAME));
        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE)) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE), optionsList,
                getTrailerTirePressureWorkingCondition(VehicleServiceConstants.INITIAL_VALUE_THREE),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_TYRE_PRESSURE));
        }
        if (false) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TOW_NAV), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TOW_NAV));
        }
        if (false) {
            trailerSettingsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                getStatus(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING), optionsList, getWorkingCondition(),
                VsmServiceInterfaceConstants
                    .TrailerSettingListIndex.TRAILER_SETTING_TRAILER_REVERSE_STREEING));
        }
        mTrailerSettingsListItems = trailerSettingsListItems;
        ArrayList<SettingsListItem> availableListItems = new ArrayList<SettingsListItem>();
        availableListItems.addAll(mTrailerSettingsListItems);
        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Trailer name Settings list item list.
     */
    private ArrayList<SettingsListItem> getTrailerSettingsNameList() {
        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> trailerSettingsNameListItems = new ArrayList<>();
        optionsList = new int[]{};
        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_TRAILER,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_TRAILER), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_NAME_LIST_TRAILER));

        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_BOAT,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_BOAT), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_NAME_LIST_BOAT));

        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_CAR,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_CAR), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_NAME_LIST_CAR));

        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_CARGO,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_CARGO), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_NAME_LIST_CARGO));

        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_DUMP,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_DUMP), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_NAME_LIST_DUMP));

        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_EQUIPMENT,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_EQUIPMENT), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_NAME_LIST_EQUIP
        ));
        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_FLATBED,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_FLATBED), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_FLATBED
        ));
        if (!mUtil.isDT25()) {
            trailerSettingsNameListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_GOOSENECK,
                    VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                    getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_GOOSENECK),
                    optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants
                            .TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_GOOSENECK
            ));
        }
        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_HORSE,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_HORSE), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_HORSE
        ));
        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK
        ));
        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE
        ));
        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE
        ));

        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_TRAVEL,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_TRAVEL), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_TRAVEL
        ));
        trailerSettingsNameListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_UTILITY,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TRAILER_NAME_UTILITY), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_UTILITY
        ));
        if (!mUtil.isDT25()) {
            trailerSettingsNameListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL,
                    VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                    getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL),
                    optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants
                            .TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL
            ));
        }
        mTrailerSettingsNamesListItems = trailerSettingsNameListItems;
        ArrayList<SettingsListItem> availableListItems = new ArrayList<SettingsListItem>();
        availableListItems.addAll(mTrailerSettingsNamesListItems);
        int value = getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < availableListItems.size()) {
            availableListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Trailer Braking Settings list item list.
     */
    private ArrayList<SettingsListItem> getTrailerSettingsBrakingList() {
        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> trailerSettingsBrakingListItems = new ArrayList<>();
        optionsList = new int[]{};
        trailerSettingsBrakingListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_L_E_S_N,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
            VsmServiceInterfaceConstants.INITIAL_VALUE, optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingBrakingListIndex.TRAILER_SETTING_BRAKING_LIST_L_E_S_N));

        trailerSettingsBrakingListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_HEAVY_ELECTRIC,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
            VsmServiceInterfaceConstants.INITIAL_VALUE, optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingBrakingListIndex.TRAILER_SETTING_BRAKING_LIST_HEAVY_ELETRIC));

        trailerSettingsBrakingListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_L_E_O_H,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
            VsmServiceInterfaceConstants.INITIAL_VALUE, optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingBrakingListIndex.TRAILER_SETTING_BRAKING_LIST_L_E_O_H));

        trailerSettingsBrakingListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_H_E_O_H,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
            VsmServiceInterfaceConstants.INITIAL_VALUE, optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingBrakingListIndex.TRAILER_SETTING_BRAKING_LIST_H_E_O_H));

        mTrailerSettingsBrakingListItems = trailerSettingsBrakingListItems;
        ArrayList<SettingsListItem> availableListItems = new ArrayList<SettingsListItem>();
        availableListItems.addAll(mTrailerSettingsBrakingListItems);
        int value = getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < availableListItems.size()) {
            availableListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Trailer Tow Nav Settings list item list.
     */
    private ArrayList<SettingsListItem> getTrailerSettingsTowNavList() {
        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> trailerSettingsTowNavListItems = new ArrayList<>();
        optionsList = new int[]{};
        trailerSettingsTowNavListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingTowNavListIndex.TRAILER_SETTING_TOW_NAV_LIST_SPECIFIC));

        trailerSettingsTowNavListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_TRAILER_INFO,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TOW_NAV_TRAILER_INFO), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingTowNavListIndex.TRAILER_SETTING_TOW_NAV_LIST_TRAILER_INFO));

        trailerSettingsTowNavListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingTowNavListIndex.TRAILER_SETTING_TOW_NAV_LIST_ADV_INFO));

        trailerSettingsTowNavListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingTowNavListIndex.TRAILER_SETTING_TOW_NAV_LIST_COMM_INFO));

        trailerSettingsTowNavListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_ALERT,
            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV, getStatus(VsmServiceInterfaceConstants
            .Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_ALERT), optionsList, getWorkingCondition(),
            VsmServiceInterfaceConstants
                .TrailerSettingTowNavListIndex.TRAILER_SETTING_TOW_NAV_LIST_ALERT));

        mTrailerSettingsTowNavListItems = trailerSettingsTowNavListItems;
        ArrayList<SettingsListItem> availableListItems = new ArrayList<SettingsListItem>();
        availableListItems.addAll(mTrailerSettingsTowNavListItems);

        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @return : boolean value
     * @brief : This method is used to get the trailer setting availability
     */
    private boolean getTrailerConfigurationStatus() {
        boolean trailerConfigStatus = false;
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)
            || FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING)
            || FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME)
            || FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA)
            || FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE)) {
            trailerConfigStatus = true;
        } else {
            trailerConfigStatus = false;
        }
        return trailerConfigStatus;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get KeySense Settings list item list.
     */
    private ArrayList<SettingsListItem> getKeySenseSettings() {
        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> keySenseListItems = new ArrayList<>();

        if (mUtil.isPNetArchitecture()) {
            if (getAutomaticEmergencyBreakingSettings().size()
                > VehicleServiceConstants.DEFAULT_INT_VALUE) {
                SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                    .Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING),
                    null, getKeySenseSpeedIncreaseWorkingCondition(),
                    VsmServiceInterfaceConstants.KeySenseListIndex.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING);
                keySenseListItems.add(settingsListItem);
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT)) {
                optionsList = new int[]{VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_LIGHTS,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_LIGHTS_AND_CHIME};
                SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                    getStatus(VsmServiceInterfaceConstants
                        .Kind.KEYSENSE_BLIND_SPOT_ALERT), optionsList, getKeySenseSpeedIncreaseWorkingCondition(),
                    VsmServiceInterfaceConstants.KeySenseListIndex.KEYSENSE_BLIND_SPOT_ALERT);
                keySenseListItems.add(settingsListItem);
            }

            TraceLog.log(Log.WARN, "SettingDataSource:", "CountryCode:" + mUtil.getCountry());
            TraceLog.log(Log.WARN, "MAXIMUM_VEHICLE_SPEED:", "KEYSENSE_MAXIMUM_VEHICLE_SPEEDAVAIL:"
                    + FeatureSetServiceManager.getInstance().getVsmIntFeature(Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED));
            if (FeatureSetServiceManager.getInstance().getVsmIntFeature(Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)
                    == VsmServiceConstants.INITIAL_VALUE_ONE
                    || FeatureSetServiceManager.getInstance().getVsmIntFeature(Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)
                    == VsmServiceConstants.INITIAL_VALUE_TWO) {
                TraceLog.log(Log.WARN, VsmServiceConstants.TAG, "Setting_OptionList"
                    + FeatureSetServiceManager.getInstance().getVsmIntFeature(Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED));
                if (FeatureSetServiceManager.getInstance().getVsmIntFeature(Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)
                        == VsmServiceConstants.INITIAL_VALUE_ONE) {
                    optionsList = new int[]{65, 70, 75, 80, 85};
                } else if (FeatureSetServiceManager.getInstance().getVsmIntFeature(Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)
                        == VsmServiceConstants.INITIAL_VALUE_TWO) {
                    optionsList = new int[]{90, 95, 100, 105, 110};
                } else {
                    optionsList = new int[0];
                    TraceLog.log(Log.INFO, "KEYSENSE", "NO_OPTIONLIST");
                }

                SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                    .Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED), optionsList, getKeySenseSpeedLimiterWorkingCondition(),
                    VsmServiceInterfaceConstants
                        .KeySenseListIndex.KEYSENSE_MAXIMUM_VEHICLE_SPEED);
                keySenseListItems.add(settingsListItem);
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE)) {
                SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                    .Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE), null, getKeySenseSpeedIncreaseWorkingCondition(),
                    VsmServiceInterfaceConstants.KeySenseListIndex.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE);
                keySenseListItems.add(settingsListItem);
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT)) {
                SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                    .Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT), null, getKeySenseSpeedIncreaseWorkingCondition(),
                    VsmServiceInterfaceConstants.KeySenseListIndex.KEYSENSE_EARLIER_LOW_FUEL_ALERT);
                keySenseListItems.add(settingsListItem);
            }
        } else {
            if (getAutomaticEmergencyBreakingSettings().size() > VehicleServiceConstants.DEFAULT_INT_VALUE) {
                SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                    .Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING),
                    null, getWorkingCondition(),
                    VsmServiceInterfaceConstants.KeySenseListIndex.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING);
                keySenseListItems.add(settingsListItem);
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT)) {
                optionsList = new int[]{VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_LIGHTS,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_LIGHTS_AND_CHIME};
                SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                    getStatus(VsmServiceInterfaceConstants
                        .Kind.KEYSENSE_BLIND_SPOT_ALERT), optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants.KeySenseListIndex.KEYSENSE_BLIND_SPOT_ALERT);
                keySenseListItems.add(settingsListItem);
            }

            if (isFeatureAvailable(Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)) {
                optionsList = new int[]{65, 70, 75, 80, 85};
                SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                    .Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED), optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants
                        .KeySenseListIndex.KEYSENSE_MAXIMUM_VEHICLE_SPEED);
                keySenseListItems.add(settingsListItem);
            }

            if (isFeatureAvailable(Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE)) {
                SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                    .Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE), null, getWorkingCondition(),
                    VsmServiceInterfaceConstants.KeySenseListIndex.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE);
                keySenseListItems.add(settingsListItem);
            }

            if (isFeatureAvailable(Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT)) {
                SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE, getStatus(VsmServiceInterfaceConstants
                    .Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT),
                    null, getWorkingCondition(),
                    VsmServiceInterfaceConstants.KeySenseListIndex.KEYSENSE_EARLIER_LOW_FUEL_ALERT);
                keySenseListItems.add(settingsListItem);
            }
        }
        mKeySenseListItems = keySenseListItems;
        ArrayList<SettingsListItem> availableListItems = new ArrayList<SettingsListItem>();
        availableListItems.addAll(mKeySenseListItems);
        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get number of axles.
     */
    private ArrayList<SettingsListItem> getNumberOfAxlesTires() {
        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> setupAllTires = new ArrayList<>();

        optionsList = new int[]{1, 2, 3};
        setupAllTires.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.NUMBER_OF_AXLES,
            VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES, getStatus(VsmServiceInterfaceConstants
            .Kind.NUMBER_OF_AXLES), optionsList, getWorkingCondition()));

        optionsList = new int[]{4, 8};
        setupAllTires.add(new SettingsListItem(
            Kind.NUMBER_OF_TIRES,
            VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES, getStatus(VsmServiceInterfaceConstants
            .Kind.NUMBER_OF_TIRES), optionsList, getWorkingCondition()));

        mSetupAllTiresListItems = setupAllTires;
        ArrayList<SettingsListItem> availableListItems = new ArrayList<SettingsListItem>();
        availableListItems.addAll(mSetupAllTiresListItems);
        TraceLog.exitLog();
        return availableListItems;
    }

    /**
     * @param array : options array.
     * @param key   : value to find the index position.
     * @return int : index
     * @brief Method to search item.
     */
    public int contains(int[] array, int key) {
        int selectionItem = VsmServiceInterfaceConstants.ZERO_INDEX;
        boolean valueExist = false;
        for (int value : array) {
            if (value == key) {
                valueExist = true;
                break;
            } else {
                selectionItem++;
            }
        }
        if (!valueExist) {
            selectionItem = VsmServiceInterfaceConstants.ZERO_INDEX;
        }
        return selectionItem;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Unit Settings list item list.
     */
    private ArrayList<SettingsListItem> getUnitSettings() {
        TraceLog.entryLog();

        int[] optionsList = null;
        ArrayList<SettingsListItem> unitDetailListItems = new ArrayList<>();
        int screenSize = VsmServiceManager.getInstance().screenSize();
        boolean mMpegoptiononlyAvailable = false;

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.UNITS_SPEED)) {
            optionsList = new int[]{
                VsmServiceInterfaceConstants.Units.KPH,
                VsmServiceInterfaceConstants.Units.MPH};
            unitDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                VsmServiceInterfaceConstants.Kind.UNITS,
                getStatus(VsmServiceInterfaceConstants.Kind.UNITS_SPEED),
                optionsList, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)) {
            optionsList = new int[]{
                VsmServiceInterfaceConstants.Units.DISTANCE_KM,
                VsmServiceInterfaceConstants.Units.DISTANCE_MI};
            unitDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                VsmServiceInterfaceConstants.Kind.UNITS,
                getStatus(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE),
                optionsList, getWorkingCondition()));
        }


        if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.COMPASS
            && FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION)) {
            if (mUtil.getOdoUnitChanges() == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                TraceLog.log(Log.WARN, "VS", "isCountryCodeAvaliable: " + mUtil.isCountryCodeAvaliable());
                if (mUtil.isCountryCodeAvaliable()) {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.Units.FUEL_LITRE_PER_HUNDRED_KM,
                        VsmServiceInterfaceConstants.Units.FUEL_KM_PER_LITRE,

                    };
                } else {
                    optionsList = null;
                }
                SettingsListItem fuelConsumptionItem;
                fuelConsumptionItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                    VsmServiceInterfaceConstants.Kind.UNITS,
                    getStatus(VsmServiceInterfaceConstants
                        .Kind.UNITS_FUEL_CONSUMPTION),
                    optionsList, getWorkingCondition());
                fuelConsumptionItem.setIsEnable(true);
                unitDetailListItems.add(fuelConsumptionItem);
            } else {
                TraceLog.log(Log.WARN, "VS", "Compass - ODO_UNIT is absent");
            }
        } else {
            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION)) {

                if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.TIPO) {
                    if (mUtil.isCountryCodeAvaliable()) {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.Units.FUEL_LITRE_PER_HUNDRED_KM,
                            VsmServiceInterfaceConstants.Units.FUEL_KM_PER_LITRE,

                        };
                    } else {
                        optionsList = null;
                    }
                } else if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                        || mUtil.isPNetArchitecture()
                        || mUtil.isDT25()) {
                    optionsList = null;

                } else if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DUCATO) {

                    if (FeatureSetServiceManager.getInstance()
                        .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)) {
                        if (getStatus(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                            == VsmServiceInterfaceConstants.ZERO_INDEX) {
                            optionsList = new int[]{
                                VsmServiceInterfaceConstants.Units.FUEL_LITRE_PER_HUNDRED_KM,
                                VsmServiceInterfaceConstants.Units.FUEL_KM_PER_LITRE,
                            };

                        } else if (getStatus(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                            == VsmServiceInterfaceConstants.FIRST_INDEX) {
                            optionsList = new int[]{
                                VsmServiceInterfaceConstants.Units.FUEL_MPG_US,
                                VsmServiceInterfaceConstants.Units.FUEL_MPG_UK,
                            };
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "getUnitSettings :");
                        }
                    }
                } else {
                    if (FeatureSetServiceManager.getInstance()
                        .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)) {
                        if (getStatus(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                            == VsmServiceInterfaceConstants.ZERO_INDEX) {
                            optionsList = new int[]{
                                VsmServiceInterfaceConstants.Units.FUEL_LITRE_PER_HUNDRED_KM,
                                VsmServiceInterfaceConstants.Units.FUEL_KM_PER_LITRE,
                            };
                        } else if (getStatus(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                            == VsmServiceInterfaceConstants.FIRST_INDEX) {
                            optionsList = new int[]{
                                VsmServiceInterfaceConstants.Units.FUEL_MPGE,
                            };

                            mMpegoptiononlyAvailable = true;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "getUnitSettings :");
                        }
                    }
                }

                int mInitialFocusValue;
                if (mMpegoptiononlyAvailable) {
                    mInitialFocusValue = VsmServiceConstants.INITIAL_VALUE;
                } else {
                    mInitialFocusValue = getStatus(VsmServiceInterfaceConstants
                        .Kind.UNITS_FUEL_CONSUMPTION);
                }
                SettingsListItem fuelConsumptionItem;
                fuelConsumptionItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                    VsmServiceInterfaceConstants.Kind.UNITS,
                    mInitialFocusValue,
                    optionsList, getWorkingCondition());
                fuelConsumptionItem.setIsEnable(true);
                unitDetailListItems.add(fuelConsumptionItem);

            }

        }



        int pressureValue = getStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants
            .Kind.UNITS_PRESSURE)) {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                optionsList = null;
            } else {
                if (mUtil.isPNetArchitecture()) {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.Units.PRESSURE_PSI,
                        VsmServiceInterfaceConstants.Units.PRESSURE_KPA,
                        VsmServiceInterfaceConstants.Units.PRESSURE_BAR};
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.Units.PRESSURE_KPA,
                        VsmServiceInterfaceConstants.Units.PRESSURE_PSI,
                        VsmServiceInterfaceConstants.Units.PRESSURE_BAR};
                }
            }
            unitDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                VsmServiceInterfaceConstants.Kind.UNITS,
                pressureValue, optionsList, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants
            .Kind.UNITS_TEMPERATURE)) {
            optionsList = new int[]{
                VsmServiceInterfaceConstants.Units.TEMPERATURE_CELSIUS,
                VsmServiceInterfaceConstants.Units.TEMPERATURE_FAHRENHEIT,
            };

            unitDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                VsmServiceInterfaceConstants.Kind.UNITS,
                getStatus(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE),
                optionsList, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.HP_UNITS)) {
            unitDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.HP_UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS,
                getStatus(VsmServiceInterfaceConstants.Kind.HP_UNITS),
                null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT)) {

            if (mUtil.isDT25()) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.Units.NM,
                    VsmServiceInterfaceConstants.Units.LB_FT,
                };
            } else {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.Units.LB_FT,
                    VsmServiceInterfaceConstants.Units.NM,
                };
            }
            unitDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                    VsmServiceInterfaceConstants.Kind.UNITS,
                    getStatus(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT),
                    optionsList, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION)
            && !mUtil.isPNetArchitecture()) {
            unitDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                VsmServiceInterfaceConstants.Kind.UNITS,
                getStatus(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION),
                null, getWorkingCondition(), VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION));

        }

        mUnitDetailListItems = unitDetailListItems;

        TraceLog.exitLog();
        ArrayList<SettingsListItem> settingListItem;
        if (mUnitDetailListItems != null) {
            settingListItem = (ArrayList<SettingsListItem>) mUnitDetailListItems.clone();
        } else {
            settingListItem = null;
        }
        return settingListItem;
    }


    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Safety and Driving Assistance Settings list item list.
     */
    private ArrayList<SettingsListItem> getSafetyAndDrivingAssistanceSettings() {
        TraceLog.entryLog();
        int screenSize = VsmServiceManager.getInstance().screenSize();
        boolean status = false;
        int judgementValue;

        if (mUtil.getVehicleMarketArea() == VsmServiceInterfaceConstants.MarketAreaProxy.LATAM) {
            judgementValue = mPropertyValueMap.get(VsmServiceInterfaceConstants
                .Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4);
            if (getWorkingCondition()
                && VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED == judgementValue) {
                status = true;
            }
        } else {
            status = getWorkingCondition();
            judgementValue = VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED;
        }
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
            "getSafetyAndDrivingAssistanceSettings MarketArea :" + mUtil.getVehicleMarketArea()
                + " judgementValue : " + judgementValue + " status :" + status);

        ArrayList<SettingsListItem> sdSettingsDetailListItems = new ArrayList<>();

        if (mUtil.isPNetArchitecture()) {

            if (getAutomaticEmergencyBreakingSettingsForSafety().size()
                > VehicleServiceConstants.DEFAULT_INT_VALUE) {
                SettingsListItem listItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING),
                    null, status,
                    VsmServiceInterfaceConstants.SafetyListIndex.SAFETY_AUTOMATIC_EMERGENCY_BRAKING);
                listItem.setRestrictionStatus(judgementValue);
                sdSettingsDetailListItems.add(listItem);
            }

            ArrayList<SettingsListItem> highwayAssistList = getHighwayAssistSettings();
            if (highwayAssistList.size() > 0) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.HIGHWAY_ASSIST,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.HIGHWAY_ASSIST),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .HIGHWAY_ASSIST));
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.NIGHT_VISION)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.NIGHT_VISION,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.NIGHT_VISION),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .NIGHT_VISION));
            }
            int laneSenseWarningValue = getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_HALF_TORQUE_SENSIBILITY);
            int laneSenseStrengthValue = getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_HALF_HMI_SETTING);

            if (!FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT)) {
                if (getLaneSenseSettings().size() > VehicleServiceConstants.DEFAULT_INT_VALUE) {
                    sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE),
                        null, getWorkingCondition(),
                        VsmServiceInterfaceConstants.SafetyListIndex.SAFETY_LANE_SENSE));
                }
            }


            int[] optionsList = {};
            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(Kind.SAFETY_INTELLIGENT_SPEED_LIMITER)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.SignCaptureMode.CONFIRMATION,
                    VsmServiceInterfaceConstants.SignCaptureMode.AUTOMATIC};

                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind
                        .SAFETY_INTELLIGENT_SPEED_LIMITER,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .SAFETY_INTELLIGENT_SPEED_LIMITER),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_INTELLIGENT_SPEED_LIMITER));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING)) {
                optionsList = null;
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SDW_SETTING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE, getStatus(
                    VsmServiceInterfaceConstants.Kind.SDW_SETTING),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SDW_SETTING));

                if (isFeatureAvailable(Kind.SDW_CHIME_VOLUME)) {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.SdwChimeVolume.LOW,
                        VsmServiceInterfaceConstants.SdwChimeVolume.MEDIUM,
                        VsmServiceInterfaceConstants.SdwChimeVolume.HIGH,
                    };
                    sdSettingsDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind
                        .SDW_CHIME_VOLUME, VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE, getStatus(
                        VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME),
                        optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                        .SDW_CHIME_VOLUME));
                }
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT)) {
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    optionsList = null;
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.BSA_OFF,
                        VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.BSA_LIGHTS,
                        VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.BSA_LIGHTS_AND_CHIME,
                    };
                }

                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(
                        VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT),
                    optionsList, getKeySenseReduntedSettingsWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex
                        .SAFETY_BLIND_SPOT_ALERT));
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .REAR_SEAT_ALERT), null, getWorkingCondition()));

            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST),
                    optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex.SAFETY_TRAFFIC_SIGN_ASSIST));
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING)) {
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    optionsList = null;
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.TrafficSignAssistWarning.OFF,
                        VsmServiceInterfaceConstants.TrafficSignAssistWarning.VISUAL,
                        VsmServiceInterfaceConstants.TrafficSignAssistWarning.VISUAL_PLUS_CHIME};
                }
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_TRAFFIC_SIGN_ASSIST_WARNING));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)) {
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    optionsList = null;
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.NewSpeedZoneIndication.OFF,
                        VsmServiceInterfaceConstants.NewSpeedZoneIndication.VISUAL,
                        VsmServiceInterfaceConstants.NewSpeedZoneIndication.VISUAL_CHIME};
                }
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION),
                    optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex.SAFETY_NEW_SPEED_ZONE_INDICATION));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .DROWSY_DRIVER_ALERT), null, getWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex.DROWSY_DRIVER_ALERT));
            }
            if (FeatureSetServiceManager.getInstance().getVsmIntFeature(VsmServiceInterfaceConstants.Kind
                .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT) > VsmServiceConstants.DEFAULT_SETTING_VALUE) {
                if (getStatus(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                    == VsmServiceInterfaceConstants.ZERO_INDEX) {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.TrailerLengthforBlindSpotAlert.MAX2,
                        VsmServiceInterfaceConstants.TrailerLengthforBlindSpotAlert.AUTO,
                    };
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.TrailerLengthforBlindSpotAlert.MAX1,
                        VsmServiceInterfaceConstants.TrailerLengthforBlindSpotAlert.AUTO,
                    };
                }
                if (mUtil.isPNetArchitecture()) {
                    sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT),
                        optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                        .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));

                } else {
                    boolean tlbspEnableStatus = false;
                    if (getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_LENGTH_STATUS)
                        == VsmServiceInterfaceConstants.TrailerLengthStatus.CONNECTED) {
                        tlbspEnableStatus = true;
                    } else if (getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_LENGTH_STATUS)
                        == VsmServiceInterfaceConstants.TrailerLengthStatus.NOT_CONNECTED) {
                        tlbspEnableStatus = false;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "getSafetyAndDrivingAssistanceSettings :"
                                + getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_LENGTH_STATUS));
                    }
                    sdSettingsDetailListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT),
                            optionsList, tlbspEnableStatus, VsmServiceInterfaceConstants.SafetyListIndex
                            .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));
                }

            }

            if (isFeatureAvailable(Kind.SAFETY_POST_COLLISION_BRAKING)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_POST_COLLISION_BRAKING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_POST_COLLISION_BRAKING),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_POST_COLLISION_BRAKING));
            }


            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_ACTIVE_LANE_MANAGEMENT));
            }

            if (isFeatureAvailable(Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.ElectricPowerSteeringDefault.NORMAL,
                    VsmServiceInterfaceConstants.ElectricPowerSteeringDefault.SPORTS,
                    VsmServiceInterfaceConstants.ElectricPowerSteeringDefault.COMFORT,
                };
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_ELECTRIC_POWER_STEERING_DEFAULT));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(Kind.SAFETY_POWER_SIDE_STEP)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.PowerSideStep.STORE,
                    VsmServiceInterfaceConstants.PowerSideStep.AUTO,
                };
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_POWER_SIDE_STEP));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_TIRE_FILL_ASSIST));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_HILL_START_ASSIST));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.SafetyPaddleShifters.DISABLE,
                    VsmServiceInterfaceConstants.SafetyPaddleShifters.ENABLE,
                };
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_PADDLE_SHIFTERS));
            }

            if (isFeatureAvailable(Kind.KEY_SENSE)) {
                if (getKeySenseSettings().size()
                    > VehicleServiceConstants.DEFAULT_INT_VALUE) {
                    SettingsListItem keysense =
                        new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            VsmServiceConstants.DEFAULT_SETTING_VALUE, optionsList, getWorkingCondition(),
                            VsmServiceInterfaceConstants.SafetyListIndex.KEY_SENSE);
                    keysense.setRestrictionStatus(getStatus(
                        VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3));
                    sdSettingsDetailListItems.add(keysense);
                }
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.STEER_FEEL)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.SteerFeel.NORMAL,
                    VsmServiceInterfaceConstants.SteerFeel.SPORT,
                    VsmServiceInterfaceConstants.SteerFeel.COMFORT};
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.STEER_FEEL,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.STEER_FEEL),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .STEER_FEEL));

            }

            if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.POWER_LEVEL) && FeatureSetServiceManager
                .getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.POWER_LEVEL)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.POWER_LEVEL),
                    null, getPowerLevelWorkingCondition(), VsmServiceInterfaceConstants.Kind.POWER_LEVEL));
            }

        } else {
            if (getAutomaticEmergencyBreakingSettingsForSafety().size()
                > VehicleServiceConstants.DEFAULT_INT_VALUE) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING),
                    null, getWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex.SAFETY_AUTOMATIC_EMERGENCY_BRAKING));
            }

            ArrayList<SettingsListItem> highwayAssistList = getHighwayAssistSettings();
            if (highwayAssistList.size() > 0) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.HIGHWAY_ASSIST,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.HIGHWAY_ASSIST),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .HIGHWAY_ASSIST));
            }

            if (!FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT)) {
                if (getLaneSenseSettings().size() > VehicleServiceConstants.DEFAULT_INT_VALUE) {
                    sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE),
                        null, getWorkingCondition(),
                        VsmServiceInterfaceConstants.SafetyListIndex.SAFETY_LANE_SENSE));
                }
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.NIGHT_VISION)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.NIGHT_VISION,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.NIGHT_VISION),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .NIGHT_VISION));
            }


            int[] optionsList = {};
            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(Kind.SAFETY_INTELLIGENT_SPEED_LIMITER)) {
                if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                    optionsList = null;
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.SignCaptureMode.CONFIRMATION,
                        VsmServiceInterfaceConstants.SignCaptureMode.AUTOMATIC};
                }
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind
                        .SAFETY_INTELLIGENT_SPEED_LIMITER,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .SAFETY_INTELLIGENT_SPEED_LIMITER),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_INTELLIGENT_SPEED_LIMITER));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING)) {
                optionsList = null;
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SDW_SETTING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE, getStatus(
                    VsmServiceInterfaceConstants.Kind.SDW_SETTING),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SDW_SETTING));

                if (isFeatureAvailable(Kind.SDW_CHIME_VOLUME)) {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.SdwChimeVolume.LOW,
                        VsmServiceInterfaceConstants.SdwChimeVolume.MEDIUM,
                        VsmServiceInterfaceConstants.SdwChimeVolume.HIGH,
                    };
                    sdSettingsDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind
                        .SDW_CHIME_VOLUME, VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE, getStatus(
                        VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME),
                        optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                        .SDW_CHIME_VOLUME));
                }
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT)) {
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                    optionsList = null;

                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.BSA_OFF,
                        VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.BSA_LIGHTS,
                        VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.BSA_LIGHTS_AND_CHIME,
                    };
                }

                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(
                        VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_BLIND_SPOT_ALERT));
            }


            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST),
                    optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex.SAFETY_TRAFFIC_SIGN_ASSIST));
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                Kind.SAFETY_TRAFFIC_SIGN_INFORMATION)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION),
                    optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex.SAFETY_TRAFFIC_SIGN_ASSIST));
            }


            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING)) {
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                    optionsList = null;
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.TrafficSignAssistWarning.OFF,
                        VsmServiceInterfaceConstants.TrafficSignAssistWarning.VISUAL,
                        VsmServiceInterfaceConstants.TrafficSignAssistWarning.VISUAL_PLUS_CHIME};
                }
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_TRAFFIC_SIGN_ASSIST_WARNING));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind
                    .SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.IntelligentSpeedLimiter.ON,
                    VsmServiceInterfaceConstants.IntelligentSpeedLimiter.OFF,
                };
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION), optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex.SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)) {
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                    optionsList = null;
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.NewSpeedZoneIndication.OFF,
                        VsmServiceInterfaceConstants.NewSpeedZoneIndication.VISUAL,
                        VsmServiceInterfaceConstants.NewSpeedZoneIndication.VISUAL_CHIME};
                }
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION),
                    optionsList, getWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex.SAFETY_NEW_SPEED_ZONE_INDICATION));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .DROWSY_DRIVER_ALERT), null, getWorkingCondition(),
                    VsmServiceInterfaceConstants.SafetyListIndex.DROWSY_DRIVER_ALERT));
            }

            if (FeatureSetServiceManager.getInstance().getVsmIntFeature(VsmServiceInterfaceConstants.Kind
                .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT) > VsmServiceConstants.DEFAULT_SETTING_VALUE) {
                if (getStatus(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                    == VsmServiceInterfaceConstants.ZERO_INDEX) {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.TrailerLengthforBlindSpotAlert.MAX2,
                        VsmServiceInterfaceConstants.TrailerLengthforBlindSpotAlert.AUTO,
                    };
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.TrailerLengthforBlindSpotAlert.MAX1,
                        VsmServiceInterfaceConstants.TrailerLengthforBlindSpotAlert.AUTO,
                    };
                }
                if (mUtil.isPNetArchitecture()) {
                    sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT),
                        optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                        .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));
                } else {
                    boolean tlbspEnableStatus = false;
                    if (getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_LENGTH_STATUS)
                        == VsmServiceInterfaceConstants.TrailerLengthStatus.CONNECTED) {
                        tlbspEnableStatus = true;
                    } else if (getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_LENGTH_STATUS)
                        == VsmServiceInterfaceConstants.TrailerLengthStatus.NOT_CONNECTED) {
                        tlbspEnableStatus = false;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "getSafetyAndDrivingAssistanceSettings :"
                                + getStatus(VsmServiceInterfaceConstants.Kind.TRAILER_LENGTH_STATUS));
                    }
                    if (mUtil.isDT25()) {
                        sdSettingsDetailListItems.add(new SettingsListItem(
                                VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                                getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT),
                                optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                                .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));
                    } else {
                        sdSettingsDetailListItems.add(new SettingsListItem(
                                VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                                getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT),
                                optionsList, tlbspEnableStatus, VsmServiceInterfaceConstants.SafetyListIndex

                                .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));
                    }
                }

            }

            if (isFeatureAvailable(Kind.SAFETY_POST_COLLISION_BRAKING)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_POST_COLLISION_BRAKING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_POST_COLLISION_BRAKING),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_POST_COLLISION_BRAKING));
            }


            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_ACTIVE_LANE_MANAGEMENT));
            }

            if (isFeatureAvailable(Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.ElectricPowerSteeringDefault.NORMAL,
                    VsmServiceInterfaceConstants.ElectricPowerSteeringDefault.SPORTS,
                    VsmServiceInterfaceConstants.ElectricPowerSteeringDefault.COMFORT,
                };
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_ELECTRIC_POWER_STEERING_DEFAULT));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(Kind.SAFETY_POWER_SIDE_STEP)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.PowerSideStep.STORE,
                    VsmServiceInterfaceConstants.PowerSideStep.AUTO,
                };
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_POWER_SIDE_STEP));

            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_TIRE_FILL_ASSIST));

            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST),
                    null, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_HILL_START_ASSIST));
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind
                            .REAR_SEAT_ALERT_WL23), null, getWorkingCondition()));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.SafetyPaddleShifters.DISABLE,
                    VsmServiceInterfaceConstants.SafetyPaddleShifters.ENABLE,
                };
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .SAFETY_PADDLE_SHIFTERS));
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.STEER_FEEL)) {
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                    optionsList = null;

                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.SteeringFeel.NORMAL,
                        VsmServiceInterfaceConstants.SteeringFeel.SPORT,
                        VsmServiceInterfaceConstants.SteeringFeel.COMFORT};

                }

                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.STEER_FEEL,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.STEER_FEEL),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .STEER_FEEL));

            }

            if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.POWER_LEVEL) && FeatureSetServiceManager
                .getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.POWER_LEVEL)) {
                sdSettingsDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.POWER_LEVEL),
                    null, getPowerLevelWorkingCondition(), VsmServiceInterfaceConstants.Kind.POWER_LEVEL));
            }

            if (FeatureSetServiceManager.getInstance().getVsmIntFeature(
                VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_WL23)
                == VehicleServiceConstants.NAFTA) {
                if (getStatus(VsmServiceInterfaceConstants.Kind.UNITS_SPEED)
                    == VehicleServiceConstants.SpeedUnitWlId.MPH) {

                    optionsList = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
                    sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23),
                        optionsList, getWorkingCondition()));

                } else if (getStatus(VsmServiceInterfaceConstants.Kind.UNITS_SPEED)
                    == VehicleServiceConstants.SpeedUnitWlId.KPH) {

                    optionsList = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
                    sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23),
                        optionsList, getWorkingCondition()));

                } else {
                //// invalid value
                }

            } else if (FeatureSetServiceManager.getInstance().getVsmIntFeature(
                VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_WL23)
                == VehicleServiceConstants.NON_NAFTA) {
                if (getStatus(VsmServiceInterfaceConstants.Kind.UNITS_SPEED)
                    == VehicleServiceConstants.SpeedUnitWlId.MPH) {

                    optionsList = new int[]{0, 1, 2, 3, 4, 5};
                    sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23),
                        optionsList, getWorkingCondition()));

                } else if (getStatus(VsmServiceInterfaceConstants.Kind.UNITS_SPEED)
                    == VehicleServiceConstants.SpeedUnitWlId.KPH) {

                    optionsList = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
                    sdSettingsDetailListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23),
                        optionsList, getWorkingCondition()));

                } else {
                //// invalid value
                }
            } else {
            //// invalid value
            }
            mSdSettingsDetailListItems = sdSettingsDetailListItems;

        }

        mSdSettingsDetailListItems = sdSettingsDetailListItems;

        TraceLog.exitLog();
        ArrayList<SettingsListItem> sdSettingItem;
        if (mSdSettingsDetailListItems != null) {
            sdSettingItem = (ArrayList<SettingsListItem>) mSdSettingsDetailListItems.clone();
        } else {
            sdSettingItem = null;
        }
        return sdSettingItem;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Mirrors and wipers Settings list item list.
     */
    private ArrayList<SettingsListItem> getMirrorAndWiperSettings() {
        TraceLog.entryLog();
        int[] optionsList = null;
        ArrayList<SettingsListItem> mirrorWiperDetailListItems = new ArrayList<>();
        int screenSize = VsmServiceManager.getInstance().screenSize();


        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE)) {
            mirrorWiperDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                VsmServiceInterfaceConstants.Kind.MIRRORS,
                getStatus(VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE),
                null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD)) {
            mirrorWiperDetailListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                VsmServiceInterfaceConstants.Kind.MIRRORS,
                getStatus(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD),
                null, getWorkingCondition()));

        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS)) {
            if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RU) {
                mirrorWiperDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                    VsmServiceInterfaceConstants.Kind.MIRRORS,
                    getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS),
                    null, getKeySenseReduntedSettingsWorkingCondition()));
            } else {
                mirrorWiperDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                    VsmServiceInterfaceConstants.Kind.MIRRORS,
                    getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS),
                    null, getWorkingCondition()));
            }
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR)) {
            if ((mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.B_UV
                || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.FASTBACK)) {
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    optionsList = null;
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_OFF,
                        VsmServiceInterfaceConstants.RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_AUTO_1,
                        VsmServiceInterfaceConstants.RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_AUTO_2,
                    };
                }
            } else {
                optionsList = new int[]{};
            }
            if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RU) {
                mirrorWiperDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                    VsmServiceInterfaceConstants.Kind.MIRRORS,
                    getStatus(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR),
                    optionsList, getKeySenseReduntedSettingsWorkingCondition()));
            } else {
                mirrorWiperDetailListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                    VsmServiceInterfaceConstants.Kind.MIRRORS,
                    getStatus(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR),
                    optionsList, getWorkingCondition()));
            }
        }

        mMirrorWiperDetailListItems = mirrorWiperDetailListItems;

        TraceLog.exitLog();
        return mirrorWiperDetailListItems;
    }


    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Light Settings list item list.
     */
    public ArrayList<SettingsListItem> getLightSettings() {
        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> lightDetailListItems = new ArrayList<>();

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING)) {

            if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE) {
                optionsList = new int[]{1, 2, 3, 4, 5, 6};
            } else {
                optionsList = new int[]{1, 2, 3, 4, 5, 6, 7};
            }
            int interiorAmbientValue = getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING)
                + VsmServiceConstants.INITIAL_VALUE_ONE;
            SettingsListItem ambient = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                interiorAmbientValue, optionsList, getWorkingCondition());
            ambient.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_INTERIOR_AMBIENT_LIGHTING);
            lightDetailListItems.add(ambient);
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY)) {
            int headLightSensitivityLevel =
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY);

            if (headLightSensitivityLevel == VsmServiceInterfaceConstants.ExternalLightSensorLevel
                .LEVEL_0) {
                headLightSensitivityLevel = VsmServiceInterfaceConstants.HeadLightSensitivityLevel.LEVEL_0;
            } else if (headLightSensitivityLevel == VsmServiceInterfaceConstants
                .ExternalLightSensorLevel.LEVEL_1) {
                headLightSensitivityLevel = VsmServiceInterfaceConstants.HeadLightSensitivityLevel.LEVEL_1;
            } else if (headLightSensitivityLevel == VsmServiceInterfaceConstants
                .ExternalLightSensorLevel.LEVEL_2) {
                headLightSensitivityLevel = VsmServiceInterfaceConstants.HeadLightSensitivityLevel.LEVEL_2;
            } else if (headLightSensitivityLevel == VsmServiceInterfaceConstants
                .ExternalLightSensorLevel.LEVEL_3) {
                headLightSensitivityLevel = VsmServiceInterfaceConstants.HeadLightSensitivityLevel.LEVEL_3;
            } else {
                TraceLog.log(VsmServiceConstants.TAG, "Invalid Head Light Sensitivity Level");
                mLoggerInstance.info(VehicleServiceLogId.INVALID_HEADLIGHT_SENSITIVITY_LEVEL);
            }

            optionsList = new int[]{1, 2, 3};
            SettingsListItem headlightSen = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                VsmServiceInterfaceConstants.Kind.LIGHTS, headLightSensitivityLevel,
                optionsList, getWorkingCondition());
            headlightSen.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_HEADLIGHT_SENSITIVITY);
            lightDetailListItems.add(headlightSen);
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)) {
            optionsList = new int[]{0, 30, 60, 90};
            int[] unit = new int[]{VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
            };
            SettingsListItem headlightOffDelay = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY), optionsList,
                getWorkingCondition());
            headlightOffDelay.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_HEADLIGHT_OFF_DELAY);
            headlightOffDelay.setSettingUnit(unit);
            lightDetailListItems.add(headlightOffDelay);
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS)) {
            int greetingLightStatus =
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS);

            if (greetingLightStatus == VsmServiceInterfaceConstants.ToggleSelection.CHECKED) {
                greetingLightStatus = VsmServiceInterfaceConstants.ToggleSelection.NOT_CHECKED;
            } else {
                greetingLightStatus = VsmServiceInterfaceConstants.ToggleSelection.CHECKED;
            }
            optionsList = null;
            if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.BEV
                || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {
                optionsList = new int[]{0, 30, 60, 90};
                int[] unit = new int[]{VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                    VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                    VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                    VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                };
                SettingsListItem greeenLight = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL,
                    VsmServiceInterfaceConstants.Kind.LIGHTS, getStatus(VsmServiceInterfaceConstants
                    .Kind.LIGHT_GREETING_LIGHTS_LEVEL), optionsList, getWorkingCondition());
                greeenLight.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                    .LIGHT_GREETING_LIGHTS);
                greeenLight.setSettingUnit(unit);
                lightDetailListItems.add(greeenLight);
            } else {
                SettingsListItem greeenLight = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS,
                    VsmServiceInterfaceConstants.Kind.LIGHTS, greetingLightStatus,
                    null, getWorkingCondition());
                greeenLight.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                    .LIGHT_GREETING_LIGHTS);
                lightDetailListItems.add(greeenLight);
            }

        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable((VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS))) {
            SettingsListItem autoDim = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS),
                null, getKeySenseReduntedSettingsWorkingCondition());
            autoDim.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex.LIGHT_AUTO_DIM_HIGH_BEAMS);
            lightDetailListItems.add(autoDim);
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable((VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS))) {
            SettingsListItem adaptiveFrontLights = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS),
                null, getWorkingCondition());
            adaptiveFrontLights.setSettingIndex(
                VsmServiceInterfaceConstants.LightListIndex.LIGHT_ADAPTIVE_FRONT_LIGHTS);
            lightDetailListItems.add(adaptiveFrontLights);
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable((VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS))) {
            int dayRunningLightStatus = getStatus(VsmServiceInterfaceConstants.Kind
                .LIGHT_DAYTIME_RUNNING_LIGHTS);

            if (dayRunningLightStatus == VsmServiceInterfaceConstants.ToggleSelection.CHECKED) {
                dayRunningLightStatus = VsmServiceInterfaceConstants.ToggleSelection.NOT_CHECKED;
            } else {
                dayRunningLightStatus = VsmServiceInterfaceConstants.ToggleSelection.CHECKED;
            }
            SettingsListItem dayTimeRun = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHTS, dayRunningLightStatus,
                null, getKeySenseReduntedSettingsWorkingCondition());
            dayTimeRun.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_DAYTIME_RUNNING_LIGHTS);
            lightDetailListItems.add(dayTimeRun);
        }

        optionsList = null;

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS)) {
            int corneringLightStatus =
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS);

            if (corneringLightStatus == VsmServiceInterfaceConstants.ToggleSelection.CHECKED) {
                corneringLightStatus = VsmServiceInterfaceConstants.ToggleSelection.NOT_CHECKED;
            } else {
                corneringLightStatus = VsmServiceInterfaceConstants.ToggleSelection.CHECKED;
            }

            SettingsListItem corneringLight = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHTS, corneringLightStatus, optionsList,
                getWorkingCondition());
            corneringLight.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_CORNERING_LIGHTS);
            lightDetailListItems.add(corneringLight);
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH)) {
            optionsList = new int[]{0, 30, 60, 90};
            int[] unit = new int[]{VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
            };
            SettingsListItem headlightIllumination = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH),
                optionsList, getWorkingCondition());
            headlightIllumination.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH);
            headlightIllumination.setSettingUnit(unit);
            lightDetailListItems.add(headlightIllumination);
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS)) {
            SettingsListItem headlightWiper = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS),
                null, getKeySenseReduntedSettingsWorkingCondition());
            headlightWiper.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_HEADLIGHTS_WITH_WIPERS);
            lightDetailListItems.add(headlightWiper);
        }


        if (isFeatureAvailable(Kind.LIGHT_STEERING_DIRECTED_LIGHTS)) {
            SettingsListItem steeringLight = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_STEERING_DIRECTED_LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_STEERING_DIRECTED_LIGHTS),
                null, getWorkingCondition());
            steeringLight.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_STEERING_DIRECTED_LIGHTS);
            lightDetailListItems.add(steeringLight);
        }

        if (isFeatureAvailable(Kind.LIGHT_HEADLIGHT_DIP)) {
            SettingsListItem steeringLight = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP),
                null, getWorkingCondition());
            steeringLight.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_HEADLIGHT_DIP);
            lightDetailListItems.add(steeringLight);
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR)) {
            SettingsListItem flashLight = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                getStatus(VsmServiceInterfaceConstants.Kind
                    .LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR),
                null, getWorkingCondition());
            flashLight.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR);
            lightDetailListItems.add(flashLight);
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(Kind
                .LIGHT_REAR_GUIDANCE_CARGO_LIGHTS)) {
            SettingsListItem cargoLight = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS),
                null, getWorkingCondition());
            cargoLight.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_REAR_GUIDANCE_CARGO_LIGHTS);
            lightDetailListItems.add(cargoLight);

        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING)) {
            SettingsListItem interiorLight = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING),
                null, getWorkingCondition());
            interiorLight.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_INTERIOR_ACCENT_LIGHTING);
            lightDetailListItems.add(interiorLight);
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)) {
            SettingsListItem flashLight = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK),
                null, getWorkingCondition());
            flashLight.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                .LIGHT_FLASH_LIGHTS_WITH_LOCK);
            lightDetailListItems.add(flashLight);
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(Kind.LIGHT_SIGNATURE_LIGHTING)) {
            SettingsListItem signatureLighting = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING,
                    VsmServiceInterfaceConstants.Kind.LIGHTS,
                    getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING),
                    null, getWorkingCondition());
            signatureLighting.setSettingIndex(VsmServiceInterfaceConstants.LightListIndex
                    .LIGHT_SIGNATURE_LIGHTING);
            lightDetailListItems.add(signatureLighting);

        }

        TraceLog.exitLog();
        return lightDetailListItems;
    }


    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Brake Settings list item list.
     */
    private ArrayList<SettingsListItem> getBrakeSettings() {
        TraceLog.entryLog();

        ArrayList<SettingsListItem> brakesListItems = new ArrayList<>();

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO)) {
            brakesListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO,
                VsmServiceInterfaceConstants.Kind.BRAKES,
                getStatus(VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO), null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE)) {

            int autoParkBrakeStatus =
                getStatus(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE);

            if (autoParkBrakeStatus == VsmServiceInterfaceConstants.ToggleSelection.CHECKED) {
                autoParkBrakeStatus = VsmServiceInterfaceConstants.ToggleSelection.NOT_CHECKED;
            } else {
                autoParkBrakeStatus = VsmServiceInterfaceConstants.ToggleSelection.CHECKED;
            }
            brakesListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                VsmServiceInterfaceConstants.Kind.BRAKES,
                autoParkBrakeStatus, null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants
            .Kind.BRAKES_BRAKE_SERVICE)) {
            boolean workingCondition;
            int vehicleModel = getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
            if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                    || mUtil.isDT25()) {
                workingCondition = getEpbWorkingCondition();
            } else {
                workingCondition = getWorkingCondition();
            }
            SettingsListItem settingsListItem = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE,
                VsmServiceInterfaceConstants.Kind.BRAKES,
                getStatus(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS),
                null, workingCondition);
            settingsListItem.setRestrictionStatus(getStatus(
                VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3));

            brakesListItems.add(settingsListItem);
        }

        mBrakesListItems = brakesListItems;

        TraceLog.exitLog();
        return brakesListItems;
    }

    /**
     * @brief Method to get Aux switch Settings list item list.
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     */
    private ArrayList<SettingsListItem> getAuxSwitchSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> auxSwitchListItems = new ArrayList<>();
        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_ONE,
                VsmServiceInterfaceConstants.Kind.AUX_SWITCHES,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_ONE),
                null, getWorkingCondition()));
        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_TWO,
                VsmServiceInterfaceConstants.Kind.AUX_SWITCHES,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_TWO),
                null, getWorkingCondition()));
        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_THREE,
                VsmServiceInterfaceConstants.Kind.AUX_SWITCHES,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_THREE),
                null, getWorkingCondition()));
        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_FOUR,
                VsmServiceInterfaceConstants.Kind.AUX_SWITCHES,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_FOUR),
                null, getWorkingCondition()));
        if (FeatureSetServiceManager.getInstance()
                .getAuxFeatureValue()
                == VsmServiceInterfaceConstants.AuxSwitchTypeFeature.TYPE2) {
            auxSwitchListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.AUX_FIVE,
                    VsmServiceInterfaceConstants.Kind.AUX_SWITCHES,
                    getStatus(VsmServiceInterfaceConstants.Kind.AUX_FIVE),
                    null, getWorkingCondition()));
            auxSwitchListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.AUX_SIX,
                    VsmServiceInterfaceConstants.Kind.AUX_SWITCHES,
                    getStatus(VsmServiceInterfaceConstants.Kind.AUX_SIX),
                    null, getWorkingCondition()));
        }
        TraceLog.exitLog();
        return auxSwitchListItems;
    }

    /**
     * @brief Method to get aux one Settings list items.
     * @return ArrayList<SettingsListItem> : auxSwitchListItems- Available item list </SettingsListItem>
     */
    private ArrayList<SettingsListItem> getAuxOneSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> auxSwitchListItems = new ArrayList<>();
        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchType.MOMENTARY,
            VsmServiceInterfaceConstants.AuxSwitchType.LATCHING,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE,
                VsmServiceInterfaceConstants.Kind.AUX_ONE,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE),
                optionsList, getWorkingCondition()));

        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.IGNITION,
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.BATTERY,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE,
                VsmServiceInterfaceConstants.Kind.AUX_ONE,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE),
                optionsList, getWorkingCondition()));

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE,
                VsmServiceInterfaceConstants.Kind.AUX_ONE,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE),
                null, getRecallLastStateWorkingCondition(VsmServiceInterfaceConstants.Kind.AUX_ONE)));

        TraceLog.exitLog();
        return auxSwitchListItems;
    }

    /**
     * @brief Method to get aux two Settings list items.
     * @return ArrayList<SettingsListItem> : auxSwitchListItems- Available item list </SettingsListItem>
     */
    private ArrayList<SettingsListItem> getAuxTwoSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> auxSwitchListItems = new ArrayList<>();
        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchType.MOMENTARY,
            VsmServiceInterfaceConstants.AuxSwitchType.LATCHING,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE,
                VsmServiceInterfaceConstants.Kind.AUX_TWO,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE),
                optionsList, getWorkingCondition()));

        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.IGNITION,
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.BATTERY,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE,
                VsmServiceInterfaceConstants.Kind.AUX_TWO,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE),
                optionsList, getWorkingCondition()));

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                VsmServiceInterfaceConstants.Kind.AUX_TWO,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE),
                null, getRecallLastStateWorkingCondition(VsmServiceInterfaceConstants.Kind.AUX_TWO)));

        TraceLog.exitLog();
        return auxSwitchListItems;
    }

    /**
     * @brief Method to get aux three Settings list items.
     * @return ArrayList<SettingsListItem> : auxSwitchListItems- Available item list </SettingsListItem>
     */
    private ArrayList<SettingsListItem> getAuxThreeSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> auxSwitchListItems = new ArrayList<>();
        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchType.MOMENTARY,
            VsmServiceInterfaceConstants.AuxSwitchType.LATCHING,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE,
                VsmServiceInterfaceConstants.Kind.AUX_THREE,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE),
                optionsList, getWorkingCondition()));

        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.IGNITION,
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.BATTERY,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE,
                VsmServiceInterfaceConstants.Kind.AUX_THREE,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE),
                optionsList, getWorkingCondition()));

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                VsmServiceInterfaceConstants.Kind.AUX_THREE,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE),
                null, getRecallLastStateWorkingCondition(VsmServiceInterfaceConstants.Kind.AUX_THREE)));

        TraceLog.exitLog();
        return auxSwitchListItems;
    }

    /**
     * @brief Method to get aux four Settings list items.
     * @return ArrayList<SettingsListItem> : auxSwitchListItems- Available item list </SettingsListItem>
     */
    private ArrayList<SettingsListItem> getAuxFourSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> auxSwitchListItems = new ArrayList<>();
        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchType.MOMENTARY,
            VsmServiceInterfaceConstants.AuxSwitchType.LATCHING,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE,
                VsmServiceInterfaceConstants.Kind.AUX_FOUR,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE),
                optionsList, getWorkingCondition()));

        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.IGNITION,
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.BATTERY,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE,
                VsmServiceInterfaceConstants.Kind.AUX_FOUR,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE),
                optionsList, getWorkingCondition()));

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                VsmServiceInterfaceConstants.Kind.AUX_FOUR,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE),
                null, getRecallLastStateWorkingCondition(VsmServiceInterfaceConstants.Kind.AUX_FOUR)));

        TraceLog.exitLog();
        return auxSwitchListItems;
    }

    /**
     * @brief Method to get aux five Settings list items.
     * @return ArrayList<SettingsListItem> : auxSwitchListItems- Available item list </SettingsListItem>
     */
    private ArrayList<SettingsListItem> getAuxFiveSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> auxSwitchListItems = new ArrayList<>();
        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchType.MOMENTARY,
            VsmServiceInterfaceConstants.AuxSwitchType.LATCHING,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE,
                VsmServiceInterfaceConstants.Kind.AUX_FIVE,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE),
                optionsList, getWorkingCondition()));

        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.IGNITION,
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.BATTERY,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE,
                VsmServiceInterfaceConstants.Kind.AUX_FIVE,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE),
                optionsList, getWorkingCondition()));

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE,
                VsmServiceInterfaceConstants.Kind.AUX_FIVE,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE),
                null, getRecallLastStateWorkingCondition(VsmServiceInterfaceConstants.Kind.AUX_FIVE)));

        TraceLog.exitLog();
        return auxSwitchListItems;
    }

    /**
     * @brief Method to get aux six Settings list items.
     * @return ArrayList<SettingsListItem> : auxSwitchListItems- Available item list </SettingsListItem>
     */
    private ArrayList<SettingsListItem> getAuxSixSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        ArrayList<SettingsListItem> auxSwitchListItems = new ArrayList<>();
        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchType.MOMENTARY,
            VsmServiceInterfaceConstants.AuxSwitchType.LATCHING,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE,
                VsmServiceInterfaceConstants.Kind.AUX_SIX,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE),
                optionsList, getWorkingCondition()));

        optionsList = new int[]{
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.IGNITION,
            VsmServiceInterfaceConstants.AuxSwitchPowerSource.BATTERY,
        };

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE,
                VsmServiceInterfaceConstants.Kind.AUX_SIX,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE),
                optionsList, getWorkingCondition()));

        auxSwitchListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE,
                VsmServiceInterfaceConstants.Kind.AUX_SIX,
                getStatus(VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE),
                null, getRecallLastStateWorkingCondition(VsmServiceInterfaceConstants.Kind.AUX_SIX)));

        TraceLog.exitLog();
        return auxSwitchListItems;
    }


    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Doors and Locks Settings list item list.
     */
    private ArrayList<SettingsListItem> getDoorsAndLocksSettings() {
        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> dlDetailListItems = new ArrayList<>();

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS)) {
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(
                        VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS),
                    null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT)) {
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(
                        VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT),
                    null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)) {
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(
                        VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK),
                    null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR)) {
            dlDetailListItems.add(
                new SettingsListItem(
                    Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(
                        Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR),
                    null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK)) {
            int screenSize = VsmServiceManager.getInstance().screenSize();
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                optionsList = null;
            } else {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.DoorsAndLocks.SOUND_HORN_WITH_LOCK_SECOND_PRESS,
                    VsmServiceInterfaceConstants.DoorsAndLocks.SOUND_HORN_WITH_LOCK_FIRST_PRESS,
                    VsmServiceInterfaceConstants.DoorsAndLocks.SOUND_HORN_WITH_LOCK_SHL_OFF};
            }
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(
                        VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK),
                    optionsList, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)) {

            int soundHornRemoteStartStatus =
                getStatus(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START);

            if (soundHornRemoteStartStatus == VsmServiceInterfaceConstants.ToggleSelection.CHECKED) {
                soundHornRemoteStartStatus = VsmServiceInterfaceConstants.ToggleSelection.NOT_CHECKED;
            } else {
                soundHornRemoteStartStatus = VsmServiceInterfaceConstants.ToggleSelection.CHECKED;
            }

            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK, soundHornRemoteStartStatus,
                    null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK)) {
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK),
                    null, getWorkingCondition()));

        }
        if (isFeatureAvailable(Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS)) {
            optionsList = new int[]{
                VsmServiceInterfaceConstants.DoorsAndLocks.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_DRIVER_DOOR,
                VsmServiceInterfaceConstants.DoorsAndLocks.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_ALL_DOORS,
            };
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(VsmServiceInterfaceConstants.Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS),
                    optionsList, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE)) {
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE),
                    null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR)) {
            dlDetailListItems.add(
                new SettingsListItem(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR),
                    null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT)) {
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT),
                    null, getWorkingCondition()));
        }

        if (isFeatureAvailable(Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR)) {
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR),
                    null, getWorkingCondition()));
        }


        if (isFeatureAvailable(Kind.DOORS_PASSIVE_ENTRY_UNLOCK)) {
            optionsList = new int[]{
                VsmServiceInterfaceConstants.DoorsAndLocks.PASSIVE_ENTRY_UNLOCK_APPROACH_DOOR,
                VsmServiceInterfaceConstants.DoorsAndLocks.PASSIVE_ENTRY_UNLOCK_FRONT_DOORS,
            };
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK),
                    optionsList, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE)) {
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE),
                    null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT)) {
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT),
                    null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY)) {
            // Commenting code as it is not applicable for DT25
            /*int passiveEntryType = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_PASSIVE_ENTRY_TYPES);

            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "getStatus passiveEntryType " + passiveEntryType);

            if (passiveEntryType == VehicleServiceConstants.DEFAULT_SETTING_VALUE_FALSE) { */
            int passiveEntryStatus =
                    getStatus(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY);

            if (passiveEntryStatus == VsmServiceInterfaceConstants.ToggleSelection.CHECKED) {
                passiveEntryStatus = VsmServiceInterfaceConstants.ToggleSelection.NOT_CHECKED;
            } else {
                passiveEntryStatus = VsmServiceInterfaceConstants.ToggleSelection.CHECKED;
            }

            dlDetailListItems.add(
                    new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                            VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK, passiveEntryStatus,
                            null, getWorkingCondition()));

            // Commenting code as it is not applicable for DT25
            /* } else if (passiveEntryType == VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE) {

                int screenSize = VsmServiceManager.getInstance().screenSize();
                if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                    optionsList = null;
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.DoorsAndLocks.PASSIVE_ENTRY_SELECTION_OFF,
                        VsmServiceInterfaceConstants.DoorsAndLocks.PASSIVE_ENTRY_SELECTION_APPROACH_DOOR,
                        VsmServiceInterfaceConstants.DoorsAndLocks.PASSIVE_ENTRY_SELECTION_ALL_DOORS,
                    };
                }
                dlDetailListItems.add(
                    new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
                        VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                        getStatus(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION),
                        optionsList, getWorkingCondition()));
            } else {
                TraceLog.log(Log.INFO, "passiveEntryType", "value : " + passiveEntryType);
            }*/
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK)) {
            int screenSize = VsmServiceManager.getInstance().screenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                optionsList = null;
            } else {

                optionsList = new int[]{
                    VsmServiceInterfaceConstants.DoorsAndLocks.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_DRIVER_DOOR,
                    VsmServiceInterfaceConstants.DoorsAndLocks.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_ALL_DOORS,
                };
            }
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK),
                    optionsList, getWorkingCondition()));
        }

        if (isFeatureAvailable(VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE) && FeatureSetServiceManager
            .getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE)) {
            optionsList = new int[]{40, 60, 80};
            dlDetailListItems.add(
                new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE,
                    VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    getStatus(VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE),
                    optionsList, getWorkingCondition()));
        }

        mDlDetailListItems = dlDetailListItems;

        TraceLog.exitLog();
        return dlDetailListItems;
    }


    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Key Off Options Settings list item list.
     */
    public ArrayList<SettingsListItem> getKeyOffOptionsSettings() {
        TraceLog.entryLog();


        ArrayList<SettingsListItem> keyOffOptionsListItems = new ArrayList<>();

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_EASY_EXIT_SEAT)) {
            keyOffOptionsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                getStatus(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D),
                null, getWorkingCondition(), VsmServiceInterfaceConstants.KeyOffOptionsListIndex
                .KEY_OFF_OPTIONS_EASY_EXIT_SEAT));
        }
        if (isFeatureAvailable(Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY)) {
            keyOffOptionsListItems.add(getSettingListItemWithUnit(
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY,
                VsmServiceInterfaceConstants.KeyOffOptionsListIndex
                    .KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY));
        }

        if (isFeatureAvailable(Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY)) {
            keyOffOptionsListItems.add(getSettingListItemWithUnit(
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY,
                VsmServiceInterfaceConstants.KeyOffOptionsListIndex
                    .KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY));
        }
        int[] optionsList = new int[]{0, 30, 60, 90};
        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)) {

            int[] unit = new int[]{VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
            };
            SettingsListItem settingsListItem = new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                    VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                    getStatus(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY),
                    optionsList, getWorkingCondition());
            settingsListItem.setSettingUnit(unit);
            settingsListItem.setSettingIndex(VsmServiceInterfaceConstants.KeyOffOptionsListIndex
                    .KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY);
            keyOffOptionsListItems.add(settingsListItem);
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION)) {
            keyOffOptionsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION),
                null, getWorkingCondition(), VsmServiceInterfaceConstants.KeyOffOptionsListIndex
                .KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION));
        }
        if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)) {
            keyOffOptionsListItems.add(getSettingListItemWithUnit(
                    VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                    VsmServiceInterfaceConstants.KeyOffOptionsListIndex
                            .KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY));
        }
        if (isFeatureAvailable(Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY)) {

            int switchOffTimeValue = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_SWITCH_OFF_TIME);
            int propertyId = VsmServiceConstants.DEFAULT_INT_VALUE;
            switch (switchOffTimeValue) {
                case VsmServiceInterfaceConstants.SwitchOffTimeProxi.TWENTY_MIN:
                    propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_TWENTY_MIN;
                    break;
                case VsmServiceInterfaceConstants.SwitchOffTimeProxi.SIXTY_MIN:
                    propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_SIXTY_MIN;
                    break;
                case VsmServiceInterfaceConstants.SwitchOffTimeProxi.ONE_EIGHTY_MIN:
                    propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_ONE_EIGHTY_MIN;
                    break;
                default:
                    break;
            }
            optionsList = new int[]{
                propertyId,
                VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_ZERO_MIN,
            };

            keyOffOptionsListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                    VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                    getStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.KeyOffOptionsListIndex
                    .KEY_OFF_OPTIONS_RADIO_OFF_DELAY));

        }
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB)) {
            keyOffOptionsListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                getStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB),
                null, getWorkingCondition(), VsmServiceInterfaceConstants.KeyOffOptionsListIndex
                .KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB));
        }

        mKeyOffOptionsListItems = keyOffOptionsListItems;

        TraceLog.exitLog();
        return keyOffOptionsListItems;

    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Suspension Settings list item list.
     */
    public ArrayList<SettingsListItem> getSuspensionSettings() {
        TraceLog.entryLog();
        int[] optionsList;
        int screenSize = VsmServiceManager.getInstance().screenSize();
        ArrayList<SettingsListItem> suspensionListItems = new ArrayList<>();

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(Kind.SUSPENSION_SOUND_HORN_WITH_LOWER)) {
            suspensionListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER),
                null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER)) {
            suspensionListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER),
                null, getWorkingCondition()));
        }


        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES)) {

            optionsList = new int[]{
                VsmServiceInterfaceConstants.Suspension.DISPLAY_SUSPENSION_MESSAGES_WARNING,
                VsmServiceInterfaceConstants.Suspension.DISPLAY_SUSPENSION_MESSAGES_ALL};
            suspensionListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES),
                optionsList, getWorkingCondition()));
        }


        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(Kind.SUSPENSION_AERO_MODE)) {
            suspensionListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE,
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE),
                null, getWorkingCondition()));
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION)) {

            suspensionListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION),
                null, getWorkingCondition()));
        }


        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE)) {

            suspensionListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE),
                null, getWorkingCondition()));

        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE)) {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                optionsList = null;
            } else {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.Suspension.AUXILIARY_MODE_OFF,
                    VsmServiceInterfaceConstants.Suspension.AUXILIARY_MODE_TRANSPORT_MODE,
                    VsmServiceInterfaceConstants.Suspension.AUXILIARY_MODE_WHEEL_ALIGNMENT};
            }
            suspensionListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE),
                optionsList, getWorkingCondition()));

        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE)) {

            suspensionListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE,
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE),
                null, getWorkingCondition()));

        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT)) {

            suspensionListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT,
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT),
                null, getWorkingCondition()));

        }
        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT)) {
            optionsList = new int[]{
                VsmServiceInterfaceConstants.Suspension.RIDE_HEIGHT_AERO,
                VsmServiceInterfaceConstants.Suspension.RIDE_HEIGHT_NORMAL};
            suspensionListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT,
                    VsmServiceInterfaceConstants.Kind.SUSPENSION,
                    getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT),
                    optionsList, getWorkingCondition()));

        }

        mSuspensionListItems = suspensionListItems;

        TraceLog.exitLog();
        return suspensionListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get dna message Settings list item list.
     */
    public ArrayList<SettingsListItem> getDnaMessageSettings() {
        TraceLog.entryLog();

        ArrayList<SettingsListItem> dnaMessageListItems = new ArrayList<>();

        if (isFeatureAvailable(Kind.DNA_MESSAGE)) {
            dnaMessageListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.DNA_MESSAGE,
                VsmServiceInterfaceConstants.Kind.DNA_MESSAGE_MAIN,
                getStatus(VsmServiceInterfaceConstants.Kind.DNA_MESSAGE),
                null, getWorkingCondition()));
        }

        mDnaMessageListItems = dnaMessageListItems;

        TraceLog.exitLog();
        return dnaMessageListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : availableListItems- Available item list </SettingsListItem>
     * @brief Method to get Accessibility Settings list item list.
     */
    public ArrayList<SettingsListItem> getAccessibilitySettings() {
        TraceLog.entryLog();

        ArrayList<SettingsListItem> accessibilityListItems = new ArrayList<>();

        if (isFeatureAvailable(Kind.VIDEO_BUTTON_PLAYBACK)) {
            accessibilityListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.VIDEO_BUTTON_PLAYBACK,
                VsmServiceInterfaceConstants.Kind.ACCESSIBILITY_SETTINGS,
                getStatus(VsmServiceInterfaceConstants.Kind.VIDEO_BUTTON_PLAYBACK),
                    null, getWorkingCondition()));
        }

        mAccessibilityListItems = accessibilityListItems;
        TraceLog.exitLog();
        return accessibilityListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Automatic Emergency Breaking Settings list item list.
     */
    private ArrayList<SettingsListItem> getAutomaticEmergencyBreakingSettings() {
        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> automaticEmergencyBreakingListItems = new ArrayList<>();


        if (mUtil.isPNetArchitecture()) {

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                Kind.KEYSENSE_FORWARD_COLLISION_WARNING)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_ONLY_WARNING,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_WARNING_PLUS_ACTIVE_BRAKING,
                };
                automaticEmergencyBreakingListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
                    getStatus(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING),
                    optionsList, getKeySenseSpeedIncreaseWorkingCondition()));

            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY)) {

                optionsList = new int[]{
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_NEAR,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_FAR,
                };
                automaticEmergencyBreakingListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                    VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .KEYSENSE_FORWARD_COLLISION_SENSITIVITY), null, getKeySenseSpeedIncreaseWorkingCondition()));
            }

        } else {

            if (isFeatureAvailable(Kind.AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING)) {
                automaticEmergencyBreakingListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING), null, getWorkingCondition()));

            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING)) {
                TraceLog.log(Log.INFO, "VEICLE MODEL" + mUtil.getVehicleModel(), "MARKET AREA"
                    + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA));
                if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                    && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)
                    != VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA) {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.ForwardCollisionWarning.OFF,
                        VsmServiceInterfaceConstants.ForwardCollisionWarning.WARNING_AND_BRAKE,
                    };
                } else if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                    || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                    || mUtil.isDT25()
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)
                    == VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA) {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.ForwardCollisionWarning.OFF,
                        VsmServiceInterfaceConstants.ForwardCollisionWarning.ONLY_WARNING,
                        VsmServiceInterfaceConstants.ForwardCollisionWarning.WARNING_AND_BRAKE,
                    };
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.ForwardCollisionWarning.OFF,
                        VsmServiceInterfaceConstants.ForwardCollisionWarning.ONLY_BRAKE,
                        VsmServiceInterfaceConstants.ForwardCollisionWarning.WARNING_AND_BRAKE,
                    };
                }

                automaticEmergencyBreakingListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING),
                    optionsList, getWorkingCondition()));

            }
            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                Kind.FORWARD_COLLISION_SENSITIVITY)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_NEAR,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_FAR,
                };
                automaticEmergencyBreakingListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_SENSITIVITY), optionsList, getWorkingCondition()));
            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.PedestrianEmgBreaking.WARNING_AND_BRAKE,
                    VsmServiceInterfaceConstants.PedestrianEmgBreaking.OFF};
                automaticEmergencyBreakingListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .PEDESTRIAN_EMERGENCY_BREAKING));
            }

        }
        TraceLog.exitLog();
        return automaticEmergencyBreakingListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Automatic Emergency Breaking Settings list item list.
     */
    private ArrayList<SettingsListItem> getAutomaticEmergencyBreakingSettingsForSafety() {
        TraceLog.entryLog();

        int[] optionsList;
        ArrayList<SettingsListItem> automaticEmergencyBreakingListItemssd = new ArrayList<>();
        int screenSize = VsmServiceManager.getInstance().screenSize();
        if (mUtil.isPNetArchitecture()) {

            TraceLog.log("AEBSettingsForSafety", "FORWARD_COLLISION_WARNING"
                + FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                Kind.FORWARD_COLLISION_WARNING));

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                Kind.FORWARD_COLLISION_WARNING)) {
                int marketArea = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA);
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    " getAutomaticEmergencyBreakingSettingsForSafety" + mUtil.getVehicleModel()
                        + "MARKET AREA" + marketArea);
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.ForwardCollisionWarning.OFF,
                    VsmServiceInterfaceConstants.ForwardCollisionWarning.ONLY_WARNING,
                    VsmServiceInterfaceConstants.ForwardCollisionWarning.WARNING_AND_BRAKE,
                };

                automaticEmergencyBreakingListItemssd.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    getStatus(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING),
                    null, getKeySenseReduntedSettingsWorkingCondition()));


            }
            TraceLog.log("AutomaticEmergencyBreakingSettingsForSafety",
                "FORWARD_COLLISION_SENSITIVITY"
                    + FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                    Kind.FORWARD_COLLISION_SENSITIVITY));

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                Kind.FORWARD_COLLISION_SENSITIVITY)) {

                optionsList = new int[]{
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_NEAR,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_FAR,
                };
                automaticEmergencyBreakingListItemssd.add(new SettingsListItem(
                    Kind.FORWARD_COLLISION_SENSITIVITY,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_SENSITIVITY),
                    null, getKeySenseReduntedSettingsWorkingCondition()));
            }

            TraceLog.log("AutomaticEmergencyBreakingSettingsForSafety", "PED_EM_BREAK_WARN_ACT"
                + FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT));

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.PedestrianEmgBreaking.WARNING_AND_BRAKE,
                    VsmServiceInterfaceConstants.PedestrianEmgBreaking.OFF};

                automaticEmergencyBreakingListItemssd.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT),
                    optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.SafetyListIndex
                    .PEDESTRIAN_EMERGENCY_BREAKING));
            }

        } else {
            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING)) {
                TraceLog.log(Log.INFO, "VEICLE MODEL" + mUtil.getVehicleModel(), "MARKET AREA"
                    + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA));
                if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                    && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)
                    != VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA) {
                    if (screenSize != CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.ForwardCollisionWarning.OFF,
                            VsmServiceInterfaceConstants.ForwardCollisionWarning.WARNING_AND_BRAKE,
                        };
                    }
                } else if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                    || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                    || mUtil.isDT25()
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)
                    == VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA) {
                    if (screenSize != CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.ForwardCollisionWarning.OFF,
                            VsmServiceInterfaceConstants.ForwardCollisionWarning.ONLY_WARNING,
                            VsmServiceInterfaceConstants.ForwardCollisionWarning.WARNING_AND_BRAKE,
                        };
                    }
                } else {
                    if (screenSize != CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.ForwardCollisionWarning.OFF,
                            VsmServiceInterfaceConstants.ForwardCollisionWarning.ONLY_BRAKE,
                            VsmServiceInterfaceConstants.ForwardCollisionWarning.WARNING_AND_BRAKE,
                        };
                    }
                }


                automaticEmergencyBreakingListItemssd.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    getStatus(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING),
                    optionsList, getWorkingCondition()));

                if (screenSize != CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    optionsList = null;
                } else {
                    optionsList = new int[]{VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_NEAR,
                        VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED,
                        VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_FAR,
                    };
                }
                automaticEmergencyBreakingListItemssd.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_SENSITIVITY), optionsList, getWorkingCondition()));

            }


            if (isFeatureAvailable(Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_NEAR,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED,
                    VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_FAR,
                };
                automaticEmergencyBreakingListItemssd.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING),
                    optionsList, getWorkingCondition()));
            }

            if (isFeatureAvailable(Kind.AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.ForwardCollisionwoHC2.FAR,
                    VsmServiceInterfaceConstants.ForwardCollisionwoHC2.MED,
                    VsmServiceInterfaceConstants.ForwardCollisionwoHC2.NEAR,
                };
                automaticEmergencyBreakingListItemssd.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind
                        .AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    getStatus(VsmServiceInterfaceConstants.Kind
                        .AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING),
                    optionsList, getWorkingCondition()));
            }

            if (isFeatureAvailable(Kind.SEAT_BELT_PULL)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.SeatBeltPull.OFF,
                    VsmServiceInterfaceConstants.SeatBeltPull.LESS_FIRM,
                    VsmServiceInterfaceConstants.SeatBeltPull.FIRM,
                };
                automaticEmergencyBreakingListItemssd.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.SEAT_BELT_PULL,
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SEAT_BELT_PULL), optionsList, getWorkingCondition()));
            }
            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
                VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.PedestrianEmgBreaking.WARNING_AND_BRAKE,
                    VsmServiceInterfaceConstants.PedestrianEmgBreaking.OFF};
                if ((mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                    || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.D_UV)
                    && getStatus(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING)
                    == CpuComServiceConstants.ForwardCollisionWarning.OFF) {
                    final SettingsListItem pebSettings = new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        VehicleServiceConstants.PedestrianEmgBreaking.OFF,
                        optionsList, false);
                    pebSettings.setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                    pebSettings.setSettingIndex(VsmServiceInterfaceConstants.SafetyListIndex
                        .PEDESTRIAN_EMERGENCY_BREAKING);
                    automaticEmergencyBreakingListItemssd.add(pebSettings);
                } else {
                    final SettingsListItem pebSettings = new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT),
                        optionsList, getWorkingCondition());
                    pebSettings.setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
                    pebSettings.setSettingIndex(VsmServiceInterfaceConstants.SafetyListIndex
                        .PEDESTRIAN_EMERGENCY_BREAKING);
                    automaticEmergencyBreakingListItemssd.add(pebSettings);
                }
            }

        }
        TraceLog.exitLog();
        return automaticEmergencyBreakingListItemssd;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Active Lane Settings list item list.
     */
    private ArrayList<SettingsListItem> getActiveLaneSettings() {
        TraceLog.entryLog();

        int[] optionsList;
        int screenSize = VsmServiceManager.getInstance().screenSize();
        ArrayList<SettingsListItem> activeLaneManagementListItems = new ArrayList<>();

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT)) {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                optionsList = null;
            } else {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.LaneManagement.VIBRATION,
                    VsmServiceInterfaceConstants.LaneManagement.STEERING_ASSIST,
                    VsmServiceInterfaceConstants.LaneManagement.VIBRATION_STEERING_ASSIST,
                };
            }
            activeLaneManagementListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                getStatus(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT), optionsList, getWorkingCondition()));
        }

        int laneSenseWarningValue = FeatureSetServiceManager.getInstance().getVsmIntFeature(
            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
        TraceLog.log(Log.INFO, "LANESENSITIVITY", "laneSensitivityWarningValue " + laneSenseWarningValue);
        if (laneSenseWarningValue > VehicleServiceConstants.INVALID_VALUE) {
            switch (laneSenseWarningValue) {
                case VsmServiceInterfaceConstants.HalfTorqueSensibility.LEVEL_THREE:
                    if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.LaneSenseWarningUnit.EARLY,
                            VsmServiceInterfaceConstants.LaneSenseWarningUnit.MED,
                            VsmServiceInterfaceConstants.LaneSenseWarningUnit.LATE,
                        };
                    }
                    activeLaneManagementListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_WARNING), optionsList, getWorkingCondition()));
                    break;
                case VsmServiceInterfaceConstants.HalfTorqueSensibility.LEVEL_TWO:
                    int getstatusValue = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
                    if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                            || mUtil.isDT25()) {
                        optionsList = null;
                        activeLaneManagementListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getStatus(VsmServiceInterfaceConstants.Kind
                                .SAFETY_LANE_SENSE_WARNING), optionsList, getWorkingCondition()));
                    } else {
                        if (getstatusValue == VsmServiceInterfaceConstants.SECOND_INDEX) {
                            getstatusValue = VsmServiceInterfaceConstants.SECOND_INDEX
                                - VsmServiceInterfaceConstants.FIRST_INDEX;
                        } else {
                            TraceLog.log(Log.INFO, "LaneSensitivityINDEX", ""
                                + "LaneSensitivityINDEXValue " + getstatusValue);
                        }
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.LaneSenseWarningUnit.EARLY,
                            VsmServiceInterfaceConstants.LaneSenseWarningUnit.LATE,
                        };
                        activeLaneManagementListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getstatusValue, optionsList, getWorkingCondition()));
                    }
                    break;
                default:
                    break;
            }
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH)) {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                optionsList = null;
            } else {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.LaneManagementStrength.LOW,
                    VsmServiceInterfaceConstants.LaneManagementStrength.MED,
                    VsmServiceInterfaceConstants.LaneManagementStrength.HIGH,
                };
            }
            activeLaneManagementListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind
                    .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                getStatus(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH), optionsList, getWorkingCondition()));
        }

        int laneSenseStrengthValue = FeatureSetServiceManager.getInstance().getVsmIntFeature(
            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH);
        TraceLog.log(Log.WARN, "ACTIVELANE", "SteeringAssistStrengthValue " + laneSenseStrengthValue);

        if (laneSenseStrengthValue > VehicleServiceConstants.INVALID_VALUE) {
            switch (laneSenseStrengthValue) {
                case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_THREE:
                    if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.LaneManagementStrength.LOW,
                            VsmServiceInterfaceConstants.LaneManagementStrength.MED,
                            VsmServiceInterfaceConstants.LaneManagementStrength.HIGH,
                        };
                    }
                    activeLaneManagementListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH),
                        optionsList, getWorkingCondition()));
                    break;
                case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_TWO:
                    int getstatusValue = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH);

                    if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                            || mUtil.isDT25()) {
                        optionsList = null;
                        activeLaneManagementListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH),
                            optionsList, getWorkingCondition()));
                    } else {
                        if (getstatusValue == VsmServiceInterfaceConstants.SECOND_INDEX) {
                            getstatusValue = VsmServiceInterfaceConstants.SECOND_INDEX
                                - VsmServiceInterfaceConstants.FIRST_INDEX;
                        } else {
                            TraceLog.log(Log.INFO, "STEERING_ASSIST_STRENGTH",
                                "STEERING_ASSIST_STRENGTH VALUE" + getstatusValue);
                        }
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.LaneManagementStrength.LOW,
                            VsmServiceInterfaceConstants.LaneManagementStrength.HIGH,
                        };
                        activeLaneManagementListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getstatusValue, optionsList, getWorkingCondition()));
                    }
                    break;
                default:
                    break;
            }
        }
        TraceLog.exitLog();
        return activeLaneManagementListItems;
    }

    /**
     * @param localeId : Locale Id.
     * @brief Method to get language ID corresponding to Locale.
     */
    public int getLanguageId(String localeId) {
        int language;
        if (mUtil.isPNetArchitecture()) {
            language = VsmServiceInterfaceConstants.LanguageId.ENGLISH_US;
        } else {
            language = VsmServiceInterfaceConstants.LanguageId.ENGLISH;
        }
        switch (localeId) {
            case VsmServiceInterfaceConstants.LocaleId.ITALIAN:
                language = VsmServiceInterfaceConstants.LanguageId.ITALIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.ENGLISH:
                if (!mUtil.isPNetArchitecture()) {
                    language = VsmServiceInterfaceConstants.LanguageId.ENGLISH;
                } else {
                    TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "getLanguageId_VALUE" + localeId);
                }
                break;
            case VsmServiceInterfaceConstants.LocaleId.ESPANOL:
                language = VsmServiceInterfaceConstants.LanguageId.ESPANOL;
                break;
            case VsmServiceInterfaceConstants.LocaleId.FRANCAIS:
                language = VsmServiceInterfaceConstants.LanguageId.FRANCAIS;
                break;
            case VsmServiceInterfaceConstants.LocaleId.PORTUGUES:
                language = VsmServiceInterfaceConstants.LanguageId.PORTUGUES;
                break;
            case VsmServiceInterfaceConstants.LocaleId.POLISH:
                language = VsmServiceInterfaceConstants.LanguageId.POLISH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.DUTCH:
                language = VsmServiceInterfaceConstants.LanguageId.DUTCH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.DEUTSCH:
                language = VsmServiceInterfaceConstants.LanguageId.DEUTSCH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.BRAZILIAN:
                language = VsmServiceInterfaceConstants.LanguageId.BRAZILIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.TURKISH:
                language = VsmServiceInterfaceConstants.LanguageId.TURKISH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.MEXICAN:
                language = VsmServiceInterfaceConstants.LanguageId.MEXICAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.ENGLISH_US:
                language = VsmServiceInterfaceConstants.LanguageId.ENGLISH_US;
                break;
            case VsmServiceInterfaceConstants.LocaleId.CANADIAN:
                language = VsmServiceInterfaceConstants.LanguageId.CANADIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.RUSSIAN:
                language = VsmServiceInterfaceConstants.LanguageId.RUSSIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.CHINESE:
                language = VsmServiceInterfaceConstants.LanguageId.CHINESE;
                break;
            case VsmServiceInterfaceConstants.LocaleId.JAPANESE:
                language = VsmServiceInterfaceConstants.LanguageId.JAPANESE;
                break;
            case VsmServiceInterfaceConstants.LocaleId.KOREAN:
                language = VsmServiceInterfaceConstants.LanguageId.KOREAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.ARABIC:
                language = VsmServiceInterfaceConstants.LanguageId.ARABIC;
                break;
            case VsmServiceInterfaceConstants.LocaleId.CZECH:
                language = VsmServiceInterfaceConstants.LanguageId.CZECH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.SLOVAK:
                language = VsmServiceInterfaceConstants.LanguageId.SLOVAK;
                break;
            case VsmServiceInterfaceConstants.LocaleId.HUNGARIAN:
                language = VsmServiceInterfaceConstants.LanguageId.HUNGARIAN;
                break;
            default:
                break;
        }
        return language;
    }

    /**
     * @param kind : Kind value.
     * @brief Method to get status of kind
     */
    private int getStatus(int kind) {
        TraceLog.entryLog();
        int value = VsmServiceInterfaceConstants.INVALID_VALUE;
        if (mPropertyValueMap != null && mPropertyValueMap.containsKey(kind)) {
            value = mPropertyValueMap.get(kind);
        } else if (kind == VsmServiceInterfaceConstants.Kind.WORKING_CONDITION) {
            value = mWorkingModeStatus;
        } else if (kind == VsmServiceInterfaceConstants.Kind.EPB_WORKING_CONDITION) {
            value = mEpbWorkingModeStatus;
        } else if (kind == Kind.POWER_LEVEL_WORKING_CONDITION) {
            value = mPowerLevelWorkingModeStatus;
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_GET_STATUS_INVALID_SETTING_ID);
        }
        TraceLog.exitLog();
        return value;
    }

    private boolean getWorkingCondition() {
        TraceLog.entryLog();
        boolean workingCondition = false;
        if (getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
            == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {
            workingCondition = true;
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "WORKING CONDITION, VALUE : " + workingCondition);
        }
        TraceLog.exitLog();
        return workingCondition;
    }


    /**
     * @return boolean Tire Pressure Working Condition
     * @brief Method to get Trailer Tire Pressure Working Condition
     */
    private boolean getTirePressureWorkingCondition() {
        TraceLog.entryLog();
        boolean tirePressureWorkingCondition = false;
        if (getStatus(Kind.VEHICLE_INFO_SPEED_VSO) < mUtil.getTrailerSpeedConst()
            && getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
            == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {
            tirePressureWorkingCondition = true;
        } else {
            tirePressureWorkingCondition = false;
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "TRAILER TIRE PRESSURE WORKING CONDITION : " + tirePressureWorkingCondition);
        }
        TraceLog.exitLog();
        return tirePressureWorkingCondition;
    }


    /**
     * @return boolean configuration status
     * @brief Method to get Trailer Tire Pressure configuration status
     */
    private boolean getTirePressureConfigStatus() {
        TraceLog.entryLog();
        boolean tirePressureConfigStatus = false;
        if (getStatus(Kind.TRAILER_TYRE_PRESSURE_CONFIGURED) == VehicleServiceConstants.INITIAL_VALUE_ONE
            && getStatus(Kind.TRAILER_TYRE_PRESSURE_NOT_CONFIGURED) != VehicleServiceConstants.INITIAL_VALUE_ONE
            && getStatus(Kind.VEHICLE_INFO_SPEED_VSO) < mUtil.getTrailerSpeedConst()
            && getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
            == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {
            tirePressureConfigStatus = true;
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "TRAILER TIRE PRESSURE ENABLE STATUS : " + tirePressureConfigStatus);
        }
        TraceLog.exitLog();
        return tirePressureConfigStatus;
    }

    /**
     * @return boolean Power level working condition
     * @brief Method to get working condition of Power Level
     */
    private boolean getPowerLevelWorkingCondition() {
        TraceLog.entryLog();
        boolean workingCondition = false;
        if (getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
            == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {
            workingCondition = true;
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "POWER LEVEL, VALUE :" + workingCondition);
        }
        TraceLog.exitLog();
        return workingCondition;
    }

    /**
     * @return boolean Power level working condition
     * @brief Method to get working condition of redundant settings.
     */
    private boolean getKeySenseReduntedSettingsWorkingCondition() {
        TraceLog.entryLog();
        boolean workingCondition = false;
        int teenKeyPresent = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE);
        if (getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
            == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID && teenKeyPresent
            == VehicleServiceConstants.DEFAULT_INT_VALUE) {
            workingCondition = true;
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "POWER LEVEL, VALUE :" + workingCondition + " Teen Key:" + teenKeyPresent);
        }
        TraceLog.exitLog();
        return workingCondition;
    }

    /**
     * @return boolean Keysense  working condition
     * @brief Method to get working condition of keysense greyed settings.
     */
    private boolean getKeySenseSpeedIncreaseWorkingCondition() {
        TraceLog.entryLog();
        boolean workingCondition = false;
        if (getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
            == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID
            && getStatus(Kind.VEHICLE_INFO_SPEED_VSO) < VehicleServiceConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
            workingCondition = true;
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "getKeySenseSpeedIncreaseWorkingCondition" + workingCondition
                    + " speed" + getStatus(Kind.VEHICLE_INFO_SPEED_VSO));
        }
        TraceLog.exitLog();
        return workingCondition;
    }


    /**
     * @return boolean Maximum speed limiter working condition
     * @brief Method to get working condition of redundant settings.
     */
    private boolean getKeySenseSpeedLimiterWorkingCondition() {
        TraceLog.entryLog();
        boolean workingCondition = false;
        int prndlDispa = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PRNDL_DISP);
        TraceLog.log(Log.INFO, "getSpeedLimiterWorking", "PRNDL_DISP" + prndlDispa);
        if ((getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
            == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID && prndlDispa
            == VehicleServiceConstants.PRNDL_DISP_P)
            || getKeySenseSpeedIncreaseWorkingCondition() == true) {
            workingCondition = true;
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "POWER LEVEL, VALUE :" + workingCondition + " Teen Key:" + prndlDispa);
        }
        TraceLog.exitLog();
        return workingCondition;
    }

    /**
     * @return boolean Epb working condition
     * @brief Method to get working condition of EPB
     */
    private boolean getEpbWorkingCondition() {
        TraceLog.entryLog();
        boolean workingCondition = false;
        if (getStatus(VsmServiceInterfaceConstants.Kind.EPB_WORKING_CONDITION)
            == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {
            workingCondition = true;
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "EPT, VALUE :" + workingCondition);
        }
        TraceLog.exitLog();
        return workingCondition;
    }

    /**
     * @param settingId : int type.
     * @return object of SettingsListItem : SettingsListItem type.
     * @brief Method to get SettingListItem with unit.
     */
    public SettingsListItem getSettingListItemWithUnit(int settingId, int index) {
        TraceLog.entryLog();

        int[] optionsList = new int[]{VehicleServiceConstants.KeyOffPowerDelay.ZERO_SEC,
            VehicleServiceConstants.KeyOffPowerDelay.FORTY_FIVE_SEC,
            VehicleServiceConstants.KeyOffPowerDelay.FIVE_MIN,
            VehicleServiceConstants.KeyOffPowerDelay.TEN_MIN};
        int value = getStatus(settingId);
        int[] unit = getUnit(optionsList);
        SettingsListItem settingsListItem = new SettingsListItem(settingId,
            VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS, value, optionsList, getWorkingCondition());
        settingsListItem.setSettingUnit(unit);
        settingsListItem.setSettingIndex(index);
        TraceLog.exitLog();
        return settingsListItem;
    }

    /**
     * @param value : int type
     * @return Unit of the Setting : String type.
     * @brief Method to get Setting unit.
     */
    public int[] getUnit(int[] value) {
        TraceLog.entryLog();
        int[] unit = new int[value.length];
        for (int i = 0; i < value.length; i++) {
            if (value[i] == VehicleServiceConstants.KeyOffPowerDelay.ZERO_SEC
                || value[i] == VehicleServiceConstants.KeyOffPowerDelay.FORTY_FIVE_SEC) {
                unit[i] = VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC;
            } else if (value[i] == VehicleServiceConstants.KeyOffPowerDelay.FIVE_MIN
                || value[i] == VehicleServiceConstants.KeyOffPowerDelay.TEN_MIN) {
                unit[i] = VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_MIN;
            } else {
                TraceLog.log("unit did not found for the value.");
            }
        }

        TraceLog.entryLog();
        return unit;
    }


    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get My Profile items list.
     */

    public ArrayList<SettingsListItem> getMyProfileItems() {
        TraceLog.entryLog();

        ArrayList<SettingsListItem> myProfileListItems = new ArrayList<>();
        int screenSize = VsmServiceManager.getInstance().screenSize();

        int clusterDisplayTypeValue = getStatus(VsmServiceInterfaceConstants
            .Kind.PROXI_CLUSTER_DISPLAY_TYPE);

        int vehicleLineConfiguration = getStatus(
            VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);

        if (mUtil.isPNetArchitecture()) {

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants
                .Kind.UNIT_SET)) {

                int[] optionsList = new int[]{
                    VsmServiceInterfaceConstants.DisplayUntisUnit.METRIC,
                    VsmServiceInterfaceConstants.DisplayUntisUnit.US};

                SettingsListItem unitSetList = new SettingsListItem(VsmServiceInterfaceConstants.Kind.UNIT_SET,
                    VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    getStatus(VsmServiceInterfaceConstants.Kind.UNIT_SET),
                    optionsList, getWorkingCondition());
                unitSetList.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex.DISPLAY_UNITS);
                myProfileListItems.add(unitSetList);
            } else {

                if (getUnitSettings().size() > VehicleServiceConstants.DEFAULT_INT_VALUE) {

                    SettingsListItem unitsMainList = new SettingsListItem(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                        getStatus(VsmServiceInterfaceConstants.Kind.UNITS),
                        null, getWorkingCondition());
                    unitsMainList.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex.UNITS);
                    myProfileListItems.add(unitsMainList);
                }
            }

        } else if (isFeatureAvailable(Kind.UNITS)
            && (vehicleLineConfiguration != VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA
            || (vehicleLineConfiguration == VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA
            && clusterDisplayTypeValue != VsmServiceInterfaceConstants.ClusterDisplayType.BASE_DISPLAY))
            && getUnitSettings().size() > VehicleServiceConstants.DEFAULT_INT_VALUE) {
            SettingsListItem unitsMainList = new SettingsListItem(VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind.UNITS),
                null, getWorkingCondition());

            unitsMainList.setRestrictionStatus(JudgmentState.RESTRICTED);
            unitsMainList.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex.UNITS);
            myProfileListItems.add(unitsMainList);
        } else {
            TraceLog.log(VehicleServiceConstants.TAG, "Invalid configuration");
        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants
            .Kind.READY_TO_DRIVE_POP_UP)) {
            SettingsListItem readyToDrivePopup = new SettingsListItem(VsmServiceInterfaceConstants
                .Kind.READY_TO_DRIVE_POP_UP,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP),
                null, getWorkingCondition());
            readyToDrivePopup.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex.READY_TO_DRIVE_POP_UP);
            myProfileListItems.add(readyToDrivePopup);
        }

        int[] optionsList = {};
        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)) {
            optionsList = new int[]{0, 45, 5, 10};
            int[] unit = new int[]{VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_MIN,
                VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_MIN,
            };
            SettingsListItem powerDelay = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY),
                optionsList, getWorkingCondition());
            powerDelay.setSettingUnit(unit);
            powerDelay.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex
                .KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY);
            myProfileListItems.add(powerDelay);
        }


        if (isFeatureAvailable(Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY)) {

            int switchOffTimeValue = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_SWITCH_OFF_TIME);
            int propertyId = VsmServiceConstants.DEFAULT_INT_VALUE;
            switch (switchOffTimeValue) {
                case VsmServiceInterfaceConstants.SwitchOffTimeProxi.TWENTY_MIN:
                    propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_TWENTY_MIN;
                    break;
                case VsmServiceInterfaceConstants.SwitchOffTimeProxi.SIXTY_MIN:
                    propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_SIXTY_MIN;
                    break;
                case VsmServiceInterfaceConstants.SwitchOffTimeProxi.ONE_EIGHTY_MIN:
                    propertyId = VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_ONE_EIGHTY_MIN;
                    break;
                default:
                    break;
            }
            optionsList = new int[]{propertyId,
                VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_ZERO_MIN};

            SettingsListItem radioOffDelay = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY),
                optionsList, getWorkingCondition());
            radioOffDelay.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex
                .KEY_OFF_OPTIONS_RADIO_OFF_DELAY);
            myProfileListItems.add(radioOffDelay);

        }

        int autoShowOffRoadStatus = FeatureSetServiceManager.getInstance()
            .getVsmIntFeature(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD);
        if (autoShowOffRoadStatus > VsmServiceInterfaceConstants.AutoshowOffRoadStatus.ZERO) {

            if (autoShowOffRoadStatus == VsmServiceInterfaceConstants.AutoshowOffRoadStatus.ONE) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.DispalyAutoShowOff.FORWARD_FACING_CAMERA,
                    VsmServiceInterfaceConstants.DispalyAutoShowOff.OFF};
            } else if (autoShowOffRoadStatus == VsmServiceInterfaceConstants.AutoshowOffRoadStatus.TWO) {
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    optionsList = null;
                } else {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.DispalyAutoShowOff.OFF,
                        VsmServiceInterfaceConstants.DispalyAutoShowOff.FORWARD_FACING_CAMERA,
                        VsmServiceInterfaceConstants.DispalyAutoShowOff.OFF_ROAD_PAGES};
                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "MY PROFILE, VALUE : " + autoShowOffRoadStatus);
            }
            myProfileListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                VsmServiceInterfaceConstants.Kind.DISPLAY,
                getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD),
                optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.MyProfileListIndex
                .DISPLAY_AUTOSHOW_OFF_ROAD));

        }

        if (isFeatureAvailable(Kind.MY_PROFILE_MORE_OPTIONS) && !mUtil
                .isPNetArchitecture()) {
            SettingsListItem myProfile = new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.MY_PROFILE_MORE_OPTIONS,
                VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                getStatus(VsmServiceInterfaceConstants.Kind.MY_PROFILE_MORE_OPTIONS),
                null, getWorkingCondition());
            myProfile.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex
                .MY_PROFILE_MORE_OPTIONS);
            myProfileListItems.add(myProfile);
        }

        int autoOnDriverComfort = FeatureSetServiceManager.getInstance().getVsmIntFeature(
            VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT);
        if (autoOnDriverComfort > VsmServiceInterfaceConstants.DEFAULT_INT_VALUE) {
            if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                    || mUtil.isDT25()
                    || mUtil.isPNetArchitecture()) {
                switch (autoOnDriverComfort) {
                    case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_TWO:
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.OFF,
                            VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.NORMAL_START_ONLY,
                        };
                        SettingsListItem autoOnDriver = new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                            VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                            getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                            optionsList, getWorkingCondition());
                        autoOnDriver.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex
                            .AUTO_ON_DRIVER);
                        myProfileListItems.add(autoOnDriver);
                        break;

                    case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_THREE:
                        if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DT
                            || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.HDCC
                            || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DS
                            || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RU
                            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                            optionsList = null;
                        } else {
                            optionsList = new int[]{
                                VsmServiceInterfaceConstants.AutoOnComfort.ALL_STARTS,
                                VsmServiceInterfaceConstants.AutoOnComfort.REMOTE_START,
                                VsmServiceInterfaceConstants.AutoOnComfort.OFF,
                            };
                        }
                        SettingsListItem autoOnDriver1 = new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                            VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                            getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                            optionsList, getWorkingCondition());
                        autoOnDriver1.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex
                            .AUTO_ON_DRIVER);
                        myProfileListItems.add(autoOnDriver1);

                        break;
                    default:
                        break;

                }

            } else if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.COMPASS) {
                switch (autoOnDriverComfort) {
                    case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_TWO:
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.OFF,
                            VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.REMOTE_AND_NORMAL_START,
                        };
                        SettingsListItem autoOnDriver = new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                            VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                            getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                            optionsList, getWorkingCondition());
                        autoOnDriver.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex
                            .AUTO_ON_DRIVER);
                        myProfileListItems.add(autoOnDriver);
                        break;

                    case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_THREE:
                        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                            optionsList = null;
                        } else {
                            optionsList = new int[]{
                                VsmServiceInterfaceConstants.AutoOnComfort.OFF,
                                VsmServiceInterfaceConstants.AutoOnComfort.REMOTE_START,
                                VsmServiceInterfaceConstants.AutoOnComfort.ALL_STARTS,
                            };
                        }
                        SettingsListItem autoOnDriver1 = new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                            VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                            getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                            optionsList, getWorkingCondition());
                        autoOnDriver1.setSettingIndex(VsmServiceInterfaceConstants.MyProfileListIndex
                            .AUTO_ON_DRIVER);
                        myProfileListItems.add(autoOnDriver1);

                        break;
                    default:
                        break;

                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "VEHICLE MODEL, VALUE : " + mUtil.getVehicleModel());
            }

        }

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(Kind.AUTO_ON_COMFORT)) {
            int isAvailable = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_START);
            if (isAvailable == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.AutoOnComfort.OFF,
                    VsmServiceInterfaceConstants.AutoOnComfort.REMOTE_START,
                    VsmServiceInterfaceConstants.AutoOnComfort.ALL_STARTS,
                };
            } else {
                optionsList = new int[]{VehicleServiceConstants.DEFAULT_INT_VALUE};
            }
            myProfileListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                optionsList, getWorkingCondition(), VsmServiceInterfaceConstants.MyProfileListIndex
                .AUTO_ON_DRIVER));
        }
        TraceLog.exitLog();
        return myProfileListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Highway Assist Settings list item list.
     */
    private ArrayList<SettingsListItem> getHighwayAssistSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> highwayAssistListItems = new ArrayList<>();

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(Kind.STEERING_WHEEL_VIBRATION)) {
            highwayAssistListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION,
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                getStatus(VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION),
                null, getWorkingCondition()));
        }

        TraceLog.exitLog();
        return highwayAssistListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Sound Horn With Lock Settings list item list.
     */
    private ArrayList<SettingsListItem> getSoundHornWithLockSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> soundHornWithLockListItems = new ArrayList<>();
        soundHornWithLockListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.SOUND_HORN_WITH_LOCK_OFF,
            VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        soundHornWithLockListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.SOUND_HORN_WITH_LOCK_FIRST_PRESS,
            VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        soundHornWithLockListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.SOUND_HORN_WITH_LOCK_SECOND_PRESS,
            VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < soundHornWithLockListItems.size()) {
            soundHornWithLockListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return soundHornWithLockListItems;
    }


    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Traffic Sign Assist Warning Settings list item list.
     */
    private ArrayList<SettingsListItem> getTrafficSignAssistWarningSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> trafficSignAssistWarningListItems = new ArrayList<>();
        trafficSignAssistWarningListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.TRAFFIC_SIGN_ASSIST_WARNING_OFF,
            VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        trafficSignAssistWarningListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.TRAFFIC_SIGN_ASSIST_WARNING_VISUAL,
            VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        trafficSignAssistWarningListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.TRAFFIC_SIGN_ASSIST_WARNING_VISUAL_PLUS_CHIME,
            VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < trafficSignAssistWarningListItems.size()) {
            trafficSignAssistWarningListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return trafficSignAssistWarningListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Auxiliary Mode Settings list item list.
     */
    private ArrayList<SettingsListItem> getAuxiliaryModeSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> trafficSignAssistWarningListItems = new ArrayList<>();
        trafficSignAssistWarningListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.SUSPENSION_AUXILIARY_MODE_OFF,
            VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        trafficSignAssistWarningListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.SUSPENSION_AUXILIARY_MODE_TRANSPORT_MODE,
            VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        trafficSignAssistWarningListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.SUSPENSION_AUXILIARY_MODE_WHEEL_ALIGNMENT,
            VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < trafficSignAssistWarningListItems.size()) {
            trafficSignAssistWarningListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return trafficSignAssistWarningListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Steering Assist Strength Settings list item list.
     */
    private ArrayList<SettingsListItem> getSteeringAssistStrengthSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> steeringAssistStrengthListItems = new ArrayList<>();
        steeringAssistStrengthListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LMS_LOW,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        steeringAssistStrengthListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LMS_MED,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        steeringAssistStrengthListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LMS_HIGH,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < steeringAssistStrengthListItems.size()) {
            steeringAssistStrengthListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return steeringAssistStrengthListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Vibration Strength Settings list item list.
     */
    private ArrayList<SettingsListItem> getVibrationStrengthSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> vibrationStrengthWarningListItems = new ArrayList<>();
        vibrationStrengthWarningListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LMS_LOW,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        vibrationStrengthWarningListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LMS_MED,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        vibrationStrengthWarningListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LMS_HIGH,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < vibrationStrengthWarningListItems.size()) {
            vibrationStrengthWarningListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return vibrationStrengthWarningListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Lane Sensitivity Settings list item list.
     */
    private ArrayList<SettingsListItem> getActiveLaneSensitivitySettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> laneSensitivityListItems = new ArrayList<>();
        laneSensitivityListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LSW_EARLY,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        laneSensitivityListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LSW_MED,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        laneSensitivityListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LSW_LATE,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < laneSensitivityListItems.size()) {
            laneSensitivityListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return laneSensitivityListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Lane Management Settings list item list.
     */
    private ArrayList<SettingsListItem> getActiveLaneManagementSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> laneManagementListItems = new ArrayList<>();
        laneManagementListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LM_VIBRATION,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        laneManagementListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LM_STEERING_ASSIST,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        laneManagementListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LM_VIBRATION_STEERING_ASSIST,
            VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < laneManagementListItems.size()) {
            laneManagementListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return laneManagementListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Lane Sense Warning Settings list item list.
     */
    private ArrayList<SettingsListItem> getLaneSenseWarningSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> blindSpotAlertListItems = new ArrayList<>();
        blindSpotAlertListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_WARNING_EARLY,
            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        blindSpotAlertListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_WARNING_MED,
            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        blindSpotAlertListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_WARNING_LATE,
            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < blindSpotAlertListItems.size()) {
            blindSpotAlertListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return blindSpotAlertListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Lane Sense Strength Settings list item list.
     */
    private ArrayList<SettingsListItem> getLaneSenseStrengthSettings() {
        TraceLog.entryLog();

        ArrayList<SettingsListItem> laneSenseStrength = new ArrayList<>();
        laneSenseStrength.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_STRENGTH_LOW,
            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        laneSenseStrength.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_STRENGTH_MED,
            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        laneSenseStrength.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_STRENGTH_HIGH,
            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < laneSenseStrength.size()) {
            laneSenseStrength.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return laneSenseStrength;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Blind Spot Alert Settings list item list.
     */
    private ArrayList<SettingsListItem> getBlindSpotAlertSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> blindSpotAlertListItems = new ArrayList<>();
        blindSpotAlertListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.BSA_OFF,
            VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        blindSpotAlertListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.BSA_LIGHTS,
            VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        blindSpotAlertListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.BSA_LIGHTS_AND_CHIME,
            VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < blindSpotAlertListItems.size()) {
            blindSpotAlertListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return blindSpotAlertListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get New Speed Zone Indication Settings list item list.
     */
    private ArrayList<SettingsListItem> getNewSpeedZoneIndicationSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> newSpeedZoneIndicationListItems = new ArrayList<>();
        newSpeedZoneIndicationListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.NEW_SPEED_ZONE_INDICATION_OFF,
            VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        newSpeedZoneIndicationListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.NEW_SPEED_ZONE_INDICATION_VISUAL,
            VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        newSpeedZoneIndicationListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.NEW_SPEED_ZONE_INDICATION_VISUAL_CHIME,
            VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < newSpeedZoneIndicationListItems.size()) {
            newSpeedZoneIndicationListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return newSpeedZoneIndicationListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Auto On Driver Comfort Settings list item list.
     */
    private ArrayList<SettingsListItem> getAutoOnDriverComfortSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> autoOnDriverComfort = new ArrayList<>();
        if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.COMPASS) {
            autoOnDriverComfort.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_COMPASS_OFF,
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            autoOnDriverComfort.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_REMOTE_START_ONLY,
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            autoOnDriverComfort.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_REMOTE_NORMAL_START,
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        } else if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                || mUtil.isDT25()) {
            autoOnDriverComfort.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_WL_OFF,
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            autoOnDriverComfort.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_REMOTE_START,
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            autoOnDriverComfort.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_ALL_START,
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        } else if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DT
            || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.HDCC
            || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DS
            || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RU) {

            autoOnDriverComfort.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_WL_OFF,
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            autoOnDriverComfort.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_REMOTE_START,
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            autoOnDriverComfort.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_ALL_START,
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "SETTINGS, VALUE : " + mUtil.getVehicleModel());
        }
        int value = getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < autoOnDriverComfort.size()) {
            autoOnDriverComfort.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }

        TraceLog.exitLog();
        return autoOnDriverComfort;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Pressure unit Settings list item list.
     */
    private ArrayList<SettingsListItem> getPressureUnitSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> pressureUnitListItems = new ArrayList<>();
        if (mUtil.isPNetArchitecture()) {
            pressureUnitListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_PSI,
                VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            pressureUnitListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_KPA,
                VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            pressureUnitListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_BAR,
                VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        } else {
            pressureUnitListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_KPA,
                    VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            pressureUnitListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_PSI,
                    VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            pressureUnitListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_BAR,
                    VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        }
        int value = getStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < pressureUnitListItems.size()) {
            pressureUnitListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return pressureUnitListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Pressure unit Settings list item list.
     */
    private ArrayList<SettingsListItem> getFuelConsumptionSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> pressureUnitListItems = new ArrayList<>();
        pressureUnitListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.FUEL_MPG_US,
            VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        pressureUnitListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.FUEL_MPG_UK,
            VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        pressureUnitListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.FUEL_LITRE_PER_HUNDRED_KM,
            VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        pressureUnitListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.FUEL_KM_PER_LITRE,
            VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < pressureUnitListItems.size()) {
            pressureUnitListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return pressureUnitListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Park Sense Rear Volume Settings list item list.
     */
    private ArrayList<SettingsListItem> getForwardCollisionWarningSettingsList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> forwardCollisionWarningListItems = new ArrayList<>();
        int marketArea = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA);
        if (mUtil.isPNetArchitecture()) {
            if (marketArea == VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA) {
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_OFF,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getKeySenseReduntedSettingsWorkingCondition()));
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_ONLY_WARNING,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getKeySenseReduntedSettingsWorkingCondition()));
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_WARNING_AND_BRAKE,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getKeySenseReduntedSettingsWorkingCondition()));
            } else {
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_OFF,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getKeySenseReduntedSettingsWorkingCondition()));
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_ONLY_BRAKE,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getKeySenseReduntedSettingsWorkingCondition()));
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_WARNING_AND_BRAKE,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getKeySenseReduntedSettingsWorkingCondition()));
            }
        } else {
            if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                || mUtil.isDT25()
                || marketArea == VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA
                || marketArea == VsmServiceInterfaceConstants.MarketAreaProxy.LATAM) {
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_OFF,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_ONLY_WARNING,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_WARNING_AND_BRAKE,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            } else {
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_OFF,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_ONLY_BRAKE,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
                forwardCollisionWarningListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.SettingDetailOption.FCW_WARNING_AND_BRAKE,
                    VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            }
        }
        int value = getStatus(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < forwardCollisionWarningListItems.size()) {
            forwardCollisionWarningListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return forwardCollisionWarningListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Park Sense Rear Volume Settings list item list.
     */
    private ArrayList<SettingsListItem> getForwardCollisionSensitivitySettingsList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> forwardCollisionSenstivity = new ArrayList<>();
        if (mUtil.isPNetArchitecture()) {
            forwardCollisionSenstivity.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.FCS_NEAR,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getKeySenseReduntedSettingsWorkingCondition()));
            forwardCollisionSenstivity.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.FCS_MED,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getKeySenseReduntedSettingsWorkingCondition()));
            forwardCollisionSenstivity.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.FCS_FAR,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getKeySenseReduntedSettingsWorkingCondition()));
        } else {
            forwardCollisionSenstivity.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.FCS_NEAR,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            forwardCollisionSenstivity.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.FCS_MED,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            forwardCollisionSenstivity.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.FCS_FAR,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        }
        int value = getStatus(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < forwardCollisionSenstivity.size()) {
            forwardCollisionSenstivity.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return forwardCollisionSenstivity;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Park Sense Rear Volume Settings list item list.
     */

    private ArrayList<SettingsListItem> getKeySenseForwardCollisionSensitivitySettingsList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> forwardCollisionSenstivity = new ArrayList<>();
        forwardCollisionSenstivity.add(new SettingsListItem(
            VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_NEAR,
            VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        forwardCollisionSenstivity.add(new SettingsListItem(
            VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED,
            VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        forwardCollisionSenstivity.add(new SettingsListItem(
            VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_FAR,
            VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < forwardCollisionSenstivity.size()) {
            forwardCollisionSenstivity.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return forwardCollisionSenstivity;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get THIRD_ROW_POWER_LKT Settings list item list.
     */


    private ArrayList<SettingsListItem> getThirdRowPowerLkt() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> thirdRowPowerLock = new ArrayList<>();
        thirdRowPowerLock.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.THIRD_ROW_POWER_OFF,
            VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        thirdRowPowerLock.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.THIRD_ROW_POWER_LCK_ON_IGN,
            VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        thirdRowPowerLock.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.THIRD_ROW_POWER_ALW_LKD,
            VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < thirdRowPowerLock.size()) {
            thirdRowPowerLock.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return thirdRowPowerLock;
    }


    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Park Sense Rear Volume Settings list item list.
     */
    private ArrayList<SettingsListItem> getPedestrianEmergencySettingsList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> pedestrianEmergency = new ArrayList<>();
        pedestrianEmergency.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.PED_EM_OFF,
            Kind.PED_EM_BREAK_WARN_ACT,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        pedestrianEmergency.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.PED_WARNING_AND_BRAKE,
            Kind.PED_EM_BREAK_WARN_ACT,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));

        int value = getStatus(Kind.PED_EM_BREAK_WARN_ACT);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < pedestrianEmergency.size()) {
            pedestrianEmergency.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return pedestrianEmergency;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Power units Settings list item list.
     */
    private ArrayList<SettingsListItem> getPowerUnitSettingsList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> autoShowOffRoadListItems = new ArrayList<>();
        if (mUtil.isPNetArchitecture()) {
            autoShowOffRoadListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.POWER_HP_US,
                VsmServiceInterfaceConstants.Kind.HP_UNITS,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            autoShowOffRoadListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.POWER_HP_UK,
                VsmServiceInterfaceConstants.Kind.HP_UNITS,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            autoShowOffRoadListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.POWER_KW,
                VsmServiceInterfaceConstants.Kind.HP_UNITS,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        } else {
            autoShowOffRoadListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.POWER_HP,
                VsmServiceInterfaceConstants.Kind.HP_UNITS,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            autoShowOffRoadListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.POWER_KW,
                VsmServiceInterfaceConstants.Kind.HP_UNITS,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
            autoShowOffRoadListItems.add(new SettingsListItem(
                VsmServiceInterfaceConstants.SettingDetailOption.POWER_PS,
                VsmServiceInterfaceConstants.Kind.HP_UNITS,
                VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        }
        int value = getStatus(VsmServiceInterfaceConstants.Kind.HP_UNITS);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < autoShowOffRoadListItems.size()) {
            autoShowOffRoadListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return autoShowOffRoadListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Auto Show Off Road Settings list item list.
     */
    private ArrayList<SettingsListItem> getAutoShowOffRoadSettingsList() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> autoShowOffRoadListItems = new ArrayList<>();
        autoShowOffRoadListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.AUTO_SHOW_OFF,
            VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        autoShowOffRoadListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.AUTO_SHOW_FORWARD_FACING_CAMERA,
            VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        autoShowOffRoadListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.SettingDetailOption.AUTO_SHOW_OFF_ROAD_PAGES,
            VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));
        int value = getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD);
        if (value >= VsmServiceConstants.DEFAULT_INT_VALUE && value < autoShowOffRoadListItems.size()) {
            autoShowOffRoadListItems.get(value)
                .setSettingValue(VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
        }
        TraceLog.exitLog();
        return autoShowOffRoadListItems;
    }


    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Power level Settings list item list.
     */
    private ArrayList<SettingsListItem> getPowerLevelSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> powerLevelListItems = new ArrayList<>();

        powerLevelListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.POWER_LEVEL_ONE,
            VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getPowerLevelWorkingCondition()));

        powerLevelListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.POWER_LEVEL_TWO,
            VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getPowerLevelWorkingCondition()));

        powerLevelListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.POWER_LEVEL_THREE,
            VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getPowerLevelWorkingCondition()));

        powerLevelListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.POWER_LEVEL_FOUR,
            VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getPowerLevelWorkingCondition()));

        powerLevelListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.POWER_LEVEL_FIVE,
            VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getPowerLevelWorkingCondition()));

        int selectedPowerLevel = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.POWER_LEVEL);

        for (int i = 0; i < powerLevelListItems.size(); i++) {
            if (selectedPowerLevel == powerLevelListItems.get(i).getSettingId()) {
                powerLevelListItems.get(i).setSettingValue(VsmServiceInterfaceConstants
                    .ToggleSelection.CHECKED);
            } else {
                powerLevelListItems.get(i).setSettingValue(VsmServiceInterfaceConstants
                    .ToggleSelection.NOT_CHECKED);
            }
        }

        TraceLog.exitLog();
        return powerLevelListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Ev Consumption Settings list item list.
     */
    private ArrayList<SettingsListItem> getEvConsumptionSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> evConsumptionListItems = new ArrayList<>();

        evConsumptionListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_KM_PER_KWH,
            VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));

        evConsumptionListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_KWH_PER_HUNDRED_KM,
            VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));

        evConsumptionListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_MILES_PER_KWH,
            VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));

        evConsumptionListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_KWH_PER_MILES,
            VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));

        evConsumptionListItems.add(new SettingsListItem(
            VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_MPGE,
            VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE, null, getWorkingCondition()));

        int selectedEvConsumption = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION);

        for (int i = 0; i < evConsumptionListItems.size(); i++) {
            if (selectedEvConsumption == evConsumptionListItems.get(i).getSettingId()) {
                evConsumptionListItems.get(i).setSettingValue(VsmServiceInterfaceConstants
                    .ToggleSelection.CHECKED);
            } else {
                evConsumptionListItems.get(i).setSettingValue(VsmServiceInterfaceConstants
                    .ToggleSelection.NOT_CHECKED);
            }
        }

        TraceLog.exitLog();
        return evConsumptionListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Lane Sense Settings list item list.
     */
    private ArrayList<SettingsListItem> getLaneSenseSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> laneSenseListItems = new ArrayList<>();

        int[] optionsList = {};
        int screenSize = VsmServiceManager.getInstance().screenSize();
        int laneSenseWarningValue = FeatureSetServiceManager.getInstance().getVsmIntFeature(
                VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
        if (laneSenseWarningValue > VehicleServiceConstants.INVALID_VALUE) {
            switch (laneSenseWarningValue) {
                case VsmServiceInterfaceConstants.HalfTorqueSensibility.LEVEL_THREE:
                    if (screenSize != CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.LSW_EARLY,
                            VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.LSW_MED,
                            VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.LSW_LATE,
                        };
                    }
                    laneSenseListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_WARNING), optionsList, getWorkingCondition()));
                    break;
                case VsmServiceInterfaceConstants.HalfTorqueSensibility.LEVEL_TWO:
                    int getstatusValue = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
                    if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                        || mUtil.isDT25()
                        || mUtil.isPNetArchitecture()) {
                        optionsList = null;
                        laneSenseListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING),
                            optionsList, getWorkingCondition()));

                    } else {
                        if (getstatusValue == VsmServiceInterfaceConstants.SECOND_INDEX) {
                            getstatusValue = VsmServiceInterfaceConstants.SECOND_INDEX
                                - VsmServiceInterfaceConstants.FIRST_INDEX;
                        } else {
                            TraceLog.log(Log.INFO, "LANESENSEINDEX", "LaneSenseIndexValue " + getstatusValue);
                        }
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.LSW_EARLY,
                            VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.LSW_LATE,
                        };
                        laneSenseListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getstatusValue, optionsList, getWorkingCondition()));

                    }
                    break;
                default:
                    break;
            }

        }

        int laneSenseStrengthValue = FeatureSetServiceManager.getInstance().getVsmIntFeature(
                VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH);
        if (laneSenseStrengthValue > VehicleServiceConstants.INVALID_VALUE) {
            switch (laneSenseStrengthValue) {
                case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_THREE:
                    if (screenSize != CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.LaneSenseStrength.LANE_SENSE_STRENGTH_LOW,
                            VsmServiceInterfaceConstants.LaneSenseStrength.LANE_SENSE_STRENGTH_MED,
                            VsmServiceInterfaceConstants.LaneSenseStrength.LANE_SENSE_STRENGTH_HIGH,
                        };
                    }
                    laneSenseListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        getStatus(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_STRENGTH), optionsList, getWorkingCondition()));
                    break;
                case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_TWO:
                    int getstatusValue = getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH);

                    if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                         || mUtil.isDT25()
                         || mUtil.isPNetArchitecture()) {
                        optionsList = null;
                        laneSenseListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH),
                            optionsList, getWorkingCondition()));


                    } else {

                        if (getstatusValue == VsmServiceInterfaceConstants.SECOND_INDEX) {
                            getstatusValue = VsmServiceInterfaceConstants.SECOND_INDEX
                                - VsmServiceInterfaceConstants.FIRST_INDEX;
                        } else {
                            TraceLog.log(Log.INFO, "SAFETY_LANE_SENSE_STRENGTH",
                                "SAFETY_LANE_SENSE_STRENGTHVALUE" + getstatusValue);
                        }
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.LaneSenseStrength.LANE_SENSE_STRENGTH_LOW,
                            VsmServiceInterfaceConstants.LaneSenseStrength.LANE_SENSE_STRENGTH_HIGH,
                        };
                        laneSenseListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            getstatusValue, optionsList, getWorkingCondition()));
                    }

                    break;
                default:
                    break;
            }
        }

        TraceLog.exitLog();
        return laneSenseListItems;
    }

    /**
     * @return ArrayList<SettingsListItem> : Available item list </SettingsListItem>
     * @brief Method to get Seats Comfort Settings item list.
     */
    private ArrayList<SettingsListItem> getSeatsComfortSettings() {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> seatsComfortListItems = new ArrayList<>();
        int[] optionsList;
        int autoOnDriverStatus = FeatureSetServiceManager.getInstance().getVsmIntFeature(
            VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT);
        if (mUtil.isPNetArchitecture()) {
            switch (autoOnDriverStatus) {
                case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_TWO:
                    if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RU) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.OFF,
                            VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.NORMAL_START_ONLY,
                        };
                    }
                    if (optionsList != null) {
                        seatsComfortListItems.add(new SettingsListItem(
                            VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                            VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                            getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                            optionsList, getWorkingCondition()));
                    }

                    break;

                case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_THREE:

                    if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DT
                        || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.HDCC
                        || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DS
                        || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RU) {
                        optionsList = null;
                    } else {
                        optionsList = new int[]{
                            VsmServiceInterfaceConstants.AutoOnComfort.ALL_STARTS,
                            VsmServiceInterfaceConstants.AutoOnComfort.REMOTE_START,
                            VsmServiceInterfaceConstants.AutoOnComfort.OFF,
                        };
                    }
                    seatsComfortListItems.add(new SettingsListItem(
                        VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                        VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                        getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                        optionsList, getWorkingCondition()));

                    break;
                default:
                    break;

            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT)) {
                optionsList = new int[]{
                    VsmServiceInterfaceConstants.SettingDetailOption.THIRD_ROW_POWER_OFF,
                    VsmServiceInterfaceConstants.SettingDetailOption.THIRD_ROW_POWER_LCK_ON_IGN,
                    VsmServiceInterfaceConstants.SettingDetailOption.THIRD_ROW_POWER_ALW_LKD,
                };
                seatsComfortListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
                    VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                    getStatus(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT),
                    null, getWorkingCondition()));
            }
        } else {
            int screenSize = VsmServiceManager.getInstance().screenSize();
            autoOnDriverStatus = FeatureSetServiceManager.getInstance().getVsmIntFeature(
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT);

            if (autoOnDriverStatus > VsmServiceInterfaceConstants.DEFAULT_INT_VALUE) {

                if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                        || mUtil.isDT25()) {
                    switch (autoOnDriverStatus) {
                        case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_TWO:
                            optionsList = new int[]{
                                VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.OFF,
                                VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.NORMAL_START_ONLY,
                            };
                            seatsComfortListItems.add(new SettingsListItem(
                                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                                VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                                getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                                optionsList, getWorkingCondition()));

                            break;

                        case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_THREE:
                            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                                optionsList = null;
                            } else {
                                optionsList = new int[]{
                                    VsmServiceInterfaceConstants.AutoOnComfort.OFF,
                                    VsmServiceInterfaceConstants.AutoOnComfort.REMOTE_START,
                                    VsmServiceInterfaceConstants.AutoOnComfort.ALL_STARTS,
                                };
                            }
                            seatsComfortListItems.add(new SettingsListItem(
                                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                                VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                                getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                                optionsList, getWorkingCondition()));


                            break;
                        default:
                            break;

                    }

                } else if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.COMPASS) {
                    switch (autoOnDriverStatus) {
                        case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_TWO:
                            optionsList = new int[]{
                                VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.OFF,
                                VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.NORMAL_START_ONLY,
                            };
                            seatsComfortListItems.add(new SettingsListItem(
                                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                                VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                                getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                                optionsList, getWorkingCondition()));

                            break;

                        case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_THREE:
                            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                                optionsList = null;
                            } else {
                                optionsList = new int[]{
                                    VsmServiceInterfaceConstants.AutoOnComfort.OFF,
                                    VsmServiceInterfaceConstants.AutoOnComfort.REMOTE_START,
                                    VsmServiceInterfaceConstants.AutoOnComfort.ALL_STARTS,
                                };
                            }
                            seatsComfortListItems.add(new SettingsListItem(
                                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                                VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                                getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                                optionsList, getWorkingCondition()));


                            break;
                        default:
                            break;

                    }

                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SEAT COMFORT SETTINGS, VALUE : " + mUtil.getVehicleModel());
                }

            }

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(Kind.AUTO_ON_COMFORT)) {
                int isAvailable = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_START);
                if (isAvailable == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                    optionsList = new int[]{
                        VsmServiceInterfaceConstants.AutoOnComfort.OFF,
                        VsmServiceInterfaceConstants.AutoOnComfort.REMOTE_START,
                        VsmServiceInterfaceConstants.AutoOnComfort.ALL_STARTS,
                    };
                } else {
                    optionsList = new int[]{VehicleServiceConstants.DEFAULT_INT_VALUE};
                }
                seatsComfortListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                    VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                    getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT),
                    optionsList, getWorkingCondition()));
            }

            if (FeatureSetServiceManager.getInstance()
                .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D)) {
                seatsComfortListItems.add(new SettingsListItem(
                    VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                    VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                    getStatus(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D),
                    null, getWorkingCondition()));
            }


        }
        TraceLog.exitLog();
        return seatsComfortListItems;
    }


    /**
     * @param workingModeStatus : status of Epb working condition
     * @brief Method to update Epb working status.
     */
    public void updateEpbWorkingCondition(int workingModeStatus) {
        mEpbWorkingModeStatus = workingModeStatus;
    }

    /**
     * @param position : position
     * @return boolean
     * @brief This methos is used to get the trailser settings working condition.
     */
    private boolean getTrailerSettingWorkingCondition(int position) {
        TraceLog.entryLog();
        boolean status = false;
        if (position == getStatus(Kind.TRAILER_SETTING_CURRENT_TRAILER)) {
            status = true;
        } else {
            status = false;
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param position : position
     * @return boolean
     * @brief This method is usd]ed to return the working condition of tire pressure settings.
     */
    private boolean getTrailerTirePressureWorkingCondition(int position) {
        TraceLog.entryLog();
        boolean status = false;
        if (position == getStatus(Kind.TRAILER_SETTING_CURRENT_TRAILER) && getTirePressureWorkingCondition()) {
            status = true;
        } else {
            status = false;
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param featureId : feature id.
     * @return boolean : available status.
     * @brief Method to check feature available or not based on vehicle model.
     */
    private boolean isFeatureAvailable(int featureId) {
        boolean isAvailable = false;
        if (mFeaturesWithVehicleModelsMap.containsKey(featureId)) {
            int vehicleModel = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
            isAvailable = mFeaturesWithVehicleModelsMap.get(featureId).contains(vehicleModel);
        }
        return isAvailable;
    }

    /**
     * @brief This method is used to get the Recall Last State settings working condition.
     * @param kind : Setting Id.
     * @return boolean : Recall last state enable status.
     */
    private boolean getRecallLastStateWorkingCondition(int kind) {
        TraceLog.entryLog();
        boolean enableStatus = false;
        switch (kind) {
            case  VsmServiceInterfaceConstants.Kind.AUX_ONE:
                if (getStatus(Kind.AUX_ONE_POWER_SOURCE)
                        == VehicleServiceConstants.AuxSwitchesPowerSource.IGNITION
                        && getStatus(Kind.AUX_ONE_TYPE) == VehicleServiceConstants.AuxSwitchesType
                        .LATCHING) {
                    enableStatus = true;
                }
                break;
            case  VsmServiceInterfaceConstants.Kind.AUX_TWO:
                if (getStatus(Kind.AUX_TWO_POWER_SOURCE)
                        == VehicleServiceConstants.AuxSwitchesPowerSource.IGNITION
                        && getStatus(Kind.AUX_TWO_TYPE) == VehicleServiceConstants.AuxSwitchesType
                        .LATCHING) {
                    enableStatus = true;
                }
                break;
            case  VsmServiceInterfaceConstants.Kind.AUX_THREE:
                if (getStatus(Kind.AUX_THREE_POWER_SOURCE)
                        == VehicleServiceConstants.AuxSwitchesPowerSource.IGNITION
                        && getStatus(Kind.AUX_THREE_TYPE) == VehicleServiceConstants.AuxSwitchesType
                        .LATCHING) {
                    enableStatus = true;
                }
                break;
            case  VsmServiceInterfaceConstants.Kind.AUX_FOUR:
                if (getStatus(Kind.AUX_FOUR_POWER_SOURCE)
                        == VehicleServiceConstants.AuxSwitchesPowerSource.IGNITION
                        && getStatus(Kind.AUX_FOUR_TYPE) == VehicleServiceConstants.AuxSwitchesType
                        .LATCHING) {
                    enableStatus = true;
                }
                break;
            case  VsmServiceInterfaceConstants.Kind.AUX_FIVE:
                if (getStatus(Kind.AUX_FIVE_POWER_SOURCE)
                        == VehicleServiceConstants.AuxSwitchesPowerSource.IGNITION
                        && getStatus(Kind.AUX_FIVE_TYPE) == VehicleServiceConstants.AuxSwitchesType
                        .LATCHING) {
                    enableStatus = true;
                }
                break;
            case  VsmServiceInterfaceConstants.Kind.AUX_SIX:
                if (getStatus(Kind.AUX_SIX_POWER_SOURCE)
                        == VehicleServiceConstants.AuxSwitchesPowerSource.IGNITION
                        && getStatus(Kind.AUX_SIX_TYPE) == VehicleServiceConstants.AuxSwitchesType
                        .LATCHING) {
                    enableStatus = true;
                }
                break;
            default:
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "RecallLastState" + "kind:" + kind + "EnableStatus :" + enableStatus);
        }
        TraceLog.exitLog();
        return enableStatus;
    }

}