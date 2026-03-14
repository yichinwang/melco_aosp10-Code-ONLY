/**
 * @file        UsbDetachHandler.java
 * @brief       Handles USB detach events from Service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Joshua Gomez
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Set;

/**
 * Handles USB detach events from Service
 */
public class UsbDetachHandler {

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * @brief Constructor for {@link UsbDetachHandler}
     */
    public UsbDetachHandler() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @briefs Cancels the popup whose USB device is detached
     * @param bundle : Bundle containing info about detached USB
     */
    public void handleUsbDetach(Bundle bundle) {
        TraceLog.entryLog();

        if (bundle != null && bundle.containsKey(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)) {
            int deviceId = bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID);
            // used to close popups when usb device detached.
            if (!checkSwitchNotificationPopups(deviceId)) {
                checkTransferPopups(deviceId);
            }
            closeMaximumPairedDevicePopup(deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bundle is null or doesn't contain connectionManagerId");
            sLogUtility.warn(PhoneHmiLogIds.UDH_HUD_BUNDLE_NULL_OR_DONOT_CONTAIN_CNNCTN_MNGR_ID);

        }


        TraceLog.exitLog();
    }

    /**
     * @brief Check Switch projection notification type popups for device id
     * @param deviceId : deviceId of detached USB
     * @return true if cancel was performed
     */
    private boolean checkSwitchNotificationPopups(int deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId = [" + deviceId + "]");
        sLogUtility.info(PhoneHmiLogIds.USB_HANDLER_ID, deviceId, "deviceId = [" + deviceId + "]");
        boolean popupCancelled = false;
        HashMap<Integer, ProjectionSwitchNotificationHandler> receiptInstanceMap
                = ProjectionSwitchNotificationHandler.getReceiptInstanceMap();
        Set<Integer> receiptList = receiptInstanceMap.keySet();
        for (Integer receipt : receiptList) {
            Bundle bundle = receiptInstanceMap.get(receipt).getBundle();
            ProjectionSwitchNotificationHandler handler = receiptInstanceMap.get(receipt);
            if (bundle != null && handler != null) {
                if (bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID) == deviceId) {
                    try {
                        //When user unplugs the device this popup need to close and
                        // no projection request should be triggered
                        // So set user interaction as true.
                        handler.setUserInteraction(true);
                        boolean cancel = PopupManager.getInstance().cancel(receipt, true);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel(" + receipt + ") = " + cancel);
                        sLogUtility.info(PhoneHmiLogIds.USB_HANDLER_CANCEL, cancel,
                                "cancel(" + receipt + ") = " + cancel);
                    } catch (RemoteException e) {
                        TraceLog.exceptionLog("RemoteException", e);
                        sLogUtility.warn(PhoneHmiLogIds.USB_HANDLER_EXCEPTION, e.getMessage(),
                                "RemoteException");
                    }
                    popupCancelled = true;
                    break;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bundle is null");
                sLogUtility.warn(PhoneHmiLogIds.UDH_CSNP_BUNDLE_NULL);
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupCancelled = " + popupCancelled);
        sLogUtility.info(PhoneHmiLogIds.USB_HANDLER_POPUP_CANCEL, popupCancelled,
                "popupCancelled = " + popupCancelled);
        TraceLog.exitLog();
        return popupCancelled;
    }

    /**
     * @brief Check Transfer projection type popups for device id
     * @param deviceId : deviceId of detached USB
     * @return true if cancel was performed
     */
    private boolean checkTransferPopups(int deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId = [" + deviceId + "]");
        sLogUtility.info(PhoneHmiLogIds.USB_HANDLER_TRANSFER_ID, deviceId, "deviceId = [" + deviceId + "]");
        boolean popupCancelled = false;
        HashMap<Integer, TransferAndStartProjectionPopupHandler> receiptInstanceMap
                = TransferAndStartProjectionPopupHandler.getReceiptInstanceMap();
        Set<Integer> receiptList = receiptInstanceMap.keySet();
        for (Integer receipt : receiptList) {
            Bundle bundle = receiptInstanceMap.get(receipt).getBundle();
            if (bundle != null) {
                if (bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID) == deviceId) {
                    try {
                        boolean cancel = PopupManager.getInstance().cancel(receipt, true);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel(" + receipt + ") = " + cancel);
                        sLogUtility.info(PhoneHmiLogIds.USB_HANDLER_TRANSFER_CANCEL, cancel,
                                "cancel(" + receipt + ") = " + cancel);
                    } catch (RemoteException e) {
                        TraceLog.exceptionLog("RemoteException", e);
                        sLogUtility.warn(PhoneHmiLogIds.USB_HANDLER_TRANSFER_EXCEPTION, e.getMessage(),
                                "RemoteException");
                    }
                    popupCancelled = true;
                    break;
                }
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupCancelled = " + popupCancelled);
        sLogUtility.info(PhoneHmiLogIds.USB_HANDLER_TRANSFER_POPUP_CANCEL, popupCancelled,
                "popupCancelled = " + popupCancelled);
        TraceLog.exitLog();
        return popupCancelled;
    }

    /**
     * @brief Close MaximumPairedDevicePopup for device id
     * @param deviceId : deviceId of detached USB
     */
    private void closeMaximumPairedDevicePopup(int deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "closeMaximumPairedDevicePopup deviceId = [" + deviceId + "]");
        sLogUtility.info(PhoneHmiLogIds.CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_TRANSFER_ID, deviceId,
                "deviceId = [" + deviceId + "]");
        HashMap<Integer, MaximumPairedDevicePopupHandler> receiptInstanceMap
                = MaximumPairedDevicePopupHandler.getReceiptInstanceMap();
        Set<Integer> receiptList = receiptInstanceMap.keySet();
        for (Integer receipt : receiptList) {
            Bundle bundle = receiptInstanceMap.get(receipt).getBundle();
            if (bundle != null) {
                //CACDF-147611,FRCR-1424:Fix for Sys App crash in parsing newly connected device id
                boolean isWired = bundle.getBoolean(DeviceConstants.BUNDLE_CHECK_IS_WIRED);
                if (isWired) {
                    int connectionManagerDevId = Integer.parseInt(bundle.getString(
                            DeviceConstants.BUNDLE_NEWLY_CONNECTED_DEVICE_ID));
                    sLogUtility.info(PhoneHmiLogIds.CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_NEW_CONNECT_DEVICE_ID,
                            connectionManagerDevId);
                    if (connectionManagerDevId == deviceId) {
                        try {
                            boolean cancel = PopupManager.getInstance().cancel(receipt, true);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel(" + receipt + ") = " + cancel);
                            sLogUtility.info(PhoneHmiLogIds.CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_TRANSFER_CANCEL, cancel,
                                    "cancel(" + receipt + ") = " + cancel);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("RemoteException", e);
                            sLogUtility.warn(
                                    PhoneHmiLogIds.CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_TRANSFER_EXCEPTION,
                                    e.getMessage(), "RemoteException");
                        }
                        break;
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_ID_NOT_SAME);
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "closeMaximumPairedDevicePopup id not same");
                    }
                } else {
                    sLogUtility.info(PhoneHmiLogIds.CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_NOT_IS_WIRED);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_BUNDLE_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "closeMaximumPairedDevicePopup bundle null");
            }
        }
        TraceLog.exitLog();
    }
}
