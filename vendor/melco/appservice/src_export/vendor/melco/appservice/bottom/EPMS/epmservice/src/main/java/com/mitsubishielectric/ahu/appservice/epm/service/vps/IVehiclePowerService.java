/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.vps;

/**
 * IVehiclePowerService - in an interface to send notifications or requests to VehiclePowerService.
 */
public interface IVehiclePowerService {
    /** notifyStartComplete - notify VPS that LastScreenServerService started. */
    void notifyStartComplete();

    /** notifyStopComplete - notify VPS that LastScreenServerService stopped. */
    void notifyStopComplete();

    /** notifyResumeComplete - notify VPS that LastScreenServerService finished resume handling. */
    void notifyResumeComplete();

    /** notifyResumeComplete - notify VPS that LastScreenServerService finished restart handling. */
    void notifyRestartComplete();
}
