/**
 * @file      KeySenseServiceManager.java
 * @brief     KeySenseServiceManager is common gateway between all Key Sense related functionality.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Althaf Ahammed
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class KeySenseServiceManager {


    /**
     * String constant to denote "MediaKeySenseManager"
     */
    public static final String TAG = "RadioKeySenseManager";

    /**
     * Member variable for keeping the instance of MediaSettingsManager
     */
    private static KeySenseServiceManager sInstance;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility;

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
     * Variable that keeps the instance of MediaCpuComManager.
     */
    private RadioCpuComManager mRadioCpuComManager;

    /**
     *  Member variable for keeping the listener object of CpuComServiceListener
     */
    private CpuComServiceListener mCpuComServiceListener;

    /**
     * Member variable for keeping instance of ISourceNotifications.
     */
    private ISourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping KeySense Entertainment Mute Status.
     */
    private int mKeySenseEntertainmentMuteStatus = Constants.MuteState.OFF;


    /**
     *  Member variable to store instance of Cpu Com Service Listener.
     */
    private CpuComServiceListener.ICpuComServiceListener mIcpuComServiceListener = new CpuComServiceListener
            .ICpuComServiceListener() {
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
                int data1 = (int) cpuCommand.data[0];
                int data2 = (int) cpuCommand.data[1];
                TraceLog.log(Log.INFO, TAG, "cmd :" + cmd + " subCmd :" + subCmd
                        + " data1 :" + data1 + " data2 :" + data2);
                mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_KEY_SNS_MNGR_ICPU_SRV_LSNR_STUB_CPU_COM,
                        new Integer[]{cmd, subCmd, data1, data2});
                if (mSourceNotifications != null) {
                    if (cmd == VCpuCommands.CMD_RADIO && (subCmd == VCpuCommands.SUBCMD_CAN_MUTE_CHANGE_NOTIFICATION
                            || subCmd == VCpuCommands.SUBCMD_CAN_MUTE_GET_RESPONSE)) {
                        if (data1 == Constants.CanMuteStateChangeType.KEY_SENSE_ENTERTAINMENT_MUTE) {
                            mKeySenseEntertainmentMuteStatus = data2;
                        } else {
                            TraceLog.log(Log.INFO, TAG, "CanMuteStateChangeType.FLEET_VEHICLE_MUTE");
                        }
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mSourceNotifications Null");
                    }
                }

            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief private constructor for initialization.
     */
    private KeySenseServiceManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
    }

    /**
     * @brief  Method to return object for singleton class
     * @return Class object
     */
    public static synchronized KeySenseServiceManager getKeySenseManagerInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new KeySenseServiceManager();
        }
        TraceLog.exitLog();
        return  sInstance;
    }

    /**
     * @brief Initialize the class if key sense feature is available.
     * @param sourceNotifications : object of ISourceNotifications.
     */
    public void init(ISourceNotifications sourceNotifications) {
        mSourceNotifications = sourceNotifications;
        mLogUtility.info(RadioServiceDabLogIds.RADIO_KEY_SNS_MNGR_INIT);
        //Create and register CpuComService Callback listener once.
        if (mCpuComServiceListener == null) {
            mCpuComServiceListener = new CpuComServiceListener();
            mCpuComServiceListener.register(mIcpuComServiceListener);
        }
        //Create command once to be send to VCPU for CAN mute state Detection Info.
        if (mCanMuteChangeNotification == null) {
            mCanMuteChangeNotification = new CpuCommand();
            mCanMuteChangeNotification.cmd = VCpuCommands.CMD_RADIO;
            mCanMuteChangeNotification.subCmd = VCpuCommands.SUBCMD_CAN_MUTE_CHANGE_NOTIFICATION;
        }
        //Create command once to be send to VCPU for CAN mute state Detection Info response.
        if (mCanMuteGettingResponse == null) {
            mCanMuteGettingResponse = new CpuCommand();
            mCanMuteGettingResponse.cmd = VCpuCommands.CMD_RADIO;
            mCanMuteGettingResponse.subCmd = VCpuCommands.SUBCMD_CAN_MUTE_GET_RESPONSE;
        }
        //Subscribe callbacks always when init service
        mRadioCpuComManager = RadioCpuComManager.getInstance();
        mRadioCpuComManager.subscribe(mCanMuteChangeNotification, mCpuComServiceListener);
        mRadioCpuComManager.subscribe(mCanMuteGettingResponse, mCpuComServiceListener);
        //Create command once to be send to VCPU for CAN mute state Detection Info request.
        if (mCanMuteGettingRequest == null) {
            mCanMuteGettingRequest = new CpuCommand();
            mCanMuteGettingRequest.cmd = VCpuCommands.CMD_RADIO;
            mCanMuteGettingRequest.subCmd = VCpuCommands.SUBCMD_CAN_MUTE_GET_REQ;
        }
        //Send connection request always when init service
        mRadioCpuComManager.sendCmd(mCanMuteGettingRequest);
    }

    /**
     * @brief unsubscribe all subscribed listeners.
     */
    public void unRegisterListeners() {
        mLogUtility.info(RadioServiceDabLogIds.RADIO_KEY_SNS_MNGR_VOL_UNREG_LSNR);
        //unregister from inter-CPU communication which is responsible for CAN mute state detection.
        if (mCpuComServiceListener != null) {
            if (mCanMuteChangeNotification != null) {
                mRadioCpuComManager.unSubscribe(mCanMuteChangeNotification, mCpuComServiceListener);
            }
            if (mCanMuteGettingResponse != null) {
                mRadioCpuComManager.unSubscribe(mCanMuteGettingResponse, mCpuComServiceListener);
            }
        }
    }


    /**
     * @brief method to get KeySense Entertainment Mute Status.
     * @return int : keySense mute status
     */
    public int getKeySenseEntertainmentMuteStatus() {
        TraceLog.entryLog();
        int status = Constants.MuteState.OFF;
        if (RadioCommonInfo.getInstance().getVehicleModelString().equals(Constants.VehicleModelString.RU)) {
            mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_MGR_KEY_SENSE_STATUS, mKeySenseEntertainmentMuteStatus);
            if (mKeySenseEntertainmentMuteStatus == Constants.MuteState.ON) {
                status = Constants.MuteState.ON;
            } else {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "getJudgementState is invalid");
            }
        }
        TraceLog.exitLog();
        return status;
    }
}
