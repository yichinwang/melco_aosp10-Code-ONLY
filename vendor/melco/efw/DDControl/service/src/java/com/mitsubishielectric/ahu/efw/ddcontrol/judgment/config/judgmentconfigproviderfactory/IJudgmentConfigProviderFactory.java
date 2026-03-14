/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders.IJudgmentConfigProvider;

/**
 * IJudgmentConfigProviderFactory interface serve to give VehicleConfig dependencies for
 * JudgmentConfig class according to external dependency such as CAN bus architecture.
 */
public interface IJudgmentConfigProviderFactory {
    IJudgmentConfigProvider createJudgmentConfigProvider();
}
