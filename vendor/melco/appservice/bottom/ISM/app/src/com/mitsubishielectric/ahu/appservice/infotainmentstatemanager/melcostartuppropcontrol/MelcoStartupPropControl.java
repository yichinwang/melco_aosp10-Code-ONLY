/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.melcostartuppropcontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.MSPC_SETTING_PROPERTY;

import android.os.SystemProperties;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public final class MelcoStartupPropControl implements IMelcoStartupPropControl {
    private static final String MELCO_STARTUP_COMPLETE_PROP_NAME = "vendor.melco.ism_completed";
    private static final String COMPLETE_VALUE = "1";

    @Override
    public void setMelcoStartupComplete() {
        MLog.i(
                ISM_FUNCTION_ID,
                MSPC_SETTING_PROPERTY,
                String.format("'%s' to '%s'", MELCO_STARTUP_COMPLETE_PROP_NAME, COMPLETE_VALUE));
        SystemProperties.set(MELCO_STARTUP_COMPLETE_PROP_NAME, COMPLETE_VALUE);
    }
}
