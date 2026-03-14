/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;

public class RetryStrategyParametersManager implements IRetryStrategyParametersManager {
    // According to "<ECUCert> Software System Architecture Specification" and "ECU Identity Retry
    // Strategy"
    private static final int counterMax = 60;
    private static final int totalRetrialMax = 300;
    private static final int timeoutCertChainInstallError = 300;
    private static final int timeoutCertChainNeverDownload = 60;

    @Override
    public int getCounterMax() {
        return counterMax;
    }

    @Override
    public int getTotalRetrialCounterMax() {
        return totalRetrialMax;
    }

    @Override
    public int getTimeout(CertChainInstallStatus status) {
        int timeout = 0;
        if (CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED == status) {
            timeout = timeoutCertChainNeverDownload;
        } else if (CertChainInstallStatus.CERT_2_INSTALLATION_ERROR == status) {
            timeout = timeoutCertChainInstallError;
        }
        return timeout;
    }
}
