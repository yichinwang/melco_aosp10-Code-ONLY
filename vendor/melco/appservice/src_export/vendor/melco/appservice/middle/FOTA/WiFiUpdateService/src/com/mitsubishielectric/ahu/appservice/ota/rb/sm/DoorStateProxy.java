/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IDoorStateListener;

public class DoorStateProxy implements IDoorStateListener {
    private FOTAStateMachine mFOTAStateMachine;

    public DoorStateProxy(FOTAStateMachine sm) {
        mFOTAStateMachine = sm;
    }

    @Override
    public void onDoorStateChanged(int state) {
        if (state == IDoorStateListener.DOOR_OPENED) {
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_DRIVER_DOOR_OPEN);
        } else if (state == IDoorStateListener.DOOR_CLOSED) {
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_DRIVER_DOOR_CLOSED);
        }
    }
}
