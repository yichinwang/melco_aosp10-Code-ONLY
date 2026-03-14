/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.DAMMC_CALL_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.DAMMC_EMERGENCY_AUDIO_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.DAMMC_NEW_AUDIO_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.DAMMC_RVC_CHANGED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.DAMMC_SYSTEM_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is the stub for handle all audio routing related actions (in TBM) during ECall
 * in case when USB_CONNECTION is absent in PROXI
 */
public class DummyAudioModeManagerController implements IAudioModeManagerController {
    /**
     * This method is called when rear camera status changed
     * @param state {@link ERearCameraDisplayState}
     * Do nothing
     */
    @Override
    public void onRearCameraStatusChanged(ERearCameraDisplayState state) {
        MLog.i(TBM_FUNCTION_ID, DAMMC_RVC_CHANGED, state.toString());
    }

    /**
     * Audio request event
     * @param active whether request is active or not
     * Do nothing
     */
    @Override
    public void onAudioRequest(boolean active) {
        MLog.i(TBM_FUNCTION_ID, DAMMC_NEW_AUDIO_REQUEST, Boolean.toString(active));
    }

    /**
     * This method is called when call status (either calltype or callstate) is changed.
     * @param callType type of a call
     * @param callstate state of a call
     * Do nothing
     */
    @Override
    public void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        MLog.i(TBM_FUNCTION_ID, DAMMC_CALL_STATE_CHANGED, "calltype: " + callType
               + ", callState: " + callstate);
    }

    @Override
    public void onSystemStateChanged(ESystemState systemState) {
        MLog.i(TBM_FUNCTION_ID, DAMMC_SYSTEM_STATE_CHANGED, systemState.toString());
    }

    @Override
    public void onEmergencyAudioStatusChanged(EmergencyAudioStatus emergencyAudioStatus) {
        MLog.i(TBM_FUNCTION_ID,
                DAMMC_EMERGENCY_AUDIO_STATUS_CHANGED, emergencyAudioStatus.toString());
    }
}
