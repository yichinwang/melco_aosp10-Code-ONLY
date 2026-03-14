/**
 * @file      MtpBrowseServiceCallbackTest.java
 * @brief     This file contains the Junit test cases for MtpBrowseServiceCallback class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient;

import android.os.Bundle;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaDescriptionCompat;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mtpservice.IMtpServiceNotification;
import com.mitsubishielectric.ahu.appservice.mtpservice.MtpServiceNotification;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;


/**
 * @brief Class contains the JUnit test cases for MtpBrowseServiceCallback class.
 *        All the test cases for methods in the MtpBrowseServiceCallback is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, MtpServiceClient.class, MediaDescriptionCompat.class})
public class MtpBrowseServiceCallbackTest {

    /**
     * Member variable for keeping the instance of MtpBrowseServiceCallback
     */
    private MtpBrowseServiceCallback mMtpBrowseServiceCallback;

    /**
     * Member variable for keeping the mock object of MediaBrowserCompat MediaItem list.
     */
    private List<MediaBrowserCompat.MediaItem> mChildren;

    /**
     * Member variable for keeping the mock object of MediaBrowserCompat.MediaItem.
     */
    private MediaBrowserCompat.MediaItem mMediaItem;

    /**
     * Member variable for keeping the mock object of BrowseList.
     */

    BrowseList mBrowseList;

    /**
     * Member variable for keeping the mock object of BrowseContext.
     */
    @Mock
    BrowseContext mBrowseContext;


    /**
     * Member variable for keeping the mock object of collection of  MediaBrowserCompat.MediaItem.
     */
    List<MediaBrowserCompat.MediaItem> mtpSongList=null;
    /**
     * Member variable for keeping the mock object of MtpServiceNotification.
     */
    @Mock
    private MtpServiceNotification mtpServiceNotification;

    /**
     * Member variable for keeping the mock object of MtpServiceClient.
     */
    private MtpServiceClient mMtpServiceClient;

    @Mock
    Bundle options;
    private LogUtility logUtility;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        PowerMockito.mockStatic(MtpServiceClient.class);

        MockitoAnnotations.initMocks(this);
        mMtpServiceClient = mock(MtpServiceClient.class);
        PowerMockito.when(MtpServiceClient.getInstance())
                .thenReturn(mMtpServiceClient);
        mMtpServiceClient = MtpServiceClient.getInstance();
        mtpSongList = new ArrayList<>();
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        mtpSongList.add(mediaItem);
        MediaDescriptionCompat mediaDescriptionCompat = mock(MediaDescriptionCompat.class);
        when(mediaItem.getDescription()).thenReturn(mediaDescriptionCompat);
        when(mediaDescriptionCompat.getTitle()).thenReturn("sss");


        List<PortDeviceDetailsOfMtp> mPortDeviceDetails = new ArrayList<>();
        PortDeviceDetailsOfMtp portDeviceDetailsOfMtp = mock(PortDeviceDetailsOfMtp.class);
        when(portDeviceDetailsOfMtp.getSourceType()).thenReturn(1);
        when(portDeviceDetailsOfMtp.getDeviceId()).thenReturn("AA:FF:CC:11");
        when(portDeviceDetailsOfMtp.getPortNumber()).thenReturn("1");
        when(portDeviceDetailsOfMtp.isScanCompleted()).thenReturn(true);
        mPortDeviceDetails.add(portDeviceDetailsOfMtp);
        mMtpBrowseServiceCallback = new MtpBrowseServiceCallback();
        Whitebox.setInternalState(mMtpBrowseServiceCallback, "mMtpServiceClient", mMtpServiceClient);
        when(mMtpServiceClient.getPortDeviceDetils()).thenReturn(mPortDeviceDetails);

        when(mMtpServiceClient.isSubscribedSongsToStartPlayback()).thenReturn(true);
        when(mMtpServiceClient.isBrowseForCategoriesStarted()).thenReturn(true);
        when(mMtpServiceClient.isMtpPlaybackStopped()).thenReturn(true);
        when(mMtpServiceClient.isMtpPlaybackStopped()).thenReturn(true);
    }

    /**
     * @brief Method to test onChildrenLoaded.
     */
    @Test
    public void test_onChildrenLoaded() {
        when(mMtpServiceClient.isSubscribedRootToSendPlayDeviceCustomAction()).thenReturn(true);
        when(mMtpServiceClient.getMtpSourceType()).thenReturn(1);
        when(mMtpServiceClient.isSubscribedFromClientSide()).thenReturn(true);

        mMtpBrowseServiceCallback.onChildrenLoaded("__ROOT__",mtpSongList,options);

        mMtpBrowseServiceCallback.onChildrenLoaded("AA:FF:CC:11",mtpSongList,options);

        mMtpBrowseServiceCallback.onChildrenLoaded("__SONGS__",mtpSongList,options);

        when(mMtpServiceClient.getActiveBrowseContext()).thenReturn(mBrowseContext);
        when(mBrowseContext.getListType()).thenReturn(3);
        List<PortDeviceDetailsOfMtp> portDetails = new ArrayList<>();
        PortDeviceDetailsOfMtp detailsOfMtp1 = new PortDeviceDetailsOfMtp();
        detailsOfMtp1.setPortNumber("1");
        detailsOfMtp1.setSourceType(1);
        PortDeviceDetailsOfMtp detailsOfMtp2 = new PortDeviceDetailsOfMtp();
        detailsOfMtp2.setPortNumber("1");
        detailsOfMtp2.setSourceType(1);
        detailsOfMtp1.setDeviceId("1");
        detailsOfMtp2.setDeviceId("1");
        portDetails.add(detailsOfMtp1);
        portDetails.add(detailsOfMtp2);

        when(mMtpServiceClient.getPortDeviceDetils()).thenReturn(portDetails);
        when(mMtpServiceClient.getMtpPortId()).thenReturn("1");
        when(mMtpServiceClient.getMtpSourceType()).thenReturn(1);

        mMtpBrowseServiceCallback.onChildrenLoaded("__ID_1",mtpSongList,options);
        mMtpBrowseServiceCallback.onChildrenLoaded("__ID_",mtpSongList,options);
        when(mMtpServiceClient.isSubscribedSongsToStartPlayback()).thenReturn(true);
        mMtpBrowseServiceCallback.onChildrenLoaded("__SONGS__",mtpSongList,options);
        mMtpBrowseServiceCallback.onChildrenLoaded("1",mtpSongList,options);


    }

    /**
     * @brief Method to test onError
     */
    @Test
    public void test_initMtpServiceNotification() {
        IMtpServiceNotification iMtpServiceNotification = mock(IMtpServiceNotification.class);
        mMtpBrowseServiceCallback.initMtpServiceNotification(iMtpServiceNotification);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMtpBrowseServiceCallback = null;
    }

    /**
     * @brief Method to test onError
     */
    @Test
    public void test_onError() {
        mMtpBrowseServiceCallback.onError("",new Bundle());
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable : name of the declared variable
     * @return Field : object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mMtpBrowseServiceCallback.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}