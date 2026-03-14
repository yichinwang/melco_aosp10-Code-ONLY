/**
 * @file       DeviceConnectionInfoTest.java
 * @brief      This file contains test implementation of DeviceConnectionInfo class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;

/**
 * @brief Test for DeviceConnectionInfo class.
 */
@RunWith(MockitoJUnitRunner.class)
public class DeviceConnectionInfoTest {

    /**
     * Variable to store object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test getDeviceType() with return USB
     */
    @Test
    public void test_getDeviceType_usb() {
        DeviceConnectionInfo deviceConn = new DeviceConnectionInfo(Constants.SourceType.USB1,
                Constants.ConnectionStatus.CONNECTED,Constants.DeviceType.MSC);
        assertEquals(Constants.DeviceType.MSC, deviceConn.getDeviceType());
    }

    /**
     * @brief Method to test getDeviceType() with return BTA
     */
    @Test
    public void test_getDeviceType_bt1() {
        DeviceConnectionInfo deviceConn = new DeviceConnectionInfo(Constants.SourceType.BTA,
                Constants.ConnectionStatus.CONNECTED,Constants.DeviceType.NONE);
        assertEquals(Constants.SourceType.BTA, deviceConn.getSourceType());
    }

    /**
     * @brief Method to test getDeviceType()
     */
    @Test
    public void test_getDeviceType_any_device() {
        DeviceConnectionInfo deviceConn = new DeviceConnectionInfo(Constants.SourceType.NONE,
                Constants.ConnectionStatus.NOT_SUPPORTED,Constants.DeviceType.NONE);
        assertEquals(Constants.DeviceType.NONE, deviceConn.getDeviceType());
    }

    /**
     * @brief Method to test getConnectionStatus() with return USB
     */
    @Test
    public void test_getConnectionStatus_connected_usb() {
        DeviceConnectionInfo deviceConn = new DeviceConnectionInfo(Constants.SourceType.USB1,
                Constants.ConnectionStatus.CONNECTED,Constants.DeviceType.NONE);
        assertEquals(Constants.ConnectionStatus.CONNECTED, deviceConn.getConnectionStatus());
    }

    /**
     * @brief Method to test getConnectionStatus() with return BTA
     */
    @Test
    public void test_getConnectionStatus_connected_bt1() {
        DeviceConnectionInfo deviceConn = new DeviceConnectionInfo(Constants.SourceType.BTA,
                Constants.ConnectionStatus.CONNECTED,Constants.DeviceType.NONE);
        assertEquals(Constants.ConnectionStatus.CONNECTED, deviceConn.getConnectionStatus());
    }

    /**
     * @brief Method to test getConnectionStatus() with return USB disconnected
     */
    @Test
    public void test_getConnectionStatus_disconnected_usb() {
        DeviceConnectionInfo deviceConn = new DeviceConnectionInfo(Constants.SourceType.USB1,
                Constants.ConnectionStatus.DISCONNECTED,Constants.DeviceType.NONE);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED, deviceConn.getConnectionStatus());
    }

    /**
     * @brief Method to test getConnectionStatus() with return BTA disconnected
     */
    @Test
    public void test_getConnectionStatus_disconnected_bt1() {
        DeviceConnectionInfo deviceConn = new DeviceConnectionInfo(Constants.SourceType.BTA,
                Constants.ConnectionStatus.DISCONNECTED,Constants.DeviceType.NONE);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED, deviceConn.getConnectionStatus());
    }

    /**
     * @brief Method to test getConnectionStatus() with return USB not supported
     */
    @Test
    public void test_getConnectionStatus_notsupported_usb() {
        DeviceConnectionInfo deviceConn = new DeviceConnectionInfo(Constants.SourceType.USB1,
                Constants.ConnectionStatus.NOT_SUPPORTED,Constants.DeviceType.NONE);
        assertEquals(Constants.ConnectionStatus.NOT_SUPPORTED, deviceConn.getConnectionStatus());
    }

    /**
     * @brief Method to test getConnectionStatus() with return BTA not supported
     */
    @Test
    public void test_getConnectionStatus_notsupported_bt1() {
        DeviceConnectionInfo deviceConn = new DeviceConnectionInfo(Constants.SourceType.BTA,
                Constants.ConnectionStatus.NOT_SUPPORTED,Constants.DeviceType.NONE);
        assertEquals(Constants.ConnectionStatus.NOT_SUPPORTED, deviceConn.getConnectionStatus());
    }
}
