/**
 * @file      ITripBWidgetPresenter.java
 * @brief     ITripBWidgetPresenter class contains the interface from TripBWidgetPresenter to
 *            TripBWidgetModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

/**
 *@brief ITripBWidgetPresenter class contains the interface from ITripBWidgetPresenter,TripBWidgetModel
 */
public interface ITripBWidgetPresenter {

    /**
     * @brief Interface provided by TripBWidgetPresenter Class to load the tabs for widget.
     */
    void addTrip();

    /**
     * @brief Method to initialize the Presenter
     * @param context : Reference to the Context.
     */
    void initialize(Context context);

    /**
     * @brief Method to un-initialize the Vehicle service
     * @param context : Reference to the Context.
     */
    void unInitializeService(Context context);


}