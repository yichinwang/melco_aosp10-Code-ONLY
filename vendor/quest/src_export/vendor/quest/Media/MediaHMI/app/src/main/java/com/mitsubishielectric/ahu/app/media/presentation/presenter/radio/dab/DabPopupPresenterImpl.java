/**
 * @file        DabPopupPresenterImpl.java
 * @brief       This file contains the  implementation
 *              of the IDabPopupPresenter class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Harish Kumar K
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.DabPopupModelImpl;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

public class DabPopupPresenterImpl implements IDabPopupPresenter {

    /**
     * Instance of DabPopupPresenterImpl.
     */
    private static DabPopupPresenterImpl sInstance;

    /**
     * Instance of DabPopupModelImpl.
     */
    private DabPopupModelImpl mDabPopupModelImpl;


    /**@brief private constructor for DabPopupPresenterImpl.
     * @param context : Instance of Context.
     */
    public DabPopupPresenterImpl(Context context) {
        mDabPopupModelImpl = DabPopupModelImpl.getInstance(context);
    }

    /**
     * @brief To get the instance of DabPopupPresenterImpl.
     * @param context : Instance of Context.
     * @return DabPopupPresenterImpl : DabPopupPresenterImpl instance.
     *
     */
    public static synchronized DabPopupPresenterImpl getInstance(Context context) {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new DabPopupPresenterImpl(context);
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method used to show popup.
     * @param popupType                 : Type of popup.
     * @param reqInfo                   : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status of current popup.
     *
     */
    @Override
    public int showPopup(int popupType, ExtPopupReqInfo reqInfo, ExtPopupNotificationListener
            popupNotificationListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_TYPE : " + popupType);
        int status = MediaConstants.DEFAULT_SHOWING_STATUS;
        if (mDabPopupModelImpl != null) {
            status = mDabPopupModelImpl.showPopup(popupType, reqInfo,
                    popupNotificationListener);
        }
        TraceLog.log(Log.INFO, MediaConstants.TAG, "Popup Status: " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param mPopUpReceiptNumber : receipt number of current popup.
     * @return boolean : Status of the current dismissing popup.
     *
     */
    @Override
    public boolean dismissPopup(int mPopUpReceiptNumber) {
        TraceLog.entryLog();
        boolean status = false;
        if (mDabPopupModelImpl != null) {
            status = mDabPopupModelImpl.dismissPopup(mPopUpReceiptNumber);
        }
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "DISMISS_POPUP_RECEIPT_NUMBER " + mPopUpReceiptNumber + "Popup Status: " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to dismiss all popups.
     */
    @Override
    public void dismissAllPopup() {
        TraceLog.entryLog();
        mDabPopupModelImpl.dismissAllPopup();
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to register id's of related attributes.
     * @param intentList         : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     *
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "REGISTER_INTENT_RECEIPT_NUMBER " + popupReceiptNumber);
        if (mDabPopupModelImpl != null) {
            mDabPopupModelImpl.registerIntent(intentList, popupReceiptNumber);
        }
        TraceLog.exitLog();
    }

}
