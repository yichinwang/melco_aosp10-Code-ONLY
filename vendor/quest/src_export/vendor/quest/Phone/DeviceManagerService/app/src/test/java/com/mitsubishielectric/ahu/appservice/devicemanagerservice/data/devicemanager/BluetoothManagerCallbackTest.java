/**
 * @file        BluetoothManagerCallbackTest.java
 * @brief       This file is for JUNIT test cases of BluetoothManagerCallback
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.IBluetooth;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.*;

/**
 * @brief This class includes JUNIT testcase for BluetoothManagerCallback.
 */
@RunWith(RobolectricTestRunner.class)
public class BluetoothManagerCallbackTest {

    /**
     * Instance of BluetoothManagerCallback.
     */
    @InjectMocks
    BluetoothManagerCallback bluetoothManagerCallback;

    /**
     * @brief This method will run to
     *         initialise the member variables before running test.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief test case for getIBluetooth Method.
     */
    @Test
    public void test_getIBluetooth() throws Exception {
        IBluetooth result = bluetoothManagerCallback.getIBluetooth();
        Assert.assertNull(result);
    }

    /**
     * @brief test case for onBluetoothServiceUp Method.
     */
    @Test
    public void test_onBluetoothServiceUp() throws Exception {
        bluetoothManagerCallback.onBluetoothServiceUp(null);
    }

    /**
     * @brief test case for onBluetoothServiceDown Method.
     */
    @Test
    public void test_onBluetoothServiceDown() throws Exception {
        bluetoothManagerCallback.onBluetoothServiceDown();
    }

    /**
     * @brief test case for onBrEdrDown Method.
     */
    @Test
    public void test_onBrEdrDown() throws Exception {
        bluetoothManagerCallback.onBrEdrDown();
    }
}

