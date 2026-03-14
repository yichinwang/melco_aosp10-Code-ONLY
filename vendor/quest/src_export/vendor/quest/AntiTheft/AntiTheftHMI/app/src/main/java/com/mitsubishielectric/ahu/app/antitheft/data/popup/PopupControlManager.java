/**
 * @file        PopupControlManager.java
 * @brief       This class interacts with PopupService.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.app.antitheft.data.popup;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @brief This class interacts with PopupControlManager.
 */
public class PopupControlManager {

    /**
     * Member variable to store static instance of PopupControlManager.
     */
    private static final PopupControlManager POP_UP_MANAGER = new PopupControlManager();

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance;

    /**
     * Member variable to hold the value of popup receipt number.
     */
    private int mReceiptNumber = AntiTheftConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Member variable to hold the value of popup calcel status.
     */
    private int mCancelStatusFalse = AntiTheftConstants.DEFAULT_CANCEL_STATUS_VALUE;

    /**
     * @brief Method to get instance of PopupControlManager class.
     * @return PopupManager: Instance of PopupControlManager class.
     */
    public static PopupControlManager getInstance() {
        sLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
        return POP_UP_MANAGER;
    }

    /**
     * @brief Method to show Pop up.
     * @param extPopupReqInfo : ExtPopupReqInfo.
     * @param extPopupNotificationListener : ExtPopupNotificationListener.
     * @return int : receipt number
     */
    public int show(ExtPopupReqInfo extPopupReqInfo, ExtPopupNotificationListener
            extPopupNotificationListener) {
        entryLog();
        sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_SHOW_POPUP,
                "Popup control manager show popup is called");
        try {
            if (extPopupNotificationListener != null) {
                cancel(mReceiptNumber, false);
                mReceiptNumber = PopupManager.getInstance().show(extPopupReqInfo,
                        extPopupNotificationListener);
                sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_SHOW_POPUP,
                        "Popup control manager show popup receipt number : " + mReceiptNumber);
            } else {
                sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_EXTPOPUPNOTIFICATIONLISTENER_NULL,
                        "ExtPopupNotificationListener is null");
            }
        } catch (RemoteException remoteException) {
            sLogerInstance.error(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_SHOW_POPUP_EXCEPTION,
                    "Popup service show popup exception");
            exceptionLog("Popup service show popup exception", remoteException);
        }
        exitLog();
        return mReceiptNumber;
    }

    /**
     * @brief Method to cancel popup.
     * @param receiptNumber : int receipt number.
     * @param needReplay : boolean needReply.
     * @return boolean : status.
     */
    public boolean cancel(int receiptNumber, boolean needReplay) {
        entryLog();
        boolean status = false;
        try {
            status = PopupManager.getInstance().cancel(receiptNumber, needReplay);
            sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_CANCEL_POPUP,
                    "Popup control manager cancel popup is called & status is :" + status
                            + "& receipt number " + receiptNumber);
            if (status) {
                if (receiptNumber == mReceiptNumber) {
                    mReceiptNumber = AntiTheftConstants.INVALID_RECEIPT_NUMBER;
                }
                if (mCancelStatusFalse > AntiTheftConstants.DEFAULT_CANCEL_STATUS_VALUE) {
                    mCancelStatusFalse = mCancelStatusFalse - AntiTheftConstants.CANCEL_POPUP_COUNT;
                }
            } else if (mReceiptNumber != AntiTheftConstants.INVALID_RECEIPT_NUMBER) {
                mCancelStatusFalse = mCancelStatusFalse + AntiTheftConstants.CANCEL_POPUP_COUNT;
            } else {
                sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_CANCEL_POPUP,
                        "Popup control manager cancel() :" + status + "& receipt number "
                                + receiptNumber);
            }
            sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_CANCEL_POPUP,
                    "Popup control manager cancel popup mReceiptNumber  " + mReceiptNumber);
        } catch (RemoteException remoteException) {
            exceptionLog("Popup service cancel popup exception", remoteException);
            sLogerInstance.error(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_CANCEL_POPUP_EXCEPTION,
                    "Popup service cancel popup exception" + remoteException);
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to update popup info.
     * @param receiptNumber : int receipt number.
     * @param extPopupUpdateInfo : ExtPopupUpdateInfo.
     * @return boolean : status.
     */
    public boolean update(int receiptNumber, ExtPopupUpdateInfo extPopupUpdateInfo) {
        entryLog();
        boolean status = false;
        try {
            status = PopupManager.getInstance().update(receiptNumber, extPopupUpdateInfo);
        } catch (RemoteException remoteException) {
            exceptionLog("Popup service update popup exception", remoteException);
            sLogerInstance.error(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_UPDATE_POPUP_EXCEPTION,
                    "Popup service update popup exception");
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to add observer.
     * @param iPopupObserver : IPopupObserver.
     * @return boolean : request status.
     */
    public boolean addObserver(IPopupObserver iPopupObserver) {
        entryLog();
        boolean status = false;
        try {
            if (iPopupObserver != null) {
                status = PopupManager.getInstance().addObserver(iPopupObserver);
            } else {
                sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_ADDOBSERVER_NULL,
                        "addObserver() PopupObserver is null");
            }
        } catch (RemoteException remoteException) {
            sLogerInstance.error(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_ADDOBSERVER_EXCEPTION,
                    "Popup service add observer exception");
            exceptionLog("Popup service add observer exception", remoteException);
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to remove observer.
     * @param iPopupObserver : IPopupObserver.
     * @return boolean : request status.
     */
    public boolean removeObserver(IPopupObserver iPopupObserver) {
        entryLog();
        boolean status = false;
        try {
            if (iPopupObserver != null) {
                status = PopupManager.getInstance().removeObserver(iPopupObserver);
            } else {
                sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_REMOVEOBSERVER,
                        "removeObserver() PopupObserver is null");
            }
        } catch (RemoteException remoteException) {
            sLogerInstance.error(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_REMOVE_OBSERVER_EXCEPTION,
                    "Popup service remove observer exception");
            exceptionLog("Popup service remove observer exception", remoteException);
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to get receipt number.
     * @return int : receipt number.
     */
    public int getReceiptNumber() {
        entryLog();
        exitLog();
        return mReceiptNumber;
    }

    /**
     * @brief Method to get receipt number.
     * @param intent : Intent to get receipt number.
     * @return int : receipt number.
     */
    public int getReceiptNumber(Intent intent) {
        entryLog();
        int receiptNumber = 0;
        if (intent != null) {
            receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
        } else {
            sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_INTENT_NULL,
                    "Intent is null");
        }
        exitLog();
        return receiptNumber;
    }

    /**
     * @brief Method to set the PopupBinder.
     * @param service : service binder instance.
     */
    public void setPopupBinder(IBinder service) {
        entryLog();
        if (service != null) {
            PopupManager.setBinder(service);
            String msg = "Popup service binder is SET " + service;
            sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_POPUP_SERVICE_BINDER,
                    msg);
        } else {
            String msg = "Popup service binder is null";
            sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_POPUP_SERVICE_BINDER_NULL,
                    msg);
        }
        exitLog();
    }

    /**
     * @brief Method to create intent.
     * @return Intent : Intent.
     */
    public Intent createIntent() {
        entryLog();
        Intent intent = PopupManager.getInstance().createIntent();
        exitLog();
        return intent;
    }

    /**
     * @brief Method to register intent.
     * @param clickIntent : Binder instance of PopupService.
     * @param receiptNumber : Binder instance of PopupService.
     * @return boolean : status.
     */
    public boolean registerIntent(Intent clickIntent, int receiptNumber) {
        entryLog();
        boolean status = false;
        try {
            if (clickIntent != null) {
                status = PopupManager.getInstance().registerIntent(clickIntent, receiptNumber);
            } else {
                sLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_CLICKINTENT,
                        "registerIntent() clickIntent is null");
            }
        } catch (RuntimeException remoteException) {
            sLogerInstance.error(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_REGISTERINTENT_EXCEPTION,
                    "registerIntent() Popup service registerIntent exception");
            exceptionLog("registerIntent() Popup service registerIntent exception", remoteException);
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to register intent list.
     * @param clickIntentList : Binder instance of PopupService.
     * @param receiptNumber : Binder instance of PopupService.
     * @return boolean : status.
     */
    public boolean registerIntent(List<Intent> clickIntentList, int receiptNumber) {
        entryLog();
        boolean status = false;
        try {
            if (clickIntentList != null) {
                status = PopupManager.getInstance().registerIntent(clickIntentList, receiptNumber);
            } else {
                sLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_REGISTERINTENT_CLICKINTENTLIST,
                        "registerIntent() with list clickIntent is null");

            }
        } catch (RuntimeException remoteException) {
            exceptionLog("registerIntent() with list Popup service registerIntent exception", remoteException);
            sLogerInstance.error(AntiTheftLogIds.ANTITHEFT_POPUPCONTROLMANAGER_REGISTERINTENT_LIST_EXCEPTION,
                    "registerIntent() with list Popup service registerIntent exception");
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to get receipt number.
     * @param mReceiptNumber : receipt number.
     */
    public void setReceiptNumber(int mReceiptNumber) {
        entryLog();
        this.mReceiptNumber = mReceiptNumber;
        exitLog();
    }

    /**
     * @brief Method to get popup cancel status.
     * @return int : popup cancel status.
     */
    public int getCancelStatusFalse() {
        entryLog();
        exitLog();
        return mCancelStatusFalse;
    }

}
