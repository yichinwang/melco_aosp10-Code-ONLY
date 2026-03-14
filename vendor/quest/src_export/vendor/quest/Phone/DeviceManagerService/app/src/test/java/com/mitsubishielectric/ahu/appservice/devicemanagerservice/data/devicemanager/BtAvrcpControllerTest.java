/**
 * @file        BtAvrcpControllerTest.java
 * @brief       This file is for JUNIT test cases of BtAvrcpController
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothAvrcpController;
import android.bluetooth.BluetoothDevice;
import android.os.IBinder;
import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IAvrcpController;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/*
 *@brief  This class is for JUNIT test cases of  BtAvrcpController.
 */
@RunWith(RobolectricTestRunner.class)
public class BtAvrcpControllerTest {

    /**
     * Instance of Object
     */
    @Mock
    Object mObject;

    /**
     * Instance of BtAvrcpController
     */
    @Mock
    private BtAvrcpController btAvrcpController;

    /**
     * Instance of BluetoothAvrcpController
     */
    @Mock
    private BluetoothAvrcpController mAvrcpController;

    /**
     * @brief This method will run to
     *         initialise the member variables before running test
     */
    @Before
    public void setUp() throws Exception {
        btAvrcpController = new BtAvrcpController(mObject);
    }

    /**
     * @brief Method to test sendPassThroughCmd().
     */
    @Test
    public void test_sendPassThroughCmd() throws Exception {
        BluetoothDevice a2dpDevice = mock(BluetoothDevice.class);
      //  btAvrcpController.sendPassThroughCmd(a2dpDevice, anyInt(), anyInt());
    }

    /**
     * @brief Method to test getChildren().
     */
    @Test
    public void test_getChildren() throws Exception {
        BluetoothDevice a2dpDevice = mock(BluetoothDevice.class);
        btAvrcpController.getChildren(a2dpDevice, "category", 12,4);
    }

    /**
     * @brief Method to test fetchAttrAndPlayIte().
     */
    @Test
    public void test_fetchAttrAndPlayIte() throws Exception {
        BluetoothDevice a2dpDevice = mock(BluetoothDevice.class);
        btAvrcpController.fetchAttrAndPlayItem(a2dpDevice, "itemId");
    }

    /**
     * @brief Method to test onTransact().
     */
    @Test
    public void test_onTransact() throws Exception {
        Parcel data = mock(Parcel.class);
        Parcel reply = mock(Parcel.class);
        boolean result = btAvrcpController.onTransact(12, data, reply, 33);
        Assert.assertEquals(false, result);
    }
}

