/**
 * @file      DeviceSettingsModelTest.java
 * @brief     Test class for DeviceSettings functionalities.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Ajithkumar A.V
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.app.Application;
import android.content.Context;
import android.content.res.Resources;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief This is the test class used to handle the DeviceSettings details.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({BidiFormatter.class, LogUtility.class, DeviceServiceInterface.class, PopupManager.class,
        PhoneBaseModel.class, PhoneBookModel.class, PopupServicePresenter.class, ScreenResolution.class,
        PhoneCallbackManagerModel.class, PhoneServiceInterface.class,  DeviceDetailsModel.class,})
public class DeviceSettingsModelTest {
    /*
     * Instance of device Id
     */
    private String deviceId = "xxxaaa";

    /**
     * Instance of Context class.
     */
    private DeviceData mDeviceData;

    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     *Represents Screen active status.
     */
    private boolean  mActive=false;

    /**
     * Represents the PhoneService.
     */
    private String mService = "mPhoneServiceInterface";

    /**
     * Represents the  Device manager service.
     */
    private String mDeviceService = "mDeviceServiceInterface";

    /**
     * Instance of Device manager service.
     */
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * Instance of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * Instance of DeviceSettingsModel
     */
    private DeviceSettingsModel mdeviceSettingsModel;

    /**
     * Instance of IDeviceDataStatusChange interface.
     */
    @Mock
    private IDeviceSettingsModel.IDeviceDataStatusChange mDeviceDataChangeListener;

    /**
     * Instance of Resources.
     */
    @Mock
    private Resources mResources;

    /**
     * Instance of ListData.
     */
    @Mock
    private ListData mListData;
    private LogUtility mLogUtility;
    private PhoneCallbackManagerModel mPhoneCallbackManagerModel;
    private DeviceDetailsModel mDeviceDetailsModel;
    private Resources resources;
    private PhoneBaseModel mPhoneBaseModel;
    private PhoneBookModel mPhoneBookModel;
    private PopupServicePresenter mPopupServicePresenter;
    private ScreenResolution mScreenResolution;
    private PopupManager mPopupManager;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setup()throws  Exception{
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(PopupServicePresenter.class);
        PowerMockito.mockStatic(PhoneBookModel.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        PowerMockito.mockStatic(DeviceServiceInterface.class);
        PowerMockito.mockStatic(PhoneCallbackManagerModel.class);
        PowerMockito.mockStatic(PhoneServiceInterface.class);
        PowerMockito.mockStatic(DeviceDetailsModel.class);
        mLogUtility = mock(LogUtility.class);
        mPopupManager = mock(PopupManager.class);
        mScreenResolution = mock(ScreenResolution.class);
        mPopupServicePresenter = mock(PopupServicePresenter.class);
        mPhoneBookModel = mock(PhoneBookModel.class);
        mDeviceServiceInterface = mock(DeviceServiceInterface.class);
        mPhoneBaseModel = mock(PhoneBaseModel.class);
        mPhoneCallbackManagerModel = mock(PhoneCallbackManagerModel.class);
        mPhoneServiceInterface = mock(PhoneServiceInterface.class);
        mDeviceDetailsModel = mock(DeviceDetailsModel.class);
        when(DeviceServiceInterface.getInstance())
                .thenReturn(mDeviceServiceInterface);
        when(PhoneCallbackManagerModel.getInstance())
                .thenReturn(mPhoneCallbackManagerModel);
        when(PhoneServiceInterface.getInstance())
                .thenReturn(mPhoneServiceInterface);
        when(DeviceDetailsModel.getInstance())
                .thenReturn(mDeviceDetailsModel);
        when(PhoneBaseModel.getInstance())
                .thenReturn(mPhoneBaseModel);
        when(PhoneBookModel.getInstance())
                .thenReturn(mPhoneBookModel);
        when(PopupServicePresenter.getInstance(any()))
                .thenReturn(mPopupServicePresenter);
        when(ScreenResolution.getInstance(any()))
                .thenReturn(mScreenResolution);
        when(PopupManager.getInstance())
                .thenReturn(mPopupManager);

        when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        when(mContext.getResources()).thenReturn(mResources);
        mdeviceSettingsModel = (DeviceSettingsModel) DeviceSettingsModel.getInstance(mContext);
        mdeviceSettingsModel =  (DeviceSettingsModel) DeviceSettingsModel.getInstance(mContext);
        Field phoneService = mdeviceSettingsModel.getClass().getDeclaredField(mService);
        phoneService.setAccessible(true);
        phoneService.set(mdeviceSettingsModel, mPhoneServiceInterface);

        Field deviceService = mdeviceSettingsModel.getClass().getDeclaredField(mDeviceService);
        deviceService.setAccessible(true);
        deviceService.set(mdeviceSettingsModel, mDeviceServiceInterface);

        mDeviceData =new DeviceData();
        mDeviceData.setDeviceId("45788");
        BidiFormatter bidiFormatter=mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap=new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,0);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE,7);
        profileMap.put(PhoneHmiConstants.KEY_AVRCP_PROFILE,8);
        profileMap.put(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,4);
        profileMap.put(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,5);
        profileMap.put(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,6);
        mDeviceData.setProfileMap(profileMap);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = DeviceSettingsModel.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mdeviceSettingsModel);
    }

    /**
     * @brief Test function used to set device data status change listener object.
     */
    @Test
    public void setStatusChangeListener() {
        mdeviceSettingsModel.setStatusChangeListener(mDeviceDataChangeListener);
    }

    /**
     * @brief Test function used to get Screen status.
     */
    @Test
    public void test_getPhoneStatus(){
        assertEquals(mActive,mdeviceSettingsModel.getPhoneStatus());
    }

    /**
     * @brief Test function used to test getDeviceSettingList.
     */
    @Test
    public void test_getDeviceSettingsList(){

        mdeviceSettingsModel.getDeviceSettingsList(mDeviceData);
    }

    /**
     * @brief Test function used to test getDeviceDndSettingList.
     */

    @Test
    public void test_getDeviceDndSettingsList(){
        mdeviceSettingsModel.getDeviceDndSettingsList();
    }

    /**
     * @brief Test function used to test both setter and getter of DeviceData.
     */
    @Test
    public void test_SelectedDevice(){
        mListData.setDeviceData(mDeviceData);
        mdeviceSettingsModel.setSelectedDevice(mListData);
        assertEquals(mListData,mdeviceSettingsModel.getSelectedDevice());
    }
    /**
         * @brief Test function used to test both setter and getter of DndGlobalSatus.
         */
    @Test
    public void test_DndGlobalStatus(){
        mdeviceSettingsModel.setDndGlobalStatus(mActive);
        assertEquals(mActive,mdeviceSettingsModel.getDndGlobalStatus());
    }

    /**
     * @brief Test function used to test changeDeviceConnectionStatus.
     */
    @Test
    public void test_changeDeviceConnectionStatus() {
        mActive = true;
        mdeviceSettingsModel.changeDeviceConnectionStatus(deviceId, mActive);
        verify(mDeviceServiceInterface, atLeastOnce()).changeDeviceConnectionStatus(deviceId, mActive);
    }

    /**
     * @brief Test function used to test onDeviceDeletion.
     */
    @Test
    public void test_onDeviceDeletion() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        String deviceId = "test";
        Method method = DeviceSettingsModel.class.getDeclaredMethod("onDeviceDeletion", String.class, boolean.class, DeviceData.class);
        method.setAccessible(true);
        method.invoke(mdeviceSettingsModel,deviceId, false, mDeviceData);
    }

    /**
     * @brief Test function used to test onDeviceDeletion when device id is null
     */
    @Test
    public void test_onDeviceDeletionNull() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        String deviceId = null;
        Method method = DeviceSettingsModel.class.getDeclaredMethod("onDeviceDeletion", String.class, boolean.class, DeviceData.class);
        method.setAccessible(true);
        method.invoke(mdeviceSettingsModel,deviceId, false, mDeviceData);
    }

    /**
     * @brief Test function used to test showDeviceDeletionPopUp.
     */
    @Test
    public void test_showDeviceDeletionPopUp() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        String deviceId = "test";
        Method method = DeviceSettingsModel.class.getDeclaredMethod("showDeviceDeletionPopUp", String.class, boolean.class, DeviceData.class);
        method.setAccessible(true);
        method.invoke(mdeviceSettingsModel,deviceId, false, mDeviceData);
    }

    /**
     * @brief Test function used to test showDeviceDeletionPopUp when device id is null
     */
    @Test
    public void test_showDeviceDeletionPopUpNull() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        String deviceId = null;
        Method method = DeviceSettingsModel.class.getDeclaredMethod("showDeviceDeletionPopUp", String.class, boolean.class, DeviceData.class);
        method.setAccessible(true);
        method.invoke(mdeviceSettingsModel,deviceId, false, mDeviceData);
    }

    /**
     * @brief Test function used to test getProjectionProfile.
     */
    @Test
    public void test_getProjectionProfile() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = DeviceSettingsModel.class.getDeclaredMethod("getProjectionProfile", DeviceData.class);
        method.setAccessible(true);
        method.invoke(mdeviceSettingsModel, mDeviceData);
    }

    /**
     * @brief Test function used to test getProjectionProfile when device data is null.
     */
    @Test
    public void test_getProjectionProfileNull() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        DeviceData deviceData = null;
        Method method = DeviceSettingsModel.class.getDeclaredMethod("getProjectionProfile", DeviceData.class);
        method.setAccessible(true);
        method.invoke(mdeviceSettingsModel, deviceData);
    }
    /**
     * @brief Test function used to test rebindSuccessDeviceManager.
     */

    @Test
    public void test_rebindSuccessDeviceManager(){
        mdeviceSettingsModel.rebindSuccessDeviceManager();
    }

    /**
     * @brief test Function to test set Global Dnd Status.
     */
    @Test
    public void test_setGlobalDndStatus() throws  Exception {
        boolean status = true;
        mdeviceSettingsModel.setGlobalDndStatus(status);
        verify(mDeviceServiceInterface,atLeastOnce()).setGlobalDndStatus(status);
    }

    /**
     * @brief Test function to test unPairing a device of specific device id.
     */
    @Test
    public void test_unPairDevice()throws Exception{
        mdeviceSettingsModel.unPairDevice(deviceId);
        verify(mDeviceServiceInterface,atLeastOnce()).unPairDevice(deviceId);
    }

    /**
     * @brief Test function to test  add listener of CallbackManager.
     */
    @Test
    public void test_addCallBackListener(){
        mdeviceSettingsModel.addListener();

    }

    /**
     * @brief Test function to test remove listener of CallbackManager.
     */
    @Test
    public void test_removeCallbackListener(){
        mdeviceSettingsModel.removeListener();

    }

    /**
     * @brief Test function to test notifying device enable phone status service
     */
    @Test
    public void test_changeProfileEnableStatus() {
        boolean status = true;
        mdeviceSettingsModel.changeProfileEnableStatus(deviceId, PhoneHmiConstants.KEY_HFP_PROFILE,
                status,true);
        verify(mDeviceServiceInterface,atLeastOnce()).changeProfileEnableStatus(deviceId,
                PhoneHmiConstants.KEY_HFP_PROFILE, status,true);
    }

    /**
     * @brief Test function to trigger when DND status changed in DND settings
     */
    @Test
    public void test_setDndStatus() {
        boolean status = true;
        mdeviceSettingsModel.setDndStatus(deviceId,status);
        verify(mDeviceServiceInterface,atLeastOnce()).setDndStatus(deviceId,status);
    }

    /**
     * @brief Test function to trigger when auto reply option changed in DND settings
     */
    @Test
    public void test_setAutoReplyStatus() {
        boolean status = true;
        mdeviceSettingsModel.setAutoReplyStatus(deviceId,status);
        verify(mDeviceServiceInterface, atLeastOnce()).setAutoReplyStatus(deviceId,status);

    }

    /**
     * @brief Test function to test triggering when auto reply option changed in DND settings
     */
    @Test
    public void test_setAutoReplyOptionStatus() {
        int type = 1;
        mdeviceSettingsModel.setAutoReplyOptionStatus(deviceId,type);
        verify(mDeviceServiceInterface, atLeastOnce()).setAutoReplyType(deviceId,type);

    }

    /**
     * @brief Test function to test triggering when auto reply message option changed in DND settings.
     */
    @Test
    public void test_setAutoReplyMsgOptionStatus() {
        int type = 1;
        mdeviceSettingsModel.setAutoReplyMsgOptionStatus(deviceId,type);
        verify(mDeviceServiceInterface, atLeastOnce()).setAutoReplyMsgOptionStatus(deviceId, type);
    }

    /**
     * @brief Test function used to get global DND status.
     */
    @Test
    public void test_getGlobalDndStatus() {
        boolean status = true;
        when(mDeviceServiceInterface.getGlobalDndStatus()).thenReturn(status);
        assertEquals(status, mdeviceSettingsModel.getGlobalDndStatus());
    }

    /**
     * @brief Test function used to update custom message for a particular device.
     */
    @Test
    public void test_setAutoReplyMessage() {
        String message = " this is auto reply message";
        mdeviceSettingsModel.setAutoReplyMessage(mDeviceData);
        verify(mDeviceServiceInterface, atLeastOnce()).setCustomAutoReplyMessage(mDeviceData);
    }

    /**
     * @brief Test function to notify the device data status changes.
     */
    @Test
    public void test_onDeviceDataStatusChanged()throws  Exception{
        int mListId = 1;
        String mListName = "list";
        int mListType = 3;
        ListData mListData=new ListData(mListId,mListName,mListType,true);

        List<String> mlist = new ArrayList<>();
        mlist.add("abc");
        mlist.add("bcd");
//        DeviceData mdeviceData = new DeviceData("abc","bcd",mlist);
        mListData.setDeviceData(mDeviceData);
        Field phoneService = mdeviceSettingsModel.getClass().getDeclaredField("mListData");
        phoneService.setAccessible(true);
        phoneService.set(mdeviceSettingsModel, mListData);
        Field phoneService1 = mdeviceSettingsModel.getClass()
                .getDeclaredField("mIDeviceDataStatusChangeListener");
        phoneService1.setAccessible(true);
        phoneService1.set(mdeviceSettingsModel,mDeviceDataChangeListener);
        mdeviceSettingsModel.onDeviceDataStatusChanged(mListData.getDeviceData());
    }

    /**
     * @brief Test function to notify the device data status change with different deviceId.
     */
    @Test
    public void test_onDeviceDataStatusChanged_different_deviceId()throws  Exception{
        int mListId = 1;
        String mListName = "list";
        int mListType = 3;
        ListData mListData=new ListData(mListId,mListName,mListType,true);

        List<String> mlist = new ArrayList<>();
        mlist.add("abc");
        mlist.add("bcd");
        DeviceData mdeviceData = new DeviceData("abc","bcd",mlist);
        mListData.setDeviceData(mdeviceData);
        Field phoneService = mdeviceSettingsModel.getClass().getDeclaredField("mListData");
        phoneService.setAccessible(true);
        phoneService.set(mdeviceSettingsModel, mListData);
        Field phoneService1 = mdeviceSettingsModel.getClass()
                .getDeclaredField("mIDeviceDataStatusChangeListener");
        phoneService1.setAccessible(true);
        phoneService1.set(mdeviceSettingsModel,mDeviceDataChangeListener);
        DeviceData deviceData = new DeviceData("abc","bcdd",mlist);
        mdeviceSettingsModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test function to notify the device data status change with null deviceData.
     */
    @Test
    public void test_onDeviceDataStatusChanged_deviceDataNull()throws  Exception{
        int mListId = 1;
        String mListName = "list";
        int mListType = 3;
        ListData mListData=new ListData(mListId,mListName,mListType,true);

        List<String> mlist = new ArrayList<>();
        mlist.add("abc");
        mlist.add("bcd");
        DeviceData mdeviceData = new DeviceData("abc","bcd",mlist);
        mListData.setDeviceData(mdeviceData);
        Field phoneService = mdeviceSettingsModel.getClass().getDeclaredField("mListData");
        phoneService.setAccessible(true);
        phoneService.set(mdeviceSettingsModel, mListData);
        Field phoneService1 = mdeviceSettingsModel.getClass()
                .getDeclaredField("mIDeviceDataStatusChangeListener");
        phoneService1.setAccessible(true);
        phoneService1.set(mdeviceSettingsModel,mDeviceDataChangeListener);
        DeviceData deviceData = new DeviceData("abc","bcdd",mlist);
        mdeviceSettingsModel.onDeviceDataStatusChanged(null);
    }

    /**
     * @brief Test function to test notifying device charge only mode status service.
     */
    @Test
    public void test_changeChargeOnlyMode() {
        boolean status = true;
        mdeviceSettingsModel.changeChargeOnlyMode(deviceId, status, true);
        verify(mDeviceServiceInterface,atLeastOnce()).changeChargeOnlyMode(deviceId, status, true);
    }

    /**
     * @brief Test function to notify the global DND status changes.
     */
    @Test
    public void test_onGlobalDndStatusChange() throws Exception {
        boolean status = true;
        Field phoneService = mdeviceSettingsModel.getClass()
                .getDeclaredField("mIDeviceDataStatusChangeListener");
        phoneService.setAccessible(true);
        phoneService.set(mdeviceSettingsModel, mDeviceDataChangeListener);
        mdeviceSettingsModel.onGlobalDndStatusChange(status);
        verify(mDeviceDataChangeListener, atLeastOnce()).onGlobalDndStatusChange(status);
    }

    /**
     * @brief Test function to notify the global DND status change with null value.
     */
    @Test
    public void test_onGlobalDndStatusChange_null() throws Exception {
        boolean status = true;
        Field phoneService = mdeviceSettingsModel.getClass()
                .getDeclaredField("mIDeviceDataStatusChangeListener");
        phoneService.setAccessible(true);
        phoneService.set(mdeviceSettingsModel, null);
        mdeviceSettingsModel.onGlobalDndStatusChange(status);
    }

    /**
     * @brief Test function for deleting the phone data.
     */
    @Test
    public void test_deletePhoneData() {
        mdeviceSettingsModel.deletePhoneData(deviceId);
        verify(mPhoneServiceInterface,atLeastOnce()).deleteContactsData(deviceId);
        verify(mPhoneServiceInterface,atLeastOnce()).deleteRecentsData(deviceId);
    }

    /**
     * @brief Test function for requesting PBAP connection status change.
     */
    @Test
    public void test_requestPbapConnectionChange() {
        boolean connectionStatus = true;
        mdeviceSettingsModel.requestPbapConnectionChange(deviceId, connectionStatus);
        verify(mDeviceServiceInterface,atLeastOnce()).requestPbapConnectionChange(deviceId, connectionStatus);
    }

    /**
     * @brief Test function used to set custom message screen active status.
     */
    @Test
    public void test_customMessageScreenActive() {
        mdeviceSettingsModel.setIsCustomMessageScreenActive(mActive);
        assertEquals(mActive,mdeviceSettingsModel.getIsCustomMessageScreenActive());
    }

    /**
     * @brief Test method used to check any profile is enabled or not.
     */
    @Test
    public void test_checkDeviceProfileEnableStatus_false() {
        boolean deviceProfileEnabledStatus = false;
        assertEquals(deviceProfileEnabledStatus, mdeviceSettingsModel.checkDeviceProfileEnableStatus(mDeviceData));
    }

    /**
     * @brief Test method used to check any profile is enabled or not.
     */
    @Test
    public void test_checkDeviceProfileEnableStatus_true() {
        boolean deviceProfileEnabledStatus = mDeviceData.getProfileEnableStatus().get(PhoneHmiConstants
                .KEY_HFP_PROFILE);
        assertEquals(deviceProfileEnabledStatus, mdeviceSettingsModel.checkDeviceProfileEnableStatus(mDeviceData));
    }

    /**
     *  @brief Test method used to check any profile is connected or not.
     */
    @Test
    public void test_checkDeviceProfileConnectionStatus_false() {
        boolean deviceConnectionStatus = false;
        assertEquals(deviceConnectionStatus, mdeviceSettingsModel.checkDeviceProfileConnectionStatus(mDeviceData));
    }

    /**
     *  @brief This method is used to check any profile is connected or not.
     */
    @Test
    public void test_checkDeviceProfileConnectionStatus_true() {
        boolean deviceConnectionStatus = mDeviceData.getProfileEnableStatus().get(PhoneHmiConstants
                .KEY_HFP_PROFILE);
        assertEquals(deviceConnectionStatus, mdeviceSettingsModel.checkDeviceProfileConnectionStatus(mDeviceData));
    }

    /**
     *  @brief This method is used to check any profile is connected or not when device data is null
     */
    @Test
    public void test_checkDeviceProfileConnectionStatusNull() {
        boolean deviceConnectionStatus = mDeviceData.getProfileEnableStatus().get(PhoneHmiConstants
                .KEY_HFP_PROFILE);
        assertEquals(deviceConnectionStatus, mdeviceSettingsModel.checkDeviceProfileConnectionStatus(null));
    }
    /**
     * @brief Test function used to test SetStatusChangeListener.
     */
    @Test
    public void testSetStatusChangeListener() throws Exception {
        mdeviceSettingsModel.setStatusChangeListener( null);
    }
    /**
     * @brief Test function used to test AddListener(.
     */
    @Test
    public void testAddListener() throws Exception {
        mdeviceSettingsModel.addListener();
    }
    /**
     * @brief Test function used to test RemoveListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        mdeviceSettingsModel.removeListener();
    }

    /**
     * @brief Test function used to test getDeviceSettingList.
     */
    @Test
    public void testGetDeviceSettingsList() throws Exception {
        List<ListData> result = mdeviceSettingsModel.getDeviceSettingsList(mDeviceData);
        Assert.assertNotEquals(Arrays.<ListData>asList(new ListData(0, "listName", 0,
                true)), result);
    }

    /**
     * @brief Test function used to test getDeviceSettingList when device data is null.
     */
    @Test
    public void testGetDeviceSettingsListNull() throws Exception {
        List<ListData> result = mdeviceSettingsModel.getDeviceSettingsList(null);
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Test function used to test GetDeviceDndSettingsList.
     */
    @Test
    public void testGetDeviceDndSettingsList() throws Exception {
        List<String> mlist = new ArrayList<>();
        mlist.add("abc");
        mlist.add("bcd");
        DeviceData mdeviceData = new DeviceData("abc","bcd",mlist);
        mListData.setDeviceData(mdeviceData);
        Field phoneService = mdeviceSettingsModel.getClass().getDeclaredField("mListData");
        phoneService.setAccessible(true);
        phoneService.set(mdeviceSettingsModel, mListData);
        List<ListData> result = mdeviceSettingsModel.getDeviceDndSettingsList();
        Assert.assertNotEquals(Arrays.<ListData>asList(new ListData(0, "listName",
                0,true)), result);
    }
    /**
     * @brief Test function used to test ChangeDeviceConnectionStatus.
     */
    @Test
    public void testChangeDeviceConnectionStatus() throws Exception {
        mdeviceSettingsModel.changeDeviceConnectionStatus("deviceId", true);
    }
    /**
     * @brief Test function used to test SetGlobalDndStatus.
     */
    @Test
    public void testSetGlobalDndStatus() throws Exception {
        mdeviceSettingsModel.setGlobalDndStatus(true);
    }
    /**
     * @brief Test function used to test UnPairDevice.
     */
    @Test
    public void testUnPairDevice() throws Exception {
        mdeviceSettingsModel.unPairDevice(deviceId);
    }

    /**
     * @brief Test function used to test UnPairDevice when device id is null
     */
    @Test
    public void testUnPairDeviceNull() throws Exception {
        mdeviceSettingsModel.unPairDevice(null);
    }

    /**
     * @brief Test function used to test ChangeProfileEnableStatus.
     */
    @Test
    public void testChangeProfileEnableStatus() throws Exception {
        mdeviceSettingsModel.changeProfileEnableStatus(deviceId, 0, true,
                true);
    }
    /**
     * @brief Test function used to test SetDndStatus.
     */
    @Test
    public void testSetDndStatus() throws Exception {
        mdeviceSettingsModel.setDndStatus(deviceId, true);
    }
    /**
     * @brief Test function used to test SetAutoReplyStatus.
     */
    @Test
    public void testSetAutoReplyStatus() throws Exception {
        mdeviceSettingsModel.setAutoReplyStatus(deviceId, true);
    }
    /**
     * @brief Test function used to test SetAutoReplyOptionStatus.
     */
    @Test
    public void testSetAutoReplyOptionStatus() throws Exception {
        mdeviceSettingsModel.setAutoReplyOptionStatus(deviceId, 0);
    }
    /**
     * @brief Test function used to test SetAutoReplyMsgOptionStatus.
     */
    @Test
    public void testSetAutoReplyMsgOptionStatus() throws Exception {
        mdeviceSettingsModel.setAutoReplyMsgOptionStatus(deviceId, 0);
    }
    /**
     * @brief Test function used to test GetGlobalDndStatus.
     */
    @Test
    public void testGetGlobalDndStatus() throws Exception {
        when(mDeviceServiceInterface.getGlobalDndStatus()).thenReturn(true);

        boolean result = mdeviceSettingsModel.getGlobalDndStatus();
        Assert.assertEquals(true, result);
    }
    /**
     * @brief Test function used to test SetAutoReplyMessage.
     */
    @Test
    public void testSetAutoReplyMessage() throws Exception {
        mdeviceSettingsModel.setAutoReplyMessage(mDeviceData);
    }
    /**
     * @brief Test function used to test OnAudioGatewayStateChanged.
     */
    @Test
    public void testOnAudioGatewayStateChanged() throws Exception {
        mdeviceSettingsModel.onAudioGatewayStateChanged(mDeviceData);
    }
    /**
     * @brief Test function used to test OnSupportedProfileListChanged.
     */
    @Test
    public void testOnSupportedProfileListChanged() throws Exception {
        mdeviceSettingsModel.onSupportedProfileListChanged(mDeviceData);
    }
    /**
     * @brief Test function used to test OnActivePhoneChanged.
     */
    @Test
    public void testOnActivePhoneChanged() throws Exception {
        mdeviceSettingsModel.onActivePhoneChanged(deviceId);
    }
    /**
     * @brief Test function used to test OnHfpConnectionStatusChanged.
     */
    @Test
    public void testOnHfpConnectionStatusChanged() throws Exception {
        mdeviceSettingsModel.onHfpConnectionStatusChanged(deviceId, 0);
    }
    /**
     * @brief Test function used to test OnPbapConnectionStatusChanged.
     */
    @Test
    public void testOnPbapConnectionStatusChanged() throws Exception {
        mdeviceSettingsModel.onPbapConnectionStatusChanged(deviceId, 0);
    }
    /**
     * @brief Test function used to test OnA2dpConnectionStatusChanged.
     */
    @Test
    public void testOnA2dpConnectionStatusChanged() throws Exception {
        mdeviceSettingsModel.onA2dpConnectionStatusChanged(deviceId, 0);
    }
    /**
     * @brief Test function used to test OnProjectionConnectionStatusChanged.
     */

    @Test
    public void testOnProjectionConnectionStatusChanged() throws Exception {
        mdeviceSettingsModel.onProjectionConnectionStatusChanged(deviceId, 0, 0);
    }
    /**
     * @brief Test function used to test BtDeviceCapabilitiesChange.
     */
    @Test
    public void testOnBtDeviceCapabilitiesChanged() throws Exception {
        mdeviceSettingsModel.onBtDeviceCapabilitiesChanged(deviceId);
    }
    /**
     * @brief Test function used to test ChangeChargeOnlyMode.
     */
    @Test
    public void testChangeChargeOnlyMode() throws Exception {
        mdeviceSettingsModel.changeChargeOnlyMode(deviceId, true, true);
    }
    /**
     * @brief Test function used to test OnGlobalDndStatusChange.
     */
    @Test
    public void testOnGlobalDndStatusChange() throws Exception {
        mdeviceSettingsModel.onGlobalDndStatusChange(true);
    }
    /**
     * @brief Test function used to test DeletePhoneData.
     */
    @Test
    public void testDeletePhoneData() throws Exception {
        mdeviceSettingsModel.deletePhoneData(deviceId);
    }

    /**
     * @brief Test function used to test UserConnectedDevices.
     */
    @Test
    public void testUserConnectedDevices() throws Exception {
        mdeviceSettingsModel.userConnectedDevices(deviceId, true);
    }

    /**
     * @brief Test function used to test RequestPbapConnectionChange.
     */
    @Test
    public void testRequestPbapConnectionChange() throws Exception {
        mdeviceSettingsModel.requestPbapConnectionChange(deviceId, true);
    }

    /**
     * @brief Test function used to test SetIsCustomMessageScreenActive.
     */
    @Test
    public void testSetIsCustomMessageScreenActive() throws Exception {
        mdeviceSettingsModel.setIsCustomMessageScreenActive(true);
    }

    /**
     * @brief Test function used to test CheckDeviceProfileConnectionStatus.
     */
    @Test
    public void testCheckDeviceProfileConnectionStatus() throws Exception {
        boolean result = mdeviceSettingsModel.checkDeviceProfileConnectionStatus(mDeviceData);
       Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test function used to test CheckDeviceProfileEnableStatus.
     */
    @Test
    public void testCheckDeviceProfileEnableStatus() throws Exception {
        boolean result = mdeviceSettingsModel.checkDeviceProfileEnableStatus(mDeviceData);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test function used to test onAvrcpConnectionStatusChanged.
     */
    @Test
    public void testonAvrcpConnectionStatusChanged() throws Exception {
        mdeviceSettingsModel.onAvrcpConnectionStatusChanged(deviceId, 0);
    }

    /**
     * @brief Test function used to test notifyTbmCallStateChanged.
     */
    @Test
    public void testNotifyTbmCallStateChanged() throws Exception {
        mdeviceSettingsModel.notifyTbmCallStateChanged(0);
    }

    /**
     * @brief Test function used to test notifyMissedCallsMessageStatus.
     */
    @Test
    public void testNotifyMissedCallsMessageStatus() throws Exception {
        mdeviceSettingsModel.notifyMissedCallsMessageStatus(true);
    }

    /**
     * @brief Test function used to test setProjectionStartPopupShowStatus.
     */
    @Test
    public void testSetProjectionStartPopupShowStatus() throws Exception {
        mdeviceSettingsModel.setProjectionStartPopupShowStatus(deviceId, false);
    }

    /**
     * @brief Test function used to test getProjectionStartPopupShowStatus.
     */
    @Test
    public void testGetProjectionStartPopupShowStatus() throws Exception {
        boolean showStatus = false;
        assertEquals(showStatus, mdeviceSettingsModel.getProjectionStartPopupShowStatus(deviceId));
    }

    /**
     * @brief Test function used to test getDndPopupStatus.
     */
    @Test
    public void testGetDndPopupStatus() throws Exception {
        boolean result = false;
        assertEquals(result, mdeviceSettingsModel.getDndPopupStatus());
    }

    /**
     * @brief Test function used to test isAnyProjectionActiveForMenuBarIconStatus.
     */
    @Test
    public void testIsAnyProjectionActiveForMenuBarIconStatus() throws Exception {
        boolean status = mdeviceSettingsModel.isAnyProjectionActiveForMenuBarIconStatus();
        when(mDeviceServiceInterface.isAnyProjectionActiveForMenuBarIconStatus()).thenReturn(false);
        assertEquals(false, status);
    }
    /**
     * @brief Test function used to test isAnyProjectionActiveForMenuBarIconStatus when Device Service Interface is null
     */
    @Test
    public void testIsAnyProjectionActiveForMenuBarIconStatusNull() throws Exception {
        Field field = mdeviceSettingsModel.getClass().getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mdeviceSettingsModel, null);
        boolean status = mdeviceSettingsModel.isAnyProjectionActiveForMenuBarIconStatus();
        when(mDeviceServiceInterface.isAnyProjectionActiveForMenuBarIconStatus()).thenReturn(false);
        assertEquals(false, status);
    }

    /**
     * @brief Test function used to test isAnyProjectionActive.
     */
    @Test
    public void testIsAnyProjectionActive() throws Exception {
        boolean status = mDeviceServiceInterface.isAnyProjectionActive();
        when(mdeviceSettingsModel.isAnyProjectionActive()).thenReturn(false);
        assertEquals(false, status);
    }

    /**
     * @brief Test function used to test isAnyProjectionActive when Device Service Interface is null.
     */
    @Test
    public void testIsAnyProjectionActiveNull() throws Exception {
        Field field = mdeviceSettingsModel.getClass().getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mdeviceSettingsModel, null);
        boolean status = mdeviceSettingsModel.isAnyProjectionActive();
        when(mDeviceServiceInterface.isAnyProjectionActive()).thenReturn(false);
        assertEquals(false, status);
    }
    /**
     * @brief Test function used to test setDndPopupStatus.
     */
    @Test
    public void testSetDndPopupStatus() throws Exception {
        mdeviceSettingsModel.setDndPopupStatus(true);
    }

    /**
     * @brief Test function used to test isProjectionScreenShown.
     */
    @Test
    public void testIsProjectionScreenShown() throws Exception {
        boolean status = mdeviceSettingsModel.isProjectionScreenShown();
        when(mDeviceServiceInterface.isProjectionScreenShown()).thenReturn(false);
        assertEquals(false, status);
    }

    /**
     * @brief Test function used to test isProjectionScreenShown when Device Service Interface is null.
     */
    @Test
    public void testIsProjectionScreenShownNull() throws Exception {
        Field field = mdeviceSettingsModel.getClass().getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mdeviceSettingsModel, null);
        boolean status = mdeviceSettingsModel.isProjectionScreenShown();
        when(mDeviceServiceInterface.isProjectionScreenShown()).thenReturn(false);
        assertEquals(false, status);
    }
    /**
     * @brief Test function used to test showOrHideProjectionScreen.
     */
    @Test
    public void testShowOrHideProjectionScreenNull() throws Exception {
        mdeviceSettingsModel.showOrHideProjectionScreen(true);
    }

    /**
     * @brief Test function used to test showOrHideProjectionScreen when Device Service Interface is null.
     */
    @Test
    public void testShowOrHideProjectionScreen() throws Exception {
        Field field = mdeviceSettingsModel.getClass().getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mdeviceSettingsModel, null);
        mdeviceSettingsModel.showOrHideProjectionScreen(true);
    }
}