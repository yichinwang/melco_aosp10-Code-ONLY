/**
 * @file        PopupControlManager.java
 * @brief       This class interacts with PopupService.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.popup;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Intent;
import android.graphics.Point;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @brief This class interacts with PopupControlManager.
 */
public class PopupControlManager implements IPopupControlManager {

    /**
     * Member variable to store static instance of PopupControlManager.
     */
    private static final PopupControlManager POP_UP_MANAGER = new PopupControlManager();


    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the value of popup receipt number.
     */
    private int mReceiptNumber = SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER;

    /**
     * Member Variable to hold the key value pair of popup id and receipt number.
     */
    private HashMap<Integer, Integer> mPopupIdReceiptNumber = new HashMap<>();

    /**
     * Default constructor
     */
    private PopupControlManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get instance of PopupControlManager class.
     * @return PopupManager: Instance of PopupControlManager class.
     */
    public static PopupControlManager getInstance() {
        return POP_UP_MANAGER;
    }

    /**
     * @brief Method to show Pop up.
     * @param popUpId : int popUp Id.
     * @param extPopupReqInfo : ExtPopupReqInfo.
     * @param extPopupNotificationListener : ExtPopupNotificationListener.
     * @return int : receipt number
     */
    @Override
    public int show(int popUpId, ExtPopupReqInfo extPopupReqInfo, ExtPopupNotificationListener
            extPopupNotificationListener) {
        entryLog();
        TraceLog.log("PopUpService", "PopUpId  " + popUpId);
        mLoggerInstance.info(SystemSettingServiceLogId.POPUP_CONTROL_MNGR_POPUP_ID, "popupId:" + popUpId);
        mLoggerInstance.info(SystemSettingServiceLogId.POPUP_CONTROL_MNGR_POPUP_ID, "mPopupIdReceiptNumber:"
                + mPopupIdReceiptNumber);

        try {
            if (extPopupNotificationListener != null) {
                if (!mPopupIdReceiptNumber.containsKey(popUpId)) {
                    cancel(mReceiptNumber, false);
                    mReceiptNumber = PopupManager.getInstance()
                            .show(extPopupReqInfo, extPopupNotificationListener);
                    mPopupIdReceiptNumber.put(popUpId, mReceiptNumber);
                }
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.NULL_POPU_NOTIFICATION_LISTENER);
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.POPU_NOTIFICATION_LISTENER_ERROR_STATUS,
                    remoteException.getMessage());
        }
        exitLog();
        return mReceiptNumber;
    }

    /**
     * @brief Method to get receipt number of popup which is opened.
     * @param popupId : int popup id.
     * @return int : receipt number.
     */
    public int getmReceiptNumber(int popupId) {
        int value = SysInterfaceConstant.INVALID_VALUE;
        if (mPopupIdReceiptNumber != null && mPopupIdReceiptNumber.containsKey(popupId)) {
            value = mPopupIdReceiptNumber.get(popupId);
        }
        return value;
    }

    /**
     * @brief Method to cancel popup.
     * @param receiptNumber : int receipt number.
     * @param needReplay : boolean needReply.
     * @return boolean : status.
     */
    @Override
    public boolean cancel(int receiptNumber, boolean needReplay) {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.POPUP_CANCEL, "receiptNum:" + receiptNumber
                + " needReplay:" + needReplay);
        boolean status = false;
        try {
            status = PopupManager.getInstance().cancel(receiptNumber, needReplay);
            if (status) {
                removeIdFromMap(receiptNumber);
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_CANCEL_EXCEPTION);
        }
        exitLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, " exit cancel return status : " + status);
        return status;
    }

    /**
     * @brief Method to update popup info.
     * @param receiptNumber : int receipt number.
     * @param extPopupUpdateInfo : ExtPopupUpdateInfo.
     * @return boolean : status.
     */
    @Override
    public boolean update(int receiptNumber, ExtPopupUpdateInfo extPopupUpdateInfo) {
        entryLog();
        boolean status = false;
        try {
            status = PopupManager.getInstance().update(receiptNumber, extPopupUpdateInfo);
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_UPDATE_EXCEPTION,
                    remoteException.getMessage());
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to add observer.
     * @param iPopupObserver : IPopupObserver.
     * @return boolean : request status.
     */
    @Override
    public boolean addObserver(IPopupObserver iPopupObserver) {
        entryLog();
        boolean status = false;
        try {
            if (iPopupObserver != null) {
                status = PopupManager.getInstance().addObserver(iPopupObserver);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_ADD_OBSERVER_NULL);
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_ADD_OBSERVER_EXCEPTION,
                    remoteException.getMessage());
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to remove observer.
     * @param iPopupObserver : IPopupObserver.
     * @return boolean : request status.
     */
    @Override
    public boolean removeObserver(IPopupObserver iPopupObserver) {
        entryLog();
        boolean status = false;
        try {
            if (iPopupObserver != null) {
                status = PopupManager.getInstance().removeObserver(iPopupObserver);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_REMOVE_OBSERVER_NULL);
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_REMOVE_OBSERVER_EXCEPTION,
                    remoteException.getMessage());
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to get receipt number.
     * @param intent : Intent to get receipt number.
     * @return int : receipt number.
     */
    @Override
    public int getReceiptNumber(Intent intent) {
        entryLog();
        int receiptNumber = 0;
        if (intent != null) {
            receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_GET_RECEIPT_INTENT_NULL);
        }
        exitLog();
        return receiptNumber;
    }

    /**
     * @brief Method to set popup binder.
     * @param service : Binder instance of PopupService.
     */
    @Override
    public void setPopupBinder(IBinder service) {
        entryLog();
        if (service != null) {
            PopupManager.setBinder(service);
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_SET_BINDER_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to create intent.
     * @return Intent : Intent.
     */
    @Override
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
    @Override
    public boolean registerIntent(Intent clickIntent, int receiptNumber) {
        entryLog();
        boolean status = false;
        try {
            if (clickIntent != null) {
                status = PopupManager.getInstance().registerIntent(clickIntent, receiptNumber);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_REGISTER_INTENT_NULL);
            }
        } catch (RuntimeException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .POPUP_REGISTER_INTENT_EXCEPTION, remoteException.getMessage());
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
    @Override
    public boolean registerIntent(List<Intent> clickIntentList, int receiptNumber) {
        entryLog();
        boolean status = false;
        try {
            if (clickIntentList != null) {
                status = PopupManager.getInstance().registerIntent(clickIntentList, receiptNumber);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_REGISTER_INTENT1_NULL);
            }
        } catch (RuntimeException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_REGISTER_INTENT1_EXCEPTION,
                    remoteException.getMessage());
        }
        exitLog();
        return status;
    }

    /**.
     * @brief This method removes the data of cancelled popup id
     * @param receiptNumber : Popup receipt number.
     */
    @Override
    public void removeIdFromMap(int receiptNumber) {
        entryLog();
        Iterator<Map.Entry<Integer, Integer>> iterator = mPopupIdReceiptNumber.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<Integer, Integer> entry = iterator.next();
            if (entry.getValue() == receiptNumber) {
                iterator.remove();
            }
        }
        mLoggerInstance.info(SystemSettingServiceLogId.POPUP_CONTROL_MNGR_REMOVE_ID, "receiptNumber: " + receiptNumber);
        mLoggerInstance.info(SystemSettingServiceLogId.POPUP_CONTROL_MNGR_REMOVE_ID, "mPopupIdReceiptNumber:"
                + mPopupIdReceiptNumber);

        exitLog();
    }

    /**
     * @brief  This method set popup position
     * @return : point value
     */
    public Point setPopupPosition(int x, int y) {
        Point point = new Point();
        point.x = x;
        point.y = y;
        return point;
    }

    /**
     * @brief Method to cancel Active popup
     */
    public void cancelActivePopup() {
        entryLog();
        cancel(mReceiptNumber, false);
        exitLog();
    }

    /**
     * @brief Method used to dismiss all reset popup.
     */
    @Override
    public void dismissResetPopup() {
        entryLog();
        if (mPopupIdReceiptNumber != null) {
            if (mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant.PopUpId.RESET_APP_DRAWER)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.RESET_RESTORE_APPS)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.RESET_RESTORE_APPS_STATUS)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.RESET_RESTORE_SETTINGS)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.RESET_CLEAR_PERSONAL_DATA)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.RESET_MODEM_RESET)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.RESET_WIFI_PASSWORD)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.RESET_FACTORY_RESET)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.SYSTEM_INFO_FCC_ID)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.RESTORE_APP_PROGRESS)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.SECOND_APP_POPUP)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.RESET_RESTORE_APPS_CONFIRMATION)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.RESET_WIFI_PASSWORD_PROJECTION_SUCCESS)
                    || mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant
                    .PopUpId.RESET_RESTORE_APPS_SUCCESS)) {
                cancel(mReceiptNumber, false);
            }
        }
        exitLog();
    }

    /**
     * @brief Method used to dismiss Abnormal DisplayTemp popup.
     */
    @Override
    public void dismissAbnormalTempPopup() {
        entryLog();
        if (mPopupIdReceiptNumber != null) {
            if (mPopupIdReceiptNumber.containsKey(SystemSettingServiceConstant.PopUpId.ABNORMAL_TEMP_STATUS)) {
                cancel(mReceiptNumber, false);
            }
        }
    }

}

