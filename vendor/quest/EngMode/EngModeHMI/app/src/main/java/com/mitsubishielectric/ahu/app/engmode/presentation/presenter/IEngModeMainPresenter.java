/**
 * @file       IEngModeMainPresenter.java
 * @brief      IEngModeMainPresenter class contains the interface from
 *             EngModeMainPresenter to EngModeMainModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

import android.content.Context;

/**
 * @brief IEngModeMainPresenter class contains the interface from
 *         EngModeMainPresenter to EngModeMainModel.
 */
public interface IEngModeMainPresenter {

    /**
     * @brief Interface to load EngMode list view.
     */
    void loadEngModeListView();

    /**
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();

    /**
     * @brief Interface to reset the screen to main list.
     */
    void resetScreenToMainList();

    /**
     * @brief Method to initialize the Presenter
     * @param context : Reference to the Context.
     */
    void initialize(Context context);

    /**
     * @brief Interface to unbind all connected Services.
     * @param context : Context of current class
     */
    void unBindService(Context context);


    /**
     * @brief Method to initialize the only Personal Account service
     * @param context : Reference to the Context.
     */
    void initializePerAccService(Context context);

    /**
     * @brief Request for unbinding Personal Account Service
     * @param context : Context of current class
     */
    void deInitializePerAccService(Context context);
}
