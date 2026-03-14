/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater;

import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.IVCPUModeListener;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.AbstractVersion;

public interface IUpdater {
    /**
     * Apply new FW version.
     *
     * @param version - new FW version String.
     */
    void startUpdate(AbstractVersion version);
    /**
     * Apply new FW version.
     * Makes sense for VCPU updater implementation only
     *
     * @param version - new FW version String.
     * @param useLDT - whether or not update via LDT
     */
    default void startUpdate(AbstractVersion version, boolean useLDT) {};
    /**
     * Apply new FW version using non interactive mode.
     * Makes sense for VCPU updater implementation only
     */
    default void startUnattendedUpdate(AbstractVersion version) {};

    void finishUpdate();
    /**
     * Current VCPU mode request. Modes list is: OFFICIAL, PBL
     * Makes sense for VCPU updater implementation only
     */
    default void vcpuModeRequest(IVCPUModeListener engModeListener) {};

    /**
     * Rollback update.
     * Recovers initial version of FW
     */
    default void rollbackUpdate() {};
}
