package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor.IAvailabilityStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import java.util.Objects;

public class MmiOffInfotainmentStateProcessor implements IAvailabilityStateProcessorListener {
    private final IInfotainmentStateControl mInfotainmentStateControler;

    public MmiOffInfotainmentStateProcessor(IInfotainmentStateControl infotainmentStateControler) {
        mInfotainmentStateControler =
                Objects.requireNonNull(
                        infotainmentStateControler, "IInfotainmentStateControl parameter is null");
    }

    @Override
    public void onStateChanged(EAvailabilityType availabilityType, boolean state) {
        if (availabilityType == EAvailabilityType.UserOnOff) {
            if (!state) {
                mInfotainmentStateControler.addState(EISState.MMI_OFF);
            } else {
                mInfotainmentStateControler.removeState(EISState.MMI_OFF);
            }
        }
    }
}
