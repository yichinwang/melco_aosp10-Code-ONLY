/**
 * @file       IStatusUpdater.java
 * @brief      IStatusUpdater class provides all functionality related to status bar.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.statusbar;

import android.content.Context;

/**
 * @brief Interface of the constant
 */
public interface IStatusUpdater {
    /*
     * Instance of the constant*/
    String TEMP_LEFT_LOG = "Temp left updated.";

    /*
     * Instance of the constant*/
    String TEMP_RIGHT_LOG = "Temp right updated.";

    /*
     * Instance of the constant*/
    String HEATED_SEAT_LEFT_LOG = "Heated seat left updated.";

    /*
     * Instance of the constant*/
    String HEATED_SEAT_RIGHT_LOG = "Heated seat right updated.";

    /*
     * Instance of the constant*/
    String VENTED_SEAT_LEFT_LOG = "Vented seat left updated.";

    /*
     * Instance of the constant*/
    String VENTED_SEAT_RIGHT_LOG = "Vented seat right updated.";

    /*
     * Instance of the constant*/
    String HEATED_STEERING_LEFT_LOG = "Heated steering left updated.";

    /*
     * Instance of the constant*/
    String HEATED_STEERING_RIGHT_LOG = "Heated steering right updated.";

    /**
     * @breif Method to update the current context.
     * @param context Current context instance.
     */
    void setContext(Context context);

    /**
     * @brief Method to update the temp changed.
     * @param zone Zone.
     * @param tempIndex Temp change value.
     * @param powerStatus Current power status. On or Off
     */
    void updateTemp(int zone, int tempIndex, boolean powerStatus);

    /**
     * @brief Method to update the temp changed.
     * @param zone Zone.
     * @param status Temp change value.
     */
    void updateHeatedSeat(int zone, int status);

    /**
     * @brief Method to update the temp changed.
     * @param zone Zone.
     * @param status Temp change value.
     */
    void updateVentedSeat(int zone, int status);

    /**
     * @brief Method to update the temp changed.
     * @param status Temp change value.
     */
    void updateHeatedWheel(int status);

    /**
     * @brief Method to add empty view to steering wheel.
     * @param featureId Temp change value.
     */
    void handleFeatureNotAvailable(int featureId);

    /**
     * @brief Method to update the empty seat view.
     * @param zone Zone.
     */
    void updateSeatNotAvailable(int zone);
}
