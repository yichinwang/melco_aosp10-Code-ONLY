/**
 * @file        ClimateSeatBasePresenter.java
 * @brief       ClimateSeatBasePresenter provide interface for the Climate seat page ans model class
 *              for view changes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat;

import android.content.Context;

/**
 * @breif Interface class for the Climate seat base presenter.
 */
public interface IClimateSeatBasePresenter {

    /**
     * @breif method load the view and bind the initiate the climate bind service.
     * @param context Current activity context.
     */
    void loadView(Context context);

    /**
     * @brief Method to update the fragment stop observer.
     * @param context Current activity context.
     */
    void deActivePage(Context context);

    /**
     * @breif Method to update the initial state.
     */
    void updateInitialState();

    /**
     * @brief Interface to notify start of climate property observation.
     */
    void startObserving();

    /**
     * @brief Interface to notify stop of climate property observation.
     */
    void stopObserving();

    /**
     * @brief Method to set the climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    void setClimateVisibility(boolean visibilityStatus);
}
