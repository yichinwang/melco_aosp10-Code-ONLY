/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import junit.framework.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ECUCertLoaderUnitTests {

    @Mock private IECUCertManager mEcuCertManager;
    @Mock private IHTTPWrapper mHttpWrapper;
    @Mock CertificateChain mCertificateChain;

    @Test
    public void downloadEcuCert_NormalFlow() {
        Mockito.when(mEcuCertManager.getSerialNumber()).thenReturn("MY_NUM");
        Mockito.when(mHttpWrapper.getRequest("MY_NUM")).thenReturn(mCertificateChain);

        ECUCertLoader certLoader = new ECUCertLoader(mEcuCertManager, new CertLoader(mHttpWrapper));
        Assert.assertNotNull(certLoader.downloadEcuCert());
    }

    @Test
    public void downloadEcuCert_EmptyChain() {
        Mockito.when(mEcuCertManager.getSerialNumber()).thenReturn("MY_NUM");
        Mockito.when(mHttpWrapper.getRequest("MY_NUM")).thenReturn(null);

        ECUCertLoader certLoader = new ECUCertLoader(mEcuCertManager, new CertLoader(mHttpWrapper));
        Assert.assertNull(certLoader.downloadEcuCert());
    }
}
