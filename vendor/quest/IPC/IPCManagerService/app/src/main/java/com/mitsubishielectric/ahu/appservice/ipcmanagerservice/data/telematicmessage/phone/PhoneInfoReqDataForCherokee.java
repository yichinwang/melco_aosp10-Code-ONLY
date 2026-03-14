/**
 * @file      PhoneInfoReqDataForCherokee.java
 * @brief     This class is the structure for phone info message
 *            request data for vehicle line G.Cherokee.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestDataManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to hold byte data for phone request data for vehicle line G.Cherokee.
 */
public class PhoneInfoReqDataForCherokee extends RequestDataManager {

    /**
     * Instance of logdog initialization.
     */
    private int mTotalLineNumber = 0;

    /**
     * @brief Constructor for PhoneInfoReqDataForCherokee class.
     */
    PhoneInfoReqDataForCherokee(PhoneData phoneData1, PhoneData phoneData2, PhoneData phoneData3) {
        entryLog();
        prepareDataForProcessing(phoneData1, phoneData2, phoneData3);
        exitLog();
    }

    /**
     * @brief Method to get the Character list size.
     * @return int : list size.
     */
    public int getTotalLineNumber() {
        return mTotalLineNumber;
    }

    /**
     * @brief Method to format the message to required format.
     * @param phoneData1 First message.
     * @param phoneData2 Second message.
     * @param phoneData3 Third message.
     */
    private void prepareDataForProcessing(PhoneData phoneData1, PhoneData phoneData2,
                                          PhoneData phoneData3) {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_RE_FORMATTED_MESSAGE_DATA,
                "prepareDataForProcessing() G.Cherokee :" + mCharInfoList.toString());
        mCharInfoList.clear();

        processData(phoneData1);
        processData(phoneData2);
        processData(phoneData3);

        mLogUtility.info(IpcServiceManagerConstants.CURRENT_PROCESSING_MESSAGE_DETAILS,
                "G.Cherokee phone data : " + phoneData1 + " " + phoneData2 + " " + phoneData3);
        exitLog();

    }

    /**
     * @brief Method to collect msb and lsb data of each char of the given char array
     *        and add it into the mDataByteArrayList.
     * @param phoneData Current message.
     */
    private void processData(PhoneData phoneData) {
        entryLog();
        if (phoneData != null) {
            Byte lineCode = null;
            try {
                lineCode = Util.getInstance().getActualInfoCode(phoneData.getInfoCode(),
                        IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
            } catch (DataInitializationError dataInitializationError) {
                TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, dataInitializationError);
            }
            if (lineCode != null) {
                mTotalLineNumber++;
                mCharInfoList.add(lineCode);
                String stringInput = phoneData.getTextData();
                stringInput = ellipsize(stringInput,
                        IpcServiceManagerConstants.MESSAGE_ELLIPSIZE_COUNT_FOR_CHEROKEE);
                processStringData(stringInput);
            }
        }
        exitLog();
    }

}
