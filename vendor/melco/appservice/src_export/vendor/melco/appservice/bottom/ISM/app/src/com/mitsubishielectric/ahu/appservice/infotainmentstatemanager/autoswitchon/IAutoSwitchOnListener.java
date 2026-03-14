/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.autoswitchon;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAutoSwitchOnMode;

/** The interface for listeners of Auto_SwitchOn and User commands from V-CPU. */
public interface IAutoSwitchOnListener {
    /** Notifies the listener that the command received. */
    void onAutoSwitchOnNotification(EAutoSwitchOnMode inAutoSwitchOn, boolean inUserOnOff);
}
