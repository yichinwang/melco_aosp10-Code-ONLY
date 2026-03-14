/**
 * @file        DialpadItemClickListener.java
 * @brief       Interface class used to communicate EditNumberDialpadAdapter with EditNumberDialogFragment .
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aju P
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * Interface used to communicate DND settings list item clicks to EditNumberDialpadFragment.
 */
public interface DialpadItemClickListener {
    /**
     * @brief This function is triggered when clicks on EditNumberDialpadAdapter.
     * @param data : Device Id of the particular device.
     */
    void onItemClick(String data);
}
