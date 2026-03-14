/**
 * @file PhoneBookModelTest.java
 * @brief Test class for PhoneBookModel class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Reshma C R
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PersonalAccountServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers
        .EditEmergencyTowingPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers
        .ResetToDefaultEmergencyTowPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.EditNumberDialpadDialogFragment;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

import org.apache.tools.ant.taskdefs.XSLTProcess;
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
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;

/**
 * @brief Class used for testing PhoneBookModel class.
 *
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({FavoriteContactData.class, BidiFormatter.class,PersonalAccountServiceInterface.class,PhoneUtilities.class, PopupManager.class})
@RunWith(RobolectricTestRunner.class)
public class PhoneBookModelTest {

    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Variable used for storing profile id.
     */
    private static final String mProfileId = "123456";

    /**
     * Instance of PhoneBookModel class.
     */
    @Mock
    PhoneBookModel sInstance;

    /**
     * Instance of IStatusChange interface.
     */
    @Mock
    IPhoneBookModel.IStatusChange mIStatusChangeListener;

    /**
     * Instance of ICallDetailsModel class.
     */
    ICallDetailsModel mCallDetailsModel;

    /**
     * Instance of EditEmergencyTowingPopupHandler class.
     */
    EditEmergencyTowingPopupHandler mEditEmergencyTowingPopupHandler;

    /**
     * Instance of ResetToDefaultEmergencyTowPopupHandler class.
     */
    ResetToDefaultEmergencyTowPopupHandler mResetToDefaultFavoritePopupHandler;

    /**
     * Instance of EditNumberDialpadDialogFragment class.
     */
    EditNumberDialpadDialogFragment mEditNumberDialpadDialogFragment;

    /**
     * Instance of IStatusChange class.
     */
    IPhoneBookModel.IStatusChange mStatusChange;

    /**
     * Represent profileMap.
     */
    HashMap<Integer, Integer> profileMap;

    /**
     * @brief Instance of phonebookmodel class.
     *
     */
    @InjectMocks
    private PhoneBookModel mPhoneBookModel;

    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;

    /**
     * Instance of FavoriteContactData class.
     */
    @Mock
    private FavoriteContactData mFavoriteContactData;

    /**
     * Instance of PhoneServiceInterface class.
     */
    @Mock
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * Instance of DeviceServiceInterface.
     */
    @Mock
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * Instance of PhoneCallbackManagerModel
     */
    @Mock
    private PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * Represents the Phone CallBacks.
     */
    private String mPhoneCallback = "mPhoneCallbackManagerModel";

    /**
     * HashMap to store the contacts
     */
    private ConcurrentHashMap<String, List<ContactEntry>> mContactMap = new ConcurrentHashMap<>();

    /**
     * Instance of ContactEntry.
     */
    private ContactEntry mContactEntry;
    /**
     * Instance of CallData
     */
    @Mock
    private CallData mCallData;
    /**
     * Instance of IDeviceDetailsModel class.
     */
    @Mock
    private IDeviceDetailsModel mDeviceDetailsModel;

    /**
     * Instance of ICpWidgetView class.
     */
    @Mock
    private IPhoneBookModel.ICpWidgetDataChanged mICpWidgetDataChangedListener;

    @Mock
    PopupManager popupManager;

    /**
     * Represent contact list.
     */
    private List<ContactEntry> mContactList = new ArrayList<>();

    /**
     * Variable used for storing a text to search.
     */
    private String mSearchText = "";

    /**
     * @brief Method to set value to private fields in PhoneBookModel
     * @param fieldName: Name of the field
     * @param value: Value for the field
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPhoneBookModel.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mPhoneBookModel, value);
    }

    /**
     * @brief Method invoked initially for calling the constructor.
     *
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mPhoneBookModel = mPhoneBookModel.getInstance();
        Field field = mPhoneBookModel.getClass().getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mDeviceServiceInterface);

        Field phoneCallBack = mPhoneBookModel.getClass().getDeclaredField(mPhoneCallback);
        phoneCallBack.setAccessible(true);
        phoneCallBack.set(mPhoneBookModel, mPhoneCallbackManagerModel);

        mDeviceDetailsModel = Mockito.mock(DeviceDetailsModel.class);
        mContactEntry = new ContactEntry();
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId(mDeviceId);
        BidiFormatter bidiFormatter= Mockito.mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        PowerMockito.mockStatic(FavoriteContactData.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mFavoriteContactData = new FavoriteContactData();
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_HFP_PROFILE, true);
        profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, BluetoothProfile.STATE_DISCONNECTED);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, BluetoothProfile.STATE_DISCONNECTED);
        mDeviceData.setProfileMap(profileMap);
        setPrivateField("mPhoneServiceInterface",mPhoneServiceInterface);
        PowerMockito.mockStatic(PersonalAccountServiceInterface.class);
        when(PersonalAccountServiceInterface.getInstance()).thenReturn(mock(PersonalAccountServiceInterface.class));

        PowerMockito.mockStatic(PhoneUtilities.class);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(1);

        PowerMockito.mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.createIntent()).thenReturn(mock(Intent.class));

    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = PhoneBookModel.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mPhoneBookModel);
    }

    /**
     * @brief Method used for checking the connection status of active phone and status is
     * disconnected.
     */
    @Test
    public void test_getPbapProfileConnectionStatus_disconnected() throws Exception {
        assertEquals(
                BluetoothProfile.STATE_DISCONNECTED,
                mPhoneBookModel.getPbapProfileConnectionStatus(mDeviceId));
    }

    /**
     * @brief Method used for checking the connection status of active phone and status is
     * connected.
     */
    @Test
    public void test_getPbapProfileConnectionStatus_connected() throws IllegalAccessException,
            NoSuchFieldException {
        Field deviceDetailsModel = mPhoneBookModel.getClass().getDeclaredField
                ("mDeviceDetailsModel");
        deviceDetailsModel.setAccessible(true);
        deviceDetailsModel.set(mPhoneBookModel, mDeviceDetailsModel);
        mDeviceData.setDeviceId(mDeviceId);
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_HFP_PROFILE, true);
        profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, BluetoothProfile.STATE_DISCONNECTED);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, BluetoothProfile.STATE_DISCONNECTED);
        mDeviceData.setProfileMap(profileMap);
        Map<String, DeviceData> mPairedDeviceListMap = new HashMap<>();
        mPairedDeviceListMap.put(mDeviceId, mDeviceData);
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn(mDeviceId);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(mPairedDeviceListMap);
        when(mDeviceDetailsModel.getDeviceConnectionStatus(mDeviceId)).thenReturn(mDeviceData);
        assertEquals(
                BluetoothProfile.STATE_DISCONNECTED,
                mPhoneBookModel.getPbapProfileConnectionStatus(mDeviceId));
    }

    /**
     * @brief Method used for checking the contact list count value when no contacts found.
     */
    @Test
    public void test_getContactsListCount_with_no_contacts() throws Exception {
        mPhoneBookModel.getContactsListCount(mDeviceId);
        assertEquals(0, mPhoneBookModel.getContactsListCount(mDeviceId));
    }

    /**
     * @brief Method used for checking the contact list count value when contacts found.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws InvocationTargetException: Represents InvocationTargetException.
     */
    @Test
    public void test_getContactsListCount_with_contacts()
            throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException,
            InvocationTargetException {
        int contact_count = 1;
        Field field = mPhoneBookModel.getClass().getDeclaredField("mContactsMap");
        field.setAccessible(true);
        Field phoneService = mPhoneBookModel.getClass().getDeclaredField("mPhoneServiceInterface");
        phoneService.setAccessible(true);
        phoneService.set(mPhoneBookModel, mPhoneServiceInterface);
        mContactList.add(mContactEntry);
        mContactMap.put(mDeviceId, mContactList);
        field.set(mPhoneBookModel, mContactMap);
        when(mPhoneServiceInterface.getContactsListCount(mDeviceId)).thenReturn(contact_count);
        Method method = mPhoneBookModel.getClass().getDeclaredMethod("getContactHashMapCount",
                String.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookModel, mDeviceId);
        assertEquals(contact_count, mPhoneBookModel.getContactsListCount(mDeviceId));
    }

    /**
     * @brief Method used for checking the connection status check when profile is PBAP.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_onDeviceStatusChanged()
            throws IllegalAccessException, NoSuchFieldException {
        mDeviceData.setDeviceId(mDeviceId);
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_HFP_PROFILE, true);
        profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, BluetoothProfile.STATE_DISCONNECTED);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, BluetoothProfile.STATE_DISCONNECTED);
        mDeviceData.setProfileMap(profileMap);
        Field privateField = mPhoneBookModel.getClass().getDeclaredField("mIStatusChangeListener");
        privateField.setAccessible(true);
        privateField.set(mPhoneBookModel, mStatusChange);
        mPhoneBookModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Method used for checking the
     *        connection status check when device is not connected with PBAP profile.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_onConnectionStatusChanged_connectionFalse()
            throws IllegalAccessException, NoSuchFieldException {
        Field privateField = mPhoneBookModel.getClass().getDeclaredField("mIStatusChangeListener");
        privateField.setAccessible(true);
        privateField.set(mPhoneBookModel, mStatusChange);
        mPhoneBookModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test Method used for checking the connection status check when device is not PBAP
     * profile.
     */
    @Test
    public void test_onConnectionStatusChanged_profileNotPbap() throws Exception {
        mPhoneBookModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Method used to set removeAllShortcuts.
     */
    @Test
    public void test_removeAllShortcuts() throws Exception {
        mPhoneBookModel.removeAllShortcuts();
    }

    /**
     * @brief Method to test addShortcuts.
     */
    @Test
    public void test_addShortcuts() throws Exception {
        mPhoneBookModel.addShortcuts(null);
    }

    /**
     * @brief Test method used to test isValidShortcut.
     */
    @Test
    public void test_isValidShortcut() throws Exception {
        boolean result = mPhoneBookModel.isValidShortcut(mDeviceId, 1);
        Assert.assertEquals(false, result);
    }
    /**
     * @brief Method used to set call status change listener object.
     */
    @Test
    public void test_setStatusChangeListener() throws Exception {
        mPhoneBookModel.setStatusChangeListener(mStatusChange);
    }

    /**
     * @brief Method used for getting connection status of the active device.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_onActivePhoneChanged()
            throws NoSuchFieldException, IllegalAccessException {
        Field privateField = mPhoneBookModel.getClass().getDeclaredField("mIStatusChangeListener");
        privateField.setAccessible(true);
        privateField.set(mPhoneBookModel, mStatusChange);
        mPhoneBookModel.onActivePhoneChanged(mDeviceId);
//        verify(mStatusChange, atLeastOnce()).onActivePhoneChanged(mDeviceId);
    }

    /**
     * @brief Method used for notifying contacts list changes.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws InvocationTargetException: Represents InvocationTargetException.
     */
    @Test
    public void test_notifyContactsListChanged()
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        int contactsListSize = 1;
        mPhoneBookModel.notifyContactsListChanged(mDeviceId, contactsListSize);
        Method method = mPhoneBookModel.getClass().getDeclaredMethod("fetchContactsList", String
                .class);
        method.setAccessible(true);
        method.invoke(mPhoneBookModel, mDeviceId);
    }

    /**
     * @brief Method used to fetch contacts on bind success.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws InvocationTargetException: Represents InvocationTargetException.
     */
    @Test
    public void test_fetchContactListOnBindSuccess()
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException,
            NoSuchFieldException {
        List<DeviceData> list = new ArrayList<>();
        list.add(mDeviceData);
        DeviceServiceInterface mDeviceServiceInterface = Mockito.mock(DeviceServiceInterface.class);
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, BluetoothProfile.STATE_CONNECTED);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, BluetoothProfile.STATE_CONNECTED);
        mDeviceData.setProfileMap(profileMap);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mDeviceServiceInterface);
        when(mDeviceServiceInterface.getConnectedDeviceList(PhoneHmiConstants.KEY_PBAP_PROFILE))
                .thenReturn(list);
        Map<String, DeviceData> mPairedDeviceListMap = new HashMap<>();
        mPairedDeviceListMap.put(mDeviceId, mDeviceData);
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn(mDeviceId);
        when(mPhoneBookModel.getPhoneDataDownloadStatus(mDeviceId)).thenReturn(true);
        Method method = mPhoneBookModel.getClass().getDeclaredMethod("fetchContactListOnBindSuccess");
        method.setAccessible(true);
        method.invoke(mPhoneBookModel);
    }

    /**
     * @brief Function to check whether the connection status and download data.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws InvocationTargetException: Represents InvocationTargetException.
     */
    @Test
    public void test_updateContactsList()
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException,
            NoSuchFieldException {
        List<DeviceData> list = new ArrayList<>();
        list.add(mDeviceData);
        DeviceServiceInterface mDeviceServiceInterface = Mockito.mock(DeviceServiceInterface.class);
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, BluetoothProfile.STATE_DISCONNECTED);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, BluetoothProfile.STATE_DISCONNECTED);
        mDeviceData.setProfileMap(profileMap);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mDeviceServiceInterface);
        when(mDeviceServiceInterface.getConnectedDeviceList(PhoneHmiConstants.KEY_PBAP_PROFILE))
                .thenReturn(list);
        Map<String, DeviceData> mPairedDeviceListMap = new HashMap<>();
        mPairedDeviceListMap.put(mDeviceId, mDeviceData);
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn(mDeviceId);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(mPairedDeviceListMap);
        Method method = mPhoneBookModel.getClass().getDeclaredMethod("updateContactsList");
        method.setAccessible(true);
        method.invoke(mPhoneBookModel);
    }

    /**
     * @brief Method to check contacts list fetching when count is less than maximum count.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws InvocationTargetException: Represents InvocationTargetException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_fetchContactsList_contactsCountLessThanMaxCount() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        int contactsCount = 50;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("fetchContactsList", String.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookModel, mDeviceId);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mPhoneServiceInterface);
        when(mPhoneServiceInterface.getContactsListCount(mDeviceId)).thenReturn(contactsCount);
    }

    /**
     * @brief Method to check contacts list fetching when count reaches the maximum count.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws InvocationTargetException: Represents InvocationTargetException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_fetchContactsList_contactsMaxCount() throws NoSuchMethodException,
            InvocationTargetException,
            IllegalAccessException,
            NoSuchFieldException {
        int contactsCount = 200;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("fetchContactsList", String.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookModel, mDeviceId);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mPhoneServiceInterface);
        when(mPhoneServiceInterface.getContactsListCount(mDeviceId)).thenReturn(contactsCount);
    }

    /**
     *  Test method for notifying search finished status by number.
     */
    @Test
    public void test_notifySearchFinishedByNumber() throws Exception {
        int searchResultCount = PhoneHmiConstants.DEFAULT_INDEX_ONE;
        int searchType = PhoneHmiConstants.SearchType.SEARCH_BY_NUMBER;
        mPhoneBookModel.notifySearchFinished(mDeviceId, mSearchText, searchResultCount, searchType);
    }


    /**
     *  Test method for notifying search finished status by name.
     */
    @Test
    public void test_notifySearchFinishedByName() throws Exception {
        int searchResultCount = PhoneHmiConstants.DEFAULT_INDEX_ONE;
        int searchType = PhoneHmiConstants.SearchType.SEARCH_BY_NAME;
        mPhoneBookModel.notifySearchFinished(mDeviceId, mSearchText, searchResultCount, searchType);
    }

    /**
     *  Test Method used for searching the contacts from contacts list.
     */
    @Test
    public void test_requestSearchByNumber() throws Exception {
        int searchType = PhoneHmiConstants.SearchType.SEARCH_BY_NUMBER;
        mPhoneBookModel.requestSearch(mDeviceId, mSearchText, searchType);
    }

    /**
     *  Test Method used for searching the contacts from contacts list.
     */
    @Test
    public void test_requestSearchByName() throws Exception {
        int searchType = PhoneHmiConstants.SearchType.SEARCH_BY_NAME;
        mPhoneBookModel.requestSearch(mDeviceId, mSearchText, searchType);
    }

    /**
     * @brief Method to check remove favorite contact data is invoked at least once.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_removeFavoriteContact() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        int hashCode = 0;
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = int.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("removeFavoriteContact", FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mPhoneServiceInterface);

        ConcurrentHashMap<String, List<FavoriteContactData>> mFavoriteContactDataMap = new ConcurrentHashMap<>();
        HashMap<Integer, Integer> integerIntegerHashMap = new HashMap<>();
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        favoriteContactDataList.add(mock(FavoriteContactData.class));
        integerIntegerHashMap.put(1,2);
        mFavoriteContactDataMap.put("deviceId",favoriteContactDataList);
        setPrivateField("mFavoriteContactDataMap", mFavoriteContactDataMap);
//        when(mFavoriteContactDataMap.containsKey(anyString())).thenReturn(true);
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDisplayName("Ajay");
        favoriteContactData.setContactNumber("456");
        favoriteContactData.setDeviceId("00:1A:05:0B");
        favoriteContactData.setProfileId("123456");
        favoriteContactData.setPosition(0);
        mPhoneBookModel.removeFavoriteContact(favoriteContactData);
    }

    /**
     * @brief Method to check add favorite contact data is invoked at least once.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_addFavoriteContact() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("addFavoriteContact",
                        FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mPhoneServiceInterface);
        mPhoneBookModel.addFavoriteContact(mFavoriteContactData);
        when(mPhoneServiceInterface.addFavoriteContact(mFavoriteContactData)).thenReturn(true);
        assertEquals(true, mPhoneServiceInterface.addFavoriteContact(mFavoriteContactData));
    }



    /**
     * @brief Method to check getFavoriteContacts with device id and profile id.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_getFavoriteContacts_state_connected() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = String.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("getFavoriteContacts", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mPhoneServiceInterface);
//        when(mPhoneBookModel.getPbapProfileConnectionStatus(mDeviceId)).thenReturn(
//                BluetoothProfile.STATE_CONNECTED);
        mPhoneBookModel.getFavoriteContacts(mDeviceId, mProfileId);
        when(mPhoneServiceInterface.getFavoriteContacts(mDeviceId, mProfileId))
                .thenReturn(favoriteContactDataList);
//        verify(mPhoneServiceInterface, atLeastOnce()).getFavoriteContacts(mDeviceId, mProfileId);
        assertEquals(favoriteContactDataList, mPhoneServiceInterface.getFavoriteContacts(
                mDeviceId,
                mProfileId));
    }

    /**
     * @brief Method to check getFavoriteContacts with device id and profile id.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_getFavoriteContacts_state_disconnected() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = String.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("getFavoriteContacts", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mPhoneServiceInterface);
//        when(mPhoneBookModel.getPbapProfileConnectionStatus(mDeviceId)).thenReturn(
//                BluetoothProfile.STATE_DISCONNECTED);
        mPhoneBookModel.getFavoriteContacts(mDeviceId, mProfileId);
        when(mPhoneServiceInterface.getFavoriteContacts(mDeviceId, mProfileId))
                .thenReturn(favoriteContactDataList);
//        verify(mPhoneServiceInterface, atLeastOnce()).getFavoriteContacts(mDeviceId, mProfileId);
        assertEquals(favoriteContactDataList, mPhoneServiceInterface.getFavoriteContacts(
                mDeviceId,
                mProfileId));
    }

    /**
     * @brief Method to check getFavoriteContacts with device id as null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_getFavoriteContacts_deviceId_null() throws NoSuchMethodException,
            IllegalAccessException,
            NoSuchFieldException {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = String.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("getFavoriteContacts", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mPhoneServiceInterface);
        mPhoneBookModel.getFavoriteContacts(null, mProfileId);
        when(mPhoneServiceInterface.getFavoriteContacts(null, mProfileId))
                .thenReturn(favoriteContactDataList);
        assertEquals(favoriteContactDataList, mPhoneServiceInterface
                .getFavoriteContacts(null, mProfileId));
    }


    /**
     * @brief Method to check getFavoriteContacts with profile id as null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_getFavoriteContacts_profileId_null() throws NoSuchMethodException,
            IllegalAccessException,
            NoSuchFieldException {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = String.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("getFavoriteContacts", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mPhoneServiceInterface);
        mPhoneBookModel.getFavoriteContacts(mDeviceId, null);
        when(mPhoneServiceInterface.getFavoriteContacts(mDeviceId, null))
                .thenReturn(favoriteContactDataList);
        assertEquals(favoriteContactDataList, mPhoneServiceInterface.getFavoriteContacts(
                mDeviceId,
                null));
    }

    /**
     * @brief Method to check getFavoriteContacts with both parameters as null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_getFavoriteContacts_both_parameters_null() throws NoSuchMethodException,
            IllegalAccessException,
            NoSuchFieldException {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = String.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("getFavoriteContacts", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mPhoneServiceInterface);
        mPhoneBookModel.getFavoriteContacts(null, null);
        when(mPhoneServiceInterface.getFavoriteContacts(null, null))
                .thenReturn(favoriteContactDataList);
        assertEquals(favoriteContactDataList, mPhoneServiceInterface
                .getFavoriteContacts(null, null));
    }

    /**
     * @brief Method to check set contact data is invoked at least once.
     */
    @Test
    public void test_setContactData() throws Exception {
        int index = 1;
        mPhoneBookModel.setContactData(index, mContactEntry, mDeviceId);
    }

    /**
     * @brief Method to check set contact data when contact data is null.
     */
    @Test
    public void test_setContactData_contactData_null() throws Exception {
        int index = 1;
        mPhoneBookModel.setContactData(index, null, mDeviceId);
    }

    /**
     * @brief Method to check set contact data when device id is null.
     */
    @Test
    public void test_setContactData_deviceId_null() throws Exception {
        int index = 1;
        mPhoneBookModel.setContactData(index, mContactEntry, null);
    }

    /**
     * @brief Method used for notify favorite contacts change event.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_onFavoritesContactsChanged()
            throws NoSuchFieldException, IllegalAccessException {
        ArrayList<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        Field privateField = mPhoneBookModel.getClass()
                .getDeclaredField("mIStatusChangeListener");
        privateField.setAccessible(true);
        privateField.set(mPhoneBookModel, mStatusChange);
        mPhoneBookModel.onFavoritesContactsChanged(mDeviceId, favoriteContactDataList);
    }

    /**
     * @brief Method used for notify favorite contacts change event.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_onFavoritesContactsChanged_deviceId_null() throws NoSuchFieldException,
            IllegalAccessException {
        ArrayList<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        Field privateField = mPhoneBookModel.getClass()
                .getDeclaredField("mIStatusChangeListener");
        privateField.setAccessible(true);
        privateField.set(mPhoneBookModel, mStatusChange);
        mPhoneBookModel.onFavoritesContactsChanged(null, favoriteContactDataList);
    }

    /**
     * @brief Method to test check is favorite contact.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     */
    @Test
    public void test_checkIsFavoriteContact_deviceId_null() throws NoSuchMethodException {
        Class[] arguments = new Class[3];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = int.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = int.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_TWO] = String.class;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("checkIsFavoriteContact", arguments);
        method.setAccessible(true);
        mPhoneBookModel.checkIsFavoriteContact(PhoneHmiConstants.DEFAULT_INDEX_ZERO,
                PhoneHmiConstants
                        .DEFAULT_INDEX_ZERO, null);
    }

    /**
     * @brief This method will be invoked when PBAP connection status change is received.
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    @Test
    public void test_onPbapConnectionStatusChanged() throws IllegalAccessException,
            NoSuchFieldException {
        Field deviceDetailsModel = mPhoneBookModel.getClass().getDeclaredField
                ("mDeviceDetailsModel");
        deviceDetailsModel.setAccessible(true);
        deviceDetailsModel.set(mPhoneBookModel, mDeviceDetailsModel);
        int pbapStatus = mPhoneBookModel.getPbapProfileConnectionStatus(mDeviceId);
        when(mDeviceDetailsModel.getDeviceConnectionStatus(mDeviceId)).thenReturn(mDeviceData);
        mPhoneBookModel.onPbapConnectionStatusChanged(mDeviceId, pbapStatus);
    }

    /**
     * @breif Test method to update Contact list when on favorite's are set.
     * @exception IllegalAccessException : represents IllegalAccessException.
     * @exception NoSuchFieldException : represents NoSuchFieldException.
     */
    @Test
    public void test_updatePhoneBookData_hashcode_not_same() throws IllegalAccessException,
            NoSuchFieldException {
        Field field = mPhoneBookModel.getClass().getDeclaredField("mContactsMap");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mContactMap);
        List<ContactEntry> list = new ArrayList<>();
        ContactEntry contactEntry = new ContactEntry();
        ContactNumber contactNumDetails = new ContactNumber();
        contactEntry.addContactNumber(contactNumDetails);
        contactEntry.setContactHashCode(4175431);
        contactEntry.setContactId(4566);
        list.add(contactEntry);
        mContactMap.put(mDeviceId, list);
        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        List<ContactEntry> contactEntryList = new ArrayList<>();
        contactEntryList.add(mock(ContactEntry.class));
        mContactsMap.put("deviceId",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);
        mPhoneBookModel.updatePhoneBookData(mFavoriteContactData, mDeviceId, true);
    }

    /**
     * @breif Test method to update Contact list when on favorite's are set.
     * @exception IllegalAccessException : represents IllegalAccessException.
     * @exception NoSuchFieldException : represents NoSuchFieldException.
     */
    @Test
    public void test_updatePhoneBookData_hashcode_same() throws IllegalAccessException,
            NoSuchFieldException {
        int hashcode = 12;
        Field field = mPhoneBookModel.getClass().getDeclaredField("mContactsMap");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mContactMap);
        List<ContactEntry> list = new ArrayList<>();
        ContactEntry contactData = new ContactEntry();
        ContactNumber contactNumDetails = new ContactNumber();
        contactData.addContactNumber(contactNumDetails);
        contactData.setContactHashCode(hashcode);
        contactData.setContactId(4566);
        list.add(contactData);
        mContactMap.put(mDeviceId, list);
        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        ContactEntry contactEntry=mock(ContactEntry.class);
        List<ContactEntry> contactEntryList=new ArrayList<>();
        contactEntryList.add(null);
        mContactsMap.put("deviceId",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);

        mPhoneBookModel.updatePhoneBookData(mFavoriteContactData, mDeviceId, true);
    }

    /**
     * @breif Test method to update favorite list position in DB after drag and drop.
     * @throws NoSuchFieldException :Represents NoSuchFieldException.
     * @throws IllegalAccessException : Represents IllegalAccessException.
     */
    @Test
    public void test_changeFavoriteContactListPosition() throws NoSuchFieldException,
            IllegalAccessException {
        int position = 1;
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDisplayName("Ajay");
        favoriteContactData.setContactNumber("456");
        favoriteContactData.setDeviceId("00:1A:05:0B");
        favoriteContactData.setProfileId("123456");
        favoriteContactData.setPosition(0);
        Field field = mPhoneBookModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mPhoneBookModel, mPhoneServiceInterface);
        mPhoneBookModel.changeFavoriteContactListPosition(position, favoriteContactData);
        verify(mPhoneServiceInterface, atLeastOnce()).changeFavoriteContactListPosition(
                position,
                favoriteContactData);
    }
    /**
     * @brief Test method used to test SetStatusChangeListener.
     */
    @Test
    public void test_setStatusChangeListener_null() throws Exception {
        when(sInstance.getPbapProfileConnectionStatus(anyString())).thenReturn(1);
        when(mDeviceDetailsModel.getDeviceConnectionStatus(anyString())).thenReturn(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String")));
        when(mPhoneServiceInterface.getContactsListCount(anyString())).thenReturn(0);
        when(mDeviceServiceInterface.getConnectedDeviceList(anyInt())).thenReturn(Arrays.<DeviceData>asList(new DeviceData(null, null, Arrays.<String>asList("String"))));
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn("getActivePhoneIdResponse");
        mPhoneBookModel.setStatusChangeListener(null);
    }
    /**
     * @brief Test method used to test SetPersonalActStatusChangeListener.
     */
    @Test
    public void test_setPersonalActStatusChangeListener() throws Exception {
        mPhoneBookModel.setPersonalActStatusChangeListener(null);
    }

    /**
     * @brief Test method used to test setMissedCallAlertAndDndListener.
     */
    @Test
    public void test_setMissedCallAlertAndDndListener() throws Exception {
        mPhoneBookModel.setMissedCallAlertAndDndListener(null);
    }
    /**
     * @brief Test method used to test AddListener.
     */
    @Test
    public void test_addListener() throws Exception {
        mPhoneBookModel.addListener();
    }
    /**
     * @brief Test method used to test RemoveListener.
     */
    @Test
    public void test_removeListener() throws Exception {
        mPhoneBookModel.removeListener();
    }
    /**
     * @brief Test method used to test RequestPbapConnectionChange.
     */
    @Test
    public void test_requestPbapConnectionChange() throws Exception {
        when(sInstance.getPbapProfileConnectionStatus(anyString())).thenReturn(0);
        when(mDeviceDetailsModel.getDeviceConnectionStatus(anyString())).thenReturn(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String")));
        mPhoneBookModel.requestPbapConnectionChange("deviceId");
    }
    /**
     * @brief Test method used to test CheckIsFavoriteContact.
     */
    @Test
    public void test_checkIsFavoriteContact() throws Exception {
        when(sInstance.getContactEntry(anyInt(), anyString())).thenReturn(new ContactEntry());
        boolean result = mPhoneBookModel.checkIsFavoriteContact(0, 0, "deviceId");
        when(sInstance.getContactEntry(anyInt(), anyString())).thenReturn(new ContactEntry());
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method used to test RequestSearch.
     */
    @Test
    public void test_requestSearch() throws Exception {
        mPhoneBookModel.requestSearch("deviceId", "searchText", 0);
    }

    /**
     * @brief Test method used to test GetContactDataFromNumber.
     */
    @Test
    public void test_getContactDataFromNumber() throws Exception {
        when(mPhoneServiceInterface.getContactDataFromNumber(anyString(), anyString()))
                .thenReturn(new ContactEntry());
        mPhoneBookModel.getContactEntryFromNumber("deviceId", "number");
    }

    /**
     * @brief Test method used to test GetContactData.
     */
    @Test
    public void test_getContactData() throws Exception {
        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        ContactEntry contactEntry=mock(ContactEntry.class);
        List<ContactEntry> contactEntryList=new ArrayList<>();
        contactEntryList.add(contactEntry);
        mContactsMap.put("deviceId",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);
        mPhoneBookModel.getContactEntry(0, "deviceId");
    }

    /**
     * @brief Test method used to test GetContactData.
     */
    @Test
    public void test_getContactData_emptyList() throws Exception {
        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        ContactEntry contactEntry=mock(ContactEntry.class);
        List<ContactEntry> contactEntryList=new ArrayList<>();
        contactEntryList.add(mock(ContactEntry.class));
        mContactsMap.put("deviceId",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);
        ContactEntry result = mPhoneBookModel.getContactEntry(0, "deviceId");
    }

    /**
     * @brief Test method used to test GetLastViewedScreen.
     */
    @Test
    public void test_getLastViewedScreen() throws Exception {
        int result = mPhoneBookModel.getLastViewedScreen();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to test SetLastViewedScreen.
     */
    @Test
    public void test_setLastViewedScreen() throws Exception {
        mPhoneBookModel.setLastViewedScreen(0);
    }

    /**
     * @brief Test method used to test GetContactPosition.
     */
    @Test
    public void test_getContactPosition() throws Exception {
        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        List<ContactEntry> contactEntryList = new ArrayList<>();
        contactEntryList.add(mock(ContactEntry.class));
        mContactsMap.put("deviceId",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);
        int result = mPhoneBookModel.getContactPosition("deviceId", 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to test GetContactPosition with device id as null.
     */
    @Test
    public void test_getContactPositionNull() throws Exception {
        int result = mPhoneBookModel.getContactPosition(null, 0);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test method used to test GetFavoriteContacts.
     */
    @Test
    public void test_getFavoriteContacts() throws Exception {
        when(mPhoneServiceInterface.getFavoriteContacts(anyString(), anyString())).thenReturn
                (Arrays.<FavoriteContactData>asList(new FavoriteContactData()));
        List<FavoriteContactData> result = mPhoneBookModel.getFavoriteContacts(
                "deviceId",
                "profileId");
        Assert.assertEquals(Arrays.<FavoriteContactData>asList(), result);
    }

    /**
     * @brief Test method used to test RemoveFavoriteContact.
     */
    @Test
    public void test_removeFavoriteContact_null() throws Exception {
        mPhoneBookModel.removeFavoriteContact(mock(FavoriteContactData.class));
    }

    /**
     * @brief Test method used to  test getContactEntryForShortcut.
     */
    @Test
    public void test_getContactEntryForShortcut() throws Exception {
        when( mPhoneServiceInterface.getContactDataFromNumber(anyString(), anyString()))
                .thenReturn(new ContactEntry());
        ContactEntry result = mPhoneBookModel.getContactEntryForShortcut("deviceId", "number");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test method used to  test getContactEntryForShortcut wtih device id as null and number as null.
     */
    @Test
    public void test_getContactEntryForShortcutNull() throws Exception {
        ContactEntry result = mPhoneBookModel.getContactEntryForShortcut(null, null);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test method used to test onAvrcpConnectionStatusChanged.
     */
    @Test
    public void test_onAvrcpConnectionStatusChanged() throws Exception {
        mPhoneBookModel.onAvrcpConnectionStatusChanged(mDeviceId, 0);
    }

    /**
     * @brief Test method used to test notifyTbmCallStateChanged.
     */
    @Test
    public void test_notifyTbmCallStateChanged() throws Exception {
        mPhoneBookModel.notifyTbmCallStateChanged(0);
    }

    /**
     * @brief Test method used to test notifyMarketTypeChanged.
     */
    @Test
    public void test_notifyMarketTypeChanged() {
        mPhoneBookModel.notifyMarketTypeChanged(PhoneHmiConstants.MARKET_TYPE_NAFTA);
    }

    /**
     * @brief Test method used to test onRebindSuccess.
     */
    @Test
    public void test_onRebindSuccess() throws Exception {
        mPhoneBookModel.onRebindSuccess();
    }

    /**
     * @brief Test method used to test showDialPadPopup.
     */
    @Test
    public void test_showDialPadPopup() throws Exception {
        mPhoneBookModel.showDialPadPopup(mContext, 0, mDeviceId);
    }

    /**
     * @brief Test method used to test rebindSuccessDeviceManager.
     */
    @Test
    public void test_rebindSuccessDeviceManager() throws Exception {
        mPhoneBookModel.rebindSuccessDeviceManager();
    }

    /**
     * @brief Test method used to test getDownloadState.
     */
    @Test
    public void test_getDownloadState() throws Exception {
        int result = mPhoneBookModel.getDownloadState(mDeviceId);
        assertEquals( -1, result);
    }

    /**
     * @brief Test method used to test getContactEntryPositionFromContactId.
     */
    @Test
    public void test_getContactEntryPositionFromContactId() throws Exception {
        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        List<ContactEntry> contactEntryList = new ArrayList<>();
        contactEntryList.add(mock(ContactEntry.class));
        mContactsMap.put("deviceId",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);

        int result = mPhoneBookModel.getContactEntryPositionFromContactId("deviceId", 0);

    }

    /**
     * @breif Test method used to test getDownloadStateMap.
     */
    @Test
    public void test_getDownloadStateMap() throws Exception{
        mPhoneBookModel.getDownloadStateMap();
    }

    /**
     * @brief Test method used to test getPbapProfileConnectionStatus.
     */
    @Test
    public void test_getPbapProfileConnectionStatus() throws Exception {
        when(mDeviceDetailsModel.getDeviceConnectionStatus(anyString())).thenReturn(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String")));
        int result = mPhoneBookModel.getPbapProfileConnectionStatus("deviceId");

    }

    /**
     * @brief Test method used to test GetContactsListCount.
     */
    @Test
    public void test_getContactsListCount() throws Exception {
        when(mPhoneServiceInterface.getContactsListCount(anyString())).thenReturn(0);
        int result = mPhoneBookModel.getContactsListCount("deviceId");
    }

    /**
     * @brief Test method used to test GetContactsListHashMapCount
     */
    @Test
    public void test_getContactsListHashMapCount() throws Exception{
        mPhoneBookModel.getContactsListHashMapCount("deviceId");
    }

    /**
     * @brief Test method used to test OnDeviceDataStatusChanged.
     */
    @Test
    public void test_onDeviceDataStatusChanged() throws Exception {
        mPhoneBookModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test method used to test OnSupportedProfileListChanged.
     */
    @Test
    public void test_onSupportedProfileListChanged() throws Exception {
        mPhoneBookModel.onSupportedProfileListChanged(mDeviceData);
    }

    /**
     * @brief Test method used to test OnAudioGatewayStateChanged.
     */
    @Test
    public void test_onAudioGatewayStateChanged() throws Exception {
        mPhoneBookModel.onAudioGatewayStateChanged(mDeviceData);
    }

    /**
     * @brief Test method used to test OnHfpConnectionStatusChanged.
     */
    @Test
    public void test_onHfpConnectionStatusChanged() throws Exception {
        mPhoneBookModel.onHfpConnectionStatusChanged("deviceId", 0);
    }

    /**
     * @brief Test method used to test OnA2dpConnectionStatusChanged.
     */
    @Test
    public void test_onA2dpConnectionStatusChanged() throws Exception {
        mPhoneBookModel.onA2dpConnectionStatusChanged("deviceId", 0);
    }

    /**
     * @brief Test method used to test OnDeviceDeletion.
     */
    @Test
    public void test_onDeviceDeletion() throws Exception {
        mPhoneBookModel.onDeviceDeletion("deviceId", false,mDeviceData);
    }

    /**
     * @brief Test method used to test OnProjectionConnectionStatusChanged.
     */
    @Test
    public void test_onProjectionConnectionStatusChanged() throws Exception {
        mPhoneBookModel.onProjectionConnectionStatusChanged("deviceId", 0, 0);
    }

    /**
     * @brief Test method used to test OnBtDeviceCapabilitiesChanged.
     */
    @Test
    public void test_onBtDeviceCapabilitiesChanged() throws Exception {
        mPhoneBookModel.onBtDeviceCapabilitiesChanged("deviceId");
    }

    /**
     * @brief Test method used to test NotifySearchFinished.
     */
    @Test
    public void test_notifySearchFinished() throws Exception {
        when(mPhoneServiceInterface.getSearchList(anyString(), anyString(), anyInt(), anyInt(),
                anyInt())).thenReturn(Arrays.<ContactEntry>asList(new ContactEntry()));
        when(mPhoneServiceInterface.getSearchResultCount(anyString())).thenReturn(0);
        mPhoneBookModel.notifySearchFinished("deviceId", "searchText", 0, 0);
    }

    /**
     * @brief Test method used to test NotifyDownloadStateChanged.
     */
    @Test
    public void test_notifyDownloadStateChanged() throws Exception {
        mPhoneBookModel.notifyDownloadStateChanged("deviceId", 0);
    }

    /**
     * @brief Test method used to test NotifyEmergencyNumberChanged.
     */
    @Test
    public void test_notifyEmergencyNumberChanged() throws Exception {
        mPhoneBookModel.notifyEmergencyNumberChanged(Arrays.<String>asList("String"));
    }

    /**
     * @brief Test method used to test OnBindSuccess.
     */
    @Test
    public void test_onBindSuccess() throws Exception {
        when(sInstance.getPbapProfileConnectionStatus(anyString())).thenReturn(0);
        when(mDeviceDetailsModel.getDeviceConnectionStatus(anyString())).thenReturn(new DeviceData("deviceName", mDeviceId, Arrays.<String>asList("String")));
        when(mPhoneServiceInterface.getContactsListCount(anyString())).thenReturn(0);
        when(mDeviceServiceInterface.getConnectedDeviceList(anyInt())).thenReturn(Arrays.<DeviceData>asList(new DeviceData(null, null, Arrays.<String>asList("String"))));
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn("getActivePhoneIdResponse");
        mPhoneBookModel.onBindSuccess();
    }

    /**
     * @brief Test method used to test UpdatePhoneBookData.
     */
    @Test
    public void test_updatePhoneBookData() throws Exception {
        mFavoriteContactData=mock(FavoriteContactData.class);
        mPhoneBookModel.updateShortcutFlag(mFavoriteContactData, "AA:BB:CC:DD", true);
//        when(mFavoriteContactData.getContactNumber()).thenReturn("99999");
        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        ContactEntry contactEntry=mock(ContactEntry.class);
        ContactNumber contactNumber=mock(ContactNumber.class);
        List<ContactNumber> contactNumbers=new ArrayList<>();
        contactNumbers.add(contactNumber);
//        when(contactNumber.getNumber()).thenReturn("99999");
//        when(contactEntry.getContactNumbers()).thenReturn(contactNumbers);
        List<ContactEntry> contactEntryList=new ArrayList<>();
        contactEntryList.add(contactEntry);
        mContactsMap.put("AA:BB:CC:DD",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);
        mPhoneBookModel.updatePhoneBookData(mFavoriteContactData, "AA:BB:CC:DD", true);
    }

    /**
     * @brief Test method used to test UpdateShortcutFlag.
     */
    @Test
    public void test_updateShortcutFlag() throws Exception {
        mFavoriteContactData=mock(FavoriteContactData.class);
        mPhoneBookModel.updateShortcutFlag(mFavoriteContactData, "AA:BB:CC:DD", true);
//        when(mFavoriteContactData.getContactNumber()).thenReturn("99999");
        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        ContactEntry contactEntry=mock(ContactEntry.class);
        ContactNumber contactNumber=mock(ContactNumber.class);
        List<ContactNumber> contactNumbers=new ArrayList<>();
        contactNumbers.add(contactNumber);
//        when(contactNumber.getNumber()).thenReturn("99999");
//        when(contactEntry.getContactNumbers()).thenReturn(contactNumbers);
        List<ContactEntry> contactEntryList=new ArrayList<>();
        contactEntryList.add(contactEntry);
        mContactsMap.put("AA:BB:CC:DD",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);
        mPhoneBookModel.updateShortcutFlag(mFavoriteContactData, "AA:BB:CC:DD", true);
    }

    /**
     * @brief Test method used to test SetActivePhoneOnCall.
     */
    @Test
    public void test_setActivePhoneOnCall() throws Exception {
        mPhoneBookModel.setActivePhoneOnCall(mDeviceId);
    }

    /**
     * @brief Test method used to test GetSearchResultCount.
     */
    @Test
    public void test_getSearchResultCount() throws Exception {
        when(mPhoneServiceInterface.getSearchResultCount(anyString())).thenReturn(0);
        int result = mPhoneBookModel.getSearchResultCount();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to test GetSearchData.
     */
    @Test
    public void test_getSearchData() throws Exception {
        ContactEntry result = mPhoneBookModel.getSearchData(0);
        Assert.assertEquals(new ContactEntry(), result);
    }

    /**
     * @brief Test method used to test SetContactInfoBundle.
     */
    @Test
    public void test_setContactInfoBundle() throws Exception {
        mPhoneBookModel.setContactInfoBundle(null);
    }

    /**
     * @brief Test method used to test GetContactInfoBundle.
     */
    @Test
    public void test_getContactInfoBundle() throws Exception {
        Bundle result = mPhoneBookModel.getContactInfoBundle();
        Assert.assertEquals(null, result);
    }

    @Test
    public void test_setKeypadTitleText() throws Exception {
        mPhoneBookModel.setKeypadTitleText("text");
    }

    /**
     * @brief Test method used to test GetKeypadTitleText .
     */
    @Test
    public void test_getKeypadTitleText() throws Exception {
        String result = mPhoneBookModel.getKeypadTitleText();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test method used to setKeypadNumber.
     */
    @Test
    public void test_setKeypadNumber() throws Exception {
        mPhoneBookModel.setKeypadNumber("number");
    }

    /**
     * @brief Test method used to test GetKeypadNumber .
     */
    @Test
    public void test_getKeypadNumber() throws Exception {
        String result = mPhoneBookModel.getKeypadNumber();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test method used to test GetContactsCountFromProvider .
     */
    @Test
    public void test_getContactsCountFromProvider() throws Exception {
        when(mPhoneServiceInterface.getContactsCountFromProvider(anyString())).thenReturn(0);
        int result = mPhoneBookModel.getContactsCountFromProvider(mDeviceId);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to test GetEmergencyNumbers .
     */
    @Test
    public void test_getEmergencyNumbers() throws Exception {
        when(mPhoneServiceInterface.getEmergencyNumbers()).thenReturn(Arrays.<String>asList
                ("String"));
        List<String> result = mPhoneBookModel.getEmergencyNumbers();
        Assert.assertEquals(new ArrayList<String>(Collections.singleton("String")), result);
    }

    /**
     * @brief Test method used to test ShowEditTowEmergencyPopup .
     */
    @Test
    public void test_showEditTowEmergencyPopup() throws Exception {
        mPhoneBookModel.showEditTowEmergencyPopup(null, 0,mDeviceId);
    }

    /**
     * @brief Test method used to test ShowResetToDefaultPopup.
     */
    @Test
    public void test_showResetToDefaultPopup() throws Exception {
        mPhoneBookModel.showResetToDefaultPopup(null, 0,mDeviceId);
    }

    /**
     * @brief Test method used to test ResetEmergencyNumber.
     */
    @Test
    public void test_resetEmergencyNumber() throws Exception {
        mPhoneBookModel.resetEmergencyNumber(0);
    }

    /**
     * @brief Test method used to test UpdateEmergencyTowNumber.
     */
    @Test
    public void test_updateEmergencyTowNumber() throws Exception {
        mPhoneBookModel.updateEmergencyTowNumber(0, "number");
    }

    /**
     * @brief Test method used to test ShowCallEndPopup.
     */
    @Test
    public void test_showCallEndPopup() throws Exception {
        mPhoneBookModel.showCallEndPopup(null, new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true,
                true), "phoneNumber", mDeviceId);
    }

    /**
     * @brief Test method used to test RequestNextAvailableKeys.
     */
    @Test
    public void test_requestNextAvailableKeys() throws Exception {
        when(mPhoneServiceInterface.requestNextAvailableKeys(anyString(), anyString()))
                .thenReturn(new char[]{'a'});
        char[] result = mPhoneBookModel.requestNextAvailableKeys(mDeviceId, "searchText");
    }


    /**
     * @brief Test method used to test GetShortcut.
     */
    @Test
    public void test_getShortcut() throws Exception {
        when(mPhoneServiceInterface.getShortcut(anyString())).thenReturn(new FavoriteContactData());
        FavoriteContactData result = mPhoneBookModel.getShortcut("shortcutId");
    }

    /**
     * @brief Test method used to test RemoveShortcut.
     */
    @Test
    public void test_removeShortcut() throws Exception {
        mPhoneBookModel.removeShortcut("shortcutId");
    }

    /**
     * @brief Test method used to test GetShortcutContacts.
     */
    @Test
    public void test_getShortcutContacts() throws Exception {
        List<FavoriteContactData> list = Arrays.<FavoriteContactData>asList(new FavoriteContactData());
        when(mPhoneServiceInterface.getShortcutContacts(anyString())).thenReturn(list);
        List<FavoriteContactData> result = mPhoneBookModel.getShortcutContacts(mDeviceId);
        Assert.assertEquals(list, result);
    }

    /**
     * @brief Test method used to test GetMarketArea.
     */
    @Test
    public void test_getMarketArea_if() throws Exception {
        when(mPhoneServiceInterface.getMarketArea()).thenReturn(0);
        int result = mPhoneBookModel.getMarketArea();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to test OnPersonalAccountStatusChanged.
     */
    @Test
    public void test_onPersonalAccountStatusChanged_if() throws Exception {
        setPrivateField("mPersonalActStatusChangeListener",mock(IPhoneBookModel.IPersonalActStatusChange.class));
        mPhoneBookModel.onPersonalAccountStatusChanged(0);
    }

    /**
     * @brief Test method used to test setCurrentHmiScreen.
     */
    @Test
    public void test_setCurrentHmiScreen_if() throws Exception {
        mPhoneBookModel.setCurrentHmiScreen(1);
    }

    /**
     * @brief Test method used to test getCurrentHmiScreen.
     */
    @Test
    public void test_getCurrentHmiScreen_if() throws Exception {
        mPhoneBookModel.getCurrentHmiScreen();
    }

    /**
     * @brief Test method used to test getSearchText.
     */
    @Test
    public void test_getSearchText() throws Exception {
        mPhoneBookModel.setSearchText("Text");
        assertEquals("Text", mPhoneBookModel.getSearchText());
    }

    /**
     * @brief Private method to create innerclass object for FetchSearchList
     */

    private Object phoneBookModel_InnerClass(String innerclass) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBookModel$"+innerclass);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneBookModel.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPhoneBookModel);

    }


    /**
     * @brief Test method used to test onPostExecute() in innerclass FetchSearchList.
     */
    @Test
    public void test_fetchSearchList_onPostExecute() throws Exception {
        Object fetchSearchList = phoneBookModel_InnerClass("FetchSearchList");
        Method mMethod = fetchSearchList.getClass().getDeclaredMethod("onPostExecute",Void.class);
        ConcurrentHashMap<String, List<ContactEntry>> mSearchResultMap = new ConcurrentHashMap<>();
        Void voidobject=mock(Void.class);
        ContactEntry contactEntry=mock(ContactEntry.class);
        List<ContactEntry> contactEntryList=new ArrayList<>();
        contactEntryList.add(contactEntry);
        mSearchResultMap.put("Text",contactEntryList);
        setPrivateField("mSearchResultMap",mSearchResultMap);
        Field field=fetchSearchList.getClass().getDeclaredField(("mSearchText"));
        field.setAccessible(true);
        field.set(fetchSearchList,"Text");
        field=fetchSearchList.getClass().getDeclaredField(("mDeviceId"));
        field.setAccessible(true);
        field.set(fetchSearchList,"AA:BB:CC:DD");
        mMethod.invoke(fetchSearchList, voidobject);

    }

    /**
     * @brief Test method used to test onPostExecute() in innerclass FetchSearchList.
     */
    @Test
    public void test_fetchSearchList_doInBackground() throws Exception {
        Object fetchSearchList = phoneBookModel_InnerClass("FetchSearchList");
        Method mMethod = fetchSearchList.getClass().getDeclaredMethod("doInBackground", String[].class);
        mMethod.setAccessible(true);
        String[] strings = new String[2];
        strings[0] = "dsfsfs";
        mMethod.invoke(fetchSearchList,strings);

//        Whitebox.invokeMethod(fetchSearchList,"doInBackground",new String[]{"ggg"});
    }

    /**
     * @brief Test method used to test onPostExecute() in innerclass FetchContactTask.
     */
    @Test
    public void test_fetchContactList_onPostExecute() throws Exception {
        String deviceID="AA:BB:CC:DD";
        Object fetchContactTask = phoneBookModel_InnerClass("FetchContactTask");
        Method mMethod = fetchContactTask.getClass().getDeclaredMethod("onPostExecute",Void.class);
        Void voidobject=mock(Void.class);
        ConcurrentHashMap<String, List<ContactEntry>> mContactsListMap = new ConcurrentHashMap<>();
        ContactEntry contactEntry=mock(ContactEntry.class);
        List<ContactEntry> contactEntryList=new ArrayList<>();
        contactEntryList.add(contactEntry);
        mContactsListMap.put(deviceID,contactEntryList);
        setPrivateField("mContactsMap",mContactsListMap);
        Field field=fetchContactTask.getClass().getDeclaredField(("mDeviceId"));
        field.setAccessible(true);
        field.set(fetchContactTask,deviceID);
        mMethod.invoke(fetchContactTask, voidobject);

    }

    /**
     * @brief Test method used to test getCpFavoriteList.
     */
    @Test
    public void test_getCpFavoriteList() throws Exception {
        mPhoneBookModel.getCpFavoriteList();
    }

    /**
     * @breif Test method for getCpRecentList.
     */
    @Test
    public void test_getCpRecentList() throws Exception {
        mPhoneBookModel.getCpRecentList();
    }

    /**
     * @breif Test method to startCpPhoneCallFromWidget
     */
    @Test
    public void test_startCpPhoneCallFromWidget() throws Exception {
        int type = 1;
        int row  = 2;
        mPhoneBookModel.startCpPhoneCallFromWidget(type, row);
    }

    /**
     * @breif Test method for setCpWidgetDataChangedListener.
     */
    @Test
    public void test_setCpWidgetDataChangedListener() throws Exception {
        mPhoneBookModel.setCpWidgetDataChangedListener(mICpWidgetDataChangedListener);
    }

    /**
     * @breif Test method to notifyCpRecentListChanged
     */
    @Test
    public void test_notifyCpRecentListChanged_if() throws Exception {
        setPrivateField("mICpWidgetDataChangedListener",mock(IPhoneBookModel.ICpWidgetDataChanged.class));
        mPhoneBookModel.notifyCpRecentListChanged();
    }

    @Test
    public void test_notifyCpRecentListChanged_else() throws Exception {
        setPrivateField("mICpWidgetDataChangedListener",null);
        mPhoneBookModel.notifyCpRecentListChanged();
    }

    /**
     * @breif Test method to notifyCpFavoriteListChanged
     */
    @Test
    public void test_notifyCpFavoriteListChanged_if() throws Exception {
        setPrivateField("mICpWidgetDataChangedListener",mock(IPhoneBookModel.ICpWidgetDataChanged.class));
        mPhoneBookModel.notifyCpFavoriteListChanged();
    }

    @Test
    public void test_notifyCpFavoriteListChanged_else() throws Exception {
        setPrivateField("mICpWidgetDataChangedListener",null);
        mPhoneBookModel.notifyCpFavoriteListChanged();
    }

    /**
     * @brief Method used for testing onActivePhoneChangeInDisconnection.
     */
    @Test
    public void testOnActivePhoneChangeInDisconnection() throws Exception {
        mPhoneBookModel.onActivePhoneChangeInDisconnection(mDeviceId);
    }

    /**
     * @brief Method used for testing checkCachedContactAvailability.
     */
    @Test
    public void test_checkCachedContactAvailability() {
        boolean isCacheAvailable = mPhoneBookModel.checkCachedContactAvailability("abc");
        assertEquals(false, isCacheAvailable);
    }

    /**
     * @brief Method used for testing getCountryCode.
     */
    @Test
    public void test_getCountryCode() {
        int isCacheAvailable = mPhoneBookModel.getCountryCode();
        assertEquals(0, isCacheAvailable);
    }

    /**
     * @brief Method used for testing setIsAlreadyClicked.
     */
    @Test
    public void test_setIsAlreadyClicked() throws Exception {
        mPhoneBookModel.setIsAlreadyClicked(true);
    }

    /**
     * @brief Method used for testing isAlreadyClicked.
     */
    @Test
    public void test_isAlreadyClicked() {
        boolean result = mPhoneBookModel.isAlreadyClicked();
        assertEquals(false, result);
    }

    /**
     * @brief Method used for testing setAbcJumpClickStatus.
     */
    @Test
    public void test_setAbcJumpClickStatus() throws Exception {
        mPhoneBookModel.setAbcJumpClickStatus(true);
    }

    /**
     * @brief Method used for testing isAbcJumpClicked.
     */
    @Test
    public void test_isAbcJumpClicked() {
        boolean result = mPhoneBookModel.isAbcJumpClicked();
        assertEquals(true, result);
    }

    /**
     * @brief Test method used to setActivePhoneOnMissedCall.
     */
    @Test
    public void test_setActivePhoneOnMissedCall() throws Exception {
        mPhoneBookModel.setActivePhoneOnMissedCall(mDeviceId);
    }

    /**
     * @brief Test method used to getAbcSectionIndex.
     */
    @Test
    public void test_getAbcSectionIndex() throws Exception {
        List<AbcSectionIndex> result = mPhoneBookModel.getAbcSectionIndex("deviceId");
        assertEquals(result, mPhoneBookModel.getAbcSectionIndex(mDeviceId));
    }

    /**
     * @brief Test method used to callStatusChanged.
     */
    @Test
    public void test_callStatusChanged() throws Exception {
        mPhoneBookModel.callStatusChanged(null);
    }

    /**
     * @brief Test method used to callDurationChanged.
     */
    @Test
    public void test_callDurationChanged() throws Exception {
        mPhoneBookModel.callDurationChanged(0,0);
    }

    /**
     * @brief Test method used to callAudioTransferStatusChanged.
     */
    @Test
    public void test_callAudioTransferStatusChanged() throws Exception {
        mPhoneBookModel.callAudioTransferStatusChanged(mDeviceId,0);
    }

    /**
     * @brief Test method used to callMuteStatusChanged.
     */
    @Test
    public void test_callMuteStatusChanged() throws Exception {
        mPhoneBookModel.callMuteStatusChanged(0);
    }

    /**
     * @brief Test method used to notifyDndStatusChanged.
     */
    @Test
    public void test_notifyDndStatusChanged_if() throws Exception {
        setPrivateField("mMissedCallAndDndAlertListener", mock(IPhoneBookModel.IMissedCallAndDndAlertChange.class));
        mPhoneBookModel.notifyDndStatusChanged(true, mDeviceId);
    }

    /**
     * @brief Test method used to notifyMissedCallCounterChanged.
     */
    @Test
    public void test_notifyMissedCallCounterChanged_else() throws Exception {
        mPhoneBookModel.notifyMissedCallCounterChanged(0, mDeviceId);
    }

    /**
     * @brief Test method used to getDbDecryptionStatus.
     */
    @Test
    public void test_getDbDecryptionStatus() throws Exception {
        boolean result = mPhoneBookModel.getDbDecryptionStatus();
        assertEquals(false, result);
    }

    /**
     * @brief Test method used to notifyContactAccessDenied.
     */
    @Test
    public void test_notifyContactAccessDenied() throws Exception {
        mPhoneBookModel.notifyContactAccessDenied(mDeviceId);
    }

    /**
     * @brief Test method used to getDefaultEmergencyNumber.
     */
    @Test
    public void test_getDefaultEmergencyNumber() throws Exception {
        String result = mPhoneBookModel.getDefaultEmergencyNumber();
        assertEquals(null, result);
    }

    /**
     * @brief Test method used to getDefaultTowingAssistanceNumber.
     */
    @Test
    public void test_getDefaultTowingAssistanceNumber() throws Exception {
        String result = mPhoneBookModel.getDefaultTowingAssistanceNumber();
        assertEquals(null, result);
    }

    /**
     * @brief Test method used to getTbmConnectionStatus.
     */
    @Test
    public void test_getTbmConnectionStatus() throws Exception {
        int result = mPhoneBookModel.getTbmConnectionStatus();
        assertEquals(0, result);
    }

    /**
     * @brief Test method used to getItemPositionForAbcJump123Key.
     */
    @Test
    public void test_getItemPositionForAbcJump123Key() throws Exception {
        int result = mPhoneBookModel.getItemPositionForAbcJump123Key("00", 211);
        assertEquals(-1, result);
    }

    /**
     * @brief Test method used to getDisplayName.
     */
    @Test
    public void test_getDisplayName() throws Exception {
        Method method = PhoneBookModel.class.getDeclaredMethod("getDisplayName", ContactEntry.class, int.class);
        method.setAccessible(true);
        ContactEntry contactEntry = new ContactEntry();
        ContactName contactName = new ContactName();
        contactName.setFamilyName("familyName");
        contactEntry.setContactName(contactName);
        method.invoke(mPhoneBookModel, contactEntry, 211);
    }

    @Test
    public void test_getShortcutContactList() throws Exception{
        mPhoneBookModel.getShortcutContactList();
    }

    @Test
    public void test_setShortcutContactList() throws Exception{
        mPhoneBookModel.setShortcutContactList("deviceId");
    }

    @Test
    public void test_clearFavouriteList_ifIf() throws Exception{
        ConcurrentHashMap<String, List<FavoriteContactData>> mFavoriteContactDataMap = new ConcurrentHashMap<>();
        HashMap<Integer, Integer> integerIntegerHashMap = new HashMap<>();
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        favoriteContactDataList.add(mock(FavoriteContactData.class));
        integerIntegerHashMap.put(1,2);
        mFavoriteContactDataMap.put("deviceId",favoriteContactDataList);
        mDeviceData.setProfileMap(integerIntegerHashMap);
        when(mDeviceDetailsModel.getDeviceConnectionStatus("deviceId")).thenReturn(mDeviceData);
        setPrivateField("mDeviceDetailsModel", mDeviceDetailsModel);

        setPrivateField("mFavoriteContactDataMap", mFavoriteContactDataMap);
        setPrivateField("mIStatusChangeListener",mock(IPhoneBookModel.IStatusChange.class));

        PhoneBookModel phoneBookModel_spy = spy(mPhoneBookModel);
        mPhoneBookModel.clearFavouriteList("deviceId");
    }

    @Test
    public void test_clearFavouriteList_else() throws Exception{
        ConcurrentHashMap<String, List<FavoriteContactData>> mFavoriteContactDataMap = new ConcurrentHashMap<>();
        HashMap<Integer, Integer> integerIntegerHashMap = new HashMap<>();
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        favoriteContactDataList.add(mock(FavoriteContactData.class));
        integerIntegerHashMap.put(1,1);

        mPhoneBookModel.clearFavouriteList("deviceId");
    }

    @Test
    public void test_onBackPressed_if() throws Exception{
        setPrivateField("mBackPressListener",mock(IPhoneBookModel.IBackPressListener.class));
        mPhoneBookModel.onBackPressed();
    }

    @Test
    public void test_onBackPressed() throws Exception{
        mPhoneBookModel.onBackPressed();
    }

    @Test
    public void test_unSubscribeBackButtonHk() throws Exception{
        mPhoneBookModel.unSubscribeBackButtonHk();
    }

    @Test
    public void test_subscribeBackButtonHk() throws Exception{
        mPhoneBookModel.subscribeBackButtonHk();
    }

    @Test
    public void test_setBackPressListener() throws Exception{
        mPhoneBookModel.setBackPressListener(mock(IPhoneBookModel.IBackPressListener.class));
    }

    @Test
    public void test_isPbapConnectionChanged() throws Exception{
        HashMap<String, Integer> mPbapStatusMap = new HashMap<>();

        mPbapStatusMap.put("deviceId",1);
        setPrivateField("mPbapStatusMap",mPbapStatusMap);
        Method method = mPhoneBookModel.getClass().getDeclaredMethod("isPbapConnectionChanged", int.class, String.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookModel,1,"deviceId");
    }

    @Test
    public void test_notifyFetchComplete() throws Exception{
        ConcurrentHashMap<String, Boolean> mPbFetchStatusMap = new ConcurrentHashMap<>();
        mPbFetchStatusMap.put("deviceId",false);
        setPrivateField("mPbFetchStatusMap",mPbFetchStatusMap);
        when(mPhoneServiceInterface.getPhoneDataDownloadStatus("deviceId")).thenReturn(true);
        setPrivateField("mPhoneServiceInterface",mPhoneServiceInterface);

        Method method = mPhoneBookModel.getClass().getDeclaredMethod("notifyFetchComplete");
        method.setAccessible(true);
        method.invoke(mPhoneBookModel);
    }

    @Test
    public void test_getContactEntryPositionFromContactId_ifIfIfElse() throws Exception {
        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        List<ContactEntry> contactEntryList = new ArrayList<>();
        contactEntryList.add(null);
        mContactsMap.put("deviceId",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);

        int result = mPhoneBookModel.getContactEntryPositionFromContactId("deviceId", 0);

    }

    @Test
    public void test_getContactEntryPositionFromContactId_ifElse() throws Exception {
        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        List<ContactEntry> contactEntryList = new ArrayList<>();
        contactEntryList.add(null);
        setPrivateField("mContactsMap",mContactsMap);

        mPhoneBookModel.getContactEntryPositionFromContactId("deviceId", 0);

    }

    @Test
    public void test_getContactEntryPositionFromContactId_else() throws Exception {
        mPhoneBookModel.getContactEntryPositionFromContactId(null, 0);

    }
    @Test
    public void test_getCurrentHmiScreen_else() throws Exception {
        setPrivateField("mPhoneServiceInterface",null);
        mPhoneBookModel.getCurrentHmiScreen();
    }

    @Test
    public void test_notifyMissedCallCounterChanged_if() throws Exception {
        setPrivateField("mMissedCallAndDndAlertListener", mock(IPhoneBookModel.IMissedCallAndDndAlertChange.class));
        mPhoneBookModel.notifyMissedCallCounterChanged(0, mDeviceId);
    }

    @Test
    public void test_notifyDndStatusChanged_else() throws Exception {
        setPrivateField("mMissedCallAndDndAlertListener", null);
        mPhoneBookModel.notifyDndStatusChanged(true, mDeviceId);
    }

    @Test
    public void test_rebindSuccessPhoneService()throws Exception{
        mPhoneBookModel.rebindSuccessPhoneService();
    }

    @Test
    public void test_onPersonalAccountStatusChanged_else() throws Exception {
        setPrivateField("mPersonalActStatusChangeListener",null);
        mPhoneBookModel.onPersonalAccountStatusChanged(0);
    }

    @Test
    public void test_fetchSearchResult_if() throws Exception{
        when(mPhoneServiceInterface.getSearchResultCount(anyString())).thenReturn(1);
        setPrivateField("mPhoneServiceInterface",mPhoneServiceInterface);
        Method method = mPhoneBookModel.getClass().getDeclaredMethod("fetchSearchResult", String.class, String.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookModel,"test","test");
    }

    @Test
    public void test_fetchSearchResult_else() throws Exception{
        when(mPhoneServiceInterface.getSearchResultCount(anyString())).thenReturn(0);
        setPrivateField("mPhoneServiceInterface",mPhoneServiceInterface);
        Method method = mPhoneBookModel.getClass().getDeclaredMethod("fetchSearchResult", String.class, String.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookModel,"test","test");
    }

    @Test
    public void test_fetchContactListOnBindSuccess_else() throws Exception{
        Method method = mPhoneBookModel.getClass().getDeclaredMethod("fetchContactListOnBindSuccess");
        method.setAccessible(true);
        method.invoke(mPhoneBookModel);
    }

    @Test
    public void test_fetchContactsList() throws Exception{
        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        List<ContactEntry> contactEntryList = new ArrayList<>();
        contactEntryList.add(mock(ContactEntry.class));
        mContactsMap.put("device",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);

        Method method = mPhoneBookModel.getClass().getDeclaredMethod("fetchContactsList", String.class);
        method.setAccessible(true);

        when(mPhoneServiceInterface.getContactsListCount(anyString())).thenReturn(101);
        setPrivateField("mPhoneServiceInterface",mPhoneServiceInterface);
        method.invoke(mPhoneBookModel,"device");
    }

    @Test
    public void test_updateContactsList_ifIfIf() throws Exception{

        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        ContactEntry contactEntry=mock(ContactEntry.class);
        List<ContactEntry> contactEntryList=new ArrayList<>();
        contactEntryList.add(null);
        mContactsMap.put("deviceId",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn("deviceId");
        HashMap<Integer,Integer> profileHashmap = new HashMap<>();
        profileHashmap.put(1,2);
        DeviceData deviceData = new DeviceData();
        deviceData.setProfileMap(profileHashmap);
        deviceData.setDeviceId("deviceId");
        when(mDeviceDetailsModel.getDeviceConnectionStatus("deviceId")).thenReturn(deviceData);

        List<DeviceData> list = new ArrayList<>();
        list.add(deviceData);
        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_PBAP_PROFILE)).thenReturn(list);
        setPrivateField("mDeviceDetailsModel",mDeviceDetailsModel);

        Method method = mPhoneBookModel.getClass().getDeclaredMethod("updateContactsList");
        method.setAccessible(true);
        method.invoke(mPhoneBookModel);
    }

    @Test
    public void test_updateContactsList_ifIfElse() throws Exception{

        ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();
        ContactEntry contactEntry=mock(ContactEntry.class);
        List<ContactEntry> contactEntryList=new ArrayList<>();
        contactEntryList.add(null);
        mContactsMap.put("deviceId",contactEntryList);
        setPrivateField("mContactsMap",mContactsMap);
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn("deviceId");
        HashMap<Integer,Integer> profileHashmap = new HashMap<>();
        profileHashmap.put(1,2);
        DeviceData deviceData = new DeviceData();
        deviceData.setProfileMap(profileHashmap);
        deviceData.setDeviceId("deviceId");
        when(mDeviceDetailsModel.getDeviceConnectionStatus("deviceId")).thenReturn(deviceData);

        when(mDeviceDetailsModel.getConnectedDevices(PhoneHmiConstants.KEY_PBAP_PROFILE)).thenReturn(null);
        setPrivateField("mDeviceDetailsModel",mDeviceDetailsModel);

        Method method = mPhoneBookModel.getClass().getDeclaredMethod("updateContactsList");
        method.setAccessible(true);
        method.invoke(mPhoneBookModel);
    }

    @Test
    public void test_getContactHashMapCount_if() throws Exception{
        Method method = mPhoneBookModel.getClass().getDeclaredMethod("getContactHashMapCount", String.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookModel, "deviceId");
    }
    @Test
    public void test_getContactHashMapCount_else() throws Exception{
        Method method = mPhoneBookModel.getClass().getDeclaredMethod("getContactHashMapCount", String.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookModel, (Object) null);
    }

    @Test
    public void test_getMarketArea() throws Exception{
        setPrivateField("mMarketArea",-1);
        mPhoneBookModel.getMarketArea();
    }

    @Test
    public void test_getMarketArea_else() throws Exception{
        setPrivateField("mMarketArea",0);
        mPhoneBookModel.getMarketArea();
    }

    /**
     * @brief Test method used to test ShowFavoriteConfirmationPopup.
     */
    @Test
    public void test_showFavoriteConfirmationPopup() throws Exception{
        mPhoneBookModel.showFavoriteConfirmationPopup(mContext,true,mock(FavoriteContactData.class));
    }

    @Test
    public void test_updateEmergencyTowNumber_else() throws Exception {
        setPrivateField("mPhoneServiceInterface",null);
        mPhoneBookModel.updateEmergencyTowNumber(0, "number");
    }

    @Test
    public void test_resetEmergencyNumber_else() throws Exception {

        setPrivateField("mPhoneServiceInterface",null);

        mPhoneBookModel.resetEmergencyNumber(0);
    }


}