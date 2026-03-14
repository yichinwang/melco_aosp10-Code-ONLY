/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    LossFocusState.java
/// @brief    LossFocusState.
/// @details  Loss focus state.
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

public class LossFocusState implements FocusState {
    private static final String TAG = LossFocusState.class.getSimpleName();

    private static LossFocusState mThis;

    /**
     * Get the instance of loss focus state.
     */
    public static synchronized LossFocusState getInstance() {
        if (mThis == null) {
            mThis = new LossFocusState();
        }
        return mThis;
    }

    @Override
    public FocusState doMdReqActionAndGetNextState(FocusState lastState,
            int event) {
        LogUtil.info(TAG, "LossFocusState doMdReqActionAndGetNextState event is " + event);
        boolean ret = false;
        FocusState nextState = null;
        boolean nativeNaviState = false;
        switch (event) {
            case FocusReqType.GAIN_REQ:
                nativeNaviState = StateManager.getInstance().getNativeTtsState();
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_MEDIA_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "LossFocusState GAIN_REQ success.");
                    // StateManager.getInstance().setMediaFocusState(true);
                    if (nativeNaviState == true) {
                        nextState = LossDuckFocusState.getInstance();
                    } else {
                        nextState = GainFocusState.getInstance();
                    }
                } else {
                    // StateManager.getInstance().setMediaFocusState(false);
                    LogUtil.info(TAG, "LossFocusState GAIN_REQ failed.");
                    nextState = getInstance();
                }
                break;
            case FocusReqType.GAIN_TRANSIENT_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "LossFocusState GAIN_TRANSIENT_REQ success.");
                    nextState = GainTransientFocusState.getInstance();
                    // StateManager.getInstance().setVrFocusState(true);
                    // StateManager.getInstance().setMediaFocusState(false);
                } else {
                    LogUtil.info(TAG, "LossFocusState GAIN_TRANSIENT_REQ failed.");
                    nextState = getInstance();
                    // StateManager.getInstance().setVrFocusState(false);
                }
                break;
            case FocusReqType.GAIN_TRANSIENT_MAY_DUCK_REQ:
                ret = AapAudioFocusManager.getInstance().reqHuAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_GAIN);
                if (ret) {
                    LogUtil.info(TAG, "LossFocusState GAIN_TRANSIENT_MAY_DUCK_REQ   success.");
                    nextState = GainTransientFocusState.getInstance();
                    // StateManager.getInstance().setNaviFocusState(true);
                } else {
                    LogUtil.info(TAG, "LossFocusState GAIN_TRANSIENT_MAY_DUCK_REQ   failed.");
                    nextState = getInstance();
                    // StateManager.getInstance().setNaviFocusState(false);
                }
                break;
            case FocusReqType.PLAY_VR_REQ:
                LogUtil.info(TAG, "LossFocusState PLAY_VR_REQ skip it.");
                break;
            case FocusReqType.RELEASE_REQ:
                nextState = LossFocusState.getInstance();
                break;
            default:
                LogUtil.info(TAG, "Unknown audio focus request type :FocusReqType is " + event);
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
        LogUtil.info(TAG, "LossFocusState doHuReqActionAndGetNextState event is "
            + huReqAction.getEvent());
        LogUtil.info(TAG, "LossFocusState doHuReq self id: " + huReqAction.getSelfAudioId()
            + " cause id :" + huReqAction.getCauseAudioId());
        switch (huReqAction.getEvent()) {
            case AUDIOFOCUS_GAIN:
                if (huReqAction.getSelfAudioId() == ResourceConst.AudioId.PROJECTION_AAP_MEDIA) {
                    int mdFocusReq = StateManager.getInstance().getCurrentMdFocusReq();
                    LogUtil.info(TAG, "LossFocusState mdFocusReq is " + mdFocusReq);
                    if (mdFocusReq == GalReceiver.AUDIO_FOCUS_GAIN) {
                        StateManager.getInstance().setMediaFocusState(true);
                        // AapController.getInstance().sendMediaPlayKey(true);
                        // AapController.getInstance().sendMediaPlayKey(false);
                        nextState = GainFocusState.getInstance();
                    } else {
                        LogUtil.info(TAG, "LossFocusState md do not has gain focus do noting");
                    }
                } else if (huReqAction.getSelfAudioId()
                    == ResourceConst.AudioId.PROJECTION_AAP_VR) {
                    nextState = GainTransientFocusState.getInstance();
                }
                break;
            case AUDIOFOCUS_LOSS:
                if (huReqAction.getSelfAudioId() == ResourceConst.AudioId.PROJECTION_AAP_MEDIA) {
                    StateManager.getInstance().setMediaFocusState(false);
                }
                break;
            case AUDIOFOCUS_PHONE_INTERRUPT_END:
                boolean isGainTransientBeforePhone = StateManager.getInstance().isGainTransientBeforePhone();
                LogUtil.info(TAG, "LossFocusState phone end isGainTransientBeforePhone:" + isGainTransientBeforePhone);
                if (isGainTransientBeforePhone) {
                    StateManager.getInstance().setGainTransientBeforePhone(false);
                    nextState = null;
                }
                break;
            default:
                LogUtil.info(TAG, "Unknown audio focus request type :FocusReqType is "
                    + huReqAction.getEvent());
                break;
        }
        return nextState;
    }

    @Override
    public void enterState(boolean isMdReq, int reqIndex) {
        LogUtil.info(TAG, "LossFocusState enterState isMDReq is " + isMdReq
            + " reqIndex:" + reqIndex);
        int currentMdRequestIndex = AapAudioFocusManager.getInstance()
            .getCurrentMdRequestIndex();
        int audioFocusState = StateManager.getInstance().getMdCurrentFocusState();
        if ((audioFocusState
                != FocusStateType.AUDIO_FOCUS_STATE_LOSS && !isMdReq)
                || (audioFocusState
                != FocusStateType.AUDIO_FOCUS_STATE_LOSS && isMdReq
                && reqIndex == currentMdRequestIndex)) {
            AapAudioFocusManager.getInstance().setAudioFocus(
                    FocusStateType.AUDIO_FOCUS_STATE_LOSS, true);
            StateManager.getInstance().setMdCurrentFocusState(
                FocusStateType.AUDIO_FOCUS_STATE_LOSS);
        }
    }

    @Override
    public void exitState() {
        LogUtil.info(TAG, "LossFocusState exitState. ");
    }
}
