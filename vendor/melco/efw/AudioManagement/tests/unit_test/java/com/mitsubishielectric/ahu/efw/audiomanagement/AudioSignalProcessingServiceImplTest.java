/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingServiceTest.TEST_ID;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingServiceTest.TEST_SAMPLING;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingServiceTest.TEST_USECASE;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Matchers.isNull;
import static org.mockito.Matchers.matches;
import static org.mockito.Matchers.notNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;
import static org.powermock.api.mockito.PowerMockito.when;

import static java.lang.String.format;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.CanMuteChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InCallMuteHwKeyPressNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.AbstractMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;


@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioSignalProcessingServiceImpl.class, IAudioSignalProcessingService.class,
        ExtSrvManager.class, AudioManager.class, VehiclePowerServiceManager.class,
        VehicleConfigManager.class, DLog.class, CpuComManager.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class AudioSignalProcessingServiceImplTest {

    @Mock
    VehicleConfigManager mMockedVehicleConfigManager;
    private AudioSignalProcessingServiceImpl mAudioSignalProcessingServiceIml = null;
    private IAudioSignalProcessingService iAudioSignalProcessingService = null;
    private ICpuComServiceListener mCpuComServiceListener = null;

    @Mock
    private VehiclePowerServiceManager mVehiclePowerServiceManager;
    private IVehiclePowerServiceListener mIVehiclePowerServiceListener;

    @Mock
    private DLog mLogMock;
    @Mock
    private ExtSrvManager mMockedESM;
    @Mock
    private AudioManager mMockedAudioManager;
    @Mock
    private IAudioSignalProcessingMicMuteChangedCallback mMicMuteChangedCallbackMock;

    @Before
    public void init() {
        mockStatic(ExtSrvManager.class);
        mockStatic(CpuComManager.class);
        mockStatic(VehicleConfigManager.class);
        mockStatic(VehiclePowerServiceManager.class);

        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        when(VehicleConfigManager.getInstance()).thenReturn(mMockedVehicleConfigManager);
        when(ExtSrvManager.getInstance()).thenReturn(mMockedESM);

        mMockedVehicleConfigManager = spy(new VehicleConfigManager());
        AudioSignalProcessingServiceImpl impl = new AudioSignalProcessingServiceImpl();
        mAudioSignalProcessingServiceIml = spy(impl);
        iAudioSignalProcessingService = Whitebox.getInternalState(impl, TestConstants.BINDER);
        mIVehiclePowerServiceListener = Whitebox.getInternalState(
                impl, TestConstants.VEHICLE_POWER_SERVICE_LISTENER);
        mCpuComServiceListener = Whitebox.getInternalState(
                mAudioSignalProcessingServiceIml, TestConstants.CPU_COM_SERVICE_LISTENER);
        Whitebox.setInternalState(impl, TestConstants.M_DLOG, mLogMock);
        Whitebox.setInternalState(impl,
                TestConstants.AUDIO_SIGNAL_PROCESSING_AUDIO_MANAGER, mMockedAudioManager);
        // spy instance of AudioSignalProcessingServiceImpl is not the same as non spy object
        // need set mocked logdog instance in spy object
        Whitebox.setInternalState(mAudioSignalProcessingServiceIml, TestConstants.M_DLOG, mLogMock);
        Whitebox.setInternalState(mAudioSignalProcessingServiceIml,
                TestConstants.AUDIO_SIGNAL_PROCESSING_AUDIO_MANAGER, mMockedAudioManager);
        Whitebox.setInternalState(mAudioSignalProcessingServiceIml,
                TestConstants.VEHICLE_CONFIG_MANAGER, mMockedVehicleConfigManager);
    }

    @Test
    public void MRL_2508_UT_001_test_on_bind() {
        assertNull(mAudioSignalProcessingServiceIml.onBind(new Intent()));
    }

    private Intent setupForServiceOnCreate(boolean toReturnMockBundle,
            boolean toReturnNewBinder, boolean toReturnVehiclePowerBinder) {
        Intent mockedIntent = mock(Intent.class);
        if (toReturnMockBundle) {
            Bundle mockedBundle = mock(Bundle.class);
            when(mockedIntent.getExtras()).thenReturn(mockedBundle);
            if (toReturnNewBinder) {
                when(mockedBundle.getBinder(anyString())).thenReturn(new Binder());
                if (toReturnVehiclePowerBinder) {
                    when(mMockedESM.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(
                            new Binder());
                }
            }
        }
        return mockedIntent;
    }

    @Test
    public void MRL_2508_UT_002_test_serviceStartAllOk() throws RemoteException {
        Intent mockedIntent = setupForServiceOnCreate(true, true, true);
        mAudioSignalProcessingServiceIml.onCreate();
        verify(mAudioSignalProcessingServiceIml, times(2))
                .registerReceiver(notNull(BroadcastReceiver.class), notNull(IntentFilter.class),
                        eq(Const.ACCESS_MELCO_SERVICES), isNull(Handler.class));
        assertEquals(Service.START_STICKY,
                mAudioSignalProcessingServiceIml.onStartCommand(mockedIntent, 0, 0));
        verify(mMockedESM).addService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE,
                (IBinder) iAudioSignalProcessingService);
        verify(mVehiclePowerServiceManager).subscribeFWService(mIVehiclePowerServiceListener,
                AudioSignalProcessingServiceImpl.class.getCanonicalName());
        mAudioSignalProcessingServiceIml.onDestroy();
        verify(mLogMock).logOnDestroy(AudioSignalProcessingServiceImpl.class.getSimpleName());
        verify(mLogMock).terminate();
    }

    @Test
    public void MRL_2508_UT_003_test_serviceOnCreateNullExtService() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(new VehicleConfigManager());
        when(mMockedESM.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(new Binder());
        Intent mockedIntent = setupForServiceOnCreate(false, false, false);
        mAudioSignalProcessingServiceIml.onStartCommand(mockedIntent, 0, 0);
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.REGISTER_TO_EXTENDED_SERVICE_MANAGER, any());
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.CONNECT_TO_VEHICLE_POWER_SERVICE);
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedESM, times(1)).getService(Const.VEHICLE_POWER_SERVICE);
    }

    @Test
    public void MRL_2508_UT_004_test_serviceOnCreateNullExtBinder() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(new VehicleConfigManager());
        when(mMockedESM.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(new Binder());
        Intent mockedIntent = setupForServiceOnCreate(true, false, false);
        mAudioSignalProcessingServiceIml.onStartCommand(mockedIntent, 0, 0);
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.REGISTER_TO_EXTENDED_SERVICE_MANAGER, any());
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.CONNECT_TO_VEHICLE_POWER_SERVICE);
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedESM, times(1)).getService(Const.VEHICLE_POWER_SERVICE);
    }

    @Test
    public void MRL_2508_UT_005_test_serviceOnCreateNullIntent() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(new VehicleConfigManager());
        when(mMockedESM.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(new Binder());
        mAudioSignalProcessingServiceIml.onStartCommand(null, 0, 0);
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.REGISTER_TO_EXTENDED_SERVICE_MANAGER, any());
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.CONNECT_TO_VEHICLE_POWER_SERVICE);
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedESM, times(1)).getService(Const.VEHICLE_POWER_SERVICE);
    }

    @Test
    public void MRL_2508_UT_006_test_serviceOnCreateNullIntentNullVehicleConfig() throws Exception {
        mAudioSignalProcessingServiceIml.onStartCommand(null, 0, 0);
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.REGISTER_TO_EXTENDED_SERVICE_MANAGER, any());
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.CONNECT_TO_VEHICLE_POWER_SERVICE);
        verifyPrivate(mAudioSignalProcessingServiceIml, never()).invoke(
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedESM, times(1)).getService(Const.VEHICLE_POWER_SERVICE);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3041);
    }

    @Test
    public void MRL_2508_UT_007_test_serviceOnStartOk() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(new VehicleConfigManager());
        when(mMockedESM.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(new Binder());
        Intent mockedIntent = setupForServiceOnCreate(true, true, false);
        mAudioSignalProcessingServiceIml.onStartCommand(mockedIntent, 0, 0);
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.REGISTER_TO_EXTENDED_SERVICE_MANAGER, any());
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.CONNECT_TO_VEHICLE_POWER_SERVICE);
        verifyPrivate(mAudioSignalProcessingServiceIml, times(1)).invoke(
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedESM, times(1)).getService(Const.VEHICLE_POWER_SERVICE);
    }

    @Test
    public void MRL_2508_UT_006_test_serviceNullVehiclePM() throws Exception {
        Intent mockedIntent = setupForServiceOnCreate(true, true, false);
        mAudioSignalProcessingServiceIml.onStartCommand(mockedIntent, 0, 0);
        verifyPrivate(mAudioSignalProcessingServiceIml).invoke(
                TestConstants.REGISTER_TO_EXTENDED_SERVICE_MANAGER, any());
        verifyPrivate(mAudioSignalProcessingServiceIml).invoke(
                TestConstants.CONNECT_TO_VEHICLE_POWER_SERVICE);
        verify(mVehiclePowerServiceManager, never()).subscribeFWService(
                mIVehiclePowerServiceListener,
                AudioSignalProcessingServiceImpl.class.getCanonicalName());
    }

    @Test
    public void MRL_2508_UT_007_test_connectToVehiclePMWithRemoteException()
            throws RemoteException {
        Intent mockedIntent = setupForServiceOnCreate(true, true, true);
        doThrow(new RemoteException()).when(
                mVehiclePowerServiceManager).subscribeFWService(anyObject(),
                eq(AudioSignalProcessingServiceImpl.class.getCanonicalName()));

        mAudioSignalProcessingServiceIml.onStartCommand(mockedIntent, 0, 0);
        verify(mVehiclePowerServiceManager).subscribeFWService(eq(mIVehiclePowerServiceListener),
                eq(AudioSignalProcessingServiceImpl.class.getCanonicalName()));
    }

    @Test
    public void MRL_2508_UT_010_test_esm_broadcastReceiver() {
        Intent mockedIntent = setupForServiceOnCreate(true, true, false);
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioSignalProcessingServiceIml, TestConstants.ESM_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), mockedIntent);
        verify(mMockedESM).addService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE,
                (Binder) iAudioSignalProcessingService);
    }

    @Test
    public void MRL_2508_UT_011_test_esm_broadcastReceiver_null_binder() {
        Intent mockedIntent = setupForServiceOnCreate(true, false, false);
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioSignalProcessingServiceIml, TestConstants.ESM_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), mockedIntent);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3038);
    }

    @Test
    public void MRL_2508_UT_012_test_esm_broadcastReceiver_null_intent() {
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioSignalProcessingServiceIml, TestConstants.ESM_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), null);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3038);
    }

    @Test
    public void MRL_2508_UT_013_test_esm_broadcastReceiver_null_bundle() {
        Intent mockedIntent = setupForServiceOnCreate(false, false, false);
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioSignalProcessingServiceIml, TestConstants.ESM_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), mockedIntent);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3038);
    }

    @Test
    public void MRL_2508_UT_010_test_fw_broadcastReceiver() {
        Intent mockedIntent = setupForServiceOnCreate(true, true, false);
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioSignalProcessingServiceIml, TestConstants.FW_SERVICE_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), mockedIntent);
        verify(mMockedVehicleConfigManager).setReaderBinder(any());
    }

    @Test
    public void MRL_2508_UT_011_test_fw_broadcastReceiver_null_binder() {
        Intent mockedIntent = setupForServiceOnCreate(true, false, false);
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioSignalProcessingServiceIml, TestConstants.FW_SERVICE_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), mockedIntent);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3040);
    }

    @Test
    public void MRL_2508_UT_012_test_fw_broadcastReceiver_null_intent() {
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioSignalProcessingServiceIml, TestConstants.FW_SERVICE_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), null);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3040);
    }

    @Test
    public void MRL_2508_UT_013_test_fw_broadcastReceiver_null_bundle() {
        Intent mockedIntent = setupForServiceOnCreate(false, false, false);
        BroadcastReceiver broadcastReceiver = Whitebox.getInternalState(
                mAudioSignalProcessingServiceIml, TestConstants.FW_SERVICE_BROADCAST_RECEIVER);

        broadcastReceiver.onReceive(mock(Context.class), mockedIntent);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3040);
    }

    @Test
    public void MRL_2508_UT_011_test_onAppStart()
            throws RemoteException {
        mIVehiclePowerServiceListener.onAppStart();
        verify(VehiclePowerServiceManager.getInstance()).startComplete(anyString());
    }

    @Test
    public void MRL_2508_UT_012_test_onAppStartException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager).startComplete(anyString());
        mIVehiclePowerServiceListener.onAppStart();
        verify(VehiclePowerServiceManager.getInstance()).startComplete(anyString());
    }

    @Test
    public void MRL_2508_UT_013_test_onAppRestart() throws RemoteException {
        mIVehiclePowerServiceListener.onAppRestart();
        verify(VehiclePowerServiceManager.getInstance(), never()).startComplete(anyString());
        verify(VehiclePowerServiceManager.getInstance(), never()).stopCompleteEfw(anyString());
    }

    @Test
    public void MRL_2508_UT_014_test_onAppStop() throws RemoteException {
        mIVehiclePowerServiceListener.onAppStop();
        verify(VehiclePowerServiceManager.getInstance()).stopCompleteEfw(anyString());
    }

    @Test
    public void MRL_2508_UT_015_test_onAppStopException() throws RemoteException {
        doThrow(new RemoteException()).when(mVehiclePowerServiceManager).stopCompleteEfw(anyString());
        mIVehiclePowerServiceListener.onAppStop();
        verify(VehiclePowerServiceManager.getInstance()).stopCompleteEfw(anyString());
    }

    @Test
    public void MRL_2508_UT_016_test_onAppResume() throws RemoteException {
        mIVehiclePowerServiceListener.onAppResume();
        verify(VehiclePowerServiceManager.getInstance(), never()).startComplete(anyString());
        verify(VehiclePowerServiceManager.getInstance(), never()).stopCompleteEfw(anyString());
    }

    @Test
    public void MRL_2508_UT_012_test_Start() throws RemoteException {
        iAudioSignalProcessingService.start(TEST_USECASE, TEST_SAMPLING, TEST_ID);
        // start command was passed
        verify(mMockedAudioManager).setParameters(
                matches(format(".*%s=true.*", TestConstants.PROCESSING_START)));
        // usecase was passed
        verify(mMockedAudioManager).setParameters(
                matches(format(".*%s=%d.*", TestConstants.PROCESSING_USE_CASE, TEST_USECASE)));
        // sample rate was passed
        verify(mMockedAudioManager).setParameters(
                matches(format(".*%s=%d.*", TestConstants.PROCESSING_RATE, TEST_SAMPLING)));
        // config id was passed
        verify(mMockedAudioManager).setParameters(
                matches(format(".*%s=%s.*", TestConstants.PROCESSING_CONF, TEST_ID)));
    }

    @Test
    public void MRL_2508_UT_013_test_Stop() throws RemoteException {
        iAudioSignalProcessingService.stop(TEST_USECASE);
        // usecase was passed
        verify(mMockedAudioManager).setParameters(
                matches(format(".*%s=%d.*", TestConstants.PROCESSING_USE_CASE, TEST_USECASE)));
        // stop command was passed
        verify(mMockedAudioManager).setParameters(
                matches(format(".*%s=false.*", TestConstants.PROCESSING_START)));
    }

    @Test
    public void MRL_2508_UT_014_test_EnableAndDisable() throws RemoteException {
        iAudioSignalProcessingService.enable();
        verify(mMockedAudioManager).setParameters(TestConstants.PROCESSING_ENABLE + "=true");
        iAudioSignalProcessingService.disable();
        verify(mMockedAudioManager).setParameters(TestConstants.PROCESSING_ENABLE + "=false");
    }

    @Test
    public void MRL_2508_UT_014_test_startAndStopDebug() throws RemoteException {
        iAudioSignalProcessingService.startAudioSignalProcessingDebugService();
        iAudioSignalProcessingService.stopAudioSignalProcessingDebugService();
        verify(mMockedAudioManager, never()).setParameters(anyString());
    }

    @Test
    public void MRL_2508_UT_015_test_getMicMute() throws RemoteException {
        when(mMockedAudioManager.getParameters(TestConstants.PROCESSING_MIC_MUTE)).thenReturn(
                TestConstants.PROCESSING_MIC_MUTE + "=true",
                TestConstants.PROCESSING_MIC_MUTE + "=false",
                "Abracadabra=yes");
        assertTrue(iAudioSignalProcessingService.getMicMute());
        assertFalse(iAudioSignalProcessingService.getMicMute());
        // check Abracadabra=yes branch
        assertFalse(iAudioSignalProcessingService.getMicMute());
    }

    @Test
    public void MRL_13150_UT_012_test_setMicMuteOn() throws RemoteException {
        iAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        String parameter = TestConstants.PROCESSING_MIC_MUTE + "=true";
        verify(mMicMuteChangedCallbackMock, never()).onMicMuteStateChanged(anyInt());
        // reply from audio HAL. It returns new mic mute state if ASP is started
        when(mMockedAudioManager.getParameters(parameter)).thenReturn(parameter);
        iAudioSignalProcessingService.setMicMute(true);
        verify(mMockedAudioManager).getParameters(parameter);
        verify(mMicMuteChangedCallbackMock).onMicMuteStateChanged(
                AudioSignalProcessingService.MIC_MUTE_STATE_ON);
    }

    @Test
    public void MRL_13150_UT_013_test_setMicMuteOff() throws RemoteException {
        iAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        String parameter = TestConstants.PROCESSING_MIC_MUTE + "=false";
        when(mMockedAudioManager.getParameters(parameter)).thenReturn(parameter);
        iAudioSignalProcessingService.setMicMute(false);
        verify(mMockedAudioManager).getParameters(parameter);
        verify(mMicMuteChangedCallbackMock).onMicMuteStateChanged(
                AudioSignalProcessingService.MIC_MUTE_STATE_OFF);
    }

    @Test
    public void MRL_13150_UT_014_test_setMicMuteAspIsStopped() throws RemoteException {
        iAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        String parameter = TestConstants.PROCESSING_MIC_MUTE + "=true";
        when(mMockedAudioManager.getParameters(parameter)).thenReturn("");
        iAudioSignalProcessingService.setMicMute(true);
        verify(mMockedAudioManager).getParameters(parameter);
        verify(mMicMuteChangedCallbackMock, never()).onMicMuteStateChanged(
                AudioSignalProcessingService.MIC_MUTE_STATE_ON);
    }

    @Test
    public void MRL_2508_UT_016_test_MicGain() throws RemoteException {
        final int testValue = 10;
        when(mMockedAudioManager.getParameters(
                TestConstants.PROCESSING_MIC_GAIN)).thenReturn(
                TestConstants.PROCESSING_MIC_GAIN + "=" + testValue,
                TestConstants.PROCESSING_MIC_GAIN + "=-" + testValue,
                "Alohomora=5");

        iAudioSignalProcessingService.setMicGain(testValue);
        assertEquals(testValue, iAudioSignalProcessingService.getMicGain());
        iAudioSignalProcessingService.setMicGain(-testValue);
        assertEquals(-testValue, iAudioSignalProcessingService.getMicGain());
        // check Alohomora=5 branch
        assertEquals(0, iAudioSignalProcessingService.getMicGain());
    }

    private void configureVehicleConfigManager(Map.Entry<String, Integer> vehicleModelEntry,
            Map.Entry<Byte, Integer> parameterEntry,
            Map.Entry<Byte, Integer> CANArchEntry,
            Map.Entry<Byte, Integer> meVehicleLineConfig) {

        doAnswer((InvocationOnMock invocation) -> {
            invocation.getArgumentAt(1, VCString.class).value = vehicleModelEntry.getKey();
            return vehicleModelEntry.getValue();
        }).when(mMockedVehicleConfigManager).getString(eq(TestConstants.VEHICLE_MODEL),
                notNull(VCString.class));

        if (CANArchEntry != null) {
            doAnswer((InvocationOnMock invocation) -> {
                invocation.getArgumentAt(1, VCByte.class).value = CANArchEntry.getKey();
                return CANArchEntry.getValue();
            }).when(mMockedVehicleConfigManager).getByte(
                    eq(TestConstants.CAN_ARCHI_CONFIG_KEY),
                    notNull(VCByte.class));

            if (parameterEntry != null) {
                if (CANArchEntry.getKey() == TestConstants.CAN_ARCHI_PNET) {
                    doAnswer((InvocationOnMock invocation) -> {
                        invocation.getArgumentAt(1, VCByte.class).value = parameterEntry.getKey();
                        return parameterEntry.getValue();
                    }).when(mMockedVehicleConfigManager).getByte(
                            eq(TestConstants.PNET_PROXI_CABIN_EQUALIZATION_CURVE_NUMBER),
                            notNull(VCByte.class));
                } else if (CANArchEntry.getKey() == TestConstants.CAN_ARCHI_ATLHI) {
                    doAnswer((InvocationOnMock invocation) -> {
                        invocation.getArgumentAt(1, VCByte.class).value = parameterEntry.getKey();
                        return parameterEntry.getValue();
                    }).when(mMockedVehicleConfigManager).getByte(
                            eq(TestConstants.AUDIO_SYSTEM_TYPE_CONFIG_KEY),
                            notNull(VCByte.class));
                }
            }
        }

        if (meVehicleLineConfig != null) {
            doAnswer((InvocationOnMock invocation) -> {
                invocation.getArgumentAt(1, VCByte.class).value = meVehicleLineConfig.getKey();
                return meVehicleLineConfig.getValue();
            }).when(mMockedVehicleConfigManager).getByte(
                    eq(TestConstants.ME_VEHICLE_LINE_CONFIG_KEY),
                    notNull(VCByte.class));
        }
    }

    @Test
    public void MRL_13285_UT_01_test_selectScdParametersAccordingToCarModelOk() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.DJD2, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqCurveEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.PNET_PROXI_CABIN_EQUALIZATION_CURVE_STANDARD_CAB_BASE,
                Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.CAN_ARCHI_PNET,
                Error.ERR_SUCCESS);
        configureVehicleConfigManager(vehicleModelEntry, eqCurveEntry, CANArchEntry, null);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.HDCC + "/0");
    }

    @Test
    public void MRL_13285_UT_02_test_selectScdParametersAccordingToCarModelFallToDefault()
            throws Exception {
        doReturn(Error.ERR_FAILED).when(mMockedVehicleConfigManager).getString(
                eq(TestConstants.VEHICLE_MODEL), notNull(VCString.class));

        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.SCD_PARAMETERS_DEFAULT_PATH);
        verify(mLogMock).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3037, Error.ERR_FAILED);
    }

    @Test
    public void MRL_13285_UT_03_test_selectScdParametersAccordingToCarModelAudioManagerNULL()
            throws Exception {
        Whitebox.setInternalState(mAudioSignalProcessingServiceIml,
                TestConstants.AUDIO_SIGNAL_PROCESSING_AUDIO_MANAGER, (Object) null);

        doAnswer((InvocationOnMock invocation) -> {
            invocation.getArgumentAt(1, VCString.class).value = TestConstants.DJD2;
            return Error.ERR_SUCCESS;
        }).when(mMockedVehicleConfigManager).getString(eq(TestConstants.VEHICLE_MODEL),
                notNull(VCString.class));

        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager, never()).setParameters(anyString());
        verify(mLogMock).e(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3035);
    }

    @Test
    public void MRL_53938_UT_001_test_selectScdParametersAccordingEqCurve() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.DT, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqCurveEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.PNET_PROXI_CABIN_EQUALIZATION_CURVE_CREW_CAB_PREMIUM_2,
                Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.CAN_ARCHI_PNET,
                Error.ERR_SUCCESS);
        configureVehicleConfigManager(vehicleModelEntry,eqCurveEntry,CANArchEntry, null);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.DT + "/1");
    }

    @Test
    public void MRL_53938_UT_002_test_selectScdParametersAccordingEqCurveRU() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.RU, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqCurveEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.PNET_PROXI_CABIN_EQUALIZATION_CURVE_RU,
                Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.CAN_ARCHI_PNET,
                Error.ERR_SUCCESS);
        configureVehicleConfigManager(vehicleModelEntry,eqCurveEntry,CANArchEntry, null);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.RU);
    }

    @Test
    public void MRL_53938_UT_003_test_selectScdParametersAccordingCanArch() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.DT, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqCurveEntry = new AbstractMap.SimpleEntry<>(
                (byte)TestConstants.ILLEGAL_VALUE_10,
                Error.ERR_FAILED);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.EXTERNAL_AMP,
                Error.ERR_SUCCESS);
        configureVehicleConfigManager(vehicleModelEntry,eqCurveEntry,CANArchEntry, null);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.SCD_PARAMETERS_DEFAULT_PATH);
    }

    @Test
    public void MRL_53938_UT_004_test_selectScdParametersAccordingCANArchError() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.DJD2, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqCurveEntry = new AbstractMap.SimpleEntry<>(
                (byte)TestConstants.ILLEGAL_VALUE_10,
                Error.ERR_FAILED);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                (byte)TestConstants.ILLEGAL_VALUE_10,
                Error.ERR_FAILED);
        configureVehicleConfigManager(vehicleModelEntry,eqCurveEntry,CANArchEntry, null);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.SCD_PARAMETERS_DEFAULT_PATH);
    }

    @Test
    public void MRL_53938_UT_005_test_selectScdParametersEqCurveDefaultBranch() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.DJD2, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqCurveEntry = new AbstractMap.SimpleEntry<>(
                (byte)TestConstants.ILLEGAL_VALUE_10,
                Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.CAN_ARCHI_PNET,
                Error.ERR_SUCCESS);
        configureVehicleConfigManager(vehicleModelEntry,eqCurveEntry,CANArchEntry, null);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.SCD_PARAMETERS_DEFAULT_PATH);
    }

    @Test
    public void MRL_53938_UT_006_test_selectScdParametersEqCurveDefaultBranch() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.RU, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqCurveEntry = new AbstractMap.SimpleEntry<>(
                (byte)TestConstants.ILLEGAL_VALUE_10,
                Error.ERR_FAILED);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.CAN_ARCHI_PNET,
                Error.ERR_SUCCESS);

        configureVehicleConfigManager(vehicleModelEntry,eqCurveEntry,CANArchEntry, null);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.SCD_PARAMETERS_DEFAULT_PATH);
    }

    @Test
    public void REF_28313_UT_01_test_selectScdParametersAudSysTypeInternalAMP() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.DT, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqAudSysTypeEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.PROXI_AUDIO_SYSTEM_TYPE_BASE,
                Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.CAN_ARCHI_ATLHI,
                Error.ERR_SUCCESS);
        configureVehicleConfigManager(vehicleModelEntry, eqAudSysTypeEntry, CANArchEntry, null);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.DT + "/0");
    }

    @Test
    public void REF_28313_UT_02_test_selectScdParametersAudSysTypeExternalAMP() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.DT, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqAudSysTypeEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.PROXI_AUDIO_SYSTEM_TYPE_FIAT_BOOSTER,
                Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.CAN_ARCHI_ATLHI,
                Error.ERR_SUCCESS);
        configureVehicleConfigManager(vehicleModelEntry, eqAudSysTypeEntry, CANArchEntry, null);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.DT + "/1");
    }

    @Test
    public void REF_28313_UT_03_test_selectScdParametersAudSysTypeDefaultBranch() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.DT, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqAudSysTypeEntry = new AbstractMap.SimpleEntry<>(
                (byte)TestConstants.ILLEGAL_VALUE_1,
                Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.CAN_ARCHI_ATLHI,
                Error.ERR_SUCCESS);
        configureVehicleConfigManager(vehicleModelEntry, eqAudSysTypeEntry, CANArchEntry, null);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.DT + "/0");
    }

    @Test
    public void REF_28313_UT_04_test_selectScdParametersAudSysTypeDefaultBranch() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.DT, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqAudSysTypeEntry = new AbstractMap.SimpleEntry<>(
                (byte)TestConstants.ILLEGAL_VALUE_1,
                Error.ERR_FAILED);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.CAN_ARCHI_ATLHI,
                Error.ERR_SUCCESS);
        configureVehicleConfigManager(vehicleModelEntry, eqAudSysTypeEntry, CANArchEntry, null);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.DT + "/0");
    }

    @Test
    public void CACSS_17881_UT_01_test_selectScdParametersMeVehicleLineConfigError() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.DT, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqAudSysTypeEntry = new AbstractMap.SimpleEntry<>(
                (byte)TestConstants.PROXI_AUDIO_SYSTEM_TYPE_BASE,
                Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.CAN_ARCHI_ATLHI,
                Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> meVehConfigEnty = new AbstractMap.SimpleEntry<>(
                (byte)TestConstants.ILLEGAL_VALUE_1,
                Error.ERR_FAILED);
        configureVehicleConfigManager(
                vehicleModelEntry, eqAudSysTypeEntry, CANArchEntry, meVehConfigEnty);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.DT + "/0");
    }

    @Test
    public void CACSS_17881_UT_02_test_selectScdParametersMeVehicleLineConfigHDCC25() throws Exception {
        Map.Entry<String, Integer> vehicleModelEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.DT, Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> eqAudSysTypeEntry = new AbstractMap.SimpleEntry<>(
                (byte)TestConstants.PROXI_AUDIO_SYSTEM_TYPE_BASE,
                Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> CANArchEntry = new AbstractMap.SimpleEntry<>(
                TestConstants.CAN_ARCHI_ATLHI,
                Error.ERR_SUCCESS);
        Map.Entry<Byte, Integer> meVehConfigEnty = new AbstractMap.SimpleEntry<>(
                TestConstants.HDCC25_ME_VEHICLE_LINE_CONFIG,
                Error.ERR_SUCCESS);
        configureVehicleConfigManager(
                vehicleModelEntry, eqAudSysTypeEntry, CANArchEntry,meVehConfigEnty);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL);
        verify(mMockedAudioManager).setParameters(
                TestConstants.CREATE_SCD_CACHE + "=" +
                        TestConstants.HDCC + "/0");
    }

    @Test
    public void MRL_13150_UT_01_test_ConnectToCpuCommService() {
        Intent mockedIntent = setupForServiceOnCreate(true, true, true);
        CpuComManager cpuComManager = mock(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(cpuComManager);
        when(mMockedESM.getService(Const.CPU_COM_SERVICE)).thenReturn(new Binder());

        mAudioSignalProcessingServiceIml.onStartCommand(mockedIntent, 0, 0);
        // AudioSignalProcessing subscribed to InCallMuteHwKeyPressNotification command
        verify(cpuComManager).subscribeListCB(any(), notNull(ICpuComServiceListener.class));
    }

    @Test
    public void MRL_13150_UT_03_test_MutePressedHfpStopped() throws Exception {
        final String AUDIO_MANAGER_RETURNS_NONE = TestConstants.PROCESSING_TOGGLE_MUTE_STATE + "=" +
                AudioSignalProcessingServiceImpl.KEY_MUTE_STATE_NONE;

        when(mMockedAudioManager.getParameters(
                TestConstants.PROCESSING_TOGGLE_MUTE_STATE)).thenReturn(AUDIO_MANAGER_RETURNS_NONE);
        mCpuComServiceListener.onReceiveCmd(new InCallMuteHwKeyPressNotification());
        verify(mLogMock).d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3047);
    }

    @Test
    public void MRL_13150_UT_04_test_MutePressedNonHfpCase() throws Exception {
        final String MIC_IN_IS_TOGGLED = TestConstants.PROCESSING_TOGGLE_MUTE_STATE + "=" +
                AudioSignalProcessingServiceImpl.KEY_MUTE_STATE_TOGGLE;

        iAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        when(mMockedAudioManager.getParameters(
                TestConstants.PROCESSING_TOGGLE_MUTE_STATE)).thenReturn(MIC_IN_IS_TOGGLED);

        mCpuComServiceListener.onReceiveCmd(new InCallMuteHwKeyPressNotification());
        verify(mMicMuteChangedCallbackMock).onMicMuteStateChanged(
                AudioSignalProcessingService.MIC_MUTE_STATE_TOGGLE);
    }

    @Test
    public void MRL_13150_UT_05_test_MutePressedExceptionInListener() throws Exception {
        final String MIC_IN_IS_TOGGLED = TestConstants.PROCESSING_TOGGLE_MUTE_STATE + "=" +
                AudioSignalProcessingServiceImpl.KEY_MUTE_STATE_TOGGLE;
        doThrow(new RemoteException()).when(mMicMuteChangedCallbackMock).onMicMuteStateChanged(
                anyInt());
        iAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        when(mMockedAudioManager.getParameters(
                TestConstants.PROCESSING_TOGGLE_MUTE_STATE)).thenReturn(MIC_IN_IS_TOGGLED);

        mCpuComServiceListener.onReceiveCmd(new InCallMuteHwKeyPressNotification());
        verify(mMicMuteChangedCallbackMock).onMicMuteStateChanged(
                AudioSignalProcessingService.MIC_MUTE_STATE_TOGGLE);
    }

    @Test
    public void MRL_13150_UT_06_test_MutePressedUnregister() throws Exception {
        final String MIC_IN_IS_TOGGLED = TestConstants.PROCESSING_TOGGLE_MUTE_STATE + "=" +
                AudioSignalProcessingServiceImpl.KEY_MUTE_STATE_TOGGLE;
        when(mMockedAudioManager.getParameters(
                TestConstants.PROCESSING_TOGGLE_MUTE_STATE)).thenReturn(MIC_IN_IS_TOGGLED);

        iAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        iAudioSignalProcessingService.unregisterOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        mCpuComServiceListener.onReceiveCmd(new InCallMuteHwKeyPressNotification());
        // Count of onMicMuteStateChanged calls is not changed after unregister of listener
        verify(mMicMuteChangedCallbackMock, never()).onMicMuteStateChanged(anyInt());
    }

    /**
     * Callback should ignore this command
     */
    @Test(expected = Test.None.class /* no exception expected */)
    public void MRL_13150_UT_07_test_ReceivedUnknownCmdCommand() throws Exception {
        CpuCommand mutePressed = new CpuCommand();
        mutePressed.cmd = -20;
        mutePressed.subCmd = VCpuCommands.SUBCMD_AUDIO_IN_CALL_MUTE_HW_KEY_PRESS_NOTIFICATION;

        mCpuComServiceListener.onReceiveCmd(mutePressed);
        verify(mMockedAudioManager, never()).getParameters(anyString());
    }

    /**
     * Callback should ignore this command
     */
    @Test
    public void MRL_13150_UT_08_test_ReceivedUnknownSubCmdCommand() throws Exception {
        CpuCommand mutePressed = new CpuCommand();
        mutePressed.cmd = VCpuCommands.CMD_AUDIO;
        mutePressed.subCmd = VCpuCommands.SUBCMD_AUDIO_AUX_DETECTION_INFO_NOTIFICATION;

        mCpuComServiceListener.onReceiveCmd(new InCallMuteHwKeyPressNotification(mutePressed));
        verify(mMockedAudioManager, never()).getParameters(anyString());
    }

    @Test
    public void MRL_13150_UT_09_test_AudioManagerReturnsUnknownString() throws Exception {
        final String MIC_IN_IS_UNKNOWN = TestConstants.PROCESSING_TOGGLE_MUTE_STATE + "=UNKNOWN";
        when(mMockedAudioManager.getParameters(
                TestConstants.PROCESSING_TOGGLE_MUTE_STATE)).thenReturn(MIC_IN_IS_UNKNOWN);

        iAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        mCpuComServiceListener.onReceiveCmd(new InCallMuteHwKeyPressNotification());
        verify(mMicMuteChangedCallbackMock, never()).onMicMuteStateChanged(anyInt());
    }

    @Test
    public void MRL_13150_UT_10_test_AudioManagerReturnsUnknownString() throws Exception {
        final String UNKNOWN_PARAMETER =
                "UNKNOWN=" + AudioSignalProcessingServiceImpl.KEY_MUTE_STATE_OFF;
        when(mMockedAudioManager.getParameters(
                TestConstants.PROCESSING_TOGGLE_MUTE_STATE)).thenReturn(UNKNOWN_PARAMETER);

        iAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        mCpuComServiceListener.onReceiveCmd(new InCallMuteHwKeyPressNotification());
        verify(mMicMuteChangedCallbackMock, never()).onMicMuteStateChanged(anyInt());
    }

    @Test
    public void MRL_13150_UT_11_test_MutePressedMuteOffCase() throws Exception {
        final String MIC_IN_IS_OFF = TestConstants.PROCESSING_TOGGLE_MUTE_STATE + "=" +
                AudioSignalProcessingServiceImpl.KEY_MUTE_STATE_OFF;
        when(mMockedAudioManager.getParameters(
                TestConstants.PROCESSING_TOGGLE_MUTE_STATE)).thenReturn(MIC_IN_IS_OFF);

        iAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        mCpuComServiceListener.onReceiveCmd(new InCallMuteHwKeyPressNotification());
        verify(mMicMuteChangedCallbackMock).onMicMuteStateChanged(
                AudioSignalProcessingService.MIC_MUTE_STATE_OFF);
    }

    @Test
    public void MRL_13150_UT_12_test_MutePressedMuteOnCase() throws Exception {
        final String MIC_IN_IS_ON = TestConstants.PROCESSING_TOGGLE_MUTE_STATE + "=" +
                AudioSignalProcessingServiceImpl.KEY_MUTE_STATE_ON;
        when(mMockedAudioManager.getParameters(
                TestConstants.PROCESSING_TOGGLE_MUTE_STATE)).thenReturn(MIC_IN_IS_ON);

        iAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        mCpuComServiceListener.onReceiveCmd(new InCallMuteHwKeyPressNotification());
        verify(mMicMuteChangedCallbackMock).onMicMuteStateChanged(
                AudioSignalProcessingService.MIC_MUTE_STATE_ON);
    }

    @Test
    public void MRL_13150_UT_13_test_audioHalReturnsEmptyString() {
        assertFalse(mAudioSignalProcessingServiceIml.isParameterTrue("", "ANY_KEY"));
    }

    @Test
    public void MRL_13150_UT_14_test_audioHalReturnsEmptyString() throws RemoteException {
        when(mMockedAudioManager.getParameters(
                TestConstants.PROCESSING_TOGGLE_MUTE_STATE)).thenReturn("");

        iAudioSignalProcessingService.registerOnMicMuteStateListener(mMicMuteChangedCallbackMock);
        mCpuComServiceListener.onReceiveCmd(new InCallMuteHwKeyPressNotification());
        verify(mMicMuteChangedCallbackMock, never()).onMicMuteStateChanged(anyInt());
    }

    @Test
    public void MRL_56127_UT_001_test_onReceiveCmd_CanMuteChangeNotification()
            throws RemoteException {
        AtomicBoolean micMuteStatus = Whitebox.getInternalState(mAudioSignalProcessingServiceIml,
                "mReverseMuteOn");
        assertFalse(micMuteStatus.get());

        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_CANMUTE_CHANGE_NOTIFICATION;
        cpuCommand.data = new byte[]{
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_REVERSE_MUTE,
                CanMuteChangeNotification.MUTE_STATE_ON,
        };

        mCpuComServiceListener.onReceiveCmd(cpuCommand);

        micMuteStatus = Whitebox.getInternalState(mAudioSignalProcessingServiceIml,
                "mReverseMuteOn");
        assertTrue(micMuteStatus.get());

        cpuCommand.data = new byte[]{
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE,
                CanMuteChangeNotification.MUTE_STATE_OFF,
        };

        mCpuComServiceListener.onReceiveCmd(cpuCommand);
        assertTrue(micMuteStatus.get());

        cpuCommand.data = new byte[]{
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_REVERSE_MUTE,
                CanMuteChangeNotification.MUTE_STATE_OFF,
        };

        mCpuComServiceListener.onReceiveCmd(cpuCommand);
        assertFalse(micMuteStatus.get());
    }

    @Test
    public void MRL_56127_UT_002_test_shouldIgnoreRequestInReverseMute() throws RemoteException {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_CANMUTE_CHANGE_NOTIFICATION;
        cpuCommand.data = new byte[]{
                CanMuteChangeNotification.CAN_SIGNAL_TYPE_REVERSE_MUTE,
                CanMuteChangeNotification.MUTE_STATE_ON,
        };

        final String expectedUseCase = "1";
        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE + "="
                        + expectedUseCase);

        mCpuComServiceListener.onReceiveCmd(cpuCommand);

        iAudioSignalProcessingService.start(TEST_USECASE, TEST_SAMPLING, TEST_ID);

        verify(mMockedAudioManager, times(0)).setParameters(
                matches(format(".*%s=true.*", TestConstants.PROCESSING_START)));


        iAudioSignalProcessingService.start(AudioSignalProcessingService.USECASE_ECALL_USB,
                TEST_SAMPLING, TEST_ID);

        verify(mMockedAudioManager, times(1)).setParameters(
                matches(format(".*%s=true.*", TestConstants.PROCESSING_START)));
    }

    @Test
    public void MRL_63817_UT_001_test_getCurrentUseCaseFromHal() throws Exception {
        final String expectedUseCase = "1";
        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE + "="
                        + expectedUseCase);
        Integer actualUseCase = Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.GET_CURRENT_USECASE_FROM_HAL);
        Assert.assertEquals(expectedUseCase, actualUseCase.toString());
    }

    @Test
    public void MRL_63817_UT_002_test_getCurrentUseCaseFromHal_NumberFormatException()
            throws Exception {
        final String expectedUseCase = "NaN";
        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE + "="
                        + expectedUseCase);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.GET_CURRENT_USECASE_FROM_HAL);
        verify(mLogMock, times(1)).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305B,
                expectedUseCase);
    }

    @Test
    public void MRL_63817_UT_003_test_getCurrentUseCaseFromHal_Unknown_UseCase() throws Exception {
        String expectedUseCase = "Unknown_UseCase=2";
        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                expectedUseCase);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.GET_CURRENT_USECASE_FROM_HAL);
        verify(mLogMock, times(1)).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305A,
                expectedUseCase);

        expectedUseCase = "Unknown_UseCase";
        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                expectedUseCase);
        Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.GET_CURRENT_USECASE_FROM_HAL);
        verify(mLogMock, times(1)).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305A,
                expectedUseCase);
    }

    @Test
    public void MRL_63817_UT_004_test_prepareAudioSignalProcessingForEcall_1() throws Exception {
        int expectedUseCase = 1;

        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE + "="
                        + expectedUseCase);

        Whitebox.invokeMethod(iAudioSignalProcessingService, TestConstants.PREPARE_ASP_FOR_ECALL,
                expectedUseCase);
        verify(mLogMock, times(1)).d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3058,
                expectedUseCase, expectedUseCase);

        expectedUseCase = -1;
        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE + "="
                        + expectedUseCase);
        Whitebox.invokeMethod(iAudioSignalProcessingService, TestConstants.PREPARE_ASP_FOR_ECALL,
                expectedUseCase);
        verify(mLogMock, times(1)).d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305C,
                expectedUseCase);
    }

    @Test
    public void MRL_63817_UT_005_test_prepareAudioSignalProcessingForEcall_2() throws Exception {
        int expectedUseCase = 1;
        int currentUseCase = 2;

        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE + "="
                        + expectedUseCase);
        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START_TRUE);

        Whitebox.invokeMethod(iAudioSignalProcessingService, TestConstants.PREPARE_ASP_FOR_ECALL,
                currentUseCase);
        verify(mLogMock, times(1)).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3059,
                expectedUseCase);
    }

    @Test
    public void MRL_63817_UT_006_test_prepareAudioSignalProcessingForEcall_3() throws Exception {
        int expectedUseCase = 1;
        int currentUseCase = 2;

        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE + "="
                        + expectedUseCase);
        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START_FALSE);

        Whitebox.invokeMethod(iAudioSignalProcessingService, TestConstants.PREPARE_ASP_FOR_ECALL,
                currentUseCase);
        verify(mLogMock, times(0)).w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3059,
                expectedUseCase);
    }

    @Test
    public void MRL_63817_UT_007_test_prepareAudioSignalProcessingForEcall_4() throws Exception {
        int expectedUseCase = AudioSignalProcessingService.USECASE_BLUETOOTH;
        int currentUseCase = 2;

        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE + "="
                        + expectedUseCase);
        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START_FALSE);

        Whitebox.invokeMethod(iAudioSignalProcessingService, TestConstants.PREPARE_ASP_FOR_ECALL,
                currentUseCase);
        verify(mMockedAudioManager, times(1)).setParameters("hfp_start=false");
    }

    @Test
    public void MRL_63817_UT_008_test_prepareAudioSignalProcessingForEcall_InterruptedException()
            throws Exception {
        int expectedUseCase = 1;
        int currentUseCase = 2;

        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE + "="
                        + expectedUseCase);

        Thread.currentThread().interrupt();
        Whitebox.invokeMethod(iAudioSignalProcessingService, TestConstants.PREPARE_ASP_FOR_ECALL,
                currentUseCase);
        Thread.interrupted();

        verify(mLogMock, times(1)).d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305D);
    }

    @Test
    public void MRL_63817_UT_009_test_shouldIgnoreRequestInReverseMute() throws Exception {
        //1
        boolean ret = Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SHOULD_IGNORE_REQUEST_IN_REVERSE_MUTE,
                AudioSignalProcessingService.USECASE_CARPLAY);
        Assert.assertFalse(ret);

        //2
        ret = Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SHOULD_IGNORE_REQUEST_IN_REVERSE_MUTE,
                AudioSignalProcessingService.USECASE_MIC_ONLY);
        Assert.assertFalse(ret);
        //3
        Whitebox.setInternalState(mAudioSignalProcessingServiceIml, TestConstants.REVERSE_MUTE_ON,
                new AtomicBoolean(true));
        ret = Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SHOULD_IGNORE_REQUEST_IN_REVERSE_MUTE,
                AudioSignalProcessingService.USECASE_MIC_ONLY);
        Assert.assertTrue(ret);
    }

    @Test
    public void MRL_63817_UT_010_test_shouldPrepareAudioSignalProcessingForEcall()
            throws Exception {
        //1
        boolean ret = Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SHOULD_PREPARE_ASP_FOR_ECALL,
                AudioSignalProcessingService.USECASE_MIC_ONLY);
        Assert.assertFalse(ret);

        //2
        ret = Whitebox.invokeMethod(mAudioSignalProcessingServiceIml,
                TestConstants.SHOULD_PREPARE_ASP_FOR_ECALL,
                AudioSignalProcessingService.USECASE_ECALL_EAVB);
        Assert.assertTrue(ret);
    }

    @Test
    public void MRL_63817_UT_011_test_Start() throws RemoteException {
        //shouldPrepareAudioSignalProcessingForEcall route
        final int useCase = AudioSignalProcessingService.USECASE_ECALL_EAVB;

        when(mMockedAudioManager.getParameters(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE)).thenReturn(
                TestConstants.AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE + "="
                        + useCase);

        iAudioSignalProcessingService.start(useCase, TEST_SAMPLING, TEST_ID);
        verify(mLogMock, times(1)).d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3058,
                useCase, useCase);

    }
}
