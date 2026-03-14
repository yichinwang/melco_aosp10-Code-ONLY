/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    GainTransientFocusState.java
/// @brief    GainTransientFocusState.
/// @details  Gain transient focus state.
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

import com.google.android.projection.protocol.GalReceiver;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.AapController;


public class GainTransientFocusState implements FocusState {
    private static final String TAG = GainTransientFocusState.class.getSimpleName();

    private static GainTransientFocusState mThis;

    /**
     * Get the instance of gain transient focus state.
     */
    public static synchronized GainTransientFocusState getInstance() {
        if (mThis == null) {
            mThis = new GainTransientFocusState();
        }
        return mThis;
    }

    @Override
    public FocusState doMdReqActionAndGetNextState(FocusState lastState,
            int event) {
        LogUtil.info(TAG, "GainTransientFocusState doMdReqActionAndGetNextState event is  "
            + event);
        boolean ret = false;
        FocusState nextState = null;
        switch (event) {
            case FocusReqType.GAIN_REQ:
                boolean vrFocusState = StateManager.getInstance().getVrFocusState();
                if (vrFocusState) {
                    ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                            ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                    if (ret) {
                        LogUtil.info(TAG, "gain request release VR success");
                        // StateManager.getInstance().setVrFocusState(false);
                    }
                }
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_MEDIA_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "GainTransientFocusState GAIN_REQ success.  ");
                    // StateManager.getInstance().setMediaFocusState(true);
                    nextState = GainFocusState.getInstance();
                } else {
                    LogUtil.info(TAG, "GainTransientFocusState GAIN_REQ should  not failed. ");
                    // StateManager.getInstance().setMediaFocusState(false);
                    nextState = LossTransientFocusState.getInstance();
                }
                break;
            case FocusReqType.GAIN_TRANSIENT_MAY_DUCK_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "GainTransientFocusState"
                        + "GAIN_TRANSIENT_MAY_DUCK_REQ success.");
                    nextState = GainTransientFocusState.getInstance();
                    // StateManager.getInstance().setNaviFocusState(true);
                } else {
                    LogUtil.info(TAG,"GainTransientFocusState"
                        + "GAIN_TRANSIENT_MAY_DUCK_REQ failed.");
                    nextState = LossFocusState.getInstance();
                    // StateManager.getInstance().setNaviFocusState(false);
                }
                break;
            case FocusReqType.PLAY_VR_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "GainTransientFocusState PLAY_VR_REQ success. ");
                    // StateManager.getInstance().setVrFocusState(true);
                    nextState = null;
                } else {
                    LogUtil.info(TAG, "GainTransientFocusState PLAY_VR_REQ should not failed.");
                    // StateManager.getInstance().setVrFocusState(false);
                    nextState = null;
                }
                break;
            case FocusReqType.STOP_VR_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                if (ret) {
                    LogUtil.info(TAG, "GainTransientFocusState STOP_VR_REQ success");
                    nextState = null;
                }
                break;
            case FocusReqType.PLAY_NAVI_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "GainTransientFocusState PLAY_NAVI_REQ success.");
                    // StateManager.getInstance().setNaviFocusState(true);
                    nextState = null;
                } else {
                    LogUtil.info(TAG, "GainTransientFocusState PLAY_NAVI_REQ should not failed.");
                    // StateManager.getInstance().setNaviFocusState(false);
                    nextState = LossFocusState.getInstance();
                }
                break;
            case FocusReqType.STOP_NAVI_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
                if (ret) {
                    LogUtil.info(TAG, "GainTransientFocusState STOP_NAVI_REQ success");
                    nextState = null;
                }
                break;
            case FocusReqType.RELEASE_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                if (ret) {
                    LogUtil.info(TAG, "GainTransientFocusState STOP_VR_REQ success");
                }
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
                if (ret) {
                    LogUtil.info(TAG, "GainTransientFocusState STOP_NAVI_REQ success");
                }
                if (lastState == LossTransientFocusState.getInstance()) {
                    nextState = LossTransientFocusState.getInstance();
                } else {
                    nextState = LossFocusState.getInstance();
                }
                break;
            default:
                LogUtil.info(TAG, "Unknown audio focus request type  FocusReqType is "
                    + event);
        }
        return nextState;
    }

    @Override
    public FocusState doHuReqActionAndGetNextState(HuReqAction huReqAction) {
        FocusState nextState = null;
        if (huReqAction == null) {
            return null;
        }
        LogUtil.info(TAG, "GainTransientFocusState doHuReqActionAndGetNextState  event is "
            + huReqAction.getEvent()
            + " cause id:" + huReqAction.getCauseAudioId());
        switch (huReqAction.getEvent()) {
            case AUDIOFOCUS_GAIN:
                if (huReqAction.getSelfAudioId() == ResourceConst.AudioId.PROJECTION_AAP_MEDIA) {
                    StateManager.getInstance().setMediaFocusState(true);
                    // AapController.getInstance().sendMediaPlayKey(true);
                    // AapController.getInstance().sendMediaPlayKey(false);
                    nextState = GainFocusState.getInstance();
                }
                break;
            case AUDIOFOCUS_LOSS_TRANSIENT:
            case AUDIOFOCUS_LOSS:
                if ((huReqAction.getSelfAudioId() == ResourceConst.AudioId.PROJECTION_AAP_VR
                    || huReqAction.getSelfAudioId() == ResourceConst.AudioId.PROJECTION_AAP_NAVI)) {
                    LogUtil.info(TAG, "GainTransientFocusState  "
                        + " lastState:" + huReqAction.getLastState());
                    StateManager.getInstance().setMediaFocusState(false);
                    StateManager.getInstance().setVrFocusState(false);
                    StateManager.getInstance().setNaviFocusState(false);
                    if (StateManager.getInstance().getVoiceSessionState()
                            == GalReceiver.VOICE_RECOGNITION_STATE_STARTED) {
                        AapController.getInstance().sendVrKey(true);
                        AapController.getInstance().sendVrKey(false);
                    }
                    if (huReqAction.getLastState() == LossTransientFocusState.getInstance()) {
                        nextState = LossTransientFocusState.getInstance();
                    } else {
                        nextState = LossFocusState.getInstance();
                    }
                } else if (huReqAction.getCauseAudioId() == ResourceConst.AudioId.NATIVE_MEDIA) {
                    StateManager.getInstance().setMediaFocusState(false);
                    nextState = LossFocusState.getInstance();
                }
                break;
            case AUDIOFOCUS_PHONE_INTERRUPT_START:
                LogUtil.info(TAG, "GainTransientFocusState phone interrupt do nothing");
                nextState = null;
                break;
            case AUDIOFOCUS_PHONE_INTERRUPT_END:
                boolean isGainTransientBeforePhone = StateManager.getInstance().isGainTransientBeforePhone();
                LogUtil.info(TAG, "GainTransientFocusState phone end"
                    + " isGainTransientBeforePhone:" + isGainTransientBeforePhone);
                if (isGainTransientBeforePhone) {
                    StateManager.getInstance().setGainTransientBeforePhone(false);
                    nextState = LossFocusState.getInstance();
                }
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
                nextState = LossFocusState.getInstance();
                break;
            default:
                LogUtil.info(TAG, "Unknown audio focus request type  event is FocusReqType is "
                    + huReqAction.getEvent());
                break;
        }
        return nextState;
    }

    @Override
    public void enterState(boolean isMdReq, int reqIndex) {
        LogUtil.info(TAG, "GainTransientFocusState enterState isMDReq is " + isMdReq
            + " reqIndex:" + reqIndex);
        int currentMdRequestIndex = AapAudioFocusManager.getInstance()
            .getCurrentMdRequestIndex();
        int audioFocusState = StateManager.getInstance().getMdCurrentFocusState();
        LogUtil.info(TAG, "GainTransientFocusState currentMdRequestIndex:"
            + currentMdRequestIndex + " audioFocusState:" + audioFocusState);
        if ((audioFocusState != FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT && !isMdReq)
            || (audioFocusState != FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT && isMdReq
            && reqIndex == currentMdRequestIndex)) {
            AapAudioFocusManager.getInstance().setAudioFocus(
                    FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT, true);
            StateManager.getInstance().setMdCurrentFocusState(
                FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT);
        }

        /* if (StateManager.getInstance().getCurrentMdFocusReq()
            == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK) {
            LogUtil.info(TAG, "Set duck audio");
            if (!StateManager.getInstance().getDuckAudioState()) {
                AapAudioFocusManager.getInstance().duckAudio();
                StateManager.getInstance().setDuckAudioState(true);
            }
        } */
    }

    @Override
    public void exitState() {
        LogUtil.info(TAG, "GainTransientFocusState exitState.");
        /* if (StateManager.getInstance().getDuckAudioState()) {
            LogUtil.info(TAG, "Set unduck audio");
            StateManager.getInstance().setDuckAudioState(false);
            AapAudioFocusManager.getInstance().unduckAudio();
        } */
    }
}
