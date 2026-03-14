/**
 * @file      HistoricalData.java
 * @brief     Class for storing past events of HMI.
 *            custom state based on attribute value.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Athira Sabu
 */

package com.mitsubishielectric.ahu.app.phone.common;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Map;

/**
 * Class for storing past events of HMI.
 */
public class HistoricalData {

    /**
     * Hash map used to store history data.
     */
    private static HashMap<String, Object> sHistoricalDataMap = new HashMap<>();

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);


    /**
     * @brief Constructor for HistoricalData.
     */
    private HistoricalData() {
        // Empty constructor to hide the implicit public one(SonarQube).
    }

    /**
     * @brief Method used to set historical data to map
     * @param key : Data access key
     * @param historyData : History data
     */
    public static void setHistoricalDataMap(String key, Object historyData) {
        sHistoricalDataMap.put(key, historyData);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Added historical data with key:" + key);
        sLogUtility.info(PhoneHmiLogIds.HISTORICAL_DATA_ADDED, key);
    }

    /**
     * @brief Method used to get history data map.
     * @return HistoricalDataMap.
     */
    public static Map<String, Object> getHistoricalDataMap() {
        return sHistoricalDataMap;
    }

    /**
     * @brief Method used to clear history data
     */
    public static void clearHistoricalDataMap() {

        TraceLog.entryLog();
        if (!sHistoricalDataMap.isEmpty()) {
            sHistoricalDataMap.clear();
            sLogUtility.info(PhoneHmiLogIds.HISTORICAL_DATA_CLEAR, "History data cleared");
        }
        TraceLog.exitLog();
    }



}
