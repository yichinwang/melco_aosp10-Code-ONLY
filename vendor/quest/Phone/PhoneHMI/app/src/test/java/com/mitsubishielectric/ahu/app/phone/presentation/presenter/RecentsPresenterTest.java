/**
 * @file      RecentsPresenter.java
 * @brief     Test class for RecentsPresenter class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */
package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.domain.model.RecentsModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ContactInfoFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IRecentWidgetStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IRecentsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.RecentsFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Null;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNull;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Class used for testing RecentsPresenter.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class RecentsPresenterTest {

    /**
     * String value of mobile number
     */
    String  mPhoneNumber="0123456789";

    /**
     * Instance of RecentsData class.
     */
    private RecentData mRecentsData;

    /**
     * Instance of FavoriteContactData class.
     */
    private FavoriteContactData mFavoriteContactData;

    /**
     * Instance of RecentsPresenter class.
     */
    @InjectMocks
    private RecentsPresenter mRecentsPresenter;

    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of IRecentsView class.
     */
    @Mock
    private IRecentsView mRecentsView;

    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;

    /**
     * Instance of RecentWidgetStatusListener class.
     */
    private IRecentWidgetStatusListener mRecentWidgetStatusListener;


    /**
     * Represents the device id.
     */
    private String mDeviceId = "TestDeviceId";

    /**
     * Model instance of recents.
     */
    @Mock
    private RecentsModel mRecentsModel;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        //RecentsPresenter.getInstance();
        mRecentsModel= Mockito.mock(RecentsModel.class);
        mFavoriteContactData = new FavoriteContactData();
        Field privateFiled = mRecentsPresenter.getClass()
                .getDeclaredField("mRecentsModel");
        privateFiled.setAccessible(true);
        privateFiled.set(mRecentsPresenter,mRecentsModel);

        CopyOnWriteArrayList<IRecentsView> mRecentsViewList = new CopyOnWriteArrayList<>();

        Field field_mRecentsViewList = mRecentsPresenter.getClass().getDeclaredField("mRecentsViewList");
        field_mRecentsViewList.setAccessible(true);

        mRecentsViewList.add(mock(IRecentsView.class));
        mRecentsViewList.add(null);
        field_mRecentsViewList.set(mRecentsPresenter,mRecentsViewList);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = RecentsPresenter.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mRecentsPresenter);
    }

    /**
     * @brief Method used for testing the connection status of HFP profile.
     */
    @Test
    public void test_getConnectionStatus() {
        when(mRecentsModel.getActiveDeviceConnectionStatus()).thenReturn(PhoneHmiConstants.INVALID_POSITION);
        assertEquals(PhoneHmiConstants.INVALID_POSITION, mRecentsPresenter.getConnectionStatus());
    }

    /**
     * @brief Method used for testing the connection status of HFP profile when mRecentsModel is null.
     */
    @Test
    public void test_getConnectionStatus_null() throws NoSuchFieldException, IllegalAccessException {
        Field privateFiled = mRecentsPresenter.getClass()
                .getDeclaredField("mRecentsModel");
        privateFiled.setAccessible(true);
        privateFiled.set(mRecentsPresenter,null);
        assertEquals(0,mRecentsPresenter.getConnectionStatus());
    }

    /**
     * @brief Method used for testing the recents list count.
     */
    @Test
    public void test_getRecentsListCount() {
        when(mRecentsModel.getActiveDeviceConnectionStatus()).thenReturn(PhoneHmiConstants.INVALID_POSITION);
        assertEquals(PhoneHmiConstants.NO_DEVICES, mRecentsPresenter.getRecentsListCount(mDeviceId));
    }

    /**
     * @brief Method used for testing the recents list count when mRecentsModel null.
     */
    @Test
    public void test_getRecentsListCount_null() throws NoSuchFieldException, IllegalAccessException {
        Field privateFiled = mRecentsPresenter.getClass()
                .getDeclaredField("mRecentsModel");
        privateFiled.setAccessible(true);
        privateFiled.set(mRecentsPresenter,null);
        assertEquals(PhoneHmiConstants.NO_DEVICES, mRecentsPresenter.getRecentsListCount(mDeviceId));
    }

    /**
     * @brief Method used for testing the recents list count for 8.4.
     */
    @Test
    public void test_getRecentsListCountAfterPhoneChanged() {
        assertEquals(PhoneHmiConstants.NO_DEVICES, mRecentsPresenter.getRecentsListCountAfterPhoneChanged(mDeviceId));
    }

    /**
     * @brief Method used for testing the recents list count for 8.4 when mRecentsModel null.
     */
    @Test
    public void test_getRecentsListCountAfterPhoneChanged_null() throws NoSuchFieldException, IllegalAccessException {
        Field privateFiled = mRecentsPresenter.getClass()
                .getDeclaredField("mRecentsModel");
        privateFiled.setAccessible(true);
        privateFiled.set(mRecentsPresenter,null);
        assertEquals(PhoneHmiConstants.NO_DEVICES, mRecentsPresenter.getRecentsListCountAfterPhoneChanged(mDeviceId));
    }

    /**
     * @brief Method used to add Objects to List.
     */

    @Test
    public void test_addView_not_null() {
        mRecentsPresenter.addView(mRecentsView);
    }

    /**
     * @brief Method invoked when list is null.
     */
    @Test
    public void test_addView_null() {
        mRecentsPresenter.addView(null);
    }

    /**
     * @brief Method used to remove Objects from List.
     */
    @Test
    public void test_removeView() {
        mRecentsPresenter.removeView(mRecentsView);
    }

    /**
     * @brief Method used to remove Objects from List.
     */
    @Test
    public void test_removeView_null() {
        mRecentsView = null;
        mRecentsPresenter.removeView(mRecentsView);
    }

    /**
     * @brief Method is used for testing device connection change status.
     */
    @Test
    public void test_onDeviceDataStatusChanged_ifIf() throws Exception{
        mRecentsPresenter.addView(mRecentsView);
        ConcurrentHashMap<String, Map<Integer, Integer>> mConnectionMap = new ConcurrentHashMap<>();
        Map<Integer, Integer> connectionMap = new HashMap<>();
        HashMap<Integer, Integer> profileStatusHashMap = new HashMap<>();
        profileStatusHashMap.put(1,1);
        connectionMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,1);
        mConnectionMap.put("key",connectionMap);
        Field field = mRecentsPresenter.getClass().getDeclaredField("mConnectionMap");
        field.setAccessible(true);
        field.set(mRecentsPresenter,mConnectionMap);
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("key");
        mDeviceData.setProfileMap(profileStatusHashMap);

        CopyOnWriteArrayList<IRecentsView> mRecentsViewList = new CopyOnWriteArrayList<>();

        Field field_mRecentsViewList = mRecentsPresenter.getClass().getDeclaredField("mRecentsViewList");
        field_mRecentsViewList.setAccessible(true);

        mRecentsViewList.add(mock(IRecentsView.class));
        mRecentsViewList.add(null);
        field_mRecentsViewList.set(mRecentsPresenter,mRecentsViewList);

        mRecentsPresenter.onPbapStateChanged(mDeviceData);
    }

    @Test
    public void test_onDeviceDataStatusChanged_ifElse() throws Exception{
        mRecentsPresenter.addView(mRecentsView);
        ConcurrentHashMap<String, Map<Integer, Integer>> mConnectionMap = new ConcurrentHashMap<>();
        Map<Integer, Integer> connectionMap = new HashMap<>();
        connectionMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,1);
        mConnectionMap.put("key",connectionMap);
        Field field = mRecentsPresenter.getClass().getDeclaredField("mConnectionMap");
        field.setAccessible(true);
        field.set(mRecentsPresenter,mConnectionMap);
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("key");

        mRecentsPresenter.onPbapStateChanged(mDeviceData);
    }

    /**
     * @brief Method is used for notifying recent list change status.
     */
    @Test
    public void test_notifyRecentsListStatusChanged() throws Exception{
        mRecentsPresenter.addView(mRecentsView);

        CopyOnWriteArrayList<IRecentsView> mRecentsViewList = new CopyOnWriteArrayList<>();

        Field field_mRecentsViewList = mRecentsPresenter.getClass().getDeclaredField("mRecentsViewList");
        field_mRecentsViewList.setAccessible(true);

        mRecentsViewList.add(mock(IRecentsView.class));
        mRecentsViewList.add(null);
        field_mRecentsViewList.set(mRecentsPresenter,mRecentsViewList);

        CopyOnWriteArrayList<IRecentWidgetStatusListener> mRecentWidgetStatusListeners = new CopyOnWriteArrayList<>();
        mRecentWidgetStatusListeners.add(mock(IRecentWidgetStatusListener.class));
        mRecentWidgetStatusListeners.add(null);

        Field field_mRecentWidgetStatusListeners = mRecentsPresenter.getClass().getDeclaredField("mRecentWidgetStatusListeners");
        field_mRecentWidgetStatusListeners.setAccessible(true);
        field_mRecentWidgetStatusListeners.set(mRecentsPresenter,mRecentWidgetStatusListeners);

        mRecentsPresenter.notifyRecentsListChanged(mDeviceId, PhoneConstants.SUCCESS);
    }

    /**
     * @brief This method is used for loading fragment based on download data item click.
     */
    @Test
    public void test_onDownloadDataItemClick(){
        mRecentsPresenter.onDownloadDataItemClick(mDeviceId);
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Test
    public void test_addListener() {
        mRecentsPresenter.addListener();
        verify(mRecentsModel,atLeastOnce()).addListener();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Test
    public void test_removeListener() {
        mRecentsPresenter.removeListener();
        verify(mRecentsModel,atLeastOnce()).removeListener();
    }

    /**
     * @brief This method will be invoked when active phone change is received.
     */
    @Test
    public void test_onActivePhoneChanged() throws Exception{
        mRecentsPresenter.addView(mRecentsView);


        mRecentsPresenter.onActivePhoneChanged(mDeviceId);
    }

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     */
    @Test
    public void test_getRecentData() {
        int index=1;
        mRecentsPresenter.getRecentData(index,mDeviceId);
        verify(mRecentsModel,atLeastOnce()).getRecentData(index,mDeviceId);
    }

    /**
     * @brief Method to check remove favorite contact data is invoked at least once.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_removeFavoriteContact() throws  NoSuchMethodException {
        mRecentsPresenter.removeFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Method to check remove favorite contact data with device id null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_removeFavoriteContact_deviceId_null() throws NoSuchMethodException,
            IllegalAccessException,
            NoSuchFieldException {
        mFavoriteContactData.setDeviceId(null);
        mRecentsModel.removeFavoriteContact(mFavoriteContactData);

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
        Method method = mRecentsPresenter.getClass()
                .getDeclaredMethod("addFavoriteContact", FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mRecentsPresenter.getClass().getDeclaredField("mRecentsModel");
        field.setAccessible(true);
        field.set(mRecentsPresenter, mRecentsModel);
        mRecentsPresenter.addFavoriteContact(mFavoriteContactData);
        verify(mRecentsModel, atLeastOnce()).addFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Method to check add favorite contact data with FavoriteContactData parameter null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_addFavoriteContact_favoriteContactData_null() throws NoSuchMethodException,
            IllegalAccessException,
            NoSuchFieldException {
        Method method = mRecentsPresenter.getClass()
                .getDeclaredMethod("addFavoriteContact", FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mRecentsPresenter.getClass().getDeclaredField("mRecentsModel");
        field.setAccessible(true);
        field.set(mRecentsPresenter, mRecentsModel);
        mRecentsPresenter.addFavoriteContact(null);
        verify(mRecentsModel, atLeastOnce()).addFavoriteContact(null);
    }

    /**
     * @breif Test Method for returning to Recents list screen.
     */
    @Test
    public void test_exitContactInfoScreen() {
        int position= 16;
        mRecentsPresenter.addView(mRecentsView);
        mRecentsPresenter.exitContactInfoScreen(position, mDeviceId);
        verify(mRecentsView, atLeastOnce()).replaceContactInfoScreen(position, mDeviceId);
    }

    /**
     * @breif Test Method for loading contact info screen.
     */
    @Test
    public void test_changeScreen() {
        int screenId= PhoneHmiConstants.SCREEN_ID_CONTACT_INFO;
        Bundle bundle = new Bundle();
        mRecentsPresenter.addView(mRecentsView);
        mRecentsPresenter.changeScreen(screenId, bundle);
        verify(mRecentsView, atLeastOnce()).changeScreen(screenId, bundle);
    }

    /**
     * @breif Test method to get  last screen id.
     */
    @Test
    public void test_getLastViewedScreen() {
        int screenId = PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT;
        when(mRecentsModel.getLastViewedScreen()).thenReturn(screenId);
        assertEquals(mRecentsPresenter.getLastViewedScreen(),
                PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT);
    }

    /**
     * @breif Test method to set last screen id.
     */
    @Test
    public void test_setLastViewedScreen() {
        int screenId = PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT;
        mRecentsPresenter.setLastViewedScreen(screenId);
        verify(mRecentsModel,atLeastOnce()).setLastViewedScreen(screenId);
    }

    /**
     * @breif Test method OnPbapStateChanged.
     */
    @Test
    public void test_onPbapStateChanged() throws Exception {
        mRecentsPresenter.onPbapStateChanged(null);
    }


    /**
     * @breif Test method NotifyRecentsListChanged.
     */
    @Test
    public void test_notifyRecentsListChanged() throws Exception {
        mRecentsPresenter.notifyRecentsListChanged("deviceId", 0);
    }

    /**
     * @breif Test method NotifyActivePhoneChangedOnCall.
     */
    @Test
    public void test_notifyActivePhoneChangedOnCall() throws Exception {
        mRecentsPresenter.addView(mRecentsView);
        mRecentsPresenter.notifyActivePhoneChangedOnCall("deviceId");
    }

    /**
     * @breif Test method NotifyZeroRecentList.
     */
    @Test
    public void test_notifyZeroRecentList() throws Exception {
        CopyOnWriteArrayList<IRecentWidgetStatusListener> mRecentWidgetStatusListeners = new CopyOnWriteArrayList<>();
        mRecentWidgetStatusListeners.add(mock(IRecentWidgetStatusListener.class));
        mRecentWidgetStatusListeners.add(null);
        Field field = mRecentsPresenter.getClass().getDeclaredField("mRecentWidgetStatusListeners");
        field.setAccessible(true);
        field.set(mRecentsPresenter,mRecentWidgetStatusListeners);


        mRecentsPresenter.addView(mRecentsView);
        mRecentsPresenter.notifyZeroRecentList("deviceId");
    }

    /**
     * @breif Test method SetActivePhoneOnCall.
     */
    @Test
    public void test_setActivePhoneOnCall() throws Exception {
        mRecentsPresenter.setActivePhoneOnCall("deviceId");
    }

    /**
     * @breif Test method GetMarketArea.
     */
    @Test
    public void test_getMarketArea() throws Exception {
        when(mRecentsModel.getMarketArea()).thenReturn(0);
        int result = mRecentsPresenter.getMarketArea();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Test method SetRecentData.
     */
    @Test
    public void test_setRecentData() throws Exception {
        mRecentsPresenter.setRecentData(0, new RecentData(), "deviceId");
    }

    /**
     * @breif Test method CheckIsFavoriteContact(.
     */
    @Test
    public void test_checkIsFavoriteContact() throws Exception {
        when(mRecentsModel.checkIsFavoriteContact(anyInt(), anyInt(), anyString())).thenReturn(true);
        boolean result = mRecentsPresenter.checkIsFavoriteContact(0, 0, "deviceId");
        Assert.assertEquals(true, result);
    }

    /**
     * @breif Test method UpdateRecentData.
     */
    @Test
    public void test_updateRecentData() throws Exception {
        mRecentsPresenter.updateRecentData(mFavoriteContactData, "deviceId", true);
    }

    /**
     * @breif Test method OnPersonalAccountStatusChanged.
     */
    @Test
    public void test_onPersonalAccountStatusChanged() throws Exception {
        mRecentsPresenter.addView(mRecentsView);
        mRecentsPresenter.onPersonalAccountStatusChanged(0);
    }
    /**
     * @breif Test method GetEmergencyNumbers.
     */
    @Test
    public void test_getEmergencyNumbers() throws Exception {
        when(mRecentsModel.getEmergencyNumbers()).thenReturn(Arrays.<String>asList("String"));
        List<String> result = mRecentsPresenter.getEmergencyNumbers();
        Assert.assertEquals(Arrays.<String>asList("String"), result);
    }

    /**
     * @breif Test method getCurrentHmiScreen.
     */
    @Test
    public void test_getCurrentHmiScreen() throws Exception {
        when(mRecentsModel.getEmergencyNumbers()).thenReturn(Arrays.<String>asList("String"));
        mRecentsPresenter.getCurrentHmiScreen();
    }

    /**
     * @breif Test method setCurrentHmiScreen.
     */
    @Test
    public void test_setCurrentHmiScreen() throws Exception {
        when(mRecentsModel.getEmergencyNumbers()).thenReturn(Arrays.<String>asList("String"));
        mRecentsPresenter.setCurrentHmiScreen(1);
    }

    /**
     * @breif Test method notifyDndStatusChanged.
     */
    @Test
    public void test_notifyDndStatusChanged() throws Exception {
        mRecentsPresenter.addView(mRecentsView);
        when(mRecentsModel.getEmergencyNumbers()).thenReturn(Arrays.<String>asList("String"));
        mRecentsPresenter.notifyDndStatusChanged(true, "deviceId");
    }

    /**
     * @breif Test method getRecentMissedCallData.
     */
    @Test
    public void test_getRecentMissedCallData() throws Exception {
        mRecentsPresenter.getRecentMissedCallData(1, "deviceId");
    }

    /**
     * @breif Test method getRecentIncomingCallData.
     */
    @Test
    public void test_getRecentIncomingCallData() throws Exception {
        mRecentsPresenter.getRecentIncomingCallData(1, "deviceId");
    }

    /**
     * @breif Test method getRecentOutGoingCallData.
     */
    @Test
    public void test_getRecentOutGoingCallData() throws Exception {
        mRecentsPresenter.getRecentOutGoingCallData(1, "deviceId");
    }

    /**
     * @breif Test method setActivePhoneOnMissedCall.
     */
    @Test
    public void test_setActivePhoneOnMissedCall() throws Exception {
        mRecentsPresenter.setActivePhoneOnMissedCall( "deviceId");
    }

    /**
     * @breif Test method addRecentListViewListener.
     */
    @Test
    public void test_addRecentListViewListener() throws Exception {
        mRecentsPresenter.addRecentListViewListener(null);
    }

    /**
     * @breif Test method removeRecentListViewListener.
     */
    @Test
    public void test_removeRecentListViewListener() throws Exception {
        mRecentsPresenter.removeRecentListViewListener();
    }

    /**
     * @breif Test method setRecentListFragmentDisplayStatus.
     */
    @Test
    public void test_setRecentListFragmentDisplayStatus() throws Exception {
        ContactInfoFragment.IRecentListViewListener iRecentListViewListener = mock(ContactInfoFragment.IRecentListViewListener.class);
        Field field_mRecentListViewListener = mRecentsPresenter.getClass().getDeclaredField("mRecentListViewListener");
        field_mRecentListViewListener.setAccessible(true);
        field_mRecentListViewListener.set(mRecentsPresenter,iRecentListViewListener);
        mRecentsPresenter.setRecentListFragmentDisplayStatus( true);
    }

    @Test
    public void test_setRecentListFragmentDisplayStatus_Null() throws Exception {
        Field field_mRecentListViewListener = mRecentsPresenter.getClass().getDeclaredField("mRecentListViewListener");
        field_mRecentListViewListener.setAccessible(true);
        field_mRecentListViewListener.set(mRecentsPresenter,null);
        mRecentsPresenter.setRecentListFragmentDisplayStatus( true);
    }

    /**
     * @breif Test method notifyMissedCallCounterChanged.
     */
    @Test
    public void test_notifyMissedCallCounterChanged() throws Exception {
        mRecentsPresenter.addView(mRecentsView);
        mRecentsPresenter.notifyMissedCallCounterChanged( 1, "Device");
    }

    /**
     * @breif Test method setRecentListType.
     */
    @Test
    public void test_setRecentListType() throws Exception {
        mRecentsPresenter.setRecentListType( 1);
    }
    /**
     * @breif Test method getRecentsDataDownloadStatus.
     */
    @Test
    public void test_getRecentsDataDownloadStatus() throws Exception {
        mRecentsPresenter.getRecentsDataDownloadStatus("Device");
    }


    /**
     * @breif Test method getRecentListType.
     */
    @Test
    public void test_getRecentListType() throws Exception {
        mRecentsPresenter.getRecentListType();
    }

    /**
     * @breif Test method addWidgetRecentsViewListener.
     */

    @Test
    public void test_addWidgetRecentsViewListener() throws Exception {

        CopyOnWriteArrayList<IRecentWidgetStatusListener> mRecentWidgetStatusListeners = new CopyOnWriteArrayList<>();
        mRecentWidgetStatusListeners.add(mock(IRecentWidgetStatusListener.class));
        mRecentWidgetStatusListeners.add(null);

        Field field_mRecentWidgetStatusListeners = mRecentsPresenter.getClass().getDeclaredField("mRecentWidgetStatusListeners");
        field_mRecentWidgetStatusListeners.setAccessible(true);
        field_mRecentWidgetStatusListeners.set(mRecentsPresenter,mRecentWidgetStatusListeners);
        mRecentsPresenter.addWidgetRecentsViewListener(mock(IRecentWidgetStatusListener.class));
    }

    @Test
    public void test_addWidgetRecentsViewListener_else() throws Exception {
        mRecentsPresenter.addWidgetRecentsViewListener(mRecentWidgetStatusListener);
    }

    /**
     * @breif Test method removeWidgetRecentsListener.
     */
    @Test
    public void test_removeWidgetRecentsListener_if() throws Exception {

        CopyOnWriteArrayList<IRecentWidgetStatusListener> mRecentWidgetStatusListeners = new CopyOnWriteArrayList<>();
        mRecentWidgetStatusListeners.add(mock(IRecentWidgetStatusListener.class));
        mRecentWidgetStatusListeners.add(null);

        Field field_mRecentWidgetStatusListeners = mRecentsPresenter.getClass().getDeclaredField("mRecentWidgetStatusListeners");
        field_mRecentWidgetStatusListeners.setAccessible(true);
        field_mRecentWidgetStatusListeners.set(mRecentsPresenter,mRecentWidgetStatusListeners);
        mRecentsPresenter.removeWidgetRecentsListener(mRecentWidgetStatusListener);
    }

    @Test
    public void test_removeWidgetRecentsListener_else() throws Exception {

        Field field_mRecentWidgetStatusListeners = mRecentsPresenter.getClass().getDeclaredField("mRecentWidgetStatusListeners");
        field_mRecentWidgetStatusListeners.setAccessible(true);
        field_mRecentWidgetStatusListeners.set(mRecentsPresenter,null);
        mRecentsPresenter.removeWidgetRecentsListener(mRecentWidgetStatusListener);
    }

    /**
     * @breif Test method getInstance.
     */
    @Test
    public void test_getInstance() throws Exception {
        mRecentsPresenter.getInstance(mContext );
    }
    /**
     * @breif Test method getInstance.
     */
    @Test
    public void test_getInstanceNull() throws Exception {
        mRecentsPresenter.getInstance(null );
    }
    /**
     * @brief Test Method invoked getActivePhoneConnectionStatus.
     */
    @Test
    public void test_getActivePhoneConnectionStatus() throws Exception {
        int result = mRecentsPresenter.getActivePhoneConnectionStatus(mDeviceId);
        Assert.assertNotEquals(1, result);
    }

    /**
     * @brief Test Method invoked getActivePhoneConnectionStatus.
     */
    @Test
    public void test_getActivePhoneConnectionStatus_null() throws Exception {
        int result = mRecentsPresenter.getActivePhoneConnectionStatus(null);
        Assert.assertNotEquals(1, result);
    }

    /**
     * @breif Test method getZeroListMap.
     */
    @Test
    public void test_getZeroListMap() throws Exception {
        mRecentsPresenter.getZeroListMap();
    }
}