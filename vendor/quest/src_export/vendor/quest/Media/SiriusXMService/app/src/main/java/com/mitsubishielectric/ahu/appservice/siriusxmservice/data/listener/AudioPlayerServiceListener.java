/*
* @file      AudioPlayerServiceListener.java
* @brief     This is the stub class for callbacks from Siriusxm Framework AudioPlayerService.
* @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
*            ALL RIGHTS RESERVED
* @author    Archana
*/

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.EQUAL;

import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwImages;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.IpcSiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceManagerWatcher;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCpuComManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.AntennaState;
import com.siriusxm.emma.generated.AntennaStateChangeEvent;
import com.siriusxm.emma.generated.ApiNeriticLink;
import com.siriusxm.emma.generated.AudioRecoveryState;
import com.siriusxm.emma.generated.AudioRecoveryStateChangeEvent;
import com.siriusxm.emma.generated.ChannelCutChangeEvent;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.MediaController;
import com.siriusxm.emma.generated.NowPlayingInformationType;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.NowPlayingUpdate;
import com.siriusxm.emma.generated.PlayStateChangeEvent;
import com.siriusxm.emma.generated.PlayableItemInfo;
import com.siriusxm.emma.generated.SatIpIndicator;
import com.siriusxm.emma.generated.SatIpIndicatorType;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.SignalState;
import com.siriusxm.emma.generated.SignalStateChangeEvent;
import com.siriusxm.emma.generated.SoundStateChangeEvent;
import com.siriusxm.emma.generated.SoundStateScalar;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.TuneRequestEvent;
import com.siriusxm.emma.generated.TuneRequestStartedEvent;

/**
 * @brief Callbacks from Siriusxm Framework AudioPlayerService.
 */
public class AudioPlayerServiceListener extends IServiceListener {

    /**
     * Member variable for keeping the instance of ServiceManager.
     */
    private ServiceManager mServiceManager;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of IServiceListenerWeakPtr.
     */
    private IServiceListenerWeakPtr mWeakPtr;

    /**
     * Member variable for keeping the nowplayingupdate event receive flag value.
     */
    private boolean mNowPlayUpdateFlag = false;

    /**
     * @brief This is the default constructor for AudioPlayerServiceListener.
     */
    public AudioPlayerServiceListener(ServiceManager serviceManager) {
        mServiceManager = serviceManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief This method notified when on service state update is happened.
     * @param state :The state of the service.
     */
    @Override
    public void onServiceStateUpdate(ServiceState state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "AudioPlayerServiceListener onServiceStateUpdate "
                + state.toString());
        mLogUtility.info(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_SERVICE_UPDATED,
                "AudioPlayerServiceListener onServiceStateUpdate" + state.toString());
        SiriusxmExtendedServiceManager.getInstance()
                .onServiceStateUpdate(ServiceManagerWatcher.AUDIO_SERVICE_ID, state);
        TraceLog.exitLog();
    }

    /**
     * @brief This method triggered for service events from emma for audio player service.
     * @param event : ServiceEvent
     */
    @Override
    public void onUpdate(ServiceEvent event) {
        TraceLog.entryLog();
        if (event != null) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "event name: " + event.getName());
            mLogUtility.info(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_SERVICE_UPDATED,
                    event.getName());
            if (NowPlayingUpdate.compare(event) == EQUAL) {
                long fencingToken = SiriusxmCommonInfo.getInstance().incrementAndGetFencingToken();
                int playState = SiriusxmCommonInfo.getInstance().getPlayState();
                mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_REQUEST_PLAY_STATE, "onUpdate()" + playState);
                if (playState != SiriusxmConstants.PlayState.PAUSE) {
                    updateNowPlaying(fencingToken);
                }
            } else if (PlayStateChangeEvent.compare(event) == EQUAL) {
                handlePlayStateChangeEvent(PlayStateChangeEvent.typeCast(event));
            } else if (TuneRequestEvent.compare(event) == EQUAL) {
                handleTuneRequestEvent();
            } else if (AudioRecoveryStateChangeEvent.compare(event) == EQUAL) {
                handleAudioRecoveryStateChangeEvent(AudioRecoveryStateChangeEvent.typeCast(event));
            } else if (SignalStateChangeEvent.compare(event) == EQUAL) {
                handleEvent(SignalStateChangeEvent.typeCast(event));
            } else if (AntennaStateChangeEvent.compare(event) == EQUAL) {
                handleAntennaEvent(AntennaStateChangeEvent.typeCast(event));
            } else if (ChannelCutChangeEvent.compare(event) == EQUAL) {
                handleEvent(ChannelCutChangeEvent.typeCast(event));
            } else if (TuneRequestStartedEvent.compare(event) == EQUAL) {
                handleEvent();
                // CACDF-114223 : for clearing fault event after sat module error
                SiriusxmCommonInfo.getInstance()
                        .setFaultEvent(SiriusxmConstants.FaultEvent.NO_FAULT_ERROR);
            } else if (SoundStateChangeEvent.compare(event) == EQUAL) {
                handleEvent(SoundStateChangeEvent.typeCast(event));
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "onUpdate.not handled");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This method is called for registering audioPlayerService.
     */
    public void registerListener() {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        mWeakPtr = new IServiceListenerWeakPtr(this);
        String message;
        if (!audioPlayerService.addServiceListener(mWeakPtr).isSuccessful()) {
            message = "Error in registerListener";
        } else {
            message = "Successful registerListener";
        }
        mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_REGISTER_LISTENER, message);
    }

    /**
     * @brief This method is called for removing audioPlayerService.
     */
    public void removeListener() {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        mWeakPtr = new IServiceListenerWeakPtr(this);
        String message;
        if (!audioPlayerService.removeServiceListener(mWeakPtr).isSuccessful()) {
            message = "Error in removeListener";
        } else {
            message = "Successful removeListener";
        }
        mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_REMOVE_LISTENER, message);
    }

    /**
     * @brief This method is called getting the nowplay information type and its details.
     * @param fencingToken : Live channel details and metadata info.
     */
    private void updateNowPlaying(long fencingToken) {
        TraceLog.entryLog();
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        NowPlayingInformationType nowPlayingInformationType = new NowPlayingInformationType();
        if (!audioPlayerService.nowPlayingInformationType(nowPlayingInformationType).isSuccessful()) {
            mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_NOW_PLAYING,
                    "nowPlayingInformationType not successful");
        } else {
            String type = " Now Playing type" + nowPlayingInformationType.get().toString();
            mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_META_DATA_CHANGE, type);
            if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.LiveChannel) {
                updateNowPlayingLiveChannel(audioPlayerService, fencingToken);
            } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.SportsChannel) {
                updateNowPlayingSportsChannel(audioPlayerService, fencingToken);
            } else {
                mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_NOW_PLAYING,
                        "not handled");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called getting the nowplay SportsChannel information type and its details.
     * @param audioPlayerService : Object for the IAudioPlayerService class.
     * @param fencingToken : Live channel details and metadata info.
     */
    private void updateNowPlayingSportsChannel(IAudioPlayerService audioPlayerService, long fencingToken) {
        NowPlayingSportsChannelInformation nowPlayingSportsInfo = new NowPlayingSportsChannelInformation();
        if (audioPlayerService.getNowPlayingSportsChannelInformation(nowPlayingSportsInfo).isSuccessful()) {
            SportsEvent sportsEvent = new SportsEvent();
            LiveChannel liveChannel = new LiveChannel();
            if (nowPlayingSportsInfo.getSportsEvent(sportsEvent) == Status.OK
                    && nowPlayingSportsInfo.getChannel(liveChannel) == Status.OK) {
                if (liveChannel.channelNumber() != SxmConstants.ZERO) {
                    SiriusxmObjectConverter.getInstance()
                            .convertToSportsChannelInfo(
                                    nowPlayingSportsInfo,
                                    sportsEvent,
                                    liveChannel,
                                    fencingToken);
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "Sports Channel number is 0");
                    mLogUtility.info(SiriusServiceLogIds.UPDATE_NOW_PLAYING_CHANNEL_ZERO, "Sports Channel number is 0");
                }
            } else {
                mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_NOW_PLAYING,
                        "getSportsEvents not successful");
            }
        } else {
            mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_NOW_PLAYING,
                    "getNowPlayingSportsChannelInformation not successful");
        }
    }

    /**
     * @brief This method is called getting the nowplay LiveChannel information type and its details.
     * @param audioPlayerService : Object for the IAudioPlayerService class.
     * @param fencingToken : Live channel details and metadata info.
     */
    private void updateNowPlayingLiveChannel(IAudioPlayerService audioPlayerService, long fencingToken) {
        NowPlayingLiveChannelInformation nowPlayingLiveChannelInformation
                = new NowPlayingLiveChannelInformation();
        if (!audioPlayerService.getNowPlayingLiveChannelInformation(nowPlayingLiveChannelInformation)
                .isSuccessful()) {
            mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_NOW_PLAYING,
                    "getNowPlayingLiveChannelInformation not successful");
            return;
        }
        LiveChannel liveChannel = new LiveChannel();
        if (nowPlayingLiveChannelInformation.getChannel(liveChannel) != Status.OK) {
            mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_NOW_PLAYING,
                    "nowPlayingLiveChannelInformation.getChannel not successful");
        } else {
            mLogUtility.info(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_NOW_PLAYING,
                    "nowPlayingLiveChannelInformation success");
            if (liveChannel.channelNumber() != SxmConstants.ZERO) {
                SiriusxmObjectConverter.getInstance()
                        .convertToChannelInfo(
                                liveChannel,
                                nowPlayingLiveChannelInformation,
                                fencingToken);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "Live Channel number is 0");
                mLogUtility.info(SiriusServiceLogIds.UPDATE_NOW_PLAYING_CHANNEL_ZERO,
                        "Live Channel number is 0");
            }
        }
    }

    /**
     * @brief This method is used to handle the play state change event.
     * @param playStateChangeEvent : The play state event from emma.
     */
    private void handlePlayStateChangeEvent(PlayStateChangeEvent playStateChangeEvent) {
        MediaController.PlayState playState = playStateChangeEvent.getData();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "PlayState: " + playState.toString());
        mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_HANDLE_PLAY_STATE_CHANGE_EVENT,
                playState.toString(), "PlayState");
        if (MediaController.PlayState.Playing.toString().equals(playState.toString())) {
            SiriusxmCommonInfo.getInstance().setPlayState(SiriusxmConstants.PlayState.PLAY);
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications().notifyPlayState(SiriusxmConstants.PlayState.PLAY);
            updatePlayHeadControls();
            if (mNowPlayUpdateFlag) {
                if (SiriusxmCommonInfo.getInstance().getIsCurrentSource()) {
                    IpcSiriusxmServiceManager.getInstance().notifyMetadataInfoStatus(
                        SiriusxmCommonInfo.getInstance().getMetadataInfo());
                } else {
                    mLogUtility.warn(SiriusServiceLogIds
                                    .AUDIO_PLAYER_SERVICE_LISTENER_HANDLE_PLAY_STATE_CHANGE_EVENT,
                          "Current source");
                }
                mNowPlayUpdateFlag = false;
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Playstate changeevent :"
                        + " flag value is false and not invoke IPC method");
            }
        } else if (MediaController.PlayState.Paused.toString().equals(playState.toString())) {
            SiriusxmCommonInfo.getInstance().setPlayState(SiriusxmConstants.PlayState.PAUSE);
            mNowPlayUpdateFlag = true;
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications().notifyPlayState(SiriusxmConstants.PlayState.PAUSE);
        } else if (MediaController.PlayState.Seek.toString().equals(playState.toString())) {
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications()
                    .notifyTimeShift(SiriusxmCommonInfo.getInstance().getLastSeekRequest());
        } else {
            SiriusxmCommonInfo.getInstance().setPlayState(SiriusxmConstants.PlayState.UNKNOWN);
        }
    }

    /**
     * @brief This method is called to handle the tune request event.
     */
    private void handleTuneRequestEvent() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "TuneRequestEvent "
                + SiriusxmCommonInfo.getInstance().getIsNeriticTuning());
        mLogUtility.info(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_HANDLE_TUNE_REQUEST);
        SiriusxmCommonInfo.getInstance().setCurrentChannelInfo(null);
        SiriusxmCommonInfo.getInstance().setChannelInfoForDirectTune(null);
        SiriusxmCommonInfo.getInstance().setMetadataInfo(null);
        SiriusxmCommonInfo.getInstance().setCurrentChannelAvailability(true);
        SiriusxmServiceManager.getInstance()
                .getSiriusxmNotifications()
                .onNotifyTuneRequestEvent(SiriusxmConstants.ApiResult.RESULT_SUCCESS,
                        SiriusxmCommonInfo.getInstance().getIsNeriticTuning());
        SiriusxmCommonInfo.getInstance().setIsNeriticTuning(false);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to handle the audio recovery state change event.
     * @param audioRecoveryStateChangeEvent : Event given from emma.
     */
    private void handleAudioRecoveryStateChangeEvent(AudioRecoveryStateChangeEvent
                                                             audioRecoveryStateChangeEvent) {
        TraceLog.entryLog();
        AudioRecoveryState audioRecoveryState = audioRecoveryStateChangeEvent.getData();
        if (audioRecoveryState != null) {
            AudioRecoveryState.BufferingState bufferingState = audioRecoveryState
                    .getBufferingStateType().get();
            AudioRecoveryState.ErrorState errorState = audioRecoveryState.getErrorStateType().get();
            String bufferState = bufferingState.toString();
            String errState = errorState.toString();
            mLogUtility.info(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_AUDIO_RECOVERY_STATE,
                    bufferState + " " + errState);
            String logMessage = "AudioRecoveryStateChangeEvent : ";
            if (bufferingState == AudioRecoveryState.BufferingState.Buffering
                    && errorState == AudioRecoveryState.ErrorState.Connectivity) {
                // Sustained Audio loss : Signal Lost, Attempting to reconnect...
                logMessage += "Sustained Audio loss";
                updateAudioAvailability(false, false);
            } else if (bufferingState == AudioRecoveryState.BufferingState.Failed) {
                if (errorState == AudioRecoveryState.ErrorState.Network) {
                    // Audio Time out IP: Something went wrong, please try again shortly..
                    logMessage += "Audio Time out IP";
                    updateAudioAvailability(false, true);
                } else if (errorState == AudioRecoveryState.ErrorState.System) {
                    // Audio Time out SAT: Something went wrong, please try again shortly..
                    logMessage += "Audio Time out SAT";
                    IpcSiriusxmServiceManager.getInstance().notifyChannelInfoErrorStatus();
                    mLogUtility.info(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_AUDIO_RECOVERY_STATE,
                            "audio time out");
                    updateAudioAvailability(false, true);
                } else {
                    logMessage += "BufferingState.Failed UnHandled state";
                }
            } else if (bufferingState == AudioRecoveryState.BufferingState.OK
                    && errorState == AudioRecoveryState.ErrorState.None) {
                // Audio errors cleared, resumed normal activity.
                logMessage += "Audio errors cleared";
                updateAudioAvailability(true, false);
            } else {
                logMessage += "UnHandled state";
            }
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logMessage);
            mLogUtility.info(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_AUDIO_RECOVERY_STATE,
                    logMessage);
        } else {
            mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_AVAILABLITY_EVENT_STATUS,
                    "audioRecoveryStateChangeEvent.getData() is NULL ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method updates the functionalities based on audio availability.
     * @param isAudioAvailable : Audio availability status.
     * @param isAudioTimeOut : audio loss occurred due to timeout.
     */
    private void updateAudioAvailability(boolean isAudioAvailable, boolean isAudioTimeOut) {
        SiriusxmCommonInfo.getInstance().setAudioAvailable(isAudioAvailable);
        SiriusxmCommonInfo.getInstance().setAudioTimeOut(isAudioTimeOut);
        SiriusxmServiceManager.getInstance()
                .getSiriusxmNotifications()
                .onNotifyAudioAvailable(SiriusxmObjectConverter.getInstance()
                        .convertAudioStatus(isAudioAvailable), isAudioTimeOut);
        mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_AVAILABLITY_EVENT_STATUS,
                "updateAudioAvailability()" +  isAudioAvailable);
        if (isAudioAvailable) {
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().enableVolumeChange();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Audio availability is true");
        } else {
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().disableVolumeChange();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Audio availability is false");
        }
    }

    /**
     * @brief This method is used to get the signal state on startup.
     * @param signalAvailable : Signal status.
     */
    private void handleSignalOnStartUp(boolean signalAvailable) {
        boolean currentAvailability = SiriusxmCommonInfo.getInstance().getSignalOnStartup();
        if (SiriusxmCommonInfo.getInstance().getStartUpStatus() && !signalAvailable && !currentAvailability) {
            SiriusxmCommonInfo.getInstance().setStartUpStatus(false);
            SiriusxmCommonInfo.getInstance().setSignalOnStartup(true);
        } else if (currentAvailability && signalAvailable) {
            SiriusxmCommonInfo.getInstance().setSignalOnStartup(true);
            SiriusxmCommonInfo.getInstance().setStartUpStatus(true);
        } else if (!currentAvailability && signalAvailable) {
            SiriusxmCommonInfo.getInstance().setSignalOnStartup(true);
            SiriusxmCommonInfo.getInstance().setStartUpStatus(true);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Signal start invalid");
        }
    }

    /**
     * @brief This method is called to handle the signal state change event.
     * @param signalStateChangeEvent : Event object for singal state change.
     */
    private void handleEvent(SignalStateChangeEvent signalStateChangeEvent) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Signal State Change Received");
        String handleEventLogString;
        SignalState signalState = signalStateChangeEvent.getData();
        if (signalState.indicator().get() == SatIpIndicator.SAT) {
            boolean signalAvailable = signalState.satSignalState().get() == MediaController
                    .SignalState.SignalAvailable;
            handleSignalOnStartUp(signalAvailable);
            SiriusxmCommonInfo.getInstance().setSignalAvailable(signalAvailable);
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifySignalStateChangeEvent(signalAvailable);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "Signal State Change Received" + signalAvailable);
            if (signalAvailable) {
                SiriusxmServiceManager.getInstance()
                        .getSiriusxmNotifications().notifyChannelListChangeEvent();
                SiriusxmServiceManager.getInstance().callGetChannelListApi(true);
            } else {
                IpcSiriusxmServiceManager.getInstance().notifyChannelInfoErrorStatus();
                mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_PLAYER_SERVICE_LISTNER_HANDLE_EVENT,
                        "signal not available");
            }
            handleEventLogString = "Signal : "
                    + (signalAvailable ? "available" : "unavailable");
        } else {
            handleEventLogString = "Signal state change type not equals Satellite - not expected";
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_PLAYER_SERVICE_LISTNER_HANDLE_EVENT,
                handleEventLogString);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to handle the signal state change event.
     * @param channelCutChangeEvent : Event object for channel cut change.
     */
    private void handleEvent(ChannelCutChangeEvent channelCutChangeEvent) {
        LiveChannel liveChannel = channelCutChangeEvent.getData();
        String logString;
        if (liveChannel != null && !liveChannel.isNull()) {
            logString = "ChannelCutChangeEvent LiveChannel["
                    + liveChannel.channelNumber() + "," + liveChannel.channelSid()
                    + "] isInPresets: " + ((liveChannel.isInPresets()) ? "true " : "false ")
                    + ", shouldUpdateDirectTuner: "
                    + (liveChannel.channelNumber() == SiriusxmCommonInfo.getInstance().getDirectTuneChannel()
                    ? "true" : "false");
            parseDirectTuneMetaData(liveChannel);
        } else {
            logString = "ChannelCutChangeEvent.getData is null/isNull()";
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logString);
        mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_PLAYER_SERVICE_LISTNER_HANDLE_EVENT,
                logString);
    }

    /**
     * @brief This method is called to handle the tune request started event.
     */
    private void handleEvent() {
        String message;
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        SiriusxmCommonInfo.getInstance().setIsPresetTune();
        message = "isPresetTune value: " + SiriusxmCommonInfo.getInstance().isPresetTune();
        PlayableItemInfo itemInfo = new PlayableItemInfo();
        if (audioPlayerService.getTuneRequest(itemInfo).isSuccessful()) {
            message += ", TuneRequestStartedEvent PlayableItemInfo type: "
                    + itemInfo.getPlayableItemType().toString();
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifyTuneStartedEvent();
            getPlayableItemInfo(itemInfo);
        } else {
            message += ", tuneRequestStartedEvent getTuneRequest failed";
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
        mLogUtility.info(SiriusServiceLogIds.TUNE_REQUEST_STARTED_EVENT_LOG, "handleEvent()" + message);
    }

    /**
     * @brief This method is called to handle the sound state change event.
     * @param soundStateChangeEvent : Event object for sound state change.
     */
    private void handleEvent(SoundStateChangeEvent soundStateChangeEvent) {
        TraceLog.entryLog();
        SoundStateScalar soundStateType = new SoundStateScalar();
        SatIpIndicatorType satIpIndicatorType = soundStateChangeEvent.getData();
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        String logMessage = "SoundStateChangeEvent:";
        if (satIpIndicatorType.get() == SatIpIndicator.SAT) {
            logMessage += " SatIpIndicatorType:" + satIpIndicatorType.get().toString();
            if (audioPlayerService.soundState(satIpIndicatorType, soundStateType).isSuccessful()) {
                logMessage += " SoundState:" + soundStateType.get().toString();
                boolean isAudioTimeout = SiriusxmCommonInfo.getInstance().isAudioTimeOut();
                if (soundStateType.get() == MediaController.SoundState.Sound) {
                    updateAudioAvailability(true, isAudioTimeout);
                    SiriusxmCommonInfo.getInstance().setSoundState(true);
                    SiriusxmServiceManager.getInstance().cancelTimer();
                    logMessage += " - SoundState is sound";
                } else if (soundStateType.get() == MediaController.SoundState.Silence) {
                    // Only need to trigger when antenna is not available.
                    if (!SiriusxmCommonInfo.getInstance().isAntennaAvailable()) {
                        updateAudioAvailability(false, isAudioTimeout);
                    }
                    SiriusxmCommonInfo.getInstance().setSoundState(false);
                    SiriusxmServiceManager.getInstance().finishTimer();
                    logMessage += " - SoundState is Silence";
                } else {
                    logMessage += " - SoundState is UnKnown";
                }
            } else {
                logMessage += " SoundState is unsuccessful";
            }
        } else {
            logMessage += " SatIpIndicatorType is not SAT" + satIpIndicatorType.get().toString();
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logMessage);
        mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_AVAILABLITY_EVENT_STATUS, "handleEvent()" + logMessage);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is get playable item information.
     * @param itemInfo : Object of PlayableItemInfo.
     */
    private void getPlayableItemInfo(PlayableItemInfo itemInfo) {
        String logMessage = "getPlayableItemInfo: ";
        PlayableItemInfo.PlayableItemType playableType = itemInfo.getPlayableItemType();
        if (playableType == PlayableItemInfo.PlayableItemType.LiveChannel) {
            LiveChannel liveChannel = new LiveChannel();
            Status status = itemInfo.getLiveChannel(liveChannel);
            logMessage += "getLiveChannel: " + status.toString();
            setLoadingStateInfo(status, liveChannel);
        } else if (playableType == PlayableItemInfo.PlayableItemType.SportsEvent) {
            SportsEvent sportsEvent = new SportsEvent();
            Status status = itemInfo.getSportsEvent(sportsEvent);
            logMessage += "getSportsEvent: " + status.toString();
            if (status == Status.OK && !sportsEvent.isNull()) {
                LiveChannel liveChannel = new LiveChannel();
                Status statusSportEvent = sportsEvent.getChannel(liveChannel);
                setLoadingStateInfo(statusSportEvent, liveChannel);
            }
        } else if (playableType == PlayableItemInfo.PlayableItemType.ApiNeriticLink) {
            ApiNeriticLink apiNeriticLink = new ApiNeriticLink();
            Status status = itemInfo.getApiNeriticLink(apiNeriticLink);
            logMessage += "getApiNeriticLink: " + status.toString();
            if (status == Status.OK && !apiNeriticLink.isNull()) {
                IUserDataService iUserDataService = ServiceUtil.getUserDataService(mServiceManager);
                LiveChannel liveChannel = new LiveChannel();
                String wSid = apiNeriticLink.getChannelId();
                if (wSid != null && !TextUtils.isEmpty(wSid.trim()) && iUserDataService
                        .getChannelByChannelSid(new StringType(wSid),
                                liveChannel).isSuccessful()) {
                    logMessage += "getChannelId: " + wSid;
                    setLoadingStateInfo(Status.OK, liveChannel);
                }
            }
        } else {
            logMessage += "PlayableItemType :" + playableType.toString();
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logMessage);
        mLogUtility.info(SiriusServiceLogIds.TUNE_REQUEST_STARTED_EVENT_LOG,
                "getPlayableItemInfo()" + logMessage);
    }

    /**
     * @brief This method is save channel information for loading state.
     * @param status : Status of api call.
     * @param liveChannel : Object of LiveChannel.
     */
    private void setLoadingStateInfo(Status status, LiveChannel liveChannel) {
        String logMessage;
        if (status == Status.OK && !liveChannel.isNull()) {
            ChannelData channelData = new ChannelData(
                    liveChannel.channelNumber(),
                    liveChannel.name(),
                    FwImages.getChannelLogoUri(liveChannel.channelNumber()).toString(),
                    liveChannel.shortName());
            SiriusxmCommonInfo.getInstance().setLoadingStateInfo(channelData);

            ChannelInfo channelInfo = new ChannelInfo();
            channelInfo.setChannelNumber(liveChannel.channelNumber());
            channelInfo.setDisplayChannelName(liveChannel.name());
            if (SiriusxmCommonInfo.getInstance().getIsCurrentSource()) {
                IpcSiriusxmServiceManager.getInstance().notifyChannelInfoStatus(channelInfo);
            }
            logMessage = "setLoadingStateInfo: " + channelData.toString();
            SiriusxmServiceManager.getInstance().setLastTunedChannel(liveChannel.channelNumber());
        } else {
            logMessage = "setLoadingStateInfo: status NOK";
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logMessage);
        mLogUtility.info(SiriusServiceLogIds.TUNE_REQUEST_STARTED_EVENT_LOG, logMessage);
    }

    /**
     * @brief This method is called to parse the live channel to notify metadata for direct tune.
     * @param liveChannel : Emma object for live channel which have the live metadata change.
     */
    private void parseDirectTuneMetaData(LiveChannel liveChannel) {
        long channelNumber = SiriusxmCommonInfo.getInstance().getDirectTuneChannel();
        if (channelNumber != SiriusxmConstants.INVALID_VALUE
                && liveChannel.channelNumber() == channelNumber) {
            String artistName = SiriusxmObjectConverter.getArtistFromLiveChannel(liveChannel);
            String trackName = SiriusxmObjectConverter.getAlbumFromLiveChannel(liveChannel);
            MetaData metaData = new MetaData(liveChannel.channelNumber(), trackName, artistName);
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifyDirectTuneLiveMetaData(metaData);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "DirectTuneMetaDataLiveUpdate "
                    + metaData.toString());
            mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_PLAYER_SERVICE_LISTNER_PARSE_METADATA,
                    artistName + " " + trackName);
        }
    }

    /**
     * @brief This method is called to handle the antenna state change event.
     * @param antennaStateChangeEvent : Event object for antenna state change.
     */
    private void handleAntennaEvent(AntennaStateChangeEvent antennaStateChangeEvent) {
        TraceLog.entryLog();
        String handleAntennaEventLogString;
        String handleAntennaEventAlailabilityLogString = "";
        boolean isAntennaAvailable = true;
        if (antennaStateChangeEvent != null && antennaStateChangeEvent.getData() != null) {
            handleAntennaEventLogString = "Antennal State Change Received"
                    + antennaStateChangeEvent.getData().toString();
            if (AntennaState.AntennaOk.toString()
                    .equalsIgnoreCase(antennaStateChangeEvent.getData().toString())) {
                SiriusxmCpuComManager.getInstance()
                        .statusConvertion(SiriusxmConstants.SXM_ANTENNA_STATE_CONNECT);
            } else if (AntennaState.AntennaDisconnected.toString()
                    .equalsIgnoreCase(antennaStateChangeEvent.getData().toString())) {
                isAntennaAvailable = false;
                SiriusxmCpuComManager.getInstance()
                        .statusConvertion(SiriusxmConstants.SXM_ANTENNA_STATE_OPEN);
                IpcSiriusxmServiceManager.getInstance().notifyChannelInfoErrorStatus();
                mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_PLAYER_SERVICE_LISTNER_HANDLE_ANTENNA_EVENT,
                        "sxm antenna disconnected");
            } else if (AntennaState.AntennaShorted.toString()
                    .equalsIgnoreCase(antennaStateChangeEvent.getData().toString())) {
                isAntennaAvailable = false;
                SiriusxmCpuComManager.getInstance()
                        .statusConvertion(SiriusxmConstants.SXM_ANTENNA_STATE_SHORT);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Antenna state unknown");
            }
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifyAntennaStateChangeEvent(isAntennaAvailable);
            SiriusxmCommonInfo.getInstance().setAntennaAvailable(isAntennaAvailable);
            if (!SiriusxmCommonInfo.getInstance().getSoundState()) {
                handleAntennaEventLogString += "Soundstate: false";
                updateAudioAvailability(false,
                        SiriusxmCommonInfo.getInstance().isAudioTimeOut());
            }
        } else {
            handleAntennaEventLogString = "antennaStateChangeEvent is null ";
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_PLAYER_SERVICE_LISTNER_HANDLE_ANTENNA_EVENT,
                handleAntennaEventLogString + " :: " + handleAntennaEventAlailabilityLogString);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to update play head controls.
     */
    private void updatePlayHeadControls() {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        NowPlayingInformationType nowPlayingInformationType = new NowPlayingInformationType();
        if (audioPlayerService.nowPlayingInformationType(nowPlayingInformationType).isSuccessful()) {
            mLogUtility.info(SiriusServiceLogIds.SXM_NOW_PLAY_INFO_TYPE, nowPlayingInformationType.get().toString());
            if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.LiveChannel) {
                NowPlayingLiveChannelInformation liveChannelInformation = new NowPlayingLiveChannelInformation();
                if (audioPlayerService.getNowPlayingLiveChannelInformation(liveChannelInformation).isSuccessful()) {
                    SiriusxmObjectConverter.getInstance().updatePlayHeadControls(liveChannelInformation);
                } else {
                    mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_PLAY_HEAD_CONTROL,
                            "getNowPlayingLiveChannelInformation failed");
                }
            } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.SportsChannel) {
                NowPlayingSportsChannelInformation sportsChannelInformation = new NowPlayingSportsChannelInformation();
                if (audioPlayerService.getNowPlayingSportsChannelInformation(sportsChannelInformation).isSuccessful()) {
                    SiriusxmObjectConverter.getInstance().updatePlayHeadControls(sportsChannelInformation);
                } else {
                    mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_PLAY_HEAD_CONTROL,
                            "getNowPlayingSportsChannelInformation failed");
                }
            } else {
                String msg = "Not handled case";
                mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_PLAY_HEAD_CONTROL,
                        msg);
            }
        } else {
            String status = "nowPlayingInformationType is not successful";
            mLogUtility.warn(SiriusServiceLogIds.AUDIO_PLAYER_SERVICE_LISTENER_UPDATE_PLAY_HEAD_CONTROL,
                    status);
        }
    }
}
