/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.SuspendRetriever.ROLE_SWITCH_STATE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbHostPerformer.HOST_TIMEOUT_PREFERENCE_KEY;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.LockableUsbModeCallback;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VehicleConfigManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;

import java.io.IOException;
import java.util.Objects;

public class REF_9328_RequestHostMode extends BaseOnAppStartIntegrationTest {

    private CmsListenerAdapter mListener;

    @Override
    protected void setUp() {
        super.setUp();
        mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);

        getCmsContext().getSharedPreferences()
                .edit()
                .putInt(HOST_TIMEOUT_PREFERENCE_KEY, 100)
                .apply();
    }

    public void testSwitchToHostWithMicronHubAndConnectedDevice() {
        final UsbDeviceProto jeepGrandCherokeeHub = createUsbMicronHubDevice();
        attachUsbDevice(jeepGrandCherokeeHub, 1);

        UsbDeviceProto proto = createUsbDevice();
        attachUsbDevice(proto, 2);

        LockableUsbModeCallback peripheralCarplayCb = new LockableUsbModeCallback();
        UsbModeRequest peripheralCarplayRequest = new UsbModeRequest(3,
                UsbModeRequest.PERIPHERAL_CARPLAY);
        getCmsBinder().requestUsbMode(peripheralCarplayRequest, peripheralCarplayCb);
        UsbModeResponse response = peripheralCarplayCb.getResult(500);
        assertEquals(UsbModeResponse.SUCCEED, response.getStatus());

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.HOST_GENERAL,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        assertEquals(UsbModeResponse.SUCCEED, cb.getResult(500).getStatus());
        assertEquals("host", getCmsContext().getSystemProperty("sys.otg.mode"));
        assertNull(getCmsContext().getSystemProperty("sys.usb.config"));
        assertEquals("3", getCmsContext().getSystemProperty("sys.usb.port.device"));
    }

    public void testSwitchToHostWithMicronHubAndConnectedDeviceWithoutReattach() {
        final UsbDeviceProto jeepGrandCherokeeHub = createUsbMicronHubDevice();
        attachUsbDevice(jeepGrandCherokeeHub, 1);

        UsbDeviceProto proto = createUsbDevice();
        attachUsbDevice(proto, 2);

        LockableUsbModeCallback peripheralCarplayCb = new LockableUsbModeCallback();
        UsbModeRequest peripheralCarplayRequest = new UsbModeRequest(3,
                UsbModeRequest.PERIPHERAL_CARPLAY);
        getCmsBinder().requestUsbMode(peripheralCarplayRequest, peripheralCarplayCb);
        UsbModeResponse response = peripheralCarplayCb.getResult(500);
        assertEquals(UsbModeResponse.SUCCEED, response.getStatus());

        getOtgModeRepr().setReattachOnSwitch(false);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.HOST_GENERAL,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        assertEquals(UsbModeResponse.CMS_TIMEOUT, cb.getResult(500).getStatus());
    }

    public void testSwitchToHostWithAptiveHubAndConnectedDevice() {
        final String devPath = Objects.requireNonNull(BaseIntegrationTest.class.getResource("/"))
                .getPath();

        getCmsContext().getSharedPreferences().edit().putString(ROLE_SWITCH_STATE, devPath).apply();
        final UsbDeviceProto jeepRenegadeHub = createUsbAptiveHubDevice();
        attachUsbDevice(jeepRenegadeHub, 1);

        UsbDeviceProto proto = createUsbDevice();
        attachUsbDevice(proto, 2);

        LockableUsbModeCallback peripheralCarplayCb = new LockableUsbModeCallback();
        UsbModeRequest peripheralCarplayRequest = new UsbModeRequest(3,
                UsbModeRequest.PERIPHERAL_CARPLAY,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(peripheralCarplayRequest, peripheralCarplayCb);
        UsbModeResponse response = peripheralCarplayCb.getResult(500);
        assertEquals(UsbModeResponse.SUCCEED, response.getStatus());

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.HOST_GENERAL);
        getCmsBinder().requestUsbMode(request, cb);

        assertEquals(UsbModeResponse.SUCCEED, cb.getResult(500).getStatus());
        assertEquals("host", getCmsContext().getSystemProperty("sys.otg.mode"));
        assertEquals("none", getCmsContext().getSystemProperty("sys.usb.config"));
        assertEquals("3", getCmsContext().getSystemProperty("sys.usb.port.device"));
    }

    public void testSwitchToHostIfNoAttachedDevice() {
        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.HOST_GENERAL);
        getCmsBinder().requestUsbMode(request, cb);

        assertEquals(UsbModeResponse.SUCCEED, cb.getResult(500).getStatus());
    }

    public void testInvalidPortNum() {
        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(-1, UsbModeRequest.HOST_GENERAL);
        getCmsBinder().requestUsbMode(request, cb);

        assertEquals(UsbModeResponse.APP_ERR_BAD_REQUEST, cb.getResult(500).getStatus());
    }

    private void attachUsbDevice(UsbDeviceProto proto, int count) {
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

    private UsbDeviceProto createUsbMicronHubDevice() {
        final UsbDeviceProto jeepGrandCherokeeHub =
                DefaultUsbDevices.JEEP_GRAND_CHEROKEE_HUB_125_CARPLAY.getDevice();
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x65);
        return jeepGrandCherokeeHub;
    }

    private UsbDeviceProto createUsbAptiveHubDevice() {
        UsbDeviceProto jeepRenegadeHub =
                DefaultUsbDevices.JEEP_RENEGADE_HUB_124_CARPLAY.getDevice();
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x58);
        return jeepRenegadeHub;
    }

    @Override
    protected void tearDown() throws Exception {
        getCmsBinder().unregisterListener(mListener);
        super.tearDown();
    }
}
