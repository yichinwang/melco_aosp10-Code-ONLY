/**
 * @file      TbmFotaUpdatePopupPresenter.java
 * @brief     Presenter class used for tbm update related calls and events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreejith S
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.presenter;

import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiConstants;
import com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model.TbmFotaUpdatePopupModel;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Presenter class used for software update popup related calls and events.
 */
public class TbmFotaUpdatePopupPresenter implements ITbmFotaUpdatePopupPresenter {

    /**
     * Instance of TbmFotaUpdatePopupPresenter.
     */
    private static ITbmFotaUpdatePopupPresenter sInstance;

    /**
     * Instance of ITbmFotaUpdatePopupModel.
     */
    private TbmFotaUpdatePopupModel mSoftwareUpdatePopupModel;

    /**
     * @brief Default constructor of TbmFotaUpdatePopupPresenter.
     */
    private TbmFotaUpdatePopupPresenter() {
        TraceLog.entryLog();
        mSoftwareUpdatePopupModel = new TbmFotaUpdatePopupModel();
        TraceLog.exitLog();
    }

    /**
     * @brief To get the instance of TbmFotaUpdatePopupPresenter
     * @return TbmFotaUpdatePopupPresenter : TbmFotaUpdatePopupPresenter instance
     */
    public static synchronized ITbmFotaUpdatePopupPresenter getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new TbmFotaUpdatePopupPresenter();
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
        TraceLog.entryLog();
        if (mSoftwareUpdatePopupModel != null) {
            mSoftwareUpdatePopupModel.initialize(context);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set Popup Ibinder.
     * @param iBinder : Instance of IBinder.
     */
    @Override
    public void setPopUpBinder(IBinder iBinder) {
        TraceLog.entryLog();
        if (mSoftwareUpdatePopupModel != null) {
            mSoftwareUpdatePopupModel.setPopUpBinder(iBinder);
        }
        TraceLog.exitLog();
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
        TraceLog.entryLog();
        int status = TbmFotaHmiConstants.DEFAULT_SHOWING_STATUS;
        if (mSoftwareUpdatePopupModel != null) {
            status = mSoftwareUpdatePopupModel.showPopup(popupType, reqInfo,
                    popupNotificationListener);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to show update popup.
     * @param popupReceiptNumber : Type of popup.
     * @param updateInfo : Instance of ExtPopupReqInfo.
     * @return int : Status of current popup.
     */
    @Override
    public boolean updatePopup(int popupReceiptNumber, ExtPopupUpdateInfo updateInfo) {
        TraceLog.entryLog();
        boolean status = false;
        if (mSoftwareUpdatePopupModel != null) {
            status = mSoftwareUpdatePopupModel.updatePopup(popupReceiptNumber, updateInfo);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param popupType : Popup Type.
     * @return boolean : Status of the current dismissing popup.
     */
    @Override
    public boolean dismissPopup(int popupType) {
        TraceLog.entryLog();
        boolean status = false;
        if (mSoftwareUpdatePopupModel != null) {
            status = mSoftwareUpdatePopupModel.dismissPopup(popupType);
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
        if (mSoftwareUpdatePopupModel != null) {
            mSoftwareUpdatePopupModel.dismissAllPopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register id's of related attributes.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        TraceLog.entryLog();
        if (mSoftwareUpdatePopupModel != null) {
            mSoftwareUpdatePopupModel.registerIntent(intentList, popupReceiptNumber);
        }
        TraceLog.exitLog();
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
        status = mSoftwareUpdatePopupModel.isShowing(popupType);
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
        int receiptNumber = TbmFotaHmiConstants.INVALID_RECEIPT_NUMBER;
        if (isShowing(popupType)) {
            receiptNumber = mSoftwareUpdatePopupModel.getReceiptNumber(popupType);
        }
        TraceLog.exitLog();
        return receiptNumber;
    }
}
