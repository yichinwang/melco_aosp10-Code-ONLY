/**
 * @file       IEngModeListView.java
 * @brief      This Class provides Interface details of EngModeListFragment Class.
 *             The below interface methods will be available for other classes to update the
 *             EngModeListListFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.view;

import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;

import java.util.List;

/**
 * @brief This Class provides Interface details of EngModeListFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        EngModeListFragment Class.
 */
public interface IEngModeListView {

    /**
     * @brief Interface to update the EngMode list item.
     *        Interface provided by EngModeListFragment Class to update the EngMode list
     *        items.
     * @param engModeListItems : List of EngModeList items that need to added in EngModeListFragment
     *                           Fragment.
     */
    void updateEngModeList(List<EngModeListItem> engModeListItems);


    /**
     * @brief Interface to load camera screen.
     * @param propertyId : property Id of the selected Item
     */
    void loadCameraScreen(int propertyId);

    /**
     * @brief Method to dismiss Progress Dialog
     */
    void dismissProgressBar();

    /**
     * @brief Method to display Toast message for download or restore status.
     * @param message : position of the list item
     */
    void displayToast(String message);

    /**
     * @brief Method to show Progress Dialog
     */
    void showProgressBar();


}
