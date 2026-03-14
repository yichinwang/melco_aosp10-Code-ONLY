/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;

public interface ISystemStateProcessorListener {
    /**
     * onStateChanged performs corresponding actions when system state changes.
     *
     * @param systemState: new system state.
     */
    void onStateChanged(ESystemState systemState);
}
