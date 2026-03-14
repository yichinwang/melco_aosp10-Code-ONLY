/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;

public interface JudgmentSubscriptionInterface {
    void subscribe(EJudgmentType judgmentType, IJudgmentListener listener);

    void unsubscribe(EJudgmentType judgmentType, IJudgmentListener listener);
}
