/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.GroupMode.NORMAL;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.GroupMode.RESET_WHEN_PROJ_FINISHED;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Location.FRONT;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Location.REAR;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Usb.USB1;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Usb.USB2;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.melco.VehicleConfigManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;

import java.io.IOException;
import java.util.List;

public class REF_6681_GetMediaHubDescriptors extends BaseOnAppStartIntegrationTest {
    private CmsListenerAdapter mListener;

    private static boolean isEquals(MediaHubDescriptor expected, MediaHubDescriptor actual) {
        return expected.getPathEntryMatcher().equals(actual.getPathEntryMatcher())
                && expected.getUsb() == actual.getUsb()
                && expected.getPort() == actual.getPort()
                && expected.getVid() == actual.getVid()
                && expected.getPid() == actual.getPid()
                && expected.getLocation() == actual.getLocation()
                && expected.getGroupMode() == actual.getGroupMode()
                && expected.getStringGroupMode().equals(actual.getStringGroupMode());
    }

    @Override
    protected void setUp() {
        super.setUp();
        mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);
    }

    public void testGetMediaHubDescriptorsCompassM1() {
        final UsbDeviceProto jeepCompassM1Hub = DefaultUsbDevices.JEEP_COMPASS_M1_HUB.getDevice();
        final MediaHubDescriptor desc1 =
                new MediaHubDescriptor("\\d+-1.3$", USB1, FRONT, NORMAL, 0x2996, 0x014e, 3);
        final MediaHubDescriptor desc2 =
                new MediaHubDescriptor("\\d+-1.4$", USB1, FRONT, NORMAL, 0x2996, 0x014e, 4);

        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x56);
        attachUsbDevice(jeepCompassM1Hub);

        List<MediaHubDescriptor> result = getCmsBinder().getMediaHubDescriptors();
        assertEquals(3, result.size());
        assertTrue(isEquals(desc1, result.get(1)));
        assertTrue(isEquals(desc2, result.get(2)));
    }

    public void testGetMediaHubDescriptorsRenegade() {
        final UsbDeviceProto jeepRenegadeHub = DefaultUsbDevices.JEEP_RENEGADE_HUB_CARPLAY.getDevice();
        final MediaHubDescriptor desc1 =
                new MediaHubDescriptor("\\d+-1.3$", USB1, FRONT, NORMAL, 0x2996, 0x0117, 3);
        final MediaHubDescriptor desc2 =
                new MediaHubDescriptor("\\d+-1.2$", USB2, REAR, NORMAL, 0x2996, 0x0117, 2);
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x58);
        attachUsbDevice(jeepRenegadeHub);

        List<MediaHubDescriptor> result = getCmsBinder().getMediaHubDescriptors();
        assertEquals(3, result.size());
        assertTrue(isEquals(desc1, result.get(1)));
        assertTrue(isEquals(desc2, result.get(2)));
    }

    public void testGetMediaHubDescriptorsGrandCherokee() {
        final UsbDeviceProto jeepGrandCherokeeHub = DefaultUsbDevices.JEEP_GRAND_CHEROKEE_HUB_CARPLAY.getDevice();
        final MediaHubDescriptor desc1 =
                new MediaHubDescriptor("\\d+-1.4$", USB1, FRONT, RESET_WHEN_PROJ_FINISHED, 0x0424,
                        0x4916, 4);
        final MediaHubDescriptor desc2 =
                new MediaHubDescriptor("\\d+-1.2$", USB1, FRONT, RESET_WHEN_PROJ_FINISHED, 0x0424,
                        0x4916, 2);
        final MediaHubDescriptor desc3 =
                new MediaHubDescriptor("\\d+-1.3$", USB2, FRONT, RESET_WHEN_PROJ_FINISHED, 0x0424,
                        0x4916, 3);
        final MediaHubDescriptor desc4 =
                new MediaHubDescriptor("\\d+-1.1$", USB2, FRONT, RESET_WHEN_PROJ_FINISHED, 0x0424,
                        0x4916, 1);
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x65);
        attachUsbDevice(jeepGrandCherokeeHub);

        List<MediaHubDescriptor> result = getCmsBinder().getMediaHubDescriptors();
        assertEquals(5, result.size());
        assertTrue(isEquals(desc1, result.get(1)));
        assertTrue(isEquals(desc2, result.get(2)));
        assertTrue(isEquals(desc3, result.get(3)));
        assertTrue(isEquals(desc4, result.get(4)));
    }

    public void testGetMediaHubDescriptorsRAM_1500_25DT() {
        final UsbDeviceProto RAM1500_25DT_Hub = DefaultUsbDevices.RAM_1500_25DT_HUB.getDevice();
        final MediaHubDescriptor desc1 =
                new MediaHubDescriptor("\\d+-1.4$", USB1, FRONT, RESET_WHEN_PROJ_FINISHED, 0x0424,
                        0x4916, 4);
        final MediaHubDescriptor desc2 =
                new MediaHubDescriptor("\\d+-1.2$", USB1, FRONT, RESET_WHEN_PROJ_FINISHED, 0x0424,
                        0x4916, 2);
        final MediaHubDescriptor desc3 =
                new MediaHubDescriptor("\\d+-1.3$", USB2, FRONT, RESET_WHEN_PROJ_FINISHED, 0x0424,
                        0x4916, 3);
        final MediaHubDescriptor desc4 =
                new MediaHubDescriptor("\\d+-1.1$", USB2, FRONT, RESET_WHEN_PROJ_FINISHED, 0x0424,
                        0x4916, 1);
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x65);
        attachUsbDevice(RAM1500_25DT_Hub);

        List<MediaHubDescriptor> result = getCmsBinder().getMediaHubDescriptors();
        assertEquals(5, result.size());
        assertTrue(isEquals(desc1, result.get(1)));
        assertTrue(isEquals(desc2, result.get(2)));
        assertTrue(isEquals(desc3, result.get(3)));
        assertTrue(isEquals(desc4, result.get(4)));
    }

    public void testGetMediaHubDescriptorsFoat500() {
        final UsbDeviceProto fiat500BevHub = DefaultUsbDevices.FIAT_500_BEV_HUB.getDevice();
        final MediaHubDescriptor desc1 =
                new MediaHubDescriptor("\\d+-1\\.1$", USB1, FRONT, NORMAL, 0x0424, 0x4912, 1);
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x69);
        attachUsbDevice(fiat500BevHub);

        List<MediaHubDescriptor> result = getCmsBinder().getMediaHubDescriptors();
        assertEquals(2, result.size());
        assertTrue(isEquals(desc1, result.get(1)));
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
