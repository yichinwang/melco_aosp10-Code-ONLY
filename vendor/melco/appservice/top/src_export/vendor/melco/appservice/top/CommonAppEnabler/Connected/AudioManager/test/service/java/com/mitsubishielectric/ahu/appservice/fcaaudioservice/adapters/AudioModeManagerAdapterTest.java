/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnect.managers.IAudioManager;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.MediaServiceAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioSettings;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.AudioSettings;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.Callback;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.OnAudioSettingsChangedListener;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.OnAudioSourceStateListener;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AudioModeManagerAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AudioModeManagerAdapter.AudioCallback;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.List;
import java.util.ArrayList;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioModeManagerAdapter.class, MLog.class, AudioModeManager.class,
        ParcelAudioSettings.class, MediaServiceAdapter.class, Handler.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.MediaServiceAdapter"})
public class AudioModeManagerAdapterTest {

    private final String ERROR_MESSAGE = "message";
    private final String CALLBACK_FIELD = "mAidlAudioCallbackEventsHandler";
    private final String AUDIO_MODE_MANAGER_FIELD = "mAudioModeManager";
    private final String COUNT_DOWN_LATCH_FIELD = "mAudioSettingsCountLatch";
    private final String AUDIO_SETTINGS_FIELD = "mAudioSettings";
    private final String AUDIO_SETTINGS_RECEIVED_BOOLEAN_FIELD = "mAudioSettingsRequestReceived";

    private final int AUDIO_SETTINGS_TIME_OUT = 10;

    private AudioModeManagerAdapter mAudioModeManagerAdapter;

    @Mock Handler mHandlerMock;
    @Mock AudioModeManager mAudioModeManagerMock;
    @Mock RemoteCallbackList mRemoteCallbackListMock;
    @Mock CountDownLatch mCountDownLatchMock;
    @Mock AudioSettings mAudioSettingsMock;
    @Mock ParcelAudioSettings mParcelAudioSettingsMock;
    @Mock MediaServiceAdapter mMediaServiceAdapterMock;
    @Mock AtomicBoolean mAtomicBooleanMock;
    @Mock IFcaIAudioCallback mIFcaIAudioCallbackMock;

    @Captor
    private ArgumentCaptor<OnAudioSettingsChangedListener> mOnAudioSettingsChangedListenerCaptor;
    @Captor private ArgumentCaptor<OnAudioSourceStateListener> mOnAudioSourceStateListenerCaptor;

    @Before
    public void setup() {
        mockStatic(MLog.class);
        mockStatic(MediaServiceAdapter.class);
        when(MediaServiceAdapter.getInstance()).thenReturn(mMediaServiceAdapterMock);

        mAudioModeManagerAdapter = AudioModeManagerAdapter.getInstance();
    }

    private void setupAdapterState(Handler handler, AudioModeManager manager) {
        Whitebox.setInternalState(mAudioModeManagerAdapter, CALLBACK_FIELD, handler);
        Whitebox.setInternalState(mAudioModeManagerAdapter, AUDIO_MODE_MANAGER_FIELD, manager);
    }

    private AudioModeManager.AudioSourceStateInfo createAudioSourceStateInfoObject(
            int state, int type, int id) {
        AudioModeManager.AudioSourceStateInfo stateInfo =
                new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceState = state;
        stateInfo.audioSourceType = type;
        stateInfo.audioSourceId = id;

        return stateInfo;
    }

    private OnAudioSourceStateListener captureOnAudioSourceStateListener() {
        mAudioModeManagerAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);
        mAudioModeManagerAdapter.initializeConnection(mAudioModeManagerMock);
        verify(mAudioModeManagerMock).
                registerOnAudioSourceStateListener(mOnAudioSourceStateListenerCaptor.capture());
        return mOnAudioSourceStateListenerCaptor.getValue();
    }

    private void setupCallbackBroadcasting() {
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaIAudioCallbackMock);
    }

    private void setupAsyncPost() {
        doAnswer(inv -> {
                Runnable r = (Runnable) inv.getArgument(0, Runnable.class);
                r.run();
                return null;
        }).when(mHandlerMock).post(any(Runnable.class));
    }

    @Test
    public void REF_13983_UT_001_AudioModeManagerAdapter_getInstance() {
        assertNotNull(AudioModeManagerAdapter.getInstance());
    }

    @Test
    public void REF_13983_UT_002_AudioModeManagerAdapter_initializeConnection() {
        setupAdapterState(null, null);
        assertTrue(mAudioModeManagerAdapter.initializeConnection(mAudioModeManagerMock));
    }

    @Test
    public void REF_13983_UT_003_AudioModeManagerAdapter_initializeConnection_alreadyInit() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);
        assertTrue(mAudioModeManagerAdapter.initializeConnection(mAudioModeManagerMock));
    }

    @Test
    public void REF_13983_UT_004_AudioModeManagerAdapter_terminateConnection_adapterNotInit() {
        setupAdapterState(mHandlerMock, null);
        assertTrue(mAudioModeManagerAdapter.terminateConnection());
    }

    @Test
    public void REF_13983_UT_005_AudioModeManagerAdapter_initializeCallback() {
        mAudioModeManagerAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);
    }

    @Test
    public void REF_13983_UT_006_AudioModeManagerAdapter_getCurrentAudioSettings()
            throws Exception {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);
        Whitebox.setInternalState(
                mAudioModeManagerAdapter, COUNT_DOWN_LATCH_FIELD, mCountDownLatchMock);
        Whitebox.setInternalState(
                mAudioModeManagerAdapter, AUDIO_SETTINGS_FIELD, mAudioSettingsMock);

        whenNew(ParcelAudioSettings.class).withNoArguments().thenReturn(mParcelAudioSettingsMock);
        when(mCountDownLatchMock.await(AUDIO_SETTINGS_TIME_OUT, TimeUnit.SECONDS)).thenReturn(true);

        assertEquals(mAudioModeManagerAdapter.getCurrentAudioSettings(), mParcelAudioSettingsMock);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_REQUEST_AUDIO_SETTINGS);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_SET_AUDIO_SETTINGS);
    }

    @Test
    public void REF_13983_UT_007_AudioModeManagerAdapter_getCurrentAudioSettings_timeoutExceeded()
            throws Exception {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);
        Whitebox.setInternalState(
                mAudioModeManagerAdapter, COUNT_DOWN_LATCH_FIELD, mCountDownLatchMock);

        whenNew(ParcelAudioSettings.class).withNoArguments().thenReturn(mParcelAudioSettingsMock);
        when(mCountDownLatchMock.await(AUDIO_SETTINGS_TIME_OUT, TimeUnit.SECONDS)).
                thenReturn(false);

        assertNull(mAudioModeManagerAdapter.getCurrentAudioSettings());
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_REQUEST_AUDIO_SETTINGS);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_AUDIO_TIMEOUT_EXCEEDED);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_AUDIO_SETTINGS_NULL);
    }

    @Test
    public void REF_13983_UT_008_AudioModeManagerAdapter_getCurrentAudioSettings_interruptedExcept()
            throws Exception {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);
        Whitebox.setInternalState(
                mAudioModeManagerAdapter, COUNT_DOWN_LATCH_FIELD, mCountDownLatchMock);

        whenNew(ParcelAudioSettings.class).withNoArguments().thenReturn(mParcelAudioSettingsMock);
        doThrow(InterruptedException.class).when(mCountDownLatchMock).await(
                AUDIO_SETTINGS_TIME_OUT, TimeUnit.SECONDS);

        assertNull(mAudioModeManagerAdapter.getCurrentAudioSettings());
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_REQUEST_AUDIO_SETTINGS);
        verifyStatic(MLog.class);
        MLog.e(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_INTERRUPTED_EXCEPTION);
    }

    @Test
    public void REF_13983_UT_009_AudioModeManagerAdapter_getCurrentAudioSettings_audioSettReqTrue()
            throws Exception {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);
        Whitebox.setInternalState(mAudioModeManagerAdapter,
                AUDIO_SETTINGS_RECEIVED_BOOLEAN_FIELD, mAtomicBooleanMock);
        Whitebox.setInternalState(mAudioModeManagerAdapter,
                AUDIO_SETTINGS_FIELD, (AudioSettings)null);

        when(mAtomicBooleanMock.get()).thenReturn(true);

        assertNull(mAudioModeManagerAdapter.getCurrentAudioSettings());
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_REQUEST_AUDIO_SETTINGS);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_AUDIO_SETTINGS_NULL);
    }

    @Test
    public void REF_13983_UT_010_AudioModeManagerAdapter_getCurrentAudioSettings_adapterNotInit() {
        setupAdapterState(null, null);

        assertNull(mAudioModeManagerAdapter.getCurrentAudioSettings());
        verifyStatic(MLog.class, never());
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_REQUEST_AUDIO_SETTINGS);
    }

    @Test
    public void REF_13983_UT_011_AudioModeManagerAdapter_getCurrentConnectedAudioSource_bt() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PAUSE,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA));
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_EVENT_ANNOUNCEMENTS));
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PAUSE,
                AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_TRANSPORT_FLASH));
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA));
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(true);
        when(mAudioModeManagerMock.getAudioSourceStateInfo()).thenReturn(list);

        assertEquals(mAudioModeManagerAdapter.getCurrentConnectedAudioSource(),
                IAudioManager.VALUE_AUDIOSOURCE_BT);

        verifyStatic(MLog.class, times(3));
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_AUDIO_SOURCE_NOT_ACTIVE_OR_NOT_ENTERTAINMENT);
    }

    @Test
    public void REF_13983_UT_012_AudioModeManagerAdapter_getCurrentConnectedAudioSource_am() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(true);
        when(mAudioModeManagerMock.getAudioSourceStateInfo()).thenReturn(list);

        assertEquals(mAudioModeManagerAdapter.getCurrentConnectedAudioSource(),
                IAudioManager.VALUE_AUDIOSOURCE_AM);
    }

    @Test
    public void REF_13983_UT_013_AudioModeManagerAdapter_getCurrentConnectedAudioSource_sxm() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(true);
        when(mAudioModeManagerMock.getAudioSourceStateInfo()).thenReturn(list);

        assertEquals(mAudioModeManagerAdapter.getCurrentConnectedAudioSource(),
                IAudioManager.VALUE_AUDIOSOURCE_SXM);
    }

    @Test
    public void REF_13983_UT_014_AudioModeManagerAdapter_getCurrentConnectedAudioSource_aux() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(true);
        when(mAudioModeManagerMock.getAudioSourceStateInfo()).thenReturn(list);

        assertEquals(mAudioModeManagerAdapter.getCurrentConnectedAudioSource(),
                IAudioManager.VALUE_AUDIOSOURCE_AUX);
    }

    @Test
    public void REF_13983_UT_015_AudioModeManagerAdapter_getCurrentConnectedAudioSource_usb1() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(false);
        when(mAudioModeManagerMock.getAudioSourceStateInfo()).thenReturn(list);

        assertNull(mAudioModeManagerAdapter.getCurrentConnectedAudioSource());
    }

    @Test
    public void REF_13983_UT_016_AudioModeManagerAdapter_getCurrentConnectedAudioSource_ipod() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(true);
        when(mAudioModeManagerMock.getAudioSourceStateInfo()).thenReturn(list);

        assertEquals(mAudioModeManagerAdapter.getCurrentConnectedAudioSource(),
                IAudioManager.VALUE_AUDIOSOURCE_IPOD);
    }

    @Test
    public void REF_13983_UT_017_AudioModeManagerAdapter_getCurrentConnectedAudioSource_proj() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(true);
        when(mAudioModeManagerMock.getAudioSourceStateInfo()).thenReturn(list);

        assertEquals(mAudioModeManagerAdapter.getCurrentConnectedAudioSource(),
                IAudioManager.VALUE_AUDIOSOURCE_PROJECTION);
    }

    @Test
    public void REF_13983_UT_018_AudioModeManagerAdapter_getCurrentConnectedAudioSource_fm() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_TRAFFIC));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(true);
        when(mAudioModeManagerMock.getAudioSourceStateInfo()).thenReturn(list);

        assertEquals(mAudioModeManagerAdapter.getCurrentConnectedAudioSource(),
                IAudioManager.VALUE_AUDIOSOURCE_FM);
    }

    @Test
    public void REF_13983_UT_019_AudioModeManagerAdapter_getCurrentConnectedAudioSource_dab() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_PROGRAM_INFORMATION));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(true);
        when(mAudioModeManagerMock.getAudioSourceStateInfo()).thenReturn(list);

        assertEquals(mAudioModeManagerAdapter.getCurrentConnectedAudioSource(),
                IAudioManager.VALUE_AUDIOSOURCE_DAB);
    }

    @Test
    public void REF_13983_UT_020_AudioModeManagerAdapter_getCurrentConnectedAudioSource_default() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(true);
        when(mAudioModeManagerMock.getAudioSourceStateInfo()).thenReturn(list);

        assertTrue(mAudioModeManagerAdapter.getCurrentConnectedAudioSource().isEmpty());
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_AUDIO_SOURCE_NOT_ON_LIST);
    }

    @Test
    public void REF_13983_UT_021_AudioModeManagerAdapter_getCurrentConnectedAudioSource_empList() {
        setupAdapterState(mHandlerMock, mAudioModeManagerMock);

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(true);
        when(mAudioModeManagerMock.getAudioSourceStateInfo()).thenReturn(list);

        assertTrue(mAudioModeManagerAdapter.getCurrentConnectedAudioSource().isEmpty());
    }

    @Test
    public void REF_13983_UT_022_AudioModeManagerAdapter_getCurrentConnectedAudioSource_NotInit() {
        setupAdapterState(mHandlerMock, null);

        assertNull(mAudioModeManagerAdapter.getCurrentConnectedAudioSource());
    }

    @Test
    public void REF_13983_UT_023_AudioModeManagerAdapter_onResponseAudioCallback() {
        AudioCallback<AudioSettings> audioSettingsCallback =
                mAudioModeManagerAdapter. new AudioCallback<>();

        audioSettingsCallback.onResponse(null, mAudioSettingsMock);

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_AUDIO_CALLBACK_RESPONSE);
        verifyStatic(MLog.class, never());
        MLog.w(eq(FcaAudioServiceLog.FUNC_ID), eq(FcaAudioServiceLog.LOG_ID_AUDIO_CALLBACK_ERROR),
                anyString());
    }

    @Test
    public void REF_13983_UT_024_AudioModeManagerAdapter_onResponseAudioCallback_audioCallbackEr() {
        AudioCallback<AudioSettings> audioSettingsCallback =
                mAudioModeManagerAdapter. new AudioCallback<>();

        audioSettingsCallback.onResponse(new Throwable(ERROR_MESSAGE), mAudioSettingsMock);

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_AUDIO_CALLBACK_RESPONSE);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_AUDIO_CALLBACK_ERROR,
                ERROR_MESSAGE);
    }

    @Test
    public void REF_13983_UT_025_AudioModeManagerAdapter_onAudioSettingsChanged() {
        setupAdapterState(null, null);
        mAudioModeManagerAdapter.initializeConnection(mAudioModeManagerMock);
        mAudioModeManagerAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);

        verify(mAudioModeManagerMock).registerOnAudioSettingsChangedListener(
                mOnAudioSettingsChangedListenerCaptor.capture());

        OnAudioSettingsChangedListener obj = mOnAudioSettingsChangedListenerCaptor.getValue();

        setupCallbackBroadcasting();

        setupAsyncPost();

        obj.onAudioSettingsChanged(null);

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_ON_AUDIO_SETTINGS_CHANGED);
    }

    @Test
    public void REF_13983_UT_026_AudioModeManagerAdapter_onAudioSettingsChanged_RemoteException()
            throws Exception {
        setupAdapterState(null, null);
        mAudioModeManagerAdapter.initializeConnection(mAudioModeManagerMock);
        mAudioModeManagerAdapter.initializeCallback(mRemoteCallbackListMock, mHandlerMock);

        verify(mAudioModeManagerMock).registerOnAudioSettingsChangedListener(
                mOnAudioSettingsChangedListenerCaptor.capture());

        OnAudioSettingsChangedListener obj = mOnAudioSettingsChangedListenerCaptor.getValue();

        setupCallbackBroadcasting();
        doThrow(RemoteException.class).when(mIFcaIAudioCallbackMock).onAudioSettingsChange(any());

        setupAsyncPost();

        obj.onAudioSettingsChanged(mAudioSettingsMock);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_13983_UT_027_AudioModeManagerAdapter_onAudioSourceStateChanged_deviceConnected()
            throws Exception {
        OnAudioSourceStateListener callback = captureOnAudioSourceStateListener();

        setupAsyncPost();

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(true);
        setupCallbackBroadcasting();

        callback.onAudioSourceStateChanged(list);

        verify(mIFcaIAudioCallbackMock).onAudioSourceChange(IAudioManager.VALUE_AUDIOSOURCE_AM);
    }

    @Test
    public void REF_13983_UT_028_AudioModeManagerAdapter_onAudioSourceStateChanged_RemoteException()
            throws Exception {
        OnAudioSourceStateListener callback = captureOnAudioSourceStateListener();

        setupAsyncPost();

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM));
        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(false);

        setupCallbackBroadcasting();
        doThrow(RemoteException.class).when(mIFcaIAudioCallbackMock).onAudioSourceChange(any());

        callback.onAudioSourceStateChanged(list);

        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_13983_UT_029_AudioModeManagerAdapter_onAudioSourceStateChanged_deviceDisconn()
            throws Exception {
        OnAudioSourceStateListener callback = captureOnAudioSourceStateListener();

        setupAsyncPost();

        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(createAudioSourceStateInfoObject(AudioModeManager.AUDIOSOURCE_STATE_PLAY,
                AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM));

        when(mMediaServiceAdapterMock.isMediaDeviceConnected(any())).thenReturn(false);
        setupCallbackBroadcasting();

        callback.onAudioSourceStateChanged(list);

        verify(mIFcaIAudioCallbackMock).onAudioSourceChange(null);
    }
}
