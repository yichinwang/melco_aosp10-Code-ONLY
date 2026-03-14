/**
 * @file       IhvacAutoBasePresenter.java
 * @brief      IhvacAutoBasePresenter presenter class to provide HVAC android auto page.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.androidauto;

import android.content.Context;

/**
 * @breif Interface class to provide the structure of the class.
 */
public interface IhvacAutoBasePresenter {

    /**
     * @brief Method to register observer.
     */
    void onRegisterObserver();

    /**
     * @brief Method to register un_observer.
     */
    void unRegisterObserver();

    /**
     * @brief Method to bind service.
     */
    void bindService(Context context);

    /**
     * @brief Method to un-bind service.
     */
    void unBindService(Context context);

}
