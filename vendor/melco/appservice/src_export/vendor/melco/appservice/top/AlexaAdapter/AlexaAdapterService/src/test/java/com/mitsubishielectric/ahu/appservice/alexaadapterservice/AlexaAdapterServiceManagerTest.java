/**
 * @file        AlexaAdapterServiceManagerTest.java
 * Class used to check alexa adapter service manager objects.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterScreenListener;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ControlType;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAppListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaPhoneListener;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.alexaapp.AlexaAppManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioMicManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioModeManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioSignalProcessManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.media.AlexaMediaManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.phone.AlexaPhoneManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaSamManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaScreenInterface;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaUtils;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaVehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AppRestoreManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AudioBufferManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.ExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.ExternalKeyManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.FeatureSetManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.IpcServiceManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.ScreenManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.VehiclePowerManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import junit.framework.TestCase;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 *  Class used to check alexa adapter service manager objects.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver")
@PrepareForTest({AlexaAdapterService.class, ExtSrvManager.class, AlexaAudioSignalProcessManager.class,
        AlexaMediaManager.class, Handler.class, AlexaAudioModeManager.class, AsyncTask.class,
        EAudioMode.class, ESystemState.class, EISState.class, ScreenManager.class,
        AudioModeManager.class, ExternalInputKeyManager.class, AlexaAudioMicManager.class,
        VehicleConfigManager.class, AlexaAdapterLog.class, AlexaUtils.class, AudioBufferManager.class,
        LogdogCyclicData.class, SharedMemory.class, AlexaSamManager.class, AlexaScreenInterface.class})
public class AlexaAdapterServiceManagerTest {

    /**
     * Variable to store the object of AlexaLogUtils.
     */
    private AlexaAdapterLog mAlexaLogUtils;

    /**
     * Variable to store the object of Context.
     */
    private Context mContext;

    /**
     * Variable to store the object of AlexaAdapterServiceManager.
     */
    private AlexaAdapterServiceManager mAdapterServiceManager;

    /**
     * Variable to store the object of AlexaAppManager.
     */
    private AlexaAppManager mAlexaAppManager;

    /**
     * Variable to store the object of AlexaPhoneManager.
     */
    private AlexaPhoneManager mAlexaPhoneManager;

    /**
     * Variable to store the object of AlexaMediaManagers.
     */
    private final ArrayList<AlexaMediaManager> mAlexaMediaManagers = new ArrayList<>(2);

    /**
     * Instance of IAlexaAdapterScreenListener.
     */
    private AlexaScreenInterface mAlexaScreenListener;

    /**
     * Variable to store the object of AlexaMediaManager.
     */
    @Mock
    private AlexaMediaManager mAlexaMediaManager;

    /**
     * Variable to store the object of AlexaTestMediaManager.
     */
    @Mock
    private AlexaMediaManager mAlexaTestMediaManager;

    /**
     * Variable to store the object of AlexaAudioModeManager.
     */
    @Mock
    private AlexaAudioModeManager mAlexaAudioModeManager;

    /**
     * Variable to store the object of AlexaVehicleConfigManager.
     */
    @Mock
    private AlexaVehicleConfigManager mAlexaVehicleConfigManager;

    /**
     * Variable to store the object of ExternalKeyManager.
     */
    @Mock
    private ExternalKeyManager mExternalInputKeyManager;

    /**
     * Instance of Vehicle power manager.
     */
    @Mock
    private VehiclePowerManager mVehiclePowerManager;

    /**
     * Variable to store the value of AlexaAudioSignalProcessManager.
     */
    @Mock
    private AlexaAudioSignalProcessManager mAlexaAudioSignalProcessManager;

    /**
     * Variable to store the value of AlexaAudioMicManager.
     */
    @Mock
    private AlexaAudioMicManager mAlexaAudioMicManager;

    /**
     * Variable to keep the instance of shared memory.
     */
    private SharedMemory mCoverArtMemory;

    /**
     * Variable to keep the instance of shared memory.
     */
    private SharedMemory mMspLogoDayMemory;

    /**
     * Variable to keep the instance of shared memory.
     */
    private SharedMemory mMspLogoNightMemory;

    /**
     * Variable to keep the instance of shared memory.
     */
    private SharedMemory mAudioBuffer;

    /**
     * Variable to keep the instance of AppRestoreManager.
     */
    private AppRestoreManager mAppRestoreManager;

    /**
     * Variable to store the object of handler.
     */
    @Mock
    private HandlerThread mHandlerThread;

    /**
     * Variable to store the object of handler.
     */
    @Mock
    private Handler mHandler;

    /**
     * Variable to store the object of AlexaInfotainmentStateManager.
     */
    private AlexaInfotainmentStateManager mAlexaInfotainmentStateManager;

    /**
     * Variable to store the object off alexa media listener.
     */
    private HashMap<String, IAlexaMediaListener> mAlexaMediaListeners;

    /**
     * Variable to store the object of the mic event listener.
     */
    private AlexaAudioMicManager.IMicEventListener mIMicEventListener;

    /**
     * Variable to store the object of IExternalInputKeyServiceListener.
     */
    private ExternalInputKeyServiceListener.IExternalInputKeyServiceListener mInputKeyServiceListener;

    /**
     * Variable to store the object of IAlexaAudioListener.
     */
    private AlexaAudioModeManager.IAlexaAudioListener mAudioListener;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(Handler.class);
        PowerMockito.mockStatic(AlexaUtils.class);
        PowerMockito.mockStatic(SharedMemory.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(AudioModeManager.class);
        PowerMockito.mockStatic(LogdogCyclicData.class);
        PowerMockito.mockStatic(AlexaMediaManager.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(AlexaAudioMicManager.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(SecurityNotificationReceiver.class);
        PowerMockito.mockStatic(AlexaAudioSignalProcessManager.class);
        PowerMockito.suppress(constructor(SecurityNotificationReceiver.class));
        PowerMockito.suppress(methodsDeclaredIn(AlexaUtils.class));
        PowerMockito.suppress(methodsDeclaredIn(LogdogCyclicData.class));
        PowerMockito.suppress(methodsDeclaredIn(SecurityNotificationReceiver.class));
        mAlexaLogUtils = mock(AlexaAdapterLog.class);
        mContext = mock(Context.class);
        mCoverArtMemory = mock(SharedMemory.class);
        mAudioBuffer = mock(SharedMemory.class);
        when(SharedMemory.create("mAudioBuffer", Constants.SHM_TOTAL_BUFFER_SIZE))
                .thenReturn(mAudioBuffer);
        when(SharedMemory.create("AlbumArt", Constants.ALBUM_ART_SIZE))
                .thenReturn(mCoverArtMemory);
        mMspLogoDayMemory = mock(SharedMemory.class);
        when(SharedMemory.create("mspLogoDay", Constants.ALBUM_ART_SIZE))
                .thenReturn(mMspLogoDayMemory);
        mMspLogoNightMemory = mock(SharedMemory.class);
        when(SharedMemory.create("mspLogoNight", Constants.ALBUM_ART_SIZE))
                .thenReturn(mMspLogoNightMemory);
        mAlexaAppManager = mock(AlexaAppManager.class);
        mAlexaPhoneManager = mock(AlexaPhoneManager.class);
        PowerMockito.when(AlexaAudioSignalProcessManager.getInstance())
                .thenReturn(mAlexaAudioSignalProcessManager);
        PowerMockito.when(AlexaAudioMicManager.getInstance())
                .thenReturn(mAlexaAudioMicManager);
        mAdapterServiceManager = AlexaAdapterServiceManager.getInstance();
        mAlexaScreenListener = mock(AlexaScreenInterface.class);
        PowerMockito.whenNew(AlexaAdapterLog.class)
                .withAnyArguments().thenReturn(mAlexaLogUtils);
        Whitebox.setInternalState(mAdapterServiceManager, "mLogUtility",
                mAlexaLogUtils);
        mAlexaMediaListeners = Whitebox.getInternalState(mAdapterServiceManager, "mAlexaMediaListeners");
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance())
                .thenReturn(vehicleConfigManager);
        when(AlexaAdapterLog.getLogInstance()).thenReturn(mAlexaLogUtils);
        Whitebox.setInternalState(mAdapterServiceManager, "mContext",
                mContext);

        Whitebox.setInternalState(mAdapterServiceManager, "mAlexaAlexaAppManager",
                mAlexaAppManager);

        Whitebox.setInternalState(mAdapterServiceManager, "mAlexaPhoneManager",
                mAlexaPhoneManager);

        MockitoAnnotations.openMocks(this);
        Whitebox.setInternalState(mAdapterServiceManager, "mAlexaMediaManagers",
                mAlexaMediaManagers);

        Whitebox.setInternalState(mAdapterServiceManager, "mAlexaScreenListener",
                mAlexaScreenListener);

        Whitebox.setInternalState(mAdapterServiceManager, "mAlexaAudioModeManager",
                mAlexaAudioModeManager);

        Whitebox.setInternalState(mAdapterServiceManager, "mAlexaVehicleConfigManager",
                mAlexaVehicleConfigManager);

        Whitebox.setInternalState(mAdapterServiceManager, "mExternalInputKeyManager",
                mExternalInputKeyManager);
        mInputKeyServiceListener = Whitebox.getInternalState(mAdapterServiceManager,
                "mInputKeyServiceListener");
        mAudioListener = Whitebox.getInternalState(mAdapterServiceManager,
                "mAudioListener");

        Whitebox.setInternalState(mAdapterServiceManager, "mVehiclePowerManager",
                mVehiclePowerManager);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils", mAlexaLogUtils);
        mAppRestoreManager = mock(AppRestoreManager.class);
        Whitebox.setInternalState(AppRestoreManager.class, "sInstance",
                mAppRestoreManager);
        PowerMockito.whenNew(Handler.class).withAnyArguments()
                .thenReturn(mHandler);

        mAlexaMediaManagers.add(mAlexaMediaManager);
        mAlexaMediaManagers.add(mAlexaTestMediaManager);
        mAlexaMediaManagers.add(null);

        mAlexaInfotainmentStateManager = mock(AlexaInfotainmentStateManager.class);
        Whitebox.setInternalState(AlexaInfotainmentStateManager.class, "sInstance",
                mAlexaInfotainmentStateManager);
        Whitebox.setInternalState(mAlexaInfotainmentStateManager, "mLogUtility",
                mAlexaLogUtils);
        AlexaAudioModeManager audioModeManager = mock(AlexaAudioModeManager.class);
        Whitebox.setInternalState(AlexaAudioModeManager.class, "sAudioModeManager",
                audioModeManager);
        Whitebox.setInternalState(audioModeManager, "mLogUtility", mAlexaLogUtils);

        AlexaAudioMicManager alexaAudioMicManager = mock(AlexaAudioMicManager.class);
        Whitebox.setInternalState(AlexaAudioMicManager.class, "sInstance",
                alexaAudioMicManager);
        Whitebox.setInternalState(alexaAudioMicManager, "mLogUtility", mAlexaLogUtils);

        AlexaAudioSignalProcessManager alexaAudioSignalProcessManager = mock(AlexaAudioSignalProcessManager.class);
        Whitebox.setInternalState(AlexaAudioSignalProcessManager.class, "sInstance",
                alexaAudioSignalProcessManager);
        Whitebox.setInternalState(alexaAudioSignalProcessManager, "mLogUtility", mAlexaLogUtils);
        Whitebox.setInternalState(mAdapterServiceManager, "mAlexaAudioMicManager", alexaAudioMicManager);
        Whitebox.setInternalState(mAdapterServiceManager, "mAlexaAudioSignalProcessManager",
                alexaAudioSignalProcessManager);
        mIMicEventListener = Whitebox.getInternalState(mAdapterServiceManager, "mIMicEventListener");
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread",
                mHandlerThread);
        Whitebox.setInternalState(mAdapterServiceManager, "mAlexaAudioMicManager",
                mAlexaAudioMicManager);
        Whitebox.setInternalState(mAdapterServiceManager, "mAlexaAudioSignalProcessManager",
        mAlexaAudioSignalProcessManager);
    }

    /**
     * Method to test get alexa adapter service manager.
     */
    @Test
    public void test_getInstance() {
        AlexaAdapterServiceManager result = AlexaAdapterServiceManager.getInstance();
        Assert.assertEquals(mAdapterServiceManager, result);
    }

    /**
     * Method to test un register alexa app listener.
     */
    @Test
    public void test_unRegisterAlexaAppListener() {
        IAlexaAppListener listener = mock(IAlexaAppListener.class);
        mAdapterServiceManager.unRegisterAlexaAppListener(listener);
        verify(mAlexaAppManager).unRegisterAlexaAppListener(listener);
    }

    /**
     * Method to test un register alexa media listener.
     */
    @Test
    public void test_unRegisterAlexaMediaListener() {
        IAlexaMediaListener listener = mock(IAlexaMediaListener.class);
        mAdapterServiceManager.unRegisterAlexaMediaListener(listener);
        verify(mAlexaMediaManager, atMost(1))
                .unRegisterAlexaMediaListener(listener);
        verify(mAlexaTestMediaManager, atMost(1))
                .unRegisterAlexaMediaListener(listener);
    }

    /**
     * Method to test register alexa phone listener.
     */
    @Test
    public void test_registerAlexaPhoneListener() {
        IAlexaPhoneListener listener = mock(IAlexaPhoneListener.class);
        mAdapterServiceManager.registerAlexaPhoneListener(listener);
        verify(mAlexaPhoneManager, atMost(1))
                .registerAlexaPhoneListener(listener);
    }

    /**
     * Method to test un register alexa phone listener.
     */
    @Test
    public void test_unRegisterAlexaPhoneListener() {
        IAlexaPhoneListener listener = mock(IAlexaPhoneListener.class);
        mAdapterServiceManager.unRegisterAlexaPhoneListener(listener);
        verify(mAlexaPhoneManager, atMost(1))
                .unRegisterAlexaPhoneListener(listener);
    }

    /**
     * Method to test change audio source.
     */
    @Test
    public void test_changeAudioSource() {
        mAdapterServiceManager.changeAudioSource();
        verify(mAlexaMediaManager, atMost(1))
                .changeAudioSource();
        verify(mAlexaTestMediaManager, atMost(1))
                .changeAudioSource();
    }

    /**
     * Method to test change shuffle mode.
     */
    @Test
    public void test_changeShuffleMode() {
        mAdapterServiceManager.changeShuffleMode(true);
        verify(mAlexaMediaManager, atMost(1))
                .changeShuffleMode(true);
        verify(mAlexaTestMediaManager, atMost(1))
                .changeShuffleMode(true);
    }

    /**
     * Method to test change loop mode.
     */
    @Test
    public void test_changeLoopMode() {
        mAdapterServiceManager.changeLoopMode(true);
        verify(mAlexaMediaManager, atMost(1))
                .changeLoopMode(true);
        verify(mAlexaTestMediaManager, atMost(1))
                .changeLoopMode(true);
    }

    /**
     * Method to test change thumb up state.
     */
    @Test
    public void test_changeThumbUpState() {
        mAdapterServiceManager.changeThumbUpState(true);
        verify(mAlexaMediaManager, atMost(1))
                .changeThumbUpState(true);
        verify(mAlexaTestMediaManager, atMost(1))
                .changeThumbUpState(true);
    }

    /**
     * Method to test change thumb down state.
     */
    @Test
    public void test_changeThumbDownState() {
        mAdapterServiceManager.changeThumbDownState(true);
        verify(mAlexaMediaManager, atMost(1))
                .changeThumbDownState(true);
        verify(mAlexaTestMediaManager, atMost(1))
                .changeThumbDownState(true);
    }

    /**
     * Method to test play next.
     */
    @Test
    public void test_playNext() {
        mAdapterServiceManager.playNext();
        verify(mAlexaMediaManager, atMost(1))
                .playNext();
        verify(mAlexaTestMediaManager, atMost(1))
                .playNext();
    }

    /**
     * Method to test play previous.
     */
    @Test
    public void test_playPrevious() {
        mAdapterServiceManager.playPrevious();
        verify(mAlexaMediaManager, atMost(1))
                .playPrevious();
        verify(mAlexaTestMediaManager, atMost(1))
                .playPrevious();
    }

    /**
     * Method to test play.
     */
    @Test
    public void test_play() {
        mAdapterServiceManager.play();
        verify(mAlexaMediaManager, atMost(1))
                .play();
        verify(mAlexaTestMediaManager, atMost(1))
                .play();
    }

    /**
     * Method to test pause.
     */
    @Test
    public void test_pause() {
        mAdapterServiceManager.pause();
        verify(mAlexaMediaManager, atMost(1))
                .pause();
        verify(mAlexaTestMediaManager, atMost(1))
                .pause();
    }

    /**
     * Method to test update playback controller.
     */
    @Test
    public void test_updatePlaybackController() {
        List<Controller> controllers = Collections.singletonList(new Controller(ControlType.PLAY_PAUSE,
                true, true));
        mAdapterServiceManager.updatePlaybackController(
                controllers);
        verify(mAlexaMediaManager, atMost(1))
                .updatePlaybackController(controllers, true);
        verify(mAlexaTestMediaManager, atMost(1))
                .updatePlaybackController(controllers, true);
    }

    /**
     * Method to test_request_auth_state.
     */
    @Test
    public void test_requestAuthState() {
        mAdapterServiceManager.requestAuthState();
        verify(mAlexaMediaManager, atMost(1))
                .requestAuthState();
        verify(mAlexaTestMediaManager, atMost(1))
                .requestAuthState();
    }

    /**
     * Method to test request audio source.
     */
    @Test
    public void test_requestAudioSource() {
        int audioSource = AlexaAdapterManager.MEDIA;
        mAdapterServiceManager.requestAudioSource(audioSource);
        verify(mAlexaAudioModeManager).requestAudioSource(audioSource);
    }

    /**
     * Method to test abandon alexa session.
     */
    @Test
    public void test_abandonAlexaSession() {
        mAdapterServiceManager.abandonAudioSource(AlexaAdapterManager.WUW);
        verify(mAlexaAudioModeManager).abandonAudioSource(AlexaAdapterManager.WUW);
    }

    /**
     * Method to test init.
     */
    @Test
    public void test_init() {
        mAdapterServiceManager.init(mContext);
        verify(mAlexaAudioModeManager, atMost(1))
                .init(any());
        verify(mAlexaVehicleConfigManager, atMost(1))
                .init();
        verify(mExternalInputKeyManager, atMost(1))
                .init(any());
        verify(mVehiclePowerManager, atMost(1))
                .init(any());
        verify(mVehiclePowerManager, atMost(1))
                .subscribe();
    }

    /**
     * Method to test on alexa source action.
     */
    @Test
    public void test_onAlexaSourceAction() {
        int sourceIdReceived = AlexaAdapterManager.MEDIA;
        int actionStop = AlexaAdapterManager.ACTION_STOP;
        mAdapterServiceManager.onAlexaSourceAction(sourceIdReceived,
                actionStop);
        verify(mAlexaAppManager).onAlexaSourceAction(sourceIdReceived, actionStop);
    }

    /**
     * Method to test interrupt alexa session.
     */
    @Test
    public void test_interruptAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive())
                .thenReturn(true);
        mAdapterServiceManager.interruptAlexaSession();
        verify(mAlexaAppManager).interruptAlexaSession();
    }

    /**
     * Method to test close alexa session.
     */
    @Test
    public void test_close_alexa_session() {
        when(mAlexaAudioModeManager.isAlexaVrActive())
                .thenReturn(true);
        mAdapterServiceManager.closeAlexaSession();
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test request metadata.
     */
    @Test
    public void test_requestMetadata() {
        mAdapterServiceManager.requestMetadata();
        verify(mAlexaMediaManager, atMost(1))
                .requestMetadata();
        verify(mAlexaTestMediaManager, atMost(1))
                .requestMetadata();
    }

    /**
     * Method to test request playback state.
     */
    @Test
    public void test_requestPlaybackState() {
        mAdapterServiceManager.requestPlaybackState();
        verify(mAlexaMediaManager, atMost(1))
                .requestPlaybackState();
        verify(mAlexaTestMediaManager, atMost(1))
                .requestPlaybackState();
    }

    /**
     * Method to test register alexa app listener.
     */
    @Test
    public void test_registerAlexaAppListener_alexaAppAndMediaManager() {
        when(mAlexaMediaManager.getMediaMgrType())
                .thenReturn(Constants.MediaManagerType.MEDIA_MANAGER);
        IAlexaAppListener listener = mock(IAlexaAppListener.class);
        mAdapterServiceManager.registerAlexaAppListener(
                AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME,
                AlexaAdapterManager.ALEXA_APP_BROWSER_CLASS_NAME, listener);
        assertEquals(mAlexaMediaManagers.size(), 3);
        verify(mAlexaAppManager).registerAlexaAppListener(listener);
        verify(mAlexaMediaManager, atMost(1)).init(mContext);
        verify(mAlexaTestMediaManager, never()).init(mContext);
    }

    /**
     * Method to test register alexa app listener.
     */
    @Test
    public void test_registerAlexaAppListener_onEmptyMediaManager() throws Exception {
        mAlexaMediaManagers.remove(mAlexaMediaManager);
        IAlexaAppListener listener = mock(IAlexaAppListener.class);
        whenNew(AlexaMediaManager.class).withAnyArguments()
                .thenReturn(mAlexaMediaManager);
        when(AlexaAdapterLog.getLogInstance())
                .thenReturn(mAlexaLogUtils);
        mAdapterServiceManager.registerAlexaAppListener(
                AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME,
                AlexaAdapterManager.ALEXA_APP_BROWSER_CLASS_NAME, listener);
        assertEquals(mAlexaMediaManagers.size(), 3);
        verify(mAlexaAppManager).registerAlexaAppListener(listener);
        verify(mAlexaMediaManager, atMost(1)).init(mContext);
        verify(mAlexaTestMediaManager, never()).init(mContext);
    }

    /**
     * Method to test register alexa test app listener.
     */
    @Test
    public void test_registerAlexaAppListener() {
        when(mAlexaTestMediaManager.getMediaMgrType())
                .thenReturn(Constants.MediaManagerType.MEDIA_MANAGER_TEST);
        IAlexaAppListener listener = mock(IAlexaAppListener.class);
        mAdapterServiceManager.registerAlexaAppListener(
                AlexaAdapterManager.TEST_APP_PACKAGE_NAME,
                AlexaAdapterManager.TEST_APP_PACKAGE_NAME, listener);
        assertEquals(mAlexaMediaManagers.size(), 3);
        verify(mAlexaAppManager).registerAlexaAppListener(listener);
        verify(mAlexaTestMediaManager, atMost(1)).init(mContext);
        verify(mAlexaMediaManager, never()).init(mContext);
    }

    /**
     * Method to test register alexa media listener.
     */
    @Test
    public void test_registerAlexaMediaListener() {
        when(mAlexaMediaManager.getMediaMgrType())
                .thenReturn(Constants.MediaManagerType.MEDIA_MANAGER);
        IAlexaMediaListener listener = mock(IAlexaMediaListener.class);
        mAdapterServiceManager.registerAlexaMediaListener(
                AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME, listener);
        verify(mAlexaMediaManager).registerAlexaMediaListener(listener);
    }

    /**
     * Method to test register alexa test media listener.
     */
    @Test
    public void test_registerAlexaMediaListener_testAppPackage() {
        when(mAlexaTestMediaManager.getMediaMgrType())
                .thenReturn(Constants.MediaManagerType.MEDIA_MANAGER_TEST);
        IAlexaMediaListener listener = mock(IAlexaMediaListener.class);
        mAdapterServiceManager.registerAlexaMediaListener(
                AlexaAdapterManager.TEST_APP_PACKAGE_NAME, listener);
        verify(mAlexaTestMediaManager).registerAlexaMediaListener(listener);
    }

    /**
     * Method to test get cover art.
     */
    @Test
    public void test_getCoverArt() {
        Whitebox.setInternalState(mAdapterServiceManager, "mCoverArt",
                mCoverArtMemory);

        Whitebox.setInternalState(mAdapterServiceManager, "mMspLogoDay",
                mMspLogoDayMemory);

        Whitebox.setInternalState(mAdapterServiceManager, "mMspLogoNight",
                mMspLogoNightMemory);
        assertEquals(mAdapterServiceManager.getCoverArt(), mCoverArtMemory);
        assertEquals(mAdapterServiceManager.getMspLogoDay(), mMspLogoDayMemory);
        assertEquals(mAdapterServiceManager.getMspLogoNight(), mMspLogoNightMemory);
    }

    /**
     * Method to test vehicle power listener start.
     */
    @Test
    public void test_vehiclePowerListener_onAppStart() {
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        vehiclePowerListener.onAppStart();
        verify(mVehiclePowerManager).setVpsEventStatus(Constants.VehiclePowerStatus.START);
        assertEquals(Constants.AlexaStatus.INITIALIZING, getAlexaStatus());
    }

    /**
     * Method to test vehicle power listener resume.
     */
    @Test
    public void test_vehiclePowerListener_onAppResume() {
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        vehiclePowerListener.onAppResume();
        verify(mVehiclePowerManager).setVpsEventStatus(Constants.VehiclePowerStatus.RESUME);
        assertEquals(Constants.AlexaStatus.INITIALIZING, getAlexaStatus());
    }

    /**
     * Method to test vehicle power listener restart.
     */
    @Test
    public void test_vehiclePowerListener_onAppRestart() {
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        vehiclePowerListener.onAppRestart();
        verify(mVehiclePowerManager).setVpsEventStatus(Constants.VehiclePowerStatus.RESTART);
        assertEquals(Constants.AlexaStatus.INITIALIZING, getAlexaStatus());
    }

    /**
     * Method to test handlerStateWait power listener restart.
     */
    @Test
    public void test_handlerStateWait_onAppRestartState() {
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread", mHandlerThread);
        when(mHandlerThread.getState()).thenReturn(Thread.State.WAITING);
        vehiclePowerListener.onAppRestart();
        verify(mVehiclePowerManager).setVpsEventStatus(Constants.VehiclePowerStatus.RESTART);
    }

    /**
     * Method to test handlerStateWait power listener restart.
     */
    @Test
    public void test_handlerStateNew_onAppRestartStateNew() {
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread", mHandlerThread);
        when(mHandlerThread.getState()).thenReturn(Thread.State.NEW);
        vehiclePowerListener.onAppRestart();
        verify(mVehiclePowerManager).setVpsEventStatus(Constants.VehiclePowerStatus.RESTART);
    }

    /**
     * Method to test handlerStateWait power listener restart.
     */
    @Test
    public void test_handlerStateTerminated_onAppRestartStateNew() {
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread", mHandlerThread);
        when(mHandlerThread.getState()).thenReturn(Thread.State.TERMINATED);
        vehiclePowerListener.onAppRestart();
        verify(mVehiclePowerManager).setVpsEventStatus(Constants.VehiclePowerStatus.RESTART);
    }

    /**
     * Method to test handlerStateWait power listener restart.
     */
    @Test
    public void test_handlerNull_onAppRestartStateNew() {
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread",
                (Object) null);
        when(mHandlerThread.getState()).thenReturn(Thread.State.TERMINATED);
        vehiclePowerListener.onAppRestart();
        verify(mVehiclePowerManager).setVpsEventStatus(Constants.VehiclePowerStatus.RESTART);
    }

    /**
     * Method to test vehicle power listener stop.
     */
    @Test
    public void test_stopProcessingComplete() {
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        vehiclePowerListener.onAppStop();
        verify(mVehiclePowerManager).stopProcessingComplete();
    }

    /**
     * Method to test input key_service listener_key_cb.
     */
    @Test
    public void test_inputKeyServiceListener_keyCb() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.PHONE);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_RESIDENT);
        verify(mAlexaAppManager).onOpenAlexaSession();
    }

    /**
     * Method to test input key_service listener_key_cb.
     */
    @Test
    public void test_inputKeyServiceListener_close() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isCallActive()).thenReturn(true);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.PHONE);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_RESIDENT);
        verify(mAlexaAppManager, never()).onOpenAlexaSession();
    }

    /**
     * Method to test input key_service listener_key_cb.
     */
    @Test
    public void test_inputKeyServiceListener_longPress() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isCallActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.PHONE);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.LONG_PRESS, EKeyPriority.PRIORITY_RESIDENT);
        verify(mAlexaAppManager, never()).onOpenAlexaSession();
    }

    /**
     * Method to test input key_service listener key_cb_long.
     */
    @Test
    public void test_inputKeyServiceListener_keyCbLong() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.PHONE);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_RESIDENT);
        verify(mAlexaAppManager).onOpenAlexaSession();
    }

    /**
     * Method to test input key_service listener key_cb_long.
     */
    @Test
    public void test_inputKeyServiceListener_naviStart() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(true);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.PHONE);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_RESIDENT);
        verify(mAlexaAppManager, never()).onOpenAlexaSession();
    }

    /**
     * Method to test input key_service listener key_cb_long.
     */
    @Test
    public void test_inputKeyServiceListener_naviStartLongPress() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(true);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.PHONE);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.LONG_PRESS, EKeyPriority.PRIORITY_RESIDENT);
        verify(mAlexaAppManager, never()).onOpenAlexaSession();
    }

    /**
     * Method to test RestoreCallback.
     */
    @Test
    public void test_restoreCallback_onAppManagerRestoreComplete() throws PackageManager.NameNotFoundException {
        FeatureSetManager featureSetManager = mock(FeatureSetManager.class);
        Whitebox.setInternalState(mAdapterServiceManager, "mFeatureSetManager",
                featureSetManager);
        AppRestoreManager.IRestoreCallback listener
                = Whitebox.getInternalState(mAdapterServiceManager, "mRestoreCallback");
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady",
                true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled",
                false);
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        PackageInfo packageInfo = mock(PackageInfo.class);
        when(packageManager.getPackageInfo(AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME, 0))
                .thenReturn(packageInfo);
        listener.onAppManagerRestoreComplete(true);
        verify(featureSetManager).init(any(), any());
    }

    /**
     * Method to test RestoreCallback onRestoreComplete app not installed.
     */
    @Test
    public void test_restoreCallback_onAppManagerRestoreCompletePackageNotFound() {
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread",
                mock(HandlerThread.class));
        FeatureSetManager featureSetManager = mock(FeatureSetManager.class);
        Whitebox.setInternalState(mAdapterServiceManager, "mFeatureSetManager",
                featureSetManager);
        AppRestoreManager.IRestoreCallback listener
                = Whitebox.getInternalState(mAdapterServiceManager, "mRestoreCallback");
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady",
                true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled",
                false);
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        listener.onAppManagerRestoreComplete(true);
        verify(featureSetManager, never()).init(any(), any());
    }

    /**
     * Method to test RestoreCallback onRestoreComplete VpsReadyFalse.
     */
    @Test
    public void test_restoreCallback_onAppManagerRestoreCompleteVpsReadyFalse()
            throws PackageManager.NameNotFoundException {
        FeatureSetManager featureSetManager = mock(FeatureSetManager.class);
        Whitebox.setInternalState(mAdapterServiceManager, "mFeatureSetManager",
                featureSetManager);
        AppRestoreManager.IRestoreCallback listener
                = Whitebox.getInternalState(mAdapterServiceManager, "mRestoreCallback");
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady",
                false);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled",
                false);
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        PackageInfo packageInfo = mock(PackageInfo.class);
        when(packageManager.getPackageInfo(AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME, 0))
                .thenReturn(packageInfo);
        listener.onAppManagerRestoreComplete(true);
        verify(featureSetManager, never()).init(any(), any());
    }

    /**
     * Method to test RestoreCallback false.
     */
    @Test
    public void test_restoreCallback_onAppManagerRestoreCompleteFalse() {
        FeatureSetManager featureSetManager = mock(FeatureSetManager.class);
        Whitebox.setInternalState(mAdapterServiceManager, "mFeatureSetManager",
                featureSetManager);
        AppRestoreManager.IRestoreCallback listener
                = Whitebox.getInternalState(mAdapterServiceManager, "mRestoreCallback");
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady", true);
        listener.onAppManagerRestoreComplete(false);
        verify(featureSetManager, never()).init(any(), any());
    }

    /**
     * Method to test tryStart postAction.
     */
    @Test
    public void test_tryStart_postAction() throws Exception {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady",
                true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled",
                true);
        Whitebox.invokeMethod(mAdapterServiceManager, "tryStart",
                mAlexaMediaManager);
        verify(mAlexaMediaManager).init(any());
    }

    /**
     * Method to test tryStart isAlexaSourceActive.
     */
    @Test
    public void test_tryStart_isAlexaSourceActive() throws Exception {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady", true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled", true);
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        Whitebox.invokeMethod(mAdapterServiceManager, "tryStart",
                mAlexaMediaManager);
        verify(mAlexaMediaManager).init(any());
    }

    /**
     * Method to test tryStart mediaInit HandlerThreadNew.
     */
    @Test
    public void test_tryStart_mediaInitHandlerThreadNew() throws Exception {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady",
                true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled",
                false);
        Whitebox.setInternalState(mAdapterServiceManager, "mMediaInitHandlerThread",
                mHandlerThread);
        Whitebox.setInternalState(mAdapterServiceManager, "mMediaInitHandler",
                (Object) null);
        when(mHandlerThread.getState()).thenReturn(Thread.State.NEW);
        Whitebox.invokeMethod(mAdapterServiceManager, "tryStart",
                mAlexaMediaManager);
        assertNotNull(Whitebox.getInternalState(mAdapterServiceManager, "mMediaInitHandler"));
    }

    /**
     * Method to test tryStart mediaInit HandlerThreadWait.
     */
    @Test
    public void test_tryStart_mediaInitHandlerThreadWait() throws Exception {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady",
                true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled",
                false);
        Whitebox.setInternalState(mAdapterServiceManager, "mMediaInitHandlerThread",
                mHandlerThread);
        Whitebox.setInternalState(mAdapterServiceManager, "mMediaInitHandler",
                (Object) null);
        when(mHandlerThread.getState()).thenReturn(Thread.State.WAITING);
        Whitebox.invokeMethod(mAdapterServiceManager, "tryStart",
                mAlexaMediaManager);
        assertNotNull(Whitebox.getInternalState(mAdapterServiceManager, "mMediaInitHandler"));
    }

    /**
     * Method to test tryStart mediaInit HandlerThreadTerminated.
     */
    @Test
    public void test_tryStart_mediaInitHandlerThreadTerminated() throws Exception {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady",
                true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled",
                false);
        Whitebox.setInternalState(mAdapterServiceManager, "mMediaInitHandlerThread",
                mHandlerThread);
        Whitebox.setInternalState(mAdapterServiceManager, "mMediaInitHandler",
                (Object) null);
        when(mHandlerThread.getState()).thenReturn(Thread.State.TERMINATED);
        Whitebox.invokeMethod(mAdapterServiceManager, "tryStart",
                mAlexaMediaManager);
        assertNotNull(Whitebox.getInternalState(mAdapterServiceManager, "mMediaInitHandler"));
    }

    /**
     * Method to test tryStart mediaInit HandlerThreadBlocked.
     */
    @Test
    public void test_tryStart_mediaInitHandlerThreadBlocked() throws Exception {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady",
                true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled",
                false);
        Whitebox.setInternalState(mAdapterServiceManager, "mMediaInitHandlerThread",
                mHandlerThread);
        Whitebox.setInternalState(mAdapterServiceManager, "mMediaInitHandler",
                (Object) null);
        when(mHandlerThread.getState()).thenReturn(Thread.State.BLOCKED);
        Whitebox.invokeMethod(mAdapterServiceManager, "tryStart",
                mAlexaMediaManager);
        assertNull(Whitebox.getInternalState(mAdapterServiceManager, "mMediaInitHandler"));
    }

    /**
     * Method to test tryStart mediaInit HandlerThreadNull.
     */
    @Test
    public void test_tryStart_mediaInitHandlerThreadNull() throws Exception {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady",
                true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled",
                false);
        Whitebox.setInternalState(mAdapterServiceManager, "mMediaInitHandlerThread",
                (Object) null);
        when(mHandlerThread.getState()).thenReturn(Thread.State.BLOCKED);
        Whitebox.invokeMethod(mAdapterServiceManager, "tryStart",
                mAlexaMediaManager);
        assertNotNull(Whitebox.getInternalState(mAdapterServiceManager, "mMediaInitHandler"));
    }

    /**
     * Method to test vehiclePowerListener stopApplication.
     */
    @Test
    public void test_vehiclePowerListener_stopApplication() {
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread",
                mHandlerThread);
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandler",
                mHandler);
        HandlerThread mediaInitHandler = mock(HandlerThread.class);
        Whitebox.setInternalState(mAdapterServiceManager, "mMediaInitHandlerThread",
                mediaInitHandler);
        Handler mediaHandler = mock(Handler.class);
        Whitebox.setInternalState(mAdapterServiceManager, "mMediaInitHandler",
                mediaHandler);
        VehiclePowerManager.IVehiclePowerServiceListener listener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        listener.onAppStop();
        verify(mHandler, never()).removeCallbacksAndMessages(any());
        verify(mHandlerThread, never()).quit();
        verify(mHandlerThread, never()).interrupt();
        verify(mediaInitHandler, never()).quit();
        verify(mediaInitHandler, never()).interrupt();
        verify(mediaHandler, never()).removeCallbacksAndMessages(any());
    }

    /**
     * Method to test vehiclePowerListener startApplication.
     */
    @Test
    public void test_vehiclePowerListener_startApplication() {
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread",
                mHandlerThread);
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandler",
                mHandler);
        VehiclePowerManager.IVehiclePowerServiceListener listener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        listener.onAppStart();
        when(mHandlerThread.getState()).thenReturn(Thread.State.TERMINATED);
        ArgumentCaptor<Runnable> runnable = ArgumentCaptor.forClass(Runnable.class);
        verify(mHandler).post(runnable.capture());
        runnable.getValue().run();
        verify(mVehiclePowerManager).notifyStartComplete();
        verify(AppRestoreManager.getInstance()).init(any(), any());
    }

    /**
     * Method to test inputKeyServiceListener onKeyEvent InterruptAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyEventInterruptAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.NAV);
        mInputKeyServiceListener.onKeyEvent(EKey.LEFT, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyEvent back button InterruptAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyEventBackInterruptAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.NAV);
        mInputKeyServiceListener.onKeyEvent(EKey.BACK, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyEvent tune scroll button  InterruptAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyEventTuneScrollInterruptAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.NAV);
        mInputKeyServiceListener.onKeyEvent(EKey.TUNE_SCROLL, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyEvent browse enter button  InterruptAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyEventBrowseEnterInterruptAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.NAV);
        mInputKeyServiceListener.onKeyEvent(EKey.BROWSE_ENTER, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyEvent mode advance InterruptAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyEventSwcInterruptAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.NAV);
        mInputKeyServiceListener.onKeyEvent(EKey.MODE_ADVANCE, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyEvent right button InterruptAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyEventRightInterruptAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.NAV);
        mInputKeyServiceListener.onKeyEvent(EKey.RIGHT, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyEventHandle CloseAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyEventHandleCloseAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.NAV);
        mInputKeyServiceListener.onKeyEvent(EKey.LEFT, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_RESIDENT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyEventHandle CloseAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyEventNotHandled() {
        mInputKeyServiceListener.onKeyEvent(EKey.LEFT, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_OVERLAY);
        verifyZeroInteractions(mAlexaAppManager);
    }

    /**
     * Method to test inputKeyServiceListener onKeyEventHandle CloseAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyCbCloseAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.NAV);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.LONG_PRESS, EKeyPriority.PRIORITY_OVERLAY);
        verify(mAlexaAppManager).interruptAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyEventHandle interruptAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyCbInterruptAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.NAV);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.LONG_PRESS, EKeyPriority.PRIORITY_OVERLAY);
        verify(mAlexaAppManager).interruptAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyEventHandle voice interruptAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyCbVoiceInterruptAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.NAV);
        mInputKeyServiceListener.onKeyEvent(EKey.VOICE_RECOGNITION, EKeyAction.LONG_PRESS, EKeyPriority.PRIORITY_OVERLAY);
        verify(mAlexaAppManager).interruptAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyEventHandle voice openAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyLongPressEventVoiceOpenAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isCallActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.PHONE);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.SHORT_PRESS,
                EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).onOpenAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyShortPressEventVoiceOpenAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyShortPressEventVoiceOpenAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.PHONE);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).onOpenAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener onKeyLongPressEventVoiceSendNav.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyLongPressEventVoiceSendNav() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(true);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.HOME);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.LONG_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verifyZeroInteractions(mAlexaAppManager);
    }

    /**
     * Method to test inputKeyServiceListener onKeyHybridRelease.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyHybridRelease() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(true);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.HOME);
        mInputKeyServiceListener.onKeyEvent(EKey.PHONE_ANSWER, EKeyAction.PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verifyZeroInteractions(mAlexaAppManager);
    }

    /**
     * Method to test inputKeyServiceListener btDeviceConnected interruptAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_btDeviceConnected_interruptAlexaSession() {
        when(mAlexaPhoneManager.isBtDeviceConnected()).thenReturn(true);
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(true);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.HOME);
        mInputKeyServiceListener.onKeyEvent(EKey.VOICE_RECOGNITION, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).interruptAlexaSession();
    }

    /**
     * Method to test inputKeyServiceListener btDeviceConnected interruptAlexaSession.
     */
    @Test
    public void test_inputKeyServiceListener_btDeviceConnected_openAlexaSession() {
        when(mAlexaPhoneManager.isBtDeviceConnected()).thenReturn(true);
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        when(mAlexaAudioModeManager.isTomTomVrActive()).thenReturn(false);
        Whitebox.setInternalState(ScreenManager.getInstance(), "mTopActivity",
                Constants.ScreenName.HOME);
        mInputKeyServiceListener.onKeyEvent(EKey.VOICE_RECOGNITION, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).interruptAlexaSession();
    }

    /**
     * Method to test back closeAlexaSession.
     */
    @Test
    public void test_back_closeAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.BACK, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test preset closeAlexaSession.
     */
    @Test
    public void test_preset_closeAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.PRESET, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test seek up closeAlexaSession.
     */
    @Test
    public void test_seek_up_closeAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.SEEK_UP, EKeyAction.LONG_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager, never()).closeAlexaSession();
    }

    /**
     * Method to test left closeAlexaSession.
     */
    @Test
    public void test_left_closeAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.LEFT, EKeyAction.LONG_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test seek up closeAlexaSession.
     */
    @Test
    public void test_tuneScroll_closeAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.TUNE_SCROLL, -1, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test back closeAlexaSession.
     */
    @Test
    public void test_back_NotHandled_closeAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.BACK, EKeyAction.PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager, never()).closeAlexaSession();
    }

    /**
     * Method to test seekUp sourceActive.
     */
    @Test
    public void test_seekUp_sourceActive() {
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.SEEK_UP, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaMediaManager).playNext();
    }

    /**
     * Method to test seekDown sourceActive.
     */
    @Test
    public void test_seekDown_sourceActive() {
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.SEEK_DOWN, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaMediaManager).playPrevious();
    }

    /**
     * Method to test left sourceActive.
     */
    @Test
    public void test_left_sourceActive() {
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.LEFT, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaMediaManager).playPrevious();
    }

    /**
     * Method to test right sourceActive.
     */
    @Test
    public void test_right_sourceActive() {
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.RIGHT, EKeyAction.SHORT_PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaMediaManager).playNext();
    }

    /**
     * Method to test tune scroll sourceActive.
     */
    @Test
    public void test_tuneScroll_sourceActive() {
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.TUNE_SCROLL, 1, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaMediaManager, never()).playNext();
    }

    /**
     * Method to test ok sourceActive.
     */
    @Test
    public void test_ok_sourceActive() {
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.OK, EKeyAction.PRESS, EKeyPriority.PRIORITY_INTERRUPT);
        verifyZeroInteractions(mAlexaMediaManager);
    }

    /**
     * Method to test audioListener voicePause.
     */
    @Test
    public void test_audioListener_voicePause() {
        mAudioListener.onAudioFocusChange(AlexaAdapterManager.VOICE, AlexaAdapterManager.ACTION_PAUSE,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR, AudioModeManager.REASON_SOURCE_CHANGE);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.VOICE, AlexaAdapterManager.ACTION_PAUSE);
    }

    /**
     * Method to test audioListener muteOn.
     */
    @Test
    public void test_audioListener_muteOn() {
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        mAudioListener.onMuteStateChange(AudioModeManager.MUTE_ON);
        verify(mAlexaMediaManager).pause();
    }

    /**
     * Method to test audioListener muteOff.
     */
    @Test
    public void test_audioListener_muteOff() {
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        mAudioListener.onMuteStateChange(AudioModeManager.MUTE_OFF);
        verify(mAlexaMediaManager).play();
    }

    /**
     * Method to test audioListener muteOff invalidEvent.
     */
    @Test
    public void test_audioListener_muteOff_invalidEvent() {
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        mAudioListener.onMuteStateChange(-1);
        verify(mAlexaMediaManager, never()).play();
    }

    /**
     * Method to test audioListener muteOffSourceNotActive.
     */
    @Test
    public void test_audioListener_muteOffSourceNotActive() {
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(false);
        mAudioListener.onMuteStateChange(AudioModeManager.MUTE_OFF);
        verify(mAlexaMediaManager, never()).play();
    }

    /**
     * Method to test requestAudioSource wuw.
     */
    @Test
    public void test_requestAudioSource_wuw() {
        mAdapterServiceManager.requestAudioSource(AlexaAdapterManager.WUW);
        verify(mAlexaAudioModeManager).requestAudioSource(AlexaAdapterManager.WUW);
    }

    /**
     * Method to test abandonAudioSource voice.
     */
    @Test
    public void test_abandonAudioSource_voice() {
        when(mAlexaAudioModeManager.isIsWuWEnabled()).thenReturn(false);
        mAdapterServiceManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        verify(mAlexaAudioModeManager).abandonAudioSource(AlexaAdapterManager.VOICE);
    }

    /**
     * Method to test abandonAudioSource voice.
     */
    @Test
    public void test_abandonAudioSource_voiceWuwEnabled() {
        when(mAlexaAudioModeManager.isIsWuWEnabled()).thenReturn(true);
        mAdapterServiceManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        verify(mAlexaAudioModeManager).abandonAudioSource(AlexaAdapterManager.VOICE);
    }

    /**
     * Method to test audioListener onRequestInformationAction.
     */
    @Test
    public void test_audioListener_onRequestInformationAction() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.VOICE);
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR_PREPARATION);
        mAudioListener.onRequestInformationAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_START);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_START);
    }

    /**
     * Method to test audioListener onRequestInformationAction_Not_VOICE.
     */
    @Test
    public void test_audioListener_onRequestInformationAction_not_voice() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.MEDIA);
        mAudioListener.onRequestInformationAction(AlexaAdapterManager.MEDIA,
                AlexaAdapterManager.ACTION_START);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.MEDIA,
                AlexaAdapterManager.ACTION_START);
    }

    /**
     * Method to test inputKeyServiceListener onKeyLongPressEventActionInvalid.
     */
    @Test
    public void test_inputKeyServiceListener_onKeyLongPressEventActionInvalid() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyLongPressEvent(EKey.BROWSE_ENTER);
        verifyZeroInteractions(mAlexaAppManager);
    }

    /**
     * Method to test isAlexaAppInstalled throwsException.
     */
    @Test
    public void test_isAlexaAppInstalled_throwsException() throws Exception {
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        String packageName = AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME;
        when(packageManager.getPackageInfo(packageName, 0))
                .thenThrow(PackageManager.NameNotFoundException.class);
        boolean isAlexaAppInstalled = Whitebox.invokeMethod(mAdapterServiceManager,
                "isAlexaAppInstalled");
        assertFalse(isAlexaAppInstalled);
    }

    /**
     * Method to test isAlexaAppInstalled with testAppPackage.
     */
    @Test
    public void test_isAlexaAppInstalled_testAppPackage() throws Exception {
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        String packageName = AlexaAdapterManager.TEST_APP_PACKAGE_NAME;
        when(packageManager.getPackageInfo(packageName, 0))
                .thenReturn(mock(PackageInfo.class));
        boolean isAlexaAppInstalled = Whitebox.invokeMethod(mAdapterServiceManager,
                "isAlexaAppInstalled");
        assertTrue(isAlexaAppInstalled);
    }

    /**
     * Method to test tuneScroll interruptAlexaSession.
     */
    @Test
    public void test_tuneScroll_interruptAlexaSession() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.TUNE_SCROLL, -1, EKeyPriority.PRIORITY_INTERRUPT);
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method to test tuneScroll sessionInactive.
     */
    @Test
    public void test_tuneScroll_sessionInactive() {
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        mInputKeyServiceListener.onKeyEvent(EKey.TUNE_SCROLL, -1, EKeyPriority.PRIORITY_INTERRUPT);
        verifyZeroInteractions(mAlexaAppManager);
    }

    /**
     * Method to test initMediaManager invalidPackage.
     */
    @Test
    public void test_initMediaManager_invalidPackage() throws Exception {
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        String packageName = AlexaAdapterManager.TEST_APP_PACKAGE_NAME;
        when(packageManager.getPackageInfo(packageName, 0))
                .thenThrow(PackageManager.NameNotFoundException.class);
        Whitebox.invokeMethod(mAdapterServiceManager,
                "initMediaManager", "", "");
        verifyNoMoreInteractions(mAlexaMediaManager);
        verifyNoMoreInteractions(mAlexaTestMediaManager);
    }

    /**
     * Method to test infotainmentStateListener_notifyServiceConnected.
     */
    @Test
    public void test_infotainmentStateListener_notifyServiceConnected() {
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        infotainmentStateListener.notifyServiceConnected();
        verifyZeroInteractions(mAlexaMediaManager);
        verifyZeroInteractions(mAlexaTestMediaManager);
    }

    /**
     * Method to test infotainmentStateListener_onAudioModeChange.
     */
    @Test
    public void test_infotainmentStateListener_onAudioModeChange() {
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        EAudioMode eAudioMode = mock(EAudioMode.class);
        infotainmentStateListener.onAudioModeChange(eAudioMode);
        verify(mAlexaMediaManager).onAudioModeChange(eAudioMode);
        verify(mAlexaTestMediaManager).onAudioModeChange(eAudioMode);
    }

    /**
     * Method to test infotainmentStateListener_onSystemStateChange.
     */
    @Test
    public void test_infotainmentStateListener_onSystemStateChange() {
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        ESystemState eSystemState = mock(ESystemState.class);
        infotainmentStateListener.onSystemStateChange(eSystemState);
        verify(mAlexaMediaManager).onSystemStateChange(eSystemState);
        verify(mAlexaTestMediaManager).onSystemStateChange(eSystemState);
    }

    /**
     * Method to test infotainmentStateListener_onEisStateChange.
     */
    @Test
    public void test_infotainmentStateListener_onEisStateChange() {
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        EISState eisState = mock(EISState.class);
        infotainmentStateListener.onEisStateChange(eisState);
        verify(mAlexaMediaManager).onEisStateChange(eisState);
        verify(mAlexaTestMediaManager).onEisStateChange(eisState);
    }

    /**
     * Method to test infotainmentStateListener_onEisStateChange.
     */
    @Test
    public void test_ipcServiceListener_notifyServiceConnected() {
        IpcServiceManager.IpcServiceListener ipcServiceListener
                = Whitebox.getInternalState(mAdapterServiceManager,
                "mIpcServiceListener");
        ipcServiceListener.notifyServiceConnected();
        verify(mAlexaInfotainmentStateManager).init(any(), any());
    }

    /**
     * Method to test isServiceReady.
     */
    @Test
    public void test_isServiceReady() {
        Whitebox.setInternalState(mAdapterServiceManager,
                "mIsServiceReady", true);
        TestCase.assertTrue(mAdapterServiceManager.isServiceReady());
    }

    /**
     * Method to test onCarPlayConnectionStateChanged.
     */
    @Test
    public void test_onCarPlayConnectionStateChanged() {
        CarPlayConnectionState state = CarPlayConnectionState.CONNECTED;
        String deviceId = "deviceId";
        mAdapterServiceManager.onCarPlayConnectionStateChanged(deviceId, state);
        verify(mAlexaAppManager).onCarPlayConnectionStateChanged(deviceId, state);
    }

    /**
     * Method to test onPrimaryPhoneChanged.
     */
    @Test
    public void test_onPrimaryPhoneChanged() {
        String deviceId = "deviceId";
        mAdapterServiceManager.onPrimaryPhoneChanged(deviceId);
        verify(mAlexaAppManager).onPrimaryPhoneChanged(deviceId);
    }

    /**
     * Method to test locale change event.
     */
    @Test
    public void test_deviceLocaleChange() {
        mAdapterServiceManager.deviceLanguageChange();
        verify(mAlexaMediaManager).deviceLanguageChanged();
        verify(mAlexaTestMediaManager).deviceLanguageChanged();
    }

    /**
     * Method to test getStartedButtonActivated.
     */
    @Test
    public void test_getStartedButtonActivated() {
        mAdapterServiceManager.getStartedButtonActivated();
        verify(mAlexaMediaManager).getStartedButtonActivated();
        verify(mAlexaTestMediaManager).getStartedButtonActivated();
    }

    /**
     * Method to test registerAlexaMediaListener_emptyList.
     */
    @Test
    public void test_registerAlexaMediaListener_nullList() {
        mAlexaMediaListeners.put(Constants.MediaManagerType.MEDIA_MANAGER, null);
        IAlexaMediaListener mock = mock(IAlexaMediaListener.class);
        mAdapterServiceManager.registerAlexaMediaListener(AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME, mock);
        mAlexaMediaListeners = Whitebox.getInternalState(mAdapterServiceManager, "mAlexaMediaListeners");
        assertNotNull(mAlexaMediaListeners.get(Constants.MediaManagerType.MEDIA_MANAGER));
    }

    /**
     * Method to test registerAlexaMediaListener_emptyListNotNull.
     */
    @Test
    public void test_registerAlexaMediaListener_emptyListNotNull() {
        IAlexaMediaListener listener = mAlexaMediaListeners.get(Constants.MediaManagerType.MEDIA_MANAGER);
        IAlexaMediaListener mediaListener = mock(IAlexaMediaListener.class);
        mAdapterServiceManager.registerAlexaMediaListener(AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME, mediaListener);
        if (listener != null) {
            assertNotEquals(listener, mediaListener);
        }
    }

    /**
     * Method to test unRegisterAlexaMediaListener_mediaList.
     */
    @Test
    public void test_unRegisterAlexaMediaListener_mediaList() {
        IAlexaMediaListener mediaListener = mock(IAlexaMediaListener.class);
        mAlexaMediaListeners.put(Constants.MediaManagerType.MEDIA_MANAGER, mediaListener);
        mAdapterServiceManager.unRegisterAlexaMediaListener(mediaListener);
        mAlexaMediaListeners = Whitebox.getInternalState(mAdapterServiceManager, "mAlexaMediaListeners");
        assertNull(mAlexaMediaListeners.get(Constants.MediaManagerType.MEDIA_MANAGER));
    }

    /**
     * Method to test unRegisterAlexaMediaListener_nullListTestManager.
     */
    @Test
    public void test_unRegisterAlexaMediaListener_nullListTestManager() {
        mAlexaMediaListeners.put(Constants.MediaManagerType.MEDIA_MANAGER_TEST, null);
        IAlexaMediaListener mock = mock(IAlexaMediaListener.class);
        mAdapterServiceManager.unRegisterAlexaMediaListener(mock);
        mAlexaMediaListeners = Whitebox.getInternalState(mAdapterServiceManager, "mAlexaMediaListeners");
        assertNull(mAlexaMediaListeners.get(Constants.MediaManagerType.MEDIA_MANAGER_TEST));
    }

    /**
     * Method to test unRegisterAlexaMediaListener_nullList.
     */
    @Test
    public void test_unRegisterAlexaMediaListener_nullList() {
        mAlexaMediaListeners.put(Constants.MediaManagerType.MEDIA_MANAGER, null);
        IAlexaMediaListener mock = mock(IAlexaMediaListener.class);
        mAdapterServiceManager.unRegisterAlexaMediaListener(mock);
        mAlexaMediaListeners = Whitebox.getInternalState(mAdapterServiceManager, "mAlexaMediaListeners");
        assertNull(mAlexaMediaListeners.get(Constants.MediaManagerType.MEDIA_MANAGER));
    }

    /**
     * Method to test unRegisterAlexaMediaListener_emptyListNotNull.
     */
    @Test
    public void test_unRegisterAlexaMediaListener_nonEmptyList() {
        IAlexaMediaListener mediaListener = mock(IAlexaMediaListener.class);
        mAlexaMediaListeners.put(Constants.MediaManagerType.MEDIA_MANAGER_TEST,
                mediaListener);
        mAdapterServiceManager.unRegisterAlexaMediaListener(mediaListener);
        mAlexaMediaListeners = Whitebox.getInternalState(mAdapterServiceManager, "mAlexaMediaListeners");
        assertNull(mAlexaMediaListeners.get(Constants.MediaManagerType.MEDIA_MANAGER_TEST));
    }

    /**
     * Method to test unRegisterAlexaMediaListener_emptyListNotNull.
     */
    @Test
    public void test_unRegisterMediaManagerListener_emptyListNotNull() {
        IAlexaMediaListener mediaListener = mock(IAlexaMediaListener.class);
        mAlexaMediaListeners.put(Constants.MediaManagerType.MEDIA_MANAGER_TEST,
                mediaListener);
        mAdapterServiceManager.unRegisterAlexaMediaListener(mediaListener);
        mAlexaMediaListeners = Whitebox.getInternalState(mAdapterServiceManager, "mAlexaMediaListeners");
        assertNull(mAlexaMediaListeners.get(Constants.MediaManagerType.MEDIA_MANAGER_TEST));
    }

    /**
     * Method to test register media manager listener.
     */
    @Test
    public void test_registerMediaManagerListener() throws Exception {
        when(mAlexaMediaManager.getMediaMgrType())
                .thenReturn(Constants.MediaManagerType.MEDIA_MANAGER);
        IAlexaMediaListener mediaListener = mock(IAlexaMediaListener.class);
        mAlexaMediaListeners.put(Constants.MediaManagerType.MEDIA_MANAGER, mediaListener);
        Whitebox.invokeMethod(mAdapterServiceManager, "registerMediaManagerListener",
                mAlexaMediaManager);
        verify(mAlexaMediaManager).registerAlexaMediaListener(mediaListener);
    }

    /**
     * Method to test alexaButtonActivated.
     */
    @Test
    public void test_alexaButtonActivated() {
        mAdapterServiceManager.alexaButtonActivated();
        verify(mAlexaAppManager).onOpenAlexaSession();
    }

    /**
     * Method to test micEventListener.
     */
    @Test
    public void test_micEventListener_vrStart() {
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        mAlexaAppManager.onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_START);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_START);
    }

    /**
     * Method to test micEventListener not calling if alexa vr is not active.
     */
    @Test
    public void test_micEventListener_not_vrStart() {
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        verify(mAlexaAppManager,never()).onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_START);
    }
    /**
     * Method to test micEventListener micVoiceRelease.
     */
    @Test
    public void test_micEventListener_micVoiceRelease() {
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_STOP);
    }

    /**
     * Method to test micEventListener micVoiceDeny.
     */
    @Test
    public void test_micEventListener_micVoiceDeny() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.VOICE);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_NOT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test micEventListener micVoiceError.
     */
    @Test
    public void test_micEventListener_micVoiceError() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.VOICE);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_ERROR,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test micEventListener micVoiceMicSource.
     */
    @Test
    public void test_micEventListener_micVoiceMicSource() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.WUW);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_ERROR,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test micEventListener wuwStart.
     */
    @Test
    public void test_micEventListener_wuwStart() {
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_START);
    }

    /**
     * Method to test micEventListener micWuwRelease.
     */
    @Test
    public void test_micEventListener_micWuwRelease() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAppManager,never()).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_PAUSE);
    }

    /**
     * Method to test micEventListener micWuwRelease for ALEXA_WUW state.
     */
    @Test
    public void test_micEventListener_micWuwRelease_alexaWuw() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        setAlexaStatus(Constants.AlexaStatus.ALEXA_WUW);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_PAUSE);
    }

    /**
     * Method to test micEventListener micWuwRelease for ALEXA_WUW_CAMERA state.
     */
    @Test
    public void test_micEventListener_micWuwRelease_alexaWuwCamera() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        setAlexaStatus(Constants.AlexaStatus.ALEXA_WUW_CAMERA);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAppManager,never()).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_PAUSE);
    }

    /**
     * Method to test micEventListener micWuwDeny.
     */
    @Test
    public void test_micEventListener_micWuwDeny() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.VOICE);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_NOT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test micEventListener micWuwError.
     */
    @Test
    public void test_micEventListener_micWuwError() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.VOICE);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_ERROR,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test micEventListener micWuwMicSource.
     */
    @Test
    public void test_micEventListener_micWuwMicSource() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.VOICE);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_ERROR,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test micEventListener CallStart.
     */
    @Test
    public void test_micEventListener_callStart() {
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.CALL,
                AlexaAdapterManager.ACTION_START);
    }

    /**
     * Method to test micEventListener micCallRelease.
     */
    @Test
    public void test_micEventListener_micCallRelease() {
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.CALL,
                AlexaAdapterManager.ACTION_STOP);
    }

    /**
     * Method to test micEventListener micCallDeny.
     */
    @Test
    public void test_micEventListener_micCallDeny() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.VOICE);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_NOT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.CALL,
                AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test micEventListener micCallError.
     */
    @Test
    public void test_micEventListener_micCallError() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.VOICE);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_ERROR,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.CALL,
                AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test micEventListener micCallMicSource.
     */
    @Test
    public void test_micEventListener_micCallMicSource() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.VOICE);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_ERROR,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.CALL,
                AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test micEventListener notHandled.
     */
    @Test
    public void test_micEventListener_notHandled() {
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.CALL,
                AlexaAdapterManager.ACTION_START);
    }

    /**
     * Method to test micEventListener notHandled.
     */
    @Test
    public void test_inputKeyServiceListener_tHandled() {
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.CALL,
                AlexaAdapterManager.ACTION_START);
    }

    /**
     * Method to test feature set_service listener.
     */
    @Test
    public void test_featureSetServiceListener_notifyServiceConnected() {
        PowerMockito.mockStatic(ScreenManager.class);
        when(ScreenManager.getInstance()).thenReturn(mock(ScreenManager.class));
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady", true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled", true);
        Whitebox.setInternalState(mAdapterServiceManager, "mFeatureSetManager",
                mock(FeatureSetManager.class));
        FeatureSetManager.IFeatureSetServiceListener listener
                = Whitebox.getInternalState(mAdapterServiceManager, "mFeatureSetServiceListener");
        listener.notifyServiceConnected();
        verify(mAlexaVehicleConfigManager).init();
        verify(ScreenManager.getInstance()).init(mContext);
    }

    /**
     * Method to test infotainmentStateListener_notifyServiceConnected service not ready.
     */
    @Test
    public void test_infotainmentStateListener_notifyServiceConnected_serviceNotReady() {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsServiceReady", false);
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        infotainmentStateListener.notifyServiceConnected();
        verifyZeroInteractions(mAlexaMediaManager);
        verifyZeroInteractions(mAlexaTestMediaManager);
    }

    /**
     * Method to test infotainmentStateListener_notifyServiceConnected service not ready and buffer ready.
     */
    @Test
    public void test_infotainmentStateListener_notifyServiceConnected_serviceNotReady_bufferReady() {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsServiceReady", false);
        when(mAlexaAppManager.isAlexaAppRegistered()).thenReturn(true);
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        infotainmentStateListener.notifyServiceConnected();
        verifyZeroInteractions(mAlexaMediaManager);
        verifyZeroInteractions(mAlexaTestMediaManager);
    }

    /**
     * Method test reRegisterApplication vrNotActive.
     */
    @Test
    public void test_reRegisterApplication_vrNotActive() throws Exception  {
        Whitebox.invokeMethod(mAdapterServiceManager,"reRegisterApplication");
        verify(mAlexaAppManager, never()).setBufferReady(false);
        verify(mAlexaAudioModeManager, never()).resetWuwState();
    }

    /**
     * Method test reRegisterApplication vrActive.
     */
    @Test
    public void test_reRegisterApplication_vrActive() throws Exception  {
        Whitebox.invokeMethod(mAdapterServiceManager,"reRegisterApplication");
        verify(mAlexaAudioModeManager).startWuwProcessing();
    }

    /**
     * Method test reRegisterApplication musicSource_notActive.
     */
    @Test
    public void test_reRegisterApplication_musicSource_notActive() throws Exception  {
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(false);
        when(mAlexaAppManager.getPreviousSourceAction(AlexaAdapterManager.MEDIA))
                .thenReturn(AlexaAdapterManager.ACTION_STOP);
        Whitebox.invokeMethod(mAdapterServiceManager,"reRegisterApplication");
        verify(mAlexaAudioModeManager).startWuwProcessing();
        verify(mExternalInputKeyManager, never()).subscribeHardKeyForAlexaSource();
    }

    /**
     * Method test reRegisterApplication musicSource_notActive.
     */
    @Test
    public void test_reRegisterApplication_musicSource_wuwEnabledBufferNotReady() throws Exception  {
        when(mAlexaAudioModeManager.isIsWuWEnabled()).thenReturn(true);
        when(mAlexaAppManager.isIsBufferReady()).thenReturn(false);
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(false);
        when(mAlexaAppManager.getPreviousSourceAction(AlexaAdapterManager.MEDIA))
                .thenReturn(AlexaAdapterManager.ACTION_STOP);
        Whitebox.invokeMethod(mAdapterServiceManager,"reRegisterApplication");
        verify(mAlexaAudioModeManager).startWuwProcessing();
        verify(mExternalInputKeyManager, never()).subscribeHardKeyForAlexaSource();
    }

    /**
     * Method test reRegisterApplication musicSource_notActive.
     */
    @Test
    public void test_reRegisterApplication_musicSource_micSource() throws Exception  {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        when(mAlexaAudioModeManager.isIsWuWEnabled()).thenReturn(true);
        when(mAlexaAppManager.isIsBufferReady()).thenReturn(false);
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(false);
        when(mAlexaAppManager.getPreviousSourceAction(AlexaAdapterManager.MEDIA))
                .thenReturn(AlexaAdapterManager.ACTION_STOP);
        Whitebox.invokeMethod(mAdapterServiceManager,"reRegisterApplication");
        verify(mAlexaAudioModeManager).startWuwProcessing();
        verify(mExternalInputKeyManager, never()).subscribeHardKeyForAlexaSource();
        verify(mAlexaAppManager).notifyAudioBufferSharedMemory();
    }

    /**
     * Method to test audioListener musicStart.
     */
    @Test
    public void test_audioListener_musicStart() {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsServiceReady", true);
        mAudioListener.onAudioFocusChange(AlexaAdapterManager.MEDIA, AlexaAdapterManager.ACTION_START,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC, AudioModeManager.REASON_SOURCE_CHANGE);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.MEDIA, AlexaAdapterManager.ACTION_START);

    }

    /**
     * Method to test audioListener musicStop.
     */
    @Test
    public void test_audioListener_musicStop() {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsServiceReady", true);
        mAudioListener.onAudioFocusChange(AlexaAdapterManager.MEDIA, AlexaAdapterManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC, AudioModeManager.REASON_SOURCE_CHANGE);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.MEDIA, AlexaAdapterManager.ACTION_STOP);
    }

    /**
     * Method to test audioListener musicPause.
     */
    @Test
    public void test_audioListener_musicPause() {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsServiceReady", true);
        mAudioListener.onAudioFocusChange(AlexaAdapterManager.MEDIA, AlexaAdapterManager.ACTION_PAUSE,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC, AudioModeManager.REASON_SOURCE_CHANGE);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.MEDIA, AlexaAdapterManager.ACTION_PAUSE);
    }

    /**
     * Method to test micEventListener notHandled.
     */
    @Test
    public void test_subscribeAlexaAdapterScreenListener() {
        IAlexaAdapterScreenListener listener = mock(IAlexaAdapterScreenListener.class);
        mAdapterServiceManager.subscribeAlexaAdapterScreenListener(listener);
        verify(mAlexaScreenListener).addScreenListener(listener);
    }

    @Test
    public void test_setDisplayCardStatusTrue() {
        mAdapterServiceManager.setDisplayCardStatus(true);
        verify(mAlexaScreenListener).setDisplayCardStatus(true);
    }

    @Test
    public void test_setDisplayCardStatusFalse() {
        mAdapterServiceManager.setDisplayCardStatus(false);
        verify(mAlexaScreenListener).setDisplayCardStatus(false);
    }

    /**
     * Method test isBufferReady.
     */
    @Test
    public void test_isBufferReady() {
        mAdapterServiceManager.isBufferReady();
        verify(mAlexaAppManager).isIsBufferReady();
    }

    /**
     * Method test resetPreviousSavedSource.
     */
    @Test
    public void test_resetPreviousSavedSource() {
        mAdapterServiceManager.resetPreviousSavedSource(AlexaAdapterManager.VOICE);
        verify(mAlexaAppManager).resetPreviousSourceValue(AlexaAdapterManager.VOICE);
    }

    /**
     * Method test handleAppStopEvent.
     */
    @Test
    public void test_handleAppStopEvent_wuwMicSource() throws Exception  {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        Whitebox.invokeMethod(mAdapterServiceManager,"handleAppStopEvent");
        verify(mAlexaAudioMicManager).releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAudioSignalProcessManager).stopSignalProcessing();
    }

    /**
     * Method test handleAppStopEvent.
     */
    @Test
    public void test_handleAppStopEvent_vrActive() throws Exception  {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.CALL);
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        Whitebox.invokeMethod(mAdapterServiceManager,"handleAppStopEvent");
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.VOICE);
    }

    /**
     * Method test resetMicSource.
     */
    @Test
    public void test_resetMicSource() {
        mAdapterServiceManager.resetMicSource();
        int audioMicSource = Whitebox.getInternalState(mAdapterServiceManager, "mAudioMicSource");
        assertEquals(Constants.INVALID_VALUE, audioMicSource);
    }

    /**
     * Method test getMicSource.
     */
    @Test
    public void test_getMicSource() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.CALL);
        int source = mAdapterServiceManager.getMicSource();
        assertEquals(AlexaAdapterManager.CALL, source);
    }

    /**
     * Method test getAudioBuffer.
     */
    @Test
    public void test_getAudioBuffer() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioBuffer", mAudioBuffer);
        SharedMemory memory = mAdapterServiceManager.getAudioBuffer();
        assertEquals(memory, mAudioBuffer);
    }

    /**
     * Method test closeAlexaSessionFromPhone.
     */
    @Test
    public void test_closeAlexaSessionFromPhone() {
        when(mAlexaAudioModeManager.isAlexaVrActive())
                .thenReturn(true);
        mAdapterServiceManager.closeAlexaSessionFromPhone();
        verify(mAlexaAppManager).closeAlexaSession();
    }

    /**
     * Method test abandonAudioSource source call.
     */
    @Test
    public void test_abandonAudioSource() {
        int call = AlexaAdapterManager.CALL;
        mAdapterServiceManager.abandonAudioSource(call);
        verify(mAlexaAudioModeManager).abandonAudioSource(call);
    }

    /**
     * Method test requestAudioSource wuw start.
     */
    @Test
    public void test_requestAudioSource_wuwStart() {
        int audioSource = AlexaAdapterManager.WUW;
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", audioSource);
        when(mAlexaAppManager.getPreviousSourceAction(AlexaAdapterManager.WUW))
                .thenReturn(Constants.INVALID_VALUE);
        mAdapterServiceManager.requestAudioSource(audioSource);
        verify(mAlexaAudioModeManager).requestAudioSource(audioSource);
        verify(mAlexaAppManager).sendSourceAction(audioSource , AlexaAdapterManager.ACTION_START);
    }

    /**
     * Method test forceChangeAudioSource.
     */
    @Test
    public void test_forceChangeAudioSource() {
        mAdapterServiceManager.forceChangeAudioSource();
        verify(mAlexaMediaManager).forceChangeAudioSource();
        verify(mAlexaTestMediaManager).forceChangeAudioSource();
        verify(mAlexaAudioModeManager).setAtStartUp(true);
    }

    /**
     * Method test releaseOtherSource.
     */
    @Test
    public void test_micEvent_releaseOtherSource() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        int infAlexaCall = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL;
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                infAlexaCall);
        mAlexaAudioSignalProcessManager.stopSignalProcessing();
        mAlexaAudioMicManager.releaseMic(AlexaAdapterManager.WUW);
    }

    /**
     * Method to test tryStart isVrActive.
     */
    @Test
    public void test_tryStart_isVrActive() throws Exception {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady", true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled", true);
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        Whitebox.invokeMethod(mAdapterServiceManager, "tryStart",
                mAlexaMediaManager);
        verify(mAlexaMediaManager).init(any());
    }

    /**
     * Method to test tryStart notifyAudioBufferSharedMemory.
     */
    @Test
    public void test_tryStart_notifyAudioBufferSharedMemory() throws Exception {
        Whitebox.setInternalState(mAdapterServiceManager, "mIsVehiclePwrReady", true);
        Whitebox.setInternalState(mAdapterServiceManager, "mIsAlexaAppInstalled", true);
        when(mAlexaAudioModeManager.isIsWuWEnabled()).thenReturn(true);
        when((mAlexaAppManager).isIsBufferReady()).thenReturn(true);
        Whitebox.invokeMethod(mAdapterServiceManager, "tryStart",
                mAlexaMediaManager);
        verify(mAlexaMediaManager).init(any());
    }

    /**
     * Method to test audioListener onRequestInformationAction_VOICE_ACTION_STOP.
     */
    @Test
    public void test_audioListener_onRequestInformationAction_voice_action_stop() {
        int value = AlexaAdapterManager.VOICE;
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", value);
        when(mAlexaAppManager.getPreviousSourceAction(value))
                .thenReturn(AlexaAdapterManager.ACTION_START);
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(true);
        mAudioListener.onRequestInformationAction(value,
                AlexaAdapterManager.ACTION_STOP);
        verify(mAlexaAppManager, times(1)).sendSourceAction(value, AlexaAdapterManager.ACTION_STOP);
    }

    /**
     * Method to test audioListener onRequestInformationAction_VOICE_ACTION_STOP and vr not active.
     */
    @Test
    public void test_audioListener_onRequestInformationAction_voice_action_vrNotActive() {
        int value = AlexaAdapterManager.VOICE;
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", value);
        when(mAlexaAppManager.getPreviousSourceAction(value))
                .thenReturn(AlexaAdapterManager.ACTION_START);
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        mAudioListener.onRequestInformationAction(value,
                AlexaAdapterManager.ACTION_STOP);
        verify(mAlexaAppManager, times(1)).sendSourceAction(value, AlexaAdapterManager.ACTION_STOP);
    }

    /**
     * Method to test audioListener onRequestInformationAction_VOICE_ACTION_STOP and vr not active.
     */
    @Test
    public void test_audioListener_onRequestInformationAction_voice_actionStop_invalidMicSource() {
        int value = AlexaAdapterManager.VOICE;
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        when(mAlexaAppManager.getPreviousSourceAction(value))
                .thenReturn(AlexaAdapterManager.ACTION_START);
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        mAudioListener.onRequestInformationAction(value,
                AlexaAdapterManager.ACTION_STOP);
        verify(mAlexaAppManager, times(1)).sendSourceAction(value, AlexaAdapterManager.ACTION_STOP);
    }

    /**
     * Method to test audioListener onRequestInformationAction VOICE ACTION_DENY.
     */
    @Test
    public void test_audioListener_onRequestInformationAction_voice_actionDeny() {
        int value = AlexaAdapterManager.VOICE;
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        when(mAlexaAppManager.getPreviousSourceAction(value))
                .thenReturn(AlexaAdapterManager.ACTION_START);
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        mAudioListener.onRequestInformationAction(value,
                AlexaAdapterManager.ACTION_DENY);
        verify(mAlexaAppManager, times(1)).onAlexaSourceAction(value,
                AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test audioListener onRequestInformationAction VOICE ACTION_WAIT.
     */
    @Test
    public void test_audioListener_onRequestInformationAction_voice_actionWait() {
        int value = AlexaAdapterManager.VOICE;
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        when(mAlexaAppManager.getPreviousSourceAction(value))
                .thenReturn(AlexaAdapterManager.ACTION_START);
        when(mAlexaAudioModeManager.isAlexaVrActive()).thenReturn(false);
        mAudioListener.onRequestInformationAction(value,
                AlexaAdapterManager.ACTION_WAIT);
        verify(mAlexaAppManager, times(1)).onAlexaSourceAction(value,
                AlexaAdapterManager.ACTION_WAIT);
    }

    /**
     * Method to test micEventListener otherSourceDeny.
     */
    @Test
    public void test_micEventListener_otherSourceDeny() {
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_NOT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test WUW source release event phone call.
     */
    @Test
    public void test_micEventListener_wuwReleaseByCall() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        when(mAlexaAudioModeManager.isIsWuWEnabled())
                .thenReturn(true);
        when(mAlexaAppManager.isIsBufferReady())
                .thenReturn(true);
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
        verify(bufferManager).stopRecording();
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_PAUSE);
    }

    /**
     * Method to test WUW source release event phone call wuw not enabled.
     */
    @Test
    public void test_micEventListener_wuwReleaseByCall_wuwEnabled() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        when(mAlexaAudioModeManager.isIsWuWEnabled())
                .thenReturn(false);
        when(mAlexaAppManager.isIsBufferReady())
                .thenReturn(true);
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.WUW);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
        verify(bufferManager).stopRecording();
        verify(mAlexaAppManager, never()).onAlexaSourceAction(anyInt(), anyInt());
    }

    /**
     * Method to test tune scroll sourceActive skip test.
     */
    @Test
    public void test_tuneScroll_sourceActive_playNext() {
        PowerMockito.mockStatic(AsyncTask.class);
        when(mAlexaAudioModeManager.isAlexaSourceActive()).thenReturn(true);
        mInputKeyServiceListener.onKeyEvent(EKey.TUNE_SCROLL, 5, EKeyPriority.PRIORITY_INTERRUPT);
        PowerMockito.verifyStatic(AsyncTask.class);
        ArgumentCaptor<Runnable> captorHandler = ArgumentCaptor.forClass(Runnable.class);
        AsyncTask.execute(captorHandler.capture());
        captorHandler.getValue().run();
        verify(mAlexaMediaManager, times(5)).playNext();
    }

    /**
     * Method to test tune scroll sourceActive skip test.
     */
    @Test
    public void test_request_voice_sourceResetAction() {
        int voice = AlexaAdapterManager.VOICE;
        int actionDeny = AlexaAdapterManager.ACTION_DENY;
        when(mAlexaAppManager.getPreviousSourceAction(voice))
                .thenReturn(actionDeny);
        mAdapterServiceManager.requestAudioSource(voice);
        verify(mAlexaAppManager, never()).resetPreviousSourceValue(voice);
        verify(mAlexaAudioModeManager, never()).requestAudioSource(voice);
    }

    /**
     * Method to test tune scroll sourceActive skip test for IDLE state.
     */
    @Test
    public void test_request_voice_sourceResetAction_idle() {
        int voice = AlexaAdapterManager.VOICE;
        int actionDeny = AlexaAdapterManager.ACTION_DENY;
        setAlexaStatus(Constants.AlexaStatus.IDLE);
        when(mAlexaAppManager.getPreviousSourceAction(voice))
                .thenReturn(actionDeny);
        mAdapterServiceManager.requestAudioSource(voice);
        verify(mAlexaAppManager).resetPreviousSourceValue(voice);
        verify(mAlexaAudioModeManager).requestAudioSource(voice);
    }

    /**
     * Method to test tune scroll sourceActive skip test for ALEXA_WUW state.
     */
    @Test
    public void test_request_voice_sourceResetAction_alexa_wuw() {
        int voice = AlexaAdapterManager.VOICE;
        int actionDeny = AlexaAdapterManager.ACTION_DENY;
        setAlexaStatus(Constants.AlexaStatus.ALEXA_WUW);
        when(mAlexaAppManager.getPreviousSourceAction(voice))
                .thenReturn(actionDeny);
        mAdapterServiceManager.requestAudioSource(voice);
        verify(mAlexaAppManager).resetPreviousSourceValue(voice);
        verify(mAlexaAudioModeManager).requestAudioSource(voice);
    }

    /**
     * Method to test tune scroll sourceActive skip test.
     */
    @Test
    public void test_voiceInterrupt_DenyEvent() {
        int voice = AlexaAdapterManager.VOICE;
        int actionDeny = AlexaAdapterManager.ACTION_DENY;
        when(mAlexaAppManager.getPreviousSourceAction(voice))
                .thenReturn(Constants.INVALID_VALUE);
        //interrupt deny
        mAudioListener.onRequestInformationAction(voice, actionDeny);
        verify(mAlexaAppManager).onAlexaSourceAction(voice, actionDeny);
    }

    /**
     * Method to test tune scroll sourceActive skip test.
     */
    @Test
    public void test_VrMic_denyEvent() {
        int voice = AlexaAdapterManager.VOICE;
        int actionDeny = AlexaAdapterManager.ACTION_DENY;
        when(mAlexaAppManager.getPreviousSourceAction(voice))
                .thenReturn(Constants.INVALID_VALUE);
        // mic deny
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_NOT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager).onAlexaSourceAction(voice, actionDeny);
    }

    /**
     * Method to test tune scroll sourceActive skip test.
     */
    @Test
    public void test_voiceInterruptDenyBlock() {
        int voice = AlexaAdapterManager.VOICE;
        int actionDeny = AlexaAdapterManager.ACTION_DENY;
        when(mAlexaAppManager.getPreviousSourceAction(voice))
                .thenReturn(actionDeny);
        // mic deny
        mAudioListener.onRequestInformationAction(voice, actionDeny);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(anyInt(), anyInt());
    }

    /**
     * Method to test tune scroll sourceActive skip test.
     */
    @Test
    public void test_voiceMicDenyBlock() {
        int voice = AlexaAdapterManager.VOICE;
        int actionDeny = AlexaAdapterManager.ACTION_DENY;
        when(mAlexaAppManager.getPreviousSourceAction(voice))
                .thenReturn(actionDeny);
        // mic deny
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_NOT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(anyInt(), anyInt());
    }

    /**
     * Method to test the rear camera display state for ALEXA_WUW status.
     */
    @Test
    public void test_rearCameraStatus_displayedForAlexaWuwState() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        setAlexaStatus(Constants.AlexaStatus.ALEXA_WUW);
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        infotainmentStateListener.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        verify(mAlexaAppManager).sendSourceAction(AlexaAdapterManager.WUW, AlexaAdapterManager.ACTION_PAUSE);
        verify(bufferManager).stopRecording();
        assertEquals(Constants.AlexaStatus.ALEXA_WUW_CAMERA, getAlexaStatus());
    }

    /**
     * Method to test the rear camera display state for ALEXA_VR status.
     */
    @Test
    public void test_rearCameraStatus_displayedForAlexaVrState() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR);
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource", AlexaAdapterManager.VOICE);
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        when(mAlexaAudioModeManager.convertAudioSourceId(AlexaAdapterManager.VOICE))
                .thenReturn(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        infotainmentStateListener.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        verify(mExternalInputKeyManager, times(2)).unSubscribeHardKeyForAlexaVr(true);
        verify(mAlexaAudioSignalProcessManager).stopSignalProcessing();
        verify(mAlexaAudioMicManager).releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager).sendSourceAction(AlexaAdapterManager.VOICE, AlexaAdapterManager.ACTION_STOP);
        verify(bufferManager).stopRecording();
        assertEquals(Constants.AlexaStatus.IDLE_CAMERA, getAlexaStatus());
    }

    /**
     * Method to test the rear camera display state for ALEXA_VR_PREPARATION status.
     */
    @Test
    public void test_rearCameraStatus_displayedForAlexaVrPreparationState() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR_PREPARATION);
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        infotainmentStateListener.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        verify(mExternalInputKeyManager, never()).unSubscribeHardKeyForAlexaVr(true);
        verify(mAlexaAudioSignalProcessManager, never()).stopSignalProcessing();
        verify(mAlexaAudioMicManager, never()).releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager,never()).sendSourceAction(AlexaAdapterManager.VOICE, AlexaAdapterManager.ACTION_STOP);
        verify(bufferManager, never()).stopRecording();
        assertEquals(Constants.AlexaStatus.ALEXA_VR_PREPARATION_CAMERA, getAlexaStatus());
    }

    /**
     * Method to test the rear camera display state for IDLE status.
     */
    @Test
    public void test_rearCameraStatus_displayedForIdleState() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        setAlexaStatus(Constants.AlexaStatus.IDLE);
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        infotainmentStateListener.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        verify(mExternalInputKeyManager, never()).unSubscribeHardKeyForAlexaVr(true);
        verify(mAlexaAudioSignalProcessManager, never()).stopSignalProcessing();
        verify(mAlexaAudioMicManager, never()).releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager, never()).sendSourceAction(AlexaAdapterManager.VOICE, AlexaAdapterManager.ACTION_STOP);
        verify(bufferManager, never()).stopRecording();
        assertEquals(Constants.AlexaStatus.IDLE_CAMERA, getAlexaStatus());
    }

    /**
     * Method to test the rear camera hide state for ALEXA_WUW_CAMERA status.
     */
    @Test
    public void test_rearCameraStatus_notDisplayedForAlexaWuwCameraState() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        setAlexaStatus(Constants.AlexaStatus.ALEXA_WUW_CAMERA);
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        infotainmentStateListener.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        verify(mAlexaAppManager).sendSourceAction(AlexaAdapterManager.WUW, AlexaAdapterManager.ACTION_RESUME);
        verify(bufferManager).startRecording();
        assertEquals(Constants.AlexaStatus.ALEXA_WUW, getAlexaStatus());
    }

    /**
     * Method to test the rear camera hide state for ALEXA_VR_PREPARATION_CAMERA status.
     */
    @Test
    public void test_rearCameraStatus_notDisplayedForAlexaVrPreparationCameraState() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR_PREPARATION_CAMERA);
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        infotainmentStateListener.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.WUW, AlexaAdapterManager.ACTION_RESUME);
        verify(bufferManager, never()).startRecording();
        assertEquals(Constants.AlexaStatus.ALEXA_VR_PREPARATION, getAlexaStatus());
    }

    /**
     * Method to test the rear camera hide state for IDLE_CAMERA status.
     */
    @Test
    public void test_rearCameraStatus_notDisplayedForIdleCameraState() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        setAlexaStatus(Constants.AlexaStatus.IDLE_CAMERA);
        AlexaInfotainmentStateManager.InfotainmentStateListener infotainmentStateListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mInfotainmentStateListener");
        infotainmentStateListener.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.WUW, AlexaAdapterManager.ACTION_RESUME);
        verify(bufferManager, never()).startRecording();
        assertEquals(Constants.AlexaStatus.IDLE, getAlexaStatus());
    }

    /**
     * Method to test camera status change and wuw permission granted.
     */
    @Test
    public void test_wuwPermissionReceived_cameraDisplayed() {
        when(mAlexaAppManager.isIsBufferReady()).thenReturn(false);
        when(mAlexaAudioModeManager.isIsWuWEnabled()).thenReturn(false);
        when(mAlexaInfotainmentStateManager.getDisplayState())
                .thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
               AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        assertEquals(Constants.AlexaStatus.ALEXA_WUW_CAMERA, getAlexaStatus());
        verify(mAlexaAppManager).notifyAudioBufferSharedMemory();
    }

    /**
     * Method to test wuw permission granted and updated status.
     */
    @Test
    public void test_wuwPermissionReceived_cameraNotDisplayed() {
        when(mAlexaAppManager.isIsBufferReady()).thenReturn(false);
        when(mAlexaAudioModeManager.isIsWuWEnabled()).thenReturn(false);
        when(mAlexaInfotainmentStateManager.getDisplayState())
                .thenReturn(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
               AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        assertEquals(Constants.AlexaStatus.ALEXA_WUW, getAlexaStatus());
        verify(mAlexaAppManager).notifyAudioBufferSharedMemory();
    }

    /**
     * Method to test request wuw source for WUW state.
     */
    @Test
    public void test_requestWuwSource_forWuwSource() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        setAlexaStatus(Constants.AlexaStatus.ALEXA_WUW);
        Whitebox.setInternalState(mAdapterServiceManager,
                "mAudioMicSource", AlexaAdapterManager.WUW);
        mAdapterServiceManager.requestAudioSource(AlexaAdapterManager.WUW);
        verify(mAlexaAppManager).sendSourceAction(AlexaAdapterManager.WUW, AlexaAdapterManager.ACTION_START);
        verify(bufferManager).startRecording();
    }

    /**
     * Method to test request wuw source for WUW_Camera state.
     */
    @Test
    public void test_requestWuwSource_forWuwCameraSource() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        setAlexaStatus(Constants.AlexaStatus.ALEXA_WUW_CAMERA);
        Whitebox.setInternalState(mAdapterServiceManager,
                "mAudioMicSource", AlexaAdapterManager.WUW);
        mAdapterServiceManager.requestAudioSource(AlexaAdapterManager.WUW);
        verify(mAlexaAppManager).sendSourceAction(AlexaAdapterManager.WUW, AlexaAdapterManager.ACTION_START);
        verify(mAlexaAppManager).sendSourceAction(AlexaAdapterManager.WUW, AlexaAdapterManager.ACTION_PAUSE);
        verify(bufferManager, never()).startRecording();
    }

    /**
     * Method to test request wuw source for IDLE state.
     */
    @Test
    public void test_requestWuwSource_forIdleSource() {
        PowerMockito.mockStatic(AudioBufferManager.class);
        AudioBufferManager bufferManager = mock(AudioBufferManager.class);
        when(AudioBufferManager.getInstance())
                .thenReturn(bufferManager);
        setAlexaStatus(Constants.AlexaStatus.IDLE);
        Whitebox.setInternalState(mAdapterServiceManager,
                "mAudioMicSource", AlexaAdapterManager.WUW);
        mAdapterServiceManager.requestAudioSource(AlexaAdapterManager.WUW);
        verify(mAlexaAppManager).sendSourceAction(AlexaAdapterManager.WUW, AlexaAdapterManager.ACTION_START);
        verify(mAlexaAppManager).sendSourceAction(AlexaAdapterManager.WUW, AlexaAdapterManager.ACTION_PAUSE);

    }

    /**
     * Method to test request wuw source for IDLE_CAMERA state.
     */
    @Test
    public void test_requestWuwSource_forIdleCameraSource() {
        setAlexaStatus(Constants.AlexaStatus.IDLE_CAMERA);
        Whitebox.setInternalState(mAdapterServiceManager,
                "mAudioMicSource", AlexaAdapterManager.WUW);
        mAdapterServiceManager.requestAudioSource(AlexaAdapterManager.WUW);
        verify(mAlexaAppManager).sendSourceAction(AlexaAdapterManager.WUW, AlexaAdapterManager.ACTION_START);
        verify(mAlexaAppManager).sendSourceAction(AlexaAdapterManager.WUW, AlexaAdapterManager.ACTION_PAUSE);
    }

    /**
     * Method to test request VR source for IDLE state.
     */
    @Test
    public void test_requestVrSource_forIdleStatus() {
        setAlexaStatus(Constants.AlexaStatus.IDLE);
        mAdapterServiceManager.requestAudioSource(AlexaAdapterManager.VOICE);
        verify(mAlexaAudioModeManager).requestAudioSource(AlexaAdapterManager.VOICE);
        assertEquals(Constants.AlexaStatus.ALEXA_VR_PREPARATION, getAlexaStatus());
    }

    /**
     * Method to test request VR source for ALEXA_WUW state.
     */
    @Test
    public void test_requestVrSource_forAlexaWuwStatus() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_WUW);
        mAdapterServiceManager.requestAudioSource(AlexaAdapterManager.VOICE);
        verify(mAlexaAudioModeManager).requestAudioSource(AlexaAdapterManager.VOICE);
        assertEquals(Constants.AlexaStatus.ALEXA_VR_PREPARATION, getAlexaStatus());
    }

    /**
     * Method to test request VR source for IDLE_CAMERA state.
     */
    @Test
    public void test_requestVrSource_forIdleCameraStatus() {
        setAlexaStatus(Constants.AlexaStatus.IDLE_CAMERA);
        int source = AlexaAdapterManager.VOICE;
        mAdapterServiceManager.requestAudioSource(source);
        verify(mAlexaAudioModeManager, never()).requestAudioSource(source);
        verify(mAlexaAppManager).sendSourceAction(source, AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test request VR source for ALEXA_WUW_CAMERA state.
     */
    @Test
    public void test_requestVrSource_forAlexaWuwCameraStatus() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_WUW_CAMERA);
        int source = AlexaAdapterManager.VOICE;
        mAdapterServiceManager.requestAudioSource(source);
        verify(mAlexaAudioModeManager, never()).requestAudioSource(source);
        verify(mAlexaAppManager).sendSourceAction(source, AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test request VR source for AlexaVR state.
     */
    @Test
    public void test_requestVrSource_forAlexaVrStatus() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR);
        int source = AlexaAdapterManager.VOICE;
        mAdapterServiceManager.requestAudioSource(source);
        verify(mAlexaAudioModeManager, never()).requestAudioSource(source);
        verify(mAlexaAppManager).sendSourceAction(source, AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test request VR source for ALEXA_VR_PREPARATION state.
     */
    @Test
    public void test_requestVrSource_forAlexaVrPreparationStatus() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR_PREPARATION);
        int source = AlexaAdapterManager.VOICE;
        mAdapterServiceManager.requestAudioSource(source);
        verify(mAlexaAudioModeManager, never()).requestAudioSource(source);
        verify(mAlexaAppManager).sendSourceAction(source, AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test request VR source for ALEXA_VR_PREPARATION_CAMERA state.
     */
    @Test
    public void test_requestVrSource_forAlexaVrPreparationCameraStatus() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR_PREPARATION_CAMERA);
        int source = AlexaAdapterManager.VOICE;
        mAdapterServiceManager.requestAudioSource(source);
        verify(mAlexaAudioModeManager, never()).requestAudioSource(source);
        verify(mAlexaAppManager).sendSourceAction(source, AlexaAdapterManager.ACTION_DENY);
    }

    /**
     * Method to test micEvent VR source for ALEXA_VR_PREPARATION state.
     */
    @Test
    public void test_micEvent_AlexaVrGrantedVrPreparation() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR_PREPARATION);
        when(mAlexaAudioModeManager.isAlexaVrActive())
                .thenReturn(true);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAudioSignalProcessManager).startSignalProcessing();
        verify(mExternalInputKeyManager).subscribeHardKeyForAlexaVr();
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_START);
        assertEquals(Constants.AlexaStatus.ALEXA_VR, getAlexaStatus());
    }

    /**
     * Method to test micEvent VR source for ALEXA_VR_PREPARATION state.
     */
    @Test
    public void test_micEvent_AlexaVrRejectedVrPreparation() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR_PREPARATION);
        when(mAlexaAudioModeManager.isAlexaVrActive())
                .thenReturn(true);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_NOT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_DENY);
        assertEquals(Constants.AlexaStatus.IDLE, getAlexaStatus());
    }

    /**
     * Method to test micEvent VR source for ALEXA_VR_PREPARATION_CAMERA state.
     */
    @Test
    public void test_micEvent_AlexaVrRejectedVrPreparationCamera() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR_PREPARATION_CAMERA);
        when(mAlexaAudioModeManager.isAlexaVrActive())
                .thenReturn(true);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_NOT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_DENY);
        assertEquals(Constants.AlexaStatus.IDLE_CAMERA, getAlexaStatus());
    }

    /**
     * Method to test micEvent VR source for ALEXA_VR_PREPARATION_CAMERA state.
     */
    @Test
    public void test_micEvent_AlexaVrGrantedVrPreparationCamera() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR_PREPARATION_CAMERA);
        when(mAlexaAudioModeManager.isAlexaVrActive())
                .thenReturn(true);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_DENY);
        assertEquals(Constants.AlexaStatus.IDLE_CAMERA, getAlexaStatus());
    }

    /**
     * Method to test micEvent WUW source for ALEXA_WUW_CAMERA state.
     */
    @Test
    public void test_micEventAlexaWuw_interruptStartWuwCamera() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_WUW_CAMERA);
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.WUW);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_PAUSE);
        assertEquals(Constants.AlexaStatus.IDLE_CAMERA, getAlexaStatus());
    }

    /**
     * Method to test micEvent WUW source for ALEXA_WUW state.
     */
    @Test
    public void test_micEventAlexaWuw_interruptStartWuw() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_WUW);
        Whitebox.setInternalState(mAdapterServiceManager, "mAudioMicSource",
                AlexaAdapterManager.WUW);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_PAUSE);
        assertEquals(Constants.AlexaStatus.IDLE, getAlexaStatus());
    }

    /**
     * Method to test micEvent WUW source for ALEXA_WUW state.
     */
    @Test
    public void test_micEventAlexaWuw_interruptEndStatusIdle() {
        setAlexaStatus(Constants.AlexaStatus.IDLE);
        when(mAlexaAppManager.isIsBufferReady())
                .thenReturn(true);
        when(mAlexaAudioModeManager.isIsWuWEnabled())
                .thenReturn(true);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAudioSignalProcessManager).startSignalProcessing();
        verify(mAlexaAppManager).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_RESUME);
        assertEquals(Constants.AlexaStatus.ALEXA_WUW, getAlexaStatus());
    }

    /**
     * Method to test micEvent WUW source for ALEXA_WUW state.
     */
    @Test
    public void test_micEventAlexaWuw_interruptEndStatusIdleCamera() {
        setAlexaStatus(Constants.AlexaStatus.IDLE_CAMERA);
        when(mAlexaAppManager.isIsBufferReady())
                .thenReturn(true);
        when(mAlexaAudioModeManager.isIsWuWEnabled())
                .thenReturn(true);
        mIMicEventListener.onMicEvent(AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        verify(mAlexaAudioSignalProcessManager).startSignalProcessing();
        verify(mAlexaAppManager, never()).onAlexaSourceAction(AlexaAdapterManager.WUW,
                AlexaAdapterManager.ACTION_RESUME);
        assertEquals(Constants.AlexaStatus.ALEXA_WUW_CAMERA, getAlexaStatus());
    }

    /**
     * Method to test abandon VR source.
     */
    @Test
    public void test_abandonVrSource() {
        setAlexaStatus(Constants.AlexaStatus.ALEXA_VR);
        when(mAlexaInfotainmentStateManager.getDisplayState())
                .thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        mAdapterServiceManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        verify(mAlexaAudioModeManager).abandonAudioSource(AlexaAdapterManager.VOICE);
        assertEquals(Constants.AlexaStatus.IDLE, getAlexaStatus());

    }

    /**
     * Method to get the alexa status.
     * @return current alexa status.
     */
    private int getAlexaStatus() {
        return Whitebox.getInternalState(mAdapterServiceManager, "mAlexaStatus");
    }

    /**
     * Method to set the alexa status.
     * @param status : new status.
     */
    private void setAlexaStatus(int status) {
        Whitebox.setInternalState(mAdapterServiceManager, "mAlexaStatus", status);
    }

    /**
     * Method to test vehicle power listener start thread null.
     */
    @Test
    public void test_vehiclePowerListener_onAppStartThreadNull() {
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread", (Object) null);
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        vehiclePowerListener.onAppStart();
        verify(mVehiclePowerManager).setVpsEventStatus(Constants.VehiclePowerStatus.START);
    }

    /**
     * Method to test vehicle power listener start new state.
     */
    @Test
    public void test_vehiclePowerListener_onAppStartThreadNewState() {
        HandlerThread handlerThread = mock(HandlerThread.class);
        when(handlerThread.getState()).thenReturn(Thread.State.NEW);
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread", handlerThread);
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        vehiclePowerListener.onAppStart();
        verify(mVehiclePowerManager).setVpsEventStatus(Constants.VehiclePowerStatus.START);
    }

    /**
     * Method to test vehicle power listener start waiting state.
     */
    @Test
    public void test_vehiclePowerListener_onAppStartThreadWaitingState() {
        HandlerThread handlerThread = mock(HandlerThread.class);
        when(handlerThread.getState()).thenReturn(Thread.State.WAITING);
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread", handlerThread);
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        vehiclePowerListener.onAppStart();
        verify(mVehiclePowerManager).setVpsEventStatus(Constants.VehiclePowerStatus.START);
    }

    /**
     * Method to test vehicle power listener start terminated.
     */
    @Test
    public void test_vehiclePowerListener_onAppStartThreadTerminatedState() {
        HandlerThread handlerThread = mock(HandlerThread.class);
        when(handlerThread.getState()).thenReturn(Thread.State.TERMINATED);
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread", handlerThread);
        VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerListener
                = Whitebox.getInternalState(mAdapterServiceManager, "mVehiclePowerListener");
        vehiclePowerListener.onAppStart();
        verify(mVehiclePowerManager).setVpsEventStatus(Constants.VehiclePowerStatus.START);
    }

    /**
     * Method to test changeAudioSourceOnStartup
     */
    @Test
    public void test_changeAudioSourceOnStartup() {
        mAdapterServiceManager.changeAudioSourceOnStartup();
        verify(mAlexaAudioModeManager).switchSourceOnStartup();
    }

    /**
     * Method test sendMediaAction.
     */
    @Test
    public void test_sendMediaAction() {
        int source = AlexaAdapterManager.MEDIA;
        int actionStart = AlexaAdapterManager.ACTION_START;
        when(mAlexaAppManager.getPreviousSourceAction(source))
                .thenReturn(actionStart);
        mAdapterServiceManager.sendMediaAction();
        verify(mAlexaAppManager).sendSourceAction(source, actionStart);
    }

    @After
    public void after() {
        Whitebox.setInternalState(mAdapterServiceManager, "mPowerServiceHandlerThread", (Object) null);
        mAlexaMediaManager = null;
        mAlexaTestMediaManager = null;
        mAdapterServiceManager = null;
        mVehiclePowerManager = null;
        mAlexaAppManager = null;
    }
}
