/**
 * @file DeviceManagerCallBackEventHandlerTest.java
 * @brief This file is for JUNIT testcases of DeviceManagerCallBackEventHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jaison Peter
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothAdapter;
import android.os.Message;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @brief This class is for JUNIT testcases of DeviceManagerCallBackEventHandler
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, BluetoothAdapter.class, GlobalConstants.class})
public class DeviceManagerCallBackEventHandlerTest {

    /**
     * Instance of  LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of  Message
     */
    @Mock
    Message mMessage;

    /**
     * Instance of WeakReference
     */

    /**
     * Instance of DeviceManagerCallBackEventHandler
     */
    @InjectMocks
    DeviceManagerCallBackEventHandler mDeviceManagerCallBackEventHandler;

    @Mock
    DeviceManagerServiceImpl dmsInterfaceImpl;

    @Mock
    WeakReference<DeviceManagerServiceImpl> mDmsInterfaceImpl = new WeakReference<>(dmsInterfaceImpl) ;


    @Mock
    DeviceManagerServiceImpl deviceManagerService;

    /**
     * @brief This method will run to initialise the member variables before running test
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
//        deviceManagerService = mock(DeviceManagerServiceImpl.class);

        mDeviceManagerCallBackEventHandler = mock(DeviceManagerCallBackEventHandler.class);
        mDeviceManagerCallBackEventHandler = new DeviceManagerCallBackEventHandler(deviceManagerService);



        Field field = DeviceManagerCallBackEventHandler.class.getDeclaredField("mDmsInterfaceImpl");
        field.setAccessible(true);
        DeviceManagerServiceImpl dmsInterfaceImpl = Mockito.mock(DeviceManagerServiceImpl.class);

//        when(mDmsInterfaceImpl.get()).thenReturn(dmsInterfaceImpl);

        field.set(mDeviceManagerCallBackEventHandler, new WeakReference<>(dmsInterfaceImpl));

    }
    
    /**
     * @brief This method will run  HandleMessage
     */
    @Test
    public void test_handleMessage_case() throws Exception {
        Message message = new Message();
        message.what = DeviceServiceConstants.CallbackState.PHONE_BROADCAST_CALLBACK;
        mDeviceManagerCallBackEventHandler.handleMessage(message);
    }

    @Test
    public void test_handleMessage_default() throws Exception {
        Message message = new Message();
        mDeviceManagerCallBackEventHandler.handleMessage(message);
    }


    /**
     * @brief This method will run  HandleMessage with dmsInterfaceImpl null
     */
    @Test
    public void test_handleMessage_dmsInterfaceImplNull() throws Exception {
        mDeviceManagerCallBackEventHandler = new DeviceManagerCallBackEventHandler(null);

        mDeviceManagerCallBackEventHandler.handleMessage(new Message());
    }
}

