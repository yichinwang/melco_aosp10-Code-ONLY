/**
 * @file ClimatePropertyPool.java
 * @brief ClimatePropertyPool class keep all the climate properties and broadcast the changes
 * to all observer classes
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Navaneeth K. R.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief ClimatePropertyPool class keep all the climate properties and broadcast the changes to
 *        all observer classes
 */
public class ClimatePropertyPool {

    /**
     * Instance of ClimatePropertyPool Class.
     */
    private static ClimatePropertyPool sInstance;

    /**
     * Climate property denoting AC
     */
    private ClimateProperty mAc;

    /**
     * Climate property denoting Auto
     */
    private ClimateProperty mFrontAutoTemp;

    /**
     * Climate property denoting Auto
     */
    private ClimateProperty mRearAutoTemp;

    /**
     * Climate property denoting Front Defrost
     */
    private ClimateProperty mFrontDefrost;

    /**
     * Climate property denoting Airflow mode defrost
     */
    private ClimateProperty mTrimodeDefrost;

    /**
     * Climate property denoting Airflow mode face
     */
    private ClimateProperty mTrimodeFace;

    /**
     * Climate property denoting Airflow mode floor
     */
    private ClimateProperty mTrimodeFeet;

    /**
     * Climate property denoting Sync
     */
    private ClimateProperty mSync;

    /**
     * Climate property denoting Recirc
     */
    private ClimateProperty mRecirculate;

    /**
     * Climate property denoting Max AC
     */
    private ClimateProperty mMaxAc;

    /**
     * Climate property denoting Rear Defogger
     */
    private ClimateProperty mRearDefrost;

    /**
     * Climate property denoting Climate Power
     */
    private ClimateProperty mPower;

    /**
     * Climate property denoting Max Defogger
     */
    private ClimateProperty mMaxDefrost;

    /**
     *  Blower mode of the fan.
     */
    private ClimateProperty mFrontBlowerControl;

    /**
     * Driver temp.
     */
    private ClimateProperty mDriverTemperature;

    /**
     *  Passenger temp.
     */
    private ClimateProperty mPassengerTemperature;

    /**
     * Temp unit.
     */
    private ClimateProperty mTemperatureUnit;

    /**
     * TriMode arability property.
     */
    private ClimateProperty mTriModeAvailable;

    /**
     * TriMode arability property.
     */
    private ClimateProperty mAlternateTriMode;

    /**
     * Airflow arability property.
     */
    private ClimateProperty mAirFlowAvailable;

    /**
     * Climate property denoting Airflow mode face
     */
    private ClimateProperty mAirFlowPanel;

    /**
     * Climate property denoting Airflow mode feet
     */
    private ClimateProperty mAirFlowFloor;

    /**
     * Climate property denoting Airflow mode face/feet
     */
    private ClimateProperty mAirFlowBlvi;

    /**
     * Climate property denoting Airflow mode face/defrost
     */
    private ClimateProperty mAirFlowMix;

    /**
     * Climate property denoting Airflow mode face/defrost
     */
    private ClimateProperty mAirFlowDefrost;

    /**
     * Climate property denoting Airflow mode face/defrost
     */
    private ClimateProperty mFrontUpdatedCompleted;

    /**
     * Climate property denoting Airflow mode face/defrost
     */
    private ClimateProperty mFeatureAvailibilityUpdate;

    /**
     * Climate property denoting RearSync mode.
     */
    private ClimateProperty mRearSync;

    /**
     * Climate property denoting RearLock mode.
     */
    private ClimateProperty mRearLock;

    /**
     * Climate property denoting RearHvacPower mode.
     */
    private ClimateProperty mRearHvacPower;

    /**
     * Climate property denoting RearBlowerControl mode.
     */
    private ClimateProperty mRearBlowerControl;

    /**
     * Climate property denoting Rear zone temperature.
     */
    private ClimateProperty mRearZoneTemperature;

    /**
     * Climate property denoting RearLeftTempControl mode.
     */
    private ClimateProperty mRearLeftTempControl;

    /**
     * Climate property denoting RearRightTempControl mode.
     */
    private ClimateProperty mRearRightTempControl;

    /**
     * Climate property denoting RearMode mode.
     */
    private ClimateProperty mRearMode;

    /**
     * Climate property denoting RearMode Floor mode.
     */
    private ClimateProperty mRearModeFloor;

    /**
     * Climate property denoting RearMode Panel mode.
     */
    private ClimateProperty mRearModePanel;

    /**
     * Climate property denoting Airflow mode face/defrost
     */
    private ClimateProperty mRearUpdatedCompleted;

    /**
     * Climate property denoting Hvac Availability complete
     */
    private ClimateProperty mHvacAvailabilityComplete;

    /**
     * Climate property denoting rear blower status.
     */
    private ClimateProperty mRearBlowerStatus;

    /**
     * Climate property denoting rear blower status.
     */
    private ClimateProperty mAlternativePowerStatus;

    /**
     * Climate property denoting Rear mode panel floor mode.
     */
    private ClimateProperty mRearModePanelFloor;

    /**
     * Climate property denoting drv temperature valid or not
     */
    private ClimateProperty mValidDrvTemp;

    /**
     * Climate property denoting Rear temperature valid or not
     */
    private ClimateProperty mValidRearLeftTemp;
    /**
     * Climate property denoting Psg temperature valid or not
     */
    private ClimateProperty mValidPsgTemp;

    /**
     * Climate property denoting Rear temperature valid or not
     */
    private ClimateProperty mValidRearRightTemp;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Shortcut Controls list.
     */
    private ArrayList<ComfortShortcutListItem> mComfortShortcutListItems = new ArrayList<>();

    /**
     * Seat property holder.
     */
    private SeatPropertyHolder mSeatPropertyHolder;

    /**
     * @brief Constructor of ClimatePropertyPool Class.
     */
    private ClimatePropertyPool() {
        TraceLog.entryLog();

        mSeatPropertyHolder = SeatPropertyHolder.getInstance();
        mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);

        /*
         * Initialize all climate properties*/
        mAc = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION);
        mFrontAutoTemp = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE);
        mFrontDefrost = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST);
        mRearDefrost = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST);
        mMaxDefrost = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST);
        mTrimodeDefrost = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD);
        mTrimodeFace = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL);
        mTrimodeFeet = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR);
        mSync = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.SYNC);
        mRecirculate = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION);
        mMaxAc = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION);
        mPower = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
        mFrontBlowerControl = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL);
        mDriverTemperature = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
        mPassengerTemperature = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
        mTemperatureUnit = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT);
        mTriModeAvailable = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE);
        mAlternateTriMode = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.FEATURE_ALTERNATE_TRI_MODE);
        mAirFlowAvailable = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE);
        mAirFlowFloor = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR);
        mAirFlowPanel = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL);
        mAirFlowBlvi = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI);
        mRearModePanelFloor = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_BILVL);
        mAirFlowMix = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX);
        mAirFlowDefrost = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD);
        mFrontUpdatedCompleted = new ClimateProperty(Constants.CLIMATE_FRONT_STATUS_UPDATE_COMPLETED);
        mFeatureAvailibilityUpdate = new ClimateProperty(Constants.FEATURE_AVAILABILITY_UPDATE_COMPLETED);

        /*
         *Rear tab properties */
        mRearAutoTemp = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE);
        mRearSync = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC);
        mRearLock = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK);
        mRearHvacPower = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER);
        mRearBlowerControl = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL);
        mRearLeftTempControl = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL);
        mRearZoneTemperature = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE);
        mRearRightTempControl = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL);
        mRearMode = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE);
        mRearModeFloor = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_FLOOR);
        mRearModePanel = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PANEL);
        mRearUpdatedCompleted = new ClimateProperty(Constants.CLIMATE_REAR_STATUS_UPDATE_COMPLETED);
        mHvacAvailabilityComplete = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind
                .HVAC_AVAILABILITY_COMPLETE);
        mRearBlowerStatus = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind
                .ALTERNATE_REAR_BLOWER_STATUS);
        mAlternativePowerStatus = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind
                .ALTERNATIVE_HVAC_POWER_STATUS);
        mValidDrvTemp = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.VALID_DRV_TEMP);
        mValidRearLeftTemp = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.VALID_REAR_LEFT_TEMP);
        mValidPsgTemp = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.VALID_PSG_TEMP);
        mValidRearRightTemp = new ClimateProperty(HvacServiceInterfaceConstants.FeatureKind.VALID_REAR_RIGHT_TEMP);


        //Set default values to the properties
        mAc.setData(Constants.ButtonStatus.STATUS_OFF);
        mFrontAutoTemp.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearAutoTemp.setData(Constants.ButtonStatus.STATUS_OFF);
        mFrontDefrost.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearDefrost.setData(Constants.ButtonStatus.STATUS_OFF);
        mMaxDefrost.setData(Constants.ButtonStatus.STATUS_OFF);
        mTrimodeDefrost.setData(Constants.ButtonStatus.STATUS_OFF);
        mTrimodeFace.setData(Constants.ButtonStatus.STATUS_OFF);
        mTrimodeFeet.setData(Constants.ButtonStatus.STATUS_OFF);
        mSync.setData(Constants.ButtonStatus.STATUS_OFF);
        mRecirculate.setData(Constants.ButtonStatus.STATUS_OFF);
        mMaxAc.setData(Constants.ButtonStatus.STATUS_OFF);
        mPower.setData(Constants.ButtonStatus.STATUS_OFF);
        mFrontBlowerControl.setData(Constants.ButtonStatus.STATUS_OFF);
        mDriverTemperature.setData(Constants.ButtonStatus.STATUS_OFF);
        mPassengerTemperature.setData(Constants.TemperatureRange.RANGE_ZERO);
        mTemperatureUnit.setData(HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS);
        mTriModeAvailable.setData(Constants.FEATURE_NOT_AVAILABLE);
        mAlternateTriMode.setData(Constants.FEATURE_NOT_AVAILABLE);
        mAirFlowAvailable.setData(Constants.FEATURE_NOT_AVAILABLE);
        mAirFlowFloor.setData(Constants.ButtonStatus.STATUS_OFF);
        mAirFlowPanel.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearModePanelFloor.setData(Constants.ButtonStatus.STATUS_OFF);
        mAirFlowBlvi.setData(Constants.ButtonStatus.STATUS_OFF);
        mAirFlowMix.setData(Constants.ButtonStatus.STATUS_OFF);
        mAirFlowDefrost.setData(Constants.ButtonStatus.STATUS_OFF);

        /*
         *Rear tab properties */
        mRearSync.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearLock.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearHvacPower.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearBlowerControl.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearLeftTempControl.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearRightTempControl.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearZoneTemperature.setData(Constants.STATUS_OFF);
        mRearMode.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearModePanel.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearModeFloor.setData(Constants.ButtonStatus.STATUS_OFF);
        mHvacAvailabilityComplete.setData(Constants.ButtonStatus.STATUS_OFF);
        mRearBlowerStatus.setData(Constants.ButtonStatus.STATUS_OFF);
        mAlternativePowerStatus.setData(Constants.ButtonStatus.STATUS_OFF);
        mValidDrvTemp.setData(Constants.INVALID_DATA_VALUE, true);
        mValidPsgTemp.setData(Constants.INVALID_DATA_VALUE, true);
        mValidRearLeftTemp.setData(Constants.INVALID_DATA_VALUE, true);
        mValidRearRightTemp.setData(Constants.INVALID_DATA_VALUE, true);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of ClimatePropertyPool Class.
     * @return ClimatePropertyPool.
     */
    public static ClimatePropertyPool getInstance() {
        if (sInstance == null) {
            synchronized (ClimatePropertyPool.class) {
                sInstance = new ClimatePropertyPool();
            }
        }
        return sInstance;
    }

    /**
     * @brief Method to get the climate observable property object.
     * @param propertyType : climate property type.
     * @return ClimateProperty object.
     */
    public ClimateProperty getObservable(int propertyType) {
        return getClimateProperty(propertyType);
    }

    /**
     * @brief To set the comfort shortcut list.
     * @param comfortShortcutListItems : Array list of ComfortShortcutListItem
     */
    public void setComfortShortcutList(ArrayList<ComfortShortcutListItem> comfortShortcutListItems) {
        if (comfortShortcutListItems == null || comfortShortcutListItems.isEmpty()) {
            TraceLog.log("ShortcutControlListItems is null");
        } else {
            mComfortShortcutListItems = comfortShortcutListItems;
        }
    }

    /**
     * @return mComfortShortcutListItems : Array list of ComfortShortcutListItem
     * @brief To get the comfort shortcut list.
     */
    public ArrayList<ComfortShortcutListItem> getComfortShortcutListItems() {
        return mComfortShortcutListItems;
    }

    /**
     * @brief Method will be accessed by getObservable() methods.
     * @param propertyType climate property type.
     * @return ClimateProperty object.
     */
    private ClimateProperty getClimateProperty(int propertyType) {
        entryLog();
        ClimateProperty property = null;
        log(Log.INFO, TAG, "getClimateProperty" + propertyType);
        switch (propertyType) {

            case HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION:
                property = mAc;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION:
                property = mMaxAc;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
                property = mFrontAutoTemp;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE:
                property = mRearAutoTemp;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD:
                property = mTrimodeDefrost;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL:
                property = mTrimodeFace;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR:
                property = mTrimodeFeet;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
                property = mRecirculate;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.SYNC:
                property = mSync;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:
                property = mMaxDefrost;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
                property = mPower;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:
                property = mRearDefrost;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST:
                property = mFrontDefrost;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL:
                property = mFrontBlowerControl;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL:
                property = mDriverTemperature;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL:
                property = mPassengerTemperature;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT:
                property = mTemperatureUnit;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE:
                property = mTriModeAvailable;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.FEATURE_ALTERNATE_TRI_MODE:
                property = mAlternateTriMode;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE:
                property = mAirFlowAvailable;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL:
                property = mAirFlowPanel;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR:
                property = mAirFlowFloor;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX:
                property = mAirFlowMix;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI:
                property = mAirFlowBlvi;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD:
                property = mAirFlowDefrost;
                break;

            case Constants.CLIMATE_FRONT_STATUS_UPDATE_COMPLETED:
                property = mFrontUpdatedCompleted;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC:
                property = mRearSync;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK:
                property = mRearLock;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER:
                property = mRearHvacPower;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL:
                property = mRearBlowerControl;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE:
                property = mRearMode;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_FLOOR:
                property = mRearModeFloor;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PANEL:
                property = mRearModePanel;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL:
                property = mRearLeftTempControl;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL:
                property = mRearRightTempControl;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE:
                property = mRearZoneTemperature;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.HVAC_AVAILABILITY_COMPLETE:
                property = mHvacAvailabilityComplete;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.ALTERNATE_REAR_BLOWER_STATUS:
                property = mRearBlowerStatus;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS:
                property = mAlternativePowerStatus;
                break;

            case Constants.CLIMATE_REAR_STATUS_UPDATE_COMPLETED:
                property = mRearUpdatedCompleted;
                break;

            case Constants.FEATURE_AVAILABILITY_UPDATE_COMPLETED:
                property = mFeatureAvailibilityUpdate;
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_BILVL:
                property = mRearModePanelFloor;
                break;
            case HvacServiceInterfaceConstants.FeatureKind.VALID_DRV_TEMP:
                property = mValidDrvTemp;
                break;
            case HvacServiceInterfaceConstants.FeatureKind.VALID_PSG_TEMP:
                property = mValidPsgTemp;
                break;
            case HvacServiceInterfaceConstants.FeatureKind.VALID_REAR_LEFT_TEMP:
                property = mValidRearLeftTemp;
                break;
            case HvacServiceInterfaceConstants.FeatureKind.VALID_REAR_RIGHT_TEMP:
                property = mValidRearRightTemp;
                break;
            default:
                TraceLog.log(Log.WARN, TAG, ">>> Observer Not Supported ." + propertyType);
                break;
        }
        exitLog();
        return property;
    }

    /**
     * @brief Method to get the climate seat observable property object.onKeyLongPressCB
     * @param propertyType : climate seat property type.
     * @return ClimateProperty object.
     */
    public ClimateProperty getSeatObservable(int propertyType) {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_PROPERY_POOL_GET_SEAT_OBSERVABLE);
        TraceLog.log(Log.INFO, TAG, "propertyType ." + propertyType);
        TraceLog.exitLog();
        return mSeatPropertyHolder.getClimateSeatProperty(propertyType);
    }
}
