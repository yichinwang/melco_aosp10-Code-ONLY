/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMC_AUDIO_REQ_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMC_CALL_STATE_CHANGED_DURING_RVC;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMMC_CALL_STATE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IsmACallStatusHelper;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public final class AudioModeManagerControllerTest {

    private final ECallType mDefaultCallType = ECallType.TYPE_CALL_ECALL;

    private AudioModeManagerAdapter mAudioModeManagerAdapterMock = mock(AudioModeManagerAdapter.class);
    private AudioModeManagerController mController;

    public AudioModeManagerControllerTest() {
        mController = new AudioModeManagerController(mAudioModeManagerAdapterMock);
        mController.onSystemStateChanged(ESystemState.FULL);
        mController.onEmergencyAudioStatusChanged(EmergencyAudioStatus.ON);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullAudioModeManagerAdapter() {
        new AudioModeManagerController(null);
    }

    @Test
    public void audioRequestWithStatusActive() {
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        mController.onAudioRequest(true);
        verify(mAudioModeManagerAdapterMock, times(0)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(0)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(0)).startVoiceCallProcessing();
        verify(mAudioModeManagerAdapterMock, times(0)).requestMic(any());

        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        mController.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        verify(mAudioModeManagerAdapterMock, times(1))
                .routeAudioForCall(ECallType.TYPE_CALL_ECALL);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(1))
                .requestMic(ECallType.TYPE_CALL_ECALL);
        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
    }

    @Test
    public void audioRequestWithStatusNotActiveBeforeAudioWasActive() {
        mController.onAudioRequest(false);

        verify(mAudioModeManagerAdapterMock, times(0)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(0)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(0)).startVoiceCallProcessing();
        verify(mAudioModeManagerAdapterMock, times(0)).requestMic(any());
    }

    @Test
    public void audioRequestWithStatusNotActiveBeforeAudioWasActiveSeveralTimes() {
        mController.onAudioRequest(false);
        mController.onAudioRequest(false);
        mController.onAudioRequest(false);

        verify(mAudioModeManagerAdapterMock, times(0)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(0)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(0)).startVoiceCallProcessing();
        verify(mAudioModeManagerAdapterMock, times(0)).requestMic(any());
    }

    @Test
    public void audioRequestWithStatusNotActiveAfterAudioWasActive() {
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        initAudioActiveBefore();
        initMicRequestedBefore();

        mController.onAudioRequest(false);
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);

        verify(mAudioModeManagerAdapterMock, times(1)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(mDefaultCallType);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verifyNoMoreInteractions(mAudioModeManagerAdapterMock);
    }

    @Test
    public void audioRequestWithStatusNotActiveAfterAudioWasActiveSeveralTimes() {
        initAudioActiveBefore();
        initMicRequestedBefore();
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        mController.onAudioRequest(false);
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        mController.onAudioRequest(false);
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        mController.onAudioRequest(false);
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);

        verify(mAudioModeManagerAdapterMock, times(1)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(mDefaultCallType);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verifyNoMoreInteractions(mAudioModeManagerAdapterMock);
    }

    @Test
    public void callStatusChangeToCallEstablishedAndAudioAndMicWereNotRequestedBefore() {
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_ESTABLISHED);

        verify(mAudioModeManagerAdapterMock, times(0)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(0)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(0)).startVoiceCallProcessing();
    }

    @Test
    public void callStatusChangeToCallIdleBeforeAudioWasRequested() {
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_IDLE);

        verify(mAudioModeManagerAdapterMock, times(0)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(0)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(0)).startVoiceCallProcessing();
        verify(mAudioModeManagerAdapterMock, times(0)).requestMic(mDefaultCallType);
    }

    @Test
    public void callStatusChangeToCallFailBeforeAudioWasRequested() {
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_FAIL);

        verifyNoMoreInteractions(mAudioModeManagerAdapterMock);
    }

    @Test
    public void callStatusChangeToCallNotAvailableBeforeAudioWasRequested() {
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);

        verifyNoMoreInteractions(mAudioModeManagerAdapterMock);
    }

    @Test
    public void callStatusChangeToCallIdleAfterAudioWasRequested() {
        initAudioActiveBefore();
        initMicRequestedBefore();
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_IDLE);

        verify(mAudioModeManagerAdapterMock, times(1)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(mDefaultCallType);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verifyNoMoreInteractions(mAudioModeManagerAdapterMock);
    }


    @Test
    public void callStatusChangeToCallFailAfterAudioWasRequested() {
        initAudioActiveBefore();
        initMicRequestedBefore();
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_FAIL);

        verify(mAudioModeManagerAdapterMock, times(1)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(mDefaultCallType);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verifyNoMoreInteractions(mAudioModeManagerAdapterMock);
    }

    @Test
    public void callStatusChangeToCallNotAvailableAfterAudioWasRequested() {
        initAudioActiveBefore();
        initMicRequestedBefore();
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);

        verify(mAudioModeManagerAdapterMock, times(1)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(mDefaultCallType);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verifyNoMoreInteractions(mAudioModeManagerAdapterMock);
    }

    @Test
    public void callStatusChangeToCallIdleAfterAudioWasRequestedSeveralTimes() {
        initAudioActiveBefore();
        initMicRequestedBefore();
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_ENDED);
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_ENDED);
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_ENDED);

        verify(mAudioModeManagerAdapterMock, times(1)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(mDefaultCallType);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verifyNoMoreInteractions(mAudioModeManagerAdapterMock);
    }

    @Test
    public void callStatusChangeToCallFailAfterAudioWasRequestedSeveralTimes() {
        initAudioActiveBefore();
        initMicRequestedBefore();
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_FAIL);
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_FAIL);
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_FAIL);

        verify(mAudioModeManagerAdapterMock, times(1)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(mDefaultCallType);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verifyNoMoreInteractions(mAudioModeManagerAdapterMock);
    }

    @Test
    public void callStatusChangeToCallNotAvailableAfterAudioWasRequestedSeveralTimes() {
        initAudioActiveBefore();
        initMicRequestedBefore();
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);

        verify(mAudioModeManagerAdapterMock, times(1)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(mDefaultCallType);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verifyNoMoreInteractions(mAudioModeManagerAdapterMock);
    }

    @Test
    public void testExceptionWhenNoAudioStreamControllerAvailableonAudioRequest() {
        final String errorMsg = "java.lang.NullPointerException";
        initAudioActiveBefore();

        MLog.w(TBM_FUNCTION_ID, AMMC_AUDIO_REQ_EXCEPTION, errorMsg);
    }

    @Test
    public void testExceptionWhenNoAudioStreamControllerAvailableOnCallStateChange() {
        final String errorMsg = "java.lang.NullPointerException";
        mController.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ESTABLISHED);

        MLog.w(TBM_FUNCTION_ID, AMMC_CALL_STATE_EXCEPTION, errorMsg);
    }

    @Test
    public void testRVCChangedToNotActiveAndAssistCall() {
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_DIALING);
        mController.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_DIALING);
        initAudioActiveBefore();
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);

        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(ECallType.TYPE_CALL_ASSIST_1);
        verify(mAudioModeManagerAdapterMock, times(1)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
    }

    @Test
    public void testRVCActiveAndAssistCall() {
        final String errMsg = "CallType = TYPE_CALL_ASSIST_1; CallState = STATE_CALL_CALL_ESTABLISHED";
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        mController.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_CALL_ESTABLISHED);

        verify(mAudioModeManagerAdapterMock, times(0)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(0)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(0)).startVoiceCallProcessing();
        verify(mAudioModeManagerAdapterMock, times(0)).requestMic(any());

        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        MLog.i(TBM_FUNCTION_ID, AMMC_CALL_STATE_CHANGED_DURING_RVC, errMsg);
    }

    @Test
    public void testStopInterrupt() {
        initMicRequestedBefore();
        initAudioActiveBefore();
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_IDLE);
        mController.onAudioRequest(false);
        mController.onEmergencyAudioStatusChanged(EmergencyAudioStatus.OFF);

        verify(mAudioModeManagerAdapterMock, times(1)).unrouteAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(1)).releaseMic(mDefaultCallType);
        verify(mAudioModeManagerAdapterMock, times(1)).stopSignalProcessing();
    }

    @Test
    public void testOnAudioRequestWithActiveRvcAndECall() {
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        mController.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        mController.onAudioRequest(true);
        verify(mAudioModeManagerAdapterMock, times(1))
                .routeAudioForCall(ECallType.TYPE_CALL_ECALL);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(ECallType.TYPE_CALL_ECALL);
        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
    }

    @Test
    public void testOnAudioRequestWithRvcAndIVACall() {
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        mController.onAudioRequest(false);
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_DIALING);
        mController.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_DIALING);
        mController.onAudioRequest(true);
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        verify(mAudioModeManagerAdapterMock, times(1))
                .routeAudioForCall(ECallType.TYPE_CALL_IVA);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(ECallType.TYPE_CALL_IVA);
        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
    }

    @Test
    public void testOnAudioRequestWithRvcAndAssistCall() {
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        mController.onAudioRequest(false);
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        mController.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_DIALING);
        mController.onAudioRequest(true);
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        verify(mAudioModeManagerAdapterMock, times(1))
                .routeAudioForCall(ECallType.TYPE_CALL_ASSIST);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(ECallType.TYPE_CALL_ASSIST);
        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
    }

    @Test
    public void testAudioRoutingRegardingSystemState() {
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        mController.onSystemStateChanged(ESystemState.STANDBY);
        mController.onAudioRequest(true);
        mController.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_INCOMING_CALL);
        verifyZeroInteractions(mAudioModeManagerAdapterMock);

        mController.onSystemStateChanged(ESystemState.PARTIAL);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(1)).requestMic(ECallType.TYPE_CALL_ECALL);
        verify(mAudioModeManagerAdapterMock, times(1))
                .routeAudioForCall(ECallType.TYPE_CALL_ECALL);

        mController.onSystemStateChanged(ESystemState.TIMED);
        mController.onSystemStateChanged(ESystemState.FULL);
        verifyNoMoreInteractions(mAudioModeManagerAdapterMock);
    }

    @Test
    public void testAudioRoutingForAcnCall() {
        mController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        mController.onAudioRequest(true);
        verify(mAudioModeManagerAdapterMock, times(0)).routeAudioForCall(any(ECallType.class));
        verify(mAudioModeManagerAdapterMock, times(0)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(0)).startVoiceCallProcessing();
        verify(mAudioModeManagerAdapterMock, times(0)).requestMic(any());

        mController.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_LOADING);
        verify(mAudioModeManagerAdapterMock, times(1))
                .routeAudioForCall(ECallType.TYPE_CALL_ACNCALL);
        verify(mAudioModeManagerAdapterMock, times(1)).setDefaultVolume();
        verify(mAudioModeManagerAdapterMock, times(1))
                .requestMic(ECallType.TYPE_CALL_ACNCALL);
    }

    private void initMicRequestedBefore() {
        mController.onCallStateChanged(mDefaultCallType, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
    }

    private void initAudioActiveBefore() {
        mController.onAudioRequest(true);
    }
}
