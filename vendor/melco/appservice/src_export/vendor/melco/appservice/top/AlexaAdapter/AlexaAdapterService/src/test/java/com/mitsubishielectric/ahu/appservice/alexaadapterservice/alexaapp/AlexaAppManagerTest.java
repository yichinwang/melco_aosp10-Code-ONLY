/**
 * @file        AlexaAppManagerTest.java
 * Class used to test alexa app manager.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.alexaapp;

import static com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager.ACTION_PAUSE;
import static com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager.ACTION_RESUME;
import static com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager.ACTION_START;
import static com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager.ACTION_WAIT;
import static com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager.CALL;
import static com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager.MEDIA;
import static com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager.VOICE;
import static com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager.WUW;
import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNull;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import android.content.Context;
import android.os.SharedMemory;
import android.system.ErrnoException;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAppListener;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterServiceManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AudioBufferManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.ConcurrentHashMap;


/**
 * Class used to test alexa app manager.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, AlexaAdapterServiceManager.class,
        LogdogCyclicData.class, SharedMemory.class, AudioBufferManager.class})
public class AlexaAppManagerTest {

    /**
     * Variable to store the object of LogUtility.
     */
    private AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the object of the context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store the instance of AlexaAppNotification.
     */
    @Mock
    private AlexaAppNotification mAlexaAppNotification;

    /**
     * Variable to store the instance of AlexaAppManager.
     */
    private AlexaAppManager mAlexaAppManager;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() throws ErrnoException {
        PowerMockito.mockStatic(SharedMemory.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.suppress(methodsDeclaredIn(AlexaAdapterLog.class));
        mLogUtility = PowerMockito.mock(AlexaAdapterLog.class);
        MockitoAnnotations.openMocks(this);
        mAlexaAppManager = new AlexaAppManager();
        Whitebox.setInternalState(mAlexaAppManager,
                "mAlexaAppNotification", mAlexaAppNotification);
        Whitebox.setInternalState(mAlexaAppManager, "mLogUtility",
                mLogUtility);
        SharedMemory sharedMemory = PowerMockito.mock(SharedMemory.class);
        when(SharedMemory.create("mAudioBuffer", Constants.SHM_TOTAL_BUFFER_SIZE))
                .thenReturn(sharedMemory);
        when(SharedMemory.create("AlbumArt", Constants.ALBUM_ART_SIZE))
                .thenReturn(sharedMemory);
        when(SharedMemory.create("mspLogoDay", Constants.ALBUM_ART_SIZE))
                .thenReturn(sharedMemory);
        when(SharedMemory.create("mspLogoNight", Constants.ALBUM_ART_SIZE))
                .thenReturn(sharedMemory);
        Whitebox.setInternalState(AudioBufferManager.class, "sAudioBufferManager",
                mock(AudioBufferManager.class));
    }

    /**
     * Method to test register alexa app listener.
     */
    @Test
    public void test_registerAlexaAppListener() {
        IAlexaAppListener listener = mock(IAlexaAppListener.class);
        mAlexaAppManager.registerAlexaAppListener(listener);
        verify(mAlexaAppNotification).registerAlexaAppListener(listener);
    }

    /**
     * Method to test on alexa source action action start.
     */
    @Test
    public void test_onAlexaSourceAction_actionStart() {
        int audioSource = MEDIA;
        int action = ACTION_START;
        mAlexaAppManager.onAlexaSourceAction(audioSource, action);
        verify(mAlexaAppNotification).onAudioSourceActionChange(audioSource, action);
    }

    /**
     * Method to test on alexa source action wuw action resume.
     */
    @Test
    public void test_onInterruptAlexaSession_wuwActionResume() {
        mAlexaAppManager.onAlexaSourceAction(WUW, ACTION_RESUME);
        verify(mAlexaAppNotification).onAudioSourceActionChange(WUW, ACTION_RESUME);
    }

    /**
     * Method to test on alexa source action wuw action start.
     */
    @Test
    public void test_onInterruptAlexaSession_wuwActionStart() {
        mAlexaAppManager.onAlexaSourceAction(WUW, ACTION_START);
        verify(mAlexaAppNotification).onAudioSourceActionChange(WUW, ACTION_START);
    }

    /**
     * Method to test on alexa source action voice action resume.
     */
    @Test
    public void test_onAlexaSourceAction_voiceActionStart() {
        mAlexaAppManager.onAlexaSourceAction(VOICE, ACTION_START);
        verify(mAlexaAppNotification).onAudioSourceActionChange(VOICE, ACTION_START);
    }

    /**
     * Method to test on alexa source action voice action voice.
     */
    @Test
    public void test_onAlexaSourceAction_voiceActionWait() {
        mAlexaAppManager.onAlexaSourceAction(VOICE, ACTION_WAIT);
        verify(mAlexaAppNotification, never()).onOpenAlexaSession();
    }

    /**
     * Method to test on alexa source action call action start.
     */
    @Test
    public void test_onAlexaSourceAction_callActionStart() {
        mAlexaAppManager.onAlexaSourceAction(CALL, ACTION_START);
        verify(mAlexaAppNotification).onAudioSourceActionChange(CALL, ACTION_START);
    }

    /**
     * Method to test interrupt alexa session.
     */
    @Test
    public void test_onInterruptAlexaSession() {
        mAlexaAppManager.interruptAlexaSession();
        verify(mAlexaAppNotification).onInterruptAlexaSession();
    }

    /**
     * Method to test close alexa session.
     */
    @Test
    public void test_onCloseAlexaSession() {
        mAlexaAppManager.closeAlexaSession();
        verify(mAlexaAppNotification).onCloseAlexaSession();
    }

    /**
     * Method to test un register alexa app listener.
     */
    @Test
    public void test_unRegisterAlexaAppListener() {
        IAlexaAppListener listener = mock(IAlexaAppListener.class);
        mAlexaAppManager.unRegisterAlexaAppListener(listener);
        verify(mAlexaAppNotification).unRegisterAlexaAppListener(listener);
    }

    /**
     * Method to test onOpenAlexaSession.
     */
    @Test
    public void test_onOpenAlexaSession() {
        mAlexaAppManager.onOpenAlexaSession();
        verify(mAlexaAppNotification).onOpenAlexaSession();
    }

    /**
     * Method to test notifySharedMemory.
     */
    @Test
    public void test_notifySharedMemory() {
        mAlexaAppManager.notifySharedMemory();
        verify(mAlexaAppNotification, times(3)).onSharedMemory(any(), any());
    }

    /**
     * Method to test onPrimaryPhoneChanged_serviceNotReady.
     */
    @Test
    public void test_onPrimaryPhoneChanged_serviceNotReady() {
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager manager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                manager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(manager);
        when(manager.isServiceReady())
                .thenReturn(false);
        String deviceId = "deviceId";
        mAlexaAppManager.onPrimaryPhoneChanged(deviceId);
        verify(mAlexaAppNotification, never()).onPrimaryPhoneChanged(deviceId);
        assertEquals(deviceId,
                Whitebox.getInternalState(mAlexaAppManager, "mPrimaryDeviceId"));
    }

    /**
     * Method to test onPrimaryPhoneChanged.
     */
    @Test
    public void test_onPrimaryPhoneChanged() {
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager manager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                manager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(manager);
        when(manager.isServiceReady())
                .thenReturn(true);
        String deviceId = "deviceId";
        mAlexaAppManager.onPrimaryPhoneChanged(deviceId);
        verify(mAlexaAppNotification).onPrimaryPhoneChanged(deviceId);
    }

    /**
     * Method to test onCarPlayConnectionStateChanged.
     */
    @Test
    public void test_onCarPlayConnectionStateChanged() {
        String deviceId = "ftfgf";
        CarPlayConnectionState connected = CarPlayConnectionState.CONNECTED;
        mAlexaAppManager.onCarPlayConnectionStateChanged(deviceId,
                connected);
        verify(mAlexaAppNotification).onCarPlayConnectionStateChanged(deviceId, connected);
    }

    /**
     * Method to test notifyPrimaryDeviceId.
     */
    @Test
    public void test_notifyPrimaryDeviceId() {
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager manager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                manager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(manager);
        when(manager.isServiceReady())
                .thenReturn(true);
        String deviceId = "ftfgf";
        Whitebox.setInternalState(mAlexaAppManager, "mPrimaryDeviceId",
                deviceId);
        mAlexaAppManager.notifyPrimaryDeviceId();
        verify(mAlexaAppNotification).onPrimaryPhoneChanged(deviceId);
    }

    /**
     * Method to test notifyPrimaryDeviceId_ser.
     */
    @Test
    public void test_notifyPrimaryDeviceId_ser() {
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        AlexaAdapterServiceManager manager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                manager);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(manager);
        when(manager.isServiceReady())
                .thenReturn(false);
        Whitebox.setInternalState(mAlexaAppManager, "mPrimaryDeviceId",
                (Object) null);
        mAlexaAppManager.notifyPrimaryDeviceId();
        assertNull(Whitebox.getInternalState(mAlexaAppManager, "mPrimaryDeviceId"));
    }

    /**
     * Method to test deInit.
     */
    @Test
    public void test_deInit() {
        mAlexaAppManager.deInit();
        assertNull(Whitebox.getInternalState(mAlexaAppManager, "mPrimaryDeviceId"));
    }

    /**
     * Method to test init
     */
    @Test
    public void test_init() {
        mAlexaAppManager.init();
        verify(mAlexaAppNotification, times(3)).onSharedMemory(any(), any());
    }

    /**
     * Method to test the voice source action pause.
     */
    @Test
    public void test_sourceAction_voicePause() {
        mAlexaAppManager.onAlexaSourceAction(VOICE, ACTION_PAUSE);
        verify(mAlexaAppNotification).onAudioSourceActionChange(VOICE, ACTION_PAUSE);
    }

    /**
     * Method to test the call incoming source action pause.
     */
    @Test
    public void test_sourceAction_callPause() {
        mAlexaAppManager.onAlexaSourceAction(AlexaAdapterManager.CALL_INCOMING, ACTION_PAUSE);
        verify(mAlexaAppNotification).onAudioSourceActionChange(AlexaAdapterManager.CALL_INCOMING, ACTION_PAUSE);
    }

    /**
     * Method test isAlexaAppRegistered.
     */
    @Test
    public void test_isAlexaAppRegistered() {
        mAlexaAppManager.isAlexaAppRegistered();
        verify(mAlexaAppNotification).isAlexaAppRegistered();
    }

    /**
     * Method test notifyAudioBufferSharedMemory.
     */
    @Test
    public void test_notifyAudioBufferSharedMemory() {
        mAlexaAppManager.notifyAudioBufferSharedMemory();
        verify(mAlexaAppNotification).onAudioBufferReady(any());
    }

    /**
     * Method test getPreviousSourceAction.
     */
    @Test
    public void test_getPreviousSourceAction() {
        ConcurrentHashMap<Integer, Integer> actionMap = Whitebox.getInternalState(mAlexaAppManager, "mSourceActionMap");
        actionMap.put(VOICE, ACTION_START);
        mAlexaAppManager.getPreviousSourceAction(VOICE);
        assertEquals(ACTION_START, mAlexaAppManager.getPreviousSourceAction(VOICE));
    }

    /**
     * Method test resetPreviousSourceValue.
     */
    @Test
    public void test_resetPreviousSourceValue() {
        ConcurrentHashMap<Integer, Integer> actionMap
                = Whitebox.getInternalState(mAlexaAppManager, "mSourceActionMap");
        actionMap.put(VOICE, ACTION_START);
        mAlexaAppManager.resetPreviousSourceValue(VOICE);
        assertEquals(Constants.INVALID_VALUE, mAlexaAppManager.getPreviousSourceAction(VOICE));
    }

    /**
     * Method test isIsBufferReady.
     */
    @Test
    public void test_isIsBufferReady() {
        mAlexaAppManager.setBufferReady(true);
        assertTrue(mAlexaAppManager.isIsBufferReady());
    }
}