package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor.IOtaLockStateProcessorListener;
import java.util.Objects;

public class OtaLockInfotainmentStateProcessor implements IOtaLockStateProcessorListener {
    private final IInfotainmentStateControl mInfotainmentStateController;

    public OtaLockInfotainmentStateProcessor(
            IInfotainmentStateControl infotainmentStateController) {
        mInfotainmentStateController =
                Objects.requireNonNull(
                        infotainmentStateController, "IInfotainmentStateControl parameter is null");
    }

    @Override
    public void onOtaLockStateChanged(EOtaLockState state) {
        if (state == EOtaLockState.ON) {
            mInfotainmentStateController.addState(EISState.OtaLock);
        } else {
            mInfotainmentStateController.removeState(EISState.OtaLock);
        }
    }
}
