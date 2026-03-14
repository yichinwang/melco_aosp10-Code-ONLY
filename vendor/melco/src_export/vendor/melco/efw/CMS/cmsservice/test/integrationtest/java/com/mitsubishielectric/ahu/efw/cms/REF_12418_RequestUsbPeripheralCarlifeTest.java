/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.APTIVE_MEDIA_HUB_PATH_NODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.MICROCHIP_MEDIA_HUB_PATH_NODE;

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

public class REF_12418_RequestUsbPeripheralCarlifeTest extends BaseOnAppStartIntegrationTest {

    public static final int PORT_NUM = 3;

    private CmsListenerAdapter mListener;

    @Override
    protected void setUp() {
        super.setUp();
        mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);
        getCmsContext().setFileExist(true);
    }

    public void testSwitchToCarlifePeripheral() {
        UsbDeviceProto proto = createUsbDevice();
        attachUsbDevice(proto, 1);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(PORT_NUM, UsbModeRequest.PERIPHERAL_CARLIFE,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        UsbModeResponse response = cb.getResult(500);
        assertEquals(UsbModeResponse.SUCCEED, response.getStatus());
        assertNull(response.getUsbPath());
        assertEquals("peripheral", getCmsContext().getSystemProperty("sys.otg.mode"));
        assertEquals("3", getCmsContext().getSystemProperty("sys.usb.port.device"));
    }

    public void testSwitchToCarlifePeripheralForAptiveHub() {
        final UsbDeviceProto jeepRenegadeHub = createUsbAptiveHubDevice();
        attachUsbDevice(jeepRenegadeHub, 1);

        UsbDeviceProto proto = createUsbDevice();
        attachUsbDevice(proto, 2);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(PORT_NUM, UsbModeRequest.PERIPHERAL_CARLIFE,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        UsbModeResponse response = cb.getResult(500);
        assertEquals(UsbModeResponse.SUCCEED, response.getStatus());
        assertEquals(APTIVE_MEDIA_HUB_PATH_NODE, response.getUsbPath());
        assertEquals("peripheral", getCmsContext().getSystemProperty("sys.otg.mode"));
        assertEquals("3", getCmsContext().getSystemProperty("sys.usb.port.device"));
    }

    public void testSwitchToCarlifePeripheralForMicronHub() {
        final UsbDeviceProto jeepGrandCherokeeHub = createUsbMicronHubDevice();
        attachUsbDevice(jeepGrandCherokeeHub, 1);

        UsbDeviceProto proto = createUsbDevice();
        attachUsbDevice(proto, 2);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(PORT_NUM, UsbModeRequest.PERIPHERAL_CARLIFE,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        UsbModeResponse response = cb.getResult(500);
        assertEquals(UsbModeResponse.SUCCEED, response.getStatus());
        assertEquals(MICROCHIP_MEDIA_HUB_PATH_NODE, response.getUsbPath());
        assertEquals("peripheral", getCmsContext().getSystemProperty("sys.otg.mode"));
        assertEquals("3", getCmsContext().getSystemProperty("sys.usb.port.device"));
    }

    public void testSwitchToCarlifePeripheralNoDevice() {
        UsbDeviceProto proto = createUsbDevice();
        attachUsbDevice(proto, 1);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(2, UsbModeRequest.PERIPHERAL_CARLIFE,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        UsbModeResponse response = cb.getResult(500);
        assertEquals(UsbModeResponse.REQUESTED_DEVICE_IS_NULL, response.getStatus());
        assertNull(response.getUsbPath());
    }

    public void testSwitchToCarlifePeripheralFailed() {
        UsbDeviceProto proto = DefaultUsbDevices.TYPICAL_TEST_DEVICE_UNDEFINED_3_1_3.getDevice();
        attachUsbDevice(proto, 1);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(PORT_NUM, UsbModeRequest.PERIPHERAL_CARLIFE,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        UsbModeResponse response = cb.getResult(500);
        assertEquals(UsbModeResponse.STATUS_FAILED, response.getStatus());
        assertNull(response.getUsbPath());
    }

    public void testSwitchToCarlifePeripheralTimeout() throws IOException, RemoteException {
        UsbDeviceProto proto = createUsbDevice();
        getHardware().attachUsbDevice(proto);
        getCmsContext().getSharedPreferences().edit().
                putInt("cms.usb.roleswitch_carlife_timeout_ms", 100).apply();

        verify(mListener, timeout(500))
                .onUsbDeviceAttach(anyInt(), any(), anyBoolean(), anyInt());

        getCarlifeModeRepr().setReattachOnSwitch(false);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(PORT_NUM, UsbModeRequest.PERIPHERAL_CARLIFE,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        UsbModeResponse response = cb.getResult(500);
        assertEquals(UsbModeResponse.CMS_TIMEOUT, response.getStatus());
        assertNull(response.getUsbPath());
    }

    @Override
    protected void tearDown() throws Exception {
        getCmsBinder().unregisterListener(mListener);
        super.tearDown();
    }

    private UsbDeviceProto createUsbDevice() {
        return DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_CARLIFE_3_1_3.getDevice();
    }

    private UsbDeviceProto createUsbAptiveHubDevice() {
        UsbDeviceProto jeepRenegadeHub =
                DefaultUsbDevices.JEEP_RENEGADE_HUB_124_CARLIFE.getDevice();
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x58);
        return jeepRenegadeHub;
    }

    private UsbDeviceProto createUsbMicronHubDevice() {
        final UsbDeviceProto jeepGrandCherokeeHub =
                DefaultUsbDevices.JEEP_GRAND_CHEROKEE_HUB_125_CARPLIFE.getDevice();
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x65);
        return jeepGrandCherokeeHub;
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
}
