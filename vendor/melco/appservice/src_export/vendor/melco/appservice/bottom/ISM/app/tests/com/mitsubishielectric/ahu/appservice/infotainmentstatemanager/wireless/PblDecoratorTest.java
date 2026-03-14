/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.internal.verification.VerificationModeFactory.times;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.IConnectionManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class PblDecoratorTest {

    @Mock private IConnectionManagerAdapter mConnectionManagerAdapterMock;

    private PblDecorator mPblDecorator;

    @Before
    public void init() {
        mockStatic(MLog.class);
        mPblDecorator = new PblDecorator(mConnectionManagerAdapterMock);
    }

    @Test
    public void onPblState() {
        mPblDecorator.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        verify(mConnectionManagerAdapterMock, times(1)).turnOffWireless();
        verify(mConnectionManagerAdapterMock, times(0)).turnOnWireless();
    }

    @Test
    public void onNotPblState() {
        mPblDecorator.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        verify(mConnectionManagerAdapterMock, times(0)).turnOffWireless();
        verify(mConnectionManagerAdapterMock, times(0)).turnOnWireless();
    }

    @Test
    public void wirelessOnNotPblState() {
        mPblDecorator.turnOnWireless();
        verify(mConnectionManagerAdapterMock, times(0)).turnOffWireless();
        verify(mConnectionManagerAdapterMock, times(1)).turnOnWireless();
    }

    @Test
    public void wirelessOffNotPblState() {
        mPblDecorator.turnOffWireless();
        verify(mConnectionManagerAdapterMock, times(1)).turnOffWireless();
        verify(mConnectionManagerAdapterMock, times(0)).turnOnWireless();
    }

    @Test
    public void bluetoothOffNotPblState() {
        mPblDecorator.turnOffBluetooth();
        verify(mConnectionManagerAdapterMock, times(1)).turnOffBluetooth();
        verifyNoMoreInteractions(mConnectionManagerAdapterMock);
    }

    @Test
    public void wirelessOnPblState() {
        mPblDecorator.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        mPblDecorator.turnOnWireless();
        verify(mConnectionManagerAdapterMock, times(0)).turnOnWireless();
    }

    @Test
    public void wirelessOffPblState() {
        mPblDecorator.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        mPblDecorator.turnOffWireless();
        verify(mConnectionManagerAdapterMock, times(1)).turnOffWireless();
    }

    @Test
    public void bluetoothOffPblState() {
        mPblDecorator.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        mPblDecorator.turnOffBluetooth();
        verify(mConnectionManagerAdapterMock, times(1)).turnOffWireless();
        verify(mConnectionManagerAdapterMock, times(0)).turnOffBluetooth();
    }

    @Test
    public void forceWirelessDisable() {
        mPblDecorator.forceWirelessDisable();
        verify(mConnectionManagerAdapterMock).forceWirelessDisable();
    }

    @Test
    public void forceWirelessDisableInPblMode() {
        mPblDecorator.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        mPblDecorator.forceWirelessDisable();
        verify(mConnectionManagerAdapterMock).forceWirelessDisable();
    }

    @Test
    public void forceWirelessEnable() {
        mPblDecorator.forceWirelessEnable();
        verify(mConnectionManagerAdapterMock).forceWirelessEnable();
    }

    @Test
    public void forceWirelessEnableInPblMode() {
        mPblDecorator.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        mPblDecorator.forceWirelessEnable();
        verify(mConnectionManagerAdapterMock).forceWirelessEnable();
    }
}
