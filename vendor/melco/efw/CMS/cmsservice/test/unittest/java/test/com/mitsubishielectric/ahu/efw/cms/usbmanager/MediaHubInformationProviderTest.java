/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_BUSNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_CLASS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_DEVNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDPRODUCT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_LOC;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_SYSFS_ENT;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.content.res.AssetManager;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockDeviceStorage;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortInformation;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import junit.framework.TestCase;

import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;

public class MediaHubInformationProviderTest extends TestCase {

    private ICmsContext mContext = Mockito.mock(ICmsContext.class);
    private DeviceInformationManager mDeviceManager =
            new DeviceInformationManager(new MockDeviceStorage(), mContext);
    private MediaHubDescriptorProvider mMHDescriptorProvider =
            new MediaHubDescriptorProvider(mContext);
    private MediaHubInformationProvider mProvider =
            new MediaHubInformationProvider(mMHDescriptorProvider, mContext);

    public void testInvalidVidHubIsNotExpected() {
        MediaHubInfoResult r = new MediaHubInfoResult(MediaHubInfoResult.DEFAULT_VID_AND_PID,
                MediaHubInfoResult.DEFAULT_VID_AND_PID,
                MediaHubInfoResult.DEFAULT_VID_AND_PID,
                MediaHubInfoResult.DEFAULT_VID_AND_PID,
                Collections.emptyList(),
                MediaHubInfoResult.ErrorCode.IS_NOT_DETECTED);

        assertFalse(r.isExpectedHub());
    }

    public void testWlMediaUnExpLocationHub() {
        mockStream();

        DeviceInformation unknownDevice = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDPRODUCT, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDVENDOR, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_HUBPORTNUM, "0");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_LOC, "UNKNOWN");

        DeviceInformation WlHub = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDPRODUCT, "18710");
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDVENDOR, "1060");
        mDeviceManager.setExtraData(WlHub.getId(), USB_HUBPORTNUM, "1");
        mDeviceManager.setExtraData(WlHub.getId(), USB_LOC, "UNKNOWN");
        mDeviceManager.setExtraData(WlHub.getId(), USB_DEVNUM, "2");
        mDeviceManager.setExtraData(WlHub.getId(), USB_BUSNUM, "3");
        mDeviceManager.setExtraData(WlHub.getId(), USB_SYSFS_ENT, "3-1");
        mDeviceManager.setExtraData(WlHub.getId(), USB_CLASS, "9");
        mDeviceManager.setConnected(WlHub.getId(), CONN_USB, true);

        mockVehicleLineAndModel((byte) 0x65, "");
        mMHDescriptorProvider.setMediaHubId(1060, 18710);
        MediaHubInfoResult mediaHubInformation = mProvider.getMediaHubInformation();
        assertNotNull(mediaHubInformation);
        assertTrue(mediaHubInformation.isExpectedHub());
        assertEquals(mediaHubInformation.getExpectedProductId(), 0x4916);
        assertEquals(mediaHubInformation.getExpectedVendorId(), 0x424);
        assertEquals(mediaHubInformation.getActualProductId(), 0x4916);
        assertEquals(mediaHubInformation.getActualVendorId(), 0x424);
        assertEquals(mediaHubInformation.getErrorCode(), MediaHubInfoResult.ErrorCode.OK);

        assertEquals(mediaHubInformation.getGroups().get(0).getGroupNumber(), 1);
        assertEquals(mediaHubInformation.getGroups().get(1).getGroupNumber(), 2);
        assertEquals(mediaHubInformation.getGroups().get(2).getGroupNumber(), -1);

        assertEquals(mediaHubInformation.getGroups().get(0).getPorts().size(), 2);
        assertEquals(mediaHubInformation.getGroups().get(1).getPorts().size(), 2);
        assertEquals(mediaHubInformation.getGroups().get(2).getPorts().size(), 1);

        MediaHubPortInformation group1port4 = mediaHubInformation.getGroups().
                get(0).getPorts().get(0);
        assertEquals(group1port4.getPortNumber(), 4);
        assertEquals(group1port4.getLocation().ordinal(), 1);
        assertTrue(group1port4.isExpected());
        assertFalse(group1port4.isActual());

        MediaHubPortInformation group2Port3 = mediaHubInformation.getGroups().get(1).
                getPorts().get(0);
        assertEquals(group2Port3.getPortNumber(), 3);
        assertEquals(group2Port3.getLocation().ordinal(), 1);
        assertTrue(group2Port3.isExpected());
        assertTrue(group2Port3.isActual());
    }

    public void testWlMediaExpLocationHub() {
        mockStream();

        DeviceInformation unknownDevice = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDPRODUCT, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDVENDOR, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_HUBPORTNUM, "0");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_LOC, "FRONT");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_DEVNUM, "2");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_BUSNUM, "3");

        DeviceInformation WlHub = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDPRODUCT, "18710");
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDVENDOR, "1060");
        mDeviceManager.setExtraData(WlHub.getId(), USB_HUBPORTNUM, "1");
        mDeviceManager.setExtraData(WlHub.getId(), USB_SYSFS_ENT, "3-1");
        mDeviceManager.setExtraData(WlHub.getId(), USB_CLASS, "9");
        mDeviceManager.setExtraData(WlHub.getId(), USB_LOC, "FRONT");
        mDeviceManager.setConnected(WlHub.getId(), CONN_USB, true);

        mockVehicleLineAndModel((byte) 0x65, "");
        mMHDescriptorProvider.setMediaHubId(1060, 18710);
        MediaHubInfoResult mediaHubInformation = mProvider.getMediaHubInformation();
        assertNotNull(mediaHubInformation);
        assertTrue(mediaHubInformation.isExpectedHub());
        assertEquals(mediaHubInformation.getExpectedProductId(), 18710);
        assertEquals(mediaHubInformation.getExpectedVendorId(), 1060);
        assertEquals(mediaHubInformation.getActualProductId(), 18710);
        assertEquals(mediaHubInformation.getActualVendorId(), 1060);
        assertEquals(mediaHubInformation.getErrorCode(), MediaHubInfoResult.ErrorCode.OK);

        assertEquals(mediaHubInformation.getGroups().get(0).getGroupNumber(), 1);
        assertEquals(mediaHubInformation.getGroups().get(1).getGroupNumber(), 2);

        assertEquals(mediaHubInformation.getGroups().get(0).getPorts().size(), 2);
        assertEquals(mediaHubInformation.getGroups().get(1).getPorts().size(), 2);

        assertEquals(mediaHubInformation.getGroups().get(0).
                getPorts().get(0).getPortNumber(), 4);
        assertEquals(mediaHubInformation.getGroups().get(0).
                getPorts().get(0).getLocation().ordinal(), 1);
        assertTrue(mediaHubInformation.getGroups().
                get(0).getPorts().get(0).isExpected());
        assertFalse(mediaHubInformation.getGroups().
                get(0).getPorts().get(0).isActual());

        assertEquals(mediaHubInformation.getGroups().
                get(1).getPorts().get(1).getPortNumber(), 1);
        assertEquals(mediaHubInformation.getGroups().
                get(1).getPorts().get(1).getLocation().ordinal(), 1);
        assertTrue(mediaHubInformation.getGroups().
                get(1).getPorts().get(1).isExpected());
        assertFalse(mediaHubInformation.getGroups().
                get(1).getPorts().get(1).isActual());
    }

    public void testWlMediaExpLocationHubTwoTimes() {
        mockStream();

        DeviceInformation unknownDevice = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDPRODUCT, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDVENDOR, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_HUBPORTNUM, "0");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_LOC, "FRONT");

        DeviceInformation WlHub = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDPRODUCT, "18710");
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDVENDOR, "1060");
        mDeviceManager.setExtraData(WlHub.getId(), USB_HUBPORTNUM, "1");
        mDeviceManager.setExtraData(WlHub.getId(), USB_SYSFS_ENT, "3-1");
        mDeviceManager.setExtraData(WlHub.getId(), USB_CLASS, "9");
        mDeviceManager.setExtraData(WlHub.getId(), USB_LOC, "FRONT");
        mDeviceManager.setConnected(WlHub.getId(), CONN_USB, true);

        mockVehicleLineAndModel((byte) 0x65, "");
        mMHDescriptorProvider.setMediaHubId(1060, 18710);
        MediaHubInfoResult mediaHubInformation = mProvider.getMediaHubInformation();
        assertNotNull(mediaHubInformation);
        mediaHubInformation = mProvider.getMediaHubInformation();
        assertNotNull(mediaHubInformation);
        assertTrue(mediaHubInformation.isExpectedHub());
        assertEquals(mediaHubInformation.getExpectedProductId(), 0x4916);
        assertEquals(mediaHubInformation.getExpectedVendorId(), 0x424);
        assertEquals(mediaHubInformation.getActualProductId(), 0x4916);
        assertEquals(mediaHubInformation.getActualVendorId(), 0x424);
        assertEquals(mediaHubInformation.getErrorCode(), MediaHubInfoResult.ErrorCode.OK);

        assertEquals(mediaHubInformation.getGroups().get(0).getGroupNumber(), 1);
        assertEquals(mediaHubInformation.getGroups().get(1).getGroupNumber(), 2);

        assertEquals(mediaHubInformation.getGroups().get(0).getPorts().size(), 2);
        assertEquals(mediaHubInformation.getGroups().get(1).getPorts().size(), 2);

        assertEquals(mediaHubInformation.getGroups().
                get(0).getPorts().get(0).getPortNumber(), 4);
        assertEquals(mediaHubInformation.getGroups().
                get(0).getPorts().get(0).getLocation().ordinal(), 1);
        assertTrue(mediaHubInformation.getGroups().
                get(0).getPorts().get(0).isExpected());
        assertFalse(mediaHubInformation.getGroups().
                get(0).getPorts().get(0).isActual());

        assertEquals(mediaHubInformation.getGroups().
                get(1).getPorts().get(1).getPortNumber(), 1);
        assertEquals(mediaHubInformation.getGroups().
                get(1).getPorts().get(1).getLocation().ordinal(), 1);
        assertTrue(mediaHubInformation.getGroups().
                get(1).getPorts().get(1).isExpected());
        assertFalse(mediaHubInformation.getGroups().
                get(1).getPorts().get(1).isActual());
    }

    public void testWithUnknownDevice() {
        mockStream();

        DeviceInformation unknownDevice = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDPRODUCT, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDVENDOR, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_HUBPORTNUM, "0");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_LOC, "FRONT");

        mockVehicleLineAndModel((byte) 0x65, "");
        mMHDescriptorProvider.setMediaHubId(1060, 18710);
        MediaHubInfoResult mediaHubInformation = mProvider.getMediaHubInformation();
        assertNotNull(mediaHubInformation);
        assertEquals(mediaHubInformation.getErrorCode(), MediaHubInfoResult.ErrorCode.IS_NOT_DETECTED);

        assertEquals(mediaHubInformation.getGroups().get(0).getGroupNumber(), 1);
        assertEquals(mediaHubInformation.getGroups().get(1).getGroupNumber(), 2);

        assertEquals(mediaHubInformation.getGroups().get(0).getPorts().size(), 2);
        assertEquals(mediaHubInformation.getGroups().get(1).getPorts().size(), 2);
    }

    public void testMediaHubWithUnknownDevice() {
        mockStream();

        DeviceInformation unknownDevice = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDPRODUCT, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDVENDOR, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_HUBPORTNUM, "0");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_LOC, "FRONT");

        DeviceInformation WlHub = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDPRODUCT, "18710");
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDVENDOR, "1060");
        mDeviceManager.setExtraData(WlHub.getId(), USB_HUBPORTNUM, "1");
        mDeviceManager.setExtraData(WlHub.getId(), USB_LOC, "FRONT");
        mDeviceManager.setConnected(WlHub.getId(), CONN_USB, true);

        MediaHubInfoResult mediaHubInformation = mProvider.getMediaHubInformation();
        assertNotNull(mediaHubInformation);
    }
    public void testWithoutDescriptors() {
        AssetManager am = mock(AssetManager.class);
        doAnswer(i -> am).when(mContext).getAndroidService(eq(AssetManager.class));
        try {
            InputStream mediaHubDescrStream =
                    MediaHubInformationProviderTest.class.getResourceAsStream(
                    "/media-hub-descriptor/incorrect-media-hub-descriptors");
            Mockito.when(am.open(any())).thenReturn(mediaHubDescrStream, mediaHubDescrStream);
        } catch (IOException e) {
            fail("InputStream could nod be mocked");
        }

        DeviceInformation unknownDevice = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDPRODUCT, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_IDVENDOR, "65536");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_HUBPORTNUM, "0");
        mDeviceManager.setExtraData(unknownDevice.getId(), USB_LOC, "FRONT");

        DeviceInformation WlHub = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDPRODUCT, "18710");
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDVENDOR, "1060");
        mDeviceManager.setExtraData(WlHub.getId(), USB_HUBPORTNUM, "1");
        mDeviceManager.setExtraData(WlHub.getId(), USB_LOC, "FRONT");
        mDeviceManager.setConnected(WlHub.getId(), CONN_USB, true);

        MediaHubInfoResult mediaHubInformation = mProvider.getMediaHubInformation();
        assertNotNull(mediaHubInformation);
        assertEquals(MediaHubInfoResult.ErrorCode.IS_NOT_LOADED, mediaHubInformation.getErrorCode());
    }

    public void testMediaHubDescriptorCantBeRead() {
        ICmsdClient cmsdClient = mContext.getLocalService(ICmsdClient.class);
        doAnswer(i -> new byte[]{-1, 0xd, 0xe, 0xd, 0xb, 0xe, 0xa, 0xf})
                .when(cmsdClient)
                .getMhDescriptor(anyString());

        DeviceInformation WlHub = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDPRODUCT, "18710");
        mDeviceManager.setExtraData(WlHub.getId(), USB_IDVENDOR, "1060");
        mDeviceManager.setExtraData(WlHub.getId(), USB_HUBPORTNUM, "1");
        mDeviceManager.setExtraData(WlHub.getId(), USB_SYSFS_ENT, "3-1");
        mDeviceManager.setExtraData(WlHub.getId(), USB_CLASS, "9");
        mDeviceManager.setExtraData(WlHub.getId(), USB_LOC, "FRONT");
        mDeviceManager.setConnected(WlHub.getId(), CONN_USB, true);

        mockVehicleLineAndModel((byte) 0x65, "");
        mMHDescriptorProvider.setMediaHubId(1060, 18710);

        MediaHubInfoResult mediaHubInformation = mProvider.getMediaHubInformation();
        assertNotNull(mediaHubInformation);
        assertEquals(MediaHubInfoResult.ErrorCode.IS_NOT_DETECTED, mediaHubInformation.getErrorCode());
    }

    private void mockStream(){
        AssetManager am = mock(AssetManager.class);
        doAnswer(i -> am).when(mContext).getAndroidService(eq(AssetManager.class));

        try {
            doAnswer(i -> MediaHubInformationProviderTest.class.getResourceAsStream(
                    "/media-hub-descriptor/media-hub-descriptors")).when(am).open(anyString());
        } catch (IOException e) {
            fail("InputStream could nod be mocked");
        }
    }

    private void mockVehicleLineAndModel(byte line, String model) {
        VehicleConfigManager vcm = mock(VehicleConfigManager.class);
        doAnswer(i -> vcm).when(mContext).getMelcoService(eq(VehicleConfigManager.class));
        doAnswer(i -> {
            ((VCByte) i.getArgument(1)).value = line;
            return 0;
        }).when(vcm).getByte(eq("PROXI_VEHICLE_LINE_CONFIGURATION"), any());
        doAnswer(i -> {
            ((VCString) i.getArgument(1)).value = model;
            return 0;
        }).when(vcm).getString(eq("VEHICLE_MODEL"), any());
    }

    @Override
    protected void setUp() throws Exception {
        Mockito.when(mContext.getLocalService(IDeviceInfoManager.class)).thenReturn(mDeviceManager);

        IVehicleInfoProvider vcm = mock(IVehicleInfoProvider.class);
        doAnswer(i -> vcm).when(mContext).getMelcoService(eq(IVehicleInfoProvider.class));
        doAnswer(i -> VehicleLine.JEEP_GRAND_CHEROKEE).when(vcm).getVehicleLine();

        mockStream();

        ICmsdClient cmsdClient = mock(ICmsdClient.class);
        doAnswer(i -> new byte[0]).when(cmsdClient).getMhDescriptor(anyString());
        doAnswer(i -> cmsdClient).when(mContext).getLocalService(eq(ICmsdClient.class));

        doAnswer(i -> new byte[]{9, 9, 0, 5, 0, 0, 0, 6, 0x32, 0x7f})
                .when(cmsdClient)
                .getMhDescriptor(anyString());
    }
}