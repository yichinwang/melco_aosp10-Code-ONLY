/**
 * @file        AlexaAdapterServiceTest.java
 * Test class used to check alexa adapter service cases.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice;

import static android.app.Service.START_STICKY;
import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNull;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioMicManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioSignalProcessManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioModeManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaVehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.ExternalKeyManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.FeatureSetManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * Test class used to check alexa adapter service cases.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterService.class, AlexaAdapterServiceManager.class, AlexaAudioSignalProcessManager.class,
        ExtSrvManager.class, AlexaAudioModeManager.class, ExternalInputKeyManager.class,
        VehicleConfigManager.class, AudioModeManager.class, AlexaAudioMicManager.class,
        AlexaAdapterLog.class, LogdogCyclicData.class})
public class AlexaAdapterServiceTest {


    /**
     * Variable to store the variable of AlexaAdapterService.
     */
    private AlexaAdapterService mAlexaAdapterService;

    /**
     * Variable to store the variable of AlexaAdapterService.
     */
    private AlexaAdapterService mOriginalImplementation;

    /**
     * Variable to store the variable of AlexaAdapterServiceManager.
     */
    private AlexaAdapterServiceManager mAlexaAdapterServiceManager;

    /**
     * Variable to store the context object.
     */
    private Context mContext;

    /**
     * Variable to store the object of log utility.
     */
    private AlexaAdapterLog mLogUtility;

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
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(AudioModeManager.class);
        PowerMockito.mockStatic(LogdogCyclicData.class);
        PowerMockito.mockStatic(AlexaAudioMicManager.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(AlexaAudioModeManager.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        PowerMockito.mockStatic(AlexaAudioSignalProcessManager.class);
        PowerMockito.suppress(methodsDeclaredIn(LogdogCyclicData.class));
        mAlexaAdapterServiceManager = mock(AlexaAdapterServiceManager.class);
        PowerMockito.when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(mAlexaAdapterServiceManager);
        mOriginalImplementation = new AlexaAdapterService();
        mAlexaAdapterService = spy(mOriginalImplementation);
        VehicleConfigManager vehicleConfigManager = mock(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance())
                .thenReturn(vehicleConfigManager);
        PowerMockito.suppress(methodsDeclaredIn(Service.class));
        PowerMockito.suppress(methodsDeclaredIn(AudioModeManager.class));
        mContext = mock(Context.class);
        PowerMockito.when(mAlexaAdapterService.getApplicationContext())
                .thenReturn(mContext);
        mLogUtility = mock(AlexaAdapterLog.class);
        Whitebox.setInternalState(mAlexaAdapterService, "mLogUtility",
                mLogUtility);
        Whitebox.setInternalState(mOriginalImplementation, "mLogUtility",
                mLogUtility);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils",
                mLogUtility);
        AlexaAudioModeManager audioModeManager = mock(AlexaAudioModeManager.class);
        Whitebox.setInternalState(AlexaAudioModeManager.class, "sAudioModeManager",
                audioModeManager);
        when(AlexaAudioModeManager.getInstance())
                .thenReturn(audioModeManager);
        Whitebox.setInternalState(mOriginalImplementation,
                "mLocaleObserver", mock(BroadcastReceiver.class));
        PowerMockito.when(AlexaAudioSignalProcessManager.getInstance())
                .thenReturn(mAlexaAudioSignalProcessManager);
        PowerMockito.when(AlexaAudioMicManager.getInstance())
                .thenReturn(mAlexaAudioMicManager);
        mOriginalImplementation.onCreate();
    }

    /**
     * Method to test on create.
     */
    @Test
    public void test_onCreate() {
        mAlexaAdapterService.onCreate();
        verify(mAlexaAdapterService, never()).registerReceiver(any(BroadcastReceiver.class),
                any(IntentFilter.class), anyInt());
        verify(mAlexaAdapterServiceManager, never()).init(any(Context.class));
    }

    /**
     * Method to test on start command.
     */
    @Test
    public void test_onStartCommand() {
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        IBinder iBinder = mock(IBinder.class);
        PowerMockito.when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(iBinder);
        PowerMockito.when(intent.getExtras()).thenReturn(bundle);
        int result = mAlexaAdapterService.onStartCommand(intent, 0, 0);
        assertEquals(START_STICKY, result);
        PowerMockito.verifyStatic(ExtSrvManager.class, Mockito.times(1));
        ExtSrvManager.setBinder(iBinder);
    }

    /**
     * Method to test on start command esm bind true.
     */
    @Test
    public void test_onStartCommand_esmRegisteredStatus_true() {
        Whitebox.setInternalState(mAlexaAdapterService,
                "mEsmRegisteredStatus", true);
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        IBinder iBinder = mock(IBinder.class);
        PowerMockito.when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(iBinder);
        PowerMockito.when(intent.getExtras()).thenReturn(bundle);
        int result = mAlexaAdapterService.onStartCommand(intent, 0, 0);
        assertEquals(START_STICKY, result);
    }

    /**
     * Method to test on start command empty bundle.
     */
    @Test
    public void test_onStartCommand_emptyBundle() {
        Intent intent = mock(Intent.class);
        int result = mAlexaAdapterService.onStartCommand(intent, 0, 0);
        assertEquals(START_STICKY, result);
    }

    /**
     * Method to test on bind.
     */
    @Test
    public void test_onBind() {
        Intent intent = mock(Intent.class);
        IBinder result = mAlexaAdapterService.onBind(intent);
        assertNotNull(result);
    }

    /**
     * Method to test ext srv mgn broadcast receiver.
     */
    @Test
    public void test_extSrvMgnBroadcastReceiver_onReceive_esmSetBinder() {
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        IBinder iBinder = mock(IBinder.class);
        when(bundle.getBinder(Const.ESM_SERVICE))
                .thenReturn(iBinder);
        when(intent.getExtras()).thenReturn(bundle);
        BroadcastReceiver receiver = Whitebox.getInternalState(mOriginalImplementation,
                "mExtSrvMgnBroadcastReceiver");
        receiver.onReceive(mock(Context.class), intent);
        PowerMockito.verifyStatic(ExtSrvManager.class,
                Mockito.times(1));
        ExtSrvManager.setBinder(iBinder);
    }

    /**
     * Method to test esm broadcast receiver esm restart.
     */
    @Test
    public void test_esmBroadcastReceiver_onReceive_esmRestart() {
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        IBinder iBinder = mock(IBinder.class);
        when(bundle.getBinder(Const.ESM_SERVICE))
                .thenReturn(iBinder);
        when(intent.getExtras()).thenReturn(bundle);
        when(intent.hasExtra(Const.ESM_SERVICE)).thenReturn(true);
        BroadcastReceiver receiver = Whitebox.getInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver");
        receiver.onReceive(mock(Context.class), intent);
        PowerMockito.verifyStatic(ExtSrvManager.class,
                Mockito.times(1));
        ExtSrvManager.setBinder(iBinder);
    }

    /**
     * Method to test esm broadcast receiver amm restart.
     */
    @Test
    public void test_esmBroadcastReceiver_onReceive_bindAmm() {
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        IBinder iBinder = mock(IBinder.class);
        when(bundle.getBinder(Const.AUDIO_MODE_SERVICE))
                .thenReturn(iBinder);
        when(intent.getExtras()).thenReturn(bundle);
        when(intent.hasExtra(Const.AUDIO_MODE_SERVICE)).thenReturn(true);
        BroadcastReceiver receiver = Whitebox.getInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver");
        receiver.onReceive(mock(Context.class), intent);
        verify(AlexaAudioModeManager.getInstance()).setBinder(any());
    }

    /**
     * Method to test esm broadcast receiver external input key service.
     */
    @Test
    public void test_esmBroadcastReceiver_onReceive_bindExternalInputKeyService_setBinder() {
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        IBinder iBinder = mock(IBinder.class);
        when(bundle.getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE))
                .thenReturn(iBinder);
        when(intent.getExtras()).thenReturn(bundle);
        when(intent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE))
                .thenReturn(true);
        ExternalKeyManager mock = mock(ExternalKeyManager.class);
        Whitebox.setInternalState(ExternalKeyManager.class, "sExternalKeyManager",
                mock);
        BroadcastReceiver receiver = Whitebox.getInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver");
        receiver.onReceive(mock(Context.class), intent);
        verify(mock).setBinder(iBinder);
    }

    /**
     * Method to test esm broadcast receiver external input key service.
     */
    @Test
    public void test_esmBroadcastReceiver_onReceive_bindExternalInputKeyService() {
        Intent intent = mock(Intent.class);
        when(intent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(true);
        BroadcastReceiver receiver = Whitebox.getInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver");
        receiver.onReceive(mock(Context.class), intent);
        PowerMockito.verifyStatic(ExternalInputKeyManager.class,
                Mockito.never());
        ExternalInputKeyManager.setBinder(any());
    }

    /**
     * Method to test esm broadcast receiver vehicle config reader service.
     */
    @Test
    public void test_extSrvMgrConnection_intentNull() {
        BroadcastReceiver receiver = Whitebox.getInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver");
        receiver.onReceive(mock(Context.class), null);
        PowerMockito.verifyStatic(ExtSrvManager.class,
                Mockito.never());
        ExtSrvManager.getInstance();
    }

    /**
     * Method to test esm broadcast receiver vehicle config reader service.
     */
    @Test
    public void test_esmBroadcastReceiver_bindVehicleConfigReaderService() {
        Whitebox.setInternalState(AlexaVehicleConfigManager.getInstance(),
                "mLogUtility", mock(AlexaAdapterLog.class));
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        IBinder iBinder = mock(IBinder.class);
        when(bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE))
                .thenReturn(iBinder);
        when(intent.getExtras()).thenReturn(bundle);
        when(intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(true);
        BroadcastReceiver receiver = Whitebox.getInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver");
        FeatureSetManager manager = FeatureSetManager.getInstance();
        Whitebox.setInternalState(manager, "mLogUtility", mLogUtility);
        receiver.onReceive(mock(Context.class), intent);
        PowerMockito.verifyStatic(VehicleConfigManager.class,
                Mockito.times(1));
        VehicleConfigManager.setReaderBinder(any());
    }

    /**
     * Method to test esm broadcast receiver vehicle config reader service.
     */
    @Test
    public void testEsmBroadcastReceiverBindAudioSignalProcessingService() {
        Whitebox.setInternalState(AlexaVehicleConfigManager.getInstance(),
                "mLogUtility", mock(AlexaAdapterLog.class));
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        IBinder iBinder = mock(IBinder.class);
        when(bundle.getBinder(Const.AUDIO_SIGNAL_PROCESSING_SERVICE))
                .thenReturn(iBinder);
        when(intent.getExtras()).thenReturn(bundle);
        when(intent.hasExtra(Const.AUDIO_SIGNAL_PROCESSING_SERVICE)).thenReturn(true);
        BroadcastReceiver receiver = Whitebox.getInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver");
        receiver.onReceive(mock(Context.class), intent);
        verify(mAlexaAudioSignalProcessManager).setBinder(iBinder);
    }

    /**
     * Method to test esm broadcast receiver vehicle config reader service.
     */
    @Test
    public void testEsmBroadcastReceiverBindAudioMicService() {
        Whitebox.setInternalState(AlexaVehicleConfigManager.getInstance(),
                "mLogUtility", mock(AlexaAdapterLog.class));
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        IBinder iBinder = mock(IBinder.class);
        when(bundle.getBinder(Const.AUDIO_MIC_SERVICE))
                .thenReturn(iBinder);
        when(intent.getExtras()).thenReturn(bundle);
        when(intent.hasExtra(Const.AUDIO_MIC_SERVICE)).thenReturn(true);
        BroadcastReceiver receiver = Whitebox.getInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver");
        receiver.onReceive(mock(Context.class), intent);
        verify(mAlexaAudioMicManager).setBinder(iBinder);
    }

    /**
     * Method to test esm broadcast receiver ext srv mgr connection.
     */
    @Test
    public void test_extSrvMgrConnection_onServiceConnected() {
        ServiceConnection serviceConnection = Whitebox.getInternalState(mOriginalImplementation,
                "mExtSrvMgrConnection");
        IBinder iBinder = mock(IBinder.class);
        serviceConnection.onServiceConnected(mock(ComponentName.class), iBinder);
        PowerMockito.verifyStatic(ExtSrvManager.class,
                Mockito.times(1));
        ExtSrvManager.setBinder(any());
    }

    /**
     * Method to test esm broadcast receiver ext srv mgr disconnection.
     */
    @Test
    public void test_extSrvMgrConnection_onServiceDisconnected() {
        ServiceConnection serviceConnection = Whitebox.getInternalState(mOriginalImplementation,
                "mExtSrvMgrConnection");
        IBinder iBinder = mock(IBinder.class);
        serviceConnection.onServiceDisconnected(mock(ComponentName.class));
        PowerMockito.verifyStatic(ExtSrvManager.class, never());
        ExtSrvManager.setBinder(iBinder);
    }

    /**
     * Method to test on destroy.
     */
    @Test
    public void test_onDestroy() {
        BroadcastReceiver receiver = mock(BroadcastReceiver.class);
        Whitebox.setInternalState(mOriginalImplementation,
                "mExtSrvMgnBroadcastReceiver",
                receiver);
        Whitebox.setInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver",
                receiver);
        mOriginalImplementation.onDestroy();
        assertNull(Whitebox.getInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver"));
        assertNull(Whitebox.getInternalState(mOriginalImplementation,
                "mExtSrvMgnBroadcastReceiver"));

    }

    /**
     * Method to test onDestroy ext srv mgr broadcast null.
     */
    @Test
    public void test_onDestroy_nullExtSrvMgnBroadcastReceiver() {
        BroadcastReceiver receiver = mock(BroadcastReceiver.class);
        Whitebox.setInternalState(mOriginalImplementation,
                "mExtSrvMgnBroadcastReceiver",
                (Object) null);
        Whitebox.setInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver",
                receiver);
        mOriginalImplementation.onDestroy();
        assertNotNull(Whitebox.getInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver"));
        assertNull(Whitebox.getInternalState(mOriginalImplementation,
                "mExtSrvMgnBroadcastReceiver"));
    }

    /**
     * Method to test onDestroy esm broadcast null.
     */
    @Test
    public void test_onDestroy_nullEsmBroadcastReceiver() {
        BroadcastReceiver receiver = mock(BroadcastReceiver.class);
        Whitebox.setInternalState(mOriginalImplementation,
                "mExtSrvMgnBroadcastReceiver",
                receiver);
        Whitebox.setInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver",
                (Object) null);
        mOriginalImplementation.onDestroy();
        assertNull(Whitebox.getInternalState(mOriginalImplementation,
                "mEsmBroadcastReceiver"));
        assertNotNull(Whitebox.getInternalState(mOriginalImplementation,
                "mExtSrvMgnBroadcastReceiver"));
    }

    /**
     * Method test registerToExtendedServiceManager.
     */
    @Test
    public void test_registerToExtendedServiceManager() throws Exception {
        Intent intent = mock(Intent.class);
        Whitebox.invokeMethod(mOriginalImplementation,
                "registerToExtendedServiceManager",
                intent);
        verifyStatic(ExtSrvManager.class, never());
        ExtSrvManager.setBinder(any());
    }

    /**
     * Method to test registerToExtendedServiceManager intentNull.
     */
    @Test
    public void test_registerToExtendedServiceManager_intentNull() throws Exception {
        Whitebox.invokeMethod(mOriginalImplementation,
                "registerToExtendedServiceManager",
                (Object) null);
        verifyStatic(ExtSrvManager.class, never());
        ExtSrvManager.setBinder(any());
    }

    /**
     * Method to test registerToExtendedServiceManager bundleNotNull.
     */
    @Test
    public void test_registerToExtendedServiceManager_bundleNotNull() throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getExtras()).thenReturn(mock(Bundle.class));
        Whitebox.invokeMethod(mOriginalImplementation,
                "registerToExtendedServiceManager",
                intent);
        verifyStatic(ExtSrvManager.class, never());
        ExtSrvManager.setBinder(any());
    }

    /**
     * Method to test registerToExtendedServiceManager with iBinder null state.
     */
    @Test
    public void test_registerToExtendedServiceManager_iBinder() throws Exception {
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE))
                .thenReturn(mock(IBinder.class));
        Whitebox.invokeMethod(mOriginalImplementation,
                "registerToExtendedServiceManager",
                intent);
        verifyStatic(ExtSrvManager.class, times(1));
        ExtSrvManager.setBinder(any());
    }

    /**
     * Method to test bindExtendedService bind success state.
     */
    @Test
    public void test_bindExtendedService() throws Exception {
        when(mAlexaAdapterService.getApplicationContext())
                .thenReturn(mContext);
        when(mContext.bindService(any(), any(), anyInt()))
                .thenReturn(true);
        Whitebox.invokeMethod(mAlexaAdapterService,
                "bindExtendedService");
        verify(mContext).bindService(any(), any(), anyInt());
    }

    /**
     * Method to test onCreate with extended service broadcast not null
     */
    @Test
    public void test_onCreate_notNullExtSrvMgnEsmBroadcastReceiver() {
        when(mAlexaAdapterService.getApplicationContext())
                .thenReturn(mContext);
        when(mContext.bindService(any(), any(), anyInt()))
                .thenReturn(true);
        Whitebox.setInternalState(mAlexaAdapterService, "mExtSrvMgnBroadcastReceiver",
                mock(BroadcastReceiver.class));
        Whitebox.setInternalState(mAlexaAdapterService, "mEsmBroadcastReceiver",
                mock(BroadcastReceiver.class));
        mAlexaAdapterService.onCreate();
        verify(mAlexaAdapterService, never()).registerReceiver(any(), any(), anyString(),
                any(Handler.class));
    }

    /**
     * Method to test locate change event.
     */
    @Test
    public void test_registerLocaleChangeBroadcast() {
        when(mAlexaAdapterService.getApplicationContext())
                .thenReturn(mContext);
        Whitebox.setInternalState(mOriginalImplementation,
                "mLocaleObserver", (Object) null);
        mOriginalImplementation.onCreate();
        BroadcastReceiver receiver = Whitebox.getInternalState(mOriginalImplementation,
                "mLocaleObserver");
        receiver.onReceive(mContext, mock(Intent.class));
        assertNotNull(receiver);
    }
}