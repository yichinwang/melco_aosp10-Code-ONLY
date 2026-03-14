/**
 * @file        IPodProjectionListenerTest.java
 * @brief       This file contains implementation of IpodProjectionListener class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Gokul
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.projection;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.apache.tools.ant.taskdefs.Length;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.annotation.Config;

import static org.mockito.Mockito.mock;

/**
 * @brief This class contains Test cases for all methods of  IpodProjectionListener class
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, ProjectionManager.class})
@Config(manifest = Config.NONE)
public class IPodProjectionListenerTest {

    /**
     * Member variable for keeping the instance of ProjectionManager.
     */
    @Mock
    private ProjectionManager mProjectionManager;

    /**
     * Member variable for keeping the instance of IpodProjectionListener.
     */
    private IpodProjectionListener mIpodProjectionListener;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        mIpodProjectionListener = new IpodProjectionListener(mProjectionManager);
    }

    /**
     * @brief Method to test notifyCurrentTrackListItems.
     */
    @Test
    public void test_notifyCurrentTrackListItems() throws RemoteException {
        BrowseList browseList = mock(BrowseList.class);
        mIpodProjectionListener.notifyCurrentTrackListItems(browseList);
    }

    /**
     * @brief Method to test notifyCurrentPlayListChanged.
     */
    @Test
    public void test_notifyCurrentPlayListChanged() throws RemoteException {
        mIpodProjectionListener.notifyCurrentPlayListChanged();
    }

    /**
     * @brief Method to test notifyCurrentPlayListChanged.
     */
    @Test
    public void test_notifyonGettingListSuccess() throws RemoteException {
        BrowseList browseList = mock(BrowseList.class);
        mIpodProjectionListener.notifyonGettingListSuccess(browseList);
    }

    /**
     * @brief Method to test notifyCurrentPlayListChanged.
     */
    @Test
    public void test_notifyIndexingStatus() throws RemoteException {
        MediaIndexingStatus status = mock(MediaIndexingStatus.class);
        mIpodProjectionListener.notifyIndexingStatus(status);
    }

    /**
     * @brief Method to test notifyMetadataChange.
     */
    @Test
    public void test_notifyMetadataChange() throws RemoteException {
        MediaMetaData metaData = mock(MediaMetaData.class);
        Whitebox.setInternalState(mIpodProjectionListener, "mProjectionManager", mProjectionManager);
        mIpodProjectionListener.notifyMetadataChange(metaData);
        Whitebox.setInternalState(mIpodProjectionListener, "mProjectionManager", (Object[]) null);
        mIpodProjectionListener.notifyMetadataChange(metaData);
    }

    /**
     * @brief Method to test notifyCurrentTrackListItems.
     */
    @Test
    public void test_notifyCurrentTrackListItems_null() throws RemoteException {
        mIpodProjectionListener = new IpodProjectionListener(null);
        BrowseList browseList = mock(BrowseList.class);
        mIpodProjectionListener.notifyCurrentTrackListItems(browseList);
    }

    /**
     * @brief Method to test notifyCurrentPlayListChanged.
     */
    @Test
    public void test_notifyCurrentPlayListChanged_null() throws RemoteException {
        mIpodProjectionListener = new IpodProjectionListener(null);
        mIpodProjectionListener.notifyCurrentPlayListChanged();
    }

    /**
     * @brief Method to test notifyCurrentTrackListItems.
     */
    @Test
    public void test_notifyonGettingListSuccess_null() throws RemoteException {
        mIpodProjectionListener = new IpodProjectionListener(null);
        BrowseList browseList = mock(BrowseList.class);
        mIpodProjectionListener.notifyonGettingListSuccess(browseList);
    }

    /**
     * @brief Method to test notifyCurrentPlayListChanged.
     */
    @Test
    public void test_notifyIndexingStatus_null() throws RemoteException {
        mIpodProjectionListener = new IpodProjectionListener(null);
        MediaIndexingStatus status = mock(MediaIndexingStatus.class);
        mIpodProjectionListener.notifyIndexingStatus(status);
    }
}
