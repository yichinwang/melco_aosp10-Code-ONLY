/**
 * @file       IEngModeDetailView.java
 * @brief      This Class provides Interface details of EngModeDetailsFragment Class.
 *             The below interface methods will be available for other classes to update the
 *             EngModeDetailsFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.view;

import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;

import java.util.List;

/**
 * @brief This Class provides Interface details of EngModeDetailsFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        EngModeDetailsFragment Class.
 */
public interface IEngModeDetailView {

    /**
     * @brief Interface to update engineering mode Detail list.
     * @param engModeListItems : ArrayList engineering mode list item
     */
    void updateEngModeDetailList(List<EngModeListItem> engModeListItems);

    /**
     * @brief Interface to update changed engineering mode detail list.
     * @param engModeListItems : ArrayList  List of engineering mode detail.
     */
    void updateChangedEngModeDetails(List<EngModeListItem> engModeListItems);

    /**
     * @brief Interface to update changed engineering mode list.
     * @param engModeDetailList : ArrayList  List of engineering mode list.
     */
    void updateListDetails(List<EngModeListItem> engModeDetailList);

    /**
     * @brief Method to load the Sub detail list of EngMode Items
     * @param position : position of the list item
     */
    void showScreen(int position);

    /**
     * @brief Method to show Progress Dialog
     */
    void showProgressBar();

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
     * @brief Interface to notify broadcastCount.
     * @param broadcastCount : count of Items
     */
    void notifyResultCountToProgress(int broadcastCount);

    /**
     * @brief Interface to update progress.
     */
    void updateProgress();

    /**
     * @brief Method to handle back button pressed.
     */
    void onBackButtonPressed();

}
