/**
 * @file       SiriusxmHmiDataTest.java
 * @brief      This file contains test implementation of SiriusxmHmiData class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Test for SiriusxmHmiData class.
 */
@RunWith(MockitoJUnitRunner.class)
public class SiriusxmHmiDataTest {

    /**
     * Variable to SiriusxmHmiData mock object.
     */
    @InjectMocks
    private SiriusxmHmiData mSiriusxmHmiData;

    /**
     * List to store object of channel lists.
     */
    private List<ChannelInfo> mChannelInfoList = new ArrayList<>();

    /**
     * Variable to store object of ChannelInfo.
     */
    @Mock
    private ChannelInfo mChannelInfo;

    /**
     * Variable to store object of CategoryInfoList.
     */
    @Mock
    Map<String, List<CategoryInfo>> superCategory;

    /**
     * Variable to store object of NotificationList.
     */
    @Mock
    Map<String, Integer> mNotificationList = new HashMap<>();

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test setChannelList() to add ChannelInfo to the list.
     */
    @Test
    public void test_setChannelList(){
        mChannelInfoList.add(mChannelInfo);
        mSiriusxmHmiData.setChannelList(mChannelInfoList);
    }

    /**
     * @brief Method to test setChannelList() and verify whether the required channel is obtained.
     */
    @Test
    public void test_setChannelList_ForNotNull(){
        ChannelInfo channelInfo = new ChannelInfo(0, 20L, null, null, true);
        mChannelInfoList.add(channelInfo);
        mSiriusxmHmiData.setChannelList(mChannelInfoList);
        List<ChannelInfo> channelList=mSiriusxmHmiData.getChannelList();
        ChannelInfo channelInfo1=channelList.get(0);
        assertEquals(20,channelInfo1.getChannelNumber());
    }

    /**
     * @brief Method to test setChannelList() for Null value.
     */
    @Test
    public void test_setChannelLsit_ForNull(){
        ChannelInfo channelInfo=null;
        mChannelInfoList.add(channelInfo);
        mSiriusxmHmiData.setChannelList(mChannelInfoList);
        List<ChannelInfo> channelList=mSiriusxmHmiData.getChannelList();
        ChannelInfo channelInfo1=channelList.get(0);
        assertNull(channelInfo1);
    }

    /**
     * @brief Method to test getChannelList() to fetch the added channels list.
     */
    @Test
    public void test_getChannelList() throws IllegalAccessException, NoSuchFieldException {
        Field field = mSiriusxmHmiData.getClass()
                .getDeclaredField("mChannelInfoList");
        field.setAccessible(true);
        field.set(mSiriusxmHmiData, mChannelInfoList);
        mChannelInfoList.add(mChannelInfo);
        assertEquals(mChannelInfoList, mSiriusxmHmiData.getChannelList());
    }

    /**
     * @brief Method to test getChannelList() returns the desired channelInfo.
     */
    @Test
    public void test_getChannelList_ForNotNull() throws IllegalAccessException, NoSuchFieldException {
        Field field = mSiriusxmHmiData.getClass()
                .getDeclaredField("mChannelInfoList");
        field.setAccessible(true);
        field.set(mSiriusxmHmiData, mChannelInfoList);
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, "Sirius Hits1", null, true);
        mChannelInfoList.add(channelInfo);
        ChannelInfo channelInfo1=mChannelInfoList.get(0);
        assertEquals("Sirius Hits1", channelInfo1.getDisplayChannelName());
    }

    /**
     * @brief Method to test getChannelList() returns Null value.
     */
    @Test
    public void test_getChannelList_ForNull() throws IllegalAccessException, NoSuchFieldException {
        Field field = mSiriusxmHmiData.getClass()
                .getDeclaredField("mChannelInfoList");
        field.setAccessible(true);
        field.set(mSiriusxmHmiData, mChannelInfoList);
        ChannelInfo channelInfo = null;
        mChannelInfoList.add(channelInfo);
        ChannelInfo channelInfo1=mChannelInfoList.get(0);
        assertNull(channelInfo1);
    }

    /**
     * @brief Method to test setSuperCategoryInfoList().
     */
    @Test
    public void test_setSuperCategoryInfoList() {
        List<CategoryInfo> superCategoryInfoList = new ArrayList<>();
        CategoryInfo categoryInfo = new CategoryInfo("Sports");
        superCategoryInfoList.add(categoryInfo);
        mSiriusxmHmiData.setSuperCategoryInfoList(superCategoryInfoList);
        assertEquals(superCategoryInfoList, mSiriusxmHmiData.getSuperCategoryInfoList());
    }

    /**
     * @brief Method to test setSportsLiveCategoryInfoList().
     */
    @Test
    public void test_setSportsLiveCategoryInfoList() {
        List<MetadataInfo> sportsCategoryInfoList = new ArrayList<>();
        MetadataInfo metadataInfo = new MetadataInfo();
        sportsCategoryInfoList.add(metadataInfo);
        mSiriusxmHmiData.setSportsLiveCategoryInfoList(sportsCategoryInfoList);
        assertEquals(1, mSiriusxmHmiData.getSportsLiveCategoryInfoList());
    }

    /**
     * @brief Method to test setSportsLiveCategoryInfoList().
     */
    @Test
    public void test_clearSportsLiveCategoryInfoList() {
        SiriusxmHmiData  siriusxmHmiData = spy(SiriusxmHmiData.class);
        List<MetadataInfo> sportsCategoryInfoList = new ArrayList<>();
        MetadataInfo metadataInfo = new MetadataInfo();
        sportsCategoryInfoList.add(metadataInfo);
        siriusxmHmiData.setSportsLiveCategoryInfoList(sportsCategoryInfoList);
        siriusxmHmiData.clearSportsLiveCategoryInfoList();
        verify( siriusxmHmiData,atLeastOnce()).clearSportsLiveCategoryInfoList();
    }


    /**
     * @brief Method to test getCategoryList() for Null.
     */
    @Test
    public void test_getCategoryList_ForNull() {
        assertEquals(null, mSiriusxmHmiData.getCategoryList("Sports"));
    }

    /**
     * @brief Method to test setmChannelNumber().
     */
    @Test
    public void test_setmChannelNumber() {
        mSiriusxmHmiData.setChannelNumber(20L);
        assertEquals(20L, mSiriusxmHmiData.getChannelNumber());
    }

    /**
     * @brief Method to test setArtistSongNotificationStatus().
     */
    @Test
    public void test_setArtistSongNotificationStatus() {
        mSiriusxmHmiData.setArtistSongNotificationStatus(true);
        assertEquals(true, mSiriusxmHmiData
                .getArtistSongNotificationStatus());
    }

    /**
     * @brief Method to test setTuneStartStatus() for valid.
     */
    @Test
    public void test_setTuneStartStatus_ForValid() {
        mSiriusxmHmiData.setTuneStartStatus(true);
        assertEquals(true, mSiriusxmHmiData.getTuneStartStatus());
    }

    /**
     * @brief Method to test setTuneStartStatus() for false.
     */
    @Test
    public void test_setTuneStartStatus_ForFalse() {
        mSiriusxmHmiData.setTuneStartStatus(false);
        assertEquals(false, mSiriusxmHmiData.getTuneStartStatus());
    }

    /**
     * @brief Method to test setBlockExplicitStatus() for true.
     */
    @Test
    public void test_setBlockExplicitStatus_ForValid() {
        mSiriusxmHmiData.setBlockExplicitStatus(true);
        assertEquals(true, mSiriusxmHmiData.getBlockExplicitStatus());
    }

    /**
     * @brief Method to test setBlockExplicitStatus() for false.
     */
    @Test
    public void test_setBlockExplicitStatus_ForFalse() {
        mSiriusxmHmiData.setBlockExplicitStatus(false);
        assertEquals(false, mSiriusxmHmiData.getBlockExplicitStatus());
    }

    /**
     * @brief Method to test getSportsNotificationStatus() for true.
     */
    @Test
    public void test_getSportsNotificationStatus_ForValid() {
        mSiriusxmHmiData.setSportsNotificationStatus(true);
        assertEquals(true, mSiriusxmHmiData.getSportsNotificationStatus());
    }

    /**
     * @brief Method to test getSportsNotificationStatus() for false.
     */
    @Test
    public void test_getSportsNotificationStatus_ForFalse() {
        mSiriusxmHmiData.setSportsNotificationStatus(false);
        assertEquals(false, mSiriusxmHmiData.getSportsNotificationStatus());
    }

    /**
     * @brief Method to test getSportsNotificationStatus() for true.
     */
    @Test
    public void test_getPopupModalType_ForValid() {
        mSiriusxmHmiData.setPopupModalType(1);
        assertEquals(1, mSiriusxmHmiData.getPopupModalType());
    }

    /**
     * @brief Method to test getSportsNotificationStatus() for false.
     */
    @Test
    public void test_getPopupModalType_ForFalse() {
        mSiriusxmHmiData.setPopupModalType(1);
        assertEquals(1, mSiriusxmHmiData.getPopupModalType());
    }

    /**
     * @brief Method to test getPlaybackPressed() for true.
     */
    @Test
    public void test_getPlaybackPressed_ForValid() {
        mSiriusxmHmiData.setPlaybackPressed(true);
        assertEquals(true, mSiriusxmHmiData.getPlaybackPressed());
    }

    /**
     * @brief Method to test getPlaybackPressed() for false.
     */
    @Test
    public void test_getPlaybackPressed_ForFalse() {
        mSiriusxmHmiData.setPlaybackPressed(true);
        assertEquals(true, mSiriusxmHmiData.getPlaybackPressed());
    }

    /**
     * @brief Method to test getAllNotificationStatus() for true.
     */
    @Test
    public void test_getAllNotificationStatus_ForValid() {
        mSiriusxmHmiData.setAllNotificationStatus(true);
        assertEquals(true, mSiriusxmHmiData.getAllNotificationStatus());
    }

    /**
     * @brief Method to test getAllNotificationStatus() for false.
     */
    @Test
    public void test_getAllNotificationStatus_ForFalse() {
        mSiriusxmHmiData.setAllNotificationStatus(true);
        assertEquals(true, mSiriusxmHmiData.getAllNotificationStatus());
    }

    /**
     * @brief Method to test getParkingStatus() for true.
     */
    @Test
    public void test_getParkingStatus_ForValid() {
        mSiriusxmHmiData.setParkingStatus(1,0);
        assertEquals(0, mSiriusxmHmiData.getParkingStatus());
    }

    /**
     * @brief Method to test getChannelNumber() for true.
     */
    @Test
    public void test_getChannelNumber() {
        mSiriusxmHmiData.setChannelNumber(1);
        assertEquals(1, mSiriusxmHmiData.getChannelNumber());
    }

    /**
     * @brief Method to test getChannelNumber() for true.
     */
    @Test
    public void test_getCurrentChannelIndex() {
        mSiriusxmHmiData.setCurrentChannelIndex(1);
        assertEquals(1, mSiriusxmHmiData.getCurrentChannelIndex());
    }

    /**
     * @brief Method to test getSubscriptionStatus() for true.
     */
    @Test
    public void test_getSubscriptionStatus() {
        mSiriusxmHmiData.setSubscriptionStatus(1);
        assertEquals(1, mSiriusxmHmiData.getSubscriptionStatus());
    }

    /**
     * @brief Method to test setServiceState() for true.
     */
    @Test
    public void test_setServiceState() {
        mSiriusxmHmiData.setServiceState(1);
        assertEquals(1, mSiriusxmHmiData.getServiceState());
    }

    /**
     * @brief Method to test getCurrentSportsAlertListSize() for true.
     */
    @Test
    public void test_getCurrentSportsAlertListSize() {
        mSiriusxmHmiData.setCurrentSportsAlertListSize(10);
        assertEquals(10, mSiriusxmHmiData.getCurrentSportsAlertListSize());
    }

    /**
     * @brief Method to test getAudioState() for true.
     */
    @Test
    public void test_getAudioState() {
        mSiriusxmHmiData.setAudioState(true);
        assertEquals(true, mSiriusxmHmiData.getAudioState());
    }

    /**
     * @brief Method to test getAntennaState() for true.
     */
    @Test
    public void test_getAntennaState() {
        mSiriusxmHmiData.setAntennaState(true);
        assertEquals(true, mSiriusxmHmiData.getAntennaState());
    }

    /**
     * @brief Method to test getPresetFallbackStatus() for true.
     */
    @Test
    public void test_getPresetFallbackStatus() {
        mSiriusxmHmiData.setPresetFallbackStatus(true);
        assertEquals(true, mSiriusxmHmiData.getPresetFallbackStatus());
    }

    /**
     * @brief Method to test getAwayTeamChannel() for true.
     */
    @Test
    public void test_getAwayTeamChannel() {
        mSiriusxmHmiData.setAwayTeamChannel(10L);
        assertEquals(10L, mSiriusxmHmiData.getAwayTeamChannel());
    }

    /**
     * @brief Method to test getHomeTeamChannel() for true.
     */
    @Test
    public void test_getHomeTeamChannel() {
        mSiriusxmHmiData.setHomeTeamChannel(10L);
        assertEquals(10L, mSiriusxmHmiData.getHomeTeamChannel());
    }

    /**
     * @brief Method to test getNoDataModalStatus() for true.
     */
    @Test
    public void test_getNoDataModalStatus() {
        mSiriusxmHmiData.setNoDataModalStatus(true);
        assertEquals(true, mSiriusxmHmiData.getNoDataModalStatus());
    }

    /**
     * @brief Method to test setVisitorLogoUri() for true.
     */
    @Test
    public void test_setVisitorLogoUri() {
        mSiriusxmHmiData.setVisitorLogoUri("");
        assertEquals("", mSiriusxmHmiData.getVisitorLogoUri());
    }

    /**
     * @brief Method to test getBlockExplicitPopupStatus() for true.
     */
    @Test
    public void test_getBlockExplicitPopupStatus() {
        mSiriusxmHmiData.setBlockExplicitPopupStatus(true);
        assertEquals(true, mSiriusxmHmiData.getBlockExplicitPopupStatus());
    }

    /**
     * @brief Method to test getUpsellPopupStatus() for true.
     */
    @Test
    public void test_getUpsellPopupStatus() {
        mSiriusxmHmiData.setUpsellPopupStatus(true);
        assertEquals(true, mSiriusxmHmiData.getUpsellPopupStatus());
    }

    /**
     * @brief Method to test getSubscriptionPopupStatus() for true.
     */
    @Test
    public void test_getSubscriptionPopupStatus() {
        mSiriusxmHmiData.setSubscriptionPopupStatus(true);
        assertEquals(true, mSiriusxmHmiData.getSubscriptionPopupStatus());
    }

    /**
     * @brief Method to test getSubscriptionPopupStatus() for true.
     */
    @Test
    public void test_setSirirusxmPresence() {
        mSiriusxmHmiData.setSirirusxmPresence(true);
        assertEquals(true, mSiriusxmHmiData.getSirirusxmPresence());
    }

    /**
     * @brief Method to test  setIsChannelUpdated() for true.
     */
    @Test
    public void test_setIsChannelUpdated() {
        mSiriusxmHmiData.setIsChannelUpdated(true);
        assertEquals(true, mSiriusxmHmiData.getIsChannelUpdated());
    }

    /**
     * @brief Method to test getSignalState() for true.
     */
    @Test
    public void test_getSignalState_ForValid() {
        mSiriusxmHmiData.setSignalState(true);
        assertEquals(true, mSiriusxmHmiData.getSignalState());
    }

    /**
     * @brief Method to setManageNotificationPopupStatus() for true.
     */
    @Test
    public void test_setManageNotificationPopupStatus_ForValid() {
        mSiriusxmHmiData.setManageNotificationPopupStatus(true);
        assertEquals(true, mSiriusxmHmiData.getManageNotificationPopupStatus());
    }

    /**
     * @brief Method to setManageNotificationPopupStatus() for false.
     */
    @Test
    public void test_setManageNotificationPopupStatus_ForFalse() {
        mSiriusxmHmiData.setManageNotificationPopupStatus(false);
        assertEquals(false, mSiriusxmHmiData.getManageNotificationPopupStatus());
    }

    /**
     * @brief Method to test setSuperCategoryName() for Sports.
     */
    @Test
    public void test_setSuperCategoryName_ForSports() {
        mSiriusxmHmiData.setSuperCategoryName("Sports");
        assertEquals("Sports", mSiriusxmHmiData.getSuperCategoryName());
    }

    /**
     *@brief Method to test setSuperCategoryName for null.
     */
    @Test
    public void test_setSuperCategoryName_ForNull() {
        mSiriusxmHmiData.setSuperCategoryName(null);
        assertEquals(null, mSiriusxmHmiData.getSuperCategoryName());
    }

    /**
     *@brief Method to test getIsLiveSportsAvailable.
     */
    @Test
    public void test_getIsLiveSportsAvailable() {
        mSiriusxmHmiData.getIsLiveSportsAvailable();
    }

    /**
     *@brief Method to test setIsLiveSportsAvailable.
     */
    @Test
    public void test_setIsLiveSportsAvailable() {
        mSiriusxmHmiData.setIsLiveSportsAvailable(true);
    }

    /**
     *@brief Method to test setFilteredChannelList.
     */
    @Test
    public void test_setFilteredChannelList() {
        mSiriusxmHmiData.setFilteredChannelList(mChannelInfoList);
    }

    /**
     *@brief Method to test setCategoryList.
     */
    @Test
    public void test_setCategoryList() {
        mSiriusxmHmiData.setCategoryList(superCategory);
    }

    /**
     *@brief Method to test getCategoryHashMap.
     */
    @Test
    public void test_getCategoryHashMap() {
        mSiriusxmHmiData.getCategoryHashMap();
    }

    /**
     *@brief Method to test getRecyclerState.
     */
    @Test
    public void test_getRecyclerState() {
        mSiriusxmHmiData.getRecyclerState("type");
    }

    /**
     *@brief Method to test setRecyclerState.
     */
    @Test
    public void test_setRecyclerState() {
        Parcelable state = mock(Parcelable.class);
        mSiriusxmHmiData.setRecyclerState("type",state);
    }

    /**
     *@brief Method to test getHomeLogoUri.
     */
    @Test
    public void test_getHomeLogoUri() {
        mSiriusxmHmiData.getHomeLogoUri();
    }

    /**
     *@brief Method to test setHomeLogoUri.
     */
    @Test
    public void test_setHomeLogoUri() {
        mSiriusxmHmiData.setHomeLogoUri("homeLogoUri");
    }

    /**
     *@brief Method to test getNotificationId.
     */
    @Test
    public void test_getNotificationId() {
        when(mNotificationList.getOrDefault("guId", SiriusxmConstants.INVALID_VALUE)).thenReturn(1);
        mSiriusxmHmiData.getNotificationId("guId");
    }

    /**
     *@brief Method to test getAllNotificationIdList.
     */
    @Test
    public void test_getAllNotificationIdList() {
        mSiriusxmHmiData.getAllNotificationIdList();
    }

    /**
     *@brief Method to test addNotificationListItem.
     */
    @Test
    public void test_addNotificationListItem() {
        mSiriusxmHmiData.addNotificationListItem("guId",1);
    }

    /**
     *@brief Method to test removeNotificationItem.
     */
    @Test
    public void test_removeNotificationItem() {
        mSiriusxmHmiData.removeNotificationItem("guId");
    }

    /**
     *@brief Method to test removeAllNotification.
     */
    @Test
    public void test_removeAllNotification() {
        mSiriusxmHmiData.removeAllNotification();
    }

    /**
     *@brief Method to test setPreviousMediaSource.
     */
    @Test
    public void test_setPreviousMediaSource() {
        mSiriusxmHmiData.setPreviousMediaSource(1);
    }

    /**
     *@brief Method to test clearBrowseHmiData.
     */
    @Test
    public void test_clearBrowseHmiData() {
        mSiriusxmHmiData.clearBrowseHmiData();
    }

}
