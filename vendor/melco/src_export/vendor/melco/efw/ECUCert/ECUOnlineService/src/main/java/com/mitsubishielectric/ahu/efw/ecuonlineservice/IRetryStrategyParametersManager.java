/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;

public interface IRetryStrategyParametersManager {
    /*
     * Provides retry strategy maximum counter value
     * @return retry strategy maximum counter value
     */
    int getCounterMax();

    /*
     * Provides total retrial maximum counter value
     * @return total retrial maximum counter value
     */
    int getTotalRetrialCounterMax();

    /*
     * Provides retry strategy timeout value
     * @return retry strategy timeout value
     */
    int getTimeout(CertChainInstallStatus status);
}
