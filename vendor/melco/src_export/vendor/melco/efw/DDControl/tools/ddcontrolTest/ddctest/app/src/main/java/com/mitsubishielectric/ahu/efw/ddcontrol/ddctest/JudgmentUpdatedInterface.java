package com.mitsubishielectric.ahu.efw.ddcontrol.ddctest;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

public interface JudgmentUpdatedInterface {
    void onUpdate(EJudgmentType judgmentType, ERestrictionState restrictionState);
}
