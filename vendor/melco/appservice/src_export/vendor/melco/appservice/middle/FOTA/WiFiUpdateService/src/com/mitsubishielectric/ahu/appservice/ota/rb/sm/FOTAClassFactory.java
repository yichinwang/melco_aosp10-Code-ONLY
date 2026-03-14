/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm.FOTATBMWIFIStateMachine;

/**
 * Factory class to create state machine that is best matches current hardware
 */
public class FOTAClassFactory {
    private static FOTAStateMachine mSm;

    public synchronized static FOTAStateMachine getStateMachineInstance(Context c) {
        // There is no sense to check TBM HW availability here
        // because WifiUpdateService will not be launched by VPS
        // if the vehicle doesnt have TBM onboard.
        //
        // Therefore FOTATBMWIFIStateMachine will be always created here, no additional
        // condition is required at the moment
        if (mSm != null) {
            mSm.quitNow();
        }
        OtaLog.d(OtaWifiRBUpdateLog.LogID.FOTA_STATE_MACHINE, "FOTATBMWIFIStateMachine");
        mSm = new FOTATBMWIFIStateMachine(c);

        return mSm;
    }
}
