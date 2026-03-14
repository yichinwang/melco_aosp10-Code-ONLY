/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtSrvManager.class, CpuComManager.class})
public class DTCManagerUnitTest {
    private DTCManager mDTCManager;
    @Mock private ExtSrvManager mExtSrvManagerMock;
    @Mock private CpuComManager mCpuComManagerMock;
    @Mock private IBinder mIBinder;

    @Before
    public void init() {
        mDTCManager = new DTCManager();
        mockStatic(ExtSrvManager.class);
        mockStatic(CpuComManager.class);
    }

    @Test
    public void healDTC() {
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);
        when(CpuComManager.getInstance()).thenReturn(mCpuComManagerMock);
        when(mExtSrvManagerMock.getService(CPU_COM_SERVICE)).thenReturn(mIBinder);
        assertEquals(true, mDTCManager.healDTC());
    }

    @Test
    public void healDTCBinderNull() {
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);
        when(mExtSrvManagerMock.getService(CPU_COM_SERVICE)).thenReturn(null);
        assertEquals(false, mDTCManager.healDTC());
    }

    @Test
    public void raiseDTC() {
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);
        when(CpuComManager.getInstance()).thenReturn(mCpuComManagerMock);
        when(mExtSrvManagerMock.getService(CPU_COM_SERVICE)).thenReturn(mIBinder);
        assertEquals(true, mDTCManager.raiseDTC());
    }

    @Test
    public void raiseDTCBinderNull() {
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);
        when(mExtSrvManagerMock.getService(CPU_COM_SERVICE)).thenReturn(null);
        assertEquals(false, mDTCManager.raiseDTC());
    }
}
