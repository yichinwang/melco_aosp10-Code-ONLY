/**
 * @file        MtpListenerTest.java
 * @brief       This file contains the Junit test cases for MtpListener class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.mtp;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;

/**
 * @brief Class contains the JUnit test cases for MtpListener class.
 * All the test cases for methods in the MtpListener is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class MtpListenerTest {

    /**
     * Variable store mock object of  MtpListener
     */
    private MtpListener mMtpListener;

    /**
     * Variable store mock object of IMtpServiceListener
     */
    @Mock
    private IMtpServiceListener mIMtpServiceListener;

    /**
     * Variable store mock object of MtpManager
     */
    @Mock
    MtpManager mMtpManager;

    /**
     * Variable store for object.
     */
    Object object;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMtpListener = new MtpListener(mMtpManager);
        Field mIMtpServiceListener = mMtpListener.getClass().getDeclaredField("mIMtpServiceListener");
        mIMtpServiceListener.setAccessible(true);
        object = mIMtpServiceListener.get(mMtpListener);
    }

    /**
     * @brief Method to test getMtpServiceListener.
     */
    @Test
    public void test_getMtpServiceListener() throws Exception {
        Assert.assertNotNull(mMtpListener.getMtpServiceListener());
    }

    /**
     * @brief Method to test notifySeekChange.
     */
    @Test
    public void test_notifySeekChange() throws Exception {
        Method privateMethod = object.getClass().getDeclaredMethod("notifySeekChange", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, 1, 2);
    }

    /**
     * @brief Method to test notifyPlayStatus.
     */
    @Test
    public void test_notifyPlayStatus() throws Exception {
        Method privateMethod = object.getClass().getDeclaredMethod("notifyPlayStatus", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, 1);
    }

    /**
     * @brief Method to test notifyError.
     */
    @Test
    public void test_notifyError() throws Exception {
        Method privateMethod = object.getClass().getDeclaredMethod("notifyError", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, 1);
    }

    /**
     * @brief Method to test notifyShuffleStatus.
     */
    @Test
    public void test_notifyShuffleStatus() throws Exception {
        Method privateMethod = object.getClass().getDeclaredMethod("notifyShuffleStatus", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, 1);
    }

    /**
     * @brief Method to test notifyRepeatStatus.
     */
    @Test
    public void test_notifyRepeatStatus() throws Exception {
        Method privateMethod = object.getClass().getDeclaredMethod("notifyRepeatStatus", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, 1);
    }

    /**
     * @brief Method to test notifyIndexingStatus.
     */
    @Test
    public void test_notifyIndexingStatus() throws Exception {
        MediaIndexingStatus mediaIndexingStatus = mock(MediaIndexingStatus.class);
        Method privateMethod = object.getClass().getDeclaredMethod("notifyIndexingStatus", MediaIndexingStatus.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, mediaIndexingStatus);
    }

    /**
     * @brief Method to test notifyTrackChange.
     */
    @Test
    public void test_notifyTrackChange() throws Exception {
        TrackInfo trackInfo = mock(TrackInfo.class);
        Method privateMethod = object.getClass().getDeclaredMethod("notifyTrackChange", TrackInfo.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, trackInfo);
    }

    /**
     * @brief Method to test notifyCategoryListItems.
     */
    @Test
    public void test_notifyCategoryListItems() throws Exception {
        BrowseList browseList = mock(BrowseList.class);
        Method privateMethod = object.getClass().getDeclaredMethod("notifyCategoryListItems", BrowseList.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, browseList);
    }

    /**
     * @brief Method to test notifyFolderListItems.
     */
    @Test
    public void test_notifyFolderListItems() throws Exception {
        BrowseList browseList = mock(BrowseList.class);
        Method privateMethod = object.getClass().getDeclaredMethod("notifyFolderListItems", BrowseList.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, browseList);
    }

    /**
     * @brief Method to test notifyMtpDeviceConnection.
     */
    @Test
    public void test_notifyMtpDeviceConnection() throws Exception {
        DeviceConnectionInfo deviceConnectionInfo = mock(DeviceConnectionInfo.class);
        Method privateMethod = object.getClass().getDeclaredMethod("notifyMtpDeviceConnection", DeviceConnectionInfo.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, deviceConnectionInfo);
    }

    /**
     * @brief Method to test notifyBrowseCategoryListSize.
     */
    @Test
    public void test_notifyBrowseCategoryListSize() throws Exception {
        Method privateMethod = object.getClass().getDeclaredMethod("notifyBrowseCategoryListSize", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, 1);
    }

    /**
     * @brief Method to test notifyCurrentTrackListItems.
     */
    @Test
    public void test_notifyCurrentTrackListItems() throws Exception {
        BrowseList browseList = mock(BrowseList.class);
        Method privateMethod = object.getClass().getDeclaredMethod("notifyCurrentTrackListItems", BrowseList.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, browseList);
    }

    /**
     * @brief Method to test notifyAvailSearchCandicates.
     */
    @Test
    public void test_notifyAvailSearchCandicates() throws Exception {
        Method privateMethod = object.getClass().getDeclaredMethod("notifyAvailSearchCandicates", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(object, "SampleText");
    }

    /**
     * @brief Method to test notifyDbError.
     */
    @Test
    public void test_notifyDbError() throws Exception {
        Method privateMethod = object.getClass().getDeclaredMethod("notifyDbError");
        privateMethod.setAccessible(true);
        privateMethod.invoke(object);
    }

    @Test
    public void test_notifyCurrentPlayListChanged() throws Exception {
        Method privateMethod = object.getClass().getDeclaredMethod("notifyCurrentPlayListChanged");
        privateMethod.setAccessible(true);
        privateMethod.invoke(object);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMtpListener = null;
    }
}