/**
 * @file        PhoneAudioManager.java
 * @brief       This class is used to manage the audio routing
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Tony
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.media.AudioAttributes;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief This class is used to manage the audio routing
 */
public final class PhoneAudioManager {

    /**
     * Constant to use as checking for invalid source
     */
    private static final int INVALID_SOURCE = -1;

    /**
     * BT HF Config data.
     */
    private static final String BT_HF_CONFIG_DATA = "SSE_BT_HF_WB.scd";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_RECALL_SWITCH_AUDIOFOCUS = "checkForRecallSwitchAudioFocus ";

    /**
     * PhoneAudioManager instance
     */
    private static PhoneAudioManager sPhoneAudioManager;

    /**
     * Constance to use as ringtone mute on
     */
    private static final int RINGTONE_MUTE_ON = 1;

    /**
     * Constance to use as ringtone mute off
     */
    private static final int RINGTONE_MUTE_OFF = 0;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Constant value for Tracelog.
     */
    private static final String EXCEPTION_OCCURED = "Exception occured";

    /**
     * Variable to store the last source id requested for interrupt
     */
    private int mLastInterruptedSourceId = INVALID_SOURCE;

    /**
     * Variable to store the last requested source id for interrupt
     */
    private int mLastRequestedId = INVALID_SOURCE;

    /**
     * Variable to store the last requested source id for mic
     */
    private int mLastRequestMicId = INVALID_SOURCE;

    /**
     * Variable to store the requested source id to stop interrupt.
     */
    private int mStopRequestedId = INVALID_SOURCE;

    /**
     * Callback for interrupt
     */
    private InterruptCallback mInterruptCallback = new InterruptCallback();

    /**
     * Callback for mic manager interrupt
     */
    private MicChangeCallBack mMicChangeCallBack = new MicChangeCallBack();

    /**
     * Instance of AudioModeManager
     */
    private AudioModeManager mAudioModeManager;

    /**
     * Instance of PhoneServiceManager
     */
    private PhoneServiceManager mPhoneServiceManager;


    /**
     * Instance of AudioMicManager
     */
    private AudioMicManager mAudioMicManager;

    /**
     * Variable to store RingtoneMuteStatus
     */
    private boolean mRingtoneMuteStatus = false;

    /**
     * Variable to store status of mic retry timer started
     */
    private boolean mTimerStarted = false;

    /**
     * Variable to store stop interrupt requested status
     */
    private boolean mIsStopInterruptRequested = true;

    /**
     * Variable to store status of Retry mic event for particular source id
     */
    private boolean mMicRequestRetryInProgress = false;

    /**
     * call mic mute status.
     */
    private boolean mMicMuteStatus = false;

    /**
     * Variable to store micmanager state.
     */
    private int mMicManagerEventState = AudioMicManager.EVENT_NOT_GRANTED;

    /**
     * Variable to store last micmanager state.
     */
    private int mPrevMicManagerEventState = PhoneServiceConstants.INVALID_VALUE;

    /**
     * Variable to store Call List.
     */
    private List<CallData> mCallList;

    /**
     * Callback for ringtone mute status change
     */
    private RingtoneMuteCallback mRingtoneMuteCallback = new RingtoneMuteCallback();

    /**
     * Callback for audio source state change
     */
    private AudioSourceStateCallback mAudioSourceStateCallback = new AudioSourceStateCallback();


    /**
     * Instance of InbandSupportManager
     */
    private InbandSupportManager mInbandSupportManager;

    /**
     * Instance of IAudioManagerInterface.
     */
    private IAudioManagerInterface mIAudioManagerInterface;

    /**
     * Mic release status.
     */
    private boolean mIsMicReleased = true;

    /**
     * Variable to check Mic release status.
     */
    private boolean mIsCheckMicReleased = false;

    /**
     * Variable to store the last source id requested for interrupt
     */
    private int mLatestInterruptSourceId = PhoneServiceConstants.INVALID_VALUE;

    /**
     * Timer for start interrupt.
     */
    private Timer mStartInterruptTimer = new Timer();

    /**
     * Timer for mic retry.
     */
    private Timer mStartMicRetry = new Timer();

    /**
     * Unhandled interrupt source id.
     */
    private int mUnhandledInterruptedSourceId = PhoneServiceConstants.INVALID_VALUE;

    /**
     * Fake call audio source id.
     */
    private int mFakeCallAudioSource = PhoneServiceConstants.INVALID_VALUE;

    /**
     * Variable list to store Audio SourceIds
     */
    private final List<Integer> mAudioSourceIdList = PhoneServiceConstants.AUDIOSOURCEID_LIST;

    /**
     * Variable for VR status
     */
    private int mVrStatus = PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED;

    /**
     * call audiomap value available  status.
     */
    private boolean mIsCallAudioMapAvailable = true;

    /**
     * @brief Constructor for the class
     */
    private PhoneAudioManager() {
        mAudioModeManager = AudioModeManager.getInstance();
        mAudioMicManager = AudioMicManager.getInstance();
        mPhoneServiceManager = PhoneServiceManager.getInstance(null);
        mInbandSupportManager = InbandSupportManager.getInstance(null);
        if (mAudioModeManager != null) {
            mAudioModeManager.registerOnRingtoneMuteStateListener(mRingtoneMuteCallback);
            mAudioModeManager.registerOnAudioSourceStateListener(mAudioSourceStateCallback);

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_AUDIO_MANAGER_IS_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, " mAudioManager is null");
        }
    }

    /**
     * @brief Method to set ringtone mute event listener.
     * @param listener : Instance of IAudioManagerInterface;
     */
    public void setRingtoneMicMuteListener(IAudioManagerInterface listener) {
        mIAudioManagerInterface = listener;
    }

    /**
     * @brief To get the instance of PhoneAudioManager
     * @return PhoneAudioManager: PhoneAudioManager instance
     */
    public static synchronized PhoneAudioManager getInstance() {
        return sPhoneAudioManager;
    }

    /**
     * @brief To get the instance of PhoneAudioManager
     * @param binder : IBinder to the extended service
     * @return PhoneAudioManager: PhoneAudioManager instance
     */
    public static synchronized PhoneAudioManager getInstance(IBinder binder) {
        if (binder != null && sPhoneAudioManager == null) {
            sPhoneAudioManager = new PhoneAudioManager();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PAM_GI_BINDER_AND_SPHN_AUDIO_MNGR_NULL);
        }
        return sPhoneAudioManager;
    }

    /**
     * @brief Function to switch audio focus to Telephone
     * @param sourceId : Source id for interrupt
     */
    private void switchAudioFocus(int sourceId) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_AMM_APP_SOURCE_ID,
                new Integer[]{sourceId, mLastInterruptedSourceId});
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " AMM-App sourceId : " + sourceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "AMM-App mLastInterruptedSourceId : "
                + mLastInterruptedSourceId);
        //Fix for CACDF-93501 : during TBM call, PS should not request Audio
        if (mAudioModeManager != null && sourceId != mLastInterruptedSourceId
                && mPhoneServiceManager != null && !mPhoneServiceManager.isEcallInProgress()) {
            // CACDF 7911 - IllegalStateException is handled for stopInterrupt().
            try {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_AMM_APP_START_CALL_SOURCE_ID, sourceId);
                mAudioModeManager.startInterrupt(sourceId, mInterruptCallback);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "mAudioModeManager.startInterrupt(sourceId, mInterruptCallback)" + sourceId);
                //CACDF-139145 :Reset mStopRequestedId if new sourceId and last mStopRequestedId is 72
                checkAndResetStopRequestedId(sourceId);
                mLastRequestedId = sourceId;
                mIsStopInterruptRequested = false;
            } catch (IllegalStateException exception) {
                sLogerInstance.error(PhoneServiceLogIds.PHONE_SERVICE_AMM_APP_ILLEGAL_STATE_EXCEPTION,
                        "Exception occurred" + exception);
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_MIC_MANAGER_EVENT_STATUS, mMicManagerEventState);
            //CACAQ- 5708 - Uncommented AudioMicManger APIs
            //CACDF-66216 - Need to request mic with source id 108 .
            if (mAudioMicManager != null
                    &&  mMicManagerEventState != AudioMicManager.EVENT_GRANTED
                    && (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL
                    || sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR)) {
                mMicRequestRetryInProgress = false;
                if (mTimerStarted) {
                    mStartMicRetry.cancel();
                    mTimerStarted = false;
                }
                mAudioMicManager.requestMic(sourceId, mMicChangeCallBack);
                mLastRequestMicId = sourceId;
                mIsMicReleased = true;
                mIsCheckMicReleased = false;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mic requested" + mLastRequestMicId);
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIOMIC_MIC_REQUEST, "mic requested");
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mic not requested");
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIOMIC_MIC_NOT_REQUESTED);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for resetting the mStopRequestedId for sourceId 72.
     * @param sourceId : Source id for interrupt
     */
    private void checkAndResetStopRequestedId(int sourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "AMM-App mStopRequestedId : "
                + mStopRequestedId);
        sLogerInstance.info(PhoneServiceLogIds.PS_PAM_STOP_REQUESTED_ID, mStopRequestedId);
        if (mStopRequestedId != INVALID_SOURCE && sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL
                && mStopRequestedId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL) {
            mStopRequestedId = INVALID_SOURCE;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check VR connected and then stop vr
     */
    public void checkAndStopActiveVr() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "checkAndStopActiveVR mVrStatus "
                + mVrStatus);
        sLogerInstance.info(PhoneServiceLogIds.PS_PAM_CHECK_VR_MVRSTATUS, mVrStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "checkAndStopActiveVR LastRequestId "
                + mLastRequestedId);
        sLogerInstance.info(PhoneServiceLogIds.PS_PAM_CHECK_VR_MLASTREQUESTID, mLastRequestedId);
        //If Vr connected and last requested id also BT VR then disconnect VR
        if (mVrStatus == PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED
                && mLastRequestedId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR
                && mPhoneServiceManager != null) {
            try {
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_STOP_VOICERECOGNITION);
                mPhoneServiceManager.stopVoiceRecognition();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(EXCEPTION_OCCURED, exception);
                sLogerInstance.warn(PhoneServiceLogIds
                                .PS_PAM_ON_VR_STATUS_CHANGED_ACTION_REMOTE_EXCEPTION,
                        exception.getMessage(), EXCEPTION_OCCURED + exception);
            }
            requestAudioSwitch(PhoneServiceConstants.AudioInterruptRequest.STOP,
                    mLastRequestedId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to abandon the current audio request
     */
    private void abandonAudioRequest() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds
                        .PS_PAM_ABANDON_AUDIO_REQUEST_AMM_APP_LAST_INTERRUPTED_SOURCE_ID,
                mLastInterruptedSourceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " AMM-App mLastInterruptedSourceId : "
                + mLastInterruptedSourceId);
        if (mAudioMicManager != null) {
            if (mLastInterruptedSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL
                    || mLastInterruptedSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR) {
                if (mMicManagerEventState == AudioMicManager.EVENT_GRANTED) {
                    releaseMic();
                    //Stop mic retry mechanism.Since mic is released
                    cancelMicRetry();
                } else if (mMicManagerEventState == AudioMicManager.EVENT_RELEASE_NOTIFICATION) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Event release notification");
                    sLogerInstance.info(PhoneServiceLogIds
                            .PS_PAM_ABANDON_AUDIO_REQUEST_EVENT_RELEASE_NOTIFICATION);
                } else {
                    mIsMicReleased = false;
                }

            } else if (mMicManagerEventState == AudioMicManager.EVENT_GRANTED
                    && ((mLastRequestMicId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL
                    && !mIsCallAudioMapAvailable)
                    || (mLastRequestMicId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR
                    && mVrStatus == PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED))) {
                //CACDF-109814 if mic granted and call is not available then release mic
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " abandonAudioRequest releasemic: ");
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_ABANDON_AUDIO_REQUEST_MIC_RELEASE);
                releaseMic();
                cancelMicRetry();
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " abandonAudioRequest mic not released ");
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_ABANDON_AUDIO_REQUEST_MIC_NOT_RELEASED);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " mAudioMicManager is null ");
            sLogerInstance.warn(PhoneServiceLogIds.PS_PAM_ABANDON_AUDIO_REQUEST_AUDIO_MICMANGER_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_PAM_ABANDON_AUDIO_REQUEST_AMM_LAST_REQUESTED_ID,
                mLastRequestedId);
        if (mLastInterruptedSourceId == INVALID_SOURCE && mLastRequestedId != INVALID_SOURCE) {
            mStopRequestedId = mLastRequestedId;
        } else {
            mStopRequestedId = INVALID_SOURCE;
        }
        if (mAudioModeManager != null && mLastInterruptedSourceId != INVALID_SOURCE) {
            try {
                sLogerInstance.info(PhoneServiceLogIds
                                .PS_PAM_ABANDON_AUDIO_REQUEST_AMM_APP_START_CALL_LAST_INTERRUPTED_SOURCE_ID,
                        mLastInterruptedSourceId);
                mAudioModeManager.stopInterrupt(mLastInterruptedSourceId, mInterruptCallback);
                mIsStopInterruptRequested = true;
                if (mLastRequestedId == mLastInterruptedSourceId) {
                    mLastRequestedId = INVALID_SOURCE;
                }
                // CACDF-31259 reset latest interrupt id if it is same as last interrupt id
                if (mLatestInterruptSourceId == mLastInterruptedSourceId) {
                    mLatestInterruptSourceId = PhoneServiceConstants.INVALID_VALUE;
                }
                sLogerInstance.info(PhoneServiceLogIds
                                .PS_PAM_ABANDON_AUDIO_REQUEST_AMM_APP_END_CALL_LAST_INTERRUPTED_SOURCE_ID,
                        mLastInterruptedSourceId);
            } catch (IllegalStateException exception) {
                sLogerInstance.error(PhoneServiceLogIds.PS_PAM_ABANDON_AUDIO_REQUEST_AMM_APP_ILLEGAL_STATE_EXCEPTION,
                        "Exception occurred" + exception);
            }
            mLastInterruptedSourceId = INVALID_SOURCE;
            mUnhandledInterruptedSourceId = PhoneServiceConstants.INVALID_VALUE;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to abandon the current audio request when call audio get transferred.
     */
    public void abandonAudioOnCallTransferred() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds
                        .PS_PAM_ABANDON_AUDIO_OCT_AMM_APP_LAST_SOURCE_ID_REQUEST_ID,
                new Integer[]{mLastInterruptedSourceId, mLastRequestedId});
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " AMM-App mLastInterruptedSourceId : "
                + mLastInterruptedSourceId);
        // If last request Id is valid, set it as mStopRequestedId
        if (mLastInterruptedSourceId == INVALID_SOURCE && mLastRequestedId != INVALID_SOURCE) {
            mStopRequestedId = mLastRequestedId;
        } else {
            mStopRequestedId = INVALID_SOURCE;
        }
        // Call Stop interrupt with LastInterrupted SourceId
        if (mAudioModeManager != null && mLastInterruptedSourceId != INVALID_SOURCE) {
            try {
                sLogerInstance.info(PhoneServiceLogIds
                                .PS_PAM_ABANDON_AROCT_AMM_APP_START_CALL_LAST_INTERRUPTED_SOURCE_ID,
                        mLastInterruptedSourceId);
                mAudioModeManager.stopInterrupt(mLastInterruptedSourceId, mInterruptCallback);
                if (mLastRequestedId == mLastInterruptedSourceId) {
                    mLastRequestedId = INVALID_SOURCE;
                }
                // CACDF-31259 reset latest interrupt id if it is same as last interrupt id
                if (mLatestInterruptSourceId == mLastInterruptedSourceId) {
                    mLatestInterruptSourceId = PhoneServiceConstants.INVALID_VALUE;
                }
                sLogerInstance.info(PhoneServiceLogIds
                                .PS_PAM_ABANDON_AROCT_AMM_APP_END_CALL_LAST_INTERRUPTED_SOURCE_ID,
                        mLastInterruptedSourceId);
            } catch (IllegalStateException exception) {
                sLogerInstance.error(PhoneServiceLogIds.PS_PAM_ABANDON_AROCT_AMM_APP_ILLEGAL_STATE_EXCEPTION,
                        "Exception occurred" + exception);
                TraceLog.exceptionLog("Exception in abandonAudioOnCallTransferred", exception);
            }
            mLastInterruptedSourceId = INVALID_SOURCE;
            mUnhandledInterruptedSourceId = PhoneServiceConstants.INVALID_VALUE;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for releasing mic.
     */
    private void releaseMic() {
        TraceLog.entryLog();
        //CACAQ- 5708 - Uncommented AudioMicManger APIs
        if (mMicManagerEventState == AudioMicManager.EVENT_GRANTED) {
            mAudioMicManager.releaseMic(mLastRequestMicId, mMicChangeCallBack);
            mLastRequestMicId = INVALID_SOURCE;
            mMicManagerEventState = AudioMicManager.EVENT_NOT_GRANTED;
            mIsMicReleased = true;
            mIsCheckMicReleased = true;
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mic released");
            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIOMIC_MIC_RELEASE, "mic released");
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mic not released");
            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIOMIC_MIC_NOT_RELEASED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for mic event retry
     */
    private void startMicRetryTimer() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneConstants.TAG, "startMicRetryTimer " + mTimerStarted);
        if (!mTimerStarted) {
            if (mPhoneServiceManager != null
                    && mPhoneServiceManager.getActiveProjectionProfile() == DeviceConstants.PROFILE_CAR_LIFE) {
                TraceLog.log(Log.INFO, PhoneConstants.TAG, "startMicRetryTimer schedule");
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_START_TIMER_SCHEDULE);
                RetryTimerTask retryTimerTask = new RetryTimerTask();
                mStartMicRetry.schedule(retryTimerTask,
                        PhoneConstants.DELAY_ZERO, PhoneServiceConstants.FIVE_HUNDRED_MS);
                mTimerStarted = true;
            } else {
                TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "Car life not connected");
                sLogerInstance.warn(PhoneServiceLogIds.PS_PAM_CARLIFE_NOT_CONNECTED);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "mTimerStarted true");
            sLogerInstance.warn(PhoneServiceLogIds.PS_PAM_START_TIMER_MTIMERSTARTED_TRUE);
            //Timer already running
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to start and stop audio interrupt.
     * @param type : interrupt type.
     * @param sourceId : source id of the interrupt.
     */
    public synchronized void requestAudioSwitch(int type, int sourceId) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIO_INTERRUPT_REQUEST,
                new Integer[]{type, sourceId});
        switch (type) {
            case PhoneServiceConstants.AudioInterruptRequest.START:
                switchAudioFocus(sourceId);
                break;
            case PhoneServiceConstants.AudioInterruptRequest.STOP:
                abandonAudioRequest();
                break;
            default:
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Not valid audio switch request");
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIO_INTERRUPT_REQUEST_NOT_VALID,
                        " Not valid audio switch request");

        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the Mute status
     * @return Mute status true or false
     */
    public boolean getMuteStatus() {
        TraceLog.entryLog();

        TraceLog.exitLog();
        return mRingtoneMuteStatus;
    }

    /**
     * @brief Function to set the mute status
     * @param muteStatus : Mute status to set
     *
     */
    public void setMuteStatus(boolean muteStatus) {
        TraceLog.entryLog();
        int ringtoneMuteStatus = muteStatus ? RINGTONE_MUTE_ON : RINGTONE_MUTE_OFF;
        if (mAudioModeManager != null) {
            mAudioModeManager.requestChangeRingtoneMute(ringtoneMuteStatus);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RINGTON_STATUS, ringtoneMuteStatus,
                    "ringtone status " + ringtoneMuteStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "ringtone status " + ringtoneMuteStatus);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_AUDIO_MODE_MANAGER_INSTANCE_IS_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "mAudioModeManager instance is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for playing bonk tone for driver distraction.
     */
    public void playBonkTone() {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mAudioModeManager.playConfirmationTone(
                    AudioModeManager.CONFIRMATION_TONE_2);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play rejection sound for driver distraction.
     */
    public void playRejectionTone() {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mAudioModeManager.playConfirmationTone(
                    AudioModeManager.CONFIRMATION_TONE_2);
        } else {
            TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "mAudioModeManager is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get audio attributes for playing ringtone
     * @param audioSourceId : Audio source id
     * @return audioAttributes : Audio attributes
     */
    @Nullable
    public AudioAttributes getAudioAttributesForRingtone(int audioSourceId) {
        TraceLog.entryLog();
        AudioAttributes audioAttributes = null;
        if (mAudioModeManager != null) {
            audioAttributes = mAudioModeManager.getAudioAttributes(audioSourceId);
        }
        TraceLog.exitLog();
        return audioAttributes;
    }

    /**
     * @brief Function to get the source id for interrupt
     * @return  int : Source id for latestinterrupt
     */
    public int getLatestInterruptSourceId() {
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_LATEST_INTERRUPT_SOURCEID,
                mLatestInterruptSourceId);
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                "mCallStateManager getLastestInterruptSourceId()" + mLatestInterruptSourceId);
        return mLatestInterruptSourceId;
    }

    /**
     * @brief Function to get the source id for interrupt
     * @param  interruptId : Source id for interrupt
     */
    public void setLatestInterruptSourceId(int interruptId) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_LATEST_INTERRUPT_SOURCEID_SET,
                interruptId);
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                "mCallStateManager setLatestInterruptSourceId()" + interruptId);
        mLatestInterruptSourceId = interruptId;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the source id for interrupt
     * @return  int : Source id for lastinterrupt
     */
    public int getLastInterruptSourceId() {
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GET_LAST_INTERRUPT_SOURCEID,
                mLastInterruptedSourceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "mCallStateManager getLastInterruptSourceId()" + mLastInterruptedSourceId);
        return mLastInterruptedSourceId;
    }

    /**
     * @brief Function to get the source id for interrupt
     * @param  interruptId : Source id for interrupt
     */
    public void setLastInterruptSourceId(int interruptId) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SET_LAST_INTERRUPT_SOURCEID,
                interruptId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "mCallStateManager setLastInterruptSourceId()" + interruptId);
        mLastInterruptedSourceId = interruptId;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the source id for interrupt
     * @param  isCallAudioAvailable : true if call audiomap value avalable
     */
    public void setCallAudioMapValueAvailable(boolean isCallAudioAvailable) {
        TraceLog.entryLog();
        mIsCallAudioMapAvailable = isCallAudioAvailable;
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MIS_CALLAUDIOMAPAVAILABLE,
                mIsCallAudioMapAvailable);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PAM mIsCallAudioMapAvailable"
                + mIsCallAudioMapAvailable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to mange VR audio source switching.
     * @param vrState : VR state.
     * @param sourceId : Audio sourceId.
     */
    public void manageVrAudio(int vrState, int sourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "VR audio " + vrState + " SourceId "
                + sourceId);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MANAGE_VR,
                new Integer[]{vrState, sourceId, mLastInterruptedSourceId});
        if (vrState == PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED) {
            if (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR
                    && mLastInterruptedSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR) {
                requestAudioSwitch(PhoneServiceConstants.AudioInterruptRequest.STOP,
                        PhoneServiceConstants.INVALID_VALUE);
                mFakeCallAudioSource = sourceId;
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_AUDIO_MIXING_STOP,
                        mFakeCallAudioSource);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "VR audio Mixing - STOP "
                        + mFakeCallAudioSource);
            } else {
                requestAudioSwitch(PhoneServiceConstants.AudioInterruptRequest.START,
                        sourceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "VR audio source change");
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_MANAGE_CALL_AUDIO_VR_CONNECTED);
            }

        } else {
            requestAudioSwitch(PhoneServiceConstants.AudioInterruptRequest.STOP,
                    PhoneServiceConstants.INVALID_VALUE);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "abandon VR Audio");
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_MANAGE_CALL_AUDIO_VR_ABANDONED);
            if (vrState == PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED) {
                if (mPhoneServiceManager != null) {
                    mPhoneServiceManager.manageFakeCallAudioInCallActive();
                }
            }
        }
        mVrStatus = vrState;
        TraceLog.exitLog();
    }

    /**
     * @brief function to set the mic mute status
     * @param muteStatus : Mute status to set
     */
    public void setMicMuteStatus(int muteStatus) {
        TraceLog.entryLog();
        mMicMuteStatus = (muteStatus == PhoneServiceConstants.MUTE_TRUE ? true : false);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mMicMuteStatus : "
                + mMicMuteStatus);
        sLogerInstance.info(PhoneServiceLogIds.PS_PAM_SETMICMUTESTATUS_MIC_STATUS, mMicMuteStatus);
        TraceLog.exitLog();
    }

    /**
     * Callback for interrupt function calls
     */
    public class InterruptCallback implements AudioModeManager.OnInformationActionListener {

        /**
         * @brief Callback received when there is audio source change by information application
         * @param audioSourceIdReceived : Source requested interruption
         * @param action                : Audio action that happened
         * @param reasonInfo            : Information about the reason of this action change
         */
        @Override
        public void onRequestInformationAction(int audioSourceIdReceived, int action,
                                               @NonNull AudioModeManager.ReasonInfo reasonInfo) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_AMM_APP_AUDIO_SOURCE_ID,
                    new Integer[]{audioSourceIdReceived, action, reasonInfo.reason, reasonInfo.activeEntertainment});
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REASON_INFO_ACTIVE_INFORMATIONS,
                    "reasonInfo.activeInformations" + Arrays.toString(reasonInfo.activeInformations));
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "AMM-App AudioSourceId : "
                    + audioSourceIdReceived
                    + " action : " + action
                    + " reasonInfo.reason : " + reasonInfo.reason
                    + " reasonInfo.activeEntertainment : "
                    + reasonInfo.activeEntertainment
                    + " reasonInfo.activeInformations : "
                    + Arrays.toString(reasonInfo.activeInformations));
            // Fix for handling invalide source Id.
            if (mAudioSourceIdList != null
                    && mAudioSourceIdList.contains(audioSourceIdReceived)) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mIsStopInterruptRequested "
                        + mIsStopInterruptRequested);
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_MIS_STOPINTERRUPT_REQUESTED, mIsStopInterruptRequested);
                //CACDF-94489 if Action is Resume then need to request mic
                if (action == AudioModeManager.ACTION_RESUME && !mIsStopInterruptRequested
                        && mIsCallAudioMapAvailable) {
                    mAudioMicManager.requestMic(audioSourceIdReceived, mMicChangeCallBack);
                    //CACAQ-17435 mute behavior in case of TomTom
                    setMicMute();
                    mLastRequestMicId = audioSourceIdReceived;
                    mIsMicReleased = true;
                    mMicRequestRetryInProgress = false;
                    mIsStopInterruptRequested = false;
                    mIsCheckMicReleased = false;
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Mic requested");
                    sLogerInstance.info(PhoneServiceLogIds.PS_PAM_MIC_REQUESTED);
                }
                // CACAQ-9197 - Audio source id request for audio mixing.
                if (action == AudioModeManager.ACTION_STOP
                        && audioSourceIdReceived == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR
                        && mFakeCallAudioSource != PhoneServiceConstants.INVALID_VALUE) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "VR audio Mixing - START "
                            + mFakeCallAudioSource);
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_AUDIO_MIXING_START, mFakeCallAudioSource);
                    requestAudioSwitch(PhoneServiceConstants.AudioInterruptRequest.START,
                            mFakeCallAudioSource);
                    mFakeCallAudioSource = PhoneServiceConstants.INVALID_VALUE;
                }
                // CACDF-6851 - Handled action "AudioModeManager.ACTION_WAIT" also.
                if (action == AudioModeManager.ACTION_START || action == AudioModeManager.ACTION_WAIT) {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_AMM_APP_ACTION_START,
                            "AMM-App ACTION_START");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "AMM-App ACTION_START");
                    mLastInterruptedSourceId = audioSourceIdReceived;
                    mUnhandledInterruptedSourceId = PhoneServiceConstants.INVALID_VALUE;
                    recallAbandonAudioRequest();
                } else if (action == AudioModeManager.ACTION_STOP && reasonInfo.activeInformations != null
                        && reasonInfo.activeInformations.length > PhoneServiceConstants.ARRAY_INDEX_ZERO
                        && mAudioSourceIdList
                        .contains(reasonInfo.activeInformations[PhoneServiceConstants.ARRAY_INDEX_ZERO])) {
                    mLastInterruptedSourceId = reasonInfo.activeInformations[PhoneServiceConstants.ARRAY_INDEX_ZERO];
                    mUnhandledInterruptedSourceId = PhoneServiceConstants.INVALID_VALUE;
                    recallAbandonAudioRequest();
                } else {
                    mUnhandledInterruptedSourceId = audioSourceIdReceived;
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_AMM_APP_UNHANDLED_ACTION,
                            audioSourceIdReceived);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "AMM-App Unhandled action "
                            + audioSourceIdReceived);
                }
                // CACDF-51510 - InbandSupport sourceId handling.
                if (audioSourceIdReceived == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU) {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MANAGE_INBAND_SUPPORT);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "manageInbandSupport");
                    manageInbandSupport(action);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "AMM-App Invalid source id"
                        + audioSourceIdReceived);
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_AMM_APP_INVALID_SOURCEID,
                        audioSourceIdReceived);
            }
        }

        /**
         * @brief Method to set the mic ON or OFF
         */
        private void setMicMute() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Set mic mute status"
                    + mMicMuteStatus);
            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_SET_MIC_MUTE_STATUS, mMicMuteStatus);
            if (mPhoneServiceManager != null && mMicMuteStatus) {
                mPhoneServiceManager.setMuteStatus(mMicMuteStatus);
            } else {
                TraceLog.log(Log.INFO, PhoneConstants.TAG,
                        "mPhoneServiceManager null");
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_SET_MIC_MUTE_PSM_NULL);
            }
        }

        /**
         * @brief Method to manage inband ringtone play.
         * @param action : Audio action that happened.
         */
        private void manageInbandSupport(int action) {
            TraceLog.entryLog();
            if (mInbandSupportManager == null) {
                mInbandSupportManager = InbandSupportManager.getInstance(null);
            }
            if (mInbandSupportManager != null) {
                if (action == AudioModeManager.ACTION_START) {
                    AudioAttributes audioAttributes = getAudioAttributesForRingtone(AudioSourceIdConstants
                            .AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU);
                    if (audioAttributes != null) {
                        mInbandSupportManager.setDefaultRingtonePlaying(true);
                        mInbandSupportManager
                                .setUpRingtone(audioAttributes);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "mInbandSupportManager is null");
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PS_PAM_MANAGE_INBAND_AUDIOATTRIBUTE_NULL);
                    }

                } else if (action == AudioModeManager.ACTION_STOP) {
                    if (mInbandSupportManager.isRingtonePlaying()) {
                        mInbandSupportManager.stopRingtonePlay();
                    }
                } else {
                    //Do nothing.
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "mInbandSupportManager is null");
                sLogerInstance.warn(PhoneServiceLogIds.PS_PAM_MANAGE_INBAND_INBANDMANAGER_NULL);
            }

            TraceLog.exitLog();
        }

        /**
         * @brief Function to recall abandon the current audio request
         */
        private void recallAbandonAudioRequest() {
            TraceLog.entryLog();
            mLastRequestedId = INVALID_SOURCE;
            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_RECALL_ABANDON_AUDIO_REQUEST_AMM_STOP_REQUESTED_ID,
                    mStopRequestedId);
            if (mStopRequestedId != INVALID_SOURCE) {
                if (mAudioModeManager != null && mLastInterruptedSourceId != INVALID_SOURCE) {
                    abandonAudioRequest();
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PAM_RAAR_MAUDIO_MODE_MNGR_NULL);
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_RAAR_INVALID_STOP_REQUESTED_ID);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "mStopRequestedId is invalid");
            }
            TraceLog.exitLog();
        }
    }





    /**
     * @brief Method to check requirement to call switch Audio focus.
     */
    public void checkForRecallSwitchAudioFocus() {
        TraceLog.entryLog();
        //CACDF-127590 : check "Call exists" before notify the start interrupt on restart.
        if (mPhoneServiceManager != null) {
            mCallList = mPhoneServiceManager.getActiveCallListWithoutTerminatedCall();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PAM_CFRSAF_PSM_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "mPhoneServiceManager_null");
        }
        if (mCallList != null && !mCallList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    LOG_RECALL_SWITCH_AUDIOFOCUS
                            + mUnhandledInterruptedSourceId);
            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_RECALL_SWITCH_AUDIO_FOCUS,
                    mUnhandledInterruptedSourceId);
            if (mUnhandledInterruptedSourceId != PhoneServiceConstants.INVALID_VALUE) {
                mStartInterruptTimer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        mLastInterruptedSourceId = PhoneServiceConstants.INVALID_VALUE;
                        requestAudioSwitch(PhoneServiceConstants.AudioInterruptRequest.START,
                                mUnhandledInterruptedSourceId);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                LOG_RECALL_SWITCH_AUDIOFOCUS
                                        + "requestAudioSwitch");
                        sLogerInstance.info(PhoneServiceLogIds.PS_PAM_RECALL_SWITCH_AUDIO_FOCUS_RUN);


                    }
                }, PhoneServiceConstants.THREE_HUNDRED_MS);
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        LOG_RECALL_SWITCH_AUDIOFOCUS
                                + "INVALID");
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_RECALL_SWITCH_AUDIO_FOCUS_RUN_INVALID);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PAM_CFRSAF_CALL_LIST_NULL_OR_EMPTY);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "no_call_available");
        }
    }



    /**
     * @brief Method to check whether the device is apple or not.
     * @param deviceId : bluetooth address.
     * @return boolean : True if apple device.
     */
    public boolean isAppleDevice(String deviceId) {
        TraceLog.entryLog();
        boolean isAppleDevice = false;
        BluetoothDevice bluetoothDevice = null;
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter != null) {
            bluetoothDevice = bluetoothAdapter.getRemoteDevice(deviceId);
        }
        if (bluetoothDevice != null) {
            ParcelUuid[] uuids = bluetoothDevice.getUuids();
            if (uuids != null && uuids.length > PhoneServiceConstants.DEFAULT_INDEX_ZERO) {
                List<ParcelUuid> uuidList = Arrays.asList(uuids);
                if (uuidList.contains(PhoneServiceConstants.UUID_IAP2)) {
                    isAppleDevice = true;
                }

            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_APPLE_DEVICE_NULL,
                    "bluetoothDevice is null");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "bluetoothDevice is null");
        }


        sLogerInstance.info(PhoneServiceLogIds.PS_PAM_APPLE_DEVICE_DEVICEID, deviceId);
        sLogerInstance.info(PhoneServiceLogIds.PS_PAM_APPLE_DEVICE_STATUS, isAppleDevice);
        TraceLog.exitLog();
        return isAppleDevice;
    }


    /**
     * @brief Callback for ringtone mute state change
     */
    private class RingtoneMuteCallback implements AudioModeManager.OnRingtoneMuteStateListener {
        /**
         * @brief Callback for ringtone mute state change listener.
         * @param muteStatus : Ringtone mute state.
         */
        @Override
        public void onMuteStateRingtoneChanged(int muteStatus) {
            mRingtoneMuteStatus = (muteStatus == RINGTONE_MUTE_ON);
            if (mIAudioManagerInterface != null) {
                mIAudioManagerInterface.notifyRingtoneMuteStatusChange(mRingtoneMuteStatus);
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIO_MANAGER_INTERFACE_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mIAudioManagerInterface is null");
            }
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RINGTON_MUTE_STATUS, muteStatus,
                    "Ringtone mute status " + muteStatus);
            TraceLog.log(Log.INFO, PhoneConstants.TAG, "Ringtone mute status " + muteStatus);
        }
    }

    /**
     * @brief Callback for audio state change
     */
    private class AudioSourceStateCallback implements AudioModeManager.OnAudioSourceStateListener {

        @Override
        public void onAudioSourceStateChanged(@NonNull List<AudioModeManager.AudioSourceStateInfo> list) {
            if (list != null && !list.isEmpty()) {
                for (AudioModeManager.AudioSourceStateInfo audioSourceStateInfo : list) {
                    if (audioSourceStateInfo != null) {
                        int audioSourceId = audioSourceStateInfo.audioSourceId;
                        int audioState = audioSourceStateInfo.audioSourceState;
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "audioSourceId " + audioSourceId);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "audioSourceState: "
                                + audioState);
                        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_AMM_APP_AUDIO_SOURCE_ID_AUDIO_STATE,
                                new Integer[]{audioSourceId, audioState});
                        if (audioSourceId == PhoneServiceConstants.ALEXA_VR_AUDIOSOURCE_ID
                                && audioState == AudioModeManager.AUDIOSOURCE_STATE_PLAY) {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Set source id 113");
                            mPhoneServiceManager.updateAudioSourceIdForAlexa(audioSourceId);
                            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIO_MANAGER_STATE_PLAY_FOR_ALEXA);
                        } else if (audioSourceId == PhoneServiceConstants.ALEXA_VR_AUDIOSOURCE_ID
                                && audioState == AudioModeManager.AUDIOSOURCE_STATE_STOP) {
                            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIO_MANAGER_STATE_STOP_FOR_ALEXA);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Set invalid source id");
                            mPhoneServiceManager.updateAudioSourceIdForAlexa(PhoneServiceConstants.INVALID_VALUE);
                        } else {
                            TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "not setting source value");
                            sLogerInstance.warn(PhoneServiceLogIds.PS_PAM_AUDIO_MANAGER_SOURCE_NOT_SET_FOR_ALEXA);
                        }
                        //CACAQ-17112 if audio source id is 105 tomtom is available
                        if (audioSourceId == PhoneServiceConstants.TOMTOM_VR_AUDIOSOURCE_ID
                                && audioState == AudioModeManager.AUDIOSOURCE_STATE_PLAY) {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Set source id 105");
                            mPhoneServiceManager.updateAudioSourceIdForTomTomVr(audioSourceId);
                            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIO_MANAGER_STATE_PLAY);
                        } else if (audioSourceId == PhoneServiceConstants.TOMTOM_VR_AUDIOSOURCE_ID
                                && audioState == AudioModeManager.AUDIOSOURCE_STATE_STOP) {
                            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIO_MANAGER_STATE_STOP);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Set invalid source id");
                            mPhoneServiceManager.updateAudioSourceIdForTomTomVr(PhoneServiceConstants.INVALID_VALUE);
                        } else {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "not setting source value");
                            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIO_MANAGER_SOURCE_NOT_SET);
                        }
                    }
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "audioSourceStateInfo null");
                    sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIO_MANAGER_AUDIO_STATE_INFO_NULL);
                }
            }
        }
    }

    /**
     * @brief cancel mic retry
     */
    private void cancelMicRetry() {
        if (mTimerStarted) {
            mStartMicRetry.cancel();
            mTimerStarted = false;
        }
    }

    /**
     * @brief Callback for mic event.
     */
    private class MicChangeCallBack implements AudioMicManager.OnMicEventListener {

        /**
         * @brief Callback received when there is mic event change
         * @param index : Mic event
         */
        @Override
        public void onMicEvent(int index) {
            // CACDF-7728 - Changed the sampling rate from 24K to 16K.
            int samplingRate = AudioSignalProcessingService.SAMPLING_16000;
            int useCase = AudioSignalProcessingService.USECASE_BLUETOOTH;
            String configData = BT_HF_CONFIG_DATA;
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Mic Event " + index);
            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIOMIC_EVENT, index);
            sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIOMIC_LAST_MIC_EVENT, mPrevMicManagerEventState);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Last Mic Event "
                    + mPrevMicManagerEventState);
            mMicManagerEventState = index;
            if (mMicManagerEventState == AudioMicManager.EVENT_GRANTED) {
                if (!mIsMicReleased) {
                    releaseMic();
                }
                TraceLog.log(Log.INFO, PhoneConstants.TAG,
                        "EVENT granted mTimerStarted " + mTimerStarted);
                cancelMicRetry();
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "Mic request granted callback "
                                + " Sampling rate: " + samplingRate
                                + " use case: " + useCase
                                + " config data: " + configData);
                sLogerInstance.info(PhoneServiceLogIds.PS_PAM_AUDIOMIC_GRANTED, "Mic request granted callback");
            } else if (mMicManagerEventState == AudioMicManager.EVENT_NOT_GRANTED) {
                //Retry mic request if mic event is not granted
                if (!mMicRequestRetryInProgress) {
                    startMicRetryTimer();
                    TraceLog.log(Log.INFO, PhoneConstants.TAG, "startMicRetryTimer");
                    sLogerInstance.info(PhoneServiceLogIds.PAM_START_MIC_RETRY_TIMER);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "PAM Retry mic not started");
                    sLogerInstance.warn(PhoneServiceLogIds.PAM_MIC_REQUEST_NOT_STARTED);
                }
            } else if (mMicManagerEventState == AudioMicManager.EVENT_RELEASE_NOTIFICATION) {
                TraceLog.log(Log.INFO, PhoneConstants.TAG, "mIsCheckMicReleased" + mIsCheckMicReleased);
                sLogerInstance.info(PhoneServiceLogIds.PAM_MIS_MIC_VALUE, mIsCheckMicReleased);
                if (mPrevMicManagerEventState == AudioMicManager.EVENT_GRANTED && !mIsCheckMicReleased) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onMic event mic released");
                    releaseMic();
                    cancelMicRetry();
                } else if (mPrevMicManagerEventState == AudioMicManager.EVENT_NOT_GRANTED) {
                    cancelMicRetry();
                } else {
                    //Do nothing
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PAM_MIC_EVENT_IS_NEITHER_GRANTED_NOR_NOT_GRANTED);
                TraceLog.qLog(Log.WARN, PhoneConstants.TAG,
                        "PAM Mic event is neither granted nor not granted");
            }
            mPrevMicManagerEventState = mMicManagerEventState;
        }
    }

    /**
     * @brief Timer for mic request
     */
    private class RetryTimerTask extends TimerTask {
        int mRequestedCount;

        private RetryTimerTask() {
            mRequestedCount = PhoneServiceConstants.COUNT_ZERO;
        }

        /**
         * @brief Method to handle mic retry mechanism
         */
        @Override
        public void run() {
            TraceLog.log(Log.INFO, PhoneConstants.TAG, "RetryTimer Entry");
            sLogerInstance.info(PhoneServiceLogIds.PAM_RETRY_TIMER_ENTRY);
            if (mAudioMicManager != null
                    && mMicManagerEventState != AudioMicManager.EVENT_GRANTED
                    && ((mLastRequestMicId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL
                    && mIsCallAudioMapAvailable)
                    || (mLastRequestMicId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR
                    && mVrStatus == PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED))) {
                mAudioMicManager.requestMic(mLastRequestMicId, mMicChangeCallBack);
                mRequestedCount++;
                mMicRequestRetryInProgress = true;
                mIsCheckMicReleased = false;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Retry mic requested" + mLastRequestMicId);
                sLogerInstance.info(PhoneServiceLogIds.PS_RETRY_MIC_REQUEST, "mic requested");
                if (mRequestedCount == PhoneServiceConstants.COUNT_TEN) {
                    TraceLog.log(Log.INFO, PhoneConstants.TAG, "Count 10");
                    sLogerInstance.info(PhoneServiceLogIds.PAM_RETRY_TIMER_COUNT_TEN);
                    cancel();
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "RetryTimerTask Cancel");
                sLogerInstance.info(PhoneServiceLogIds.PAM_RETRY_TIMER_TASK_CANCEL);
                TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "mIsCallAudioMapAvailable "
                        + mIsCallAudioMapAvailable + " mLastRequestMicId : " + mLastRequestMicId
                        + "mVrStatus " + mVrStatus);
                cancel();
            }
        }

        /**
         * @brief Method to cancel timer for mic retry
         */
        @Override
        public boolean cancel() {
            TraceLog.log(Log.INFO, PhoneConstants.TAG, "RetryTimerTask Cancel method");
            sLogerInstance.info(PhoneServiceLogIds.PAM_RETRY_TIMER_TASK_CANCEL_METHOD);
            mRequestedCount = PhoneServiceConstants.COUNT_ZERO;
            mStartMicRetry.cancel();
            mTimerStarted = false;
            return super.cancel();
        }
    }
}
