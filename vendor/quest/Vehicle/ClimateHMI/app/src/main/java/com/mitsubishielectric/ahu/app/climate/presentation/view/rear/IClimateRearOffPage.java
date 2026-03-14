/**
 * @file        IClimateRearOffPage.java
 * @brief       This Class provides Interface details of Climate rear Off Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.rear;

/**
 * @brief This Class provides Interface details of Climate Rear Off Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Climate Rear Off Fragment Class.
 */
public interface IClimateRearOffPage  {

    /**
     * @breif Method to init the presenter.
     */
    void initPresenter();

    /**
     * @brief Interface to update max defrost view
     *        Interface provided by Climate Front Base Fragment Class to update max defrost view.
     * @param color : Status of max defrost
     * @param statusMaxDefrost status of max defrost
     */
    void updateMaxDefrostView(int color, boolean statusMaxDefrost);

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     * @param color : Status of rear defrost status
     * @param statusRearDefrost status of rear defrost
     */
    void updateRearDefrostView(int color, boolean statusRearDefrost);

    /**
     * @brief Interface to update lock status view
     *        Interface provided by Climate Front Base Fragment Class to update lock status view.
     * @param color : color for text
     * @param statusRearLock status of max defrost
     */
    void updateRearLockView(int color, boolean statusRearLock);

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
     * @brief method to show rear lock view
     */
    void showRearLockView();

    /**
     * @brief Method to update hide rear lock view
     */
    void hideRearLockView();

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

}
