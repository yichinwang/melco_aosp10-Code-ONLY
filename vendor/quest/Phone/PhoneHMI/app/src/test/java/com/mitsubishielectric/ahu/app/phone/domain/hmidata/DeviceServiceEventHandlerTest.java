/**
 * @file      DeviceServiceEventHandlerTest.java
 * @brief     Test class for DeviceServiceEventHandler class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.content.res.Resources;
import android.os.Message;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.*;
/*
 *@brief   This class is for JUNIT testcases of  DeviceServiceEventHandler.
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest(BidiFormatter.class)
@RunWith(RobolectricTestRunner.class)
public class DeviceServiceEventHandlerTest {
    /**
     * Instance of popupServiceModel
     */
    @InjectMocks
    DeviceServiceEventHandler deviceServiceEventHandler;
    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of PhoneCallbackManagerModel
     */
    @Mock
    PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * Instance of PhoneData
     */
    @Mock
    PhoneData mPhoneData;

    /**
     * Instance of DeviceDetailsModel
     */
    @Mock
    DeviceDetailsModel mDeviceDetailsModel;

    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;

    /**
     * variable to store list of Devicedata
     */
    private List<DeviceData> mDeviceDataList = new ArrayList<>();

    /**
     * @brief method used to set all object
     */

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("45788");
        BidiFormatter bidiFormatter=mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap=new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
    }

    /**
     * @brief Test function used to test HandleMessage
     */
    @Test
    public void test_handleMessage() throws Exception {
        deviceServiceEventHandler = new DeviceServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = 4;
        deviceServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief Test case for HandleMessage with parameter NULL
     */
    @Test
    public void test_handleMessageNull() throws Exception {
        deviceServiceEventHandler = new DeviceServiceEventHandler(null);
        Message msg = new Message();
        msg.what = 4;
        deviceServiceEventHandler.handleMessage(null);
    }

    /**
     * @brief   Test function used to test handleMessage with type device data status change
     */
    @Test
    public void test_handleMessageTypeDeviceDataStatusChange() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE;
        deviceServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief   Test function used to test handleMessage with type device data status change
     */
    @Test
    public void test_handleMessageTypeDeviceDataStatusChangeNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(null);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE;
        deviceServiceEventHandler.handleMessage(null);
    }

    /**
     * @brief  Test function used to test handleMessage with type paired device list changed
     */
    @Test
    public void test_handleMessageTypePairedDeviceListChanged() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_PAIRED_DEVICE_LIST_CHANGED;
        deviceServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief   Test function used to test handleMessage with type paired device list changed
     */
    @Test
    public void test_handleMessageTypePairedDeviceListChangedNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(null);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_PAIRED_DEVICE_LIST_CHANGED;
        deviceServiceEventHandler.handleMessage(null);
    }

    /**
     * @brief   Test function used to test handleMessage with type global dnd status
     */
    @Test
    public void test_handleMessageTypeGlobalDndStatus() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS;
        deviceServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief   Test function used to test handleMessage with type global dnd status and context as null
     */
    @Test
    public void test_handleMessageTypeGlobalDndStatusNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(null);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS;
        deviceServiceEventHandler.handleMessage(null);
    }

    /**
     * @brief   Test function used to test handleMessage with type call transfer status
     */
    @Test
    public void test_handleMessageTypeCallTransferStatus() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_CALL_TRANSFER_STATUS;
        deviceServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief   Test function used to test handleMessage with type call transfer status and context as null
     */
    @Test
    public void test_handleMessageTypeCallTransferStatusNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(null);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_CALL_TRANSFER_STATUS;
        deviceServiceEventHandler.handleMessage(null);
    }

    /**
     * @brief  Test function used to test handleMessage with type profile connection status change
     */
    @Test
    public void test_handleMessageTypeProfileConnectionStatusChange() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_PROFILE_CONNECTION_STATUS_CHANGE;
        deviceServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief   Test function used to test handleMessage with type profile connection status change and context as null
     */
    @Test
    public void test_handleMessageTypeProfileConnectionStatusChangeNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(null);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_PROFILE_CONNECTION_STATUS_CHANGE;
        deviceServiceEventHandler.handleMessage(null);
    }

    /**
     * @brief   Test function used to test handleMessage with type download state
     */
    @Test
    public void test_handleMessageTypeDownloadState() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_DOWNLOAD_STATE;
        deviceServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief   Test function used to test handleMessage with type download state and context as null
     */
    @Test
    public void test_handleMessageTypeDownloadStateNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(null);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_DOWNLOAD_STATE;
        deviceServiceEventHandler.handleMessage(null);
    }

    /**
     * @brief   Test function used to test handleMessage with type on app stop status
     */
    @Test
    public void test_handleMessageTypeOnAppStopStatus() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_ON_APP_STOP_STATUS;
        deviceServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief   Test function used to test handleMessage with type on app stop status and context as null
     */
    @Test
    public void test_handleMessageTypeOnAppStopStatusNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(null);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_ON_APP_STOP_STATUS;
        deviceServiceEventHandler.handleMessage(null);
    }

    /**
     * @brief   Test function used to test handleMessage with type siri status
     */
    @Test
    public void test_handleMessageTypeSiriStatus() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_SIRI_STATUS;
        deviceServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief   Test function used to test handleMessage with type siri status and context as null
     */
    @Test
    public void test_handleMessageTypeSiriStatusNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(null);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_SIRI_STATUS;
        deviceServiceEventHandler.handleMessage(null);
    }

    /**
     * @brief Test function used to  test UpdateDataOnProfileConnectionStatusChange
     */
    @Test
    public void test_updateDataOnProfileConnectionStatusChange() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        PhoneData phoneData = new PhoneData();
        int pairStatus = 2;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("12132DDSG");
        phoneData.setPairingDetails(pairStatus, deviceData);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_PROFILE_CONNECTION_STATUS_CHANGED, phoneData);
        Method method = deviceServiceEventHandler.getClass().getDeclaredMethod(
                "updateDataOnProfileConnectionStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(deviceServiceEventHandler, hashMap);

    }

    /**
     * @brief Test function used to  test UpdateDataOnProfileConnectionStatusChange
     */
    @Test
    public void test_updateDataOnProfileConnectionStatusChange_null() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_PROFILE_CONNECTION_STATUS_CHANGED, null);
        Method method = deviceServiceEventHandler.getClass().getDeclaredMethod(
                "updateDataOnProfileConnectionStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(deviceServiceEventHandler, hashMap);
    }
    /**
     * @brief Test function used to  test UpdateTransferStatusChange
     */
    @Test
    public void test_updateTransferStatusChange() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        mDeviceDataList.add(mDeviceData);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        hashMap.put(PhoneHmiConstants.KEY_CALL_TRANSFER_DATA, phoneData);
        Method method = deviceServiceEventHandler.getClass().getDeclaredMethod(
                "updateTransferStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(deviceServiceEventHandler, hashMap);
    }

    /**
     * @brief Test function used to  test UpdateTransferStatusChange
     */
    @Test
    public void test_updateTransferStatusChangeNull() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        mDeviceDataList.add(mDeviceData);
        HashMap hashMap = new HashMap();
        Method method = deviceServiceEventHandler.getClass().getDeclaredMethod(
                "updateTransferStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(deviceServiceEventHandler, hashMap);
    }

    /**
     * @brief Test function used to  test updateDataOnDeviceDataStatusChange
     */
    @Test
    public void test_updateDataOnDeviceDataStatusChange() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap<String, DeviceData> hashMap = new HashMap<>();
        DeviceData deviceData = new DeviceData();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, deviceData);
        Method method = deviceServiceEventHandler.getClass().getDeclaredMethod(
                "updateDataOnDeviceDataStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(deviceServiceEventHandler, hashMap);

    }

    /**
     * @brief Test function used to  test updateDataOnDeviceDataStatusChange
     */
    @Test
    public void test_updateDataOnDeviceDataStatusChangeNull() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap hashMap = new HashMap();
        Method method = deviceServiceEventHandler.getClass().getDeclaredMethod(
                "updateDataOnDeviceDataStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(deviceServiceEventHandler, hashMap);

    }

    /**
     * @brief Test function used to  test updateOnAppStopStatus
     */
    @Test
    public void test_updateOnAppStopStatus() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        boolean siriStatus = false;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_ON_APP_STOP_STATUS, siriStatus);
        Method method = deviceServiceEventHandler.getClass().getDeclaredMethod(
                "updateOnAppStopStatus", HashMap.class);
        method.setAccessible(true);
        method.invoke(deviceServiceEventHandler, hashMap);

    }
    /**
     * @brief Test function used to test updateDownloadState
     */
    @Test
    public void test_updateDownloadStateNull() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap hashMap = new HashMap();
        Method method = deviceServiceEventHandler.getClass().getDeclaredMethod(
                "updateDownloadState", HashMap.class);
        method.setAccessible(true);
        method.invoke(deviceServiceEventHandler, hashMap);

    }
    /**
     * @brief Test function used to test updateDownloadState
     */
    @Test
    public void test_updateDownloadState() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        hashMap.put(PhoneHmiConstants.KEY_DOWNLOAD_STATE, phoneData);
        Method method = deviceServiceEventHandler.getClass().getDeclaredMethod(
                "updateDownloadState", HashMap.class);
        method.setAccessible(true);
        method.invoke(deviceServiceEventHandler, hashMap);

    }
    /**
     * @brief Test function used to test notifySiriStatus
     */
    @Test
    public void test_notifySiriStatus() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        boolean siriStatus = false;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEYSIRI2, siriStatus);
        Method method = deviceServiceEventHandler.getClass().getDeclaredMethod(
                "notifySiriStatus", HashMap.class);
        method.setAccessible(true);
        method.invoke(deviceServiceEventHandler, hashMap);
    }

    /**
     * @brief Test function used to test notifyBondBondedToHmi
     */
    @Test
    public void test_notifyBondBondedToHmi() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        boolean siriStatus = false;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEYSIRI2, siriStatus);
        Method method = deviceServiceEventHandler.getClass().getDeclaredMethod(
                "notifyBondBondedToHmi", HashMap.class);
        method.setAccessible(true);
        method.invoke(deviceServiceEventHandler, hashMap);

    }

    /**
     * @brief   Test function used to test handleMessage with type bond bonded status
     */
    @Test
    public void test_handleMessageTypeBondBondedStatus() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        deviceServiceEventHandler = new DeviceServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_BOND_BONDED_STATUS;
        deviceServiceEventHandler.handleMessage(msg);
    }
}