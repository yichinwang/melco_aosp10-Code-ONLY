/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.location.Location;
import android.os.Handler;
import android.os.Binder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnect.managers.IAudioManager;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioService;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.SiriusXMServiceAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.SiriusXMServiceAdapter.SiriusXMServiceCallbackImpl;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import org.json.JSONObject;
import org.json.JSONException;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, SiriusXMServiceAdapter.class, Binder.class, AospAdapter.class,
        ParcelRadioDataSystem.class, Handler.class, AudioModeManagerAdapter.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SiriusXMServiceAdapterTest {

    private final String RADIO_ID = "some id";
    private final String CHANNEL_NUMBER_STR = "12";
    private final String EMPTY_STRING = "";
    private final String META_INFO_KEY_NAME_TYPE = "type";
    private final String META_INFO_KEY_NAME_ARTIST = "artist";
    private final String META_INFO_KEY_NAME_ALBUM = "album";
    private final String META_INFO_KEY_NAME_TRACK_TITLE = "track_title";
    private final String META_INFO_KEY_NAME_GENRE = "genre";
    private final String BOOLEAN_TIMEOUT_ACTIVE_FIELD = "mRadioStationDataChangeTimeoutActive";

    private final long CHANNEL_NUMBER = 12;
    private final long RADIO_STATION_CHANGE_NOTIFICATION_TIMEOUT_MS = 2000;

    private SiriusXMServiceAdapter mSiriusXMServiceAdapter;

    @Mock RemoteCallbackList mRemoteCallbackListMock;
    @Mock Handler mHandlerMock;
    @Mock ISiriusxmServiceInterface mISiriusxmServiceInterfaceMock;
    @Mock ScheduledExecutorService mScheduledExecutorServiceMock;
    @Mock ChannelInfo mChannelInfoMock;
    @Mock MetadataInfo mMetadataInfoMock;
    @Mock ParcelRadioDataSystem mParcelRadioDataSystemMock;
    @Mock AospAdapter mAospAdapterMock;
    @Mock Location mLocationMock;
    @Mock AudioModeManagerAdapter mAudioModeManagerAdapterMock;
    @Mock IFcaIAudioCallback mIFcaIAudioCallbackMock;
    @Mock JSONObject mJSONObjectMock;

    @Captor private ArgumentCaptor<Runnable> mRunnableCaptor;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);
        mockStatic(AospAdapter.class);
        mockStatic(AudioModeManagerAdapter.class);

        when(AospAdapter.getInstance()).thenReturn(mAospAdapterMock);
        when(AudioModeManagerAdapter.getInstance()).thenReturn(mAudioModeManagerAdapterMock);

        mSiriusXMServiceAdapter = SiriusXMServiceAdapter.getInstance();
    }

    private void setAdapterInternalState(ISiriusxmServiceInterface serviceInterface,
            Handler handler, ScheduledExecutorService executor) {
        Whitebox.setInternalState(mSiriusXMServiceAdapter, "mSiriusXMService", serviceInterface);
        Whitebox.setInternalState(
                mSiriusXMServiceAdapter, "mAidlAudioCallbackEventsHandler", handler);
        Whitebox.setInternalState(
                SiriusXMServiceAdapter.class, "sRadioStationDataChangeThreadPool", executor);
    }

    private String getJsonString(String artist, String album, String title, String genre)
            throws Exception {
        JSONObject res = new JSONObject();

        res.put(META_INFO_KEY_NAME_ARTIST,
                    new JSONObject().put(META_INFO_KEY_NAME_TYPE, artist));
        res.put(META_INFO_KEY_NAME_ALBUM,
                new JSONObject().put(META_INFO_KEY_NAME_TYPE, album));
        res.put(META_INFO_KEY_NAME_TRACK_TITLE,
                new JSONObject().put(META_INFO_KEY_NAME_TYPE, title));
        res.put(META_INFO_KEY_NAME_GENRE,
                new JSONObject().put(META_INFO_KEY_NAME_TYPE, genre));

        return res.toString();
    }

    @Test
    public void REF_13983_UT_001_SiriusXMServiceAdapter_getInstance() {
        assertNotNull(SiriusXMServiceAdapter.getInstance());
    }

    @Test
    public void REF_13983_UT_002_SiriusXMServiceAdapter_initializeCallback() {
        mSiriusXMServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);
    }

    @Test
    public void REF_13983_UT_003_SiriusXMServiceAdapter_initializeConnection() throws Exception {
        setAdapterInternalState(null, null, null);

        mockStatic(Executors.class);
        when(Executors.newSingleThreadScheduledExecutor()).thenReturn(
                mScheduledExecutorServiceMock);
        assertTrue(mSiriusXMServiceAdapter.initializeConnection(mISiriusxmServiceInterfaceMock));
        verify(mISiriusxmServiceInterfaceMock ,never()).removeTunerCallback(any());
    }

    @Test
    public void REF_13983_UT_004_SiriusXMServiceAdapter_initializeConnection_adapterAlreadyInit()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        mockStatic(Executors.class);
        when(Executors.newSingleThreadScheduledExecutor()).thenReturn(
                mScheduledExecutorServiceMock);
        assertTrue(mSiriusXMServiceAdapter.initializeConnection(mISiriusxmServiceInterfaceMock));
        verify(mISiriusxmServiceInterfaceMock).removeTunerCallback(any());
    }

    @Test
    public void REF_13983_UT_005_SiriusXMServiceAdapter_initializeConnection_throwRemoteException()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, null, null);

        mockStatic(Executors.class);
        when(Executors.newSingleThreadScheduledExecutor()).thenReturn(
                mScheduledExecutorServiceMock);
        doThrow(RemoteException.class).when(mISiriusxmServiceInterfaceMock).addTunerCallback(any());
        assertFalse(mSiriusXMServiceAdapter.initializeConnection(mISiriusxmServiceInterfaceMock));
        verifyStatic(MLog.class);
        MLog.e(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_ADD_TUNER_CB_REMOTE_EXCEPTION_SXM);
    }

    @Test
    public void REF_13983_UT_006_SiriusXMServiceAdapter_terminateConnection_throwRemoteException()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        doThrow(RemoteException.class).when(mISiriusxmServiceInterfaceMock).
                removeTunerCallback(any());
        assertTrue(mSiriusXMServiceAdapter.terminateConnection());
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_REMOVE_TUNER_CB_REMOTE_EXCEPTION_SXM);
    }

    @Test
    public void REF_13983_UT_007_SiriusXMServiceAdapter_terminateConnection_alreadyTerminate()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock, null);

        assertTrue(mSiriusXMServiceAdapter.terminateConnection());
        verify(mISiriusxmServiceInterfaceMock, never()).removeTunerCallback(any());
    }

    @Test
    public void REF_13983_UT_008_SiriusXMServiceAdapter_getCurrentRadioDataStation()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        whenNew(ParcelRadioDataSystem.class).withNoArguments().
                thenReturn(mParcelRadioDataSystemMock);

        when(mISiriusxmServiceInterfaceMock.getCurrentChannelInfo()).thenReturn(mChannelInfoMock);
        when(mISiriusxmServiceInterfaceMock.getCurrentMetaData()).thenReturn(mMetadataInfoMock);
        when(mISiriusxmServiceInterfaceMock.getCurrentSignalAvailability()).thenReturn(true);
        when(mChannelInfoMock.getDisplayChannelName()).thenReturn(RADIO_ID);
        when(mChannelInfoMock.getChannelNumber()).thenReturn(CHANNEL_NUMBER);
        when(mMetadataInfoMock.getArtistName()).thenReturn(META_INFO_KEY_NAME_ARTIST);
        when(mMetadataInfoMock.getTrackName()).thenReturn(META_INFO_KEY_NAME_TRACK_TITLE);
        when(mAospAdapterMock.getCurrentLocation(anyLong())).thenReturn(mLocationMock);

        assertNotNull(mSiriusXMServiceAdapter.getCurrentRadioDataStation());
        verify(mParcelRadioDataSystemMock).setRadioID(RADIO_ID);
        verify(mParcelRadioDataSystemMock).setProgramID(CHANNEL_NUMBER_STR);
        verify(mParcelRadioDataSystemMock).setAudioMetadata(getJsonString(
                META_INFO_KEY_NAME_ARTIST, EMPTY_STRING,
                META_INFO_KEY_NAME_TRACK_TITLE, EMPTY_STRING));
    }

    @Test
    public void REF_13983_UT_009_SiriusXMServiceAdapter_getCurrentRadioDataStation_locationNull()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        whenNew(ParcelRadioDataSystem.class).withNoArguments().
                thenReturn(mParcelRadioDataSystemMock);

        when(mISiriusxmServiceInterfaceMock.getCurrentChannelInfo()).thenReturn(mChannelInfoMock);
        when(mISiriusxmServiceInterfaceMock.getCurrentMetaData()).thenReturn(mMetadataInfoMock);
        when(mISiriusxmServiceInterfaceMock.getCurrentSignalAvailability()).thenReturn(true);
        when(mChannelInfoMock.getDisplayChannelName()).thenReturn(RADIO_ID);
        when(mChannelInfoMock.getChannelNumber()).thenReturn(CHANNEL_NUMBER);
        when(mMetadataInfoMock.getArtistName()).thenReturn(META_INFO_KEY_NAME_ARTIST);
        when(mMetadataInfoMock.getTrackName()).thenReturn(META_INFO_KEY_NAME_TRACK_TITLE);
        when(mAospAdapterMock.getCurrentLocation(anyLong())).thenReturn(null);

        assertNotNull(mSiriusXMServiceAdapter.getCurrentRadioDataStation());
        verify(mParcelRadioDataSystemMock).setRadioID(RADIO_ID);
        verify(mParcelRadioDataSystemMock).setProgramID(CHANNEL_NUMBER_STR);
        verify(mParcelRadioDataSystemMock).setAudioMetadata(getJsonString(
                META_INFO_KEY_NAME_ARTIST, EMPTY_STRING,
                META_INFO_KEY_NAME_TRACK_TITLE, EMPTY_STRING));
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_LOCATION_FIX_IS_NOT_DETERMINED_ON_RDS_REQUEST);
    }

    @Test
    public void REF_13983_UT_010_SiriusXMServiceAdapter_getCurrentRadioDataStation_RdsNotAvailable()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        when(mISiriusxmServiceInterfaceMock.getCurrentChannelInfo()).thenReturn(mChannelInfoMock);
        when(mISiriusxmServiceInterfaceMock.getCurrentMetaData()).thenReturn(mMetadataInfoMock);
        doThrow(RemoteException.class).when(mISiriusxmServiceInterfaceMock).
                getCurrentSignalAvailability();

        assertNull(mSiriusXMServiceAdapter.getCurrentRadioDataStation());
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_GET_SIG_AVAILABILITY_REMOTE_EXC_SXM);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_GET_RDS_NOT_AVAILABLE_SXM);
    }

    @Test
    public void REF_13983_UT_011_SiriusXMServiceAdapter_getCurrentRadioDataStation_metaInfoNull()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        when(mISiriusxmServiceInterfaceMock.getCurrentChannelInfo()).thenReturn(null);
        when(mISiriusxmServiceInterfaceMock.getChannelInfoForDirectTune()).thenReturn(
                mChannelInfoMock);
        doThrow(RemoteException.class).when(mISiriusxmServiceInterfaceMock).getCurrentMetaData();

        assertNull(mSiriusXMServiceAdapter.getCurrentRadioDataStation());
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_FETCHED_META_INFO_REMOTE_EXC_SXM);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_FETCHED_META_INFO_IS_NULL_SXM);
    }

    @Test
    public void REF_13983_UT_012_SiriusXMServiceAdapter_getCurrentRadioDataStation_channelInfoNull()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        doThrow(RemoteException.class).when(mISiriusxmServiceInterfaceMock).getCurrentChannelInfo();

        assertNull(mSiriusXMServiceAdapter.getCurrentRadioDataStation());
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_FETCHED_CHANNEL_INFO_REMOTE_EXC_SXM);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_FETCHED_CHANNEL_INFO_IS_NULL_SXM);
    }

    @Test
    public void REF_13983_UT_013_SiriusXMServiceAdapter_getCurrentRadioDataStation_adapterNotInit()
            throws Exception {
        setAdapterInternalState(null, null, null);

        assertNull(mSiriusXMServiceAdapter.getCurrentRadioDataStation());
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_SIRIUSXM_SERVICE_BINDER_IS_NULL);
    }

    @Test
    public void REF_13983_UT_014_SiriusXMServiceAdapter_onNotifyChannelChange_NotificationReset()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);
        AtomicBoolean boo = new AtomicBoolean(false);
        Whitebox.setInternalState(mSiriusXMServiceAdapter, BOOLEAN_TIMEOUT_ACTIVE_FIELD, boo);
        mSiriusXMServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);

        SiriusXMServiceCallbackImpl callback =
                mSiriusXMServiceAdapter. new SiriusXMServiceCallbackImpl();

        doAnswer(inv -> {
            Runnable r = (Runnable) inv.getArgument(0);
            r.run();
            return null;
        }).when(mHandlerMock).post(any(Runnable.class));
        whenNew(ParcelRadioDataSystem.class).withNoArguments().
                thenReturn(mParcelRadioDataSystemMock);
        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).
                thenReturn(IAudioManager.VALUE_AUDIOSOURCE_SXM);
        when(mISiriusxmServiceInterfaceMock.getCurrentMetaData()).thenReturn(mMetadataInfoMock);
        when(mISiriusxmServiceInterfaceMock.getCurrentSignalAvailability()).thenReturn(true);
        when(mChannelInfoMock.getDisplayChannelName()).thenReturn(RADIO_ID);
        when(mChannelInfoMock.getChannelNumber()).thenReturn(CHANNEL_NUMBER);
        when(mMetadataInfoMock.getArtistName()).thenReturn(META_INFO_KEY_NAME_ARTIST);
        when(mMetadataInfoMock.getTrackName()).thenReturn(META_INFO_KEY_NAME_TRACK_TITLE);
        when(mAospAdapterMock.getCurrentLocation(anyLong())).thenReturn(null);
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaIAudioCallbackMock);
        when(mScheduledExecutorServiceMock.isShutdown()).thenReturn(false);

        callback.onNotifyChannelChange(mChannelInfoMock);

        verifyStatic(MLog.class);
        MLog.i(eq(FcaAudioServiceLog.FUNC_ID),
                eq(FcaAudioServiceLog.LOG_ID_RESULTING_RDS_OBJECT), anyString());
        verify(mScheduledExecutorServiceMock).schedule(mRunnableCaptor.capture(),
                eq(RADIO_STATION_CHANGE_NOTIFICATION_TIMEOUT_MS), eq(TimeUnit.MILLISECONDS));

        Runnable obj = mRunnableCaptor.getValue();
        obj.run();
        verifyStatic(MLog.class);
        MLog.d(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_RDS_TIMEOUT_EXPIRED);
    }

    @Test
    public void REF_13983_UT_015_SiriusXMServiceAdapter_onNotifyChannelChange_RemoteException()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);
        AtomicBoolean boo = new AtomicBoolean(false);
        Whitebox.setInternalState(mSiriusXMServiceAdapter, BOOLEAN_TIMEOUT_ACTIVE_FIELD, boo);
        mSiriusXMServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);

        SiriusXMServiceCallbackImpl callback =
                mSiriusXMServiceAdapter. new SiriusXMServiceCallbackImpl();

        doAnswer(inv -> {
            Runnable r = (Runnable) inv.getArgument(0);
            r.run();
            return null;
        }).when(mHandlerMock).post(any(Runnable.class));
        whenNew(ParcelRadioDataSystem.class).withNoArguments().
                thenReturn(mParcelRadioDataSystemMock);
        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).
                thenReturn(IAudioManager.VALUE_AUDIOSOURCE_SXM);
        when(mISiriusxmServiceInterfaceMock.getCurrentMetaData()).thenReturn(mMetadataInfoMock);
        when(mISiriusxmServiceInterfaceMock.getCurrentSignalAvailability()).thenReturn(true);
        when(mChannelInfoMock.getDisplayChannelName()).thenReturn(RADIO_ID);
        when(mChannelInfoMock.getChannelNumber()).thenReturn(CHANNEL_NUMBER);
        when(mMetadataInfoMock.getArtistName()).thenReturn(META_INFO_KEY_NAME_ARTIST);
        when(mMetadataInfoMock.getTrackName()).thenReturn(META_INFO_KEY_NAME_TRACK_TITLE);
        when(mAospAdapterMock.getCurrentLocation(anyLong())).thenReturn(null);
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaIAudioCallbackMock);
        doThrow(RemoteException.class).when(mIFcaIAudioCallbackMock).
                onRadioDataStationChange(any());
        when(mScheduledExecutorServiceMock.isShutdown()).thenReturn(true);

        callback.onNotifyChannelChange(mChannelInfoMock);

        verifyStatic(MLog.class);
        MLog.i(eq(FcaAudioServiceLog.FUNC_ID),
                eq(FcaAudioServiceLog.LOG_ID_RESULTING_RDS_OBJECT), anyString());
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_BROADCAST_RDS_UPDATE_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_13983_UT_016_SiriusXMServiceAdapter_onNotifyChannelChange_ExecutorNull()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock, null);
        AtomicBoolean boo = new AtomicBoolean(false);
        Whitebox.setInternalState(mSiriusXMServiceAdapter, BOOLEAN_TIMEOUT_ACTIVE_FIELD, boo);
        mSiriusXMServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);

        SiriusXMServiceCallbackImpl callback =
                mSiriusXMServiceAdapter. new SiriusXMServiceCallbackImpl();

        doAnswer(inv -> {
            Runnable r = (Runnable) inv.getArgument(0);
            r.run();
            return null;
        }).when(mHandlerMock).post(any(Runnable.class));
        whenNew(ParcelRadioDataSystem.class).withNoArguments().
                thenReturn(mParcelRadioDataSystemMock);
        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).
                thenReturn(IAudioManager.VALUE_AUDIOSOURCE_SXM);
        when(mISiriusxmServiceInterfaceMock.getCurrentMetaData()).thenReturn(mMetadataInfoMock);
        when(mISiriusxmServiceInterfaceMock.getCurrentSignalAvailability()).thenReturn(true);
        when(mChannelInfoMock.getDisplayChannelName()).thenReturn(RADIO_ID);
        when(mChannelInfoMock.getChannelNumber()).thenReturn(CHANNEL_NUMBER);
        when(mMetadataInfoMock.getArtistName()).thenReturn(META_INFO_KEY_NAME_ARTIST);
        when(mMetadataInfoMock.getTrackName()).thenReturn(META_INFO_KEY_NAME_TRACK_TITLE);
        when(mAospAdapterMock.getCurrentLocation(anyLong())).thenReturn(null);
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(0);

        callback.onNotifyChannelChange(mChannelInfoMock);

        verifyStatic(MLog.class);
        MLog.i(eq(FcaAudioServiceLog.FUNC_ID),
                eq(FcaAudioServiceLog.LOG_ID_RESULTING_RDS_OBJECT), anyString());
    }

    @Test
    public void REF_13983_UT_017_SiriusXMServiceAdapter_onNotifyChannelChange_audioSourceInconSxm()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock, null);
        AtomicBoolean boo = new AtomicBoolean(false);
        Whitebox.setInternalState(mSiriusXMServiceAdapter, BOOLEAN_TIMEOUT_ACTIVE_FIELD, boo);
        mSiriusXMServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);

        SiriusXMServiceCallbackImpl callback =
                mSiriusXMServiceAdapter. new SiriusXMServiceCallbackImpl();

        doAnswer(inv -> {
            Runnable r = (Runnable) inv.getArgument(0);
            r.run();
            return null;
        }).when(mHandlerMock).post(any(Runnable.class));

        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).
                thenReturn(IAudioManager.VALUE_AUDIOSOURCE_FM);

        callback.onNotifyChannelChange(mChannelInfoMock);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_GET_AUDIO_SRC_INONSISTENT_SXM);
        verifyStatic(MLog.class);
        MLog.d(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_RDS_NOTIFICATION_IS_RESTRAINED_DUE_TO_TIMEOUT);
    }

    @Test
    public void REF_13983_UT_018_SiriusXMServiceAdapter_onNotifyChannelChange_audioSourceNull()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock, null);
        AtomicBoolean boo = new AtomicBoolean(false);
        Whitebox.setInternalState(mSiriusXMServiceAdapter, BOOLEAN_TIMEOUT_ACTIVE_FIELD, boo);
        mSiriusXMServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);

        SiriusXMServiceCallbackImpl callback =
                mSiriusXMServiceAdapter. new SiriusXMServiceCallbackImpl();

        doAnswer(inv -> {
            Runnable r = (Runnable) inv.getArgument(0);
            r.run();
            return null;
        }).when(mHandlerMock).post(any(Runnable.class));

        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(null);

        callback.onNotifyChannelChange(mChannelInfoMock);

        verifyStatic(MLog.class);
        MLog.d(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_RDS_NOTIFICATION_IS_RESTRAINED_DUE_TO_TIMEOUT);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_GET_AUDIO_SRC_INONSISTENT_SXM);
    }

    @Test
    public void REF_13983_UT_019_SiriusXMServiceAdapter_onNotifyChannelChange_timeoutActive()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock, null);
        AtomicBoolean boo = new AtomicBoolean(true);
        Whitebox.setInternalState(mSiriusXMServiceAdapter, BOOLEAN_TIMEOUT_ACTIVE_FIELD, boo);
        mSiriusXMServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);

        SiriusXMServiceCallbackImpl callback =
                mSiriusXMServiceAdapter. new SiriusXMServiceCallbackImpl();

        doAnswer(inv -> {
            Runnable r = (Runnable) inv.getArgument(0);
            r.run();
            return null;
        }).when(mHandlerMock).post(any(Runnable.class));

        callback.onNotifyChannelChange(mChannelInfoMock);

        verifyStatic(MLog.class);
        MLog.d(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_RDS_NOTIFICATION_IS_RESTRAINED_DUE_TO_TIMEOUT);
    }

    @Test
    public void REF_13983_UT_020_SiriusXMServiceAdapter_onNotifyChannelChange_fetchedChannelIsNull()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock, null);
        AtomicBoolean boo = new AtomicBoolean(false);
        Whitebox.setInternalState(mSiriusXMServiceAdapter, BOOLEAN_TIMEOUT_ACTIVE_FIELD, boo);
        mSiriusXMServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);

        SiriusXMServiceCallbackImpl callback =
                mSiriusXMServiceAdapter. new SiriusXMServiceCallbackImpl();

        doAnswer(inv -> {
            Runnable r = (Runnable) inv.getArgument(0);
            r.run();
            return null;
        }).when(mHandlerMock).post(any(Runnable.class));
        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).
                thenReturn(IAudioManager.VALUE_AUDIOSOURCE_SXM);

        callback.onNotifyChannelChange(null);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_FETCHED_CHANNEL_INFO_IS_NULL_SXM);
    }

    @Test
    public void REF_13983_UT_021_SiriusXMServiceAdapter_getCurrentRadioDataStation_jsonException()
            throws Exception {
        setAdapterInternalState(mISiriusxmServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        whenNew(ParcelRadioDataSystem.class).withNoArguments().
                thenReturn(mParcelRadioDataSystemMock);

        when(mISiriusxmServiceInterfaceMock.getCurrentChannelInfo()).thenReturn(mChannelInfoMock);
        when(mISiriusxmServiceInterfaceMock.getCurrentMetaData()).thenReturn(mMetadataInfoMock);
        when(mISiriusxmServiceInterfaceMock.getCurrentSignalAvailability()).thenReturn(true);

        whenNew(JSONObject.class).withAnyArguments().thenReturn(mJSONObjectMock);
        doThrow(JSONException.class).when(mJSONObjectMock).put(anyString(), any());

        /*
         * the test is just for coverage, because in this case an exception is not possible,
         * but the compiler requires it to be caught
         */
        mSiriusXMServiceAdapter.getCurrentRadioDataStation();
    }

}
