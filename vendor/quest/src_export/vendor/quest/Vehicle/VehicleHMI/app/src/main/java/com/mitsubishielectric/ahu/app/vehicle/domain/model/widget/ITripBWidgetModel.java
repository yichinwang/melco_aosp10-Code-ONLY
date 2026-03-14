/**
 * @file        ITripBWidgetModel.java
 * @brief       ITripBWidgetModel class provides interface to connect with Trip service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripBWidgetPresenter;

/**
 * @brief ITripBWidgetModel class provides data to TripAWidgetFragment.
 */
public interface ITripBWidgetModel {

    /**
     * @brief Method to initialize the Vehicle service
     * @param context : Reference to the Context.
     */
    void initializeService(Context context);

    /**
     * @brief For adding main vehicle presenter
     * @param tripBWidgetPresenter : Instance  of TripWidgetPresenter
     */
    void addTripBWidgetPresenter(TripBWidgetPresenter tripBWidgetPresenter);

    /**
     * @brief Method to un-initialize the Vehicle service
     * @param context : Reference to the Context.
     */
    void unInitializeService(Context context);

}
