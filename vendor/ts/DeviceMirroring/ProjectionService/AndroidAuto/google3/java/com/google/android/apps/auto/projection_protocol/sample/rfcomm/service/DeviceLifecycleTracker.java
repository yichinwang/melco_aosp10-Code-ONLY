package com.google.android.embedded.projection.service;

import android.bluetooth.BluetoothDevice;
import android.hardware.usb.UsbDevice;
import com.google.common.util.concurrent.ListenableFuture;

/**
 * Enables transport-specific device detection code to notify the UI provider of new devices.
 *
 * These callbacks can occur on any Thread, and any implementation of this interface must implement
 * appropriate synchronization.
 */
public interface DeviceLifecycleTracker {
    /**
     * Called when a RFCOMM connection has been established with <code>device</code>.
     * The device has passed RFCOMM protocol version check and is ready to be used wirelessly.
     * @param device wireless-enabled AAP compatible device
     */
    void onConnectedTo(BluetoothDevice device);

    /**
     * Called when <code>device</code> has been connected, the user has selected Android Auto as the
     * handler, and it has been switched into accessory mode.
     * @param device USB AAP compatible device
     */
    void onConnectedTo(UsbDevice device);

    /**
     * Called when RFCOMM connection with <code>device</code> has been lost.
     * @param device wireless-enabled AAP compatible device
     */
    void onDisconnectedFrom(BluetoothDevice device);

    /**
     * Called when <code>device</code> has been unplugged.
     * @param device USB AAP compatible device
     */
    void onDisconnectedFrom(UsbDevice device);

    /**
     * Launches projection with the given device.
     * @return Future, which completes successfully if projection has been launched
     */
    ListenableFuture<Void> launchProjection(BluetoothDevice device);
}
