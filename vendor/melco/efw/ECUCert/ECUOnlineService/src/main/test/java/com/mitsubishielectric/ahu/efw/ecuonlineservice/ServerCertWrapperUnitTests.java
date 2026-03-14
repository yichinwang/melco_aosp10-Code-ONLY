/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class ServerCertWrapperUnitTests {

    @Test
    public void getServerCertPath_NormalFlow() {
        assertEquals(
                "SXM/L1_FCA_SVR_CA_CERTIFICATE.pem", ServerCertWrapper.getServerCertPath(true));
        assertEquals(
                "GSDP/L1_FCA_SVR_CA_CERTIFICATE.pem", ServerCertWrapper.getServerCertPath(false));
    }

    @Test
    public void getServerCertPath_NegativeFlow() {
        assertNotEquals(
                "GSDP/L1_FCA_SVR_CA_CERTIFICATE.pem", ServerCertWrapper.getServerCertPath(true));
        assertNotEquals(
                "SXM/L1_FCA_SVR_CA_CERTIFICATE.pem", ServerCertWrapper.getServerCertPath(false));
    }
}
