/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.melcostartuppropcontrol;

/**
 * IMelcoStartupPropControl - is an interface to control value of the "vendor.melco.ism_completed"
 * system property.
 */
public interface IMelcoStartupPropControl {
    /** setMelcoStartupComplete - sets value of "vendor.melco.ism_completed" to "completed" (1). */
    void setMelcoStartupComplete();
}
