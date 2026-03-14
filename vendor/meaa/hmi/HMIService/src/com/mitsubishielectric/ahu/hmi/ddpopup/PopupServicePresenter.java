/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import android.content.Context;
import android.os.IBinder;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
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
     * @param context : Instance of Context.
     * @brief Constructor of PopupServicePresenter.
     */
    private PopupServicePresenter(Context context) {
        mPopupModel = PopupServiceModel.getInstance(context);
    }

    /**
     * @param context : Instance of Context.
     * @return IPopupServicePresenter : Return instance of IPopupServicePresenter
     * @brief Method to get instance of IPopupServicePresenter
     */
    public static synchronized IPopupServicePresenter getInstance(Context context) {
        if (sPopupPresenter == null) {
            sPopupPresenter = new PopupServicePresenter(context);
        }
        return sPopupPresenter;
    }

    /**
     * @param popupDataWrapper : Instance of PopupObject.
     * @return int : Receipt number of Popup.
     * @brief Method to show popup
     */
    @Override
    public int showPopup(PopupDataWrapper popupDataWrapper) {
        return mPopupModel.showPopup(popupDataWrapper);
    }

    /**
     * @param receiptNo : receipt no of popup that need to be canceled
     * @return boolean : Cancel status
     * @brief Method to cancel popup
     */
    @Override
    public boolean cancelPopup(int receiptNo) {
        return mPopupModel.cancelPopup(receiptNo);
    }

    /**
     * @param receiptNo       : receiptNo of the popup that need to be updated
     * @param popupUpdateInfo : ExtPopupUpdateInfo object
     * @return boolean : Update status
     * @brief Method to update popup
     */
    @Override
    public boolean updatePopup(int receiptNo, ExtPopupUpdateInfo popupUpdateInfo) {
        return mPopupModel.updatePopup(receiptNo, popupUpdateInfo);
    }

    /**
     * @return ConcurrentHashMap&lt;Integer, String&gt; : Returns the popup list.
     * @brief Overridden function used to get cancel failed popups list.
     */
    @NonNull
    @Override
    public ConcurrentHashMap<Integer, String> getReceiptCancelMapList() {
        return mPopupModel.getReceiptCancelMapList();
    }

    /**
     * @param receiptCancelMap : Contains the popup list.
     * @brief Overridden function used to set cancel failed popups list.
     */
    @Override
    public void setReceiptCancelMapList(@NonNull ConcurrentHashMap<Integer, String> receiptCancelMap) {
        mPopupModel.setReceiptCancelMapList(receiptCancelMap);
    }

    /**
     * @param context : Context object
     * @param binder  : IBinder object
     * @brief method to set popup service binder
     */
    @Override
    public void setPopupServiceBinder(Context context, IBinder binder) {
        mPopupModel.setPopupServiceBinder(context, binder);
    }
}
