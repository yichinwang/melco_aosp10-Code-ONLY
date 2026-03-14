/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;

public interface IPhoneDisplayStateProcessorListener {
    /**
     * onPhoneDisplayStateChanged performs corresponding actions when display state changes.
     *
     * @param state: new display state.
     */
    void onPhoneDisplayStateChanged(EPhoneDisplayState state);
}
