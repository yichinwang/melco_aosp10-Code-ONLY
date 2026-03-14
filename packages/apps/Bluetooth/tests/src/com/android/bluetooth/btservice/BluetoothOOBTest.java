package com.android.bluetooth.btservice;

import android.content.Intent;
import android.content.ComponentName;

import android.os.IBinder;
import android.os.RemoteException;

import android.bluetooth.IBluetooth;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;

import android.support.test.runner.AndroidJUnit4;
import android.support.test.rule.ServiceTestRule;
import org.junit.runner.RunWith;
import org.junit.ClassRule;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeoutException;

/**
 * Tests AdapterService's methods related to the out of band (OOB) pairing model.
 */
@RunWith(AndroidJUnit4.class)
public class BluetoothOOBTest {

    private static IBluetooth sBtInterface = null;
    private static BluetoothAdapter sBtAdapter = null;

    private static final String VALID_DEVICE_NAME = "TestDeviceName";
    private static final String VALID_LONG_DEVICE_NAME = "dRzxIYEDDZPcir" +
            "jiCs8R1S76BeGDFHRBNGGoXYEOLYH3YOEmRQkrNq4LtcgYQn3mKpFqEevog" +
            "8PVmpDtcOpAGUBszcispLa6h93Gb6bwiKq8c4zVZ2Ll7dTG9o2MQcxLtii4" +
            "9PHcEoh7BCgZwI7qstRSm87oZs9ca6NfwtNLI4m2Kbz9rdrucLu7umk2nTO" +
            "3qOGBkQ5WaKYTdGx1yfa7vV5aBVTlKhXM8coPhMfOvLbH6d3Pjstr0000"; // 248 characters
    private static final String VALID_MAC_ADDRESS = "F4:F5:D8:00:11:22";
    private static final String VALID_MAC_ADDRESS2 = "F4:F5:D8:00:33:44";
    private static final String VALID_LINK_KEY = "4807164621880213";
    private static final int VALID_LINK_KEY_TYPE = 5;

    @ClassRule
    public static final ServiceTestRule serviceRule = new ServiceTestRule();

    @BeforeClass
    public static void setUp() {
        try {
            // Check if tests can be executed at all:
            sBtAdapter = BluetoothAdapter.getDefaultAdapter();
            assertNotNull("Fail. Bluetooth is not supported", sBtAdapter);

            Intent serviceIntent = new Intent();
            ComponentName serviceName = new ComponentName("com.android.bluetooth",
                    "com.android.bluetooth.btservice.AdapterService");
            serviceIntent.setComponent(serviceName);

            // Bind to AdapterService and grab a reference to its interface:
            IBinder baseInterface = serviceRule.bindService(serviceIntent);
            sBtInterface = IBluetooth.Stub.asInterface(baseInterface);
        } catch(TimeoutException e) {
            fail("Fail. Catched TimeoutException");
        }
    }

    /**
     * Test AdapterService.setBluetoothOobInfo with valid input values:
     */
    @Test
    public void testSetBluetoothOOBInfo_ValidInput() {
        assertNotNull("Fail. Bluetooth is not supported", sBtAdapter);

        try {
            Map<String, String> map = new HashMap<>();
            map.put(VALID_DEVICE_NAME, VALID_MAC_ADDRESS);
            map.put(VALID_LONG_DEVICE_NAME, VALID_MAC_ADDRESS2);

            String message = "AdapterService.setBluetoothOobInfo failed to save " +
                    "valid input data. Device MAC address: " + VALID_MAC_ADDRESS +
                    " Link key: " + VALID_LINK_KEY + " Link key type: " + VALID_LINK_KEY_TYPE +
                    " Device name: ";

            // Pass valid pairing data to BT config:
            assertTrue(message + VALID_DEVICE_NAME, sBtInterface.setBluetoothOobInfo(
                    VALID_DEVICE_NAME, VALID_MAC_ADDRESS, VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertTrue(message + VALID_LONG_DEVICE_NAME, sBtInterface.setBluetoothOobInfo(
                    VALID_LONG_DEVICE_NAME, VALID_MAC_ADDRESS2, VALID_LINK_KEY, VALID_LINK_KEY_TYPE));

            // Retrieve back the data just written and verify its integrity:
            BluetoothDevice[] devices = sBtInterface.getBondedDevices();
            assertTrue("No paired devices retrived after the pairing data has been sent to the " +
                    "BT config via AdapterService.setBluetoothOobInfo. Must be a write error",
                    devices != null && devices.length != 0);

            for (BluetoothDevice device : devices) {
                String deviceName = device.getName();
                if (map.containsKey(deviceName)) {
                    String deviceMacAddress = device.getAddress().toUpperCase();
                    assertEquals(String.format("Retrieved invalid pairing info for %s", deviceName),
                            map.get(deviceName), deviceMacAddress);
                }
            }

        } catch (RemoteException e) {
            fail("Fail. Catched RemoteException");
        }
    }

    /**
     * Test AdapterService.setBluetoothOobInfo with invalid input values:
     */
    @Test
    public void testSetBluetoothOOBInfo_InvalidInput() {
        assertNotNull("Fail. Bluetooth is not supported", sBtAdapter);

        try {
            String inVALID_LONG_DEVICE_NAME = "dRzxIYEDDZPcirjiCs8R1S76BeGDFHRBNGGo" +
                    "XYEOLYH3YOEmRQkrNq4LtcgYQn3mKpFqEevog8PVmpDtcOpAGUBszcispLa" +
                    "6h93Gb6bwiKq8c4zVZ2Ll7dTG9o2MQcxLtii49PHcEoh7BCgZwI7qstRSm8" +
                    "7oZs9ca6NfwtNLI4m2Kbz9rdrucLu7umk2nTO3qOGBkQ5WaKYTdGx1yfa7v" +
                    "V5aBVTlKhXM8coPhMfOvLbH6d3Pjstr00001111"; // 252 characters
            String message = "Failed to handle invalid ";

            // Test the method with an invalid deviceName value:
            assertFalse(message + "(empty) device name",
                    sBtInterface.setBluetoothOobInfo("", VALID_MAC_ADDRESS,
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertFalse(message + "(null) device name",
                    sBtInterface.setBluetoothOobInfo(null, VALID_MAC_ADDRESS,
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertFalse(message + "device name: '   ' (spaces only)",
                    sBtInterface.setBluetoothOobInfo("   ", VALID_MAC_ADDRESS,
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertFalse(message + "device name: " + inVALID_LONG_DEVICE_NAME +
                    " (length must not exceed 248 bytes)",
                    sBtInterface.setBluetoothOobInfo(inVALID_LONG_DEVICE_NAME, VALID_MAC_ADDRESS,
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE)); // BLUETOOTH SPECIFICATION Version 5.0 | Vol 3, Part C

            // Test the method with an invalid deviceMacAddress value:
            assertFalse(message + "device MAC address: '   ' (spaces only)",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, "   ",
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertFalse(message + "(empty) device MAC address",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, "",
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertFalse(message + "(null) device MAC address",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, null,
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertFalse(message + "device MAC address: '00:1a:2b:33:aa:ee'" +
                    " (must not contain lowercase characters)",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, "00:1a:2b:33:aa:ee",
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertFalse(message + "device MAC address: '00:1:22:33:FF:EE'" +
                    " (each octet must be represented as 2 hexadecimal digits)",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, "00:1:22:33:FF:EE",
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertFalse(message + "device MAC address: '00-43-A8-23-10-F0'" +
                    " (octets must be separated by colons) ",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, "00-43-A8-23-10-F0",
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertFalse(message + "device MAC address: '00:43:A8:23'" +
                    " (must consist of 6 octets) ",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, "00:43:A8:23",
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertFalse(message + "device MAC address: '00 : 43 : A8 : 23 : 10 : F0'" +
                    " (must not contain spaces) ",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, "00 : 43 : A8 : 23 : 10 : F0",
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));
            assertFalse(message + "device MAC address: '00:11:22:33:FF: EE'" +
                    " (must not contain spaces) ",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, "00:11:22:33:FF: EE",
                    VALID_LINK_KEY, VALID_LINK_KEY_TYPE));

            // Test the method with an invalid linkKey value:
            assertFalse(message + "link key: '   ' (spaces only)",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, VALID_MAC_ADDRESS,
                    "   ", VALID_LINK_KEY_TYPE));
            assertFalse(message + "(empty) link key",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, VALID_MAC_ADDRESS,
                    "", VALID_LINK_KEY_TYPE));
            assertFalse(message + "(null) link key",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, VALID_MAC_ADDRESS,
                    null, VALID_LINK_KEY_TYPE));
            assertFalse(message + "link key: '48071646218802' (must be 128-bit)",
                    sBtInterface.setBluetoothOobInfo(VALID_DEVICE_NAME, VALID_MAC_ADDRESS,
                    "48071646218802", VALID_LINK_KEY_TYPE)); // BLUETOOTH SPECIFICATION Version 5.0 | Vol 2, Part H

        } catch (RemoteException e) {
            fail("Fail. Catched RemoteException");
        }
    }

};

