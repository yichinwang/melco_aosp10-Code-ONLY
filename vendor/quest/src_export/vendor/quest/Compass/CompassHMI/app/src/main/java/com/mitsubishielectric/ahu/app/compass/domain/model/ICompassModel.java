/**
 * @file       ICompassModel.java
 * @brief      This Class provides Interface details of CompassModel Class.
 *             The below interface methods will be available for other classes to update the
 *             CompassModel Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.compass.presentation.presenter.CompassPresenter;

/**
 * @brief This Class provides Interface details of CompassModel Class.
 *        The below interface methods will be available for other classes to update the
 *        CompassModel Class.
 */
public interface ICompassModel {

    /**
     * Interface to bindService the Compass service.
     * @param context : Context.
     */
    void bindService(Context context);

    /**
     * @brief Interface for adding main compass presenter.
     * @param compassPresenter : Instance  of CompassPresenter.
     */
    void addCompassPresenter(CompassPresenter compassPresenter);

    /**
     * @brief Interface to update change in date.
     * @param day : Current day.
     * @param date : Current date.
     */
    void updateDate(String day, String date);

    /**
     * @brief Interface to notify status change of direction.
     * @param direction : Current direction in which vehicle is moving.
     * @param degree : Current degree of direction.
     * @param latitude : Current latitude.
     * @param longitude : Current longitude.
     */
    void notifyStatus(String direction, int degree, double latitude, double longitude);

    /**
     * @brief Interface to unbind service.
     * @param context : Context.
     */
    void unbindService(Context context);

    /**
     * @brief Interface to compass service connected.
     */
    void onCompassServiceConnected();

    /**
     * @brief This method should call when config change to update locale.
     */
    void onLocaleChanged();

    /**
     * @brief This method should call when Day change.
     */
    void onDayChange();
}
