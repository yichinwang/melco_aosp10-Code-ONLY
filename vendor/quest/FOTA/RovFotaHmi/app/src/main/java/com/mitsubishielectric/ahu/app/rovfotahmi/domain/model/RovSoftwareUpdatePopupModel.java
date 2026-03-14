/**
 * @file RovSoftwareUpdatePopupModel.java
 * @brief Model class used for software update popup related calls and events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiLogIds;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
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
public class RovSoftwareUpdatePopupModel implements ISoftwareUpdatePopupModel {

    /**
     * Saving display status of {@link com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.TimePickerActivity}
     */
    public static boolean sActivityDisplayStatus = false;
    /**
     * Variable to denote vehicle state is Electric or not.
     */
    public static boolean sIsElectric = false;
    /**
     * Variable to denote system state is TIMED or not.
     */
    private static boolean sIsTimedState = false;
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
    private List<SoftwareUpdateData> mPendingPopupList = new ArrayList<>();
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Instance of IRoVServiceCallback
     */
    private IRoVServiceCallback mIRoVServiceCallback;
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
     * @brief Default constructor of RovSoftwareUpdatePopupModel.
     */
    public RovSoftwareUpdatePopupModel() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
        mPopupServiceConnection = new PopupServiceConnection();
    }

    /**
     * @param context : Instance of Context.
     * @brief Method used to initialize the services.
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mContext = context;
        TraceLog.entryLog();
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
        int status = RovFotaHmiConstants.DEFAULT_SHOWING_STATUS;
        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData(popupType, reqInfo, popupNotificationListener);
        mPendingPopupList.add(softwareUpdateData);
        mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_SHOWPOPUP_BIND_STATUS,
                mBindStatus,
                RovFotaHmiConstants.TAG + "BindStatus " + mBindStatus);
        if (!mBindStatus) {
            bindEsmService(mContext);
        } else {
            status = show(popupType, reqInfo, popupNotificationListener);
        }
        return status;
    }

    /**
     * @param popupReceiptNumber : Type of popup.
     * @param updateInfo         : Instance of ExtPopupReqInfo.
     * @return boolean : Status of the operation.
     * @brief Method used to update popup.
     */
    @Override
    public boolean updatePopup(int popupReceiptNumber, ExtPopupUpdateInfo updateInfo) {
        boolean status = false;
        try {
            status = PopupManager.getInstance().update(popupReceiptNumber, updateInfo);
            mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_UPDATEPOPUP_STATUS,
                    status,
                    RovFotaHmiConstants.TAG + "updatePopup popup status " + status);
        } catch (RemoteException exception) {
            mLogUtility.error(RovFotaHmiLogIds.SWPOPUPMODEL_UPDATEPOPUP_EXCEPTION,
                    exception.getMessage(),
                    RovFotaHmiConstants.TAG + exception.getMessage());
        }
        return status;
    }

    /**
     * @param popupType : Popup type.
     * @return boolean : status of current dismissed popup.
     * @brief Method used to dismiss current showing popup.
     */
    @Override
    public boolean dismissPopup(final int popupType) {
        boolean status = false;
        try {
            mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_DISMISSPOPUP_POPUP_TYPE,
                    popupType,
                    RovFotaHmiConstants.TAG + "PopupType : " + popupType);
            if (isShowing(popupType)) {
                int receiptNumber = getReceiptNumber(popupType);
                status = PopupManager.getInstance().cancel(receiptNumber, true);
                mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_DISMISSPOPUP_STATUS,
                        status,
                        RovFotaHmiConstants.TAG + "dismiss popup status " + status);
                if (status) {
                    mPopupStatusList.remove(popupType);
                }
            } else {
                mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_DISMISSPOPUP_NOT_SHOWING,
                        "No popup visible to dismiss",
                        RovFotaHmiConstants.TAG + " No popup visible to dismiss");
            }
        } catch (RemoteException exception) {
            mLogUtility.error(RovFotaHmiLogIds.SWPOPUPMODEL_DISMISSPOPUP_EXCEPTION,
                    exception.getMessage(),
                    RovFotaHmiConstants.TAG + exception.getMessage());
        }
        return status;
    }

    /**
     * @param popupType : Popup type.
     * @return boolean : status of popup display.
     * @brief Method used to check whether a particular type of popup is already showing.
     */
    @Override
    public boolean isShowing(final int popupType) {
        boolean status = mPopupStatusList.containsKey(popupType);
        return status;
    }

    /**
     * @param popupType : Popup type.
     * @return int : receipt number of the popup is available. Else -1.
     * @brief Method used to get receipt number of a particular type of popup.
     */
    @Override
    public int getReceiptNumber(final int popupType) {
        int receiptNumber = RovFotaHmiConstants.INVALID_RECEIPT_NUMBER;
        if (isShowing(popupType)) {
            receiptNumber = mPopupStatusList.get(popupType);
        }
        mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_GETRECEIPTNUMBER,
                receiptNumber,
                RovFotaHmiConstants.TAG + receiptNumber);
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
        mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_SHOW_POPUP_TYPE,
                popupType,
                RovFotaHmiConstants.TAG + popupType);
        int status = RovFotaHmiConstants.DEFAULT_SHOWING_STATUS;
        try {
            status = PopupManager.getInstance().show(reqInfo, popupNotificationListener);
            mPopupStatusList.put(popupType, status);
        } catch (RemoteException exception) {
            mLogUtility.error(RovFotaHmiLogIds.SWPOPUPMODEL_SHOW_EXCEPTION,
                    exception.getMessage(),
                    RovFotaHmiConstants.TAG + exception.getMessage());
        }
        return status;
    }

    /**
     * @brief Method used to dismiss all popups.
     */
    @Override
    public void dismissAllPopup() {
        Iterator iterator = mPopupStatusList.entrySet().iterator();
        ArrayList<Integer> removedKey = new ArrayList<>();
        while (iterator.hasNext()) {
            Map.Entry pair = (Map.Entry) iterator.next();
            try {
                int popupReceiptNumber = (int) pair.getValue();
                mLogUtility.warn(RovFotaHmiLogIds.SWPOPUPMODEL_DISMISSALLPOPUP_RECEIPT_NUMBER,
                        popupReceiptNumber,
                        RovFotaHmiConstants.TAG + "popupReceiptNumber " + popupReceiptNumber);
                if (popupReceiptNumber > RovFotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    boolean status = PopupManager.getInstance().cancel(popupReceiptNumber, true);
                    if (status) {
                        removedKey.add((Integer) pair.getKey());
                    }
                }
            } catch (RemoteException exception) {
                mLogUtility.error(RovFotaHmiLogIds.SWPOPUPMODEL_DISMISSALLPOPUP_EXCEPTION,
                        exception.getMessage(),
                        RovFotaHmiConstants.TAG + exception.getMessage());
            }
        }
        mPopupStatusList.keySet().removeAll(removedKey);
        removedKey.clear();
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
    private void bindEsmService(Context context) {
        TraceLog.entryLog();
        try {
            mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_BIND_ESM_SERVICE);
            Intent intentExtService = new Intent(Const.ESM_PACKAGE);
            intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            if (context.bindService(intentExtService, mPopupServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_SUCCESS,
                        "Extended service binding success",
                        RovFotaHmiConstants.TAG + " Extended service binding success");
            } else {
                mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_FAILED,
                        "Extended service binding failed",
                        RovFotaHmiConstants.TAG + " Extended service binding failed");
            }
        } catch (SecurityException exception) {
            mLogUtility.error(RovFotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_EXCEPTION,
                    "Exception " + exception.getMessage(),
                    RovFotaHmiConstants.TAG + exception.getMessage());
        }
        TraceLog.entryLog();
    }

    /**
     * @param service Instance of iBinder
     * @brief Method used to set iBinder.
     */
    public void setPopUpBinder(IBinder service) {
        TraceLog.entryLog();
        mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_INITIATE_EXT_SERVICE_SET_BINDER_FOR_POPUP);
        if (service != null) {
            ExtSrvManager.setBinder(service);
            IBinder popupManager = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
            if (popupManager != null) {
                PopupManager.setBinder(popupManager);

                for (SoftwareUpdateData softwareUpdateData : mPendingPopupList) {
                    if (softwareUpdateData != null) {
                        showPopup(softwareUpdateData.getPopupType(), softwareUpdateData.getPopupReqInfo(),
                                softwareUpdateData.getPopupNotificationListener());
                    } else {
                        mLogUtility.warn(RovFotaHmiLogIds.SWPOPUPMODEL_SERVICECONNECTED_POPUPDATA,
                                " popupData is null",
                                RovFotaHmiConstants.TAG + " popupData is null");
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        " RovSoftwareUpdatePopupModel onServiceConnected PopupServiceConnection : null",
                        RovFotaHmiConstants.TAG + " PopupServiceConnection : null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param serviceCallback : Instance of IRoVServiceCallback.
     * @brief Method used to initialize the service callback.
     */
    @Override
    public void setServiceCallback(IRoVServiceCallback serviceCallback) {
        TraceLog.entryLog();
        this.mIRoVServiceCallback = serviceCallback;
        TraceLog.exitLog();
    }

    @Override
    public void setSystemState(boolean state) {
        TraceLog.entryLog();
        sIsTimedState = state;
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "setSystemState called in model "
                + sIsTimedState);
        mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_SYSTEM_STATE_SET_IN_MODEL, " system state "
                + sIsTimedState);
        TraceLog.exitLog();
    }

    @Override
    public void setEvState(boolean state) {
        TraceLog.entryLog();
        this.sIsElectric = state;
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "setEVState called in model "
                + sIsElectric);
        mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_EV_STATE_SET_IN_MODEL, " EV state "
                + sIsElectric);
        TraceLog.exitLog();
    }

    /**
     * @param popupType : Defines the popup type/ map key
     * @brief Method used to remove popup type from the map
     */
    @Override
    public void removePopupEntryFromMap(int popupType) {
        int value = mPopupStatusList.remove(popupType);
        TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG, " previous value: " + value);
    }

    /**
     * Method for starting user interaction timer when popup is displayed.
     */
    public void startUserInteractionTimer() {
        TraceLog.entryLog();
        if (sIsTimedState || RovSoftwareUpdatePopupModel.sActivityDisplayStatus
                || SoftwareUpdatePopupPresenter.getInstance().isShowing(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE)
                || SoftwareUpdatePopupPresenter.getInstance().isShowing(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_SECOND)
                || SoftwareUpdatePopupPresenter.getInstance().isShowing(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED)
                || SoftwareUpdatePopupPresenter.getInstance().isShowing(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION)
                || SoftwareUpdatePopupPresenter.getInstance().isShowing(
                        RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0968)) {

            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    "Going to start User Interaction Timer in TIMED state");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_GOING_TO_START_IN_TIMED);
            if (mUserInteractionTimeOutThread != null) {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "User Interaction Timer is not null, "
                        + "so cancelling");
                mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_NOT_NULL_SO_CANCELLING);
                mUserInteractionTimerHandler.removeCallbacks(mUserInteractionTimeOutThread);
                mUserInteractionTimeOutThread = null;
            }
            mIsUserInteractionTimerRunning = true;
            mUserInteractionTimeOutThread = new UserInteractionTimeOutThread();
            mUserInteractionTimerHandler.postDelayed(mUserInteractionTimeOutThread,
                    RovFotaHmiConstants.USER_INTERACTION_TIME_INTERVAL);
        } else {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    "User Interaction Timer not starting since system state is not TIMED");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_NOT_STARTING_NON_TIMED);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for rescheduling user interaction timer when touch intents received from Popup.
     */
    public void rescheduleUserInteractionTimer() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "reschedule User Interaction Timer ");
        mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_RESCHEDULED);
        if (mIsUserInteractionTimerRunning && mUserInteractionTimeOutThread != null) {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "User Interaction Timer not null already running ");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_NOT_NULL_ALL_READY_RUNNING);
            mUserInteractionTimerHandler.removeCallbacks(mUserInteractionTimeOutThread);
            mUserInteractionTimeOutThread = null;
            startUserInteractionTimer();
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "rescheduling of User Interaction timer successful");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_RESCHEDULED_SUCCESSFULLY);
        } else {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    "User Interaction Timer already cancelled, so not rescheduling ");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_NOT_RESCHEDULED);
        }
        TraceLog.exitLog();
    }

    /**
     * Method for cancelling user interaction timer when Popup is dismissed.
     */
    public void cancelUserInteractionThread() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Going to cancel User Interaction timer ");
        mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_CANCELLED);
        if (mIsUserInteractionTimerRunning && mUserInteractionTimeOutThread != null) {
            mUserInteractionTimerHandler.removeCallbacks(mUserInteractionTimeOutThread);
            mIsUserInteractionTimerRunning = false;
            mUserInteractionTimeOutThread = null;
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "cancelled User Interaction Timer Successfully ");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_CANCELLED_SUCCESSFULLY);
        } else {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "User Interaction Timer already cancelled ");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_ALREADY_CANCELLED);
        }
        TraceLog.exitLog();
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
                mBindStatus = true;
                mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_BIND_ESM_SERVICE_ONSERVICE_CONNECTED);
                setPopUpBinder(service);
            } catch (NullPointerException e) {
                mLogUtility.error(RovFotaHmiLogIds.SWPOPUPMODEL_SERVICECONNECTED_EXCEPTION, e.getMessage(),
                        RovFotaHmiConstants.TAG + " Exception: " + e.getMessage());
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
            mBindStatus = false;
            mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_SERVICEDISCONNECTED_EXCEPTION,
                    " Extended service is disconnected",
                    RovFotaHmiConstants.TAG + " Extended service is disconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * Thread which is responsible for exiting from 60sec thread.
     */
    private class UserInteractionTimeOutThread implements Runnable {
        @Override
        public void run() {
            TraceLog.entryLog();
            mIsUserInteractionTimerRunning = false;
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "User Interaction Timer Expired, "
                    + "send message to service ");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_EXPIRED);
            if (mIRoVServiceCallback != null) {
                mIRoVServiceCallback.onUserInteractionTimerExpired();
            }
            TraceLog.exitLog();
        }
    }
}
