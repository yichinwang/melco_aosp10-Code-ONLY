/**
 * @file      ITripBWidgetDetailsPresenter.java
 * @brief     ITripBWidgetDetailsPresenter class contains the interface from
 *            TripBWidgetDetailPresenter to TripBWidgetDetailModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

/**
 * @brief ITripBWidgetDetailsPresenter class contains the interface from
 *        ITripBWidgetDetailsPresenter to TripBWidgetDetailModel.
 */
public interface ITripBWidgetDetailsPresenter {

    /**
     * @brief Interface to load trip details.
     */
    void loadTripDetails(Context context);

    /**
     * @brief Interface to reset trip.
     */
    void resetTrip();

    /**
     * @brief Get reset button visibility according to  values fetch from service
     * @return boolean : status of active trip
     */
    boolean checkTripStatus();

    /**
     * @brief Removes the Trip Service Listener.
     */
    void removeTripListener();
}


