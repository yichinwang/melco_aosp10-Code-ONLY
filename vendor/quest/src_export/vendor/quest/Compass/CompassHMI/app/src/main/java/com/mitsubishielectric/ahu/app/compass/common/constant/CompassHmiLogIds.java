/**
 * @file       CompassHmiLogIds.java
 * @brief      CompassHmiLogIds class defines the Log Ids used in Compass HMI.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.common.constant;


/**
 * @brief CompassHmiLogIds class defines the Log Ids used in Compass HMI.
 */
public class CompassHmiLogIds {

    /**
     * Log Id's starting from 2000 for compass HMI
     */
    private static final int COMPASS_HMI_HEADER_ID_START = 2000;

    /**
     * CompassMainActivity Compass PRESENTER -> on update date no data
     */
    public static final int COMPASS_HMI_COMPASS_PRESENTER_UPDATE_DATE_NO_DATA
            = COMPASS_HMI_HEADER_ID_START + 1;

    /**
     * CompassMainActivity Compass UTIL -> for string resource handler exception
     */
    public static final int COMPASS_HMI_COMPASS_UTIL_STRING_EXCEPTION
            = COMPASS_HMI_HEADER_ID_START + 2;

    /**
     * CompassMainActivity Compass UTIL -> for string resource handler no data
     */
    public static final int COMPASS_HMI_COMPASS_UTIL_STRING_NO_DATA
            = COMPASS_HMI_HEADER_ID_START + 3;

    /**
     * CompassMainActivity Compass UTIL -> for image resource handler exception
     */
    public static final int COMPASS_HMI_COMPASS_UTIL_IMAGE_EXCEPTION
            = COMPASS_HMI_HEADER_ID_START + 4;

    /**
     * CompassMainActivity Compass UTIL -> for image resource handler no data
     */
    public static final int COMPASS_HMI_COMPASS_UTIL_IMAGE_NO_DATA
            = COMPASS_HMI_HEADER_ID_START + 5;

    /**
     * CompassMainActivity Compass Model -> update date null handler
     */
    public static final int COMPASS_HMI_COMPASS_MODEL_UPDATE_DATE_NULL_HANDLER
            = COMPASS_HMI_HEADER_ID_START + 6;

    /**
     * CompassMainActivity Compass Model -> update date no data
     */
    public static final int COMPASS_HMI_COMPASS_MODEL_UPDATE_DATE_NULL_DATA
            = COMPASS_HMI_HEADER_ID_START + 7;

    /**
     * CompassMainActivity Compass Model -> notify status null handler
     */
    public static final int COMPASS_HMI_COMPASS_MODEL_NOTIFY_STATUS_NULL_HANDLER
            = COMPASS_HMI_HEADER_ID_START + 8;

    /**
     * CompassMainActivity Compass Manager -> notify status data
     */
    public static final int COMPASS_HMI_COMPASS_MANAGER_NOTIFY_STATUS_DATA
            = COMPASS_HMI_HEADER_ID_START + 9;

    /**
     * CompassMainActivity Compass Manager -> on bind service success
     */
    public static final int COMPASS_HMI_COMPASS_MANAGER_BIND_SERVICE_SUCCESS
            = COMPASS_HMI_HEADER_ID_START + 10;

    /**
     * CompassMainActivity Compass Manager -> on bind service failure
     */
    public static final int COMPASS_HMI_COMPASS_MANAGER_BIND_SERVICE_FAIL
            = COMPASS_HMI_HEADER_ID_START + 11;

    /**
     * CompassMainActivity Compass Manager -> on service connected exception
     */
    public static final int COMPASS_HMI_COMPASS_MANAGER_ON_SERVICE_CONNECTED_EXCEPTION
            = COMPASS_HMI_HEADER_ID_START + 12;

    /**
     * CompassMainActivity Compass Manager -> on service disconnected exception
     */
    public static final int COMPASS_HMI_COMPASS_MANAGER_ON_SERVICE_DISCONNECTED_EXCEPTION
            = COMPASS_HMI_HEADER_ID_START + 13;

    /**
     * CompassMainActivity Compass Manager -> on notify date data
     */
    public static final int COMPASS_HMI_COMPASS_MANAGER_NOTIFY_DATE_DATA
            = COMPASS_HMI_HEADER_ID_START + 14;

    /**
     * CompassMainActivity Util -> drawable value for getCompassImage
     */
    public static final int COMPASS_HMI_COMPASS_UTIL_IMAGE_DRAWABLE
            = COMPASS_HMI_HEADER_ID_START + 15;

    /**
     * CompassMainActivity Util -> resouce string value from ResourceManager
     */
    public static final int COMPASS_HMI_COMPASS_UTIL_RESOURCE_STRING_ID
            = COMPASS_HMI_HEADER_ID_START + 16;

    /**
     * CompassMainActivity CompassFragment -> start degree
     */
    public static final int COMPASS_HMI_COMPASS_FRAGMENT_START_DEGREE
            = COMPASS_HMI_HEADER_ID_START + 17;

    /**
     * CompassMainActivity CompassFragment -> end degree
     */
    public static final int COMPASS_HMI_COMPASS_FRAGMENT_END_DEGREE
            = COMPASS_HMI_HEADER_ID_START + 18;

    /**
     * CompassMainActivity CompassFragment -> compass direction
     */
    public static final int COMPASS_HMI_COMPASS_FRAGMENT_DIRECTION
            = COMPASS_HMI_HEADER_ID_START + 19;

    /**
     * CompassMainActivity Compass Model -> day and date
     */
    public static final int COMPASS_HMI_COMPASS_MODEL_UPDATE_DATE_DAY_AND_DATE
            = COMPASS_HMI_HEADER_ID_START + 20;

    /**
     * CompassMainActivity Compass Model notifystatus -> direction
     */
    public static final int COMPASS_HMI_COMPASS_MODEL_NOTIFY_STATUS_DIRECTION
            = COMPASS_HMI_HEADER_ID_START + 21;

    /**
     * CompassMainActivity Compass Model notifystatus -> degree
     */
    public static final int COMPASS_HMI_COMPASS_MODEL_NOTIFY_STATUS_DIGREE
            = COMPASS_HMI_HEADER_ID_START + 22;

    /**
     * CompassMainActivity Compass Model notifystatus -> latitude
     */
    public static final int COMPASS_HMI_COMPASS_MODEL_NOTIFY_STATUS_LATITUDE
            = COMPASS_HMI_HEADER_ID_START + 23;

    /**
     * CompassMainActivity Compass Model notifystatus -> longitude
     */
    public static final int COMPASS_HMI_COMPASS_MODEL_NOTIFY_STATUS_LONGITUDE
            = COMPASS_HMI_HEADER_ID_START + 24;

    /**
     * CompassMainActivity Compass Model onCompassServiceConnected -> day and date
     */
    public static final int COMPASS_HMI_COMPASS_MODEL_ON_COMPASS_DAY_DATE
            = COMPASS_HMI_HEADER_ID_START + 25;

    /**
     * CompassMainActivity Compass Model onCompassServiceConnected -> longitude and latitude
     */
    public static final int COMPASS_HMI_COMPASS_MODEL_ON_COMPASS_LAT_LONG
            = COMPASS_HMI_HEADER_ID_START + 26;

    private CompassHmiLogIds() {
    }
}
