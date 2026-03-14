/**
 * @file DeviceSettingsPresenter.java
 * @brief Test class for Device details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceSettingsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceSettingsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DeleteDataPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DownloadDataPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceSettingsView;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import org.junit.Assert;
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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class used for testing DeviceSettingsPresenter class.
 *
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest(BidiFormatter.class)
@RunWith(RobolectricTestRunner.class)
public class DeviceSettingsPresenterTest {

    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();

    @Mock
    DownloadDataPopupHandler mDownloadDataPopupHandler;

    @Mock
    DeleteDataPopupHandler mDeleteDataPopupHandler;

    /**
     * Instance of PhoneBookPresenter class.
     */
    @InjectMocks
    private DeviceSettingsPresenter mDeviceSettingsPresenter;
    /**
     * Instance of IPhoneBookPresenter interface.
     */
    @Mock
    private IDeviceSettingsPresenter mIDeviceSettingsPresenter;
    /**
     * Instance of IPhoneBookView class.
     */
    @Mock
    private IDeviceSettingsView mDeviceSettingsView;
    /**
     *  Instance of List.
     */
    private List<ListData> deviceList = new ArrayList<>();

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     *  Instance of DeviceSettingsModel class.
     */
    @Mock
    private IDeviceSettingsModel mDeviceSettingsModel;
    /**
     *  Instance of DeviceData class.
     */
    private DeviceData mDeviceData = new DeviceData();
    /**
     *  Instance of ListData class.
     */
    @Mock
    private ListData mListData;
    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * @brief Method invoked initially for calling the constructor.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mIDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(mContext);
        mDeviceSettingsModel = Mockito.mock(DeviceSettingsModel.class);
        Field privateFiled = mDeviceSettingsPresenter.getClass()
                                                     .getDeclaredField("mDeviceSettingsModel");
        privateFiled.setAccessible(true);
        privateFiled.set(mDeviceSettingsPresenter, mDeviceSettingsModel);
        BidiFormatter bidiFormatter= Mockito.mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = DeviceSettingsPresenter.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mDeviceSettingsPresenter);
    }


    /**
     * @brief Method invoked to add objects to list.
     */
    @Test
    public void test_addView_not_null() {
        mDeviceSettingsPresenter.addView(mDeviceSettingsView);
    }

    /**
     * @brief Method invoked when list is null.
     */
    @Test
    public void test_addView_null() {
        mDeviceSettingsPresenter.addView(null);
    }

    /**
     * @brief Method invoked to remove objects from list.
     */
    @Test
    public void test_removeView_not_null() {
        mDeviceSettingsPresenter.removeView(mDeviceSettingsView);
    }

    /**
     * @brief Method invoked when list is null.
     */
    @Test
    public void test_removeView_null() {
        mDeviceSettingsPresenter.removeView(null);
    }

    /**
     * @brief Test function used to add listener to connected device.
     */
    @Test
    public void test_addCallBackListener() {
        mDeviceSettingsPresenter.addListener();
    }

    /**
     * @brief Test function used to remove listener from connected device.
     */
    @Test
    public void test_removeCallBackListener() {
        mDeviceSettingsPresenter.removeListener();
    }

    /**
     * @brief Test function used to get Device Settings List.
     */
    @Test
    public void test_getDeviceSettingsList() {
        int mListId = 1;
        String mListName = "list";
        int mListType = 3;
        ListData mListData = new ListData(mListId, mListName, mListType,true);
        deviceList.add(mListData);
        when(mDeviceSettingsModel.getDeviceSettingsList(mDeviceData)).thenReturn(deviceList);
        assertEquals(deviceList, mDeviceSettingsPresenter.getDeviceSettingsList(mDeviceData));
    }


    /**
     * @brief Test function used to get the selected device.
     */
    @Test
    public void test_getSelectedDevice() {
        mDeviceData.setDeviceId("1");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_HFP_PROFILE, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 2);
        mDeviceData.setProfileMap(profileMap);
        mListData.setDeviceData(mDeviceData);
        when(mDeviceSettingsModel.getSelectedDevice()).thenReturn(mListData);
        assertEquals(mListData, mDeviceSettingsPresenter.getSelectedDevice());
    }

    /**
     * @brief Test function used to change the Device Connection status.
     */
    @Test
    public void test_changeDeviceConnectionStatus() {
        mDeviceSettingsPresenter.changeDeviceConnectionStatus("1", true);
    }


    /**
     * @brief Test function used to unPair a device.
     */
    @Test
    public void test_unPairDevice() {
        String deviceId = "2";
        mDeviceSettingsPresenter.unPairDevice(deviceId);

    }

    /**
     * @brief Method invoked for checking the connection status.
     */
    @Test
    public void test_onDeviceStatusChanged() {
        mDeviceSettingsPresenter.addView(mDeviceSettingsView);
        mDeviceSettingsPresenter.onDeviceDataStatusChanged(mDeviceData);
    }
    /**
     * @brief Test function for notify available status of two phone calls with device settings view as null
     */
    @Test
    public void test_onDeviceDataStatusChangedsNull() throws NoSuchFieldException, IllegalAccessException {
        CopyOnWriteArrayList<IDeviceSettingsView> mDeviceSettingsView = mock(CopyOnWriteArrayList.class);
        Field field = mDeviceSettingsPresenter.getClass().getDeclaredField("mDeviceSettingsView");
        field.setAccessible(true);
        field.set(mDeviceSettingsPresenter, mDeviceSettingsView);
        Iterator<IDeviceSettingsView> iterator = mock(Iterator.class);
        when(mDeviceSettingsView.iterator()).thenReturn(iterator);
        when(iterator.hasNext()).thenReturn(false);
        mDeviceSettingsPresenter.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Method invoked for changing the phone status.
     */
    @Test
    public void test_changePhoneStatus() {
        String deviceId = "2";
        mDeviceSettingsPresenter.changeProfileEnableStatus(deviceId,PhoneHmiConstants
                .KEY_HFP_PROFILE, true,true);
    }

    /**
     * @brief Method invoked for changing the charge only mode.
     */
    @Test
    public void test_changeChargeOnlyMode() {
        String deviceId = "2";
        mDeviceSettingsPresenter.changeChargeOnlyMode(deviceId, true, true);
    }

    /**
     * @brief Test Method invoked to set selected device item details.
     */
    @Test
    public void test_setSelectedDevice() {
        mDeviceData.setDeviceId("1");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_HFP_PROFILE, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 2);
        mDeviceData.setProfileMap(profileMap);
        mDeviceSettingsPresenter.setSelectedDevice(mListData);
    }

    /**
     * @brief Test Method invoked to notify the global DND status changes.
     */
    @Test
    public void test_onGlobalDndStatusChange_status_true() {
        boolean status = true;
        mDeviceSettingsPresenter.addView(mDeviceSettingsView);
        mDeviceSettingsPresenter.onGlobalDndStatusChange(status);
    }

    /**
     * @brief Test Method invoked to notify the global DND status changes with device settings view as null
     */
    @Test
    public void test_onGlobalDndStatusChangeNull() throws NoSuchFieldException, IllegalAccessException {
        boolean status = true;
        CopyOnWriteArrayList<IDeviceSettingsView> mDeviceSettingsView = mock(CopyOnWriteArrayList.class);
        Field field = mDeviceSettingsPresenter.getClass().getDeclaredField("mDeviceSettingsView");
        field.setAccessible(true);
        field.set(mDeviceSettingsPresenter, mDeviceSettingsView);
        Iterator<IDeviceSettingsView> iterator = mock(Iterator.class);
        when(mDeviceSettingsView.iterator()).thenReturn(iterator);
        when(iterator.hasNext()).thenReturn(false);
        mDeviceSettingsPresenter.onGlobalDndStatusChange(status);
    }

    /**
     * @brief Test Method invoked to notify the global DND status changes.
     */
    @Test
    public void test_onGlobalDndStatusChange_status_false() {
        boolean status = false;
        mDeviceSettingsPresenter.addView(mDeviceSettingsView);
        mDeviceSettingsPresenter.onGlobalDndStatusChange(status);
    }

    /**
     * @brief Test Method invoked for deleting the phone data.
     */
    @Test
    public void test_deletePhoneData() {
        String deviceId = "1";
        mDeviceSettingsPresenter.deletePhoneData(deviceId);
    }

    /**
     * @brief Test Method invoked for requesting PBAP connection status change.
     */
    @Test
    public void test_requestPbapConnectionChange() {
        String deviceId = "2";
        boolean connectionStatus = true;
        mDeviceSettingsPresenter.requestPbapConnectionChange(deviceId, connectionStatus);
    }

    /**
     * @brief Test Method invoked to set Global DND status.
     */
    @Test
    public void test_setDndGlobalStatus() {
        boolean status = true;
        mDeviceSettingsPresenter.setDndGlobalStatus(status);
    }

    /**
     * @brief Test Method invoked to update custom message for a particular device.
     */
    @Test
    public void test_setAutoReplyMessage() {
        String deviceId = "1";
        String message = "hello";
        mDeviceSettingsPresenter.setAutoReplyMessage(mDeviceData);
    }

    /**
     * @brief Test Method invoked when auto reply status changed in DND settings.
     */
    @Test
    public void test_setAutoReplyStatus() {
        String deviceId = "1";
        boolean status = true;
        mDeviceSettingsPresenter.setAutoReplyStatus(deviceId, status);
    }

    /**
     * @brief Test Method invoked when auto reply option changed in DND settings.
     */
    @Test
    public void test_setAutoReplyOptionStatus() {
        String deviceId = "1";
        int autoReplyOption = 2;
        mDeviceSettingsPresenter.setAutoReplyOptionStatus(deviceId, autoReplyOption);
    }

    /**
     * @brief Test Method invoked when auto reply message option changed in DND settings.
     */
    @Test
    public void test_setAutoReplyMsgOptionStatus() {
        String deviceId = "1";
        int autoReplyMsgOptionStatus = 2;
        mDeviceSettingsPresenter.setAutoReplyMsgOptionStatus(deviceId, autoReplyMsgOptionStatus);
    }

    /**
     * @brief Test Method invoked to set global DND status to model class.
     */
    @Test
    public void test_setGlobalDndStatus() {
        boolean status = true;
        mDeviceSettingsPresenter.setGlobalDndStatus(status);
    }

    /**
     * @brief Test Method invoked when DND status changed in DND settings.
     */
    @Test
    public void test_setDndStatus() {
        String deviceId = "1";
        boolean status = true;
        mDeviceSettingsPresenter.setDndStatus(deviceId, status);
    }

    /**
     * @brief Test Method invoked to get global DND status.
     */
    @Test
    public void test_getGlobalDndStatus() {
        boolean status = true;
        when(mDeviceSettingsModel.getGlobalDndStatus()).thenReturn(status);
        assertEquals(status, mDeviceSettingsPresenter.getGlobalDndStatus());
    }

    /**
     * @brief Test Method invoked to get Global DND status.
     */
    @Test
    public void test_getDndGlobalStatus() {
        boolean status = true;
        when(mDeviceSettingsModel.getDndGlobalStatus()).thenReturn(status);
        assertEquals(status, mDeviceSettingsPresenter.getDndGlobalStatus());
    }

    /**
     * @brief Test Method invoked to get per device DND setting list.
     */
    @Test
    public void test_getPerDeviceDndSettingsList() {
        int mListId = 1;
        String mListName = "list";
        int mListType = 3;
        ListData mListData = new ListData(mListId, mListName, mListType,true);
        deviceList.add(mListData);
        when(mDeviceSettingsModel.getDeviceDndSettingsList()).thenReturn(deviceList);
        assertEquals(deviceList, mDeviceSettingsPresenter.getPerDeviceDndSettingsList());
    }

    /**
     * @brief Test Method invoked to set custom message screen active status with true value.
     */
    @Test
    public void test_setIsCustomMessageScreenActive_true() {
        boolean status = true;
        mDeviceSettingsPresenter.setIsCustomMessageScreenActive(status);
    }

    /**
     * @brief Test Method invoked to set custom message screen active status with false value.
     */
    @Test
    public void test_setIsCustomMessageScreenActive_false() {
        boolean status = false;
        mDeviceSettingsPresenter.setIsCustomMessageScreenActive(status);
    }

    /**
     * @brief Test Method invoked to get custom message screen is active or not with true value.
     */
    @Test
    public void test_getIsCustomMessageScreenActive() {
        boolean status = true;
        when(mDeviceSettingsModel.getIsCustomMessageScreenActive()).thenReturn(status);
        assertEquals(status, mDeviceSettingsPresenter.getIsCustomMessageScreenActive());
    }

    /**
     * @brief Test Method test AddListener.
     */
    @Test
    public void testAddListener() throws Exception {
        mDeviceSettingsPresenter.addListener();
    }

    /**
     * @brief Test Method invoked test RemoveListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        mDeviceSettingsPresenter.removeListener();
    }

    /**
     * @brief Test Method invoked test AddView.
     */

    @Test
    public void testAddView() throws Exception {
        mDeviceSettingsPresenter.addView(null);
    }
    /**
     * @brief Test Method invoked test RemoveView.
     */

    @Test
    public void testRemoveView() throws Exception {
        mDeviceSettingsPresenter.removeView(null);
    }

    /**
     * @brief Test Method invoked test SetSelectedDevice.
     */
    @Test
    public void testSetSelectedDevice() throws Exception {
        mDeviceSettingsPresenter.setSelectedDevice(new ListData(0, "listName", 0,
                true));
    }

    /**
     * @brief Test Method invoked test GetSelectedDevice.
     */
    @Test
    public void testGetSelectedDevice() throws Exception {
        when(mDeviceSettingsModel.getSelectedDevice()).thenReturn(new ListData(0,
                "listName", 0,true));

        ListData result = mDeviceSettingsPresenter.getSelectedDevice();
        Assert.assertNotEquals(new ListData(0, "listName", 0,true),
                result);
    }

    /**
     * @brief Test Method invoked test ChangeDeviceConnectionStatus.
     */
    @Test
    public void testChangeDeviceConnectionStatus() throws Exception {
        mDeviceSettingsPresenter.changeDeviceConnectionStatus("deviceId", true);
    }

    /**
     * @brief Test Method invoked when test UnPairDevice.
     */
    @Test
    public void testUnPairDevice() throws Exception {
        mDeviceSettingsPresenter.unPairDevice("deviceId");
    }

    /**
     * @brief Test Method invoked when test OnDeviceDataStatusChanged.
     */
    @Test
    public void testOnDeviceDataStatusChanged() throws Exception {
        mDeviceSettingsPresenter.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test Method invoked test OnGlobalDndStatusChange.
     */
    @Test
    public void testOnGlobalDndStatusChange() throws Exception {
        mDeviceSettingsPresenter.onGlobalDndStatusChange(true);
    }

    /**
     * @brief Test Method invoked test SetGlobalDndStatus.
     */
    @Test
    public void testSetGlobalDndStatus() throws Exception {
        mDeviceSettingsPresenter.setGlobalDndStatus(true);
    }
    /**
     * @brief Test Method invoked test SetDndStatus.
     */
    @Test
    public void testSetDndStatus() throws Exception {
        mDeviceSettingsPresenter.setDndStatus("deviceId", true);
    }
    /**
     * @brief Test Method invoked when test SetAutoReplyStatus.
     */
    @Test
    public void testSetAutoReplyStatus() throws Exception {
        mDeviceSettingsPresenter.setAutoReplyStatus("deviceId", true);
    }
    /**
     * @brief Test Method invoked when test SetAutoReplyOptionStatus.
     */
    @Test
    public void testSetAutoReplyOptionStatus() throws Exception {
        mDeviceSettingsPresenter.setAutoReplyOptionStatus("deviceId", 0);
    }
    /**
     * @brief Test Method invoked when test SetAutoReplyMsgOptionStatus.
     */
    @Test
    public void testSetAutoReplyMsgOptionStatus() throws Exception {
        mDeviceSettingsPresenter.setAutoReplyMsgOptionStatus("deviceId", 0);
    }
    /**
     * @brief Test Method invoked test GetGlobalDndStatus.
     */
    @Test
    public void testGetGlobalDndStatus() throws Exception {
        when(mDeviceSettingsModel.getGlobalDndStatus()).thenReturn(true);

        boolean result = mDeviceSettingsPresenter.getGlobalDndStatus();
        Assert.assertEquals(true, result);
    }
    /**
     * @brief Test Method invoked when test SetAutoReplyMessage.
     */
    @Test
    public void testSetAutoReplyMessage() throws Exception {
        mDeviceSettingsPresenter.setAutoReplyMessage(mDeviceData);
    }
    /**
     * @brief Test Method invoked  test GetDndGlobalStatus.
     */
    @Test
    public void testGetDndGlobalStatus() throws Exception {
        when(mDeviceSettingsModel.getDndGlobalStatus()).thenReturn(true);

        boolean result = mDeviceSettingsPresenter.getDndGlobalStatus();
        Assert.assertEquals(true, result);
    }
    /**
     * @brief Test Method invoked test SetDndGlobalStatus.
     */
    @Test
    public void testSetDndGlobalStatus() throws Exception {
        mDeviceSettingsPresenter.setDndGlobalStatus(true);
    }
    /**
     * @brief Test Method invoked test ChangeProfileEnableStatus.
     */
    @Test
    public void testChangeProfileEnableStatus() throws Exception {
        mDeviceSettingsPresenter.changeProfileEnableStatus("deviceId", 0,
                true,true);
    }
    /**
     * @brief Test Method invoked test ChangeChargeOnlyMode.
     */
    @Test
    public void testChangeChargeOnlyMode() throws Exception {
        mDeviceSettingsPresenter.changeChargeOnlyMode("deviceId", true, true);
    }
    /**
     * @brief Test Method invoked test DeletePhoneData.
     */
    @Test
    public void testDeletePhoneData() throws Exception {
        mDeviceSettingsPresenter.deletePhoneData("deviceId");
    }
    /**
     * @brief Test Method invoked test UserConnectedDevices.
     */
    @Test
    public void testUserConnectedDevices() throws Exception {
        mDeviceSettingsPresenter.userConnectedDevices("deviceId", true);
    }
    /**
     * @brief Test Method invoked test RequestPbapConnectionChange.
     */
    @Test
    public void testRequestPbapConnectionChange() throws Exception {
        mDeviceSettingsPresenter.requestPbapConnectionChange("deviceId", true);
    }
    /**
     * @brief Test Method invoked test SetIsCustomMessageScreenActive.
     */
    @Test
    public void testSetIsCustomMessageScreenActive() throws Exception {
        mDeviceSettingsPresenter.setIsCustomMessageScreenActive(true);
    }
    /**
     * @brief Test Method invoked test GetIsCustomMessageScreenActive.
     */
    @Test
    public void testGetIsCustomMessageScreenActive() throws Exception {
        when(mDeviceSettingsModel.getIsCustomMessageScreenActive()).thenReturn(true);

        boolean result = mDeviceSettingsPresenter.getIsCustomMessageScreenActive();
        Assert.assertEquals(true, result);
    }
    /**
     * @brief Test Method invoked test CheckDeviceProfileConnectionStatus.
     */
    @Test
    public void testCheckDeviceProfileConnectionStatus() throws Exception {
        boolean result = mDeviceSettingsPresenter.checkDeviceProfileConnectionStatus(mDeviceData);
        Assert.assertNotEquals(true, result);
    }
    /**
     * @brief Test Method invoked CheckDeviceProfileEnableStatus.
     */
    @Test
    public void testCheckDeviceProfileEnableStatus() throws Exception {
        boolean result = mDeviceSettingsPresenter.checkDeviceProfileEnableStatus(mDeviceData);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method invoked isAnyProjectionActiveForMenuBarIconStatus.
     */
    @Test
    public void testIsAnyProjectionActiveForMenuBarIconStatus() throws Exception {
        boolean result = mDeviceSettingsPresenter.isAnyProjectionActiveForMenuBarIconStatus();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method invoked isProjectionScreenShown.
     */
    @Test
    public void testIsProjectionScreenShown() throws Exception {
        boolean result = mDeviceSettingsPresenter.isProjectionScreenShown();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method invoked isAnyProjectionActive.
     */
    @Test
    public void testIsAnyProjectionActive() throws Exception {
        boolean result = mDeviceSettingsPresenter.isAnyProjectionActive();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test function used test closeInfoPopup.
     */
    @Test
    public void test_closeInfoPopup() throws Exception {
        CopyOnWriteArrayList<IDeviceSettingsView> mDeviceSettingsViewList = new CopyOnWriteArrayList<>();
        mDeviceSettingsViewList.add(mDeviceSettingsView);
        Field field = mDeviceSettingsPresenter.getClass().getDeclaredField("mDeviceSettingsView");
        field.setAccessible(true);
        field.set(mDeviceSettingsPresenter, mDeviceSettingsViewList);
        mDeviceSettingsPresenter.addView(mDeviceSettingsView);
        Method method = DeviceSettingsPresenter.class.getDeclaredMethod("closeInfoPopup");
        method.setAccessible(true);
        method.invoke(mDeviceSettingsPresenter);
    }

    /**
     * @brief Test function used test closeInfoPopup with device settings view as null
     */
    @Test
    public void test_closeInfoPopupNull() throws Exception {
        CopyOnWriteArrayList<IDeviceSettingsView> mDeviceSettingsViewList = new CopyOnWriteArrayList<>();
        mDeviceSettingsViewList.add(null);
        Field field = mDeviceSettingsPresenter.getClass().getDeclaredField("mDeviceSettingsView");
        field.setAccessible(true);
        field.set(mDeviceSettingsPresenter, mDeviceSettingsViewList);
        mDeviceSettingsPresenter.addView(null);
        Method method = DeviceSettingsPresenter.class.getDeclaredMethod("closeInfoPopup");
        method.setAccessible(true);
        method.invoke(mDeviceSettingsPresenter);
    }

    /**
     * @brief Test Method invoked getDndPopupStatus.
     */
    @Test
    public void testGetDndPopupStatus() throws Exception {
        boolean result = mDeviceSettingsPresenter.getDndPopupStatus();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method invoked getProjectionStartPopupShowStatus.
     */
    @Test
    public void testGetProjectionStartPopupShowStatus() throws Exception {
        boolean result = mDeviceSettingsPresenter.getProjectionStartPopupShowStatus(mDeviceId);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method invoked test showOrHideProjectionScreen.
     */
    @Test
    public void testShowOrHideProjectionScreen() throws Exception {
        mDeviceSettingsPresenter.showOrHideProjectionScreen(true);
    }

    /**
     * @brief Test Method invoked test setDndPopupStatus.
     */
    @Test
    public void testSetDndPopupStatus() throws Exception {
        mDeviceSettingsPresenter.setDndPopupStatus(true);
    }

    /**
     * @brief Test Method invoked test setProjectionStartPopupShowStatus.
     */
    @Test
    public void testSetProjectionStartPopupShowStatus() throws Exception {
        mDeviceSettingsPresenter.setProjectionStartPopupShowStatus(mDeviceId, true);
    }

    /**
     * @brief Test Method invoked test showPopupForDndSetting.
     */
    @Test
    public void testShowPopupForDndSetting() throws Exception {
        mDeviceSettingsPresenter.showPopupForDndSetting(mContext, mDeviceData);
    }
}