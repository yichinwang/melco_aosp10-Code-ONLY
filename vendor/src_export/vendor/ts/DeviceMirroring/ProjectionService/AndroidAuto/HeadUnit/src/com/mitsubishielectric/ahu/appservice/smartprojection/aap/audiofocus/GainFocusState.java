/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    GainFocusState.java
/// @brief    GainFocusState.
/// @details  Gain gocus state.
/// @version 1.0
/// @author  guoxin
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               guoxin         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.AapController;
import com.google.android.projection.protocol.GalReceiver;

public class GainFocusState implements FocusState {
    private static final String TAG = GainFocusState.class.getSimpleName();

    private static GainFocusState mThis;

    /**
     * Get the instance of gain focus state.
     */
    public static synchronized GainFocusState getInstance() {
        if (mThis == null) {
            mThis = new GainFocusState();
        }
        return mThis;
    }


    @Override
    public FocusState doMdReqActionAndGetNextState(FocusState lastState,
            int event) {
        boolean ret = false;
        FocusState nextState = null;
        switch (event) {
            case FocusReqType.PLAY_VR_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "GainFocusState PLAY_VR_REQ success.");
                    // StateManager.getInstance().setVrFocusState(true);
                    // StateManager.getInstance().setMediaFocusState(false);
                    nextState = null;
                } else {
                    LogUtil.info(TAG, "GainFocusState PLAY_VR_REQ should not failed.");
                    // StateManager.getInstance().setVrFocusState(false);
                    nextState = null;
                }
                break;
            case FocusReqType.STOP_VR_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                LogUtil.info(TAG, "GainFocusState STOP_VR_REQ success.");
                // StateManager.getInstance().setMediaFocusState(true);
                nextState = null;
                break;
            case FocusReqType.PLAY_NAVI_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "GainFocusState PLAY_NAVI_REQ success.");
                    // StateManager.getInstance().setNaviFocusState(true);
                    nextState = null;
                } else {
                    LogUtil.info(TAG, "GainFocusState PLAY_NAVI_REQ should not failed.");
                    // StateManager.getInstance().setNaviFocusState(false);
                    nextState = null;
                }
                break;
            case FocusReqType.STOP_NAVI_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
                if (ret) {
                    LogUtil.info(TAG, "GainFocusState STOP_NAVI_REQ success.");
                    nextState = null;
                }
                break;
            case FocusReqType.RELEASE_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                // ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                //        ResourceConst.AudioFocusRequest.AUDIOFOCUS_MEDIA_RELEASE);
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
                nextState = LossFocusState.getInstance();
                break;
            default:
                LogUtil.info(TAG, "Unknown audio focus request type : FocusReqType is " + event);
                break;
        }
        return nextState;
    }

    @Override
    public FocusState doHuReqActionAndGetNextState(HuReqAction huReqAction) {
        // boolean ret = false;
        FocusState nextState = null;
        if (huReqAction == null) {
            return null;
        }
        LogUtil.info(TAG, "GainFocusState doHuReqActionAndGetNextState event is "
            + huReqAction.getEvent());
        switch (huReqAction.getEvent()) {
            case AUDIOFOCUS_LOSS:
                LogUtil.info(TAG, "AUDIOFOCUS_LOSS set media focus false.");
                StateManager.getInstance().setMediaFocusState(false);
                if (StateManager.getInstance().getVoiceSessionState()
                        == GalReceiver.VOICE_RECOGNITION_STATE_STARTED) {
                    AapController.getInstance().sendVrKey(true);
                    AapController.getInstance().sendVrKey(false);
                }
                AapAudioFocusManager.getInstance().reqHuAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                /*
                if (ret) {
                    LogUtil.info(TAG, "GainFocusState VR_RELEASE success.");
                    StateManager.getInstance().setVrFocusState(false);
                }
                */
                if (StateManager.getInstance().getNaviFocusState()) {
                    LogUtil.info(TAG, "GainFocusState has navi focus transfer to gain transient state.");
                    AapAudioFocusManager.getInstance().duckAudio(
                        AapAudioFocusManager.AAP_FADE_VOLUME_DUCK);
                    nextState = GainTransientFocusState.getInstance();
                    StateManager.getInstance().setNeedSendLossToMd(true);
                } else {
                    nextState = LossFocusState.getInstance();
                }
                /*
                AapAudioFocusManager.getInstance().reqHuAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
                if (ret) {
                    LogUtil.info(TAG, "GainFocusState NAVI_RELEASE success.");
                    StateManager.getInstance().setNaviFocusState(false);
                }
                */
                break;
            case AUDIOFOCUS_PHONE_INTERRUPT_START:
                nextState = null;
                break;
            case AUDIOFOCUS_LOSS_TRANSIENT:
                nextState = LossTransientFocusState.getInstance();
                StateManager.getInstance().setMediaFocusState(false);
                StateManager.getInstance().setVrFocusState(false);
                break;
            case AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                nextState = LossDuckFocusState.getInstance();
                break;
            case AUDIOFOCUS_INFORMATION_LOSS:
                if (StateManager.getInstance().getVoiceSessionState()
                        == GalReceiver.VOICE_RECOGNITION_STATE_STARTED) {
                    AapController.getInstance().sendVrKey(true);
                    AapController.getInstance().sendVrKey(false);
                }
                nextState = null;
                break;
            default:
                LogUtil.info(TAG, "Unknown audio focus request type : FocusReqType is "
                    + huReqAction.getEvent());
                break;
        }
        return nextState;
    }

    @Override
    public void enterState(boolean isMdReq, int reqIndex) {
        LogUtil.info(TAG, "GainFocusState enterState isMDReq is " + isMdReq
            + " reqIndex:" + reqIndex);
        int currentMdRequestIndex = AapAudioFocusManager.getInstance()
            .getCurrentMdRequestIndex();
        int audioFocusState = StateManager.getInstance().getMdCurrentFocusState();
        if ((audioFocusState != FocusStateType.AUDIO_FOCUS_STATE_GAIN && !isMdReq)
            || (audioFocusState != FocusStateType.AUDIO_FOCUS_STATE_GAIN && isMdReq
            && reqIndex == currentMdRequestIndex)) {
            LogUtil.info(TAG, "GainFocusState enterState send gain fous.");
            AapAudioFocusManager.getInstance().setAudioFocus(
                    FocusStateType.AUDIO_FOCUS_STATE_GAIN, true);
            StateManager.getInstance().setMdCurrentFocusState(
                FocusStateType.AUDIO_FOCUS_STATE_GAIN);
        }
    }

    @Override
    public void exitState() {
        LogUtil.info(TAG, "GainFocusState exitState. ");
    }
}
