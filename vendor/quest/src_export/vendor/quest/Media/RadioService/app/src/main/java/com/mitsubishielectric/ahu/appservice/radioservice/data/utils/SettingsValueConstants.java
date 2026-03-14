/**
 * @file      SettingsValueConstants.java
 * @brief     Contains property name corresponding with property value .
 * @copyright COPYRIGHT (C) 2VsmServiceConstants.INITIAL_VALUE18 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roshan K
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.util.ArrayMap;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * Contains property name corresponding with property value
 */
public class SettingsValueConstants {

    /**
     * Member Constant to store initial value.
     */
    private static final int CONSTANT_INITIAL = RadioConstants.DEFAULT_VALUE;

    /**
     * Member variable to hold the static instance of SettingsValueConstants.
     */
    private static  SettingsValueConstants sSettingsConstantsValue;

    /**
     * Member variable to store instance of HashMap.
     */
    private static ArrayMap<Integer, Integer> sSettingsValue;

    /**
     * @brief Method to return static instance of SettingsValueConstants.
     * @return SETTINGS_VALUE_CONSTANTS : Static instance of SettingsValueConstants.
     */
    public static SettingsValueConstants getInstance() {
        TraceLog.entryLog();
        if (sSettingsConstantsValue == null) {
            sSettingsConstantsValue = new SettingsValueConstants();
            sSettingsValue = settingsValueMapConstant();
        }
        TraceLog.exitLog();
        return sSettingsConstantsValue;
    }

    public ArrayMap<Integer, Integer> getSettings() {
        return sSettingsValue;
    }

    /**
     * @breif Method used to set radio settings data
     * @param settingsValue : Settings list
     */
    public void setSettings(ArrayMap<Integer, Integer> settingsValue) {
        sSettingsValue = settingsValue;
    }

    /**
     * @brief Contains property name corresponding with property value
     * @return HashMap : map list of property value.
     */
    private static ArrayMap<Integer, Integer> settingsValueMapConstant() {

        /**
         * @brief Member variable holds list of mapping data between property name and
         *        corresponding subcommand value
         */
        ArrayMap<Integer, Integer> map = new ArrayMap<>();
        map.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES, CONSTANT_INITIAL);

        map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES, CONSTANT_INITIAL);
        map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY, RadioConstants.ZERO_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES, RadioConstants.ONE_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_AVAILABILITY, RadioConstants.ONE_VALUE);


        return map;
    }
}
