/**
 * @file      ITripBWidgetDetailModel.java
 * @brief     ITripBWidgetDetailModel class provides notify interface definitions of
 *            TripBWidgetDetailModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripBWidgetDetailsPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripBWidgetPresenterNotify;

/**
 *@brief ITripBWidgetDetailModel class provides notify interface definitions of TripBWidgetDetailModel
 */
public interface ITripBWidgetDetailModel {


    /**
     * @brief Interface to add instance of  ITripWidgetPresenterNotify.
     * @param tripBWidgetPresenterNotify : Instance of  ITripBWidgetPresenterNotify.
     */
    void addPresenterListener(ITripBWidgetPresenterNotify tripBWidgetPresenterNotify);

    /**
     * @brief Interface to set context.
     * @param context : Context of application.
     */
    void setContext(Context context);

    /**
     * @brief  Interface to get get Average ConsumptionTrip.
     * @return String:  value for Average Consumption.
     */
    String getAvgConsumption();

    /**
     * @brief Interface to get Avg Speed of Trip.
     * @return String: value for Average Speed.
     */
    String getAvgSpeed();

    /**
     * @brief Interface to get Travel Time of Trip.
     * @return String: value for Travel Time.
     */
    String getTravelTime();

    /**
     * @brief Interface to get Avg Distance of Trip.
     * @return String: value for Distance.
     */
    String getAvgDistance();

    /**
     * @brief Interface to get reset currently active  trip.
     */
    void resetTrip();

    /**
     * @brief  Method to check whether all values are coming or not
     * @return int : Status  of reset button whether it is present or not
     */
    boolean checkResetValue();

    /**
     * @brief For adding  TripWidgetDetailPresenter
     * @param tripBWidgetPresenter : Instance  of TripBWidgetDetailPresenter
     */
    void addTripBWidgetPresenter(ITripBWidgetDetailsPresenter tripBWidgetPresenter);

    /**
     * @brief Removes the Trip Service Listener.
     */
    void removeTripListener();
}
