/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    StateManager.java
/// @brief    StateManager.
/// @details  Manage state.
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

public class StateManager {
    private static StateManager mStateManager;
    // Save the MD Focus request state.
    private volatile int mMdCurrFocusState = FocusStateType.AUDIO_FOCUS_STATE_LOSS;
    // Save the MD Focus request state.
    private volatile int mCurrentMdFocusReq = GalReceiver.AUDIO_FOCUS_STATE_LOSS;
    // Save MD ASR state.
    private volatile int mMdVrState = GalReceiver.VOICE_RECOGNITION_STATE_ENDED;
    private int mHasSendToMdFocus = GalReceiver.AUDIO_FOCUS_STATE_LOSS;
    private int mVrPlayState = -1;
    // Save MD Guidance state.
    private boolean mMdTtsState = false;
    private boolean mHuNaviTtsState = false;
    private boolean mVrFocusState = false;
    private boolean mNaviFocusState = false;
    private boolean mMediaFocusState = false;
    private boolean mSimulateGuidanceStatus = false;
    private boolean mDumpAudioState = false;
    //    private int mAAPConnectState = AA_INIT;
    private boolean mMicFocusState = false;
    private boolean mDuckAudioState = false;
    private boolean mVrReleaseFocusDelayState = false;
    private boolean mNaviReleaseFocusDelayState = false;
    private boolean mReleaseFocusDelayState = false;
    private boolean mIsVrRunningInPowerOff = false;
    private boolean mIsPhoneActiveByRunningVr = false;
    private boolean mIsPhoneRunningInPowerOff = false;
    private boolean mIsPowerOffDelayState = false;
    private boolean mIsVideoShowing = false;
    private boolean mIsPhoneRunningInScreenOff = false;
    private boolean mIsMediaStart = false;
    private boolean mIsNeedSendLossToMd = false;
    private boolean mIsReqNaviInGainTransient = false;
    private boolean mIsGainTransientBeforePhone = false;
    private boolean mIsRealNavi = false;

    /**
     * Get the state manager instance.
     */
    public static synchronized StateManager getInstance() {
        if (mStateManager == null) {
            mStateManager = new StateManager();
        }
        return mStateManager;
    }

    /**
     * Set the phone focus state.
     */
    public void setCurrentMdFocusReq(int focusState) {
        mCurrentMdFocusReq = focusState;
    }

    /**
     * Get the phone focus state.
     */
    public int getCurrentMdFocusReq() {
        return mCurrentMdFocusReq;
    }

    /**
     * Get Current phone focus state.
     */
    public void setMdCurrentFocusState(int audioFocusState) {
        mMdCurrFocusState = audioFocusState;
    }

    /**
     * set Current phone focus state.
     */
    public int getMdCurrentFocusState() {
        return mMdCurrFocusState;
    }

    /**
     * Get the state of  VR.
     */
    public int getVoiceSessionState() {
        return mMdVrState;
    }

    /**
     * Set the state of  VR.
     */
    public  void setVoiceSessionState(int state) {
        mMdVrState = state;
    }

    /**
     * Set TTS  state of  MD.
     */
    public void setMdTtsState(boolean state) {
        mMdTtsState = state;
    }

    /**
     * Get TTS  state of  MD.
     */
    public boolean getMdTtsState() {
        return mMdTtsState;
    }

    /**
     * Set TTS  state of  HU.
     */
    public void setNativeTtsState(boolean state) {
        mHuNaviTtsState = state;
    }

    /**
     * Get TTS  state of  HU.
     */
    public boolean getNativeTtsState() {
        return mHuNaviTtsState;
    }

    /**
     * Set the focus state of  VR.
     */
    public void setVrFocusState(boolean state) {
        mVrFocusState = state;
    }

    /**
     * Get the focus state of  VR.
     */
    public boolean getVrFocusState() {
        return mVrFocusState;
    }

    /**
     * Set Navi focus  state of  MD.
     */
    public void setNaviFocusState(boolean state) {
        mNaviFocusState = state;
        if (!mNaviFocusState) {
            setRealNavi(false);
        }
    }

    /**
     * Get Navi focus  state of  MD.
     */
    public boolean getNaviFocusState() {
        return mNaviFocusState;
    }

    /**
     * Set Media focus  state of  MD.
     */
    public void setMediaFocusState(boolean state) {
        mMediaFocusState = state;
    }

    /**
     * Get Media focus  state of  MD.
     */
    public boolean getMediaFocusState() {
        return mMediaFocusState;
    }

    /**
     * Set vr play state.
     */
    public void setVrPlayState(int vrPlayState) {
        mVrPlayState = vrPlayState;
    }

    /**
     * Get vr play state.
     */
    public int getVrPlayState() {
        return mVrPlayState;
    }

    /**
     * Set mic focus state of MD.
     */
    public void setMicFocusState(boolean state) {
        mMicFocusState = state;
    }

    /**
     * Get mic focus state of MD.
     */
    public boolean getMicFocusState() {
        return mMicFocusState;
    }

    /**
     * Set Duck Audio State.
     */
    public void setDuckAudioState(boolean state) {
        mDuckAudioState = state;
    }

    /**
     * Get Duck Audio State.
     */
    public boolean getDuckAudioState() {
        return mDuckAudioState;
    }

    /**
     * Set Vr Release Focus Delay State.
     */
    public void setVrReleaseFocusDelayState(boolean state) {
        mVrReleaseFocusDelayState = state;
    }

    /**
     * Get Vr Release Focus Delay State.
     */
    public boolean getVrReleaseFocusDelayState() {
        return mVrReleaseFocusDelayState;
    }

    /**
     * Set Navi Release Focus Delay State.
     */
    public void setNaviReleaseFocusDelayState(boolean state) {
        mNaviReleaseFocusDelayState = state;
    }

    /**
     * Get Navi Release Focus Delay State.
     */
    public boolean getNaviReleaseFocusDelayState() {
        return mNaviReleaseFocusDelayState;
    }

    /**
     * Set Vr runing in power off state.
     */
    public void setVrRunningInPowerOffState(boolean state) {
        mIsVrRunningInPowerOff = state;
    }

    /**
     * Get Vr runing in power off state.
     */
    public boolean getVrRunningInPowerOffState() {
        return mIsVrRunningInPowerOff;
    }

    /**
     * Set phone state when running vr.
     */
    public void setPhoneStateByRunningVr(boolean state) {
        mIsPhoneActiveByRunningVr = state;
    }

    /**
     * Get phone state when running vr.
     */
    public boolean getPhoneStateByRunningVr() {
        return mIsPhoneActiveByRunningVr;
    }

    /**
     * Set Phone runing in power off state.
     */
    public void setPhoneRunningInPowerOffState(boolean state) {
        mIsPhoneRunningInPowerOff = state;
    }

    /**
     * Get Phone runing in power off state.
     */
    public boolean getPhoneRunningInPowerOffState() {
        return mIsPhoneRunningInPowerOff;
    }

    /**
     * Set Phone runing in screen off state.
     */
    public void setPhoneRunningInScreenOffState(boolean state) {
        mIsPhoneRunningInScreenOff = state;
    }

    /**
     * Get Phone runing in screen off state.
     */
    public boolean getPhoneRunningInScreenOffState() {
        return mIsPhoneRunningInScreenOff;
    }

    /**
     * Set delay hanle power off state.
     */
    public void setPowerOffDelayState(boolean state) {
        mIsPowerOffDelayState = state;
    }

    /**
     * Get delay hanle power off state.
     */
    public boolean getPowerOffDelayState() {
        return mIsPowerOffDelayState;
    }

    /**
     * Set whether video is showing or not.
     */
    public void setVideoShowing(boolean isShowing) {
        mIsVideoShowing = isShowing;
    }

    /**
     * Get whether video is showing or not.
     */
    public boolean isVideoShowing() {
        return mIsVideoShowing;
    }

    /**
     * Set whether nedia is start or not.
     */
    public void setMediaStart(boolean isStart) {
        mIsMediaStart = isStart;
    }

    /**
     * Get whether nedia is start or not.
     */
    public boolean isMediaStart() {
        return mIsMediaStart;
    }

    /**
     * Set whether set need send loss state to MDi.
     */
    public void setNeedSendLossToMd(boolean isNeedSendLossToMd) {
        mIsNeedSendLossToMd = isNeedSendLossToMd;
    }

    /**
     * Get whether need send loss state to MD.
     */
    public boolean isNeedSendLossToMd() {
        return mIsNeedSendLossToMd;
    }

    /**
     * Set whether set navi focus in  MD request GainTransient.
     */
    public void setReqNaviInGainTransient(boolean isReqNaviInGainTransient) {
        mIsReqNaviInGainTransient = isReqNaviInGainTransient;
    }

    /**
     * Get whether need send loss state to MD.
     */
    public boolean isReqNaviInGainTransient() {
        return mIsReqNaviInGainTransient;
    }

    /**
     * Set whether  GainTransient before call.
     */
    public void setGainTransientBeforePhone(boolean isGainTransientBeforePhone) {
        mIsGainTransientBeforePhone = isGainTransientBeforePhone;
    }

    /**
     * Whether the state before the call is a GainTransient state.
     */
    public boolean isGainTransientBeforePhone() {
        return mIsGainTransientBeforePhone;
    }

    /**
     * Set whether it is a real Navi.
     */
    public void setRealNavi(boolean isRealNavi) {
        mIsRealNavi = isRealNavi;
    }

    /**
     * Get the state the real Navi state.
     */
    public boolean isRealNavi() {
        return mIsRealNavi;
    }

    /**
     * reset all state.
     */
    public void resetAllState() {
        mCurrentMdFocusReq = GalReceiver.AUDIO_FOCUS_STATE_LOSS;
        mMdVrState = GalReceiver.VOICE_RECOGNITION_STATE_ENDED;
        mHasSendToMdFocus = GalReceiver.AUDIO_FOCUS_STATE_LOSS;
        mVrPlayState = -1;
        mMdTtsState = false;
        mHuNaviTtsState = false;
        mVrFocusState = false;
        mNaviFocusState = false;
        mMediaFocusState = false;
        mSimulateGuidanceStatus = false;
        mDumpAudioState = false;
        mMicFocusState = false;
        mDuckAudioState = false;
        mVrReleaseFocusDelayState = false;
        mNaviReleaseFocusDelayState = false;
        // mIsVrRunningInPowerOff = false;
        mIsPowerOffDelayState = false;
        mIsPhoneRunningInPowerOff = false;
        mIsVideoShowing = false;
        mIsPhoneRunningInScreenOff = false;
        mIsMediaStart = false;
        mIsNeedSendLossToMd = false;
        mIsReqNaviInGainTransient = false;
        mIsGainTransientBeforePhone = false;
        mIsRealNavi = false;
    }

}
