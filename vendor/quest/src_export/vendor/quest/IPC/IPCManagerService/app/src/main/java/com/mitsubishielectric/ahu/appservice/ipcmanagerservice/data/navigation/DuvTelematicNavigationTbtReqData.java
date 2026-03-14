/**
 * @file      TelematicNavigationTbtReqData.java
 * @brief     This class is the structure for telematic navigation TurnByTurn request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Class to hold byte data for Navigation TurnByTurn request data.
 */
public class DuvTelematicNavigationTbtReqData {


    /**
     * Variable to store binary value for ResDisToTurn
     */
    private String mDistToTurnBinaryValue = null;

    /**
     * Variable to store binary value for pictogramId
     */
    private String mPictoGramIdBinaryValue = null;

    /**
     * Variable to store binary value for Unit
     */
    private String mUnitBinaryValue = null;

    /**
     * Variable to store Last announcement
     */
    private String mTurnComp = null;

    /**
     * Variable to store IPC_VEHICLE_SETUP.NavRepetition status
     */
    private String mTbyTon = null;

    /**
     * Variable to store NavRepititionPresent
     */
    private String mNavRepititionPresent = null;


    /**
     * @param turnByTurnInfoMessage turn by turn information details
     * @param isCleaNavigation value for isCleaNavigation
     * @param isLast value for isLast
     * @brief Default Constructor.
     */
    DuvTelematicNavigationTbtReqData(TurnByTurnInfoMessage turnByTurnInfoMessage,
                                     boolean isCleaNavigation, boolean isLast) {

        prepareDisToTurnData(rectifyZeroPointOne(turnByTurnInfoMessage.getDistanceText()));
        preparePictogramId(getActualPictogramId(turnByTurnInfoMessage.getPictogramId()));
        preparUnitBinaryValue(turnByTurnInfoMessage.getUnit());
        prepareNavPresent(Util.getInstance().isNavRepetition());
        prepareTurnByTurnOn(Util.getInstance().getNavRepetitionStatus(), isCleaNavigation, isLast);
        prepareTurnComp(turnByTurnInfoMessage.getTurnComplete());
    }

    private int rectifyZeroPointOne(String distanceText) {
        int distance = 0;
        if (distanceText != null && !distanceText.isEmpty()) {
            distance = (int) (Double.parseDouble(distanceText) * 10);
        }
        return distance;
    }

    /**
     * @brief Method to prepare Last announcement binary data.
     */
    private void prepareTurnComp(int turnComp) {
        mTurnComp = returnBinaryValue(turnComp,
                IpcServiceManagerConstants.NavigationTbt.UNIT_SIZE2);
    }

    /**
     * @brief Method to prepare TurnByTurnOn binary data.
     */
    private void prepareTurnByTurnOn(boolean turnByturn, boolean isCleaNavigation, boolean isLast) {
        if (isLast || isCleaNavigation || !turnByturn) {
            mTbyTon = returnBinaryValue(IpcServiceManagerConstants.NavigationTbt.VALUE_ZERO,
                    IpcServiceManagerConstants.NavigationTbt.UNIT_SIZE2);
        } else {
            mTbyTon = returnBinaryValue(IpcServiceManagerConstants.NavigationTbt.VALUE_ONE,
                    IpcServiceManagerConstants.NavigationTbt.UNIT_SIZE2);
        }
    }

    /**
     * @brief Method to prepare NavPresent binary data.
     */
    private void prepareNavPresent(boolean navPresent) {

        mNavRepititionPresent = navPresent ? returnBinaryValue(IpcServiceManagerConstants.NavigationTbt.VALUE_ONE,
                IpcServiceManagerConstants.NavigationTbt.UNIT_SIZE2) :
                returnBinaryValue(IpcServiceManagerConstants.NavigationTbt.VALUE_ZERO,
                IpcServiceManagerConstants.NavigationTbt.UNIT_SIZE2);
    }

    /**
     * @brief Method to prepare DistanceToTurn binary data.
     */
    private void prepareDisToTurnData(int distance) {
        mDistToTurnBinaryValue = returnBinaryValue(distance,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_DATA_SIZE2);
    }

    /**
     * @brief Method to prepare pictogramId binary data.
     */
    private void preparePictogramId(String pictogramId) {
        mPictoGramIdBinaryValue = pictogramId;
    }

    /**
     * @brief Method to prepare Unit binary data.
     */
    private void preparUnitBinaryValue(int unit) {
        mUnitBinaryValue = returnBinaryValue(unit,
                IpcServiceManagerConstants.NavigationTbt.UNIT_SIZE2);
    }

    /**
     * @brief Method to calculate binary value
     * @param value : int - value.
     * @param requiredSize : int - requiredSize of bits in binary.
     * @return String binary value.
     */
    public String returnBinaryValue(int value, int requiredSize) {
        entryLog();
        String binaryValue = "";
        binaryValue = toBinary(value, requiredSize - 1);
        exitLog();
        return binaryValue;
    }

    /**
     * @param x            value to convert
     * @param requiredSize size of the binary string
     * @return binary value
     * @brief Method to return the binary value for an integer
     */
    public String toBinary(int x, int requiredSize) {
        StringBuilder result = new StringBuilder();
        for (int i = requiredSize; i >= 0; i--) {
            int mask = 1 << i;
            result.append((x & mask) != 0 ? 1 : 0);
        }
        return result.toString();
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
     * @brief Getter method to get the value of DistanceToTurn value for data index 0.
     * @return byte : Value of DistanceToTurn.
     */
    public byte getDistToTurnBinaryValueData1() {
        String data0 = getSubString(mDistToTurnBinaryValue,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA1,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA2);
        return (byte) Integer.parseInt(data0,
                IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
    }

    /**
     * @brief Getter method to get the value of DistanceToTurn value for data index 1.
     * @return byte : Value of DistanceToTurn.
     */
    public byte getDistToTurnBinaryValuData2() {
        String data1 = getSubString(mDistToTurnBinaryValue,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA2,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA3);
        return (byte) Integer.parseInt(data1,
                IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
    }


    /**
     * @brief Getter method to get the value for data index 3.
     * @return byte : Value of rserve and pictoGramId.
     */
    public byte getTelematicNavTbtData3() {
        String data4 = mPictoGramIdBinaryValue;
        return (byte) Integer.parseInt(data4,
                IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
    }

    /**
     * @brief Getter method to get the value for data index 4.
     * @return byte : Value of rserve and resolution distance.
     */
    public byte getTelematicNavTbtData4() {
        String data4 =  mUnitBinaryValue;
        return (byte) Integer.parseInt(data4,
                IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
    }

    /**
     * @brief Getter method to get the value for data index 4.
     * @return byte : Value of rserve and resolution distance.
     */
    public byte getTelematicNavTbtData5() {
        String data5 = mNavRepititionPresent;
        return (byte) Integer.parseInt(data5,
                IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
    }

    /**
     * @brief Getter method to get the value for data index 4.
     * @return byte : Value of rserve and resolution distance.
     */
    public byte getTelematicNavTbtData6() {
        String data6 = mTbyTon;
        return (byte) Integer.parseInt(data6,
                IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
    }

    /**
     * @brief Getter method to get the value for data index 4.
     * @return byte : Value of rserve and resolution distance.
     */
    public byte getTelematicNavTbtData7() {
        String data7 = mTurnComp;
        return (byte) Integer.parseInt(data7,
                IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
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
     * @param pictogramId : pictogram id from app service
     * @return actual pictogram id
     * @brief Method to get actual pictogram id
     */
    public String getActualPictogramId(int pictogramId) {
        String actualPictogramId;
        try {
            actualPictogramId = Util.getInstance().getActualPictogramId(pictogramId);
        } catch (DataInitializationError e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
            actualPictogramId = "";
        }
        return actualPictogramId;
    }

    /**
     * @param unit tbt unit value
     * @return tbt unit
     * @brief Method to convert the unit by TurnByTurn
     */
    private int rectifyUnit(int unit) {
        entryLog();
        int mUnit = 0;
        try {
            mUnit = Util.getInstance().getActualTbtUnit(unit);
        } catch (DataInitializationError e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
            mUnit = 0;
        }
        exitLog();
        return mUnit;
    }
}

