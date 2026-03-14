package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_BUSNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDPRODUCT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_PORTNUM;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.res.AssetManager;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementServiceImpl;
import com.mitsubishielectric.ahu.efw.cms.FirewallWrapper;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockDeviceStorage;
import com.mitsubishielectric.ahu.efw.cms.mocks.UsbManagerMock;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class UsbManagerImplTest extends BaseLogCompareTest {
    private UsbManagerMock mUsbManager;
    private CmsContext mContext;
    private DeviceInformationManager mDeviceManager;
    private FirewallWrapper mFirewallWrapper;

    public void testGetLastFrontPortDevice() {
        String usbDeviceName = "testName";
        String secondUsbDeviceName = "secondTestName";
        DeviceInformation device = mDeviceManager.createDevice();
        assertNull(mUsbManager.getLastFrontPortDevice());
        UsbDevice usbDevice = Mockito.mock(UsbDevice.class);

        when(usbDevice.getDeviceName()).thenReturn(usbDeviceName);

        mUsbManager.handleUsbAttach(device.getId(), usbDevice);
        mUsbManager.setSwitchModeFlag(device.getId());

        assertEquals(device.getId(), mUsbManager.getLastFrontPortDevice().getDeviceId());
        assertEquals(mUsbManager.getLastFrontPortDevice().getUsbDevice().getDeviceName(),
                usbDeviceName);

        UsbDevice newUsbDevice = Mockito.mock(UsbDevice.class);
        when(newUsbDevice.getDeviceName()).thenReturn(secondUsbDeviceName);
        mUsbManager.handleUsbAttach(device.getId(), newUsbDevice);

        assertEquals(device.getId(), mUsbManager.getLastFrontPortDevice().getDeviceId());
        assertEquals(mUsbManager.getLastFrontPortDevice().getUsbDevice().getDeviceName(),
                secondUsbDeviceName);
    }

    public void testLastFrontPortDevice() {
        UsbDevice device1 = createDevice("123765396974172");
        UsbDevice device2 = createDevice("123765396174172");
        UsbDevice device3 = createDevice("null");

        DeviceInformation di1 = mDeviceManager.createDevice();
        DeviceInformation di2 = mDeviceManager.createDevice();
        DeviceInformation di3 = mDeviceManager.createDevice();

        di1.setConnected(CONN_USB);
        di2.setConnected(CONN_USB);
        di3.setConnected(CONN_USB);

        mockVehicleLineAndModel((byte) 0x65, "");
        mUsbManager.setSwitchModeFlag(di2.getId());

        mUsbManager.handleUsbAttach(di1.getId(), device1);
        mUsbManager.handleUsbAttach(di2.getId(), device2);
        mUsbManager.handleUsbAttach(di3.getId(), device3);

        UsbDescriptor descriptor = mUsbManager.getLastFrontPortDevice();

        assertNotNull(descriptor);
        assertEquals(di2.getId(), descriptor.getDeviceId());
        assertEquals(device2.getSerialNumber(), descriptor.getUsbDevice().getSerialNumber());
        assertEquals(di2.getExtraData(USB_HUBPORTNUM), "" + descriptor.getHubPort());

        mUsbManager.setSwitchModeFlag(di3.getId());
        descriptor = mUsbManager.getLastFrontPortDevice();

        assertEquals(di3.getId(), descriptor.getDeviceId());
        assertEquals(device3.getSerialNumber(), descriptor.getUsbDevice().getSerialNumber());
        assertNull(di3.getExtraData(USB_HUBPORTNUM));
    }

    public void testUpdateUsbDevicesWithClearingPortInformationData() {
        UsbManagerImpl usbManagerImpl = new UsbManagerImpl(mContext);

        DeviceInformation dev1 = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(dev1.getId(), USB_HUBPORTNUM, "" + 3);
        mDeviceManager.setExtraData(dev1.getId(), USB_BUSNUM, "" + 3);
        mDeviceManager.setExtraData(dev1.getId(), USB_PORTNUM, "" + 3);
        mDeviceManager.setExtraData(dev1.getId(), USB_ID, "12345");
        mDeviceManager.setExtraData(dev1.getId(), USB_IDVENDOR, "1111");
        mDeviceManager.setExtraData(dev1.getId(), USB_IDPRODUCT, "1111");

        DeviceInformation dev2 = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(dev2.getId(), USB_HUBPORTNUM, "" + 2);
        mDeviceManager.setExtraData(dev2.getId(), USB_BUSNUM, "" + 2);
        mDeviceManager.setExtraData(dev2.getId(), USB_PORTNUM, "" + 2);
        mDeviceManager.setExtraData(dev2.getId(), USB_ID, "54321");
        mDeviceManager.setExtraData(dev2.getId(), USB_IDVENDOR, "2222");
        mDeviceManager.setExtraData(dev2.getId(), USB_IDPRODUCT, "2222");

        List<InternalUsbDevice> usbDevices = new ArrayList<>();

        InternalUsbDevice usbDevice = mock(InternalUsbDevice.class);
        doReturn("54321").when(usbDevice).getSerialNumber();
        doReturn(2222).when(usbDevice).getVendorId();
        doReturn(2222).when(usbDevice).getProductId();

        usbDevices.add(usbDevice);

        usbManagerImpl.updateUsbDevices(usbDevices, mDeviceManager.getDevices(), d -> true);

        assertNull(dev1.getExtraData(USB_HUBPORTNUM));
        assertNull(dev1.getExtraData(USB_BUSNUM));
        assertNull(dev1.getExtraData(USB_PORTNUM));

        assertEquals("2", dev2.getExtraData(USB_HUBPORTNUM));
        assertEquals("2", dev2.getExtraData(USB_BUSNUM));
        assertEquals("2", dev2.getExtraData(USB_PORTNUM));
    }

    public void testSetMediaHubGroupMode() {
        mockVehicleLineAndModel((byte) 0x65, "");
        List<InternalMHDescriptor> listFirst = mUsbManager.getMediaHubInternalDescriptors();
        int group = Integer.parseInt(listFirst.get(0).getDescriptor().getUsb().getGroup());
        int modeGroup = listFirst.get(0).getDescriptor().getGroupMode();
        if (modeGroup == 0) {
            modeGroup = 1;
        } else {
            modeGroup = 0;
        }
        mUsbManager.setMediaHubGroupMode(group, modeGroup);

        listFirst = mUsbManager.getMediaHubInternalDescriptors();
        assertEquals(modeGroup, Integer.parseInt(listFirst.get(
                0).getDescriptor().getUsb().getGroup()));

    }

    public void testSetMediaHubGroupModeDevInfo() throws IOException {
        DeviceInformationManager devManager = mock(DeviceInformationManager.class);
        UsbManagerMock usbManager = new UsbManagerMock(mContext);

        DeviceInformation dev = mDeviceManager.createDevice();

        VehicleConfigManager vcm = mock(VehicleConfigManager.class);
        doAnswer(i -> vcm).when(mContext).getMelcoService(eq(VehicleConfigManager.class));
        doAnswer(i -> {
            ((VCByte) i.getArgument(1)).value = 0x65;//cherokee
            return 0;
        }).when(vcm).getByte(anyString(), any());

        AssetManager am = mock(AssetManager.class);
        doAnswer(i -> am).when(mContext).getAndroidService(eq(AssetManager.class));
        InputStream mediaHubDescrStream = UsbManagerImplTest
                .class
                .getResourceAsStream("/media-hub-descriptor/media-hub-descriptors");
        doAnswer(i -> mediaHubDescrStream).when(am).open(anyString());

        Mockito.when(devManager.getDevices()).thenReturn(Collections.singletonList(dev));
        usbManager.setMediaHubGroupMode(1, 0);
        assertEquals(null, dev.getExtraData(USB_GROUP_MODE));

        dev.setExtraData(USB_ID, "1");
        dev.setExtraData(USB_GROUP, "0");
        usbManager.setMediaHubGroupMode(1, 0);
        assertEquals(null, dev.getExtraData(USB_GROUP_MODE));

        dev.setExtraData(USB_GROUP, "1");
        Mockito.when(devManager.getDevices()).thenReturn(Collections.singletonList(dev));
        usbManager.setMediaHubGroupMode(1, 0);
        assertEquals("NORMAL", dev.getExtraData(USB_GROUP_MODE));

    }

    public void testGetMediaHubGroupMode() {
        mockVehicleLineAndModel((byte) 0x65, "");
        List<InternalMHDescriptor> listFirst = mUsbManager.getMediaHubInternalDescriptors();
        int group = Integer.parseInt(listFirst.get(0).getDescriptor().getUsb().getGroup());
        int modeGroup = listFirst.get(0).getDescriptor().getGroupMode();
        int modeGroupRes = mUsbManager.getMediaHubGroupMode(group);
        assertEquals(modeGroup, modeGroupRes);
        modeGroupRes = mUsbManager.getMediaHubGroupMode(0);
        assertEquals(modeGroupRes, MediaHubDescriptor.GroupMode.UNKNOWN.getGroupMode());
    }

    public void testOnAppStart() {
        Mockito.doAnswer(i -> mock(UsbManager.class))
                .when(mContext)
                .getAndroidService(eq(UsbManager.class));

        mUsbManager.onAppStart();
        mUsbManager.onAppStart();
        mUsbManager.onAppStart();

        assertEquals(9, mDeviceManager.getDevices().size());

    }

    public void testOnAppStartConnectedDevices() {
        setupByte("PROXI_VEHICLE_LINE_CONFIGURATION", (byte) 0x66);
        setupByte("ME_VEHICLE_LINE_CONFIGURATION", (byte) 0xFF);
        setupString("VEHICLE_MODEL", "");

        String devFs = UsbManagerImplTest.class.getResource("/FakeDevBusUsb").getPath();
        String sysFs = UsbManagerImplTest.class.getResource("/FakeSysBusUsbDevices").getPath();

        mUsbManager = new UsbManagerMock(getContext());
        mUsbManager.setDevFs(devFs);
        mUsbManager.setSysFs(sysFs);

        UsbDevice usbDevice = new UsbDevice("usbDevice", 1, 2, 3, 4, 5,
                "ManufacturerName", "ProductName", "2", "123765346974172");

        HashMap<String, UsbDevice> devices = new HashMap<>();
        devices.put("1", usbDevice);
        UsbManager aospUsbManager = Mockito.mock(UsbManager.class);
        Mockito.when(aospUsbManager.getDeviceList()).thenReturn(devices);
        Mockito.doAnswer(i -> aospUsbManager).when(getContext()).getAndroidService(
                UsbManager.class);

        mUsbManager.onAppStart();

        List<DeviceInformation> all = getDeviceInformationManager().getDevices();
        DeviceInformation mediaHubDevice = all.stream()
                .filter(d -> "3-1".equals(d.getExtraData("USB_SYSFS_ENT"))
                        && "9".equals(d.getExtraData("USB_CLASS")))
                .findFirst().orElse(null);

        DeviceInformation unexpectedDev = all.stream()
                .filter(d -> "3-1.1".equals(d.getExtraData("USB_SYSFS_ENT")))
                .findFirst().orElse(null);

        DeviceInformation rearDevice = all.stream()
                .filter(d -> "3-1.2".equals(d.getExtraData("USB_SYSFS_ENT")))
                .findFirst().orElse(null);

        DeviceInformation frontDevice = all.stream()
                .filter(d -> "3-1.3".equals(d.getExtraData("USB_SYSFS_ENT")))
                .findFirst().orElse(null);

        assertNotNull(mediaHubDevice);
        assertNotNull(unexpectedDev);
        assertNotNull(rearDevice);
        assertNotNull(frontDevice);

        assertEquals("FRONT", mediaHubDevice.getExtraData("USB_LOC"));
        assertEquals("UNKNOWN", unexpectedDev.getExtraData("USB_LOC"));
        assertEquals("REAR", rearDevice.getExtraData("USB_LOC"));
        assertEquals("FRONT", frontDevice.getExtraData("USB_LOC"));
    }

    private static UsbDevice createDevice(String serial) {
        UsbDevice device = Mockito.mock(UsbDevice.class);
        Mockito.doAnswer(i -> serial).when(device).getSerialNumber();
        return device;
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
        super.setUp();

        mContext = Mockito.spy(CmsContext.class);
        mDeviceManager = new DeviceInformationManager(new MockDeviceStorage(), mContext);
        Mockito.doAnswer(i -> mDeviceManager).when(mContext)
                .getLocalService(eq(IDeviceInfoManager.class));

        IConnectionManagementService iService = mock(ConnectionManagementServiceImpl.class);
        doAnswer(i -> iService).when(mContext).getLocalService(IConnectionManagementService.class);
        ICmsdClient cmsdClient = mock(ICmsdClient.class);
        doReturn(new byte[]{9, 9, 0, 5, 0, 0, 0, 6, 0x32, 0x7f})
                .when(cmsdClient)
                .getMhDescriptor(anyString());
        doAnswer(i -> cmsdClient).when(mContext).getLocalService(ICmsdClient.class);
        mUsbManager = new UsbManagerMock(mContext);

        String devFs = UsbManagerImplTest.class.getResource("/FakeDevBusUsb").getPath();
        String sysFs = UsbManagerImplTest.class.getResource("/FakeSysBusUsbDevices").getPath();

        mUsbManager.setDevFs(devFs);
        mUsbManager.setSysFs(sysFs);

        IVehicleInfoProvider vcm = mock(IVehicleInfoProvider.class);
        doAnswer(i -> vcm).when(mContext).getMelcoService(eq(IVehicleInfoProvider.class));
        doAnswer(i -> VehicleLine.JEEP_GRAND_CHEROKEE).when(vcm).getVehicleLine();

        mFirewallWrapper = mock(FirewallWrapper.class);
        doAnswer(i -> mFirewallWrapper).when(mContext).getMelcoService(eq(FirewallWrapper.class));

        AssetManager am = mock(AssetManager.class);
        doAnswer(i -> am).when(mContext).getAndroidService(eq(AssetManager.class));
        InputStream mediaHubDescrStream = UsbManagerImplTest
                .class
                .getResourceAsStream("/media-hub-descriptor/media-hub-descriptors");
        doAnswer(i -> mediaHubDescrStream).when(am).open(anyString());
    }

    public void testGetNcmInterface() {
        assertEquals("0:usb0", mUsbManager.getNcmInterface());
    }
}
