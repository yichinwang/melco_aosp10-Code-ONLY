/**
 * @file      TelematicMessageReqDataForCherokee.java
 * @brief     This class is the structure for telematic message
 *            request data for vehicle line G.Cherokee.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestDataManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;

/**
 * @brief Class to hold byte data for Telematic request data for vehicle line G.Cherokee.
 */
public class TelematicMessageReqDataForCherokee extends RequestDataManager {

    /**
     * @brief Default Constructor.
     */
    TelematicMessageReqDataForCherokee(String firstMsg, String secondMsg, String thirdMsg,
                                       String fourthMsg) {
        prepareMessageList(firstMsg, secondMsg, thirdMsg, fourthMsg);
    }

    /**
     * @brief Method to format the Message to required format.
     * @param firstMsg First message.
     * @param secondMsg Second message.
     * @param thirdMsg Third Message.
     */
    private void prepareMessageList(String firstMsg, String secondMsg, String thirdMsg,
                                    String fourthMsg) {
        entryLog();

        mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_RE_FORMATTED_MESSAGE_DATA,
                "prepareMessageList() G.Cherokee :" + mCharInfoList.toString());
        mCharInfoList.clear();

        processMessage(firstMsg, IpcServiceManagerConstants.LineInfoForCherokeeAndMx
                .LINE_ONE_TYPE_CODE_FOR_CHEROKEE);
        processMessage(secondMsg, IpcServiceManagerConstants.LineInfoForCherokeeAndMx
                .LINE_TWO_TYPE_CODE_FOR_CHEROKEE);
        processMessage(thirdMsg, IpcServiceManagerConstants.LineInfoForCherokeeAndMx
                .LINE_THREE_TYPE_CODE_FOR_CHEROKEE);
        processMessage(fourthMsg, IpcServiceManagerConstants.LineInfoForCherokeeAndMx
                .LINE_FOUR_TYPE_CODE_FOR_CHEROKEE);

        mLogUtility.info(IpcServiceManagerConstants.CURRENT_PROCESSING_MESSAGE_DETAILS,
                "G.Cherokee : " + firstMsg + " " + secondMsg + " " + thirdMsg);

        exitLog();
    }

    /**
     * @brief Method to collect msb and lsb data of each char of the given char array
     *        and add it into the mCharInfoList.
     * @param stringInput Current message.
     */
    private void processMessage(String stringInput, byte lineCode) {
        mCharInfoList.add(lineCode);
        stringInput = ellipsize(stringInput,
                    IpcServiceManagerConstants.MESSAGE_ELLIPSIZE_COUNT_FOR_CHEROKEE);
        processStringData(stringInput);
    }


}
