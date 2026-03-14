/**
 * @file      IPopupServiceModel.java
 * @brief     Interface class for PopupServiceModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;

/**
 * @brief Interface class for PopupServiceModel
 */
public interface IPopupServiceModel {

    /**
     * @brief  Method to show popup
     * @param  popupObject : Instance of PopupObject
     * @return int : Return receipt number of Popup.
     */
    int showPopup(PopupObject popupObject);

    /**
     * @brief  Method to cancel popup
     * @param  receiptNo : ReceiptNo of the popup that need to be canceled
     * @return boolean : Update status of popup cancel
     */
    boolean cancelPopup(int receiptNo);

    /**
     * @brief  Method to update popup
     * @param  receiptNo : ReceiptNo of the popup that need to be updated
     * @param  popupUpdateInfo : ExtPopupUpdateInfo object
     * @return boolean : Update status of popup update
     */
    boolean updatePopup(int receiptNo, ExtPopupUpdateInfo popupUpdateInfo);
}
