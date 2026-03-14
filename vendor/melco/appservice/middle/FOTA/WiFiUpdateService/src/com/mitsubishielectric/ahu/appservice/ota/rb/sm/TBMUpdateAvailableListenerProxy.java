/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.ITBMUpdateAvailableListener;

import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

public class TBMUpdateAvailableListenerProxy implements ITBMUpdateAvailableListener {
    private FOTAStateMachine mFOTAStateMachine;

    public TBMUpdateAvailableListenerProxy(FOTAStateMachine sm) {
        mFOTAStateMachine = sm;
    }

    @Override
    public void onUpdateAvailable() {
       mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SERVER_INITIATED_UPDATE);
    }
}
