/*
 * @file      Controls.java
 * @brief     This class is used to categorize the apis used for controls.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DEFAULT_CHANNEL;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DEFAULT_CHANNEL_NUMBER;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ApiResult.RESULT_FAIL;

import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.IpcSiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.MediaController;
import com.siriusxm.emma.generated.NowPlayingInformationType;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.PlayableItemInfo;
import com.siriusxm.emma.generated.SeekItem;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.UInt;
import com.siriusxm.emma.generated.UserData;
import com.siriusxm.emma.generated.VectorLiveChannel;

/**
 * @brief his class is used to categorize the apis used for controls.
 */
public class Controls {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of ServiceManager.
     */
    private ServiceManager mServiceManager;

    /**
     * Member variable for channel number log string.
     */
    private String mLogChannelNumber = " liveChannel.channelNumber() : ";

    /**
     * CountDownTimer for hard key tuning.
     */
    private CountDownTimer mHardKeyTimer;

    /**
     * CountDownTimer for tune knob tuning.
     */
    private CountDownTimer mTuneKnobTimer;

    /**
     * Variable to identify svc restart timer is running.
     */
    private boolean mTimerIsRunning = false;

    /**
     * @brief Parameterized constructor for the class.
     * @param serviceManager : The instance of service manager.
     */
    public Controls(ServiceManager serviceManager) {
        mServiceManager = serviceManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Controls constructor.");
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_CONSTRUCTOR, "Controls constructor");
    }

    /**
     * @brief This method is called to tune to last channel.
     */
    public void tuneToLast() {
        TraceLog.entryLog();
        boolean tuneStatus = false;
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_TUNE_TO_LAST_ENTRY);
        PlayableItemInfo playableIteminfo = new PlayableItemInfo();
        LiveChannel liveChannel = new LiveChannel();
        SiriusxmCommonInfo.getInstance().clearLoadingStateInfo();
        StatusCode statusCode = ServiceUtil.getUserDataService(mServiceManager).getLastChannel(playableIteminfo);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getLastChannel statusCode "
                + (statusCode.isSuccessful() ? SiriusxmConstants.API_RESULT_SUCCESS :
                SiriusxmConstants.API_RESULT_FAIL));
        Status status = playableIteminfo.getLiveChannel(liveChannel);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "playableIteminfo getLiveChannel " + status.toString());
        if (!liveChannel.isNull()) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "liveChannel no : " + liveChannel.channelNumber());
            mLogUtility.info(SiriusServiceLogIds.CONTROLS_TUNE_TO_LAST,
                    "LiveChannelNumber :" + (int) liveChannel.channelNumber());
            IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
            audioPlayerService.setAutoPlayEnabled(true);
            tuneStatus = audioPlayerService.tune(liveChannel).isSuccessful();
            mLogUtility.info(SiriusServiceLogIds.CONTROLS_TUNE_TO_LAST_STATUS, tuneStatus);
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "audioPlayerService tune "
                + (tuneStatus ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL));
        if (tuneStatus) {
            saveTunedChannelData(liveChannel.channelNumber());
        } else {
            tuneStatus = tuneToDefaultChannel();
        }
        SiriusxmCommonInfo.getInstance().setLastChannelTuneStatus(tuneStatus);
        String tuneMessage = (tuneStatus ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL);
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_TUNE_TO_LAST_SUCCESS_STATUS, tuneMessage);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will tune to default channel.
     * @return boolean : status
     */
    public boolean tuneToDefaultChannel() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_TUNE_TO_DEFAULT_ENTRY);
        boolean status = false;
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        LiveChannel liveChannel = new LiveChannel();
        SiriusxmCommonInfo.getInstance().clearLoadingStateInfo();
        if (userDataService.getChannelByChannelNumber(new UInt(DEFAULT_CHANNEL_NUMBER), liveChannel).isSuccessful()) {
            if (!liveChannel.isNull()) {
                audioPlayerService.setAutoPlayEnabled(true);
                status = audioPlayerService.tune(liveChannel).isSuccessful();
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_TUNE_TO_DEFAULT_CHANNEL_STATUS, status);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "audioPlayerService tune "
                        + (status ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL));
                if (status) {
                    saveTunedChannelData(DEFAULT_CHANNEL_NUMBER);
                }
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "liveChannel isNull");
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getChannelByChannelNumber failed");
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "tuneToDefaultChannel status"
                + (status ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method will tune to channel with the given index.
     * @param  channelNumber  : Index channel number.
     * @param  tuneReqFromHmi : Variable to identify Tune request from hmi.
     * @return int            : The status of the api call.
     */
    public int tuneToChannel(long channelNumber, boolean tuneReqFromHmi) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "tuneToChannel() called with: number = ["
                + channelNumber + "]");
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_TUNE_TO_CHANNEL_STATUS,
                "called with: number " + (int) channelNumber);
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        SiriusxmCommonInfo.getInstance().clearLoadingStateInfo();
        SiriusxmCommonInfo.getInstance().setCurrentChannelAvailability(true);
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        VectorLiveChannel vectorLiveChannel = new VectorLiveChannel();
        if (userDataService.getChannels(vectorLiveChannel).isSuccessful()) {
            for (int i = 0; i < vectorLiveChannel.size(); i++) {
                LiveChannel channel = vectorLiveChannel.at(i);
                if (channel.channelNumber() == channelNumber) {
                    audioPlayerService.setAutoPlayEnabled(true);
                    if (audioPlayerService.tune(channel).isSuccessful()) {
                        if (tuneReqFromHmi) {
                            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
                        } else {
                            mLogUtility.info(SiriusServiceLogIds.CONTROLS_TUNE_TO_CHANNEL_STATUS,
                                    "unmute audio not called.");
                        }
                        saveTunedChannelData(channelNumber);
                        status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                    }
                    break;
                }
            }
        }
        String tuneStatus = (status == SiriusxmConstants.ApiResult.RESULT_FAIL ? SiriusxmConstants.API_RESULT_FAIL
                : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "tune Status : " + tuneStatus);
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_TUNE_TO_CHANNEL_SUCCESS_STATUS, "api status" + tuneStatus);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is to tune channel on source switch.
     */
    public void tuneOnSwitchSource() {
        String message;
        SiriusxmCommonInfo.getInstance().setChannelTunedStatus(true);
        if (SiriusxmCommonInfo.getInstance().isPresetTune()) {
            SiriusxmCommonInfo.getInstance().clearIsPresetTune();
            message = "isPresetTune value: " + SiriusxmCommonInfo.getInstance().isPresetTune();
        } else {
            ChannelInfo channelInfo = SiriusxmCommonInfo.getInstance().getCurrentChannelInfo();
            if (channelInfo != null) {
                message = "tuneOnSwitchSource ch no: " + channelInfo.getChannelNumber();
                tuneToChannel(channelInfo.getChannelNumber(), true);
            } else {
                message = "channelInfo is null";
            }
        }
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_TUNE_ON_SOURCE_SWITCH, message);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
    }

    /**
     * @brief  This method is called for requesting play state change.
     * @param  playState : Play state PlayState.PLAY, PlayState.PAUSE.
     * @param  isUnmuteAudio : Is unmute request from HMI.
     * @return Integer   : Int success or failure.
     */
    public int requestPlayState(int playState, boolean isUnmuteAudio) {
        TraceLog.entryLog();
        int result;
        switch (playState) {
            case SiriusxmConstants.PlayState.PLAY:
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "requestPlayState() called with: "
                        + "state = [PLAY]");
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_REQUEST_PLAY_STATE);
                result = play(isUnmuteAudio);
                break;
            case SiriusxmConstants.PlayState.PAUSE:
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "requestPlayState() called with: "
                        + "state = [PAUSE]");
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_REQUEST_PAUSE_STATE);
                result = pause();
                break;
            default:
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "requestPlayState() unexpected "
                        + "input - " + playState);
                result = RESULT_FAIL;
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_REQUEST_DEFAULT_STATE, new Integer[]{playState, result});
                break;
        }
        String status = (result == RESULT_FAIL ? SiriusxmConstants.API_RESULT_FAIL
                : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "requestPlayState() result: " + status);
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_REQUEST_STATUS, status);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called for requesting time shift change.
     * @param  timeShift : Time shift TimeShift.LIVE, TimeShift.FORWARD, TimeShift.BACKWARD.
     * @return Integer   : Int success or failure.
     */
    public int requestTimeShift(int timeShift) {
        TraceLog.entryLog();
        int result;
        switch (timeShift) {
            case SiriusxmConstants.TimeShift.LIVE:
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_REQUEST_TIME_SHIFT_LIVE);
                result = seekBuffer(new SeekItem(SeekItem.RelativeItem.Live));
                break;
            case SiriusxmConstants.TimeShift.FORWARD:
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_REQUEST_TIME_SHIFT_FORWARD);
                result = seekBuffer(new SeekItem(SeekItem.RelativeItem.NextCut));
                break;

            case SiriusxmConstants.TimeShift.BACKWARD:
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_REQUEST_TIME_SHIFT_BACKWARD);
                result = seekBuffer(new SeekItem(SeekItem.RelativeItem.PreviousCut));
                break;

            case SiriusxmConstants.TimeShift.BEGINNING_OF_BUFFER:
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_REQUEST_TIME_SHIFT_BEGINNING_OF_BUFFER);
                result = seekBuffer(new SeekItem(SeekItem.RelativeItem.BeginningOfBuffer));
                break;

            default:
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_REQUEST_TIME_SHIFT_DEFAULT, timeShift);
                result = RESULT_FAIL;
                break;
        }
        SiriusxmCommonInfo.getInstance().setLastSeekRequest(timeShift);
        SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
        String status = (result == RESULT_FAIL ? SiriusxmConstants.API_RESULT_FAIL
                : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "requestTimeShift() result: " + status);
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_REQUEST_TIME_SHIFT_STATUS, status);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called to get channel availability.
     * @param channelNumber : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    public boolean getChannelAvailability(long channelNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getChannelAvailability channelNumber = ["
                + channelNumber + "]");
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_GET_CHANNEL_AVAILABILITY,
                (int) channelNumber);
        boolean channelAvailable = false;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        VectorLiveChannel vectorLiveChannel = new VectorLiveChannel();
        if (userDataService.getChannels(vectorLiveChannel).isSuccessful()) {
            for (int i = 0; i < vectorLiveChannel.size(); i++) {
                LiveChannel channel = vectorLiveChannel.at(i);
                if (channel.channelNumber() == channelNumber) {
                    channelAvailable = true;
                    break;
                }
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "channelAvailable : "
                + channelAvailable);
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_CHANNEL_AVAILABLE_STATUS, channelAvailable);
        TraceLog.exitLog();
        return channelAvailable;
    }

    /**
     * @brief This method is called to set AutoPlayMode.
     * @param status : Audio auto play mode status.
     */
    public void setAutoPlayEnabled(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "setAutoPlayEnabled:" + status);
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        audioPlayerService.setAutoPlayEnabled(status);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will call the api to resume playing music.
     * @param isUnmuteAudio : Is mute request from HMI.
     * @return int : Api call status success or fail.
     */
    private int play(boolean isUnmuteAudio) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        if (isUnmuteAudio) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "isUneReqHmi is called");
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "isUnMuteReqHmi:false");
        }
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_REQUEST_STATUS, "un mute audio status:" + isUnmuteAudio);
        return audioPlayerService.resume().isSuccessful()
                ? SiriusxmConstants.ApiResult.RESULT_SUCCESS : RESULT_FAIL;
    }

    /**
     * @brief  This method will call the api to pause playing music.
     * @return int : Api call status success or fail.
     */
    private int pause() {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        return audioPlayerService.pause().isSuccessful()
                ? SiriusxmConstants.ApiResult.RESULT_SUCCESS : RESULT_FAIL;
    }

    /**
     * @brief  This method will call the api to seek buffer.
     * @param  seekItem : Emma object to seek. [constants {@link SeekItem.RelativeItem}]
     * @return int : Api call status success or fail.
     */
    private int seekBuffer(SeekItem seekItem) {
        //Display Seeking text in cluster device(IPC) on fast forward/rewind.
        mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MNGR_IPC_SEEK_BUFFER_ENTRY);
        if (SiriusxmCommonInfo.getInstance().getIsCurrentSource()) {
            IpcSiriusxmServiceManager.getInstance().notifySeekStatus();
        } else {
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_NOT_SXM_SOURCE, "seekBuffer");
        }
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        return audioPlayerService.seek(seekItem).isSuccessful()
                ? SiriusxmConstants.ApiResult.RESULT_SUCCESS : RESULT_FAIL;
    }

    /**
     * @brief  This method will call the api to stop play while EMMA shutdown.
     * @return int : Api call status success or fail.
     */
    public int stopPlay() {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        return audioPlayerService.stopPlay().isSuccessful()
                ? SiriusxmConstants.ApiResult.RESULT_SUCCESS : RESULT_FAIL;
    }

    /**
     * @brief  This method is called to tune next or previous channel.
     * @param  direction : HardKeyDirection next or previous.
     * @param  status : Status of API call.
     * @param  audioPlayerService : Variable to hold IAudioPlayerService.
     * @return int       : Api call status success or fail.
     */
    private int tuneNextOrPreChannel(@SiriusxmConstants.HardKeyDirection int direction, int status,
                                     IAudioPlayerService audioPlayerService, long currentChannelNumber) {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "hardKeyTuneChannel(direction): currentChannelNumber : " + currentChannelNumber);
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_GET_CHANNEL_NUMBER,
                "tuneNextOrPreChannel() " + (int) currentChannelNumber);
        LiveChannel nowPlayingChannel = new LiveChannel();
        new UserData().getChannelByChannelNumber(nowPlayingChannel, new UInt(currentChannelNumber));
        if (!nowPlayingChannel.isNull()) {
            LiveChannel liveChannel = new LiveChannel();
            if (direction == SiriusxmConstants.HardKeyDirection.NEXT) {
                nowPlayingChannel.getNextChannelByNumber(liveChannel);
            } else if (direction == SiriusxmConstants.HardKeyDirection.PREVIOUS) {
                nowPlayingChannel.getPreviousChannelByNumber(liveChannel);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "hardKeyTuneChannel(direction): Direction not expected");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "hardKeyTuneChannel(direction): Direction not expected");
            }
            audioPlayerService.setAutoPlayEnabled(true);
            if (!liveChannel.isNull()) {
                String liveChannelLogString = mLogChannelNumber + liveChannel.channelNumber();
                getLiveChannelLogs(liveChannel, SiriusxmConstants.INDEX);
                if (audioPlayerService.tune(liveChannel).isSuccessful()) {
                    SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
                    saveTunedChannelData(liveChannel.channelNumber());
                    status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "hardKeyTuneChannel(direction:  tune failed"
                                    + liveChannelLogString);
                    mLogUtility.info(SiriusServiceLogIds.CONTROLS_RECURSIVE_TUNE_CHANNEL_FAILED,
                            "tuneNextOrPreChannel() " + liveChannelLogString);
                }
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "hardKeyTuneChannel(direction): Channel null");
                mLogUtility.warn(SiriusServiceLogIds.CONTROLS_RECURSIVE_TUNE_LIVE_CHANNEL_IS_NULL,
                        "hardKeyTuneChannel(direction): Channel null");
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "hardKeyTuneChannel(direction): NowPlayingChannel is null");
            mLogUtility.warn(SiriusServiceLogIds.CONTROLS_NOW_PLAY_CHANNEL_IS_NULL,
                    "hardKeyTuneChannel(direction): NowPlayingChannel is null");
        }
        return status;
    }

    /**
     * @brief This method is used to seek next channel using hardkey.
     * @param audioPlayerService : Object of IAudioPlayerService.
     * @param currentChannelNumber : Channel number.
     */
    private void tuneNextChannelSeek(IAudioPlayerService audioPlayerService, long currentChannelNumber) {
        LiveChannel liveChannel = new LiveChannel();
        new UserData().getChannelByChannelNumber(liveChannel, new UInt(currentChannelNumber));
        audioPlayerService.setAutoPlayEnabled(true);
        if (!liveChannel.isNull()) {
            String liveChannelLogString = mLogChannelNumber + liveChannel.channelNumber();
            getLiveChannelLogs(liveChannel, SiriusxmConstants.INDEX);
            if (audioPlayerService.tune(liveChannel).isSuccessful()) {
                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
                saveTunedChannelData(liveChannel.channelNumber());
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "hardKeyTuneChannel(direction:  tune failed"
                                + liveChannelLogString);
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_RECURSIVE_TUNE_CHANNEL_FAILED,
                        "hardKeyTuneChannel(direction):  tune failed :"
                                + liveChannelLogString);
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "hardKeyTuneChannel(direction): Channel null");
            mLogUtility.warn(SiriusServiceLogIds.CONTROLS_RECURSIVE_TUNE_LIVE_CHANNEL_IS_NULL,
                    "hardKeyTuneChannel(direction): Channel null");
        }
    }

    /**
     * @brief  This method is called to log liva channel data.
     * @param  liveChannel : Variable to hold LiveChannel.
     */
    private void getLiveChannelLogs(LiveChannel liveChannel, int step) {
        String liveChannelLogString = mLogChannelNumber + liveChannel.channelNumber();
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_GET_LIVE_CHANNEL_NUMBER, liveChannelLogString);
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_GET_LIVE_CHANNEL_DETAILS,
                "LiveChannel Details ::  step : " + step
                        + " liveChannel.isSubscribed() :" + liveChannel.isSubscribed()
                        + " liveChannel.isFreeToAir() : " + liveChannel.isFreeToAir()
                        + " liveChannel.isInPresets() : " + liveChannel.isInPresets()
                        + " liveChannel.isLocked() : " + liveChannel.isLocked()
                        + " liveChannel.isMature() : " + liveChannel.isMature()
                        + " liveChannel.isInLineup() : " + liveChannel.isInLineup()
                        + " liveChannel.isUpsell() : " + liveChannel.isUpsell()
                        + " liveChannel.isSkipped() : " + liveChannel.isSkipped()
                        + " liveChannel.isChannelAvailable() : " + liveChannel.isChannelAvailable()
                        + " liveChannel.isInLineup() : " + liveChannel.isInLineup());
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "LiveChannel Details ::"
                + " step : " + step
                + liveChannelLogString
                + " liveChannel.isSubscribed() :" + liveChannel.isSubscribed()
                + " liveChannel.isFreeToAir() : " + liveChannel.isFreeToAir()
                + " liveChannel.isInPresets() : " + liveChannel.isInPresets()
                + " liveChannel.isLocked() : " + liveChannel.isLocked()
                + " liveChannel.isMature() : " + liveChannel.isMature()
                + " liveChannel.isInLineup() : " + liveChannel.isInLineup()
                + " liveChannel.isUpsell() : " + liveChannel.isUpsell()
                + " liveChannel.isSkipped() : " + liveChannel.isSkipped()
                + " liveChannel.isChannelAvailable() : " + liveChannel.isChannelAvailable()
                + " liveChannel.isInLineup() : " + liveChannel.isInLineup());
    }

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @return int       : Api call status success or fail.
     */
    public int hardKeyTuneChannel(@SiriusxmConstants.HardKeyDirection int direction) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_HARD_KEY_TUNE_CHANNEL_ENTRY);
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        long currentChannelNumber = getChannelNumber(audioPlayerService);
        status = tuneNextOrPreChannel(direction, status, audioPlayerService, currentChannelNumber);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "hardKeyTuneChannel(direction): hardKeyTuneChannel API Status : " + status);
        mLogUtility.warn(SiriusServiceLogIds.CONTROLS_NOW_PLAY_CHANNEL_API_STATUS,
                "hardKeyTuneChannel(direction): hardKeyTuneChannel API Status : " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     * @return int       : Api call status success or fail.
     */
    public int hardKeyTuneChannel(@SiriusxmConstants.HardKeyDirection int direction, int step) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_HARD_KEY_TUNE_CHANNEL_BY_STEP_ENTRY);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "hardKeyTuneChannel(direction, step): hardKeyTuneChannel direction : "
                        + direction + " step : " + step);
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        SiriusxmCommonInfo.getInstance().clearLoadingStateInfo();
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        final IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        long currentChannelNumber = getChannelNumber(audioPlayerService);
        status = hardKeyTuneKnobTuneChannel(step, status, audioPlayerService, userDataService,
                currentChannelNumber);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "hardKeyTuneChannel(direction, step): hardKeyTuneChannel API Status : " + status);
        mLogUtility.warn(SiriusServiceLogIds.CONTROLS_NOW_PLAY_CHANNEL_API_STATUS,
                "hardKeyTuneChannel(direction, step): hardKeyTuneChannel API Status : " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to tune channel with direction of seek.
     * @param  direction : HardKeyDirection next or previous.
     * @return int       : Api call status success or fail.
     */
    public int hardKeyTuneChannelBackGround(@SiriusxmConstants.HardKeyDirection int direction) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_HARD_KEY_TUNE_CHANNEL_ENTRY);
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        long currentChannelNumber;
        if (!mTimerIsRunning) {
            // Find the current playing channel number.
            getChannelNumber(audioPlayerService);
        }
        currentChannelNumber = findNextTunableChannelNumber(SiriusxmCommonInfo
                    .getInstance().getCurrentChannelNumber(), direction);

        SiriusxmCommonInfo.getInstance().setCurrentChannelNumber(currentChannelNumber);
        SiriusxmServiceManager.getInstance().getSiriusxmNotifications().notifyStatusBar(currentChannelNumber);
        killHardKeyTimer();
        hardKeyTimer(audioPlayerService, currentChannelNumber);
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (currentChannelNumber != SiriusxmConstants.ZERO_VALUE) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "hardKeyTuneChannel(direction): hardKeyTuneChannel API Status : " + status);
        mLogUtility.warn(SiriusServiceLogIds.CONTROLS_NOW_PLAY_CHANNEL_API_STATUS,
                "hardKeyTuneChannel(direction): hardKeyTuneChannel API Status : " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is used to find the next tunable channel number.
     * @param  currentChannelNumber : Currently playing channel number.
     * @param  direction            : Direction of tune scroll.
     * @return long : Channel number.
     */
    public long findNextTunableChannelNumber(long currentChannelNumber, int direction) {
        LiveChannel nowPlayingChannel = new LiveChannel();
        new UserData().getChannelByChannelNumber(nowPlayingChannel, new UInt(currentChannelNumber));
        long nextTunableChannelNumber = SiriusxmConstants.ZERO_VALUE;
        if (!nowPlayingChannel.isNull()) {
            LiveChannel liveChannel = new LiveChannel();
            if (direction == SiriusxmConstants.HardKeyDirection.NEXT) {
                nowPlayingChannel.getNextChannelByNumber(liveChannel);
            } else if (direction == SiriusxmConstants.HardKeyDirection.PREVIOUS) {
                nowPlayingChannel.getPreviousChannelByNumber(liveChannel);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "hardKeyTuneChannel(direction): Direction not expected");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "hardKeyTuneChannel(direction): Direction not expected");
            }
            if (!liveChannel.isNull()) {
                nextTunableChannelNumber = liveChannel.channelNumber();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "Live channel is null");
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "hardKeyTuneChannel(direction): NowPlayingChannel is null");
            mLogUtility.warn(SiriusServiceLogIds.CONTROLS_NOW_PLAY_CHANNEL_IS_NULL,
                    "hardKeyTuneChannel(direction): NowPlayingChannel is null");
        }
        return nextTunableChannelNumber;
    }

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     */
    public void hardKeyTuneChannelBackground(@SiriusxmConstants.HardKeyDirection int direction, int step) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_HARD_KEY_TUNE_CHANNEL_BY_STEP_ENTRY);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "hardKeyTuneChannel(direction, step): hardKeyTuneChannel direction : "
                        + direction + " step : " + step);
        long currentChannelNumber;
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        final IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        if (!mTimerIsRunning) {
            getChannelNumber(audioPlayerService);
        }
        currentChannelNumber = findNextChannelNumber(SiriusxmCommonInfo
                .getInstance().getCurrentChannelNumber(), userDataService, step);
        killHardKeyTimer();
        tuneKnobTimer(audioPlayerService, currentChannelNumber, step);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to find the next channel number.
     * @param currentChannelNumber : Currently playing channel number.
     * @param userDataService : Object of IUserDataService
     * @param step : Step size.
     */
    public long findNextChannelNumber(long currentChannelNumber, IUserDataService userDataService, int step) {
        LiveChannel nowPlayingChannel = new LiveChannel();
        new UserData().getChannelByChannelNumber(nowPlayingChannel, new UInt(currentChannelNumber));
        long nextChannelNumber = SiriusxmConstants.ZERO_VALUE;
        if (!nowPlayingChannel.isNull()) {
            LiveChannel liveChannel = new LiveChannel();
            VectorLiveChannel vectorLiveChannel = new VectorLiveChannel();
            if (userDataService.getChannels(vectorLiveChannel).isSuccessful()
                    && !vectorLiveChannel.isNull()
                    && vectorLiveChannel.size() > SiriusxmConstants.ZERO_VALUE) {
                long tunableChannel = getTunableChannelIndex(vectorLiveChannel, currentChannelNumber, step);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "hardKeyTuneKnobTuneChannel :: tunableChannel " + tunableChannel);
                liveChannel = vectorLiveChannel.at(tunableChannel);
            }
            if (!liveChannel.isNull()) {
                nextChannelNumber = liveChannel.channelNumber();
                SiriusxmCommonInfo.getInstance().setCurrentChannelNumber(nextChannelNumber);
                SiriusxmServiceManager.getInstance().getSiriusxmNotifications().notifyStatusBar(currentChannelNumber);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Live channel is null");
            }
        }
        return nextChannelNumber;
    }

    /**
     * @brief This method is used to tune channel using tune knob in background.
     * @param audioPlayerService   : Object of IAudioPlayerService.
     * @param currentChannelNumber : Current playing channel number
     * @param step                 : Step size.
     */
    public void hardKeyTuneKnobTuneChannelBackground(IAudioPlayerService audioPlayerService,
                                                     long currentChannelNumber, int step) {
        LiveChannel liveChannel = new LiveChannel();
        new UserData().getChannelByChannelNumber(liveChannel, new UInt(currentChannelNumber));
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (!liveChannel.isNull()) {
            String liveChannelLogString = mLogChannelNumber + liveChannel.channelNumber();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "hardKeyTuneKnobTuneChannel :: " + liveChannelLogString);
            getLiveChannelLogs(liveChannel, step);
            if (audioPlayerService.tune(liveChannel).isSuccessful()) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "hardKeyTuneKnobTuneChannel tune :: success");
                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
                saveTunedChannelData(liveChannel.channelNumber());
                status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                        .onNotifyUpdateLowestIndexPreset();
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "hardKeyTuneKnobTuneChannel tune:: failed");
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "hardKeyTuneChannel(direction, step):  tune failed"
                                + liveChannelLogString);
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_RECURSIVE_TUNE_CHANNEL_FAILED,
                        "hardKeyTuneChannel(direction, step):  tune failed :"
                                + liveChannelLogString);
                //Calls if channel fails to tune (mostly if currently tuned channel is not subscribed)
                tuneNextOrPreChannel(getStepDirection(step), status,
                        audioPlayerService, liveChannel.channelNumber());
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "hardKeyTuneChannel(direction, step): Channel null");
            mLogUtility.warn(SiriusServiceLogIds.CONTROLS_RECURSIVE_TUNE_LIVE_CHANNEL_IS_NULL,
                    "hardKeyTuneChannel(direction, step): Channel null ");
        }
    }

    /**
     * @brief  TThis method is called to tune channel using hard key.
     * @param  step                     : Step size.
     * @param  status                   : Status of API.
     * @param  audioPlayerService       : variable to hold audioPlayerService.
     * @param  userDataService          : variable to hold userDataService.
     * @return int                      : Api call status success or fail.
     */
    private int hardKeyTuneKnobTuneChannel(int step, int status, IAudioPlayerService audioPlayerService,
                                     IUserDataService userDataService, long currentChannelNumber) {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "hardKeyTuneChannel(direction, step): currentChannelNumber : " + currentChannelNumber);
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_GET_CHANNEL_NUMBER,
                "hardKeyTuneKnobTuneChannel() " + (int) currentChannelNumber);
        LiveChannel nowPlayingChannel = new LiveChannel();
        new UserData().getChannelByChannelNumber(nowPlayingChannel, new UInt(currentChannelNumber));
        if (!nowPlayingChannel.isNull()) {
            LiveChannel liveChannel = new LiveChannel();
            VectorLiveChannel vectorLiveChannel = new VectorLiveChannel();
            if (userDataService.getChannels(vectorLiveChannel).isSuccessful()
                    && !vectorLiveChannel.isNull()
                    && vectorLiveChannel.size() > SiriusxmConstants.ZERO_VALUE) {
                long tunableChannel = getTunableChannelIndex(vectorLiveChannel, currentChannelNumber, step);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "hardKeyTuneKnobTuneChannel :: tunableChannel " + tunableChannel);
                liveChannel = vectorLiveChannel.at(tunableChannel);
            }
            if (!liveChannel.isNull()) {
                String liveChannelLogString = mLogChannelNumber + liveChannel.channelNumber();
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "hardKeyTuneKnobTuneChannel :: " + liveChannelLogString);
                getLiveChannelLogs(liveChannel, step);
                if (audioPlayerService.tune(liveChannel).isSuccessful()) {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "hardKeyTuneKnobTuneChannel :: success");
                    SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
                    saveTunedChannelData(liveChannel.channelNumber());
                    status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                    SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                            .onNotifyUpdateLowestIndexPreset();
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "hardKeyTuneKnobTuneChannel :: failed");
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "hardKeyTuneChannel(direction, step):  tune failed"
                                    + liveChannelLogString);
                    mLogUtility.info(SiriusServiceLogIds.CONTROLS_RECURSIVE_TUNE_CHANNEL_FAILED,
                            "hardKeyTuneKnobTuneChannel() " + liveChannelLogString);
                    //Calls if channel fails to tune (mostly if currently tuned channel is not subscribed)
                    tuneNextOrPreChannel(getStepDirection(step), status,
                            audioPlayerService, liveChannel.channelNumber());
                }
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "hardKeyTuneChannel(direction, step): Channel null");
                mLogUtility.warn(SiriusServiceLogIds.CONTROLS_RECURSIVE_TUNE_LIVE_CHANNEL_IS_NULL,
                        "hardKeyTuneChannel(direction, step): Channel null ");
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "hardKeyTuneChannel(direction, step): NowPlayingChannel is null");
            mLogUtility.warn(SiriusServiceLogIds.CONTROLS_NOW_PLAY_CHANNEL_IS_NULL,
                    "hardKeyTuneChannel(direction, step): NowPlayingChannel is null");
        }
        return status;
    }

    /**
     * @brief  This method is get step direction.
     * @param  step : Step size.
     * @return int : direction value.
     */
    private int getStepDirection(int step) {
        TraceLog.entryLog();
        int directionValue;
        if (step < 0) {
            directionValue = SiriusxmConstants.HardKeyDirection.PREVIOUS;
        } else if (step > 0) {
            directionValue = SiriusxmConstants.HardKeyDirection.NEXT;
        } else {
            directionValue = SiriusxmConstants.ZERO_VALUE;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "getStepDirection :: directionValue " + directionValue);
        TraceLog.exitLog();
        return directionValue;
    }

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  vectorLiveChannel : Object for the VectorLiveChannel class.
     * @param  currentChannelNumber : Current channel number.
     * @param  step : Step size.
     * @return long : Tunable channel index.
     */
    private long getTunableChannelIndex(VectorLiveChannel vectorLiveChannel, long currentChannelNumber,
                                        int step) {
        long size = vectorLiveChannel.size();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "getTunableChannelIndex :: vectorLiveChannel.size() " + size);
        int currentIndex;
        for (currentIndex = 0; currentIndex < size; currentIndex++) {
            if (vectorLiveChannel.at(currentIndex).channelNumber() == currentChannelNumber) {
                // Got index for current channel, "currentIndex"
                break;
            }
        }
        // Adding step value to current index.
        currentIndex = currentIndex + step;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "getTunableChannelIndex :: currentIndex " + currentIndex);

        if (step > SiriusxmConstants.ZERO_VALUE) {
            // Step towards right
            if (currentIndex >= size) {
                // if index more than size go to the first item index (channel number 1 + step value)
                currentIndex = SiriusxmConstants.ONE_VALUE + (step - SiriusxmConstants.ONE_VALUE);
            }
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "getTunableChannelIndex :: towards right currentIndex " + currentIndex);
        } else if (step < SiriusxmConstants.ZERO_VALUE) {
            // Step toward left
            if (currentIndex <= SiriusxmConstants.ZERO_VALUE) {
                // if index is less than one, go to the last item index
                currentIndex = (int) (size - Math.abs(step));
            }
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "getTunableChannelIndex :: towards left currentIndex " + currentIndex);
        } else {
            // Step value is zero
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "getTunableChannelIndex :: step value zero" + currentIndex);
        }
        return currentIndex;
    }

    /**
     * @brief  This method is called to get current channel info.
     * @param  audioPlayerService : Emma audio player data service.
     * @return long               : The current channel number.
     */
    private long getChannelNumber(IAudioPlayerService audioPlayerService) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_GET_CHANNEL_NUMBER_ENTRY);
        long number = DEFAULT_CHANNEL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        LiveChannel liveChannel = new LiveChannel();
        PlayableItemInfo itemInfo = new PlayableItemInfo();

        if (userDataService.getLastChannel(itemInfo).isSuccessful()
                && itemInfo.getPlayableItemType() == PlayableItemInfo.PlayableItemType.LiveChannel
                && itemInfo.getLiveChannel(liveChannel) == Status.OK
                && !liveChannel.isNull()) {
            number = liveChannel.channelNumber();
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "userDataService.getLastChannel failed");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "userDataService.getLastChannel failed");
        }
        if (number == DEFAULT_CHANNEL
                && audioPlayerService.getTuneRequest(itemInfo).isSuccessful()
                && itemInfo.getPlayableItemType() == PlayableItemInfo.PlayableItemType.LiveChannel
                && itemInfo.getLiveChannel(liveChannel) == Status.OK
                && !liveChannel.isNull()) {
            number = liveChannel.channelNumber();
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "audioPlayerService.getTuneRequest failed"
                    + " or get last channel number success");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "audioPlayerService.getTuneRequest failed "
                    + " or get last channel number success");
        }
        SiriusxmCommonInfo.getInstance().setCurrentChannelNumber(number);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getChannelNumber : " + number);
        mLogUtility.info(SiriusServiceLogIds.CONTROLS_GET_CHANNEL_NUMBER, "getChannelNumber :" + (int) number);
        TraceLog.exitLog();
        return number;
    }

    /**
     * @brief  This method is called switch broadcast between home and away team.
     * @param  broadCastTeam : Which team broadcast to be tuned. (BroadCast[AWAY,HOME])
     * @return int           : The status of the api call.
     */
    public int tuneToTeamBroadcast(int broadCastTeam) {
        TraceLog.entryLog();
        int apiStatus = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        NowPlayingInformationType nowPlayingInformationType = new NowPlayingInformationType();
        if (!audioPlayerService.nowPlayingInformationType(nowPlayingInformationType).isSuccessful()) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "nowPlayingInformationType not successful");
        } else {
            if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.SportsChannel) {
                apiStatus = getNowplayingSportsChannelInfo(audioPlayerService, broadCastTeam);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "NowPlayingInformation isn't a SportsChannel");
            }
        }
        TraceLog.exitLog();
        return apiStatus;
    }

    /**
     * @brief  This method is called from tuneToTeamBroadcast.
     * @param  audioPlayerService : Object of IAduioPlayerService class.
     * @param  broadCastTeam : Which team broadcast to be tuned. (BroadCast[AWAY,HOME])
     * @return int           : The status of the api call.
     */
    private int getNowplayingSportsChannelInfo(IAudioPlayerService audioPlayerService, int broadCastTeam) {
        int apiStatus = SiriusxmConstants.ApiResult.RESULT_FAIL;
        NowPlayingSportsChannelInformation nowPlayingSportsInfo = new NowPlayingSportsChannelInformation();
        if (audioPlayerService.getNowPlayingSportsChannelInformation(nowPlayingSportsInfo).isSuccessful()) {
            SportsEvent sportsEvent = new SportsEvent();
            if (nowPlayingSportsInfo.getSportsEvent(sportsEvent) == Status.OK) {
                AsyncStatus status;
                status = getHomeAwayTeamAsyncStatus(broadCastTeam, sportsEvent);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "sportsEvent get"
                                + (broadCastTeam == SiriusxmConstants.BroadCast.HOME ? "Home" : "Away")
                                + "TeamAsync "
                                + (status != AsyncStatus.Error ? "not error" : "on error"));
                apiStatus = (status != AsyncStatus.Error
                        ? SiriusxmConstants.ApiResult.RESULT_SUCCESS
                        : SiriusxmConstants.ApiResult.RESULT_FAIL);
                mLogUtility.info(SiriusServiceLogIds.CONTROLS_TUNE_TEAM_BROADCAST_STATUS, apiStatus);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "getSportsEvents not successful");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "getNowPlayingSportsChannelInformation not successful");
        }
        return apiStatus;
    }

    /**
     * @brief  This method is called to get the status of Home or Away team async status.
     * @param  broadCastTeam : Which team broadcast to be tuned. (BroadCast[AWAY,HOME])
     * @param  sportsEvent : Current sports event.
     * @return AsyncStatus           : The status of the api call.
     */
    private AsyncStatus getHomeAwayTeamAsyncStatus(int broadCastTeam, SportsEvent sportsEvent) {
        AsyncStatus status;
        if (broadCastTeam == SiriusxmConstants.BroadCast.AWAY) {
            status = sportsEvent.getHomeTeamAsync(tuneTeam());
        } else {
            status = sportsEvent.getAwayTeamAsync(tuneTeam());
        }
        return status;
    }

    /**
     * @brief  This method is used to called to get sports team.
     * @return SportsTeam : Emma object for live channel.
     */
    private SportsTeam tuneTeam() {
        TraceLog.entryLog();
        SportsTeam sportsTeam = new SportsTeam() {
            @Override
            public void onResult() {
                super.onResult();
                boolean tuneStatus = false;
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "tuneTeam onResult status: " + status().toString());
                if (status() == AsyncStatus.OK && !isNull()) {
                    LiveChannel channel = new LiveChannel();
                    if (getChannel(channel) == Status.OK) {
                        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
                        tuneStatus = audioPlayerService.tune(channel).isSuccessful();
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "tune[" + channel.channelNumber() + "] "
                                        + (tuneStatus ? "Success" : "Failed"));
                        unMuteAudio(tuneStatus);
                    } else {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "getChannel failed");
                    }
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "status() == AsyncStatus.OK && !isNull() failed");
                }
                String status = (tuneStatus ? SiriusxmConstants.API_RESULT_FAIL
                        : SiriusxmConstants.API_RESULT_SUCCESS);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "tuneTeam " + status);
                mLogUtility.info(SiriusServiceLogIds.BROWSE_TUNE_TEAM_BROADCAST, status);
            }
        };
        TraceLog.exitLog();
        return sportsTeam;
    }

    /**
     * @brief  Method is used to Un mute the audio.
     * @param  tuneStatus : Status of the currently tuned channel.
     */
    private void unMuteAudio(boolean tuneStatus) {
        if (tuneStatus) {
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
        }
    }

    /**
     * @brief This method is used to save tuned channel info for fallback cases.
     *        Intended for fallback use only.
     * @param channelNumber : Current tuned channel number.
     */
    private void saveTunedChannelData(long channelNumber) {
        IUserDataService iUserDataService = ServiceUtil.getUserDataService(mServiceManager);
        LiveChannel liveChannel = new LiveChannel();
        if (iUserDataService.getChannelByChannelNumber(new UInt(channelNumber), liveChannel).isSuccessful()) {
            ChannelData channelData = new ChannelData(
                    liveChannel.channelNumber(),
                    liveChannel.name(),
                    FwImages.getChannelLogoUri(liveChannel.channelNumber()).toString(), liveChannel.shortName());
            SiriusxmCommonInfo.getInstance().setLoadingStateInfo(channelData);
        }
    }

    /**
     * @brief Method for hard key tuning using seek.
     * @param audioPlayerService : Object of IAudioPlayerService.
     * @param channelNumber : Channel number to be tuned.
     */
    private void hardKeyTimer(IAudioPlayerService audioPlayerService, long channelNumber) {
        mTimerIsRunning = true;
        SiriusxmCommonInfo.getInstance().setSeekUpTuning(true);
        new Handler(Looper.getMainLooper()).post(() -> mHardKeyTimer = new CountDownTimer(
                SiriusxmConstants.SXM_TUNE_DELAY,
                SiriusxmConstants.TUNE_TIMER_INTERVAL) {
            /**
             * @brief This method used count the timer.
             * @param millisUntilFinished : The amount of time until finished.
             */
            public void onTick(long millisUntilFinished) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Milliseconds finished: " + millisUntilFinished);
            }

            /**
             * @brief  Callback fired when the time is up.
             */
            public void onFinish() {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "executeRestart executed");
                if (SiriusxmCommonInfo.getInstance().isSeekUpTuning()) {
                    tuneNextChannelSeek(audioPlayerService, channelNumber);
                    mTimerIsRunning = false;
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Seek tuning not required");
                }
                cancel();
            }
        }.start());
    }

    /**
     * @brief This method is used to remove the hardkey timer.
     */
    public void killHardKeyTimer() {
        if (mHardKeyTimer != null) {
            mTimerIsRunning = false;
            mHardKeyTimer.cancel();
            mHardKeyTimer = null;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mHardKeyTimer is null");
        }
        if (mTuneKnobTimer != null) {
            mTimerIsRunning = false;
            mTuneKnobTimer.cancel();
            mTuneKnobTimer = null;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mTuneKnobTimer is null");
        }
    }

    /**
     * @brief Method for hard key tuning using seek.
     * @param audioPlayerService : Object of IAudioPlayerService.
     * @param channelNumber : Channel number to be tuned.
     * @param step : Step size for tune knob.
     */
    private void tuneKnobTimer(IAudioPlayerService audioPlayerService, long channelNumber,
                               int step) {
        mTimerIsRunning = true;
        SiriusxmCommonInfo.getInstance().setTuneKnobTuning(true);
        new Handler(Looper.getMainLooper()).post(() -> mHardKeyTimer = new CountDownTimer(
                SiriusxmConstants.SXM_TUNE_DELAY,
                SiriusxmConstants.TUNE_TIMER_INTERVAL) {
            /**
             * @brief This method used count the timer.
             * @param millisUntilFinished : The amount of time until finished.
             */
            public void onTick(long millisUntilFinished) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Milliseconds finished: " + millisUntilFinished);
            }

            /**
             * @brief  Callback fired when the time is up.
             */
            public void onFinish() {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "tuneKnobTimer executed");
                if (SiriusxmCommonInfo.getInstance().isTuneKnobTuning()) {
                    hardKeyTuneKnobTuneChannelBackground(audioPlayerService, channelNumber, step);
                    mTimerIsRunning = false;
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Seek tuning not required");
                }
                cancel();
            }
        }.start());
    }

}
