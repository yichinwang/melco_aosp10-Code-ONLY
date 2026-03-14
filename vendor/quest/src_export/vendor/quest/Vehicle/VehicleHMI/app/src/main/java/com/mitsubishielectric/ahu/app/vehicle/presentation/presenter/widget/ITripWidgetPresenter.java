/**
 * @file      ITripWidgetPresenter.java
 * @brief     TripWidgetPresenter class contains the interface from TripWidgetPresenter to
 *            TripWidgetModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Chinchu
 */


package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

/**
 *@brief ITripWidgetPresenter class contains the interface from ITripWidgetPresenter,TripWidgetModel
 */
public interface ITripWidgetPresenter {
    /**
     * @brief Interface provided by TripWidgetPresenter Class to load the tabs for widget.
     */
    void addTrip();

    /**
     * @brief Method to initialize the Presenter
     * @param context : Reference to the Context.
     */
    void initialize(Context context);


}
