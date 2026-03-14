/**
 * @file      IBackPressView.java
 * @brief     Interface for PhoneBookPresenter and its fragments
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shanooj Puthiya
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief   This Interface class is used for the communication between PhoneBookPresenter
 *          and ints Fragments.
 */
public interface IBackPressView {

    /**
     * @brief   This Interface method will invoke when a back press event received from service.
     */
    default void onBackPressed(){
        // Do Nothing
    }
}
