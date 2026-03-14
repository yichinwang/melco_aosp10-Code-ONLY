/**
 * @file        VehicleSettingManager.java
 * @brief       Class used to store the vehicle setting data.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Al Ameen
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.vehiclefunction;


/**
 * Class used to store the vehicle setting data.
 */
public class VehicleSettingManager {

    /**
     * Instance of VehicleSettingManager.
     */
    private static VehicleSettingManager sSettingManager;

    /**
     * The constant for enabled.
     */
    private static final int ENABLED = 1;

    /**
     * Variable to store the touch beep status.
     */
    private int mTouchScreenBeepValue;

    /**
     * Variable to store the GeolocationValue
     */
    private int mGeolocationValue;

    /**
     * Method to get the instance of VehicleSettingManager.
     *
     * @return VehicleSettingManager instance.
     */
    public static VehicleSettingManager getInstance() {

        if (sSettingManager == null) {
            sSettingManager = new VehicleSettingManager();
        }
        return sSettingManager;
    }

    /**
     * Method to store the touch screen beep status.
     *
     * @param touchScreenBeepValue The screen beep status.
     */
    public void setTouchScreenBeepValue(int touchScreenBeepValue) {
        this.mTouchScreenBeepValue = touchScreenBeepValue;
    }

    /**
     * Method to store the geolocationValue
     *
     * @param geolocationValue geolocationValue.
     */
    void setGeolocationValue(int geolocationValue) {
        this.mGeolocationValue = geolocationValue;
    }

    /**
     * Method to get the status of touch screen beep.
     *
     * @return touch screen beep status.
     */
    public boolean isTouchScreenBeepEnabled() {
        return mTouchScreenBeepValue == ENABLED;
    }

    /**
     * Method to get GeolocationValue
     *
     * @return GeolocationValue.
     */
    public int getGeolocationValue() {
        return mGeolocationValue;
    }
}
