package com.mitsubishielectric.ahu.app.wificlientsettings.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Model class used for wifi client popup related calls and events.
 */
public class WifiClientPopupModel implements IWifiClientPopupModel {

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
    private ConcurrentHashMap<Integer, Integer> mPopupStatusList = new ConcurrentHashMap<>();

    /**
     * List of pending popups to be shown.
     */
    private ConcurrentHashMap<Integer, WifiClientData> mPendingPopupList = new ConcurrentHashMap<>();

    /**
     * List of popups to be removed.
     */
    private final HashSet<Integer> mRemovePopupList = new HashSet<>();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor of SoftwareUpdatePopupModel.
     */
    public WifiClientPopupModel() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        mPopupServiceConnection = new PopupServiceConnection();
    }

    /**
     * @param context : Instance of Context.
     * @brief Method used to initialize the services.
     */
    @Override
    public void initialize(Context context) {
        mContext = context;
        bindPopupService(context);
    }

    /**
     * @param popupType                 : Type of the popup.
     * @param reqInfo                   : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status.
     * @brief Method used to show popup.
     */
    @Override
    public int showPopup(final int popupType, final ExtPopupReqInfo reqInfo, final
        ExtPopupNotificationListener popupNotificationListener) {
        TraceLog.entryLog();
        int status = WifiClientSettingsHmiConstants.DEFAULT_SHOWING_STATUS;
        WifiClientData wifiClientData = new WifiClientData(popupType, reqInfo, popupNotificationListener);
        if (!mPendingPopupList.containsKey(popupType)) {
            mPendingPopupList.put(popupType, wifiClientData);
            mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_SHOWPOPUP_ADDING_POPUPLIST);
        }
        mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_SHOWPOPUP_BIND_STATUS, mBindStatus,
                WifiClientSettingsHmiConstants.TAG + "BindStatus " + mBindStatus);
        if (!mBindStatus) {
            bindPopupService(mContext);
        } else {
            status = show(popupType, reqInfo, popupNotificationListener);
            mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_SHOWPOPUP_BIND_STATUS, mBindStatus,
                    "Wifi client popup model showPopup status" + status);
        }
        return status;
    }

    /**
     * @param wifiClientContext : Object of context.
     * @brief Overridden function used to unbind the Extended service
     */
    @Override
    public void unbindPopupService(Context wifiClientContext) {
        TraceLog.entryLog();
        if (mBindStatus) {
            if (wifiClientContext != null) {
                wifiClientContext.unbindService(mPopupServiceConnection);
                mPopupServiceConnection = null;
                mPopupStatusList.clear();
                mPendingPopupList.clear();
                mRemovePopupList.clear();
                mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_UNBINDPOPUPSERVICE);
                mBindStatus = false;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param popupType : Popup type.
     * @return boolean : status of current dismissed popup.
     * @brief Method used to dismiss current showing popup.
     */
    @Override
    public boolean dismissPopup(final int popupType) {
        TraceLog.entryLog();
        boolean cancelStatus = false;
        try {
            mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_DISMISSPOPUP_POPUP_TYPE, popupType,
                    WifiClientSettingsHmiConstants.TAG + "PopupType : " + popupType);
            if (mPopupStatusList != null) {
                if (mPopupStatusList.containsKey(popupType)) {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_POPUP_LIST_CONTAINS_KEY);
                    int receiptNumber = mPopupStatusList.get(popupType);
                    mLogUtility.info(WifiClientSettingsLogIds.WC_POPUP_LIST_CONTAINS_KEY_RECEIPT_NUMBER, receiptNumber,
                            WifiClientSettingsHmiConstants.TAG + " Received receipt number " + receiptNumber);
                    cancelStatus = PopupManager.getInstance().cancel(receiptNumber, true);
                    mLogUtility.info(WifiClientSettingsLogIds.WC_POPUP_CANCEL_WITH_TYPE_STATUS,
                            cancelStatus,
                            WifiClientSettingsHmiConstants.TAG + "cancelStatus " + cancelStatus);
                    if (cancelStatus) {
                        mPopupStatusList.remove(popupType);
                        mLogUtility.info(WifiClientSettingsLogIds.WC_POPUP_REMOVED_FROM_LIST);
                    } else {
                        mLogUtility.info(WifiClientSettingsLogIds.WC_POPUP_NOT_REMOVED_FROM_LIST);
                    }
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_DISMISSPOPUP_NOT_SHOWING,
                            "No popup visible to dismiss",
                            WifiClientSettingsHmiConstants.TAG + " No popup visible to dismiss");
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_POPUP_LIST_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, exception);
            mLogUtility.error(WifiClientSettingsLogIds.WC_POPUPMODEL_DISMISSPOPUP_EXCEPTION,
                    "Exception " + exception.getMessage(),
                    WifiClientSettingsHmiConstants.TAG + exception.getMessage());
        }
        TraceLog.exitLog();
        return cancelStatus;
    }

    /**
     * @param popupType : Popup type.
     * @return boolean : status of popup display.
     * @brief Method used to check whether a particular type of popup is already showing.
     */
    @Override
    public boolean isShowing(final int popupType) {
        return mPopupStatusList.containsKey(popupType);
    }

    /**
     * @param popupType : Popup type.
     * @return int : receipt number of the popup is available. Else -1.
     * @brief Method used to get receipt number of a particular type of popup.
     */
    @Override
    public int getReceiptNumber(final int popupType) {
        int receiptNumber = WifiClientSettingsHmiConstants.INVALID_RECEIPT_NUMBER;
        if (isShowing(popupType)) {
            receiptNumber = mPopupStatusList.get(popupType);
        }
        mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_GETRECEIPTNUMBER,
                "ReceiptNumber " + receiptNumber,
                WifiClientSettingsHmiConstants.TAG + receiptNumber);
        return receiptNumber;
    }

    /**
     * @param popupType                 : Type popup displaying.
     * @param reqInfo                   : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Instance of ExtPopupNotificationListener.
     * @return int : Status of the current popup.
     * @brief Method used to show the popup.
     */
    private int show(int popupType, ExtPopupReqInfo reqInfo, ExtPopupNotificationListener
            popupNotificationListener) {
        mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_SHOW_POPUP_TYPE,
                "Popup Type " + popupType,
                WifiClientSettingsHmiConstants.TAG + popupType);
        int status = WifiClientSettingsHmiConstants.DEFAULT_SHOWING_STATUS;
        try {
            status = PopupManager.getInstance().show(reqInfo, popupNotificationListener);
            mPopupStatusList.put(popupType, status);
            mPendingPopupList.remove(popupType);
            if (!mRemovePopupList.contains(status)) {
                mRemovePopupList.add(status);
                mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_RECEIPT_NUMBER_ADDED_TO_LIST,
                        "Popup Type: " + popupType + " Receipt number: " + status);
            }
            mLogUtility.info(WifiClientSettingsLogIds.WC_POPUP_SHOWING_RECEIPT_NUMBER,
                    "popupType: " + popupType + " receipt number: " + status);
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, exception);
            mLogUtility.error(WifiClientSettingsLogIds.WC_POPUPMODEL_SHOW_EXCEPTION,
                    "Exception " + exception.getMessage(),
                    WifiClientSettingsHmiConstants.TAG + exception.getMessage());
        }
        return status;
    }

    /**
     * @brief Method used to dismiss all popups.
     */
    @Override
    public void dismissAllPopup() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_POPUP_MODEL_DISMISS_ALL_POPUP_LIST_SIZE,
                "size: " + mPopupStatusList.size());
        Iterator iterator = mPopupStatusList.entrySet().iterator();
        boolean isPopupMngrDismissedPopup = true;
        int popupReceiptNumber = WifiClientSettingsHmiConstants.DEFAULT_RECEIPT_NUMBER;
        while (iterator.hasNext()) {
            Map.Entry pair = (Map.Entry) iterator.next();
            try {
                popupReceiptNumber = (int) pair.getValue();
                mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_DISMISSALLPOPUP_RECEIPT_NUMBER,
                        "popupReceiptNumber " + popupReceiptNumber,
                        WifiClientSettingsHmiConstants.TAG + "popupReceiptNumber " + popupReceiptNumber);
                if (popupReceiptNumber > WifiClientSettingsHmiConstants.INVALID_RECEIPT_NUMBER) {
                    isPopupMngrDismissedPopup = PopupManager.getInstance().cancel(popupReceiptNumber, true);
                    mLogUtility.warn(WifiClientSettingsLogIds.WC_POPUPMODEL_DISMISSALLPOPUP_CANCELLED,
                            "popupReceiptNumber: " + popupReceiptNumber + " isCancelled: "
                                    + isPopupMngrDismissedPopup);
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, exception);
                mLogUtility.error(WifiClientSettingsLogIds.WC_POPUPMODEL_DISMISSALLPOPUP_EXCEPTION,
                        "Exception " + exception.getMessage(),
                        WifiClientSettingsHmiConstants.TAG + exception.getMessage());
            }
            if (isPopupMngrDismissedPopup) {
                iterator.remove();
                mLogUtility.warn(WifiClientSettingsLogIds.WC_POPUPMODEL_POPUPMGR_DISMSSED_POPUP_WITH_RECEIPTNUMBER,
                        "popupReceiptNumber " + popupReceiptNumber);
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.WC_POPUPMODEL_POPUPMGR_NOT_DISMSSED_POPUP_WITH_RECEIPTNUMBER,
                        "popupReceiptNumber " + popupReceiptNumber);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss all the popups.
     */
    @Override
    public void removeAllPopup() {
        TraceLog.entryLog();
        if (!mRemovePopupList.isEmpty()) {
            for (Integer popupReceiptNumber : mRemovePopupList) {
                try {
                    if (popupReceiptNumber > WifiClientSettingsHmiConstants.INVALID_RECEIPT_NUMBER) {
                        boolean dismissalStatus = PopupManager.getInstance().cancel(popupReceiptNumber, true);
                        mLogUtility.warn(WifiClientSettingsLogIds.WC_POPUPMODEL_REMOVE_POPUP_STATUS,
                                "popupReceiptNumber: " + popupReceiptNumber + " isCancelled: "
                                        + dismissalStatus);
                    }
                } catch (RemoteException e) {
                    mLogUtility.error(WifiClientSettingsLogIds.WC_POPUPMODEL_REMOVE_ALL_POPUP_EXCEPTION,
                            "Exception " + e.getMessage());
                }
            }
            mPopupStatusList.clear();
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_REMOVE_ALL_POPUP_LIST_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @param intentList         : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     * @brief Method used ti register intents for receiver.
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        PopupManager.getInstance().registerIntent(intentList, popupReceiptNumber);
    }

    /**
     * @param context : Instance of Context.
     * @brief Method used to bind popup service.
     */
    private void bindPopupService(Context context) {
        TraceLog.entryLog();
        try {
            Intent intentExtService = new Intent(Const.ESM_PACKAGE);
            intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            if (context.bindService(intentExtService, mPopupServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_BINDPOPUP_SUCCESS,
                        "Extended service binding success",
                        WifiClientSettingsHmiConstants.TAG + " Extended service binding success");
                mBindStatus = true;
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_BINDPOPUP_FAILED,
                        "Extended service binding failed",
                        WifiClientSettingsHmiConstants.TAG + " Extended service binding failed");
            }
        } catch (SecurityException exception) {
            TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, exception);
            mLogUtility.error(WifiClientSettingsLogIds.WC_POPUPMODEL_BINDPOPUP_EXCEPTION,
                    "Exception " + exception.getMessage(),
                    WifiClientSettingsHmiConstants.TAG + exception.getMessage());
        }
        TraceLog.entryLog();
    }

    /**
     * @brief PopupServiceConnection class used to handle service connection events.
     */
    class PopupServiceConnection implements ServiceConnection {

        /**
         * @param name    : Instance of Component name.
         * @param service : Instance of IBinder.
         * @brief Method used to handle when the service has been connected.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            try {
                ExtSrvManager.setBinder(service);
                IBinder popupManager = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
                if (popupManager != null) {
                    PopupManager.setBinder(popupManager);
                    mLogUtility.info(WifiClientSettingsLogIds.WC_POPUP_SERVICE_OMSERVICECONNECTED,
                            "onServiceDisconnected called : pending list size : "
                                    + mPendingPopupList.size());
                    Iterator iterator = mPendingPopupList.entrySet().iterator();
                    while (iterator.hasNext()) {
                        Map.Entry pair = (Map.Entry) iterator.next();
                        WifiClientData wifiClientData = (WifiClientData) pair.getValue();
                        if (wifiClientData != null) {
                            show(wifiClientData.getPopupType(), wifiClientData.getPopupReqInfo(),
                                    wifiClientData.getPopupNotificationListener());
                            mLogUtility.info(WifiClientSettingsLogIds.WC_PENDINGPOPUP_SHOW_CALLED);
                        } else {
                            mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_SERVICECONNECTED_POPUPDATA,
                                    " popupData is null",
                                    WifiClientSettingsHmiConstants.TAG + " popupData is null");
                        }
                    }
                    mPendingPopupList.clear();
                } else {
                    mLogUtility.warn(WifiClientSettingsLogIds.WC_POPUPMODEL_SERVICECONNECTED_POPUPSERVICECONNECTION,
                            " PopupServiceConnection : null",
                            WifiClientSettingsHmiConstants.TAG + " PopupServiceConnection : null");
                }
            } catch (NullPointerException exception) {
                TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, exception);
                mLogUtility.error(WifiClientSettingsLogIds.WC_POPUPMODEL_SERVICECONNECTED_EXCEPTION,
                        " Exception: " + exception.getMessage(),
                        WifiClientSettingsHmiConstants.TAG + " Exception: " + exception.getMessage());
            }
            TraceLog.exitLog();
        }

        /**
         * @param name : Instance of Component name.
         * @brief Method used to handle when the service has been disconnected.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_SERVICEDISCONNECTED_EXCEPTION,
                    " Extended service is disconnected",
                    WifiClientSettingsHmiConstants.TAG + " Extended service is disconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to remove receipt number from the list
     * @param popupType : popupType of current popup.
     */
    @Override
    public void removePopupFromList(int popupType) {
        TraceLog.entryLog();
        if (mPopupStatusList != null) {
            mPopupStatusList.remove(popupType);
        }
        TraceLog.log(WifiClientSettingsStringConstants.TAG,
                " Popup removed from Status List with key: " + popupType);
        mLogUtility.info(WifiClientSettingsLogIds.WC_POPUPMODEL_REMOVED_FROM_MAP_WITH_KEY,
                " Key: " + popupType);
        TraceLog.exitLog();
    }
}
