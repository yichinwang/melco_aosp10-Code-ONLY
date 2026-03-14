/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContextWrapper;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.LocationManager;
import android.os.Looper;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Binder;
import android.os.RemoteCallbackList;

import com.fca.uconnect.managers.IAudioManager;
import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AudioModeManagerAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.MediaServiceAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.RadioServiceAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.SiriusXMServiceAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaAudioService;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioPlaybackInfo;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioSettings;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.ServiceConnector;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = {"android.os.Binder",
        "android.os.Looper",
        "android.os.Handler",
        "android.content.ContextWrapper",
        "android.content.ComponentName",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioService*",
        "com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog*",
        "com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AudioModeManagerAdapter",
        "com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager",
        "com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioSettings",
        "com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem",
        "com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface",
        "com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback",
        "com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioPlaybackInfo",
        "com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface",
        "com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.*"})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.MediaServiceAdapter",
        "com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.RadioServiceAdapter",
        "com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.SiriusXMServiceAdapter"})
public class FcaAudioServiceTest {

    private final String SOME_STRING = "string";
    private final String AIDL_AUDIO_CALLBACK_FIELD = "mAidlAudioCallback";
    private final String SAM_STATUS_FIELD = "mSamStatusAtomic";
    private final String SAM_STATUS_RECEIVED_FIELD = "mSamStatusReceivedAtomic";

    @Mock private Intent mIntentMock;
    @Mock private ESMServiceConnector mESMServiceConnectorMock;
    @Mock private HandlerThread mHandlerThreadMock;
    @Mock private ServiceConnector mServiceConnectorMock;
    @Mock private AudioModeManagerAdapter mAudioModeManagerAdapterMock;
    @Mock private AudioModeManager mAudioModeManagerMock;
    @Mock private MediaServiceAdapter mMediaServiceAdapterMock;
    @Mock private AospAdapter mAospAdapterMock;
    @Mock private LocationManager mLocationManagerMock;
    @Mock private RadioServiceAdapter mRadioServiceAdapterMock;
    @Mock private SiriusXMServiceAdapter mSiriusXMServiceAdapterMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private Looper mLooperMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private Binder mBinderMock;
    @Mock private IMediaServiceCallback mIMediaServiceCallbackMock;
    @Mock private IRadioServiceInterface mIRadioServiceInterfaceMock;
    @Mock private ISiriusxmServiceInterface mISiriusxmServiceInterfaceMock;
    @Mock private ParcelAudioPlaybackInfo mParcelAudioPlaybackInfoMock;
    @Mock private ParcelAudioSettings mParcelAudioSettingsMock;
    @Mock private ParcelRadioDataSystem mParcelRadioDataSystemMock;
    @Mock private IFcaIAudioCallback mIFcaIAudioCallbackMock;
    @Mock private RemoteCallbackList mRemoteCallbackListMock;
    @Mock private Context mContextMock;

    @Captor ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;

    private Handler mHandlerMock = mock(Handler.class);

    private FcaAudioService mFcaAudioService;
    private IFcaAudioService.Stub mBinder;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(ContextWrapper.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Looper.class));

        MockitoAnnotations.openMocks(this);

        mockStatic(MLog.class);
        mockStatic(AudioModeManagerAdapter.class);
        mockStatic(MediaServiceAdapter.class);
        mockStatic(AospAdapter.class);
        mockStatic(RadioServiceAdapter.class);
        mockStatic(SiriusXMServiceAdapter.class);

        when(AudioModeManagerAdapter.getInstance()).thenReturn(mAudioModeManagerAdapterMock);
        when(MediaServiceAdapter.getInstance()).thenReturn(mMediaServiceAdapterMock);
        when(RadioServiceAdapter.getInstance()).thenReturn(mRadioServiceAdapterMock);
        when(SiriusXMServiceAdapter.getInstance()).thenReturn(mSiriusXMServiceAdapterMock);
        when(AospAdapter.getInstance()).thenReturn(mAospAdapterMock);

        whenNew(ESMServiceConnector.class).withAnyArguments().thenReturn(mESMServiceConnectorMock);
        whenNew(ServiceConnector.class).withAnyArguments().thenReturn(mServiceConnectorMock);
        whenNew(HandlerThread.class).withAnyArguments().thenReturn(mHandlerThreadMock);
        whenNew(Handler.class).withAnyArguments().thenReturn(mHandlerMock);
        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(IntentFilter.class).withAnyArguments().thenReturn(mIntentFilterMock);

        mFcaAudioService = new FcaAudioService();
    }

    private void verifySamStatusLogging(int samEnable, int samDisable) {
        verifyStatic(MLog.class, times(samEnable));
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_SAM_ENABLED);
        verifyStatic(MLog.class, times(samDisable));
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_SAM_DISABLED);
    }

    private BroadcastReceiver captureOfBroadcastReceiver() {
        FcaAudioService serviceSpy = spy(mFcaAudioService);
        serviceSpy.onCreate();
        verify(serviceSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
        return mBroadcastReceiverCaptor.getValue();
    }

    @Test
    public void REF_13983_UT_001_FcaAudioService_onBind() {
        assertNotNull(mFcaAudioService.onBind(mIntentMock));

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_ON_BIND);
    }

    @Test
    public void REF_13983_UT_002_FcaAudioService_onStartCommand() {
        assertNotNull(mFcaAudioService.onStartCommand(mIntentMock, Service.START_FLAG_RETRY, 0));

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_ON_START_COMMAND,
                Service.START_FLAG_RETRY);
    }

    @Test
    public void REF_13983_UT_003_FcaAudioService_onCreate() {
        when(mFcaAudioService.getSystemService(Context.LOCATION_SERVICE)).
                thenReturn(mLocationManagerMock);

        mFcaAudioService.onCreate();

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_ON_CREATE);
    }

    @Test
    public void REF_13983_UT_004_FcaAudioService_onDestroy() {
        when(mHandlerMock.getLooper()).thenReturn(mLooperMock);

        mFcaAudioService.onCreate();
        mFcaAudioService.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.LOG_ID_ON_DESTROY);
    }

    @Test
    public void REF_13983_UT_005_FcaAudioService_initManagerAudioModeManager() {
        mockStatic(AudioModeManager.class);
        when(AudioModeManager.getInstance()).thenReturn(mAudioModeManagerMock);
        when(mComponentNameMock.getClassName()).thenReturn(Const.AUDIO_MODE_SERVICE);
        when(mAudioModeManagerAdapterMock.initializeConnection(any())).thenReturn(true);

        assertTrue(mFcaAudioService.initManager(mComponentNameMock, mBinderMock));
        verify(mAudioModeManagerAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_13983_UT_006_FcaAudioService_initManagerMediaService() {
        mockStatic(IMediaServiceCallback.class);
        when(IMediaServiceCallback.Stub.asInterface(mBinderMock)).thenReturn(
                mIMediaServiceCallbackMock);
        when(mComponentNameMock.getClassName()).thenReturn(Constants.CLASS_NAME);
        when(mMediaServiceAdapterMock.initializeConnection(any())).thenReturn(true);

        assertTrue(mFcaAudioService.initManager(mComponentNameMock, mBinderMock));
        verify(mMediaServiceAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_13983_UT_007_FcaAudioService_initManagerRadioService() {
        mockStatic(IRadioServiceInterface.class);
        when(IRadioServiceInterface.Stub.asInterface(mBinderMock)).thenReturn(
                mIRadioServiceInterfaceMock);
        when(mComponentNameMock.getClassName()).thenReturn(RadioConstants.RADIO_SERVICE_CLASS_NAME);
        when(mRadioServiceAdapterMock.initializeConnection(any())).thenReturn(true);

        assertTrue(mFcaAudioService.initManager(mComponentNameMock, mBinderMock));
        verify(mRadioServiceAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_13983_UT_008_FcaAudioService_initManagerSiriusxmService() {
        mockStatic(ISiriusxmServiceInterface.class);
        when(ISiriusxmServiceInterface.Stub.asInterface(mBinderMock)).thenReturn(
                mISiriusxmServiceInterfaceMock);
        when(mComponentNameMock.getClassName()).thenReturn(
                SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME);
        when(mSiriusXMServiceAdapterMock.initializeConnection(any())).thenReturn(true);

        assertTrue(mFcaAudioService.initManager(mComponentNameMock, mBinderMock));
        verify(mSiriusXMServiceAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_13983_UT_009_FcaAudioService_uninitManagerAudioModeManager() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.AUDIO_MODE_SERVICE);
        when(mAudioModeManagerAdapterMock.terminateConnection()).thenReturn(true);

        assertTrue(mFcaAudioService.uninitManager(mComponentNameMock));
        verify(mAudioModeManagerAdapterMock).terminateConnection();
    }

    @Test
    public void REF_13983_UT_010_FcaAudioService_uninitManagerMediaService() {
        when(mComponentNameMock.getClassName()).thenReturn(Constants.CLASS_NAME);
        when(mMediaServiceAdapterMock.terminateConnection()).thenReturn(true);

        assertTrue(mFcaAudioService.uninitManager(mComponentNameMock));
        verify(mMediaServiceAdapterMock).terminateConnection();
    }

    @Test
    public void REF_13983_UT_011_FcaAudioService_uninitManagerRadioService() {
        when(mComponentNameMock.getClassName()).thenReturn(RadioConstants.RADIO_SERVICE_CLASS_NAME);
        when(mRadioServiceAdapterMock.terminateConnection()).thenReturn(true);

        assertTrue(mFcaAudioService.uninitManager(mComponentNameMock));
        verify(mRadioServiceAdapterMock).terminateConnection();
    }

    @Test
    public void REF_13983_UT_012_FcaAudioService_uninitManagerSiriusxmService() {
        when(mComponentNameMock.getClassName()).thenReturn(
                SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME);
        when(mSiriusXMServiceAdapterMock.terminateConnection()).thenReturn(true);

        assertTrue(mFcaAudioService.uninitManager(mComponentNameMock));
        verify(mSiriusXMServiceAdapterMock).terminateConnection();
    }

    @Test
    public void REF_13983_UT_013_FcaAudioService_initManagerOther() {
        when(mComponentNameMock.getClassName()).thenReturn(SOME_STRING);

        assertFalse(mFcaAudioService.initManager(mComponentNameMock, mBinderMock));
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME, SOME_STRING);
    }

    @Test
    public void REF_13983_UT_014_FcaAudioService_getAudioPlaybackStatus() throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        when(mMediaServiceAdapterMock.getAudioPlaybackStatus()).thenReturn(
                mParcelAudioPlaybackInfoMock);

        assertNotNull(mBinder.getAudioPlaybackStatus());

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getAudioPlaybackStatus");
    }

    @Test
    public void REF_13983_UT_015_FcaAudioService_getCurrentAudioSettings() throws Exception {
        AtomicBoolean mSamStatusAtomic = new AtomicBoolean(true);
        Whitebox.setInternalState(mFcaAudioService, SAM_STATUS_FIELD, mSamStatusAtomic);
        Whitebox.setInternalState(mFcaAudioService, SAM_STATUS_RECEIVED_FIELD, mSamStatusAtomic);

        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        when(mAudioModeManagerAdapterMock.getCurrentAudioSettings()).thenReturn(
                mParcelAudioSettingsMock);

        assertNotNull(mBinder.getCurrentAudioSettings());

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getCurrentAudioSettings");
    }

    @Test
    public void REF_13983_UT_016_FcaAudioService_getMindBValue() throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertEquals(mBinder.getMindBValue(), 0.0, 0.0);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getMindBValue");
    }

    @Test
    public void REF_13983_UT_017_FcaAudioService_getMaxdBValue() throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertEquals(mBinder.getMaxdBValue(), 0.0, 0.0);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getMaxdBValue");
    }

    @Test
    public void REF_13983_UT_018_FcaAudioService_getLeftAudioChanneldBLevel() throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertEquals(mBinder.getLeftAudioChanneldBLevel(), 0.0, 0.0);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getLeftAudioChanneldBLevel");
    }

    @Test
    public void REF_13983_UT_019_FcaAudioService_getCurrentRadioDataStationAudioSourceAM()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(
                IAudioManager.VALUE_AUDIOSOURCE_AM);
        when(mRadioServiceAdapterMock.getCurrentRadioDataStation(anyString())).thenReturn(
                mParcelRadioDataSystemMock);
        when(mSiriusXMServiceAdapterMock.getCurrentRadioDataStation()).thenReturn(
                mParcelRadioDataSystemMock);

        assertNotNull(mBinder.getCurrentRadioDataStation());

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getCurrentRadioDataStation");
        verify(mRadioServiceAdapterMock).getCurrentRadioDataStation(anyString());
        verify(mSiriusXMServiceAdapterMock, never()).getCurrentRadioDataStation();
    }

    @Test
    public void REF_13983_UT_020_FcaAudioService_getCurrentRadioDataStationAudioSourceFM()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(
                IAudioManager.VALUE_AUDIOSOURCE_FM);
        when(mRadioServiceAdapterMock.getCurrentRadioDataStation(anyString())).thenReturn(
                mParcelRadioDataSystemMock);
        when(mSiriusXMServiceAdapterMock.getCurrentRadioDataStation()).thenReturn(
                mParcelRadioDataSystemMock);

        assertNotNull(mBinder.getCurrentRadioDataStation());

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getCurrentRadioDataStation");
        verify(mRadioServiceAdapterMock).getCurrentRadioDataStation(anyString());
        verify(mSiriusXMServiceAdapterMock, never()).getCurrentRadioDataStation();
    }

    @Test
    public void REF_13983_UT_021_FcaAudioService_getCurrentRadioDataStationAudioSourceDAB()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(
                IAudioManager.VALUE_AUDIOSOURCE_DAB);
        when(mRadioServiceAdapterMock.getCurrentRadioDataStation(anyString())).thenReturn(
                mParcelRadioDataSystemMock);
        when(mSiriusXMServiceAdapterMock.getCurrentRadioDataStation()).thenReturn(
                mParcelRadioDataSystemMock);

        assertNotNull(mBinder.getCurrentRadioDataStation());

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getCurrentRadioDataStation");
        verify(mRadioServiceAdapterMock).getCurrentRadioDataStation(anyString());
        verify(mSiriusXMServiceAdapterMock, never()).getCurrentRadioDataStation();
    }

    @Test
    public void REF_13983_UT_022_FcaAudioService_getCurrentRadioDataStationAudioSourceSXM()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(
                IAudioManager.VALUE_AUDIOSOURCE_SXM);
        when(mRadioServiceAdapterMock.getCurrentRadioDataStation(anyString())).thenReturn(
                mParcelRadioDataSystemMock);
        when(mSiriusXMServiceAdapterMock.getCurrentRadioDataStation()).thenReturn(
                mParcelRadioDataSystemMock);

        assertNotNull(mBinder.getCurrentRadioDataStation());

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getCurrentRadioDataStation");
        verify(mRadioServiceAdapterMock, never()).getCurrentRadioDataStation(anyString());
        verify(mSiriusXMServiceAdapterMock).getCurrentRadioDataStation();
    }

    @Test
    public void REF_13983_UT_023_FcaAudioService_getCurrentRadioDataStationAudioSourceOther()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(SOME_STRING);

        assertNull(mBinder.getCurrentRadioDataStation());
    }

    @Test
    public void REF_13983_UT_024_FcaAudioService_getCurrentRadioDataStationAudioSourceNull()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(null);

        assertNull(mBinder.getCurrentRadioDataStation());
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_FETCHED_ON_GET_CURRENT_AUDIO_SOURCE_IS_NULL);
    }

    @Test
    public void REF_13983_UT_025_FcaAudioService_getRightAudioChanneldBLevel()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertEquals(mBinder.getRightAudioChanneldBLevel(), 0.0, 0.0);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getRightAudioChanneldBLevel");
    }

    @Test
    public void REF_13983_UT_026_FcaAudioService_release()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        mBinder.release();
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "release");
    }

    @Test
    public void REF_13983_UT_027_FcaAudioService_setEnabled()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertEquals(mBinder.setEnabled(true), 0);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "setEnabled");
    }

    @Test
    public void REF_13983_UT_028_FcaAudioService_getEnabled()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertFalse(mBinder.getEnabled());
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getEnabled");
    }

    @Test
    public void REF_13983_UT_029_FcaAudioService_getCaptureSizeRange()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertNull(mBinder.getCaptureSizeRange());
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getCaptureSizeRange");
    }

    @Test
    public void REF_13983_UT_030_FcaAudioService_getMaxCaptureRate()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertEquals(mBinder.getMaxCaptureRate(), 0);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getMaxCaptureRate");
    }

    @Test
    public void REF_13983_UT_031_FcaAudioService_setCaptureSize()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertEquals(mBinder.setCaptureSize(0), 0);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "setCaptureSize");
    }

    @Test
    public void REF_13983_UT_032_FcaAudioService_getCaptureSize()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertEquals(mBinder.getCaptureSize(), 0);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getCaptureSize");
    }

    @Test
    public void REF_13983_UT_033_FcaAudioService_getSamplingRate()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertEquals(mBinder.getSamplingRate(), 0);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getSamplingRate");
    }

    @Test
    public void REF_13983_UT_034_FcaAudioService_getConnectedAudioSources()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        String[] res = {IAudioManager.VALUE_AUDIOSOURCE_SXM, IAudioManager.VALUE_AUDIOSOURCE_AM};
        when(mMediaServiceAdapterMock.getConnectedAudioSources()).thenReturn(res);

        assertEquals(mBinder.getConnectedAudioSources(), res);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getConnectedAudioSources");
    }

    @Test
    public void REF_13983_UT_035_FcaAudioService_getCurrentConnectedAudioSource()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        when(mAudioModeManagerAdapterMock.getCurrentConnectedAudioSource()).thenReturn(
                IAudioManager.VALUE_AUDIOSOURCE_AUX);

        assertEquals(mBinder.getCurrentConnectedAudioSource(), IAudioManager.VALUE_AUDIOSOURCE_AUX);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "getCurrentConnectedAudioSource");
    }

    @Test
    public void REF_13983_UT_036_FcaAudioService_setConnectedAudioSource()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        mBinder.setConnectedAudioSource(SOME_STRING);
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "setConnectedAudioSource");
    }

    @Test
    public void REF_13983_UT_037_FcaAudioService_registerAudioCallback()
            throws Exception {
        Whitebox.setInternalState(
                mFcaAudioService, AIDL_AUDIO_CALLBACK_FIELD, mRemoteCallbackListMock);
        when(mRemoteCallbackListMock.register(any())).thenReturn(true);

        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertTrue(mBinder.registerAudioCallback(mIFcaIAudioCallbackMock));
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "registerAudioCallback");
    }

    @Test
    public void REF_13983_UT_038_FcaAudioService_registerAudioCallbackNull()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertFalse(mBinder.registerAudioCallback(null));
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "registerAudioCallback");
    }

    @Test
    public void REF_13983_UT_039_FcaAudioService_unregisterAudioCallback()
            throws Exception {
        Whitebox.setInternalState(
                mFcaAudioService, AIDL_AUDIO_CALLBACK_FIELD, mRemoteCallbackListMock);
        when(mRemoteCallbackListMock.unregister(any())).thenReturn(true);

        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertTrue(mBinder.unregisterAudioCallback(mIFcaIAudioCallbackMock));
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "unregisterAudioCallback");
    }

    @Test
    public void REF_13983_UT_040_FcaAudioService_unregisterAudioCallbackNull()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertFalse(mBinder.unregisterAudioCallback(null));
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "unregisterAudioCallback");
    }

    @Test
    public void REF_13983_UT_041_FcaAudioService_registerDataCaptureCallback()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertFalse(mBinder.registerDataCaptureCallback(null, 0));
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "registerDataCaptureCallback");
    }

    @Test
    public void REF_13983_UT_042_FcaAudioService_unregisterDataCaptureCallback()
            throws Exception {
        mBinder = (IFcaAudioService.Stub)mFcaAudioService.onBind(mIntentMock);

        assertFalse(mBinder.unregisterDataCaptureCallback(null));
        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "unregisterDataCaptureCallback");
    }

    @Test
    public void REF_13983_UT_043_FcaAudioService_onReceive_hasExtra_samEnabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(true);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(1, 0);
    }

    @Test
    public void REF_13983_UT_044_FcaAudioService_onReceive_hasExtra_samDisabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(0, 1);
    }

    @Test
    public void REF_13983_UT_045_FcaAudioService_onReceive_hasNotExtra() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(0, 0);
    }

    @Test
    public void REF_13983_UT_046_FcaAudioService_onReceive_intentNull() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        receiver.onReceive(null, null);

        verifySamStatusLogging(0, 0);
    }
}
