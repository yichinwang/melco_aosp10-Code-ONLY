/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    ResourceChangeNotify.java
/// @brief   ResourceChangeNotify.
/// @details ResourceChangeNotify.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource;

/**
 * Notify Projection Application focus and state had been changed.
 */
public interface ResourceChangeNotify {
    /**
     * Notify screen is change durring projetion screen.
     * @param isChanged  true is change, false is not change.
     */
    public void uiScreenChanged(boolean isChanged);

    /**
     * Notify projection application screen focus has been changed.
     * @param screenPriorityId  Priority Id of current screen.
     * @param isUserInitiated true user init.
     */
    public void screenFocusChangedTo(ResourceConst.ScreenPriorityId
            screenPriorityId, boolean isUserInitiated);

    /**
     * Notify projection application audio focus has been changed.
     * @param selfAudioId send to audioId.
     * @param causeAudioId cause audio change audioId.
     * @param focusChange  audio focus duration hint.
     */
    public void audioFocusChangedTo(ResourceConst.AudioId selfAudioId,
            ResourceConst.AudioId causeAudioId,
            ResourceConst.AudioFocusNotify focusChange,
            boolean isFromHfp);

    /**
     * Notify projection carplay audio focus gained.
     * @param audioId carplay audio type.
     */
    public void cpAudioFocusGained(ResourceConst.AudioId audioId);

    /**
     * Notify the app`s state of HU to CarPlay.
     * @param appType phone, siri, navigation, rear camera.
     * @param appState HU, device, none.
     * @param appValue speech, recognizing, none.
     */
    public void appStateChangedTo(ResourceConst.AppType appType,
            ResourceConst.AppState appState, int appValue);

    /**
     * Notify projection application MIC focus has been changed.
     * @param micId current MIC.
     */
    public void micFocusChangedTo(ResourceConst.MicChangeEvent micId);

    /**
     * Notify projection application MIC focus has been changed.
     * @param event current event.
     * @param micId current MIC.
     */
    public void cpMicFocusChangedTo(ResourceConst.MicChangeEvent event,
        ResourceConst.MicFocusRequest micId);

    /**
     * Notify projection application audio source state has changed.
     * @param sourceId current source id.
     * @param audioSourceState state of source id.
     * @param isTaAudio the source id is TA or not, from some TA audio, the type is also entertainment.
     */
    public void audioSourceStateChanged(
        ResourceConst.AudioId sourceId, int audioSourceState, boolean isTaAudio);

    /**
     * Notify projection application screen status has been changed.
     * @param screenStatus current screen status.
     */
    public void screenStatusChangedTo(
        ResourceConst.ScreenStatus screenStatus);

    /**
     * Notify projection application power status has been changed.
     * @param powerStatus current power status.
     */
    public void powerStatusChangedTo(
        ResourceConst.PowerStatus powerStatus);

    /**
     * Notify projection application power off confirm status has been changed.
     * @param status current power off confirm status.
     */
    public void powerOffConfirmChangedTo(
        ResourceConst.PowerOffConfirmStatus status);

    /**
     * Notify vehicle power mode to cp module.
     * @param powerMode current vehicle power mode.
     */
    public void vehiclePowerModeChangedTo(boolean powerMode);

    /**
     * Notify last audio source value is already get from AMM.
     * @param audioId last audio source value.
     */
    public void initLocalLastAudioSource(ResourceConst.AudioId audioId, boolean isForConnect);

    /**
     * Notify last audio source value is already get from AMM.
     */
    public void onDenyStateChange();

    /**
     * Notify mute state changed.
     * @param state mute state.
     */
    public void entertainmentMuteStateChangedTo(int state);

    /**
     * if last Audio id is BTA, reset meta data for AA.
     *
     */
    public void lastAudioBta();

    /**
     * Notifie projection application Alexa that the display card status has changed.
     * @param displayCardStatus current display card status.
     */
    public void alexaDisplayCardStatusChangedTo(boolean displayCardStatus);
}
