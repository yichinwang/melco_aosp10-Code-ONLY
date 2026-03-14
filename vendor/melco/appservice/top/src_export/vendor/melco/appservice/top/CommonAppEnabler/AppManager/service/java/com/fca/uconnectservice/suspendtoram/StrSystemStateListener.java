/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.suspendtoram;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;

/**
 * A listener that is used for receiving system status updates from
 * InfotainmentStateManagerService.
 */
final class StrSystemStateListener extends ISystemStateListener.Stub {

    @Override
    public void onSystemStateChange(ESystemState state) {
        SuspendToRamController.getInstance().
                updateCurrentSystemState(state);
    }

}
