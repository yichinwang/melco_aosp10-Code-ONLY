/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.cms.mocks.LockableUsbModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;

public class REF_19009_RejectRequestUsbModeWithoutResponseTest extends
        BaseOnAppStartIntegrationTest {

    private static final int FLAG_NO_WAIT_RECONNECTING = 0;
    private final LockableUsbModeCallback mCb = new LockableUsbModeCallback();

    public void testRejectAoap() {
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.AOAP_SWITCH,
                FLAG_NO_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, mCb);
        assertEquals(UsbModeResponse.DEPRECATED, mCb.getResult(100).getStatus());
    }

    public void testRejectVbusReset() {
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.VBUS_RESET,
                FLAG_NO_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, mCb);
        assertEquals(UsbModeResponse.DEPRECATED, mCb.getResult(100).getStatus());
    }

    public void testRejectPeripheral() {
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.PERIPHERAL,
                FLAG_NO_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, mCb);
        assertEquals(UsbModeResponse.DEPRECATED, mCb.getResult(100).getStatus());
    }

    public void testRejectHostCarplay() {
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.PERIPHERAL_CARPLAY,
                FLAG_NO_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, mCb);
        assertEquals(UsbModeResponse.DEPRECATED, mCb.getResult(100).getStatus());
    }

    public void testRejectCarlife() {
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.PERIPHERAL_CARLIFE,
                FLAG_NO_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, mCb);
        assertEquals(UsbModeResponse.DEPRECATED, mCb.getResult(100).getStatus());
    }

    public void testRejectAoapCarlife() {
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.AOAP_CARLIFE,
                FLAG_NO_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, mCb);
        assertEquals(UsbModeResponse.DEPRECATED, mCb.getResult(100).getStatus());
    }

}
