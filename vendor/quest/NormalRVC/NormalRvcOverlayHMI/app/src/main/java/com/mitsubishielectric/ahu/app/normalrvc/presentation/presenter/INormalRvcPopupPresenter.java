/**
 * @file        INormalRvcPopupPresenter.java
 * @brief       Interface class for NormalRvcPopupPresenter.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter;

import android.content.Intent;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

import java.util.List;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter.NormalRvcPopupPresenter}
 */

public interface INormalRvcPopupPresenter {

    /**
     * @brief Method used to show popup.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status of current popup.
     */
    int showPopup(ExtPopupReqInfo reqInfo,
                  ExtPopupNotificationListener popupNotificationListener);

    /**
     * @brief Method used to register id's of related attributes.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    void registerIntent(List<Intent> intentList, int popupReceiptNumber);

    /**
     * @brief Method used to dismiss current showing popup.
     * @param popUpReceiptNumber : receipt number of current popup.
     * @return boolean : Status of the current dismissing popup.
     */
    boolean dismissPopup(int popUpReceiptNumber);
}
