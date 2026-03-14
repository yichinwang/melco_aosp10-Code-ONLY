package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Location.FRONT;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Usb.USB1;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbManagerImpl.LINUX_USB_DEVICE_PATH;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbManagerImpl.USB_HUB_DEVICE_PATH;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.GroupMode;

import junit.framework.TestCase;

import java.util.Collections;

public class SysfsAdapterTest extends TestCase {

    ICmsContext.ICmsProperties properties = new CmsContext().getProperties();
    SysfsAdapter adapter = new SysfsAdapter(properties, () ->
            Collections.singletonList(new InternalMHDescriptor(VehicleLine.FIAT_500BEV,
                    "",
                    new MediaHubDescriptor("",
                            USB1,
                            FRONT,
                            GroupMode.NORMAL,
                            1111,
                            2222,
                            1))));

    public void testGetUsbConnectedDevicesLinux() {
        String devFs = BaseLogCompareTest.class.getResource("/FakeDevBusUsb").getPath();
        String sysFs = BaseLogCompareTest.class.getResource("/FakeSysBusUsbDevices").getPath();

        properties.setProperty(USB_HUB_DEVICE_PATH, devFs);
        properties.setProperty(LINUX_USB_DEVICE_PATH, sysFs);

        assertTrue(adapter.getUsbConnectedDevicesLinux().size() > 0);
    }

    public void testGetUsbBusToDevicesWithNullDevicePath() {
        String devFs = BaseLogCompareTest.class.getResource("/FakeDevBusUsb").getPath();

        properties.setProperty(USB_HUB_DEVICE_PATH, devFs);
        properties.setProperty(LINUX_USB_DEVICE_PATH, "");

        assertEquals(0, adapter.getUsbConnectedDevicesLinux().size());
    }
}
