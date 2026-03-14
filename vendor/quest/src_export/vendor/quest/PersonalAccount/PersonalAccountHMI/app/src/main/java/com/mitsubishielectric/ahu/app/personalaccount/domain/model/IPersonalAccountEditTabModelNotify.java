/**
 * @file        IProfileEditTabModelNotify.java
 * @brief       This Class provides Interface details of Profile Edit Model Notify Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

/**
 * @brief This Class provides Interface details of Profile Edit Tab Notify Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Edit Tab Presenter Class.
 */
public interface IPersonalAccountEditTabModelNotify {

    /**
     * @brief Interface to notify distraction status to presenter.
     * @param distractionStatus : Status of Distraction.
     */
    void onDistractionStatusChanged(int distractionStatus);

    /**
     * @brief Interface to notify scroll status to presenter.
     */
    void onScrollEnter();

    /**
     * @brief Interface to notify scroll status to presenter.
     * @param stepSize : steps according to the scroll.
     */
    void onScrollLeft(int stepSize);

    /**
     * @brief Interface to notify scroll status to presenter.
     * @param stepSize : steps according to the scroll.
     */
    void onScrollRight(int stepSize);

    /**
     * @brief Interface to notify screen off status to presenter.
     */
    void onScreenOffEvent();

    /**
     * @brief Interface to update edit tab ui by initiated memory recall
     */
    void onUpdateEditTabUiByInitiatedMemoryRecalls();


}
