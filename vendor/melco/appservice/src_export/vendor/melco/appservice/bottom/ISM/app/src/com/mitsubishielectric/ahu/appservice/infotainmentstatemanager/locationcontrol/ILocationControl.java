/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol;

/**
 * The interface for the Processor which receives APP_START/APP_STOP/APP_RESUME notifications from
 * VehiclePowerService and controls Location ON/OFF.
 */
public interface ILocationControl {
    /** Notifies the listener that the APP_START notification received and enables location. */
    void enableLocation();

    /** Notifies the listener that the APP_STOP notification received and disables location. */
    void disableLocation();

    /** Returns current location state. */
    ELocationState getCurrentLocationState();
}
