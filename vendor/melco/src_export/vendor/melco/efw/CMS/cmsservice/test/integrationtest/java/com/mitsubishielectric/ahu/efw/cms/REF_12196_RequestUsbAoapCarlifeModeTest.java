/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbAoapCarlifePerformer.AOAP_CARLIFE_TIMEOUT_PREFERENCE_KEY;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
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

public class REF_12196_RequestUsbAoapCarlifeModeTest extends BaseOnAppStartIntegrationTest {
    private final LockableUsbModeCallback mCb = new LockableUsbModeCallback();
    private final UsbModeRequest mRequest = new UsbModeRequest(3, UsbModeRequest.AOAP_CARLIFE);
    private CmsListenerAdapter mListener;

    @Override
    protected void setUp() {
        super.setUp();
        mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);

        getCmsContext().getSharedPreferences()
                .edit()
                .putInt(AOAP_CARLIFE_TIMEOUT_PREFERENCE_KEY, 100)
                .apply();
    }

    public void testSwitchToAoapCarlife() throws RemoteException {
        UsbDeviceProto proto = DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP.getDevice();
        attachUsbDevice(proto);

        getCmsBinder().requestUsbMode(mRequest, mCb);
        verify(mListener).onUsbDeviceDetach(anyInt(), any(), eq(true), eq(3));
        verify(mListener).onUsbDeviceAttach(anyInt(), any(), eq(true), eq(3));
        assertEquals(UsbModeResponse.SUCCEED, mCb.getResult(500).getStatus());
    }

    public void testSwitchToAoapWithoutReattach() {
        UsbDeviceProto proto = DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP.getDevice();
        attachUsbDevice(proto);

        getCmsdClientMock().lockListenersProcessing(true);

        getCmsBinder().requestUsbMode(mRequest, mCb);
        assertEquals(UsbModeResponse.CMS_TIMEOUT, mCb.getResult(500).getStatus());
    }

    public void testSwitchToAoapDaemonFailed() {
        UsbDeviceProto proto = DefaultUsbDevices.TYPICAL_TEST_DEVICE_UNDEFINED_3_1_3.getDevice();
        attachUsbDevice(proto);

        getCmsBinder().requestUsbMode(mRequest, mCb);
        assertEquals(UsbModeResponse.STATUS_FAILED, mCb.getResult(500).getStatus());
    }

    public void testSwitchToAoapNoDevice() {
        getCmsBinder().requestUsbMode(mRequest, mCb);
        assertEquals(UsbModeResponse.REQUESTED_DEVICE_IS_NULL, mCb.getResult(500).getStatus());
    }

    private void attachUsbDevice(UsbDeviceProto proto) {
        try {
            getHardware().attachUsbDevice(proto);
            verify(mListener, timeout(500))
                    .onUsbDeviceAttach(anyInt(), any(), eq(false), anyInt());
        } catch (RemoteException | IOException exception) {
            fail();
        }
    }

    @Override
    protected void tearDown() throws Exception {
        getCmsBinder().unregisterListener(mListener);
        super.tearDown();
    }

}
