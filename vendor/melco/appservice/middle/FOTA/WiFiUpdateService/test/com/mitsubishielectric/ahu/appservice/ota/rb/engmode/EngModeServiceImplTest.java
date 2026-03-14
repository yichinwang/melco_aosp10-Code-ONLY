/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class EngModeServiceImplTest {
    public static final String DM_SESSION_ROW_DEV_SERVER = "https://testota.globalfota.fcagsdp.com/dm";
    @Mock private EngModeDatabase mockEngModeDatabase;
    @Mock private EngModeSmmAdapter mockSmmAdapter;

    private EngModeServiceImpl mEngModeServiceImpl;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mEngModeServiceImpl = new EngModeServiceImpl(mockEngModeDatabase, mockSmmAdapter);
    }

    @Test
    public void setAutoLogAfterUpdateSuccess() {
        mEngModeServiceImpl.setAutoLogAfterUpdateSuccess(true);
        verify(mockEngModeDatabase).setAutoLogAfterUpdateSuccess(true);
    }

    @Test
    public void setPkgFormatVerCheck() {
        mEngModeServiceImpl.setPkgFormatVerCheck(true);
        verify(mockEngModeDatabase).setPkgFormatVerCheck(true);
    }

    @Test
    public void setConditionCheck() {
        mEngModeServiceImpl.setConditionCheck(true);
        verify(mockEngModeDatabase).setConditionCheck(true);
    }

    @Test
    public void setUseDevServer_true() {
        mEngModeServiceImpl.setUseDevServer(true);
        verify(mockEngModeDatabase).setUseDevServer(true);
    }

    @Test
    public void setVcpuUpdateCommunicationMethod() {
        mEngModeServiceImpl.setVcpuUpdateCommunicationMethod(EVCPUBus.SPI);
        verify(mockEngModeDatabase).setVcpuUpdateCommunicationMethod(EVCPUBus.SPI);
    }

    @Test
    public void setNetworkPath() {
        mEngModeServiceImpl.setNetworkPath(ENetPath.WIFI);
        verify(mockEngModeDatabase).setNetworkPath(ENetPath.WIFI);
    }

    @Test
    public void setFOTAServerConnectionStatus() {
        mEngModeServiceImpl.setFOTAServerConnectionStatus(true);
        verify(mockEngModeDatabase).setFOTAServerConnectionStatus(true);
    }

    @Test
    public void updateDownloadHistory() {
        mEngModeServiceImpl.updateDownloadHistory("Success");
        verify(mockEngModeDatabase).updateDownloadHistory(anyString());
    }


    @Test
    public void getAutoLogAfterUpdateSuccess() {
        mEngModeServiceImpl.getAutoLogAfterUpdateSuccess();
        verify(mockEngModeDatabase).getAutoLogAfterUpdateSuccess();
    }

    @Test
    public void getPkgFormatVerCheck() {
        mEngModeServiceImpl.getPkgFormatVerCheck();
        verify(mockEngModeDatabase).getPkgFormatVerCheck();
    }

    @Test
    public void getConditionCheck() {
        mEngModeServiceImpl.getConditionCheck();
        verify(mockEngModeDatabase).getConditionCheck();
    }

    @Test
    public void getUseDevServer() {
        mEngModeServiceImpl.getUseDevServer();
        verify(mockEngModeDatabase).getUseDevServer();
    }

    @Test
    public void getVcpuUpdateCommunicationMethod() {
        when(mockEngModeDatabase.getVcpuUpdateCommunicationMethod()).thenReturn(EVCPUBus.SPI);
        mEngModeServiceImpl.getVcpuUpdateCommunicationMethod();
        verify(mockEngModeDatabase).getVcpuUpdateCommunicationMethod();
    }

    @Test
    public void getNetworkPath() {
        when(mockEngModeDatabase.getNetworkPath()).thenReturn(ENetPath.WIFI);
        mEngModeServiceImpl.getNetworkPath();
        verify(mockEngModeDatabase).getNetworkPath();
    }

    @Test
    public void getFOTAServerConnectionStatus() {
        when(mockEngModeDatabase.getFOTAServerConnectionStatus()).thenReturn(true);
        mEngModeServiceImpl.getFOTAServerConnectionStatus();
        verify(mockEngModeDatabase).getFOTAServerConnectionStatus();
    }

    @Test
    public void getDownloadHistory() {
        when(mockEngModeDatabase.getDownloadHistory()).thenReturn("Success");
        mEngModeServiceImpl.getDownloadHistory();
        verify(mockEngModeDatabase).getDownloadHistory();
    }
}