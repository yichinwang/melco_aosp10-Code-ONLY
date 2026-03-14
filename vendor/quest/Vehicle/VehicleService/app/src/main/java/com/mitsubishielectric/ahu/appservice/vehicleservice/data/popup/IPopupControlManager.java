/**
 * @file        IPopupManager.java
 * @brief       Interface implementation for PopupControlManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup;

import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;

import java.util.List;

/**
 * @brief Interface implementation for PopupControlManager class.
 */
public interface IPopupControlManager {

    /**
     * @brief Method to show Pop up.
     * @param popUpId : int popUp Id.
     * @param extPopupReqInfo : ExtPopupReqInfo.
     * @return int : receipt number
     */
    int show(int popUpId, ExtPopupReqInfo extPopupReqInfo);

    /**
     * @brief Method to cancel popup.
     * @param receiptNumber : int receipt number.
     * @param needReplay : boolean needReply.
     * @return boolean : status.
     */
    boolean cancel(int receiptNumber, boolean needReplay);

    /**
     * @brief Method to update popup info.
     * @param receiptNumber : int receipt number.
     * @param extPopupUpdateInfo : ExtPopupUpdateInfo.
     * @return boolean : status.
     */
    boolean update(int receiptNumber, ExtPopupUpdateInfo extPopupUpdateInfo);

    /**
     * @brief Method to add observer.
     * @param iPopupObserver : IPopupObserver.
     * @return boolean : request status.
     */
    boolean addObserver(IPopupObserver iPopupObserver);

    /**
     * @brief Method to remove observer.
     * @param iPopupObserver : IPopupObserver.
     * @return boolean : request status.
     */
    boolean removeObserver(IPopupObserver iPopupObserver);

    /**
     * @brief Method to get receipt number.
     * @param intent : Intent to get receipt number.
     * @return int : receipt number.
     */
    int getReceiptNumber(Intent intent);

    /**
     * @brief Method to set binder of PopupService.
     * @param service : Binder instance of PopupService.
     */
    void setPopupBinder(IBinder service);

    /**
     * @brief Method to create intent.
     * @return Intent : Intent.
     */
    Intent createIntent();

    /**
     * @brief Method to register intent.
     * @param clickIntent : Binder instance of PopupService.
     * @param receiptNumber : Binder instance of PopupService.
     * @return boolean : status.
     */
    boolean registerIntent(Intent clickIntent, int receiptNumber);

    /**
     * @brief Method to register intent list.
     * @param clickIntentList : Binder instance of PopupService.
     * @param receiptNumber : Binder instance of PopupService.
     * @return boolean : status.
     */
    boolean registerIntent(List<Intent> clickIntentList, int receiptNumber);

    /**
     * @brief Interface to subscribe for the notification of PopupControlManager
     * @param popupControlListener : Instance of IPopupControlListener.
     */
    void subscribePopupControlListener(IPopupControlListener popupControlListener);

    /**
     * @brief Method used to dismiss Ign Off popup.
     */
    void dismissIgnOffPopup();

    /**
     * @brief Method used to dismiss Epb popup.
     */
    void dismissEpbPopup();


    /**
     * @brief Method to cancel Active popup
     */
    void cancelActivePopup();

    /**
     * @brief Method used to dismiss all Trip popup.
     */
    void dismissTripFailedPopup();

    /**
     * Cancel trailer popup
     */
    void dismissTrailerTirePressureCancelPopup();

    /**
     * @brief : This method is used to close dd popup.
     */
    void closeShortcutDdPopup();

}
