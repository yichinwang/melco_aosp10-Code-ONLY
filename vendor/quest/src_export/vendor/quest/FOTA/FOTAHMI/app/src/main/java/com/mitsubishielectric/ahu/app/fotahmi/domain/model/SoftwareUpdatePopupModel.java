/**
 * @file      SoftwareUpdatePopupModel.java
 * @brief     Model class used for software update popup related calls and events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import static com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants.USER_INTERACTION_TIME_INTERVAL;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Model class used for software update popup related calls and events.
 */
public class SoftwareUpdatePopupModel implements ISoftwareUpdatePopupModel {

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
    private Map<Integer, SoftwareUpdateData> mPendingPopupList = Collections
            .synchronizedMap(new ConcurrentHashMap<Integer, SoftwareUpdateData>());

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the status of thread
     */
    private boolean mIsUserInteractionTimerRunning = false;

    /**
     * Variable to store value of Timeout thread handler.
     */
    private Handler mUserInteractionTimerHandler = new Handler();

    /**
     * Variable to store value of User interaction timeout thread.
     */
    private UserInteractionTimeOutThread mUserInteractionTimeOutThread;

    /**
     * @brief Default constructor of SoftwareUpdatePopupModel.
     */
    public SoftwareUpdatePopupModel() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);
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
        IsmManager.getInstance().bindService(mContext);
        TraceLog.exitLog();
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
        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData(popupType, reqInfo, popupNotificationListener);
        if (!mPendingPopupList.containsKey(popupType)) {
            mPendingPopupList.put(popupType, softwareUpdateData);
            mLogUtility.info(FotaHmiLogIds.SW_POPUPMODEL_SHOWPOPUP_ADDING_POPUPLIST,
                    popupType, "popupType: " + popupType
                            + "softwareUpdateData: " + softwareUpdateData);
        }
        mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_SHOWPOPUP_BIND_STATUS,
                mBindStatus,
                FotaHmiConstants.TAG + "BindStatus " +  mBindStatus);

        int status = checkBindStatusAndShowPopup(popupType, reqInfo, popupNotificationListener);
        return status;
    }

    /**
     * @brief Method used to show popup after checking binding status.
     * @param popupType : Type of the popup.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status.
     */
    private int checkBindStatusAndShowPopup(final int popupType, final ExtPopupReqInfo reqInfo, final
        ExtPopupNotificationListener popupNotificationListener) {
        TraceLog.entryLog();
        int status = FotaHmiConstants.DEFAULT_SHOWING_STATUS;
        mLogUtility.warn(FotaHmiLogIds.SWPOPUPMODEL_SHOWPOPUP_BIND_STATUS,
                FotaHmiConstants.TAG, "checkBindStatusAndShowPopup called "
                        + mPendingPopupList.size());
        if (!mBindStatus) {
            mLogUtility.warn(FotaHmiLogIds.SWPOPUPMODEL_SHOWPOPUP_BIND_STATUS_NOT_BOUND,
                    FotaHmiConstants.TAG, "Not bound so calling bind service");
            bindEsmService(mContext);
        } else {
            mLogUtility.warn(FotaHmiLogIds.SWPOPUPMODEL_SHOWPOPUP_BIND_STATUS_ALRDY_BOUND,
                    FotaHmiConstants.TAG, "Already bound so calling show popup");
            status = show(popupType, reqInfo, popupNotificationListener);
        }
        TraceLog.exitLog();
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
            mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_UPDATEPOPUP_STATUS,
                    status,
                    FotaHmiConstants.TAG + "updatePopup popup status " + status);
        } catch (RemoteException exception) {
            mLogUtility.error(FotaHmiLogIds.SWPOPUPMODEL_UPDATEPOPUP_EXCEPTION,
                    exception.getMessage(),
                    FotaHmiConstants.TAG + exception.getMessage());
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
            mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_DISMISSPOPUP_POPUP_TYPE,
                    popupType,
                    FotaHmiConstants.TAG + "PopupType : " + popupType);
            if (isShowing(popupType)) {
                int receiptNumber = getReceiptNumber(popupType);
                status = PopupManager.getInstance().cancel(receiptNumber, true);
                mPopupStatusList.remove(popupType);
                mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_DISMISSPOPUP_STATUS,
                        status,
                        FotaHmiConstants.TAG + "dismiss popup status " + status);
            } else {
                mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_DISMISSPOPUP_NOT_SHOWING,
                        "No popup visible to dismiss",
                        FotaHmiConstants.TAG + " No popup visible to dismiss");
            }
        } catch (RemoteException exception) {
            mLogUtility.error(FotaHmiLogIds.SWPOPUPMODEL_DISMISSPOPUP_EXCEPTION,
                    exception.getMessage(),
                    FotaHmiConstants.TAG + exception.getMessage());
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
        int receiptNumber = FotaHmiConstants.INVALID_RECEIPT_NUMBER;
        if (isShowing(popupType)) {
            receiptNumber = mPopupStatusList.get(popupType);
        }
        mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_GETRECEIPTNUMBER,
                receiptNumber,
                FotaHmiConstants.TAG + receiptNumber);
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
        mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_SHOW_POPUP_TYPE,
                popupType,
                FotaHmiConstants.TAG + popupType);
        int status = FotaHmiConstants.DEFAULT_SHOWING_STATUS;
        try {
            status = PopupManager.getInstance().show(reqInfo, popupNotificationListener);
            mPopupStatusList.put(popupType, status);
        } catch (RemoteException exception) {
            mLogUtility.error(FotaHmiLogIds.SWPOPUPMODEL_SHOW_EXCEPTION,
                    exception.getMessage(),
                    FotaHmiConstants.TAG + exception.getMessage());
        }
        return status;
    }

    /**
     * @brief Method used to dismiss all popups.
     */
    @Override
    public void dismissAllPopup() {
        Iterator iterator = mPopupStatusList.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry pair = (Map.Entry) iterator.next();
            try {
                int popupReceiptNumber = (int) pair.getValue();
                mLogUtility.warn(FotaHmiLogIds.SWPOPUPMODEL_DISMISSALLPOPUP_RECEIPT_NUMBER,
                        popupReceiptNumber,
                        FotaHmiConstants.TAG + "popupReceiptNumber " + popupReceiptNumber);
                if (popupReceiptNumber > FotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    PopupManager.getInstance().cancel(popupReceiptNumber, true);
                }
            } catch (RemoteException exception) {
                mLogUtility.error(FotaHmiLogIds.SWPOPUPMODEL_DISMISSALLPOPUP_EXCEPTION,
                        exception.getMessage(),
                        FotaHmiConstants.TAG + exception.getMessage());
            }
            iterator.remove();
        }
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
            mLogUtility.info(FotaHmiLogIds.SW_SERVICE_BIND_ESM_SERVICE);
            Intent intentExtService = new Intent(Const.ESM_PACKAGE);
            intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            if (context.bindService(intentExtService, mPopupServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_SUCCESS,
                        "Extended service binding success",
                        FotaHmiConstants.TAG + " Extended service binding success");
            } else {
                mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_FAILED,
                        "Extended service binding failed",
                        FotaHmiConstants.TAG + " Extended service binding failed");
            }
        } catch (SecurityException exception) {
            mLogUtility.error(FotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_EXCEPTION,
                    "Exception " + exception.getMessage(),
                    FotaHmiConstants.TAG + exception.getMessage());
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
                mLogUtility.info(FotaHmiLogIds.SW_SERVICE_BIND_ESM_SERVICE_ONSERVICE_CONNECTED);
                setPopUpBinder(service);
            } catch (NullPointerException exception) {
                mLogUtility.error(FotaHmiLogIds.SWPOPUPMODEL_SERVICECONNECTED_EXCEPTION,
                        exception.getMessage(),
                        FotaHmiConstants.TAG + " Exception: " + exception.getMessage());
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
            mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_SERVICEDISCONNECTED_EXCEPTION,
                    " Extended service is disconnected",
                    FotaHmiConstants.TAG + " Extended service is disconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to set iBinder.
     * @param service Instance of iBinder
     */
    public void setPopUpBinder(IBinder service) {
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.SW_SERVICE_INITIATE_EXT_SERVICE_SET_BINDER_FOR_POPUP);
        Iterator iterator = mPendingPopupList.entrySet().iterator();
        if (service != null) {
            mBindStatus = true;
            ExtSrvManager.setBinder(service);
            IBinder popupManager = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
            if (popupManager != null) {
                PopupManager.setBinder(popupManager);
                while (iterator.hasNext()) {
                    Map.Entry pair = (Map.Entry) iterator.next();
                    SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) pair.getValue();
                    if (softwareUpdateData != null) {
                        checkBindStatusAndShowPopup(softwareUpdateData.getPopupType(),
                                softwareUpdateData.getPopupReqInfo(),
                                softwareUpdateData.getPopupNotificationListener());
                    } else {
                        mLogUtility.warn(FotaHmiLogIds.SWPOPUPMODEL_SERVICECONNECTED_POPUPDATA,
                                " popupData is null",
                                FotaHmiConstants.TAG + " popupData is null");
                    }
                }
                mPendingPopupList.clear();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        " SoftwareUpdatePopupModel onServiceConnected PopupServiceConnection : null",
                        FotaHmiConstants.TAG + " PopupServiceConnection : null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * Thread which is responsible for exiting from 60sec thread.
     */
    private class UserInteractionTimeOutThread implements Runnable {
        @Override
        public void run() {
            TraceLog.entryLog();
            mIsUserInteractionTimerRunning = false;
            mLogUtility.info(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_TIMER_FINISHED);
            // Send intent to Service
            sendUserInActiveIntentToService();
            TraceLog.exitLog();
        }
    }

    /**
     * Method for starting user interaction timer when popup is displayed.
     */
    public void startUserInteractionTimer() {
        TraceLog.entryLog();
        ESystemState eSystemState = IsmManager.getInstance().getSystemState();
        if (eSystemState == ESystemState.TIMED) {
            mLogUtility.info(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_TIMER_GOING_TO_START_IN_TIMED);
            if (mUserInteractionTimeOutThread != null) {
                mLogUtility.info(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_TIMER_NOT_NULL_SO_CANCELLING);
                mUserInteractionTimerHandler.removeCallbacks(mUserInteractionTimeOutThread);
                mUserInteractionTimeOutThread = null;
            }
            mIsUserInteractionTimerRunning = true;
            mUserInteractionTimeOutThread = new UserInteractionTimeOutThread();
            mUserInteractionTimerHandler.postDelayed(mUserInteractionTimeOutThread, USER_INTERACTION_TIME_INTERVAL);
        } else {
            mLogUtility.info(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_TIMER_NOT_STARTING_NON_TIMED);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for rescheduling user interaction timer when touch intents received from Popup.
     */
    public void rescheduleUserInteractionTimer() {
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_TIMER_RESCHEDULED);
        if (mIsUserInteractionTimerRunning && mUserInteractionTimeOutThread != null) {
            mLogUtility.info(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_TIMER_NOT_NULL_ALL_READY_RUNNING);
            mUserInteractionTimerHandler.removeCallbacks(mUserInteractionTimeOutThread);
            mUserInteractionTimeOutThread = null;
            startUserInteractionTimer();
            mLogUtility.info(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_TIMER_RESCHEDULED_SUCCESSFULLY);
        } else {
            mLogUtility.info(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_TIMER_NOT_RESCHEDULED);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for cancelling user interaction timer when Popup is dismissed.
     */
    public void cancelUserInteractionThread() {
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_TIMER_CANCELLED);
        if (mIsUserInteractionTimerRunning && mUserInteractionTimeOutThread != null) {
            mUserInteractionTimerHandler.removeCallbacks(mUserInteractionTimeOutThread);
            mIsUserInteractionTimerRunning = false;
            mUserInteractionTimeOutThread = null;
            mLogUtility.info(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_TIMER_CANCELLED_SUCCESSFULLY);
        } else {
            mLogUtility.info(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_TIMER_ALREADY_CANCELLED);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for sending user inactive intent to service.
     */
    public void sendUserInActiveIntentToService() {
        TraceLog.entryLog();
        ESystemState eSystemState = IsmManager.getInstance().getSystemState();
        if (eSystemState == ESystemState.TIMED) {
            Intent enableIntent = new Intent();
            enableIntent.setAction(com.mitsubishielectric.ahu.appservice.ota.common
                    .Const.ACTION_OTA_UPDATE_USER_INACTIVITY_TIMER_EXPIRED);
            enableIntent.addCategory(com.mitsubishielectric.ahu.appservice.ota.common
                    .Const.CATEGORY_WIFI_UPDATE);
            mContext.sendBroadcast(enableIntent);
            mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SENT_USER_INACTIVE_INTENT_TO_SERVICE,
                    "eSystemState " + eSystemState);
            TraceLog.exitLog();
        } else {
            mLogUtility.info(FotaHmiLogIds.SW_UPDATE_NOT_SENDING_USER_INACTIVE_INTENT_TO_SERVICE,
                    "eSystemState " + eSystemState);
        }
    }
}
