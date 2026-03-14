/**
 * @file      BrowsingInfoMessageReqData.java
 * @brief     BrowsingInfoMessageReqData class to provide the common required byte code id details.
 * @see       com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class to format the message of the Phone browsing.
 */
public class BrowsingInfoMessageReqData {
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
     * Instance for the byte list data.
     */
    private List<Byte> mCharInfoList = new ArrayList<>();

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * Instance to store current processing message length.
     */
    private int mMessageLength;


    private BrowsingInfoReqDataManager mManager;

    /**
     * @brief Default Constructor.
     */
    BrowsingInfoMessageReqData(BrowsingInfoReqDataManager manager,
                                      byte infoCode, List<CallListItem> callListItems) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        this.mInfoCode = infoCode;
        this.mManager =  manager;
        prepareMessageList(callListItems);
    }

    /**
     * @brief Getter method to get the value of Info code.
     * @return byte : Value of InfoCode in byte.
     */
    public byte getInfoCode() {
        return mInfoCode;
    }

    /**
     * @brief Setter method to get the value of Info code.
     * @return byte : Value of InfoCode in byte.
     */
    void setInfoCode(byte infoCode) {
        mInfoCode = infoCode;
    }

    /**
     * @brief Getter method to get the value of total frame number.
     * @return byte : Value of total frame number in byte.
     */
    byte getTotalFrameNumber() {
        return (byte) mTotalFrameNumber;
    }

    /**
     * @brief Getter method to get the Character byte list.
     * @return byte : Value of all three message in byte.
     */
    byte[] getCharInfoList() {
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
    int getCharInfoListSize() {
        return mCharInfoList.size();
    }

    /**
     * Method to provide frame count.
     * @return frame count value.
     */
    int getFrameCount() {
        return mTotalFrameNumber;
    }

    /**
     * @brief Method to format the Message to required format.
     * @param callListItems List of the call items.
     */
    private void prepareMessageList(List<CallListItem> callListItems) {
        entryLog();

        mLogUtility.debug(IpcServiceManagerConstants.IPC_PHONE_BROWSING_REQUEST_DATA,
                "Re formatted message :" + mTotalFrameNumber + " "
                        + mCharInfoList.toString());

        mCharInfoList.clear();
        mTotalFrameNumber = 0;
        mFrameChunk = 0;
        mMessageLength = 0;
        mExceedFrameCount = false;

        if (callListItems != null) {
            for (int itemPosition = 0; itemPosition < callListItems.size(); itemPosition++) {
                processMessage(itemPosition, callListItems.get(itemPosition));
                if (mExceedFrameCount) {
                    break;
                }
            }

            checkAndFramed(mMessageLength);

            if (!mExceedFrameCount) {
                mManager.mProcessStatus = BrowsingInfoReqDataManager.DATA_PROCESSING_FINISHED;
            }

        } else {
            mManager.mProcessStatus = BrowsingInfoReqDataManager.DATA_PROCESSING_FINISHED;
        }

        mTotalFrameNumber = mTotalFrameNumber
                - IpcServiceManagerConstants.DEFAULT_MESSAGE_LENGTH_INCREMENT_VALUE;
        if (mTotalFrameNumber < 0) {
            mTotalFrameNumber = 0;
        }

        mLogUtility.info(IpcServiceManagerConstants.IPC_MESSAGE_TOTAL_FRAME_COUNT,
                mTotalFrameNumber);

        exitLog();
    }

    /**
     * @brief Method to process each message separately create required format.
     * @param callDetails user call details.
     * @param  itemPosition current processing item position.
     */
    private void processMessage(int itemPosition, CallListItem callDetails) {

        if (callDetails != null) {

            /*
             * Ellipsize the input string for max 20 size.*/
            String identity = ellipsize(callDetails.getCallerId());

            if (isAccommodate(identity)) {

                /*
                 * Adding call symbol first.*/
                addCallSymbol(callDetails.getCallType());

                /*
                 * Adding User identity.*/
                addIdentity(identity);

                /*
                 * Adding carriage return.*/
                addCarriageReturn();
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.IPC_DATA_ACCOMMODATION_ERROR,
                        "Accommodation error data position " + itemPosition);

                mManager.mIndexPosition = itemPosition;
                mManager.mProcessStatus = BrowsingInfoReqDataManager.NEW_FRAME_REQUIRED;

                /*
                 * Force fully changing the mExceedFrameCount to true
                 * due to not abel to accommodate */
                mExceedFrameCount = true;
            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.NULL_CHAR_FORMATTING_DATA_LOG,
                    "Input message is Null for given position " + itemPosition);
        }
    }

    /**
     * @brief Method to add the call symbol of the given input text.
     * @param type call type data.
     */
    private void addCallSymbol(int type) {
        if (!mExceedFrameCount) {
            byte[] symbolData = Util.getInstance().getCallSymbol(type);
            mCharInfoList.add(symbolData[0]);
            mCharInfoList.add(symbolData[1]);
            mFrameChunk++;
            checkChunkFramed();
        } else {
            TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG,
                    "Frame count :" + mTotalFrameNumber);
        }
    }

    /**
     * @brief Method to check and format the user identity .
     * @param identity Contains user identity.
     */
    private void addIdentity(String identity) {
        /*
         * Checking caller identity is null and then formatting and then
         * identity to required format.*/
        if (identity != null) {
            formatIdentity(identity);
        } else {
            TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG,
                    "Caller identity is : null");
        }
    }

    /**
     * @brief Method to do ellipsize of given string.
     * @param input String to be ellipsized.
     * @return result.
     */
    private String ellipsize(String input) {
        entryLog();
        String result;
        if (input == null || input.length() < IpcServiceManagerConstants.BROWSING_CALL_CHAR_COUNT) {
            result = input;
        } else {
            result = input.substring(IpcServiceManagerConstants.DEFAULT_MESSAGE_LENGTH,
                    IpcServiceManagerConstants.BROWSING_CALL_CHAR_COUNT);
        }
        exitLog();
        return result;
    }

    /**
     * @brief : Method to collect msb and lsb data of each char of the given char array
     *          and add it into the mCharInfoList.
     * @param stringInput contains the given char array.
     */
    private void formatIdentity(String stringInput) {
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
                mLogUtility.debug(IpcServiceManagerConstants.IPC_FRAME_COUNT_EXCEED,
                        "Exceed frame count : " + mTotalFrameNumber);
                /*
                 * Getting out of loop.*/
                break;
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
            mLogUtility.debug(IpcServiceManagerConstants.IPC_EXCEEDED_WHILE_ADDING_CARRIAGE_RETURN,
                    "Exceeded frame count :" + mTotalFrameNumber);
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

        mLogUtility.debug(IpcServiceManagerConstants.IPC_FRAME_DETAILS_STATUS,
                "Frame details :" + mTotalFrameNumber);
    }

    /**
     * @brief Method to check last frame is fully framed or not in the form of 3.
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

    /**
     * @breif : Method to check new contact have available space for it or not.
     * @param userIdentity User identity for the user . i.e Name or Phone number.
     * @return Available space or not.
     */
    private boolean isAccommodate(String userIdentity) {
        /*
         * Call type utf-16 data size*/
        int callSymbolDataSize = IpcServiceManagerConstants.MESSAGE_DATA_PART_SIZE;

        /*
         * User identity data length.*/
        int identityDataLength = 0;
        if (userIdentity != null && !userIdentity.isEmpty()) {

            identityDataLength = userIdentity.length()
                    * IpcServiceManagerConstants.MESSAGE_DATA_PART_SIZE;
        }

        /*
         * Carriage return data part size*/
        int carriageReturnDataSize = IpcServiceManagerConstants.MESSAGE_DATA_PART_SIZE;

        /*
         * Required space for this contact*/
        int requiredSize = callSymbolDataSize
                + identityDataLength + carriageReturnDataSize;
        /*
         * Checking available space, max data size for sending data to V-Cpu.*/
        int availableSpace = IpcServiceManagerConstants.MAX_MESSAGE_SIZE - mCharInfoList.size();

        mLogUtility.debug(IpcServiceManagerConstants.IPC_AVAILABLE_REMAINING_SPACE,
                "Available space is  " + availableSpace);

        return requiredSize < availableSpace;
    }
}
