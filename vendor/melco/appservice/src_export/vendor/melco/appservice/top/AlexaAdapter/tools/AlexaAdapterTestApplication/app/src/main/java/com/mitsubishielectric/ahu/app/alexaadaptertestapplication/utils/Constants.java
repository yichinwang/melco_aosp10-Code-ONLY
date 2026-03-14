/**
 * @file       Constants.java
 * @brief      Constants will hold constants used throughout this app.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;

import androidx.annotation.StringDef;

public interface Constants {
    /**
     * Constants which represents item id in test_data_api.xml and test_data_operations.xml.
     * Always update ids when a new item is added in any of the xml file.
     */
    public @interface ItemId {
        int ITEM_TD_2001 = 2001;
        int ITEM_TD_2002 = 2002;
        int ITEM_TD_2003 = 2003;
        int ITEM_TD_2004 = 2004;
        int ITEM_TD_2005 = 2005;
        int ITEM_TD_2006 = 2006;
        int ITEM_TD_2007 = 2007;
        int ITEM_TD_2008 = 2008;
        int ITEM_TD_2009 = 2009;
        int ITEM_TD_2010 = 2010;
        int ITEM_TD_2011 = 2011;
        int ITEM_TD_2012 = 2012;
        int ITEM_TD_2013 = 2013;
        int ITEM_TD_2014 = 2014;
        int ITEM_TD_2015 = 2015;
        int ITEM_TD_2016 = 2016;
        int ITEM_TD_2017 = 2017;
        int ITEM_TD_2018 = 2018;
        int ITEM_TD_2019 = 2019;
        int ITEM_TD_2020 = 2020;
        int ITEM_TD_2021 = 2021;
        int ITEM_TD_2022 = 2022;
        int ITEM_TD_2023 = 2023;
        int ITEM_TD_2024 = 2024;
        int ITEM_TD_2025 = 2025;
        int ITEM_TD_2026 = 2026;
        int ITEM_TD_2027 = 2027;
        int ITEM_TD_2028 = 2028;
        int ITEM_TD_2029 = 2029;
        int ITEM_TD_2030 = 2030;
        int ITEM_TD_2031 = 2031;
        int ITEM_TD_2032 = 2032;
        int ITEM_TD_2033 = 2033;
        int ITEM_TD_2034 = 2034;
        int ITEM_TD_2035 = 2035;
        int ITEM_TD_2036 = 2036;
        int ITEM_TD_2037 = 2037;
        int ITEM_TD_2038 = 2038;
        int ITEM_TD_2039 = 2039;
        int ITEM_TD_2040 = 2040;
        int ITEM_TD_2041 = 2041;
        int ITEM_TD_2042 = 2042;
        int ITEM_TD_2043 = 2043;
        int ITEM_TD_2044 = 2044;
        int ITEM_TD_2045 = 2045;
        int ITEM_TD_2046 = 2046;
        int ITEM_TD_2047 = 2047;
        int ITEM_TD_2048 = 2048;
        int ITEM_TD_2049 = 2049;
        int ITEM_TD_2050 = 2050;
        int ITEM_TD_2051 = 2051;
        int ITEM_TD_2052 = 2052;
        int ITEM_TD_2053 = 2053;
        int ITEM_TD_2054 = 2054;
        int ITEM_TD_2055 = 2055;
        int ITEM_TD_2056 = 2056;
        int ITEM_TD_2057 = 2057;
        int ITEM_TD_2058 = 2058;
        int ITEM_TD_2059 = 2059;
        int ITEM_TD_2060 = 2060;
        int ITEM_TD_2061 = 2061;
        int ITEM_TD_2062 = 2062;
        int ITEM_TD_2063 = 2063;
    }

    /**
     * Constants to represent true and false.
     */
    boolean VALUE_TRUE = true;
    boolean VALUE_FALSE = false;

    /**
     * Constants to represent API path in logs.
     */
    String ALEXA_APP_ALEXA_ADAPTER = "AlexaApp => AlexaAdapter";
    String MEDIA_APP_ALEXA_ADAPTER = "MediaApp => AlexaAdapter";
    String ALEXA_ADAPTER_MEDIA_APP = "AlexaAdapter => MediaApp";
    String ALEXA_ADAPTER_ALEXA_APP = "AlexaAdapter => AlexaApp";
    String MEDIA_APP_ALEXA_APP = "MediaApp => AlexaApp";
    String ALEXA_APP_MEDIA_APP = "AlexaApp => MediaApp";
    String ALEXA_ADAPTER_DVM = "AlexaAdapter => DVM";
    String ALEXA_DVM_ADAPTER = "DVM => AlexaAdapter";

    /**
     * Constants for package name and class names
     */
    String ALEXA_ADAPTER_PKG = "com.mitsubishielectric.ahu.appservice.alexaadapterservice";
    String ALEXA_ADAPTER_SRV_CLASS = "com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterService";
    String ALEXA_TEST_APP_PKG = "com.mitsubishielectric.ahu.app.alexaadaptertestapplication";
    String MEDIA_BROWSER_SERVICE_CLASS
            = "com.mitsubishielectric.ahu.app.alexaadaptertestapplication.media.AlexaMediaBrowserService";
    String ACTION_CLOSE_BROADCAST
            = "com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CLOSE_ALEXA_SESSION";
    String ALEXA_ADAPTER_PACKAGE
            = "com.mitsubishielectric.ahu.appservice.alexaadapterservice";
    String DEVICE_MANAGET_PERMISSION
            = "com.mitsubishielectric.ahu.appservice.devicemanagerservice.ACCESS_DEVICEMANAGER_BROADCAST";

    /**
     * Constants for play control action.
     */
    @StringDef(value = {PlayControllerAction.LOOP_ACTION, PlayControllerAction.THUMPS_DOWN_ACTION,
            PlayControllerAction.SHUFFLE_ACTION, PlayControllerAction.THUMPS_UP_ACTION})
    public @interface PlayControllerAction {
        String THUMPS_UP_ACTION = "THUMPS_UP_ACTION";
        String THUMPS_DOWN_ACTION = "THUMPS_DOWN_ACTION";
        String LOOP_ACTION = "LOOP_ACTION";
        String SHUFFLE_ACTION = "SHUFFLE_ACTION";
    }

    /**
     * Constants for comparing expected input value.
     */
    @interface InputValue {
        String INPUT_1_MINUS = "-1";
        String INPUT_0 = "0";
        String INPUT_1 = "1";
        String INPUT_2 = "2";
        String INPUT_3 = "3";
    }

    /**
     * Constants for adding logs for Play control.
     */
    @interface PlayControlString {
        String PLAY_PAUSE = "PLAY_PAUSE";
        String NEXT = "NEXT";
        String PREVIOUS = "PREVIOUS";
        String SHUFFLE = "SHUFFLE";
        String LOOP = "LOOP";
        String THUMBS_UP = "THUMBS_UP";
        String THUMBS_DOWN = "THUMBS_DOWN";
        String PROGRESS_BAR = "PROGRESS_BAR";
    }
}
