package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CMS_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.internal.verification.VerificationModeFactory.times;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    ConnectionManagementServiceManager.class,
    IConnectionManagementServiceCallback.Stub.class,
    MLog.class
})
public class ConnectionManagerAdapterTest {
    @Mock private ConnectionManagementServiceManager mCmsManager;

    @Mock private OffModeResult mOffModeResultMock;

    private final ConnectionManagerAdapter mConnectionManagerAdapter;

    public ConnectionManagerAdapterTest() {
        mockStatic(MLog.class);

        PowerMockito.suppress(
                MemberMatcher.everythingDeclaredIn(
                        IConnectionManagementServiceCallback.Stub.class));
        mConnectionManagerAdapter = new ConnectionManagerAdapter();
    }

    @Test
    public void wirelessOnCmsManagerNotSet() {
        mConnectionManagerAdapter.turnOnWireless();
        verify(mCmsManager, times(0))
                .turnOnWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void wirelessOffCmsManagerNotSet() {
        mConnectionManagerAdapter.turnOffWireless();
        verify(mCmsManager, times(0))
                .turnOffWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void btOffCmsManagerNotSet() {
        mConnectionManagerAdapter.turnOffBluetooth();
        verify(mCmsManager, times(0))
                .turnOffBluetooth(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void forceWirelessDisableCmsManagerNotSet() {
        mConnectionManagerAdapter.forceWirelessDisable();
        verify(mCmsManager, times(0)).forceWirelessDisable(any(IOffModeCallback.class));
    }

    @Test
    public void forceWirelessEnableCmsManagerNotSet() {
        mConnectionManagerAdapter.forceWirelessEnable();
        verify(mCmsManager, times(0)).forceWirelessEnable(any(IOffModeCallback.class));
    }

    @Test
    public void forceWirelessEnableOffModeIsNull() {
        when(mCmsManager.getOffMode()).thenReturn(null);

        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.forceWirelessEnable();

        verify(mCmsManager).getOffMode();
        verifyNoMoreInteractions(mCmsManager);
    }

    @Test
    public void forceWirelessDisableOffModeIsNull() {
        when(mCmsManager.getOffMode()).thenReturn(null);

        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.forceWirelessDisable();

        verify(mCmsManager).getOffMode();
        verifyNoMoreInteractions(mCmsManager);
    }

    @Test
    public void setCmsManager() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        verifyZeroInteractions(mCmsManager);
    }

    @Test
    public void setCmsManagerAfterWirelessOn() {
        mConnectionManagerAdapter.turnOnWireless();
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        verify(mCmsManager, times(1))
                .turnOnWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void setCmsManagerAfterWirelessOff() {
        mConnectionManagerAdapter.turnOffWireless();
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        verify(mCmsManager, times(1))
                .turnOffWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void setCmsManagerAfterBluetoothOff() {
        mConnectionManagerAdapter.turnOffBluetooth();
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        verify(mCmsManager, times(1))
                .turnOffBluetooth(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void requestForceWirelessDisableAfterSettingCmsManager() {
        when(mCmsManager.getOffMode()).thenReturn(mOffModeResultMock);
        when(mOffModeResultMock.getOffModeState()).thenReturn(OffModeResult.OFF_MODE_DISABLED);

        mConnectionManagerAdapter.forceWirelessDisable();
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        verify(mCmsManager).getOffMode();
        verify(mCmsManager, times(1)).forceWirelessDisable(any(IOffModeCallback.class));
    }

    @Test
    public void doNotRequestForceWirelessDisableAfterSettingCmsManager() {
        when(mCmsManager.getOffMode()).thenReturn(mOffModeResultMock);
        when(mOffModeResultMock.getOffModeState()).thenReturn(OffModeResult.OFF_MODE_ENABLED);

        mConnectionManagerAdapter.forceWirelessDisable();
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        verify(mCmsManager).getOffMode();
        verifyNoMoreInteractions(mCmsManager);
    }

    @Test
    public void doNotRequestForceWirelessEnableAfterSettingCmsManager() {
        when(mCmsManager.getOffMode()).thenReturn(mOffModeResultMock);
        when(mOffModeResultMock.getOffModeState()).thenReturn(OffModeResult.OFF_MODE_DISABLED);

        mConnectionManagerAdapter.forceWirelessEnable();
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        verify(mCmsManager).getOffMode();
        verifyNoMoreInteractions(mCmsManager);
    }

    @Test
    public void requestForceWirelessEnableAfterSettingCmsManager() {
        when(mCmsManager.getOffMode()).thenReturn(mOffModeResultMock);
        when(mOffModeResultMock.getOffModeState()).thenReturn(OffModeResult.OFF_MODE_ENABLED);

        mConnectionManagerAdapter.forceWirelessEnable();
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        verify(mCmsManager).getOffMode();
        verify(mCmsManager, times(1)).forceWirelessEnable(any(IOffModeCallback.class));
    }

    @Test
    public void wirelessOn() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOnWireless();
        verify(mCmsManager, times(1))
                .turnOnWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void wirelessOff() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOffWireless();
        verify(mCmsManager, times(1))
                .turnOffWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void bluetoothOff() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOffBluetooth();
        verify(mCmsManager, times(1))
                .turnOffBluetooth(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void doubleWirelessOn() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOnWireless();
        mConnectionManagerAdapter.turnOnWireless();
        verify(mCmsManager, times(1))
                .turnOnWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void doubleWirelessOff() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOffWireless();
        mConnectionManagerAdapter.turnOffWireless();
        verify(mCmsManager, times(1))
                .turnOffWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void doubleBluetoothOff() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOffBluetooth();
        mConnectionManagerAdapter.turnOffBluetooth();
        verify(mCmsManager, times(1))
                .turnOffBluetooth(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void forceWirelessDisable() {
        when(mCmsManager.getOffMode()).thenReturn(mOffModeResultMock);
        when(mOffModeResultMock.getOffModeState()).thenReturn(OffModeResult.OFF_MODE_DISABLED);

        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.forceWirelessDisable();
        verify(mCmsManager, times(1)).forceWirelessDisable(any(IOffModeCallback.class));
    }

    @Test
    public void forceWirelessEnable() {
        when(mCmsManager.getOffMode()).thenReturn(mOffModeResultMock);
        when(mOffModeResultMock.getOffModeState()).thenReturn(OffModeResult.OFF_MODE_ENABLED);

        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.forceWirelessEnable();
        verify(mCmsManager, times(1)).forceWirelessEnable(any(IOffModeCallback.class));
    }

    @Test
    public void cmsRestartedWirelessOn() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOnWireless();
        verify(mCmsManager, times(1))
                .turnOnWireless(any(IConnectionManagementServiceCallback.class));
        mConnectionManagerAdapter.onFwServiceRestarted(CMS_SERVICE, null);
        verify(mCmsManager, times(2))
                .turnOnWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void cmsRestartedWirelessOff() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOffWireless();
        verify(mCmsManager, times(1))
                .turnOffWireless(any(IConnectionManagementServiceCallback.class));
        mConnectionManagerAdapter.onFwServiceRestarted(CMS_SERVICE, null);
        verify(mCmsManager, times(2))
                .turnOffWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void cmsRestartedBluetoothOff() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOffBluetooth();
        verify(mCmsManager, times(1))
                .turnOffBluetooth(any(IConnectionManagementServiceCallback.class));
        mConnectionManagerAdapter.onFwServiceRestarted(CMS_SERVICE, null);
        verify(mCmsManager, times(2))
                .turnOffBluetooth(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void cmsRestartedWirelessUndefined() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.onFwServiceRestarted(CMS_SERVICE, null);
        verifyZeroInteractions(mCmsManager);
    }

    @Test
    public void notRelatedServiceRestarted() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.onFwServiceRestarted(VEHICLE_POWER_SERVICE, null);
        verifyZeroInteractions(mCmsManager);
    }

    @Test
    public void cmsRestartedConnectionManagerNotSet() {
        mConnectionManagerAdapter.onFwServiceRestarted(CMS_SERVICE, null);
        verifyZeroInteractions(mCmsManager);
    }

    @Test
    public void appStartWirelessOn() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOnWireless();
        mConnectionManagerAdapter.onAppStart();
        verify(mCmsManager, times(2))
                .turnOnWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void appStartWirelessOff() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOffWireless();
        verify(mCmsManager, times(1))
                .turnOffWireless(any(IConnectionManagementServiceCallback.class));
        mConnectionManagerAdapter.onAppStart();
        verifyNoMoreInteractions(mCmsManager);
    }

    @Test
    public void appStartWirelessUndefined() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.onAppStart();
        verifyZeroInteractions(mCmsManager);
    }

    @Test
    public void appStartConnectionManagerNotSet() {
        mConnectionManagerAdapter.turnOffWireless();
        mConnectionManagerAdapter.onAppStart();
        verifyZeroInteractions(mCmsManager);
    }

    @Test
    public void appRestartWirelessOn() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOnWireless();
        mConnectionManagerAdapter.onAppRestart();
        verify(mCmsManager, times(2))
                .turnOnWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void appRestartWirelessOff() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOffWireless();
        verify(mCmsManager, times(1))
                .turnOffWireless(any(IConnectionManagementServiceCallback.class));
        mConnectionManagerAdapter.onAppRestart();
        verifyNoMoreInteractions(mCmsManager);
    }

    @Test
    public void appRestartWirelessUndefined() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.onAppRestart();
        verifyZeroInteractions(mCmsManager);
    }

    @Test
    public void appRestartConnectionManagerNotSet() {
        mConnectionManagerAdapter.turnOffWireless();
        mConnectionManagerAdapter.onAppRestart();
        verifyZeroInteractions(mCmsManager);
    }

    @Test
    public void appResumeWirelessOn() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOnWireless();
        mConnectionManagerAdapter.onAppResume();
        verify(mCmsManager, times(2))
                .turnOnWireless(any(IConnectionManagementServiceCallback.class));
    }

    @Test
    public void appResumeWirelessOff() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOffWireless();
        verify(mCmsManager, times(1))
                .turnOffWireless(any(IConnectionManagementServiceCallback.class));
        mConnectionManagerAdapter.onAppResume();
        verifyNoMoreInteractions(mCmsManager);
    }

    @Test
    public void appResumeWirelessUndefined() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.onAppResume();
        verifyZeroInteractions(mCmsManager);
    }

    @Test
    public void appResumeConnectionManagerNotSet() {
        mConnectionManagerAdapter.turnOffWireless();
        mConnectionManagerAdapter.onAppResume();
        verifyZeroInteractions(mCmsManager);
    }

    @Test
    public void appStopWirelessOff() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOffWireless();
        verify(mCmsManager, times(1))
                .turnOffWireless(any(IConnectionManagementServiceCallback.class));
        mConnectionManagerAdapter.onAppStop();
        verifyNoMoreInteractions(mCmsManager);
    }

    @Test
    public void appStopWirelessOn() {
        mConnectionManagerAdapter.setConnectionManager(mCmsManager);
        mConnectionManagerAdapter.turnOnWireless();
        verify(mCmsManager, times(1))
                .turnOnWireless(any(IConnectionManagementServiceCallback.class));
        mConnectionManagerAdapter.onAppStop();
        verifyNoMoreInteractions(mCmsManager);
    }
}
