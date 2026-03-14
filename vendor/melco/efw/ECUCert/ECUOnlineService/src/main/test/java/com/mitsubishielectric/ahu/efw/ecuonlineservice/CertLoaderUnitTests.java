/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class CertLoaderUnitTests {
    private CertLoader mCertLoader;

    @Mock IHTTPWrapper mIHTTPWrapper;
    @Mock CertificateChain mCertificateChain;

    @Before
    public void init() {
        mCertLoader = new CertLoader(mIHTTPWrapper);
    }

    @Test
    public void downloadCert_NormalFlow() {
        when(mIHTTPWrapper.getRequest("TEST_SN")).thenReturn(mCertificateChain);
        Assert.assertNotNull(mCertLoader.downloadCert("TEST_SN"));
    }

    @Test
    public void downloadCert_NegativeFlow() {
        when(mIHTTPWrapper.getRequest("TEST_SN")).thenReturn(null);
        Assert.assertNull(mCertLoader.downloadCert("TEST_SN"));
    }
}
