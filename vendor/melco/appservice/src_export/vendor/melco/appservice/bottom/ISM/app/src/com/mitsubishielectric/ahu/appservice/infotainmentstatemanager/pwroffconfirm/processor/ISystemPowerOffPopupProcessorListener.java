/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.pwroffconfirm.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPowerOffState;

public interface ISystemPowerOffPopupProcessorListener {

    /* Issues VCPU command on result of the "System Power Off" Popup */
    void onSystemPowerOffPopupResultChanged(EPowerOffState powerOffState);
}
