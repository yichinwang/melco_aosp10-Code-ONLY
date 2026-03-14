package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.hardware.usb.UsbDevice;


/**
 * Enables transport-specific device detection code to notify the UI provider of new devices.
 * These callbacks can occur on any Thread, and any implementation of this interface must implement
 * appropriate synchronization.
 */
public interface RfCommConnectionListener {
    /**
     * Called when a RFCOMM connection has been established with <code>socket</code>.
     * The device has passed RFCOMM protocol version check and is ready to be used wirelessly.
     *
     * @param bluetoothSocket wireless-enabled AAP compatible socket.
     */
    public void onConnectedTo(BluetoothSocket bluetoothSocket);

    /**
     * Called when <code>device</code> has been connected, the user has selected Android Auto as the
     * handler, and it has been switched into accessory mode.
     *
     * @param device USB AAP compatible device
     */
    public void onConnectedTo(UsbDevice device);

    /**
     * Called when RFCOMM connection with <code>socket</code> has been lost.
     *
     * @param bluetoothSocket wireless-enabled AAP compatible socket
     */
    public void onDisconnectedFrom(BluetoothSocket bluetoothSocket);

    /**
     * Called when <code>device</code> has been unplugged.
     *
     * @param device USB AAP compatible device
     */
    public void onDisconnectedFrom(UsbDevice device);


    /**
     * Launches projection with the given device.
     * Future, which completes successfully if projection has been launched.
     *
     * @param device The remote device.
     */
    public void launchProjection(BluetoothDevice device);

    /**
     * update rfcomm when md reconnect rfcomm.
     *
     * @param bluetoothSocket wireless-enabled AAP compatible socket.
     * @param device The remote device.
     */
    public void updateRfcommSocket(BluetoothDevice device, BluetoothSocket bluetoothSocket);

}