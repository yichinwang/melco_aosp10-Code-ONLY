package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfoDbHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @brief This class is for JUNIT testcases of DeviceManagerDbEventHandler
 *
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({BluetoothAdapter.class, GlobalConstants.class})
public class DeviceManagerDbEventHandlerTest {

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;
    /**
     * Instance of  Message
     */
    @Mock
    Message mMessage;

    /**
     * Instance of DeviceInfoDbHandler
     */
    @Mock
    DeviceInfoDbHandler mDeviceInfoDbHandler1;

    /**
     * Instance of DeviceInfoDbHandler collection
     */
    @Mock
    WeakReference<DeviceInfoDbHandler> mDeviceInfoDbHandler = new WeakReference<>(mDeviceInfoDbHandler1);


    /**
     * Instance of DeviceManagerDbEventHandler
     */
    @InjectMocks
    DeviceManagerDbEventHandler deviceManagerDbEventHandler;

    /**
     * @brief This method will run to
     *         initialise the member variables berfore running test
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
       // PowerMockito.mockStatic(LogUtility.class);
       // PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);

        deviceManagerDbEventHandler = mock(DeviceManagerDbEventHandler.class);
        deviceManagerDbEventHandler = new DeviceManagerDbEventHandler(mDeviceInfoDbHandler1);

        Field field = DeviceManagerCallBackEventHandler.class.getDeclaredField("mDmsInterfaceImpl");
        field.setAccessible(true);
        DeviceManagerServiceImpl dmsInterfaceImpl = Mockito.mock(DeviceManagerServiceImpl.class);

       // field.set(deviceManagerDbEventHandler, new WeakReference<>(dmsInterfaceImpl));

    }

    /**
     * @brief Test case for HandleMessage() with device info
     */
    @Test
    public void test_handleMessage() throws Exception {
        deviceManagerDbEventHandler=new DeviceManagerDbEventHandler(mDeviceInfoDbHandler1);
        Message msg=new Message();
        msg.what=7;
        deviceManagerDbEventHandler.handleMessage(msg);
    }

    /**
     * @brief Test case for HandleDefaultMessage() with device info
     */
    @Test
    public void test_handleMessage_default() throws Exception {
        deviceManagerDbEventHandler=new DeviceManagerDbEventHandler(mDeviceInfoDbHandler1);
        Message msg=new Message();
        msg.what=0;
        deviceManagerDbEventHandler.handleMessage(msg);
    }

    /**
     * @brief Test case for HandleMessage() with parameter NULL
     */
    @Test
    public void test_handleMessage_deviceInfoNull() throws Exception {
        deviceManagerDbEventHandler=new DeviceManagerDbEventHandler(null);
        deviceManagerDbEventHandler.handleMessage(null);
    }
}

