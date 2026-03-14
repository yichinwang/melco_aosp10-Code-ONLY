/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Binder;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.SystemClock;

import com.fca.uconnect.managers.IAudioManager;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioPlaybackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Binder.class, MLog.class, SystemClock.class, MediaServiceAdapter.class})
@SuppressStaticInitializationFor({"android.os.Binder",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog, android.os.SystemClock"})
public class MediaServiceAdapterTest {

    private final String IPOD_AUDIO_SOURCES_SET_NAME = "mUsbConnectedSources";
    private final String LAST_PLAY_STATUS_FIELD_NAME = "mLastNotifiedPlayStatus";
    private final int SOME_INTEGER = 1;
    private final int[] SOME_INTEGER_ARRAY = {1, 2, 3};
    private final String ARTIST = "someArtist";
    private final String ALBUM = "someAlbum";
    private final String TRACK = "someTrack";
    private final String GENRE = "someGenre";
    private final String YEAR = "someYear";
    private final String RESULT_AUDIO_META_DATA_JSON = "{\"artist\":{\"type\":\"someArtist\"}," +
            "\"album\":{\"type\":\"someAlbum\"},\"track_title\":{\"type\":\"someTrack\"}," +
            "\"genre\":{\"type\":\"someGenre\"},\"year\":{\"type\":\"someYear\"}}";

    @Mock private IMediaServiceCallback mMediaServiceCallbackMock;
    @Mock private IMediaServiceInterface mMediaServiceMock;
    @Mock private RemoteCallbackList<IFcaIAudioCallback> mAidlAudioCallbackMock;
    @Mock private IFcaIAudioCallback mIFcaIAudioCallbackMock;
    @Mock private Handler mAidlAudioCallbackEventsHandlerMock;
    @Mock private DeviceConnectionInfo mDeviceConnectionInfoMock;
    @Mock private TrackInfo mTrackInfoMock;
    @Mock private MediaMetaData mMediaMetaDataMock;
    @Mock private JSONObject mJSONObjectMock;

    @Captor private ArgumentCaptor<IMediaListener> mCallbackCaptor;
    @Captor private ArgumentCaptor<ParcelAudioPlaybackInfo> mParcelAudioPlaybackInfoCaptor;

    private IMediaListener mMediaListenerImpl = null;

    private Map<Integer,Integer> mUsbConnectedSources = null;

    @Before
    public void createManagerInstance() throws RemoteException {
        suppress(everythingDeclaredIn(Binder.class));
        suppress(everythingDeclaredIn(SystemClock.class));
        mockStatic(MLog.class);

        mockConnection();

        when(mAidlAudioCallbackMock.beginBroadcast()).thenReturn(1);
        when(mAidlAudioCallbackMock.getBroadcastItem(anyInt())).thenReturn(mIFcaIAudioCallbackMock);
        when(mAidlAudioCallbackEventsHandlerMock.sendMessageAtTime(any(Message.class), anyLong()))
                .thenAnswer(invocation -> {
                    invocation.getArgument(0, Message.class).getCallback().run();
                    return null;
        });

        // reset connected ipod sources to avoid collisions
        mUsbConnectedSources = Whitebox.getInternalState(MediaServiceAdapter.getInstance(),
                IPOD_AUDIO_SOURCES_SET_NAME);
        mUsbConnectedSources.clear();
    }

    private void mockConnection() throws RemoteException {
        MockitoAnnotations.openMocks(this);

        when(mMediaServiceCallbackMock.getSyncConnection()).thenReturn(mMediaServiceMock);

        MediaServiceAdapter.getInstance().initializeConnection(mMediaServiceCallbackMock);
        MediaServiceAdapter.getInstance().initializeCallback(
                mAidlAudioCallbackMock, mAidlAudioCallbackEventsHandlerMock);
        verify(mMediaServiceCallbackMock).registerAsyncConnection(mCallbackCaptor.capture());
        mMediaListenerImpl = mCallbackCaptor.getValue();

        reset(mMediaServiceCallbackMock);
    }

    /***********************************************************************************************
     * Connected Audio Sources
     **********************************************************************************************/

    private void setConnectionStatusForSources(boolean isConnected, int... sources)
            throws Exception {
        for (int source : sources) {
            when(mMediaServiceMock.getConnectionStatus(source))
                    .thenReturn(isConnected ?
                            Constants.ConnectionStatus.CONNECTED :
                            Constants.ConnectionStatus.DISCONNECTED);
        }
    }

    private static final Map<Integer,String> mMapSources = new HashMap();
    static {
        mMapSources.put(Constants.SourceType.RADIO_AM, IAudioManager.VALUE_AUDIOSOURCE_AM);
        mMapSources.put(Constants.SourceType.RADIO_FM, IAudioManager.VALUE_AUDIOSOURCE_FM);
        mMapSources.put(Constants.SourceType.USB1, IAudioManager.VALUE_AUDIOSOURCE_USB1);
        mMapSources.put(Constants.SourceType.USB2, IAudioManager.VALUE_AUDIOSOURCE_USB1);
        mMapSources.put(Constants.SourceType.BTA, IAudioManager.VALUE_AUDIOSOURCE_BT);
        mMapSources.put(Constants.SourceType.AUX, IAudioManager.VALUE_AUDIOSOURCE_AUX);
        mMapSources.put(Constants.SourceType.SIRIUS_XM, IAudioManager.VALUE_AUDIOSOURCE_SXM);
        mMapSources.put(Constants.SourceType.CP_PROJECTION,
                IAudioManager.VALUE_AUDIOSOURCE_PROJECTION);
        mMapSources.put(Constants.SourceType.AA_PROJECTION,
                IAudioManager.VALUE_AUDIOSOURCE_PROJECTION);
        mMapSources.put(Constants.SourceType.CL_PROJECTION,
                IAudioManager.VALUE_AUDIOSOURCE_PROJECTION);
        mMapSources.put(Constants.SourceType.DAB, IAudioManager.VALUE_AUDIOSOURCE_DAB);
    }

    private void setInteranlStateOfAdapterVars(IMediaServiceCallback callback, Handler handler,
            IMediaServiceInterface iService) {
        Whitebox.setInternalState(MediaServiceAdapter.getInstance(), "mMediaServiceCallback",
                (IMediaServiceCallback)callback);
        Whitebox.setInternalState(MediaServiceAdapter.getInstance(),
                "mAidlAudioCallbackEventsHandler", (Handler)handler);
        Whitebox.setInternalState(MediaServiceAdapter.getInstance(), "mMediaService",
                (IMediaServiceInterface)iService);
    }

    private void verifyInitUninitAdapter(int numLogsMediaServiceNull,
            int numInvokeInitRemoteException, int numInvokeTerminateRemoteException,
            int numInvokeRegister, int numInvokeUnregister) throws Exception {
        verifyStatic(MLog.class, times(numLogsMediaServiceNull));
        MLog.e(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_SYNC_CONNECTION_TO_MEDIA_SERVICE_IS_NULL);
        verifyStatic(MLog.class, times(numInvokeInitRemoteException));
        MLog.e(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_INIT_REMOTE_EXCEPTION);
        verifyStatic(MLog.class, times(numInvokeTerminateRemoteException));
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_TERMINATE_REMOTE_EXCEPTION);

        verify(mMediaServiceCallbackMock, times(numInvokeRegister)).registerAsyncConnection(any());
        verify(mMediaServiceCallbackMock, times(numInvokeUnregister)).
                unRegisterAsyncConnection(any());
    }

    @Test
    public void REF_13983_UT_001_MediaServiceAdapter_getInstance() {
        assertNotNull(MediaServiceAdapter.getInstance());
    }

    @Test
    public void REF_13983_UT_002_MediaServiceAdapter_initializeCallback() {
        MediaServiceAdapter.getInstance().initializeCallback(
                mAidlAudioCallbackMock, mAidlAudioCallbackEventsHandlerMock);
    }

    @Test
    public void REF_13983_UT_003_MediaServiceAdapter_initializeConnection_adapterAlreadyInit()
            throws Exception {
        setInteranlStateOfAdapterVars(
                mMediaServiceCallbackMock, mAidlAudioCallbackEventsHandlerMock, mMediaServiceMock);
        when(mMediaServiceCallbackMock.getSyncConnection()).thenReturn(mMediaServiceMock);

        assertTrue(MediaServiceAdapter.getInstance().initializeConnection(
                mMediaServiceCallbackMock));

        verifyInitUninitAdapter(0, 0, 0, 1, 1);
    }

    @Test
    public void REF_13983_UT_004_MediaServiceAdapter_initializeConnection_adapterNotInit()
            throws Exception {
        setInteranlStateOfAdapterVars(null, null, null);
        when(mMediaServiceCallbackMock.getSyncConnection()).thenReturn(mMediaServiceMock);

        assertTrue(MediaServiceAdapter.getInstance().initializeConnection(
                mMediaServiceCallbackMock));

        verifyInitUninitAdapter(0, 0, 0, 1, 0);
    }

    @Test
    public void REF_13983_UT_005_MediaServiceAdapter_initializeConnection_syncConnectionIsNull()
            throws Exception {
        setInteranlStateOfAdapterVars(null, null, null);
        when(mMediaServiceCallbackMock.getSyncConnection()).thenReturn(null);

        assertFalse(MediaServiceAdapter.getInstance().initializeConnection(
                mMediaServiceCallbackMock));

        verifyInitUninitAdapter(1, 0, 0, 0, 0);
    }

    @Test
    public void REF_13983_UT_006_MediaServiceAdapter_initializeConnection_throwRemoteException()
            throws Exception {
        setInteranlStateOfAdapterVars(null, null, null);
        when(mMediaServiceCallbackMock.getSyncConnection()).thenReturn(mMediaServiceMock);
        doThrow(RemoteException.class).when(mMediaServiceCallbackMock).
                registerAsyncConnection(any());

        assertFalse(MediaServiceAdapter.getInstance().initializeConnection(
                mMediaServiceCallbackMock));

        verifyInitUninitAdapter(0, 1, 0, 1, 0);
    }

    @Test
    public void REF_13983_UT_007_MediaServiceAdapter_terminateConnection_adapterNotInit()
            throws Exception {
        setInteranlStateOfAdapterVars(null, null, null);

        assertTrue(MediaServiceAdapter.getInstance().terminateConnection());

        verifyInitUninitAdapter(0, 0, 0, 0, 0);
    }

    @Test
    public void REF_13983_UT_008_MediaServiceAdapter_terminateConnection_adapterInit()
            throws Exception {
        setInteranlStateOfAdapterVars(mMediaServiceCallbackMock,
                mAidlAudioCallbackEventsHandlerMock, mMediaServiceMock);

        assertTrue(MediaServiceAdapter.getInstance().terminateConnection());

        verifyInitUninitAdapter(0, 0, 0, 0, 1);
    }

    @Test
    public void REF_13983_UT_009_MediaServiceAdapter_terminateConnection_throwRemoteException()
            throws Exception {
        setInteranlStateOfAdapterVars(mMediaServiceCallbackMock,
                mAidlAudioCallbackEventsHandlerMock, mMediaServiceMock);
        doThrow(RemoteException.class).when(mMediaServiceCallbackMock).
                unRegisterAsyncConnection(any());

        assertTrue(MediaServiceAdapter.getInstance().terminateConnection());

        verifyInitUninitAdapter(0, 0, 1, 0, 1);
    }

    @Test
    public void REF_13983_UT_010_MediaServiceAdapter_isAdapterInitialized_true() {
        setInteranlStateOfAdapterVars(mMediaServiceCallbackMock,
                mAidlAudioCallbackEventsHandlerMock, mMediaServiceMock);

        assertTrue(MediaServiceAdapter.getInstance().isAdapterInitialized());
    }

    @Test
    public void REF_13983_UT_011_MediaServiceAdapter_isAdapterInitialized_false() {
        setInteranlStateOfAdapterVars(null, null, null);
        assertFalse(MediaServiceAdapter.getInstance().isAdapterInitialized());

        setInteranlStateOfAdapterVars(null, mAidlAudioCallbackEventsHandlerMock, null);
        assertFalse(MediaServiceAdapter.getInstance().isAdapterInitialized());

        setInteranlStateOfAdapterVars(mMediaServiceCallbackMock,
                mAidlAudioCallbackEventsHandlerMock, null);
        assertFalse(MediaServiceAdapter.getInstance().isAdapterInitialized());

        setInteranlStateOfAdapterVars(null, mAidlAudioCallbackEventsHandlerMock,
                mMediaServiceMock);
        assertFalse(MediaServiceAdapter.getInstance().isAdapterInitialized());
    }

    @Test
    public void REF_13983_UT_012_MediaServiceAdapter_getAudioPlaybackStatus() throws Exception {
        when(mMediaServiceMock.getCurrentPlayStatus()).thenReturn(true);
        when(mMediaServiceMock.getCurrentTrackInfo()).thenReturn(mTrackInfoMock);
        when(mTrackInfoMock.getMediaMetaData()).thenReturn(mMediaMetaDataMock);
        when(mMediaMetaDataMock.getArtist()).thenReturn(ARTIST);
        when(mMediaMetaDataMock.getAlbumName()).thenReturn(ALBUM);
        when(mMediaMetaDataMock.getAlbumSongName()).thenReturn(TRACK);
        when(mMediaMetaDataMock.getGenre()).thenReturn(GENRE);
        when(mMediaMetaDataMock.getYear()).thenReturn(YEAR);

        ParcelAudioPlaybackInfo res = MediaServiceAdapter.getInstance().getAudioPlaybackStatus();

        assertEquals(res.getAudioMetadata(), RESULT_AUDIO_META_DATA_JSON);
        assertEquals(res.getAudioPlaybackStatus(), IAudioManager.AudioPlaybackState.PLAYING);
    }

    @Test
    public void REF_13983_UT_013_MediaServiceAdapter_getAudioPlaybackStatus_adapterNotInit()
            throws Exception {
        setInteranlStateOfAdapterVars(null, null, null);

        ParcelAudioPlaybackInfo res = MediaServiceAdapter.getInstance().getAudioPlaybackStatus();

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NOT_INITIALIZED);

        assertNull(res.getAudioMetadata());
        assertNull(res.getAudioPlaybackStatus());
    }

    @Test
    public void REF_13983_UT_014_MediaServiceAdapter_getAudioPlaybackStatus_playStatusUnactive()
            throws Exception {
        when(mMediaServiceMock.getCurrentPlayStatus()).thenReturn(false);
        when(mMediaServiceMock.getCurrentTrackInfo()).thenReturn(null);
        when(mTrackInfoMock.getMediaMetaData()).thenReturn(mMediaMetaDataMock);

        ParcelAudioPlaybackInfo res = MediaServiceAdapter.getInstance().getAudioPlaybackStatus();

        assertNull(res.getAudioMetadata());
        assertEquals(res.getAudioPlaybackStatus(), IAudioManager.AudioPlaybackState.PAUSED);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_AUDIOMETADATA_DATA_IS_NULL);
    }

    @Test
    public void REF_13983_UT_015_MediaServiceAdapter_getAudioPlaybackStatus_RemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mMediaServiceMock).getCurrentPlayStatus();
        doThrow(RemoteException.class).when(mMediaServiceMock).getCurrentTrackInfo();

        ParcelAudioPlaybackInfo res = MediaServiceAdapter.getInstance().getAudioPlaybackStatus();

        assertNull(res.getAudioMetadata());
        assertEquals(res.getAudioPlaybackStatus(), IAudioManager.AudioPlaybackState.PAUSED);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_PLAYSTATUS_REMOTE_EXCEPTION);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_AUDIOMETADATA_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_13983_UT_016_MediaServiceAdapter_getAudioPlaybackStatus_getMediaMetaDataNull()
            throws Exception {
        when(mMediaServiceMock.getCurrentPlayStatus()).thenReturn(true);
        when(mMediaServiceMock.getCurrentTrackInfo()).thenReturn(mTrackInfoMock);
        when(mTrackInfoMock.getMediaMetaData()).thenReturn(null);

        ParcelAudioPlaybackInfo res = MediaServiceAdapter.getInstance().getAudioPlaybackStatus();

        assertNull(res.getAudioMetadata());
        assertEquals(res.getAudioPlaybackStatus(), IAudioManager.AudioPlaybackState.PLAYING);
    }

    @Test
    public void REF_13983_UT_017_MediaServiceAdapter_isMediaDeviceConnected_audioSourceBT()
            throws Exception {
        when(mMediaServiceMock.getConnectionStatus(Constants.SourceType.BTA)).thenReturn(
                Constants.ConnectionStatus.CONNECTED);

        assertTrue(MediaServiceAdapter.getInstance().isMediaDeviceConnected(
                IAudioManager.VALUE_AUDIOSOURCE_BT));
    }

    @Test
    public void REF_13983_UT_018_MediaServiceAdapter_isMediaDeviceConnected_audioSourceAUX()
            throws Exception {
        when(mMediaServiceMock.getConnectionStatus(Constants.SourceType.AUX)).thenReturn(
                Constants.ConnectionStatus.DISCONNECTED);

        assertFalse(MediaServiceAdapter.getInstance().isMediaDeviceConnected(
                IAudioManager.VALUE_AUDIOSOURCE_AUX));
    }

    @Test
    public void REF_13983_UT_019_MediaServiceAdapter_isMediaDeviceConnected_audioSourceUSB1()
            throws Exception {
        when(mMediaServiceMock.getConnectionStatus(anyInt())).thenReturn(
                Constants.ConnectionStatus.NOT_SUPPORTED);

        assertFalse(MediaServiceAdapter.getInstance().isMediaDeviceConnected(
                IAudioManager.VALUE_AUDIOSOURCE_USB1));
    }

    @Test
    public void REF_13983_UT_020_MediaServiceAdapter_isMediaDeviceConnected_audioSourceIPOD()
            throws Exception {
        when(mMediaServiceMock.getConnectionStatus(anyInt())).thenReturn(
                Constants.ConnectionStatus.CONNECTED);

        assertTrue(MediaServiceAdapter.getInstance().isMediaDeviceConnected(
                IAudioManager.VALUE_AUDIOSOURCE_IPOD));
    }

    @Test
    public void REF_13983_UT_021_MediaServiceAdapter_isMediaDeviceConnected_audioSourceProjection()
            throws Exception {
        when(mMediaServiceMock.getConnectionStatus(anyInt())).thenReturn(
                Constants.ConnectionStatus.CONNECTED);

        assertTrue(MediaServiceAdapter.getInstance().isMediaDeviceConnected(
                IAudioManager.VALUE_AUDIOSOURCE_PROJECTION));
    }

    @Test
    public void REF_13983_UT_022_MediaServiceAdapter_isMediaDeviceConnected_ProjectionNotConnected()
            throws Exception {
        when(mMediaServiceMock.getConnectionStatus(anyInt())).thenReturn(
                Constants.ConnectionStatus.DISCONNECTED);

        assertFalse(MediaServiceAdapter.getInstance().isMediaDeviceConnected(
                IAudioManager.VALUE_AUDIOSOURCE_PROJECTION));
    }

    @Test
    public void REF_13983_UT_023_MediaServiceAdapter_isMediaDeviceConnected_adapterNotInit()
            throws Exception {
        setInteranlStateOfAdapterVars(null, null, null);

        assertFalse(MediaServiceAdapter.getInstance().isMediaDeviceConnected(
                IAudioManager.VALUE_AUDIOSOURCE_PROJECTION));

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NOT_INITIALIZED);
    }

    @Test
    public void REF_13983_UT_024_MediaServiceAdapter_isMediaDeviceConnected_nullAndEmptyString() {
        assertFalse(MediaServiceAdapter.getInstance().isMediaDeviceConnected(null));
        assertFalse(MediaServiceAdapter.getInstance().isMediaDeviceConnected(""));
    }

    @Test
    public void REF_13983_UT_025_MediaServiceAdapter_isMediaDeviceConnected_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mMediaServiceMock).getConnectionStatus(
                Constants.SourceType.BTA);

        assertFalse(MediaServiceAdapter.getInstance().isMediaDeviceConnected(
                IAudioManager.VALUE_AUDIOSOURCE_BT));

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_GET_CONNECTION_STATUS_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_13983_UT_026_MediaServiceAdapter_isMediaDeviceConnected_otherSource() {
        assertTrue(MediaServiceAdapter.getInstance().isMediaDeviceConnected(
                IAudioManager.VALUE_AUDIOSOURCE_DAB));
    }

    @Test
    public void REF_13983_UT_027_MediaServiceAdapter_getConnectedAudioSources_null_RemoteException()
            throws Exception {
        when(mMediaServiceMock.getSourceItems()).thenThrow(new RemoteException());

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();

        assertNull(res);
    }

    @Test
    public void REF_13983_UT_028_MediaServiceAdapter_getConnectedAudioSources_null_notInitialized()
            throws Exception {
        MediaServiceAdapter.getInstance().terminateConnection();

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();

        assertNull(res);
    }

    @Test
    public void REF_13983_UT_029_MediaServiceAdapter_getConnectedAudioSources_null_badReturn()
            throws Exception {
        when(mMediaServiceMock.getSourceItems()).thenReturn(null);

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();

        assertNull(res);
    }

    @Test
    public void REF_13983_UT_030_MediaServiceAdapter_getConnectedAudioSources_null_emptyReturn()
            throws Exception {
        when(mMediaServiceMock.getSourceItems()).thenReturn(new int[]{});

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();

        assertNull(res);
    }

    @Test
    public void REF_13983_UT_031_MediaServiceAdapter_getConnectedAudioSources_Tuner()
            throws Exception {
        when(mMediaServiceMock.getSourceItems())
                .thenReturn(mMapSources.keySet().stream().mapToInt(Integer::intValue).toArray());
        setConnectionStatusForSources(true,
            Constants.SourceType.RADIO_AM,
            Constants.SourceType.RADIO_FM,
            Constants.SourceType.SIRIUS_XM,
            Constants.SourceType.DAB
        );

        String[] expected = {
            IAudioManager.VALUE_AUDIOSOURCE_AM,
            IAudioManager.VALUE_AUDIOSOURCE_FM,
            IAudioManager.VALUE_AUDIOSOURCE_SXM,
            IAudioManager.VALUE_AUDIOSOURCE_DAB
        };

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();

        assertArrayEquals(expected, res);
    }

    @Test
    public void REF_13983_UT_032_MediaServiceAdapter_getConnectedAudioSources_MediaSimple()
            throws Exception {
        when(mMediaServiceMock.getSourceItems())
                .thenReturn(mMapSources.keySet().stream().mapToInt(Integer::intValue).toArray());
        setConnectionStatusForSources(true,
            Constants.SourceType.BTA,
            Constants.SourceType.AUX
        );

        String[] expected = {
            IAudioManager.VALUE_AUDIOSOURCE_BT,
            IAudioManager.VALUE_AUDIOSOURCE_AUX,
        };

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();
        assertArrayEquals(expected, res);
    }

    @Test
    public void REF_13983_UT_033_MediaServiceAdapter_getConnectedAudioSources_USB()
            throws Exception {
        when(mMediaServiceMock.getSourceItems())
                .thenReturn(mMapSources.keySet().stream().mapToInt(Integer::intValue).toArray());
        setConnectionStatusForSources(true,
            Constants.SourceType.USB1,
            Constants.SourceType.USB2
        );

        String[] expected = {
            IAudioManager.VALUE_AUDIOSOURCE_USB1,
            IAudioManager.VALUE_AUDIOSOURCE_USB1
        };

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();
        assertArrayEquals(expected, res);
    }

    @Test
    public void REF_13983_UT_034_MediaServiceAdapter_getConnectedAudioSources_Proj()
            throws Exception {
        when(mMediaServiceMock.getSourceItems())
                .thenReturn(mMapSources.keySet().stream().mapToInt(Integer::intValue).toArray());
        setConnectionStatusForSources(true,
            Constants.SourceType.CP_PROJECTION,
            Constants.SourceType.AA_PROJECTION,
            Constants.SourceType.CL_PROJECTION
        );

        String[] expected = {
            IAudioManager.VALUE_AUDIOSOURCE_PROJECTION
        };

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();
        assertArrayEquals(expected, res);
    }

    @Test
    public void REF_13983_UT_035_MediaServiceAdapter_notifyPlayStatus_play() throws Exception {
        Whitebox.setInternalState(MediaServiceAdapter.getInstance(), LAST_PLAY_STATUS_FIELD_NAME,
                IAudioManager.AudioPlaybackState.PAUSED);

        when(mMediaServiceMock.getCurrentTrackInfo()).thenReturn(mTrackInfoMock);
        when(mTrackInfoMock.getMediaMetaData()).thenReturn(mMediaMetaDataMock);
        when(mMediaMetaDataMock.getArtist()).thenReturn(ARTIST);
        when(mMediaMetaDataMock.getAlbumName()).thenReturn(ALBUM);
        when(mMediaMetaDataMock.getAlbumSongName()).thenReturn(TRACK);
        when(mMediaMetaDataMock.getGenre()).thenReturn(GENRE);
        when(mMediaMetaDataMock.getYear()).thenReturn(YEAR);

        mMediaListenerImpl.notifyPlayStatus(Constants.PlayStatus.PLAY);

        verify(mIFcaIAudioCallbackMock).onAudioPlaybackStatusChange(
                mParcelAudioPlaybackInfoCaptor.capture());

        ParcelAudioPlaybackInfo res = mParcelAudioPlaybackInfoCaptor.getValue();

        assertEquals(res.getAudioPlaybackStatus(), IAudioManager.AudioPlaybackState.PLAYING);
        assertEquals(res.getAudioMetadata(), RESULT_AUDIO_META_DATA_JSON);
    }

    @Test
    public void REF_13983_UT_036_MediaServiceAdapter_notifyPlayStatus_PAUSED() throws Exception {
        Whitebox.setInternalState(MediaServiceAdapter.getInstance(), LAST_PLAY_STATUS_FIELD_NAME,
                IAudioManager.AudioPlaybackState.PAUSED);

        mMediaListenerImpl.notifyPlayStatus(Constants.PlayStatus.PAUSE);

        verify(mIFcaIAudioCallbackMock, never()).onAudioPlaybackStatusChange(any());
    }

    @Test
    public void REF_13983_UT_037_MediaServiceAdapter_notifyPlayStatus_adapterNotInit()
            throws Exception {
        setInteranlStateOfAdapterVars(null, mAidlAudioCallbackEventsHandlerMock, null);
        Whitebox.setInternalState(MediaServiceAdapter.getInstance(), LAST_PLAY_STATUS_FIELD_NAME,
                IAudioManager.AudioPlaybackState.PLAYING);

        mMediaListenerImpl.notifyPlayStatus(Constants.PlayStatus.PAUSE);

        verify(mIFcaIAudioCallbackMock).onAudioPlaybackStatusChange(
                mParcelAudioPlaybackInfoCaptor.capture());

        ParcelAudioPlaybackInfo res = mParcelAudioPlaybackInfoCaptor.getValue();

        assertEquals(res.getAudioPlaybackStatus(), IAudioManager.AudioPlaybackState.PAUSED);
        assertNull(res.getAudioMetadata());
    }

    @Test
    public void REF_13983_UT_038_MediaServiceAdapter_notifyPlayStatus_throwRemoteException()
            throws Exception {
        setInteranlStateOfAdapterVars(null, mAidlAudioCallbackEventsHandlerMock, null);
        Whitebox.setInternalState(MediaServiceAdapter.getInstance(), LAST_PLAY_STATUS_FIELD_NAME,
                IAudioManager.AudioPlaybackState.PLAYING);

        doThrow(RemoteException.class).when(mIFcaIAudioCallbackMock).
                onAudioPlaybackStatusChange(any());

        mMediaListenerImpl.notifyPlayStatus(Constants.PlayStatus.PAUSE);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NOTIFY_PLAYSTATUS_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_13983_UT_039_MediaServiceAdapter_notifyConnectionStatus_null()
            throws Exception {
        mMediaListenerImpl.notifyConnectionStatus(null);

        verify(mIFcaIAudioCallbackMock, never()).onConnectedAudioSourcesChanged(any());
    }

    @Test
    public void REF_13983_UT_040_MediaServiceAdapter_notifyConnectionStatus_connected()
            throws Exception {
        when(mDeviceConnectionInfoMock.getSourceType()).thenReturn(Constants.SourceType.BTA);
        when(mDeviceConnectionInfoMock.getConnectionStatus())
                .thenReturn(Constants.ConnectionStatus.CONNECTED);

        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);

        verify(mIFcaIAudioCallbackMock, never()).onConnectedAudioSourcesChanged(any());
    }

    @Test
    public void REF_13983_UT_041_MediaServiceAdapter_notifyConnectionStatus_all() throws Exception {
        for (int source : mMapSources.keySet()) {
            when(mDeviceConnectionInfoMock.getSourceType()).thenReturn(source);
            when(mDeviceConnectionInfoMock.getConnectionStatus())
                    .thenReturn(Constants.ConnectionStatus.DISCONNECTED);

            mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);
            verify(mIFcaIAudioCallbackMock)
                    .onConnectedAudioSourcesChanged(new String[]{mMapSources.get(source)});
            reset(mIFcaIAudioCallbackMock);
        }
    }

    @Test
    public void REF_13983_UT_042_MediaServiceAdapter_notifyConnectionStatus_alexa()
            throws Exception {
        // Alexa source is not supported by AudioManager, but can be returned from MediaService
        when(mDeviceConnectionInfoMock.getSourceType()).thenReturn(Constants.SourceType.ALEXA);
        when(mDeviceConnectionInfoMock.getConnectionStatus())
                .thenReturn(Constants.ConnectionStatus.DISCONNECTED);

        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);
        verify(mIFcaIAudioCallbackMock, never())
                .onConnectedAudioSourcesChanged(any());
    }

    @Test
    public void REF_13983_UT_043_MediaServiceAdapter_notifyConnectionStatus_RemoteException()
            throws Exception {
        when(mDeviceConnectionInfoMock.getSourceType()).thenReturn(Constants.SourceType.BTA);
        when(mDeviceConnectionInfoMock.getConnectionStatus())
                .thenReturn(Constants.ConnectionStatus.DISCONNECTED);

        doThrow(new RemoteException())
                .when(mIFcaIAudioCallbackMock).onConnectedAudioSourcesChanged(any());
        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_MEDIA_SERVICE_ADAPTER_NOTIFY_DISCONNECTED_SOURCE_REMOTE_EXCEPTION);
    }

    private void setUpIpodConnection(int source) {
        when(mDeviceConnectionInfoMock.getSourceType()).thenReturn(source);
        when(mDeviceConnectionInfoMock.getDeviceType()).thenReturn(Constants.DeviceType.IPOD);
        when(mDeviceConnectionInfoMock.getConnectionStatus())
                .thenReturn(Constants.ConnectionStatus.CONNECTED);
    }

    @Test
    public void REF_13983_UT_044_MediaServiceAdapter_notifyConnectionStatus_IPOD_connected()
            throws Exception {
        setUpIpodConnection(Constants.SourceType.USB1);

        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);
        verify(mIFcaIAudioCallbackMock, never()).onConnectedAudioSourcesChanged(any());

        when(mMediaServiceMock.getSourceItems())
                .thenReturn(mMapSources.keySet().stream().mapToInt(Integer::intValue).toArray());

        setConnectionStatusForSources(true,
            Constants.SourceType.USB1
        );

        String[] expected = {
            IAudioManager.VALUE_AUDIOSOURCE_IPOD
        };

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();
        assertArrayEquals(expected, res);
    }

    @Test
    public void REF_13983_UT_045_MediaServiceAdapter_notifyConnectionStatus_IPOD_disconnected()
            throws Exception {
        setUpIpodConnection(Constants.SourceType.USB1);
        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);

        when(mDeviceConnectionInfoMock.getConnectionStatus())
                .thenReturn(Constants.ConnectionStatus.DISCONNECTED);

        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);
        verify(mIFcaIAudioCallbackMock)
                .onConnectedAudioSourcesChanged(new String[]{IAudioManager.VALUE_AUDIOSOURCE_IPOD});

        when(mMediaServiceMock.getSourceItems())
                .thenReturn(mMapSources.keySet().stream().mapToInt(Integer::intValue).toArray());

        setConnectionStatusForSources(false,
            mMapSources.keySet().stream().mapToInt(Integer::intValue).toArray()
        );
        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();

        assertNull(res);
    }

    @Test
    public void REF_13983_UT_046_MediaServiceAdapter_notifyConnectionStatus_IPOD_two_connected()
            throws Exception {
        setUpIpodConnection(Constants.SourceType.USB1);

        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);
        verify(mIFcaIAudioCallbackMock, never()).onConnectedAudioSourcesChanged(any());

        setUpIpodConnection(Constants.SourceType.USB2);

        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);
        verify(mIFcaIAudioCallbackMock, never()).onConnectedAudioSourcesChanged(any());

        when(mMediaServiceMock.getSourceItems())
                .thenReturn(mMapSources.keySet().stream().mapToInt(Integer::intValue).toArray());
        setConnectionStatusForSources(true,
            Constants.SourceType.USB1,
            Constants.SourceType.USB2
        );

        String[] expected = {
            IAudioManager.VALUE_AUDIOSOURCE_IPOD,
            IAudioManager.VALUE_AUDIOSOURCE_IPOD
        };

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();
        assertArrayEquals(expected, res);
    }

    @Test
    public void REF_13983_UT_047_MediaServiceAdapter_notifyConnectionStatus_IPODandUSB_connected()
            throws Exception {
        when(mDeviceConnectionInfoMock.getSourceType()).thenReturn(Constants.SourceType.USB1);
        when(mDeviceConnectionInfoMock.getConnectionStatus())
                .thenReturn(Constants.ConnectionStatus.CONNECTED);
        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);

        setUpIpodConnection(Constants.SourceType.USB2);
        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);

        verify(mIFcaIAudioCallbackMock, never()).onConnectedAudioSourcesChanged(any());

        when(mMediaServiceMock.getSourceItems())
                .thenReturn(mMapSources.keySet().stream().mapToInt(Integer::intValue).toArray());
        setConnectionStatusForSources(true,
            Constants.SourceType.USB1,
            Constants.SourceType.USB2
        );

        String[] expected = {
            IAudioManager.VALUE_AUDIOSOURCE_IPOD,
            IAudioManager.VALUE_AUDIOSOURCE_USB1
        };

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();
        assertArrayEquals(expected, res);
    }

    @Test
    public void REF_13983_UT_048_MediaServiceAdapter_notifyConnectionStatus_IPOD_BT()
            throws Exception {
        setUpIpodConnection(Constants.SourceType.BTA);
        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);

        when(mMediaServiceMock.getSourceItems())
                .thenReturn(mMapSources.keySet().stream().mapToInt(Integer::intValue).toArray());
        setConnectionStatusForSources(true,
            Constants.SourceType.BTA
        );

        String[] expected = {
            IAudioManager.VALUE_AUDIOSOURCE_BT
        };

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();
        assertArrayEquals(expected, res);

        when(mDeviceConnectionInfoMock.getConnectionStatus())
                .thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);

        verify(mIFcaIAudioCallbackMock)
                .onConnectedAudioSourcesChanged(new String[]{IAudioManager.VALUE_AUDIOSOURCE_BT});
    }

    @Test
    public void REF_13983_UT_049_MediaServiceAdapter_notifyConnectionStatus_try2ndDeviceToSameUsb()
            throws Exception {
        when(mDeviceConnectionInfoMock.getConnectionStatus())
                .thenReturn(Constants.ConnectionStatus.CONNECTED);
        when(mDeviceConnectionInfoMock.getSourceType()).thenReturn(Constants.SourceType.USB1);

        when(mDeviceConnectionInfoMock.getDeviceType()).thenReturn(Constants.DeviceType.IPOD);
        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);

        when(mDeviceConnectionInfoMock.getDeviceType()).thenReturn(Constants.DeviceType.MTP);
        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);

        verify(mIFcaIAudioCallbackMock, never()).onConnectedAudioSourcesChanged(any());

        when(mMediaServiceMock.getSourceItems())
                .thenReturn(mMapSources.keySet().stream().mapToInt(Integer::intValue).toArray());
        setConnectionStatusForSources(true,
            Constants.SourceType.USB1
        );

        String[] expected = {
            IAudioManager.VALUE_AUDIOSOURCE_IPOD
        };

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();
        assertArrayEquals(expected, res);
    }

    @Test
    public void REF_13983_UT_050_MediaServiceAdapter_callNotOverridedMethods() throws Exception {
        mMediaListenerImpl.notifySourceStateInfo(mock(SourceStateInfo.class));
        mMediaListenerImpl.notifyTrackChange(mTrackInfoMock);
        mMediaListenerImpl.notifySeekChange(SOME_INTEGER, SOME_INTEGER);
        mMediaListenerImpl.notifyError(SOME_INTEGER);
        mMediaListenerImpl.notifyFavoriteChange(SOME_INTEGER_ARRAY);
        mMediaListenerImpl.notifyDBError();
        mMediaListenerImpl.notifyShuffleStatus(SOME_INTEGER);
        mMediaListenerImpl.notifyRepeatStatus(SOME_INTEGER);
        mMediaListenerImpl.notifyIndexingStatus(mock(MediaIndexingStatus.class));
        mMediaListenerImpl.notifyCategoryListItems(mock(BrowseList.class));
        mMediaListenerImpl.notifyFolderListItems(mock(BrowseList.class));
        mMediaListenerImpl.notifyCurrentTrackListItems(mock(BrowseList.class));
        mMediaListenerImpl.notifyAlbumArtChange(ALBUM);
        mMediaListenerImpl.notifyServiceReady(true);
        mMediaListenerImpl.notifyERestrictionStateChanged(SOME_INTEGER, SOME_INTEGER);
        mMediaListenerImpl.notifyPersonalAccountChange(SOME_INTEGER);
        mMediaListenerImpl.notifyBrowseCategoryListSize(SOME_INTEGER);
        mMediaListenerImpl.notifyMuteState(SOME_INTEGER);
        mMediaListenerImpl.notifyCameraStatus(SOME_INTEGER);
        mMediaListenerImpl.notifyVolumeChange(SOME_INTEGER, SOME_INTEGER);
        mMediaListenerImpl.notifyProjectionSourceActivated(true);
        mMediaListenerImpl.notifyAvailSearchCandicates(TRACK);
        mMediaListenerImpl.notifyBtNowPlayingChange();
        mMediaListenerImpl.notifyTopActivityChange(ARTIST);
        mMediaListenerImpl.notifyCurrentPlayListChanged();
        mMediaListenerImpl.notifyShortcutSwitchSourceType(SOME_INTEGER);
        mMediaListenerImpl.notifyEmergencyCallStatus(SOME_INTEGER);
        mMediaListenerImpl.notifyDabPresenceChanged(true);
        mMediaListenerImpl.notifyA2dpChange(SOME_INTEGER, SOME_INTEGER);
        mMediaListenerImpl.notifyLoadInitialBrowseScreen();
        mMediaListenerImpl.isMediaHmiAlive();
        mMediaListenerImpl.notifyKeySenseVolumeLimitStatus(SOME_INTEGER, SOME_INTEGER);
        mMediaListenerImpl.notifyKeySenseEntertainmentMuteStatus(SOME_INTEGER, SOME_INTEGER);
        mMediaListenerImpl.notifyLanguageChange();
        mMediaListenerImpl.notifyAuthStateChange(true);
        mMediaListenerImpl.notifyAlexaPresenceChange(SOME_INTEGER);
        mMediaListenerImpl.notifyMspLogoChange(GENRE);
        mMediaListenerImpl.notifyControllerChanged(mock(ControllerList.class));
        mMediaListenerImpl.notifyThumbDownState(true);
        mMediaListenerImpl.notifyThumbUpState(true);
        mMediaListenerImpl.notifyConfigurationChange();
    }

    @Test
    public void REF_13983_UT_051_MediaServiceAdapter_getConnectedAudioSources_fullListEmpty()
            throws Exception {
        when(mDeviceConnectionInfoMock.getSourceType()).thenReturn(Constants.SourceType.USB1);
        when(mDeviceConnectionInfoMock.getDeviceType()).thenReturn(Constants.DeviceType.IPOD);
        when(mDeviceConnectionInfoMock.getConnectionStatus()).
                thenReturn(Constants.ConnectionStatus.CONNECTED);

        mMediaListenerImpl.notifyConnectionStatus(mDeviceConnectionInfoMock);

        when(mMediaServiceMock.getConnectionStatus(anyInt())).
                thenReturn(Constants.ConnectionStatus.CONNECTED);
        when(mMediaServiceMock.getSourceItems()).thenReturn(new int[]{});

        String[] res = MediaServiceAdapter.getInstance().getConnectedAudioSources();
        assertNull(res);
    }

    @Test
    public void REF_13983_UT_052_MediaServiceAdapter_getAudioPlaybackStatus_jsonException()
            throws Exception {
        when(mMediaServiceMock.getCurrentTrackInfo()).thenReturn(mTrackInfoMock);
        when(mTrackInfoMock.getMediaMetaData()).thenReturn(mMediaMetaDataMock);

        whenNew(JSONObject.class).withAnyArguments().thenReturn(mJSONObjectMock);
        doThrow(JSONException.class).when(mJSONObjectMock).put(anyString(), any());

        /*
         * the test is just for coverage, because in this case an exception is not possible,
         * but the compiler requires it to be caught
         */
        MediaServiceAdapter.getInstance().getAudioPlaybackStatus();
    }

}
