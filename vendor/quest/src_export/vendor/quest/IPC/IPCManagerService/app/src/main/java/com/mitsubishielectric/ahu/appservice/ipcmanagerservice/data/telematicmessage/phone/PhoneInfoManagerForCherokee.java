/**
 * @file      PhoneInfoManagerForCherokee.java
 * @brief     PhoneInfoManagerForCherokee contains functionality to communicate
 *            between IpcManagerService service and other applications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessageManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicRequestProvider;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

/**
 * @breif This class format phone info request object for V-CPU.
 */
public class PhoneInfoManagerForCherokee extends RequestManager {

    /**
     * Instance of PhoneInfoManagerForCherokee.
     */
    private static PhoneInfoManagerForCherokee sPhoneInfoManagerForCherokee;

    /**
     * Instance of AbstractCommand.
     */
    private AbstractCommand mNoTextReq;

    /**
     * @brief VehicleSettingsManager default constructor
     */
    private PhoneInfoManagerForCherokee() {
        entryLog();
        exitLog();
    }

    /**
     * @brief get instance of VehicleSettingsManager
     * @return instance of VehicleSettingsManager
     */
    public static PhoneInfoManagerForCherokee getInstance() {
        if (sPhoneInfoManagerForCherokee == null) {
            synchronized (TelematicInfoMessageManager.class) {
                sPhoneInfoManagerForCherokee = new PhoneInfoManagerForCherokee();
            }
        }
        return sPhoneInfoManagerForCherokee;
    }

    /**
     * @brief Method to format the message to required V-CPU message.
     * @param message Contains Telematic request object.
     * @return AbstractCommand for V-CPU
     */
    public AbstractCommand preparePhoneMsgForCherokee(IpcRequestData message) {
        entryLog();
        exitLog();
        return prepareRequest(message);
    }

    /**
     * @brief Method to format the message to required V-CPU message.
     * @param message Contains Telematic request object.
     * @return AbstractCommand for V-CPU
     */
    public AbstractCommand prepareClusterButtonInfoCode(IpcRequestData message) {
        entryLog();
        exitLog();
        return prepareClusterButtonInfoCodeRequest(message);
    }

    /**
     * @brief Method to format the request to required V-CPU message.
     * @param message Contains Telematic request object.
     * @return AbstractCommand for V-CPU
     */
    private AbstractCommand prepareRequest(IpcRequestData message) {

        AbstractCommand request = null;
        PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessage = (PhoneInfoMessageForCherokeeAndMx) message;

        if (mPhoneInfoMessage != null && isNoTextDataAvailable(mPhoneInfoMessage)) {
            mPhoneInfoMessage = new PhoneInfoMessageForCherokeeAndMx(mPhoneInfoMessage.getPhoneData2(),
                    mPhoneInfoMessage.getPhoneData3(), null);
        }

        if (mPhoneInfoMessage != null) {
            mLogUtility.debug(IpcServiceManagerConstants.CURRENT_PROCESSING_TELEMATIC_ACTUAL_DATA,
                    mPhoneInfoMessage.toString());
            request = TelematicRequestProvider.Builder.getPhoneInfoBuilderForCherokee()
                    .setPhoneData1(mPhoneInfoMessage.getPhoneData1())
                    .setPhoneData2(mPhoneInfoMessage.getPhoneData2())
                    .setPhoneData3(mPhoneInfoMessage.getPhoneData3())
                    .build();
        }

        return request;
    }

    /**
     * @brief Method to check if NO_TEXT data is avaialble.
     * @param mPhoneInfoMessage : Contains Telematic request object.
     */
    private boolean isNoTextDataAvailable(PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessage) {
        boolean isAvailable = false;
        if (mPhoneInfoMessage.getPhoneData1() != null && mPhoneInfoMessage.getPhoneData1().getInfoCode()
                == IpcManagerConstants.PhoneInfoCodeForCherokee.NO_TEXT
                && mPhoneInfoMessage.getPhoneData2() != null && mPhoneInfoMessage.getPhoneData3() != null) {
            mNoTextReq = TelematicRequestProvider.Builder.getPhoneInfoBuilderForCherokee()
                    .setPhoneData1(mPhoneInfoMessage.getPhoneData1())
                    .setPhoneData2(null)
                    .setPhoneData3(null)
                    .build();
            isAvailable = true;
        }
        return isAvailable;
    }

    /**
     * @brief  Method to get NO_TEXT request.
     * @return AbstractCommand for V-CPU.
     */
    public AbstractCommand getNoTextReq() {
        return mNoTextReq;
    }

    /**
     * @brief  Method to set NO_TEXT request.
     * @param noTextReq : AbstractCommand for V-CPU.
     */
    public void setNoTextReq(AbstractCommand noTextReq) {
        this.mNoTextReq = noTextReq;
    }

    @Override
    public void vehicleConfigServiceBinderReceived() {
        entryLog();
        exitLog();
    }
}
