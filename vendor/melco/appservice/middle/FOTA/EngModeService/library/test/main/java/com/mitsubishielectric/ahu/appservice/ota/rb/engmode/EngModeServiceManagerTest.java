/*
 * COPYRIGHT (C) 2018,2019,2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

import android.content.Context;
import android.os.RemoteException;
import android.os.SystemProperties;

import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EVCPUBus;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.IEngModeService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertFalse;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest(SystemProperties.class)
public class EngModeServiceManagerTest {
    @Mock private IEngModeService mEngModeService;
    @Mock private Context mockContext;
    private EngModeServiceManager mEngModeServiceManager;


    @Before
    public void setup1() {
          PowerMockito.mockStatic(SystemProperties.class);
          when(SystemProperties.get(anyString())).thenReturn("true");
          mEngModeServiceManager = new EngModeServiceManager(mockContext);
          Whitebox.setInternalState(mEngModeServiceManager, "mEngModeService", mEngModeService);
    }

    @Test
    public void connect() {
        mEngModeServiceManager.connect();
    }

    @Test
    public void connect2() {
        EngModeServiceManager engModeServiceManager = new EngModeServiceManager(mockContext);
        engModeServiceManager.connect();
        engModeServiceManager.disconnect();
    }

    @Test
    public void disconnect() {
        mEngModeServiceManager.disconnect();
    }

    @Test
    public void setAutoLogAfterUpdateSuccess() throws RemoteException {
        mEngModeServiceManager.setAutoLogAfterUpdateSuccess(true);
        verify(mEngModeService).setAutoLogAfterUpdateSuccess(true);
    }

    @Test
    public void setPkgFormatVerCheck() throws RemoteException {
        mEngModeServiceManager.setPkgFormatVerCheck(true);
        verify(mEngModeService).setPkgFormatVerCheck(true);
    }

    @Test
    public void setConditionCheck() throws RemoteException {
        mEngModeServiceManager = new EngModeServiceManager(mockContext);
        Whitebox.setInternalState(mEngModeServiceManager, "mEngModeService", mEngModeService);

        mEngModeServiceManager.setConditionCheck(true);
        verify(mEngModeService).setConditionCheck(true);
    }

    @Test
    public void setUseDevServer() throws RemoteException {
        mEngModeServiceManager.setUseDevServer(true);
        verify(mEngModeService).setUseDevServer(true);
    }

    @Test
    public void setVcpuUpdateCommunicationMethod() throws RemoteException {
        mEngModeServiceManager.setVcpuUpdateCommunicationMethod(EVCPUBus.UART);
        verify(mEngModeService).setVcpuUpdateCommunicationMethod(EVCPUBus.UART);
    }

    @Test
    public void setNetworkPath() throws RemoteException {
        mEngModeServiceManager.setNetworkPath(ENetPath.NONE);
        verify(mEngModeService).setNetworkPath(ENetPath.NONE);
    }

    @Test
    public void getAutoLogAfterUpdateSuccess() throws RemoteException {
        assertFalse(mEngModeServiceManager.getAutoLogAfterUpdateSuccess());
    }

    @Test
    public void getPkgFormatVerCheck() throws RemoteException {
        mEngModeServiceManager.getPkgFormatVerCheck();
        verify(mEngModeService).getPkgFormatVerCheck();
    }

    @Test
    public void getConditionCheck() throws RemoteException {
        mEngModeServiceManager.getConditionCheck();
        verify(mEngModeService).getConditionCheck();
    }

    @Test
    public void getUseDevServer() throws RemoteException {
        mEngModeServiceManager.getUseDevServer();
        verify(mEngModeService).getUseDevServer();
    }

    @Test
    public void getVcpuUpdateCommunicationMethod() throws RemoteException {
        mEngModeServiceManager.getVcpuUpdateCommunicationMethod();
        verify(mEngModeService).getVcpuUpdateCommunicationMethod();
    }

    @Test
    public void getNetworkPath() throws RemoteException {
        mEngModeServiceManager.getNetworkPath();
        verify(mEngModeService).getNetworkPath();
    }
}
