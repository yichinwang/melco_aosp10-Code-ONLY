/**
 * @file        UsbDeviceListHandlerTest.java
 * @brief       This file contains the Junit test cases for UsbDeviceListHandler class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Iterator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for UsbDeviceListHandler class.
 * All the test cases for methods in the UsbDeviceListHandler is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class UsbDeviceListHandlerTest {

    /**
     * variable of UsbDeviceListHandler
     */
    private UsbDeviceListHandler mUsbDeviceListHandler;

    /**
     * Instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * Instance of UsbManager
     */
    @Mock
    private UsbManager mUsbManager;

    /**
     * variable of UsbDevice
     */
    private HashMap<String, UsbDevice> mDeviceList;

    /**
     * Instance of UsbDevice
     */
    @Mock
    private Iterator<UsbDevice> mDeviceIterator;

    /**
     * @brief Method to test get USB device list.
     */
    @Test
    public void test_getUSBDeviceList() throws Exception {
        UsbDevice usbDevice=mock(UsbDevice.class);
        when(usbDevice.getInterfaceCount()).thenReturn(1);
        UsbInterface usbInterface=mock(UsbInterface.class);
        when(usbDevice.getInterface(0)).thenReturn(usbInterface);
        when(usbInterface.getInterfaceClass()).thenReturn(8);
        mDeviceList=new HashMap<>();
        mDeviceList.put("1",usbDevice);
        when(mContext.getSystemService(Context.USB_SERVICE)).thenReturn(mUsbManager);
        when(mUsbManager.getDeviceList()).thenReturn(mDeviceList);
        assertEquals(mDeviceList, mUsbManager.getDeviceList());
        when(mDeviceIterator.hasNext()).thenReturn(false);
        assertEquals(false, mDeviceIterator.hasNext());
        assertNotNull(mDeviceList.values());
        assertNotNull(UsbDeviceListHandler.getUsbDeviceList(mContext));
    }

    /**
     * @brief Method called when relesing an object
     */
    @After
    public void releaseObj() {
        mUsbDeviceListHandler = null;
    }
}