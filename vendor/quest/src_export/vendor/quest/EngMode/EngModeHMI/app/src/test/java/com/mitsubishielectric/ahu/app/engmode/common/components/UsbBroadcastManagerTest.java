/**
 * @file UsbBroadcastManager.java
 * @brief Test class for UsbBroadcastManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anagha PV
 * */
package com.mitsubishielectric.ahu.app.engmode.common.components;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.os.RemoteException;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.data.navinfo.NavInfoManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeDetailModel;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListModel;
import com.mitsubishielectric.ahu.app.engmode.external.ExternalInputKeyServiceInterfaceManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Iterator;

/**
 * @brief Junit test class for the UsbBroadcastManager .
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({UsbBroadcastManager.class,FragmentActivity.class})
public class UsbBroadcastManagerTest {

    /**
     * Variable to store instance of UsbBroadcastManager .
     */
    @InjectMocks
    UsbBroadcastManager mUsbBroadcastManager;

    /**
     * Variable to store instance of EngModeDetailModel .
     */
    EngModeDetailModel mEngModeDetailModel;

    /**
     * Variable to store instance of EngModeListModel .
     */
    EngModeListModel mEngModeListModel;

    /**
     * Variable to store instance of FragmentActivity .
     */
    @Mock
    FragmentActivity mContext;

    /**
     * Variable to store instance of UsbManager .
     */
    @Mock
    UsbManager usbManager;

    /**
     * Variable to store instance of Intent .
     */
    @Mock
    Intent intent;

    /**
     * Variable to store instance of Context .
     */
    Context context;

    /**
     * Variable to store instance of UsbReceiver .
     */
    Object mUsbReceiverObject;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        mUsbReceiverObject = setField("mUsbReceiver");

    }

    /**
     * @brief Private Method used to initialize
     */
    private Object setField(String fieldName) throws Exception {
        Field privateField = mUsbBroadcastManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(mUsbBroadcastManager);
    }

    /**
     * @brief Method to check addMainDetailNotifyListener.
     */
    @Test
    public void test_addMainDetailNotifyListener() throws Exception {
        mUsbBroadcastManager.addMainDetailNotifyListener(mEngModeDetailModel);
    }

    /**
     * @brief Method to check addListModelNotifyListener.
     */
    @Test
    public void test_addListModelNotifyListener() throws Exception {
        mUsbBroadcastManager.addListModelNotifyListener(mEngModeListModel);
    }

    /**
     * @brief Method to check registerUsbAttachReceiver.
     */
    @Test
    public void test_registerUsbAttachReceiver() throws Exception {
        mUsbBroadcastManager.registerUsbAttachReceiver(mContext);
    }

    /**
     * @brief Method to check registerUsbDettachReceiver.
     */
    @Test
    public void test_registerUsbDettachReceiver() throws Exception {
        mUsbBroadcastManager.registerUsbDettachReceiver(mContext);
    }

    /**
     * @brief Method to check unRegisterReceiver.
     */
    @Test
    public void test_unRegisterReceiver() throws Exception {
        mUsbBroadcastManager.unRegisterReceiver(mContext);
        Mockito.doThrow(IllegalArgumentException.class).when(mContext).unregisterReceiver(any(BroadcastReceiver.class));
        mUsbBroadcastManager.unRegisterReceiver(mContext);
    }

    /**
     * @brief Method to check getUsbDeviceInfo.
     */
    @Test
    public void test_getUsbDeviceInfo() throws Exception {
        when(mContext.getSystemServiceName(UsbManager.class)).thenReturn("usbManager");
        when(mContext.getSystemService(UsbManager.class)).thenReturn(usbManager);
        UsbDevice device = mock(UsbDevice.class);
        HashMap<String, UsbDevice>  hashMap= new HashMap<>();
        hashMap.put("1",device);
        hashMap.put("2",device);
        when(usbManager.getDeviceList()).thenReturn(hashMap);
        mUsbBroadcastManager.getUsbDeviceInfo(mContext);
        mUsbBroadcastManager.getUsbDeviceInfo(mContext);
    }

    /**
     * @brief Method to check getUsbDeviceInfo.
     */
    @Test
    public void test_getUsbDeviceInfo_else() throws Exception {
        when(mContext.getSystemService(UsbManager.class)).thenReturn(null);
        mUsbBroadcastManager.getUsbDeviceInfo(mContext);
    }

    /**
     * @brief Method to check getUsbDeviceInfo.
     */
    @Test
    public void test_getUsbDeviceInfo_null() throws Exception {
        when(mContext.getSystemServiceName(UsbManager.class)).thenReturn("usbManager");
        when(mContext.getSystemService(UsbManager.class)).thenReturn(null);
        when(usbManager.getDeviceList()).thenReturn(null);
        mUsbBroadcastManager.getUsbDeviceInfo(mContext);
    }


    /**
     * @brief Method to check isUsbAvailable.
     */
    @Test
    public void test_isUsbAvailable() throws Exception {
        when(mContext.getSystemServiceName(UsbManager.class)).thenReturn("usbManager");
        when(mContext.getSystemService(UsbManager.class)).thenReturn(usbManager);
        UsbDevice device = mock(UsbDevice.class);
        UsbInterface usbInterface = mock(UsbInterface.class);
        when(device.getInterface(0)).thenReturn(usbInterface);
        when(usbInterface.getInterfaceClass()).thenReturn(UsbConstants.USB_CLASS_MASS_STORAGE);
        when(usbInterface.getInterfaceSubclass()).thenReturn(EngModeHmiConstants.USB_INTERFACE_SUBCLASS);
        when(usbInterface.getInterfaceProtocol()).thenReturn(EngModeHmiConstants.USB_INTERFACE_PROTOCOL);
        HashMap<String, UsbDevice>  hashMap= new HashMap<>();
        hashMap.put("1",device);
        when(usbManager.getDeviceList()).thenReturn(hashMap);
        mUsbBroadcastManager.isUsbAvailable(mContext);
    }

    /**
     * @brief Method to check onReceive.
     */
    @Test
    public void test_onReceive() throws Exception {
        when(intent.getAction()).thenReturn("android.hardware.usb.action.USB_DEVICE_DETACHED");
        Whitebox.setInternalState(mUsbBroadcastManager,"mEngModeDetailModel",mEngModeDetailModel);
        Whitebox.invokeMethod(mUsbReceiverObject, "onReceive", context, intent);
    }

    /**
     * @brief Method to check onReceive.
     */
    @Test
    public void test_onReceive_else() throws Exception {
        when(intent.getAction()).thenReturn("android.hardware.usb.action.USB_DEVICE_ATTACHED");
        Whitebox.invokeMethod(mUsbReceiverObject, "onReceive", context, intent);
    }

}