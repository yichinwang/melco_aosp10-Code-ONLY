/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RetryStrategyParametersManager.class})
public class RetryStrategyParametersManagerUnitTests {
    private static final int counterMax = 60;
    private static final int totalRetrialMax = 300;
    private RetryStrategyParametersManager mRetryStrategyParametersManager;

    @Test
    public void getCounterMax() {
        mRetryStrategyParametersManager = new RetryStrategyParametersManager();
        assertEquals(counterMax, mRetryStrategyParametersManager.getCounterMax());
    }

    @Test
    public void getTimeout() {
        mRetryStrategyParametersManager = new RetryStrategyParametersManager();
        assertEquals(
                counterMax,
                mRetryStrategyParametersManager.getTimeout(
                        CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED));
    }

    @Test
    public void getTotalRetrialCounterMax() {
        mRetryStrategyParametersManager = new RetryStrategyParametersManager();
        assertEquals(totalRetrialMax, mRetryStrategyParametersManager.getTotalRetrialCounterMax());
    }

    @Test
    public void getTimeoutCert2InstallationError() {
        mRetryStrategyParametersManager = new RetryStrategyParametersManager();
        assertEquals(
                300,
                mRetryStrategyParametersManager.getTimeout(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR));
    }
}
