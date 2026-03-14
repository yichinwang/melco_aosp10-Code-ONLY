/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.SuspendRetriever.ROLE_SWITCH_STATE;

import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.android.CmsUEventObserver;
import com.mitsubishielectric.ahu.efw.cms.mocks.LockableUsbModeCallback;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VehicleConfigManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;

import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

public class REF_12411_CheckUsbDeviceStateTest extends BaseOnAppStartIntegrationTest {

    private final UsbObserver usbObserver = mock(UsbObserver.class);

    protected void setUp() {
        super.setUp();
        CmsUEventObserver eventObserver = getCmsContext().getLocalService(
                CmsUEventObserver.class);
        eventObserver.setUsbObserver(usbObserver);

    }

    @SuppressWarnings("unchecked")
    public void testForceCheckSuspendedUsbState() {
        assertTrue(getCmsBinder().forceCheckSuspendedUsbState());
        ArgumentCaptor<Map<String, String>> captor = ArgumentCaptor.forClass(Map.class);
        verify(usbObserver).onUEvent(captor.capture());
        Map<String, String> map = captor.getValue();
        assertEquals("SUSPENDED", map.get("USB_STATE"));
    }

    @SuppressWarnings("unchecked")
    public void testForceCheckNonSuspendedUsbState() {

        CmsListenerAdapter mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);

        final String devPath = Objects.requireNonNull(BaseIntegrationTest.class.getResource("/"))
                .getPath();

        getCmsContext().getSharedPreferences().edit().putString(ROLE_SWITCH_STATE, devPath).apply();
        final UsbDeviceProto jeepRenegadeHub = createUsbHubDevice();
        attachUsbDevice(jeepRenegadeHub, 1, mListener);

        UsbDeviceProto proto = createUsbDevice();
        attachUsbDevice(proto, 2, mListener);

        LockableUsbModeCallback peripheralCarplayCb = new LockableUsbModeCallback();
        UsbModeRequest peripheralCarplayRequest = new UsbModeRequest(3,
                UsbModeRequest.PERIPHERAL_CARPLAY,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(peripheralCarplayRequest, peripheralCarplayCb);
        assertFalse(getCmsBinder().forceCheckSuspendedUsbState());
        ArgumentCaptor<Map<String, String>> captor = ArgumentCaptor.forClass(Map.class);
        verify(usbObserver).onUEvent(captor.capture());
        assertNotEquals("SUSPENDED", captor.getValue().get("USB_STATE"));

    }

    private UsbDeviceProto createUsbHubDevice() {
        UsbDeviceProto jeepRenegadeHub =
                DefaultUsbDevices.JEEP_RENEGADE_HUB_124_CARPLAY.getDevice();
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x58);
        return jeepRenegadeHub;
    }

    private void attachUsbDevice(UsbDeviceProto proto, int count, CmsListenerAdapter mListener) {
        try {
            getHardware().attachUsbDevice(proto);
            verify(mListener, timeout(500).times(count))
                    .onUsbDeviceAttach(anyInt(), any(), eq(false), anyInt());
        } catch (RemoteException | IOException exception) {
            fail();
        }
    }

    private UsbDeviceProto createUsbDevice() {
        return DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_CARPLAY.getDevice();
    }

}
