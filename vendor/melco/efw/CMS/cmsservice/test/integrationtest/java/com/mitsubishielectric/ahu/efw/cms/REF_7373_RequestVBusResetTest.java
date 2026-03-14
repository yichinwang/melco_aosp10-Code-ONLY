/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbVbusResetPerformer.VBUS_DELAY_PREFERENCE_KEY;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbVbusResetPerformer.VBUS_RESET_TIMEOUT_PREFERENCE_KEY;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.LockableUsbModeCallback;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;

import java.io.IOException;

public class REF_7373_RequestVBusResetTest extends BaseOnAppStartIntegrationTest {

    private CmsListenerAdapter mListener;

    @Override
    protected void setUp() {
        super.setUp();
        mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);

        getCmsContext().getSharedPreferences()
                .edit()
                .putInt(VBUS_RESET_TIMEOUT_PREFERENCE_KEY, 200)
                .apply();

        getCmsContext().getSharedPreferences()
                .edit()
                .putInt(VBUS_DELAY_PREFERENCE_KEY, 100)
                .apply();

    }

    public void testRequestVBusReset() throws IOException, RemoteException {
        UsbDeviceProto proto = createUsbDevice();
        getHardware().attachUsbDevice(proto);

        verify(mListener, timeout(500))
                .onUsbDeviceAttach(anyInt(), any(), anyBoolean(), anyInt());
        reset(mListener);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.VBUS_RESET,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        verify(mListener).onUsbDeviceDetach(anyInt(), any(), anyBoolean(), eq(3));
        verify(mListener, timeout(4000))
                .onUsbDeviceAttach(anyInt(), any(), anyBoolean(), eq(3));

        assertEquals(UsbModeResponse.SUCCEED, cb.getResult(4000).getStatus());
        assertEquals("3", getCmsContext().getSystemProperty("sys.usb.port.device"));
        assertEquals("enable", getCmsContext().getSystemProperty("sys.otg.port.power"));
    }

    public void testRequestVBusResetWithoutReattach() throws IOException, RemoteException {
        UsbDeviceProto proto = createUsbDevice();
        getHardware().attachUsbDevice(proto);

        verify(mListener, timeout(500))
                .onUsbDeviceAttach(anyInt(), any(), anyBoolean(), anyInt());
        reset(mListener);

        getPowerRepr().setReattachOnSwitch(false);
        getOtgModeRepr().setReattachOnSwitch(false);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.VBUS_RESET,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        assertEquals(UsbModeResponse.CMS_TIMEOUT, cb.getResult(5000).getStatus());
        assertEquals("3", getCmsContext().getSystemProperty("sys.usb.port.device"));
        assertEquals("enable", getCmsContext().getSystemProperty("sys.otg.port.power"));
    }

    private UsbDeviceProto createUsbDevice() {
        return DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP.getDevice();
    }

    @Override
    protected void tearDown() throws Exception {
        getCmsBinder().unregisterListener(mListener);
        super.tearDown();
    }
}
