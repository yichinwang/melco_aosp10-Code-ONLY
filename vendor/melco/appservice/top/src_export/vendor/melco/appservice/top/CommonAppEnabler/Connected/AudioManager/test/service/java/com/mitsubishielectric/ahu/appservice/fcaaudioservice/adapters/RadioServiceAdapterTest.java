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
import static org.mockito.Mockito.anyDouble;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.location.Location;
import android.os.Binder;
import android.os.Handler;
import android.os.RemoteException;
import android.os.RemoteCallbackList;

import com.fca.uconnect.managers.IAudioManager;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AudioModeManagerAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.RadioServiceAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.RadioServiceAdapter.RadioServiceCallbackImpl;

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

import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, RadioServiceAdapter.class, Binder.class, ParcelRadioDataSystem.class,
        AospAdapter.class, AudioModeManagerAdapter.class, Handler.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class RadioServiceAdapterTest {

    private final int SOME_FREQUENCY = 13;
    private final int SOME_BROADCAST_ID = 523;
    private final long RADIO_STATION_CHANGE_NOTIFICATION_TIMEOUT_MS = 2000;
    private final long SOME_UNIX_TIME = 532523;
    private final double SOME_LATITUDE = 3.423;
    private final double SOME_LONGITUDE = 432.123;

    private final String SOME_FREQUENCY_STR = "13";
    private final String SOME_BROADCAST_ID_STR = "523";
    private final String SOME_STATION_NAME = "hitFm";
    private final String EMPTY_STRING = "";
    private final String META_INFO_KEY_NAME_TYPE = "type";
    private final String META_INFO_KEY_NAME_ARTIST = "artist";
    private final String META_INFO_KEY_NAME_ALBUM = "album";
    private final String META_INFO_KEY_NAME_TRACK_TITLE = "track_title";
    private final String META_INFO_KEY_NAME_GENRE = "genre";
    private final String RADIO_ID = "id";
    private final String RS_CHANGE_TIMEOUT_ACTIVE_FILED = "mOnCurrenRsChangeTimeoutActive";

    @Mock IRadioServiceInterface mIRadioServiceInterfaceMock;
    @Mock Handler mHandlerMock;
    @Mock ScheduledExecutorService mScheduledExecutorServiceMock;
    @Mock RemoteCallbackList mRemoteCallbackListMock;
    @Mock StationInfo mStationInfoMock;
    @Mock MetaInfo mMetaInfoMock;
    @Mock ParcelRadioDataSystem mParcelRadioDataSystemMock;
    @Mock AospAdapter mAospAdapterMock;
    @Mock Location mLocationMock;
    @Mock DabComponentInfo mDabComponentInfoMock;
    @Mock DabServiceInfo mDabServiceInfoMock;
    @Mock AudioModeManagerAdapter mAudioModeManagerAdapterMock;
    @Mock IFcaIAudioCallback mIFcaIAudioCallbackMock;
    @Mock JSONObject mJSONObjectMock;

    @Captor private ArgumentCaptor<Runnable> mRunnableCaptor;

    private RadioServiceAdapter mRadioServiceAdapter;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);
        mockStatic(AospAdapter.class);
        mockStatic(AudioModeManagerAdapter.class);
        when(AospAdapter.getInstance()).thenReturn(mAospAdapterMock);
        when(AudioModeManagerAdapter.getInstance()).thenReturn(mAudioModeManagerAdapterMock);

        mRadioServiceAdapter = RadioServiceAdapter.getInstance();
    }

    private void setAdapterInternalState(IRadioServiceInterface serviceInterface, Handler handler,
            ScheduledExecutorService executor) {
        Whitebox.setInternalState(mRadioServiceAdapter, "mRadioService", serviceInterface);
        Whitebox.setInternalState(mRadioServiceAdapter, "mAidlAudioCallbackEventsHandler", handler);
        Whitebox.setInternalState(
                RadioServiceAdapter.class, "sOnCurrenRsChangeThreadPool", executor);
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

    private void setupGetCurrentRadioDataStationTest(int bandMode) throws Exception {
        setAdapterInternalState(mIRadioServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        whenNew(ParcelRadioDataSystem.class).withNoArguments().thenReturn(
                mParcelRadioDataSystemMock);

        when(mIRadioServiceInterfaceMock.getCurrentStationInfo()).thenReturn(mStationInfoMock);
        when(mStationInfoMock.getBandMode()).thenReturn(bandMode);
        when(mStationInfoMock.getReception()).thenReturn(RadioConstants.Reception.RECEPTION_VALID);
        when(mIRadioServiceInterfaceMock.getCurrentMetaData()).thenReturn(mMetaInfoMock);
        when(mAospAdapterMock.getCurrentUnixTime()).thenReturn(SOME_UNIX_TIME);
        when(mAospAdapterMock.getCurrentLocation(SOME_UNIX_TIME)).thenReturn(null);
        when(mStationInfoMock.getBroadcastId()).thenReturn(SOME_BROADCAST_ID);
    }

    @Test
    public void REF_13983_UT_001_RadioServiceAdapter_getInstance() {
        assertNotNull(RadioServiceAdapter.getInstance());
    }

    @Test
    public void REF_13983_UT_002_RadioServiceAdapter_initializeConnection() throws Exception {
        setAdapterInternalState(null, null, null);

        assertTrue(mRadioServiceAdapter.initializeConnection(mIRadioServiceInterfaceMock));
        verify(mIRadioServiceInterfaceMock, never()).removeTunerCallback(any());
    }

    @Test
    public void REF_13983_UT_003_RadioServiceAdapter_initializeConnection_adapterInitAndException()
            throws Exception {
        setAdapterInternalState(mIRadioServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        doThrow(RemoteException.class).when(mIRadioServiceInterfaceMock).addTunerCallback(any());

        assertFalse(mRadioServiceAdapter.initializeConnection(mIRadioServiceInterfaceMock));
        verify(mIRadioServiceInterfaceMock).removeTunerCallback(any());
        verifyStatic(MLog.class);
        MLog.e(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_ADD_TUNER_CB_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_13983_UT_004_RadioServiceAdapter_terminateConnection_adapterNotInit()
            throws Exception {
        setAdapterInternalState(mIRadioServiceInterfaceMock, null, null);

        assertTrue(mRadioServiceAdapter.terminateConnection());
        verify(mIRadioServiceInterfaceMock, never()).removeTunerCallback(any());
    }

    @Test
    public void REF_13983_UT_005_RadioServiceAdapter_terminateConnection_throwRemoteException()
            throws Exception {
        setAdapterInternalState(mIRadioServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        doThrow(RemoteException.class).when(mIRadioServiceInterfaceMock).removeTunerCallback(any());

        assertTrue(mRadioServiceAdapter.terminateConnection());
        verify(mIRadioServiceInterfaceMock).removeTunerCallback(any());
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_REMOVE_TUNER_CB_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_13983_UT_006_RadioServiceAdapter_initializeCallback() {
        mRadioServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);
    }

    @Test
    public void REF_13983_UT_007_RadioServiceAdapter_getCurrentRadioDataStation_AM()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_AM);

        when(mStationInfoMock.getFrequency()).thenReturn(SOME_FREQUENCY);
        when(mAospAdapterMock.getCurrentLocation(SOME_UNIX_TIME)).thenReturn(mLocationMock);
        when(mLocationMock.getLatitude()).thenReturn(SOME_LATITUDE);
        when(mLocationMock.getLongitude()).thenReturn(SOME_LONGITUDE);

        mRadioServiceAdapter.getCurrentRadioDataStation(IAudioManager.VALUE_AUDIOSOURCE_AM);
        verify(mParcelRadioDataSystemMock).setRadioID(SOME_FREQUENCY_STR);
        verify(mParcelRadioDataSystemMock).setProgramID(SOME_FREQUENCY_STR);
        verify(mParcelRadioDataSystemMock).setAudioMetadata(
                getJsonString(EMPTY_STRING, EMPTY_STRING, EMPTY_STRING, EMPTY_STRING));
        verify(mParcelRadioDataSystemMock).setRequestTime(SOME_UNIX_TIME);
        verify(mParcelRadioDataSystemMock).setGPSLatitude(SOME_LATITUDE);
        verify(mParcelRadioDataSystemMock).setGPSLongitude(SOME_LONGITUDE);
    }

    @Test
    public void REF_13983_UT_008_RadioServiceAdapter_getCurrentRadioDataStation_FM()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_FM);

        when(mStationInfoMock.getStationName()).thenReturn(SOME_STATION_NAME);
        when(mMetaInfoMock.getArtist()).thenReturn(META_INFO_KEY_NAME_ARTIST);
        when(mMetaInfoMock.getAlbum()).thenReturn(META_INFO_KEY_NAME_ALBUM);
        when(mMetaInfoMock.getTitle()).thenReturn(META_INFO_KEY_NAME_TRACK_TITLE);
        when(mMetaInfoMock.getGenre()).thenReturn(META_INFO_KEY_NAME_GENRE);

        mRadioServiceAdapter.getCurrentRadioDataStation(IAudioManager.VALUE_AUDIOSOURCE_FM);
        verify(mParcelRadioDataSystemMock).setRadioID(SOME_STATION_NAME);
        verify(mParcelRadioDataSystemMock).setProgramID(SOME_BROADCAST_ID_STR);
        verify(mParcelRadioDataSystemMock).setAudioMetadata(getJsonString(
                META_INFO_KEY_NAME_ARTIST, META_INFO_KEY_NAME_ALBUM,
                META_INFO_KEY_NAME_TRACK_TITLE, META_INFO_KEY_NAME_GENRE));
        verify(mParcelRadioDataSystemMock).setRequestTime(SOME_UNIX_TIME);
        verify(mParcelRadioDataSystemMock, never()).setGPSLatitude(anyDouble());
        verify(mParcelRadioDataSystemMock, never()).setGPSLongitude(anyDouble());
    }

    @Test
    public void REF_13983_UT_009_RadioServiceAdapter_getCurrentRadioDataStation_DAB()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_DAB);

        when(mStationInfoMock.getDabComponentInfo()).thenReturn(mDabComponentInfoMock);
        when(mStationInfoMock.getDabServiceInfo()).thenReturn(mDabServiceInfoMock);
        when(mDabComponentInfoMock.getSCIdSType()).thenReturn(
                RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARY);
        when(mDabServiceInfoMock.getLabel()).thenReturn(RADIO_ID);
        when(mMetaInfoMock.getArtist()).thenReturn(META_INFO_KEY_NAME_ARTIST);
        when(mMetaInfoMock.getAlbum()).thenReturn(META_INFO_KEY_NAME_ALBUM);
        when(mMetaInfoMock.getTitle()).thenReturn(META_INFO_KEY_NAME_TRACK_TITLE);
        when(mMetaInfoMock.getGenre()).thenReturn(META_INFO_KEY_NAME_GENRE);

        mRadioServiceAdapter.getCurrentRadioDataStation(IAudioManager.VALUE_AUDIOSOURCE_DAB);
        verify(mParcelRadioDataSystemMock).setRadioID(RADIO_ID);
        verify(mParcelRadioDataSystemMock).setProgramID(SOME_BROADCAST_ID_STR);
        verify(mParcelRadioDataSystemMock).setAudioMetadata(getJsonString(
                META_INFO_KEY_NAME_ARTIST, META_INFO_KEY_NAME_ALBUM,
                META_INFO_KEY_NAME_TRACK_TITLE, META_INFO_KEY_NAME_GENRE));
        verify(mParcelRadioDataSystemMock).setRequestTime(SOME_UNIX_TIME);
        verify(mParcelRadioDataSystemMock, never()).setGPSLatitude(anyDouble());
        verify(mParcelRadioDataSystemMock, never()).setGPSLongitude(anyDouble());
    }

    @Test
    public void REF_13983_UT_010_RadioServiceAdapter_getCurrentRadioDataStation_DABRadioIdSecond()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_DAB);

        when(mStationInfoMock.getDabComponentInfo()).thenReturn(mDabComponentInfoMock);
        when(mStationInfoMock.getDabServiceInfo()).thenReturn(mDabServiceInfoMock);
        when(mDabComponentInfoMock.getSCIdSType()).thenReturn(
                RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_SECONDARY_7);
        when(mDabServiceInfoMock.getLabel()).thenReturn(RADIO_ID);
        when(mDabComponentInfoMock.getLabel()).thenReturn(RADIO_ID);
        when(mMetaInfoMock.getArtist()).thenReturn(META_INFO_KEY_NAME_ARTIST);
        when(mMetaInfoMock.getAlbum()).thenReturn(META_INFO_KEY_NAME_ALBUM);
        when(mMetaInfoMock.getTitle()).thenReturn(META_INFO_KEY_NAME_TRACK_TITLE);
        when(mMetaInfoMock.getGenre()).thenReturn(META_INFO_KEY_NAME_GENRE);

        mRadioServiceAdapter.getCurrentRadioDataStation(IAudioManager.VALUE_AUDIOSOURCE_DAB);
        verify(mParcelRadioDataSystemMock).setRadioID(String.format("%s - %s", RADIO_ID, RADIO_ID));
        verify(mParcelRadioDataSystemMock).setProgramID(SOME_BROADCAST_ID_STR);
        verify(mParcelRadioDataSystemMock).setAudioMetadata(getJsonString(
                META_INFO_KEY_NAME_ARTIST, META_INFO_KEY_NAME_ALBUM,
                META_INFO_KEY_NAME_TRACK_TITLE, META_INFO_KEY_NAME_GENRE));
        verify(mParcelRadioDataSystemMock).setRequestTime(SOME_UNIX_TIME);
        verify(mParcelRadioDataSystemMock, never()).setGPSLatitude(anyDouble());
        verify(mParcelRadioDataSystemMock, never()).setGPSLongitude(anyDouble());
    }

    @Test
    public void REF_13983_UT_011_RadioServiceAdapter_getCurrentRadioDataStation_DABCmpIsNull()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_DAB);

        when(mStationInfoMock.getDabComponentInfo()).thenReturn(null);

        when(mMetaInfoMock.getArtist()).thenReturn(META_INFO_KEY_NAME_ARTIST);
        when(mMetaInfoMock.getAlbum()).thenReturn(META_INFO_KEY_NAME_ALBUM);
        when(mMetaInfoMock.getTitle()).thenReturn(META_INFO_KEY_NAME_TRACK_TITLE);
        when(mMetaInfoMock.getGenre()).thenReturn(META_INFO_KEY_NAME_GENRE);

        mRadioServiceAdapter.getCurrentRadioDataStation(IAudioManager.VALUE_AUDIOSOURCE_DAB);
        verify(mParcelRadioDataSystemMock).setRadioID(EMPTY_STRING);
        verify(mParcelRadioDataSystemMock).setProgramID(SOME_BROADCAST_ID_STR);
        verify(mParcelRadioDataSystemMock).setAudioMetadata(getJsonString(
                META_INFO_KEY_NAME_ARTIST, META_INFO_KEY_NAME_ALBUM,
                META_INFO_KEY_NAME_TRACK_TITLE, META_INFO_KEY_NAME_GENRE));
        verify(mParcelRadioDataSystemMock).setRequestTime(SOME_UNIX_TIME);
        verify(mParcelRadioDataSystemMock, never()).setGPSLatitude(anyDouble());
        verify(mParcelRadioDataSystemMock, never()).setGPSLongitude(anyDouble());
    }

    @Test
    public void REF_13983_UT_012_RadioServiceAdapter_getCurrentRadioDataStation_DABSrvIsNull()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_DAB);

        when(mStationInfoMock.getDabComponentInfo()).thenReturn(mDabComponentInfoMock);
        when(mStationInfoMock.getDabServiceInfo()).thenReturn(null);

        when(mMetaInfoMock.getArtist()).thenReturn(META_INFO_KEY_NAME_ARTIST);
        when(mMetaInfoMock.getAlbum()).thenReturn(META_INFO_KEY_NAME_ALBUM);
        when(mMetaInfoMock.getTitle()).thenReturn(META_INFO_KEY_NAME_TRACK_TITLE);
        when(mMetaInfoMock.getGenre()).thenReturn(META_INFO_KEY_NAME_GENRE);

        mRadioServiceAdapter.getCurrentRadioDataStation(IAudioManager.VALUE_AUDIOSOURCE_DAB);
        verify(mParcelRadioDataSystemMock).setRadioID(EMPTY_STRING);
        verify(mParcelRadioDataSystemMock).setProgramID(SOME_BROADCAST_ID_STR);
        verify(mParcelRadioDataSystemMock).setAudioMetadata(getJsonString(
                META_INFO_KEY_NAME_ARTIST, META_INFO_KEY_NAME_ALBUM,
                META_INFO_KEY_NAME_TRACK_TITLE, META_INFO_KEY_NAME_GENRE));
        verify(mParcelRadioDataSystemMock).setRequestTime(SOME_UNIX_TIME);
        verify(mParcelRadioDataSystemMock, never()).setGPSLatitude(anyDouble());
        verify(mParcelRadioDataSystemMock, never()).setGPSLongitude(anyDouble());
    }

    @Test
    public void REF_13983_UT_013_RadioServiceAdapter_getCurrentRadioDataStation_RdsIsNotConsistent()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_AM);

        assertNull(mRadioServiceAdapter.getCurrentRadioDataStation(
                IAudioManager.VALUE_AUDIOSOURCE_DAB));
    }

    @Test
    public void REF_13983_UT_014_RadioServiceAdapter_getCurrentRadioDataStation_RdsIsNotConsistent()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_AM);

        assertNull(mRadioServiceAdapter.getCurrentRadioDataStation(
                IAudioManager.VALUE_AUDIOSOURCE_FM));
    }

    @Test
    public void REF_13983_UT_015_RadioServiceAdapter_getCurrentRadioDataStation_RdsIsNotConsistent()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_FM);

        assertNull(mRadioServiceAdapter.getCurrentRadioDataStation(
                IAudioManager.VALUE_AUDIOSOURCE_AM));
    }

    @Test
    public void REF_13983_UT_016_RadioServiceAdapter_getCurrentRadioDataStation_RdsIsNotConsistent()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_FM);

        assertNull(mRadioServiceAdapter.getCurrentRadioDataStation(
                IAudioManager.VALUE_AUDIOSOURCE_IPOD));
    }

    @Test
    public void REF_13983_UT_017_RadioServiceAdapter_getCurrentRadioDataStation_StatusUnknown()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_AM);

        when(mStationInfoMock.getReception()).thenReturn(
                RadioConstants.Reception.RECEPTION_LOSS_LONG);

        assertNull(mRadioServiceAdapter.getCurrentRadioDataStation(
                IAudioManager.VALUE_AUDIOSOURCE_AM));
    }

    @Test
    public void REF_13983_UT_018_RadioServiceAdapter_getCurrentRadioDataStation_adapterNotInit()
            throws Exception {
        setAdapterInternalState(mIRadioServiceInterfaceMock, mHandlerMock, null);

        assertNull(mRadioServiceAdapter.getCurrentRadioDataStation(
                IAudioManager.VALUE_AUDIOSOURCE_AM));
    }

    @Test
    public void REF_13983_UT_019_RadioServiceAdapter_getCurrentRadioDataStation_remoteException()
            throws Exception {
        setAdapterInternalState(mIRadioServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        doThrow(RemoteException.class).when(mIRadioServiceInterfaceMock).getCurrentStationInfo();

        assertNull(mRadioServiceAdapter.getCurrentRadioDataStation(
                IAudioManager.VALUE_AUDIOSOURCE_AM));
    }

    @Test
    public void REF_13983_UT_020_RadioServiceAdapter_getCurrentRadioDataStation_stationInfoNull()
            throws Exception {
        setAdapterInternalState(mIRadioServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        when(mIRadioServiceInterfaceMock.getCurrentStationInfo()).thenReturn(null);
        when(mIRadioServiceInterfaceMock.getCurrentMetaData()).thenReturn(mMetaInfoMock);

        assertNull(mRadioServiceAdapter.getCurrentRadioDataStation(
                IAudioManager.VALUE_AUDIOSOURCE_AM));
    }

    @Test
    public void REF_13983_UT_021_RadioServiceAdapter_getCurrentRadioDataStation_mataDataNull()
            throws Exception {
        setAdapterInternalState(mIRadioServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);

        when(mIRadioServiceInterfaceMock.getCurrentStationInfo()).thenReturn(mStationInfoMock);
        when(mIRadioServiceInterfaceMock.getCurrentMetaData()).thenReturn(null);

        assertNull(mRadioServiceAdapter.getCurrentRadioDataStation(
                IAudioManager.VALUE_AUDIOSOURCE_AM));
    }

    @Test
    public void REF_13983_UT_022_RadioServiceAdapter_onCurrentStationChanged()
            throws Exception {
        mRadioServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);
        RadioServiceCallbackImpl callback = mRadioServiceAdapter. new RadioServiceCallbackImpl();
        AtomicBoolean timeoutActive = new AtomicBoolean(false);
        Whitebox.setInternalState(
                mRadioServiceAdapter, RS_CHANGE_TIMEOUT_ACTIVE_FILED, timeoutActive);

        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_AM);
        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(
                IAudioManager.VALUE_AUDIOSOURCE_AM);
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaIAudioCallbackMock);
        doAnswer(inv -> {
                Runnable r = (Runnable) inv.getArgument(0);
                r.run();
                return null;
            }).when(mHandlerMock).post(any(Runnable.class));
        when(mScheduledExecutorServiceMock.isShutdown()).thenReturn(false);

        callback.onCurrentStationChanged(mStationInfoMock);

        verify(mIFcaIAudioCallbackMock).onRadioDataStationChange(any());
    }

    @Test
    public void REF_13983_UT_023_RadioServiceAdapter_onWaveBandChanged_callbackRemoteException()
            throws Exception {
        mRadioServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);
        RadioServiceCallbackImpl callback = mRadioServiceAdapter. new RadioServiceCallbackImpl();
        AtomicBoolean timeoutActive = new AtomicBoolean(false);
        Whitebox.setInternalState(
                mRadioServiceAdapter, RS_CHANGE_TIMEOUT_ACTIVE_FILED, timeoutActive);

        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_AM);
        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(
                IAudioManager.VALUE_AUDIOSOURCE_AM);
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaIAudioCallbackMock);
        doThrow(RemoteException.class).when(mIFcaIAudioCallbackMock).
                onRadioDataStationChange(any());
        doAnswer(inv -> {
                Runnable r = (Runnable) inv.getArgument(0);
                r.run();
                return null;
            }).when(mHandlerMock).post(any(Runnable.class));
        when(mScheduledExecutorServiceMock.isShutdown()).thenReturn(true);

        callback.onWaveBandChanged(mStationInfoMock);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_BROADCAST_RDS_UPDATE_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_13983_UT_024_RadioServiceAdapter_onSeekComplete_rdsWithTunerDataIsNull()
            throws Exception {
        mRadioServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);
        RadioServiceCallbackImpl callback = mRadioServiceAdapter. new RadioServiceCallbackImpl();
        AtomicBoolean timeoutActive = new AtomicBoolean(false);
        Whitebox.setInternalState(
                mRadioServiceAdapter, RS_CHANGE_TIMEOUT_ACTIVE_FILED, timeoutActive);

        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_FM);
        setAdapterInternalState(mIRadioServiceInterfaceMock, mHandlerMock, null);
        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(
                IAudioManager.VALUE_AUDIOSOURCE_AM);
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaIAudioCallbackMock);
        doAnswer(inv -> {
                Runnable r = (Runnable) inv.getArgument(0);
                r.run();
                return null;
            }).when(mHandlerMock).post(any(Runnable.class));
        when(mScheduledExecutorServiceMock.isShutdown()).thenReturn(true);

        callback.onSeekComplete(0, mStationInfoMock);

        verify(mIFcaIAudioCallbackMock, never()).onRadioDataStationChange(any());
    }

    @Test
    public void REF_13983_UT_025_RadioServiceAdapter_onTuneComplete_serviceThrowRemoteException()
            throws Exception {
        setAdapterInternalState(mIRadioServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);
        RadioServiceCallbackImpl callback = mRadioServiceAdapter. new RadioServiceCallbackImpl();
        AtomicBoolean timeoutActive = new AtomicBoolean(false);
        Whitebox.setInternalState(
                mRadioServiceAdapter, RS_CHANGE_TIMEOUT_ACTIVE_FILED, timeoutActive);

        doThrow(RemoteException.class).when(mIRadioServiceInterfaceMock).getCurrentMetaData();

        callback.onTuneComplete(mStationInfoMock);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_NOTIFY_CURRENT_RDS_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_13983_UT_026_RadioServiceAdapter_onTuneScanComplete_metaInfoNull()
            throws Exception {
        setAdapterInternalState(mIRadioServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);
        RadioServiceCallbackImpl callback = mRadioServiceAdapter. new RadioServiceCallbackImpl();
        AtomicBoolean timeoutActive = new AtomicBoolean(false);
        Whitebox.setInternalState(
                mRadioServiceAdapter, RS_CHANGE_TIMEOUT_ACTIVE_FILED, timeoutActive);

        when(mIRadioServiceInterfaceMock.getCurrentMetaData()).thenReturn(null);
        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(
                IAudioManager.VALUE_AUDIOSOURCE_AM);

        callback.onTuneScanComplete(0, mStationInfoMock);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_FETCHED_ON_NOTIFY_META_INFO_IS_NULL);
    }

    @Test
    public void REF_13983_UT_027_RadioServiceAdapter_onTuneScanContinue_currentAudioSourceIsNull()
            throws Exception {
        setAdapterInternalState(mIRadioServiceInterfaceMock, mHandlerMock,
                mScheduledExecutorServiceMock);
        RadioServiceCallbackImpl callback = mRadioServiceAdapter. new RadioServiceCallbackImpl();
        AtomicBoolean timeoutActive = new AtomicBoolean(false);
        Whitebox.setInternalState(
                mRadioServiceAdapter, RS_CHANGE_TIMEOUT_ACTIVE_FILED, timeoutActive);

        when(mIRadioServiceInterfaceMock.getCurrentMetaData()).thenReturn(mMetaInfoMock);
        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(null);

        callback.onTuneScanContinue(mStationInfoMock);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_FETCHED_ON_NOTIFY_CURRENT_AUDIO_SOURCE_IS_NULL);
    }

    @Test
    public void REF_13983_UT_028_RadioServiceAdapter_onTuneScanContinue_rdsNotificationRestrained()
            throws Exception {
        RadioServiceCallbackImpl callback = mRadioServiceAdapter. new RadioServiceCallbackImpl();
        AtomicBoolean timeoutActive = new AtomicBoolean(true);
        Whitebox.setInternalState(
                mRadioServiceAdapter, RS_CHANGE_TIMEOUT_ACTIVE_FILED, timeoutActive);

        callback.onTuneScanContinue(mStationInfoMock);

        verifyStatic(MLog.class);
        MLog.d(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_RDS_NOTIFICATION_IS_RESTRAINED_DUE_TO_TIMEOUT);
    }

    @Test
    public void REF_13983_UT_029_RadioServiceAdapter_onTuneScanContinue_inputStationInfoIsNull()
            throws Exception {
        RadioServiceCallbackImpl callback = mRadioServiceAdapter. new RadioServiceCallbackImpl();
        AtomicBoolean timeoutActive = new AtomicBoolean(false);
        Whitebox.setInternalState(
                mRadioServiceAdapter, RS_CHANGE_TIMEOUT_ACTIVE_FILED, timeoutActive);

        callback.onTuneScanContinue(null);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_NOTIFIED_STATION_INFO_IS_NULL);
    }

    @Test
    public void REF_13983_UT_030_RadioServiceAdapter_mNotificationResetRunnableTest()
            throws Exception {
        mRadioServiceAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);
        RadioServiceCallbackImpl callback = mRadioServiceAdapter. new RadioServiceCallbackImpl();
        AtomicBoolean timeoutActive = new AtomicBoolean(false);
        Whitebox.setInternalState(
                mRadioServiceAdapter, RS_CHANGE_TIMEOUT_ACTIVE_FILED, timeoutActive);

        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_FM);
        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(
                IAudioManager.VALUE_AUDIOSOURCE_AM);
        when(mScheduledExecutorServiceMock.isShutdown()).thenReturn(false);

        callback.onCurrentStationChanged(mStationInfoMock);

        verify(mScheduledExecutorServiceMock).schedule(mRunnableCaptor.capture(),
                eq(RADIO_STATION_CHANGE_NOTIFICATION_TIMEOUT_MS), eq(TimeUnit.MILLISECONDS));
        Runnable obj = mRunnableCaptor.getValue();
        obj.run();

        verifyStatic(MLog.class);
        MLog.d(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_RDS_TIMEOUT_EXPIRED);
    }

    @Test
    public void REF_13983_UT_031_RadioServiceAdapter_getCurrentRadioDataStation_jsonException()
            throws Exception {
        setupGetCurrentRadioDataStationTest(RadioConstants.Band.BAND_FM);

        when(mStationInfoMock.getStationName()).thenReturn(SOME_STATION_NAME);

        whenNew(JSONObject.class).withAnyArguments().thenReturn(mJSONObjectMock);
        doThrow(JSONException.class).when(mJSONObjectMock).put(anyString(), any());

        /*
         * the test is just for coverage, because in this case an exception is not possible,
         * but the compiler requires it to be caught
         */
        mRadioServiceAdapter.getCurrentRadioDataStation(IAudioManager.VALUE_AUDIOSOURCE_FM);
    }

}
