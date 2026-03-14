/**
 * @file      PhoneBookPresenterTest.java
 * @brief     Test class for PhoneBookPresenter class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */
package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DownloadDataPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.MaxFavoriteLimitPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ContactInfoFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IBackPressView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IConnectionStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ICpWidgetView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IIncomingCallView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IMarketTypeChangeListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneBookView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.DeviceSettingsListAdapter;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;


import junit.framework.Assert;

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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static junit.framework.Assert.assertEquals;

import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.intThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Class used for testing PhoneBookPresenter class.
 *
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest(BidiFormatter.class)
@RunWith(RobolectricTestRunner.class)
public class PhoneBookPresenterTest {

    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of PhoneBookPresenter class.
     */
    @InjectMocks
    private PhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of FavoriteContactData class.
     */
    private FavoriteContactData mFavoriteContactData;

    /**
     * List of IPhoneBookView.
     */
    private List<IPhoneBookView> mPhoneBookViewList;

    /**
     * Instance of PhoneBookModel class.
     */
    @Mock
    private IPhoneBookModel mPhoneBookModel;

    @Mock
    private IBackPressView listener2;

    @Mock
    private IMarketTypeChangeListener listener3;

    @Mock
    private List<IMarketTypeChangeListener> mMarketTypeChangeListenerList;
    /**
     * Instance of IPhoneBookPresenter interface.
     */
    @Mock
    private IPhoneBookPresenter mIPhoneBookPresenter;

    /**
     * Instance of IPhoneBookView class.
     */
    @Mock
    private IPhoneBookView mPhoneBookView;

    @Mock
    private IDeviceDetailsModel mDeviceDetailsModel;

    /**
     * Instance of ICpWidgetView class.
     */
    @Mock
    private ICpWidgetView listener;

    /**
     * Instance of DeviceData class.
     */
    private DeviceData mdeviceData;

    /**
     * Instance of ContactData class.
     */
    private ContactEntry mContactEntry;

    /**
     * Instance of IDeviceListViewListener.
     */
    private ContactInfoFragment.IContactListViewListener mContactListViewListener;

    /**
     * Instance of ICpWidgetView class.
     */
    @Mock
    private ICpWidgetView mICpWidgetView;

    /**
     * Instance of mBackPressView class.
     */
    @Mock
    private ICpWidgetView mBackPressView;
    /**
     * Instance of IConnectionStatusListener.
     */
    @Mock
    private IConnectionStatusListener mConnectionStatusListener;

    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * Array list for checking contact list.
     */
    private ArrayList<ContactEntry> mContactList = new ArrayList<>();

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Variable used for storing a text to search.
     */
    private String mSearchText ="";

    /**
     * Variable used for storing profile id.
     */
    private static final String mProfileId = "123456";

    /**
     * @brief Method to set value to private fields in PhoneBookPresenter
     * @param fieldName: Name of the field
     * @param value: Value for the field
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPhoneBookPresenter.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, value);
    }

    /**
     * @brief Method invoked initially for calling the constructor.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        mPhoneBookViewList=new ArrayList<>();
        mIPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mContactEntry = new ContactEntry();
        mFavoriteContactData = new FavoriteContactData();
        Field privateField = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        privateField.setAccessible(true);
        privateField.set(mPhoneBookPresenter,mPhoneBookModel);
        BidiFormatter bidiFormatter=mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
    }

    /**
     * @brief Method invoked to add objects to list.
     */
    @Test
    public void test_addView_not_null(){
        mPhoneBookPresenter.addView(mPhoneBookView);
    }

    /**
     * @brief Method invoked when list is null.
     */
    @Test
    public  void test_addView_null(){
        mPhoneBookPresenter.addView(null);
    }

    /**
     * @brief Method invoked to remove objects from list.
     */
    @Test
    public void test_removeView_not_null(){
        mPhoneBookPresenter.removeView(mPhoneBookView);
    }

    /**
     * @brief Method invoked when list is null.
     */
    @Test
    public void test_removeView_null(){
        mPhoneBookPresenter.removeView(null);
    }

    /**
     * @brief Test method used for loading fragment based on download data item click.
     */
    @Test
    public void test_onDownloadDataItemClick(){
        mPhoneBookPresenter.onDownloadDataItemClick(mContext, mDeviceId);
    }

    @Test
    public void test_onDownloadDataItemClickIf(){
        when(mDeviceDetailsModel.getMarketArea()).thenReturn(PhoneHmiConstants.MARKET_TYPE_EMEA);
        mPhoneBookPresenter.onDownloadDataItemClick(mContext, mDeviceId);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = PhoneBookPresenter.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mPhoneBookPresenter);
    }

    /**
     * @brief Method invoked for testing PBAP profile connection status.
     */
    @Test
    public void test_getPbapProfileConnectionStatus() {
        assertEquals(BluetoothProfile.STATE_DISCONNECTED,
                mIPhoneBookPresenter.getPbapProfileConnectionStatus(mDeviceId));
    }

    /**
     * @brief Method invoked for checking the contacts count.
     */
    @Test
    public void test_getContactsListCount() {
        assertEquals(PhoneHmiConstants.NO_DEVICES, mIPhoneBookPresenter.getContactsListCount(mDeviceId));
    }

    /**
     * @brief Method invoked for checking the contacts count.
     */
    @Test
    public void test_getContactsListHashMapCount() {
        assertEquals(PhoneHmiConstants.NO_DEVICES, mIPhoneBookPresenter.getContactsListHashMapCount(mDeviceId));
    }

    /**
     * @brief Method invoked for checking the connection status.
     */
    @Test
    public void test_onDeviceDataStatusChanged(){
        mdeviceData=new DeviceData();
        HashMap<Integer,Integer> profileMap=new HashMap<>();
        mdeviceData.setProfileMap(profileMap);
        mPhoneBookPresenter.addView(mPhoneBookView);
        mPhoneBookPresenter.onPbapStateChanged(mdeviceData);
    }

    /**
     * @brief Method used for fetching the single contact entry detail based on index.
     */
    @Test
    public void test_getContactData() {
        int index=1;
        when(mPhoneBookModel.getContactEntry(index,mDeviceId)).thenReturn(mContactEntry);
        assertEquals(mContactEntry,mPhoneBookPresenter.getContactEntry(index,mDeviceId));
    }

    /**
     * @brief Method used for fetching contact entry from number
     */
    @Test
    public void test_getContactEntryFromNumber() {
        assertEquals(null,mPhoneBookPresenter.getContactEntryFromNumber(mDeviceId,"phoneNumber"));
    }

    /**
     * @brief Method used for fetching contact entry for shortcut
     */
    @Test
    public void test_getContactEntryForShortcut() {
        assertEquals(null,mPhoneBookPresenter.getContactEntryForShortcut(mDeviceId,"phoneNumber"));
    }

    /**
     * @brief Method used for fetching download state
     */
    @Test
    public void test_getDownloadState() {
        assertEquals(0,mPhoneBookPresenter.getDownloadState(mDeviceId));
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Test
    public void test_addListener() {
        mPhoneBookPresenter.addListener();
        verify(mPhoneBookModel,atLeastOnce()).addListener();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Test
    public void test_removeListener() {
        mPhoneBookPresenter.removeListener();
        verify(mPhoneBookModel,atLeastOnce()).removeListener();
    }

    /**
     * @brief Method invokes when contacts status of the device is changed.
     */
    @Test
    public void test_notifyContactsListChanged() {
        int contactListSize=1;
        mPhoneBookPresenter.addView(mPhoneBookView);
        mPhoneBookPresenter.notifyContactsListChanged(mDeviceId,contactListSize);
    }

    /**
     * @brief This method will be invoked when active phone change is received
     */
    @Test
    public void test_onActivePhoneChanged() {
        mPhoneBookPresenter.addView(mPhoneBookView);
        mPhoneBookPresenter.onActivePhoneChanged(mDeviceId);
    }

    /**
     * @brief Test method used for getting the market Type.
     */
    @Test
    public void test_getMarketArea() {
        int marketType = PhoneHmiConstants.DEFAULT_MARKET_TYPE;
        when(mPhoneBookModel.getMarketArea()).thenReturn(marketType);
        mPhoneBookPresenter.getMarketArea();
        assertEquals(marketType, mPhoneBookPresenter.getMarketArea());
    }

    /**
     *  Test method used for notifying the keypad search result.
     */
    @Test
    public void test_notifyKeypadSearchResult() {
        String searchResultNumber = "3356";
        String searchResultName = "aaa";
        int searchResultCount = PhoneHmiConstants.DEFAULT_INDEX_ONE;
        mPhoneBookPresenter.addView(mPhoneBookView);
        mPhoneBookPresenter.notifyKeypadSearchResult(searchResultName,searchResultNumber,mSearchText,searchResultCount);
    }

    /**
     *  Test Method used for searching the contacts from contacts list.
     */
    @Test
    public void test_requestSearchByNumber() {
        int searchType = 1;
        mPhoneBookPresenter.requestSearch(mDeviceId,mSearchText,searchType);
        verify(mPhoneBookModel, atLeastOnce()).requestSearch(mDeviceId,mSearchText,searchType);
    }

    /**
     *  Test Method used for searching the contacts from contacts list.
     */
    @Test
    public void test_requestSearchByName() {
        int searchType = 2;
        mPhoneBookPresenter.requestSearch(mDeviceId,mSearchText,searchType);
        verify(mPhoneBookModel, atLeastOnce()).requestSearch(mDeviceId,mSearchText,searchType);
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
        Method method = mPhoneBookPresenter.getClass()
                .getDeclaredMethod("removeFavoriteContact", FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, mPhoneBookModel);
        mPhoneBookPresenter.removeFavoriteContact(mFavoriteContactData);
        verify(mPhoneBookModel, atLeastOnce()).removeFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Method to check remove favorite contact data with device id null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_removeFavoriteContact_deviceId_null() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        int hashCode = 0;
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = int.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mPhoneBookPresenter.getClass()
                .getDeclaredMethod("removeFavoriteContact", FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, mPhoneBookModel);
        mPhoneBookModel.removeFavoriteContact(mFavoriteContactData);
        verify(mPhoneBookModel, atLeastOnce()).removeFavoriteContact(mFavoriteContactData);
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
        Method method = mPhoneBookPresenter.getClass()
                .getDeclaredMethod("addFavoriteContact", FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, mPhoneBookModel);
        mPhoneBookPresenter.addFavoriteContact(mFavoriteContactData);
        verify(mPhoneBookModel, atLeastOnce()).addFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Method to check add favorite contact data with FavoriteContactData parameter null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_addFavoriteContact_favoriteContactData_null() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        Method method = mPhoneBookPresenter.getClass()
                .getDeclaredMethod("addFavoriteContact", FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, mPhoneBookModel);
        mPhoneBookPresenter.addFavoriteContact(null);
        verify(mPhoneBookModel, atLeastOnce()).addFavoriteContact(null);
    }

    /**
     * @brief Method to check getFavoriteContacts with device id and profile id.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_getFavoriteContacts() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = String.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mPhoneBookPresenter.getClass()
                .getDeclaredMethod("getFavoriteContactsList", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, mPhoneBookModel);
        mPhoneBookPresenter.getFavoriteContactsList(mDeviceId, mProfileId);
        when(mPhoneBookModel.getFavoriteContacts(mDeviceId, mProfileId)).thenReturn(favoriteContactDataList);
        verify(mPhoneBookModel, atLeastOnce()).getFavoriteContacts(mDeviceId, mProfileId);
        assertEquals(favoriteContactDataList, mPhoneBookModel.getFavoriteContacts(mDeviceId, mProfileId));
    }

    /**
     * @brief Method to check getFavoriteContacts with device id as null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_getFavoriteContacts_deviceId_null() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = String.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mPhoneBookPresenter.getClass()
                .getDeclaredMethod("getFavoriteContactsList", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, mPhoneBookModel);
        mPhoneBookPresenter.getFavoriteContactsList(null, mProfileId);
        when(mPhoneBookModel.getFavoriteContacts(null, mProfileId)).thenReturn(favoriteContactDataList);
        verify(mPhoneBookModel, atLeastOnce()).getFavoriteContacts(null, mProfileId);
        assertEquals(favoriteContactDataList, mPhoneBookModel.getFavoriteContacts(null, mProfileId));
    }

    /**
     * @brief Method to check getFavoriteContacts with profile id as null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_getFavoriteContacts_profileId_null() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = String.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mPhoneBookPresenter.getClass()
                .getDeclaredMethod("getFavoriteContactsList", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, mPhoneBookModel);
        mPhoneBookPresenter.getFavoriteContactsList(mDeviceId, null);
        when(mPhoneBookModel.getFavoriteContacts(mDeviceId, null)).thenReturn(favoriteContactDataList);
        verify(mPhoneBookModel, atLeastOnce()).getFavoriteContacts(mDeviceId, null);
        assertEquals(favoriteContactDataList, mPhoneBookModel.getFavoriteContacts(mDeviceId, null));
    }

    /**
     * @brief Method to check getFavoriteContacts with both parameters as null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_getFavoriteContacts_both_parameters_null() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = String.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mPhoneBookPresenter.getClass()
                .getDeclaredMethod("getFavoriteContactsList", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, mPhoneBookModel);
        mPhoneBookPresenter.getFavoriteContactsList(null, null);
        when(mPhoneBookModel.getFavoriteContacts(null, null)).thenReturn(favoriteContactDataList);
        verify(mPhoneBookModel, atLeastOnce()).getFavoriteContacts(null, null);
        assertEquals(favoriteContactDataList, mPhoneBookModel.getFavoriteContacts(null, null));
    }

    /**
     * @brief Method to check set contact data is invoked at least once.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_setContactData() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        int index = 1;
        Class[] arguments = new Class[3];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = int.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = ContactEntry.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_TWO] = String.class;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("setContactData", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, mPhoneBookModel);
        mPhoneBookPresenter.setContactEntry(index , mContactEntry, mDeviceId);
        verify(mPhoneBookModel, atLeastOnce()).setContactData(index , mContactEntry, mDeviceId);
    }

    /**
     * @brief Method to check set contact data is invoked at least once.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_setContactData_deviceId_null() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        int index = 1;
        Class[] arguments = new Class[3];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = int.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = ContactEntry.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_TWO] = String.class;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("setContactData", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, mPhoneBookModel);
        mPhoneBookPresenter.setContactEntry(index , mContactEntry, null);
        verify(mPhoneBookModel, atLeastOnce()).setContactData(index , mContactEntry, null);
    }

    /**
     * @brief Method to check set contact data is invoked at least once.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_setContactData_contactData_null() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        int index = 1;
        Class[] arguments = new Class[3];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = int.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = ContactEntry.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_TWO] = String.class;
        Method method = mPhoneBookModel.getClass()
                .getDeclaredMethod("setContactData", arguments);
        method.setAccessible(true);
        Field field = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field.setAccessible(true);
        field.set(mPhoneBookPresenter, mPhoneBookModel);
        mPhoneBookPresenter.setContactEntry(index , null, mDeviceId);
        verify(mPhoneBookModel, atLeastOnce()).setContactData(index , null, mDeviceId);
    }

    /**
     * @brief This method  used for notify favorite contacts change event.
     */
    @Test
    public void test_onFavoriteContactsChanged() {
        mPhoneBookPresenter.addView(mPhoneBookView);
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        mPhoneBookPresenter.onFavoriteContactsChanged(mDeviceId, favoriteContactDataList);
    }

    /**
     * @brief Method used for notify favorite contacts change event.
     */
    @Test
    public void test_onFavoritesContactsChanged_deviceId_null() {
        mPhoneBookPresenter.addView(mPhoneBookView);
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        mPhoneBookPresenter.onFavoriteContactsChanged(null, favoriteContactDataList);
    }

    /**
     * @brief Method used for notify favorite contacts change event when favorite list is null
     */
    @Test
    public void test_onFavoritesContactsChangedNull() {
        mPhoneBookPresenter.addView(mPhoneBookView);
        mPhoneBookPresenter.onFavoriteContactsChanged(null, null);
    }

    /**
     * @breif Test Method for returning to Phone book screen.
     */
    @Test
    public void test_exitContactInfoScreen() {
        int position= 16;
        mPhoneBookPresenter.addView(mPhoneBookView);
        mPhoneBookPresenter.exitContactInfoScreen(position, mDeviceId);
        verify(mPhoneBookView, atLeastOnce()).exitContactInfoScreen(position, mDeviceId);
    }

    /**
     * @breif Test Method for loading contact info screen.
     */
    @Test
    public void test_changeScreen() {
        int screenId= PhoneHmiConstants.SCREEN_ID_CONTACT_INFO;
        Bundle bundle = new Bundle();
        mPhoneBookPresenter.addView(mPhoneBookView);
        mPhoneBookPresenter.changeScreen(screenId, bundle);
        verify(mPhoneBookView, atLeastOnce()).changeScreen(screenId, bundle);
    }

    /**
     * @breif Test method to get  last screen id.
     */
    @Test
    public void test_getLastViewedScreen() {
        int screenId = PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT;
        when(mPhoneBookModel.getLastViewedScreen()).thenReturn(screenId);
        assertEquals(mPhoneBookPresenter.getLastViewedScreen(),
                PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT);
    }

    /**
     * @breif Test method to set last screen id.
     */
    @Test
    public void test_setLastViewedScreen() {
        int screenId = PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT;
        mPhoneBookPresenter.setLastViewedScreen(screenId);
    }

    /**
     * @breif Test method to update Phonebook contact data while favourite list is changed..
     */
    @Test
    public void test_updatePhoneBookData() {
        boolean isFavorite = true;
        mPhoneBookPresenter.updatePhoneBookData(mFavoriteContactData, mDeviceId, isFavorite);
        verify(mPhoneBookModel, atLeastOnce()).updatePhoneBookData(mFavoriteContactData, mDeviceId, isFavorite);

    }

    /**
     * @breif Test method to update Db based on drag and drop position.
     */
    @Test
    public void test_changeFavoriteContactListPosition() {
        int position =1;
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDisplayName("Ajay");
        favoriteContactData.setContactNumber("456");
        favoriteContactData.setDeviceId("00:1A:05:0B");
        favoriteContactData.setProfileId("123456");
        favoriteContactData.setPosition(0);
        mPhoneBookPresenter.changeFavoriteContactListPosition(position, favoriteContactData);
        verify(mPhoneBookModel, atLeastOnce()).changeFavoriteContactListPosition(position,
                favoriteContactData);
    }

    /**
     * @breif Test method for notifyDndStatusChanged.
     */
    @Test
    public void test_notifyDndStatusChanged() throws Exception{
        CopyOnWriteArrayList<IPhoneBookView> phoneBookViewList = new CopyOnWriteArrayList<>();
        setPrivateField("mPhoneBookViewList",phoneBookViewList);
        mPhoneBookPresenter.notifyDndStatusChanged(true,"00:1A:05:0B");
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyDndStatusChanged(true,"00:1A:05:0B");
        mPhoneBookView=null;
        phoneBookViewList.clear();
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyDndStatusChanged(true,"00:1A:05:0B");
    }

    /**
     * @breif Test method for notifyMissedCallCounterChanged.
     */
    @Test
    public void test_notifyMissedCallCounterChanged() throws Exception{
        CopyOnWriteArrayList<IPhoneBookView> phoneBookViewList = new CopyOnWriteArrayList<>();
        setPrivateField("mPhoneBookViewList",phoneBookViewList);
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyMissedCallCounterChanged(1,"00:1A:05:0B");
        mPhoneBookView=null;
        phoneBookViewList.clear();
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyMissedCallCounterChanged(1,"00:1A:05:0B");
    }

    /**
     * @breif Test method for clearFavouriteList.
     */
    @Test
    public void test_clearFavouriteList() throws Exception {
        CopyOnWriteArrayList<IPhoneBookView> phoneBookViewList = new CopyOnWriteArrayList<>();
        setPrivateField("mPhoneBookViewList", phoneBookViewList);
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.clearFavouriteList("00:1A:05:0B");
    }

    /**
     * @breif Test method for onPersonalAccountStatusChanged.
     */
    @Test
    public void test_onPersonalAccountStatusChanged() throws Exception{
        CopyOnWriteArrayList<IPhoneBookView> phoneBookViewList = new CopyOnWriteArrayList<>();
        setPrivateField("mPhoneBookViewList",phoneBookViewList);
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.onPersonalAccountStatusChanged(1);
        mPhoneBookView=null;
        phoneBookViewList.clear();
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.onPersonalAccountStatusChanged(1);
    }

    /**
     * @breif Test method for notifyDownloadStateChanged.
     */
    @Test
    public void test_notifyDownloadStateChanged() throws Exception{
        CopyOnWriteArrayList<IPhoneBookView> phoneBookViewList = new CopyOnWriteArrayList<>();
        setPrivateField("mPhoneBookViewList",phoneBookViewList);
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyDownloadStateChanged("00:1A:05:0B",1);
        mPhoneBookView=null;
        phoneBookViewList.clear();
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyDownloadStateChanged("00:1A:05:0B",1);
    }

    /**
     * @breif Test method for notifyEmergencyNumberChanged.
     */
    @Test
    public void test_notifyEmergencyNumberChanged() throws Exception{
        CopyOnWriteArrayList<IPhoneBookView> phoneBookViewList = new CopyOnWriteArrayList<>();
        setPrivateField("mPhoneBookViewList",phoneBookViewList);
        phoneBookViewList.add(mPhoneBookView);
        List<String> emergencyNumbers=new ArrayList<>();
        emergencyNumbers.add("12345");
        mPhoneBookPresenter.notifyEmergencyNumberChanged(emergencyNumbers);
        mPhoneBookView=null;
        phoneBookViewList.clear();
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyEmergencyNumberChanged(emergencyNumbers);
    }

    /**
     * @breif Test method for notifyKeyboardSearchResult.
     */
    @Test
    public void test_notifyKeyboardSearchResult() throws Exception{
        CopyOnWriteArrayList<IPhoneBookView> phoneBookViewList = new CopyOnWriteArrayList<>();
        setPrivateField("mPhoneBookViewList",phoneBookViewList);
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyKeyboardSearchResult(1,"Sample Text");
        mPhoneBookView=null;
        phoneBookViewList.clear();
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyKeyboardSearchResult(1,"Sample Text");
    }

    /**
     * @breif Test method for notifyActivePhoneChangedOnCall.
     */
    @Test
    public void test_notifyActivePhoneChangedOnCall() throws Exception{
        CopyOnWriteArrayList<IPhoneBookView> phoneBookViewList = new CopyOnWriteArrayList<>();
        setPrivateField("mPhoneBookViewList",phoneBookViewList);
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyActivePhoneChangedOnCall("00:1A:05:0B");
        mPhoneBookView=null;
        phoneBookViewList.clear();
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyActivePhoneChangedOnCall("00:1A:05:0B");

    }

    /**
     * @breif Test method for notifyContactsListDownloadComplete.
     */
    @Test
    public void test_notifyContactsListDownloadComplete() throws Exception{
        CopyOnWriteArrayList<IPhoneBookView> phoneBookViewList = new CopyOnWriteArrayList<>();
        setPrivateField("mPhoneBookViewList",phoneBookViewList);
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyContactsListDownloadComplete("00:1A:05:0B",1);
        mPhoneBookView=null;
        phoneBookViewList.clear();
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.notifyContactsListDownloadComplete("00:1A:05:0B",1);
    }

    /**
     * @breif Test method for showPopupForFavoriteLimit.
     */
    @Test
    public void test_showPopupForFavoriteLimit() throws Exception{
        MaxFavoriteLimitPopupHandler maxFavoriteLimitPopupHandler = new MaxFavoriteLimitPopupHandler(mContext);
        when(maxFavoriteLimitPopupHandler.showPopup(null)).thenReturn(1234);
        mPhoneBookPresenter.showPopupForFavoriteLimit(mContext);
    }

    /**
     * @breif Test method for setActivePhoneOnCall.
     */
    @Test
    public void test_setActivePhoneOnCall() throws Exception{
        mPhoneBookPresenter.setActivePhoneOnCall("00:1A:05:0B");
    }

    /**
     * @breif Test method for setActivePhoneOnMissedCall.
     */
    @Test
    public void test_setActivePhoneOnMissedCall() throws Exception{
        mPhoneBookPresenter.setActivePhoneOnMissedCall("00:1A:05:0B");
    }

    /**
     * @breif Test method for setShortcutContactList.
     */
    @Test
    public void test_setShortcutContactList() throws Exception{
        mPhoneBookPresenter.setShortcutContactList("00:1A:05:0B");
    }

    /**
     * @breif Test method for getSearchResultCount.
     */
    @Test
    public void test_getSearchResultCount() throws Exception{
        mPhoneBookPresenter.getSearchResultCount();
    }

    /**
     * @breif Test method for loadSearchInProgress.
     */
    @Test
    public void test_loadSearchInProgress() throws Exception{
        CopyOnWriteArrayList<IPhoneBookView> phoneBookViewList = new CopyOnWriteArrayList<>();
        setPrivateField("mPhoneBookViewList",phoneBookViewList);
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.loadSearchInProgress();
        mPhoneBookView=null;
        phoneBookViewList.clear();
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.loadSearchInProgress();
    }

    /**
     * @breif Test method for onSearchResultItemClicked.
     */
    @Test
    public void test_onSearchResultItemClicked() throws Exception{
        CopyOnWriteArrayList<IPhoneBookView> phoneBookViewList = new CopyOnWriteArrayList<>();
        setPrivateField("mPhoneBookViewList",phoneBookViewList);
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.onSearchResultItemClicked(1);
        mPhoneBookView=null;
        phoneBookViewList.clear();
        phoneBookViewList.add(mPhoneBookView);
        mPhoneBookPresenter.onSearchResultItemClicked(1);
    }

    /**
     * @breif Test method for getContactInfoBundle.
     */
    @Test
    public void test_getContactInfoBundle() throws Exception{
        Bundle bundle=mock(Bundle.class);
        mPhoneBookPresenter.setContactInfoBundle(bundle);
        when(mPhoneBookModel.getContactInfoBundle()).thenReturn(bundle);
        assertEquals(bundle, mPhoneBookPresenter.getContactInfoBundle());
    }

    /**
     * @breif Test method for getKeypadTitleText.
     */
    @Test
    public void test_getKeypadTitleText() throws Exception{
        Bundle bundle=mock(Bundle.class);
        mPhoneBookPresenter.setKeypadTitleText("AAA");
        when(mPhoneBookModel.getKeypadTitleText()).thenReturn("AAA");
        assertEquals("AAA", mPhoneBookPresenter.getKeypadTitleText());
    }

    /**
     * @breif Test method for getKeypadNumber.
     */
    @Test
    public void test_getKeypadNumber() throws Exception{
        Bundle bundle=mock(Bundle.class);
        mPhoneBookPresenter.setKeypadNumber("99999");
        when(mPhoneBookModel.getKeypadNumber()).thenReturn("99999");
        assertEquals("99999", mPhoneBookPresenter.getKeypadNumber());
    }

    /**
     * @breif Test method for getContactsCountFromProvider.
     */
    @Test
    public void test_getContactsCountFromProvider() throws Exception{
        mPhoneBookPresenter.getContactsCountFromProvider("00:1A:05:0B");
    }

    /**
     * @breif Test method for resetEmergencyNumber.
     */
    @Test
    public void test_resetEmergencyNumber() throws Exception{
        mPhoneBookPresenter.resetEmergencyNumber(2);
    }

    /**
     * @breif Test method for updateEmergencyTowNumber.
     */
    @Test
    public void test_updateEmergencyTowNumber() throws Exception {
        mPhoneBookPresenter.updateEmergencyTowNumber(2, "999999");
    }

    /**
     * @breif Test method for getEmergencyNumbers.
     */
    @Test
    public void test_getEmergencyNumbers() throws Exception{
        List<String> emrgencyNumber=new ArrayList<>();
        emrgencyNumber.add("999999");
        when(mPhoneBookModel.getEmergencyNumbers()).thenReturn(emrgencyNumber);
        Assert.assertEquals(emrgencyNumber, mPhoneBookPresenter.getEmergencyNumbers());
    }

    /**
     * @breif Test method for getAbcCharactersList.
     */
    @Test
    public void test_getAbcCharactersList() throws Exception{
        List<String> abcCharactersList = new ArrayList<>();
        Assert.assertEquals(abcCharactersList, mPhoneBookPresenter.getAbcCharactersList(mDeviceId));
    }
    @Test
    public void test_getAbcCharactersListElse() throws Exception{
        List<String> abcCharactersList = new ArrayList<>();
        Field field1 = mPhoneBookPresenter.getClass().getDeclaredField("mPhoneBookModel");
        field1.setAccessible(true);
        field1.set(mPhoneBookPresenter, null);
        Assert.assertEquals(abcCharactersList, mPhoneBookPresenter.getAbcCharactersList(null));
    }

    /**
     * @breif Test method for getAbcSectionIndex.
     */
    @Test
    public void test_getAbcSectionIndex() throws Exception{
        List<AbcSectionIndex> abcCharactersList = new ArrayList<>();
        Assert.assertEquals(abcCharactersList, mPhoneBookPresenter.getAbcSectionIndex(mDeviceId));
    }

    /**
     * @breif Test method for getAbcSectionIndex.
     */
    @Test
    public void test_getAbcSectionIndex_null() throws Exception{
        List<AbcSectionIndex> abcCharactersList = new ArrayList<>();
        Assert.assertEquals(abcCharactersList, mPhoneBookPresenter.getAbcSectionIndex(null));
    }

    /**
     * @breif Test method for showEditTowEmergencyPopup.
     */
    @Test
    public void test_showEditTowEmergencyPopup() throws Exception{
        mPhoneBookPresenter.showEditTowEmergencyPopup(mContext,2,"00:1A:05:0B");
    }

    /**
     * @breif Test method for showResetToDefaultPopup.
     */
    @Test
    public void test_showResetToDefaultPopup() throws Exception{
        mPhoneBookPresenter.showResetToDefaultPopup(mContext,2,"00:1A:05:0B");
    }

    /**
     * @breif Test method for showDialPadPopup.
     */
    @Test
    public void test_showDialPadPopup() throws Exception{
        mPhoneBookPresenter.showDialPadPopup(mContext,2,"00:1A:05:0B");
    }

    /**
     * @breif Test method for setCurrentHmiScreen.
     */
    @Test
    public void test_setCurrentHmiScreen() throws Exception{
        mPhoneBookPresenter.setCurrentHmiScreen(111);
    }

    /**
     * @breif Test method for getCurrentHmiScreen.
     */
    @Test
    public void test_getCurrentHmiScreen() throws Exception{
        mPhoneBookPresenter.getCurrentHmiScreen();
    }

    /**
     * @breif Test method for requestPbapConnectionChange.
     */
    @Test
    public void test_requestPbapConnectionChange() throws Exception{
        mPhoneBookPresenter.requestPbapConnectionChange("00:1A:05:0B");
    }

    /**
     * @breif Test method for getShortcut().
     */
    @Test
    public  void  test_getShortcut() throws Exception{
        mPhoneBookPresenter.getShortcut("shortcutID");
    }

    /**
     * @breif Test method for addConnectionListener.
     */
    @Test
    public void test_addConnectionListener() throws Exception{
        mPhoneBookPresenter.addConnectionListener(mConnectionStatusListener);
    }

    /**
     * @breif Test method for removeConnectionListener.
     */
    @Test
    public void test_removeConnectionListener() throws Exception{
        mPhoneBookPresenter.removeConnectionListener(mConnectionStatusListener);
    }

    /**
     * @breif Test method for addContactListViewListener.
     */
    @Test
    public void test_addContactListViewListener() throws Exception{
        ContactInfoFragment.IContactListViewListener listener = null;
        mPhoneBookPresenter.addContactListViewListener(listener);
    }

    /**
     * @breif Test method for setContactListFragmentDisplayStatus.
     */
    @Test
    public void test_setContactListFragmentDisplayStatus() throws Exception{
        mPhoneBookPresenter.addContactListViewListener(mContactListViewListener);
        mPhoneBookPresenter.setContactListFragmentDisplayStatus(true);
    }

    /**
     * @breif Test method for removeContactListViewListener.
     */
    @Test
    public void test_removeContactListViewListener() throws Exception{
        mPhoneBookPresenter.removeContactListViewListener();
    }

    /**
     * @breif Test method for notifyContactAccessDenied.
     */
    @Test
    public void test_notifyContactAccessDenied() throws Exception{
        mPhoneBookPresenter.notifyContactAccessDenied(mDeviceId);
    }

    /**
     * @breif Test method for addMarketTypeChangeListener.
     */
    @Test
    public void test_addMarketTypeChangeListener() throws Exception{
        mPhoneBookPresenter.addMarketTypeChangeListener(null);
    }
    @Test
    public void test_addMarketTypeChangeListenerIf() throws Exception{
        Field field1 = mPhoneBookPresenter.getClass().getDeclaredField("mMarketTypeChangeListenerList");
        field1.setAccessible(true);
        field1.set(mPhoneBookPresenter, mMarketTypeChangeListenerList);
        mPhoneBookPresenter.addMarketTypeChangeListener(listener3);

    }

    /**
     * @breif Test method for removeMarketTypeChangeListener.
     */
    @Test
    public void test_removeMarketTypeChangeListener() throws Exception{
        mPhoneBookPresenter.removeMarketTypeChangeListener(null);
    }

    @Test
    public void test_removeMarketTypeChangeListenerIf() throws Exception{
        Field field1 = mPhoneBookPresenter.getClass().getDeclaredField("mMarketTypeChangeListenerList");
        field1.setAccessible(true);
        field1.set(mPhoneBookPresenter, mMarketTypeChangeListenerList);
        mPhoneBookPresenter.removeMarketTypeChangeListener(listener3);
    }
    /**
     * @breif Test method for addShortcuts.
     */
    @Test
    public void test_addShortcuts() throws Exception{
        ArrayList<FavoriteContactData> arrayList = new ArrayList<>();
        mPhoneBookPresenter.addShortcuts(arrayList);
    }
    /**
     * @breif Test method for removeallshortcuts.
     */
    @Test
    public void removeAllShortcuts() throws Exception{
        mPhoneBookPresenter.removeAllShortcuts();
    }


    /**
     * @breif Test method for isvalidshortcuts..
     */
    @Test
    public void isValidShortcut() throws Exception{
        mPhoneBookPresenter.isValidShortcut(mDeviceId,1);
    }


    /**
     * @breif Test method for getDbDecryptionStatus.
     */
    @Test
    public void test_getDbDecryptionStatus() throws Exception{
        boolean result = mPhoneBookPresenter.getDbDecryptionStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @breif Test method for getUpdatedEmergencyNumber.
     */
    @Test
    public void test_getUpdatedEmergencyNumber() throws Exception{
        String result = mPhoneBookPresenter.getUpdatedEmergencyNumber();
        Assert.assertEquals(null, result);
    }

    /**
     * @breif Test method for getUpdatedEmergencyNumber.
     */
    @Test
    public void test_getUpdatedTowingNumber() throws Exception{
        String result = mPhoneBookPresenter.getUpdatedTowingNumber();
        Assert.assertEquals(null, result);
    }

    /**
     * @breif Test method for getDefaultEmergencyNumber.
     */
    @Test
    public void test_getDefaultEmergencyNumber() throws Exception{
        String result = mPhoneBookPresenter.getDefaultEmergencyNumber();
        Assert.assertEquals(null, result);
    }

    /**
     * @breif Test method for getDefaultTowingAssistanceNumber.
     */
    @Test
    public void test_getDefaultTowingAssistanceNumber() throws Exception{
        String result = mPhoneBookPresenter.getDefaultTowingAssistanceNumber();
        Assert.assertEquals(null, result);
    }

    /**
     * @breif Test method for checkCachedContactAvailability.
     */
    @Test
    public void test_checkCachedContactAvailability() throws Exception{
        mPhoneBookPresenter.checkCachedContactAvailability("Account");
    }

    /**
     * @breif Test method for checkIsFavoriteContact.
     */
    @Test
    public void test_checkIsFavoriteContact() throws Exception{
        mPhoneBookPresenter.checkIsFavoriteContact(1,1,"Account");
    }

    /**
     * @breif Test method for getPhoneDataDownloadStatus.
     */
    @Test
    public void test_getPhoneDataDownloadStatus() throws Exception{
        mPhoneBookPresenter.getPhoneDataDownloadStatus("Device");
    }

    /**
     * @breif Test method for getSearchData.
     */
    @Test
    public void test_getSearchData() throws Exception{
        mPhoneBookPresenter.getSearchData(1);
    }

    /**
     * @breif Test method for removeShortcut.
     */
    @Test
    public void test_removeShortcut() throws Exception{
        mPhoneBookPresenter.removeShortcut("NAME");
    }

    /**
     * @breif Test method for showCallEndPopup.
     */
    @Test
    public void test_showCallEndPopup() throws Exception{
        CallData callData = new CallData();
        mPhoneBookPresenter.showCallEndPopup(mContext,callData,"123456789", "Device");
    }

    /**
     * @breif Test method for requestNextAvailableKeys.
     */
    @Test
    public void test_requestNextAvailableKeys() throws Exception{
        mPhoneBookPresenter.requestNextAvailableKeys("123456789", "Device");
    }

    /**
     * @breif Test method for getContactPosition.
     */
    @Test
    public void test_getContactPosition() throws Exception{
        mPhoneBookPresenter.getContactPosition("123456789", 1);
    }

    /**
     * @breif Test method for showFavoriteConfirmationPopup.
     */
    @Test
    public void test_showFavoriteConfirmationPopup() throws Exception{
        mPhoneBookPresenter.showFavoriteConfirmationPopup(mContext, true, mFavoriteContactData);
    }

    /**
     * @breif Test method for setIsAlreadyClicked.
     */
    @Test
    public void test_setIsAlreadyClicked() throws Exception{
        mPhoneBookPresenter.setIsAlreadyClicked(true);
    }

    /**
     * @breif Test method for isAlreadyClicked.
     */
    @Test
    public void test_isAlreadyClicked() throws Exception{
        mPhoneBookPresenter.isAlreadyClicked();
    }

    /**
     * @breif Test method for setAbcJumpClickStatus.
     */
    @Test
    public void test_setAbcJumpClickStatus() throws Exception{
        mPhoneBookPresenter.setAbcJumpClickStatus(true);
    }

    /**
     * @breif Test method for isAbcJumpClicked.
     */
    @Test
    public void test_isAbcJumpClicked() throws Exception{
        mPhoneBookPresenter.isAbcJumpClicked();
    }

    /**
     * @breif Test method for onHfpConnectionStatusChanged.
     */
    @Test
    public void test_onHfpConnectionStatusChanged() throws Exception{
        CopyOnWriteArrayList<IConnectionStatusListener> mConnectionStatusListener = new CopyOnWriteArrayList<>();
        mConnectionStatusListener.add(mock(IConnectionStatusListener.class));
        mConnectionStatusListener.add(null);
        setPrivateField("mConnectionStatusListener",mConnectionStatusListener);
        mPhoneBookPresenter.onHfpConnectionStatusChanged("Device", 1);
    }

    /**
     * @breif Test method for getShortcutContacts.
     */
    @Test
    public void test_getShortcutContacts() throws Exception{
        mPhoneBookPresenter.getShortcutContacts("Device");
    }

    /**
     * @breif Test method for updateShortcutFlag.
     */
    @Test
    public  void  test_updateShortcutFlag() throws Exception{
        mPhoneBookPresenter.updateShortcutFlag(mFavoriteContactData,"Device",true);
    }

    /**
     * @breif Test method for onListViewGetView.
     */
    @Test
    public void test_onListViewGetView() throws Exception{
        mPhoneBookPresenter.onListViewGetView(1,1,1);
    }

    /**
     * @breif Test method for onSeekBarProgressChanged.
     */
    @Test
    public void test_onSeekBarProgressChanged() throws Exception{
        mPhoneBookPresenter.onSeekBarProgressChanged(1,1,1);
    }

    /**
     * @breif Test method for onStateChanged.
     */
    @Test
    public void test_onStateChanged() throws Exception{
        mPhoneBookPresenter.onStateChanged(1,1,1);
    }

    /**
     * @breif Test method for getSearchText.
     */
    @Test
    public void test_getSearchText() throws Exception{
        mPhoneBookPresenter.getSearchText();
    }

    /**
     * @breif Test method for setSearchText.
     */
    @Test
    public void test_setSearchText() throws Exception{
        mPhoneBookPresenter.setSearchText("Device");
    }

    /**
     * @breif Test method for getContactEntryPositionFromContactId.
     */
    @Test
    public void test_getContactEntryPositionFromContactId() throws Exception{
        mPhoneBookPresenter.getContactEntryPositionFromContactId("Device",1);
    }
    /**
     * @breif Test method for fetching the conatct position on ABC jump key press.
     */
    @Test
    public void test_getItemPositionForAbcJump123Key() throws Exception{
        mPhoneBookPresenter.getItemPositionForAbcJump123Key("Device",1);
    }
    /**
     * @breif Test method for getDownloadStateMap.
     */
    @Test
    public void test_getDownloadStateMap() throws Exception{
        mPhoneBookPresenter.getDownloadStateMap();
    }

    /**
     * @breif Test method for setDownloadStateListener.
     */
    @Test
    public void test_setDownloadStateListener() throws Exception{
        DeviceSettingsListAdapter.DownloadStateChangeListener deviceSettingsFragment = null;
        mPhoneBookPresenter.setDownloadStateListener(deviceSettingsFragment);
    }

    /**
     * @breif Test method for removeDownloadStateListener.
     */
    @Test
    public void test_removeDownloadStateListener() throws Exception{
        DeviceSettingsListAdapter.DownloadStateChangeListener listener = null;
        mPhoneBookPresenter.removeDownloadStateListener(listener);
    }

    /**
     * @breif Test method for getTbmConnectionStatus.
     */
    @Test
    public void test_getTbmConnectionStatus() throws Exception{
        mPhoneBookPresenter.getTbmConnectionStatus();
    }

    /**
     * @breif Test method for getCountryCode.
     */
    @Test
    public void test_getCountryCode() throws Exception{
        mPhoneBookPresenter.getCountryCode();
    }

    /**
     * @breif Test method for getCpFavoriteList.
     */
    @Test
    public void test_getCpFavoriteList() throws Exception{
        mPhoneBookPresenter.getCpFavoriteList();
    }

    /**
     * @breif Test method for getShortcutContactList.
     */
    @Test
    public void test_getShortcutContactList() throws Exception{
        List<FavoriteContactData> result = new ArrayList<>();
        assertEquals(result, mPhoneBookPresenter.getShortcutContactList());
    }

    /**
     * @breif Test method for setUpdatedEmergencyNumber.
     */
    @Test
    public void test_setUpdatedEmergencyNumber() throws Exception{
        mPhoneBookPresenter.setUpdatedEmergencyNumber("number");
    }

    /**
     * @breif Test method for setUpdatedTowingNumber.
     */
    @Test
    public void test_setUpdatedTowingNumber() throws Exception{
        mPhoneBookPresenter.setUpdatedTowingNumber("number");
    }

    /**
     * @breif Test method for getCpRecentList.
     */
    @Test
    public void test_getCpRecentList() throws Exception{
        mPhoneBookPresenter.getCpRecentList();
    }

    /**
     * @breif Test method to startCpPhoneCallFromWidget
     */
    @Test
    public void test_startCpPhoneCallFromWidget() throws Exception{
        int type = 1;
        int row  = 2;
        mPhoneBookPresenter.startCpPhoneCallFromWidget(type, row);
    }

    /**
     * @breif Test method to notifyCpRecentListChanged
     */
    @Test
    public void test_notifyCpRecentListChanged() throws Exception{
        mPhoneBookPresenter.addCpWidgetListener(mICpWidgetView);
        mPhoneBookPresenter.notifyCpRecentListChanged();
    }

    @Test
    public void test_addBackPressListener() throws Exception{
        mPhoneBookPresenter.addCpWidgetListener(mICpWidgetView);
        mPhoneBookPresenter.addBackPressListener(null);
    }
    @Test
    public void test_addBackPressListenerIf() throws Exception{
        mPhoneBookPresenter.addCpWidgetListener(mICpWidgetView);
        mPhoneBookPresenter.addBackPressListener(listener2);
    }
    @Test
    public void test_removeBackPressListener() throws Exception{
        mPhoneBookPresenter.addCpWidgetListener(mICpWidgetView);
        mPhoneBookPresenter.removeBackPressListener(null);
    }

    @Test
    public void test_removeBackPressListenerIf() throws Exception{
        mPhoneBookPresenter.addCpWidgetListener(mICpWidgetView);
        mPhoneBookPresenter.removeBackPressListener(listener2);
    }

    /**
     * @breif Test method to notifyCpFavoriteListChanged
     */
    @Test
    public void test_notifyCpFavoriteListChanged() throws Exception{
        mPhoneBookPresenter.addCpWidgetListener(mICpWidgetView);
        mPhoneBookPresenter.notifyCpFavoriteListChanged();
    }

    /**
     * @breif Test method to onBackPressed
     */
    @Test
    public void test_onBackPressed() throws Exception{
        mPhoneBookPresenter.addCpWidgetListener(mICpWidgetView);
        mPhoneBookPresenter.onBackPressed();
    }
    /**
     * @breif Test method to addCpWidgetListener null case
     */
    @Test
    public void test_addCpWidgetListener() throws Exception{
        mPhoneBookPresenter.addCpWidgetListener(listener);
        mPhoneBookPresenter.addCpWidgetListener(null);
    }

    /**
     * @breif Test method to removeCpWidgetListener
     */
    @Test
    public void test_removeCpWidgetListener() throws Exception{
        mPhoneBookPresenter.removeCpWidgetListener(listener);
        mPhoneBookPresenter.removeCpWidgetListener(null);
    }

    /**
     * @breif Test method to onFavoriteListChanged
     */
    @Test
    public void test_onFavoriteListChanged() throws Exception{
        List<String> favoriteList = Arrays.asList(new String[]{"AA", "BB", "CC"});
        mPhoneBookPresenter.onFavoriteListChanged(favoriteList);
    }

    /**
     * @breif Test method to notifyMarketTypeChanged
     */
    @Test
    public void test_notifyMarketTypeChanged() throws Exception{
        mPhoneBookPresenter.addView(mPhoneBookView);
        setPrivateField("mMarketTypeChangeListenerList", mMarketTypeChangeListenerList);
        Iterator<IMarketTypeChangeListener> marketTypeChangeListenerIterator = mock(Iterator.class);
        when(mMarketTypeChangeListenerList.iterator()).thenReturn(marketTypeChangeListenerIterator);
        when(marketTypeChangeListenerIterator.hasNext()).thenReturn(false);
        mPhoneBookPresenter.notifyMarketTypeChanged(0);
    }
    /**
     * @breif Test method for subscribeBackButtonHk.
     */
    @Test
    public void test_subscribeBackButtonHk() throws Exception{
        mPhoneBookPresenter.subscribeBackButtonHk();
    }

    /**
     * @breif Test method for unsubscribeBackButtonHk.
     */
    @Test
    public void test_unsubscribeBackButtonHk() throws Exception{
        mPhoneBookPresenter.unSubscribeBackButtonHk();
    }


}