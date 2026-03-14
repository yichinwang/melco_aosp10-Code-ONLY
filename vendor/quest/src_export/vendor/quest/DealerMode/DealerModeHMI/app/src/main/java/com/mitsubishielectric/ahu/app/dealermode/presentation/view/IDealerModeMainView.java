/**
 * @file       IDealerModeMainView.java
 * @brief      This Class provides Interface details of DealerModeMainFragment Class.
 *             The below interface methods will be available for other classes to update the
 *             DealerModeMainFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.view;

/**
 * @brief This Class provides Interface details of DealerModeMainFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        DealerModeMainFragment Class.
 */
public interface IDealerModeMainView {

    /**
     * @brief Interface to update the DealerMode view.
     *        Interface provided by DealerModeMainFragment Class to switch the dealer mode view
     *        to DealerModeDetailsFragment.
     */
    void updateDealerModeDetailsView();

    /**
     * @brief Interface to update the DealerMode view.
     *        Interface provided by DealerModeMainFragment Class to switch the dealer mode view
     *        to DealerModeListFragment.
     */
    void updateDealerModeListView();

    /**
     * @brief Interface to exit DealerMode.
     */
    void exitDealerMode();


}
