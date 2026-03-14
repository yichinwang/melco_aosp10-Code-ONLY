/**
 * @file        ITripAWidgetModel.java
 * @brief       ITripAWidgetModel class provides interface to connect with Trip service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripAWidgetPresenter;


/**
 * @brief ITripAWidgetModel class provides data to TripAWidgetFragment.
 */
public interface ITripAWidgetModel {

    /**
     * @param context : Reference to the Context.
     * @brief Method to initialize the Vehicle service
     */
    void initializeService(Context context);

    /**
     * @brief Method to un-initialize the Vehicle service
     * @param context : Reference to the Context.
     */
    void unInitializeService(Context context);

    /**
     * @param tripAWidgetPresenter : Instance  of TripAWidgetPresenter
     * @brief For adding main vehicle presenter
     */
    void addTripAWidgetPresenter(TripAWidgetPresenter tripAWidgetPresenter);

}
