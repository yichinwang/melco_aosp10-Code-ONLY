/**
 * @file       IDealerModeMainPresenter.java
 * @brief      IDealerModeMainPresenter class contains the interface from
 *             DealerModeMainPresenter to DealerModeMainModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.presenter;

import android.content.Context;

/**
 * @brief IDealerModeMainPresenter class contains the interface from
 *        DealerModeMainPresenter to DealerModeMainModel.
 */

public interface IDealerModeMainPresenter {

    /**
     * @brief Interface to load DealerMode list view.
     */
    void loadDealerModeListView();

    /**
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();

    /**
     * @brief Interface to reset the screen to main list.
     */
    void resetScreenToMainList();

    /**
     * @brief Method to initialize the Presenter
     * @param context : Reference to the Context.
     */
    void initialize(Context context);

    /**
     * @brief Interface to unbind all connected Services.
     * @param context : Context of current class
     */
    void unBindService(Context context);

}
