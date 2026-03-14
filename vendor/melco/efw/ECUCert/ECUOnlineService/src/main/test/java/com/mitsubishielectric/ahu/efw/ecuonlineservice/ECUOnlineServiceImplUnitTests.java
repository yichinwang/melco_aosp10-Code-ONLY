/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import java.util.LinkedList;
import java.util.List;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

@RunWith(MockitoJUnitRunner.class)
public class ECUOnlineServiceImplUnitTests {

    @Mock private IDelay mDelay;
    @Mock private ICounter mCounter;
    @Mock private ICounter mTotalRetrialCounter;
    @Mock private IECUCertLoader mEcuCertLoader;
    @Mock private IECUCertManager mEcuCertManager;
    @Mock private IStatusReporter mStatusReporter;
    @Mock private IRetryStrategyParametersManager mRetryStrategyParametersManager;

    @Mock CertificateChain mCertificateChain;

    private void normalFlowWithDownload() throws InterruptedException {
        List<byte[]> certs = new LinkedList<>();
        certs.add(new byte[1]);
        Mockito.when(mEcuCertLoader.downloadEcuCert()).thenReturn(mCertificateChain);

        Mockito.when(mEcuCertManager.importEcuCert(any()))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);

        Mockito.when(mEcuCertManager.getEcuCertStatus())
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        Mockito.when(mCounter.getValue()).thenReturn(0);
        Mockito.when(mRetryStrategyParametersManager.getCounterMax()).thenReturn(60);

        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);

        Assert.assertTrue(onlineService.startDownloadingOfEcuCert());

        verify(mStatusReporter, times(1))
                .sendReport(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
    }

    private void downloadFromSecondTry() throws InterruptedException {
        Mockito.when(mRetryStrategyParametersManager.getCounterMax()).thenReturn(60);
        Mockito.when(mCounter.getValue()).thenReturn(0);
        Mockito.when(mEcuCertLoader.downloadEcuCert())
                .thenAnswer(
                        new Answer() {
                            private int count = 0;

                            public Object answer(InvocationOnMock invocation) {
                                if (count == 0) {
                                    count++;
                                    return null;
                                }
                                return mCertificateChain;
                            }
                        });

        Mockito.when(mEcuCertManager.getEcuCertStatus())
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        Mockito.when(mEcuCertManager.importEcuCert(any()))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        Mockito.when(mTotalRetrialCounter.getValue()).thenReturn(0);
        Mockito.when(mRetryStrategyParametersManager.getTotalRetrialCounterMax()).thenReturn(300);

        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);

        Assert.assertTrue(onlineService.startDownloadingOfEcuCert());

        verify(mStatusReporter, times(1))
                .sendReport(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
    }

    @Test
    public void getStatus_CertificateNeverDownloaded_NormalFlow() throws InterruptedException {
        normalFlowWithDownload();

        verify(mCounter, times(1)).increment();
        verify(mDelay, times(1)).wait(0);
    }

    @Test
    public void getStatus_CertificateNeverDownloaded_DownloadFromSecondTry()
            throws InterruptedException {
        downloadFromSecondTry();

        verify(mCounter, times(2)).increment();
        verify(mDelay, times(2)).wait(0);
    }

    @Test
    public void getStatus_SendReportError() throws InterruptedException {
        List<byte[]> certs = new LinkedList<>();
        certs.add(new byte[1]);
        Mockito.when(mEcuCertLoader.downloadEcuCert()).thenReturn(mCertificateChain);

        Mockito.when(mEcuCertManager.importEcuCert(any()))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);

        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);

        Assert.assertTrue(onlineService.startDownloadingOfEcuCert());
    }

    @Test
    public void getStatus_SendReportSuccess() throws InterruptedException {
        List<byte[]> certs = new LinkedList<>();
        certs.add(new byte[1]);
        Mockito.when(mEcuCertLoader.downloadEcuCert()).thenReturn(mCertificateChain);

        Mockito.when(mEcuCertManager.importEcuCert(any()))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);

        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);

        Assert.assertTrue(onlineService.startDownloadingOfEcuCert());
    }

    @Test
    public void getStatus_ErrorImportCertificate() throws InterruptedException {

        List<byte[]> certs = new LinkedList<>();
        certs.add(new byte[1]);
        Mockito.when(mEcuCertLoader.downloadEcuCert()).thenReturn(mCertificateChain);

        Mockito.when(mEcuCertManager.importEcuCert(any()))
                .thenReturn(DetailErrorCode.NOT_VALID_CERTIFICATE);

        Mockito.when(mCounter.getValue()).thenReturn(0);
        Mockito.when(mRetryStrategyParametersManager.getCounterMax()).thenReturn(60);

        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);

        Assert.assertFalse(onlineService.startDownloadingOfEcuCert());

        verify(mStatusReporter, times(1)).sendReport(DetailErrorCode.NOT_VALID_CERTIFICATE);
    }

    @Test
    public void getStatus_CouldNotDownload() throws InterruptedException {
        Mockito.when(mEcuCertLoader.downloadEcuCert()).thenReturn(null);

        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);

        Assert.assertFalse(onlineService.startDownloadingOfEcuCert());
    }

    @Test
    public void sendReport() {
        int errorId = 0;
        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);
        when(mStatusReporter.sendReport(DetailErrorCode.fromInt(errorId))).thenReturn(true);
        assertEquals(true, onlineService.sendReport(errorId));
    }

    @Test
    public void sendReportEF() {
        int errorId = 1;
        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);
        when(mStatusReporter.sendReport(DetailErrorCode.fromInt(errorId))).thenReturn(false);
        assertEquals(false, onlineService.sendReport(errorId));
    }

    @Test
    public void downloadEcuCert() {
        List<byte[]> leafCertArray = mock(List.class);
        byte[] leafCert = "test".getBytes();
        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);
        CertificateChain certificateChain = mock(CertificateChain.class);
        when(mEcuCertLoader.downloadEcuCert()).thenReturn(certificateChain);
        when(certificateChain.getData()).thenReturn(leafCertArray);
        when(leafCertArray.get(0)).thenReturn(leafCert);
        assertEquals(onlineService.downloadEcuCert(), leafCert);
    }

    @Test
    public void downloadEcuCertEF() {
        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);
        when(mEcuCertLoader.downloadEcuCert()).thenReturn(null);
        assertEquals(onlineService.downloadEcuCert().length, 0);
    }

    @Test
    public void startDownloadingOfEcuCertInstalledManually() throws InterruptedException {
        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);
        when(mEcuCertManager.getEcuCertStatus())
                .thenReturn(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED);
        assertEquals(onlineService.startDownloadingOfEcuCert(), false);
    }

    @Test
    public void startDownloadingOfEcuCertNeverDownloaded() throws InterruptedException {
        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);
        when(mEcuCertManager.getEcuCertStatus())
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        assertEquals(onlineService.startDownloadingOfEcuCert(), false);
    }

    @Test
    public void startDownloadingOfEcuCertChainDownloadSuccess() throws InterruptedException {
        CertificateChain mCertificateChain = mock(CertificateChain.class);
        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);
        when(mEcuCertManager.getEcuCertStatus())
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        when(mEcuCertLoader.downloadEcuCert()).thenReturn(mCertificateChain);
        when(mEcuCertManager.importEcuCert(mCertificateChain))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        assertEquals(onlineService.startDownloadingOfEcuCert(), true);
    }

    @Test
    public void startDownloadingOfEcuCertNotValidCertificate() throws InterruptedException {
        CertificateChain mCertificateChain = mock(CertificateChain.class);
        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);
        when(mEcuCertManager.getEcuCertStatus())
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        when(mEcuCertLoader.downloadEcuCert()).thenReturn(mCertificateChain);
        when(mEcuCertManager.importEcuCert(mCertificateChain))
                .thenReturn(DetailErrorCode.NOT_VALID_CERTIFICATE);
        assertEquals(onlineService.startDownloadingOfEcuCert(), false);
    }

    @Test
    public void startDownloadingOfEcuCertCert2InstallationError() throws InterruptedException {
        ECUOnlineServiceImpl onlineService =
                new ECUOnlineServiceImpl(
                        mDelay,
                        mCounter,
                        mTotalRetrialCounter,
                        mEcuCertLoader,
                        mEcuCertManager,
                        mStatusReporter,
                        mRetryStrategyParametersManager);
        when(mEcuCertManager.getEcuCertStatus())
                .thenReturn(CertChainInstallStatus.CERT_2_INSTALLATION_ERROR);
        assertEquals(onlineService.startDownloadingOfEcuCert(), false);
    }
}
