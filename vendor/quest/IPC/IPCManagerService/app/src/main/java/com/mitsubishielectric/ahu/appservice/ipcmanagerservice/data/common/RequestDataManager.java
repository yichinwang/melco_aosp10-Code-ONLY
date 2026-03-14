/**
 * @file      RequestDataManager.java
 * @brief     RequestDataManager class to provide the parent
 *            request data forming class details.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Parent class for all the request data forming class
 */
public abstract class RequestDataManager {

    /**
     * Instance of logdog initialization.
     */
    protected LogUtility mLogUtility;

    /**
     * Instance for the byte list data.
     */
    protected List<Byte> mCharInfoList = new ArrayList<>();

    /**
     * @brief Default constructor.
     */
    protected RequestDataManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Getter method to get the Character byte list.
     * @return byte : Value of all three message in byte.
     */
    public byte[] getCharInfoList() {
        byte[] result;
        if (mCharInfoList.isEmpty()) {
            result = null;
        } else {
            result = new byte[mCharInfoList.size()];
            for (int i = 0; i < mCharInfoList.size(); i++) {
                result[i] = mCharInfoList.get(i);
            }
        }
        return result;
    }

    /**
     * @brief Method to get the Character list size.
     * @return int : list size.
     */
    public int getCharInfoListSize() {
        return mCharInfoList.size();
    }

    /**
     * @brief Method to do ellipsize of given string.
     * @param input String to be ellipsized.
     * @param length Integer value of total allowed length of String.
     * @return result.
     */
    protected String ellipsize(String input, int length) {
        entryLog();
        String result;
        if (input == null || input.length() < length) {
            result = input;
        } else {
            result = input.substring(IpcServiceManagerConstants.DEFAULT_MESSAGE_LENGTH, length);
            mLogUtility.debug(IpcServiceManagerConstants.IPC_REQUEST_DATA_MGR_TRIMMED_DATA,
                    "String After trim " + result);
        }
        exitLog();
        return result;
    }

    /**
     * @brief Method add extra null value to framed a unframed frame of count 3.
     */
    private void addNullData() {
        mCharInfoList.add((byte) IpcServiceManagerConstants.LENGHT_OF_NULL_STRING);
        mCharInfoList.add(IpcServiceManagerConstants.DEFAULT_BYTE_VALUE);
        mCharInfoList.add(IpcServiceManagerConstants.DEFAULT_BYTE_VALUE);
    }

    /**
     * @brief Method to convert string to utf-16 byte value.
     */
    public void processStringData(String stringInput) {
        if (stringInput != null) {
            mCharInfoList.add((byte) stringInput.length());
            byte[] utf8bytes = stringInput.getBytes(StandardCharsets.UTF_8);
            String utf8String = new String(utf8bytes, StandardCharsets.UTF_8);
            byte[] utf16bytes = utf8String.getBytes(StandardCharsets.UTF_16);
            for (int index = IpcServiceManagerConstants.UTF_16_BOM_INDEX_POSITION;
                 index < utf16bytes.length; index++) {
                byte data = utf16bytes[index];
                mCharInfoList.add(data);
            }
        } else {
            addNullData();
            mLogUtility.debug(IpcServiceManagerConstants.NULL_CHAR_FORMATTING_DATA_LOG);
        }
    }

    /**
     * @brief Method to check the data is empty or not.
     * @param message Current string message object.
     * @return Empty or not.
     */
    protected boolean isEmptyData(String message) {
        boolean isNotPresent;
        if (message != null) {
            isNotPresent = message.isEmpty();
        } else {
            isNotPresent = true;
        }
        return isNotPresent;
    }

    /**
     * @brief Method add extra null value to framed a unframed frame of count 3.
     * @param extraCount contains required number.
     */
    protected void addExtraNullData(int extraCount) {
        for (int count = 0; count < extraCount; count++) {
            mCharInfoList.add(IpcServiceManagerConstants.DEFAULT_BYTE_VALUE);
            mCharInfoList.add(IpcServiceManagerConstants.DEFAULT_BYTE_VALUE);

        }
    }

}
