/**
 * @file EpbPopupControlManager.java
 * @brief This class handles popup handling logic for EPB maintenance mode.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.epb;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.INITIAL_VALUE;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.INVALID_RECEIPT_NUMBER;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId.VEHICLE_EPB_ENABLE_SELECTED;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

public class EpbPopupControlManager implements IEpbPopupCallback {

    /**
     * Variable to hold instance of EpbPopupControlManager
     */
    private static EpbPopupControlManager sEpbPopupControlManager;

    /**
     * Variable to hold instance of LogUtility
     */
    private final LogUtility mLoggerInstance;

    /**
     * Variable to hold current popup receipt number
     */
    private int mCurrentReceiptNo = INVALID_RECEIPT_NUMBER;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();


    /**
     * Default Constructor
     */
    private EpbPopupControlManager() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get static instance of EpbPopupControlManager.
     * @return EpbPopupControlManager : Instance of EpbPopupControlManager.
     */
    public static EpbPopupControlManager getInstance() {
        TraceLog.entryLog();
        if (sEpbPopupControlManager == null) {
            synchronized (EpbPopupControlManager.class) {
                sEpbPopupControlManager = new EpbPopupControlManager();
            }
        }
        TraceLog.exitLog();
        return sEpbPopupControlManager;
    }

    /**
     * @brief Notify popup button selected
     * @param popupId EPB popup id
     * @param buttonId Popup button Id where action happened
     */
    @Override
    public void onButtonSelected(int popupId, int buttonId, int receiptNo, int fallbackStatus) {

        VsmServiceManager vsmServiceManager = VsmServiceManager.getInstance();
        VehicleControlServiceManager vehicleControlManager = VehicleControlServiceManager.getInstance();
        mCurrentReceiptNo = receiptNo;
        switch (buttonId) {
            case VehicleServiceConstants.PopupButtonId.BUTTON_ID_OK:
                if (popupId == VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ENABLE) {
                    hidePopup(receiptNo);
                    vsmServiceManager.setMaintenanceMode(VsmServiceInterfaceConstants
                            .EpbMaintenanceMode.ON);
                    vsmServiceManager.handleEpbPopup(VsmServiceInterfaceConstants.Kind
                            .EPB_MAINTENANCE_MODE_HMI_INDICATION, VsmServiceInterfaceConstants
                            .EpbMaintenanceFeedbackStatus.EPB_SERVICE_MODE_INITIALIZING);
                    mLoggerInstance.info(VEHICLE_EPB_ENABLE_SELECTED);
                } else if (popupId == VehicleServiceConstants.PopUpId.CANCELABLE_IGN_OFF) {
                    hidePopup(receiptNo);
                    new DeletePopupTimer(VsmServiceConstants.DELETE_TIMER, receiptNo).start();
                    vsmServiceManager.closeCancelableIgnPopup(VsmServiceInterfaceConstants.Kind
                            .IGN_CANCELABLE_POPUP_ACTION, VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
                } else if (popupId == VehicleServiceConstants.PopUpId.TIRE_PRESSURE_DELETE_POPUP) {
                    hidePopup(receiptNo);
                    new DeletePopupTimer(VsmServiceConstants.DELETE_TIMER, receiptNo).start();
                    vsmServiceManager.handleDeleteTirePressureOk();
                } else if (popupId == VehicleServiceConstants.PopUpId.SETUP_ALL_TIRE_PRESSURE_DELETE_POPUP) {
                    hidePopup(receiptNo);
                    new DeletePopupTimer(VsmServiceConstants.DELETE_TIMER, receiptNo).start();
                    vsmServiceManager.handleSetupAllTyreDeleteTirePressureOk();
                } else if (popupId == VehicleServiceConstants.PopUpId.SHORTCUT_DD_POPUP) {
                    hidePopup(receiptNo);
                    new DeletePopupTimer(VsmServiceConstants.DELETE_TIMER, receiptNo).start();
                    vehicleControlManager.closeDdPopup(VsmServiceInterfaceConstants.Kind
                            .DD_POPUP_ON_SHORTCUT, VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
                } else if (fallbackStatus > INITIAL_VALUE) {
                    hidePopup(receiptNo);
                    vsmServiceManager.handleEpbPopup(VsmServiceInterfaceConstants.Kind
                            .EPB_MAINTENANCE_MODE_HMI_INDICATION, fallbackStatus);
                } else {
                    hidePopup(receiptNo);
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_POPUP_ID, popupId);
                }

                break;
            case VehicleServiceConstants.PopupButtonId.BUTTON_ID_NO:
                hidePopup(receiptNo);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TPMS_HIDE_POPUP_ID, popupId);
                if (popupId == VehicleServiceConstants.PopUpId.TIRE_PRESSURE_DELETE_POPUP) {
                    vsmServiceManager.handleDeleteTirePressureCancel();
                } else if (popupId == VehicleServiceConstants.PopUpId.SETUP_ALL_TIRE_PRESSURE_DELETE_POPUP) {
                    //Same popup id cancel
                    vsmServiceManager.handleDeleteTirePressureCancel();
                } else {
                    if (!mUtil.isDT25()) {
                        vsmServiceManager.setMaintenanceMode(VsmServiceInterfaceConstants
                                .EpbMaintenanceMode.OFF);
                        mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_EPB_MAINTENANCE_MODE_OFF);
                    }
                }
                break;
            case VehicleServiceConstants.PopupButtonId.BUTTON_ID_CLOSE:
                hidePopup(receiptNo);
                if (popupId == VehicleServiceConstants.PopUpId.CANCELABLE_IGN_OFF) {
                    new DeletePopupTimer(VsmServiceConstants.DELETE_TIMER, receiptNo).start();
                    vsmServiceManager.closeCancelableIgnPopup(VsmServiceInterfaceConstants.Kind
                            .IGN_CANCELABLE_POPUP_ACTION, VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
                }
                if (fallbackStatus > INITIAL_VALUE) {
                    vsmServiceManager.handleEpbPopup(VsmServiceInterfaceConstants.Kind
                            .EPB_MAINTENANCE_MODE_HMI_INDICATION, fallbackStatus);
                }
                break;
            default:
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_EPB_INVALID_ACTION);
        }
    }

    /**
     * @brief Method to hide active popup
     * @param receiptNo Popup receipt number
     */
    private void hidePopup(int receiptNo) {
        try {
            boolean ret = PopupManager.getInstance().cancel(receiptNo, true);
            if (!ret && receiptNo == VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                PopupControlManager.getInstance().cancelActivePopup();
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_EPB_HIDE_POPUP);
            }
        } catch (RemoteException e) {
            mLoggerInstance.warn(VehicleServiceLogId.POPUP_LISTENER_ERROR_STATUS,
                    e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
        }
    }

    /**
     * @brief Method to set receipt number
     * @param currentReceiptNo Popup receipt number
     */
    public void setCurrentReceiptNo(int currentReceiptNo) {
        this.mCurrentReceiptNo = currentReceiptNo;
    }

    /**
     * @brief Method to get receipt number
     * @return  currentReceiptNo Popup receipt number
     */
    public int getCurrentReceiptNo() {
        return mCurrentReceiptNo;
    }

    /**
     * Timer for reciept number timer
     */
    public class DeletePopupTimer extends Timer {
        int mRecieptNo;

        DeletePopupTimer(long timeout, int receiptNo) {
            super(timeout);
            mRecieptNo = receiptNo;
        }

        @Override
        public void onTimerStopped() {
            TraceLog.entryLog();
            hidePopup(mRecieptNo);
            TraceLog.exitLog();
        }
    }
}