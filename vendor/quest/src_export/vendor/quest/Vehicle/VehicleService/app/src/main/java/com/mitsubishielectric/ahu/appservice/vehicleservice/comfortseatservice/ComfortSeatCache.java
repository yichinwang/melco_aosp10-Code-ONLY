/**
 * @file      ComfortSeatCache.java
 * @brief     Contains property name corresponding with property value of all Comfort Seat Features.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants.ComfortSeatFeatureId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Contains property name corresponding with property value of comfort seat Features.
 */
public class ComfortSeatCache {

    /**
     * Member variable to hold the static instance of Comfort seat cache.
     */
    private static final ComfortSeatCache COMFORT_SEAT_CACHE = new ComfortSeatCache();

    /**
     * Member variable to hold the instance of Comfort seat Features values.
     */
    private ConcurrentHashMap<Integer, Integer> mCacheMap;

    /**
     * Default Constructor
     */
    private ComfortSeatCache() {
        entryLog();
        comfortSeatFeatureMapConstant();
        exitLog();
    }

    /**
     * @brief Method to return static instance of PropertyValueConstant.
     * @return PropertyValueConstant : Static instance of PropertyValueConstant.
     */
    public static ComfortSeatCache getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return COMFORT_SEAT_CACHE;
    }

    /**
     * @brief Method to return comfort seats map.
     * @return ConcurrentHashMap : seat map.
     */
    public ConcurrentHashMap<Integer, Integer> getComfortSeatCacheMap() {
        entryLog();
        exitLog();
        return mCacheMap;
    }

    /**
     * @brief Contains property name corresponding with property value for Comfort seat Features.
     * @return HashMap : map list of property value.
     */
    private void comfortSeatFeatureMapConstant() {
        entryLog();
        mCacheMap = new ConcurrentHashMap<>();
        mCacheMap.put(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(ComfortSeatFeatureId.HEATED_STEERING_WHEEL,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(VsmServiceInterfaceConstants.Kind.PROXI_STOP_AND_START_CFG,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(VsmServiceInterfaceConstants.Kind.PROXI_HYBRID_TYPE,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(VsmServiceInterfaceConstants.Kind.PROXI_DRIVER_SIDE,
                ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE);
        mCacheMap.put(VsmServiceInterfaceConstants.Kind.PROXI_HEATED_SEAT_LEVELS,
                ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE);
        mCacheMap.put(VsmServiceInterfaceConstants.Kind.PROXI_HEATED_STEERING_LEVELS,
                ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE);
        mCacheMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT,
                ComfortSeatServiceConstants.INVALID_INT_VALUE);
        mCacheMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT,
                ComfortSeatServiceConstants.INVALID_INT_VALUE);
        mCacheMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT,
                ComfortSeatServiceConstants.INVALID_INT_VALUE);
        mCacheMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT,
                ComfortSeatServiceConstants.INVALID_INT_VALUE);
        mCacheMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL,
                ComfortSeatServiceConstants.INVALID_INT_VALUE);
        mCacheMap.put(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
                HvacServiceConstants.INITIAL_VALUE);
        exitLog();
    }


    /**
     * @breif Method to collect the required data from the Cache map
     *        whit proper pre-condition to handle the hash map issue.
     * @param key requested data key.
     * @return Current data value.
     */
    public synchronized int get(Integer key) {
        int status = ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE;
        if (null != mCacheMap && null != key && mCacheMap.containsKey(key)) {
            status = mCacheMap.get(key);
        }
        return status;
    }

    /**
     * @breif Method to put in data from the Cache map
     *        whit proper pre-condition to handle the hash map issue.
     * @param key requested data key.
     */
    public synchronized void put(Integer key, Integer value) {
        if (null != mCacheMap && null != key) {
            Integer status;
            if (null !=  value) {
                status = value;
            } else {
                status = ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE;
            }
            mCacheMap.put(key, status);
        }
    }

    /**
     * @breif Method to put in data from the Cache map
     *        whit proper pre-condition to handle the hash map issue.
     * @param key requested data key.
     * @return Current data value.
     */
    public synchronized boolean containsKey(Integer key) {
        boolean isContain = false;
        if (null != mCacheMap && null != key) {
            isContain = mCacheMap.containsKey(key);
        }
        return isContain;
    }
}
