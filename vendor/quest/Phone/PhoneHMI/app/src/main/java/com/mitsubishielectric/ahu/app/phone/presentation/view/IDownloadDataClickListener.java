/**
 * @file        IDownloadDataClickListener.java
 * @brief       Interface class used to communicate download data item click.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief This is an interface class used to communicate Device settings list item clicks to
 *        fragment.
 */
public interface IDownloadDataClickListener {

    /**
     * @brief This method is used for loading fragment based on download data item click.
     */
    void onDownloadDataItemClick();

    /**
     * @brief This method is handle when user clicks on Emergency item.
     */
    void onEmergencyItemClicked();

    /**
     * @brief This method is handle when user clicks on Emergency settings.
     */
    void onEmergencySettingsClicked();

    /**
     * @brief This method is handle when user clicks on Towing item.
     */
    void onTowingItemClicked();

    /**
     * @brief This method is handle when user clicks on Towing settings.
     */
    void onTowingSettingsClicked();
}