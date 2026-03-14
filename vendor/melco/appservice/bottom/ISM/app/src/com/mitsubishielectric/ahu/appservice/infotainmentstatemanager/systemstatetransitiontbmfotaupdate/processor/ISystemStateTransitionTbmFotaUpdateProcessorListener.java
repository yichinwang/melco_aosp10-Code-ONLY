/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.processor;

/**
 * This interface is responsible for notification internal listeners about system state transition
 * TBM FOTA update changes
 */
public interface ISystemStateTransitionTbmFotaUpdateProcessorListener {
    /**
     * notifyPowerButtonPressedTbmFotaUpdate() allows to notify about pressing power button during
     * TBM FOTA update
     */
    void notifyPowerButtonPressedTbmFotaUpdate();
}
