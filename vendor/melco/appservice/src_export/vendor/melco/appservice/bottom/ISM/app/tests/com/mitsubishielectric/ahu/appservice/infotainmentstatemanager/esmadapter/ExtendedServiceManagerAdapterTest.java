/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.esmadapter;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CMS_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTERNAL_INPUT_KEY_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.LOGDOG_LOG_REQUEST_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.POPUP_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_READER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_WRITER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.times;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Binder;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogLogRequestManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
})
@PrepareForTest({
    CpuComManager.class,
    ExternalInputKeyManager.class,
    PopupManager.class,
    VehiclePowerServiceManager.class,
    VehicleConfigManager.class,
    ExtSrvManager.class,
    ConnectionManagementServiceManager.class,
    LogdogLogRequestManager.class,
    Binder.class,
    MLog.class
})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ExtendedServiceManagerAdapterTest {

    private ExtSrvManager mExtSrvManagerMock;
    private CpuComManager mCpuComManagerMock = mock(CpuComManager.class);
    private ExternalInputKeyManager mExternalInputKeyManagerMock =
            mock(ExternalInputKeyManager.class);
    private PopupManager mPopupManagerMock = mock(PopupManager.class);
    private ConnectionManagementServiceManager mConnectionManagementServiceManagerMock =
            mock(ConnectionManagementServiceManager.class);
    private VehiclePowerServiceManager mVehiclePowerServiceManagerMock =
            mock(VehiclePowerServiceManager.class);
    private VehicleConfigManager mVehicleConfigManagerMock = mock(VehicleConfigManager.class);
    private LogdogLogRequestManager mLogdogLogRequestManagerMock =
            mock(LogdogLogRequestManager.class);

    private ExtendedServiceManagerAdapter mExtendedServiceManagerAdapter;

    private final IBinder mCpuComBinder;
    private final IBinder mCpuComBinderNew;

    private final IBinder mExternalInputKeyManagerBinder;
    private final IBinder mExternalInputKeyManagerBinderNew;

    private final IBinder mPopupManagerBinder;
    private final IBinder mPopupManagerBinderNew;

    private final IBinder mVehiclePowerServiceManagerBinder;
    private final IBinder mVehiclePowerServiceManagerBinderNew;

    private final IBinder mVehicleConfigManagerReaderBinder;
    private final IBinder mVehicleConfigManagerReaderBinderNew;
    private final IBinder mVehicleConfigManagerWriterBinder;
    private final IBinder mVehicleConfigManagerWriterBinderNew;

    private final IBinder mConnectionManagementServiceManagerBinder;
    private final IBinder mConnectionManagementServiceManagerBinderNew;

    private final IBinder mLogdogLogRequestManagerBinder;
    private final IBinder mLogdogLogRequestManagerBinderNew;

    public ExtendedServiceManagerAdapterTest() {
        mockStatic(MLog.class);
        PowerMockito.mockStatic(ExtSrvManager.class);

        PowerMockito.mockStatic(CpuComManager.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ConnectionManagementServiceManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(LogdogLogRequestManager.class);

        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mCpuComBinder = new Binder();
        mCpuComBinderNew = new Binder();

        mExternalInputKeyManagerBinder = new Binder();
        mExternalInputKeyManagerBinderNew = new Binder();

        mPopupManagerBinder = new Binder();
        mPopupManagerBinderNew = new Binder();

        mVehiclePowerServiceManagerBinder = new Binder();
        mVehiclePowerServiceManagerBinderNew = new Binder();

        mVehicleConfigManagerReaderBinder = new Binder();
        mVehicleConfigManagerReaderBinderNew = new Binder();
        mVehicleConfigManagerWriterBinder = new Binder();
        mVehicleConfigManagerWriterBinderNew = new Binder();

        mConnectionManagementServiceManagerBinder = new Binder();
        mConnectionManagementServiceManagerBinderNew = new Binder();

        mLogdogLogRequestManagerBinder = new Binder();
        mLogdogLogRequestManagerBinderNew = new Binder();

        mExtSrvManagerMock = mock(ExtSrvManager.class);

        when(mExtSrvManagerMock.getService(CPU_COM_SERVICE)).thenReturn(mCpuComBinder);
        when(mExtSrvManagerMock.getService(EXTERNAL_INPUT_KEY_SERVICE))
                .thenReturn(mExternalInputKeyManagerBinder);
        when(mExtSrvManagerMock.getService(POPUP_SERVICE)).thenReturn(mPopupManagerBinder);
        when(mExtSrvManagerMock.getService(VEHICLE_POWER_SERVICE))
                .thenReturn(mVehiclePowerServiceManagerBinder);
        when(mExtSrvManagerMock.getService(VEHICLE_CONFIG_READER_SERVICE))
                .thenReturn(mVehicleConfigManagerReaderBinder);
        when(mExtSrvManagerMock.getService(VEHICLE_CONFIG_WRITER_SERVICE))
                .thenReturn(mVehicleConfigManagerWriterBinder);
        when(mExtSrvManagerMock.getService(LOGDOG_LOG_REQUEST_SERVICE))
                .thenReturn(mLogdogLogRequestManagerBinder);

        when(CpuComManager.getInstance()).thenReturn(mCpuComManagerMock);
        when(ExternalInputKeyManager.getInstance()).thenReturn(mExternalInputKeyManagerMock);
        when(PopupManager.getInstance()).thenReturn(mPopupManagerMock);
        when(ConnectionManagementServiceManager.getInstance())
                .thenReturn(mConnectionManagementServiceManagerMock);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManagerMock);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManagerMock);
        when(LogdogLogRequestManager.getInstance()).thenReturn(mLogdogLogRequestManagerMock);

        mExtendedServiceManagerAdapter = new ExtendedServiceManagerAdapter(mExtSrvManagerMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullExtSrvManager() {
        new ExtendedServiceManagerAdapter(null);
    }

    @Test
    public void setBinderForCpuComInConstructor() {
        PowerMockito.verifyStatic(CpuComManager.class);
        CpuComManager.setBinder(mCpuComBinder);
    }

    @Test
    public void setBinderForExternalInputKeyManagerInConstructor() {
        PowerMockito.verifyStatic(ExternalInputKeyManager.class);
        ExternalInputKeyManager.setBinder(mExternalInputKeyManagerBinder);
    }

    @Test
    public void setBinderForPopupManagerInConstructor() {
        PowerMockito.verifyStatic(PopupManager.class);
        PopupManager.setBinder(mPopupManagerBinder);
    }

    @Test
    public void setBinderForVehiclePowerServiceManagerInConstructor() {
        PowerMockito.verifyStatic(VehiclePowerServiceManager.class);
        VehiclePowerServiceManager.setBinder(mVehiclePowerServiceManagerBinder);
    }

    @Test
    public void setBinderForVehicleConfigManagerInConstructor() {
        PowerMockito.verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(mVehicleConfigManagerReaderBinder);

        PowerMockito.verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setWriterBinder(mVehicleConfigManagerWriterBinder);
    }

    @Test
    public void setBinderForLogdogLogRequestManagerInConstructor() {
        PowerMockito.verifyStatic(LogdogLogRequestManager.class);
        LogdogLogRequestManager.setBinder(mLogdogLogRequestManagerBinder);
    }

    @Test
    public void getCpuComManager() {
        assertEquals(mExtendedServiceManagerAdapter.getCpuComManager(), mCpuComManagerMock);
    }

    @Test
    public void getExternalInputKeyManager() {
        assertEquals(
                mExtendedServiceManagerAdapter.getExternalInputKeyManager(),
                mExternalInputKeyManagerMock);
    }

    @Test
    public void getPopupManager() {
        assertEquals(mExtendedServiceManagerAdapter.getPopupManager(), mPopupManagerMock);
    }

    @Test
    public void getConnectionManagementServiceManager() {
        when(mExtSrvManagerMock.getService(CMS_SERVICE))
                .thenReturn(null)
                .thenReturn(mConnectionManagementServiceManagerBinder)
                .thenReturn(mConnectionManagementServiceManagerBinder);
        assertEquals(
                mExtendedServiceManagerAdapter.getConnectionManagementServiceManager(),
                mConnectionManagementServiceManagerMock);
    }

    @Test
    public void getVehiclePowerServiceManager() {
        assertEquals(
                mExtendedServiceManagerAdapter.getVehiclePowerServiceManager(),
                mVehiclePowerServiceManagerMock);
    }

    @Test
    public void getVehicleConfigManager() {
        assertEquals(
                mExtendedServiceManagerAdapter.getVehicleConfigManager(),
                mVehicleConfigManagerMock);
    }

    @Test
    public void getLogdogLogRequestManager() {
        assertEquals(
                mExtendedServiceManagerAdapter.getLogdogLogRequestManager(),
                mLogdogLogRequestManagerMock);
    }

    @Test
    public void onFwServiceRestartedWithNullBinder() {
        final String serviceName = "ServiceName";
        final IBinder binder = null;

        mExtendedServiceManagerAdapter.onFwServiceRestarted(serviceName, binder);

        PowerMockito.verifyStatic(CpuComManager.class, times(0));
        CpuComManager.setBinder(binder);

        PowerMockito.verifyStatic(ExternalInputKeyManager.class, times(0));
        ExternalInputKeyManager.setBinder(binder);

        PowerMockito.verifyStatic(PopupManager.class, times(0));
        PopupManager.setBinder(binder);

        PowerMockito.verifyStatic(VehiclePowerServiceManager.class, times(0));
        VehiclePowerServiceManager.setBinder(binder);

        PowerMockito.verifyStatic(VehicleConfigManager.class, times(0));
        VehicleConfigManager.setReaderBinder(binder);

        PowerMockito.verifyStatic(VehicleConfigManager.class, times(0));
        VehicleConfigManager.setWriterBinder(binder);

        PowerMockito.verifyStatic(ConnectionManagementServiceManager.class, times(0));
        ConnectionManagementServiceManager.setBinder(binder);

        PowerMockito.verifyStatic(LogdogLogRequestManager.class, times(0));
        LogdogLogRequestManager.setBinder(binder);
    }

    @Test
    public void onFwServiceRestartedWithErrorServiceName() {
        final String serviceName = "ServiceName";
        final IBinder binder = new Binder();

        mExtendedServiceManagerAdapter.onFwServiceRestarted(serviceName, binder);

        PowerMockito.verifyStatic(CpuComManager.class, times(0));
        CpuComManager.setBinder(binder);

        PowerMockito.verifyStatic(ExternalInputKeyManager.class, times(0));
        ExternalInputKeyManager.setBinder(binder);

        PowerMockito.verifyStatic(PopupManager.class, times(0));
        PopupManager.setBinder(binder);

        PowerMockito.verifyStatic(VehiclePowerServiceManager.class, times(0));
        VehiclePowerServiceManager.setBinder(binder);

        PowerMockito.verifyStatic(VehicleConfigManager.class, times(0));
        VehicleConfigManager.setReaderBinder(binder);

        PowerMockito.verifyStatic(VehicleConfigManager.class, times(0));
        VehicleConfigManager.setWriterBinder(binder);

        PowerMockito.verifyStatic(ConnectionManagementServiceManager.class, times(0));
        ConnectionManagementServiceManager.setBinder(binder);

        PowerMockito.verifyStatic(LogdogLogRequestManager.class, times(0));
        LogdogLogRequestManager.setBinder(binder);
    }

    @Test
    public void onFwServiceRestartedForCpuCom() {
        mExtendedServiceManagerAdapter.onFwServiceRestarted(CPU_COM_SERVICE, mCpuComBinderNew);

        PowerMockito.verifyStatic(CpuComManager.class);
        CpuComManager.setBinder(mCpuComBinderNew);
    }

    @Test
    public void onFwServiceRestartedForExternalInputKey() {
        mExtendedServiceManagerAdapter.onFwServiceRestarted(
                EXTERNAL_INPUT_KEY_SERVICE, mExternalInputKeyManagerBinderNew);

        PowerMockito.verifyStatic(ExternalInputKeyManager.class);
        ExternalInputKeyManager.setBinder(mExternalInputKeyManagerBinderNew);
    }

    @Test
    public void onFwServiceRestartedForPopup() {
        mExtendedServiceManagerAdapter.onFwServiceRestarted(POPUP_SERVICE, mPopupManagerBinderNew);

        PowerMockito.verifyStatic(PopupManager.class);
        PopupManager.setBinder(mPopupManagerBinderNew);
    }

    @Test
    public void onFwServiceRestartedForVehiclePowerService() {
        mExtendedServiceManagerAdapter.onFwServiceRestarted(
                VEHICLE_POWER_SERVICE, mVehiclePowerServiceManagerBinderNew);

        PowerMockito.verifyStatic(VehiclePowerServiceManager.class);
        VehiclePowerServiceManager.setBinder(mVehiclePowerServiceManagerBinderNew);
    }

    @Test
    public void onFwServiceRestartedForVehicleConfigReader() {
        mExtendedServiceManagerAdapter.onFwServiceRestarted(
                VEHICLE_CONFIG_READER_SERVICE, mVehicleConfigManagerReaderBinderNew);

        PowerMockito.verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(mVehicleConfigManagerReaderBinderNew);
    }

    @Test
    public void onFwServiceRestartedForVehicleConfigWriter() {
        mExtendedServiceManagerAdapter.onFwServiceRestarted(
                VEHICLE_CONFIG_WRITER_SERVICE, mVehicleConfigManagerWriterBinderNew);

        PowerMockito.verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setWriterBinder(mVehicleConfigManagerWriterBinderNew);
    }

    @Test
    public void onFwServiceRestartedForLogdogLogRequestManager() {
        mExtendedServiceManagerAdapter.onFwServiceRestarted(
                LOGDOG_LOG_REQUEST_SERVICE, mLogdogLogRequestManagerBinderNew);

        PowerMockito.verifyStatic(LogdogLogRequestManager.class);
        LogdogLogRequestManager.setBinder(mLogdogLogRequestManagerBinderNew);
    }

    @Test
    public void onFwServiceRestartedForConnectionManagementService() {
        mExtendedServiceManagerAdapter.onFwServiceRestarted(
                CMS_SERVICE, mConnectionManagementServiceManagerBinderNew);

        PowerMockito.verifyStatic(ConnectionManagementServiceManager.class);
        ConnectionManagementServiceManager.setBinder(mConnectionManagementServiceManagerBinderNew);
    }

    @Test
    public void getConnectionManagementServiceManagerReturnCreatedInstance() {
        Whitebox.setInternalState(
                mExtendedServiceManagerAdapter,
                "mConnectionManagementServiceManager",
                mConnectionManagementServiceManagerMock);
        assertNotNull(mExtendedServiceManagerAdapter.getConnectionManagementServiceManager());
    }
}
