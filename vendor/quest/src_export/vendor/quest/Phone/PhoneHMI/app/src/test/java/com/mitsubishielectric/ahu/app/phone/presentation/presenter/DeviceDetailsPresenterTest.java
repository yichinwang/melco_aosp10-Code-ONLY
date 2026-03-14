/**
 * @file      DeviceDetailsPresenterTest.java
 * @brief     Test class for Device details presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */
package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.IConfigurationChangedListener;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DisableChargeOnlyModePopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DownloadDataPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ProjectionSwitchConnectionPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DeviceListFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IBtStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IConnectionStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProfileDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ITopActivityChangeListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.RecentsFragment;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IFavoriteDeviceDetailsView;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;

import junit.framework.Assert;

import org.apache.tools.ant.taskdefs.Length;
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
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class is a test class used to pass device details to views.
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({BidiFormatter.class, PhoneBaseModel.class, PopupManager.class,
        PhoneUtilities.class, PopupServicePresenter.class, PhoneFragmentPresenter.class})
@RunWith(RobolectricTestRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData"})
public class DeviceDetailsPresenterTest {

    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Key for holding default value.
     */
    private static final int DEFAULT_VALUE = 0;

    /**
     * Key for holding negative state value.
     */
    private static final boolean STATE_VALUE_NEGATIVE = false;

    /**
     * Key for holding normal pair-code value.
     */
    private static final int PAIR_CODE_NORMAL = 652899;

    /**
     * Key for holding negative pair-code value.
     */
    private static final int PAIR_CODE_NEGATIVE = -589;

    /**
     * Instance of IDeviceDetailsView
     */
    @Mock
    private IFavoriteDeviceDetailsView favoriteDeviceDetailsView;

    /**
     * Instance of IProfileDetailsView
     */
    @Mock
    private IProfileDetailsView profileDetailsView;

    /**
     * Instance of IDeviceDetailsView
     */
    @Mock
    private IDeviceDetailsView mDeviceDetailsView;

    /**
     * List of IProfileDetailsView
     */
    @Mock
    private IProfileDetailsView mProfileDetailsView;
    /**
     * Instance of intent
     */
    @Mock
    private Intent mIntent;

    /**
     * Instance of  ListData
     */
    @Mock
    private  ListData mListData;

    /**
     * Instance of DeviceData class.
     */

    private DeviceData mDeviceData = new DeviceData();

    /**
     * Model instance of Device
     */
    @Mock
    private DeviceDetailsModel mDeviceDetailsModel;
    /**
     * Instance of PackageManager
     */
    @Mock
    private PackageManager mPackageManager;
    /**
     * Presenter instance of IDeviceDetailsPresenter
     */
    @Mock
    private IDeviceDetailsPresenter mIDeviceDetailsPresenter;

    /**
     * Presenter instance of DeviceDetailsPresenter
     */
    @InjectMocks
    private DeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Presenter instance of ProjectionDetailsPresenter
     */
    @Mock
    private ProjectionDetailsPresenter mProjectionDetailsPresenter;

    /**
     * List instance of CallData.
     */
    private List<DeviceData> mDeviceDataList;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";


    /**
     * Instance of context
     */
    @Mock
    Context mcontext;
    /**
     * Variable used for storing device id.
     */
    @Mock
    IPhoneBookModel mPhoneBookModel;

    /**
     * Instance of RecentsFragment
     */
    @Mock
    RecentsFragment mRecentsFragment;

    /**
     * Instance of ITopActivityChangeListener
     */
    @Mock
    private ITopActivityChangeListener mTopActivityChangeListener;

    /**
     * @brief Method to set value to private fields in DeviceDetailsPresenter
     * @param fieldName: Name of the field
     * @param value: Value for the field
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, value);

    }

    /**
     * @brief Test function used to get deviceDetails Presenter object.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mIDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDeviceDetailsModel= Mockito.mock(DeviceDetailsModel.class);
        PowerMockito.mockStatic(PhoneUtilities.class);
        setPrivateField("mDeviceDetailsModel",mDeviceDetailsModel);
        BidiFormatter bidiFormatter= Mockito.mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
        Resources resources = Mockito.mock(Resources.class);
        when(mcontext.getResources()).thenReturn(resources);
    }

    /**
     * @brief Test function used to get paired device list.
     */
    @Test
    public void test_getDeviceDetails_not_null() {
        List<DeviceData> deviceList = new ArrayList<>();
        DeviceData mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("1");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
        deviceList.add(mDeviceData);
        when(mDeviceDetailsModel.getPairedDeviceList()).thenReturn(deviceList);
        assertEquals(deviceList,mDeviceDetailsPresenter.getPairedDeviceList());
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter);
    }

    /**
     * @brief Test function used to check the device connection status.
     */
    @Test
    public void test_isNotIntermediateConnectionStatusForAnyDevice_true() {
        boolean status = true ;
        when(mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice()).thenReturn(status);
        assertEquals(mDeviceDetailsPresenter.isNotIntermediateConnectionStatusForAnyDevice( ),status);
    }

    /**
     * @brief Test function used to check the device connection status.
     */
    @Test
    public void test_isNotIntermediateConnectionStatusForAnyDevice_false() {
        boolean status = false ;
        when(mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice()).thenReturn(status);
        assertEquals(mDeviceDetailsPresenter.isNotIntermediateConnectionStatusForAnyDevice( ),status);
    }

    /**
     * @brief Test function used to check Tbm Call status.
     */
    @Test
    public void test_getTbmCallStatus() {
        int status = 0;
        assertEquals(mDeviceDetailsPresenter.getTbmCallStatus(), status);
    }

    /**
     * @brief Test function used  check getTbmCallType
     */
    @Test
    public void test_getTbmCallType() {
        int status = 0;
        assertEquals(mDeviceDetailsPresenter.getTbmCallType(), status);
    }

    /**
     * @brief Test function used  check getResetAutoConnection
     */
    @Test
    public void test_getResetAutoConnection() {
        boolean status = false;
        assertEquals(mDeviceDetailsPresenter.getResetAutoConnection(), status);
    }

    /**
     * @brief Test function used  check isAnyAaCpActiveOrConnecting
     */
    @Test
    public void test_isAnyAaCpActiveOrConnecting() {
        boolean status = false;
        assertEquals(mDeviceDetailsPresenter.isAnyAaCpActiveOrConnecting(), status);
    }

    /**
     * @brief Test function used  check isCarlifeProjectionActive
     */
    @Test
    public void test_isCarlifeProjectionActive() {
        boolean status = false;
        assertEquals(mDeviceDetailsPresenter.isCarlifeProjectionActive(), status);
    }

    /**
     * @brief Test function used  check MultiPhoneSupport Enable/Disable
     */
    @Test
    public void test_onMultiPhoneSupportEnabled() {
        boolean status = true;
        mDeviceDetailsPresenter.onMultiPhoneStatusChanged(status);
    }

    /**
     * @brief Test function used to keep the lastviewed screen id.
     */
    @Test
    public void test_setLastViewedScreen() {
        int lastViewScreenId = 1;
        mDeviceDetailsPresenter.setLastViewedScreen(lastViewScreenId);
        verify(mDeviceDetailsModel, atLeastOnce()).setLastViewedScreen(lastViewScreenId);
    }

    /**
     * @brief Test function used to get the last viewed screen id.
     */
    @Test
    public void test_getLastViewedScreen() {
        int lastViewScreenId = 1;
        when(mDeviceDetailsModel.getLastViewedScreen()).thenReturn(lastViewScreenId);
        assertEquals(lastViewScreenId,mDeviceDetailsPresenter.getLastViewedScreen());
    }


    /**
     * @brief Test function used get the current paired device details.
     */
    @Test
    public void test_getCurrentPairedDeviceData() {
        mDeviceData.setDeviceId(mDeviceId);
        when(mDeviceDetailsModel.getCurrentPairedDeviceData()).thenReturn(mDeviceData);
        assertEquals(mDeviceId,mDeviceDetailsPresenter.getCurrentPairedDeviceData().getDeviceId());
    }

    /**
     * @brief Test function used to get paired device list.
     */
    @Test
    public void test_getDeviceDetails_null() {
        List<DeviceData> deviceList = null;
        when(mDeviceDetailsModel.getPairedDeviceList()).thenReturn(deviceList);
        assertEquals(deviceList,mDeviceDetailsPresenter.getPairedDeviceList());
    }

    /**
     * @brief Method to test replacement of devices.
     */
    @Test
    public void test_replaceConnectedDevice() {
        String mReplaceDevice =  "54:67:89";
        mDeviceDetailsPresenter.replaceConnectedDevice(mDeviceId,
                mReplaceDevice, PhoneHmiConstants.KEY_HFP_PROFILE);
        verify(mDeviceDetailsModel, atLeastOnce()).replaceConnectedDevice(mDeviceId,
                mReplaceDevice, PhoneHmiConstants.KEY_HFP_PROFILE);
    }

    /**
     * @brief Method invoked to add objects to list.
     */
    @Test
    public void test_addView_null() throws Exception{
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        assertNotNull(mDeviceDetailsViewList);
    }

    /**
     * @brief Method invoked to add objects to list.
     */
    @Test
    public void test_addView_not_null() throws Exception{
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        assertNotNull(mDeviceDetailsViewList);
    }

    /**
     * @brief Method invoked to  set Active phone.
     */
    @Test
    public void test_setActivePhone(){
        mDeviceDetailsPresenter.setActivePhone(mDeviceId);
        verify(mDeviceDetailsModel,atLeastOnce()).setActivePhone(mDeviceId);
        when(mDeviceDetailsModel.getActivePhone()).thenReturn(mDeviceId);
        assertEquals(mDeviceId,mDeviceDetailsPresenter.getActivePhone());
    }

    /**
     * @brief Method invoked to get the connection status of device.
     */
    @Test
    public void test_getDeviceConnectionStatusNotNull() throws Exception{
        setPrivateField("mProjectionSwitchConnectionHandler",mock(ProjectionSwitchConnectionPopupHandler.class));
        when(mDeviceDetailsModel.getDeviceConnectionStatus(mDeviceData.getDeviceId())).thenReturn(mDeviceData);
    }

    /**
     * @brief Method invoked to get the connection status of device.
     */
    @Test
    public void test_getDeviceConnectionStatus(){
        when(mDeviceDetailsModel.getConnectedDeviceDetails(mDeviceData.getDeviceId())).thenReturn(mDeviceData);
    }

    /**
     * @brief Method invoked to get the connection status of device.
     */
    @Test
    public void test_getSortedConnectedDevices(){
        int profileType = 0;
        List<String> connectedDevices = new ArrayList<>();
        connectedDevices.add("Device1");
        when(mDeviceDetailsModel.getSortedConnectedDevices(profileType)).thenReturn(connectedDevices);
        assertEquals(connectedDevices,
                mDeviceDetailsPresenter.getSortedConnectedDevices(profileType));
    }

    /**
     * @brief Method invoked to get the connection status of device.
     */
    @Test
    public void test_getPairedDevicesListMap(){
        Map<String, DeviceData> pairedDevices = new HashMap<>();
        pairedDevices.put("Device1", mDeviceData);
        when(mDeviceDetailsModel.
                getPairedDevicesListMap()).thenReturn(pairedDevices);
        assertEquals(pairedDevices, mDeviceDetailsPresenter.getPairedDevicesListMap());
    }

    /**
     * @brief Method invoked  get the favorite device list Ids.
     */
    @Test
    public  void test_getFavoriteDeviceListIds() {
        List< String >  favouriteList = Arrays.asList(new String[]{"AA", "BB" });
        when(mDeviceDetailsModel.getFavoriteDeviceListIds()).thenReturn(favouriteList);
        assertEquals(favouriteList , mDeviceDetailsPresenter.getFavoriteDeviceListIds());
    }

    /**
     * @brief Method invoked  get the favorite device list Ids when device details model is null.
     */
    @Test
    public  void test_getFavoriteDeviceListIdsNull() throws NoSuchFieldException, IllegalAccessException {
        List< String >  favouriteList = Arrays.asList(new String[]{"AA", "BB" });
        when(mDeviceDetailsModel.getFavoriteDeviceListIds()).thenReturn(favouriteList);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        assertEquals(null , mDeviceDetailsPresenter.getFavoriteDeviceListIds());
    }

    /**
     * @brief Method invoked to remove objects to list.
     */
    @Test
    public void test_removeView_not_null(){
        mDeviceDetailsPresenter.removeView(mDeviceDetailsView);
    }

    /**
     * @brief Method invoked when list is null.
     */
    @Test
    public void test_removeView_null(){
        mDeviceDetailsPresenter.removeView(null);
    }


    /**
     * @brief Test function used to add listener to connected device.
     */
    @Test
    public void test_addListener() {
        mDeviceDetailsPresenter.addListener();
    }

    /**
     * @brief Test function to test change setting screen function.
     */
    @Test
    public void test_changeScreen(){
        int screenId=1;
        mDeviceDetailsPresenter.changeScreen(screenId);
    }

    /**
     * @brief Test function used to start discovery of devices.
     */
    @Test
    public void test_startDiscoveryMode() {
        mDeviceDetailsPresenter.startDiscoveryMode();
    }

    /**
     * @brief Test function used to stop discovery of devices.
     */
    @Test
    public void test_stopDiscoveryMode() {
        mDeviceDetailsPresenter.stopDiscoveryMode(true);
    }

    /**
     * @brief Test function used to enable discovery of devices.
     */
    @Test
    public void test_enableDiscoveryMode() {
        mDeviceDetailsPresenter.enableDiscoveryMode();
    }

    /**
     * @brief Test function used to disable discovery of devices.
     */
    @Test
    public void test_disableDiscoveryMode() {
        mDeviceDetailsPresenter.disableDiscoveryMode(true);
    }

    /**
     * @brief Test function used to remove listener from connected device.
     */
    @Test
    public void test_removeListener() {
        mDeviceDetailsPresenter.removeListener();
    }

    @Test
    public void test_isAnyAaCpActive() {
        mDeviceDetailsPresenter.isAnyAaCpActive();
    }
    /**
     * @brief Test function used to notify success status screen change.
     */
    @Test
    public void test_paringSuccess() {
        mDeviceDetailsPresenter.paringSuccess();
    }

    /**
     * @brief Test function used to notify favorite screen change.
     */
    @Test
    public void test_makePhoneAsFavoriteScreen() {
        mDeviceDetailsPresenter.makePhoneAsFavoriteScreen();
    }

    /**
     * @brief Test function used to get active device name.
     */
    @Test
    public void test_getHeadUnitDeviceName() throws Exception {
        assertEquals(null ,mDeviceDetailsPresenter.getHeadUnitDeviceName());
    }

    /**
     * @brief Test function used to stop pairing of device.
     */
    @Test
    public void test_stopPairing() {
        mDeviceDetailsPresenter.stopPairing(true);
    }

    /**
     * @brief Test function used to get the paired device name.
     */
    @Test
    public void test_getPairedDeviceName() {
        mDeviceDetailsPresenter.getPairedDeviceName();
    }

    /**
     * @brief Test function used to check the true status of discovery mode.
     */
    @Test
    public void test_onDiscoveryModeChanged_true() {
        mDeviceDetailsPresenter.onDiscoveryModeChanged(true);

    }

    /**
     * @brief Test function used to check the false status of discovery mode when device list is empty.
     */
    @Test
    public void test_onDiscoveryModeChangedFalse_withListNull() {
        List<DeviceData> deviceList = null;
        when(mDeviceDetailsModel.getPairedDeviceList()).thenReturn(deviceList);
        assertEquals(deviceList,mDeviceDetailsPresenter.getPairedDeviceList());
        mDeviceDetailsPresenter.onDiscoveryModeChanged(false);
    }

    /**
     * @brief Test function used to check the false status of discovery mode when device list is available.
     */
    @Test
    public void test_onDiscoveryModeChangedFalse_withListNotNull() {
        List<DeviceData> deviceList = new ArrayList<>();
        DeviceData mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("1");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
        deviceList.add(mDeviceData);
        when(mDeviceDetailsModel.getPairedDeviceList()).thenReturn(deviceList);
        mDeviceDetailsPresenter.onDiscoveryModeChanged(false);
    }

    /**
     * @brief Test Function to get SSP pair code.
     */
    @Test
    public void test_getSspPairCode(){
        int pairCode = 1;
        mDeviceDetailsPresenter.onSspPairRequest(pairCode);
        assertEquals(pairCode,mDeviceDetailsPresenter.getSspPairCode());
    }

    /**
     * Test Function to get count of Connected Devices.
     */
    @Test
    public void test_getConnectedDeviceCount(){
        int profile = 1;
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("1");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
        mDeviceDataList.add(mDeviceData);
        when(mDeviceDetailsModel.getConnectedDevices(profile)).thenReturn(mDeviceDataList);
        int size = mDeviceDataList.size();
        assertEquals(size,mDeviceDetailsPresenter.getConnectedDeviceCount(profile));
    }

    /**
     * Test Function to get count of Connected Devices.
     */
    @Test
    public void test_getConnectedDeviceCount_null(){
        int profile = 1;
        int size = 0;
        when(mDeviceDetailsModel.getConnectedDevices(profile)).thenReturn(null);
        mDeviceDetailsPresenter.getConnectedDeviceCount(profile);
        assertEquals(size,mDeviceDetailsPresenter.getConnectedDeviceCount(profile));
    }


    /**
     * @brief Test function used to check the in-progress status of pairing of device
     */
    @Test
    public void test_onPairingStatusChanged_inProgress() {
        mDeviceDetailsPresenter.onPairingStatusChanged(PhoneConstants.IN_PROGRESS);

    }

    /**
     * @brief Test function used to check the paired device list change
     */
    @Test
    public void test_onPairedDeviceListChanged(){
        List<DeviceData> deviceData = new ArrayList<>();
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        mDeviceDetailsPresenter.onPairedDeviceListChanged(deviceData);
    }

    /**
     * @brief Test function used to check paired device list change when device details view is null
     */
    @Test
    public void test_onPairedDeviceListChangedNull() throws NoSuchFieldException, IllegalAccessException {
        List<DeviceData> deviceData = new ArrayList<>();
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        mDeviceDetailsPresenter.onPairedDeviceListChanged(deviceData);
    }

    /**
     * @brief Test function used to test packageNameOnTopActivityChanged
     */
    @Test
    public void test_packageNameOnTopActivityChanged(){
        List<DeviceData> deviceData = new ArrayList<>();
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        mDeviceDetailsPresenter.addTopActivityChangeListener(mTopActivityChangeListener);
        mDeviceDetailsPresenter.packageNameOnTopActivityChanged("packageName");
    }

    /**
     * @brief Test function used to test packageNameOnTopActivityChanged device data is null
     */
    @Test
    public void test_packageNameOnTopActivityChangedNull() throws NoSuchFieldException, IllegalAccessException {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        mDeviceDetailsPresenter.addTopActivityChangeListener(null);
        mDeviceDetailsPresenter.packageNameOnTopActivityChanged("packageName");
    }

    /**
     * @brief Test function used to test notifyScreenOffStatusChanged
     */
    @Test
    public void test_notifyScreenOffStatusChanged(){
        mDeviceDetailsPresenter.notifyScreenOffStatusChanged(0);
    }

    /**
     * @brief Test function used to remove the favorite interface view.
     */
    @Test
    public void test_removeFavoriteDeviceView() throws  Exception {
        List<IFavoriteDeviceDetailsView> mFavoriteDeviceDetailsView = new ArrayList<>();
        mFavoriteDeviceDetailsView.remove(favoriteDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mFavoriteDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mFavoriteDeviceDetailsView);
        mDeviceDetailsPresenter.removeFavoriteDeviceView(favoriteDeviceDetailsView);
        assertNotNull(mFavoriteDeviceDetailsView);
    }

    /**
     * @brief Test function used to remove the favorite interface view.
     */
    @Test
    public void test_removeFavoriteDeviceView_null() throws  Exception {
        List<IFavoriteDeviceDetailsView> mFavoriteDeviceDetailsView = new ArrayList<>();
        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mFavoriteDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mFavoriteDeviceDetailsView);
        mDeviceDetailsPresenter.removeFavoriteDeviceView(null);
        assertEquals(0, mFavoriteDeviceDetailsView.size());
    }

    /**
     * @brief Test function used to add the favorite interface view.
     */
    @Test
    public void test_addFavoriteDeviceView() throws  Exception {
        List<IFavoriteDeviceDetailsView> mFavoriteDeviceDetailsView = new ArrayList<>();
        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mFavoriteDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mFavoriteDeviceDetailsView);
        mDeviceDetailsPresenter.addFavoriteDeviceView(favoriteDeviceDetailsView);
        assertNotNull(mFavoriteDeviceDetailsView);
    }

    /**
     * @brief Test function used to  add the favorite interface view.
     */
    @Test
    public void test_addFavoriteDeviceView_null() throws  Exception {
        List<IFavoriteDeviceDetailsView> mFavoriteDeviceDetailsView = new ArrayList<>();
        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mFavoriteDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mFavoriteDeviceDetailsView);
        mDeviceDetailsPresenter.addFavoriteDeviceView(null);
        assertNotNull(mFavoriteDeviceDetailsView);
    }

    /**
     * @brief Test function used to add the profile device interface view.
     */
    @Test
    public void test_addProfileDeviceView() throws  Exception {
        List<IProfileDetailsView> mProfileDetailsView = new ArrayList<>();
        mProfileDetailsView.add(profileDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mProfileDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mProfileDetailsView);
        mDeviceDetailsPresenter.addProfileDeviceView(profileDetailsView);
        assertNotNull(mProfileDetailsView);
    }

    /**
     * @brief Test function used to remove the favorite interface view.
     */
    @Test
    public void test_removeProfileDeviceView() throws  Exception {
        List<IProfileDetailsView> mProfileDetailsView = new ArrayList<>();
        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mProfileDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mProfileDetailsView);
        mDeviceDetailsPresenter.removeProfileDeviceView(profileDetailsView);
        assertNotNull(mProfileDetailsView);
    }

    /**
     * @brief Test function used to add the profile device interface view.
     */
    @Test
    public void test_addProfileDeviceView_null() throws  Exception {
        List<IProfileDetailsView> mProfileDetailsView = new ArrayList<>();
        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mProfileDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mProfileDetailsView);
        mDeviceDetailsPresenter.addProfileDeviceView(null);
        assertNotNull(mProfileDetailsView);
    }

    /**
     * @brief Test function used to remove the favorite interface view.
     */
    @Test
    public void test_removeProfileDeviceView_null() throws  Exception {
        List<IProfileDetailsView> mProfileDetailsView = new ArrayList<>();
        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mProfileDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mProfileDetailsView);
        mDeviceDetailsPresenter.removeProfileDeviceView(null);
        assertNotNull(mProfileDetailsView);
    }

    /**
     * @brief Test function used to check the success status of pairing of device
     */
    @Test
    public void test_onPairingStatusChanged_success() {
        mDeviceDetailsPresenter.onPairingStatusChanged(PhoneConstants.SUCCESS);
    }

    /**
     * @brief Test function used to check the failure status of pairing of device
     */
    @Test
    public void test_onPairingStatusChanged_failure() {
        mDeviceDetailsPresenter.onPairingStatusChanged(PhoneConstants.FAILURE);

    }

    /**
     * @brief Test function used to check the supported profile list change event
     */
    @Test
    public void test_onSupportedProfileListChanged() {
        mDeviceDetailsPresenter.onSupportedProfileListChanged(mDeviceData);
    }

    /**
     * @brief Test function used to check the supported profile list change event
     */
    @Test
    public void test_onPairSuccessAndSupportedProfileListChanged() {
        mDeviceDetailsPresenter.onPairingStatusChanged(PhoneConstants.SUCCESS);
        mDeviceDetailsPresenter.onSupportedProfileListChanged(mDeviceData);
    }

    /**
     * @brief Test function used to set the favorite device.
     */
    @Test
    public void test_setFavoriteDevice() {
        mDeviceDetailsPresenter.setFavoriteDevice(1, mDeviceId);
        verify(mDeviceDetailsModel, atLeastOnce()).setFavoriteDevice(1, mDeviceId);
    }
    /**
     * @brief Test function used to set the favorite device with device detail model as null.
     */
    @Test
    public void test_setFavoriteDeviceNull() throws NoSuchFieldException, IllegalAccessException {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.setFavoriteDevice(1, null);
    }
    /**
     * @brief Test function used to return the number of favorite device Ids.
     */
    @Test
    public void test_getFavoriteDeviceCount(){
        List< String >  favouriteList = Arrays.asList(new String[]{"AA", "BB" });
        when(mDeviceDetailsPresenter.getFavoriteDeviceListIds()).thenReturn(favouriteList);
        assertEquals(2,mDeviceDetailsPresenter.getFavoriteDeviceCount());
    }

    /**
     * @brief Test function used to return the number of favorite device Ids.
     */
    @Test
    public void test_getFavoriteDeviceCount_null(){
        List< String >  favouriteList = null;
        when(mDeviceDetailsPresenter.getFavoriteDeviceListIds()).thenReturn(favouriteList);
        mDeviceDetailsPresenter.getFavoriteDeviceCount();
    }

    /**
     * @brief Test function used to  check whether the replace device connection needed or directly
     *        connect.
     */
    @Test
    public void test_decideConnectionProcess_pairing_successful() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("Iphone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
        mDeviceDataList.add(mDeviceData);
        Method method = mDeviceDetailsPresenter.getClass()
                .getDeclaredMethod("getDevicesCountExcludeDeviceData", new Class[]{int.class,
                        DeviceData.class});
        method.setAccessible(true);
        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).
                thenReturn(mDeviceDataList);
        method.invoke(mDeviceDetailsPresenter,PhoneHmiConstants.KEY_PBAP_PROFILE, mDeviceData);
        mDeviceDetailsPresenter.decideConnectionProcess(mDeviceData, true, 1,false);
    }

    /**
     * @brief Test function used to get the device list.
     */
    @Test
    public void test_getDevicesList() {
        List<ListData> deviceList = new ArrayList<>();
        deviceList.add(mListData);
        when(mDeviceDetailsModel.getDevicesList()).thenReturn(deviceList);
        assertEquals(deviceList, mDeviceDetailsPresenter.getDevicesList());
    }

    /**
     * @brief Test function used to  check whether the replace device connection needed or directly
     *        connect.
     */
    @Test
    public void test_decideConnectionProcess_pairing_failure() throws Exception{
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("Iphone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
        mDeviceDataList.add(mDeviceData);
        Method method = mDeviceDetailsPresenter.getClass()
                .getDeclaredMethod("getDevicesCountExcludeDeviceData", new Class[]{int.class,
                        DeviceData.class});
        method.setAccessible(true);
        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).
                thenReturn(mDeviceDataList);
        method.invoke(mDeviceDetailsPresenter,PhoneHmiConstants.KEY_HFP_PROFILE, mDeviceData);
        mDeviceDetailsPresenter.decideConnectionProcess(mDeviceData,false, 2,true);
    }

    /**
     * @brief Test function used to  check whether the replace device connection needed or directly
     *        connect.
     */
    @Test
    public void test_decideConnectionProcess_connectFirst() throws Exception {
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("Iphone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AndroidPhone");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profile = new HashMap<>();
        profile.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profile.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        deviceData.setProfileMap(profile);
        mDeviceDataList.add(mDeviceData);
        Method method = mDeviceDetailsPresenter.getClass()
                .getDeclaredMethod("getDevicesCountExcludeDeviceData", new Class[]{int.class,
                        DeviceData.class});
        method.setAccessible(true);
        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).
                thenReturn(mDeviceDataList);
        method.invoke(mDeviceDetailsPresenter,PhoneHmiConstants.KEY_HFP_PROFILE, deviceData);
        mDeviceDetailsPresenter.decideConnectionProcess(deviceData, true, 2,true);
    }

    /**
     * @brief Test function used to  check whether the replace device connection needed or directly
     *        connect.
     */
    @Test
    public void test_decideConnectionProcess_connectSecond() throws Exception {
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("Iphone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AndroidPhone");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profile = new HashMap<>();
        profile.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profile.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        deviceData.setProfileMap(profile);

        DeviceData devicedata = new DeviceData();
        devicedata.setDeviceId("WindowsPhone");
        devicedata.setDeviceName("a");
        devicedata.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profilemap = new HashMap<>();
        profilemap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profilemap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        devicedata.setProfileMap(profilemap);

        mDeviceDataList.add(deviceData);
        mDeviceDataList.add(mDeviceData);
        Method method = mDeviceDetailsPresenter.getClass()
                .getDeclaredMethod("getDevicesCountExcludeDeviceData", new Class[]{int.class,
                        DeviceData.class});
        method.setAccessible(true);
        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).
                thenReturn(mDeviceDataList);
        method.invoke(mDeviceDetailsPresenter,PhoneHmiConstants.KEY_HFP_PROFILE, devicedata);
        mDeviceDetailsPresenter.decideConnectionProcess(devicedata, true, 2,true);
    }

    /**
     * @brief Test function used to  check whether the replace device connection needed or directly
     *        connect.
     */
    @Test
    public void test_decideConnectionProcess_connectSecond_multiPhone_pairing() throws Exception {
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("AndroidPhone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AndroidPhone");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profile = new HashMap<>();
        profile.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profile.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        deviceData.setProfileMap(profile);

        DeviceData devicedata = new DeviceData();
        devicedata.setDeviceId("WindowsPhone");
        devicedata.setDeviceName("a");
        devicedata.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profilemap = new HashMap<>();
        profilemap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profilemap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        devicedata.setProfileMap(profilemap);

        mDeviceDataList.add(deviceData);
//        mDeviceDataList.add(mDeviceData);
        mDeviceDataList.add(devicedata);
        Method method = mDeviceDetailsPresenter.getClass()
                .getDeclaredMethod("getDevicesCountExcludeDeviceData", new Class[]{int.class,
                        DeviceData.class});
        method.setAccessible(true);
        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).
                thenReturn(mDeviceDataList);
        when(mDeviceDetailsModel.getMultiPhoneSupport()).thenReturn(true);
        method.invoke(mDeviceDetailsPresenter,PhoneHmiConstants.KEY_HFP_PROFILE, devicedata);
        mDeviceDetailsPresenter.decideConnectionProcess(devicedata, true, 2,true);
    }

    /**
     * @brief Test function used to  check whether the replace device connection needed or directly
     *        connect.
     */
    @Test
    public void test_decideConnectionProcess_connectSecond_multiPhone_notPairing() throws Exception {
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("AndroidPhone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AndroidPhone");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profile = new HashMap<>();
        profile.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profile.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        deviceData.setProfileMap(profile);


        DeviceData devicedata = new DeviceData();
        devicedata.setDeviceId("WindowsPhone");
        devicedata.setDeviceName("a");
        devicedata.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profilemap = new HashMap<>();
        profilemap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profilemap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        devicedata.setProfileMap(profilemap);

        mDeviceDataList.add(deviceData);
        mDeviceDataList.add(devicedata);
        Method method = mDeviceDetailsPresenter.getClass()
                .getDeclaredMethod("getDevicesCountExcludeDeviceData", int.class,
                        DeviceData.class);
        method.setAccessible(true);
        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).
                thenReturn(mDeviceDataList);
        when(mDeviceDetailsModel.getMultiPhoneSupport()).thenReturn(true);
        method.invoke(mDeviceDetailsPresenter,PhoneHmiConstants.KEY_HFP_PROFILE, devicedata);
        mDeviceDetailsPresenter.decideConnectionProcess(devicedata, false, 2,true);
    }

    /**
     * @brief Test function used to  check whether the replace device connection needed or directly
     *        connect.
     */
    @Test
    public void test_decideConnectionProcess_null() throws Exception {
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("Iphone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
        mDeviceDataList.add(mDeviceData);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AndroidPhone");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profile = new HashMap<>();
        profile.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profile.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        deviceData.setProfileMap(profile);
        mDeviceDataList.add(deviceData);

        DeviceData devicedata = new DeviceData();
        devicedata.setDeviceId("WindowsPhone");
        devicedata.setDeviceName("a");
        devicedata.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profilemap = new HashMap<>();
        profilemap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profilemap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        devicedata.setProfileMap(profilemap);
        mDeviceDataList.add(devicedata);

        Method method = mDeviceDetailsPresenter.getClass()
                .getDeclaredMethod("getDevicesCountExcludeDeviceData", new Class[]{int.class,
                        DeviceData.class});
        method.setAccessible(true);
        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).
                thenReturn(mDeviceDataList);
        method.invoke(mDeviceDetailsPresenter,PhoneHmiConstants.KEY_HFP_PROFILE, devicedata);
        mDeviceDetailsPresenter.decideConnectionProcess(null, true, 2,true);
    }

    /**
     * @brief Test function used to used to handle on click event of profile connection option.
     */
    @Test
    public void test_handleProfileConnectionOnClick_AA() throws Exception {
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("Iphone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AndroidPhone");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE, true);
        HashMap<Integer,Integer> profile = new HashMap<>();
        profile.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profile.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        profile.put(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,2);
        profile.put(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,2);
        deviceData.setProfileMap(profile);
        mDeviceDataList.add(deviceData);
        mDeviceDetailsPresenter.handleProfileConnectionOnClick(mListData, deviceData, 1);
    }

    /**
     * @brief Test function used to used to handle on click event of profile connection option.
     */
    @Test
    public void test_handleProfileConnectionOnClick_CP() throws Exception {
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("Iphone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AndroidPhone");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE, true);
        HashMap<Integer,Integer> profile = new HashMap<>();
        profile.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profile.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        profile.put(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,2);
        profile.put(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,2);
        deviceData.setProfileMap(profile);
        mDeviceDataList.add(deviceData);
        mDeviceDetailsPresenter.handleProfileConnectionOnClick(mListData, deviceData, 1);
    }

    /**
     * @brief Test function used to used to handle on click event of profile connection option.
     */
    @Test
    public void test_handleProfileConnectionOnClick_CL() throws Exception {
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("Iphone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AndroidPhone");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE, true);
        HashMap<Integer,Integer> profile = new HashMap<>();
        profile.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profile.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        deviceData.setProfileMap(profile);
        mDeviceDataList.add(deviceData);
        mDeviceDetailsPresenter.handleProfileConnectionOnClick(mListData, deviceData, 1);
    }

    /**
     * @brief Test function used to used to handle on click event of profile connection option.
     */
    @Test
    public void test_handleProfileConnectionOnClick_HFP() throws Exception {
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("Iphone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AndroidPhone");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_HFP_PROFILE, true);
        HashMap<Integer,Integer> profile = new HashMap<>();
        profile.put(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,1);
        profile.put(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,2);
        deviceData.setProfileMap(profile);
        mDeviceDataList.add(deviceData);
        deviceData.setProfileMap(profile);
        mDeviceDetailsPresenter.handleProfileConnectionOnClick(mListData, deviceData, 1);
    }

    /**
     * @brief Test function used to used to handle on click event of profile connection option.
     */
    @Test
    public void test_handleProfileConnectionOnClick_A2DP() throws Exception {
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("Iphone");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        profileMap.put(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE, 1);
        mDeviceData.setProfileMap(profileMap);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AndroidPhone");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_A2DP_PROFILE, true);
        HashMap<Integer,Integer> profile = new HashMap<>();
        profile.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profile.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        profile.put(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,2);
        profile.put(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,2);
        deviceData.setProfileMap(profile);
        mDeviceDataList.add(deviceData);
        mDeviceDetailsPresenter.handleProfileConnectionOnClick(mListData, deviceData, 1);
    }

    /**
     * @brief Method used to keep the previousViewed screen id.
     */
    @Test
    public void test_setPreviousViewedScreen(){
        int previousViewedScreenId = 1;
        mDeviceDetailsPresenter.setPreviousViewedScreen(previousViewedScreenId);
        verify(mDeviceDetailsModel,atLeastOnce()).setPreviousState(previousViewedScreenId);
        when(mDeviceDetailsModel.getPreviousState()).thenReturn(previousViewedScreenId);
        assertEquals(previousViewedScreenId,mDeviceDetailsPresenter.getPreviousViewedScreen());
    }

    /**
     * @brief Test function used to returns the number of connected devices
     */
    @Test
    public void test_getDevicesCountExcludeDeviceData() throws Exception{
        List<DeviceData> deviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("1");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
        deviceDataList.add(mDeviceData);
        Method method = mDeviceDetailsPresenter.getClass()
                .getDeclaredMethod("getDevicesCountExcludeDeviceData", new Class[]{int.class,
                        DeviceData.class});
        method.setAccessible(true);
        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).
                thenReturn(deviceDataList);
        method.invoke(mDeviceDetailsPresenter,PhoneHmiConstants.KEY_HFP_PROFILE, mDeviceData);
    }

    /**
     * @brief Test function used to returns the number of connected devices
     */
    @Test
    public void test_getDevicesCountExcludeDeviceData_connectedDevices_null() throws Exception{
        Method method = mDeviceDetailsPresenter.getClass()
                .getDeclaredMethod("getDevicesCountExcludeDeviceData", new Class[]{int.class,
                        DeviceData.class});
        method.setAccessible(true);
        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).
                thenReturn(null);
        method.invoke(mDeviceDetailsPresenter,PhoneHmiConstants.KEY_HFP_PROFILE, mDeviceData);
    }

    /**
     * @brief Test function used to returns the number of connected devices
     */
    @Test
    public void test_getDevicesCountExcludeDeviceData_connectedDevice_null() throws Exception{
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(null);
        Method method = mDeviceDetailsPresenter.getClass()
                .getDeclaredMethod("getDevicesCountExcludeDeviceData", new Class[]{int.class,
                        DeviceData.class});
        method.setAccessible(true);
        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).
                thenReturn(deviceDataList);
        method.invoke(mDeviceDetailsPresenter,PhoneHmiConstants.KEY_HFP_PROFILE, mDeviceData);
    }

    /**
     * @brief Test function used to  decide the favorite screen.
     */
    @Test
    public void test_decideFavoriteNoFavorite() {
        List< String >  favouriteList = Arrays.asList(new String[]{ });
        when(mDeviceDetailsPresenter.getFavoriteDeviceListIds()).thenReturn(favouriteList);
        mDeviceDetailsPresenter.decideFavorite(mDeviceData);
    }

    /**
     * @brief Test function used to  decide the favorite screen.
     */
    @Test
    public void test_decideFavoriteOneFavorite() {
        List< String >  favouriteList = Arrays.asList(new String[]{"AA" });
        when(mDeviceDetailsPresenter.getFavoriteDeviceListIds()).thenReturn(favouriteList);
        mDeviceDetailsPresenter.decideFavorite(mDeviceData);
    }
    /**
     * @brief Test function used to  decide the favorite screen.
     */
    @Test
    public void test_decideFavoriteTwoFavorite() {
        List< String >  favouriteList = Arrays.asList(new String[]{"AA", "BB" });
        when(mDeviceDetailsPresenter.getFavoriteDeviceListIds()).thenReturn(favouriteList);
        mDeviceDetailsPresenter.decideFavorite(mDeviceData);
    }

    /**
     * @brief Test function used to  decide the favorite screen.
     */
    @Test
    public void test_decideFavoriteThreeFavorite() {
        List< String >  favouriteList = Arrays.asList(new String[]{"AA", "BB", "CC" });
        when(mDeviceDetailsPresenter.getFavoriteDeviceListIds()).thenReturn(favouriteList);
        mDeviceDetailsPresenter.decideFavorite(mDeviceData);
    }

    /**
     * @brief Test function used to  decide the favorite screen.
     */
    @Test
    public void test_decideFavoriteThreeFavorite_deviceData_null() {
        List< String >  favouriteList = Arrays.asList(new String[]{"AA", "BB", "CC" });
        when(mDeviceDetailsPresenter.getFavoriteDeviceListIds()).thenReturn(favouriteList);
        mDeviceDetailsPresenter.decideFavorite(null);
    }

    /**
     * @brief Test function used to get the pairing status.
     */
    @Test
    public void test_getPairingStatus() {
        mDeviceDetailsPresenter.getPairingStatus();
        verify(mDeviceDetailsModel ,atLeastOnce()).getPairingStatus();
    }

    /**
     * @brief Test function used to get the pairing status device details model is null
     */
    @Test
    public void test_getPairingStatusNull() throws NoSuchFieldException, IllegalAccessException {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.getPairingStatus();
    }

    /**
     * @brief Test function used to  get the device data which is to be connected.
     */
    @Test
    public void test_getDeviceDataToConnect() {
        when(mDeviceDetailsModel.getDeviceDataToConnect()).thenReturn(mDeviceData);
    }

    /**
     * @brief Test function used to get the sorted devices list.
     */
    @Test
    public void test_getSortedDeviceList() {
        List< String > sortedList = Arrays.asList(new String[]{"AA", "BB","CC" });
        when(mDeviceDetailsModel.getSortedDeviceList()).thenReturn(sortedList);
        assertEquals(sortedList, mDeviceDetailsPresenter.getSortedDeviceList());
    }

    /**
     * @brief Test function used to check the default status of pairing of device
     */
    @Test
    public void test_onPairingStatusChanged_default() {
        mDeviceDetailsPresenter.onPairingStatusChanged(DEFAULT_VALUE);
    }

    /**
     * @brief Test function used to check the default state value
     */
    @Test
    public void test_setCurrentState_default() {
        boolean DEFAULT_VALUE = false;
        mDeviceDetailsPresenter.setCurrentState(DEFAULT_VALUE);
    }

    /**
     * @brief Test function used to check the SSP cancel state value
     */
    @Test
    public void test_setCurrentState_sspCancel() {
        mDeviceDetailsPresenter.setCurrentState(PhoneHmiConstants.SSP_PAIRING_CANCEL_STATE);
    }

    /**
     * @brief Test function used to check the negative state value
     */
    @Test
    public void test_setCurrentState_negative() {
        mDeviceDetailsPresenter.setCurrentState(STATE_VALUE_NEGATIVE);
    }


    /**
     * @brief Test function used to check SSP pairing request accept status
     */
    @Test
    public void test_pairingSspAccept() {
        mDeviceDetailsPresenter.pairingSspAccept();

    }

    /**
     * @brief Test function used to check SSP pairing request reject status
     */
    @Test
    public void test_pairingSspReject() {
        mDeviceDetailsPresenter.pairingSspReject();

    }

    @Test
    public void test_resetBindRequestStatus() {
        mDeviceDetailsPresenter.resetBindRequestStatus();

    }

    /**
     * @brief Test function used to check SSP pair request with pair-code from service
     */
    @Test
    public void test_onSspPairRequest_pairCode() {
        mDeviceDetailsPresenter.onSspPairRequest(PAIR_CODE_NORMAL);

    }

    /**
     * @brief Test function used to check SSP pair request with default pair-code value.
     */
    @Test
    public void test_onSspPairRequest_default() {
        mDeviceDetailsPresenter.onSspPairRequest(DEFAULT_VALUE);

    }

    /**
     * @brief Test function used to check SSP pair request with negative pair-code.
     */
    @Test
    public void test_onSspPairRequest_negative() {
        mDeviceDetailsPresenter.onSspPairRequest(PAIR_CODE_NEGATIVE);

    }

    /**
     * @brief Test function used to get connected devices.
     */
    @Test
    public void test_getConnectedDevices() {
        int profile = 1;
        mDeviceDataList = new ArrayList<>();
        mDeviceData.setDeviceId("1");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
        mDeviceDataList.add(mDeviceData);
        when(mDeviceDetailsModel.getConnectedDevices(profile)).thenReturn(mDeviceDataList);
        assertEquals(mDeviceDataList,mDeviceDetailsPresenter.getConnectedDevices(profile));
    }

    /**
     * @brief Test function used for handling the multi phone support status from service.
     */
    @Test
    public void test_onMultiPhoneStatusChanged() throws Exception{
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(  mDeviceDetailsView);

        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);

        boolean status = true ;
        mDeviceDetailsPresenter.onMultiPhoneStatusChanged(status);
        verify(mDeviceDetailsView ,atLeastOnce()).onMultiPhoneStatusChanged(status);

    }
    /**
     * @brief Test function used for handling the multi phone status when device details view as null.
     */
    @Test
    public void test_onMultiPhoneStatusChangedNull() throws Exception{
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.onMultiPhoneStatusChanged(true);
    }
    /**
     * @brief Test function used to notify the favorite device list changes.
     */
    @Test
    public void test_onFavoriteListChanged() throws  Exception {
        List< String >  favoriteList = Arrays.asList(new String[]{"AA", "BB"});
        List<IFavoriteDeviceDetailsView> mFavoriteDeviceDetailsView = new ArrayList<>();
        mFavoriteDeviceDetailsView.add(favoriteDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mFavoriteDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mFavoriteDeviceDetailsView);

        mDeviceDetailsPresenter.onFavoriteListChanged(favoriteList);
        verify(favoriteDeviceDetailsView, atLeastOnce()).onFavoriteDeviceListChanged(favoriteList);

    }

    /**
     * @brief Test function used to set multi phone support status.
     */
    @Test
    public void test_setMultiPhoneSupport() {
        boolean status = true ;
        mDeviceDetailsPresenter.setMultiPhoneSupport(status);
        verify(mDeviceDetailsModel, atLeastOnce()).setMultiPhoneSupport(status);
    }

    /**
     * @brief Test function used to get multi phone support status.
     */
    @Test
    public void test_getProfileSupportingStatus() {
        boolean status = true ;
        int profileType = PhoneHmiConstants.KEY_HFP_PROFILE;
        when(mDeviceDetailsModel.getProfileSupportingStatus(mDeviceData, profileType)).thenReturn(status);
        assertEquals(mDeviceDetailsPresenter.getProfileSupportingStatus(mDeviceData, profileType),status);
    }

    /**
     * @brief Test function used to notify the decide profile connection type screen change.
     */
    @Test
    public void test_decideConnectionType() {
        List<Integer> supportingProjectionList = new ArrayList<>();
        supportingProjectionList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
        when(mDeviceDetailsModel.getCurrentPairedDeviceData()).thenReturn(mDeviceData);
        when(mProjectionDetailsPresenter.getSupportingProjection(mDeviceData)).thenReturn(supportingProjectionList);
        mDeviceDetailsPresenter.decideConnectionType();
    }

    /**
     * @brief Test function used to get the Hfp connection status changed.
     */
    @Test
    public void test_onHfpStatusChanged() throws  Exception {
        String deviceId = "aa";
        int status = 0;
        List<IProfileDetailsView> mProfileDetailsView = new ArrayList<>();
        mProfileDetailsView.add(profileDetailsView);

        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mProfileDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mProfileDetailsView);
        mDeviceDetailsPresenter.onHfpStatusChanged(deviceId, status);
        verify(profileDetailsView, atLeastOnce()).onHfpStatusChanged(deviceId, status);
    }

    /**
     * @brief Test function used to get the A2dp connection status changed.
     */
    @Test
    public void test_onA2dpStatusChanged() throws  Exception {
        String deviceId = "aa";
        int status = 0;
        List<IProfileDetailsView> mProfileDetailsView = new ArrayList<>();
        mProfileDetailsView.add(profileDetailsView);

        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mProfileDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mProfileDetailsView);
        mDeviceDetailsPresenter.onA2dpStatusChanged(deviceId, status);
        verify(profileDetailsView, atLeastOnce()).onA2dpStatusChanged(deviceId, status);
    }

    /**
     * @brief Test function used to get the projection connection status changed.
     */
    @Test
    public void test_onProjectionStatusChanged() throws  Exception {
        String deviceId = "aa";
        int status = 0;
        int projectionType = PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE;
        List<IProfileDetailsView> mProfileDetailsView = new ArrayList<>();
        mProfileDetailsView.add(profileDetailsView);

        Field field = mDeviceDetailsPresenter.getClass().
                getDeclaredField("mProfileDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mProfileDetailsView);
        mDeviceDetailsPresenter.onProjectionStatusChanged(deviceId, status, projectionType);
        verify(profileDetailsView, atLeastOnce()).onProjectionStatusChanged(deviceId, status, projectionType);
    }

    /**
     * @brief Method used to keep the previousViewed screen id.
     */
    @Test
    public void test_setConnectionRequestedDevice(){
        String deviceId = "AAAA";
        mDeviceDetailsPresenter.setConnectionRequestedDevice(deviceId, PhoneHmiConstants.KEY_HFP_PROFILE);
        verify(mDeviceDetailsModel,atLeastOnce()).setConnectionRequestedDevice(deviceId,
                PhoneHmiConstants.KEY_HFP_PROFILE);

    }

    /**
     * @brief Test function used to get connected devices with null value.
     */
    @Test
    public void test_getConnectedDevices_null() {
        int profile = 1;
        List mDeviceDetailsList = null;
        when(mDeviceDetailsModel.getConnectedDevices(profile)).thenReturn(mDeviceDetailsList);
        assertEquals(mDeviceDetailsList,mDeviceDetailsPresenter.getConnectedDevices(profile));
    }

    /**
     * @brief Test function used to change the profile state with device id null
     */
    @Test
    public void test_changeFunctionIconState_deviceId_null() {
        String deviceId = null;
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsPresenter.changeFunctionIconState(deviceId, functionType, state);

    }

    /**
     * @brief Test function used to change the profile state with device id empty
     */
    @Test
    public void test_changeFunctionIconState_deviceId_empty() {
        String deviceId = "";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsPresenter.changeFunctionIconState(deviceId, functionType, state);

    }

    /**
     * @brief Test function used to change the profile state with device id
     */
    @Test
    public void test_changeFunctionIconState_deviceId_normal() {
        String deviceId = "234567";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsPresenter.changeFunctionIconState(deviceId, functionType, state);

    }

    /**
     * @brief Test function used to change the profile state with function type Phone
     */
    @Test
    public void test_changeFunctionIconState_functionType_phone() {
        String deviceId = "234567";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsPresenter.changeFunctionIconState(deviceId, functionType, state);

    }

    /**
     * @brief Test function used to change the profile state with function type Media
     */
    @Test
    public void test_changeFunctionIconState_functionType_media() {
        String deviceId = "234567";
        int functionType = PhoneHmiConstants.FUNCTION_MEDIA;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsPresenter.changeFunctionIconState(deviceId, functionType, state);

    }

    /**
     * @brief Test function used to change the profile state with function type Projection
     */
    @Test
    public void test_changeFunctionIconState_functionType_projection() {
        String deviceId = "234567";
        int functionType = PhoneHmiConstants.FUNCTION_PROJECTION;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsPresenter.changeFunctionIconState(deviceId, functionType, state);

    }

    /**
     * @brief Test function used to change the profile state with function type Invalid
     */
    @Test
    public void test_changeFunctionIconState_functionType_invalid() {
        String deviceId = "234567";
        int functionType = 6;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsPresenter.changeFunctionIconState(deviceId, functionType, state);

    }

    /**
     * @brief Test function used to change the profile state with state connected
     */
    @Test
    public void test_changeFunctionIconState_state_connected() {
        String deviceId = "234567";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsPresenter.changeFunctionIconState(deviceId, functionType, state);

    }

    /**
     * @brief Test function used to change the profile state with state disconnected
     */
    @Test
    public void test_changeFunctionIconState_state_disconnected() {
        String deviceId = "234567";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
        mDeviceDetailsPresenter.changeFunctionIconState(deviceId, functionType, state);

    }

    /**
     * @brief Test function used to change the profile state with state invalid
     */
    @Test
    public void test_changeFunctionIconState_state_invalid() {
        String deviceId = "234567";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = 6;
        mDeviceDetailsPresenter.changeFunctionIconState(deviceId, functionType, state);

    }

    /**
     * @brief Test function invoked when connection status of the device is changed and deviceId
     * is null.
     */
    @Test
    public void test_onDeviceDataStatusChanged_notNull() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(  mDeviceDetailsView);

        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);

        mDeviceDetailsPresenter.onDeviceDataStatusChanged(mDeviceData);
        verify(mDeviceDetailsView, atLeastOnce()).onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test method to handle the connected device details events.
     */
    @Test
    public void test_onAudioGatewayStateChanged() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(  mDeviceDetailsView);

        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);

        mDeviceDetailsPresenter.onAudioGatewayStateChanged(mDeviceData);
        verify(mDeviceDetailsView, atLeastOnce()).onAudioGatewayStateChanged(mDeviceData);
    }

    /**
     * @brief Test method to handle audio gateway state is changed when device details view is null.
     */
    @Test
    public void test_onAudioGatewayStateChangedNull() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.onAudioGatewayStateChanged(mDeviceData);
    }

    /**
     * @brief Test method to handle update device list when device details view is null
     */
    @Test
    public void test_updateDeviceList() throws NoSuchFieldException, IllegalAccessException {
        List<DeviceData> deviceData = new ArrayList<>();
        CopyOnWriteArrayList<IDeviceDetailsView> deviceDetailsViewList = new CopyOnWriteArrayList<>();
        deviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, deviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        mDeviceDetailsPresenter.updateDeviceList();
    }

    /**
     * @brief Test method to handle update device list when device details view is null
     */
    @Test
    public void test_updateDeviceListNull() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        mDeviceDetailsPresenter.updateDeviceList();
    }

    /**
     * @brief Test function used to get connected device details.
     */
    @Test
    public void test_getConnectedDeviceDetails() {
        when(mDeviceDetailsModel.getConnectedDeviceDetails(mDeviceId)).thenReturn(mDeviceData);
        mDeviceDetailsPresenter.getConnectedDeviceDetails(mDeviceId);
    }
    @Test
    public void testIsNotIntermediateConnectionStatusForAnyDevice() throws Exception {
        when(mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice()).thenReturn(true);

        boolean result = mDeviceDetailsPresenter.isNotIntermediateConnectionStatusForAnyDevice();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to get test AddView.
     */
    @Test
    public void test_addView() throws Exception {
        mDeviceDetailsPresenter.addView(null);
    }

    /**
     * @brief Test function used to get RemoveView.
     */
    @Test
    public void test_removeView() throws Exception {
        mDeviceDetailsPresenter.removeView(null);
    }

    /**
     * @brief Test function used to get test CancelDiscovery.
     */
    @Test
    public void test_cancelDiscovery() throws Exception {
        mDeviceDetailsPresenter.cancelDiscovery();
    }

    /**
     * @brief Test function used to test CloseCurrentPopup.
     */
    @Test
    public void test_closeCurrentPopup() throws Exception {
        mDeviceDetailsPresenter.closeCurrentPopup();
    }

    /**
     * @brief Test function used to get test SetCurrentState.
     */
    @Test
    public void test_setCurrentState() throws Exception {
        mDeviceDetailsPresenter.setCurrentState(false);
    }

    /**
     * @brief Test function used to get test OnPairingStatusChanged.
     */
    @Test
    public void test_onPairingStatusChanged() throws Exception {
        when(mDeviceDetailsModel.getCurrentPairedDeviceData()).thenReturn(mDeviceData);
        when(mDeviceDetailsModel.getLastViewedScreen()).thenReturn(0);
        when(mDeviceDetailsModel.getFavoriteDeviceCount()).thenReturn(0);
        mDeviceDetailsPresenter.onPairingStatusChanged(0);
    }

    /**
     * @brief Test function used to get test HandleSuccessScreen.
     */
    @Test
    public void test_handleSuccessScreen() throws Exception {
        mDeviceDetailsPresenter.handleSuccessScreen();
    }

    /**
     * @brief Test function used to get test ShowConfirmationPopup.
     */
    @Test
    public void test_showConfirmationPopup() throws Exception {
        DeviceData deviceData = new DeviceData();
        String deviceId = "AA:BB:CC:DD";
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        when(mDeviceDetailsModel.getMarketArea()).thenReturn(0);
        mDeviceDetailsPresenter.showConfirmationPopup(mcontext, 19, deviceData);
    }

    /**
     * @brief Test function used to get test ShowConfirmationPopup default.
     */
    @Test
    public void test_showConfirmationPopupDefaullt() throws Exception {
        DeviceData deviceData = new DeviceData();
        String deviceId = "AA:BB:CC:DD";
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        when(mDeviceDetailsModel.getMarketArea()).thenReturn(0);
        mDeviceDetailsPresenter.showConfirmationPopup(mcontext, 1, deviceData);
    }

    /**
     * @brief Test function used to get test ShowConfirmationPopup for download data pop up
     */
    @Test
    public void test_showConfirmationPopupDownloadData() throws Exception {
        DeviceData deviceData = new DeviceData();
        String deviceId = "AA:BB:CC:DD";
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        when(mDeviceDetailsModel.getMarketArea()).thenReturn(1);
        mDeviceDetailsPresenter.showConfirmationPopup(mcontext, 19, deviceData);
    }

    /**
     * @brief Test function used to get test ShowConfirmationPopup for delete phone data.
     */
    @Test
    public void test_showConfirmationPopupDeletePhoneData() throws Exception {
        DeviceData deviceData = new DeviceData();
        String deviceId = "AA:BB:CC:DD";
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        when(mPhoneBookModel.getMarketArea()).thenReturn(1);
        mDeviceDetailsPresenter.showConfirmationPopup(mcontext, 20, deviceData);
    }

    /**
     * @brief Test function used to get test GetPhoneName.
     */
    @Test
    public void test_getPhoneName() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        when(mDeviceDetailsPresenter.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).thenReturn(deviceDataList);
        String deviceName = PhoneHmiConstants.CONST_BLUETOOTH_DEFAULT_NAME;
        mDeviceDetailsPresenter.getPhoneName("deviceId");

    }

    /**
     * @brief Test function used to get test GetPhoneName with device deatils model as null
     */
    @Test
    public void test_getPhoneNameNull() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        String deviceName = PhoneHmiConstants.CONST_BLUETOOTH_DEFAULT_NAME;
        mDeviceDetailsPresenter.getPhoneName("deviceId");
    }

    /**
     * @brief Test function used to get test GetAddDeviceButtonState.
     */
    @Test
    public void test_getAddDeviceButtonState() throws Exception {
        when(mDeviceDetailsModel.getAddDeviceButtonState()).thenReturn(true);
        boolean result = mDeviceDetailsPresenter.getAddDeviceButtonState();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to get test OnSspPairRequest.
     */
    @Test
    public void test_onSspPairRequest() throws Exception {
        mDeviceDetailsPresenter.onSspPairRequest(0);
    }

    /**
     * @brief Test function used to get test SetPairedDeviceData.
     */
    @Test
    public void test_setPairedDeviceData() throws Exception {
        mDeviceDetailsPresenter.setPairedDeviceData(new DeviceData(null, null, Arrays
                .<String>asList("String")));
    }

    /**
     * @brief Test function used to get test ReplaceConnectedDevice with device details model as null
     */
    @Test
    public void test_replaceConnectedDeviceNull() throws Exception {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.replaceConnectedDevice("deviceIdToDisconnect",
                "deviceIdToConnect", 0);
    }
    /**
     * @brief Test function test onProjectionPopupOkEventTriggered default.
     */
    @Test
    public void test_onProjectionPopupOkEventTriggeredAndroid() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        Field fieldDeviceDataForProjectionSwitchPopup = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDataForProjectionSwitchPopup");
        fieldDeviceDataForProjectionSwitchPopup.setAccessible(true);
        fieldDeviceDataForProjectionSwitchPopup.set(mDeviceDetailsPresenter, deviceData);

        setPrivateField("mProjectionSwitchConnectionHandler", mock(ProjectionSwitchConnectionPopupHandler.class));
        mDeviceDetailsPresenter.onProjectionPopupOkEventTriggered( 6);
    }
    /**
     * @brief Test function test onProjectionPopupOkEventTriggered default.
     */
    @Test
    public void test_onProjectionPopupOkEventTriggeredCarplay() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        Field fieldDeviceDataForProjectionSwitchPopup = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDataForProjectionSwitchPopup");
        fieldDeviceDataForProjectionSwitchPopup.setAccessible(true);
        fieldDeviceDataForProjectionSwitchPopup.set(mDeviceDetailsPresenter, deviceData);
        setPrivateField("mProjectionSwitchConnectionHandler",mock(ProjectionSwitchConnectionPopupHandler.class));
        mDeviceDetailsPresenter.onProjectionPopupOkEventTriggered( 7);
    }
    /**
     * @brief Test function test onProjectionPopupOkEventTriggered default.
     */
    @Test
    public void test_onProjectionPopupOkEventTriggeredHFP() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        Field fieldDeviceDataForProjectionSwitchPopup = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDataForProjectionSwitchPopup");
        fieldDeviceDataForProjectionSwitchPopup.setAccessible(true);
        fieldDeviceDataForProjectionSwitchPopup.set(mDeviceDetailsPresenter, deviceData);
        setPrivateField("mProjectionSwitchConnectionHandler",mock(ProjectionSwitchConnectionPopupHandler.class));
        mDeviceDetailsPresenter.onProjectionPopupOkEventTriggered( 8);
    }
    /**
     * @brief Test function test onProjectionPopupOkEventTriggered default.
     */
    @Test
    public void test_onProjectionPopupOkEventTriggeredA2DP() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        Field fieldDeviceDataForProjectionSwitchPopup = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDataForProjectionSwitchPopup");
        fieldDeviceDataForProjectionSwitchPopup.setAccessible(true);
        fieldDeviceDataForProjectionSwitchPopup.set(mDeviceDetailsPresenter, deviceData);
        ProjectionSwitchConnectionPopupHandler mProjectionSwitchConnectionHandler = mock(ProjectionSwitchConnectionPopupHandler.class);
        setPrivateField("mProjectionSwitchConnectionHandler", mProjectionSwitchConnectionHandler);
        mDeviceDetailsPresenter.onProjectionPopupOkEventTriggered( 9);
    }
    /**
     * @brief Test function used to test DecideConnectionProcess.
     */
    @Test
    public void test_decideConnectionProcess() throws Exception {
        when(mDeviceDetailsModel.getConnectionRequestedScreenId()).thenReturn(0);
        when(mDeviceDetailsModel.getMultiPhoneSupport()).thenReturn(true);
        mDeviceDetailsPresenter.decideConnectionProcess(mDeviceData, true, 0,true);
    }

    /**
     * @brief Test function used to get test UserConnectedDevices.
     */
    @Test
    public void test_userConnectedDevices() throws Exception {
        mDeviceDetailsPresenter.userConnectedDevices("deviceId", true);
    }

    /**
     * @brief Test function used to get test HandleProfileConnectionOnClick.
     */
    @Test
    public void test_handleProfileConnectionOnClick() throws Exception {
        when(mDeviceDetailsModel.getConnectionRequestedScreenId()).thenReturn(0);
        when(mDeviceDetailsModel.getMultiPhoneSupport()).thenReturn(true);
        mDeviceDetailsPresenter.handleProfileConnectionOnClick(null, mDeviceData, 0);
    }

    /**
     * @brief Test function used to get test GetPreviousViewedScreen.
     */
    @Test
    public void test_getPreviousViewedScreen() throws Exception {
        when(mDeviceDetailsModel.getPreviousState()).thenReturn(0);
        int result = mDeviceDetailsPresenter.getPreviousViewedScreen();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test DecideFavorite.
     */
    @Test
    public void test_decideFavorite() throws Exception {
        when(mDeviceDetailsModel.getCurrentPairedDeviceData()).thenReturn(mDeviceData);
        when(mDeviceDetailsModel.getFavoriteDeviceListIds()).thenReturn(Arrays.<String>asList
                ("String"));
        mDeviceDetailsPresenter.decideFavorite(mDeviceData);
    }

    /**
     * @brief Test function used to test SetPairingStatus.
     */
    @Test
    public void test_setPairingStatus() throws Exception {
        mDeviceDetailsPresenter.setPairingStatus(true);
    }

    /**
     * @brief Test function used to test SetPairingStatus with device details model as null
     */
    @Test
    public void test_setPairingStatusNull() throws Exception {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.setPairingStatus(true);
    }

    /**
     * @brief Test function used to get test SetConnectionRequestedScreenId.
     */
    @Test
    public void test_setConnectionRequestedScreenId() throws Exception {
        mDeviceDetailsPresenter.setConnectionRequestedScreenId(0);
    }

    /**
     * @brief Test function used to get test SetConnectionRequestedScreenId with device details model as null
     */
    @Test
    public void test_setConnectionRequestedScreenIdNull() throws Exception {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.setConnectionRequestedScreenId(0);
    }

    /**
     * @brief Test function used to test GetConnectionRequestedScreenId.
     */
    @Test
    public void test_getConnectionRequestedScreenId() throws Exception {
        when(mDeviceDetailsModel.getConnectionRequestedScreenId()).thenReturn(0);
        int result = mDeviceDetailsPresenter.getConnectionRequestedScreenId();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test GetConnectionRequestedScreenId with device details model as null
     */
    @Test
    public void test_getConnectionRequestedScreenIdNull() throws Exception {
        when(mDeviceDetailsModel.getConnectionRequestedScreenId()).thenReturn(0);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        int result = mDeviceDetailsPresenter.getConnectionRequestedScreenId();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test function used test SetDeviceDataToConnect.
     */
    @Test
    public void test_setDeviceDataToConnect() throws Exception {
        mDeviceDetailsPresenter.setDeviceDataToConnect(mDeviceData);
    }

    /**
     * @brief Test function used test SetDeviceDataToConnect with device details model as null
     */
    @Test
    public void test_setDeviceDataToConnectNull() throws Exception {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.setDeviceDataToConnect(mDeviceData);
    }

    /**
     * @brief Test function used to get test GetDeviceDataToConnect with device details model as null
     */
    @Test
    public void test_getDeviceDataToConnectNull() throws Exception {
        when(mDeviceDetailsModel.getDeviceDataToConnect()).thenReturn(mDeviceData);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        DeviceData result = mDeviceDetailsPresenter.getDeviceDataToConnect();
        assertNotEquals(mDeviceData, result);
    }

    /**
     * @brief Test function used to get test GetSortedDeviceList with device details model as null
     */
    @Test
    public void test_getSortedDeviceListNull() throws Exception {
        when(mDeviceDetailsModel.getSortedDeviceList()).thenReturn(Arrays.<String>asList("String"));
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        List<String> result = mDeviceDetailsPresenter.getSortedDeviceList();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test function used to get test GetDevicesList with device details model as null
     */
    @Test
    public void test_getDevicesListNull() throws Exception {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.getDevicesList();

    }

    /**
     * @brief Test function used to get test ChangeFunctionIconState.
     */
    @Test
    public void test_changeFunctionIconState() throws Exception {
        mDeviceDetailsPresenter.changeFunctionIconState("deviceId", 0, 0);
    }

    /**
     * @brief Test function used to get test OnDeviceDataStatusChanged.
     */
    @Test
    public void test_onDeviceDataStatusChanged() throws Exception {
        mDeviceDetailsPresenter.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test function used to get test OnSortedDeviceListChanged.
     */
    @Test
    public void test_onSortedDeviceListChanged() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        mDeviceDetailsPresenter.onSortedDeviceListChanged(Arrays.<String>asList("String"));
    }

    /**
     * @brief Test function used to get test OnSortedDeviceListChanged with device details view as null
     */
    @Test
    public void test_onSortedDeviceListChangedNull() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        mDeviceDetailsPresenter.onSortedDeviceListChanged(Arrays.<String>asList("String"));
    }

    /**
     * @brief Test function used to get test OnBtDeviceCapabilitiesUpdated.
     */
    @Test
    public void test_onBtDeviceCapabilitiesUpdated() throws Exception {
        PhoneBaseModel phoneBaseModel= Mockito.mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        when(mDeviceDetailsModel.getPairedDevicesListMap()).thenReturn(new HashMap<String,
                DeviceData>() {{
            put("String", mDeviceData);
        }});
        mDeviceDetailsPresenter.showProjectionEnablePopup("deviceId", 0);
    }

    @Test
    public void test_onBtDeviceCapabilitiesUpdatedIf() throws Exception {
        PhoneBaseModel phoneBaseModel= Mockito.mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        when(mDeviceDetailsModel.getPairedDevicesListMap()).thenReturn(new HashMap<String,
                DeviceData>() {{
            put("String", mDeviceData);
        }});
        mDeviceDetailsPresenter.showProjectionEnablePopup(null, 0);
    }

    /**
     * @brief Test function used to get test OnAddDeviceButtonStateChanged.
     */
    @Test
    public void test_onAddDeviceButtonStateChanged() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        mDeviceDetailsPresenter.onAddDeviceButtonStateChanged(true);
    }

    /**
     * @brief Test function used to get test OnAddDeviceButtonStateChanged with device details view as null
     */
    @Test
    public void test_onAddDeviceButtonStateChangedNull() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        mDeviceDetailsPresenter.onAddDeviceButtonStateChanged(true);
    }

    /**
     * @brief Test function used to get test GetMultiPhoneSupport.
     */
    @Test
    public void test_getMultiPhoneSupport() throws Exception {
        when(mDeviceDetailsModel.getMultiPhoneSupport()).thenReturn(true);
        boolean result = mDeviceDetailsPresenter.getMultiPhoneSupport();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used test GetConnectionRequestedDevice.
     */
    @Test
    public void test_getConnectionRequestedDevice() throws Exception {
        when(mDeviceDetailsModel.getConnectionRequestedDevice()).thenReturn(new HashMap<Integer,
                String>() {{
            put(Integer.valueOf(0), "String");
        }});
        HashMap<Integer, String> result = mDeviceDetailsPresenter.getConnectionRequestedDevice();
        Assert.assertEquals(new HashMap<Integer, String>() {{
            put(Integer.valueOf(0), "String");
        }}, result);
    }

    /**
     * @brief Test function used test SetUserSelectedId.
     */
    @Test
    public void test_setUserSelectedId() throws Exception {
        mDeviceDetailsPresenter.setUserSelectedId("deviceId");
    }

    @Test
    public void test_cancelAllPairingPopups() {
        when(PhoneUtilities.isEightPointFourOrTenPointOneVariant(mcontext)).thenReturn(true);
        mDeviceDetailsPresenter.cancelAllPairingPopups();
    }


    @Test
    public void test_getTopActivity() {
        mDeviceDetailsPresenter.getTopActivity();
    }

    @Test
    public void test_setTopActivity() {
        mDeviceDetailsPresenter.setTopActivity("javcuhv");
    }

    @Test
    public void test_isProjectionActiveForDevice() {
        mDeviceDetailsPresenter.isProjectionActiveForDevice(1);
    }


    /**
     * @brief Test function used to get test OnSeekBarProgressChanged.
     */
    @Test
    public void test_onSeekBarProgressChanged() throws Exception {
        mDeviceDetailsPresenter.onSeekBarProgressChanged(0, 0, 0);
    }

    /**
     * @brief Test function used to get test OnStateChanged.
     */
    @Test
    public void test_onStateChanged() throws Exception {
        PhoneBaseModel phoneBaseModel = Mockito.mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        PhoneFragmentPresenter phoneFragmentPresenter = mock(PhoneFragmentPresenter.class);
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance()).thenReturn(phoneFragmentPresenter);
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        mDeviceDetailsPresenter.onStateChanged(0, 0, 0);
    }

    /**
     * @brief Test function used to test GetMarketArea.
     */
    @Test
    public void test_getMarketArea() throws Exception {
        when(mDeviceDetailsModel.getMarketArea()).thenReturn(0);

        int result = mDeviceDetailsPresenter.getMarketArea();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function test CancelBonding.
     */
    @Test
    public void test_cancelBonding() throws Exception {
        mDeviceDetailsPresenter.cancelBonding();
    }

    /**
     * @brief Test function used test SetDevicePreviousConnectionStatus.
     */
    @Test
    public void test_setDevicePreviousConnectionStatus() throws Exception {
        mDeviceDetailsPresenter.setDevicePreviousConnectionStatus(true);
    }

    /**
     * @brief Test function used test GetDevicePreviousConnectionStatus.
     */
    @Test
    public void test_getDevicePreviousConnectionStatus() throws Exception {
        when(mDeviceDetailsModel.getDevicePreviousConnectionStatus()).thenReturn(true);
        boolean result = mDeviceDetailsPresenter.getDevicePreviousConnectionStatus();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used test OnPersonalAccountStatusChanged.
     */
    @Test
    public void test_onPersonalAccountStatusChanged() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        mDeviceDetailsPresenter.onPersonalAccountStatusChanged(0);
    }

    /**
     * @brief Test function used test OnPersonalAccountStatusChanged with device details view as null
     */
    @Test
    public void test_onPersonalAccountStatusChangedNull() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        mDeviceDetailsPresenter.onPersonalAccountStatusChanged(0);
    }

    /**
     * @brief Test function test MakeFavourite.
     */
    @Test
    public void test_makeFavourite() throws Exception {
        when(mDeviceDetailsModel.getCurrentPairedDeviceData()).thenReturn(mDeviceData);
        mDeviceDetailsPresenter.makeFavourite(0,true);
    }

    /**
     * @brief Test function test startDeviceSearch.
     */
    @Test
    public void test_startDeviceSearch() throws Exception {
        mDeviceDetailsPresenter.startDeviceSearch(mcontext);
    }

    /**
     * @brief Test function test getConnectedEnabledDevices.
     */
    @Test
    public void test_getConnectedEnabledDevices() throws Exception {
        mDeviceDetailsPresenter.getConnectedEnabledDevices(0);
    }

    /**
     * @brief Test function test getConnectedEnabledDevices with device details model as null
     */
    @Test
    public void test_getConnectedEnabledDevicesNull() throws Exception {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.getConnectedEnabledDevices(0);
    }

    /**
     * @brief Test function test getConnectedEnabledDeviceCount.
     */
    @Test
    public void test_getConnectedEnabledDeviceCount() throws Exception {
        mDeviceDetailsPresenter.getConnectedEnabledDeviceCount(0);
    }

    /**
     * @brief Test function test displayForceDisconnect.
     */
    @Test
    public void test_displayForceDisconnect() throws Exception {
        mDeviceDetailsPresenter.displayForceDisconnect("AA:BB:CC");
    }

    @Test
    public void test_displayForceDisconnectElse() throws Exception {
        mDeviceDetailsPresenter.displayForceDisconnect(null);
    }

    /**
     * @brief Test function test deviceConnectionStatusChange.
     */
    @Test
    public void test_deviceConnectionStatusChange() throws Exception {
        mDeviceDetailsPresenter.deviceConnectionStatusChange("AA:BB:CC",1,0,true);
    }

    @Test
    public void test_onConfigChanges() {
        mDeviceDetailsPresenter.onConfigChanges();
    }

    /**
     * @brief Test function test onBluetoothDiscoveryFinished.
     */
    @Test
    public void test_onBluetoothDiscoveryFinished() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        mDeviceDetailsPresenter.onBluetoothDiscoveryFinished(deviceDataList);
    }

    /**
     * @brief Test function test onBluetoothDiscoveryFinished with device details view as null
     */
    @Test
    public void test_onBluetoothDiscoveryFinishedNull() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        mDeviceDetailsPresenter.onBluetoothDiscoveryFinished(deviceDataList);
    }

    /**
     * @brief Test function test CreateBond.
     */
    @Test
    public void test_createBond() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.createBond("AA:BB:CC:DD");
    }

    /**
     * @brief Test function test getStartProjectionNeedToShowStatus.
     */
    @Test
    public void test_getStartProjectionNeedToShowStatus() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.getStartProjectionNeedToShowStatus();
    }

    /**
     * @brief Test function used to test handleMakeFavouriteScreen
     */
    @Test
    public void test_handleMakeFavouriteScreen() throws Exception {
        mDeviceDetailsPresenter.handleMakeFavouriteScreen(true);
    }

    /**
     * @brief Test function used to test handleMakeFavouriteScreen
     */
    @Test
    public void test_handleMakeFavouriteScreenNull() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("handleMakeFavouriteScreen", boolean.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter,true);
    }

    /**
     * @brief Test function used to test handleMakeFavouriteScreen when FavoriteDeviceCount is not zero
     */
    @Test
    public void test_handleMakeFavouriteScreenFavoriteDeviceCount() throws Exception {
        when(mDeviceDetailsModel.getFavoriteDeviceCount()).thenReturn(1);
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("handleMakeFavouriteScreen", boolean.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter,true);
    }
    /**
     * @brief Test function used to test cancelAndShowStartProjectionPopup
     */
    @Test
    public void test_cancelAndShowStartProjectionPopup() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("cancelAndShowStartProjectionPopup");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter);
    }

    /**
     * @brief Test function used to test isStartProjectionPopupShowing
     */
    @Test
    public void test_isStartProjectionPopupShowing() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("isStartProjectionPopupShowing",
                Bundle.class);
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter, bundle);
    }

    /**
     * @brief Test function used to test isStartProjectionPopupShowing
     */
    @Test
    public void test_getActiveProjectionDeviceId() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("getActiveProjectionDeviceId");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter);
    }

    /**
     * @brief Test function used to test checkActiveProjectionProfile
     */
    @Test
    public void test_checkActiveProjectionProfile() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("checkActiveProjectionProfile", Context.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter, mcontext);
    }

    /**
     * @brief Test function used to get status of pairing dialogs.
     */
    @Test
    public void test_getPairingDialogShowStatus() {
        mDeviceDetailsPresenter.getPairingDialogShowStatus();
    }

    /**
     * @brief Test function used to get status of pairing dialogs when context is null.
     */
    @Test
    public void test_getPairingDialogShowStatusContextNull() throws Exception {
        Field fieldContext = mDeviceDetailsPresenter.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.getPairingDialogShowStatus();
    }

    /**
     * @brief Method invoked to  set Inquiry dialog shown status.
     */
    @Test
    public void test_setInquiryDialogStatus(){
        mDeviceDetailsPresenter.setInquiryDialogStatus(true);
    }

    /**
     * @brief Test function used to get Inquiry dialog shown status.
     */
    @Test
    public void test_isInquiryDialogShowing_true() {
        boolean status = true;
        when(mDeviceDetailsModel.isInquiryDialogShowing()).thenReturn(status);
        assertEquals(status, mDeviceDetailsPresenter.isInquiryDialogShowing());
    }

    /**
     * @brief Test function used to get Inquiry dialog shown status.
     */
    @Test
    public void test_isInquiryDialogShowing_false() {
        boolean status = false;
        when(mDeviceDetailsModel.isInquiryDialogShowing()).thenReturn(status);
        assertEquals(status, mDeviceDetailsPresenter.isInquiryDialogShowing());
    }

    /**
     * @brief Test function test notifyOnAppStopStatus.
     */
    @Test
    public void test_notifyOnAppStopStatus() throws Exception {
        PowerMockito.mockStatic(PopupServicePresenter.class);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        PopupServicePresenter popupServicePresenter = mock(PopupServicePresenter.class);
        when(PopupServicePresenter.getInstance(context)).thenReturn(popupServicePresenter);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.notifyOnAppStopStatus(true);
    }

    /**
     * @brief Test function test onBtDeviceCapabilitiesChanged.
     */
    @Test
    public void test_onBtDeviceCapabilitiesChanged() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.onBtDeviceCapabilitiesChanged("AA:BB:CC:DD");
    }

    /**
     * @brief Test function test showProjectionDisconnectionPopup.
     */
    @Test
    public void test_showProjectionDisconnectionPopup() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.showProjectionDisconnectionPopup(1,bundle);
    }

    /**
     * @brief Test function test getDeviceHfpEnableStatus.
     */
    @Test
    public void test_getDeviceHfpEnableStatus() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.getDeviceHfpEnableStatus("AA:BB:CC:DD");
    }

    /**
     * @brief Test function test getIdRequestedForDisconnect.
     */
    @Test
    public void test_getIdRequestedForDisconnect() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.getIdRequestedForDisconnect();
    }

    /**
     * @brief Test function test getDndStatus.
     */
    @Test
    public void test_getDndStatus() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.getDndStatus("AA:BB:CC:DD");
    }

    /**
     * @brief Test function test addConnectionListener.
     */
    @Test
    public void test_addConnectionListener() throws Exception {
        DeviceData deviceData = new DeviceData();
        IConnectionStatusListener connectionListener = null;
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.addConnectionListener(connectionListener);
    }

    /**
     * @brief Test function test onAvrcpStatusChanged.
     */
    @Test
    public void test_onAvrcpStatusChanged() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.addProfileDeviceView(mProfileDetailsView);
        mDeviceDetailsPresenter.onAvrcpStatusChanged("AA:BB:CC:DD", 1);
    }

    /**
     * @brief Test function test onProjectionPopupOkEventTriggered default.
     */
    @Test
    public void test_onProjectionPopupOkEventTriggered() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDataForProjectionSwitchPopup");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, deviceData);
        mDeviceDetailsPresenter.onProjectionPopupOkEventTriggered( 1);
    }

    /**
     * @brief Test function test onProjectionPopupOkEventTriggered when projection popup switch is null.
     */
    @Test
    public void test_onProjectionPopupOkEventTriggeredProjectionNull() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.onProjectionPopupOkEventTriggered( 1);
    }

    /**
     * @brief Test function test onProjectionPopupOkEventTriggered for continue pairing.
     */
    @Test
    public void test_onProjectionPopupOkEventTriggeredPairing() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.onProjectionPopupOkEventTriggered( 11);
    }
    /**
     * @brief Test function test checkForSwitchConnPopupForSettingsConnectionClick.
     */
    @Test
    public void test_checkForSwitchConnPopupForSettingsConnectionClick() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("checkForSwitchConnPopupForSettingsConnectionClick",
                DeviceData.class, int.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter,mDeviceData,1,1);
    }
    @Test
    public void test_checkForSwitchConnPopupForSettingsConnectionClickif() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("checkForSwitchConnPopupForSettingsConnectionClick",
                DeviceData.class, int.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter,mDeviceData,4,1);
    }
    @Test
    public void test_checkForSwitchConnPopupForSettingsConnectionClickElseif() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("checkForSwitchConnPopupForSettingsConnectionClick",
                DeviceData.class, int.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter,mDeviceData,5,1);
    }
    @Test
    public void test_checkForSwitchConnPopupForSettingsConnectionClickElseIfTwo() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("checkForSwitchConnPopupForSettingsConnectionClick",
                DeviceData.class, int.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter,mDeviceData,0,1);
    }
    @Test
    public void test_checkForSwitchConnPopupForSettingsConnectionClickElseIfThree() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("checkForSwitchConnPopupForSettingsConnectionClick",
                DeviceData.class, int.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter,mDeviceData,7,1);
    }




    /**
     * @brief Test function test getDisplayStatus.
     */
    @Test
    public void test_getDisplayStatus() {
        mDeviceDetailsPresenter.getDisplayStatus();
    }

    @Test
    public void test_isAnyDeviceActiveForProfile()  {
        mDeviceDetailsPresenter.isAnyDeviceActiveForProfile(5);
    }

    /**
     * @brief Test function test getDisplayStatus.
     */
    @Test
    public void test_setPhoneScreenShowing() throws Exception {
        boolean status = true;
        mDeviceDetailsPresenter.setPhoneScreenShowing(status);
    }

    /**
     * @brief Test function test getDisplayStatus.
     */
    @Test
    public void test_isPhoneScreenShowing_true() throws Exception {
        boolean status = true;
        when(mDeviceDetailsModel.isPhoneScreenShowing()).thenReturn(status);
        assertEquals(status, mDeviceDetailsPresenter.isPhoneScreenShowing());
    }

    /**
     * @brief Test function test getDisplayStatus.
     */
    @Test
    public void test_isPhoneScreenShowing_false() throws Exception {
        boolean status = false;
        when(mDeviceDetailsModel.isPhoneScreenShowing()).thenReturn(status);
        assertEquals(status, mDeviceDetailsPresenter.isPhoneScreenShowing());
    }

    /**
     * @brief Test function test getVehicleModel.
     */
    @Test
    public void test_getVehicleModel() throws Exception {
        mDeviceDetailsPresenter.getVehicleModel();
    }

    /**
     * @brief Test function test getVehicleVariant.
     */
    @Test
    public void test_getVehicleVariant() throws Exception {
        mDeviceDetailsPresenter.getVehicleVariant();
    }

    /**
     * @brief Test function test setDisplayStatus.
     */
    @Test
    public void test_setDisplayStatus() throws Exception {
        mDeviceDetailsPresenter.setDisplayStatus(true);
    }

    /**
     * @brief Test function test setDisplayStatus with device details model as null
     */
    @Test
    public void test_setDisplayStatusNull() throws Exception {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.setDisplayStatus(true);
    }

    /**
     * @brief Test function test resetDisconnectRequestedId.
     */
    @Test
    public void test_resetDisconnectRequestedId() throws Exception {
        mDeviceDetailsPresenter.resetDisconnectRequestedId();
    }

    /**
     * @brief Test function test resetDisconnectRequestedId with device details model as null
     */
    @Test
    public void test_resetDisconnectRequestedIdNull() throws Exception {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.resetDisconnectRequestedId();
    }

    /**
     * @brief Test function test onBluetoothDeviceFound.
     */
    @Test
    public void test_onBluetoothDeviceFound() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        mDeviceDetailsPresenter.onBluetoothDeviceFound(deviceDataList);
    }

    /**
     * @brief Test function test onBluetoothDeviceFound with device details view as null
     */
    @Test
    public void test_onBluetoothDeviceFoundNull() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        mDeviceDetailsPresenter.onBluetoothDeviceFound(deviceDataList);
    }
    /**
     * @brief Test function test notifyTbmCallStateChanged.
     */
    @Test
    public void test_notifyTbmCallStateChanged() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        mDeviceDetailsPresenter.notifyTbmCallStateChanged(1);
    }
    /**
     * @brief Test function test notifyTbmCallStateChanged with device details view as null
     */
    @Test
    public void test_notifyTbmCallStateChangedNull() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        mDeviceDetailsPresenter.notifyTbmCallStateChanged(1);
    }

    /**
     * @brief Test function test isDeviceManagerStarted.
     */
    @Test
    public void test_isDeviceManagerStarted() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.isDeviceManagerStarted();
    }

    /**
     * @brief Test function test getBtStatusForHmi.
     */
    @Test
    public void test_getBtStatusForHmi() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.getBtStatusForHmi();
    }

    /**
     * @brief Test function test playBonkTone.
     */
    @Test
    public void test_playBonkTone() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.playBonkTone();
    }

    /**
     * @brief Test function test playRejectionTone.
     */
    @Test
    public void test_playRejectionTone() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.playRejectionTone();
    }

    /**
     * @brief Test function test onProjectionPopupNoEventTriggered.
     */
    @Test
    public void test_onProjectionPopupNoEventTriggered() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.onProjectionPopupNoEventTriggered(1);
    }

    /**
     * @brief Test function test switchToMultiPagerFragment.
     */
    @Test
    public void test_switchToMultiPagerFragment() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        mDeviceDetailsPresenter.switchToMultiPagerFragment();
    }
    /**
     * @brief Test function test switchToMultiPagerFragment with device details view as null
     */
    @Test
    public void test_switchToMultiPagerFragmentNull() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        mDeviceDetailsPresenter.switchToMultiPagerFragment();
    }
    /**
     * @brief Test function test noPhoneConnectedPopupCheck.
     */
    @Test
    public void test_noPhoneConnectedPopupCheck() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        when(mDeviceDetailsPresenter.getPairedDeviceList()).thenReturn(deviceDataList);
        mDeviceDetailsPresenter.noPhoneConnectedPopupCheck(true);
    }

    /**
     * @brief Test function test setReceiptNumber.
     */
    @Test
    public void test_setReceiptNumber() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.setReceiptNumber(1);
    }

    /**
     * @brief Test function test GetReceiptNumber.
     */
    @Test
    public void test_getReceiptNumber() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.getReceiptNumber();
    }

    /**
     * @brief Test function test getSiriStatus.
     */
    @Test
    public void test_getSiriStatus() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.getSiriStatus();
    }

    /**
     * @brief Test function checkProfileIsConnected.
     */
    @Test
    public void test_checkProfileIsConnected() throws Exception {
        int profileType = 0;
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("checkProfileIsConnected",
                String.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter, mDeviceId, profileType);
    }

    /**
     * @brief Test function used to test OnDeviceDeletion.
     */
    @Test
    public void test_onDeviceDeletion() throws Exception {
        mDeviceDetailsPresenter.onDeviceDeletion("deviceId", true, mDeviceData);
    }

    /**
     * @brief Test function test setDefaultDndLanguage.
     */
    @Test
    public void test_setDefaultDndLanguage() throws Exception {
        Resources resources=mock(Resources.class);
        when(mcontext.getResources()).thenReturn(resources);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.setDefaultDndLanguage();
    }

    /**
     * @brief Test function test launchActivity.
     */
    @Test
    public void test_launchActivity() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Intent intent = new Intent();
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        intent.setAction("com.mitsubishielectric.ahu.app.phone");
        when(mcontext.getPackageManager()).thenReturn(mPackageManager);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.isDefault = true;
        ActivityInfo activityInfo = new ActivityInfo();
        ApplicationInfo applicationInfo = new ApplicationInfo();
        applicationInfo.packageName = "com.mitsubishielectric.ahu.app.phone";
        activityInfo.applicationInfo = applicationInfo;
        resolveInfo.activityInfo = new ActivityInfo();
        resolveInfo.activityInfo = activityInfo;
        resolveInfo.activityInfo.name = "Example";
        resolveInfoList.add(resolveInfo);
        when(mPackageManager.queryBroadcastReceivers(anyObject(), anyInt())).thenReturn(resolveInfoList);
        mDeviceDetailsPresenter.launchActivity(mcontext,
                "DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID", bundle);
    }

    /**
     * @brief Test function test addBtDeviceCapabilitiesListener.
     */
    @Test
    public void test_addBtDeviceCapabilitiesListener() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        IBtStatusListener listener = null;
        mDeviceDetailsPresenter.addBtDeviceCapabilitiesListener(listener);
    }

    /**
     * @brief Test function test setDeviceDataForSwitchProjection.
     */
    @Test
    public void test_setDeviceDataForSwitchProjection() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.setDeviceDataForSwitchProjection(deviceData);
    }

    /**
     * @brief Test function test setContext.
     */
    @Test
    public void test_setContext() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.setContext(mcontext);
    }

    /**
     * @brief Test function test createExplicitFromImplicitIntent with resolve info as null
     */
    @Test
    public void test_createExplicitFromImplicitIntentNull() throws Exception {
        DeviceData deviceData = new DeviceData();
        Intent intent = new Intent();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        when(mDeviceDetailsModel.getIsA2dpConnected()).thenReturn(true);
        when(mDeviceDetailsModel.getIsAvrcpConnected()).thenReturn(true);
        when(mcontext.getPackageManager()).thenReturn(mPackageManager);
        when(mPackageManager.queryBroadcastReceivers(any(),anyInt())).thenReturn(null);
        mDeviceDetailsPresenter.createExplicitFromImplicitIntent(mcontext,intent,"AA", bundle);
    }

    /**
     * @brief Test function test createExplicitFromImplicitIntent.
     */
    @Test
    public void test_createExplicitFromImplicitIntent() throws Exception {
        DeviceData deviceData = new DeviceData();
        Intent intent = new Intent();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        when(mDeviceDetailsModel.getIsA2dpConnected()).thenReturn(true);
        when(mDeviceDetailsModel.getIsAvrcpConnected()).thenReturn(true);
        when(mcontext.getPackageManager()).thenReturn(mPackageManager);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.isDefault = true;
        ActivityInfo activityInfo = new ActivityInfo();
        ApplicationInfo applicationInfo = new ApplicationInfo();
        applicationInfo.packageName = "com.mitsubishielectric.ahu.app.phone";
        activityInfo.applicationInfo = applicationInfo;
        resolveInfo.activityInfo = new ActivityInfo();
        resolveInfo.activityInfo = activityInfo;
        resolveInfo.activityInfo.name = "Example";
        resolveInfoList.add(resolveInfo);
        when(mPackageManager.queryBroadcastReceivers(anyObject(), anyInt())).thenReturn(resolveInfoList);
        mDeviceDetailsPresenter.createExplicitFromImplicitIntent(mcontext,intent,"AA", bundle);
    }

    /**
     * @brief Test function test addDeviceListViewListener.
     */
    @Test
    public void test_addDeviceListViewListener() throws Exception {
        DeviceData deviceData = new DeviceData();
        Intent intent = new Intent();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        DeviceListFragment.IDeviceListViewListener listener = null;
        mDeviceDetailsPresenter.addDeviceListViewListener(listener);
    }

    /**
     * @brief Test function test setSettingsPopupStatus.
     */
    @Test
    public void test_setSettingsPopupStatus() throws Exception {
        DeviceData deviceData = new DeviceData();
        Intent intent = new Intent();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.setSettingsPopupStatus(true);
    }

    /**
     * @brief Test function test getContactInfoPopupStatus.
     */
    @Test
    public void test_getContactInfoPopupStatus() throws Exception {
        DeviceData deviceData = new DeviceData();
        Intent intent = new Intent();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.getContactInfoPopupStatus();
    }

    /**
     * @brief Test function test setContactInfoPopupStatus.
     */
    @Test
    public void test_setContactInfoPopupStatus() throws Exception {
        DeviceData deviceData = new DeviceData();
        Intent intent = new Intent();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.setContactInfoPopupStatus(true);
    }

    /**
     * @brief Test function test setDeviceListFragmentDisplayStatus.
     */
    @Test
    public void test_setDeviceListFragmentDisplayStatus() throws Exception {
        DeviceData deviceData = new DeviceData();
        Intent intent = new Intent();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.setDeviceListFragmentDisplayStatus(true);
    }

    /**
     * @brief Test function test isProjectionSwitchPopupShowing.
     */
    @Test
    public void test_isProjectionSwitchPopupShowing() throws Exception {
        DeviceData deviceData = new DeviceData();
        Intent intent = new Intent();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.isProjectionSwitchPopupShowing();
    }

    /**
     * @brief Test function test getECallStatus.
     */
    @Test
    public void test_getECallStatus() throws Exception {
        DeviceData deviceData = new DeviceData();
        Intent intent = new Intent();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.getECallStatus();
    }

    /**
     * @brief Test function test showFunctionNotAvailablePopup.
     */
    @Test
    public void test_onChangeScreen() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("onChangeScreen", int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter, 0);
    }

    /**
     * @brief Test function test showFunctionNotAvailablePopup with device details view as null
     */
    @Test
    public void test_onChangeScreenNull() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("onChangeScreen", int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter, 0);
    }

    /**
     * @brief Test function test showFunctionNotAvailablePopup.
     */
    @Test
    public void test_showFunctionNotAvailablePopup() throws Exception {
        DeviceData deviceData = new DeviceData();
        Intent intent = new Intent();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.showFunctionNotAvailablePopup(1);
    }

    /**
     * @brief Test function test showFunctionNotAvailablePopup.
     */
    @Test
    public void test_showDownloadPopUp() throws Exception {
        when(mDeviceDetailsPresenter.getMarketArea()).thenReturn(1);
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("showDownloadPopUp", boolean.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter, true);

    }

    /**
     * @brief Test function test notifySourceSwitchToMedia with resolve info list as null
     */
    @Test
    public void test_notifySourceSwitchToMediaNull() throws Exception {
        when(mDeviceDetailsModel.getIsA2dpConnected()).thenReturn(true);
        when(mDeviceDetailsModel.getIsAvrcpConnected()).thenReturn(true);
        when(mcontext.getPackageManager()).thenReturn(mPackageManager);

        when(mPackageManager.queryBroadcastReceivers(any(),anyInt())).thenReturn(null);
        mDeviceDetailsPresenter.notifySourceSwitchToMedia();
    }

    /**
     * @brief Test function test notifySourceSwitchToMedia.
     */
    @Test
    public void test_notifySourceSwitchToMedia() throws Exception {

        when(mDeviceDetailsModel.getIsA2dpConnected()).thenReturn(true);
        when(mDeviceDetailsModel.getIsAvrcpConnected()).thenReturn(true);
        when(mcontext.getPackageManager()).thenReturn(mPackageManager);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.isDefault = true;
        ActivityInfo activityInfo = new ActivityInfo();
        ApplicationInfo applicationInfo = new ApplicationInfo();
        applicationInfo.packageName = "com.mitsubishielectric.ahu.app.phone";
        activityInfo.applicationInfo = applicationInfo;
        resolveInfo.activityInfo = new ActivityInfo();
        resolveInfo.activityInfo = activityInfo;
        resolveInfo.activityInfo.name = "Example";
        resolveInfoList.add(resolveInfo);
        when(mPackageManager.queryBroadcastReceivers(anyObject(), anyInt())).thenReturn(resolveInfoList);
        mDeviceDetailsPresenter.notifySourceSwitchToMedia();
    }

    /**
     * @brief Test function test showPopupForDisableCom.
     */
    @Test
    public void test_showPopupForDisableCom() throws Exception {
        PowerMockito.suppress(DisableChargeOnlyModePopupHandler.class.getConstructor(Context.class, ExtPopupNotificationListener.class, DeviceData.class, int.class));
        suppress(constructor(IPersonalAccountListener.Stub.class));
        DeviceData deviceData = new DeviceData();
        Intent intent = new Intent();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        mDeviceDetailsPresenter.showPopupForDisableCom(mcontext, mDeviceData, 1);
    }

    /**
     * @brief Test function test prepareProjectionBundle.
     */
    @Test
    public void test_prepareProjectionBundle() throws Exception {
        Intent intent = mock(Intent.class);
        intent.setAction("com.mitsubishielectric.ahu.app.phone");
        Method method = mDeviceDetailsPresenter.getClass().getDeclaredMethod("prepareProjectionBundle",
                DeviceData.class, int.class);
        method.setAccessible(true);
        Context mContext = mock(Context.class);
        setPrivateField("mContext", mContext);
        PackageManager pm = mock(PackageManager.class);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.isDefault = true;
        ActivityInfo activityInfo = new ActivityInfo();
        ApplicationInfo applicationInfo = new ApplicationInfo();
        applicationInfo.packageName = "com.mitsubishielectric.ahu.appservice.devicemanagersrvice" +
                ".devicemanager";
        activityInfo.applicationInfo = applicationInfo;
        resolveInfo.activityInfo = new ActivityInfo();
        resolveInfo.activityInfo = activityInfo;
        resolveInfo.activityInfo.name = "Example";
        resolveInfoList.add(resolveInfo);
        when(pm.queryBroadcastReceivers(intent,
                PhoneHmiConstants.DEFAULT_INDEX_ZERO)).thenReturn(resolveInfoList);
        when(mContext.getPackageManager()).thenReturn(pm);
        method.invoke(mDeviceDetailsPresenter,mDeviceData,1);
    }

    /**
     * @brief Test function test createExplicitIntent.
     */
    @Test
    public void test_createExplicitIntent() throws Exception {
        Intent intent = new Intent();
        intent.setAction("com.mitsubishielectric.ahu.app.phone");
        when(mcontext.getPackageManager()).thenReturn(mPackageManager);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.isDefault = true;
        ActivityInfo activityInfo = new ActivityInfo();
        ApplicationInfo applicationInfo = new ApplicationInfo();
        applicationInfo.packageName = "com.mitsubishielectric.ahu.app.phone";
        activityInfo.applicationInfo = applicationInfo;
        resolveInfo.activityInfo = new ActivityInfo();
        resolveInfo.activityInfo = activityInfo;
        resolveInfo.activityInfo.name = "Example";
        resolveInfoList.add(resolveInfo);
        when(mPackageManager.queryBroadcastReceivers(anyObject(), anyInt())).thenReturn(resolveInfoList);
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("createExplicitIntent");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter);
    }

    /**
     * @brief Test function test createExplicitIntent with resolve info list as null
     */
    @Test
    public void test_createExplicitIntentNull() throws Exception {
        Intent intent = new Intent();
        intent.setAction("com.mitsubishielectric.ahu.app.phone");
        when(mcontext.getPackageManager()).thenReturn(mPackageManager);
        when(mPackageManager.queryBroadcastReceivers(any(),anyInt())).thenReturn(null);;
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("createExplicitIntent");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter);
    }

    /**
     * @brief Test function getConnectedDevicesFromService.
     */
    @Test
    public void test_getConnectedDevicesFromService() {
        //  HFP Profile 0 is passed.
        mDeviceDetailsPresenter.getConnectedDevicesFromService(0);
    }

    /**
     * @brief Test function handleNoPhoneConnectedPopup.
     * @exception  throws Exception
     */
    @Test
    public void test_handleNoPhoneConnectedPopup() throws Exception {
        mDeviceDataList = new ArrayList<>();
        when(mDeviceDetailsPresenter.getLastViewedScreen()).thenReturn(0);
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("handleNoPhoneConnectedPopup",
                List.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter,mDeviceDataList);
    }

    /**
     * @brief Test function test showDownloadDataPopup.
     */
    @Test
    public void test_showDownloadDataPopup() throws Exception {
        PhoneBaseModel phoneBaseModel= Mockito.mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("showDownloadDataPopup", String.class);
        method.setAccessible(true);
        PhoneUtilities phoneUtilities= Mockito.mock(PhoneUtilities.class);
        //when(phoneUtilities.getResourceString(mcontext, PhoneStringConstants.DownloadData.PHONEBOOK_TEXT)).thenReturn("popup");
        PopupManager popupManager= Mockito.mock(PopupManager.class);
        PowerMockito.mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        Intent intent = Mockito.mock(Intent.class);
        when(PopupManager.getInstance().createIntent()).thenReturn(intent);
        DownloadDataPopupHandler downloadDataPopupHandler = Mockito.mock(DownloadDataPopupHandler.class);
        //when(downloadDataPopupHandler.setRemoteViewButton()).thenReturn();
        method.invoke(mDeviceDetailsPresenter, mDeviceId);
    }

    /**
     * @brief Test function test checkAndDismissNoPhoneConnectedPopup.
     */
    @Test
    public void test_checkAndDismissNoPhoneConnectedPopup() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("checkAndDismissNoPhoneConnectedPopup");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter);
    }

    /**
     * @brief Test function test setPopupActiveStatus.
     */
    @Test
    public void test_setPopupActiveStatus() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("setPopupActiveStatus", boolean.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter, true);
    }

    /**
     * @brief Test function getCarLifeSupportedDevices.
     */
    @Test
    public void test_getCarLifeSupportedDevices() {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        when(mDeviceDetailsPresenter.getCarLifeSupportedDevices()).thenReturn(Arrays.<DeviceData>asList(deviceData));
        List<DeviceData> deviceList = mDeviceDetailsPresenter.getCarLifeSupportedDevices();
        assertNotEquals(mDeviceData, deviceList);
    }

    /**
     * @brief Test function getActivePhoneData.
     */
    @Test
    public void test_getActivePhoneData() {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(deviceData);
        when(mDeviceDetailsPresenter.isAnyProjectionActive()).thenReturn(false);
        when(mProjectionDetailsPresenter.getActiveProjectionProfile()).thenReturn(6);
        assertEquals("", mDeviceDetailsPresenter.getActivePhoneData());
    }

    /**
     * @brief Test function getSettingsPopupStatus.
     */
    @Test
    public void test_getSettingsPopupStatus() {
        assertEquals(false, mDeviceDetailsPresenter.getSettingsPopupStatus());
    }

    /**
     * @brief Test function getSettingDialogPopupStatus.
     */
    @Test
    public void test_getSettingDialogPopupStatus() {
        assertEquals(null, mDeviceDetailsPresenter.getSettingDialogPopupStatus());
    }

    /**
     * @brief Test function getDndDialogPopupStatus.
     */
    @Test
    public void test_getDndDialogPopupStatus() {
        assertEquals(null, mDeviceDetailsPresenter.getDndDialogPopupStatus());
    }

    /**
     * @brief Test function getDeviceDataFromDeviceId.
     */
    @Test
    public void test_getDeviceDataFromDeviceId() {
        assertEquals(null, mDeviceDetailsPresenter.getDeviceDataFromDeviceId(mDeviceId));
    }

    /**
     * @brief Test function registerForTuneKnobEvents.
     */
    @Test
    public void test_registerForTuneKnobEvents() {
        mDeviceDetailsPresenter.registerForTuneKnobEvents(false);
    }

    @Test
    public void test_registerForTuneKnob() {
        mDeviceDetailsPresenter.registerForTuneKnob("csavcjhcv");
    }

    /**
     * @brief Test function setSettingDialogPopupStatus.
     */
    @Test
    public void test_setSettingDialogPopupStatus() {
        mDeviceDetailsPresenter.setSettingDialogPopupStatus(null);
    }

    /**
     * @brief Test function removeConnectionListener.
     */
    @Test
    public void test_removeConnectionListener() {
        mDeviceDetailsPresenter.removeConnectionListener(null);
    }

    /**
     * @brief Test function setNoPhoneConnectedStatus.
     */
    @Test
    public void test_setNoPhoneConnectedStatus() {
        mDeviceDetailsPresenter.setNoPhoneConnectedStatus(false);
    }

    /**
     * @brief Test function performClickYesMaxPaired.
     */
    @Test
    public void test_performClickYesMaxPaired() {
        mDeviceDetailsPresenter.performClickYesMaxPaired(mDeviceId,false);
    }

    /**
     * @brief Test function performClickYesMaxPaired when device ID is null
     */
    @Test
    public void test_performClickYesMaxPairedNull() {
        mDeviceDetailsPresenter.performClickYesMaxPaired(null,false);
    }

    /**
     * @brief Test function performClickNoMaxPaired.
     */
    @Test
    public void test_performClickNoMaxPaired() {
        mDeviceDetailsPresenter.performClickNoMaxPaired(mDeviceId,false);
    }

    /**
     * @brief Test function performClickNoMaxPaired when device ID is null
     */
    @Test
    public void test_performClickNoMaxPairedNull() {
        mDeviceDetailsPresenter.performClickNoMaxPaired(null,false);
    }

    /**
     * @brief Test function setMaxPairStatus.
     */
    @Test
    public void test_setMaxPairStatus() {
        mDeviceDetailsPresenter.setMaxPairStatus(false);
    }

    /**
     * @brief Test function setNewDeviceDetails.
     */
    @Test
    public void test_setNewDeviceDetails() {
        mDeviceDetailsPresenter.setNewDeviceDetails(mDeviceId, false);
    }

    /**
     * @brief Test function closeDndSettingsDialog.
     */
    @Test
    public void test_closeDndSettingsDialog() {
        mDeviceDetailsPresenter.closeDndSettingsDialog();
    }

    /**
     * @brief Test function setDndDialogPopupStatus.
     */
    @Test
    public void test_setDndDialogPopupStatus() {
        mDeviceDetailsPresenter.setDndDialogPopupStatus(null);
    }

    /**
     * @brief Test function setDiscoveryPopupDisplayStatus.
     */
    @Test
    public void test_setDiscoveryPopupDisplayStatus() {
        mDeviceDetailsPresenter.setDiscoveryPopupDisplayStatus(0);
    }

    /**
     * @brief Test function getIsPopupActive.
     */
    @Test
    public void test_getIsPopupActive() {
        mDeviceDetailsPresenter.getIsPopupActive();
    }

    /**
     * @brief Test function onActivePhoneChangeInDisconnection.
     */
    @Test
    public void test_onActivePhoneChangeInDisconnection() {
        mDeviceDetailsPresenter.onActivePhoneChangeInDisconnection(mDeviceId);
    }

    /**
     * @brief Test function test getNoPhoneConnectedStatus.
     */
    @Test
    public void test_getNoPhoneConnectedStatus() throws Exception {
        mDeviceDetailsPresenter.getNoPhoneConnectedStatus();
    }

    /**
     * @brief Test function to test setSiriNotAvailableStatus.
     */
    @Test
    public void test_setSiriNotAvailableStatus() {
        mDeviceDetailsPresenter.setSiriNotAvailableStatus(false);
    }

    /**
     * @brief Test function to test getSiriNotAvailableStatus.
     */
    @Test
    public void test_getSiriNotAvailableStatus() throws Exception {
        mDeviceDetailsPresenter.getSiriNotAvailableStatus();
    }

    /**
     * @brief Test function callStatusChanged.
     */
    @Test
    public void test_callStatusChanged() {
        mDeviceDetailsPresenter.callStatusChanged(null);
    }

    /**
     * @brief  Method to create innerclass object for PairingProgressTimeOut
     */
    @Test
    public void test_pairingProgressTimeOut() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter$PairingProgressTimeOut");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DeviceDetailsPresenter.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mDeviceDetailsPresenter);
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief  Method to create innerclass object for EndLessPairingTimeOut
     */
    @Test
    public void test_endLessPairingTimeOut() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter$EndLessPairingTimeOut");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DeviceDetailsPresenter.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mDeviceDetailsPresenter);
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }


    /**
     * @brief Test function used to test stopProjectionOnPairingComplete
     */
    @Test
    public void test_stopProjectionOnPairingComplete() {
        when(mDeviceDetailsModel.getCurrentPairedDeviceData()).thenReturn(mDeviceData);
        mDeviceDetailsPresenter.stopProjectionOnPairingComplete();
    }


    /**
     * @brief Test function used to test stopProjectionOnPairingComplete when device data is null
     */
    @Test
    public void test_stopProjectionOnPairingComplete_null() throws Exception {
//        Field deviceDataField = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceData");
//        deviceDataField.setAccessible(true);
//        deviceDataField.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.stopProjectionOnPairingComplete();
    }

    /**
     * @brief Test method is used to notify power status change.
     */
    @Test
    public void test_onPowerStatusChanged() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        mDeviceDetailsPresenter.onPowerStatusChanged(0);
    }

    /**
     * @brief TTest method is used to notify power status change.
     */
    @Test
    public void test_onPowerStatusChangedNull() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        mDeviceDetailsPresenter.onPowerStatusChanged(0);
    }

    /**
     * @brief Test method used to run setSWCEventStatus.
     */
    @Test
    public void test_SetSwcEventStatus() throws Exception {
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("setSwcEventStatus", boolean.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter, true);
        boolean result = mDeviceDetailsPresenter.getSwcEventStatus();
        Assert.assertEquals(result, true);
    }

    /**
     * @brief Test method used to run getSwcEventStatus.
     */
    @Test
    public void test_GetSwcEventStatus() throws Exception {
        mDeviceDetailsPresenter.setSwcEventStatus(true);
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("getSwcEventStatus");
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(mDeviceDetailsPresenter, null);
        Assert.assertEquals(result, true);
    }

    /**
     * @brief Test method used for testing  setGlobalDndForceStatus().
     */
    @Test
    public void test_setGlobalDndForceStatus() {
        mDeviceDetailsPresenter.setGlobalDndForceStatus(true);
    }
    /**
     * @brief Test method used for testing  setGlobalDndForceStatus().
     */
    @Test
    public void test_getGlobalDndStatus() {
        mDeviceDetailsPresenter.getGlobalDndStatus();
    }
    /**
     * @brief Test method used for testing  setGlobalDndForceStatus().
     */
    @Test
    public void test_notifyForceDNDStatusChanged() {
        mDeviceDetailsPresenter.notifyForceDndStatusChanged(false);
    }



    /**
     * @brief Method invoked to add objects to list.
     */
    @Test
    public void test_addTopActivityChangeListener_null() throws Exception{
//        CopyOnWriteArrayList<ITopActivityChangeListener> mTopActivityChangeListenerList = new CopyOnWriteArrayList<>();
//        mTopActivityChangeListenerList.add(mTopActivityChangeListener);
//        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mTopActivityChangeListener");
//        field.setAccessible(true);
//        field.set(mDeviceDetailsPresenter, mTopActivityChangeListener);
        mDeviceDetailsPresenter.addTopActivityChangeListener(null);
//        assertNotNull(mTopActivityChangeListenerList);
    }

    /**
     * @brief Method invoked to add objects to list.
     */
    @Test
    public void test_addTopActivityChangeListener_not_null() throws Exception{
        CopyOnWriteArrayList<ITopActivityChangeListener> mTopActivityChangeListenerList = new CopyOnWriteArrayList<>();
        mTopActivityChangeListenerList.add(mTopActivityChangeListener);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mTopActivityChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mTopActivityChangeListenerList);
        mDeviceDetailsPresenter.addTopActivityChangeListener(mTopActivityChangeListener);
        assertNotNull(mTopActivityChangeListenerList);
    }

    /**
     * @brief Method invoked to remove objects to list.
     */
    @Test
    public void test_removeTopActivityChangeListener_not_null(){
        mDeviceDetailsPresenter.removeTopActivityChangeListener(mTopActivityChangeListener);
    }

    /**
     * @brief Method invoked when list is null.
     */
    @Test
    public void test_removeTopActivityChangeListener_null(){
        mDeviceDetailsPresenter.removeTopActivityChangeListener(null);
    }

    /**
     * @brief Test function used to get test AddTopActivityChangeListener.
     */
    @Test
    public void test_addTopActivityChangeListener() throws Exception {
        mDeviceDetailsPresenter.addTopActivityChangeListener(null);
    }

    /**
     * @brief Test function used to get RemoveTopActivityChangeListener.
     */
    @Test
    public void test_removeTopActivityChangeListener() throws Exception {
        mDeviceDetailsPresenter.removeTopActivityChangeListener(null);
    }

    /**
     * @brief Test function test notifyMenuBarHighlight.
     */
    @Test
    public void test_notifyMenuBarHighlight() throws Exception {
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        PhoneFragmentPresenter phoneFragmentPresenter = mock(PhoneFragmentPresenter.class);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(phoneFragmentPresenter);
        mDeviceDetailsPresenter.notifyMenuBarHighlight("com.mea.meaa.launcher");
    }

    /**
     * @brief Test function test launchDeviceManager.
     */
    @Test
    public void test_launchDeviceManager() throws Exception {
        mDeviceDetailsPresenter.launchDeviceManager("com.mea.meaa.launcher");
    }

    /**
     * @brief Test function to test launchDeviceManager when device details model is null.
     */
    @Test
    public void test_launchDeviceManagerNull() throws Exception {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.launchDeviceManager("com.mea.meaa.launcher");
    }

    /**
     * @brief Test function used to test setDmPhoneBindStatus.
     */
    @Test
    public void test_setDmPhoneBindStatus() throws Exception {
        mDeviceDetailsPresenter.setDmPhoneBindStatus(true);
    }

    /**
     * @brief Test function to test setDmPhoneBindStatus when device details model is null.
     */
    @Test
    public void test_setDmPhoneBindStatusNull() throws Exception {
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, null);
        mDeviceDetailsPresenter.setDmPhoneBindStatus(true);
    }

    /**
     * @brief Test function used test dismissInquiry.
     */
    @Test
    public void test_dismissInquiry() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(mDeviceDetailsView);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(mDeviceDetailsView);
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("dismissInquiry");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter);
    }

    /**
     * @brief Test function used test dismissInquiry with device details view as null
     */
    @Test
    public void test_dismissInquiryNull() throws Exception {
        CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsViewList = new CopyOnWriteArrayList<>();
        mDeviceDetailsViewList.add(null);
        Field field = mDeviceDetailsPresenter.getClass().getDeclaredField("mDeviceDetailsView");
        field.setAccessible(true);
        field.set(mDeviceDetailsPresenter, mDeviceDetailsViewList);
        mDeviceDetailsPresenter.addView(null);
        Method method = DeviceDetailsPresenter.class.getDeclaredMethod("dismissInquiry");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsPresenter);
    }

    /**
     * @brief Test function used to test getMaxPairStatus.
     */
    @Test
    public void test_getMaxPairStatus()throws Exception {
        mDeviceDetailsPresenter.getMaxPairStatus();
    }

    /**
     * @brief Test function used to test setAddDeviceButtonState.
     */
    @Test
    public void test_setAddDeviceButtonState() throws Exception {
        mDeviceDetailsPresenter.setAddDeviceButtonState(true);
    }

    /**
     * @brief Test function test checkAndShowReplacePopupDuringCall.
     */
    @Test
    public void test_checkAndShowReplacePopupDuringCall() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:BB:CC:DD");
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        when(PhoneUtilities.isEightPointFourOrTenPointOneVariant(context)).thenReturn(false);
        mDeviceDetailsPresenter.checkAndShowReplacePopupDuringCall();
    }
}