/**
 * @file        ExternalKeyManagerTest.java
 * Class used to test external key event manager.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Handler;
import android.os.IBinder;
import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.HashMap;

/**
 * Class used to test external key event manager.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, AlexaAudioModeManager.class,
        LogdogCyclicData.class, SharedMemory.class, AlexaVehicleConfigManager.class,
        ExtSrvManager.class, ExternalInputKeyManager.class, ExtSrvManager.class})
public class ExternalKeyManagerTest {

    /**
     * Variable to store the instance of log writer.
     */
    private AlexaAdapterLog mAlexaLogUtils;

    /**
     * Variable to store the ExternalInputKeyManager.
     */
    private ExternalInputKeyManager mExtKeyManager;

    /**
     * Variable to store the ExternalInputKeyServiceListener.
     */
    @Mock
    private ExternalInputKeyServiceListener mExternalInputKeyServiceListener;

    /**
     * Variable to store the ExternalKeyManager.
     */
    private ExternalKeyManager mExternalKeyManager;

    /**
     * Variable to store the instance of handler.
     */
    @Mock
    private Handler mKeyHandler;

    /**
     * Variable to store the instance of handler.
     */
    @Mock
    private Handler mHandler;

    /**
     * Variable to store the instance of ExtSrvManager.
     */
    @Mock
    private ExtSrvManager mExtSrvManager;
    AlexaVehicleConfigManager mAlexaVehicleConfigManager;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(AlexaAudioModeManager.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(AlexaVehicleConfigManager.class);
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(AlexaAdapterLog.class));
        mAlexaVehicleConfigManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(AlexaVehicleConfigManager.class,
                "sAlexaVehicleConfigManager", mAlexaVehicleConfigManager);
        PowerMockito.when(AlexaVehicleConfigManager.getInstance()).thenReturn(mAlexaVehicleConfigManager);
        PowerMockito.when(AlexaAudioModeManager.getInstance())
                .thenReturn(mock(AlexaAudioModeManager.class));
        mAlexaLogUtils = mock(AlexaAdapterLog.class);
        mExtSrvManager = mock(ExtSrvManager.class);
        mExtKeyManager = mock(ExternalInputKeyManager.class);
        mExternalKeyManager = ExternalKeyManager.getInstance();
        Whitebox.setInternalState(mExternalKeyManager, "mLogUtility",
                mAlexaLogUtils);
        MockitoAnnotations.openMocks(this);
        Whitebox.setInternalState(mExternalKeyManager, "mExtKeyManager",
                mExtKeyManager);
        Whitebox.setInternalState(mExternalKeyManager, "mExternalInputKeyServiceListener",
                mExternalInputKeyServiceListener);
        Whitebox.setInternalState(mExternalKeyManager, "mKeyHandler",
                mKeyHandler);
        Whitebox.setInternalState(mExternalKeyManager, "mHandler",
                mHandler);
        Whitebox.setInternalState(ExtSrvManager.class, "sInstance",
                mExtSrvManager);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(mExtSrvManager);
    }

    /**
     * Method to test get instance.
     */
    @Test
    public void test_getInstance() {
        ExternalKeyManager result = ExternalKeyManager.getInstance();
        assertEquals(mExternalKeyManager, result);
    }

    /**
     * Method to test set binder.
     */
    @Test
    public void test_setBinder() {
        when(ExtSrvManager.getInstance())
                .thenReturn(mock(ExtSrvManager.class));
        Whitebox.setInternalState(mExternalKeyManager, "mHandler",
                mock(Handler.class));
        IBinder iBinder = mock(IBinder.class);
        mExternalKeyManager.setBinder(iBinder);
        PowerMockito.verifyStatic(ExternalInputKeyManager.class, times(1));
        ExternalInputKeyManager.setBinder(iBinder);
    }

    /**
     * Method to test set binder null.
     */
    @Test
    public void test_setBinder_iBinderNull() {
        mExternalKeyManager.setBinder(null);
        PowerMockito.verifyStatic(ExternalInputKeyManager.class, never());
        ExternalInputKeyManager.setBinder(any());
    }

    /**
     * Method to test subscribe phone key press.
     */
    @Test
    public void test_subscribePhoneKeyPress() {
        mExternalKeyManager.subscribePhoneKeyPress(false);
        ArgumentCaptor<Runnable> value = ArgumentCaptor.forClass(Runnable.class);
        verify(mKeyHandler, times(2)).post(value.capture());
    }

    /**
     * Method to test subscribe voice recognition key press.
     */
    @Test
    public void test_subscribeVoiceRecognitionKeyPress() {
        mExternalKeyManager.subscribeVoiceRecognitionKeyPress(false);
        verify(mKeyHandler, times(2)).post(any());
    }

    /**
     * Method to test subscribe voice recognition key press invoke key action.
     */
    @Test
    public void test_subscribeVoiceRecognitionKeyPress_handlerRun() {
        mExternalKeyManager.subscribeVoiceRecognitionKeyPress(false);
        ArgumentCaptor<Runnable> runnable = ArgumentCaptor.forClass(Runnable.class);
        verify(mKeyHandler, times(2)).post(runnable.capture());
        runnable.getValue().run();
    }

    /**
     * Method to test init.
     */
    @Test
    public void test_init() {
        Whitebox.setInternalState(mExternalKeyManager, "mExternalInputKeyServiceListener",
                (Object) null);
        ExternalInputKeyServiceListener.IExternalInputKeyServiceListener mock
                = mock(ExternalInputKeyServiceListener.IExternalInputKeyServiceListener.class);
        mExternalKeyManager.init(mock);
        mExternalInputKeyServiceListener = Whitebox.getInternalState(mExternalKeyManager,
                "mExternalInputKeyServiceListener");
        ExternalInputKeyServiceListener.IExternalInputKeyServiceListener listener
                = Whitebox.getInternalState(mExternalInputKeyServiceListener, "mListener");
        assertEquals(mock, listener);
    }

    /**
     * Method to test external key manager binder action.
     */
    @Test
    public void test_checkExternalKeyManagerBinderAction_run() {
        Runnable action = Whitebox.getInternalState(mExternalKeyManager,
                "mCheckExternalKeyManagerBinderAction");
        action.run();
        when(mExtSrvManager.getService(anyString()))
                .thenReturn(mock(IBinder.class));
        Object manager
                = Whitebox.getInternalState(mExternalKeyManager, "mExtKeyManager");
        assertEquals(mExtKeyManager, manager);
    }

    /**
     * Method to test subscribe browse buttons.
     */
    @Test
    public void test_subscribeBrowseButtons() {
        Whitebox.setInternalState(mExternalKeyManager, "mIsAlexaSourceSubscribed",
                false);
        mExternalKeyManager.subscribeHardKeyForAlexaSource();
        verify(mKeyHandler, times(6)).post(any());
    }

    /**
     * Method to test init with null ext srv mgr.
     */
    @Test
    public void test_init_nullExtSrvMgr() {
        when(ExtSrvManager.getInstance())
                .thenReturn(null);
        mExternalKeyManager.init(mock(ExternalInputKeyServiceListener.IExternalInputKeyServiceListener.class));
        PowerMockito.verifyStatic(ExternalInputKeyManager.class, never());
        ExternalInputKeyManager.setBinder(any());
    }

    /**
     * Method to test setBinder with null ext srv mgr.
     */
    @Test
    public void test_setBinder_nullExtSrvMgr() {
        Whitebox.setInternalState(mExternalKeyManager, "mHandler",
                (Object) null);
        mExternalKeyManager.setBinder(null);
        PowerMockito.verifyStatic(ExternalInputKeyManager.class, never());
        ExternalInputKeyManager.setBinder(any());
    }

    /**
     * Method to test subscribePhoneKeyPress with key mgr null.
     */
    @Test
    public void test_subscribePhoneKeyPress_keyMgrNull() {
        Whitebox.setInternalState(mExternalKeyManager, "mExtKeyManager",
                (Object) null);
        mExternalKeyManager.subscribePhoneKeyPress(true);
        verifyNoMoreInteractions(mKeyHandler);
    }

    /**
     * Method to test subscribeVoiceRecognitionKeyPress with key mgr null.
     */
    @Test
    public void test_subscribeVoiceRecognitionKeyPress_keyMgrNull() {
        Whitebox.setInternalState(mExternalKeyManager, "mExtKeyManager",
                (Object) null);
        mExternalKeyManager.subscribeVoiceRecognitionKeyPress(true);
        verifyNoMoreInteractions(mKeyHandler);
    }

    /**
     * Method to test subscribeBrowseButtons when source active is on false state.
     */
    @Test
    public void test_subscribeBrowseButtons_sourceActiveFalse() {
        Whitebox.setInternalState(mExternalKeyManager, "mIsAlexaSourceSubscribed", false);
        mExternalKeyManager.subscribeHardKeyForAlexaSource();
        verify(mKeyHandler, times(6)).post(any());
    }

    /**
     * Method to test setShortPressExtRunnable when runnable is null.
     */
    @Test
    public void test_setShortPressExtRunnable_runnableNull() throws Exception {
        HashMap<String, Runnable> mock = mock(HashMap.class);
        Whitebox.setInternalState(mExternalKeyManager, "mExternalKeyShortPressRunnable",
                mock);
        Whitebox.invokeMethod(mExternalKeyManager, "setShortPressExtRunnable",
                EKey.BACK, null);
        verify(mock, never()).put(anyString(), any());
    }

    /**
     * Method to test setLongPressExtRunnable when runnable is null.
     */
    @Test
    public void test_setLongPressExtRunnable_runnableNull() throws Exception {
        HashMap<String, Runnable> mock = mock(HashMap.class);
        Whitebox.setInternalState(mExternalKeyManager, "mExternalKeyRunnableLongPress",
                mock);
        Whitebox.invokeMethod(mExternalKeyManager, "setLongPressExtRunnable",
                EKey.BACK, null);
        verify(mock, never()).put(anyString(), any());
    }

    /**
     * Method to test setLongPressExtRunnable when runnable is null.
     */
    @Test
    public void test_setShortPressExtRunnable_run() {
        HashMap<Integer, Runnable> data = new HashMap<>();
        Whitebox.setInternalState(mExternalKeyManager, "mExternalKeyShortPressRunnable",
                data);
        Whitebox.setInternalState(mExternalKeyManager, "mExtKeyManager",
                mExtKeyManager);
        mExternalKeyManager.subscribeVoiceRecognitionKeyPress(true);
        Runnable runnable = data.get(EKey.VOICE_RECOGNITION);
        runnable.run();
        verify(mExtKeyManager).subscribeKeyPress(any(), any());
    }

    /**
     * Method to test setLongPressExtRunnable when runnable is null.
     */
    @Test
    public void test_setLongPressExtRunnable_run() {
        HashMap<Integer, Runnable> data = new HashMap<>();
        Whitebox.setInternalState(mExternalKeyManager, "mExternalKeyShortPressRunnable",
                data);
        Whitebox.setInternalState(mExternalKeyManager, "mExtKeyManager",
                mExtKeyManager);
        when(mExtKeyManager.subscribeKeyPress(any(), any()))
        .thenReturn(-1);
        mExternalKeyManager.subscribeVoiceRecognitionKeyPress(true);
        Runnable runnable = data.get(EKey.VOICE_RECOGNITION);
        runnable.run();
        Whitebox.setInternalState(runnable,
                "mRetryCount", 11);
        verify(mExtKeyManager).subscribeKeyPress(any(), any());
    }

    /**
     * Method to test unSubscribeHardKeyForAlexaSource.
     */
    @Test
    public void test_unSubscribeHardKeyForAlexaSource() {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", 1);
        mExternalKeyManager.unSubscribeHardKeyForAlexaSource();
        verify(mExtKeyManager, times(6))
                .unsubscribeKeyPress(anyInt(), any());
    }

    /**
     * Method to test unSubscribeHardKeyForAlexaSource when keyNull.
     */
    @Test
    public void test_unSubscribeHardKeyForAlexaSource_keyNull() {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", 1);
        Whitebox.setInternalState(mExternalKeyManager, "mExtKeyManager",(Object) null);
        mExternalKeyManager.unSubscribeHardKeyForAlexaSource();
        verify(mExtKeyManager, never())
                .unsubscribeKeyPress(anyInt(), any());
    }

    /**
     * Method to test subscribeHardKeyForAlexaVr.
     */
    @Test
    public void test_subscribeHardKeyForAlexaVr() {
        Whitebox.setInternalState(mExternalKeyManager, "mIsAlexaVrSubscribed", false);
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", 1);
        mExternalKeyManager.subscribeHardKeyForAlexaVr();
        verify(mKeyHandler, times(6))
                .post(any());
        ArgumentCaptor<Runnable> mCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mHandler).post(mCaptor.capture());
        mCaptor.getValue().run();
    }

    /**
     * Method to test subscribeHardKeyForAlexaV eikNull.
     */
    @Test
    public void test_subscribeHardKeyForAlexaVr_eikNull() {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", 1);
        Whitebox.setInternalState(mExternalKeyManager, "mExtKeyManager",(Object) null);
        mExternalKeyManager.subscribeHardKeyForAlexaVr();
        verify(mExtKeyManager, never())
                .subscribeKeyPress(any(), any());
    }

    /**
     * Method to test unSubscribeHardKeyForAlexaVr.
     */
    @Test
    public void test_unSubscribeHardKeyForAlexaVr() {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", 1);
        mExternalKeyManager.unSubscribeHardKeyForAlexaVr(true);
        verify(mExtKeyManager, times(12))
                .unsubscribeKeyPress(anyInt(), any());
        ArgumentCaptor<Runnable> runnable = ArgumentCaptor.forClass(Runnable.class);
        verify(mKeyHandler).post(runnable.capture());
        runnable.getValue().run();
    }

    /**
     * Method to test setLongPressExtRunnable when runnable is null.
     */
    @Test
    public void test_unSubscribeHardKeyForAlexaVr_eikNull() {
        Whitebox.setInternalState(mExternalKeyManager, "mExtKeyManager",(Object) null);
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", 1);
        mExternalKeyManager.unSubscribeHardKeyForAlexaVr(true);
        verify(mExtKeyManager, never())
                .unsubscribeKeyPress(anyInt(), any());
    }

    /**
     * Method to test subscribePhoneAndVoice.
     */
    @Test
    public void test_subscribePhoneAndVoice() {
        mExternalKeyManager.subscribePhoneAndVoice();
        verify(mKeyHandler).post(any());
    }

    /**
     * Method to test getHybridKeyType.
     * @throws Exception : exception.
     */
    @Test
    public void test_getHybridKeyType() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", vehicleConfig);
        when(mAlexaVehicleConfigManager.getVehicleConfiguration()).thenReturn(vehicleConfig);
        when(vehicleConfig.isIsUniqueCoreSteeringWheel()).thenReturn(true);
        int type = Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        assertEquals(EKey.PHONE_ANSWER, type);
    }

    /**
     * Method to test getHybridKeyType my 21.
     * @throws Exception : exception.
     */
    @Test
    public void test_getHybridKeyType_my21() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", vehicleConfig);
        when(mAlexaVehicleConfigManager.getVehicleConfiguration()).thenReturn(vehicleConfig);
        when(vehicleConfig.isIsUniqueCoreSteeringWheel()).thenReturn(true);
        int type = Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        assertEquals(EKey.PHONE_ANSWER, type);
    }

    /**
     * Method to test getHybridKeyType steeringWheel.
     * @throws Exception : exception.
     */
    @Test
    public void test_getHybridKeyType_steeringWheel() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", vehicleConfig);
        when(mAlexaVehicleConfigManager.getVehicleConfiguration()).thenReturn(vehicleConfig);
        when(vehicleConfig.isIsUniqueCoreSteeringWheel()).thenReturn(false);
        int type = Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        assertEquals(EKey.VOICE_RECOGNITION, type);
    }

    /**
     * Method to test getHybridKeyType model hdcc.
     * @throws Exception : exception.
     */
    @Test
    public void test_getHybridKeyType_modelHdcc() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", vehicleConfig);
        when(mAlexaVehicleConfigManager.getVehicleConfiguration()).thenReturn(vehicleConfig);
        when(vehicleConfig.isIsUniqueCoreSteeringWheel()).thenReturn(true);
        int type = Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        assertEquals(EKey.PHONE_ANSWER, type);
    }

    /**
     * Method to test getHybridKeyTypeVehicleConfigNull.
     * @throws Exception : exception.
     * */
    @Test
    public void test_getHybridKeyTypeVehicleConfigNull() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", (Object) null);
        int type = Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        assertEquals(type, Constants.INVALID_VALUE);
    }

    /**
     * Method to test subscribeHardKeyForAlexaVrGetHybridKeyInvalid.
     * @throws Exception : exception.
     * */
    @Test
    public void test_subscribeHardKeyForAlexaVrGetHybridKeyInvalid() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mIsAlexaVrSubscribed", false);
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", (Object) null);
        Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        mExternalKeyManager.subscribeHardKeyForAlexaVr();
        verify(mKeyHandler, times(5)).post(any());
    }

    /**
     * Method to test unSubscribeHardKeyForAlexaVrGetHybridKeyInvalid.
     * @throws Exception : exception.
     * */
    @Test
    public void test_unSubscribeHardKeyForAlexaVrGetHybridKeyInvalid() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mIsAlexaVrSubscribed", false);
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", (Object) null);
        Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        mExternalKeyManager.unSubscribeHardKeyForAlexaVr(true);
        verify(mExtKeyManager, times(11))
                .unsubscribeKeyPress(anyInt(), any());
        verify(mKeyHandler, times(1)).post(any());
    }

    /**
     * Method to test subscribePhoneAndVoiceGetHybridKeyInvalid.
     * @throws Exception : exception.
     * */
    @Test
    public void test_subscribePhoneAndVoiceGetHybridKeyInvalid() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", (Object) null);
        Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        mExternalKeyManager.subscribePhoneAndVoice();
    }

    /**
     * Method to test getHybridKey with.
     * vehicleModel = DT
     * Model year = 25
     * isIsUniqueCoreSteeringWheel = true
     * @throws Exception : exception.
     * */
    @Test
    public void test_getHybridKeyModel25withDT() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", vehicleConfig);
        when(mAlexaVehicleConfigManager.getVehicleConfiguration()).thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_25);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DT);
        when(vehicleConfig.isIsUniqueCoreSteeringWheel()).thenReturn(true);
        int type = Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        assertEquals(EKey.PHONE_ANSWER, type);
    }

    /**
     * Method to test getHybridKey with.
     * vehicleModel = DT
     * Model year = 25
     * isIsUniqueCoreSteeringWheel = false
     * @throws Exception : exception.
     * */
    @Test
    public void test_getHybridKeyModel25_with_uniqueCoreSteeringWheel_false() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", vehicleConfig);
        when(mAlexaVehicleConfigManager.getVehicleConfiguration()).thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_25);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DT);
        when(vehicleConfig.isIsUniqueCoreSteeringWheel()).thenReturn(false);
        int type = Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        assertEquals(EKey.PHONE_ANSWER, type);
    }

    /**
     * Method to test getHybridKey with.
     * vehicleModel = HDCC
     * Model year = 25
     * isIsUniqueCoreSteeringWheel = true
     * @throws Exception : exception.
     * */
    @Test
    public void test_getHybridKeyModel25with_HDCC() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", vehicleConfig);
        when(mAlexaVehicleConfigManager.getVehicleConfiguration()).thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_25);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.HDCC);
        when(vehicleConfig.isIsUniqueCoreSteeringWheel()).thenReturn(true);
        int type = Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        assertEquals(EKey.PHONE_ANSWER, type);
    }

    /**
     * Method to test getHybridKey with.
     * vehicleModel = HDCC
     * Model year = 25
     * isIsUniqueCoreSteeringWheel = false
     * @throws Exception : exception.
     * */
    @Test
    public void test_getHybridKeyModel25_DT_with_uniqueCoreSteeringWheel_false() throws Exception {
        Whitebox.setInternalState(mExternalKeyManager, "mHardKeyType", -1);
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", vehicleConfig);
        when(mAlexaVehicleConfigManager.getVehicleConfiguration()).thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_25);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.HDCC);
        when(vehicleConfig.isIsUniqueCoreSteeringWheel()).thenReturn(false);
        int type = Whitebox.invokeMethod(mExternalKeyManager, "getHybridKeyType");
        assertEquals(EKey.VOICE_RECOGNITION, type);
    }
}