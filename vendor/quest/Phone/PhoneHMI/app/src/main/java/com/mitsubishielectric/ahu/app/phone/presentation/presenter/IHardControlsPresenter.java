/**
 * @file        IHardControlsPresenter.java
 * @brief       Presenter Interface for handling HardControlsPresenter class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import com.mitsubishielectric.ahu.app.phone.presentation.view.IHardControlsView;

/**
 * @brief This interface is used to pass HardControls details to views.
 */
public interface IHardControlsPresenter {

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief The function is to add the view.
     * @param hardControlsView : View class reference
     */
    void addHardControlsStateChangeListener(IHardControlsView hardControlsView);

    /**
     * @brief The function is to remove the view
     * @param hardControlsView : View class object to be removed.
     */
    void removeHardControlsStateChangeListener(IHardControlsView hardControlsView);

}
