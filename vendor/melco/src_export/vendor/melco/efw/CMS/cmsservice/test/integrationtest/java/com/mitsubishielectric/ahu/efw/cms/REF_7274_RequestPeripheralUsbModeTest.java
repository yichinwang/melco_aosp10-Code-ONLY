/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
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

public class REF_7274_RequestPeripheralUsbModeTest extends BaseOnAppStartIntegrationTest {

    private CmsListenerAdapter mListener;
    public static final String ROLE_SWITCH_TIMEOUT_PREFERENCE_KEY =
            "cms.usb.roleswitch_timeout_ms";

    @Override
    protected void setUp() {
        super.setUp();
        mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);

        getCmsContext().getSharedPreferences()
                .edit()
                .putInt(ROLE_SWITCH_TIMEOUT_PREFERENCE_KEY, 100)
                .apply();
    }

    public void testSwitchToPeripheral() throws IOException, RemoteException {
        UsbDeviceProto proto = createUsbDevice();
        getHardware().attachUsbDevice(proto);

        verify(mListener, timeout(500))
                .onUsbDeviceAttach(anyInt(), any(), anyBoolean(), anyInt());

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.PERIPHERAL,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        assertEquals(UsbModeResponse.SUCCEED, cb.getResult(500).getStatus());
        assertEquals("peripheral", getCmsContext().getSystemProperty("sys.otg.mode"));
    }

    public void testSwitchToPeripheralWithoutReattach() throws IOException, RemoteException {
        UsbDeviceProto proto = createUsbDevice();
        getHardware().attachUsbDevice(proto);

        verify(mListener, timeout(500))
                .onUsbDeviceAttach(anyInt(), any(), anyBoolean(), anyInt());

        getOtgModeRepr().setReattachOnSwitch(false);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.PERIPHERAL,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        assertEquals(UsbModeResponse.SUCCEED, cb.getResult(5000).getStatus());
        assertEquals("peripheral", getCmsContext().getSystemProperty("sys.otg.mode"));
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
