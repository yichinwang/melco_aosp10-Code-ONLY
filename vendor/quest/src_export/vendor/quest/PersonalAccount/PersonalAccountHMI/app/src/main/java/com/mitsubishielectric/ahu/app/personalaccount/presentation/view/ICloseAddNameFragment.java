/**
 * @file        ICloseAddNameFragment.java
 * @brief       This Class provides Interface for clearing all fragments from profile setup popup .
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gayathri V
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief This Class provides Interface to  dismiss add name fragment
 */
public interface ICloseAddNameFragment {
    /**
     * @brief Interface to handle back button events from popup
     */
    void closeAddNameFragment();

    /**
     * @brief Interface to handle back button events from Dialog
     */
    void onBackToAddNewProfile();


}
