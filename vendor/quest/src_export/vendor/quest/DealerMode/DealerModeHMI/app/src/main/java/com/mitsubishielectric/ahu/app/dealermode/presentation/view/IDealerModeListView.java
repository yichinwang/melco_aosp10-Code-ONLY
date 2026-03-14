/**
 * @file       IDealerModeListView.java
 * @brief      This Class provides Interface details of DealerModeListFragment Class.
 *             The below interface methods will be available for other classes to update the
 *             DealerModeListListFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.view;

import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This Class provides Interface details of DealerModeListFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        DealerModeListFragment Class.
 */
public interface IDealerModeListView {

    /**
     * @brief Interface to update the DealerMode list item.
     *        Interface provided by DealerModeListFragment Class to update the DealerMode list
     *        items.
     * @param dealerModeListItems : List of DealerModeList items that need to added in
     *                           DealerModeListFragment Fragment.
     */
    void updateDealerModeList(ArrayList<DealerModeListItem> dealerModeListItems);

    /**
     * @brief Method to show Progress Dialog
     */
    void showProgressBar();

    /**
     * @brief Method to dismiss Progress Dialog
     * @param message : Toast Message.
     */
    void dismissProgressBar(String message);

    /**
     * @brief Interface to update changed Dealer mode detail list.
     * @param dealerModeListItems : ArrayList  List of Dealer mode detail.
     */
    void updateChangedDealerModeDetails(List<DealerModeListItem> dealerModeListItems);

    /**
     * @brief Interface to notify broadcastCount.
     * @param nextDataCount : count of Items
     */
    void notifyResultCountToProgress(int nextDataCount);

}
