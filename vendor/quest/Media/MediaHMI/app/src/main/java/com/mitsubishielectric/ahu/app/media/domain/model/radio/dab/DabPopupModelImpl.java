/**
 * @file        DabPopupModelImpl.java
 * @brief       Implementation of DabPopupModelImpl.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Harish Kumar K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.dab;

import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @brief Interface denoting for DabPopupModelImpl.
 */
public class DabPopupModelImpl implements IDabPopupModel {

    /**
     * Instance of ExtPopupReqInfo.
     */
    private ExtPopupReqInfo mPopupReqInfo;

    /**
     * Instance of ExtPopupNotificationListener.
     */
    private ExtPopupNotificationListener mPopupNotificationListener;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of HashMap.
     */
    private HashMap<Integer, Integer> mDabPopupStatusList = new HashMap<>();

    /**@brief Constructor for DabPopupModelImpl.
     * @param context : Instance of Context.
     *
     */
    public DabPopupModelImpl(Context context) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of DabPopupModelImpl.
     * @param context : Instance of context.
     * @return sInstance : DabPopupModelImpl Instance.
     *
     */
    public static DabPopupModelImpl getInstance(Context context) {
        TraceLog.entryLog();
        DabPopupModelImpl sDabPopupInstance = new DabPopupModelImpl(context);
        ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface();
        TraceLog.exitLog();
        return sDabPopupInstance;
    }

    /**@brief Method used to show popup.
     * @param popupType                 : Type of the popup.
     * @param reqInfo                   : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status.
     *
     */
    @Override
    public int showPopup(final int popupType, final ExtPopupReqInfo reqInfo, final
        ExtPopupNotificationListener popupNotificationListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "DAB_POPUP_TYPE: " + popupType);
        int status = MediaConstants.DEFAULT_SHOWING_STATUS;
        mPopupReqInfo = reqInfo;
        mPopupNotificationListener = popupNotificationListener;
        if (!ServiceInterfaceManager.getInstance().getPopupBindStatus()) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Popup service binding failed.");
        } else {
            status = handleDabPopUpDisplay(popupType);
        }
        TraceLog.exitLog();
        return status;
    }

    /**@brief Method used to handle different popups.
     * @param popupType : Type of Popup to be displayed.
     * @return int : Status.
     */
    private int handleDabPopUpDisplay(int popupType) {
        TraceLog.entryLog();
        int status = MediaConstants.DEFAULT_SHOWING_STATUS;
        if (popupType == MediaConstants.POPUP_TYPE_FUNCTION_NOT_AVAILABLE
                || popupType == MediaConstants.POPUP_TYPE_SERVICE_NOT_AVAILABLE) {
            status = showDabPopup(popupType, mPopupReqInfo, mPopupNotificationListener);
        }
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "Popup Status: " + status + "POPUP_TYPE : " + popupType);
        TraceLog.exitLog();
        return status;
    }

    /**@brief Method used to dismiss current showing popup.
     * @param mDabPopUpReceiptNumber : receipt number of current popup.
     * @return boolean : status of current dismissed popup.
     */
    @Override
    public boolean dismissPopup(int mDabPopUpReceiptNumber) {
        TraceLog.entryLog();
        boolean status = false;
        try {
            status = PopupManager.getInstance().cancel(mDabPopUpReceiptNumber, true);
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "dismiss popup status " + status);
        } catch (RemoteException exception) {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Remote Exception : dismissPopup()");
        }
        TraceLog.exitLog();
        return status;
    }

    /**@brief Method used to show the popup.
     * @param popupType                 : Type popup displaying.
     * @param reqInfo                   : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Instance of ExtPopupNotificationListener.
     * @return int : Status of the current popup.
     * @brief Method used to show the popup.
     */
    private int showDabPopup(int popupType, ExtPopupReqInfo reqInfo, ExtPopupNotificationListener
            popupNotificationListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "mPopupReqInfo : " + reqInfo
                + "listener : " + popupNotificationListener + "POPUP_TYPE : " + popupType);
        int status = MediaConstants.DEFAULT_SHOWING_STATUS;
        try {
            status = PopupManager.getInstance().show(reqInfo, popupNotificationListener);
            mDabPopupStatusList.put(popupType, status);
        } catch (RemoteException exception) {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Remote Exception: ShowDabPopup()");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to dismiss all popups.
     */
    @Override
    public void dismissAllPopup() {
        TraceLog.entryLog();
        Iterator listIterator = mDabPopupStatusList.entrySet().iterator();
        while (listIterator.hasNext()) {
            Map.Entry pair = (Map.Entry) listIterator.next();
            try {
                int popupReceiptNumber = (int) pair.getValue();
                if (popupReceiptNumber > MediaConstants.INVALID_RECEIPT_NUMBER) {
                    PopupManager.getInstance().cancel(popupReceiptNumber, true);
                }
            } catch (RemoteException exception) {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Remote Exception: dismissAllPopup()");
            }
            listIterator.remove();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register intents for receiver.
     * @param intentList         : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     *
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        PopupManager.getInstance().registerIntent(intentList, popupReceiptNumber);
    }


}
