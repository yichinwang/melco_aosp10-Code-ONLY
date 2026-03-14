/**
 * @file       IDealerModeDetailView.java
 * @brief      This Class provides Interface details of DealerModeDetailsFragment Class.
 *             The below interface methods will be available for other classes to update the
 *             DealerModeDetailsFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.view;

import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This Class provides Interface details of DealerModeDetailsFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        DealerModeDetailsFragment Class.
 */
public interface IDealerModeDetailView {

    /**
     * @brief Interface to update Dealer mode Detail list.
     * @param dealerModeListItems : ArrayList Dealer mode list item
     */
    void updateDealerModeDetailList(ArrayList<DealerModeListItem> dealerModeListItems);

    /**
     * @brief Interface to update changed Dealer mode detail list.
     * @param dealerModeListItems : ArrayList  List of Dealer mode detail.
     */
    void updateChangedDealerModeDetails(List<DealerModeListItem> dealerModeListItems);

    /**
     * @brief Interface to update changed Dealer mode list.
     * @param dealerModeDetailList : ArrayList  List of Dealer mode list.
     */
    void updateListDetails(ArrayList<DealerModeListItem> dealerModeDetailList);

    /**
     * @brief Interface to show Toast Message.
     * @param message : Toast Message.
     */
    void showToastMessage(String message);

    /**
     * @brief Method to dismiss Progress Dialog
     * @param message : Toast Message.
     */
    void dismissProgressBar(String message);

    /**
     * @brief Interface to notify broadcastCount.
     * @param nextDataCount : count of Items
     */
    void notifyResultCountToProgress(int nextDataCount);

    /**
     * @brief Method to handle back button pressed.
     */
    void onBackButtonPressed();

}
