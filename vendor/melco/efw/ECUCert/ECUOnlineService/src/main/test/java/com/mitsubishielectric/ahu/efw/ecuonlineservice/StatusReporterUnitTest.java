/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import junit.framework.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class StatusReporterUnitTest {
    @Mock private IECUCertManager mEcuCertManager;
    @Mock private IHTTPWrapper mHttpWrapper;
    @Mock private IVinNumber mVinNumber;

    private static final String serialNumber = "SERIALTEST";
    private static final String vinNumber = "VINTEST";

    @Test
    public void sendReport_NormalFlow() {
        Mockito.when(mEcuCertManager.getSerialNumber()).thenReturn(serialNumber);
        Mockito.when(mVinNumber.getVinNumber()).thenReturn(vinNumber);
        Mockito.when(
                        mHttpWrapper.postRequest(
                                serialNumber,
                                DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS,
                                vinNumber))
                .thenReturn(true);

        StatusReporter statusReporter =
                new StatusReporter(mEcuCertManager, mHttpWrapper, mVinNumber);
        Assert.assertTrue(
                statusReporter.sendReport(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS));
    }

    @Test
    public void sendReport_Error() {
        Mockito.when(mEcuCertManager.getSerialNumber()).thenReturn(serialNumber);
        Mockito.when(mVinNumber.getVinNumber()).thenReturn(vinNumber);
        Mockito.when(
                        mHttpWrapper.postRequest(
                                serialNumber,
                                DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS,
                                vinNumber))
                .thenReturn(false);

        StatusReporter statusReporter =
                new StatusReporter(mEcuCertManager, mHttpWrapper, mVinNumber);
        Assert.assertFalse(
                statusReporter.sendReport(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS));
    }

    @Test
    public void sendReport_NoVin() {
        Mockito.when(mVinNumber.getVinNumber()).thenReturn(null);

        StatusReporter statusReporter =
                new StatusReporter(mEcuCertManager, mHttpWrapper, mVinNumber);
        Assert.assertFalse(
                statusReporter.sendReport(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS));
    }
}
