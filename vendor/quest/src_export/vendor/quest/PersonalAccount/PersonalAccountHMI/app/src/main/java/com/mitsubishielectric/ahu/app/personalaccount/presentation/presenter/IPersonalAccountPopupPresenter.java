
/**
 * @file        IPersonalAccountPopupPresenter.java
 * @brief       Interface denoting for PopupServicePresenter.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import android.content.Intent;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

import java.util.List;

/**
 * @brief Interface denoting for PopupServicePresenter.
 */
public interface IPersonalAccountPopupPresenter {

    /**
     * @brief Method used to show popup.
     * @param popupType : Type of the popup.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status of current popup.
     */
    int showPopup(int popupType, ExtPopupReqInfo reqInfo, ExtPopupNotificationListener
            popupNotificationListener);

    /**
     * @brief Method used to dismiss current showing popup.
     * @param mPopUpReceiptNumber : receipt number of current popup.
     * @return boolean : Status of the current dismissing popup.
     */
    boolean dismissPopup(int mPopUpReceiptNumber);

    /**
     * @brief Method used to dismiss all popups.
     */
    void dismissAllPopup();

    /**
     * @brief Method used to register id's of related attributes.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    void registerIntent(List<Intent> intentList, int popupReceiptNumber);

    /**
     * @brief Method used to dismiss popup with type
     * @param popupType : Type of popup
     * @return boolean : Status of the popup cancel.
     */
    boolean dismissWithType(int popupType);

    /**
     * Method to return popup Service Connection
     *
     * @return service connection status
     */
    boolean isPopupServiceConnected();

    /**
     * Method to establish popup Service Connection
     */
    void connectPopupService();

    /**
     * Method for update receipt number to list
     * @param type : value of type
     * @param receiptNumber : value of receipt number
     */
    void updateReceiptNumber(int type, int receiptNumber);

}


