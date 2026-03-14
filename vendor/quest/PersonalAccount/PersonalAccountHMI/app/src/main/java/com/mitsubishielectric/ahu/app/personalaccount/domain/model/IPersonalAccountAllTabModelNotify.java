/**
 * @file        IPersonalAccountAllTabModelNotify.java
 * @brief       This Class provides Interface details of Profile All tab Model Notify Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

/**
 * @brief This Class provides Interface details of Profile All Tab Model Notify Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile All Tab Presenter Class.
 */
public interface IPersonalAccountAllTabModelNotify {

    /**
     * @brief Interface to notify distraction status to presenter.
     * @param distractionStatus : Status of Distraction.
     */
    void onDistractionStatusChanged(int distractionStatus);

    /**
     * @brief Interface to notify valet mode status to presenter
     * @param valetModeStatus : Status of valet mode
     */
    void onValetModeStatusChanged(int valetModeStatus);

    /**
     * @brief Interface to notify ign off status to presenter.
     */
    void onIgnOffEvent();

}
