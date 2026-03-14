/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

/**
 * The interface for Listeners of following notifications from VehiclePowerService: APP_START,
 * APP_RESTART, APP_STOP, APP_RESUME.
 */
public interface IVehiclePowerServiceStateListener {
    /** Notifies the listener that the APP_START notification received. */
    void onAppStart();

    /** Notifies the listener that the APP_RESTART notification received. */
    void onAppRestart();

    /** Notifies the listener that the APP_STOP notification received. */
    void onAppStop();

    /** Notifies the listener that the APP_RESUME notification received. */
    void onAppResume();
}
