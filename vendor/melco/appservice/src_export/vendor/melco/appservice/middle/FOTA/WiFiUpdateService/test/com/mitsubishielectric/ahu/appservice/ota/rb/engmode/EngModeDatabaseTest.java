/*
 * COPYRIGHT (C) 2018,2019,2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

import android.os.SystemProperties;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static junit.framework.TestCase.assertTrue;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SystemProperties.class,
        EngModeServiceManager.class})
public class EngModeDatabaseTest {
    private static final String AUTO_LOG_AFTER_UPDATE_SUCCESS = "AutoLogAfterUpdateSuccess";
    private static final String PKG_FORMAT_VERSION_CHECK = "PkgFormatVerCheck";
    private static final String CONDITION_CHECK = "ConditionCheck";
    private static final String SHOW_TOASTS = "ShowToasts";
    private static final String USE_DEV_SERVER = "UseDevServer";
    private static final String VCPU_UPDATE_COMMUNICATION_METHOD = "VcpuUpdateCommunicationMethod";
    private static final String NETWORK_PATH = "NetworkPath";
    @Mock private PersistentStore mockPersistentStore;
    private EngModeDatabase mEngModeDatabase;


    @Before
    public void setUp() throws Exception {
        PowerMockito.suppress(PowerMockito.method(SystemProperties.class, "native_get", String.class));
        PowerMockito.suppress(PowerMockito.method(EngModeServiceManager.class, "isUserDebugBuild"));
        PowerMockito.mockStatic(SystemProperties.class);
        when(SystemProperties.get(anyString())).thenReturn("true");
        mEngModeDatabase = new EngModeDatabase(mockPersistentStore);
    }

    @Test
    public void setAutoLogAfterUpdateSuccess() {
        boolean expectedValue = true;
        when(mockPersistentStore.writeBoolean(anyString(), anyBoolean())).thenReturn(true);
        mEngModeDatabase.setAutoLogAfterUpdateSuccess(expectedValue);
        verify(mockPersistentStore).writeBoolean(AUTO_LOG_AFTER_UPDATE_SUCCESS, expectedValue);
    }

    @Test
    public void setPkgFormatVerCheck() {
        boolean expectedValue = true;
        when(mockPersistentStore.writeBoolean(anyString(), anyBoolean())).thenReturn(true);
        mEngModeDatabase.setPkgFormatVerCheck(expectedValue);
        verify(mockPersistentStore).writeBoolean(PKG_FORMAT_VERSION_CHECK, expectedValue);
    }

    @Test
    public void setConditionCheck() {
        boolean expectedValue = true;
        when(mockPersistentStore.writeBoolean(anyString(), anyBoolean())).thenReturn(true);
        mEngModeDatabase.setConditionCheck(expectedValue);
        verify(mockPersistentStore).writeBoolean(CONDITION_CHECK, expectedValue);
    }

    @Test
    public void setShowToasts() {
        boolean expectedValue = true;
        when(mockPersistentStore.writeBoolean(anyString(), anyBoolean())).thenReturn(true);
        mEngModeDatabase.setShowToasts(expectedValue);
        verify(mockPersistentStore).writeBoolean(SHOW_TOASTS, expectedValue);
    }

    @Test
    public void setUseDevServer() {
        boolean expectedValue = true;
        when(mockPersistentStore.writeBoolean(anyString(), anyBoolean())).thenReturn(true);
        mEngModeDatabase.setUseDevServer(expectedValue);
        verify(mockPersistentStore).writeBoolean(USE_DEV_SERVER, expectedValue);
    }

    @Test
    public void setVcpuUpdateCommunicationMethod() {
        when(mockPersistentStore.writeInt(anyString(), anyInt())).thenReturn(true);
        mEngModeDatabase.setVcpuUpdateCommunicationMethod(EVCPUBus.SPI);
        verify(mockPersistentStore).writeInt(VCPU_UPDATE_COMMUNICATION_METHOD, EVCPUBus.SPI.getValue());
    }

    @Test
    public void setNetworkPath() {
        when(mockPersistentStore.writeInt(anyString(), anyInt())).thenReturn(true);
        mEngModeDatabase.setNetworkPath(ENetPath.NONE);
        verify(mockPersistentStore).writeInt(NETWORK_PATH, ENetPath.NONE.getValue());
    }

    @Test
    public void getAutoLogAfterUpdateSuccess() {
        when(mockPersistentStore.readBoolean(anyString(), anyBoolean())).thenReturn(true);
        assertTrue(mEngModeDatabase.getAutoLogAfterUpdateSuccess()) ;
        verify(mockPersistentStore).readBoolean(AUTO_LOG_AFTER_UPDATE_SUCCESS, false);
    }

    @Test
    public void getPkgFormatVerCheck() {
        when(mockPersistentStore.readBoolean(anyString(), anyBoolean())).thenReturn(true);
        assertTrue(mEngModeDatabase.getPkgFormatVerCheck()) ;
        verify(mockPersistentStore).readBoolean(PKG_FORMAT_VERSION_CHECK, true);
    }

    @Test
    public void getConditionCheck() {
        when(mockPersistentStore.readBoolean(anyString(), anyBoolean())).thenReturn(true);
        assertTrue(mEngModeDatabase.getConditionCheck()) ;
        verify(mockPersistentStore).readBoolean(CONDITION_CHECK, true);
    }

    @Test
    public void getShowToasts() {
        when(mockPersistentStore.readBoolean(anyString(), anyBoolean())).thenReturn(true);
        assertTrue(mEngModeDatabase.getShowToasts()) ;
        verify(mockPersistentStore).readBoolean(SHOW_TOASTS, false);
    }

    @Test
    public void getUseDevServer() {
        when(mockPersistentStore.readBoolean(anyString(), anyBoolean())).thenReturn(true);
        assertTrue(mEngModeDatabase.getUseDevServer()) ;
        verify(mockPersistentStore).readBoolean(USE_DEV_SERVER, false);
    }

    @Test
    public void getVcpuUpdateCommunicationMethod_result_equals_EVCPUBusSPI() {
        when(mockPersistentStore.readInt(anyString(), anyInt())).thenReturn(1);
        mEngModeDatabase.getVcpuUpdateCommunicationMethod();
        verify(mockPersistentStore).readInt(VCPU_UPDATE_COMMUNICATION_METHOD, EVCPUBus.UART.getValue());
    }

    @Test
    public void getVcpuUpdateCommunicationMethod() {
        when(mockPersistentStore.readInt(anyString(), anyInt())).thenReturn(0);
        mEngModeDatabase.getVcpuUpdateCommunicationMethod();
        verify(mockPersistentStore).readInt(VCPU_UPDATE_COMMUNICATION_METHOD, EVCPUBus.UART.getValue());
    }

    @Test
    public void getNetworkPath_result_one() {
        when(mockPersistentStore.readInt(anyString(), anyInt())).thenReturn(1);
        mEngModeDatabase.getNetworkPath();
        verify(mockPersistentStore).readInt(NETWORK_PATH, ENetPath.NONE.getValue());
    }

    @Test
    public void getNetworkPath_result_two() {
        when(mockPersistentStore.readInt(anyString(), anyInt())).thenReturn(2);
        mEngModeDatabase.getNetworkPath();
        verify(mockPersistentStore).readInt(NETWORK_PATH, ENetPath.NONE.getValue());
    }

    @Test
    public void getNetworkPath_result_default() {
        when(mockPersistentStore.readInt(anyString(), anyInt())).thenReturn(0);
        mEngModeDatabase.getNetworkPath();
        verify(mockPersistentStore).readInt(NETWORK_PATH, ENetPath.NONE.getValue());
    }
}
