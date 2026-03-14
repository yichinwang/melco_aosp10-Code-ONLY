package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import java.util.List;

public interface IDealerModeListModelNotify {

    /**
     * @brief Interface to notify when view is changed.
     * @param dealerModeDetailListItems : Array List - dealerMode detail List
     */
    void onDealerModePropertyChanged(List<DealerModeListItem> dealerModeDetailListItems);

    /**
     * @brief Interface to notify Result
     * @param kind : int - unique Id for dealerMode list item
     * @param value : String - value to be notified
     */
    void notifyResult(int kind, String value);
}