/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

/**
 * @file IPopupServiceModel.java
 * @brief Interface class for PopupServiceModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Joshua Gomez
 */


import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Interface class for PopupServiceModel
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */
public interface IPopupServiceModel {

    /**
     * @brief Method to show popup
     * @param popupDataWrapper : Instance of PopupObject
     * @return int : Return receipt number of Popup.
     */
    int showPopup(PopupDataWrapper popupDataWrapper);

    /**
     * @brief Method to cancel popup
     * @param receiptNo : receiptNo of the popup that need to be canceled
     * @return boolean : cancel status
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
     * @brief method to set popup service binder
     * @param context : Context object
     * @param binder : IBinder object
     */
    void setPopupServiceBinder(Context context, IBinder binder);
}

