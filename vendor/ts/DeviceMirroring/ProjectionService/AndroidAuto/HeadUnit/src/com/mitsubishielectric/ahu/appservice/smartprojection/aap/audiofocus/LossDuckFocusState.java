/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    LossDuckFocusState.java
/// @brief    LossDuckFocusState.
/// @details  Loss duck focus state.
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

public class LossDuckFocusState implements FocusState {
    private static final String TAG = LossDuckFocusState.class.getSimpleName();

    private static LossDuckFocusState mThis;

    /**
     * Get the instance of loss duck focus state.
     */
    public static synchronized LossDuckFocusState getInstance() {
        if (mThis == null) {
            mThis = new LossDuckFocusState();
        }
        return mThis;
    }

    @Override
    public FocusState doMdReqActionAndGetNextState(FocusState lastState,
            int event) {
        LogUtil.info(TAG, "LossDuckFocusState doMdReqActionAndGetNextState event is  " + event);
        FocusState nextState = null;
        boolean ret = false;
        switch (event) {
            case FocusReqType.GAIN_REQ:
                nextState = getInstance();
                break;
            case FocusReqType.GAIN_TRANSIENT_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "LossDuckFocusState GAIN_TRANSIENT_REQ success .");
                    nextState = GainTransientFocusState.getInstance();
                    // StateManager.getInstance().setVrFocusState(true);
                    // StateManager.getInstance().setMediaFocusState(false);
                } else {
                    LogUtil.info(TAG, "LossDuckFocusState GAIN_TRANSIENT_REQ failed");
                    nextState = getInstance();
                    // StateManager.getInstance().setVrFocusState(false);
                }
                break;
            case FocusReqType.PLAY_VR_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "LossDuckFocusState PLAY_VR_REQ success.");
                    // StateManager.getInstance().setVrFocusState(true);
                    // StateManager.getInstance().setMediaFocusState(false);
                } else {
                    LogUtil.info(TAG, "LossDuckFocusState PLAY_VR_REQ failed.");
                    // StateManager.getInstance().setVrFocusState(false);
                }
                nextState = null;
                break;
            case FocusReqType.STOP_VR_REQ:
                AapAudioFocusManager.getInstance().reqHuAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                // StateManager.getInstance().setMediaFocusState(true);
                LogUtil.info(TAG, "LossDuckFocusState STOP_VR_REQ success."); //NOLINT
                nextState = null;
                break;
            case FocusReqType.PLAY_NAVI_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "LossDuckFocusState PLAY_NAVI_REQ success.");
                    // StateManager.getInstance().setNaviFocusState(true);
                    nextState = null;
                } else {
                    LogUtil.info(TAG, "LossDuckFocusState PLAY_NAVI_REQ should not failed.");
                    // StateManager.getInstance().setNaviFocusState(false);
                    nextState = null;
                }
                break;
            case FocusReqType.STOP_NAVI_REQ:
                AapAudioFocusManager.getInstance().reqHuAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
                LogUtil.info(TAG, "LossDuckFocusState STOP_NAVI_REQ success.");
                nextState = null;
                break;
            default:
                LogUtil.info(TAG, "Unknown audio focus request type.FocusReqType is " + event);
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
        LogUtil.info(TAG, "LossDuckFocusState doHuReqActionAndGetNextState event is  "
            + huReqAction.getEvent());
        switch (huReqAction.getEvent()) {
            case AUDIOFOCUS_LOSS:
                if (huReqAction.getSelfAudioId()
                    == ResourceConst.AudioId.PROJECTION_AAP_MEDIA) {
                        nextState = LossFocusState.getInstance();
                        StateManager.getInstance().setMediaFocusState(false);
                }
                break;
            case AUDIOFOCUS_GAIN:
                if (huReqAction.getSelfAudioId() == ResourceConst.AudioId.PROJECTION_AAP_MEDIA) {
                    StateManager.getInstance().setMediaFocusState(true);
                    // AapController.sendMediaPlayKey(true);
                    // AapController.sendMediaPlayKey(false);
                    nextState = GainFocusState.getInstance();
                }
                break;
            case AUDIOFOCUS_PHONE_INTERRUPT_START:
            case AUDIOFOCUS_LOSS_TRANSIENT:
                StateManager.getInstance().setMediaFocusState(false);
                if (huReqAction.getCauseAudioId()
                    == ResourceConst.AudioId.NATIVE_HIGHPRIORITY) {
                    nextState = LossTransientFocusState.getInstance();
                }
                break;
            default:
                LogUtil.info(TAG, "Unknown audio focus request type   FocusReqType is "
                    + huReqAction.getEvent());
                break;
        }
        return nextState;
    }

    @Override
    public void enterState(boolean isMdReq, int reqIndex) {
        LogUtil.info(TAG, "LossDuckFocusState enterState isMDReq is " + isMdReq
            + " reqIndex:" + reqIndex);
        int currentMdRequestIndex = AapAudioFocusManager.getInstance()
            .getCurrentMdRequestIndex();
        int audioFocusState = StateManager.getInstance().getMdCurrentFocusState();
        if ((audioFocusState
                != FocusStateType.AUDIO_FOCUS_STATE_LOSS_TRANSIENT_CAN_DUCK && !isMdReq)
                || (audioFocusState
                != FocusStateType.AUDIO_FOCUS_STATE_LOSS_TRANSIENT_CAN_DUCK && isMdReq
                && reqIndex == currentMdRequestIndex)) {
            AapAudioFocusManager.getInstance().setAudioFocus(
                    FocusStateType.AUDIO_FOCUS_STATE_LOSS_TRANSIENT_CAN_DUCK, true);
            StateManager.getInstance().setMdCurrentFocusState(
                FocusStateType.AUDIO_FOCUS_STATE_LOSS_TRANSIENT_CAN_DUCK);
        }
    }

    @Override
    public void exitState() {
        LogUtil.info(TAG, "LossDuckFocusState exitState.");
    }
}
