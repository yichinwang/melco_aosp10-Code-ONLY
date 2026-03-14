/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffDoorMode;

public interface ISwitchOffDoorStateProcessor {

    /**
     * Call when door state changes
     *
     * @param eSwitchOffDoorMode state that changed to
     */
    void onSwitchOffDoorStateNotification(ESwitchOffDoorMode eSwitchOffDoorMode);
}
