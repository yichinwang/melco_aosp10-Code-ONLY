/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.systemstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;

public class SystemStateProxy extends ISystemStateListener.Stub {
    private ESystemState mCurrentState;
    private SystemStateSM mSystemStateSM;

    public SystemStateProxy(FOTAStateMachine sm, ISMAdapter ismAdapter) {
        mSystemStateSM = new SystemStateSM("SystemStateSM", sm, ismAdapter);
        mSystemStateSM.start();
    }

    public ESystemState getSystemState() {
        return mCurrentState;
    }

    @Override
    public void onSystemStateChange(ESystemState newState) {
        OtaLog.i(OtaWifiRBUpdateLog.LogID.SmLog, "SystemStateProxy: current state " + String.valueOf((Object)mCurrentState)  + ", new state " + newState);

        mSystemStateSM.sendSMMessage(newState);
        mCurrentState = newState;
    }
}
