/*
 * @file      SMCUListener.java
 * @brief     This class is used for listening the SMCU updates from Emma.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ILogBase;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.FirmwareFileUpdateStatus;
import com.siriusxm.emma.generated.FirmwareUpdateProgressEvent;
import com.siriusxm.emma.generated.FirmwareUpdateProgressServiceEvent;
import com.siriusxm.emma.generated.FirmwareUpdateStatusEvent;
import com.siriusxm.emma.generated.ISMCUService;
import com.siriusxm.emma.generated.IServiceConfiguration;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.StatusCode;

/**
 * @brief This class is used for listening the SMCU updates from Emma.
 */
public class SmcuListener extends IServiceListener implements ILogBase {

    /**
     * Member variable for keeping the instance of ServiceManager.
     */
    private ServiceManager mServiceManager;

    /**
     * Member variable for keeping the service listener pointer.
     */
    private IServiceListenerWeakPtr mWeakPtr;

    /**
     * @brief Construcotr for listner.
     * @param serviceManager : Service manager object.
     */
    public SmcuListener(ServiceManager serviceManager) {
        mServiceManager = serviceManager;
    }

    /**
     * @brief Emma notifies service state through this method.
     * @param state : Emma service state object.
     */
    @Override
    public void onServiceStateUpdate(ServiceState state) {
        log("SMCUListener onServiceStateUpdate " + state.toString(),
                SiriusServiceLogIds.SMCU_LISTENER_INFO);
    }

    /**
     * @brief Emma notifies service configuration changes thorough this method.
     * @param configuration : Emma configuration object.
     */
    @Override
    public void onServiceConfigurationChange(IServiceConfiguration configuration) {
        log("SMCUListener onServiceConfigurationChange received",
                SiriusServiceLogIds.SMCU_LISTENER_INFO);

    }

    /**
     * @brief The call made from Emma to notify SMCU updates.
     * @param event : Emma service event object.
     */
    @Override
    public void onUpdate(ServiceEvent event) {
        TraceLog.entryLog();
        if (event != null) {
            log("event name: " + event.getName(), SiriusServiceLogIds.SMCU_LISTENER_INFO);
            if (0 == FirmwareUpdateProgressServiceEvent.compare(event)) {
                handleEvent(FirmwareUpdateProgressEvent.typeCast(event));
            } else if (0 == FirmwareUpdateStatusEvent.compare(event)) {
                handleEvent(FirmwareUpdateStatusEvent.typeCast(event));
            } else {
                log("Not expected");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To handle the update progress event.
     * @param firmwareUpdateProgressEvent : Update progress event.
     */
    private void handleEvent(FirmwareUpdateProgressEvent firmwareUpdateProgressEvent) {
        TraceLog.entryLog();
        int amountDoneOutOfAThousand = (int) firmwareUpdateProgressEvent.getData().getFileProgress();
        log("FirmwareUpdateProgress: " + amountDoneOutOfAThousand + "/1000",
                SiriusServiceLogIds.SMCU_LISTENER_PROGRESS);
        int amountDoneOutOfAHundred = 0;
        if (amountDoneOutOfAThousand != 0) {
            amountDoneOutOfAHundred = amountDoneOutOfAThousand / 10;
            // The spec says the value need to be out of 100.
        }
        SiriusxmServiceManager.getInstance().getFwUpNotifications()
                .onProgressUpdate(amountDoneOutOfAHundred);
        TraceLog.exitLog();
    }

    /**
     * @brief To handle the status of firmware update.
     * @param updateStatusEvent : Status from emma.
     */
    private void handleEvent(FirmwareUpdateStatusEvent updateStatusEvent) {
        TraceLog.entryLog();
        log("FirmwareUpdateStatusEvent:"
                        + updateStatusEvent.getData().getFileStatus().toString(),
                SiriusServiceLogIds.SMCU_LISTENER_STATUS);
        FirmwareFileUpdateStatus fileStatus = updateStatusEvent.getData().getFileStatus();
        if (fileStatus == FirmwareFileUpdateStatus.InProgress) {
            sendFirmwareUpdateStatus(SiriusxmConstants.FirmwareUpdateStatus.FIRMWARE_UPDATE_IN_PROGRESS);
        } else if (fileStatus == FirmwareFileUpdateStatus.Success) {
            sendFirmwareUpdateStatus(SiriusxmConstants.FirmwareUpdateStatus.FIRMWARE_UPDATE_SUCCESS);
            resetModule();
        } else if (fileStatus == FirmwareFileUpdateStatus.Ready) {
            sendFirmwareUpdateStatus(SiriusxmConstants.FirmwareUpdateStatus.FIRMWARE_UPDATE_READY);
        } else if (fileStatus == FirmwareFileUpdateStatus.Idle) {
            sendFirmwareUpdateStatus(SiriusxmConstants.FirmwareUpdateStatus.FIRMWARE_UPDATE_IDLE);
        } else if (fileStatus == FirmwareFileUpdateStatus.Failed) {
            sendFirmwareUpdateStatus(SiriusxmConstants.FirmwareUpdateStatus.FIRMWARE_UPDATE_FAILED);
        } else if (fileStatus == FirmwareFileUpdateStatus.Aborted) {
            sendFirmwareUpdateStatus(SiriusxmConstants.FirmwareUpdateStatus.FIRMWARE_UPDATE_ABORTED);
        } else {
            sendFirmwareUpdateStatus(SiriusxmConstants.FirmwareUpdateStatus.FIRMWARE_UPDATE_UNKNOWN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to reset module on firmware update success.
     */
    private void resetModule() {
        ISMCUService smcuService = ServiceUtil.getSmcuService(mServiceManager);
        log("Resetting the Module", SiriusServiceLogIds.FW_UP_REQUEST_INFO);
        StatusCode status = smcuService.resetModuleAfterUpdate();
        log("StatusCode isSuccessful for resetModuleAfterUpdate: " + status.isSuccessful(),
                SiriusServiceLogIds.FW_UP_REQUEST_INFO);
        if (status.getMStatusCode() == StatusCode.SXM_E_OK) {
            log("Module Reset success", SiriusServiceLogIds.FW_UP_REQUEST_INFO);
            sendFirmwareUpdateStatus(SiriusxmConstants.FirmwareUpdateStatus.MODULE_RESET_SUCCESS);
        } else if (status.getMStatusCode() == StatusCode.SXM_E_UPDATING) {
            log("Still Resetting the module", SiriusServiceLogIds.FW_UP_REQUEST_INFO);
            sendFirmwareUpdateStatus(SiriusxmConstants.FirmwareUpdateStatus.MODULE_RESET_UPDATING);
        } else if (status.getMStatusCode() == StatusCode.SXM_E_ERROR) {
            sendFirmwareUpdateStatus(SiriusxmConstants.FirmwareUpdateStatus.MODULE_RESET_ERROR);
            log("Error Resetting the Module", SiriusServiceLogIds.FW_UP_REQUEST_INFO);
        } else {
            sendFirmwareUpdateStatus(SiriusxmConstants.FirmwareUpdateStatus.MODULE_RESET_ERROR);
            log("Reset the Module status" + status.getMStatusCode(),
                    SiriusServiceLogIds.FW_UP_REQUEST_INFO);
        }
    }

    /**
     * @brief To register the SMCU listener in Emma.
     */
    public void registerListener() {
        ISMCUService smcuService = ServiceUtil.getSmcuService(mServiceManager);
        mWeakPtr = new IServiceListenerWeakPtr(this);
        String message;
        if (smcuService.addServiceListener(mWeakPtr).isSuccessful()) {
            message = "Successful registerListener";
        } else {
            message = "Error in registerListener";
        }
        log(message, SiriusServiceLogIds.SMCU_LISTENER_INFO);
    }

    /**
     * @brief To remove the listener from Emma.
     */
    public void removeListener() {
        ISMCUService smcuService = ServiceUtil.getSmcuService(mServiceManager);
        mWeakPtr = new IServiceListenerWeakPtr(this);
        String message;
        if (smcuService.removeServiceListener(mWeakPtr).isSuccessful()) {
            message = "Successful removeListener";
        } else {
            message = "Error in removeListener";
        }
        log(message, SiriusServiceLogIds.SMCU_LISTENER_INFO);
    }


    /**
     * @brief This method id called to send status to listeners.
     * @param status : status defined in for firmware update.
     */
    private void sendFirmwareUpdateStatus(@SiriusxmConstants.FirmwareUpdateStatus int status) {
        SiriusxmServiceManager.getInstance().getFwUpNotifications()
                .onStatusUpdate(status);
    }

}
