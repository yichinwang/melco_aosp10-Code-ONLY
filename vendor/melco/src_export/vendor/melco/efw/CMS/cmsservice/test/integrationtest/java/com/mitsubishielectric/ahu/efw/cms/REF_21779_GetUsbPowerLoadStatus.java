/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.RAM_3500_HUB;
import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.TYPICAL_TEST_DEVICE;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VehicleConfigManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.Map;

public class REF_21779_GetUsbPowerLoadStatus extends BaseOnAppStartIntegrationTest {
    private static final byte[] MHD_DESCRIPTOR_BYTE_SEQUENCE = {9, 9, 0, 5, 0, 0, 0, 6, 0x32, 0x7f};
    private IConnectionManagementServiceListener mListener;
    private IUsbPortChangeCallback mCallback;
    private HardwareRepr mHardwareRepr;

    @Override
    protected void setUp() {
        super.setUp();
        mHardwareRepr = getHardware();

        mListener = Mockito.mock(IConnectionManagementServiceListener.class);
        getCmsBinder().registerListener(mListener);

        mCallback = mock(IUsbPortChangeCallback.class);
        getCmsBinder().registerUsbPortChangeCallback(mCallback);

        getCmsdClientMock().setMhDescriptor(MHD_DESCRIPTOR_BYTE_SEQUENCE);
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x1F);

        try {
            waitAttachUsb(RAM_3500_HUB.getDevice());
        } catch (Exception e) {
            fail();
        }
    }

    public void testGetPowerLoadNoUsbDeviceWasAttached() {
        Map<String, Float> result = getCmsBinder().getUsbPowerLoadStatus();
        assertEquals(0, result.size());
    }

    public void testGetPowerLoadWhenUsbDeviceDetached() throws RemoteException, IOException {
        waitAttachUsb(TYPICAL_TEST_DEVICE.getDevice());
        waitDetachUsb(TYPICAL_TEST_DEVICE.getDevice());

        verify(mCallback, timeout(500)).onPowerPlugLoadChange(String.valueOf(1), 0.0F);
        Map<String, Float> result = getCmsBinder().getUsbPowerLoadStatus();
        assertEquals(1, result.size());
        assertEquals(0.0f, result.get("1"), 0.01f);
    }

    public void testGetPowerLoadWhenUsbDeviceAttached() throws IOException, RemoteException {
        final String powerNumber = TYPICAL_TEST_DEVICE.getDevice()
                .getMaxPower()
                .replaceAll("[^0-9]", "");
        final float expectedVal = (Float.parseFloat(powerNumber) * 5.0F) / 1000.0F;

        waitAttachUsb(TYPICAL_TEST_DEVICE.getDevice());

        verify(mCallback, timeout(500)).onPowerPlugLoadChange(String.valueOf(1), expectedVal);
        Map<String, Float> result = getCmsBinder().getUsbPowerLoadStatus();
        assertEquals(1, result.size());
        assertEquals(expectedVal, result.get("1"), 0.01f);
    }

    private void waitAttachUsb(UsbDeviceProto device) throws RemoteException, IOException {
        mHardwareRepr.attachUsbDevice(device);
        verify(mListener, timeout(500).times(1))
                .onUsbDeviceAttach(anyInt(), any(), anyBoolean(), anyInt());
        clearInvocations(mListener);
    }

    private void waitDetachUsb(UsbDeviceProto device) throws RemoteException {
        mHardwareRepr.detachUsbDevice(device);
        verify(mListener, timeout(500).times(1))
                .onUsbDeviceDetach(anyInt(), any(), anyBoolean(), anyInt());
    }
}
