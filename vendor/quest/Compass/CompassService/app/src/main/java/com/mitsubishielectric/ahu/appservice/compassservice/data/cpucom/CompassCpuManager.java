/**
 * @file      CompassCpuManager.java
 * @brief     This class Manages the interaction with the V-cpu to send and receive data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Mounika
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.compassservice.data.compass.CompassManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;

public class CompassCpuManager {

    /**
     * Instance of CompassCpuManager
     */
    private static CompassCpuManager sInstance;

    /**
     * Member Variable to hold the value of HEXA Decimal.
     */
    private static final String HEXES = "0123456789ABCDEF";

    /**
     * Instance of CompassCpuComManager
     */
    private CompassCpuComManager mCompassCpuComManager = CompassCpuComManager.getInstance();

    /**
     * Variable contains reference of CompassManager
     */
    private CompassManager mCompassManager = null;

    /**
     * Instance of CompassResponseStructure
     */
    private CompassResponseStructure mCompassResponseStructure;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of Ign status
     */
    private int mPreviousIgnStatus;

    /**
     * Listener to listen to response from CpuComService.
     */
    private ICpuComServiceListener mCpuComServiceListener = new ICpuComServiceListener.Stub() {
        @Override
        public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
            entryLog();
            mLogerInstance.debug(CompassServiceLogIds.COMPASS_COMPASSCPUMANAGER_ONRECEIVECOMMAND);
            String vehicleModel = mCompassManager.getVehicleModelName();

            switch (cpuCommand.cmd) {

                case CompassCpuCommands.CMD_COMP:
                    if (cpuCommand.subCmd == CompassCpuCommands.SUBCMD_STATUS_NOTIFICATION) {
                        mCompassResponseStructure = new CompassResponseStructure(cpuCommand.data);
                        mLogerInstance.debug(CompassServiceLogIds.COMPASS_COMPASSCPUMANAGER_ONRECEIVECOMMAND_STATUS,
                                "onReceiveCmd() Status is : "
                                        + mCompassResponseStructure.getDirectionStatus());
                        if (vehicleModel != null
                                &&  (vehicleModel.equals(CompassServiceConstants.VehicleModel.CHEROKEE)
                                || mCompassManager.isGen3Vehicle(vehicleModel)
                                || mCompassManager.isGen5Vehicle(vehicleModel))) {
                            notifyDirectionDetails(mCompassResponseStructure.getDirectionStatus(),
                                    getIntValue(mCompassResponseStructure.getDirectionRawHighStatus(),
                                            mCompassResponseStructure.getDirectionRawLowStatus()));
                        }
                    } else {
                        mLogerInstance.debug(CompassServiceLogIds
                                        .COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICELISTENER_SUBCOMMAND,
                                "Unhandled sub command");
                    }
                    break;
                case CompassCpuCommands.CMD_IGN:
                    if (cpuCommand.subCmd == CompassCpuCommands.SUBCMD_IGN_STATUS_NOTIFICATION) {
                        int ignStatus = cpuCommand.data[CompassServiceConstants.INDEX_POSITION];
                        mLogerInstance.info(CompassServiceLogIds
                                        .COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICELISTENER_IGNITION_STATUS,
                                "IgnitionStatus" + ignStatus + " " + mPreviousIgnStatus);
                        if (ignStatus == CompassServiceConstants.IgnitionStatus.IGNITION_ON
                                && mPreviousIgnStatus != ignStatus && vehicleModel != null
                                && !vehicleModel.equals(CompassServiceConstants.VehicleModel.CHEROKEE)) {
                            mCompassManager.setIgnStatus(true);
                            mCompassManager.getLocation();
                            mPreviousIgnStatus = ignStatus;
                        } else {
                            mCompassManager.setIgnStatus(false);
                            mPreviousIgnStatus = ignStatus;
                        }
                    }
                    break;
                default:
                    mLogerInstance.debug(CompassServiceLogIds.COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICELISTENER_COMMAND,
                            "Unhandled  command" + cpuCommand.cmd);
                    break;
            }

            exitLog();
        }

        /**
         * @brief Method to get Int value.
         * @param directionRawHighStatus : Data byte.
         * @param directionRawLowStatus : Data byte
         */
        private int getIntValue(byte directionRawHighStatus, byte directionRawLowStatus) {
            return (directionRawHighStatus & 0xFF) | ((directionRawLowStatus & 0xFF) << 8);
        }

        /**
         * @brief method to notify direction details to compass manager.
         */
        private void notifyDirectionDetails(int directionStatus, int directionRawStatus) {
            String currentDirection = getStringDirection(directionStatus);
            double currentDegree = mCompassManager.getDegree();
            mCompassManager.notifyDirectionDetailsForWl(currentDirection, currentDegree);
        }

        /**
         * @brief Method to get Degree for Mx in double value.
         * @return  double : Data byte array.
         */
        private double getDegreeInDouble(int degree) {
            double mxDegree = 0;
            if (degree >= 0 && degree <= 360) {
                mxDegree = degree;
            } else if (degree == 511) {
                mxDegree = CompassServiceConstants.SNA;
            } else {
                mxDegree = CompassServiceConstants.NA;
            }
            return mxDegree;
        }

        /**
         * @brief Method to get direction in string value.
         * @return  String : Direction data.
         */
        private String getStringDirection(int direction) {
            String sDirection;
            switch (direction) {
                case CompassServiceConstants.MxDirection.CMP_N:
                    sDirection = CompassServiceConstants.NORTH;
                    break;
                case CompassServiceConstants.MxDirection.CMP_N_E:
                    sDirection = CompassServiceConstants.NORTH_EAST;
                    break;
                case CompassServiceConstants.MxDirection.CMP_E:
                    sDirection = CompassServiceConstants.EAST;
                    break;
                case CompassServiceConstants.MxDirection.CMP_S_E:
                    sDirection = CompassServiceConstants.SOUTH_EAST;
                    break;
                case CompassServiceConstants.MxDirection.CMP_S:
                    sDirection = CompassServiceConstants.SOUTH;
                    break;
                case CompassServiceConstants.MxDirection.CMP_S_W:
                    sDirection = CompassServiceConstants.SOUTH_WEST;
                    break;
                case CompassServiceConstants.MxDirection.CMP_W:
                    sDirection = CompassServiceConstants.WEST;
                    break;
                case CompassServiceConstants.MxDirection.CMP_N_W:
                    sDirection = CompassServiceConstants.NORTH_WEST;
                    break;
                case CompassServiceConstants.MxDirection.CMP_SNA:
                    sDirection = CompassServiceConstants.SNA_D;
                    break;
                default:
                    sDirection = CompassServiceConstants.DEFAULT_DIR_VAL;
                    break;
            }
            return sDirection;
        }
    };

    /**
     * Member variable to store instance of Cpu Com Service Error Listener.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    private ICpuComServiceErrorListener mCpuComServiceErrorListener = new ICpuComServiceErrorListener
            .Stub() {
        @Override
        public void onError(int i, CpuCommand cpuCommand) throws RemoteException {
            mLogerInstance.debug(CompassServiceLogIds.COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICEERRORLISTENER,
                    i + "cpu error command" + cpuCommand.cmd);
        }
    };

    /**
     * @brief Constructor for CompassCpuManager.
     */
    private CompassCpuManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_SRV_FUNCTION_ID);
        mCompassManager = CompassManager.getInstance();
    }

    /**
     * @brief Method to get the instance of Compass manager class
     * @return CompassCpuManager : Object of CompassCpuManager class
     */
    public static CompassCpuManager getInstance() {
        entryLog();
        synchronized (CompassCpuManager.class) {
            if (sInstance == null) {
                sInstance = new CompassCpuManager();
            }
        }
        exitLog();
        return sInstance;
    }

    /**
     * @brief Method on cpu com service binder received
     */
    public void onCpuComServiceBinderReceived() {
        entryLog();
        List<CpuCommand> cmdList = new ArrayList<>();
        AbstractCommand cpucmd;
        cpucmd = new CompassCpuCmdNotification();
        cmdList.add(cpucmd);
        cpucmd = new IgnitionCpuCmdNotification();
        cmdList.add(cpucmd);

        mCompassCpuComManager.subscribeList(cmdList, mCpuComServiceListener);
        mCompassCpuComManager.subscribeError(mCpuComServiceErrorListener);
        //send command to start listening Compass degree status change
        // Sending the initial status request

        String vehicleModel = mCompassManager.getVehicleModelName();
        if (vehicleModel != null
                && (vehicleModel.equals(CompassServiceConstants.VehicleModel.CHEROKEE)
                || mCompassManager.isGen3Vehicle(vehicleModel)
                || mCompassManager.isGen5Vehicle(vehicleModel))) {
            mLogerInstance.info(CompassServiceLogIds.COMPASS_SRV_COMPASS_MANAGER_SEND_COMPASS_CPU_COMMAND);
            mCompassCpuComManager.sendCommand(new CompassCpuCmdRequest());
        } else {
            mCompassCpuComManager.sendCommand(new IgnitionCpuCmdRequest());
        }
        exitLog();
    }

    /**
     * @brief Method to print the cpu command.
     * @param raw : Data byte array.
     */
    public static String byteArrayToHex(byte[] raw) {
        entryLog();
        String result = "Data is Empty";
        if (raw != null) {
            final StringBuilder hex = new StringBuilder(2 * raw.length);
            for (final byte b : raw) {
                hex.append(HEXES.charAt((b & 0xF0) >> 4))
                        .append(HEXES.charAt((b & 0x0F)));
            }
            result = hex.toString();
        }
        exitLog();
        return result;
    }


}