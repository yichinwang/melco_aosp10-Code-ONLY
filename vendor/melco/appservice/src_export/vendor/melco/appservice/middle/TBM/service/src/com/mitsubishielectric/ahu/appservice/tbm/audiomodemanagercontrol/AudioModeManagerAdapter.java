/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMA_EXCEPTION_CAN_NOT_UNROUTE_AUDIO;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMA_FAILED_TO_RELEASE_MIC;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMA_RELEASE_MIC;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMA_REQUEST_MIC;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMA_ROUTE_AUDIO;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMA_SET_CONFIG_DATA;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMA_SET_MODE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMA_SET_VOLUME;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMA_START_SIGNAL_PROCESSING;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMA_STOP_SIGNAL_PROCESSING;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMA_UNROUTE_AUDIO;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_AMMA_ON_FW_RESTART;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_MANAGER;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EMarketArea;
import com.mitsubishielectric.ahu.appservice.tbm.fwrestart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

/**
 * Implementation for IAudioModeManagerAdapter, all the calls to AudioModeManager
 * and AudioMicManager should be here.
 */
public final class AudioModeManagerAdapter implements IAudioModeManagerAdapter,
        IFwServiceRestartEventReceiver {

    private static final int MIN_VOLUME_LATAM = 19;
    private static final int MIN_VOLUME_NON_LATAM = 15;
    private static final int MAX_VOLUME = 38;
    private static final int INVALID_AUDIO_SOURCE = -1;
    private static final String CONFIG_DATA_ECALL_16K_FILE = "SSE_ECALL_16K.scd";
    private final AudioModeManager mAudioModeManager;
    private final AudioMicManager mAudioMicManager;
    private final AudioSignalProcessingService mAudioSignalProcessingService;
    private final EArchitectureType mArchitectureType;
    private final VolumeStateListener mVolumeStateListener;
    private final MicEventListener mMicEventListener;
    private final RetryingActionListener mRetryingActionListener;
    private final int mDefaultHfpVolume;

    public AudioModeManagerAdapter(
            AudioModeManager audioModeManager,
            AudioMicManager micManager,
            AudioSignalProcessingService audioSignalProcessingService,
            EArchitectureType architectureType,
            EMarketArea marketArea) {
        mAudioModeManager = Objects.requireNonNull(audioModeManager, "TBM.AudioModeManagerAdapter "
                + "AudioModeManager can't be null");
        mAudioMicManager = Objects.requireNonNull(micManager, "TBM.AudioModeManagerAdapter "
                + "AudioMicManager can't be null");
        mAudioSignalProcessingService = Objects.requireNonNull(audioSignalProcessingService,
                "TBM.AudioModeManagerAdapter "
                        + "AudioSignalProcessingService can't be null");
        mArchitectureType = architectureType;
        mDefaultHfpVolume = getMinVolumeForMarket(marketArea);
        mVolumeStateListener = new VolumeStateListener();
        mAudioModeManager.requestVolume(
                (throwable, volumeInfo) -> {
                    if (volumeInfo != null) {
                        int volume = volumeInfo.volume[AudioModeManager.VOLUME_GROUP_PHONE];
                        mVolumeStateListener.initPhoneGroupVolume(volume);
                    }
                });

        registerListeners();
        mMicEventListener = new MicEventListener();
        mRetryingActionListener = new RetryingActionListener(mAudioModeManager, this);
    }

    @Override
    public void requestMic(ECallType callType) {
        int sourceId = getAudioSourceId(callType);
        MLog.i(TBM_FUNCTION_ID, AMMA_REQUEST_MIC, sourceId);
        mAudioMicManager.requestMic(sourceId, mMicEventListener);
    }

    @Override
    public void releaseMic(ECallType callType) {
        int sourceId = getAudioSourceId(callType);
        MLog.i(TBM_FUNCTION_ID, AMMA_RELEASE_MIC, sourceId);
        try {
            mAudioMicManager.releaseMic(sourceId, mMicEventListener);
        } catch (IllegalStateException e) {
            logException(AMMA_FAILED_TO_RELEASE_MIC, e);
        }
    }

    @Override
    public void setDefaultVolume() {
        int currentHfpVolume = mVolumeStateListener.getVolume(AudioModeManager.VOLUME_GROUP_PHONE);
        int tbmCallVolume = getTbmCallVolume(currentHfpVolume);
        if (tbmCallVolume != currentHfpVolume) {
            MLog.i(TBM_FUNCTION_ID, AMMA_SET_VOLUME, tbmCallVolume);
            mAudioModeManager.requestChangeVolume(
                    AudioModeManager.VOLUME_GROUP_PHONE, tbmCallVolume);
        }
    }

    @Override
    public void restoreVolume() {
        // According to the latest request there is no need to restore volume level.
    }

    @Override
    public void routeAudioForCall(ECallType callType) {
        final int audioSourceId = getAudioSourceId(callType);
        MLog.i(TBM_FUNCTION_ID, AMMA_ROUTE_AUDIO, audioSourceId);
        mRetryingActionListener.setAudioSource(audioSourceId);
        mRetryingActionListener.setStartInterruptRequest(true);
        mAudioModeManager.startInterrupt(audioSourceId, mRetryingActionListener);
    }

    @Override
    public void unrouteAudioForCall(ECallType callType) {
        final int audioSourceId = getAudioSourceId(callType);
        MLog.i(TBM_FUNCTION_ID, AMMA_UNROUTE_AUDIO, audioSourceId);
        if (audioSourceId != INVALID_AUDIO_SOURCE) {
            try {
                mRetryingActionListener.setStartInterruptRequest(false);
                mAudioModeManager.stopInterrupt(audioSourceId, mRetryingActionListener);
            } catch (IllegalStateException e) {
                logException(AMMA_EXCEPTION_CAN_NOT_UNROUTE_AUDIO, e);
            }
        }
    }

    @Override
    public void startVoiceCallProcessing() {
        int useCase = getECallUseCase();
        int samplingRate = AudioSignalProcessingService.SAMPLING_16000;
        MLog.i(TBM_FUNCTION_ID, AMMA_SET_MODE, useCase, samplingRate);
        mAudioSignalProcessingService.setMode(useCase, samplingRate);
        MLog.i(TBM_FUNCTION_ID, AMMA_SET_CONFIG_DATA, CONFIG_DATA_ECALL_16K_FILE);
        mAudioSignalProcessingService.setConfigData(CONFIG_DATA_ECALL_16K_FILE);
        MLog.i(TBM_FUNCTION_ID, AMMA_START_SIGNAL_PROCESSING);
        mAudioSignalProcessingService.start();
    }

    @Override
    public void stopSignalProcessing() {
        MLog.i(TBM_FUNCTION_ID, AMMA_STOP_SIGNAL_PROCESSING);
        mAudioSignalProcessingService.stop();
    }

    @Override
    public void onFwServiceRestarted(String serviceName, IBinder binder) {
        if (serviceName.equals(AUDIO_MODE_MANAGER)) {
            MLog.i(TBM_FUNCTION_ID, TBM_AMMA_ON_FW_RESTART);
            registerListeners();
        }
    }

    private void registerListeners() {
        mAudioModeManager.registerOnVolumeChangeListener(mVolumeStateListener);
    }

    private int getAudioSourceId(ECallType callType) {
        int audioSourceId = INVALID_AUDIO_SOURCE;
        switch (callType) {
            case TYPE_CALL_ECALL:
            case TYPE_CALL_ACNCALL:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;
                break;
            case TYPE_CALL_ASSIST:
            case TYPE_CALL_ASSIST_1:
            case TYPE_CALL_ASSIST_2:
            case TYPE_CALL_ASSIST_3:
            case TYPE_CALL_ASSIST_4:
            case TYPE_CALL_IVA:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL;
                break;
            default:
                break;
        }
        return audioSourceId;
    }

    private int getECallUseCase() {
        int eCallUseCase;
        if (mArchitectureType == EArchitectureType.ATL_HI) {
            eCallUseCase = AudioSignalProcessingService.USECASE_ECALL_EAVB;
        } else {
            eCallUseCase = AudioSignalProcessingService.USECASE_ECALL_USB;
        }
        return eCallUseCase;
    }

    private int getMinVolumeForMarket(EMarketArea marketArea) {
        int minVolume;
        if (marketArea == EMarketArea.LATAM) {
            minVolume = MIN_VOLUME_LATAM;
        } else {
            minVolume = MIN_VOLUME_NON_LATAM;
        }
        return minVolume;
    }

    private int getTbmCallVolume(int currentHfpVolume) {
        int result;
        if (currentHfpVolume <= mDefaultHfpVolume) {
            result = mDefaultHfpVolume;
        } else {
            result = Math.min(currentHfpVolume, MAX_VOLUME);
        }
        return result;
    }
}
