/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.ota.common.rearcamera.IRearCameraStateListener;

public class RearCameraStateProxy implements IRearCameraStateListener {
    private USBAbstractSM mSateMachine;

    public RearCameraStateProxy(USBAbstractSM abstractSM) {
        mSateMachine = abstractSM;
    }

    @Override
    public void onRearCameraDisplayStateChanged(ERearCameraDisplayState callState) {
        int rebootDelayMsec = 0;
        mSateMachine.sendSMMessage(SMMessage.SM_MESSAGE_REAR_CAMERA_NOT_DISPLAYED, rebootDelayMsec, 0);
    }
}
