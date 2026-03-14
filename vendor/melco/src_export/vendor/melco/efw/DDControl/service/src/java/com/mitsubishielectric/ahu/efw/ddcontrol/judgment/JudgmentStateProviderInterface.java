/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

/**
 * JudgmentNotificationReceiverInterface.
 *
 * <p>Whenever Judgment Manager gets notified about change of speed, parking state, or periodical
 * timer event it sends them to all JudgmentPairs which it has for processing. In case if Unit User
 * wants to get current Judgment State of some type- Judgment Manager gets it from the corresponding
 * pair Judgment.
 */
public interface JudgmentStateProviderInterface {
    /**
     * Invokes getState Method from Judgment of corresponding Judgment Type
     *
     * @param - Judgment type
     */
    ERestrictionState getState(EJudgmentType judgmentType);
}
