/**
 * @file      TelematicNavigationTbtReqData.java
 * @brief     This class is the structure for telematic navigation TurnByTurn request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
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
 * @brief Class to hold byte data for Navigation TurnByTurn request data.
 */
public class TelematicNavigationTbtReqData {


    /**
     * Variable to store binary value for ResDisToTurn
     */
    private String mDistToTurnBinaryValue = null;

    /**
     * Variable to store binary value for ResDisToTurn
     */
    private String mResDistToTurn = null;

    /**
     * Variable to store binary value for pictogramId
     */
    private String mPictoGramIdBinaryValue = null;

    /**
     * Variable to store binary value for LastAnnouncement
     */
    private String mLastAnnouncement =  null;

    /**
     * Variable to store binary value for Unit
     */
    private String mUnitBinaryValue = null;

    /**
     * Variable to store the first reserve data
     */
    private String mReserve1 = "00";

    /**
     * Variable to store third reserve data
     */
    private String mReserve3 = "0";

    /**
     * Variable to store fourth reserve data
     */
    private String mReserve4 = "000";

    /**
     * Variable to store return value
     */
    private Integer mRetValue = 0;

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility =
            LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);

    /**
     * @brief Default Constructor.
     * @param turnByTurnInfoMessage turn by turn information details
     */
    TelematicNavigationTbtReqData(TurnByTurnInfoMessage turnByTurnInfoMessage) {
        int distance = rectifyDistanceText(turnByTurnInfoMessage.getDistanceText());
        int resolution = rectifyResolution(turnByTurnInfoMessage.getDistanceText());
        prepareDisToTurnData(distance);
        prepareResDisToTurnData(resolution);
        preparePictogramId(getActualPictogramId(turnByTurnInfoMessage.getPictogramId()));
        preparUnitBinaryValue(rectifyUnit(turnByTurnInfoMessage.getUnit()));
        this.mLastAnnouncement = String.valueOf(turnByTurnInfoMessage.getLastAnnouncement());
    }

    /**
     * @brief Method to prepare DistanceToTurn binary data.
     */
    private void prepareDisToTurnData(int distance) {
        mDistToTurnBinaryValue = returnBinaryValue(distance,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_DATA_SIZE);
    }

    /**
     * @brief Method to prepare ResolutionDistanceToTurn binary data.
     */
    private void prepareResDisToTurnData(int resDistance) {
        mResDistToTurn = returnBinaryValue(resDistance,
                IpcServiceManagerConstants.NavigationTbt.RES_DIST_TO_TURN_DATA_SIZE);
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
                IpcServiceManagerConstants.NavigationTbt.UNIT_SIZE);
    }

    /**
     * @brief rectify DistanceText
     * @param distanceText distance value
     * @return : rectify value
     */
    private int rectifyDistanceText(String distanceText) {
        int distance = 0;
        if (distanceText != null && !distanceText.isEmpty()) {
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
        mRetValue = 0;
        String data0 = getSubString(mDistToTurnBinaryValue,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA1,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA2);
        if (data0 != null) {
            try {
                mRetValue = Integer.parseInt(data0,
                        IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
            } catch (NullPointerException exception) {
                mLogUtility.info(IpcServiceManagerConstants.EXCEPTION_TBT_DATA_VALUE,
                        "data1 : " + data0);
            }
        }
        return mRetValue.byteValue();
    }

    /**
     * @brief Getter method to get the value of DistanceToTurn value for data index 1.
     * @return byte : Value of DistanceToTurn.
     */
    public byte getDistToTurnBinaryValuData2() {
        mRetValue = 0;
        String data1 = getSubString(mDistToTurnBinaryValue,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA2,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA3);
        if (data1 != null) {
            try {
                mRetValue = Integer.parseInt(data1,
                        IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
            } catch (NullPointerException exception) {
                mLogUtility.info(IpcServiceManagerConstants.EXCEPTION_TBT_DATA_VALUE,
                        "data2 : " + data1);
            }
        }
        return mRetValue.byteValue();
    }

    /**
     * @brief Getter method to get the value for data index 2.
     * @return byte : Value of DistanceToTurn, rserve and resolution distance.
     */
    public byte getTelematicNavTbtData3() {
        mRetValue = 0;
        String distToTurn = getSubString(mDistToTurnBinaryValue,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_START_INDEX_DATA3,
                IpcServiceManagerConstants.NavigationTbt.DIST_TO_TURN_DATA_SIZE);
        String data3 = distToTurn + mReserve1 + mResDistToTurn;
        if (data3 != null) {
            try {
                mRetValue = Integer.parseInt(data3,
                        IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
            } catch (NullPointerException exception) {
                mLogUtility.info(IpcServiceManagerConstants.EXCEPTION_TBT_DATA_VALUE,
                        "data3 : " + data3);
            }
        }
        return mRetValue.byteValue();
    }

    /**
     * @brief Getter method to get the value for data index 3.
     * @return byte : Value of rserve and pictoGramId.
     */
    public byte getTelematicNavTbtData4() {
        mRetValue = 0;
        String data4 = mReserve3 + mPictoGramIdBinaryValue;
        if (data4 != null) {
            try {
                mRetValue = Integer.parseInt(data4,
                        IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
            } catch (NullPointerException exception) {
                mLogUtility.info(IpcServiceManagerConstants.EXCEPTION_TBT_DATA_VALUE,
                        "data4 : " + data4);
            }
        }
        return mRetValue.byteValue();
    }

    /**
     * @brief Getter method to get the value for data index 4.
     * @return byte : Value of rserve and resolution distance.
     */
    public byte getTelematicNavTbtData5() {
        mRetValue = 0;
        String data4 = mReserve3 + mUnitBinaryValue + mReserve4 + mLastAnnouncement;
        if (data4 != null) {
            try {
                mRetValue = Integer.parseInt(data4,
                        IpcServiceManagerConstants.NavigationTbt.BINARY_RADIX_INDEX);
            } catch (NullPointerException exception) {
                mLogUtility.info(IpcServiceManagerConstants.EXCEPTION_TBT_DATA_VALUE,
                        "data5 : " + data4);
            }
        }
        return mRetValue.byteValue();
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

