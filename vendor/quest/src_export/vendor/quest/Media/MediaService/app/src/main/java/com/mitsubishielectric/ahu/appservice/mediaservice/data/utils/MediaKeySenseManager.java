/**
 * @file      KeySenseManager.java
 * @brief     KeySenseManager is common gateway between all Key Sense related functionality.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.CpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.VCpuCommands;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class MediaKeySenseManager {

    /**
     * String constant to denote "MediaKeySenseManager"
     */
    public static final String TAG = "MediaKeySenseManager";

    /**
     * Member variable for keeping the instance of MediaSettingsManager
     */
    private static MediaKeySenseManager sInstance;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the singleton instance of MediaAudioManager
     */
    private MediaAudioManager mMediaAudioManager = MediaAudioManager.getInstance();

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
    private MediaCpuComManager mMediaCpuComManager;

    /**
     *  Member variable for keeping the listener object of CpuComServiceListener
     */
    private CpuComServiceListener mCpuComServiceListener;

    /**
     * Instance of KsdListener for notify the eRestriction state changed
     */
    private MediaKeySenseManager.IKsListener mIksListener;

    /**
     * Variable to store the registered status of volume listeners.
     */
    private boolean mIsRegisterExtendedVolumeListener = false;

    /**
     *  Member variable to store instance of Cpu Com Service Listener.
     */
    private CpuComServiceListener.ICpuComServiceListener mIcpuComServiceListener
            = new CpuComServiceListener.ICpuComServiceListener() {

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
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_KEY_SNS_MNGR_ICPU_SRV_LSNR_STUB_CPU_COM,
                                new Integer[]{cmd, subCmd, data1, data2});
                        if (mIksListener != null) {
                            if (cmd == VCpuCommands.CMD_AUX) {
                                if (subCmd == VCpuCommands.SUBCMD_CAN_MUTE_GET_RESPONSE) {
                                    mIksListener.notifyKeySenseEntertainmentMuteStatus(data2, false);
                                } else if (subCmd == VCpuCommands.SUBCMD_CAN_MUTE_CHANGE_NOTIFICATION) {
                                    if (data1 == Constants.CanMuteStateChangeType.KEY_SENSE_ENTERTAINMENT_MUTE) {
                                        mIksListener.notifyKeySenseEntertainmentMuteStatus(data2, true);
                                    } else {
                                        TraceLog.log(Log.INFO, TAG, "CanMuteStateChangeType.FLEET_VEHICLE_MUTE");
                                    }
                                } else {
                                    TraceLog.log(Log.WARN, TAG, "onReceiveCmd subcommand is invalid");
                                }
                            } else {
                                TraceLog.log(Log.WARN, TAG, "onReceiveCmd command is invalid");
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mSourceNotifications Null");
                        }
                    }
                    TraceLog.exitLog();
                }
            };

    /**
     * Member variable for keeping volume extended state listeners.
     */
    private AudioModeManager.OnVolumeExtendedStateListener mOnVolumeExtendedStateListener
            = new AudioModeManager.OnVolumeExtendedStateListener() {
                /**
                 * @brief Method to notify volume
                 * @param volumeGroup : volume group
                 * @param volumeLevel : volume level
                 * @param reason : user change
                 */
                @Override
                public void onVolumeStateChanged(int volumeGroup, int volumeLevel, int reason, int volumeLimitStatus) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_KEY_SNS_MNGR_VOL_EX_STAT_LISNR,
                            new Integer[]{volumeGroup, volumeLevel, reason, volumeLimitStatus});
                    if (mIksListener != null && volumeGroup == AudioModeManager.VOLUME_GROUP_ENTERTAINMENT) {
                        mIksListener.notifyKeySenseVolumeLimitStatus(volumeLimitStatus, volumeLevel);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mSourceNotifications Null");
                    }
                }
            };

    /**
     * @brief private constructor for initialization.
     */
    private MediaKeySenseManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief  Method to return object for singleton class
     * @return Class object
     */
    public static synchronized MediaKeySenseManager getKeySenseManagerInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaKeySenseManager();
        }
        TraceLog.exitLog();
        return  sInstance;
    }

    /**
     * @brief Initialize the class if key sense feature is available.
     * @param ksListener : callback for mute and volume limit status change in driver distraction
     */
    public void init(IKsListener ksListener) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_KEY_SNS_MNGR_INIT, mIsRegisterExtendedVolumeListener);
        if (!mIsRegisterExtendedVolumeListener) {
            mIksListener = ksListener;
            mMediaAudioManager.registerVolumeExtendedStateLister(mOnVolumeExtendedStateListener);
            mLogUtility.info(MediaServiceLogIds.MEDIA_KEY_SNS_MNGR_VOL_REG_LSNR);
            mIsRegisterExtendedVolumeListener = true;
        }
        //Create and register CpuComService Callback listener once.
        if (mCpuComServiceListener == null) {
            mCpuComServiceListener = new CpuComServiceListener();
            mCpuComServiceListener.register(mIcpuComServiceListener);
        }

        //Create command once to be send to VCPU for CAN mute state Detection Info.
        if (mCanMuteChangeNotification == null) {
            mCanMuteChangeNotification = new CpuCommand();
            mCanMuteChangeNotification.cmd = VCpuCommands.CMD_AUX;
            mCanMuteChangeNotification.subCmd = VCpuCommands.SUBCMD_CAN_MUTE_CHANGE_NOTIFICATION;
        }

        //Create command once to be send to VCPU for CAN mute state Detection Info response.
        if (mCanMuteGettingResponse == null) {
            mCanMuteGettingResponse = new CpuCommand();
            mCanMuteGettingResponse.cmd = VCpuCommands.CMD_AUX;
            mCanMuteGettingResponse.subCmd = VCpuCommands.SUBCMD_CAN_MUTE_GET_RESPONSE;
        }

        //Subscribe callbacks always when init service
        mMediaCpuComManager = MediaCpuComManager.getInstance();
        mMediaCpuComManager.subscribe(mCanMuteChangeNotification, mCpuComServiceListener);
        mMediaCpuComManager.subscribe(mCanMuteGettingResponse, mCpuComServiceListener);

        //Create command once to be send to VCPU for CAN mute state Detection Info request.
        if (mCanMuteGettingRequest == null) {
            mCanMuteGettingRequest = new CpuCommand();
            mCanMuteGettingRequest.cmd = VCpuCommands.CMD_AUX;
            mCanMuteGettingRequest.subCmd = VCpuCommands.SUBCMD_CAN_MUTE_GET_REQ;
        }

        //Send connection request always when init service
        mMediaCpuComManager.sendCmd(mCanMuteGettingRequest);
        TraceLog.exitLog();
    }

    /**
     * @brief unsubscribe all subscribed listeners.
     */
    public void unRegisterListeners() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_KEY_SNS_MNGR_VOL_UNREG_LSNR, mIsRegisterExtendedVolumeListener);
        if (mIsRegisterExtendedVolumeListener) {
            mMediaAudioManager.unregisterVolumeExtendedStateLister(mOnVolumeExtendedStateListener);
            mIsRegisterExtendedVolumeListener = false;
        }

        //unregister from inter-CPU communication which is responsible for CAN mute state detection.
        if (mCpuComServiceListener != null) {
            if (mCanMuteChangeNotification != null) {
                mMediaCpuComManager.unSubscribe(mCanMuteChangeNotification, mCpuComServiceListener);
            }
            if (mCanMuteGettingResponse != null) {
                mMediaCpuComManager.unSubscribe(mCanMuteGettingResponse, mCpuComServiceListener);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * Listener interface to be implemented for onState change notifications
     */
    public interface IKsListener {

        /**
         * Notify Notify that the KeySense Entertainmen tMute status have changed.
         * @param muteStatus : keysense mute status
         */
        void notifyKeySenseEntertainmentMuteStatus(int muteStatus, boolean isSbrNotified);

        /**
         * Notify the KeySense Volume Limit Status.
         * @param volumeLimitStatus : volume limit value
         * @param volumeLevel : volume level value
         */
        void notifyKeySenseVolumeLimitStatus(int volumeLimitStatus, int volumeLevel);

    }


}
