/**
 * @file       IDealerModeDetailPresenter.java
 * @brief      IDealerModeDetailPresenter class contains the interface from
 *             DealerModeDetailPresenter to DealerModeDetailPresenter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.presenter;

import androidx.fragment.app.FragmentActivity;

/**
 * @brief IDealerModeDetailPresenter class contains the interface from
 *        DealerModeDetailPresenter to DealerModeDetailModel.
 */

public interface IDealerModeDetailPresenter {

    /**
     * @brief Interface to load DealerMode details list item.
     *        Interface provided by DealerModeDetailPresenter Class to load the Settings
     *        Details list item.
     * @param context : Context of FragmentActivity
     */
    void loadDealerModeDetailList(FragmentActivity context);

    /**
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();


}
