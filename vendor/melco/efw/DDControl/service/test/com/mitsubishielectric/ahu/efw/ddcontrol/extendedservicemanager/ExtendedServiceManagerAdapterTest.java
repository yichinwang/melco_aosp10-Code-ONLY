/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_READER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    CpuComManager.class,
    VehicleConfigManager.class,
    VehiclePowerServiceManager.class,
    ExtSrvManager.class
})
public class ExtendedServiceManagerAdapterTest {
    @Mock private ExtSrvManager mExtSrvManagerMock;
    @Mock private CpuComManager mCpuComManagerMock;
    @Mock private VehicleConfigManager mVehicleConfigManagerMock;
    @Mock private VehiclePowerServiceManager mVPSManagerMock;

    private ExtendedServiceManagerAdapter uut;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(mCpuComManagerMock);

        mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManagerMock);

        mockStatic(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVPSManagerMock);

        uut = new ExtendedServiceManagerAdapter(mExtSrvManagerMock);
    }

    @Test(expected = NullPointerException.class)
    public void ExtendedServiceManagerAdapter_nullArg() {
        new ExtendedServiceManagerAdapter(null);
    }

    @Test
    public void ExtendedServiceManagerAdapter() {
        IBinder givenCpuComBinder = mock(IBinder.class);
        IBinder givenVehConBinder = mock(IBinder.class);
        IBinder givenVehPowBinder = mock(IBinder.class);

        when(mExtSrvManagerMock.getService(CPU_COM_SERVICE)).thenReturn(givenCpuComBinder);
        when(mExtSrvManagerMock.getService(VEHICLE_CONFIG_READER_SERVICE))
                .thenReturn(givenVehConBinder);
        when(mExtSrvManagerMock.getService(VEHICLE_POWER_SERVICE)).thenReturn(givenVehPowBinder);

        uut = new ExtendedServiceManagerAdapter(mExtSrvManagerMock);

        PowerMockito.verifyStatic(CpuComManager.class);
        CpuComManager.setBinder(givenCpuComBinder);

        PowerMockito.verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(givenVehConBinder);

        PowerMockito.verifyStatic(VehiclePowerServiceManager.class);
        VehiclePowerServiceManager.setBinder(givenVehPowBinder);
    }

    @Test
    public void getCpuComManager() {
        assertEquals(uut.getCpuComManager(), mCpuComManagerMock);
    }

    @Test
    public void getVehicleConfigManager() {
        assertEquals(uut.getVehicleConfigManager(), mVehicleConfigManagerMock);
    }

    @Test
    public void getVehiclePowerServiceManager() {
        assertEquals(uut.getVehiclePowerServiceManager(), mVPSManagerMock);
    }

    @Test
    public void registerDdcBinderInEsm() {
        IBinder givenBinderMock = mock(IBinder.class);

        uut.registerDdcBinderInEsm(givenBinderMock);

        verify(mExtSrvManagerMock, times(1))
                .addService(DdControlService.class.getName(), givenBinderMock);
    }

    @Test(expected = NullPointerException.class)
    public void registerDdcBinderInEsm_nullArg() {
        uut.registerDdcBinderInEsm(null);
    }

    @Test
    public void onFwServiceRestarted_caseCPU_COM_SERVICE() {
        IBinder givenBinderMock = mock(IBinder.class);

        uut.onFwServiceRestarted(CPU_COM_SERVICE, givenBinderMock);

        PowerMockito.verifyStatic(CpuComManager.class);
        CpuComManager.setBinder(givenBinderMock);

        PowerMockito.verifyNoMoreInteractions();
    }

    @Test
    public void onFwServiceRestarted_caseVEHICLE_CONFIG_READER_SERVICE() {
        IBinder givenBinderMock = mock(IBinder.class);

        uut.onFwServiceRestarted(VEHICLE_CONFIG_READER_SERVICE, givenBinderMock);

        PowerMockito.verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(givenBinderMock);

        PowerMockito.verifyNoMoreInteractions();
    }

    @Test
    public void onFwServiceRestarted_caseDefault() {
        uut.onFwServiceRestarted("", mock(IBinder.class));

        PowerMockito.verifyZeroInteractions();
    }
}
