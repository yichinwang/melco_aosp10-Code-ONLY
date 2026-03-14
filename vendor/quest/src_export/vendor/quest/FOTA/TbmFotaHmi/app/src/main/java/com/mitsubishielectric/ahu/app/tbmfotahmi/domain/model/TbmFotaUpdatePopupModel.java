/**
 * @file      TbmFotaUpdatePopupModel.java
 * @brief     Model class used for software update popup related calls and events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreejith S
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiConstants;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @brief Model class used for software update popup related calls and events.
 */
public class TbmFotaUpdatePopupModel implements ITbmFotaUpdatePopupModel {

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of PopupServiceConnection.
     */
    private PopupServiceConnection mPopupServiceConnection;

    /**
     * Boolean value to denote bind status.
     */
    private boolean mBindStatus = false;

    /**
     * List of available(showing) popups.
     */
    private HashMap<Integer, Integer> mPopupStatusList = new HashMap<>();

    /**
     * List of pending popups to be shown.
     */
    private List<TbmFotaUpdateData> mPendingPopupList = new ArrayList<>();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor of TbmFotaUpdatePopupModel.
     */
    public TbmFotaUpdatePopupModel() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID);
        mPopupServiceConnection = new PopupServiceConnection();
    }

    /**
     * @brief Method used to initialize the services.
     * @param context : Instance of Context.
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mContext = context;
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to show popup.
     * @param popupType : Type of the popup.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status.
     */
    @Override
    public int showPopup(final int popupType, final ExtPopupReqInfo reqInfo, final
        ExtPopupNotificationListener popupNotificationListener) {
        TraceLog.entryLog();
        int status = TbmFotaHmiConstants.DEFAULT_SHOWING_STATUS;
        TbmFotaUpdateData tbmFotaUpdateData = new TbmFotaUpdateData(popupType, reqInfo, popupNotificationListener);
        mPendingPopupList.add(tbmFotaUpdateData);
        mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_SHOWPOPUP_BIND_STATUS,
                TbmFotaHmiConstants.TAG + "BindStatus " + mBindStatus);
        if (!mBindStatus) {
            bindEsmService(mContext);
        } else {
            status = show(popupType, reqInfo, popupNotificationListener);
        }
        return status;
    }

    /**
     * @brief Method used to update popup.
     * @param popupReceiptNumber : Type of popup.
     * @param updateInfo : Instance of ExtPopupReqInfo.
     * @return boolean : Status of the operation.
     */
    @Override
    public boolean updatePopup(int popupReceiptNumber, ExtPopupUpdateInfo updateInfo) {
        boolean status = false;
        try {
            status = PopupManager.getInstance().update(popupReceiptNumber, updateInfo);
            mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_UPDATEPOPUP_STATUS,
                    TbmFotaHmiConstants.TAG + "updatePopup popup status " + status);
        } catch (RemoteException exception) {
            mLogUtility.error(TbmFotaHmiLogIds.TBMPOPUPMODEL_UPDATEPOPUP_EXCEPTION,
                    exception.getMessage());
        }
        return status;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param popupType : Popup type.
     * @return boolean : status of current dismissed popup.
     */
    @Override
    public boolean dismissPopup(final int popupType) {
        boolean status = false;
        try {
            mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_DISMISSPOPUP_POPUP_TYPE,
                    popupType,
                    TbmFotaHmiConstants.TAG + "PopupType : " + popupType);
            if (isShowing(popupType)) {
                int receiptNumber = getReceiptNumber(popupType);
                status = PopupManager.getInstance().cancel(receiptNumber, true);
                mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_DISMISSPOPUP_STATUS,
                        TbmFotaHmiConstants.TAG + "dismiss popup status " + status);
            } else {
                mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_DISMISSPOPUP_NOT_SHOWING,
                        TbmFotaHmiConstants.TAG + " No popup visible to dismiss");
            }
        } catch (RemoteException exception) {
            mLogUtility.error(TbmFotaHmiLogIds.TBMPOPUPMODEL_DISMISSPOPUP_EXCEPTION,
                    TbmFotaHmiConstants.TAG + exception.getMessage());
        }
        return status;
    }

    /**
     * @brief Method used to check whether a particular type of popup is already showing.
     * @param popupType : Popup type.
     * @return boolean : status of popup display.
     */
    @Override
    public boolean isShowing(final int popupType) {
        boolean status = mPopupStatusList.containsKey(popupType);
        return status;
    }

    /**
     * @brief Method used to get receipt number of a particular type of popup.
     * @param popupType : Popup type.
     * @return int : receipt number of the popup is available. Else -1.
     */
    @Override
    public int getReceiptNumber(final int popupType) {
        int receiptNumber = TbmFotaHmiConstants.INVALID_RECEIPT_NUMBER;
        if (isShowing(popupType)) {
            receiptNumber = mPopupStatusList.get(popupType);
        }
        mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_GETRECEIPTNUMBER,
                TbmFotaHmiConstants.TAG + receiptNumber);
        return receiptNumber;
    }

    /**
     * @brief Method used to show the popup.
     * @param popupType : Type popup displaying.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Instance of ExtPopupNotificationListener.
     * @return int : Status of the current popup.
     */
    private int show(int popupType, ExtPopupReqInfo reqInfo, ExtPopupNotificationListener
            popupNotificationListener) {
        mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_SHOW_POPUP_TYPE,
                TbmFotaHmiConstants.TAG + popupType);
        int status = TbmFotaHmiConstants.DEFAULT_SHOWING_STATUS;
        try {
            status = PopupManager.getInstance().show(reqInfo, popupNotificationListener);
            mPopupStatusList.put(popupType, status);
        } catch (RemoteException exception) {
            mLogUtility.error(TbmFotaHmiLogIds.TBMPOPUPMODEL_SHOW_EXCEPTION,
                    TbmFotaHmiConstants.TAG + exception.getMessage());
        }
        return status;
    }

    /**
     * @brief Method used to dismiss all popups.
     */
    @Override
    public void dismissAllPopup() {
        TraceLog.entryLog();
        Iterator iterator = mPopupStatusList.entrySet().iterator();
        boolean isPopupMngrDismissedPopup = true;
        int popupReceiptNumber = TbmFotaHmiConstants.DEFAULT_RECEIPT_NUMBER;
        while (iterator.hasNext()) {
            Map.Entry pair = (Map.Entry) iterator.next();
            try {
                popupReceiptNumber = (int) pair.getValue();
                mLogUtility.warn(TbmFotaHmiLogIds.TBMPOPUPMODEL_DISMISSALLPOPUP_RECEIPT_NUMBER,
                        TbmFotaHmiConstants.TAG + "popupReceiptNumber " + popupReceiptNumber);
                if (popupReceiptNumber > TbmFotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    isPopupMngrDismissedPopup = PopupManager.getInstance().cancel(popupReceiptNumber, true);
                    mLogUtility.warn(TbmFotaHmiLogIds.TBMPOPUPMODEL_DISMISSALLPOPUP_CANCELLED,
                             "popupReceiptNumber: " + popupReceiptNumber + " isCancelled: "
                                     + isPopupMngrDismissedPopup);
                }
            } catch (RemoteException exception) {
                mLogUtility.error(TbmFotaHmiLogIds.TBMPOPUPMODEL_DISMISSALLPOPUP_EXCEPTION,
                        TbmFotaHmiConstants.TAG + exception.getMessage());
            }
            if (isPopupMngrDismissedPopup) {
                iterator.remove();
                mLogUtility.warn(TbmFotaHmiLogIds.TBMPOPUPMODEL_POPUPMGR_DISMSSED_POPUP_WITH_RECEIPTNUMBER,
                        "popupReceiptNumber " + popupReceiptNumber);
            } else {
                mLogUtility.warn(TbmFotaHmiLogIds.TBMPOPUPMODEL_POPUPMGR_NOT_DISMSSED_POPUP_WITH_RECEIPTNUMBER,
                         "popupReceiptNumber " + popupReceiptNumber);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used ti register intents for receiver.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        PopupManager.getInstance().registerIntent(intentList, popupReceiptNumber);
    }

    /**
     * @brief Method used to bind popup service.
     * @param context : Instance of Context.
     */
    private void bindEsmService(Context context) {
        TraceLog.entryLog();
        try {
            mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_SERVICE_BIND_ESM_SERVICE);
            Intent intentExtService = new Intent(Const.ESM_PACKAGE);
            intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            if (context.bindService(intentExtService, mPopupServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_BINDPOPUP_SUCCESS,
                        "Extended service binding success",
                        TbmFotaHmiConstants.TAG + " Extended service binding success");
            } else {
                mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_BINDPOPUP_FAILED,
                        "Extended service binding failed",
                        TbmFotaHmiConstants.TAG + " Extended service binding failed");
            }
        } catch (SecurityException exception) {
            mLogUtility.error(TbmFotaHmiLogIds.TBMPOPUPMODEL_BINDPOPUP_EXCEPTION,
                    TbmFotaHmiConstants.TAG + exception.getMessage());
        }
        TraceLog.entryLog();
    }

    /**
     * @brief PopupServiceConnection class used to handle service connection events.
     */
    class PopupServiceConnection implements ServiceConnection {

        /**
         * @brief Method used to handle when the service has been connected.
         * @param name : Instance of Component name.
         * @param service : Instance of IBinder.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            try {
                mBindStatus = true;
                mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_BIND_ESM_SERVICE_ONSERVICE_CONNECTED);
                setPopUpBinder(service);
            } catch (NullPointerException exception) {
                mLogUtility.error(TbmFotaHmiLogIds.TBMPOPUPMODEL_SERVICECONNECTED_EXCEPTION,
                        TbmFotaHmiConstants.TAG + " Exception: " + exception.getMessage());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle when the service has been disconnected.
         * @param name : Instance of Component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mBindStatus = false;
            mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_SERVICEDISCONNECTED_EXCEPTION,
                    " Extended service is disconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to set iBinder.
     * @param service Instance of iBinder
     */
    public void setPopUpBinder(IBinder service) {
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_SERVICE_INITIATE_EXT_SERVICE_SET_BINDER_FOR_POPUP);
        if (service != null) {
            ExtSrvManager.setBinder(service);
            IBinder popupManager = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
            if (popupManager != null) {
                PopupManager.setBinder(popupManager);

                for (TbmFotaUpdateData tbmFotaUpdateData : mPendingPopupList) {
                    if (tbmFotaUpdateData != null) {
                        showPopup(tbmFotaUpdateData.getPopupType(), tbmFotaUpdateData.getPopupReqInfo(),
                                tbmFotaUpdateData.getPopupNotificationListener());
                    } else {
                        mLogUtility.warn(TbmFotaHmiLogIds.TBMPOPUPMODEL_SERVICECONNECTED_POPUPDATA,
                                TbmFotaHmiConstants.TAG + " popupData is null");
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        " TbmFotaUpdatePopupModel onServiceConnected PopupServiceConnection : null",
                        TbmFotaHmiConstants.TAG + " PopupServiceConnection : null");
            }
        }
        TraceLog.exitLog();
    }
}
