/**
 * @file        BluetoothReflectionsHandlerTest.java
 * @brief       This file is for JUNIT testcases of BluetoothReflectionsHandler
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothDevice;
import android.content.Context;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.A2dpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.AvrcpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceListManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.HfpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IConnectionServiceManagerCallbacks;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IDeviceConnectionStatus;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IDeviceListCallbacks;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IPersonalAccountCallbacks;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IProfileConnectionStatus;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.MapConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PbapConnectionManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.PrivateKey;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.notNull;
import static org.mockito.Mockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.constructors;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


/**
 * @brief This class is for JUNIT testcases of BluetoothReflectionsHandler
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({ LogUtility.class,ConnectionPolicyManager.class,BluetoothReflectionsHandler.class})
public class BluetoothReflectionsHandlerTest {
    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance of BluetoothReflectionsHandler
     */
    @Mock
    private Context mContext;
    /**
     * Instance of BluetoothReflectionsHandler
     */
    @Mock
    private EventProducer eventProducer;

    /**
     * Instance of DeviceListManager
     */
    @Mock
    private DeviceListManager mDeviceListManager;

    /**
     * Instance of PbapConnectionManager
     */
    @Mock
    PbapConnectionManager mPbapConnectionManager;

    /**
     * Instance of mHfpConnectionManager
     */
    @Mock
    HfpConnectionManager mHfpConnectionManager;

    /**
     * Instance of mMapConnectionManager
     */
    MapConnectionManager mMapConnectionManager;

    /**
     * Instance of A2dpConnectionManager
     */
    @Mock
    A2dpConnectionManager mA2dpConnectionManager;

    /**
     * Instance of AvrcpConnectionManager
     */
    @Mock
    AvrcpConnectionManager mAvrcpConnectionManager;

    /**
     * Instance of BluetoothDevice
     */
    @Mock
    BluetoothDevice mBluetoothDevice;

    /**
     * Instance of BluetoothReflectionsHandler
     */
    private BluetoothReflectionsHandler mBluetoothReflectionsHandler;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Instance of DeviceManagerData
     */
    private DeviceManagerData mDeviceManagerData;

    /**
     * Instance of ConnectionPolicyManager
     */
    ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * Instance of Method
     */
    private Method method;



    /**
     * @brief This method will run to
     *         initialise the member variables berfore running test
     */
    @Before
    public void setUp() throws Exception{

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        mConnectionPolicyManager = new ConnectionPolicyManager(mContext,eventProducer);
        mBluetoothReflectionsHandler = new BluetoothReflectionsHandler(mConnectionPolicyManager);
    }

    /**
     * @brief Method to test unPairDevice()
     */

    @Test
    public void test_unPairDevice() throws Exception{

        Field field = mBluetoothReflectionsHandler.getClass().getDeclaredField("mConnectionManagerCallbacks");
        field.setAccessible(true);
        field.set(mBluetoothReflectionsHandler,mock(IConnectionServiceManagerCallbacks.class));
        mBluetoothReflectionsHandler.unPairDevice(mock(BluetoothDevice.class));
    }

    /**
     * @brief Method to test enableScanMode()
     */
    @Test
    public void test_enableScanMode() {
        mBluetoothReflectionsHandler.enableScanMode(1);
    }

    /**
     * @brief Method to test cancelBondProcess()
     */
    @Test
    public void test_cancelBondProcess() {
        mBluetoothDevice = mock(BluetoothDevice.class);
        mBluetoothReflectionsHandler.cancelBondProcess(mBluetoothDevice);
    }
}