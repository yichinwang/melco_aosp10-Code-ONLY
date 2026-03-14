/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

/** This interface is intended to trigger logging upon changes in Judgment restriction */
public interface IJudgmentDecisionLogger {
    /**
     * This method should be called upon each new restriction notified to clients
     *
     * @param judgmentType EJudgmentType, type of jugdment to be restricted
     * @param restrictionState ERestrictionState, is judgment is for operation to be restricted?
     */
    void onRestrictionChanged(EJudgmentType judgmentType, ERestrictionState restrictionState);
    /**
     * This method is intended for changes in judgment caused by diagnostics
     *
     * @param judgmentType EJudgmentType, type of jugdment to be restricted
     * @param restrictionState ERestrictionState, is judgment is for operation to be restricted?
     * @param isJudgmentDisabled were judgment restrictions disabled or not?
     */
    void onRestrictionChangeUponDisableChanged(
            EJudgmentType judgmentType,
            ERestrictionState restrictionState,
            boolean isJudgmentDisabled);
}
