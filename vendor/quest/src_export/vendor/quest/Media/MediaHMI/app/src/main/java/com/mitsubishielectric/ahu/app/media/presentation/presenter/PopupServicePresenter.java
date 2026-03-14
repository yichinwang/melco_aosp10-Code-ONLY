/**
 * @file        PopupServicePresenter.java
 * @brief       Popup presenter class which passes popup details
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Arjun M R
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.model.IPopupServiceModel;
import com.mitsubishielectric.ahu.app.media.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Popup presenter class which passes popup details.
 */
public class PopupServicePresenter implements IPopupServicePresenter {

    /**
     * Instance of IPopupServicePresenter
     */
    private static IPopupServicePresenter sPopupPresenter;

    /**
     * Instance of IPopupServiceModel
     */
    private final IPopupServiceModel mPopupModel;

    /**
     * @brief Constructor of PopupServicePresenter.
     */
    private PopupServicePresenter() {
        TraceLog.entryLog();
        mPopupModel = PopupServiceModel.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of IPopupServicePresenter
     * @return IPopupServicePresenter : Return instance of IPopupServicePresenter
     */
    public static synchronized IPopupServicePresenter getInstance() {
        TraceLog.entryLog();
        if (sPopupPresenter == null) {
            sPopupPresenter = new PopupServicePresenter();
        }
        TraceLog.exitLog();
        return sPopupPresenter;
    }

    /**
     * @brief Method to show popup
     * @param popupObject : Instance of PopupObject.
     * @return int : Receipt number of Popup.
     */
    @Override
    public int showPopup(PopupObject popupObject) {
        return mPopupModel.showPopup(popupObject);
    }

    /**
     * @brief Method to cancel popup
     * @param receiptNo : receipt no of popup that need to be canceled
     * @return boolean : Cancel status
     */
    @Override
    public boolean cancelPopup(int receiptNo) {
        return mPopupModel.cancelPopup(receiptNo);
    }

    /**
     * @brief Method to update popup
     * @param receiptNo : receiptNo of the popup that need to be updated
     * @param popupUpdateInfo : ExtPopupUpdateInfo object
     * @return boolean : Update status
     */
    @Override
    public boolean updatePopup(int receiptNo, ExtPopupUpdateInfo popupUpdateInfo) {
        return mPopupModel.updatePopup(receiptNo, popupUpdateInfo);
    }
}
