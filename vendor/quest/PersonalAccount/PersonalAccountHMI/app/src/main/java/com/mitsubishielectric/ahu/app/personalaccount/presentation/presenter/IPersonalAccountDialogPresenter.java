/**
 * @file        IProfileEditTabView.java
 * @brief       This Class provides Interface details of Profile Edit-Tab Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 * ALL RIGHTS RESERVED
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

/**
 * @brief This Class provides Interface details of Profile Edit-Tab Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Edit-Tab Fragment Class.
 */
public interface IPersonalAccountDialogPresenter {

    /**
     * @brief Interface to get Driver Distraction status..
     */
    void getDriverDistractionStatus();

    /**
     * @brief Interface to start observe profile properties.
     */
    void startObserving();

    /**
     * @brief Interface to stop observe profile properties.
     */
    void stopObserving();

    /**
     * @brief Interface to clear instance .
     */
    void nullifyInstance();

}
