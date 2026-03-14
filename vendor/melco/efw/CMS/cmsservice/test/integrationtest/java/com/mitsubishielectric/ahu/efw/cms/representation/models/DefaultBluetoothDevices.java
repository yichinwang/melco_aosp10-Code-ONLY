/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.models;

public enum DefaultBluetoothDevices {
    TEST_DEVICE(new BluetoothDevice("test_bt_device", "00:11:22:AA:BB:CC")),
    TEST_DEVICE_1(new BluetoothDevice("test_bt_device_1", "00:11:22:AA:BB:01")),
    TEST_DEVICE_HEADPHONES(new BluetoothDevice("test_headphones", "00:11:22:AA:BB:00"));

    private final BluetoothDevice mBluetoothDevice;

    DefaultBluetoothDevices(BluetoothDevice bluetoothDevice) {
        mBluetoothDevice = bluetoothDevice;
    }

    public BluetoothDevice getBluetoothDevice() {
        return mBluetoothDevice;
    }
}
