/**
 * @file PopupControlManager.java
 * @brief This class interacts with PopupService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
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
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Instance to hold the list of listener.
     */
    private ArrayList<IPopupControlListener> mPopupControlListener = new ArrayList<>();

    /**
     * Member variable to hold the value of popup receipt number.
     */
    private int mReceiptNumber = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Member variable to hold the value of IGN Off sticky popup receipt number.
     */
    private int mIgnOffReceiptNumber = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Member variable to hold the value of KeySense popup popup receipt number.
     */
    private int mKeySenseReceiptNumber = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Member variable to hold the value of IGN Off sticky popup receipt number.
     */
    private int mTrailerCancelPopup = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;
    /**
     * Member variable to hold the value of IGN Off sticky popup receipt number.
     */
    private int mFunctionNotAvailablePopup = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Member Variable to hold the key value pair of popup id and receipt number.
     */
    private HashMap<Integer, Integer> mPopupIdReceiptNumber = new HashMap<>();

    /**
     * Member variable to store instance Popup Listener.
     */
    private ExtPopupNotificationListener mPopuplistener = new ExtPopupNotificationListener() {
        @Override
        public PopupListItemViewInfo onListViewGetView(int i, int i1, int i2) {
            return null;
        }

        @Override
        public void onSeekBarProgressChanged(int i, int i1, int i2) {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_INSIDE_ONSEEKBARPROGRESSCHANGED);
        }

        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            Log.d("quest", "display status 91 " + displayStatus);
            Log.d("quest", "extInfo status 91 " + extInfo);
            Log.d("quest", "display receiptNumber 91 " + receiptNumber);
            mLoggerInstance.debug(VehicleServiceLogId.POPUP_CNTRL_MNGR_ONSTATECHANGED,
                new Integer[]{displayStatus, extInfo, receiptNumber});

            if (displayStatus == VehicleServiceConstants.DISPLAY_STATUS_DISPOSE) {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_REMOVE_ID_FROM_MAP,
                        new Integer[]{receiptNumber, displayStatus});
                removeIdFromMap(receiptNumber);
            }

            if (mPopupControlListener != null) {
                for (int index = VehicleServiceConstants.DEFAULT_INT_VALUE;
                     index < mPopupControlListener.size(); index++) {
                    mPopupControlListener.get(index).onPopupStateChanged(displayStatus, extInfo, receiptNumber);
                }
            }
        }
    };

    /**
     * Default constructor
     */
    private PopupControlManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @return PopupManager: Instance of PopupControlManager class.
     * @brief Method to get instance of PopupControlManager class.
     */
    public static PopupControlManager getInstance() {
        return POP_UP_MANAGER;
    }

    /**
     * @param popUpId         : int popUp Id.
     * @param extPopupReqInfo : ExtPopupReqInfo.
     * @return int : receipt number
     * @brief Method to show Pop up.
     */
    @Override
    public int show(int popUpId, ExtPopupReqInfo extPopupReqInfo) {
        TraceLog.entryLog();
        TraceLog.log("PopUpService", "PopUpId  " + popUpId);
        mLoggerInstance.info(VehicleServiceLogId.POPUP_CONTROL_MNGR_POPUP_ID, popUpId);

        int receiptNumber = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;

        if (popUpId == VehicleServiceConstants.PopUpId.IGN_OFF) {
            try {
                if (mPopuplistener != null & mIgnOffReceiptNumber == VehicleServiceConstants
                    .INVALID_RECEIPT_NUMBER) {
                    mIgnOffReceiptNumber = PopupManager.getInstance()
                        .show(extPopupReqInfo, mPopuplistener);
                    receiptNumber = mIgnOffReceiptNumber;
                } else {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IGN_OFF_POPUP_PRESENT,
                        mIgnOffReceiptNumber);
                }
            } catch (RemoteException remoteException) {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_SHOW_POPUP_EXCEPTION,
                    remoteException.getMessage());
                TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
            }
        } else if (popUpId == VehicleServiceConstants.PopUpId.CONFIRM_KEYSENSE_POPUP) {
            try {
                if (mPopuplistener != null) {
                    mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_POPUP_SERVICE_CONFIRM_POPUP,
                            popUpId);
                    if (!mPopupIdReceiptNumber.containsKey(popUpId)) {
                        mKeySenseReceiptNumber = PopupManager.getInstance()
                            .show(extPopupReqInfo, mPopuplistener);
                        receiptNumber = mKeySenseReceiptNumber;
                        mPopupIdReceiptNumber.put(popUpId, receiptNumber);
                    }
                }
            } catch (RemoteException remoteException) {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_SHOW_POPUP_EXCEPTION,
                    remoteException.getMessage());
                TraceLog.exceptionLog(VehicleServiceConstants.TAG, remoteException);
            }
        } else {
            try {
                if (popUpId == VehicleServiceConstants.PopUpId.TIRE_PRESSURE_DELETE_POPUP) {
                    mTrailerCancelPopup = receiptNumber;
                } else if (popUpId == VehicleServiceConstants.PopUpId.SETUP_ALL_TIRE_PRESSURE_DELETE_POPUP) {
                    mTrailerCancelPopup = receiptNumber;
                } else if (popUpId == VehicleServiceConstants.PopUpId.TRAILER_TIRE_PRESSURE_DRIVER_DISTRACTION) {
                    mFunctionNotAvailablePopup = receiptNumber;
                } else if (popUpId == VehicleServiceConstants.PopUpId.SHORTCUT_DD_POPUP) {
                    mFunctionNotAvailablePopup = receiptNumber;
                } else {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_POPUP_CNTRL_MNGR_VAL, popUpId);
                }
                if (mPopuplistener != null) {
                    if (!mPopupIdReceiptNumber.containsKey(popUpId)) {
                        cancel(mReceiptNumber, false);
                        mReceiptNumber = PopupManager.getInstance()
                            .show(extPopupReqInfo, mPopuplistener);
                        receiptNumber = mReceiptNumber;
                        mPopupIdReceiptNumber.put(popUpId, receiptNumber);
                    } else if (popUpId == VehicleServiceConstants.PopUpId.SETTING_SAVED_POPUP) {
                        receiptNumber = mReceiptNumber;
                        mPopupIdReceiptNumber.put(popUpId, receiptNumber);
                    } else {
                        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_POPUP_CNTRL_MNGR_VAL_RECIEPT_NO,
                            new Integer[]{ popUpId, mReceiptNumber});
                    }
                } else {
                    TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                        "ExtPopupNotificationListener is null");
                    mLoggerInstance.warn(VehicleServiceLogId.NULL_POPU_NOTIFICATION_LISTENER);
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                mLoggerInstance.warn(VehicleServiceLogId.POPU_NOTIFICATION_LISTENER_ERROR_STATUS,
                    remoteException.getMessage());
            }
        }

        TraceLog.exitLog();
        return receiptNumber;
    }

    /**
     * @param receiptNumber : int receipt number.
     * @param needReplay    : boolean needReply.
     * @return boolean : status.
     * @brief Method to cancel popup.
     */
    @Override
    public boolean cancel(int receiptNumber, boolean needReplay) {
        TraceLog.entryLog();
        mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_POPUP_CONTROL_MANAGER_CANCEL,
                receiptNumber);
        Log.d("quest", "Inside cancel");
        boolean status = false;
        try {
            status = PopupManager.getInstance().cancel(receiptNumber, needReplay);
            Log.d("quest", "220status " + status);
            if (status) {
                removeIdFromMap(receiptNumber);
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(VehicleServiceLogId.POPUP_CANCEL_EXCEPTION, remoteException.getMessage());
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param receiptNumber      : int receipt number.
     * @param extPopupUpdateInfo : ExtPopupUpdateInfo.
     * @return boolean : status.
     * @brief Method to update popup info.
     */
    @Override
    public boolean update(int receiptNumber, ExtPopupUpdateInfo extPopupUpdateInfo) {
        TraceLog.entryLog();
        boolean status = false;
        try {
            status = PopupManager.getInstance().update(receiptNumber, extPopupUpdateInfo);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
            mLoggerInstance.warn(VehicleServiceLogId.POPUP_UPDATE_EXCEPTION,
                remoteException.getMessage());
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param iPopupObserver : IPopupObserver.
     * @return boolean : request status.
     * @brief Method to add observer.
     */
    @Override
    public boolean addObserver(IPopupObserver iPopupObserver) {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (iPopupObserver != null) {
                status = PopupManager.getInstance().addObserver(iPopupObserver);
            } else {
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "PopupObserver is null");
                mLoggerInstance.warn(VehicleServiceLogId.POPUP_ADD_OBSERVER_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
            mLoggerInstance.warn(VehicleServiceLogId.POPUP_ADD_OBSERVER_EXCEPTION,
                remoteException.getMessage());
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param iPopupObserver : IPopupObserver.
     * @return boolean : request status.
     * @brief Method to remove observer.
     */
    @Override
    public boolean removeObserver(IPopupObserver iPopupObserver) {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (iPopupObserver != null) {
                status = PopupManager.getInstance().removeObserver(iPopupObserver);
            } else {
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "PopupObserver is null");
                mLoggerInstance.warn(VehicleServiceLogId.POPUP_REMOVE_OBSERVER_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
            mLoggerInstance.warn(VehicleServiceLogId.POPUP_REMOVE_OBSERVER_EXCEPTION,
                remoteException.getMessage());
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param intent : Intent to get receipt number.
     * @return int : receipt number.
     * @brief Method to get receipt number.
     */
    @Override
    public int getReceiptNumber(Intent intent) {
        TraceLog.entryLog();
        int receiptNumber = 0;
        if (intent != null) {
            receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                "Intent is null");
            mLoggerInstance.warn(VehicleServiceLogId.POPUP_GET_RECEIPT_INTENT_NULL);
        }
        TraceLog.exitLog();
        return receiptNumber;
    }

    /**
     * @param service : Binder instance of PopupService.
     * @brief Method to set popup binder.
     */
    @Override
    public void setPopupBinder(IBinder service) {
        TraceLog.entryLog();
        if (service != null) {
            PopupManager.setBinder(service);
        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                "Popup service binder is null");
            mLoggerInstance.warn(VehicleServiceLogId.POPUP_SET_BINDER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @return Intent : Intent.
     * @brief Method to create intent.
     */
    @Override
    public Intent createIntent() {
        TraceLog.entryLog();
        Intent intent = PopupManager.getInstance().createIntent();
        TraceLog.exitLog();
        return intent;
    }

    /**
     * @param clickIntent   : Binder instance of PopupService.
     * @param receiptNumber : Binder instance of PopupService.
     * @return boolean : status.
     * @brief Method to register intent.
     */
    @Override
    public boolean registerIntent(Intent clickIntent, int receiptNumber) {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (clickIntent != null) {
                status = PopupManager.getInstance().registerIntent(clickIntent, receiptNumber);
            } else {
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "clickIntent is null");
                mLoggerInstance.warn(VehicleServiceLogId.POPUP_REGISTER_INTENT_NULL);
            }
        } catch (RuntimeException remoteException) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
            mLoggerInstance.warn(VehicleServiceLogId
                .POPUP_REGISTER_INTENT_EXCEPTION, remoteException.getMessage());
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param clickIntentList : Binder instance of PopupService.
     * @param receiptNumber   : Binder instance of PopupService.
     * @return boolean : status.
     * @brief Method to register intent list.
     */
    @Override
    public boolean registerIntent(List<Intent> clickIntentList, int receiptNumber) {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (clickIntentList != null) {
                status = PopupManager.getInstance().registerIntent(clickIntentList, receiptNumber);
                Log.d("quest", "348 status" + status);
            } else {
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "clickIntent is null");
                mLoggerInstance.warn(VehicleServiceLogId.POPUP_REGISTER_INTENT1_NULL);
            }
        } catch (RuntimeException remoteException) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
            mLoggerInstance.warn(VehicleServiceLogId.POPUP_REGISTER_INTENT1_EXCEPTION,
                remoteException.getMessage());
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param popupControlListener : Instance of IPopupControlListener.
     * @brief Interface to subscribe for the notification of PopupControlManager
     */
    @Override
    public void subscribePopupControlListener(IPopupControlListener popupControlListener) {
        entryLog();
        if (popupControlListener != null) {
            mPopupControlListener.add(popupControlListener);
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NULL_POPUP_CONTROL);
        }
        exitLog();
    }

    /**
     * @brief Method used to dismiss Ign Off popup.
     */
    @Override
    public void dismissIgnOffPopup() {
        entryLog();
        mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_DISMISS_IGN_OFF_POPUP);
        if (mIgnOffReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            boolean dismissStatus = cancel(mIgnOffReceiptNumber, true);
            if (dismissStatus) {
                mIgnOffReceiptNumber = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IGN_OFF_DISMISS_TRUE_STATUS, true);
            } else {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IGN_OFF_DISMISS_STATUS, false);
            }
        }

        if (mPopupIdReceiptNumber != null) {
            if (mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId.CANCELABLE_IGN_OFF)
                    || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId.IGN_OFF)) {
                cancel(mReceiptNumber, false);
            }
        }

        exitLog();
    }

    /**
     * @brief Method used to dismiss all Epb popup.
     */
    @Override
    public void dismissEpbPopup() {
        entryLog();
        if (mPopupIdReceiptNumber != null) {
            if (mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .POPUP_EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .POPUP_EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .POPUP_EPB_EXIT_SERVICE_MODE_ACTIVATE_PARK_BRAKE)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .POPUP_EPB_EXIT_SERVICE_MODE_COMPLETE)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .POPUP_EPB_SERVICE_MODE_PARK_BRAKE_RETRACTED)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .POPUP_EPB_SERVICE_MODE_INITIALIZING)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .POPUP_EPB_SERVICE_MODE_ENABLE)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .POPUP_EPB_SERVICE_MODE_ERR_NO_RESPONSE)) {

                cancel(mReceiptNumber, false);
            }
        }
        exitLog();
    }


    /**
     * @brief Method used to dismiss Trailer Cancel popup.
     */
    @Override
    public void dismissTrailerTirePressureCancelPopup() {
        entryLog();
        if (mTrailerCancelPopup != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            boolean dismissStatus = cancel(mTrailerCancelPopup, true);
            if (dismissStatus) {
                mTrailerCancelPopup = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IGN_OFF_DISMISS_TRUE_STATUS, true);
            } else {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IGN_OFF_DISMISS_STATUS, false);
            }
        } else if (mFunctionNotAvailablePopup != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            boolean dismissPopupStatus = cancel(mFunctionNotAvailablePopup, true);
            if (dismissPopupStatus) {
                mFunctionNotAvailablePopup = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IGN_OFF_DISMISS_TRUE_STATUS, true);
            } else {

                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IGN_OFF_DISMISS_STATUS, false);
            }
        } else {
            mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SRV_TRAILER_CANCEL_POPUP_VAL, mTrailerCancelPopup);
            mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SRV_FUNC_NOT_AVAILABLE_POPUP_VAL, mFunctionNotAvailablePopup);
        }
        if (mPopupIdReceiptNumber != null) {
            if (mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .TIRE_PRESSURE_DELETE_POPUP)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .TRAILER_TIRE_PRESSURE_DRIVER_DISTRACTION)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .SETUP_ALL_TIRE_PRESSURE_DELETE_POPUP)) {
                cancel(mReceiptNumber, false);
            }
        }
        exitLog();
    }

    /**
     * @brief: This method is used to close dd popup.
     */
    @Override
    public void closeShortcutDdPopup() {
        if (mFunctionNotAvailablePopup != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            boolean dismissPopupStatus = cancel(mFunctionNotAvailablePopup, true);
            if (dismissPopupStatus) {
                mFunctionNotAvailablePopup = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IGN_OFF_DISMISS_TRUE_STATUS, true);
            } else {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IGN_OFF_DISMISS_STATUS, false);
            }
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_FUNC_NOT_AVAILABLE_POPUP_VAL,
                    mFunctionNotAvailablePopup);
        }
        if (mPopupIdReceiptNumber != null) {
            if (mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId.SHORTCUT_DD_POPUP)) {
                cancel(mReceiptNumber, false);
            }
        }
    }

    /**
     * @brief: This method is used to close dd popup in shortcut.
     */
    public void dismissDdPopupInShortcut() {
        entryLog();
        if (mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId.SHORTCUT_DD_POPUP)) {
            mUtil.setmShortcutDdPopup(false);
            cancel(mReceiptNumber, false);
        }
        exitLog();
    }

    /**
     * @brief Method to cancel Active popup
     */
    @Override
    public void cancelActivePopup() {
        entryLog();
        mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_CACEL_ACTICE_POPUP);
        cancel(mReceiptNumber, false);
        exitLog();
    }

    /**
     * .
     *
     * @param receiptNumber : Popup receipt number.
     * @brief This method removes the data of cancelled popup id
     */
    private void removeIdFromMap(int receiptNumber) {
        entryLog();
        Iterator<Map.Entry<Integer, Integer>> iterator = mPopupIdReceiptNumber.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<Integer, Integer> entry = iterator.next();
            if (entry.getValue() == receiptNumber) {
                iterator.remove();
            }
        }
        Log.d("quest", "removeId FromMap receiptNumber " + receiptNumber);
        exitLog();
    }

    /**
     * @brief Method used to dismiss all Trip popup.
     */
    @Override
    public void dismissTripFailedPopup() {
        entryLog();
        if (mPopupIdReceiptNumber != null) {
            if (mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId.TRIP_A_RESET_FAILURE)
                || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                .TRIP_B_RESET_FAILURE)) {
                cancel(mReceiptNumber, false);
            }
        }
        exitLog();
    }


    /**
     * @brief Method used to reset ign popup.
     */
    public void resetIgnOffPopup() {
        entryLog();
        if (mIgnOffReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            mIgnOffReceiptNumber = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;
        }
        exitLog();
    }


    /**
     * @brief Method used to reset ign close popup.
     */
    public void resetIgnOffClosablePopup() {
        entryLog();
        if (mPopupIdReceiptNumber != null) {
            if (mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId.CANCELABLE_IGN_OFF)) {
                removeIdFromMap(mReceiptNumber);
            }
        }
        exitLog();
    }

    /**
     * @brief Method used to dismiss all Trip popup.
     */
    public void dismissTrailerDeletePopup() {
        entryLog();
        if (mPopupIdReceiptNumber != null) {
            if (mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId.TIRE_PRESSURE_DELETE_POPUP)
                    || mPopupIdReceiptNumber.containsKey(VehicleServiceConstants.PopUpId
                    .SETUP_ALL_TIRE_PRESSURE_DELETE_POPUP)) {
                cancel(mReceiptNumber, false);
            }
        }
        exitLog();
    }

}
