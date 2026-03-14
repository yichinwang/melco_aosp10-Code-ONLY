/**
 * @file       SiriusxmCpuComManager.java
 * @brief      AudioPlayerServiceListener class interacts with SiriusxmCpuComManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhinand P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;

public class SiriusxmCpuComManager {

    /**
     * Constant for the command SXM tuner power control.
     */
    private static final int POWER_CMD = 0x22;

    /**
     * Constant for the sub-command SXM tuner power control request.
     */
    private static final int POWER_SUB_CMD_REQ = 0x30;

    /**
     * Constant for the sub-command SXM tuner power control reply.
     */
    private static final int POWER_SUB_CMD_RES = 0xB0;

    /**
     * Member variable to hold the static instance of SiriusxmCpuComManager.
     */
    private static SiriusxmCpuComManager sInstance;

    /**
     * Member variable for keeping the instance of CpuComManager.
     */
    private CpuComManager mCpuComManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of handler.
     */
    private Handler mHandler;

    /**
     * Variable that keeps the command information to be send to VCPU for CAN mute change notification.
     */
    private CpuCommand mCanMuteChangeNotification;

    /**
     * Variable that keeps the command information to be send to VCPU for CAN mute getting Response.
     */
    private CpuCommand mCanMuteGettingResponse;

    /**
     * Variable that keeps the command information to be send to VCPU for CAN mute getting  Request.
     */
    private CpuCommand mCanMuteGettingRequest;

    /**
     * Member variable for keeping the instance of runnable.
     */
    private Runnable mRun;

    /**
     * Member variable for keeping the instance of runnable.
     */
    private long mToken;

    /**
     * Member variable for keeping the antenna short notified or not.
     */
    private boolean mIsShortNotified;

    /**
     * Member variable for keeping KeySense Entertainment Mute Status.
     */
    private int mKeySenseEntertainmentMuteStatus = SiriusxmConstants.MuteState.OFF;

    /**
     *  Member variable to store instance of Cpu Com Service Listener.
     */
    private ICpuComServiceListener mCpuComServiceListener = new ICpuComServiceListener.Stub() {

        /**
         * @brief Callback from CpuComService
         * @param cpuCommand : cpu com command
         */
        @Override
        public void onReceiveCmd(CpuCommand cpuCommand) {
            TraceLog.entryLog();
            if (cpuCommand != null) {
                int cmd = cpuCommand.cmd;
                int subCmd = cpuCommand.subCmd;
                int data = (int) cpuCommand.data[0];
                int data2 = (int) cpuCommand.data[1];
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "cmd :" + cmd + " subCmd :"
                        + subCmd + " data :" + data);
                mLogUtility.info(SiriusServiceLogIds.SXM_CPUCOM_RECEIVECMD, "cmd: " + cpuCommand.cmd
                        + "subcmd: " + cpuCommand.subCmd + "data: " + Arrays.toString(cpuCommand.data));
                if (cmd == POWER_CMD && subCmd == POWER_SUB_CMD_RES) {
                    if (data == SiriusxmConstants.ZERO_VALUE) {
                        //Success
                        SiriusxmServiceManager.getInstance().getEngModeNotifications()
                                .onNotifyUartConnectionEnabled(false);
                    } else {
                        //Failed
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Failed :");
                    }
                    unSubscribe(getPowerResponseCmd(), mCpuComServiceListener);
                } else if (cmd == SiriusxmConstants.CMD_SIRIUS
                        && (subCmd == SiriusxmConstants.SUBCMD_CAN_MUTE_CHANGE_NOTIFICATION
                        || subCmd == SiriusxmConstants.SUBCMD_CAN_MUTE_GET_RESPONSE)) {
                    mLogUtility.info(SiriusServiceLogIds.SXM_CPU_COM_MANAGER_ON_RECEIVE_CMD, data);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Sxm onReceiveCmd" + data);
                    if (data == SiriusxmConstants.CanMuteStateChangeType.KEY_SENSE_ENTERTAINMENT_MUTE) {
                        mKeySenseEntertainmentMuteStatus = data2;
                    } else {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "CanMuteStateChangeType.FLEET_VEHICLE_MUTE");
                    }
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "unhandled Cpucommand");
                }
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "cpuCommand null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "onReceiveCmd cpuCommand null");
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Default constructor
     */
    private SiriusxmCpuComManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief Initialize the class if key sense feature is available.
     */
    public void initKeySenseCmd() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_CPU_COM_MANAGER_INIT_KEY_SENSE);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, " SiriusCPU com manager init key sense");
        // Create command once to be send to VCPU for CAN mute state Detection Info.
        if (mCanMuteChangeNotification == null) {
            mCanMuteChangeNotification = new CpuCommand();
            mCanMuteChangeNotification.cmd = SiriusxmConstants.CMD_SIRIUS;
            mCanMuteChangeNotification.subCmd = SiriusxmConstants.SUBCMD_CAN_MUTE_CHANGE_NOTIFICATION;
        }
        // Create command once to be send to VCPU for CAN mute state Detection Info response.
        if (mCanMuteGettingResponse == null) {
            mCanMuteGettingResponse = new CpuCommand();
            mCanMuteGettingResponse.cmd = SiriusxmConstants.CMD_SIRIUS;
            mCanMuteGettingResponse.subCmd = SiriusxmConstants.SUBCMD_CAN_MUTE_GET_RESPONSE;
        }
        // Subscribe callbacks always when init service
        subscribe(mCanMuteChangeNotification, mCpuComServiceListener);
        subscribe(mCanMuteGettingResponse, mCpuComServiceListener);
        // Create command once to be send to VCPU for CAN mute state Detection Info request.
        if (mCanMuteGettingRequest == null) {
            mCanMuteGettingRequest = new CpuCommand();
            mCanMuteGettingRequest.cmd = SiriusxmConstants.CMD_SIRIUS;
            mCanMuteGettingRequest.subCmd = SiriusxmConstants.SUBCMD_CAN_MUTE_GET_REQ;
        }
        // Send connection request always when init service
        sendCmd(mCanMuteGettingRequest);
        TraceLog.exitLog();
    }

    /**
     * @brief unsubscribe all subscribed listeners for CPU com.
     */
    public void unRegisterListeners() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_CPU_COM_MANAGER_INIT_KEY_SENSE_UNREGISTER_LISTENER);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, " SiriusCPU com manager init key sense unregister listener");
        // unregister from inter-CPU communication which is responsible for CAN mute state detection.
        if (mCpuComServiceListener != null) {
            if (mCanMuteChangeNotification != null) {
                unSubscribe(mCanMuteChangeNotification, mCpuComServiceListener);
            }
            if (mCanMuteGettingResponse != null) {
                unSubscribe(mCanMuteGettingResponse, mCpuComServiceListener);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to get KeySense Entertainment Mute Status.
     * @return int : keySense mute status
     */
    public int getKeySenseEntertainmentMuteStatus() {
        TraceLog.entryLog();
        int status = SiriusxmConstants.MuteState.OFF;
        if (SiriusxmCommonInfo.getInstance().getVehicleModelString().equals(SiriusxmConstants.VEHICLE_MODEL_RU)) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Vehicle model RU");
            if (mKeySenseEntertainmentMuteStatus == SiriusxmConstants.MuteState.ON) {
                status = SiriusxmConstants.MuteState.ON;
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getJudgementState is invalid");
            }
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get static instance of SiriusxmCpuComManager.
     * @return MediaConfigManager : Instance of SiriusxmCpuComManager.
     */
    public static synchronized SiriusxmCpuComManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new SiriusxmCpuComManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize Media Cpu Com Manager
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        IBinder cpuComServiceBinder = extSrvManager.getService(Const.CPU_COM_SERVICE);
        if (cpuComServiceBinder != null) {
            CpuComManager.setBinder(cpuComServiceBinder);
            mCpuComManager = CpuComManager.getInstance();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "cpuComServiceBinder");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe cpu com service events
     * @param cpuCommand : cpu Command
     * @param cpuComServiceListener : cpu com service listener
     */
    public void subscribe(CpuCommand cpuCommand, ICpuComServiceListener cpuComServiceListener) {
        TraceLog.entryLog();
        if (mCpuComManager != null && cpuComServiceListener != null) {
            mCpuComManager.subscribeCB(cpuCommand, cpuComServiceListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send cpu com service requests
     * @param cpuCommand : cpu Command
     */
    private void sendCmd(CpuCommand cpuCommand) {
        TraceLog.entryLog();
        if (mCpuComManager != null) {
            mCpuComManager.sendCmd(cpuCommand);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "sendCmd : DONE");
            mLogUtility.info(SiriusServiceLogIds.SXM_CPUCOM_SENDCMD, cpuCommand.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe cpu com service events
     * @param cpuCommand : cpu Command
     * @param cpuComServiceListener : cpu com service listener
     */
    public void unSubscribe(CpuCommand cpuCommand, ICpuComServiceListener cpuComServiceListener) {
        TraceLog.entryLog();
        // unregistering from inter-CPU communication which is responsible for AUX detection.
        if (mCpuComManager != null && cpuComServiceListener != null) {
            mCpuComManager.unsubscribeCB(cpuCommand, cpuComServiceListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start timer according to antenna state or send command
     * @param antennaState : antenna state
     */
    public void statusConvertion(int antennaState) {
        TraceLog.entryLog();
        mToken = System.currentTimeMillis();
        String message = "Antenna State: " + antennaState + ", mIsShortNotified: " + mIsShortNotified;
        mLogUtility.info(SiriusServiceLogIds.SXM_CPUCOM_STATUSCONV, message);
        if (!mIsShortNotified) {
            if (antennaState == SiriusxmConstants.SXM_ANTENNA_STATE_CONNECT
                    || antennaState == SiriusxmConstants.SXM_ANTENNA_STATE_OPEN) {
                stopTimer();
                sendCmd(getAntennaStateCmd(antennaState));
            } else if (antennaState == SiriusxmConstants.SXM_ANTENNA_STATE_SHORT) {
                startTimer(antennaState);
            } else {
                mLogUtility.info(SiriusServiceLogIds.SXM_CPUCOM_ANTENNA_STATE,
                        "not expected Antenna State : " + antennaState);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send command to power On VCPU.
     */
    public void powerOnSxmTuner() {
        TraceLog.entryLog();
        subscribe(getPowerResponseCmd(), mCpuComServiceListener);
        sendCmd(getPowerRequestCmd());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert antenna state to CpuCommand
     * @param antennaState : antenna state
     * @return cpuCommand : CpuCommand object
     */
    private CpuCommand getAntennaStateCmd(int antennaState) {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = SiriusxmConstants.CMD;
        cpuCommand.subCmd = SiriusxmConstants.SUBCMD;
        cpuCommand.data = new byte[]{(byte) antennaState};
        return cpuCommand;
    }

    /**
     * @brief Method to convert power state request to CpuCommand (for UART).
     * @return cpuCommand : CpuCommand object
     */
    private CpuCommand getPowerRequestCmd() {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = POWER_CMD;
        cpuCommand.subCmd = POWER_SUB_CMD_REQ;
        cpuCommand.data = new byte[]{SiriusxmConstants.ONE_VALUE};
        mLogUtility.info(SiriusServiceLogIds.SXM_CPUCOM_POWERREQCMD, "cmd: " + cpuCommand.cmd
                + "subcmd: " + cpuCommand.subCmd + "data: " + Arrays.toString(cpuCommand.data));
        return cpuCommand;
    }

    /**
     * @brief Method to convert power state response to CpuCommand (for UART).
     * @return cpuCommand : CpuCommand object
     */
    private CpuCommand getPowerResponseCmd() {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = POWER_CMD;
        cpuCommand.subCmd = POWER_SUB_CMD_RES;
        return cpuCommand;
    }

    /**
     * @brief Method to start timer and send information to cpu com service after 5000ms.
     * @param antennaState : antenna state
     */
    public void startTimer(int antennaState) {
        TraceLog.entryLog();
        mHandler = new Handler(Looper.getMainLooper());
        mRun = new Runnable() {
            final long mCurrentToken = mToken;

            @Override
            public void run() {
                if (mCurrentToken == mToken) {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onFinish : ");
                    sendCmd(getAntennaStateCmd(antennaState));
                    setIsShortNotified(true);
                }
            }
        };
        mHandler.postDelayed(mRun, SiriusxmConstants.SXM_ANTENNA_STATE_CPU_COM_DELAY);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "startTimer : ");
        mLogUtility.info(SiriusServiceLogIds.SXM_CPUCOM_START_TIMER);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel countdown timer.
     */
    public void stopTimer() {
        TraceLog.entryLog();
        if (mHandler != null && mRun != null) {
            mHandler.removeCallbacks(mRun);
            mHandler = null;
            mLogUtility.info(SiriusServiceLogIds.SXM_CPUCOM_STOP_TIMER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set is antenna short notified or not.
     * @param isShortNotified : Boolean value antenna short notified or not.
     */
    public void setIsShortNotified(boolean isShortNotified) {
        // CACDF-64767 "SIR_FTM_CNT" does not keep "L" until Ignition changes OFF
        mIsShortNotified = isShortNotified;
    }
}