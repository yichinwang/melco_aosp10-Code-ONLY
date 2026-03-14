/**
 * @file       IDealerModeDetailModelNotify.java
 * @brief      IDealerModeDetailModelNotify class provides notify interface definitions of
 *             DealerModeDetailModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import java.util.List;

/**
 * @brief IDealerModeDetailModelNotify class provides notify interface definition of
 *        DealerModeDetailModel class.
 */
public interface IDealerModeDetailModelNotify {

    /**
     * @brief Interface to notify when view is changed.
     * @param dealerModeDetailListItems : Array List - dealerMode detail List
     */
    void onDealerModePropertyChanged(List<DealerModeListItem> dealerModeDetailListItems);

    void notifyResult(int kind, String value);

    /**
     * @brief Interface to notify ExternalInputKey event to presenter.
     * @param externalInputKeyValue : external Input Key Value
     */
    void onExternalInputKeyObserved(int externalInputKeyValue);

    void notifyBaselineResetComplete(boolean status);

    void notifyResetIvsm(boolean status);



}
