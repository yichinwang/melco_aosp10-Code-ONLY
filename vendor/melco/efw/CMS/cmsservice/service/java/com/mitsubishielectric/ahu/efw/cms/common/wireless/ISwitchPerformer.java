/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.wireless;

/** Performs switching of adapter. */
public interface ISwitchPerformer {

    /**
     * Performs switching of adapter by action.
     *
     * @param action performs switch on if action is true and switch off otherwise.
     */
    boolean doSwitch(boolean action);

    /** Gets {@link AdapterState} regarding adapters state. */
    AdapterState getState();
}
