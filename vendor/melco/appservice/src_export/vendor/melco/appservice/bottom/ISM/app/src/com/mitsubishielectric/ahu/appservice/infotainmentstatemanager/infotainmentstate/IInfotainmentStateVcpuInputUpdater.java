/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;

/** This interface is intended to remove Infotainment States from the list */
public interface IInfotainmentStateVcpuInputUpdater {
    /**
     * Remove inactive infotainment state from list of active states
     *
     * @param infotainmentState EISState, enum representing infotainment states
     */
    void deactivateState(EISState infotainmentState);
}
