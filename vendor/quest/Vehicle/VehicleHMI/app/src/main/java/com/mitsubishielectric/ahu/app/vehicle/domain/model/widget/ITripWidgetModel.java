/**
 * @file       ITripWidgetModel.java
 * @brief      ITripWidgetModel class provides notify interface definitions of
 *             TripWidgetModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Chinchu
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripWidgetPresenter;

/**
 * @brief ITripWidgetModel class provides interface definitions of TripWidgetModel class.
 */
public interface ITripWidgetModel {
    /**
     * @brief   Method to initialize the Vehicle service
     * @param  context : Reference to the Context.
     */
    void initializeService(Context context);

    /**
     * @brief For adding main vehicle presenter
     * @param tripWidgetPresenter : Instance  of TripWidgetPresenter
     */
    void addTripWidgetPresenter(TripWidgetPresenter tripWidgetPresenter);
}
