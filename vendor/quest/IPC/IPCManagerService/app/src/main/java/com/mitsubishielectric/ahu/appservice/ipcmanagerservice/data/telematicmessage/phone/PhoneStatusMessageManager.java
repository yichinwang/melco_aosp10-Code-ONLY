/**
 * @file       PhoneStatusMessageManager.java
 * @brief      PhoneStatusMessageManager provide the interface to the IPCMangerService
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing.PhoneBrowsingDetailsMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicRequestProvider;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

/**
 * @breif Class to handle phone details management.
 */
public class PhoneStatusMessageManager extends RequestManager {

    /**
     * Instance of TelematicInfoMessageManager.
     */
    private static PhoneStatusMessageManager sPhoneStatusMessageManager;

    /**
     * Vaiable to store telematic request.
     */
    private AbstractCommand mTelematicRequest = null;

    /**
     * @brief VehicleSettingsManager default constructor
     */
    private PhoneStatusMessageManager() {}

    /**
     * @brief get instance of VehicleSettingsManager
     * @return instance of VehicleSettingsManager
     */
    public static PhoneStatusMessageManager getInstance() {
        synchronized (PhoneStatusMessageManager.class) {
            if (sPhoneStatusMessageManager == null) {
                sPhoneStatusMessageManager = new PhoneStatusMessageManager();
            }
        }
        return sPhoneStatusMessageManager;
    }

    /**
     * @breif Method to prepare request object.
     * @param requestData Request data.
     * @return request command data.
     */
    public AbstractCommand preparePhoneDetailRequest(IpcRequestData requestData) {
        AbstractCommand request;
        if (requestData == null) {
            request = null;
        } else {
            PhoneDetailsMessage message = (PhoneDetailsMessage) requestData;
            request = preparePhoneStatusRequest(message.getBatteryLevel(),
                    message.getConnectedPhoneId(), message.getIsFavorite(), message.getNetworkId(),
                    message.getPowerSignal());
            prepareTelematicRequest(message);
        }
        return request;
    }

    /**
     * @breif Method to prepare request object.
     * @param requestData Request data.
     * @return request command data.
     */
    public AbstractCommand preparePhoneBrowsingDetailRequest(IpcRequestData requestData) {
        AbstractCommand request = null;

        if (requestData == null) {
            request = null;
        } else {
            PhoneBrowsingDetailsMessage message = (PhoneBrowsingDetailsMessage) requestData;
            request = preparePhoneStatusRequest(message.getBatteryLevel(),
                    message.getConnectedPhoneId(), message.getIsFavorite(), message.getNetworkId(),
                    message.getPowerSignal());
        }
        return request;
    }

    /**
     * @breif Method to prepare request object.
     * @return request command data.
     */
    private AbstractCommand preparePhoneStatusRequest(int batteryLevel, int connectedPhoneId,
                                                      int isFav, int networkId, int powerSignal) {
        AbstractCommand request;
        request = TelematicRequestProvider.Builder
                .getPhoneDetailsBuilder()
                .setBatteryLevel(batteryLevel)
                .setConnectedPhoneId(connectedPhoneId)
                .setIsFavorite(isFav)
                .setNetworkId(networkId)
                .setPowerSignal(powerSignal)
                .build();
        return request;
    }

    /**
     * @brief Method to be reformat input message.
     * @param message message data to be formatted.
     * @return Required TelematicInfoMessageRequest data.
     */
    private void prepareTelematicRequest(PhoneDetailsMessage message) {
        entryLog();

        mLogUtility.debug(IpcServiceManagerConstants.CURRENT_PROCESSING_TELEMATIC_ACTUAL_DATA,
                message.toString());
        if (message.getInfoCode() != IpcManagerConstants.PhoneInfoCode.PHONE_STATUS) {
            Byte actualInfo = getActualInfoCode(message.getInfoCode(), message.getRequestType());
            if (actualInfo == null) {
                mTelematicRequest = null;
            } else {
                mTelematicRequest = TelematicRequestProvider.Builder.getTelematicBuilder()
                        .setInfoCode(actualInfo)
                        .setDisplayType(mIsMediumClusterDisplay)
                        .setmFirstMessage(message.getUtfData())
                        .setmSecondMessage(null)
                        .setmThirdMessage(null)
                        .build();
            }
        } else {
            mTelematicRequest = null;
        }
        exitLog();
    }

    /**
     * @brief Method to call when service connection is successfully connected to
     *        VehicleConfigService.
     */
    @Override
    public void vehicleConfigServiceBinderReceived() {
        entryLog();
        mIsMediumClusterDisplay = checkDisplayIsMedium(getClusterDisplayTypeValue());
        exitLog();
    }

    /**
     * @brief Method to get Telematic request.
     * @return Abstract command to be sent to VCPU.
     */
    public AbstractCommand getTelematicRequest() {
        return mTelematicRequest;
    }

    /**
     * @brief Method to set Telematic request
     * @param telematicRequest : Contains Telematic trequest object.
     */
    public void setTelematicRequest(AbstractCommand telematicRequest) {
        this.mTelematicRequest = telematicRequest;
    }
}
