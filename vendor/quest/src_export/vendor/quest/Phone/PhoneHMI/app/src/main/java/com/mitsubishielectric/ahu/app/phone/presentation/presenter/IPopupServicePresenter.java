/**
 * @file      IPopupServicePresenter.java
 * @brief     Interface class for PopupServicePresenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Athira Sabu
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Interface class for PopupServicePresenter
 */
public interface IPopupServicePresenter {

    /**
     * @brief Method to show popup
     * @param popupObject : Instance of PopupObject
     * @return int : Return Popup Receipt number.
     */
    int showPopup(PopupObject popupObject);

    /**
     * @brief Method to cancel popup
     * @param receiptNo : receiptNo of the popup that need to be canceled
     * @return int : boolean
     */
    boolean cancelPopup(int receiptNo);

    /**
     * @brief Method to update popup
     * @param receiptNo : receiptNo of the popup that need to be updated
     * @param popupUpdateInfo : ExtPopupUpdateInfo object
     * @return boolean : Update status as true or false
     */
    boolean updatePopup(int receiptNo, ExtPopupUpdateInfo popupUpdateInfo);

    /**
     * @brief Method to cancel pairing popups
     * @return boolean : status.
     */
    boolean cancelAllPairingPopups();

    /**
     * @brief Overridden function used to check and clear the pairing popup Id from popup list.
     * @param popupId : Contains the popup Id which needs to be clear
     * @param receiptNumber : Contains the popup receipt number.
     */
    void clearPairingPopupId(int popupId, int receiptNumber);

    /**
     * @brief Method to cancel all popups
     */
    void cancelAllPopups();

    /**
     * @brief Overridden function used to get cancel failed popups list.
     * @return ConcurrentHashMap&lt;Integer, String&gt; : Returns the popup list.
     */
    ConcurrentHashMap<Integer, String> getReceiptCancelMapList();

    /**
     * @brief Overridden function used to set cancel failed popups list.
     * @param receiptCancelMap : Contains the popup list.
     */
    void setReceiptCancelMapList(ConcurrentHashMap<Integer, String> receiptCancelMap);

    /**
     * @brief Method to check if the popup is already shown or not
     * @param bundle : Instance of Bundle.
     * @return boolean : true if popup is shown
     */
    boolean isSamePopupShown(Bundle bundle);

    /**
     * @brief Overridden function used to set device Id and device name on list.
     * @param deviceId : Paired device id.
     * @param deviceName : Paired device Name.
     */
    void setShownDeviceDataMapList(String deviceId, String deviceName);

    /**
     * @brief Overridden function used to remove device id from list.
     * @param deviceId : Paired device Id.
     */
    void removeShownDeviceDataMapList(String deviceId);

    /**
     * @brief method to set popup service binder
     * @param context : Context object
     * @param binder : IBinder object
     */
    void setPopupServiceBinder(Context context, IBinder binder);

    /**
     * @brief Method to check whether any pairing popups are visible or not.
     * @return boolean : Status of pairing sequence popup.
     */
    boolean getPairingPopupShowStatus();
}
