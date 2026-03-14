/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import android.bluetooth.BluetoothDevice;

import com.mitsubishielectric.ahu.efw.cms.representation.android.BluetoothAdapterRepr;
import com.mitsubishielectric.ahu.efw.lib.cms.BtHfpDevice;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class REF_17893_GetAvailableBluetoothDevices extends BaseOnAppStartIntegrationTest {

    private static final String ADDRESS = "00:11:22:AA:BB:CC";

    private ConnectionManagementServiceImpl cmsBinder;
    private BluetoothAdapterRepr bluetoothAdapterRepr;
    private List<BtHfpDevice> availableDevices;

    @Override
    protected void setUp() {
        super.setUp();
        cmsBinder = getCmsBinder();
        bluetoothAdapterRepr = getBluetoothAdapterRepr();
        availableDevices = new ArrayList<>();
    }

    public void testGetEmptyListOfAvailableBtDevices() {
        availableDevices.addAll(cmsBinder.getAvailableBluetoothDevices());
        assertTrue(availableDevices.isEmpty());
    }

    public void testGetSingleBtAvailableDevice() {
        availableDevices.addAll(cmsBinder.getAvailableBluetoothDevices());
        assertTrue(availableDevices.isEmpty());
        assertTrue(bluetoothAdapterRepr.bondDevice(ADDRESS));
        availableDevices.addAll(cmsBinder.getAvailableBluetoothDevices());
        assertEquals(1, availableDevices.size());
    }

    public void testAddRemoveCheckAvailableBtDevices() {
        availableDevices.addAll(cmsBinder.getAvailableBluetoothDevices());
        assertTrue(availableDevices.isEmpty());
        assertTrue(bluetoothAdapterRepr.bondDevice(ADDRESS));
        availableDevices.addAll(cmsBinder.getAvailableBluetoothDevices());
        assertFalse(availableDevices.isEmpty());
        bluetoothAdapterRepr.getBondedDevices().forEach(BluetoothDevice::removeBond);
        availableDevices.clear();
        availableDevices.addAll(getCmsBinder().getAvailableBluetoothDevices());
        assertTrue(availableDevices.isEmpty());
    }

    public void testCheckRandomCountOfBtDevices() {
        availableDevices.addAll(cmsBinder.getAvailableBluetoothDevices());
        assertTrue(availableDevices.isEmpty());
        int count = new Random().nextInt(100);
        for (int i = 0; i < count; i++) {
            assertTrue(bluetoothAdapterRepr.bondDevice(ADDRESS + "_" + i));
        }
        availableDevices.addAll(cmsBinder.getAvailableBluetoothDevices());
        assertEquals(count, availableDevices.size());
    }

    public void testCheckEqualsOfAddedAndAvailableBtDevice() {
        availableDevices.addAll(cmsBinder.getAvailableBluetoothDevices());
        assertTrue(availableDevices.isEmpty());
        assertTrue(bluetoothAdapterRepr.bondDevice(ADDRESS));
        availableDevices.addAll(cmsBinder.getAvailableBluetoothDevices());
        assertFalse(availableDevices.isEmpty());

        bluetoothAdapterRepr.getBondedDevices().forEach(bluetoothDevice -> {
            assertSame(ADDRESS, bluetoothDevice.getAddress());
        });
    }
}
