/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPowerOffState;

public interface ISystemPowerOffPopupProcessor {
    void onSystemPowerOffPopupResult(EPowerOffState state);
}
