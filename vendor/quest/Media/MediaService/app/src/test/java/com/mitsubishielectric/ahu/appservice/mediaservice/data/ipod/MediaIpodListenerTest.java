/**
 * @file        MediaIpodListenerTest.java
 * @brief       This file contains the Junit test cases for MediaIpodListener class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.ipod;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Matchers.intThat;
import static org.mockito.Mockito.mock;

/** 
 * @brief Class contains the JUnit test cases for MediaIpodListener class.
 * All the test cases for methods in the MediaIpodListener is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class MediaIpodListenerTest {

    /**
     * Variable store mock object of  MtpManager
     */
    @InjectMocks
    private MediaIpodListener mMediaIpodListener;

    /**
     * Member variable for keeping the instance of IpodManager.
     */
    @Mock
    private IpodManager mIpodManager;

    /**
     * instance of MediaIpodDevice.
     */
    @Mock
    private MediaIpodDevice mMediaIpodDevice;

    /**
     * instance of Object.
     */
    Object mPrivateField;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        Field mIipodServiceListener = mMediaIpodListener.getClass().getDeclaredField("mIipodServiceListener");
        mIipodServiceListener.setAccessible(true);
        mPrivateField = mIipodServiceListener.get(mMediaIpodListener);
    }

    /**
     * @brief Test case for notifyConnectionStatus method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyConnectionStatus() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyConnectionStatus", MediaIpodDevice.class);
        notifyConnectionStatus.setAccessible(true);
        notifyConnectionStatus.invoke(mPrivateField, mMediaIpodDevice);
    }

    /**
     * @brief Test case for notifyPlayStatus method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyPlayStatus() throws Exception {
        Method notifyPlayStatus = mPrivateField.getClass().getDeclaredMethod(
                "notifyPlayStatus", int.class, int.class);
        notifyPlayStatus.setAccessible(true);
        notifyPlayStatus.invoke(mPrivateField, 1, 1);
    }

    /**
     * @brief Test case for notifyRepeatStatus method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyRepeatStatus() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyRepeatStatus", int.class);
        notifyConnectionStatus.setAccessible(true);
        notifyConnectionStatus.invoke(mPrivateField, 1);
    }

    /**
     * @brief Test case for notifyOnTrackMsOffsetChanged method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyOnTrackMsOffsetChanged() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyOnTrackMsOffsetChanged", int.class, int.class);
        notifyConnectionStatus.setAccessible(true);
        notifyConnectionStatus.invoke(mPrivateField, 1, 2);
    }

    /**
     * @brief Test case for notifyTrackChange method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyTrackChange() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyTrackChange", TrackInfo.class);
        notifyConnectionStatus.setAccessible(true);
        TrackInfo trackInfo = mock(TrackInfo.class);
        notifyConnectionStatus.invoke(mPrivateField, trackInfo);
    }

    /**
     * @brief Test case for notifyShuffleStatus method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyShuffleStatus() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyShuffleStatus", int.class);
        notifyConnectionStatus.setAccessible(true);
        notifyConnectionStatus.invoke(mPrivateField, 1);
    }

    /**
     * @brief Test case for notifyError method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyError() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyError", int.class);
        notifyConnectionStatus.setAccessible(true);
        notifyConnectionStatus.invoke(mPrivateField, 1);
    }

    /**
     * @brief Test case for notifyA2dpConnectionStatus method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyA2dpConnectionStatus() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyA2dpConnectionStatus", int.class, int.class);
        notifyConnectionStatus.setAccessible(true);
        notifyConnectionStatus.invoke(mPrivateField, 1, 2);
    }

    /**
     * @brief Test case for notifyArtWorkChange method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyArtWorkChange() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyArtWorkChange", String.class);
        notifyConnectionStatus.setAccessible(true);
        notifyConnectionStatus.invoke(mPrivateField, "coverPath");
    }

    /**
     * @brief Test case for notifyIpodInitSuccess method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyIpodInitSuccess() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyIpodInitSuccess");
        notifyConnectionStatus.setAccessible(true);
        notifyConnectionStatus.invoke(mPrivateField);
    }

    /**
     * @brief Test case for notifyOnGettingListSuccess method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyOnGettingListSuccess() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyOnGettingListSuccess", BrowseList.class);
        notifyConnectionStatus.setAccessible(true);
        BrowseList browseList = mock(BrowseList.class);
        notifyConnectionStatus.invoke(mPrivateField, browseList);
    }

    /**
     * @brief Test case for notifyCurrentTrackListItems method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyCurrentTrackListItems() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyCurrentTrackListItems", BrowseList.class);
        notifyConnectionStatus.setAccessible(true);
        BrowseList browseList = mock(BrowseList.class);
        notifyConnectionStatus.invoke(mPrivateField, browseList);
    }

    /**
     * @brief Test case for notifyOnGettingSearchListSuccess method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyOnGettingSearchListSuccess() throws Exception {
        Method notifyConnectionStatus = mPrivateField.getClass().getDeclaredMethod("notifyOnGettingSearchListSuccess", BrowseList.class);
        notifyConnectionStatus.setAccessible(true);
        BrowseList browseList = mock(BrowseList.class);
        notifyConnectionStatus.invoke(mPrivateField, browseList);
    }

    /**
     * @brief Test case for notifyIndexingStatus method in IipodServiceListener object
     */
    @Test
    public void test_mIipodServiceListener_notifyIndexingStatus() throws Exception {
        Method notifyIndexingStatus = mPrivateField.getClass().getDeclaredMethod("notifyIndexingStatus",
                MediaIndexingStatus.class);
        notifyIndexingStatus.setAccessible(true);
        MediaIndexingStatus mediaIndexingStatus = mock(MediaIndexingStatus.class);
        notifyIndexingStatus.invoke(mPrivateField, mediaIndexingStatus);
    }

    /**
     * @brief Method to test getIipodServiceListener method.
     */
    @Test
    public void test_getIipodServiceListener() {
        mMediaIpodListener.getIipodServiceListener();
    }
}