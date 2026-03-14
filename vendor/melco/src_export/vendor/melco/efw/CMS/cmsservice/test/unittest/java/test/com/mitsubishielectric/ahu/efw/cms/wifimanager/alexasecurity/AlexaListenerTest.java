/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager.alexasecurity;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.DEVICE_CREATED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.DEVICE_REMOVED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.CapabilityChangedEvent;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;

import java.util.concurrent.atomic.AtomicBoolean;

public class AlexaListenerTest extends BaseLogCompareTest {

    private final AtomicBoolean mUpdateApInvoked = new AtomicBoolean(false);
    private AlexaListener mAlexaListener;
    private AlexaController mAlexaControllerMock;
    private String mApAdapterState;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        WifiManagerImpl wifiManagerMock = getCmsWifiManagerMock();
        mAlexaControllerMock = mock(AlexaController.class);
        mAlexaListener = new AlexaListener(mAlexaControllerMock, wifiManagerMock, createHandler());

        doAnswer(i -> {
            WirelessModeConfig config = i.getArgument(0);
            mApAdapterState = config.getAdapterState();
            mUpdateApInvoked.set(true);
            return null;
        }).when(wifiManagerMock).updateApState(any(), any());
    }

    public void testOnCapabilityChangedWifiAAWiredProjectionInactive() {
        when(mAlexaControllerMock.isWiredProjectionModeInactive()).thenReturn(true);
        mAlexaListener.onCapabilityChanged(new CapabilityChangedEvent(0, CAP_WIFI_CARPLAY, true));
        assertEquals(ENABLED_VALUE, mApAdapterState);
        assertTrue(mUpdateApInvoked.get());
    }

    public void testOnCapabilityChangedWifiAAWiredProjectionActive() {
        CapabilityChangedEvent event = new CapabilityChangedEvent(0, CAP_WIFI_ANDROIDAUTO, true);
        when(mAlexaControllerMock.isWiredProjectionModeInactive()).thenReturn(false);
        mAlexaListener.onCapabilityChanged(event);
        assertFalse(mUpdateApInvoked.get());
    }

    public void testOnCapabilityChangedWifiWiredEvent() {
        when(mAlexaControllerMock.isWiredProjectionModeInactive()).thenReturn(false);
        mAlexaListener.onCapabilityChanged(new CapabilityChangedEvent(0, CAP_CARPLAY, true));
        assertFalse(mUpdateApInvoked.get());
    }

    public void testOnCapabilityChangedRemoveEventNoWirelessDevice() {
        when(mAlexaControllerMock.isDeviceWithWirelessCpAaCapExist()).thenReturn(false);
        mAlexaListener.onCapabilityChanged(new CapabilityChangedEvent(0, CAP_CARPLAY, false));
        assertEquals(DISABLED_VALUE, mApAdapterState);
        assertTrue(mUpdateApInvoked.get());
    }

    public void testOnCapabilityChangedRemoveEventWirelessDeviceExist() {
        when(mAlexaControllerMock.isDeviceWithWirelessCpAaCapExist()).thenReturn(true);
        mAlexaListener.onCapabilityChanged(new CapabilityChangedEvent(0, CAP_CARPLAY, false));
        assertFalse(mUpdateApInvoked.get());
    }

    public void testOnDeviceListChangedRemoveEventNoWirelessDevice() {
        when(mAlexaControllerMock.isDeviceWithWirelessCpAaCapExist()).thenReturn(false);
        mAlexaListener.onDeviceListChanged(new DeviceEvent(0, DEVICE_REMOVED));
        assertEquals(DISABLED_VALUE, mApAdapterState);
        assertTrue(mUpdateApInvoked.get());
    }

    public void testOnDeviceListChangedAddEventCreateDevice() {
        mAlexaListener.onDeviceListChanged(new DeviceEvent(0, DEVICE_CREATED));
        assertFalse(mUpdateApInvoked.get());
    }

}
