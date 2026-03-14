/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IEmergencyAudioStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IRearCameraStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.ISystemStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.IAudioRequestProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;

/**
 * Interface describes methods for interaction with AudioModeManager and AudioMicManager
 */
public interface IAudioModeManagerController extends IAudioRequestProcessorListener,
        ICallStateProcessorListener, IRearCameraStatusProcessorListener,
        ISystemStateProcessorListener, IEmergencyAudioStatusProcessorListener {
    /**
     * This method is called when rear camera status changed
     * @param state {@link ERearCameraDisplayState}
     */
    void onRearCameraStatusChanged(ERearCameraDisplayState state);

    /**
     * Audio request event
     * @param active whether request is active or not
     */
    void onAudioRequest(boolean active);

    /**
     * This method is called when call status (either calltype or callstate) is changed.
     * @param callType type of a call
     * @param callstate state of a call
     */
    void onCallStateChanged(ECallType callType, ECallStatus callstate);

    /**
     * This method is called when system state change is notified by ISM.
     * @param systemState {@link ESystemState}
     */
    void onSystemStateChanged(ESystemState systemState);
}
