/**
 * @file        DeviceMangerEventListenerTest.java
 * @brief       This file contains the Junit test cases for DeviceMangerEventListener class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Austin Renitez C
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothProfile;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.Set;

import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_A2DP;
import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_AVRCP;
import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_CAR_LIFE;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief  All the test cases for methods in the DeviceMangerEventListener is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, TextUtils.class, BluetoothAdapter.class})
public class DeviceMangerEventListenerTest {


    /**
     * Member variable for keeping the instance of DeviceMangerEventListener.
     */
    DeviceMangerEventListener mDeviceMangerEventListener;

    /**
     * Member variable for keeping the instance of IBtServiceNotification.
     */
    @Mock
    private IBtServiceNotification mBtServiceNotification;

    /**
     * IDeviceNotifyHMi class instance to manage callbacks
     */
    @Mock
    private IDeviceManagerService mDeviceManagerService;

    /**
     * Member variable for keeping the instance of DeviceConnectionInfo.
     */
    @Mock
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Member variable for keeping the instance of BtServiceManager.
     */
    private BtServiceManager mBtServiceManager;

    /**
     * Member variable for keeping the instance of BtServiceListener.
     */
    private  BtServiceListener mBtServiceListener;


    /**
     * Member variable for keeping the instance of Avrcp device list.
     */
    private final Set<String> mAvrcpDeviceList = new LinkedHashSet<>();

    /**
     * Member variable for keeping the instance of a2dp device list.
     */
    private final Set<String> mA2dpDeviceList = new LinkedHashSet<>();


    /**
     * @brief Method which initialize mocks
     * @throws Exception : Handles Exception
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(TextUtils.class);
        PowerMockito.mockStatic(BluetoothAdapter.class);
        PowerMockito.mockStatic(LogUtility.class);
        when(BluetoothAdapter.getDefaultAdapter())
                .thenReturn(mock(BluetoothAdapter.class));
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mDeviceMangerEventListener = new DeviceMangerEventListener(mBtServiceNotification,mDeviceManagerService);
        mBtServiceManager = mock(BtServiceManager.class);
        Whitebox.setInternalState(mDeviceMangerEventListener, "mBtServiceManager", mBtServiceManager);
    }

    /**
     * @brief Method to test notifyProfileStatusChanged with avrcp connected
     * @throws Exception : Handles Exception
     */
    @Test
    public void notifyProfileStatusChanged_AVRCP_Connected() throws Exception {
        int profileType = PROFILE_AVRCP;
        int profileStatus = BluetoothProfile.STATE_CONNECTED;
        String deviceId = "FE:85:EE:7F:E7:6B";
        DeviceData deviceData = new DeviceData();
        Mockito.when(mDeviceManagerService.getDeviceData(deviceId)).thenReturn(deviceData);
        mDeviceMangerEventListener.notifyProfileStatusChanged(deviceId, profileType, profileStatus);

    }

    /**
     * @brief Method to test notifyProfileStatusChanged with a2dp connected
     * @throws Exception : Handles Exception
     */
    @Test
    public void notifyProfileStatusChanged_A2DP_Connected() throws Exception {
        int profileType = PROFILE_A2DP;
        int profileStatus = BluetoothProfile.STATE_CONNECTED;
        String deviceId = "FE:85:EE:7F:E7:6B";
        DeviceData deviceData = new DeviceData();
        Mockito.when(mDeviceManagerService.getDeviceData(deviceId)).thenReturn(deviceData);
        mDeviceMangerEventListener.notifyProfileStatusChanged(deviceId, profileType, profileStatus);

    }

    /**
     * @brief Method to test notifyProfileStatusChanged with avrcp disconnected
     * @throws Exception : Handles Exception
     */
    @Test
    public void notifyProfileStatusChanged_AVRCP_Disconnected() throws Exception {
        Set<String> avrcpList = new LinkedHashSet<>();
        String deviceId = "FE:85:EE:7F:E7:6B";
        avrcpList.add(deviceId);
        setReflectPrivateField("mAvrcpDeviceList").set(mDeviceMangerEventListener, avrcpList);
        setReflectPrivateField("mBtServiceManager").set(mDeviceMangerEventListener, mBtServiceManager);
        int profileType = PROFILE_AVRCP;
        int profileStatus = BluetoothProfile.STATE_DISCONNECTED;
        Set<String> a2dpDeviceList = new LinkedHashSet<>();
        a2dpDeviceList.add(deviceId);
        setReflectPrivateField("mA2dpDeviceList").set(mDeviceMangerEventListener, a2dpDeviceList);
        DeviceData deviceData = new DeviceData();
        Mockito.when(mDeviceManagerService.getDeviceData(deviceId)).thenReturn(deviceData);
        mDeviceMangerEventListener.notifyProfileStatusChanged(deviceId, profileType, profileStatus);

    }

    /**
     * @brief Method to test notifyProfileStatusChanged with a2dp disconnected
     * @throws Exception : Handles Exception
     */
    @Test
    public void notifyProfileStatusChanged_A2Dp_Disconnected() throws Exception {
        Set<String> avrcpList = new LinkedHashSet<>();
        String deviceId = "FE:85:EE:7F:E7:6B";
        avrcpList.add(deviceId);
        setReflectPrivateField("mAvrcpDeviceList").set(mDeviceMangerEventListener, avrcpList);
        setReflectPrivateField("mBtServiceManager").set(mDeviceMangerEventListener, mBtServiceManager);
        int profileType = PROFILE_A2DP;
        int profileStatus = BluetoothProfile.STATE_DISCONNECTED;
        Set<String> a2dpDeviceList = new LinkedHashSet<>();
        a2dpDeviceList.add(deviceId);
        setReflectPrivateField("mA2dpDeviceList").set(mDeviceMangerEventListener, a2dpDeviceList);
        DeviceData deviceData = new DeviceData();
        Mockito.when(mDeviceManagerService.getDeviceData(deviceId)).thenReturn(deviceData);
        mDeviceMangerEventListener.notifyProfileStatusChanged(deviceId, profileType, profileStatus);
    }

    /**
     * Method test checkForAnotherDeviceConnection.
     */
    @Test
    public void test_checkForAnotherDeviceConnection() throws Exception {
        PowerMockito.when(TextUtils.isEmpty(anyString()))
                        .thenReturn(false);
        Set<String> mA2dpDeviceList = Whitebox.getInternalState(mDeviceMangerEventListener, "mA2dpDeviceList");
        Set<String> mAvrcpDeviceList = Whitebox.getInternalState(mDeviceMangerEventListener, "mAvrcpDeviceList");
        String abc = "abc";
        mA2dpDeviceList.add(abc);
        mAvrcpDeviceList.add(abc);
        Whitebox.invokeMethod(mDeviceMangerEventListener, "checkForAnotherDeviceConnection",
                abc);
        Whitebox.invokeMethod(mDeviceMangerEventListener, "checkForAnotherDeviceConnection",
                abc);
        mAvrcpDeviceList.clear();
        Whitebox.invokeMethod(mDeviceMangerEventListener, "checkForAnotherDeviceConnection",
                abc);
        mA2dpDeviceList.clear();
        Whitebox.invokeMethod(mDeviceMangerEventListener, "checkForAnotherDeviceConnection",
                abc);
        PowerMockito.when(TextUtils.isEmpty(anyString()))
                .thenReturn(true);
        Whitebox.invokeMethod(mDeviceMangerEventListener, "checkForAnotherDeviceConnection",
                abc);
    }

    /**
     * Method test handleDeviceConnection.
     */
    @Test
    public void test_handleDeviceConnection() throws Exception {
        PowerMockito.when(TextUtils.isEmpty(anyString()))
                .thenReturn(false);
        String deviceId = "deviceId";
        Whitebox.invokeMethod(mDeviceMangerEventListener, "handleDeviceConnection",
                deviceId, PROFILE_AVRCP, true);
        PowerMockito.when(TextUtils.isEmpty(anyString()))
                .thenReturn(true);
        Whitebox.invokeMethod(mDeviceMangerEventListener, "handleDeviceConnection",
                deviceId, PROFILE_AVRCP, false);
        Set<String> mA2dpDeviceList = Whitebox.getInternalState(mDeviceMangerEventListener, "mA2dpDeviceList");
        Set<String> mAvrcpDeviceList = Whitebox.getInternalState(mDeviceMangerEventListener, "mAvrcpDeviceList");
        mA2dpDeviceList.add(deviceId);
        mAvrcpDeviceList.add(deviceId);
        PowerMockito.when(TextUtils.isEmpty(anyString()))
                .thenReturn(false);
        when(mDeviceManagerService.getDeviceData(anyString()))
                .thenReturn(mock(DeviceData.class));
        Whitebox.invokeMethod(mDeviceMangerEventListener, "handleDeviceConnection",
                deviceId, PROFILE_AVRCP, false);
    }

    /**
     * Method test notifyProfileStatusChanged.
     */
    @Test
    public void test_notifyProfileStatusChanged() {
        String abc = "abc";
        when(TextUtils.isEmpty(abc)).thenReturn(true);
        mDeviceMangerEventListener.notifyProfileStatusChanged(abc,
                PROFILE_AVRCP, BluetoothProfile.STATE_DISCONNECTED);
        when(TextUtils.isEmpty(abc)).thenReturn(false);
        mDeviceMangerEventListener.notifyProfileStatusChanged(abc,
                PROFILE_AVRCP, BluetoothProfile.STATE_CONNECTING);
        mDeviceMangerEventListener.notifyProfileStatusChanged(abc,
                PROFILE_CAR_LIFE, BluetoothProfile.STATE_CONNECTING);
    }

    /**
     * Method test handleDeviceDisconnection.
     */
    @Test
    public void test_handleDeviceDisconnection() throws Exception {
        when(TextUtils.isEmpty(anyString())).thenReturn(true);
        Whitebox.invokeMethod(mDeviceMangerEventListener, "handleDeviceDisconnection",
                "abc", PROFILE_A2DP);
        Whitebox.invokeMethod(mDeviceMangerEventListener, "handleDeviceDisconnection",
                "abc", PROFILE_A2DP);
        Whitebox.setInternalState(mDeviceMangerEventListener, "mA2dpDeviceList",
                mA2dpDeviceList);
        Whitebox.invokeMethod(mDeviceMangerEventListener, "handleDeviceDisconnection",
                "abc", PROFILE_A2DP);
        Whitebox.setInternalState(mDeviceMangerEventListener, "mAvrcpDeviceList", mAvrcpDeviceList);
        Whitebox.invokeMethod(mDeviceMangerEventListener, "handleDeviceDisconnection",
                "abc", PROFILE_A2DP);
        mA2dpDeviceList.add("x");
        mAvrcpDeviceList.add("x");
        Whitebox.invokeMethod(mDeviceMangerEventListener, "handleDeviceDisconnection",
                "d", -1);
    }

    
    /**
     * @brief Method for reflection of private variable.
     * @param declarable : name of the declared variable
     * @return Field : object of the reflection field
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mDeviceMangerEventListener.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}