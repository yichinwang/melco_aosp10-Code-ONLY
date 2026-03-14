package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientPopupModel;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Presenter class used for wifi client popup related calls and events.
 */
public class WifiClientPopupPresenter implements IWifiClientPopupPresenter {

    /**
     * Instance of WifiClientPopupPresenter.
     */
    private static IWifiClientPopupPresenter sInstance;

    /**
     * Instance of IWifiClientPopupModel.
     */
    public WifiClientPopupModel mWifiClientPopupModel;

    /**
     * @brief Default constructor of SoftwareUpdatePopupPresenter.
     */
    public WifiClientPopupPresenter() {
        mWifiClientPopupModel = new WifiClientPopupModel();
    }

    /**
     * @brief To get the instance of SoftwareUpdatePopupPresenter
     * @return SoftwareUpdatePopupPresenter : SoftwareUpdatePopupPresenter instance
     */
    public static synchronized IWifiClientPopupPresenter getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new WifiClientPopupPresenter();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method used to initialize the services.
     * @param context : Instance of Context.
     */
    @Override
    public void initialize(Context context) {
        if (mWifiClientPopupModel != null) {
            mWifiClientPopupModel.initialize(context);
        }
    }

    /**
     * @brief Method used to show popup.
     * @param popupType : Type of popup.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status of current popup.
     */
    @Override
    public int showPopup(int popupType, ExtPopupReqInfo reqInfo, ExtPopupNotificationListener
            popupNotificationListener) {
        int status = WifiClientSettingsHmiConstants.DEFAULT_SHOWING_STATUS;
        if (mWifiClientPopupModel != null) {
            status = mWifiClientPopupModel.showPopup(popupType, reqInfo,
                    popupNotificationListener);
        }
        return status;
    }

    /**
     * @brief Overridden function used to unbind the Extended service
     * @param wifiClientContext : Object of context.
     */
    @Override
    public void unbindPopupService(Context wifiClientContext) {
        TraceLog.entryLog();
        mWifiClientPopupModel.unbindPopupService(wifiClientContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param popupType : Popup Type.
     * @return boolean : Status of the current dismissing popup.
     */
    @Override
    public boolean dismissPopup(int popupType) {
        boolean status = false;
        if (mWifiClientPopupModel != null) {
            status = mWifiClientPopupModel.dismissPopup(popupType);
        }
        return status;
    }

    /**
     * @brief Method used to dismiss all popups.
     */
    @Override
    public void dismissAllPopup() {
        TraceLog.entryLog();
        if (mWifiClientPopupModel != null) {
            mWifiClientPopupModel.dismissAllPopup();
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to dismiss all the popups.
     */
    @Override
    public void removeAllPopup() {
        TraceLog.entryLog();
        if (mWifiClientPopupModel != null) {
            mWifiClientPopupModel.removeAllPopup();
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to register id's of related attributes.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        if (mWifiClientPopupModel != null) {
            mWifiClientPopupModel.registerIntent(intentList, popupReceiptNumber);
        }
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param popupType : Popup type.
     * @return boolean : status of current dismissed popup.
     */
    @Override
    public boolean isShowing(final int popupType) {
        TraceLog.entryLog();
        boolean status = false;
        if (mWifiClientPopupModel != null) {
            status = mWifiClientPopupModel.isShowing(popupType);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param popupType : receipt number of current popup.
     * @return boolean : status of current dismissed popup.
     */
    @Override
    public int getReceiptNumber(final int popupType) {
        TraceLog.entryLog();
        int receiptNumber = WifiClientSettingsHmiConstants.INVALID_RECEIPT_NUMBER;
        if (isShowing(popupType)) {
            if (mWifiClientPopupModel != null) {
                receiptNumber = mWifiClientPopupModel.getReceiptNumber(popupType);
            } else {
                // Do Nothing
            }
        } else {
            // Do Nothing
        }
        TraceLog.exitLog();
        return receiptNumber;
    }

    /**
     * @brief Method used to remove popup from the list
     * @param popupType : popupType of current popup.
     */
    @Override
    public void removePopupFromList(int popupType) {
        if (mWifiClientPopupModel != null) {
            mWifiClientPopupModel.removePopupFromList(popupType);
        }
    }

    /**
     * Method used to clear instance
     */
    @Override
    public void clearPopupInstance() {
        TraceLog.entryLog();
        sInstance = null;
        TraceLog.exitLog();
    }
}