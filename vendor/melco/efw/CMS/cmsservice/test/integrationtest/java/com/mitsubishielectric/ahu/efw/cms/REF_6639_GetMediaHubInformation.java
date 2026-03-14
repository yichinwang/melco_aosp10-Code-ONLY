/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VehicleConfigManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VpsManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbConnectionProto;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

import java.io.IOException;

public class REF_6639_GetMediaHubInformation extends BaseOnAppStartIntegrationTest {
    private static final byte[] MHD_DESCRIPTOR_BYTE_SEQUENCE = {9, 9, 0, 5, 0, 0, 0, 6, 0x32, 0x7f};
    private CmsListenerAdapter mListener;

    @Override
    protected void setUp() {
        super.setUp();
        mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);
        getCmsdClientMock().setMhDescriptor(MHD_DESCRIPTOR_BYTE_SEQUENCE);
    }

    public void testGetMediaHubInformationOk() {
        final UsbDeviceProto jeepCompassM1Hub = DefaultUsbDevices.JEEP_COMPASS_M1_HUB.getDevice();

        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x56);
        attachUsbDevice(jeepCompassM1Hub);

        MediaHubInfoResult result = getCmsBinder().getMediaHubInformation();
        assertEquals(MediaHubInfoResult.ErrorCode.OK, result.getErrorCode());
        assertEquals(0x2996, result.getActualVendorId());
        assertEquals(0x2996, result.getExpectedVendorId());
        assertEquals(0x014e, result.getActualProductId());
        assertEquals(0x014e, result.getExpectedProductId());
    }

    public void testGetMediaHubInformationInvalidPid() {
        final UsbDeviceProto jeepRenegadeHub = DefaultUsbDevices.JEEP_RENEGADE_HUB_CARPLAY.getDevice();

        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x56);
        attachUsbDevice(jeepRenegadeHub);

        MediaHubInfoResult result = getCmsBinder().getMediaHubInformation();
        assertEquals(MediaHubInfoResult.ErrorCode.OK, result.getErrorCode());
        assertEquals(0x2996, result.getActualVendorId());
        assertEquals(0x2996, result.getExpectedVendorId());
        assertEquals(0x0117, result.getActualProductId());
        assertEquals(0x014e, result.getExpectedProductId());
    }

    public void testGetMediaHubInformationInvalidVid() {
        final UsbDeviceProto jeepGrandCherokeeHub =
                DefaultUsbDevices.JEEP_GRAND_CHEROKEE_HUB_CARPLAY.getDevice();

        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x56);
        attachUsbDevice(jeepGrandCherokeeHub);

        MediaHubInfoResult result = getCmsBinder().getMediaHubInformation();
        assertEquals(MediaHubInfoResult.ErrorCode.OK, result.getErrorCode());
        assertEquals(0x0424, result.getActualVendorId());
        assertEquals(0x2996, result.getExpectedVendorId());
        assertEquals(0x4916, result.getActualProductId());
        assertEquals(0x014e, result.getExpectedProductId());
    }

    public void testGetMediaHubInformationNoHub() {
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x56);

        MediaHubInfoResult result = getCmsBinder().getMediaHubInformation();
        assertEquals(MediaHubInfoResult.ErrorCode.IS_NOT_DETECTED, result.getErrorCode());
        assertEquals(0x2996, result.getExpectedVendorId());
        assertEquals(0x014e, result.getExpectedProductId());
    }

    public void testGetMediaHubInformationIsNotLoaded() {
        MediaHubInfoResult result = getCmsBinder().getMediaHubInformation();
        assertEquals(MediaHubInfoResult.ErrorCode.IS_NOT_LOADED, result.getErrorCode());
    }

    public void testGetMediaHubCmsBusy() {
        VpsManagerRepr vps = getVpsManager();
        IVehiclePowerServiceListener listener = vps.getRegisteredService(Const.CMS_SERVICE);
        try {
            listener.onAppStop();
        } catch (RemoteException e) {
            fail("Unexpected RemoteException");
        }

        MediaHubInfoResult result = getCmsBinder().getMediaHubInformation();
        assertEquals(MediaHubInfoResult.ErrorCode.BUSY, result.getErrorCode());
    }

    public void testGetMediaHubInformationDescriptorCantBeRead() {
        getCmsdClientMock().setMhDescriptor(new byte[]{-1, 0xd, 0xe, 0xd, 0xb, 0xe, 0xa, 0xf});
        final UsbDeviceProto jeepCompassM1Hub =
                new UsbDeviceProto("123", 0x2996, 0x014e, 3, HardwareRepr.Type.UNDEFINED,
                        new UsbConnectionProto(3, "3-1"), "100mA");

        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x56);
        attachUsbDevice(jeepCompassM1Hub);

        MediaHubInfoResult result = getCmsBinder().getMediaHubInformation();
        assertNotNull(result);
        assertEquals(MediaHubInfoResult.ErrorCode.IS_NOT_DETECTED, result.getErrorCode());
    }

    public void testGetMediaHubInformationDescriptorEmpty() {
        getCmsdClientMock().setMhDescriptor(new byte[]{0});
        final UsbDeviceProto jeepCompassM1Hub =
                new UsbDeviceProto("123", 0x2996, 0x014e, 3, HardwareRepr.Type.UNDEFINED,
                        new UsbConnectionProto(3, "3-1"), "100mA");

        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x56);
        attachUsbDevice(jeepCompassM1Hub);

        MediaHubInfoResult result = getCmsBinder().getMediaHubInformation();
        assertNotNull(result);
        assertEquals(MediaHubInfoResult.ErrorCode.IS_NOT_DETECTED, result.getErrorCode());
    }

    private void attachUsbDevice(UsbDeviceProto proto) {
        try {
            getHardware().attachUsbDevice(proto);
            verify(mListener, timeout(500))
                    .onUsbDeviceAttach(anyInt(), any(), eq(false), anyInt());
        } catch (RemoteException |
                IOException exception) {
            fail();
        }
    }

    @Override
    protected void tearDown() throws Exception {
        getCmsBinder().unregisterListener(mListener);
        super.tearDown();
    }
}
