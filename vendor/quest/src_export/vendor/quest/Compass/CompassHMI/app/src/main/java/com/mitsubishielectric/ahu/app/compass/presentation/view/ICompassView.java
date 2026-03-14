/**
 * @file       ICompassView.java
 * @brief      This Class provides Interface details of CompassFragment Class.
 *             The below interface methods will be available for other classes to update the
 *             CompassFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.presentation.view;

/**
 * @brief This Class provides Interface details of CompassFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        CompassMainActivity Class.
 */
public interface ICompassView {

    /**
     * @brief Interface to set day and date.
     *        Interface provided by CompassFragment Class to update day and date.
     * @param day : Current day
     * @param date : Current date
     */
    void setDayAndDate(String day, String date);

    /**
     * @brief Interface to update changed direction in view.
     *        Interface provided by CompassFragment Class to update direction change.
     * @param direction : Current direction in which vehical is moving.
     * @param degree : Current degree of direction.
     */
    void updateDirection(String direction, int degree);

    /**
     * @brief Interface to update latitude and longitude in view.
     *        Interface provided by CompassFragment Class to update latitude and longitude.
     * @param latitude : Current latitude.
     * @param longitude : Current longitude.
     */
    void updateLatitudeAndLongitude(String latitude, String longitude);

    /**
     * @brief Method to reset view on language change
     */
    void reSetView();
}
