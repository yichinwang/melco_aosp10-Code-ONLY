/**
 * @file      ITripAWidgetDetailsModel.java
 * @brief     ITripAWidgetDetailsModel class provides notify interface definitions of
 *            TripAWidgetDetailsModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripAWidgetDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripWidgetPresenterNotify;

/**
 *@brief ITripAWidgetDetailsModel class provides notify interface definitions of TripAWidgetDetailsModel
 */
public interface ITripAWidgetDetailsModel {


    /**
     * @brief Interface to add instance of  ITripWidgetPresenterNotify.
     * @param tripWidgetPresenterNotify : Instance of  ITripWidgetPresenterNotify.
     */
    void addPresenterListener(ITripWidgetPresenterNotify tripWidgetPresenterNotify);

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
     * @brief Interface to get current consumption.
     * @return String : Current consumption value.
     */
    String getCurrentConsumption();

    /**
     * @brief Interface to get range value.
     * @return String : Range value.
     */
    String getRange();

    /**
     * @brief Interface to get reset currently active  trip.
     */
    void resetTrip();

    /**
     * @brief Interface to check Trip should have base display.
     * @return boolean : Status of base display.
     */
    boolean isBaseDisplay();

    /**
     * @brief  Method to check whether all values are coming or not
     * @return int : Status  of reset button whether it is present or not
     */
    boolean checkResetValue();

    /**
     * @brief For adding  TripAWidgetDetailPresenter
     * @param tripAWidgetPresenter : Instance  of TripAWidgetDetailPresenter
     */
    void addTripAWidgetPresenter(ITripAWidgetDetailPresenter tripAWidgetPresenter);

    /**
     * @brief Removes the Trip Service Listener.
     */
    void removeTripListener();
}
