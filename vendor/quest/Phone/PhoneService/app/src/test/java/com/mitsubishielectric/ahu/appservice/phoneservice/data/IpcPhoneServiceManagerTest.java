/**
 * @file        IpcPhoneServiceManagerTest.java
 * @brief       Test class for IpcPhoneServiceManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ComponentName;
import android.content.Context;
import android.content.res.Resources;
import android.os.IBinder;
import android.os.Message;
import android.telecom.Call;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.DisplayInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Any;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyList;
import static org.mockito.Matchers.anyMap;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.notNull;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Class used to test IpcPhoneServiceManager
 */

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({IpcPhoneServiceManager.class,IpcManager.class,VehicleConfigManager.class,VCByte.class,
        SystemSettingsInterfaceManager.class})
@Config(manifest = Config.NONE)
public class IpcPhoneServiceManagerTest {

    /**
     * Instance of PowerMockRule.
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance of Context class.
     */
    @Mock
    Context mContext;

    /**
     * Instance of VCByte class.
     */
    VCByte mVcByte;

    /**
     * Instance of IpcManager class.
     */

    IpcManager mIpcManager;

    /**
     * Instance of VehicleConfigManager class.
     */
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Instance of SystemSettingsInterfaceManager class.
     */
    SystemSettingsInterfaceManager mSystemSettingsInterfaceManager;

    /**
     * Instance of IpcPhoneServiceManager class.
     */
    @Mock
    IpcPhoneServiceManager sInstance;

    /**
     * Instance of IpcPhoneServiceManager class.
     */
    @InjectMocks
    IpcPhoneServiceManager ipcPhoneServiceManager;

    /**
     * Mock instance of IpcPhoneServiceManager
     */
    IpcPhoneServiceManager ipcPhoneServiceManagerMock;

    /**
     * Instance of CallData class.
     */

    CallData mCallData;

    /**
     * Instance of CallListItem class.
     */
    @Mock
    CallListItem mCallListItem;

    /**
     * Instance of IpcPhoneServiceManager class.
     */

    @Mock
    PhoneServiceManager mPhoneServiceManager;

    /**
     * Implementation of IIpcPhoneServiceNotifications
     */
    @Mock
    IIpcPhoneServiceNotifications mIIpcPhoneServiceNotifications;

    /**
     * Implementation of IIpcPhoneServiceNotifications
     */
    @Mock IIpcPhoneServiceNotifications mIIpcPhoneServiceNotificationsMocked;

    /**
     * Instance of Iipcmanagerserviceinterface.
     */
    @Mock
    Iipcmanagerserviceinterface mIipcmanagerserviceinterface;

    /**
     * Instance of IipcManagerTelematicRequestInterface.
     */
    @Mock
    IipcManagerTelematicRequestInterface mIpcTelematicInterface;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * variable to store list of current calls
     */
    private List<CallData> mCallDataList = new ArrayList<>();

    /**
     * Type of IPC request from PhoneService PhoneInformation
     */
    private static final int IPC_REQUEST_TYPE_PHONE_INFORMATION = 200;

    /**
     * Type of IPC request from PhoneService PhoneStatusInformation
     */
    private static final int IPC_REQUEST_TYPE_PHONE_STATUS_INFORMATION = 201;

    /**
     * Type of IPC request from PhoneService PhoneBrowsingInformation
     */
    private static final int IPC_REQUEST_TYPE_PHONE_BROWSING_INFORMATION = 202;

    /**
     * Kind PhoneRepetition Ipc settings
     */
    private static final int IPC_SETTINGS_KIND_PHONE_REPETITION = 171;

    /**
     * Kind unknown Ipc settings
     */
    private static final int IPC_SETTINGS_KIND_UNKNOWN = 200;

    /**
     * @brief Private Method used to initialize the data members in IpcPhoneServiceManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField( String fieldName, Object value ) throws Exception {
        Field privateField = ipcPhoneServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(ipcPhoneServiceManager, value);

    }

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);

        ipcPhoneServiceManager = IpcPhoneServiceManager.getInstance(mContext,
                mPhoneServiceManager);

        PowerMockito.mockStatic(IpcManager.class);
        mIpcManager = mock(IpcManager.class);
        when(IpcManager.getInstance()).thenReturn(mIpcManager);
        setPrivateField("mIpcManager", mIpcManager);
        mVcByte = mock(VCByte.class);

        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(mVcByte);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        mVehicleConfigManager = mock(VehicleConfigManager.class);
        mSystemSettingsInterfaceManager = mock(SystemSettingsInterfaceManager.class);
        Field mIpcManagerServiceListener = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcManagerServiceListener");
        mIpcManagerServiceListener.setAccessible(true);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        when(SystemSettingsInterfaceManager.getInstance()).thenReturn(mSystemSettingsInterfaceManager);
        mCallData = new CallData(7, "8787665544",
                4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.add(mCallData);
    }

    /**
     * @brief  test case to run GetInstance
     */
    @Test
    public void test_getInstance() throws Exception {
        IpcPhoneServiceManager result = IpcPhoneServiceManager.getInstance(mContext,
                mPhoneServiceManager);
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief  test case to run NotifyIpcCallStatus
     */
    @Test
    public void test_notifyIpcCallStatus() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        ipcPhoneServiceManager.notifyIpcCallStatus(mCallDataList);
    }

    /**
     * Test for notifyIpcCallStatus with mIpcPhoneServiceManagerEventHandler null
     */
    @Test
    public void test_notifyIpcCallStatus_withIpcPhoneServiceManagerEventHandlernull() throws Exception {
        mCallDataList.clear();
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", null);
        ipcPhoneServiceManager.notifyIpcCallStatus(mCallDataList);
    }

    /**
     * Test for notifyIpcCallStatus with callList is empty
     */
    @Test
    public void test_notifyIpcCallStatus_PhoneCallListEmpty() throws Exception {
        mCallDataList.clear();
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        ipcPhoneServiceManager.notifyIpcCallStatus(mCallDataList);
    }

    /**
     * Test for notifyIpcCallStatus with phone repetition proxy is present and call list size > 1
     */
    @Test
    public void test_notifyIpcCallStatus_withPhoneRepetition() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        Field field = IpcPhoneServiceManager.class.getDeclaredField("mIsPhoneRepetition");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, true);
        CallData callData1 = mock(CallData.class);
        CallData callData2 = mock(CallData.class);
        mCallDataList.add(callData1);
        mCallDataList.add(callData2);
        ipcPhoneServiceManager.notifyIpcCallStatus(mCallDataList);
    }

    /**
     * Test for notifyIpcCallStatus with checkVehicleSupportToNotifyIpc false for multiphone
     */
    @Test
    public void test_notifyIpcCallStatus_checkVehicleSupportToNotifyIpcFalse() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        mCallData = new CallData(CallData.CALL_STATE_INCOMING,
                "8787665544", 4, mDeviceId, "91", true,
                false, true, true);
        CallData callData = new CallData(CallData.CALL_STATE_HOLD,
                "8787665541", 4, "10:10:10:10", "92", true,
                false, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        mCallDataList.add(callData);
        Field deviceMapOnIncoming = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotificationsMocked);
        when(mIIpcPhoneServiceNotificationsMocked.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.MULTI_PHONE_WL_OR_MX)).thenReturn(false);
        when(mIIpcPhoneServiceNotificationsMocked.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.MULTI_PHONE_BEV)).thenReturn(false);
        ipcPhoneServiceManager.notifyIpcCallStatus(mCallDataList);
    }

    /**
     * Test for notifyIpcCallStatus with checkVehicleSupportToNotifyIpc true for multiphone
     */
    @Test
    public void test_notifyIpcCallStatus_checkVehicleSupportToNotifyIpcTrue() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        mCallData = new CallData(CallData.CALL_STATE_INCOMING,
                "8787665544", 4, mDeviceId, "91", true,
                false, true, true);
        CallData callData = new CallData(CallData.CALL_STATE_HOLD,
                "8787665541", 4, "10:10:10:10", "92", true,
                false, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        mCallDataList.add(callData);
        Field deviceMapOnIncoming = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotificationsMocked);
        when(mIIpcPhoneServiceNotificationsMocked.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.MULTI_PHONE_WL_OR_MX)).thenReturn(true);
        when(mIIpcPhoneServiceNotificationsMocked.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.MULTI_PHONE_BEV)).thenReturn(true);
        ipcPhoneServiceManager.notifyIpcCallStatus(mCallDataList);
    }

    /**
     * Test for notifyIpcCallStatus with callList is empty
     */
    @Test
    public void test_notifyIpcCallStatus_phoneCallListEmpty() throws Exception {
        mCallDataList.clear();
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        ipcPhoneServiceManager.notifyIpcCallStatus(mCallDataList);
    }

    /**
     * Test for notifyIpcCallStatus with checkVehicleSupportToNotifyIpc false for multiphone
     */
    @Test
    public void test_notifyIpcCallStatus_checkVehicleSupportToNotifyIpcFalse_Multiphone() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        mCallData = new CallData(CallData.CALL_STATE_INCOMING,
                "8787665544", 4, mDeviceId, "91", true,
                false, true, true);
        CallData callData = new CallData(CallData.CALL_STATE_HOLD,
                "8787665541", 4, "10:10:10:10", "92", true,
                false, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        mCallDataList.add(callData);
        Field deviceMapOnIncoming = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.MULTI_PHONE_WL_OR_MX)).thenReturn(false);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.MULTI_PHONE_BEV)).thenReturn(false);
        ipcPhoneServiceManager.notifyIpcCallStatus(mCallDataList);
    }

    /**
     * Test for notifyIpcCallStatus with checkVehicleSupportToNotifyIpc true for multiphone
     */
    @Test
    public void test_notifyIpcCallStatus_checkVehicleSupportToNotifyIpcTrue_multiphone() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        mCallData = new CallData(CallData.CALL_STATE_INCOMING,
                "8787665544", 4, mDeviceId, "91", true,
                false, true, true);
        CallData callData = new CallData(CallData.CALL_STATE_HOLD,
                "8787665541", 4, "10:10:10:10", "92", true,
                false, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        mCallDataList.add(callData);
        Field deviceMapOnIncoming = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.MULTI_PHONE_WL_OR_MX)).thenReturn(true);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.MULTI_PHONE_BEV)).thenReturn(true);
        ipcPhoneServiceManager.notifyIpcCallStatus(mCallDataList);
    }

    /**
     * @brief Test case getNewCallDataFromParameter valid object
     */
    @Test
    public void test_getNewCallDataFromParameter() throws Exception{
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "getNewCallDataFromParameter", CallData.class);
        privateMethod.setAccessible(true);
        CallData result = (CallData) privateMethod.invoke(ipcPhoneServiceManager, mCallData);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case getNewCallDataFromParameter null
     */
    @Test
    public void test_getNewCallDataFromParameter_nullPassed() throws Exception{
        CallData callData = mock(CallData.class);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "getNewCallDataFromParameter", CallData.class);
        privateMethod.setAccessible(true);
        CallData result = (CallData) privateMethod.invoke(ipcPhoneServiceManager, callData);
        Assert.assertNotNull(result);
    }

    /**
     * @brief  test case to run NotifyIpcPhoneConnectionStatus with parameter 0
     */
    @Test
    public void test_notifyIpcPhoneConnectionStatus_withZero() throws Exception {
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        ipcPhoneServiceManager.notifyIpcPhoneConnectionStatus(0, "123");
    }

    /**
     * @brief  test case to run NotifyIpcPhoneConnectionStatus with status 0 and mIIpcPhoneServiceNotifications not null
     */
    @Test
    public void test_notifyIpcPhoneConnectionStatus_withZeroAndIIpcPhoneServiceNotifications() throws Exception {
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.BROWSING_LIST)).thenReturn(true);
        ipcPhoneServiceManager.notifyIpcPhoneConnectionStatus(0, "123");
    }

    /**
     * @brief  test case to run NotifyIpcPhoneConnectionStatus with parameter 1
     */
    @Test
    public void test_notifyIpcPhoneConnectionStatus_withOne() throws Exception {
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        ipcPhoneServiceManager.notifyIpcPhoneConnectionStatus(1, "123");
    }

    /**
     * @brief  test case to run NotifyIpcPhoneConnectionStatus with parameter 2
     */
    @Test
    public void test_notifyIpcPhoneConnectionStatus_withTwo() throws Exception {
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        ipcPhoneServiceManager.notifyIpcPhoneConnectionStatus(2, "123");
    }

    /**
     * @brief  test case to run NotifyIpcPhoneConnectionStatus with IsPhoneRepetition false
     */
    @Test
    public void test_notifyIpcPhoneConnectionStatus_withRepeatationFalse() throws Exception {
        setPrivateField("mIsPhoneRepetition", false);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        ipcPhoneServiceManager.notifyIpcPhoneConnectionStatus(2, "123");
    }

    /**
     * @brief  test case to run notifyIpcPhoneConnectionStatus with IpcPhoneServiceManagerEventHandler null
     */
    @Test
    public void test_notifyIpcPhoneConnectionStatus_ipcPhoneServiceManagerEventHandler() throws Exception {
        setPrivateField("mIpcPhoneServiceManagerEventHandler", null);
        ipcPhoneServiceManager.notifyIpcPhoneConnectionStatus(2, "123");
    }

    /**
     * @brief  test case to run clearLastNotifiedCallStatus
     */
    @Test
    public void test_clearLastNotifiedCallStatus() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("clearLastNotifiedCallStatus");
        privateMethod.setAccessible(true);
        setPrivateField("mLastNotifiedCallStatus", null);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief  test case to run clearLastNotifiedCallStatus
     */
    @Test
    public void test_clearLastNotifiedCallStatus_with() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("clearLastNotifiedCallStatus");
        privateMethod.setAccessible(true);
        HashMap<String, Integer> mLastNotifiedCallStatus = new HashMap<>();
        setPrivateField("mLastNotifiedCallStatus", mLastNotifiedCallStatus);
        privateMethod.invoke(ipcPhoneServiceManager);
    }


    /**
     * @brief  test case to run notifyPhoneBrowsingStatus
     */
    @Test
    public void test_notifyPhoneBrowsingStatus() throws Exception {

        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(1,callListItems, mDeviceId);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);

        int i=0;
        while (i < 13) {
            ipcPhoneServiceManager.notifyPhoneBrowsingStatus(i,callListItems, mDeviceId);
            if (i == 3) {
                i=4;
            }
            if (i == 5) {
                i = 8;
            }
            i++;
        }
    }

    /**
     * @brief  test case to run notifyExitBrowsing
     */
    @Test
    public void test_notifyExitBrowsing() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_EXIT_BROWSING)).thenReturn(true);
        ipcPhoneServiceManager.notifyExitBrowsing();
    }

    /**
     * @brief  test case to run notifyInformationNotAvailable
     */
    @Test
    public void test_notifyInformationNotAvailable() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        ipcPhoneServiceManager.notifyInformationNotAvailable(mDeviceId);
    }

    /**
     * @brief  test case to run notifyPhoneBrowsingStatus with type 2 and call list empty
     */
    @Test
    public void test_notifyPhoneBrowsingStatus_withCallListnull() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(2, null, mDeviceId);
    }

    /**
     * @brief  test case to run notifyPhoneBrowsingStatus with type 1 and call list empty
     */
    @Test
    public void test_notifyPhoneBrowsingStatus_withTypeOneCallListnull() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(1, null, mDeviceId);
    }

    /**
     * @brief  test case to run notifyPhoneBrowsingStatus with type 3 and call list empty
     */
    @Test
    public void test_notifyPhoneBrowsingStatus_withTypeThreeCallListnull() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(3, null, mDeviceId);
    }

    /**
     * @brief  test case to run notifyPhoneBrowsingStatus with type 11 and call list empty
     */
    @Test
    public void test_notifyPhoneBrowsingStatus_withTypeElevenCallListnull() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(11, null, mDeviceId);
    }

    /**
     * @brief  test case to run notifyPhoneBrowsingStatus with type 12 and call list empty
     */
    @Test
    public void test_notifyPhoneBrowsingStatus_withTypeTwelveCallListnull() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(12, null, mDeviceId);
    }

    /**
     * @brief  test case to run notifyPhoneBrowsingStatus with type 9 and call list empty
     */
    @Test
    public void test_notifyPhoneBrowsingStatus_withTypeNineCallListnull() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(9, null, mDeviceId);
    }

    /**
     * @brief  test case to run notifySingleCallList on incoming call state
     */
    @Test
    public void test_notifySingleCallList_incomingCallState() throws Exception {
        mCallData = new CallData(CallData.CALL_STATE_INCOMING,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifySingleCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifySingleCallList on outgoing call state
     */
    @Test
    public void test_notifySingleCallList_outgoingCallState() throws Exception {
        mCallData = new CallData(CallData.CALL_STATE_DIALING,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifySingleCallList", List.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.getAudioStateOfPhone(
                mCallDataList.get(0).getDeviceId())).thenReturn(1);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifySingleCallList on hold call state
     */
    @Test
    public void test_notifySingleCallList_holdCallState() throws Exception {
        mCallData = new CallData(CallData.CALL_STATE_HOLD,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifySingleCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifySingleCallList on active call state
     */
    @Test
    public void test_notifySingleCallList_activeCallState() throws Exception {
        mCallData = new CallData(CallData.CALL_STATE_ACTIVE,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifySingleCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifySingleCallList on terminated call state
     */
    @Test
    public void test_notifySingleCallList_endCallState() throws Exception {
        mCallData = new CallData(CallData.CALL_STATE_TERMINATED,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifySingleCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifySingleCallList on other call state
     */
    @Test
    public void test_notifySingleCallList_withDefault() throws Exception {
        mCallData = new CallData(44,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifySingleCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifyMultiCallList on first active second incoming call state.
     */
    @Test
    public void test_notifyMultiCallList_firstActiveSecondIncoming() throws Exception {
        CallData callData1 = new CallData(CallData.CALL_STATE_ACTIVE,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        CallData callData2 = new CallData(CallData.CALL_STATE_INCOMING, "8787665544",
                4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(callData1);
        mCallDataList.add(callData2);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyMultiCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifyMultiCallList on first active second terminated call state.
     */
    @Test
    public void test_notifyMultiCallList_firstActiveSecondEnded() throws Exception {
        CallData callData1 = new CallData(CallData.CALL_STATE_ACTIVE,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        CallData callData2 = new CallData(CallData.CALL_STATE_TERMINATED, "8787665544",
                4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(callData1);
        mCallDataList.add(callData2);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyMultiCallList", List.class);
        privateMethod.setAccessible(true);

        HashMap<String, Integer> lastNotifiedCallStatus = new HashMap<>();
        ConcurrentHashMap<String, List<CallData>> hashMap = new ConcurrentHashMap<>();
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.IPC_ACTIVE_CALL,
                mCallDataList);
        String contactNumber = "198";
        int infoCode = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_OUTGOING_CALL;
        lastNotifiedCallStatus.put("198", infoCode);
        setPrivateField("mLastNotifiedCallStatus", lastNotifiedCallStatus);

        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifyMultiCallList on first active second hold call state.
     */
    @Test
    public void test_notifyMultiCallList_firstActiveSecondHeld() throws Exception {
        CallData callData1 = new CallData(CallData.CALL_STATE_ACTIVE,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        CallData callData2 = new CallData(CallData.CALL_STATE_HOLD, "8787665544",
                4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(callData1);
        mCallDataList.add(callData2);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyMultiCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifyMultiCallList on first incoming second dialing call state.
     */
    @Test
    public void test_notifyMultiCallList_firstIncomingSecondOutgoing() throws Exception {
        CallData callData1 = new CallData(CallData.CALL_STATE_INCOMING,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        CallData callData2 = new CallData(CallData.CALL_STATE_DIALING, "8787665544",
                4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(callData1);
        mCallDataList.add(callData2);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyMultiCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifyMultiCallList on first incoming second hold call state.
     */
    @Test
    public void test_notifyMultiCallList_firstIncomingSecondHeld() throws Exception {
        CallData callData1 = new CallData(CallData.CALL_STATE_INCOMING,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        CallData callData2 = new CallData(CallData.CALL_STATE_HOLD, "8787665544",
                4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(callData1);
        mCallDataList.add(callData2);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyMultiCallList", List.class);
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_EXIT_BROWSING)).thenReturn(true);
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        Message message = mock(Message.class);
        when(mIpcPhoneServiceManagerEventHandler
                .obtainMessage(PhoneServiceConstants.IpcManagerHandlerCallback
                        .IPC_EXIT_BROWSING)).thenReturn(message);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }


    /**
     * @brief  test case to run notifyMultiCallList on first outgoing second hold call state.
     */
    @Test
    public void test_notifyMultiCallList_firstOutgoingSecondHeld() throws Exception {
        CallData callData1 = new CallData(CallData.CALL_STATE_DIALING,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        CallData callData2 = new CallData(CallData.CALL_STATE_HOLD, "8787665544",
                4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(callData1);
        mCallDataList.add(callData2);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyMultiCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifyMultiCallList with parameter null.
     */
    @Test
    public void test_notifyMultiCallList_parameterNull() throws Exception {
        mCallDataList = null;
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyMultiCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }


    /**
     * @brief  test case to run notifyIpcOnCallStateChange on incoming call
     */
    @Test
    public void test_notifyIpcOnCallStateChange() throws Exception {
        setPrivateField("mIsPhoneRepetition",true);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChange", String.class, int.class);
        int infoCode = IpcManagerConstants.PhoneInfoCode.INCOMING_CALL;
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, "Jon", infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChange with mIsPhoneRepetitionEnabled true
     */
    @Test
    public void test_notifyIpcOnCallStateChange_withPhoneRepetitionProxyPresent() throws Exception {
        setPrivateField("mIsPhoneRepetitionEnabled",true);
        setPrivateField("mIsPhoneRepetition",true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.PHONE_REPETITION_MANDATORY)).thenReturn(false);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChange", String.class, int.class);
        int infoCode = IpcManagerConstants.PhoneInfoCode.INCOMING_CALL;
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, "Jon", infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChange with mIIpcPhoneServiceNotifications
     */
    @Test
    public void test_notifyIpcOnCallStateChange_withIIpcPhoneServiceNotifications() throws Exception {
        setPrivateField("mIsPhoneRepetitionEnabled",true);
        setPrivateField("mIsPhoneRepetition",true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.PHONE_REPETITION_MANDATORY)).thenReturn(true);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChange", String.class, int.class);
        int infoCode = IpcManagerConstants.PhoneInfoCode.INCOMING_CALL;
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, "Jon", infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChange with mIpcManager null
     */
    @Test
    public void test_notifyIpcOnCallStateChange_withIpcManagernull() throws Exception {
        setPrivateField("mIsPhoneRepetitionEnabled",true);
        setPrivateField("mIsPhoneRepetition",true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.PHONE_REPETITION_MANDATORY)).thenReturn(true);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChange", String.class, int.class);
        int infoCode = IpcManagerConstants.PhoneInfoCode.INCOMING_CALL;
        privateMethod.setAccessible(true);
        setPrivateField("mIpcManager", null);
        privateMethod.invoke(ipcPhoneServiceManager, "Jon", infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChangeWlOrMx on incoming call
     */
    @Test
    public void test_notifyIpcOnCallStateChangeWlOrMx_withIncomingCall() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Context context = mock(Context.class);
        setPrivateField("sContext", context);
        CallData callData = new CallData();
        callDataList.add(callData);
        Resources v = mock(Resources.class);
        when(context.getResources()).thenReturn(v);
        when(v.getIdentifier(PhoneServiceConstants.TEXT_CALLING, "string",
                "hmi.common.resources")).thenReturn(1);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChangeWlOrMx", List.class, int.class);
        int infoCode = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_INCOMING_CALL;
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetition", true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList, infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChangeWlOrMx on outgoing call
     */
    @Test
    public void test_notifyIpcOnCallStateChangeWlOrMx_withOutgoingCall() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Context context = mock(Context.class);
        setPrivateField("sContext", context);
        CallData callData = new CallData();
        callDataList.add(callData);
        Resources v = mock(Resources.class);
        when(context.getResources()).thenReturn(v);
        when(v.getIdentifier(PhoneServiceConstants.TEXT_CALLING, "string",
                "hmi.common.resources")).thenReturn(1);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChangeWlOrMx", List.class, int.class);
        int infoCode = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_OUTGOING;
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetition", true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList, infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChangeWlOrMx on active call
     */
    @Test
    public void test_notifyIpcOnCallStateChangeWlOrMx_withActiveCall() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Context context = mock(Context.class);
        setPrivateField("sContext", context);
        CallData callData = new CallData();
        callDataList.add(callData);
        Resources v = mock(Resources.class);
        when(context.getResources()).thenReturn(v);
        when(v.getIdentifier(PhoneServiceConstants.TEXT_CALLING, "string",
                "hmi.common.resources")).thenReturn(1);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChangeWlOrMx", List.class, int.class);
        int infoCode = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_ACTIVE;
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetition", true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList, infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChangeWlOrMx on end call
     */
    @Test
    public void test_notifyIpcOnCallStateChangeWlOrMx_withEndCall() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Context context = mock(Context.class);
        setPrivateField("sContext", context);
        CallData callData = new CallData();
        callDataList.add(callData);
        Resources v = mock(Resources.class);
        when(context.getResources()).thenReturn(v);
        when(v.getIdentifier(PhoneServiceConstants.TEXT_CALLING, "string",
                "hmi.common.resources")).thenReturn(1);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChangeWlOrMx", List.class, int.class);
        int infoCode = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_NO_TEXT;
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetition", true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList, infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChangeWlOrMx on second incoming call
     */
    @Test
    public void test_notifyIpcOnCallStateChangeWlOrMx_withSecondIncomingCall() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Context context = mock(Context.class);
        setPrivateField("sContext", context);
        CallData callData = new CallData();
        callDataList.add(callData);
        Resources v = mock(Resources.class);
        when(context.getResources()).thenReturn(v);
        when(v.getIdentifier(PhoneServiceConstants.TEXT_CALLING, "string",
                "hmi.common.resources")).thenReturn(1);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChangeWlOrMx", List.class, int.class);
        int infoCode = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_SECOND_PHONE_INCOMING_CALL;
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetition", true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList, infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChangeWlOrMx with MultiPhoneIgnore
     */
    @Test
    public void test_notifyIpcOnCallStateChangeWlOrMx_withMultiPhoneIgnore() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Context context = mock(Context.class);
        setPrivateField("sContext", context);
        CallData callData = new CallData();
        callDataList.add(callData);
        Resources v = mock(Resources.class);
        when(context.getResources()).thenReturn(v);
        when(v.getIdentifier(PhoneServiceConstants.TEXT_CALLING, "string",
                "hmi.common.resources")).thenReturn(1);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChangeWlOrMx", List.class, int.class);
        int infoCode = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTIPHONE_IGNORE;
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetition", true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList, infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChangeWlOrMx with MultiPhoneOutGoing
     */
    @Test
    public void test_notifyIpcOnCallStateChangeWlOrMx_withMultiPhoneOutGoing() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Context context = mock(Context.class);
        setPrivateField("sContext", context);
        CallData callData = new CallData();
        callDataList.add(callData);
        Resources v = mock(Resources.class);
        when(context.getResources()).thenReturn(v);
        when(v.getIdentifier(PhoneServiceConstants.TEXT_CALLING, "string",
                "hmi.common.resources")).thenReturn(1);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChangeWlOrMx", List.class, int.class);
        int infoCode = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_OUTGOING;
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetition", true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList, infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChangeWlOrMx with infoCode other
     */
    @Test
    public void test_notifyIpcOnCallStateChangeWlOrMx_withInfoCodeOther() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Context context = mock(Context.class);
        setPrivateField("sContext", context);
        CallData callData = new CallData();
        CallData callData1 = new CallData();
        CallData callData2 = new CallData();
        callDataList.add(callData);
        callDataList.add(callData1);
        callDataList.add(callData2);
        Resources v = mock(Resources.class);
        when(context.getResources()).thenReturn(v);
        when(v.getIdentifier(PhoneServiceConstants.TEXT_CALLING, "string",
                "hmi.common.resources")).thenReturn(1);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChangeWlOrMx", List.class, int.class);
        int infoCode = 100;
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetition", true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList, infoCode);
    }

    /**
     * @brief  test case to run notifyIpcOnCallStateChangeWlOrMx with ipcManager null
     */
    @Test
    public void test_notifyIpcOnCallStateChangeWlOrMx_withIpcManagerNull() throws Exception {
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        setPrivateField("mIpcManager", null);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnCallStateChangeWlOrMx", List.class, int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetition", true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList, 12);
    }

    /**
     * @brief  test case to run getPhoneDataForDeviceId
     */
    @Test
    public void test_getPhoneDataForDeviceId() throws Exception {
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        DeviceData deviceData = new DeviceData();
        when(mIIpcPhoneServiceNotifications.getDeviceDataForIpc(mDeviceId)).thenReturn(deviceData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "getPhoneDataForDeviceId", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mDeviceId);
    }

    /**
     * @brief  test case to run getPhoneDataForDeviceId
     */
    @Test
    public void test_getPhoneDataForDeviceId_() throws Exception {
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        DeviceData deviceData = new DeviceData();
        when(mIIpcPhoneServiceNotifications.getDeviceDataForIpc(mDeviceId)).thenReturn(deviceData);
        when(mIIpcPhoneServiceNotifications.getMultiPhoneSupport()).thenReturn(true);
        when(mIIpcPhoneServiceNotifications
                .checkVehicleSupportToNotifyIpc(PhoneServiceConstants.IpcDataType.IPC_MULTI_PHONE_ENABLE_SPECIFIC)).thenReturn(false);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "getPhoneDataForDeviceId", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mDeviceId);
    }

    /**
     * @brief  test case to run getCallDetailsForMultiCall
     */
    @Test
    public void test_getCallDetailsForMultiCall() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallName("");
        callData.setCallNumber("9633947944");
        callData.setDeviceId("0");
        callDataList.add(callData);
        CallData callDataTwo = new CallData();
        callDataTwo.setCallName("198");
        callDataTwo.setCallNumber("198");
        callDataTwo.setDeviceId("0");
        callDataList.add(callDataTwo);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "getCallDetailsForMultiCall", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList);
    }

    /**
     * @brief  test case to run getCallDetailsForMultiCall Invalid
     */
    @Test
    public void test_getCallDetailsForMultiCall_invalid() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callDataList.add(callData);
        callDataList.add(callData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "getCallDetailsForMultiCall", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList);
    }

    /**
     * @brief  test case to run getCallDataForMultiCallWlOrMx Double call incoming
     */
    @Test
    public void test_getCallDataForMultiCallWlOrMx_withFirstCallIncoming() throws Exception {
        List<CallData> callDataList = new ArrayList<>(2);
        CallData callData = new CallData();
        callData.setCallStatus(CallData.CALL_STATE_INCOMING);
        callDataList.add(callData);
        CallData callDataSecond = new CallData();
        callDataSecond.setCallStatus(CallData.CALL_STATE_ACTIVE);
        callDataList.add(callDataSecond);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "getCallDataForMultiCallWlOrMx", List.class);
        privateMethod.setAccessible(true);
        CallData result = (CallData) privateMethod.invoke(ipcPhoneServiceManager, callDataList);
        Assert.assertNotNull(result);
    }

    /**
     * @brief  test case to run getCallDataForMultiCallWlOrMx with second call incoming
     */
    @Test
    public void test_getCallDataForMultiCallWlOrMx() throws Exception {
        List<CallData> callDataList = new ArrayList<>(2);
        CallData callData = new CallData();
        callData.setCallStatus(CallData.CALL_STATE_ACTIVE);
        callDataList.add(callData);
        CallData callDataSecond = new CallData();
        callDataSecond.setCallStatus(CallData.CALL_STATE_INCOMING);
        callDataList.add(callDataSecond);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "getCallDataForMultiCallWlOrMx", List.class);
        privateMethod.setAccessible(true);
        CallData result = (CallData) privateMethod.invoke(ipcPhoneServiceManager, callDataList);
        Assert.assertNotNull(result);
    }

    /**
     * @brief  test case to run getCallDataForMultiCallWlOrMx with second call hold
     */
    @Test
    public void test_getCallDataForMultiCallWlOrMx_withSecondCallHold() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallStatus(CallData.CALL_STATE_DIALING);
        callDataList.add(callData);
        CallData callDataSecond = new CallData();
        callDataSecond.setCallStatus(CallData.CALL_STATE_HOLD);
        callDataList.add(callDataSecond);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "getCallDataForMultiCallWlOrMx", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList);
    }

    /**
     * @brief  test case to run getCallDataForMultiCallWlOrMx with second call active
     */
    @Test
    public void test_getCallDataForMultiCallWlOrMx_withSecondCallActive() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallStatus(CallData.CALL_STATE_HOLD);
        callDataList.add(callData);
        CallData callDataSecond = new CallData();
        callDataSecond.setCallStatus(CallData.CALL_STATE_ACTIVE);
        callDataList.add(callDataSecond);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "getCallDataForMultiCallWlOrMx", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList);
    }

    /**
     * @brief  test case to run getCallDataForMultiCallWlOrMx Double Call Invalid
     */
    @Test
    public void test_getCallDataForMultiCallWlOrMx_doubleCallInvalid() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mCallData);
        callDataList.add(mCallData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "getCallDataForMultiCallWlOrMx", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callDataList);
    }


    /**
     * @brief  test case to run notifyIpcOnConnectionStatusChange with phone repitition false
     */
    @Test
    public void test_notifyIpcOnConnectionStatusChange_withPhoneRepitionFalse() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnConnectionStatusChange", int.class, String.class);
        int infoCode = IpcManagerConstants.PhoneInfoCode.PHONE_DISCONNECTED;
        privateMethod.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.PHONE_CONNECTED_DISCONNECTED)).thenReturn(true);
        setPrivateField("mIsPhoneRepetition", false);
        privateMethod.invoke(ipcPhoneServiceManager, infoCode, "deviceId");
    }

    /**
     * @brief  test case to run notifyIpcOnConnectionStatusChange with mIpcManager not null
     */
    @Test
    public void test_notifyIpcOnConnectionStatusChange_withIpcManager() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnConnectionStatusChange", int.class, String.class);
        int infoCode = IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE;
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.PHONE_CONNECTED_DISCONNECTED)).thenReturn(true);
        setPrivateField("mIpcManager",mIpcManager);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        privateMethod.invoke(ipcPhoneServiceManager, infoCode, "deviceId");
    }

    /**
     * @brief  test case to run notifyIpcOnConnectionStatusChange on status clear notification.
     */
    @Test
    public void test_notifyIpcOnConnectionStatusChange_withIpcManagernull() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnConnectionStatusChange", int.class, String.class);
        int infoCode = IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE;
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.PHONE_CONNECTED_DISCONNECTED)).thenReturn(true);
        setPrivateField("mIpcManager",null);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        privateMethod.invoke(ipcPhoneServiceManager, infoCode, "deviceId");
    }

    /**
     * @brief  test case to run notifyIpcOnConnectionStatusChange with InfoCode 1
     */
    @Test
    public void test_notifyIpcOnConnectionStatusChange_withInfoCodeOne() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnConnectionStatusChange", int.class, String.class);;
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA)).thenReturn(true);
        setPrivateField("mIpcManager",null);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        privateMethod.invoke(ipcPhoneServiceManager, 1, "deviceId");
    }

    /**
     * @brief  test case to run notifyIpcOnConnectionStatusChange with InfoCode Two
     */
    @Test
    public void test_notifyIpcOnConnectionStatusChange_withInfoCodeTwo() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnConnectionStatusChange", int.class, String.class);;
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA)).thenReturn(true);
        setPrivateField("mIpcManager",null);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        privateMethod.invoke(ipcPhoneServiceManager, 2, "deviceId");
    }

    /**
     * @brief  test case to run notifyIpcOnConnectionStatusChange with device data Tipo
     */
    @Test
    public void test_notifyIpcOnConnectionStatusChange_withDeviceDAtaTipo() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnConnectionStatusChange", int.class, String.class);
        int infoCode = 1;
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        setPrivateField("mIpcManager",null);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA_TIPO)).thenReturn(true);
        when(mIIpcPhoneServiceNotifications.getActivePhoneId()).thenReturn("deviceId");
        privateMethod.invoke(ipcPhoneServiceManager, infoCode, "deviceId");
    }

    /**
     * @brief  test case to run notifyIpcOnConnectionStatusChange with device data Tipo and phone disconnected
     */
    @Test
    public void test_notifyIpcOnConnectionStatusChange_withPhoneDisconnected() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnConnectionStatusChange", int.class, String.class);
        int infoCode = 2;
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        setPrivateField("mIpcManager",null);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA_TIPO)).thenReturn(true);
        when(mIIpcPhoneServiceNotifications.getConnectedDeviceId()).thenReturn("AAA");
        privateMethod.invoke(ipcPhoneServiceManager, infoCode, "deviceId");
    }

    /**
     * @brief  test case to run notifyIpcOnConnectionStatusChange with device data Tipo and with infocode other
     */
    @Test
    public void test_notifyIpcOnConnectionStatusChange_withInfoCodeOther() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnConnectionStatusChange", int.class, String.class);
        int infoCode = 3;
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        setPrivateField("mIpcManager",null);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA_TIPO)).thenReturn(true);
        when(mIIpcPhoneServiceNotifications.getConnectedDeviceId()).thenReturn("AAA");
        privateMethod.invoke(ipcPhoneServiceManager, infoCode, "deviceId");
    }

    /**
     * @brief  test case to run notifyIpcOnConnectionStatusChange with device wl or mx
     */
    @Test
    public void test_notifyIpcOnConnectionStatusChange_withWlOrMx() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnConnectionStatusChange", int.class, String.class);
        int infoCode = 2;
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        setPrivateField("mIpcManager",null);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);

        Field field1 = ipcPhoneServiceManager.getClass().getDeclaredField("mCallNotifiedDeviceId");
        field1.setAccessible(true);
        field1.set(ipcPhoneServiceManager, "deviceId");
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.PHONE_CONNECTED_DISCONNECTED_WL_OR_MX)).thenReturn(true);
        privateMethod.invoke(ipcPhoneServiceManager, infoCode, "deviceId");
    }

    /**
     * @brief  test case to run isPhoneSupportForCluster true for HDCC/DT/RU21/DS21
     */
    @Test
    public void test_isPhoneSupportForClusterTruePhoneInformation() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("isPhoneSupportForCluster");
        privateMethod.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(true);
        when(mIIpcPhoneServiceNotifications.getProxyPhoneInformationOnCluster()).thenReturn(1);
        boolean status = (Boolean) privateMethod.invoke(ipcPhoneServiceManager);
        Assert.assertTrue(status);
    }

    /**
     * @brief  test case to run isPhoneSupportForCluster false for HDCC/DT/RU21/DS21
     */
    @Test
    public void test_isPhoneSupportForClusterFalsePhoneInformation() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("isPhoneSupportForCluster");
        privateMethod.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(true);
        when(mIIpcPhoneServiceNotifications.getProxyPhoneInformationOnCluster()).thenReturn(0);
        boolean status = (Boolean) privateMethod.invoke(ipcPhoneServiceManager);
        Assert.assertFalse(status);
    }

    /**
     * @brief  test case to run isPhoneSupportForCluster true for 332/WL/MX/Renegade/ToroMCA/etc
     */
    @Test
    public void test_isPhoneSupportForCluster_TruePhoneRepetition() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("isPhoneSupportForCluster");
        privateMethod.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        setPrivateField("mIsPhoneRepetition", true);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        boolean status = (Boolean) privateMethod.invoke(ipcPhoneServiceManager);
        Assert.assertTrue(status);
    }

    /**
     * @brief  test case to run isPhoneSupportForCluster false for 332/WL/MX/Renegade/ToroMCA/etc
     */
    @Test
    public void test_isPhoneSupportForCluster_FalsePhoneRepetition() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("isPhoneSupportForCluster");
        privateMethod.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        setPrivateField("mIsPhoneRepetition", false);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        boolean status = (Boolean) privateMethod.invoke(ipcPhoneServiceManager);
        Assert.assertFalse(status);
    }

    /**
     * @brief  test case to run notifyIpcOnConnectionStatusChange for bev500
     */
    @Test
    public void test_notifyIpcOnConnectionStatusChange_forBEV() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod(
                "notifyIpcOnConnectionStatusChange", int.class, String.class);
        int infoCode = IpcManagerConstants.PhoneInfoCode.PHONE_READY;
        privateMethod.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA)).thenReturn(true);
        privateMethod.invoke(ipcPhoneServiceManager, infoCode, "deviceId");
    }

    /**
     * @brief  test case to run GetPhoneProxyRepetitionStatus
     */
    @Test
    public void test_getPhoneProxyRepetitionStatus() throws Exception {
        mVcByte.value=0;
        ipcPhoneServiceManager.getPhoneProxyRepetitionStatus();
    }

    /**
     * @brief  test case to run GetPhoneProxyRepetitionStatus with phoneRepetition 1
     */
    @Test
    public void test_getPhoneProxyRepetitionStatus_withPhoneRepetitionOne() throws Exception {
        mVcByte.value=1;
        ipcPhoneServiceManager.getPhoneProxyRepetitionStatus();
    }

    /**
     * @brief  test case to run GetPhoneProxyRepetitionStatus with phoneRepetition 3
     */
    @Test
    public void test_getPhoneProxyRepetitionStatus_withPhoneRepetitionThree() throws Exception {
        mVcByte.value=3;
        ipcPhoneServiceManager.getPhoneProxyRepetitionStatus();
    }

    /**
     * @brief  test case to run GetPhoneProxyRepetitionStatus with phoneRepetitionReadStatus 1
     */
    @Test
    public void test_getPhoneProxyRepetitionStatus_withPhoneRepetitionReadStatus() throws Exception {
        VCByte phoneRepetitionValue = new VCByte();
        when(VehicleConfigManager.getInstance().getByte(
                PhoneServiceConstants.PROXY_PHONE_REPETITION, phoneRepetitionValue)).thenReturn(1);
        ipcPhoneServiceManager.getPhoneProxyRepetitionStatus();
    }

    /**
     * @brief  test case to run GetPhoneProxyRepetitionStatus with VehicleConfigManager instance null
     */
    @Test
    public void test_getPhoneProxyRepetitionStatus_withVehicleConfigManager() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        ipcPhoneServiceManager.getPhoneProxyRepetitionStatus();
    }

    /**
     * @brief  test case for getPhoneBrowsingEnableStatus()
     */
    @Test
    public void test_getPhoneBrowsingEnableStatus() throws Exception {
        mVcByte.value=0;
        ipcPhoneServiceManager.getPhoneBrowsingEnableStatus();
    }

    /**
     * @brief  test case to run getPhoneBrowsingEnableStatus with phoneRepetition 1
     */
    @Test
    public void test_getPhoneBrowsingEnableStatus_withPhoneRepetitionOne() throws Exception {
        mVcByte.value=1;
        ipcPhoneServiceManager.getPhoneBrowsingEnableStatus();
    }

    /**
     * @brief  test case to run getPhoneBrowsingEnableStatus with phoneRepetition 3
     */
    @Test
    public void test_getPhoneBrowsingEnableStatus_withPhoneRepetitionThree() throws Exception {
        mVcByte.value=3;
        ipcPhoneServiceManager.getPhoneBrowsingEnableStatus();
    }

    /**
     * @brief  test case to run getPhoneBrowsingEnableStatus with phoneRepetitionReadStatus 1
     */
    @Test
    public void test_getPhoneBrowsingEnableStatus_withPhoneRepetitionReadStatus() throws Exception {
        VCByte phoneBrowsingValue = new VCByte();
        when(VehicleConfigManager.getInstance().getByte(
                PhoneServiceConstants.PROXY_PHONE_BROWSING_ENABLE, phoneBrowsingValue)).thenReturn(1);
        ipcPhoneServiceManager.getPhoneBrowsingEnableStatus();
    }

    /**
     * @brief  test case to run getPhoneBrowsingEnableStatus with VehicleConfigManager instance null
     */
    @Test
    public void test_getPhoneBrowsingEnableStatus_withVehicleConfigManager() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        ipcPhoneServiceManager.getPhoneBrowsingEnableStatus();
    }

    /**
     * @brief Private method to create Object for  InnerClass of IpcPhoneServiceManager
     */
    private Object createInnerClassobject(String innerClassName) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.IpcPhoneServiceManager$"+innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(IpcPhoneServiceManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(ipcPhoneServiceManager);
    }

    /**
     * @brief Testcase for test onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {

        Object ipcServiceConnection = createInnerClassobject("IpcServiceConnection");
        Method privateMethod = null;

        privateMethod = ipcServiceConnection.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        privateMethod.setAccessible(true);

        IBinder iBinder = mock(IBinder.class);

        privateMethod.invoke(ipcServiceConnection, null, iBinder);

    }

    /**
     * @brief Testcase for test onServiceConnected method mIpcTelematicInterface not null
     */
    @Test
    public void test_onServiceConnected_withIpcTelematicInterface() throws Exception {
        Object ipcServiceConnection = createInnerClassobject("IpcServiceConnection");
        Method privateMethod = null;
        privateMethod = ipcServiceConnection.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        privateMethod.setAccessible(true);
        IBinder iBinder = mock(IBinder.class);

        Iipcmanagerserviceinterface mIpcInterface = mock(Iipcmanagerserviceinterface.class);
        setPrivateField("mIpcInterface", mIpcInterface);
        when(Iipcmanagerserviceinterface.Stub.asInterface(iBinder)).thenReturn(mIpcInterface);
        setPrivateField("mIpcTelematicInterface", mIpcTelematicInterface);
        when(mIpcInterface.getBinderForTelematicRequest()).thenReturn(mIpcTelematicInterface);

        privateMethod.invoke(ipcServiceConnection, null, iBinder);
    }

    /**
     * @brief Testcase for test onServiceConnected method with iBinder null.
     */
    @Test
    public void test_onServiceConnected_iBinderNull() throws Exception {

        Object ipcServiceConnection = createInnerClassobject("IpcServiceConnection");
        Method privateMethod = null;
        privateMethod = ipcServiceConnection.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(ipcServiceConnection, null, null);
    }


    /**
     * @brief Testcase for test onServiceDisconnected method
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {

        Object ipcServiceConnection=createInnerClassobject("IpcServiceConnection");
        Method privateMethod = null;

        privateMethod = ipcServiceConnection.getClass().getDeclaredMethod("onServiceDisconnected",ComponentName.class);
        privateMethod.setAccessible(true);

        ComponentName componentName=mock(ComponentName.class);

        privateMethod.invoke(ipcServiceConnection,componentName);

    }

    /**
     * @brief Testcase for test onServiceDisconnected method with IpcManager null
     */
    @Test
    public void test_onServiceDisconnected_ipcManagerNull() throws Exception {

        setPrivateField("mIpcManager", null);
        setPrivateField("mIpcTelematicInterface",mIpcTelematicInterface);
        Object ipcServiceConnection=createInnerClassobject("IpcServiceConnection");
        Method privateMethod = null;

        privateMethod = ipcServiceConnection.getClass().getDeclaredMethod("onServiceDisconnected",ComponentName.class);
        privateMethod.setAccessible(true);

        ComponentName componentName=mock(ComponentName.class);

        privateMethod.invoke(ipcServiceConnection,componentName);

    }

    /**
     *
     * @brief Testcase for test notifyBrowsingHandler method
     */
    @Test
    public void test_notifyIpcBrowsingHandler() throws Exception {
        String IPC_BROWSING_FULL_LIST_LAST_CALL = "IPC BROWSING FULL LIST LAST CALL";
        String IPC_BROWSING_UPDATE_ROW_LAST_CALL = "IPC BROWSING UPDATE ROW LAST CALL";
        String IPC_BROWSING_LAST_MULTIFRAME_CALL = "IPC BROWSING LAST MULTIFRAME CALL";
        ConcurrentHashMap<String, List<CallListItem>> hashMap = new ConcurrentHashMap<>();
        List<CallListItem> callList = new ArrayList<>();
        callList.add(mCallListItem);
        hashMap.put(IPC_BROWSING_LAST_MULTIFRAME_CALL, callList);
        hashMap.put(IPC_BROWSING_UPDATE_ROW_LAST_CALL, callList);
        hashMap.put(IPC_BROWSING_FULL_LIST_LAST_CALL, callList);
        ipcPhoneServiceManager.notifyIpcBrowsingHandler(0, hashMap);
        ipcPhoneServiceManager.notifyIpcBrowsingHandler(12, hashMap);
        ipcPhoneServiceManager.notifyIpcBrowsingHandler(13, hashMap);
        ipcPhoneServiceManager.notifyIpcBrowsingHandler(18, hashMap);
        hashMap.remove(IPC_BROWSING_LAST_MULTIFRAME_CALL);
        hashMap.remove(IPC_BROWSING_UPDATE_ROW_LAST_CALL);
        hashMap.remove(IPC_BROWSING_FULL_LIST_LAST_CALL);
        ipcPhoneServiceManager.notifyIpcBrowsingHandler(12, hashMap);
        ipcPhoneServiceManager.notifyIpcBrowsingHandler(12, null);
        ipcPhoneServiceManager.notifyIpcBrowsingHandler(18, hashMap);
        ipcPhoneServiceManager.notifyIpcBrowsingHandler(18, null);
        ipcPhoneServiceManager.notifyIpcBrowsingHandler(13, hashMap);
        ipcPhoneServiceManager.notifyIpcBrowsingHandler(13, null);
    }

    /**
     * @brief Testcase for test notifyIpcFavoriteContactsHandler method
     */
    @Test
    public void test_notifyIpcFavoriteContactsHandler() {
        String IPC_BROWSING_FULL_LIST_FAVORITE = "IPC BROWSING FULL LIST FAVORITE";
        String IPC_BROWSING_UPDATE_ROW_FAVORITE = "IPC BROWSING UPDATE ROW FAVORITE";
        String IPC_BROWSING_LAST_MULTIFRAME_FAVORITE = "IPC BROWSING LAST MULTIFRAME FAVORITE";
        ConcurrentHashMap<String, List<CallListItem>> hashMap = new ConcurrentHashMap<>();
        List<CallListItem> callList = new ArrayList<>();
        callList.add(mCallListItem);
        hashMap.put(IPC_BROWSING_FULL_LIST_FAVORITE, callList);
        hashMap.put(IPC_BROWSING_UPDATE_ROW_FAVORITE, callList);
        hashMap.put(IPC_BROWSING_LAST_MULTIFRAME_FAVORITE, callList);
        ipcPhoneServiceManager.notifyIpcFavoriteContactsHandler(0, hashMap);
        ipcPhoneServiceManager.notifyIpcFavoriteContactsHandler(14, hashMap);
        ipcPhoneServiceManager.notifyIpcFavoriteContactsHandler(15, hashMap);
        ipcPhoneServiceManager.notifyIpcFavoriteContactsHandler(17, hashMap);
        hashMap.remove(IPC_BROWSING_FULL_LIST_FAVORITE);
        hashMap.remove(IPC_BROWSING_UPDATE_ROW_FAVORITE);
        hashMap.remove(IPC_BROWSING_LAST_MULTIFRAME_FAVORITE);
        ipcPhoneServiceManager.notifyIpcFavoriteContactsHandler(14, hashMap);
        ipcPhoneServiceManager.notifyIpcFavoriteContactsHandler(14, null);
        ipcPhoneServiceManager.notifyIpcFavoriteContactsHandler(15, hashMap);
        ipcPhoneServiceManager.notifyIpcFavoriteContactsHandler(15, null);
        ipcPhoneServiceManager.notifyIpcFavoriteContactsHandler(17, hashMap);
        ipcPhoneServiceManager.notifyIpcFavoriteContactsHandler(18, null);
    }

    /**
     * @brief Testcase for test notifyIpcConnectionStatusHandler method
     */
    @Test
    public void test_notifyIpcConnectionStatusHandler() throws Exception {
        ConcurrentHashMap<String, String> hashMap = new ConcurrentHashMap<>();
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.IPC_PHONE_STATUS_OR_CONNECTION_STATUS_CHANGE,
                "deviceId");
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.IPC_BROWSING_INFORMATION_NOT_AVAILABLE,
                "deviceId");
        for (int i = 6; i < 39; i++) {
            ipcPhoneServiceManager.notifyIpcConnectionStatusHandler(i, hashMap);
            if (i == 11) {
                i = 15;
            }
        }
        ipcPhoneServiceManager.notifyIpcConnectionStatusHandler(0, hashMap);
    }

    /**
     * @brief Testcase for test notifyIpcConnectionStatusHandler method with carPlay active
     */
    @Test
    public void test_notifyIpcConnectionStatusHandler_withCarPlay() throws Exception {
        ConcurrentHashMap<String, String> hashMapDeviceId = new ConcurrentHashMap<>();
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.getCarPlayActiveStatus()).thenReturn(true);
        ipcPhoneServiceManager.notifyIpcConnectionStatusHandler(0, hashMapDeviceId);
    }

    /**
     * @brief Testcase for test notifyIpcCallHandler method
     */
    @Test
    public void test_notifyIpcCallHandler() {
        ConcurrentHashMap<String, List<CallData>> hashMap = new ConcurrentHashMap<>();
        List<CallData> callList = new ArrayList<>();
        callList.add(mCallData);
        String IPC_ACTIVE_CALL = "IPC_ACTIVE_CALL";
        hashMap.put(IPC_ACTIVE_CALL, callList);
        ipcPhoneServiceManager.notifyIpcCallHandler(1, hashMap);
    }

    /**
     * @brief Testcase for test notifyIpcCallHandler method with callDataList size > 1
     */
    @Test
    public void test_notifyIpcCallHandler_withTWoCall() {
        ConcurrentHashMap<String, List<CallData>> hashMap = new ConcurrentHashMap<>();
        List<CallData> callList = new ArrayList<>();
        callList.add(mCallData);
        CallData mCallData1 = new CallData();
        callList.add(mCallData1);
        String IPC_ACTIVE_CALL = "IPC_ACTIVE_CALL";
        hashMap.put(IPC_ACTIVE_CALL, callList);
        ipcPhoneServiceManager.notifyIpcCallHandler(1, hashMap);
    }

    /**
     * @brief Testcase for test notifyIpcCallHandler method with callDataList null
     */
    @Test
    public void test_notifyIpcCallHandler_withCallDataListnull() throws Exception {
        ConcurrentHashMap<String, List<CallData>> hashMap = new ConcurrentHashMap<>();
        List<CallData> callList = new ArrayList<>();
        callList.add(mCallData);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.getCarPlayActiveStatus()).thenReturn(false);
        ipcPhoneServiceManager.notifyIpcCallHandler(1, hashMap);
    }

    /**
     * @brief Testcase for test notifyIpcCallHandler method with hashmap null
     */
    @Test
    public void test_notifyIpcCallHandler_withHashmapnull() {
        ipcPhoneServiceManager.notifyIpcCallHandler(6, null);
    }

    /**
     * @brief Testcase for test notifyIpcCallHandler method with carPlay active
     */
    @Test
    public void test_notifyIpcCallHandler_withCarPlay() throws Exception {
        ConcurrentHashMap<String, List<CallData>> hashMap = new ConcurrentHashMap<>();
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.getCarPlayActiveStatus()).thenReturn(true);
        ipcPhoneServiceManager.notifyIpcCallHandler(6, hashMap);
    }

    /**
     * @brief Test for isPresentInPendingQueue method False
     */
    @Test
    public void test_isPresentInPendingQueue_false() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("isPresentInPendingQueue",
                String.class, int.class);
        privateMethod.setAccessible(true);
        boolean status = (Boolean) privateMethod.invoke(ipcPhoneServiceManager, "", 0);
        Assert.assertFalse(status);
    }

    /**
     * @brief Test for isPresentInPendingQueue method True
     */
    @Test
    public void test_isPresentInPendingQueue_true() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("isPresentInPendingQueue",
                String.class, int.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = new ConcurrentHashMap<>();
        Map<Integer, List<CallListItem>> pendingDevice = new ConcurrentHashMap<>();
        List<CallListItem> pendingCallList = new ArrayList<>();
        CallListItem pendingItem = Mockito.mock(CallListItem.class);
        pendingCallList.add(pendingItem);
        pendingDevice.put(PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, pendingCallList);
        pendingRequestQueue.put("0", pendingDevice);
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);

        boolean status = (Boolean) privateMethod.invoke(ipcPhoneServiceManager, "0",
                PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL);
        Assert.assertTrue(status);
    }

    /**
     * @brief Test for addToPendingQueueIfNew method null input
     */
    @Test
    public void test_addToPendingQueueIfNew_null() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("addToPendingQueueIfNew",
                String.class, int.class, List.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = Mockito.spy(ConcurrentHashMap.class);
        List<CallListItem> pendingCallList = new ArrayList<>();
        CallListItem pendingItem = Mockito.mock(CallListItem.class);
        pendingCallList.add(pendingItem);
        Map<Integer, List<CallListItem>> pendingDevice = new ConcurrentHashMap<>();
        pendingDevice.put(PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, pendingCallList);
        pendingRequestQueue.put("0", pendingDevice);
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);

        privateMethod.invoke(ipcPhoneServiceManager, "1",
                PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, null);
        Mockito.verify(pendingRequestQueue, Mockito.times(1)).put(anyString(), anyMap());
        //Used put once inside this test method
    }

    /**
     * @brief Test for addToPendingQueueIfNew method item added
     */
    @Test
    public void test_addToPendingQueueIfNew_added() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("addToPendingQueueIfNew",
                String.class, int.class, List.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = Mockito.spy(ConcurrentHashMap.class);
        List<CallListItem> pendingCallList = new ArrayList<>();
        CallListItem pendingItem = Mockito.mock(CallListItem.class);
        pendingCallList.add(pendingItem);
        Map<Integer, List<CallListItem>> pendingDevice = new ConcurrentHashMap<>();
        pendingDevice.put(PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, pendingCallList);
        pendingRequestQueue.put("0", pendingDevice);
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);

        privateMethod.invoke(ipcPhoneServiceManager, "1",
                PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, pendingCallList);
        Mockito.verify(pendingRequestQueue, Mockito.times(2)).put(anyString(), anyMap());
        //Used put once inside this test method
    }

    /**
     * @brief Test for addToPendingQueueIfNew method item present
     */
    @Test
    public void test_addToPendingQueueIfNewPresent() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("addToPendingQueueIfNew",
                String.class, int.class, List.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = Mockito.spy(ConcurrentHashMap.class);
        List<CallListItem> pendingCallList = new ArrayList<>();
        CallListItem pendingItem = Mockito.mock(CallListItem.class);
        pendingCallList.add(pendingItem);
        Map<Integer, List<CallListItem>> pendingDevice = new ConcurrentHashMap<>();
        pendingDevice.put(PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, pendingCallList);
        pendingRequestQueue.put("0", pendingDevice);
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);

        privateMethod.invoke(ipcPhoneServiceManager, "0",
                PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, pendingCallList);
        Mockito.verify(pendingRequestQueue, Mockito.times(1)).put(anyString(), anyMap());
        //Used put once inside this test method
    }

    /**
     * @brief Test for removeFromPendingQueueIfPresent method item present
     */
    @Test
    public void test_removeFromPendingQueueIfPresent() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("removeFromPendingQueueIfPresent",
                String.class, int.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = Mockito.spy(ConcurrentHashMap.class);
        List<CallListItem> pendingCallList = new ArrayList<>();
        CallListItem pendingItem = Mockito.mock(CallListItem.class);
        pendingCallList.add(pendingItem);
        Map<Integer, List<CallListItem>> pendingDevice = new ConcurrentHashMap<>();
        pendingDevice.put(PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, pendingCallList);
        pendingRequestQueue.put("0", pendingDevice);
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);

        privateMethod.invoke(ipcPhoneServiceManager, "0",
                PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL);
        Mockito.verify(pendingRequestQueue, Mockito.times(1)).remove(anyString());
    }

    /**
     * @brief Test for removeFromPendingQueueIfPresent method item not present
     */
    @Test
    public void test_removeFromPendingQueueIfPresent_notRemoved() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("removeFromPendingQueueIfPresent",
                String.class, int.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = Mockito.spy(ConcurrentHashMap.class);
        List<CallListItem> pendingCallList = new ArrayList<>();
        CallListItem pendingItem = Mockito.mock(CallListItem.class);
        pendingCallList.add(pendingItem);
        Map<Integer, List<CallListItem>> pendingDevice = new ConcurrentHashMap<>();
        pendingDevice.put(PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, pendingCallList);
        pendingRequestQueue.put("0", pendingDevice);
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);

        privateMethod.invoke(ipcPhoneServiceManager, "1",
                PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL);
        Mockito.verify(pendingRequestQueue, Mockito.never()).remove(anyString());
    }

    /**
     * @brief Test for nextEntryFromPendingQueue method deviceId present
     */
    @Test
    public void test_nextEntryFromPendingQueue_deviceIdPresent() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("nextEntryFromPendingQueue",
                String.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = Mockito.spy(ConcurrentHashMap.class);
        List<CallListItem> pendingCallList = new ArrayList<>();
        CallListItem pendingItem = Mockito.mock(CallListItem.class);
        pendingCallList.add(pendingItem);
        Map<Integer, List<CallListItem>> pendingDevice = new ConcurrentHashMap<>();
        pendingDevice.put(PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, pendingCallList);
        pendingRequestQueue.put("0", pendingDevice);
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);

        Map<String, Map<Integer, List<CallListItem>>> nextItem = (Map<String, Map<Integer, List<CallListItem>>>)
                privateMethod.invoke(ipcPhoneServiceManager, "0");
        Assert.assertNotNull(nextItem);
    }

    /**
     * @brief Test for nextEntryFromPendingQueue method deviceId not present
     */
    @Test
    public void test_nextEntryFromPendingQueue_deviceIdNotPresent() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("nextEntryFromPendingQueue",
                String.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = Mockito.spy(ConcurrentHashMap.class);
        List<CallListItem> pendingCallList = new ArrayList<>();
        CallListItem pendingItem = Mockito.mock(CallListItem.class);
        pendingCallList.add(pendingItem);
        Map<Integer, List<CallListItem>> pendingDevice = new ConcurrentHashMap<>();
        pendingDevice.put(PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, pendingCallList);
        pendingRequestQueue.put("0", pendingDevice);
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);

        Map<String, Map<Integer, List<CallListItem>>> nextItem = (Map<String, Map<Integer, List<CallListItem>>>)
                privateMethod.invoke(ipcPhoneServiceManager, "1");
        Assert.assertNotNull(nextItem);
    }

    /**
     * @brief Test for nextEntryFromPendingQueue method queue empty
     */
    @Test
    public void test_nextEntryFromPendingQueue_queueEmpty() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("nextEntryFromPendingQueue",
                String.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = Mockito.spy(ConcurrentHashMap.class);
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);

        Map<String, Map<Integer, List<CallListItem>>> nextItem = (Map<String, Map<Integer, List<CallListItem>>>)
                privateMethod.invoke(ipcPhoneServiceManager, "1");
        Assert.assertNull(nextItem);
    }

    /**
     * @brief Test for notifyIpcDeviceDetailsStatusChange
     */
    @Test
    public void test_notifyIpcDeviceDetailsStatusChange() throws Exception {
        Field deviceMapOnIncoming = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA)).thenReturn(false);
        ipcPhoneServiceManager.notifyIpcDeviceDetailsStatusChange("id");
    }

    /**
     * @brief Test for notifyIpcDeviceDetailsStatusChange with mIpcLastPhoneDeviceId not null
     */
    @Test
    public void test_notifyIpcDeviceDetailsStatusChange_withIpcLastPhoneDeviceId() throws Exception {
        Field deviceMapOnIncoming = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);

        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcLastPhoneDeviceId");
        field.setAccessible(true);
        String mIpcLastPhoneDeviceId = "id";
        field.set(ipcPhoneServiceManager, mIpcLastPhoneDeviceId);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA)).thenReturn(false);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA_TIPO)).thenReturn(true);
        when(mIIpcPhoneServiceNotifications.getActivePhoneId()).thenReturn("id");
        ipcPhoneServiceManager.notifyIpcDeviceDetailsStatusChange("id");
    }

    /**
     * @brief Test for notifyIpcDeviceDetailsStatusChange with mIIpcPhoneServiceNotifications
     */
    @Test
    public void test_notifyIpcDeviceDetailsStatusChange_withIIpcPhoneServiceNotifications() throws Exception {
        Field deviceMapOnIncoming = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        deviceMapOnIncoming.setAccessible(true);
        deviceMapOnIncoming.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DEVICE_DATA)).thenReturn(true);
        ipcPhoneServiceManager.notifyIpcDeviceDetailsStatusChange("id");
    }

    /**
     * @brief Test for getSingleCallStatusForIpcManagerHandlerCallBack
     */
    @Test
    public void test_getSingleCallStatusForIpcManagerHandlerCallBack() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getSingleCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        method.invoke(ipcPhoneServiceManager, CallData.CALL_STATE_ACTIVE);
        method.invoke(ipcPhoneServiceManager, CallData.CALL_STATE_HOLD);
        method.invoke(ipcPhoneServiceManager, -1);
    }

    /**
     * @brief Test for getSingleCallStatusForIpcManagerHandlerCallBack with call status equals 4
     */
    @Test
    public void test_getSingleCallStatusForIpcManagerHandlerCallBack_withIncomingCall() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getSingleCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX)).thenReturn(true);
        method.invoke(ipcPhoneServiceManager, 4);
    }

    /**
     * @brief Test for getSingleCallStatusForIpcManagerHandlerCallBack with call status equals 2
     */
    @Test
    public void test_getSingleCallStatusForIpcManagerHandlerCallBack_withDialingCall() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getSingleCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX)).thenReturn(true);
        method.invoke(ipcPhoneServiceManager, 2);
    }

    /**
     * @brief Test for getSingleCallStatusForIpcManagerHandlerCallBack with call status equals 8
     */
    @Test
    public void test_getSingleCallStatusForIpcManagerHandlerCallBack_withHoldCall() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getSingleCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX)).thenReturn(true);
        method.invoke(ipcPhoneServiceManager, 8);
    }

    /**
     * @brief Test for getSingleCallStatusForIpcManagerHandlerCallBack with call hold and mIIpcPhoneServiceNotifications
     */
    @Test
    public void test_getSingleCallStatusForIpcManagerHandlerCallBack_withIIpcPhoneServiceNotifications() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getSingleCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX)).thenReturn(false);
        method.invoke(ipcPhoneServiceManager, 8);
    }

    /**
     * @brief Test for getSingleCallStatusForIpcManagerHandlerCallBack with call status equals 0
     */
    @Test
    public void test_getSingleCallStatusForIpcManagerHandlerCallBack_withActiveCall() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getSingleCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX)).thenReturn(true);
        method.invoke(ipcPhoneServiceManager, 0);
    }

    /**
     * @brief Test for getSingleCallStatusForIpcManagerHandlerCallBack with call status equals 7
     */
    @Test
    public void test_getSingleCallStatusForIpcManagerHandlerCallBack_withTerminatedCall() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getSingleCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX)).thenReturn(true);
        method.invoke(ipcPhoneServiceManager, 7);
    }

    /**
     * @brief  test case to run notifyPhoneBrowsingStatus with type 1 and mRemainingCallList not null
     */
    @Test
    public void test_notifyPhoneBrowsingStatus_withTypeOneRemainingCallList() throws Exception {
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = new ConcurrentHashMap<>();
        pendingRequestQueue.clear();
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);
        List<CallListItem> callListItems = new ArrayList<>();
        callListItems.add(mCallListItem);
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        List<CallListItem> mRemainingCallList = new ArrayList<>();
        setPrivateField("mRemainingCallList", mRemainingCallList);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(1, callListItems, mDeviceId);
    }

    /**
     * @brief  test case to run notifyPhoneBrowsingStatus
     */
    @Test
    public void test_notifyPhoneBrowsingStatus_fullListLastCall() throws Exception {
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = new ConcurrentHashMap<>();
        pendingRequestQueue.clear();
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        setPrivateField("mRemainingCallList", null);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(1, callListItems, mDeviceId);
    }

    /**
     * @brief  test case to run notifyPhoneBrowsingStatus
     */
    @Test
    public void test_notifyPhoneBrowsingStatus_favList() throws Exception {
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = new ConcurrentHashMap<>();
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        setPrivateField("mRemainingCallList", null);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(9, callListItems, mDeviceId);
    }

    /**
     * @brief  test case to run notifyPhoneBrowsingStatus with type 9 and mRemainingCallList not null
     */
    @Test
    public void test_notifyPhoneBrowsingStatus_withTypeNineRemainingCallList() throws Exception {
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = new ConcurrentHashMap<>();
        pendingRequestQueue.clear();
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);
        List<CallListItem> callListItems = new ArrayList<>();
        callListItems.add(mCallListItem);
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        when(SystemSettingsInterfaceManager.getInstance().getSystemStatus(
                PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS)).thenReturn(true);
        List<CallListItem> mRemainingCallList = new ArrayList<>();
        setPrivateField("mRemainingCallList", mRemainingCallList);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(9, callListItems, mDeviceId);
    }

    /**
     * @brief  test case to run notifyPhoneBrowsingStatus with type 6
     */
    @Test
    public void test_notifyPhoneBrowsingStatus_withTypeSix() throws Exception {
        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = new ConcurrentHashMap<>();
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(1,callListItems, mDeviceId);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIsPhoneBrowsingEnabled", true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemState", ESystemState.FULL);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        setPrivateField("mBrowsingListType", 6);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        ipcPhoneServiceManager.notifyPhoneBrowsingStatus(6, callListItems, mDeviceId);
    }

    /**
     * @brief  test case to run notifyIpcOnDeviceDetailsChange.
     */
    @Test
    public void test_notifyIpcOnDeviceDetailsChange() throws Exception {
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mIsPhoneRepetition", true);
        int infoCode = 1;
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyIpcOnDeviceDetailsChange",
                int.class, String.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        PhoneStatus phoneStatus = new PhoneStatus();
        when(mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus("deviceId")).thenReturn(phoneStatus);
        DeviceData deviceData = new DeviceData();
        when(mIIpcPhoneServiceNotifications.getDeviceDataForIpc("deviceId")).thenReturn(deviceData);
        method.invoke(ipcPhoneServiceManager, infoCode, "deviceId");
    }

    /**
     * @brief  test case to run notifyIpcOnDeviceDetailsChange with infoCode 20.
     */
    @Test
    public void test_notifyIpcOnDeviceDetailsChange_withInfoCode() throws Exception {
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mIsPhoneRepetition", true);
        int infoCode = 20;
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyIpcOnDeviceDetailsChange",
                int.class, String.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        PhoneStatus phoneStatus = mock(PhoneStatus.class);
        when(mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus("deviceId")).thenReturn(phoneStatus);
        when(phoneStatus.getPowerSignal()).thenReturn(1);
        DeviceData deviceData = new DeviceData();
        setPrivateField("mIpcManager", null);
        when(mIIpcPhoneServiceNotifications.getDeviceDataForIpc("deviceId")).thenReturn(deviceData);
        method.invoke(ipcPhoneServiceManager, infoCode, "deviceId");
    }

    /**
     * @brief  test case to run notifyIpcOnDeviceDetailsChange with phoneRepetition false.
     */
    @Test
    public void test_notifyIpcOnDeviceDetailsChange_withPhoneRepetitionFalse() throws Exception {
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        int infoCode = IpcManagerConstants.PhoneInfoCode.INCOMING_CALL;
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyIpcOnDeviceDetailsChange",
                int.class, String.class);
        method.setAccessible(true);
        setPrivateField("mIsPhoneRepetition", false);
        method.invoke(ipcPhoneServiceManager, infoCode, "deviceId");
    }

    /**
     * @brief Test case for notifyStatus PhoneRepetition changed to Present
     */
    @Test
    public void test_notifyStatus_phoneRepetitionTrue() throws Exception {
        Field ipcManagerServiceListener = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcManagerServiceListener");
        ipcManagerServiceListener.setAccessible(true);
        Object obj = ipcManagerServiceListener.get(ipcPhoneServiceManager);
        Method notifyStatus = obj.getClass().getDeclaredMethod("notifyStatus", int.class, int.class);
        notifyStatus.setAccessible(true);
        notifyStatus.invoke(obj, IPC_SETTINGS_KIND_PHONE_REPETITION, 1);
    }

    /**
     * @brief Test case for method notifyAllStatus.
     */
    @Test
    public void test_notifyAllStatus() throws Exception {
        TelematicSettingRequest telematicSettingRequest = Mockito.mock(TelematicSettingRequest.class);
        Field ipcManagerServiceListener = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcManagerServiceListener");
        ipcManagerServiceListener.setAccessible(true);
        Object obj = ipcManagerServiceListener.get(ipcPhoneServiceManager);
        Method notifyStatus = obj.getClass().getDeclaredMethod("notifyAllStatus", TelematicSettingRequest.class);
        notifyStatus.setAccessible(true);
        notifyStatus.invoke(obj, telematicSettingRequest);
    }

    /**
     * @brief Test case for notifyStatus PhoneRepetition changed to Absent
     */
    @Test
    public void test_notifyStatus_phoneRepetitionFalse() throws Exception {
        Field ipcManagerServiceListener = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcManagerServiceListener");
        ipcManagerServiceListener.setAccessible(true);
        Object obj = ipcManagerServiceListener.get(ipcPhoneServiceManager);
        Method notifyStatus = obj.getClass().getDeclaredMethod("notifyStatus", int.class, int.class);
        notifyStatus.setAccessible(true);
        notifyStatus.invoke(obj, IPC_SETTINGS_KIND_PHONE_REPETITION, 0);
    }

    /**
     * @brief Test case for notifyStatusWithRequestRes with Result Success
     */
    @Test
    public void test_notifyStatusWithRequestRes_ResultSuccess() throws Exception {
        Field ipcManagerServiceListener = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcManagerServiceListener");
        ipcManagerServiceListener.setAccessible(true);
        Object obj = ipcManagerServiceListener.get(ipcPhoneServiceManager);
        Method notifyStatusWithRequestRes = obj.getClass().getDeclaredMethod("notifyStatusWithRequestRes",
                int.class, int.class, int.class);
        notifyStatusWithRequestRes.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_NOTIFY_TELEMATIC_SETTING_CHANGE_WITH_RESULT)).thenReturn(true);
        notifyStatusWithRequestRes.invoke(obj, IPC_SETTINGS_KIND_PHONE_REPETITION, 1, IpcManagerConstants.IpcRequestResult.SUCCESS);
    }

    /**
     * @brief Test case for notifyStatusWithRequestRes with Result Failure
     */
    @Test
    public void test_notifyStatusWithRequestRes_ResultFailure() throws Exception {
        Field ipcManagerServiceListener = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcManagerServiceListener");
        ipcManagerServiceListener.setAccessible(true);
        Object obj = ipcManagerServiceListener.get(ipcPhoneServiceManager);
        Method notifyStatusWithRequestRes = obj.getClass().getDeclaredMethod("notifyStatusWithRequestRes",
                int.class, int.class, int.class);
        notifyStatusWithRequestRes.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_NOTIFY_TELEMATIC_SETTING_CHANGE_WITH_RESULT)).thenReturn(true);
        notifyStatusWithRequestRes.invoke(obj, IPC_SETTINGS_KIND_PHONE_REPETITION, 1, IpcManagerConstants.IpcRequestResult.FAILURE);
    }

    /**
     * @brief Test case for notifyStatusWithRequestRes with Vehicle not Support To Notify Ipc
     */
    @Test
    public void test_notifyStatusWithRequestRes_withVehicleNotSupportToNotifyIpc() throws Exception {
        Field ipcManagerServiceListener = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcManagerServiceListener");
        ipcManagerServiceListener.setAccessible(true);
        Object obj = ipcManagerServiceListener.get(ipcPhoneServiceManager);
        Method notifyStatusWithRequestRes = obj.getClass().getDeclaredMethod("notifyStatusWithRequestRes",
                int.class, int.class, int.class);
        notifyStatusWithRequestRes.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_NOTIFY_TELEMATIC_SETTING_CHANGE_WITH_RESULT)).thenReturn(false);
        notifyStatusWithRequestRes.invoke(obj, IPC_SETTINGS_KIND_PHONE_REPETITION, 1, IpcManagerConstants.IpcRequestResult.FAILURE);
    }

    /**
     * @brief Test case for isPhoneStatusInformationRepeated return false
     */
    @Test
    public void test_isPhoneStatusInformationRepeated_false() throws Exception {
        PhoneStatus phoneStatus = new PhoneStatus();
        PhoneStatus ipcLastPhoneStatusInformation = new PhoneStatus();
        ipcLastPhoneStatusInformation.setPowerSignal(20);
        setPrivateField("mIpcLastPhoneStatusInformation", ipcLastPhoneStatusInformation);
        setPrivateField("mIpcLastPhoneDeviceId", "1");
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("isPhoneStatusInformationRepeated",
                PhoneStatus.class, String.class);
        method.setAccessible(true);
        method.invoke(ipcPhoneServiceManager, phoneStatus, "1");
    }

    /**
     * @brief Test case for isPhoneStatusInformationRepeated return true
     */
    @Test
    public void test_isPhoneStatusInformationRepeated_true() throws Exception {
        PhoneStatus phoneStatus = new PhoneStatus();
        PhoneStatus ipcLastPhoneStatusInformation = new PhoneStatus();
        setPrivateField("mIpcLastPhoneStatusInformation", ipcLastPhoneStatusInformation);
        setPrivateField("mIpcLastPhoneDeviceId", "1");
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("isPhoneStatusInformationRepeated",
                PhoneStatus.class, String.class);
        method.setAccessible(true);
        method.invoke(ipcPhoneServiceManager, phoneStatus, "1");
    }

    /**
     * @brief Test case for notifyStatus Unknown kind
     */
    @Test
    public void test_notifyStatus_unknownKind() throws Exception {
        Field ipcManagerServiceListener = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcManagerServiceListener");
        ipcManagerServiceListener.setAccessible(true);
        Object obj = ipcManagerServiceListener.get(ipcPhoneServiceManager);
        Method notifyStatus = obj.getClass().getDeclaredMethod("notifyStatus", int.class, int.class);
        notifyStatus.setAccessible(true);
        notifyStatus.invoke(obj, IPC_SETTINGS_KIND_UNKNOWN, 0);
    }

    /**
     * @brief Test case for notifyPhonePopupDisplayInCluster
     */
    @Test
    public void test_notifyPhonePopupDisplayInCluster() throws Exception {
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        setPrivateField("mIpcPhoneServiceManagerEventHandler", mIpcPhoneServiceManagerEventHandler);
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyPhonePopupDisplayInCluster",
                boolean.class);
        method.setAccessible(true);
        method.invoke(ipcPhoneServiceManager, true);
    }

    /**
     * @brief Test case for notifyPhonePopupDisplayInCluster mIpcPhoneServiceManagerEventHandler Null
     */
    @Test
    public void test_notifyPhonePopupDisplayInClusterIpcManagerHandlerNull() throws Exception {
        setPrivateField("mIpcPhoneServiceManagerEventHandler",null);
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyPhonePopupDisplayInCluster",
                boolean.class);
        method.setAccessible(true);
        method.invoke(ipcPhoneServiceManager, false);
    }

    /**
     * @brief Test case for notifyIpcPhonePopupHandler
     */
    @Test
    public void test_notifyIpcPhonePopupHandler() throws Exception {
        ConcurrentHashMap<String, Boolean> hashMap = new ConcurrentHashMap<>();
        hashMap.put("1", true);
        hashMap.put(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER, true);
        int type = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER;
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyIpcPhonePopupHandler",
                int.class, ConcurrentHashMap.class);
        method.setAccessible(true);
        method.invoke(ipcPhoneServiceManager, type, hashMap);
    }

    /**
     * @brief Test case for notifyIpcPhonePopupHandler with hashmap null
     */
    @Test
    public void test_notifyIpcPhonePopupHandler_withHashmapnull() throws Exception {
        int type = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER;
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyIpcPhonePopupHandler",
                int.class, ConcurrentHashMap.class);
        method.setAccessible(true);
        method.invoke(ipcPhoneServiceManager, type, null);
    }

    /**
     * @brief Test case for notifyIpcPhonePopupHandler with mIpcManager null
     */
    @Test
    public void test_notifyIpcPhonePopupHandler_withIpcManagernull() throws Exception {
        ConcurrentHashMap<String, Boolean> hashMap = new ConcurrentHashMap<>();
        int type = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER;
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyIpcPhonePopupHandler",
                int.class, ConcurrentHashMap.class);
        method.setAccessible(true);
        hashMap.put(PhoneServiceConstants
                .PhoneServiceHandlerKeyData.IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER, true);
        setPrivateField("mIpcManager", null);
        method.invoke(ipcPhoneServiceManager, type, hashMap);
    }

    /**
     * @brief Test case for notifyIpcPhonePopupHandler invalid type
     */
    @Test
    public void test_notifyIpcPhonePopupHandlerlInvalidType() throws Exception {
        ConcurrentHashMap<String, Boolean> hashMap = new ConcurrentHashMap<>();
        hashMap.put("1", true);
        int type = 0;
        IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler = Mockito.mock(IpcPhoneServiceManagerEventHandler.class);
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifyIpcPhonePopupHandler",
                int.class, ConcurrentHashMap.class);
        method.setAccessible(true);
        method.invoke(ipcPhoneServiceManager, type, hashMap);
    }

    /**
     * @brief Test case for getDeviceName
     */
    @Test
    public void test_getDeviceName() throws Exception {
        Method method = ipcPhoneServiceManager.getClass().getDeclaredMethod("getDeviceName", CallData.class);
        method.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.getContactNameForNumber(mCallData)).thenReturn("");
        method.invoke(ipcPhoneServiceManager, mCallData);
    }

    /**
     * @brief Test case for notifyStatus
     */
    @Test
    public void test_notifyStatus() throws Exception {
        setPrivateField("mLastIpcRequestType",IPC_REQUEST_TYPE_PHONE_BROWSING_INFORMATION);
        Field iIpcDisplayListener = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcDisplayListener");
        iIpcDisplayListener.setAccessible(true);
        Object obj = iIpcDisplayListener.get(ipcPhoneServiceManager);
        Method notifyStatus = obj.getClass().getDeclaredMethod("notifyStatus", int.class);
        notifyStatus.setAccessible(true);
        notifyStatus.invoke(obj, 12);
    }

    /**
     * @brief Test case for notifyDisplayInfo
     */
    @Test
    public void test_notifyDisplayInfo() throws Exception {
        DisplayInformation displayInformation = Mockito.mock(DisplayInformation.class);
        Field iIpcDisplayListener = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcDisplayListener");
        iIpcDisplayListener.setAccessible(true);
        Object obj = iIpcDisplayListener.get(ipcPhoneServiceManager);
        Method notifyStatus = obj.getClass().getDeclaredMethod("notifyDisplayInfo", DisplayInformation.class);
        notifyStatus.setAccessible(true);
        notifyStatus.invoke(obj, displayInformation);
    }

    /**
     * @brief Test case for notifyDisplayInfo with IIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyDisplayInfo_iIpcPhoneServiceNotificationsNull() throws Exception {
        DisplayInformation displayInformation = Mockito.mock(DisplayInformation.class);
        setPrivateField("mIIpcPhoneServiceNotifications",null);
        Field iIpcDisplayListener = ipcPhoneServiceManager.getClass().getDeclaredField("mIpcDisplayListener");
        iIpcDisplayListener.setAccessible(true);
        Object obj = iIpcDisplayListener.get(ipcPhoneServiceManager);
        Method notifyStatus = obj.getClass().getDeclaredMethod("notifyDisplayInfo", DisplayInformation.class);
        notifyStatus.setAccessible(true);
        notifyStatus.invoke(obj, displayInformation);
    }

    /**
     * @brief Test case for setSystemState
     */
    @Test
    public void test_setSystemState() throws Exception {
        ESystemState eSystemState = ESystemState.SLEEP;
        ipcPhoneServiceManager.setSystemState(eSystemState);
    }

    /**
     * @brief Test case for notifyIpcExitBrowsing
     */
    @Test
    public void test_notifyIpcExitBrowsing() throws Exception {

        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcExitBrowsing");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcExitBrowsing with IpcManager null.
     */
    @Test
    public void test_notifyIpcExitBrowsing_ipcManagerNull() throws Exception {
        setPrivateField("mIpcManager", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcExitBrowsing");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcExitBrowsing with iIpcPhoneServiceNotifications null.
     */
    @Test
    public void test_notifyIpcExitBrowsing_withIIpcPhoneServiceNotificationsnull() throws Exception {
        setPrivateField("mIIpcPhoneServiceNotifications", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcExitBrowsing");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcShowBrowsing
     */
    @Test
    public void test_notifyIpcShowBrowsing() throws Exception {

        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcShowBrowsing");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcShowBrowsing IIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcShowBrowsing_iIpcPhoneServiceNotificationsNull() throws Exception {

        setPrivateField("mIIpcPhoneServiceNotifications", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcShowBrowsing");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcShowBrowsing with IpcManager null.
     */
    @Test
    public void test_notifyIpcShowBrowsing_ipcManagerNull() throws Exception {

        setPrivateField("mIpcManager", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcShowBrowsing");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcInformationNotAvailable
     */
    @Test
    public void test_notifyIpcInformationNotAvailable() throws Exception {

        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcInformationNotAvailable",String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager,mDeviceId);
    }

    /**
     * @brief Test case for notifyIpcInformationNotAvailable with IIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcInformationNotAvailable_iIpcPhoneServiceNotificationsNull() throws Exception {

        setPrivateField("mIIpcPhoneServiceNotifications", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcInformationNotAvailable",String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager,mDeviceId);
    }

    /**
     * @brief Test case for notifyIpcInformationNotAvailable with IpcManager null
     */
    @Test
    public void test_notifyIpcInformationNotAvailable_ipcManagerNull() throws Exception {

        setPrivateField("mIpcManager", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcInformationNotAvailable",String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager,mDeviceId);
    }

    /**
     * @brief Test case for notifyIpPhoneStatusInformationOnDisconnected
     */
    @Test
    public void test_notifyIpPhoneStatusInformationOnDisconnected() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpPhoneStatusInformationOnDisconnected",int.class,
                        String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager,12, mDeviceId);
    }

    /**
     * @brief Test case for notifyIpPhoneStatusInformationOnDisconnected with phoneStatus not null
     */
    @Test
    public void test_notifyIpPhoneStatusInformationOnDisconnected_withPhoneStatus() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpPhoneStatusInformationOnDisconnected",int.class,
                        String.class);
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIpcLastPhoneDeviceId", "mDeviceId");
        PhoneStatus phoneStatus = mock(PhoneStatus.class);
        when(mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus("mDeviceId")).thenReturn(phoneStatus);
        when(mIIpcPhoneServiceNotifications.getLastDisconnectedDeviceId()).thenReturn(1);
        DeviceData deviceData = new DeviceData();
        when(mIIpcPhoneServiceNotifications.getDeviceDataForIpc("mDeviceId")).thenReturn(deviceData);
        Map<String, Integer> mIpcNotifiedDevicesMap = new ConcurrentHashMap();
        setPrivateField("mIpcNotifiedDevicesMap", mIpcNotifiedDevicesMap);
        privateMethod.invoke(ipcPhoneServiceManager,12, "mDeviceId");
    }

    /**
     * @brief Test case for notifyIpPhoneStatusInformationOnDisconnected with mIpcManager null
     */
    @Test
    public void test_notifyIpPhoneStatusInformationOnDisconnected_withIpcManagernull() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpPhoneStatusInformationOnDisconnected",int.class,
                        String.class);
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIpcManager", null);
        PhoneStatus phoneStatus = mock(PhoneStatus.class);
        when(mIIpcPhoneServiceNotifications.getPhoneBrowsingStatus(mDeviceId)).thenReturn(phoneStatus);
        when(mIIpcPhoneServiceNotifications.getLastDisconnectedDeviceId()).thenReturn(1);
        privateMethod.invoke(ipcPhoneServiceManager,12, mDeviceId);
    }

    /**
     * @brief Test case for notifyIpPhoneStatusInformationOnDisconnected with PhoneRepetition False
     */
    @Test
    public void test_notifyIpPhoneStatusInformationOnDisconnected_withPhoneRepetitionFalse() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpPhoneStatusInformationOnDisconnected",int.class,
                        String.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mIsPhoneRepetition", false);
        privateMethod.invoke(ipcPhoneServiceManager,12, mDeviceId);
    }

    /**
     * @brief Test case for notifyClearPhone
     */
    @Test
    public void test_notifyClearPhone() throws Exception {
        ipcPhoneServiceManager.notifyClearPhone();
    }

    /**
     * @brief  test case to run notifySingleCallList with call status second phone incoming
     */
    @Test
    public void test_notifySingleCallList_secondPhoneIncoming() throws Exception {
        mCallData = new CallData(31,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifySingleCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifySingleCallList with call status multi phone ignore
     */
    @Test
    public void test_notifySingleCallList_multiPhoneIgnore() throws Exception {
        mCallData = new CallData(35,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifySingleCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief  test case to run notifySingleCallList with phoneCallList null
     */
    @Test
    public void test_notifySingleCallList_phoneCallListNull() throws Exception {
        mCallDataList = null;
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("notifySingleCallList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }


    /**
     * @brief  test case to run sortByDeviceId
     */
    @Test
    public void test_sortByDeviceId() throws Exception {
        mCallData = new CallData(CallData.CALL_STATE_INCOMING,
                "8787665544", 4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.clear();
        mCallDataList.add(mCallData);
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("sortByDeviceId", List.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, List<CallData>> callList = (ConcurrentHashMap<String,
                List<CallData>>) privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
        Assert.assertNotNull(callList);
    }

    /**
     * @brief  test case to run sortByDeviceId with call list null
     */
    @Test
    public void test_sortByDeviceId_withPhoneCallListnull() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("sortByDeviceId", List.class);
        privateMethod.setAccessible(true);
        List<CallData> callDataList = null;
        ConcurrentHashMap<String, List<CallData>> callList = (ConcurrentHashMap<String,
                List<CallData>>) privateMethod.invoke(ipcPhoneServiceManager, callDataList);
        Assert.assertNotNull(callList);
    }

    /**
     * @brief  test case to run getSortedCallList.
     */
    @Test
    public void test_getSortedCallList() throws Exception {
        for (int i = 0; i < 9; i++) {
            mCallData.setCallStatus(i);
            mCallData.setIsConference(false);
            mCallDataList.add(mCallData);
            Method privateMethod = ipcPhoneServiceManager.getClass().getDeclaredMethod("getSortedCallList", List.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
        }
    }

    /**
     * @brief Test case for resetToDefaultIfInvalidPowerSignal
     */
    @Test
    public void test_resetToDefaultIfInvalidPowerSignal() throws Exception {
        PhoneStatus phoneStatus = new PhoneStatus();
        phoneStatus.setPowerSignal(PhoneServiceConstants.RETURN_VALUE_NEGATIVE_ONE);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("resetToDefaultIfInvalidPowerSignal", PhoneStatus.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, phoneStatus);
    }

    /**
     * @brief Test case for notifyIpcClearBrowsing
     */
    @Test
    public void test_notifyIpcClearBrowsing() throws Exception {

        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcClearBrowsing");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcClearBrowsing method with iIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcClearBrowsing_withIIpcPhoneServiceNotificationsnull() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcClearBrowsing");
        privateMethod.setAccessible(true);
        setPrivateField("mIIpcPhoneServiceNotifications", null);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcClearBrowsing method with mIpcManager null
     */
    @Test
    public void test_notifyIpcClearBrowsing_withIpcManagernull() throws Exception {
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcClearBrowsing");
        privateMethod.setAccessible(true);
        setPrivateField("mIpcManager", null);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcLastMultiframeFavorite with IIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcLastMultiframeFavorite_iIpcPhoneServiceNotificationsNull() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcLastMultiframeFavorite", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcLastMultiframeFavorite
     */
    @Test
    public void test_notifyIpcLastMultiframeFavorite() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcLastMultiframeFavorite", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcFullFavoriteList with IIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcFullFavoriteList_iIpcPhoneServiceNotificationsNull() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcFullFavoriteList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcFullFavoriteList with IIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcFullFavoriteList() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcFullFavoriteList", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcFavoriteContactsUpdated with IIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcFavoriteContactsUpdated_iIpcPhoneServiceNotificationsNull() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcFavoriteContactsUpdated", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcFavoriteContactsUpdated
     */
    @Test
    public void test_notifyIpcFavoriteContactsUpdated() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcFavoriteContactsUpdated", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcEmptyFavoriteList
     */
    @Test
    public void test_notifyIpcEmptyFavoriteList() throws Exception {

        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcEmptyFavoriteList");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcEmptyFavoriteList with IIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcEmptyFavoriteList_iIpcPhoneServiceNotificationsNull() throws Exception {

        setPrivateField("mIIpcPhoneServiceNotifications", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcEmptyFavoriteList");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcEmptyFavoriteList with IpcManager null
     */
    @Test
    public void test_notifyIpcEmptyFavoriteList_ipcManagerNull() throws Exception {

        setPrivateField("mIpcManager", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcEmptyFavoriteList");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcEmptyCallList with IpcManager null
     */
    @Test
    public void test_notifyIpcEmptyCallList() throws Exception {

        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcEmptyCallList");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcEmptyCallList with IIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcEmptyCallList_iIpcPhoneServiceNotificationsNull() throws Exception {

        setPrivateField("mIIpcPhoneServiceNotifications", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcEmptyCallList");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcEmptyCallList with IpcManager null
     */
    @Test
    public void test_notifyIpcEmptyCallList_ipcManagerNull() throws Exception {

        setPrivateField("mIpcManager", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcEmptyCallList");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcFullListLastCall
     */
    @Test
    public void test_notifyIpcFullListLastCall() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcFullListLastCall", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcFullListLastCall method with IIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcFullListLastCall_withIIpcPhoneServiceNotificationsnull() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcFullListLastCall", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcBrowsingUpdateLastMultiFrameCall
     */
    @Test
    public void test_notifyIpcBrowsingUpdateLastMultiFrameCall() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcBrowsingUpdateLastMultiFrameCall", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcBrowsingUpdateLastMultiFrameCall method with IIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcBrowsingUpdateLastMultiFrameCall_withIIpcPhoneServiceNotificationsnull() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcBrowsingUpdateLastMultiFrameCall", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcBrowsingUpdateLastEntry
     */
    @Test
    public void test_notifyIpcBrowsingUpdateLastEntry() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcBrowsingUpdateLastEntry", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcBrowsingUpdateLastEntry with mIIpcPhoneServiceNotifications null
     */
    @Test
    public void test_notifyIpcBrowsingUpdateLastEntry_withIIpcPhoneServiceNotificationsnull() throws Exception {
        List<CallListItem> callListItems=new ArrayList<>();
        callListItems.add(mCallListItem);
        setPrivateField("mIIpcPhoneServiceNotifications", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcBrowsingUpdateLastEntry", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, callListItems);
    }

    /**
     * @brief Test case for notifyIpcOnClearPhone
     */
    @Test
    public void test_notifyIpcOnClearPhone() throws Exception {
        setPrivateField("mIsPhoneRepetition", true);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcOnClearPhone");
        privateMethod.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for notifyIpcOnClearPhone IpcManager null
     */
    @Test
    public void test_notifyIpcOnClearPhone_ipcManagerNull() throws Exception {
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY)).thenReturn(false);
        setPrivateField("mIsPhoneRepetition", true);
        setPrivateField("mIpcManager", null);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("notifyIpcOnClearPhone");
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager);
    }

    /**
     * @brief Test case for getMultiCallStatusForIpcManagerHandlerCallBack default case
     */
    @Test
    public void test_getMultiCallStatusForIpcManagerHandlerCallBack_default() throws Exception {

        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getMultiCallStatusForIpcManagerHandlerCallBack", int.class);
        privateMethod.setAccessible(true);
        int result = (int) privateMethod.invoke(ipcPhoneServiceManager, 44);
        Assert.assertEquals(44,result);
    }

    /**
     * @brief Test for getMultiCallStatusForIpcManagerHandlerCallBack with call status equals 21
     */
    @Test
    public void test_getMultiCallStatusForIpcManagerHandlerCallBack_withFirstActiveSecondHeld() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getMultiCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DOUBLE_CALL_WL_OR_MX)).thenReturn(false);
        method.invoke(ipcPhoneServiceManager, 21);
    }

    /**
     * @brief Test for getMultiCallStatusForIpcManagerHandlerCallBack with call status equals 23
     */
    @Test
    public void test_getMultiCallStatusForIpcManagerHandlerCallBack_withFirstActiveSecondEnd() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getMultiCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DOUBLE_CALL_WL_OR_MX)).thenReturn(true);
        method.invoke(ipcPhoneServiceManager, 23);
    }

    /**
     * @brief Test for getMultiCallStatusForIpcManagerHandlerCallBack with call status equals 8
     */
    @Test
    public void test_getMultiCallStatusForIpcManagerHandlerCallBack_withHoldCall() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getMultiCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DOUBLE_CALL_WL_OR_MX)).thenReturn(true);
        method.invoke(ipcPhoneServiceManager, 8);
    }

    /**
     * @brief Test for getMultiCallStatusForIpcManagerHandlerCallBack with call status equals 0
     */
    @Test
    public void test_getMultiCallStatusForIpcManagerHandlerCallBack_withActiveCall() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getMultiCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DOUBLE_CALL_WL_OR_MX)).thenReturn(true);
        method.invoke(ipcPhoneServiceManager, 0);
    }

    /**
     * @brief Test for getMultiCallStatusForIpcManagerHandlerCallBack with call status equals 20
     */
    @Test
    public void test_getMultiCallStatusForIpcManagerHandlerCallBack_withFirstOutgoingSecondHeld() throws Exception {
        Method method = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("getMultiCallStatusForIpcManagerHandlerCallBack", int.class);
        method.setAccessible(true);
        Field field = ipcPhoneServiceManager.getClass().getDeclaredField("mIIpcPhoneServiceNotifications");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.DOUBLE_CALL_WL_OR_MX)).thenReturn(true);
        method.invoke(ipcPhoneServiceManager, 20);
    }

    /**
     * @brief Test case for checkActiveCallAndNotifyExitBrowsing with parameter empty.
     */
    @Test
    public void test_checkActiveCallAndNotifyExitBrowsing_callDataListEmpty() throws Exception {
        mCallDataList = new ArrayList<>();
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("checkActiveCallAndNotifyExitBrowsing", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, mCallDataList);
    }

    /**
     * @brief Test case for onPhoneBrowsingListAcknowledgement.
     */
    @Test
    public void test_onPhoneBrowsingListAcknowledgement() throws Exception {
        List<CallListItem> remainingCallList=new ArrayList<>();
        remainingCallList.add(mCallListItem);
        setPrivateField("mRemainingCallList", remainingCallList);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_ACK_PHONE_BROWSING_SUPPORT)).thenReturn(true);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("onPhoneBrowsingListAcknowledgement", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mBrowsingListType", 1);
        privateMethod.invoke(ipcPhoneServiceManager, 0);
    }

    /**
     * @brief Test case for onPhoneBrowsingListAcknowledgement with mRemainingCallList size > 4.
     */
    @Test
    public void test_onPhoneBrowsingListAcknowledgement_withRemainingCallList() throws Exception {
        List<CallListItem> remainingCallList = new ArrayList<>();
        remainingCallList.add(mCallListItem);
        CallListItem mCallListItem1 = new CallListItem();
        CallListItem mCallListItem2 = new CallListItem();
        CallListItem mCallListItem3 = new CallListItem();
        CallListItem mCallListItem4 = new CallListItem();
        remainingCallList.add(mCallListItem1);
        remainingCallList.add(mCallListItem3);
        remainingCallList.add(mCallListItem2);
        remainingCallList.add(mCallListItem4);
        setPrivateField("mRemainingCallList", remainingCallList);

        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_ACK_PHONE_BROWSING_SUPPORT)).thenReturn(true);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("onPhoneBrowsingListAcknowledgement", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, 0);
    }

    /**
     * @brief Test case for onPhoneBrowsingListAcknowledgement with mBrowsingListType value 9.
     */
    @Test
    public void test_onPhoneBrowsingListAcknowledgement_withBrowsingListType() throws Exception {
        List<CallListItem> remainingCallList=new ArrayList<>();
        remainingCallList.add(mCallListItem);
        setPrivateField("mRemainingCallList", remainingCallList);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_ACK_PHONE_BROWSING_SUPPORT)).thenReturn(true);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("onPhoneBrowsingListAcknowledgement", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mBrowsingListType", 9);
        privateMethod.invoke(ipcPhoneServiceManager, 0);
    }

    /**
     * @brief Test case for onPhoneBrowsingListAcknowledgement with mBrowsingListType value not 1 or 9.
     */
    @Test
    public void test_onPhoneBrowsingListAcknowledgement_withBrowsingListTypeDefault() throws Exception {
        List<CallListItem> remainingCallList=new ArrayList<>();
        remainingCallList.add(mCallListItem);
        setPrivateField("mRemainingCallList", remainingCallList);
        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_ACK_PHONE_BROWSING_SUPPORT)).thenReturn(true);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("onPhoneBrowsingListAcknowledgement", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mBrowsingListType", 2);
        privateMethod.invoke(ipcPhoneServiceManager, 0);
    }

    /**
     * @brief Test case for onPhoneBrowsingListAcknowledgement with acknowledgment value not 0.
     */
    @Test
    public void test_onPhoneBrowsingListAcknowledgement_withAcknowledgmentNotZero() throws Exception {
        List<CallListItem> mIpcPendingBrowsingList=new ArrayList<>();
        mIpcPendingBrowsingList.add(mCallListItem);
        setPrivateField("mIpcPendingBrowsingList", mIpcPendingBrowsingList);

        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_ACK_PHONE_BROWSING_SUPPORT)).thenReturn(true);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("onPhoneBrowsingListAcknowledgement", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mBrowsingListType", 1);
        privateMethod.invoke(ipcPhoneServiceManager, 1);
    }

    /**
     * @brief Test case for onPhoneBrowsingListAcknowledgement with mIpcPendingBrowsingList not null.
     */
    @Test
    public void test_onPhoneBrowsingListAcknowledgement_withIpcPendingBrowsingList() throws Exception {
        List<CallListItem> mIpcPendingBrowsingList=new ArrayList<>();
        mIpcPendingBrowsingList.add(mCallListItem);
        setPrivateField("mIpcPendingBrowsingList", mIpcPendingBrowsingList);

        setPrivateField("mIIpcPhoneServiceNotifications", mIIpcPhoneServiceNotifications);
        when(mIIpcPhoneServiceNotifications.checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_ACK_PHONE_BROWSING_SUPPORT)).thenReturn(true);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("onPhoneBrowsingListAcknowledgement", int.class);
        privateMethod.setAccessible(true);
        setPrivateField("mBrowsingListType", 1);
        setPrivateField("mDeviceId", "mDeviceId");

        ConcurrentHashMap<String, Map<Integer, List<CallListItem>>> pendingRequestQueue = new ConcurrentHashMap<>();
        Map<Integer, List<CallListItem>> pendingDevice = new ConcurrentHashMap<>();
        List<CallListItem> pendingCallList = new ArrayList<>();
        CallListItem pendingItem = Mockito.mock(CallListItem.class);
        pendingCallList.add(pendingItem);
        pendingDevice.put(PhoneServiceConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, pendingCallList);
        pendingRequestQueue.put("mDeviceId", pendingDevice);
        setPrivateField("mPendingRequestQueue", pendingRequestQueue);
        privateMethod.invoke(ipcPhoneServiceManager, 0);
    }

    /**
     * @brief Test case for isRepeatedCallStatusNotification returns true.
     */
    @Test
    public void test_isRepeatedCallStatusNotificationReturnTrue() throws Exception {
        HashMap<String, Integer> lastNotifiedCallStatus = new HashMap<>();
        String contactNumber = "198";
        int infoCode = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_OUTGOING_CALL;
        lastNotifiedCallStatus.put("198", infoCode);
        setPrivateField("mLastNotifiedCallStatus", lastNotifiedCallStatus);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("isRepeatedCallStatusNotification", int.class, String.class);
        privateMethod.setAccessible(true);
        boolean result = (Boolean) privateMethod.invoke(ipcPhoneServiceManager, infoCode, contactNumber);
        Assert.assertTrue(result);
    }

    /**
     * @brief Test case for isRepeatedCallStatusNotification returns false.
     */
    @Test
    public void test_isRepeatedCallStatusNotificationReturnFalse() throws Exception {
        HashMap<String, Integer> lastNotifiedCallStatus = new HashMap<>();
        String contactNumber = "198";
        int lastInfoCode = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_OUTGOING_CALL;
        int infoCode = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_ACTIVE_CALL;
        //1 - 36 to be iterated
        lastNotifiedCallStatus.put("198", lastInfoCode);
        setPrivateField("mLastNotifiedCallStatus", lastNotifiedCallStatus);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("isRepeatedCallStatusNotification", int.class, String.class);
        privateMethod.setAccessible(true);
        boolean result = (Boolean) privateMethod.invoke(ipcPhoneServiceManager, infoCode, contactNumber);
        Assert.assertFalse(result);
    }

    /**
     * @brief Test case for validateAndNotifyIpcCallStatus.
     */
    @Test
    public void test_validateAndNotifyIpcCallStatus() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callDataList.add(callData);
        HashMap<String, Integer> lastNotifiedCallStatus = new HashMap<>();
        setPrivateField("mLastNotifiedCallStatus", lastNotifiedCallStatus);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("validateAndNotifyIpcCallStatus", String.class, int.class, List.class);
        privateMethod.setAccessible(true);
        setPrivateField("sContext", mContext);
        Resources value = mock(Resources.class);
        when(mContext.getResources()).thenReturn(value);
        when(value.getIdentifier("cluster_calling_text", "string",
                "hmi.common.resources")).thenReturn(1);

        for (int callStatus = 1; callStatus < 37; callStatus++) {
            privateMethod.invoke(ipcPhoneServiceManager, "198", callStatus, callDataList);
        }
    }

    /**
     * @brief Test case for validateAndNotifyIpcCallStatus method with RepeatedCallStatusNotification true.
     */
    @Test
    public void test_validateAndNotifyIpcCallStatus_withRepeatedCallStatusNotification() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callDataList.add(callData);
        HashMap<String, Integer> lastNotifiedCallStatus = new HashMap<>();
        Field field = IpcPhoneServiceManager.class.getDeclaredField("mLastNotifiedCallStatus");
        field.setAccessible(true);
        field.set(ipcPhoneServiceManager, lastNotifiedCallStatus);
        lastNotifiedCallStatus.put("AA", 1);
        Method privateMethod = ipcPhoneServiceManager.getClass()
                .getDeclaredMethod("validateAndNotifyIpcCallStatus", String.class, int.class, List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(ipcPhoneServiceManager, "AA", 1, callDataList);
    }

    /**
     * @brief Test case for notifyIpcDialState.
     */
    @Test
    public void test_notifyIpcDialState() throws Exception {
        ipcPhoneServiceManager.notifyIpcDialState(mCallDataList);
    }
}