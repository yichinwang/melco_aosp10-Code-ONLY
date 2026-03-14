/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheftControl.IAntitheftControlListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import java.util.Objects;

public final class AntitheftInfotainmentStateProcessor implements IAntitheftControlListener {
    private final IInfotainmentStateControl mInfotainmentStateController;

    public AntitheftInfotainmentStateProcessor(
            IInfotainmentStateControl infotainmentStateController) {
        mInfotainmentStateController =
                Objects.requireNonNull(
                        infotainmentStateController, "IInfotainmentStateControl parameter is null");
    }

    @Override
    public void onAntitheftStateChanged(boolean state) {
        if (state) {
            mInfotainmentStateController.addState(EISState.AntiTheft);
        } else {
            mInfotainmentStateController.removeState(EISState.AntiTheft);
        }
    }
}
