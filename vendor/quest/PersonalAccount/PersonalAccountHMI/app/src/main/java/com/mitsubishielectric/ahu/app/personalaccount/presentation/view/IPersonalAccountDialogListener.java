/**
 * @file        IProfileAllProfileTabView.java
 * @brief       This Class provides Interface details of Profile Preference fragment class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief This Class provides Interface details of Dialog fragment class.
 *        The below interface methods will be available for other classes to update the
 *        Dialog fragment Class.
 */
public interface IPersonalAccountDialogListener {

    /**
     * @brief Interface to notify dialog is loaded successfully.
     */
    void onDialogLoaded();

    /**
     * Interface to notify dialog is dismissed.
     */
    void onDismiss();

}
