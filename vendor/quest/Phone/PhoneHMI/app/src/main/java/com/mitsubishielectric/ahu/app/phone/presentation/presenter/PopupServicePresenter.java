/**
 * @file        PopupServicePresenter.java
 * @brief       Popup presenter class which passes popup details
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Athira Sabu
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.os.Bundle;
import android.os.IBinder;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.domain.model.IPopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.concurrent.ConcurrentHashMap;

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
     * @param context : Instance of Context.
     */
    private PopupServicePresenter(Context context) {
        TraceLog.entryLog();
        mPopupModel = PopupServiceModel.getInstance(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of IPopupServicePresenter
     * @param context : Instance of Context.
     * @return IPopupServicePresenter : Return instance of IPopupServicePresenter
     */
    public static synchronized IPopupServicePresenter getInstance(Context context) {
        if (sPopupPresenter == null) {
            sPopupPresenter = new PopupServicePresenter(context);
        }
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

    /**
     * @brief Method to cancel popup
     * @return boolean : status.
     */
    @Override
    public boolean cancelAllPairingPopups() {
        return  mPopupModel.cancelAllPairingPopups();
    }

    /**
     * @brief Overridden function used to check and clear the pairing popup Id from popup list.
     * @param popupId : Contains the popup Id which needs to be clear
     * @param receiptNumber : Contains the popup receipt number.
     */
    @Override
    public void clearPairingPopupId(int popupId, int receiptNumber) {
        TraceLog.entryLog();
        mPopupModel.clearPairingPopupId(popupId, receiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel all popups
     */
    @Override
    public void cancelAllPopups() {
        mPopupModel.cancelAllPopups();
    }

    /**
     * @brief Overridden function used to get cancel failed popups list.
     * @return ConcurrentHashMap&lt;Integer, String&gt; : Returns the popup list.
     */
    @NonNull
    @Override
    public ConcurrentHashMap<Integer, String> getReceiptCancelMapList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPopupModel.getReceiptCancelMapList();
    }

    /**
     * @brief Overridden function used to set cancel failed popups list.
     * @param receiptCancelMap : Contains the popup list.
     */
    @Override
    public void setReceiptCancelMapList(@NonNull ConcurrentHashMap<Integer, String> receiptCancelMap) {
        TraceLog.entryLog();
        mPopupModel.setReceiptCancelMapList(receiptCancelMap);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to check if the popup is already shown or not.
     * @param bundle : Contains the popup list.
     * @return boolean : Update status as true or false
     */
    @Override
    public boolean isSamePopupShown(Bundle bundle) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPopupModel.isSamePopupShown(bundle);
    }

    /**
     * @brief Overridden function used to set device ID and device name on list.
     * @param deviceId : Paired device id.
     * @param deviceName : Paired device Name.
     */
    @Override
    public void setShownDeviceDataMapList(String deviceId, String deviceName) {
        TraceLog.entryLog();
        mPopupModel.setShownDeviceDataMapList(deviceId, deviceName);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove device id from list.
     * @param deviceId : Paired device Id.
     */
    @Override
    public void removeShownDeviceDataMapList(String deviceId) {
        TraceLog.entryLog();
        mPopupModel.removeShownDeviceDataMapList(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief method to set popup service binder
     * @param context : Context object
     * @param binder : IBinder object
     */
    @Override
    public void setPopupServiceBinder(Context context, IBinder binder) {
        TraceLog.entryLog();
        mPopupModel.setPopupServiceBinder(context, binder);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether any pairing popups are visible or not.
     * @return boolean : Status of pairing sequence popup.
     */
    @Override
    public boolean getPairingPopupShowStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPopupModel.getPairingPopupShowStatus();
    }
}
