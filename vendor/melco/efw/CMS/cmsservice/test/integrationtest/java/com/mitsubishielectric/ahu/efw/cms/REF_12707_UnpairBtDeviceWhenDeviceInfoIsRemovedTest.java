/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.RemoveDeviceStatus.ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.RemoveDeviceStatus.REMOVED;

import android.bluetooth.BluetoothDevice;

import com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import java.util.Set;

public class REF_12707_UnpairBtDeviceWhenDeviceInfoIsRemovedTest extends
        BaseOnAppStartIntegrationTest {
    private static final String ADDRESS = "00:11:22:AA:BB:CC";
    @Override
    protected void setUp() {
        super.setUp();
        getBluetoothAdapterRepr().bondDevice(ADDRESS);
    }

    public void testRemoveBond() {
        AddBtDeviceResult addDevResult = getCmsBinder().addBtDevice("testDevice", ADDRESS);
        assertEquals(BT_DEVICE_RESULT_DEVICE_CREATED, addDevResult.getResult());
        assertEquals(REMOVED, getCmsBinder().removeDevice(addDevResult.getDeviceId()));
        assertFalse(isDeviceBonded(ADDRESS));
    }

    public void testRemoveBondNoDeviceInfo() {
        assertEquals(ERROR, getCmsBinder().removeDevice(42));
        assertTrue(isDeviceBonded(ADDRESS));
    }

    public void testRemoveBondNoMacAddress() {
        DeviceInformation devInfo = getCmsBinder().createDevice();
        assertEquals(REMOVED, getCmsBinder().removeDevice(devInfo.getId()));
        assertTrue(isDeviceBonded(ADDRESS));
    }

    public void testRemoveBondInvalidMacAddress() {
        getBluetoothAdapterRepr().bondDevice("notValidMac");
        AddBtDeviceResult addDevResult = getCmsBinder().addBtDevice("testDevice",
                "notValidMac");
        assertEquals(BT_DEVICE_RESULT_DEVICE_CREATED, addDevResult.getResult());
        assertEquals(REMOVED, getCmsBinder().removeDevice(addDevResult.getDeviceId()));
        assertTrue(isDeviceBonded("notValidMac"));
    }

    private boolean isDeviceBonded(String address) {
        Set<BluetoothDevice> devices = getBluetoothAdapterRepr().getBondedDevices();
        return devices.stream().anyMatch(i->address.equals(i.getAddress()));
    }

}
