/**
 * @file        DabAnnouncementCategoryData.java
 * @brief       This file contains the implementation for storing Dab announcement category
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Implementation for DabAnnouncementCategoryData class.
 *        It contains the implementation for storing Dab announcement category
 *        from Radio settings screen.
 */
public class DabAnnouncementCategoryData {

    /**
     * Variable to store object of DabAnnouncementCategoryData.
     */
    private static DabAnnouncementCategoryData  sInstance = null;

    /**
     * Variable to store list of DabAnnouncementCategoryData.
     */
    private  HashMap<Integer, Integer> mAnnouncementList;

    /**
     * @brief private Constructor of DabAnnouncementCategoryData class.
     */
    private DabAnnouncementCategoryData() {
        mAnnouncementList = new HashMap<>();
    }

    /**
     * @brief Method used to get the instance of DabAnnouncementCategoryData.
     */
    public static DabAnnouncementCategoryData getInstance() {
        if (sInstance == null) {
            sInstance = new DabAnnouncementCategoryData();
            sInstance.setDefaultData();
        }
        return sInstance;
    }

    /**
     * @brief Method used to set default value to all dab announcement categories.
     */
    public void setDefaultData() {
        TraceLog.entryLog();
        mAnnouncementList.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES,
                RadioConstants.ZERO_VALUE);
        mAnnouncementList.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES,
                RadioConstants.ZERO_VALUE);
        mAnnouncementList.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES,
                RadioConstants.ZERO_VALUE);
        mAnnouncementList.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES,
                RadioConstants.ZERO_VALUE);
        mAnnouncementList.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES,
                RadioConstants.ZERO_VALUE);
        mAnnouncementList.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES,
                RadioConstants.ZERO_VALUE);
        mAnnouncementList.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES,
                RadioConstants.ZERO_VALUE);
        mAnnouncementList.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES,
                RadioConstants.ZERO_VALUE);
        mAnnouncementList.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES,
                RadioConstants.ZERO_VALUE);
        mAnnouncementList.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES,
                RadioConstants.ZERO_VALUE);
        mAnnouncementList.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES,
                RadioConstants.ZERO_VALUE);
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to get dab announcement category list.
     * @return mAnnouncementList : dab announcement category list
     */
    public HashMap<Integer, Integer> getmAnnouncementList() {
        return mAnnouncementList;
    }
}
