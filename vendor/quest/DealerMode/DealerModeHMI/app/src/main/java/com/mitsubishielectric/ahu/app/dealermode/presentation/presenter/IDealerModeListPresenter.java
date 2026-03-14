/**
 * @file       IDealerModeListPresenter.java
 * @brief      IDealerModeListPresenter This class contains the interface from
 *             DealerModeListPresenter to DealerModeListMode.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.presenter;

import androidx.fragment.app.FragmentActivity;


/**
 * @brief IDealerModeListPresenter class contains the interface from
 *        DealerModeListPresenter to DealerModeListMode.
 */

public interface IDealerModeListPresenter {

    /**
     * @brief Interface to load DealerMode list item.
     *        Interface provided by DealerModeListPresenter Class to load the DealerMode list
     *        item.
     */
    void loadDealerModeList(FragmentActivity context);

    /**
     * @brief Interface to call when DealerMode is selected.
     * @param propertyId : DealerMode id of DealerMode list.
     */
    void loadDealerModeDetails(int propertyId);

    void startObserver();

    void stopObserver();
}
