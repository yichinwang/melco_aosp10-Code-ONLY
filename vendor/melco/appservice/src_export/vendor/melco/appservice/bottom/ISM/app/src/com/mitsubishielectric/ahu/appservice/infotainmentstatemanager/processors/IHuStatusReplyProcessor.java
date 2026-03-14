package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EResetReason;

/** This interface determines class processing reset reason after reply from VCPU was verified. */
public interface IHuStatusReplyProcessor {
    void processResetReason(EResetReason reason);
}
