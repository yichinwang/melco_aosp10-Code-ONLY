package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestDataManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.nio.charset.StandardCharsets;

public class MxPhoneTelematicRequestData extends RequestDataManager {

    /**
     * Instance of logdog initialization.
     */
    private int mTotalLineNumber = 0;

    /**
     * @brief Constructor for PhoneInfoReqDataForCherokee class.
     */
    MxPhoneTelematicRequestData(PhoneData phoneData1, PhoneData phoneData2, PhoneData phoneData3) {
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
        mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_RE_FORMATTED_MESSAGE_DATA_MX_PHONE,
                "prepareDataForProcessing() Mx :" + mCharInfoList.toString());
        mCharInfoList.clear();

        if (phoneData1 != null && phoneData1.getInfoCode() == IpcManagerConstants.PhoneInfoCodeForCherokee.NO_TEXT
                && phoneData2 == null && phoneData3 == null) {
            noTextData(IpcServiceManagerConstants.LineInfoForCherokeeAndMx.LINE_NO_TEXT_DATA);
        } else {
            processPhoneData(phoneData1);
            processPhoneData(phoneData2);
            processPhoneData(phoneData3);
            noTextData(IpcServiceManagerConstants.LineInfoForCherokeeAndMx.LINE_NO_TEXT_DATA);
        }
        mLogUtility.info(IpcServiceManagerConstants.CURRENT_PROCESSING_MESSAGE_DETAILS_MX_PHONE,
                "Mx phone data : " + phoneData1 + " " + phoneData2 + " " + phoneData3);
        exitLog();

    }


    /**
     * @brief Method to process Three Data
     * @param phoneData : of type Phone data contains infocode and text data
     */
    private void processPhoneData(PhoneData phoneData) {
        if (phoneData != null && phoneData.getInfoCode() == IpcManagerConstants.PhoneInfoCodeForCherokee
                .NO_TEXT) {
            noTextData(IpcServiceManagerConstants.LineInfoForCherokeeAndMx.LINE_ONE_TYPE_CODE_FOR_CHEROKEE);
        } else {
            processData(phoneData);
        }
    }

    /**
     * @brief Method to collect msb and lsb data of each char of the given char array
     *        and add it into the mCharInfoList.
     * @param linecode : data in byte format
     */
    private void noTextData(byte linecode) {
        mTotalLineNumber++;
        mCharInfoList.add(linecode);
        mCharInfoList.add((byte) IpcServiceManagerConstants.DEFAULT_FRAME_CHUNK_SIZE);
        addExtraNullData(IpcServiceManagerConstants.DEFAULT_FRAME_CHUNK_SIZE);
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
                        IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX);
            } catch (DataInitializationError dataInitializationError) {
                TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, dataInitializationError);
            }
            if (lineCode != null) {
                String stringInput = phoneData.getTextData();

                if (stringInput != null) {
                    mTotalLineNumber++;
                    mCharInfoList.add(lineCode);
                    stringInput = ellipsize(stringInput, IpcServiceManagerConstants.MESSAGE_ELLIPSIZE_COUNT_FOR_MX);
                    mCharInfoList.add((byte) calculateCharLength(stringInput));
                    processStringData(stringInput);
                    checkAndFramed(stringInput.length());
                } else {
                    noTextData(lineCode);
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Method to Calculate charater length of a String
     * @param stringInput : string of data
     */
    private int calculateCharLength(String stringInput) {
        int len = stringInput.length();
        int result;
        int remainder = len % IpcServiceManagerConstants.FRAME_THREE;
        if (remainder == 0) {
            result = len;
        } else {
            result = (len + (IpcServiceManagerConstants.FRAME_THREE - remainder));
        }
        return result;
    }

    /**
     * @brief Method to process String Data
     * @param stringInput : string of data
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
        } else {
            addExtraNullData(IpcServiceManagerConstants.DEFAULT_FRAME_CHUNK_SIZE);
        }
    }

    /**
     * @brief Method to check ;ast frame is fully framed or not in the form of 3.
     *        and check if extra data is required to framed it. and add extra null data if required.
     * @param messageLength : message length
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
