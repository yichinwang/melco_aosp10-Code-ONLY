/**
 * @file       ServiceEventListenerAutoTest.java
 * @brief      This file contains test implementation of ServiceEventListener class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.ProjectionDeviceInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest.getFieldFromObject;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Test for ServiceEventListener class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class ServiceEventListenerAutoTest{
    /**
    * Variable to store mock object of ServiceEventHandler
    */
    @Mock
    ServiceEventHandler mServiceEventHandler;
    /**
    * Variable to store mock object of IMediaListener
    */

    IMediaListener mMediaServiceListener;
    /**
     * Mock variable to store the object of TrackInfo
     **/
    @Mock
    private TrackInfo mTrackInfo;
    /**
     * Mock variable to store the object of DeviceConnectionInfo
     **/
    @Mock
    private DeviceConnectionInfo mDeviceConnectionInfo;
    /**
     * Mock variable to store the object of MediaIndexingStatus
     **/
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;
    /**
     * Mock variable to store the object of BrowseList
     **/
    @Mock
    private BrowseList mBrowseList;

    /**
     * Mock variable to store the object of MediaHmiData
     **/
    @Mock
    private MediaHmiData mMediaHmiData;

    /**
    * Variable to store mock object of ServiceEventListener
    */
    ServiceEventListener mServiceEventListener;
    /**
     * Mock variable to store the object of SourceStateInfo
     **/
    @Mock
    private SourceStateInfo mSourceStateInfo;
    private LogUtility logUtility;


    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);

        mServiceEventListener = new ServiceEventListener(mServiceEventHandler, mMediaHmiData);

        mMediaServiceListener = (IMediaListener) getFieldFromObject(mServiceEventListener, "mMediaServiceListener");
    }


    /**
    * @breif Method to test notifyCurrentTrackListItems.
    */
    @Test
    public void testNotifyCurrentTrackListItems() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyCurrentTrackListItems(mBrowseList);
    }

    /**
    * @breif Method to test notifyBrowseCategoryListSize.
    */
    @Test
    public void testNotifyBrowseCategoryListSize() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyBrowseCategoryListSize(
                Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
    * @breif Method to test notifyMuteState.
    */
    @Test
    public void testNotifyMuteState() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyMuteState(Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
    * @breif Method to test notifyCameraStatus.
    */
    @Test
    public void testNotifyCameraStatus() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyCameraStatus(Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
    * @breif Method to test notifyVolumeChange.
    */
    @Test
    public void testNotifyVolumeChange() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
       mMediaServiceListener.notifyVolumeChange(Constants.DEFAULT_INT_VALUE_ONE, Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
    * @breif Method to test notifyProjectionSourceActivated.
    */
    @Test
    public void testNotifyProjectionSourceActivated() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyProjectionSourceActivated(true);
    }

    /**
     * @breif Method to test notifyAvailSearchCandicates.
     */
    @Test
    public void testnotifyAvailSearchCandicates() throws RemoteException, NoSuchFieldException {
       String data = "data";
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyAvailSearchCandicates(data);
    }


    /**
     * @breif Method to test notifyProjectionSourceActivated.
     */
    @Test
    public void test_notifyBtNowPlayingChange() throws RemoteException, NoSuchFieldException {
        String data = "data";
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyBtNowPlayingChange();
    }


    /**
     * @breif Method to test notifyTopActivityChange.
     */
    @Test
    public void test_notifyTopActivityChange() throws RemoteException, NoSuchFieldException {
        String topActivity = "topActivity";
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyTopActivityChange(topActivity);
    }

    /**
     * @breif Method to test notifyCurrentPlayListChanged.
     */
    @Test
    public void test_notifyCurrentPlayListChanged() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyCurrentPlayListChanged();
    }

    /**
     * @breif Method to test notifyCurrentPlayListChanged.
     */
    @Test
    public void test_notifyShortcutSwitchSourceType() throws RemoteException, NoSuchFieldException {
        int sourceType = Constants.SourceType.BTA;
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyShortcutSwitchSourceType(sourceType);
    }

    /**
     * @breif Method to test notifyCurrentPlayListChanged.
     */
    @Test
    public void test_notifyEmergencyCallStatus() throws RemoteException, NoSuchFieldException {
        int state = Constants.EPhoneCallStatus.STARTED;
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyEmergencyCallStatus(state);
    }

    /**
     * @breif Method to test notifyDabPresenceChanged.
     */
    @Test
    public void test_notifyDabPresenceChanged() throws RemoteException, NoSuchFieldException {
        boolean state = true;
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyDabPresenceChanged(state);
    }

    /**
     * @breif Method to test notifyLoadInitialBrowseScreen.
     */
    @Test
    public void test_notifyLoadInitialBrowseScreen() throws RemoteException, NoSuchFieldException {
        boolean state = true;
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyLoadInitialBrowseScreen();
    }


    /**
    * @breif Method to test notifyDBError.
    */
    @Test
    public void testNotifyDBError() throws RemoteException {
        mMediaServiceListener.notifyDBError();
    }


    /**
    * @breif Method to test getMediaServiceListener.
    */
    @Test
    public void testGetMediaServiceListener() throws Exception {
        FieldSetter.setField(mServiceEventListener, ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        IMediaListener result = mServiceEventListener.getMediaServiceListener();
        Assert.assertEquals(mMediaServiceListener, result);
    }

    /**
    * @breif Method to test _notifySeekChange.
    */
    @Test
    public void test_notifySeekChange() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifySeekChange(0,0);
    }

    /**
    * @breif Method to test _notifySourceStateInfo.
    */
    @Test
    public void test_notifySourceStateInfo() throws RemoteException, NoSuchFieldException {
        SourceStateInfo stateInfo = mock(SourceStateInfo.class);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifySourceStateInfo(stateInfo);
    }

    /**
     * @breif Method to test _notifyControllerChanged
     */
    @Test
    public void test_notifyControllerChanged() throws RemoteException, NoSuchFieldException {
       ControllerList controllerList = mock(ControllerList.class);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifyControllerChanged(controllerList);
    }

    /**
    * @breif Method to test _notifyPlayStatus.
    */
    @Test
    public void test_notifyPlayStatus() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifyPlayStatus(0);
    }

    /**
    * @breif Method to test _notifyTrackChange.
    */
    @Test
    public void test_notifyTrackChange() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        TrackInfo data = mock(TrackInfo.class);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifyTrackChange(data);
    }

    /**
    * @breif Method to test _notifyConnectionStatus.
    */
    @Test
    public void test_notifyConnectionStatus() throws RemoteException, NoSuchFieldException {
        DeviceConnectionInfo data = mock(DeviceConnectionInfo.class);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifyConnectionStatus(data);
    }

    /**
    * @breif Method to test _notifyError.
    */
    @Test
    public void test_notifyError() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifyError(0);
    }

    /**
    * @breif Method to test _notifyFavoriteChange.
    */
    @Test
    public void test_notifyFavoriteChange() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyFavoriteChange(new int[]{0});
    }

    /**
    * @breif Method to test _notifyShuffleStatus.
    */
    @Test
    public void test_notifyShuffleStatus() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifyShuffleStatus(0);
    }

    /**
    * @breif Method to test _notifyRepeatStatus.
    */
    @Test
    public void test_notifyRepeatStatus() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifyRepeatStatus(0);
    }

    /**
    * @breif Method to test _notifyIndexingStatus.
    */
    @Test
    public void test_notifyIndexingStatus() throws RemoteException, NoSuchFieldException {
        MediaIndexingStatus data= mock(MediaIndexingStatus.class);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifyIndexingStatus(data);
    }

    /**
    * @breif Method to test _notifyCategoryListItems.
    */
    @Test
    public void test_notifyCategoryListItems() throws RemoteException, NoSuchFieldException {
        BrowseList data = mock(BrowseList.class);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyCategoryListItems(data);
    }

    /**
    * @breif Method to test _notifyFolderListItems.
    */
    @Test
    public void test_notifyFolderListItems() throws RemoteException {
        BrowseList data= mock(BrowseList.class);
        mMediaServiceListener.notifyFolderListItems(data);
    }

    /**
    * @breif Method to test _notifyAlbumArtChange.
    */
    @Test
    public void test_notifyAlbumArtChange() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifyAlbumArtChange("");
    }

    /**
     * @breif Method to test _notifyMspLogoChange
     */
    @Test
    public void test_notifyMspLogoChange() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaServiceListener.notifyMspLogoChange("");
    }

    /**
    * @breif Method to test _notifyServiceReady.
    */
    @Test
    public void test_notifyServiceReady() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyServiceReady(true);
    }

    /**
     * @breif Method to test _notifyThumbUpState
     */
    @Test
    public void test_notifyThumbUpState() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyThumbUpState(true);
    }

    /**
     * @breif Method to test _notifyThumbDownState
     */
    @Test
    public void test_notifyThumbDownState() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyThumbDownState(true);
    }

    /**
    * @breif Method to test _notifyERestrictionStateChanged.
    */
    @Test
    public void test_notifyERestrictionStateChanged() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyERestrictionStateChanged(0,0);
    }

    /**
    * @breif Method to test _notifyPersonalAccountChange.
    */
    @Test
    public void test_notifyPersonalAccountChange() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyPersonalAccountChange(0);
    }

    /**
     * @breif Method to test _notifyA2dpChange
     */
    @Test
    public void test_notifyA2dpChange() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaServiceListener"),
                mMediaServiceListener);
        FieldSetter.setField(mServiceEventListener,
                ServiceEventListener.class.getDeclaredField("mMediaHmiData"),
                mMediaHmiData);
        mMediaServiceListener.notifyA2dpChange(Constants.DEFAULT_INT_VALUE_ZERO, Constants.SourceType.USB1);
    }
}