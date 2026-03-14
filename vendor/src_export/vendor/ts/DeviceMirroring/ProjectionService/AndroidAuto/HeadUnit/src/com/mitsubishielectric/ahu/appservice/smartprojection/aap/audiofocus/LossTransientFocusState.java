/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    LossTransientFocusState.java
/// @brief    LossTransientFocusState.
/// @details  Loss transient focus state.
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
import com.google.android.projection.protocol.GalReceiver;

public class LossTransientFocusState implements FocusState {
    private static final String TAG = LossTransientFocusState.class.getSimpleName();

    private static LossTransientFocusState mThis;

    /**
     * Get the instance of loss transient focus state.
     */
    public static synchronized LossTransientFocusState getInstance() {
        if (mThis == null) {
            mThis = new LossTransientFocusState();
        }
        return mThis;
    }

    @Override
    public FocusState doMdReqActionAndGetNextState(FocusState lastState,
            int event) {
        LogUtil.info(TAG, "LossTransientFocusState doMdReqActionAndGetNextState event is  "
            + event);
        boolean ret = false;
        FocusState nextState = null;
        switch (event) {
            case FocusReqType.GAIN_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_MEDIA_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "LossTransientFocusState GAIN_REQ success. ");
                    // StateManager.getInstance().setMediaFocusState(true);
                    nextState = GainFocusState.getInstance();
                } else {
                    // StateManager.getInstance().setMediaFocusState(false);
                    LogUtil.info(TAG, "LossTransientFocusState GAIN_REQ failed. ");
                    nextState = getInstance();
                }
                break;
            case FocusReqType.GAIN_TRANSIENT_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_GAIN);
                if (ret) {
                    LogUtil.info(TAG,
                            "LossTransientFocusState GAIN_TRANSIENT_REQ success. ");
                    nextState = GainTransientFocusState.getInstance();
                    // StateManager.getInstance().setVrFocusState(true);
                } else {
                    LogUtil.info(TAG,
                            "LossTransientFocusState GAIN_TRANSIENT_REQ failed. ");
                    nextState = getInstance();
                    // StateManager.getInstance().setVrFocusState(false);
                }
                break;
            case FocusReqType.GAIN_TRANSIENT_MAY_DUCK_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_GAIN);
                if (ret) {
                    LogUtil.info(TAG,
                            "LossTransientFocusState GAIN_TRANSIENT_MAY_DUCK_REQ success. ");
                    nextState = GainTransientFocusState.getInstance();
                    // StateManager.getInstance().setNaviFocusState(true);
                } else {
                    LogUtil.info(TAG,
                            "LossTransientFocusState GAIN_TRANSIENT_MAY_DUCK_REQ failed. ");
                    nextState = getInstance();
                    // StateManager.getInstance().setNaviFocusState(false);
                }
                break;
            case FocusReqType.PLAY_VR_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "LossTransientFocusState PLAY_VR_REQ success. ");
                    // StateManager.getInstance().setVrFocusState(true);
                } else {
                    LogUtil.info(TAG, "LossTransientFocusState PLAY_VR_REQ failed. ");
                    // StateManager.getInstance().setVrFocusState(false);
                }
                nextState = null;
                break;
            case FocusReqType.STOP_VR_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                if (ret) {
                    LogUtil.info(TAG, "LossTransientFocusState STOP_VR_REQ success. ");
                    // StateManager.getInstance().setVrFocusState(true);
                } else {
                    LogUtil.info(TAG, "LossTransientFocusState STOP_VR_REQ failed. ");
                    // StateManager.getInstance().setVrFocusState(false);
                }
                nextState = null;
                break;
            case FocusReqType.PLAY_NAVI_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "LossTransientFocusState PLAY_NAVI_REQ success. ");
                    // StateManager.getInstance().setVrFocusState(true);
                } else {
                    LogUtil.info(TAG, "LossTransientFocusState PLAY_NAVI_REQ failed. ");
                    // StateManager.getInstance().setVrFocusState(false);
                }
                nextState = null;
                break;
            case FocusReqType.STOP_NAVI_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
                if (ret) {
                    LogUtil.info(TAG, "LossTransientFocusState STOP_NAVI_REQ success. ");
                    // StateManager.getInstance().setVrFocusState(true);
                } else {
                    LogUtil.info(TAG, "LossTransientFocusState STOP_NAVI_REQ failed. ");
                    // StateManager.getInstance().setVrFocusState(false);
                }
                nextState = null;
                break;
            default:
                LogUtil.info(TAG, "Unknown audio focus request type   FocusReqType is " + event);
                break;
        }
        return nextState;
    }

    @Override
    public FocusState doHuReqActionAndGetNextState(HuReqAction huReqAction) {
        FocusState nextState = null;
        if (huReqAction == null) {
            return null;
        }
        LogUtil.info(TAG, "LossTransientFocusState doHuReqActionAndGetNextState event is  "
            + huReqAction.getEvent());
        switch (huReqAction.getEvent()) {
            case AUDIOFOCUS_GAIN:
                if (huReqAction.getSelfAudioId()
                    == ResourceConst.AudioId.PROJECTION_AAP_MEDIA) {
                    StateManager.getInstance().setMediaFocusState(true);
                    if (huReqAction.getLastState() == GainFocusState.getInstance()
                        || huReqAction.getLastState() == getInstance()
                        || huReqAction.getLastState() == LossDuckFocusState.getInstance()
                        || huReqAction.getLastState() == GainTransientFocusState.getInstance()) {
                        nextState = GainFocusState.getInstance();
                    } else {
                        nextState = LossFocusState.getInstance();
                    }
                }
                break;
            case AUDIOFOCUS_LOSS:
                if (huReqAction.getSelfAudioId() == ResourceConst.AudioId.PROJECTION_AAP_MEDIA) {
                    LogUtil.info(TAG, "LossTransientFocusState media changed");
                    nextState = LossFocusState.getInstance();
                    StateManager.getInstance().setMediaFocusState(false);
                    StateManager.getInstance().setVrFocusState(false);
                    // StateManager.getInstance().setNaviFocusState(false);
                }
                break;
            case AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                nextState = LossDuckFocusState.getInstance();
                break;
            case AUDIOFOCUS_PHONE_INTERRUPT_END:
                if (huReqAction.getLastState() == GainFocusState.getInstance()
                    || huReqAction.getLastState() == LossDuckFocusState.getInstance()) {
                    nextState = GainFocusState.getInstance();
                    StateManager.getInstance().setMediaFocusState(true);
                } else {
                    nextState = LossFocusState.getInstance();
                }
                break;
            default:
                LogUtil.info(TAG, "Unknown audio focus request type FocusReqType is "
                    + huReqAction.getEvent());
                break;
        }
        return nextState;
    }

    @Override
    public void enterState(boolean isMdReq, int reqIndex) {
        LogUtil.info(TAG, "LossTransientFocusState enterState isMDReq is " + isMdReq
            + " reqIndex:" + reqIndex);
        int currentMdRequestIndex = AapAudioFocusManager.getInstance()
            .getCurrentMdRequestIndex();
        int audioFocusState = StateManager.getInstance().getMdCurrentFocusState();
        if ((audioFocusState
                != FocusStateType.AUDIO_FOCUS_STATE_LOSS_TRANSIENT && !isMdReq)
                || (audioFocusState
                != FocusStateType.AUDIO_FOCUS_STATE_LOSS_TRANSIENT && isMdReq
                && reqIndex == currentMdRequestIndex)) {
            AapAudioFocusManager.getInstance().setAudioFocus(
                    FocusStateType.AUDIO_FOCUS_STATE_LOSS_TRANSIENT, true);
            StateManager.getInstance().setMdCurrentFocusState(
                FocusStateType.AUDIO_FOCUS_STATE_LOSS_TRANSIENT);
        }
    }

    @Override
    public void exitState() {
        LogUtil.info(TAG, "LossTransientFocusState exitState.");
    }
}
