/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DevicePropertyTest {

    @Mock private NetworkDeviceInformation mDevice;

    @Test
    public void testBusTypeMatching() {
        Mockito.when(mDevice.getBusType()).thenReturn("usb");
        Assert.assertFalse(DeviceProperty.BUS_TYPE.compare(mDevice, "pci"));
        Assert.assertTrue(DeviceProperty.BUS_TYPE.compare(mDevice, "usb"));
    }

    @Test
    public void testBusSubTypeMatching() {
        Mockito.when(mDevice.getInterfaceSubType()).thenReturn("ncm");
        Assert.assertFalse(DeviceProperty.DEV_SUBTYPE.compare(mDevice, "ecm"));
        Assert.assertTrue(DeviceProperty.DEV_SUBTYPE.compare(mDevice, "ncm"));
    }

    @Test
    public void testVendorIdMatching() {
        Mockito.when(mDevice.getVendorId()).thenReturn(0x123);
        Assert.assertFalse(DeviceProperty.VEN_ID.compare(mDevice, "0x456"));
        Assert.assertFalse(DeviceProperty.VEN_ID.compare(mDevice, "testString"));
        Assert.assertTrue(DeviceProperty.VEN_ID.compare(mDevice, "0x123"));
    }

    @Test
    public void testProductIdMatching() {
        Mockito.when(mDevice.getDeviceId()).thenReturn(0x123);
        Assert.assertFalse(DeviceProperty.PROD_ID.compare(mDevice, "0x456"));
        Assert.assertTrue(DeviceProperty.PROD_ID.compare(mDevice, "0x123"));
    }

    @Test
    public void testSerialNumberMatching() {
        Mockito.when(mDevice.getSerialNumber()).thenReturn("10203040");
        Assert.assertFalse(DeviceProperty.SERIAL_NUMBER.compare(mDevice, "42"));
        Assert.assertTrue(DeviceProperty.SERIAL_NUMBER.compare(mDevice, "10203040"));
    }

    @Test
    public void testModaliasMatching() {
        Mockito.when(mDevice.getModAlias()).thenReturn("testModalias");
        Assert.assertFalse(DeviceProperty.MODALIAS.compare(mDevice, "randomString"));
        Assert.assertTrue(DeviceProperty.MODALIAS.compare(mDevice, "testModalias"));
    }

    @Test
    public void testBusNumberMatching() {
        Mockito.when(mDevice.getBus()).thenReturn(42);
        Assert.assertFalse(DeviceProperty.BUS_NUMBER.compare(mDevice, "0xFF"));
        Assert.assertTrue(DeviceProperty.BUS_NUMBER.compare(mDevice, "42"));
    }

    @Test
    public void testPortNumberMatching() {
        Mockito.when(mDevice.getPortNumber()).thenReturn(42);
        Assert.assertFalse(DeviceProperty.PORT_NUMBER.compare(mDevice, "0xFF"));
        Assert.assertTrue(DeviceProperty.PORT_NUMBER.compare(mDevice, "42"));
    }

    @Test
    public void testVlanIdMatching() {
        Mockito.when(mDevice.getVlanId()).thenReturn(42);
        Assert.assertFalse(DeviceProperty.VLAN_ID.compare(mDevice, "0xFF"));
        Assert.assertTrue(DeviceProperty.VLAN_ID.compare(mDevice, "42"));
    }

    @Test
    public void testVlanIfnameMatching() {
        Mockito.when(mDevice.getIfname()).thenReturn("eth0.1");
        Assert.assertFalse(DeviceProperty.VLAN_IFNAME.compare(mDevice, "eth3"));
        Assert.assertTrue(DeviceProperty.VLAN_IFNAME.compare(mDevice, "eth0.1"));
    }
}
