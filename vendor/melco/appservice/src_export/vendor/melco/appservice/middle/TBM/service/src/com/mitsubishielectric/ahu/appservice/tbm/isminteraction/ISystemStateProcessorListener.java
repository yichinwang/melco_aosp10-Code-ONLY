/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;

/**
 * This interface is intended to provide internal subscription on ISM's system state updates
 */
public interface ISystemStateProcessorListener {
    /**
     * This is a callback which will be call every time ISM notifies TBM Service on System state
     * update
     * @param systemState system state, ESystemState
     */
    void onSystemStateChanged(ESystemState systemState);
}
