/**
 * @file      DjD2DtTelematicRequestData.java
 * @brief     This class is the structure for telematic message
 *            request data for vehicle line D2, DJ & DT.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestDataManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;

import java.nio.charset.StandardCharsets;

/**
 * @brief Class to hold byte data for Telematic request data for vehicle line D2, DJ & DT.
 */
public class DjD2DtTelematicRequestData extends RequestDataManager {

    /**
     * @brief Default Constructor.
     * @param firstMsg First utf message.
     * @param secondMsg Second utf message.
     * @param thirdMsg Third utf Messag
     */
    public DjD2DtTelematicRequestData(String firstMsg, String secondMsg, String thirdMsg,
                                      String fourthMsg) {
        prepareMessageList(firstMsg, secondMsg, thirdMsg);
    }

    /**
     * @brief Method to format the Message to required format.
     * @param firstMsg First message.
     * @param secondMsg Second message.
     * @param thirdMsg Third Message.
     */
    private void prepareMessageList(String firstMsg, String secondMsg, String thirdMsg) {
        entryLog();

        mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_RE_FORMATTED_MESSAGE_DATA,
                "prepareMessageList() MX :" + mCharInfoList.toString());
        mCharInfoList.clear();
        processData(firstMsg, IpcServiceManagerConstants.LineInfoForCherokeeAndMx.LINE_ONE_TYPE_CODE_FOR_CHEROKEE);
        processData(secondMsg, IpcServiceManagerConstants.LineInfoForCherokeeAndMx.LINE_TWO_TYPE_CODE_FOR_CHEROKEE);
        processData(thirdMsg, IpcServiceManagerConstants.LineInfoForCherokeeAndMx.LINE_THREE_TYPE_CODE_FOR_CHEROKEE);
        noTextData(IpcServiceManagerConstants.LineInfoForCherokeeAndMx.LINE_NO_TEXT_DATA);

        mLogUtility.info(IpcServiceManagerConstants.CURRENT_PROCESSING_MESSAGE_DETAILS,
                "MX : " + firstMsg + " " + secondMsg + " " + thirdMsg);
        exitLog();
    }

    /**
     * @brief Method to process three messages
     *        and add it into the mCharInfoList.
     * @param msg : Utf string message.
     * @param lineCode : byte code.
     */
    private void processData(String msg, byte lineCode) {
        entryLog();
        if (isEmptyData(msg)) {
            noTextData(lineCode);
        } else {
            processMessage(msg, lineCode);
        }
        exitLog();
    }

    /**
     * @brief Method to collect msb and lsb data of each char of the given char array
     *        and add it into the mCharInfoList.
     * @param linecode : byte code for line number.
     */
    private void noTextData(byte linecode) {
        mCharInfoList.add(linecode);
        mCharInfoList.add((byte) IpcServiceManagerConstants.DEFAULT_FRAME_CHUNK_SIZE);
        addExtraNullData(IpcServiceManagerConstants.DEFAULT_FRAME_CHUNK_SIZE);
    }

    /**
     * @brief Method to collect msb and lsb data of each char of the given char array
     *        and add it into the mCharInfoList.
     * @param stringInput Current message.
     */
    private void processMessage(String stringInput, byte lineCode) {
        mCharInfoList.add(lineCode);
        stringInput = ellipsize(stringInput, IpcServiceManagerConstants.MESSAGE_ELLIPSIZE_COUNT_FOR_GEN_3);
        mCharInfoList.add((byte) calculateCharLength(stringInput));
        processStringData(stringInput);
        checkAndFramed(stringInput.length());
    }

    /**
     * @brief Method to calculate Character Length
     * @param stringInput Current message.
     */
    private int calculateCharLength(String stringInput) {
        int len = stringInput.length();
        int result;
        int remainder = len % IpcServiceManagerConstants.FRAME_THREE;
        if (remainder == IpcServiceManagerConstants.NO_REMAINDER) {
            result = len;
        } else {
            result = (len + (IpcServiceManagerConstants.FRAME_THREE - remainder));
        }
        return result;
    }

    /**
     * @brief Method to process String Data into UTF-16 format.
     * @param stringInput Current message.
     */
    @Override
    public void processStringData(String stringInput) {
        if (stringInput != null) {
            byte[] utf8bytes = stringInput.getBytes(StandardCharsets.UTF_8);
            String utf8String = new String(utf8bytes, StandardCharsets.UTF_8);
            byte[] utf16bytes = utf8String.getBytes(StandardCharsets.UTF_16);
            for (int index = IpcServiceManagerConstants.UTF_16_BOM_INDEX_POSITION;
                 index < utf16bytes.length; index++) {
                byte data = utf16bytes[index];
                mCharInfoList.add(data);
            }
        }
    }

    /**
     * @brief Method to check ;ast frame is fully framed or not in the form of 3.
     *        and check if extra data is required to framed it. and add extra null data if required.
     * @param messageLength Lenght of current msg.
     */
    private void checkAndFramed(int messageLength) {
        int unCoveredFrame =  messageLength % IpcServiceManagerConstants.DEFAULT_FRAME_CHUNK_SIZE;
        if (unCoveredFrame != IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE) {
            int extraFrameData =  IpcServiceManagerConstants.DEFAULT_FRAME_CHUNK_SIZE
                    - unCoveredFrame;
            addExtraNullData(extraFrameData);
        }
    }

}
