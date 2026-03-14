/**
 * @file HvacCache.java
 * @brief Contains property name corresponding with property value of all Hvac Features.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Contains property name corresponding with property value of Hvac Features.
 */
public class HvacCache {

    /**
     * Member variable to hold the static instance of HvacCache.
     */
    private static final HvacCache HVAC_CACHE = new HvacCache();

    /**
     * Member variable to hold the instance of Hvac Features values.
     */
    private final ConcurrentHashMap<Integer, Integer> mCacheMap = new ConcurrentHashMap<>();

    /**
     * Member variable.
     */
    private LogUtility mLogUtility;

    /**
     * Default Constructor
     */
    private HvacCache() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        hvacFeatureMapConstant();
        TraceLog.exitLog();
    }

    /**
     * @return PropertyValueConstant : Static instance of PropertyValueConstant.
     * @brief Method to return static instance of PropertyValueConstant.
     */
    public static HvacCache getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return HVAC_CACHE;
    }

    /**
     * @brief Contains property name corresponding with property value for Hvac Features.
     */
    private void hvacFeatureMapConstant() {
        TraceLog.entryLog();
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.SYNC, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST, HvacServiceConstants.SNA);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FT_HVAC_MD_STAT, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PRESS_FRONT, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PRESS_REAR, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_DEFROST, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE,
                HvacServiceInterfaceConstants.ModeStatus.SNA); //SNA
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE,
                HvacServiceInterfaceConstants.ModeStatus.SNA); //SNA
        Log.wtf(HvacServiceConstants.TAG, " Airflow mode initial value CACDF-129590");
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_INCREASE, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_DECREASE, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_SELECT, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREASE, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREASE, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_SELECT, HvacServiceConstants
            .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_INCREASE,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_DECREASE,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_SELECT,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_INCREASE,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_DECREASE,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_SELECT,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TEMP_WORKING_CONDITION,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PANEL,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_FLOOR,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_BILVL,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREMENT,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREMENT,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.ALTERNATE_REAR_BLOWER_STATUS,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS,
            HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
                HvacServiceConstants.INITIAL_VALUE);
        TraceLog.exitLog();

    }

    /**
     * @param key requested data key.
     * @return Current data value.
     * @breif Method to collect the required data from the Cache map
     *     whit proper pre-condition to handle the hash map issue.
     */
    public synchronized int get(Integer key) {
        int value = getOrUpdate(key, null, false);
        TraceLog.log(Log.INFO, HvacServiceConstants.TAG, "Getting : Key : "
                + key + " Value :" + value);
        mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_TRIIMODE_MODE_ACK_RECEIVED,
            "Getting : Key : " + key + " Value:" + value);
        return value;
    }

    /**
     * @param key requested data key.
     * @breif Method to put in data from the Cache map
     *     whit proper pre-condition to handle the hash map issue.
     */
    public synchronized void put(Integer key, Integer value) {
        TraceLog.log(Log.INFO, HvacServiceConstants.TAG, "Adding : Key : "
                + key + " Value :" + value);
        mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_TRIIMODE_MODE_ACK_RECEIVED,
            "Adding : Key : " + key + " Value:" + value);
        getOrUpdate(key, value, true);
    }

    /**
     * @param key      requested data key.
     * @param isUpdate Is for update or get the data.
     * @breif Method to put in data from the Cache map
     *     whit proper pre-condition to handle the hash map issue.
     */
    private synchronized int getOrUpdate(Integer key, Integer value, boolean isUpdate) {
        int status = HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE;
        if (isUpdate) {
            if (null != key) {
                if (null != value) {
                    status = value;
                }
                mCacheMap.replace(key, status);
            }
        } else {
            if (null != key && mCacheMap.containsKey(key)) {
                status = mCacheMap.get(key);
            }
        }
        return status;
    }

    /**
     * @param key requested data key.
     * @return Current data value.
     * @breif Method to put in data from the Cache map
     *     whit proper pre-condition to handle the hash map issue.
     */
    public boolean containsKey(Integer key) {
        boolean isContain = false;
        if (null != key) {
            isContain = mCacheMap.containsKey(key);
        }
        return isContain;
    }
}
