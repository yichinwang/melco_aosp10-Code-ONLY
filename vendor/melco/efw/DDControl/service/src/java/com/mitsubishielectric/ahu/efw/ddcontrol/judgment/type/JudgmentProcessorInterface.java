/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

public interface JudgmentProcessorInterface {
    EJudgmentType getJudgmentType();

    ERestrictionState processSpeedChange(int speed);

    ERestrictionState processParkingStateChange(EParkingState parkingState);

    ERestrictionState processTimerTickChange(long timeStamp);
}
