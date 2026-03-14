/**
 * @file        MediaHmiServiceInterfaceAutoTest.java
 * @brief       This file contains test implementation of MediaHmiServiceInterface class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATIONALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.view.Display;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.homeapp.HomeSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaInitData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.MediaRequest.HMI_REQUEST_SELECT_ROOT_FOLDER_ITEM;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.MediaRequest.HMI_REQUEST_SHOW_PROJECTION;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for MediaHmiServiceInterface class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        ServiceConnectionLog.class,
        HomeSupport.class,
        ServiceInterfaceManager.class,
        StatusBarSupport.class,
        ApplicationSupport.class})
public class MediaHmiServiceInterfaceAutoTest {
    /**
     * Variable to store mock object of IMediaServiceInterface
     */
    @Mock
    IMediaServiceInterface mMediaServiceInterface;
    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of Handler
     */
    @Mock
    Handler mAsyncTaskHandler;

    /**
     * Variable to store mock object of Handler
     */
    @Mock
    Context mContext;

    /**
     *  Mock Instance of Media live model.
     */
    @Mock
    private  MediaLiveModelImpl mMediaLiveModelImpl;

    /**
     * Mock variable to store object of ServiceEventManager.
     */
    private ServiceEventManager mServiceEventManager;


    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    MediaHmiServiceInterface mediaHmiServiceInterface;
    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store the mock object of ScreenResolution.
     */
    @Mock
    private ScreenResolution mScreenResolution;

    @Mock
    private LogUtility mLogUtility;


    @Before
    public void setUp() throws NoSuchFieldException {
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        mediaHmiServiceInterface = new MediaHmiServiceInterface(mMediaHmiData);
        FieldSetter.setField(mServiceInterfaceManager
                ,ServiceInterfaceManager.class.getDeclaredField("sServiceInterfaceManager")
                ,mServiceInterfaceManager);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface())
                .thenReturn(mediaHmiServiceInterface);

        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                mMediaServiceInterface);

        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mScreenResolution"),
                mScreenResolution);
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler"),
                mAsyncTaskHandler);

        //when(mAsyncTaskHandler.sendMessage(any())).thenAnswer(invocation -> null);
    }

    /**
     * @brief Method to set fields to private variables.
     * @param fieldName : field name to get.
     * @param object : object.
     * @throws NoSuchFieldException,IllegalAccessException : NoSuchFieldException,IllegalAccessException
     */
    private Object getField(Object object , String fieldName) throws NoSuchFieldException, IllegalAccessException {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(object);
    }

    /**
     * @breif Method to test {@link MediaHmiServiceInterface#initialize(IMediaServiceInterface)}
     */
    @Test
    public void testInitialize() throws Exception {
        IMediaServiceInterface mock = mock(IMediaServiceInterface.class);
        mediaHmiServiceInterface.initialize(mock);
        mAsyncTaskHandler = (Handler) getField(mediaHmiServiceInterface, "mAsyncTaskHandler");
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        Message msg = new Message();
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_SWITCH_SOURCE;
        msg.obj = 1;
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_PLAY;
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_PAUSE;
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_SKIP;
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_SEEK_MEDIA;
        msg.obj = mock(SeekInfo.class);
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_SET_SHUFFLE;
        msg.obj = 1;
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_SET_REPEAT;
        msg.obj = 1;
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_SET_SOURCE_ITEMS;
        msg.obj = new int[]{1};
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_SET_FAVOURITE_ITEMS;
        msg.obj = new int[]{1};
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_JUMP_TO_POSITION;
        msg.obj = 1;
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_BROWSE_LIST_ITEMS;
        msg.obj = mock(BrowseFilter.class);
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_FOLDER_LIST_ITEMS;
        msg.obj = mock(BrowseFilter.class);
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_TRACK_LIST_ITEMS;
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = MediaConstants.MediaRequest.HMI_REQUEST_PLAY_USING_CONTEXT;
        msg.obj = mock(BrowseContext.class);
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = HMI_REQUEST_SELECT_ROOT_FOLDER_ITEM;
        msg.obj = 1;
        mAsyncTaskHandler.handleMessage(msg);
        msg.what = HMI_REQUEST_SHOW_PROJECTION;
        mAsyncTaskHandler.handleMessage(msg);
    }

    /**
     * @breif Method to test {@link MediaHmiServiceInterface#isMediaServiceReady()}
     * with return true
     */
    @Test
    public void testIsMediaServiceReady() throws Exception {
        when(mMediaServiceInterface.isMediaServiceReady()).thenReturn(true);
        boolean result = mediaHmiServiceInterface.isMediaServiceReady();
        Assert.assertEquals(true, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).isMediaServiceReady();
        mediaHmiServiceInterface.isMediaServiceReady();
    }

    /**
     * @breif Method to test {@link MediaHmiServiceInterface#isMediaServiceReady()}
     * with return true
     */
    @Test
    public void testIsMediaServiceReady_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        boolean result = mediaHmiServiceInterface.isMediaServiceReady();
        Assert.assertEquals(false, result);
    }

    /**
     * @breif Method to test {@link MediaHmiServiceInterface#getCurrentSource()} with return 0
     */
    @Test
    public void testGetCurrentSource() throws Exception {
        when(mMediaServiceInterface.getCurrentSource()).thenReturn(0);
        int result = mediaHmiServiceInterface.getCurrentSource();
        Assert.assertEquals(0, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getCurrentSource();
        mediaHmiServiceInterface.getCurrentSource();
    }

    /**
     * @breif Method to test {@link MediaHmiServiceInterface#getCurrentSource()} with return 0
     */
    @Test
    public void testGetCurrentSource_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        int result = mediaHmiServiceInterface.getCurrentSource();
        Assert.assertEquals( Constants.SourceType.NONE, result);
    }

    /**
     * @breif Method to test {@link MediaHmiServiceInterface#getCurrentSource()} with return 0
     */
    @Test
    public void testgetCurrentSourceState_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        when(mMediaServiceInterface.getCurrentSource()).thenReturn(0);
        SourceStateInfo result = mediaHmiServiceInterface.getCurrentSourceState();
        Assert.assertNull( result);
    }

    /**
     * @breif Method to test {@link IMediaServiceInterface#getSourceStateInfo()}
     * with return {@link SourceStateInfo}
     */
    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo expected = new SourceStateInfo(0);
        when(mMediaServiceInterface.getSourceStateInfo()).thenReturn(expected);

        SourceStateInfo result = mediaHmiServiceInterface.getCurrentSourceState();
        Assert.assertEquals(expected, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getSourceStateInfo();
        mediaHmiServiceInterface.getCurrentSourceState();
    }

    /**
    * Method to test GetCurrentPlayStatus .
    **/
    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        when(mMediaServiceInterface.getCurrentPlayStatus()).thenReturn(true);

        int result = mediaHmiServiceInterface.getCurrentPlayStatus();
        Assert.assertEquals(1, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getCurrentPlayStatus();
        mediaHmiServiceInterface.getCurrentPlayStatus();
    }

    /**
     * Method to test GetCurrentPlayStatus .
     **/
    @Test
    public void testGetCurrentPlayStatus_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        when(mMediaServiceInterface.getCurrentPlayStatus()).thenReturn(true);

        int result = mediaHmiServiceInterface.getCurrentPlayStatus();
        Assert.assertEquals(1, result);
    }

    /**
    * Method to test GetConnectionStatus .
    **/
    @Test
    public void testGetConnectionStatus() throws Exception {
        when(mMediaServiceInterface.getConnectionStatus(anyInt())).thenReturn(0);

        int result = mediaHmiServiceInterface.getConnectionStatus(0);
        Assert.assertEquals(0, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getConnectionStatus(anyInt());
        mediaHmiServiceInterface.getConnectionStatus(0);
    }

    /**
     * Method to test GetConnectionStatus .
     **/
    @Test
    public void testGetConnectionStatus_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        when(mMediaServiceInterface.getConnectionStatus(anyInt())).thenReturn(Constants.ConnectionStatus.DISCONNECTED);

        int result = mediaHmiServiceInterface.getConnectionStatus(0);
        Assert.assertEquals(Constants.ConnectionStatus.DISCONNECTED, result);
    }

    /**
    * Method to test GetRepeatStatus .
    **/
    @Test
    public void testGetRepeatStatus() throws Exception {
        when(mMediaServiceInterface.getRepeatStatus()).thenReturn(0);

        int result = mediaHmiServiceInterface.getRepeatStatus();
        Assert.assertEquals(0, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getRepeatStatus();
        mediaHmiServiceInterface.getRepeatStatus();
    }

    /**
     * Method to test GetRepeatStatus .
     **/
    @Test
    public void testGetRepeatStatus_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        when(mMediaServiceInterface.getRepeatStatus()).thenReturn(Constants.RepeatStatus.NOT_SUPPORTED);
        int result = mediaHmiServiceInterface.getRepeatStatus();
        Assert.assertEquals(Constants.RepeatStatus.NOT_SUPPORTED, result);
    }

    /**
    * Method to test GetShuffleStatus .
    **/
    @Test
    public void testGetShuffleStatus() throws Exception {
        when(mMediaServiceInterface.getShuffleStatus()).thenReturn(0);

        int result = mediaHmiServiceInterface.getShuffleStatus();
        Assert.assertEquals(0, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getShuffleStatus();
        mediaHmiServiceInterface.getShuffleStatus();
    }
    /**
     * Method to test GetShuffleStatus .
     **/
    @Test
    public void testGetShuffleStatus_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        when(mMediaServiceInterface.getShuffleStatus()).thenReturn( Constants.ShuffleStatus.NOT_SUPPORTED);
        int result = mediaHmiServiceInterface.getShuffleStatus();
        Assert.assertEquals( Constants.ShuffleStatus.NOT_SUPPORTED, result);
    }

    /**
     * Method to test getRecentSources.
     **/
    @Test
    public void testgetRecentSources() throws Exception {
        int [] sources = new int[]{1, 2, 3};
        when(mMediaServiceInterface.getRecentSourceList(Constants.ScreenSize.NINE_INCH)).thenReturn( sources);
        int[] result = mediaHmiServiceInterface.getRecentSources(Constants.ScreenSize.NINE_INCH);
        Assert.assertEquals(sources, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getRecentSourceList(anyInt());
        mediaHmiServiceInterface.getRecentSources(Constants.ScreenSize.NINE_INCH);
    }


    /**
    * Method to test GetIndexingStatus .
    **/
    @Test
    public void testGetIndexingStatus() throws Exception {
        MediaIndexingStatus expected = new MediaIndexingStatus(0, 0);
        when(mMediaServiceInterface.getIndexingStatus()).thenReturn(expected);

        MediaIndexingStatus result = mediaHmiServiceInterface.getIndexingStatus();
        Assert.assertEquals(expected, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getIndexingStatus();
        mediaHmiServiceInterface.getIndexingStatus();
    }

    /**
     * Method to test GetIndexingStatus .
     **/
    @Test
    public void testGetIndexingStatus_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        when(mMediaServiceInterface.getIndexingStatus()).thenReturn(null);
        MediaIndexingStatus result = mediaHmiServiceInterface.getIndexingStatus();
        Assert.assertNull( result);
    }


    /**
    * @breif Method to test play.
    */
    @Test
    public void testPlay() throws Exception {
        mediaHmiServiceInterface.play();
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_PLAY,
                null);
    }

    /**
    * Method to test Pause .
    **/
    @Test
    public void testPause() throws Exception {
        mediaHmiServiceInterface.pause();
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_PAUSE,
                null);
    }

    /**
    * Method to test Skip .
    **/
    @Test
    public void testSkip() throws Exception {
        mediaHmiServiceInterface.skip(0,0);
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SKIP,
                0,0);
    }

    /**
    * Method to test JumpToPosition .
    **/
    @Test
    public void testJumpToPosition() throws Exception {
        mediaHmiServiceInterface.jumpToPosition(0);
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_JUMP_TO_POSITION,
                0);
    }

    /**
    * Method to test SetRepeatStatus .
    **/
    @Test
    public void testSetRepeatStatus() throws Exception {
        mediaHmiServiceInterface.setRepeatStatus(0);
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_REPEAT,
                0);
    }

    /**
    * Method to test SetShuffleStatus .
    **/
    @Test
    public void testSetShuffleStatus() throws Exception {
        mediaHmiServiceInterface.setShuffleStatus(0);
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_SHUFFLE,
                0);
    }

    /**
    * Method to test GetCurrentAlbumArt .
    **/
    @Test
    public void testGetCurrentAlbumArt() throws Exception {
        when(mMediaServiceInterface.getCurrentAlbumArt()).thenReturn("getCurrentAlbumArtResponse");

        String result = mediaHmiServiceInterface.getCurrentAlbumArt();
        Assert.assertEquals("getCurrentAlbumArtResponse", result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getCurrentAlbumArt();
        mediaHmiServiceInterface.getCurrentAlbumArt();
    }
    /**
     * Method to test GetCurrentAlbumArt .
     **/
    @Test
    public void testGetCurrentAlbumArt_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        String result = mediaHmiServiceInterface.getCurrentAlbumArt();
        Assert.assertEquals( MediaConstants.EMPTY_STRING, result);
    }


    /**
    * Method to test GetCurrentTrackInfo .
    **/
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo expected = mock(TrackInfo.class);
        when(mMediaServiceInterface.getCurrentTrackInfo()).thenReturn(expected);

        TrackInfo result = mediaHmiServiceInterface.getCurrentTrackInfo();
        Assert.assertEquals(expected, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getCurrentTrackInfo();
        mediaHmiServiceInterface.getCurrentTrackInfo();
    }

    /**
     * Method to test GetCurrentTrackInfo .
     **/
    @Test
    public void testGetCurrentTrackInfo_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        TrackInfo result = mediaHmiServiceInterface.getCurrentTrackInfo();
        Assert.assertNull(result);
    }


    /**
    * Method to test GetErrorStatus .
    **/
    @Test
    public void testGetErrorStatus() throws Exception {
        when(mMediaServiceInterface.getErrorStatus()).thenReturn(0);

        int result = mediaHmiServiceInterface.getErrorStatus();
        Assert.assertEquals(0, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getErrorStatus();
        mediaHmiServiceInterface.getErrorStatus();
    }
    /**
     * Method to test GetErrorStatus .
     **/
    @Test
    public void testGetErrorStatus_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        int result = mediaHmiServiceInterface.getErrorStatus();
        Assert.assertEquals(Constants.ErrorStatus.NO_ERROR, result);
    }



    /**
    * Method to test GetSourceItems .
    **/
    @Test
    public void testGetSourceItems() throws Exception {
        int[] sources = {Constants.SourceType.RADIO_FM, Constants.SourceType.RADIO_AM,
                Constants.SourceType.BTA};
        when(mMediaServiceInterface.getSourceItems()).thenReturn(sources);
        VehicleConfig value = mock(VehicleConfig.class);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getVehicleConfig())
                .thenReturn(value);

        when(value.getMarketArea())
                .thenReturn(0);

        int[] result = mediaHmiServiceInterface.getSourceItems();
        int[] expected = {Constants.SourceType.RADIO_FM, Constants.SourceType.BTA,
                Constants.SourceType.RADIO_AM, Constants.SourceType.CP_PROJECTION,
                Constants.SourceType.AA_PROJECTION, Constants.SourceType.CL_PROJECTION};
        Assert.assertArrayEquals(expected, result);
    }

    /**
    * Method to test GetSourceItems .
    **/
    @Test
    public void testEmptyServiceGetSourceItems() throws Exception {
        when(mMediaServiceInterface.getSourceItems()).thenReturn(null);
        VehicleConfig value = mock(VehicleConfig.class);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getVehicleConfig())
                .thenReturn(value);

        when(value.getMarketArea())
                .thenReturn(0);

        int[] result = mediaHmiServiceInterface.getSourceItems();
        int[] expected = {Constants.SourceType.RADIO_FM,
                Constants.SourceType.BTA,  Constants.SourceType.RADIO_AM,
                Constants.SourceType.CP_PROJECTION, Constants.SourceType.AA_PROJECTION,
                Constants.SourceType.CL_PROJECTION};
        Assert.assertArrayEquals(expected, result);
    }

    /**
     * Method to test GetSourceItems .
     **/
    @Test
    public void testGetProjectionServiceGetSourceItems() throws Exception {
        int[] value1 = {Constants.SourceType.RADIO_FM, Constants.SourceType.BTA,
                Constants.SourceType.CP_PROJECTION, Constants.SourceType.AA_PROJECTION,
                Constants.SourceType.CL_PROJECTION, Constants.SourceType.RADIO_AM};
        when(mMediaServiceInterface.getSourceItems()).thenReturn(value1);
        VehicleConfig value = mock(VehicleConfig.class);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getVehicleConfig())
                .thenReturn(value);
        when(value.getUsbPresence()).thenReturn(Constants.UsbPresence.USB_2);

        when(value.getMarketArea())
                .thenReturn(0);

        int[] result = mediaHmiServiceInterface.getSourceItems();
        int[] expected = {Constants.SourceType.RADIO_FM, Constants.SourceType.BTA,
                Constants.SourceType.CP_PROJECTION, Constants.SourceType.AA_PROJECTION,
                Constants.SourceType.CL_PROJECTION, Constants.SourceType.RADIO_AM};
        Assert.assertArrayEquals(expected, result);
    }

    /**
     * Method to test GetSourceItems .
     **/
    @Test
    public void testGetProjectionServiceGetSourceItemsUsbPresence() throws Exception {
        when(mMediaServiceInterface.getSourceItems()).thenReturn(null);
        VehicleConfig value = mock(VehicleConfig.class);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getVehicleConfig())
                .thenReturn(value);
        when(value.getUsbPresence())
                .thenReturn(Constants.UsbPresence.USB_2);
        when(value.getAuxPresence())
                .thenReturn(Constants.AuxPresence.PRESENT);

        when(value.getMarketArea())
                .thenReturn(0);
        when(mScreenResolution.getScreenSize())
                .thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);

        int[] result = mediaHmiServiceInterface.getSourceItems();
        int[] expected = {Constants.SourceType.RADIO_FM, Constants.SourceType.BTA,
                Constants.SourceType.USB1, Constants.SourceType.RADIO_AM,
                Constants. SourceType.AUX, Constants.SourceType.USB2, Constants.SourceType.CP_PROJECTION,
                Constants.SourceType.AA_PROJECTION, Constants.SourceType.CL_PROJECTION};
        Assert.assertArrayEquals(expected, result);

        //10.1L verification.
        when(mScreenResolution.getScreenSize())
                .thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE);
        result = mediaHmiServiceInterface.getSourceItems();
        Assert.assertArrayEquals(expected, result);
        //10.1P verification.
        when(mScreenResolution.getScreenSize())
                .thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        result = mediaHmiServiceInterface.getSourceItems();

        Assert.assertArrayEquals(expected, result);
    }


    /**
     * Method to test GetSourceItems .
     **/
    @Test
    public void testGetProjectionServiceGetSourceItemsUsbSXMPresence() throws Exception {
        when(mMediaServiceInterface.getSourceItems()).thenReturn(null);
        VehicleConfig value = mock(VehicleConfig.class);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getVehicleConfig())
                .thenReturn(value);
        when(value.getUsbPresence())
                .thenReturn(Constants.UsbPresence.USB_2);
        when(value.getAuxPresence())
                .thenReturn(Constants.AuxPresence.PRESENT);

        when(value.getMarketArea())
                .thenReturn(0);
        when(value.getSiriusxmPresence())
                .thenReturn(true);
        when(mScreenResolution.getScreenSize())
                .thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);

        int[] result = mediaHmiServiceInterface.getSourceItems();
        int[] expected = {Constants.SourceType.RADIO_FM, Constants.SourceType.SIRIUS_XM,
                Constants.SourceType.BTA, Constants.SourceType.USB1, Constants.SourceType.RADIO_AM,
                Constants. SourceType.AUX, Constants.SourceType.USB2, Constants.SourceType.CP_PROJECTION,
                Constants.SourceType.AA_PROJECTION, Constants.SourceType.CL_PROJECTION};
        Assert.assertArrayEquals(expected, result);

        //10.1L verification.
        when(mScreenResolution.getScreenSize())
                .thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE);
        result = mediaHmiServiceInterface.getSourceItems();
        Assert.assertArrayEquals(expected, result);

        //10.1P verification.
        when(mScreenResolution.getScreenSize())
                .thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        result = mediaHmiServiceInterface.getSourceItems();

        Assert.assertArrayEquals(expected, result);
    }


    /**
     * Method to test GetSourceItems .
     **/
    @Test
    public void testGetProjectionServiceGetSourceItemsUsbSXMPresenceNonWL() throws Exception {
        when(mMediaServiceInterface.getSourceItems()).thenReturn(null);
        VehicleConfig value = mock(VehicleConfig.class);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getVehicleConfig())
                .thenReturn(value);
        when(value.getUsbPresence())
                .thenReturn(Constants.UsbPresence.USB_2);
        when(value.getAuxPresence())
                .thenReturn(Constants.AuxPresence.PRESENT);

        when(value.getMarketArea())
                .thenReturn(0);
        when(value.getSiriusxmPresence())
                .thenReturn(true);
        when(mScreenResolution.getScreenSize())
                .thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);

        int[] result = mediaHmiServiceInterface.getSourceItems();
        int[] expected = {Constants.SourceType.RADIO_FM, Constants.SourceType.SIRIUS_XM,
                Constants.SourceType.BTA, Constants.SourceType.USB1, Constants.SourceType.RADIO_AM,
                Constants.SourceType.CP_PROJECTION, Constants.SourceType.AA_PROJECTION,
                Constants.SourceType.CL_PROJECTION, Constants. SourceType.AUX, Constants.SourceType.USB2};
        Assert.assertArrayEquals(expected, result);

        //10.1L verification.
        when(mScreenResolution.getScreenSize())
                .thenReturn(CommonControlConstants.ScreenSize.SEVEN_INCH);
        result = mediaHmiServiceInterface.getSourceItems();
        Assert.assertArrayEquals(expected, result);

        //10.1P verification.
        when(mScreenResolution.getScreenSize())
                .thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        result = mediaHmiServiceInterface.getSourceItems();

        Assert.assertNotEquals(expected, result);
    }

    /**
     * Method to test GetSourceItems .
     **/
    @Test
    public void testGetProjectionServiceGetSourceItemsNonWL() throws Exception {
        when(mMediaServiceInterface.getSourceItems()).thenReturn(null);
        VehicleConfig value = mock(VehicleConfig.class);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getVehicleConfig())
                .thenReturn(value);
        when(value.getUsbPresence())
                .thenReturn(Constants.UsbPresence.USB_2);
        when(value.getAuxPresence())
                .thenReturn(Constants.AuxPresence.PRESENT);
        when(value.getMarketArea())
                .thenReturn(0);
        when(mScreenResolution.getScreenSize())
                .thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);

        int[] result = mediaHmiServiceInterface.getSourceItems();
        int[] expected = {Constants.SourceType.RADIO_FM, Constants.SourceType.BTA,
                Constants.SourceType.USB1, Constants.SourceType.RADIO_AM, Constants. SourceType.AUX,
                Constants.SourceType.CP_PROJECTION, Constants.SourceType.AA_PROJECTION,
                Constants.SourceType.CL_PROJECTION, Constants.SourceType.USB2};
        Assert.assertArrayEquals(expected, result);

        //7' verification.
        when(mScreenResolution.getScreenSize())
                .thenReturn(CommonControlConstants.ScreenSize.SEVEN_INCH);
        result = mediaHmiServiceInterface.getSourceItems();
        Assert.assertArrayEquals(expected, result);
    }

    /**
    * Method to test SeekMedia .
    **/
    @Test
    public void testSeekMedia() throws Exception {
        SeekInfo seekInfo = mock(SeekInfo.class);
        mediaHmiServiceInterface.seekMedia(seekInfo);
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SEEK_MEDIA,
                seekInfo);
    }

    /**
    * Method to test SetSourceItems .
    **/
    @Test
    public void testSetSourceItems() throws Exception {
        int[] sourceOrder = {0};
        mediaHmiServiceInterface.setSourceItems(sourceOrder);
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_SOURCE_ITEMS,
                sourceOrder);
    }

    /**
    * Method to test GetFavoriteSources .
    **/
    @Test
    public void testGetFavoriteSources() throws Exception {
        when(mMediaServiceInterface.getFavoriteSources()).thenReturn(new int[]{0});
        VehicleConfig value = mock(VehicleConfig.class);
        when(mMediaHmiData.getVehicleConfig())
                .thenReturn(value);
        when(value.getMarketArea())
                .thenReturn(0);
        int[] result = mediaHmiServiceInterface.getFavoriteSources();
        Assert.assertArrayEquals(new int[]{0}, result);
    }



    /**
     * Method to test getLastAttachedDeviceType .
     **/
    @Test
    public void testgetLastAttachedDeviceType() throws Exception {
        when(mMediaServiceInterface.getLastAttachedDeviceType(0)).thenReturn(Constants.DeviceType.MTP);
        int result  = mediaHmiServiceInterface.getLastAttachedDeviceType(0);
        Assert.assertEquals(Constants.DeviceType.MTP,result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getLastAttachedDeviceType(anyInt());
        mediaHmiServiceInterface.getLastAttachedDeviceType(0);
    }

    /**
     * Method to test getLastAttachedDeviceType .
     **/
    @Test
    public void testgetLastAttachedDeviceType_null() throws Exception {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        int result  = mediaHmiServiceInterface.getLastAttachedDeviceType(0);
        Assert.assertEquals(Constants.DeviceType.NONE,result);
    }

    /**
    * Method to test SetFavouriteSources .
    **/
    @Test
    public void testSetFavouriteSources() throws Exception {
        int[] sourceOrder = {0};
        mediaHmiServiceInterface.setFavouriteSources(sourceOrder);
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_FAVOURITE_ITEMS,
                sourceOrder);
    }

    /**
     * Method to test SetFavouriteSources .
     **/
    @Test
    public void test_changeAudioSource() throws Exception {
        mediaHmiServiceInterface.changeAudioSource(Constants.SourceType.BTA);
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_CHANGE_AUDIO_SOURCE,
                Constants.SourceType.BTA);
    }

    /**
     * Method to test getLastSourceInfo .
     **/
    @Test
    public void test_getLastSourceInfo_null() throws Exception {
        Assert.assertNull(mediaHmiServiceInterface.getLastSourceInfo());
    }



    /**
    * Method to test GetMediaInitData .
    **/
    @Test
    public void testGetMediaInitData() throws Exception {
        MediaInitData actual = new MediaInitData();
        when(mMediaServiceInterface.getMediaInitData()).thenReturn(actual);
        MediaInitData result = mediaHmiServiceInterface.getMediaInitData();
        Assert.assertEquals(actual, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getMediaInitData();
        mediaHmiServiceInterface.getMediaInitData();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getMediaInitData();
    }

    /**
    * Method to test GetCategoryListSize .
    **/
    @Test
    public void testGetCategoryListSize() throws Exception {
        when(mMediaServiceInterface.getCategoryListSize(any())).thenReturn(0);

        int result = mediaHmiServiceInterface.getCategoryListSize(mock(BrowseContext.class));
        Assert.assertEquals(0, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getCategoryListSize(any());
        mediaHmiServiceInterface.getCategoryListSize(mock(BrowseContext.class));

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getCategoryListSize(mock(BrowseContext.class));
    }

    /**
    * Method to test GetFolderListSize .
    **/
    @Test
    public void testGetFolderListSize() throws Exception {
        when(mMediaServiceInterface.getFolderListSize(any())).thenReturn(0);

        int result = mediaHmiServiceInterface.getFolderListSize(mock(BrowseContext.class));
        Assert.assertEquals(0, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getFolderListSize(any());
        mediaHmiServiceInterface.getFolderListSize(mock(BrowseContext.class));

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getFolderListSize(mock(BrowseContext.class));
    }

    /**
    * Method to test GetCategoryListItems .
    **/
    @Test
    public void testGetCategoryListItems() throws Exception {
        BrowseFilter browseFilter = mock(BrowseFilter.class);
        mediaHmiServiceInterface.getCategoryListItems(browseFilter);
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_BROWSE_LIST_ITEMS,
                browseFilter);
    }

    /**
    * Method to test GetFolderItems .
    **/
    @Test
    public void testGetFolderItems() throws Exception {
        BrowseFilter browseFilter = mock(BrowseFilter.class);
        mediaHmiServiceInterface.getFolderItems(browseFilter);
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_FOLDER_LIST_ITEMS,
                browseFilter);
    }

    /**
    * Method to test PlayUsingContext .
    **/
    @Test
    public void testPlayUsingContext() throws Exception {
        BrowseContext browseContext = mock(BrowseContext.class);
        mediaHmiServiceInterface.playUsingContext(browseContext);
        verify(mAsyncTaskHandler).obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_PLAY_USING_CONTEXT,
                browseContext);
    }

    /**
    * Method to test ExitBrowse .
    **/
    @Test
    public void testExitBrowse() throws Exception {
        mediaHmiServiceInterface.exitBrowse();
        verify(mMediaServiceInterface).exitBrowse();

        doThrow(RemoteException.class).when(mMediaServiceInterface).exitBrowse();
        mediaHmiServiceInterface.exitBrowse();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.exitBrowse();
    }

    /**
    * Method to test GetSearchItemSize .
    **/
    @Test
    public void testGetSearchItemSize() throws Exception {
        when(mMediaServiceInterface.getSearchItemSize(anyString(), anyInt())).thenReturn(0);

        int result = mediaHmiServiceInterface.getSearchItemSize("keyword", 0);
        Assert.assertEquals(0, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getSearchItemSize(anyString(), anyInt());
        mediaHmiServiceInterface.getSearchItemSize("keyword", 0);
    }

    /**
    * Method to test GetAvailableAbcChars .
    **/
    @Test
    public void testGetAvailableAbcChars() throws Exception {
        List<AbcSectionIndex> character = Arrays.asList(new AbcSectionIndex("character", 0));
        when(mMediaServiceInterface.getAbcIndexTable()).thenReturn(character);

        List<AbcSectionIndex> result = mediaHmiServiceInterface.getAvailableAbcChars();
        Assert.assertEquals(character, result);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getAbcIndexTable();
        mediaHmiServiceInterface.getAvailableAbcChars();
    }

    /**
    * Method to test PlayConfirmationTone .
    **/
    @Test
    public void testPlayConfirmationTone() throws Exception {
        mediaHmiServiceInterface.playConfirmationTone(0);
        mMediaServiceInterface.playConfirmationTone(0);
        verify(mMediaServiceInterface).playConfirmationTone(0);
    }

    /**
    * Method to test ehicleConfiguration .
    **/
    @Test
    public void getVehicleConfiguration() throws RemoteException {
        mediaHmiServiceInterface.getVehicleConfiguration();
        verify(mMediaServiceInterface).getVehicleConfiguration();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getVehicleConfiguration();
        mediaHmiServiceInterface.getVehicleConfiguration();
    }

    /**
     * Method to test vehicleConfiguration .
     **/
    @Test
    public void getVehicleConfiguration_null() throws RemoteException, NoSuchFieldException {
        FieldSetter.setField(mediaHmiServiceInterface,
                mediaHmiServiceInterface.getClass().getDeclaredField("mMediaServiceInterface"),
                null);
        VehicleConfig vehicleConfig = mediaHmiServiceInterface.getVehicleConfiguration();
        Assert.assertNull(vehicleConfig);
    }

    /**
     * Method to test setMediaHmiAlive .
     **/
    @Test
    public void test_setMediaHmiLive() throws RemoteException, NoSuchFieldException {
        mediaHmiServiceInterface.setMediaHmiAlive();
        verify(mMediaServiceInterface).setMediaHmiAlive();

        doThrow(RemoteException.class).when(mMediaServiceInterface).setMediaHmiAlive();
        mediaHmiServiceInterface.setMediaHmiAlive();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.setMediaHmiAlive();
    }

    /**
     * Method to test setMediaHmiReady .
     **/
    @Test
    public void test_setMediaHmiReady() throws RemoteException, NoSuchFieldException {
        mediaHmiServiceInterface.setMediaHmiReady();
        verify(mMediaServiceInterface).setMediaHmiReady();

        doThrow(RemoteException.class).when(mMediaServiceInterface).setMediaHmiReady();
        mediaHmiServiceInterface.setMediaHmiReady();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.setMediaHmiReady();
    }


    /**
    * Method to test ShowProjection .
    **/
    @Test
    public void testShowProjection() throws RemoteException {
        mediaHmiServiceInterface.showProjection();
        verify(mAsyncTaskHandler).obtainMessage(HMI_REQUEST_SHOW_PROJECTION, null);
    }

    /**
    * Method to test GetCurrentTrackListSize .
    **/
    @Test
    public void testGetCurrentTrackListSize() throws RemoteException {
        mediaHmiServiceInterface.getCurrentTrackListSize();
        verify(mMediaServiceInterface).getCurrentTrackListSize();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getCurrentTrackListSize();
        mediaHmiServiceInterface.getCurrentTrackListSize();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getCurrentTrackListSize();
    }

    /**
    * Method to test GetCurrentTrackListItems .
    **/
    @Test
    public void testGetCurrentTrackListItems() {
        mediaHmiServiceInterface.getCurrentTrackListItems(0,0);
        verify(mAsyncTaskHandler).obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_TRACK_LIST_ITEMS,
                0,0);
    }

    /**
    * Method to test ExitList .
    **/
    @Test
    public void testExitList() throws RemoteException {
        mediaHmiServiceInterface.exitList();
        verify(mMediaServiceInterface).exitList();

        doThrow(RemoteException.class).when(mMediaServiceInterface).exitList();
        mediaHmiServiceInterface.exitList();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.exitList();
    }

    /**
    * Method to test GetSearchCharacterCandidates .
    **/
    @Test
    public void testGetSearchCharacterCandidates() throws RemoteException {
        mediaHmiServiceInterface.getSearchCharacterCandidates();
        verify(mMediaServiceInterface).getSearchCharacterCandidates();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getSearchCharacterCandidates();
        mediaHmiServiceInterface.getSearchCharacterCandidates();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getSearchCharacterCandidates();
    }

    /**
    * Method to test SelectRootFolderItem .
    **/
    @Test
    public void testSelectRootFolderItem() throws RemoteException{
        mediaHmiServiceInterface.selectRootFolderItem(0);
        verify(mAsyncTaskHandler).obtainMessage(HMI_REQUEST_SELECT_ROOT_FOLDER_ITEM,
                0);
    }

    /**
    * Method to test GetRootFolderListSize .
    **/
    @Test
    public void testGetRootFolderListSize() throws RemoteException {
        mediaHmiServiceInterface.getRootFolderListSize();
        verify(mMediaServiceInterface).getRootFolderListSize();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getRootFolderListSize();
        mediaHmiServiceInterface.getRootFolderListSize();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getRootFolderListSize();
    }

    /**
    * Method to test IsCurrentPlayingList .
    **/
    @Test
    public void testIsCurrentPlayingList() throws RemoteException {
        BrowseContext browseContext = mock(BrowseContext.class);
        mediaHmiServiceInterface.isCurrentPlayingList(browseContext);
        verify(mMediaServiceInterface).isCurrentPlayingList(browseContext);

        doThrow(RemoteException.class).when(mMediaServiceInterface).isCurrentPlayingList(any());
        mediaHmiServiceInterface.isCurrentPlayingList(browseContext);

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.isCurrentPlayingList(browseContext);
    }

    /**
    * Method to test IsProjectionSource .
    **/
    @Test
    public void testIsProjectionSource() throws RemoteException {
        mediaHmiServiceInterface.isProjectionSource(1);
        verify(mMediaServiceInterface).isProjectionSource(1);

        doThrow(RemoteException.class).when(mMediaServiceInterface).isProjectionSource(anyInt());
        mediaHmiServiceInterface.isProjectionSource(1);

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.isProjectionSource(1);
    }

    /**
    * Method to test IsProjectionSourceActive .
    **/
    @Test
    public void testIsProjectionSourceActive() throws RemoteException {
        mediaHmiServiceInterface.isProjectionSourceActive();
        verify(mMediaServiceInterface).isProjectionSourceActive();

        doThrow(RemoteException.class).when(mMediaServiceInterface).isProjectionSourceActive();
        mediaHmiServiceInterface.isProjectionSourceActive();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.isProjectionSourceActive();
    }

    /**
    * Method to test GetShortcuts .
    **/
    @Test
    public void testGetShortcuts() throws RemoteException {
        mediaHmiServiceInterface.getShortcuts();
        verify(mMediaServiceInterface).getShortcuts();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getShortcuts();
        mediaHmiServiceInterface.getShortcuts();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getShortcuts();
    }

    /**
    * Method to test RemoveShortcut .
    **/
    @Test
    public void testRemoveShortcut() throws RemoteException {
        mediaHmiServiceInterface.removeShortcut("");
        mMediaServiceInterface.removeShortcut("");
        verify(mMediaServiceInterface).removeShortcut("");
    }

    /**
    * Method to test AddShortcut.
    **/
    @Test
    public void testAddShortcut() throws RemoteException {
        mediaHmiServiceInterface.addShortcut("15", 0, MediaConstants.WIDGET_SIZE_H100_W50);
        mMediaServiceInterface.addShortcutId("15", 0, MediaConstants.WIDGET_SIZE_H100_W50);
        verify(mMediaServiceInterface).addShortcutId("15", 0, MediaConstants.WIDGET_SIZE_H100_W50);
    }

    /**
    * Method to test GetA2dpConnectionStatus .
    **/
    @Test
    public void testGetA2dpConnectionStatus() throws RemoteException {
        mMediaServiceInterface.getA2dpConnectionStatus(0);
        verify(mMediaServiceInterface).getA2dpConnectionStatus(0);
    }

    /**
     * Method to test initialize.
     **/
    @Test
    public void testinitialize() throws Exception {
        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaHandlerThreadStarted", true);
        mediaHmiServiceInterface.initialize(mMediaServiceInterface);
    }

//    /**
//     * Method to test switchSource.
//     **/
//    @Test
//    public void test_switchSource() throws Exception {
//        when(mServiceInterfaceManager.getServiceEventManager()).thenReturn(mServiceEventManager);
//        mediaHmiServiceInterface.switchSource(1);
//    }


    /**
     * Method to test playPressAction.
     **/
    @Test
    public void testplayPressAction() throws Exception {
        mediaHmiServiceInterface.playPressAction(1);
    }

    /**
     * Method to test pausePressAction.
     **/
    @Test
    public void testpausePressAction() throws Exception {
        mediaHmiServiceInterface.pausePressAction(1);
    }

    /**
     * Method to test forwardRewindSkip.
     **/
    @Test
    public void testforwardRewindSkip() throws Exception {
        mediaHmiServiceInterface.forwardRewindSkip(1);
    }

    /**
     * Method to test nextPressAction.
     **/
    @Test
    public void testnextPressAction() throws Exception {
        mediaHmiServiceInterface.nextPressAction(1);
    }

    /**
     * Method to test previousPressAction.
     **/
    @Test
    public void testpreviousPressAction() throws Exception {
        mediaHmiServiceInterface.previousPressAction(1);
    }

    /**
     * Method to test setRepeatStatusPressAction.
     **/
    @Test
    public void testsetRepeatStatusPressAction() throws Exception {
        mediaHmiServiceInterface.setRepeatStatusPressAction(1,1);
    }

    /**
     * Method to test setShuffleStatusPressAction.
     **/
    @Test
    public void testsetShuffleStatusPressAction() throws Exception {
        mediaHmiServiceInterface.setShuffleStatusPressAction(1,1);
    }

    /**
     * Method to test getCurrentMspLogo.
     **/
    @Test
    public void testgetCurrentMspLogo() throws Exception {
        mediaHmiServiceInterface.getCurrentMspLogo();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getCurrentMspLogo();
        mediaHmiServiceInterface.getCurrentMspLogo();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getCurrentMspLogo();
    }

    /**
     * Method to test getKeySenseMuteStatus.
     **/
    @Test
    public void testgetKeySenseMuteStatus() throws Exception {
        mediaHmiServiceInterface.getKeySenseMuteStatus();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getKeySenseMuteStatus();
        mediaHmiServiceInterface.getKeySenseMuteStatus();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getKeySenseMuteStatus();
    }

    /**
     * Method to test containsProjectionSources.
     **/
    @Test
    public void testcontainsProjectionSources() throws Exception {
        Whitebox.invokeMethod(mediaHmiServiceInterface, "containsProjectionSources", null);
    }

    /**
     * Method to test containsProjectionSources.
     **/
    @Test
    public void testaddProjectionSources() throws Exception {
        Whitebox.invokeMethod(mediaHmiServiceInterface, "addProjectionSources", null);
    }

    /**
     * Method to test showKeySenseEntertainmentMutePopup.
     **/
    @Test
    public void testshowKeySenseEntertainmentMutePopup() throws Exception {
        mediaHmiServiceInterface.showKeySenseEntertainmentMutePopup();
    }

    /**
     * Method to test getBtBrowseListCompletionStatus.
     **/
    @Test
    public void testgetBtBrowseListCompletionStatus() throws Exception {
        mediaHmiServiceInterface.getBtBrowseListCompletionStatus();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getBtBrowseListCompletionStatus();
        mediaHmiServiceInterface.getBtBrowseListCompletionStatus();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getBtBrowseListCompletionStatus();
    }

    /**
     * Method to test startOrStopSearch.
     **/
    @Test
    public void teststartOrStopSearch() throws Exception {
        mediaHmiServiceInterface.startOrStopSearch(1,1,"test");

        doThrow(RemoteException.class).when(mMediaServiceInterface).startOrStopSearch(anyInt(), anyInt(), anyString());
        mediaHmiServiceInterface.startOrStopSearch(1,1,"test");

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.startOrStopSearch(1,1,"test");
    }

    /**
     * Method to test exitBrowseOnPlayTrack.
     **/
    @Test
    public void testexitBrowseOnPlayTrack() throws Exception {
        mediaHmiServiceInterface.exitBrowseOnPlayTrack();
    }

    /**
     * Method to test getParkingStatus.
     **/
    @Test
    public void testgetParkingStatus() throws Exception {
        mediaHmiServiceInterface.getParkingStatus(1);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getJudgementState(anyInt());
        mediaHmiServiceInterface.getParkingStatus(1);
    }

    /**
     * Method to test getJudgementState.
     **/
    @Test
    public void testgetJudgementState() throws Exception {
        mediaHmiServiceInterface.getJudgementState(1);

        doThrow(RemoteException.class).when(mMediaServiceInterface).getJudgementState(anyInt());
        mediaHmiServiceInterface.getParkingStatus(1);
    }

    /**
     * Method to test getA2dpConnectionStatus.
     **/
    @Test
    public void testgetA2dpConnectionStatus() throws Exception {
        mediaHmiServiceInterface.getA2dpConnectionStatus(1);
    }

    /**
     * Method to test getTopActivityName.
     **/
    @Test
    public void testgetTopActivityName() throws Exception {
        mediaHmiServiceInterface.getTopActivityName();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getTopActivityName();
        mediaHmiServiceInterface.getTopActivityName();
    }

    /**
     * Method to test isPhoneCallActive.
     **/
    @Test
    public void testisPhoneCallActive() throws Exception {
        mediaHmiServiceInterface.isPhoneCallActive();

        doThrow(RemoteException.class).when(mMediaServiceInterface).isPhoneCallActive();
        mediaHmiServiceInterface.isPhoneCallActive();
    }

    /**
     * Method to test getEmergencyCallStatus.
     **/
    @Test
    public void testgetEmergencyCallStatus() throws Exception {
        mediaHmiServiceInterface.getEmergencyCallStatus();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getEmergencyCallStatus();
        mediaHmiServiceInterface.getEmergencyCallStatus();
    }

    /**
     * Method to test showEmergencyCallActivePopup.
     **/
    @Test
    public void testshowEmergencyCallActivePopup() throws Exception {
        mediaHmiServiceInterface.showEmergencyCallActivePopup(1);
    }

    /**
     * Method to test isBtPairedDeviceAvailable.
     **/
    @Test
    public void testisBtPairedDeviceAvailable() throws Exception {
        mediaHmiServiceInterface.isBtPairedDeviceAvailable();

        doThrow(RemoteException.class).when(mMediaServiceInterface).isBtPairedDeviceAvailable();
        mediaHmiServiceInterface.isBtPairedDeviceAvailable();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.isBtPairedDeviceAvailable();
    }

    /**
     * Method to test isAlexaLinked.
     **/
    @Test
    public void testisAlexaLinked() throws Exception {
        mediaHmiServiceInterface.isAlexaLinked();

        doThrow(RemoteException.class).when(mMediaServiceInterface).isAlexaLinked();
        mediaHmiServiceInterface.isAlexaLinked();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.isAlexaLinked();
    }

    /**
     * Method to test setThumbUpState.
     **/
    @Test
    public void testsetThumbUpState() throws Exception {
        mediaHmiServiceInterface.setThumbUpState(true);
    }

    /**
     * Method to test setThumbDownState.
     **/
    @Test
    public void testsetThumbDownState() throws Exception {
        mediaHmiServiceInterface.setThumbDownState(true);
    }

    /**
     * Method to test getThumbUpState.
     **/
    @Test
    public void testgetThumbUpState() throws Exception {
        mediaHmiServiceInterface.getThumbUpState();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getThumbUpState();
        mediaHmiServiceInterface.getThumbUpState();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getThumbUpState();
    }

    /**
     * Method to test getThumbDownState.
     **/
    @Test
    public void testgetThumbDownState() throws Exception {
        mediaHmiServiceInterface.getThumbDownState();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getThumbDownState();
        mediaHmiServiceInterface.getThumbDownState();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getThumbDownState();
    }

    /**
     * Method to test getControllerList.
     **/
    @Test
    public void testgetControllerList() throws Exception {
        mediaHmiServiceInterface.getControllerList();

        doThrow(RemoteException.class).when(mMediaServiceInterface).getControllerList();
        mediaHmiServiceInterface.getControllerList();

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.getControllerList();
    }

    /**
     * Method to test alexaButtonActivated.
     **/
    @Test
    public void testalexaButtonActivated() throws Exception {
        mediaHmiServiceInterface.alexaButtonActivated();
    }

    /**
     * Method to test getStartedButtonActivated.
     **/
    @Test
    public void testgetStartedButtonActivated() throws Exception {
        mediaHmiServiceInterface.getStartedButtonActivated();
    }

    /**
     * Method to test launchDeviceManager.
     **/
    @Test
    public void testlaunchDeviceManager() throws Exception {
        mediaHmiServiceInterface.launchDeviceManager(false);
        mediaHmiServiceInterface.launchDeviceManager(true);

        doThrow(RemoteException.class).when(mMediaServiceInterface).launchDeviceManager(anyString());
        mediaHmiServiceInterface.launchDeviceManager(true);

        doThrow(NullPointerException.class).when(mMediaServiceInterface).launchDeviceManager(anyString());
        mediaHmiServiceInterface.launchDeviceManager(true);

        Whitebox.setInternalState(mediaHmiServiceInterface, "mMediaServiceInterface", (Object[]) null);
        mediaHmiServiceInterface.launchDeviceManager(true);
    }
}
