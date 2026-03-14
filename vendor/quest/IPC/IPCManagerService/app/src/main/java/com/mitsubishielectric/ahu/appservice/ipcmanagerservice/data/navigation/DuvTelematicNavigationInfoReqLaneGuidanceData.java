/**
 * @file      TelematicNavigationTbtReqData.java
 * @brief     This class is the structure for telematic navigation TurnByTurn request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.HIGHLIGHTED;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NON_HIGHLIGHTED;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NOT_DISPLAY;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;


/**
 * @brief Class to hold byte data for Navigation TurnByTurn request data.
 */
public class DuvTelematicNavigationInfoReqLaneGuidanceData {


    /**
     * Variable to store NavGrpTyp
     */
    private Byte mNavGrpTyp = null;

    /**
     * Variable to store NavText
     */

    private String mNavText;

    /**
     * @param laneGuidanceMessage turn by turn information details
     * @param navGrpTyp value of navGrpTyp
     * @brief Default Constructor.
     */
    DuvTelematicNavigationInfoReqLaneGuidanceData(LaneGuidanceMessage laneGuidanceMessage, Byte navGrpTyp) {

        prepareNavGroupType(navGrpTyp);
        prepareNavTextLaneGuidance(laneGuidanceMessage.getLaneGuidanceList());
    }

    /**
     * @param mTurnByTurnInfoMessage value for mTurnByTurnInfoMessage
     * @param navGrpTyp              value for navGrpTyp
     * @brief Method to prepare DuvTelematicNavigationInfoReqLaneGuidanceData
     */
    public DuvTelematicNavigationInfoReqLaneGuidanceData(TurnByTurnInfoMessage mTurnByTurnInfoMessage, Byte navGrpTyp) {
        prepareNavGroupType(navGrpTyp);
        prepareNavText(mTurnByTurnInfoMessage.getTextualInformation());
    }

    /**
     * @param laneGuidanceList value of laneGuidanceList
     * @brief Method to set Nav text from boolean list
     */
    private void prepareNavTextLaneGuidance(boolean[] laneGuidanceList) {
        mNavText = getLaneGuidanceText(laneGuidanceList);
    }

    /**
     * @brief Method to set Nav text from boolean list
     * @param text value of text
     */
    private void prepareNavText(String text) {
        mNavText = text;
    }

    /**
     * @brief Method to set value for navGrpTyp
     * @param navGrpTyp value for navGrpTyp
     */
    private void prepareNavGroupType(Byte navGrpTyp) {
        mNavGrpTyp = navGrpTyp;
    }

    /**
     * @brief Method to get Lane guidance info text
     */
    private String getLaneGuidanceText(boolean[] laneGuidanceList) {

        int finalSize = laneGuidanceList.length;
        String resultLaneText = "";

        while (finalSize % 3 != 0) {
            finalSize++;
        }

        for (int i = 0; i < finalSize; i++) {
            if (i < laneGuidanceList.length) {
                if (laneGuidanceList[i]) {
                    resultLaneText = resultLaneText.concat(HIGHLIGHTED);
                } else {
                    resultLaneText = resultLaneText.concat(NON_HIGHLIGHTED);
                }
            } else {
                resultLaneText = resultLaneText.concat(NOT_DISPLAY);
            }
        }
        return resultLaneText;
    }

    /**
     * @brief : Method to return utf text
     * @param text : string value
     * @return : byte array value
     */
    public byte[] returnBinaryUtf16Text(String text) {
        entryLog();
        byte[] utf16bytes = null;
        if (text != null) {
            byte[] utf8bytes = text.getBytes(StandardCharsets.UTF_8);
            String utf8String = new String(utf8bytes, StandardCharsets.UTF_8);
            utf16bytes = utf8String.getBytes(StandardCharsets.UTF_16);

        }
        exitLog();
        return utf16bytes;
    }

    /**
     * @brief Method to calculate binary value
     * @param value : int - value.
     * @param requiredSize : int - requiredSize of bits in binary.
     * @return String binary value.
     */
    public String returnBinaryValue(int value, int requiredSize) {
        entryLog();
        String remainder = "";

        while (value != 0) {
            remainder = remainder + value % 2;
            value = value / 2;
        }

        remainder = resizeString(requiredSize, remainder);

        exitLog();
        return remainder;
    }

    /**
     * @brief Method to resize the binary String data
     * @param requiredSize : int - value of required size.
     * @param requiredSize : int - requiredSize.
     * @return String remainder value.
     */
    private String resizeString(int requiredSize, String remainder) {
        entryLog();
        String result;
        if (remainder.length() < requiredSize) {
            while (remainder.length() != requiredSize) {
                remainder = "0" + remainder;
            }
            result = remainder;
        } else if (remainder.length() > requiredSize) {
            int lastIndex = remainder.length();
            result = remainder.substring(lastIndex - requiredSize, lastIndex);
        } else {
            result = remainder;
        }
        exitLog();
        return result;
    }



    /**
     * @brief Method to get sub string
     * @param value : String value to be resized.
     * @param startIndex : int -start index of required string.
     * @param endIndex : int -end index of required string.
     * @return String result.
     */
    private static String getSubString(String value, int startIndex, int endIndex) {
        entryLog();
        String result = value.substring(startIndex, endIndex);
        exitLog();
        return result;
    }

    /**
     * @return mNavGrpTyp
     * @brief Method to get mNavGrpTyp
     */
    public byte getNavGroupDataData1() {
        return mNavGrpTyp;
    }

    /**
     * @brief Method to get NavTextData
     * @return mNavText
     */
    public byte getNavTextData() {
        String data2 = mNavText;
        returnBinaryUtf16Text(data2);
        return (byte) Integer.parseInt(data2,
                IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
    }

    public byte[] getNavTextData2() {

        return getByteData(mNavText);
    }

    private byte[] getByteData(String mNavText) {

        byte[] navTextByteData = null;
        try {
            navTextByteData = mNavText.getBytes("UTF-16");
        } catch (UnsupportedEncodingException e) {
            TraceLog.exceptionLog("getByteData() UnsupportedEncodingException", e);
        }

        return navTextByteData;
    }
}

