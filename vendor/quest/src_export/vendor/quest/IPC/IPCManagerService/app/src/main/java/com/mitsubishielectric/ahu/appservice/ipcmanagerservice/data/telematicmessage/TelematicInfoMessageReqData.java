/**
 * @file      TelematicInfoMessageReqData.java
 * @brief     This class is the structure for telematic message request data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestDataManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.nio.charset.StandardCharsets;

/**
 * @brief Class to hold byte data for Telematic request data.
 */
class TelematicInfoMessageReqData extends RequestDataManager {

    /**
     * Variable to store the value of info code of message.
     */
    private byte mInfoCode;

    /**
     * Variable to store the value of total frame number.
     */
    private int mTotalFrameNumber;

    /**
     * Variable to store the value of chunk number.
     */
    private int mFrameChunk;

    /**
     * Variable to check the frame count exceeds from max frame count..
     */
    private boolean mExceedFrameCount;

    /**
     * Instance variable to manage current message is ellipsized or not.
     */
    private boolean mIsEllipsized;

    /**
     * Instance to store current processing message length.
     */
    private int mMessageLength;

    /**
     * @brief Default Constructor.
     */
    TelematicInfoMessageReqData(byte infoCode, String firstMsg,
                                String secondMsg, String thirdMsg, boolean isMediumDisplay) {
        this.mInfoCode = infoCode;
        prepareMessageList(firstMsg, secondMsg, thirdMsg, isMediumDisplay);
    }

    /**
     * @brief Getter method to get the value of Info code.
     * @return byte : Value of InfoCode in byte.
     */
    public byte getInfoCode() {
        return mInfoCode;
    }

    /**
     * @brief Getter method to get the value of total frame number.
     * @return byte : Value of total frame number in byte.
     */
    public byte getTotalFrameNumber() {
        return (byte) mTotalFrameNumber;
    }

    /**
     * Method to provide frame count.
     * @return frame count value.
     */
    public int getFrameCount() {
        return mTotalFrameNumber;
    }

    /**
     * @brief Method to format the Message to required format.
     * @param firstMsg First message.
     * @param secondMsg Second message.
     * @param thirdMsg Third Message.
     */
    private void prepareMessageList(String firstMsg,
                                    String secondMsg, String thirdMsg, boolean isMediumDisplay) {
        entryLog();

        mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_RE_FORMATTED_MESSAGE_DATA,
                "Re formatted message :" + mTotalFrameNumber + " "
                        + mCharInfoList.toString());
        mCharInfoList.clear();
        mTotalFrameNumber = 0;
        mFrameChunk = 0;
        mMessageLength = 0;
        mExceedFrameCount = false;

        processMessage(firstMsg, isMediumDisplay);

        if (secondMsg != null || thirdMsg != null) {
            addCarriageReturn();
            processMessage(secondMsg, isMediumDisplay);
            addCarriageReturn();
            processMessage(thirdMsg, isMediumDisplay);
        }

        checkAndFramed(mMessageLength);


        mTotalFrameNumber = mTotalFrameNumber
                - IpcServiceManagerConstants.DEFAULT_MESSAGE_LENGTH_INCREMENT_VALUE;
        if (mTotalFrameNumber < 0) {
            mTotalFrameNumber = 0;
        }

        mLogUtility.info(IpcServiceManagerConstants.CURRENT_PROCESSING_MESSAGE_DETAILS,
                mTotalFrameNumber + " " + firstMsg + " " + secondMsg + " " + thirdMsg);

        exitLog();
    }

    /**
     * @brief Method to process each message separately create required format.
     * @param message Current message.
     * @param isMediumDisplay Is cluster is medium display.
     */
    private void processMessage(String message, boolean isMediumDisplay) {
        mIsEllipsized = false;

        if (message != null) {

            // Restrict text to 28 characters for Tipo & Ducato
            if (Util.getInstance().isVehicleTipo() || Util.getInstance().isVehicleDucato()
                    || Util.getInstance().isVehicleBev() || Util.getInstance().isVehiclePromaster()) {
                message = ellipsize(message, IpcServiceManagerConstants.MESSAGE_ELLIPSIZE_COUNT_FOR_TIPO_AND_DUCATO);
            }

            String data;
            if (isMediumDisplay) {
                data = ellipsizeString(message);
            } else {
                data = message;
            }

            if (data != null) {
                formatMsg(data);
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.NULL_CHAR_FORMATTING_DATA_LOG);
            }

            if (mIsEllipsized) {
                addEllipsizedCode();
            }

        } else {
            mLogUtility.debug(IpcServiceManagerConstants.NULL_CHAR_FORMATTING_DATA_LOG);
        }
    }

    /**
     * @brief Method to do ellipsizeString of given string.
     * @param input String to be ellipsized.
     * @return result.
     */
    private String ellipsizeString(String input) {
        entryLog();
        String result;
        if (input == null || input.length() < IpcServiceManagerConstants.MESSAGE_ELLIPSIZE_MAX_CHAR_SIZE_LIMIT) {
            result = input;
            mIsEllipsized = false;
        } else {
            result = input.substring(IpcServiceManagerConstants.DEFAULT_MESSAGE_LENGTH,
                    IpcServiceManagerConstants.MESSAGE_ELLIPSIZE_COUNT);
            mIsEllipsized = true;
        }

        exitLog();
        return result;
    }

    /**
     * @brief : Method to collect msb and lsb data of each char of the given char array
     *          and add it into the mCharInfoList.
     * @param stringInput contains the given char array.
     */
    private void formatMsg(String stringInput) {

        byte[]  utf8bytes = stringInput.getBytes(StandardCharsets.UTF_8);
        String utf8String = new String(utf8bytes, StandardCharsets.UTF_8);
        byte[] utf16bytes = utf8String.getBytes(StandardCharsets.UTF_16);
        for (int index = IpcServiceManagerConstants.UTF_16_BOM_INDEX_POSITION;
             index < utf16bytes.length; index++) {
            if (!mExceedFrameCount) {

                byte data = utf16bytes[index];
                mCharInfoList.add(data);
                int actualPosition = index
                        + IpcServiceManagerConstants.DEFAULT_MESSAGE_LENGTH_INCREMENT_VALUE;

                if (actualPosition % IpcServiceManagerConstants.DEFAULT_MSB_LSB_CHECK_INDEX
                        == IpcServiceManagerConstants.DEFAULT_MSB_LSB_COMBINE_VALUE) {
                    mFrameChunk++;
                    checkChunkFramed();
                }

            } else {
                TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG,
                        "Frame count : " + mTotalFrameNumber);
            }
        }
    }

    /**
     * @brief Method to add Carriage return value.
     */
    private void addCarriageReturn() {

        if (!mExceedFrameCount) {

            byte[] carriageReturn = Util.getInstance()
                    .getUtf16MsbLsb(IpcServiceManagerConstants.VALUE_CARRIAGE_RETURN);
            mCharInfoList.add(carriageReturn[0]);
            mCharInfoList.add(carriageReturn[1]);
            mFrameChunk++;
            checkChunkFramed();

        } else {
            TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG,
                    "Frame count :" + mTotalFrameNumber);
        }
    }

    /**
     * @breif Method to add ellipsis code to the main byte stream.
     */
    private void addEllipsizedCode() {

        if (!mExceedFrameCount) {

            byte[] ellipsizedData = Util.getInstance()
                    .getUtf16MsbLsb(IpcServiceManagerConstants.VALUE_ELLIPSIZED);
            mCharInfoList.add(ellipsizedData[0]);
            mCharInfoList.add(ellipsizedData[1]);
            mFrameChunk++;
            checkChunkFramed();

        } else {
            TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG,
                    "Frame count :" + mTotalFrameNumber);
        }
    }

    /**
     * @breif Method to check if the given chunk count can be framed or not.
     *        if framed it sets the chunk count to Zero and increase the frame count.
     */
    private void checkChunkFramed() {

        mMessageLength = mMessageLength
                + IpcServiceManagerConstants.DEFAULT_MESSAGE_LENGTH_INCREMENT_VALUE;
        int isFramed = mFrameChunk % IpcServiceManagerConstants.DEFAULT_FRAME_CHUNK_SIZE;

        if (isFramed == IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE) {
            mFrameChunk = IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE;
            mTotalFrameNumber++;
            mExceedFrameCount = mTotalFrameNumber > IpcServiceManagerConstants.MAX_FRAME_NUMBER;
        }


    }

    /**
     * @brief Method to check ;ast frame is fully framed or not in the form of 3.
     *        and check if extra data is required to framed it. and add extra null data if required.
     */
    private void checkAndFramed(int messageLength) {

        int unCoveredFrame =  messageLength % IpcServiceManagerConstants.DEFAULT_FRAME_CHUNK_SIZE;
        if (unCoveredFrame != IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE) {
            int extraFrameData =  IpcServiceManagerConstants.DEFAULT_FRAME_CHUNK_SIZE
                    - unCoveredFrame;
            addingExtraNullData(extraFrameData);
        }
    }

    /**
     * @brief Method add extra null value to framed a unframed frame of count 3.
     * @param extraCount contains required number.
     */
    private void addingExtraNullData(int extraCount) {

        for (int count = 0; count < extraCount; count++) {
            mCharInfoList.add(IpcServiceManagerConstants.DEFAULT_BYTE_VALUE);
            mCharInfoList.add(IpcServiceManagerConstants.DEFAULT_BYTE_VALUE);
        }
        mTotalFrameNumber++;
    }
}
