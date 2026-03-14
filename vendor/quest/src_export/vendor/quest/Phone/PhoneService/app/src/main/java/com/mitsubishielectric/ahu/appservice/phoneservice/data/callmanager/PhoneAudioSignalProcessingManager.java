/**
 * @file        PhoneAudioSignalProcessingManager.java
 * @brief       This class is used to manage the audio signal processing.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief  This class is used to manage the audio signal processing.
 */
public class PhoneAudioSignalProcessingManager {

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_MIC_STATUS = "Mic status :";

    /**
     * Instance of PhoneAudioSignalProcessingManager.
     */
    private  static PhoneAudioSignalProcessingManager sPhoneAudioSignalProcessingManager;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     *  Instance of AudioSignalProcessingService.
     */
    private AudioSignalProcessingService mAudioSignalProcessingService;


    /**
     * Callback for mic mute state change,
     */
    private MicMuteEventListener mMicMuteEventListener;

    /**
     * Value for mic mute status
     */
    private Boolean mMicMuteStatus = null;

    /**
     * Interface of mic mute state change.
     */
    private IMicMuteStateChangeInterface mMicMuteStateChangeInterface;

    /**
     *  @brief Constructor for the class
     */
    private PhoneAudioSignalProcessingManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mAudioSignalProcessingService = AudioSignalProcessingService.getInstance();
        mMicMuteEventListener = new MicMuteEventListener();
        mAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteEventListener);
    }

    /**
     * @breif To get instance of PhoneAudioSignalProcessingManager.
     * @return PhoneAudioSignalProcessingManager : PhoneAudioSignalProcessingManager instance.
     */
    public static synchronized PhoneAudioSignalProcessingManager getInstance() {
        return sPhoneAudioSignalProcessingManager;
    }

    /**
     * @breif To get instance of PhoneAudioSignalProcessingManager.
     * @return PhoneAudioSignalProcessingManager : PhoneAudioSignalProcessingManager instance.
     */
    public static synchronized PhoneAudioSignalProcessingManager createInstance() {
        if (sPhoneAudioSignalProcessingManager == null) {
            sPhoneAudioSignalProcessingManager = new PhoneAudioSignalProcessingManager();
        }
        return sPhoneAudioSignalProcessingManager;
    }

    /**
     * @breif Method to set the mic ON or OFF
     * @param micMuteStatus : boolean to set ON or OFF.
     */
    public void setMicMute(boolean micMuteStatus) {
        TraceLog.exitLog();
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MIC_STATUS_SET, micMuteStatus,
                "Mic status set to : " +  micMuteStatus);
        TraceLog.log(Log.INFO, PhoneConstants.TAG, "Mic status set to : " +  micMuteStatus);
        if (mAudioSignalProcessingService != null) {
            mAudioSignalProcessingService.setMicMute(micMuteStatus);
        } else {
            TraceLog.log(Log.WARN, PhoneConstants.TAG,
                    "mAudioSignalProcessingService null");
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set the mic ON or OFF
     */
    public void setMuteStatus() {
        TraceLog.exitLog();
        mMicMuteStateChangeInterface.onMicMuteStateChanged(PhoneServiceConstants.MUTE_FALSE);
        mMicMuteStatus = false;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PASPM setMuteStatus False");
        mLogerInstance.info(PhoneServiceLogIds.CSM_PASPM_SET_MUTE_STATUS_FALSE);
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        phoneAudioManager.setMicMuteStatus(PhoneServiceConstants.MUTE_FALSE);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get current  mic status of the system.
     * @return boolean : if mute is on return true.
     */
    public boolean getMicMute() {
        TraceLog.entryLog();
        if (mAudioSignalProcessingService != null && mMicMuteStatus == null) {
            mMicMuteStatus = mAudioSignalProcessingService.getMicMute();
        }
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MIC_STATUS, mMicMuteStatus,
                LOG_MIC_STATUS +  mMicMuteStatus);
        TraceLog.log(Log.INFO, PhoneConstants.TAG, LOG_MIC_STATUS +  mMicMuteStatus);
        TraceLog.exitLog();
        boolean muteStatus = (mMicMuteStatus != null) ? mMicMuteStatus : false;
        return muteStatus;
    }

    /**
     * @breif Method to get current MicMute status value inside PhoneService.
     * @return boolean : if mute is on return true.
     */
    public boolean getMuteStatus() {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MIC_STATUS, mMicMuteStatus,
                LOG_MIC_STATUS + mMicMuteStatus);
        TraceLog.log(Log.INFO, PhoneConstants.TAG, LOG_MIC_STATUS + mMicMuteStatus);
        TraceLog.exitLog();
        boolean muteStatus = (mMicMuteStatus != null) ? mMicMuteStatus : false;
        return muteStatus;
    }

    /**
     * @brief Method to get current  mic status from AMM.
     * @return boolean : if mute is on return true.
     */
    public boolean getMicMuteFromAmm() {
        TraceLog.entryLog();
        boolean muteStatusFromAmm = false;
        if (mAudioSignalProcessingService != null) {
            muteStatusFromAmm = mAudioSignalProcessingService.getMicMute();
            mMicMuteStatus = muteStatusFromAmm;
            TraceLog.log(Log.INFO, PhoneConstants.TAG,
                    "getMicMuteFromAmm mMicMuteStatus :" + muteStatusFromAmm);
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ON_MIC_MUTE_FROM_AMM, muteStatusFromAmm);
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG,
                    "getMicMuteFromAmm mAudioSignalProcessingService is null");
            mLogerInstance.warn(PhoneServiceLogIds.PASPM_AUDIO_SIGNAL_PROCESSING_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return muteStatusFromAmm;
    }

    /**
     * @brief Callback class for mic mute status.
     */
    private class MicMuteEventListener implements AudioSignalProcessingService.OnMicMuteStateChangedListener {

        /**
         * @brief Interface for a callback that receives notifications about microphone mute state changes
         * @param micMuteState : Mic mute status
         */
        @Override
        public void onMicMuteStateChanged(int micMuteState) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneConstants.TAG, "onMicMuteStateChanged AMM : " +  micMuteState);
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ON_MIC_MUTE_MIC_STATUS, micMuteState);
            mMicMuteStateChangeInterface.onMicMuteStateChanged(micMuteState);
            mMicMuteStatus = (micMuteState == AudioSignalProcessingService.MIC_MUTE_STATE_ON) ? true : false;
            PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
            phoneAudioManager.setMicMuteStatus(micMuteState);
            TraceLog.exitLog();

        }
    }

    /**
     * @brief Interface to communicate mic mute status.
     */
    public interface IMicMuteStateChangeInterface {

        /**
         * @brief Mic mute status change event.
         * @param micMuteState : mic mute status.
         */
        void onMicMuteStateChanged(int micMuteState);
    }

    /**
     * @brief Method to set mic mute event listener.
     * @param listener : Instance of IMicMuteStateChangeInterface.
     */
    public void setListenerForMicMuteStateChange(IMicMuteStateChangeInterface listener) {
        mMicMuteStateChangeInterface = listener;
        int muteStatus = getMicMute() ? AudioSignalProcessingService.MIC_MUTE_STATE_ON : AudioSignalProcessingService
                .MIC_MUTE_STATE_OFF;
        mMicMuteStateChangeInterface.onMicMuteStateChanged(muteStatus);
    }
}
