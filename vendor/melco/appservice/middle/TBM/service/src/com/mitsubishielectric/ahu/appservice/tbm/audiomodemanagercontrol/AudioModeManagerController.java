/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMC_AUDIO_REQUEST_DURING_RVC;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMC_AUDIO_REQ_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMC_CALL_STATE_CHANGED_DURING_RVC;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMC_CALL_STATE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMC_NEW_AUDIO_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMC_NOT_ALLOWED_TO_ROUTE_AUDIO;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IsmACallStatusHelper;

import java.util.Objects;

/**
 * This unit is supposed to handle all audio routing related actions (in TBM) during any call
 */
public class AudioModeManagerController implements IAudioModeManagerController {

    private final AudioModeManagerAdapter mAudioModeManagerAdapter;

    private ECallType mCallType = ECallType.TYPE_CALL_SNA;
    private ECallStatus mCallStatus = ECallStatus.STATE_CALL_SNA;
    private ECallType mStartedCallType = ECallType.TYPE_CALL_SNA;
    private ESystemState mSystemState = ESystemState.UNKNOWN;
    private EmergencyAudioStatus mEmergencyAudioStatus = EmergencyAudioStatus.OFF;
    private boolean mRearCameraActive;
    private boolean mAssistCall;
    private boolean mAudioRequest;
    private boolean mAudioRequestLast;
    private boolean mAudioRouted;

    public AudioModeManagerController(AudioModeManagerAdapter audioModeManagerAdapter) {
        mAudioModeManagerAdapter = Objects.requireNonNull(audioModeManagerAdapter,
                "TBM.AudioModeManagerController: AudioModeManagerAdapter should be not null");
    }

    @Override
    public synchronized void onRearCameraStatusChanged(ERearCameraDisplayState state) {
        mRearCameraActive = (state == ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);

        if (!mRearCameraActive && (mAudioRequest != mAudioRequestLast)) {
            handleAudioRequest(mAudioRequest);
        }
    }

    @Override
    public synchronized void onAudioRequest(boolean active) {
        MLog.i(TBM_FUNCTION_ID, AMMC_NEW_AUDIO_REQUEST, Boolean.toString(active));
        mAudioRequest = active;
        if (IsmACallStatusHelper.isACallOff() && mRearCameraActive && mAssistCall) {
            MLog.i(TBM_FUNCTION_ID, AMMC_AUDIO_REQUEST_DURING_RVC, Boolean.toString(active));
        } else {
            handleAudioRequest(active);
        }
    }

    private void handleAudioRequest(boolean active) {
        try {
            if (active) {
                requestAudio();
            } else {
                handleStopInterrupt();
            }
        } catch (Exception ex) {
            logException(AMMC_AUDIO_REQ_EXCEPTION, ex);
        }
        mAudioRequestLast = active;
    }

    @Override
    public synchronized void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        mCallType = callType;
        mCallStatus = callstate;
        mAssistCall = isAssistCall(callType);

        if (IsmACallStatusHelper.isACallOff() && mRearCameraActive && mAssistCall) {
            MLog.i(TBM_FUNCTION_ID, AMMC_CALL_STATE_CHANGED_DURING_RVC, "CallType = "
                   + callType.name() + "; CallState = " + callstate.name());
        } else {
            if (isAllowedToRouteAudio()) {
                onAudioRequest(mAudioRequest);
            }
            handleCallStateChange(callstate);
        }
    }

    @Override
    public synchronized void onSystemStateChanged(ESystemState systemState) {
        mSystemState = systemState;
        if (isAllowedSystemState()) {
            triggerAudioRequestWithCurrentState();
        }
    }

    @Override
    public void onEmergencyAudioStatusChanged(EmergencyAudioStatus emergencyAudioStatus) {
        mEmergencyAudioStatus = emergencyAudioStatus;
        triggerAudioRequestWithCurrentState();
    }

    private void triggerAudioRequestWithCurrentState() {
        onAudioRequest(mAudioRequest);
        onCallStateChanged(mCallType, mCallStatus);
    }

    private void handleCallStateChange(ECallStatus callState) {
        try {
            if (callState == ECallStatus.STATE_CALL_IDLE) {
                handleStopInterrupt();
            }
        } catch (Exception ex) {
            logException(AMMC_CALL_STATE_EXCEPTION, ex);
        }
    }

    private void requestAudio() {
        if (isAllowedToRouteAudio()) {
            mAudioModeManagerAdapter.routeAudioForCall(mCallType);
            mAudioModeManagerAdapter.setDefaultVolume();
            mAudioModeManagerAdapter.requestMic(mCallType);
            mAudioRouted = true;
            mStartedCallType = mCallType;
        } else {
            MLog.i(TBM_FUNCTION_ID, AMMC_NOT_ALLOWED_TO_ROUTE_AUDIO);
        }
    }

    private void handleStopInterrupt() {
        if (isAllowedToUnrouteAudio()) {
            mAudioModeManagerAdapter.stopSignalProcessing();
            mAudioModeManagerAdapter.releaseMic(mStartedCallType);
            mAudioModeManagerAdapter.unrouteAudioForCall(mStartedCallType);
            mAudioRouted = false;
            mStartedCallType = ECallType.TYPE_CALL_SNA;
        }
    }

    private boolean isAllowedToRouteAudio() {
        boolean audioInterruptAllowed = !mAudioRouted
                || (isEmergencyCall(mCallType) && isAssistCall(mStartedCallType));
        return audioInterruptAllowed
                && isCallStateSupported()
                && isAllowedSystemState()
                && mEmergencyAudioStatus == EmergencyAudioStatus.ON;
    }

    private boolean isAllowedToUnrouteAudio() {
        return mAudioRouted
                && !mAudioRequest
                && mCallStatus == ECallStatus.STATE_CALL_IDLE
                && mEmergencyAudioStatus == EmergencyAudioStatus.OFF;
    }

    private boolean isCallStateSupported() {
        boolean result = false;
        if (isEmergencyCall(mCallType)) {
            result = true;
        }
        if (isAssistCall(mCallType)) {
            result = mCallStatus == ECallStatus.STATE_CALL_DIALING;
        }
        return result;
    }

    private boolean isAllowedSystemState() {
        return mSystemState == ESystemState.FULL
                || mSystemState == ESystemState.TIMED
                || mSystemState == ESystemState.PARTIAL;
    }

    private boolean isEmergencyCall(ECallType callType) {
        return callType == ECallType.TYPE_CALL_ECALL || callType == ECallType.TYPE_CALL_ACNCALL;
    }

    private boolean isAssistCall(ECallType callType) {
        return callType.isAssistCall() || callType == ECallType.TYPE_CALL_IVA;
    }
}
