package com.mitsubishielectric.ahu.efw.cms;

import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.cms.usbmanager.InternalMHDescriptor;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.InternalUsbDevice;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubDescriptorProvider;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class InternalUsbDeviceTest extends BaseLogCompareTest {

    public void testUsbHubPortFiatToroStrada() {
        List<List<InternalMHDescriptor>> calines = Arrays.asList(
                getSupportedDescriptors(53, 10646, 279),
                getSupportedDescriptors(102, 10646, 279));

        for (List<InternalMHDescriptor> descriptors: calines) {
            checkMediaHub(descriptors, "/sys/bus/usb/devices/3-1.2", 2);
            checkMediaHub(descriptors, "/sys/bus/usb/devices/3-1.3", 3);
            checkMediaHub(descriptors, "/sys/bus/usb/devices/3-1", 0);

            checkNoMediaHub(descriptors, "/sys/bus/usb/devices/3-1.1", 1);
            checkNoMediaHub(descriptors, "/sys/bus/usb/devices/x-1.2", -1);
        }
    }

    public void testUsbHubPortFiat500Bev() {
        List<InternalMHDescriptor> descriptors = getSupportedDescriptors(105, 1060, 18706);

        checkMediaHub(descriptors, "/sys/bus/usb/devices/3-1.1", 1);

        checkNoMediaHub(descriptors, "/sys/bus/usb/devices/2-1.2", 2);
        checkNoMediaHub(descriptors, "/sys/bus/usb/devices/3-1.2", 2);
        checkNoMediaHub(descriptors, "/sys/bus/usb/devices/3-1.5", 5);
    }

    public void testUsbHubPortJeepGrandCherokee() {
        List<InternalMHDescriptor> descriptors = getSupportedDescriptors(101, 1060, 18710);

        checkMediaHub(descriptors, "/sys/bus/usb/devices/3-1.1", 1);
        checkMediaHub(descriptors, "/sys/bus/usb/devices/3-1.2", 2);
        checkMediaHub(descriptors, "/sys/bus/usb/devices/3-1.3", 3);
        checkMediaHub(descriptors, "/sys/bus/usb/devices/3-1.4", 4);
        checkMediaHub(descriptors, "/sys/bus/usb/devices/3-1", 0);

        checkNoMediaHub(descriptors, "/sys/bus/usb/devices/x-1.2", -1);
        checkNoMediaHub(descriptors, "/sys/bus/usb/devices/3-1.5", 5);
    }

    public void testUsbHubPortJeepCompass() {
        List<List<InternalMHDescriptor>> calines = Arrays.asList(
                getSupportedDescriptors(98, 10646, 334),
                getSupportedDescriptors(86, 10646, 334),
                getSupportedDescriptors(93, 10646, 334)
        );
        for (List<InternalMHDescriptor> carlineDescriptors : calines) {
            checkMediaHub(carlineDescriptors, "/sys/bus/usb/devices/3-1.4", 4);
            checkMediaHub(carlineDescriptors, "/sys/bus/usb/devices/3-1.3", 3);
            checkMediaHub(carlineDescriptors, "/sys/bus/usb/devices/3-1", 0);
            checkMediaHub(carlineDescriptors, "/sys/bus/usb/devices/1-1", 0);

            checkNoMediaHub(carlineDescriptors, "/sys/bus/usb/devices/3-1.1", 1);
            checkNoMediaHub(carlineDescriptors, "/sys/bus/usb/devices/3-1.2", 2);
        }
    }

    private void checkNoMediaHub(List<InternalMHDescriptor> toroMediaHubs, String s, int defPort) {
        InternalUsbDevice device;
        MediaHubDescriptor mediaHubDescriptor;
        device = new InternalUsbDevice(s, toroMediaHubs);
        mediaHubDescriptor = device.getMediaHubDescriptor();
        assertNotNull(mediaHubDescriptor);
        checkDefaultMediaHubDescriptor(mediaHubDescriptor, defPort);
    }

    private void checkMediaHub(List<InternalMHDescriptor> toroMediaHubs, String s, int i) {
        InternalUsbDevice device = new InternalUsbDevice(s, toroMediaHubs);
        MediaHubDescriptor mediaHubDescriptor = device.getMediaHubDescriptor();

        assertNotNull(mediaHubDescriptor);
        assertEquals(i, mediaHubDescriptor.getPort());
    }

    public void testUsbHubPortInSysfs() {
        InternalUsbDevice device;
        String path;

        List<InternalMHDescriptor> toroMediaHubs = getSupportedDescriptors(53, 10646, 279);

        path = InternalUsbDevice.class.getResource("/FakeSysBusUsbDevices/3-1.1").getFile();
        device = new InternalUsbDevice(path, toroMediaHubs);
        checkDefaultMediaHubDescriptor(device.getMediaHubDescriptor(), 1);
        assertEquals(1, device.getPortnum());

        path = InternalUsbDevice.class.getResource("/FakeSysBusUsbDevices/3-1.2").getFile();
        device = new InternalUsbDevice(path, toroMediaHubs);
        assertNotNull(device.getMediaHubDescriptor());
        assertEquals(2, device.getMediaHubDescriptor().getPort());
        assertEquals(1, device.getPortnum());

        path = InternalUsbDevice.class.getResource("/FakeSysBusUsbDevices/3-1.3").getFile();
        device = new InternalUsbDevice(path, toroMediaHubs);
        assertNotNull(device.getMediaHubDescriptor());
        assertEquals(3, device.getMediaHubDescriptor().getPort());
        assertEquals(1, device.getPortnum());

        path = InternalUsbDevice.class.getResource("/FakeSysBusUsbDevices/3-1.5").getFile();
        device = new InternalUsbDevice(path, toroMediaHubs);
        checkDefaultMediaHubDescriptor(device.getMediaHubDescriptor(), 5);
    }


    public void testMediaHubDescriptorToMap() throws Exception {
        InternalMHDescriptor descriptor = getDefaultDescriptor();
        List<InternalMHDescriptor> mediaHubDescriptors = Collections.singletonList(descriptor);
        InternalUsbDevice device = new InternalUsbDevice("/sys/bus/usb/devices/3-1",
                mediaHubDescriptors);
        Map<String, String> extraData = device.toMap();
        assertEquals("FRONT", extraData.get(Constants.DeviceInfoKey.USB_LOC));
        assertEquals("1", extraData.get(Constants.DeviceInfoKey.USB_GROUP));
        assertEquals("0", extraData.get(Constants.DeviceInfoKey.USB_HUBPORTNUM));
    }

    public void testMediaHubDescriptorNullPath() throws Exception {
        InternalMHDescriptor descriptor = getDefaultDescriptor();
        assertFalse(descriptor.checkPath(null));
        assertFalse(descriptor.checkPath("xxx"));
        assertFalse(descriptor.checkPath("3-3.1"));
        assertTrue(descriptor.checkPath("3-1"));
    }

    public void testMediaHubDescriptorSerialization() throws Exception {
        // single
        MediaHubDescriptor descriptor = getDefaultDescriptor().getDescriptor();
        Parcel p = new Parcel();
        p.writeParcelable(descriptor, 0);

        MediaHubDescriptor restored = p.readParcelable(MediaHubDescriptor.class.getClassLoader());
        assertEquals(descriptor.getPort(), restored.getPort());
        assertEquals(descriptor.getLocation(), restored.getLocation());
        assertEquals(descriptor.getGroupMode(), restored.getGroupMode());
        assertEquals(descriptor.getUsb(), restored.getUsb());

        // multiple
        MediaHubDescriptor[] descriptors = MediaHubDescriptor.CREATOR.newArray(10);
        assertNotNull(descriptor);
        assertEquals(10, descriptors.length);

        // content version
        assertEquals(0, descriptor.describeContents());
    }

    private void checkDefaultMediaHubDescriptor(MediaHubDescriptor mediaHubDescr, int defPort) {
        assertEquals(defPort, mediaHubDescr.getPort());
        assertEquals(MediaHubDescriptor.Usb.UNKNOWN, mediaHubDescr.getUsb());
        assertEquals(MediaHubDescriptor.Location.UNKNOWN, mediaHubDescr.getLocation());
    }

    private List<InternalMHDescriptor> getSupportedDescriptors(int carline, int vid, int pid) {
        setupVehicleConfig(getContext(), (byte)carline);
        MediaHubDescriptorProvider p = new MediaHubDescriptorProvider(getContext());
        p.setMediaHubId(vid, pid);
        return p.getMediaHubDescriptors();
    }

    private InternalMHDescriptor getDefaultDescriptor() throws Exception {
        return getSupportedDescriptors(-1, -1, -1)
                .stream()
                .findAny()
                .orElse(null);
    }
}
