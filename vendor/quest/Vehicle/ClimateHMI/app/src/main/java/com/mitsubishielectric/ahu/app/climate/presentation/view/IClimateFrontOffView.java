/**
 * @file        IClimateFrontOffView.java
 * @brief       This Class provides Interface details of Climate Front Off Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Nagarjuna
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view;

import android.graphics.drawable.Drawable;

/**
 * @brief This Class provides Interface details of Climate Front Off Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Climate Front Off Fragment Class.
 */
public interface IClimateFrontOffView {

    /**
     * @brief Interface to update max defrost view
     *        Interface provided by Climate Front Base Fragment Class to update max defrost view.
     * @param color : Status of max defrost
     * @param statusMaxDefrost status of max defrost
     */
    void updateMaxDefrostView(int color, boolean statusMaxDefrost);

    /**
     * @brief Interface to update max defrost view
     *        Interface provided by Climate Front Base Fragment Class to update front defrost view.
     * @param color : Status of front defrost
     * @param statusFronDefrost status of front defrost
     */
    void updateFrontDefrostView(int color, boolean statusFronDefrost);

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     * @param color : Status of rear defrost status
     * @param statusRearDefrost status of rear defrost
     */
    void updateRearDefrostView(int color, boolean statusRearDefrost);

    /**
     * @brief Interface to update max defrost view
     *        Interface provided by Climate Front Base Fragment Class to update max defrost view.
     */
    void showMaxDefrostView();

    /**
     * @brief Interface to update max defrost view
     *        Interface provided by Climate Front Base Fragment Class to update max defrost view.
     */
    void hideMaxDefrostView();

    /**
     * @brief Interface to update max defrost view
     *        Interface provided by Climate Front Base Fragment Class to update front defrost view.
     */
    void showFrontDefrostView();

    /**
     * @brief Interface to update max defrost view
     *        Interface provided by Climate Front Base Fragment Class to update front defrost view.
     */
    void hideFrontDefrostView();

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     */
    void showRearDefrostView();

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     */
    void hideRearDefrostView();

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    void updateWlSyncFeature(boolean isAvailable, int status);

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    void updateWlBlowerFeature(boolean isAvailable, int status);

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    void updateWlAutoFeature(boolean isAvailable, int status);

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    void updateWlRecirculationFeature(boolean isAvailable, int status);

    /**
     * @brief Method to update the recirculation drawable.
     * @param isAvailable Feature is available or not.
     * @param drawable Current feature status.
     */
    void updateRecirculationDrawable(boolean isAvailable, Drawable drawable);

    /**
     * @breif Method to un register observer.
     */
    void unregisterObserver();


    /**
     * @breif Method to register observer.
     */
    void registerObserver();

}
