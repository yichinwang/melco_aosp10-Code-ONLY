/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.hmi;

import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;

public interface IHMIListener {

    default public void onHMIEvent(HMIEvent e) {
        // By default service doesnt have intention to interact with HMI
        CommonLog.d(LibOtaCommonLog.LogID.HMIA_EVENT_IGNORED, e.ordinal());
    }

    default public void onHMIEvent(HMIEvent e, Bundle b) {
        // By default service doesnt have intention to interact with HMI
        CommonLog.d(LibOtaCommonLog.LogID.HMIA_EVENT_IGNORED, e.ordinal());
    }
}
