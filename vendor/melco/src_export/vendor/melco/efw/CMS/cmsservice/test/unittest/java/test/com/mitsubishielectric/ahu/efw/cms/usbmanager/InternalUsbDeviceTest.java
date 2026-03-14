package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import com.mitsubishielectric.ahu.efw.cms.usbmanager.InternalMHDescriptor;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.InternalUsbDevice;

import junit.framework.TestCase;

import java.util.ArrayList;
import java.util.List;

public class InternalUsbDeviceTest extends TestCase {

    public void testSetPorts() {
        String testResult = "UsbDev[sn: null, pid: null, bus: -1, dev: -1, prt: -1]";
        List<InternalMHDescriptor> mhDescriptors = new ArrayList<>();

        InternalUsbDevice internalUsbDevice = new InternalUsbDevice("", mhDescriptors);
        assertEquals(testResult, internalUsbDevice.toString());
        assertEquals(-1, internalUsbDevice.getPortnum());
    }
}
