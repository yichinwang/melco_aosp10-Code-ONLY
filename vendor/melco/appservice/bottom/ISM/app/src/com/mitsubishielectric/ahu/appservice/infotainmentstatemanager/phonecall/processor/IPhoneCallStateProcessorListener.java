/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;

public interface IPhoneCallStateProcessorListener {

    /* Notifies listeners about phone call state change */
    void onPhoneCallStateChanged(EPhoneCallState callState);
}
