/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Interface class for PopupServicePresenter
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */
public interface IPopupServicePresenter {

    /**
     * @param popupDataWrapper : Instance of PopupObject
     * @return int : Return Popup Receipt number.
     * @brief Method to show popup
     */
    int showPopup(PopupDataWrapper popupDataWrapper);

    /**
     * @param receiptNo : receiptNo of the popup that need to be canceled
     * @return int : boolean
     * @brief Method to cancel popup
     */
    boolean cancelPopup(int receiptNo);

    /**
     * @param receiptNo       : receiptNo of the popup that need to be updated
     * @param popupUpdateInfo : ExtPopupUpdateInfo object
     * @return boolean : Update status as true or false
     * @brief Method to update popup
     */
    boolean updatePopup(int receiptNo, ExtPopupUpdateInfo popupUpdateInfo);

    /**
     * @return ConcurrentHashMap&lt;Integer, String&gt; : Returns the popup list.
     * @brief Overridden function used to get cancel failed popups list.
     */
    ConcurrentHashMap<Integer, String> getReceiptCancelMapList();

    /**
     * @param receiptCancelMap : Contains the popup list.
     * @brief Overridden function used to set cancel failed popups list.
     */
    void setReceiptCancelMapList(ConcurrentHashMap<Integer, String> receiptCancelMap);

    /**
     * @param context : Context object
     * @param binder  : IBinder object
     * @brief method to set popup service binder
     */
    void setPopupServiceBinder(Context context, IBinder binder);
}