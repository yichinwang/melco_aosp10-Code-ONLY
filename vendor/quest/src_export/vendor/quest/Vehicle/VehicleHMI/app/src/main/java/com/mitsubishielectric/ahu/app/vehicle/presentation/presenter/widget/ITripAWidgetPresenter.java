/**
 * @file      ITripAWidgetPresenter.java
 * @brief     TripAWidgetPresenter class contains the interface from TripWidgetPresenter to
 *            TripWidgetModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Chinchu
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

/**
 *@brief ITripAWidgetPresenter class contains the interface from ITripAWidgetPresenter,TripAWidgetModel
 */
public interface ITripAWidgetPresenter {
    /**
     * @brief Interface provided by TripAWidgetPresenter Class to load the tabs for widget.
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
