/**
 * @file      TelematicNavigationReqData.java
 * @brief     This class is the structure for telematic navigation request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NavigationTbt.VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NavigationTbt.VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NavigationTbt.VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.ZERO_POINT_ONE_VALUE;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.ZERO_POINT_ZERO_ONE_VALUE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to hold byte data for Navigation request data.
 */
public class TelematicNavigationReqData {

    /**
     * Variable to store the value of DistanceToTurn
     */
    private byte mDistanceToTurn;

    /**
     * Variable to store the value of Direction
     */
    private byte mDirection;

    /**
     * Variable to store the value of Distance to turn
     */
    private String mDistToTurn = null;

    /**
     * Variable to store the first reserve data
     */
    private String mReserve1 = "00";

    /**
     * Variable to store the value of ResolutionDistToTurn
     */
    private String mResDistToTurn = "00";

    /**
     * Variable to store third reserve data
     */
    private String mReserve3 = "0";

    /**
     * Variable to store unit
     */
    private String mUnit = "000";

    /**
     * Variable to store fourth reserve data
     */
    private String mReserve4 = "000";

    /**
     * Variable to store last announcement
     */
    private String mLastAnnouncement = "0";

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;


    /**
     * @brief Default Constructor.
     */
    TelematicNavigationReqData(byte direction, TurnByTurnInfoMessage turnByTurnInfoMessage, boolean vehicleModel) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        if (vehicleModel && turnByTurnInfoMessage != null) {
            int distance = rectifyDistanceText(turnByTurnInfoMessage.getDistanceText());
            int resolution = rectifyResolution(turnByTurnInfoMessage.getDistanceText());
            prepareDisToTurnData(distance);
            prepareResDisToTurnData(resolution);
            this.mDirection = direction;
            preparUnitBinaryValue(rectifyUnit(turnByTurnInfoMessage.getUnit()));
            this.mLastAnnouncement = String.valueOf(turnByTurnInfoMessage.getLastAnnouncement());
        } else {
            this.mDirection = direction;
            mDistanceToTurn = 0x00;
            mResDistToTurn = "00";
            mUnit = "000";
            mLastAnnouncement = "0";
            int distance = 0;
            prepareDisToTurnData(distance);
        }
    }

    private int rectifyDistanceText(String distanceText) {
        int distance = 0;
        if (distanceText != null) {
            if (distanceText.contains(".")) {
                int index = distanceText.indexOf(".");
                int decimalPosition = index < 0 ? 0 : (distanceText.length() - index - 1);

                if (decimalPosition == VALUE_ONE) {
                    distance = (int) (Double.parseDouble(distanceText) * ZERO_POINT_ONE_VALUE);
                } else if (decimalPosition == VALUE_TWO) {
                    distance = (int) (Double.parseDouble(distanceText) * ZERO_POINT_ZERO_ONE_VALUE);
                } else {
                    distance = Integer.parseInt(distanceText);
                }
            } else {
                distance = Integer.parseInt(distanceText);
            }
        }
        return distance;
    }


    /**
     * @brief rectify Resolution
     * @param distanceText distance value
     * @return : rectify value
     */
    private int rectifyResolution(String distanceText) {
        int resolution = 0;
        if (distanceText != null) {
            if (distanceText.contains(".")) {
                int index = distanceText.indexOf(".");
                int decimalPosition = index < 0 ? 0 : (distanceText.length() - index - 1);

                if (decimalPosition == VALUE_ONE) {
                    resolution = VALUE_ONE;
                } else if (decimalPosition == VALUE_TWO) {
                    resolution = VALUE_TWO;
                } else {
                    resolution = VALUE_ZERO;
                }
            } else {
                resolution = VALUE_ZERO;
            }
        }
        return resolution;
    }

    /**
     * brief : Method to rectifyUnit
     *
     * @param unit unit
     * @return unit
     */
    private int rectifyUnit(int unit) {
        entryLog();
        int mRectifyUnit = 0;
        try {
            mRectifyUnit = Util.getInstance().getActualTbtUnit(unit);
        } catch (DataInitializationError e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
        }
        exitLog();
        return mRectifyUnit;
    }

    /**
     * @brief Method to prepare DistanceToTurn binary data.
     */
    private void prepareDisToTurnData(int distance) {
        mDistToTurn = returnBinaryValue(distance,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_DATA_SIZE);
        mLogUtility.info(IpcServiceManagerConstants.DISTANCE_TO_TURN_BINARY, mDistToTurn);
    }

    /**
     * @brief Method to prepare ResolutionDistanceToTurn binary data.
     */
    private void prepareResDisToTurnData(int resDistance) {
        mResDistToTurn = returnBinaryValue(resDistance,
                IpcServiceManagerConstants.NavigationTbt.RES_DIST_TO_TURN_DATA_SIZE);
    }

    /**
     * @brief Method to prepare unit binary value
     * @param unit value unit
     */
    private void preparUnitBinaryValue(int unit) {
        mUnit = returnBinaryValue(unit,
                IpcServiceManagerConstants.NavigationTbt.UNIT_SIZE);
    }

    /**
     * @brief Method to return binary value.
     * @param value : Value to change to binary.
     * @param requiredSize : Size required.
     * @return : Returns binary string value.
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
     * @brief Getter method to get the value of DistanceToTurn value.
     * @return byte : Value of DistanceToTurn.
     */
    public byte getDistanceToTurn1() {
        String data0 = getSubString(mDistToTurn,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA1,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA2);
        return (byte) Integer.parseInt(data0,
                IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
    }

    /**
     * @brief : Method to get distancetoTurn2 value
     * @return converted distancetoTurn value
     */
    public byte getDistanceToTurn2() {
        String data1 = getSubString(mDistToTurn,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA2,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA3);
        return (byte) Integer.parseInt(data1,
                IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
    }

    /**
     * @brief Getter method to get the value of third data byte in request array.
     * @return byte : Value of third data byte in request array.
     */
    public byte getTelematicNavData3() {
        String distToTurn = getSubString(mDistToTurn,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA3,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_DATA_SIZE);
        String data3 = distToTurn + mReserve1 + mResDistToTurn;
        return (byte) Integer.parseInt(data3,
                IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
    }

    /**
     * @brief Getter method to get the value of fifth data byte in request array.
     * @return byte : Value of fifth data byte in request array.
     */
    public byte getTelematicNavData5() {
        String data5 = mReserve3 + mUnit + mReserve4 + mLastAnnouncement;
        return (byte) Integer.parseInt(data5, 2);
    }

    /**
     * @brief Getter method to get the value of Direction value.
     * @return byte : Value of Direction.
     */
    public byte getDirection() {
        mLogUtility.debug(IpcServiceManagerConstants.COMPASS_CURRENT_PROXY_DIRECTION_DATA, mDirection);
        return mDirection;
    }

    /**
     * @brief : Method to get substring
     * @param value string value to convert
     * @param startIndex startIndex of substring
     * @param endIndex endIndex of substring
     * @return return substring
     */
    private static String getSubString(String value, int startIndex, int endIndex) {
        entryLog();
        String result = value.substring(startIndex, endIndex);
        exitLog();
        return result;
    }
}
