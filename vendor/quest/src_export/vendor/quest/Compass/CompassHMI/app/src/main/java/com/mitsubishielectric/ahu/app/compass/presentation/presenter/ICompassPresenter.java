/**
 * @file       ICompassView.java
 * @brief      This Class provides Interface details of CompassPresenter Class.
 *             The below interface methods will be available for other classes to update the
 *             CompassPresenter Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.presentation.presenter;

import android.content.Context;

/**
 * @brief      This Class provides Interface details of CompassPresenter Class.
 *             The below interface methods will be available for other classes to update the
 *             CompassPresenter Class.
 */
public interface ICompassPresenter {

    /**
     * @brief Interface to update date.
     *        Interface provided by CompassPresenter Class to update date.
     * @param day : Current day.
     * @param date : Current date.
     */
    void updateDate(String day, String date);

    /**
     * @brief Interface to update changed direction.
     *        Interface provided by CompassPresenter Class to update direction change.
     * @param direction : Current direction in which vehicle is moving.
     * @param degree : Current degree of direction.
     * @param latitude : Current latitude.
     * @param longitude : Current longitude.
     */
    void updateDirectionChange(String direction, int degree, String latitude, String longitude);

    /**
     * @brief Interface to bindService the Presenter.
     * @param context : Context.
     */
    void bindService(Context context);

    /**
     * @brief Interface to unbind service.
     * @param context : Context.
     */
    void unbindService(Context context);

    /**
     * @brief This method should call when config change to update locale.
     */
    void onLocaleChange();

    /**
     * @brief Reset view on locale change
     */
    void reSetView();

    /**
     * @brief This method should call when Day change.
     */
    void onDayChange();
}
