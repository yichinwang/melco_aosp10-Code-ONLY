/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus;

import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;

/** Interface for internal listener of Boot Daemon status notifications */
public interface IBootDaemonStatusProcessorListener {
    /**
     * Method to be called when Boot Daemon finished
     *
     * @param screenProgress - the screen which had been shown during early boot phase
     */
    void bootDaemonFinished(EScreenProgress screenProgress);
}
