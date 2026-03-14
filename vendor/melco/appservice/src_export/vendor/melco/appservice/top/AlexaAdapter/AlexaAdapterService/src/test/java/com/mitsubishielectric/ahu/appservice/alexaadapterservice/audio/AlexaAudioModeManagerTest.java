/**
 * @file        AlexaAudioModeManagerTest.java
 * Class used to test AlexaAudioModeManager.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio;

import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterServiceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.when;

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
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
import static org.mockito.Mockito.*;

/**
 * Class used to test AlexaAudioModeManager.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, ExtSrvManager.class, AudioModeManager.ReasonInfo.class,
        AudioModeManager.class, AlexaAudioModeManager.class})
public class AlexaAudioModeManagerTest {

    /**
     * Variable to store the object of AlexaAudioModeManager.
     */
    @Mock
    private AlexaAudioModeManager sAudioModeManager;

    /**
     * Variable to store the object of AudioModeManager.
     */
    private AudioModeManager.OnAudioSourceStateListener mSourceStateListener;

    /**
     * Variable to store the object of Handler.
     */
    @Mock
    private Handler mHandler;

    /**
     * Variable to store the object of Runnable.
     */
    @Mock
    private Runnable mCheckAudioModeManagerBinderAction;

    /**
     * Variable to store the object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store the object of AudioManager.
     */
    @Mock
    private AudioManager mAudioManager;

    /**
     * Variable to store the instance of audioModeManager.
     */
    private AudioModeManager mAudioModeManager;

    /**
     * Variable to store the object of AlexaAudioModeManager.
     */
    private AlexaAudioModeManager mAlexaAudioModeManager;

    /**
     * Variable to store the object of AlexaAudioMicManager.
     */
    @Mock
    private AlexaAudioMicManager mAlexaAudioMicManager;

    /**
     * Variable to store the object of audio listener.
     */
    private AlexaAudioModeManager.IAlexaAudioListener mIAlexaAudioListener;

    /**
     * Variable to store the object of information action listener.
     */
    private AudioModeManager.OnInformationActionListener mInformationActionListener;

    /**
     * Variable to store the object of AlexaAdapterServiceManager.
     */
    AlexaAdapterServiceManager serviceManager;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(AudioModeManager.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(AudioModeManager.ReasonInfo.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        AlexaAdapterLog alexaAdapterLog = mock(AlexaAdapterLog.class);
        PowerMockito.whenNew(AlexaAdapterLog.class)
                .withAnyArguments()
                .thenReturn(alexaAdapterLog);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils",
                alexaAdapterLog);
        when(AlexaAdapterLog.getLogInstance())
                .thenReturn(alexaAdapterLog);

        MockitoAnnotations.openMocks(this);
        serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                serviceManager);
        mAlexaAudioModeManager = AlexaAudioModeManager.getInstance();
        Whitebox.setInternalState(AlexaAudioModeManager.class, "sAudioModeManager",
                mAlexaAudioModeManager);
        mAudioModeManager = mock(AudioModeManager.class);
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        Whitebox.setInternalState(ExtSrvManager.class, "sInstance", extSrvManager);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        mIAlexaAudioListener = mock(AlexaAudioModeManager.IAlexaAudioListener.class);
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAlexaAudioListener", mIAlexaAudioListener);
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAlexaAudioMicManager", mAlexaAudioMicManager);
        mInformationActionListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mOnInformationActionListener");
    }

    /**
     * Method to test test_getInstance.
     */
    @Test
    public void test_getInstance() {
        AlexaAudioModeManager result = AlexaAudioModeManager.getInstance();
        Assert.assertEquals(mAlexaAudioModeManager, result);
    }

    /**
     * Method to test test_getInstance_null.
     */
    @Test
    public void test_getInstance_null() {
        Whitebox.setInternalState(AlexaAudioModeManager.class, "sAudioModeManager",
                (Object) null);
        AlexaAudioModeManager result = AlexaAudioModeManager.getInstance();
        Assert.assertNotEquals(mAlexaAudioModeManager, result);
    }

    /**
     * Method to test test_requestAudioSource_unknown.
     */
    @Test
    public void test_requestAudioSource_unknown() {
        mAlexaAudioModeManager.requestAudioSource(-1);
        verify(mAudioModeManager, never()).requestSourceChangeStart(anyInt(), any());
    }

    /**
     * Method to test test_requestAudioSource_ammNull.
     */
    @Test
    public void test_requestAudioSource_ammNull() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager",
                (Object) null);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.MEDIA);
        verify(mAudioModeManager, never()).requestSourceChangeStart(anyInt(), any());
    }

    /**
     * Method to update value of test_mIsSwitchAtStartUp.
     */
    @Test
    public void test_isSwitchAtStartUp() {
        mAlexaAudioModeManager.setAtStartUp(true);
        assertTrue(Whitebox.getInternalState(mAlexaAudioModeManager, "mIsSwitchAtStartUp"));
    }

    /**
     * Method to test test_requestAudioSource_unknown in requestForceSourceChangeStart.
     */
    @Test
    public void test_requestAudioSourceForceChange_unknown() {
        mAlexaAudioModeManager.requestAudioSource(-1);
        verify(mAudioModeManager, never()).requestForceSourceChangeStart(anyInt(), any());
    }

    /**
     * Method to test test_requestAudioSource_ammNull in test_requestAudioSourceForce_ammNull.
     */
    @Test
    public void test_requestAudioSourceForce_ammNull() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager",
                (Object) null);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.MEDIA);
        verify(mAudioModeManager, never()).requestForceSourceChangeStart(anyInt(), any());
    }

    /**
     * Method to test test_registerAudioSourceStateListener.
     */
    @Test
    public void test_registerAudioSourceStateListener() {
        doAnswer(invocation -> {
            AudioModeManager.Callback<Integer> data = invocation.getArgument(0);
            data.onResponse(mock(Throwable.class), AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC);
            return null;
        }).when(mAudioModeManager).requestLastAudio(any());
        ArrayList<AudioModeManager.AudioSourceStateInfo> stateInfos = new ArrayList<>();
        when(mAudioModeManager.getAudioSourceStateInfo())
                .thenReturn(stateInfos);
        stateInfos.add(mock(AudioModeManager.AudioSourceStateInfo.class));
        mAlexaAudioModeManager.registerAudioSourceStateListener();
        verify(mAudioModeManager).registerOnAudioSourceStateListener(mSourceStateListener);
    }

    /**
     * Method to test test_registerAudioSourceStateListener sourceVr.
     */
    @Test
    public void test_registerAudioSourceStateListener_sourceVr() {
        doAnswer(invocation -> {
            AudioModeManager.Callback<Integer> data = invocation.getArgument(0);
            data.onResponse(mock(Throwable.class), AUDIOSOURCE_ID_INF_ALEXA_VR);
            return null;
        }).when(mAudioModeManager).requestLastAudio(any());
        mAlexaAudioModeManager.registerAudioSourceStateListener();
        Object listener = Whitebox.getInternalState(mAlexaAudioModeManager, "mOnEntertainmentActionListener");
        verify(mAudioModeManager).registerOnAudioSourceStateListener(mSourceStateListener);
        verify(mAudioModeManager, never()).requestSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC,
                (AudioModeManager.OnEntertainmentActionListener) listener);
    }

    /**
     * Method to test test_releaseAudioOutput.
     */
    @Test
    public void test_releaseAudioOutput() {
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.WUW);
        verifyNoMoreInteractions(mAudioModeManager);
    }

    /**
     * Method to test test_setBinder_null.
     */
    @Test
    public void test_setBinder_null() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mHandler", mHandler);
        mAlexaAudioModeManager.setBinder(null);
        verify(mHandler).postDelayed(any(), anyLong());
    }

    /**
     * Method to test test_setBinder_handlerNull.
     */
    @Test
    public void test_setBinder_handlerNull() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mHandler", mHandler);
        Whitebox.setInternalState(mAlexaAudioModeManager, "mHandler",
                (Object) null);
        mAlexaAudioModeManager.setBinder(null);
        verify(mHandler, never()).postDelayed(any(), anyLong());
    }

    /**
     * Method to test test_setBinder.
     */
    @Test
    public void test_setBinder() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mHandler", mHandler);
        IBinder binder = mock(IBinder.class);
        mAlexaAudioModeManager.setBinder(binder);
        boolean sIsInitialized = Whitebox.getInternalState(mAlexaAudioModeManager,
                "mIsInitialized");
        assertTrue(sIsInitialized);
    }

    /**
     * Method to test test_init.
     */
    @Test
    public void test_init() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsInitialized",
                false);
        mAlexaAudioModeManager.init(any());
        PowerMockito.verifyStatic(ExtSrvManager.class, times(1));
        ExtSrvManager.getInstance();
    }

    /**
     * Method to test test_init_extSrvMgrNull.
     */
    @Test
    public void test_init_extSrvMgrNull() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsInitialized",
                false);
        when(ExtSrvManager.getInstance()).thenReturn(null);
        mAlexaAudioModeManager.init(any());
        PowerMockito.verifyStatic(ExtSrvManager.class, times(1));
        ExtSrvManager.getInstance();
    }

    /**
     * Method to test test_init_notInit.
     */
    @Test
    public void test_init_notInit() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mHandler", mHandler);
        Whitebox.setInternalState(mAlexaAudioModeManager,
                "mIsInitialized", false);
        IBinder iBinder = mock(IBinder.class);
        mAlexaAudioModeManager.setBinder(iBinder);
        mAlexaAudioModeManager.init(any());
        verify(mHandler).removeCallbacks(any());
    }

    /**
     * Method to test test_init_contextNull.
     */
    @Test
    public void test_init_contextNull() {
        Whitebox.setInternalState(mAlexaAudioModeManager,
                "mIsInitialized", false);
        mAlexaAudioModeManager.init(any());
        PowerMockito.verifyStatic(ExtSrvManager.class, times(1));
        ExtSrvManager.getInstance();
    }

    /**
     * Method to test test_isAlexaSourceActive.
     */
    @Test
    public void test_isAlexaSourceActive() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsAlexaSourceActive", false);
        boolean result = mAlexaAudioModeManager.isAlexaSourceActive();
        assertFalse(result);
    }

    /**
     * Method to test test_onEntertainmentActionListener.
     */
    @Test
    public void test_onEntertainmentActionListener() {
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                serviceManager);
        AudioModeManager.OnEntertainmentActionListener entertainmentActionListener
                = Whitebox.getInternalState(mAlexaAudioModeManager,
                "mOnEntertainmentActionListener");
        entertainmentActionListener.onRequestEntertainmentAction(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC,
                AlexaAdapterManager.ACTION_START, PowerMockito.mock(AudioModeManager.ReasonInfo.class));
        verify(mIAlexaAudioListener).onAudioFocusChange(AlexaAdapterManager.MEDIA,
                AlexaAdapterManager.ACTION_START, 0, 0);
    }

    /**
     * Method to test test_audioModeManagerBinderAction.
     */
    @Test
    public void test_audioModeManagerBinderAction() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mHandler",
                (Object) null);
        when(ExtSrvManager.getInstance()).thenReturn(null);
        Runnable runnable
                = Whitebox.getInternalState(mAlexaAudioModeManager,
                "mCheckAudioModeManagerBinderAction");
        runnable.run();
        verifyNoMoreInteractions(mHandler);
    }

    /**
     * Method to test test_AudioModeManagerBinderAction_esmNull.
     */
    @Test
    public void test_AudioModeManagerBinderAction_esmNull() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mHandler", mHandler);
        Runnable runnable
                = Whitebox.getInternalState(mAlexaAudioModeManager,
                "mCheckAudioModeManagerBinderAction");
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager.getService(Const.AUDIO_MODE_SERVICE))
                .thenReturn(iBinder);
        runnable.run();
        assertTrue(Whitebox.getInternalState(mAlexaAudioModeManager, "mIsInitialized"));
    }

    /**
     * Method to test test_registerAudioSourceStateListener_ammNull.
     */
    @Test
    public void test_registerAudioSourceStateListener_ammNull() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager",
                (Object) null);
        mAlexaAudioModeManager.registerAudioSourceStateListener();
        verify(mAudioModeManager, never()).registerOnAudioSourceStateListener(mSourceStateListener);
    }

    /**
     * Method to test test_sourceStateListener.
     */
    @Test
    public void test_sourceStateListener() {
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        list.add(mock(AudioModeManager.AudioSourceStateInfo.class));
        mSourceStateListener.onAudioSourceStateChanged(list);
        verifyNoMoreInteractions(mAudioModeManager);
    }

    /**
     * Method to test sourceStateListener_vrStart.
     */
    @Test
    public void test_sourceStateListener_vrStart() {
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo stateInfo = new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceId = AUDIOSOURCE_ID_INF_ALEXA_VR;
        stateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        list.add(null);
        list.add(stateInfo);
        mSourceStateListener.onAudioSourceStateChanged(list);
        int source = Whitebox.getInternalState(mAlexaAudioModeManager, "mAudioSourceId");
        assertEquals(stateInfo.audioSourceId, source);
    }

    /**
     * Method to test sourceStateListener_vrNaviStart.
     */
    @Test
    public void test_sourceStateListener_vrNaviStart() {
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo stateInfo = new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR;
        stateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        list.add(null);
        list.add(stateInfo);
        mSourceStateListener.onAudioSourceStateChanged(list);
        int source = Whitebox.getInternalState(mAlexaAudioModeManager, "mAudioSourceId");
        assertEquals(stateInfo.audioSourceId, source);
    }

    /**
     * Method to test sourceStateListener_vrCallStart.
     */
    @Test
    public void test_sourceStateListener_vrCallStart() {
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo stateInfo = new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL;
        stateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        list.add(null);
        list.add(stateInfo);
        mSourceStateListener.onAudioSourceStateChanged(list);
        int source = Whitebox.getInternalState(mAlexaAudioModeManager, "mAudioSourceId");
        assertEquals(stateInfo.audioSourceId, source);
    }

    /**
     * Method to test sourceStateListener_vrCallIncomingStart.
     */
    @Test
    public void test_sourceStateListener_vrCallIncomingStart() {
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo stateInfo = new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE;
        stateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        stateInfo.priorityType = AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT;
        list.add(null);
        list.add(stateInfo);
        mSourceStateListener.onAudioSourceStateChanged(list);
        int source = Whitebox.getInternalState(mAlexaAudioModeManager, "mAudioSourceId");
        assertEquals(stateInfo.audioSourceId, source);
    }

    /**
     * Method to test sourceStateListener_vrCallOutGoingStart.
     */
    @Test
    public void test_sourceStateListener_vrCallOutGoingStart() {
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo stateInfo = new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE;
        stateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        stateInfo.priorityType = AudioModeManager.PRIORITY_TYPE_HFP;
        list.add(null);
        list.add(stateInfo);
        mSourceStateListener.onAudioSourceStateChanged(list);
        int source = Whitebox.getInternalState(mAlexaAudioModeManager, "mAudioSourceId");
        assertEquals(stateInfo.audioSourceId, source);
    }

    /**
     * Method to test sourceStateListener_vrCallOutGoingStart_statePause.
     */
    @Test
    public void test_sourceStateListener_vrCallOutGoingStart_statePause() {
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo stateInfo = new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE;
        stateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PAUSE;
        stateInfo.priorityType = AudioModeManager.PRIORITY_TYPE_HFP;
        list.add(null);
        list.add(stateInfo);
        int source = Whitebox.getInternalState(mAlexaAudioModeManager, "mAudioSourceId");
        mSourceStateListener.onAudioSourceStateChanged(list);
        int newSource = Whitebox.getInternalState(mAlexaAudioModeManager, "mAudioSourceId");
        assertEquals(newSource, source);
    }

    /**
     * Method to test sourceStateListener_startCallEnd.
     */
    @Test
    public void test_sourceStateListener_startCallEnd() {
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsCallActive", true);
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo stateInfo = new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE;
        stateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        stateInfo.priorityType = AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT;
        list.add(null);
        list.add(stateInfo);
        mSourceStateListener.onAudioSourceStateChanged(list);
        boolean callActive = Whitebox.getInternalState(mAlexaAudioModeManager, "mIsCallActive");
        assertFalse(callActive);
    }

    /**
     * Method to test sourceStateListener_callAlreadyStarted.
     */
    @Test
    public void test_sourceStateListener_callAlreadyStarted() {
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsCallActive", true);
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo stateInfo = new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE;
        stateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        stateInfo.priorityType = AudioModeManager.PRIORITY_TYPE_HFP;
        list.add(null);
        list.add(stateInfo);
        mSourceStateListener.onAudioSourceStateChanged(list);
        boolean status = Whitebox.getInternalState(mAlexaAudioModeManager, "mIsCallActive");
        assertTrue(status);
    }

    /**
     * Method to test sourceStateListener_vrSourceCallListenerTest.
     */
    @Test
    public void test_sourceStateListener_vrSourceCallListenerTest() {
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsCallActive", true);
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo stateInfo = new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE;
        stateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        stateInfo.priorityType = AudioModeManager.PRIORITY_TYPE_HFP;
        stateInfo.audioSourceType = AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION;
        list.add(null);
        list.add(stateInfo);
        mSourceStateListener.onAudioSourceStateChanged(list);
        int newSource = Whitebox.getInternalState(mAlexaAudioModeManager, "mAudioSourceId");
        assertEquals(newSource, stateInfo.audioSourceId);
    }

    /**
     * Method to test test_onEntertainmentActionListener_wuw.
     */
    @Test
    public void test_onEntertainmentActionListener_wuw() {
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                serviceManager);
        AudioModeManager.OnEntertainmentActionListener entertainmentActionListener
                = Whitebox.getInternalState(mAlexaAudioModeManager,
                "mOnEntertainmentActionListener");
        entertainmentActionListener.onRequestEntertainmentAction(AUDIOSOURCE_ID_INF_ALEXA_VR,
                AlexaAdapterManager.ACTION_START, PowerMockito.mock(AudioModeManager.ReasonInfo.class));
        verify(mIAlexaAudioListener).onAudioFocusChange(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_START, 0, 0);
    }

    /**
     * Method to test test_onEntertainmentActionListener_voice.
     */
    @Test
    public void test_onEntertainmentActionListener_voice() {
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                serviceManager);
        AudioModeManager.OnEntertainmentActionListener entertainmentActionListener
                = Whitebox.getInternalState(mAlexaAudioModeManager,
                "mOnEntertainmentActionListener");
        entertainmentActionListener.onRequestEntertainmentAction(AUDIOSOURCE_ID_INF_ALEXA_VR,
                AlexaAdapterManager.ACTION_START, PowerMockito.mock(AudioModeManager.ReasonInfo.class));
        verify(mIAlexaAudioListener).onAudioFocusChange(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_START, 0, 0);
    }

    /**
     * Method to test test_onEntertainmentActionListener_call.
     */
    @Test
    public void test_onEntertainmentActionListener_call() {
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                serviceManager);
        AudioModeManager.OnEntertainmentActionListener entertainmentActionListener
                = Whitebox.getInternalState(mAlexaAudioModeManager,
                "mOnEntertainmentActionListener");
        entertainmentActionListener.onRequestEntertainmentAction(AUDIOSOURCE_ID_INF_ALEXA_VR,
                AlexaAdapterManager.ACTION_START, PowerMockito.mock(AudioModeManager.ReasonInfo.class));
        verify(mIAlexaAudioListener).onAudioFocusChange(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_START, 0, 0);
    }

    /**
     * Method to test test_onEntertainmentActionListener_listenerNull.
     */
    @Test
    public void test_onEntertainmentActionListener_listenerNull() {
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                serviceManager);
        AudioModeManager.OnEntertainmentActionListener entertainmentActionListener
                = Whitebox.getInternalState(mAlexaAudioModeManager,
                "mOnEntertainmentActionListener");
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAlexaAudioListener", (Object) null);
        entertainmentActionListener.onRequestEntertainmentAction(AUDIOSOURCE_ID_INF_ALEXA_VR,
                AlexaAdapterManager.ACTION_START, PowerMockito.mock(AudioModeManager.ReasonInfo.class));
        verify(mIAlexaAudioListener, never()).onAudioFocusChange(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_START, 0, 0);
    }

    /**
     * Method to test test_onEntertainmentActionListener_unknownSource.
     */
    @Test
    public void test_onEntertainmentActionListener_unknownSource() {
        AlexaAdapterServiceManager serviceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                serviceManager);
        AudioModeManager.OnEntertainmentActionListener entertainmentActionListener
                = Whitebox.getInternalState(mAlexaAudioModeManager,
                "mOnEntertainmentActionListener");
        entertainmentActionListener.onRequestEntertainmentAction(AlexaAdapterManager.CALL_INCOMING,
                AlexaAdapterManager.ACTION_START, PowerMockito.mock(AudioModeManager.ReasonInfo.class));
        verify(mIAlexaAudioListener, never()).onAudioFocusChange(AlexaAdapterManager.CALL_INCOMING,
                AlexaAdapterManager.ACTION_START, 0, 0);
    }

    /**
     * Method to test test_onEntertainmentActionListener_unknownSource.
     */
    @Test
    public void test_isAlexaVrActive_nonVrSource() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR);
        assertFalse(mAlexaAudioModeManager.isAlexaVrActive());
    }

    /**
     * Method to test test_onEntertainmentActionListener_unknownSource.
     */
    @Test
    public void test_isAlexaVrActive_alexaVrSource() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                AUDIOSOURCE_ID_INF_ALEXA_VR);
        assertTrue(mAlexaAudioModeManager.isAlexaVrActive());
    }

    /**
     * Method to test isTomTomVrActive_nonTomTomVrSource.
     */
    @Test
    public void test_isTomTomVrActive_nonTomTomVrSource() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI);
        assertFalse(mAlexaAudioModeManager.isTomTomVrActive());
    }

    /**
     * Method to test isTomTomVrActive_nonTomTomVrSource.
     */
    @Test
    public void test_isTomTomVrActive_tomTomVrSource() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR);
        assertTrue(mAlexaAudioModeManager.isTomTomVrActive());
    }

    /**
     * Method to test isIsWuWEnabled.
     */
    @Test
    public void test_isIsWuWEnabled() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsWuWEnabled",
                true);
        assertTrue(mAlexaAudioModeManager.isIsWuWEnabled());
    }

    /**
     * Method to test convertAudioSourceId_media.
     */
    @Test
    public void test_convertAudioSourceId_media() {
        int source = mAlexaAudioModeManager.convertAudioSourceId(AlexaAdapterManager.MEDIA);
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC, source);
    }

    /**
     * Method to test convertAudioSourceId_wuw.
     */
    @Test
    public void test_convertAudioSourceId_wuw() {
        int source = mAlexaAudioModeManager.convertAudioSourceId(AlexaAdapterManager.WUW);
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD, source);
    }

    /**
     * Method to test convertAudioSourceId_call.
     */
    @Test
    public void test_convertAudioSourceId_call() {
        int source = mAlexaAudioModeManager.convertAudioSourceId(AlexaAdapterManager.CALL);
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL, source);
    }

    /**
     * Method to test convertAudioSourceId callOutgoing.
     */
    @Test
    public void test_convertAudioSourceId_callOutgoing() {
        int source = mAlexaAudioModeManager.convertAudioSourceId(AlexaAdapterManager.CALL_OUTGOING);
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE, source);
    }

    /**
     * Method to test convertAudioSourceId callIncoming.
     */
    @Test
    public void test_convertAudioSourceId_callIncoming() {
        int source = mAlexaAudioModeManager.convertAudioSourceId(AlexaAdapterManager.CALL_INCOMING);
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE, source);
    }

    /**
     * Method to test convertAudioSourceId_vr.
     */
    @Test
    public void test_convertAudioSourceId_vr() {
        int source = mAlexaAudioModeManager.convertAudioSourceId(AlexaAdapterManager.VOICE);
        assertEquals(AUDIOSOURCE_ID_INF_ALEXA_VR, source);
    }

    /**
     * Method to test convertAudioSourceId_otherSource.
     */
    @Test
    public void test_convertAudioSourceId_otherSource() {
        int source = mAlexaAudioModeManager.convertAudioSourceId(-1);
        assertEquals(0, source);
    }

    /**
     * Method to test convertAppSourceId_media.
     */
    @Test
    public void test_convertAppSourceId_media() throws Exception {
        int source = Whitebox.invokeMethod(mAlexaAudioModeManager, "convertAppSourceId",
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC);
        assertEquals(AlexaAdapterManager.MEDIA, source);
    }

    /**
     * Method to test convertAppSourceId_wuw.
     */
    @Test
    public void test_convertAppSourceId_wuw() throws Exception {
        int source = Whitebox.invokeMethod(mAlexaAudioModeManager, "convertAppSourceId",
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        assertEquals(AlexaAdapterManager.WUW, source);
    }

    /**
     * Method to test convertAppSourceId_call.
     */
    @Test
    public void test_convertAppSourceId_call() throws Exception {
        int source = Whitebox.invokeMethod(mAlexaAudioModeManager, "convertAppSourceId",
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL);
        assertEquals(AlexaAdapterManager.CALL, source);
    }

    /**
     * Method to test convertAppSourceId call Incoming.
     */
    @Test
    public void test_convertAppSourceId_callIncoming() throws Exception {
        int source = Whitebox.invokeMethod(mAlexaAudioModeManager, "convertAppSourceId",
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE);
        assertEquals(AlexaAdapterManager.CALL_INCOMING, source);
    }

    /**
     * Method to test convertAppSourceId call Outgoing.
     */
    @Test
    public void test_convertAppSourceId_callOutgoing() throws Exception {
        int source = Whitebox.invokeMethod(mAlexaAudioModeManager, "convertAppSourceId",
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE);
        assertEquals(AlexaAdapterManager.CALL_OUTGOING, source);
    }

    /**
     * Method to test informationActionListener.
     */
    @Test
    public void test_informationActionListener() {
        AudioModeManager.ReasonInfo reasonInfo = mock(AudioModeManager.ReasonInfo.class);
        mInformationActionListener.onRequestInformationAction(0, 0, reasonInfo);
        verify(mIAlexaAudioListener).onRequestInformationAction(anyInt(), anyInt());
    }

    /**
     * Method to test muteStateListener.
     */
    @Test
    public void test_muteStateListener() {
        AudioModeManager.OnEntertainmentMuteStateListener muteStateListener
                = Whitebox.getInternalState(mAlexaAudioModeManager, "mMuteStateListener");
        muteStateListener.onEntertainmentMuteStateChanged(0);
        verify(mIAlexaAudioListener).onMuteStateChange(anyInt());
    }

    /**
     * Method to test muteStateListener_alexaAudioListener null.
     */
    @Test
    public void test_muteStateListener_alexaAudioListener() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAlexaAudioListener", (Object) null);
        AudioModeManager.OnEntertainmentMuteStateListener muteStateListener
                = Whitebox.getInternalState(mAlexaAudioModeManager, "mMuteStateListener");
        muteStateListener.onEntertainmentMuteStateChanged(0);
        verify(mIAlexaAudioListener, never()).onMuteStateChange(anyInt());
    }

    /**
     * Method to test requestAudioSource vr .
     */
    @Test
    public void test_requestAudioSource_vr() {
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                alexaVr);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.VOICE);
        verify(mAlexaAudioMicManager).requestMic(AUDIOSOURCE_ID_INF_ALEXA_VR);
    }

    /**
     * Method to test requestAudioSource call .
     */
    @Test
    public void test_requestAudioSource_call() {
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                alexaVr);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.CALL);
        verify(mAlexaAudioMicManager).requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL);
    }

    /**
     * Method to test requestAudioSource call same source.
     */
    @Test
    public void test_requestAudioSource_callSameSource() {
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                alexaVr);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.CALL);
        verify(mAlexaAudioMicManager, never()).requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL);
    }

    /**
     * Method to test requestAudioSource call incoming ring tone.
     */
    @Test
    public void test_requestAudioSource_callIncomingRingTone() {
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                alexaVr);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.CALL_INCOMING);
        verify(mAudioModeManager).startInterrupt(anyInt(), any());
    }

    /**
     * Method to test requestAudioSource_callIncomingRingTone_ammNull.
     */
    @Test
    public void test_requestAudioSource_callIncomingRingTone_ammNull() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", (Object) null);
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                alexaVr);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.CALL_INCOMING);
        verify(mAudioModeManager, never()).startInterrupt(anyInt(), any());
    }

    /**
     * Method to test startInterrupt_callIncomingRingTone_ammNull.
     */
    @Test
    public void test_startInterrupt_callIncomingRingTone_ammNull() throws Exception {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", (Object) null);
        Whitebox.invokeMethod(mAlexaAudioModeManager, "startInterrupt",
                AlexaAdapterManager.ACTION_START);
        verify(mAudioModeManager, never()).startInterrupt(anyInt(), any());
    }

    /**
     * Method to test requestAudioSource_callOutgoingRingTone.
     */
    @Test
    public void test_requestAudioSource_callOutgoingRingTone() {
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                alexaVr);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.CALL_OUTGOING);
        verify(mAudioModeManager).startInterrupt(anyInt(), any());
    }

    /**
     * Method to test requestAudioSource_mediaSourceActive.
     */
    @Test
    public void test_requestAudioSource_mediaSourceActive() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsAlexaSourceActive",
                true);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.MEDIA);
        verify(mAudioModeManager, never()).startInterrupt(anyInt(), any());
    }

    /**
     * Method to test requestAudioSource wuw.
     */
    @Test
    public void test_requestAudioSource_wuw() {
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                alexaVr);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.WUW);
        verify(mAlexaAudioMicManager, never()).requestMic(anyInt());
    }

    /**
     * Method to test convertAppSourceId_vr.
     */
    @Test
    public void test_convertAppSourceId_vr() throws Exception {
        int source = Whitebox.invokeMethod(mAlexaAudioModeManager, "convertAppSourceId",
                AUDIOSOURCE_ID_INF_ALEXA_VR);
        assertEquals(AlexaAdapterManager.VOICE, source);
    }

    /**
     * Method to test convertAppSourceId_otherSource.
     */
    @Test
    public void test_convertAppSourceId_otherSource() throws Exception {
        int source = Whitebox.invokeMethod(mAlexaAudioModeManager, "convertAppSourceId",
                -1);
        assertEquals(-1, source);
    }

    /**
     * Method to test registerOnMuteStateListener.
     */
    @Test
    public void test_registerOnMuteStateListener() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager",
                mAudioModeManager);
        mAlexaAudioModeManager.registerOnMuteStateListener();
        verify(mAudioModeManager).registerOnEntertainmentMuteStateChangeListener(any());
    }

    /**
     * Method to test registerOnMuteStateListener_nullAudioModeManager.
     */
    @Test
    public void test_registerOnMuteStateListener_nullAudioModeManager() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", (Object) null);
        mAlexaAudioModeManager.registerOnMuteStateListener();
        verify(mAudioModeManager, never()).requestEntertainmentMuteState(any());
    }

    /**
     * Method to test unRegisterCallbacks_nullAudioModeManager.
     */
    @Test
    public void test_unRegisterCallbacks_nullAudioModeManager() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", (Object) null);
        mAlexaAudioModeManager.unRegisterCallbacks();
        verify(mAudioModeManager, never()).unregisterOnEntertainmentMuteStateChangeListener(any());
    }

    /**
     * Method to test unRegisterCallbacks_audioModeManagerNonNull.
     */
    @Test
    public void test_unRegisterCallbacks_audioModeManagerNonNull() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        mAlexaAudioModeManager.unRegisterCallbacks();
        verify(mAudioModeManager).unregisterOnEntertainmentMuteStateChangeListener(any());
    }

    /**
     * Method to test updateAlexaSourceStatus_sourceStart.
     */
    @Test
    public void test_updateAlexaSourceStatus_sourceStart() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        mAlexaAudioModeManager.updateAlexaSourceStatus(AlexaAdapterManager.ACTION_START);
        assertTrue(mAlexaAudioModeManager.isAlexaSourceActive());
    }

    /**
     * Method to test updateAlexaSourceStatus_sourceStop.
     */
    @Test
    public void test_updateAlexaSourceStatus_sourceStop() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        mAlexaAudioModeManager.updateAlexaSourceStatus(AlexaAdapterManager.ACTION_STOP);
        assertFalse(mAlexaAudioModeManager.isAlexaSourceActive());
    }

    /**
     * Method to test updateAlexaSourceStatus_sourceWait.
     */
    @Test
    public void test_updateAlexaSourceStatus_sourceWait() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        boolean sourceStatus = Whitebox.getInternalState(mAlexaAudioModeManager, "mIsAlexaSourceActive");
        mAlexaAudioModeManager.updateAlexaSourceStatus(AlexaAdapterManager.ACTION_WAIT);
        assertEquals(sourceStatus, mAlexaAudioModeManager.isAlexaSourceActive());
    }

    /**
     * Method to test releaseAudioOutput_wuwEnabled.
     */
    @Test
    public void test_releaseAudioOutput_wuwEnabled() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsWuWEnabled", true);
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.WUW);
        ArgumentCaptor<Integer> sourceIdCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(mAlexaAudioMicManager, never()).releaseMic(sourceIdCaptor.capture());
        assertFalse(Whitebox.getInternalState(mAlexaAudioModeManager, "mIsWuWEnabled"));
    }

    /**
     * Method to test releaseAudioOutput_wuwDisabled.
     */
    @Test
    public void test_releaseAudioOutput_wuwDisabled() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsWuWEnabled", false);
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.WUW);
        verify(mAudioModeManager, never()).stopInterrupt(anyInt(), any());
        assertFalse(Whitebox.getInternalState(mAlexaAudioModeManager, "mIsWuWEnabled"));
    }

    /**
     * Method to test releaseAudioOutput_wuwDisabled.
     */
    @Test
    public void test_releaseAudioOutput_wuwFalse() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsWuWEnabled", true);
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        assertTrue(Whitebox.getInternalState(mAlexaAudioModeManager, "mIsWuWEnabled"));
    }

    /**
     * Method to test releaseAudioOutput_ammNull.
     */
    @Test
    public void test_releaseAudioOutput_ammNull() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", (Object) null);
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        verify(mAudioModeManager, never()).stopInterrupt(anyInt(), any());
    }

    /**
     * Method to test releaseAudioOutput_vrSource.
     */
    @Test
    public void test_releaseAudioOutput_vrSource() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                AUDIOSOURCE_ID_INF_ALEXA_VR);
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        ArgumentCaptor<Integer> sourceIdCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<AudioModeManager.OnInformationActionListener> listenerArgumentCaptor
                = ArgumentCaptor.forClass(AudioModeManager.OnInformationActionListener.class);
        verify(mAudioModeManager).stopInterrupt(sourceIdCaptor.capture(), listenerArgumentCaptor.capture());
        assertEquals(AUDIOSOURCE_ID_INF_ALEXA_VR,
                (int) sourceIdCaptor.getValue());
    }

    /**
     * Method to test startWuwProcessing.
     */
    @Test
    public void test_startWuwProcessing() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        mAlexaAudioModeManager.startWuwProcessing();
        int sourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD;
        verify(mAlexaAudioMicManager).setTransientState(sourceId);
        verify(mAlexaAudioMicManager).requestMic(sourceId);
    }

    /**
     * Method to test isAlexaSessionActive.
     */
    @Test
    public void test_isAlexaSessionActive() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
        boolean result = mAlexaAudioModeManager.isAlexaVrActive();
        assertFalse(result);
    }

    /**
     * Method to test abandonAudioSource incoming call.
     */
    @Test
    public void test_abandonAudioSource_incomingCall() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                audioSourceId);
        AudioModeManager.OnInformationActionListener onInformationActionListener
                = Whitebox.getInternalState(mAlexaAudioModeManager, "mOnInformationActionListener");
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.CALL_INCOMING);
        verify(mAudioModeManager).stopInterrupt(audioSourceId, onInformationActionListener);
    }

    /**
     * Method to test abandonAudioSource incoming call music active.
     */
    @Test
    public void test_abandonAudioSource_callMusicActive() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                audioSourceId);
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.CALL);
        verify(mAudioModeManager).stopInterrupt(anyInt(), any());
    }

    /**
     * Method to test abandonAudioSource outgoing call.
     */
    @Test
    public void test_abandonAudioSource_outgoingCall() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                audioSourceId);
        AudioModeManager.OnInformationActionListener onInformationActionListener
                = Whitebox.getInternalState(mAlexaAudioModeManager, "mOnInformationActionListener");
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.CALL_OUTGOING);
        verify(mAudioModeManager).stopInterrupt(audioSourceId, onInformationActionListener);
    }

    /**
     * Method to test abandonAudioSource_outgoingCallDifferentSource.
     */
    @Test
    public void test_abandonAudioSource_outgoingCallDifferentSource() {
        int audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                audioSourceId);
        AudioModeManager.OnInformationActionListener onInformationActionListener
                = Whitebox.getInternalState(mAlexaAudioModeManager, "mOnInformationActionListener");
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.CALL_OUTGOING);
        verify(mAudioModeManager, never()).stopInterrupt(audioSourceId, onInformationActionListener);
    }

    /**
     * Method to test abandonAudioSource exception.
     */
    @Test
    public void test_abandonAudioSource_exception() {
        int audioSourceId = AUDIOSOURCE_ID_INF_ALEXA_VR;
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                audioSourceId);
        AudioModeManager.OnInformationActionListener onInformationActionListener
                = Whitebox.getInternalState(mAlexaAudioModeManager, "mOnInformationActionListener");
        doThrow(IllegalStateException.class).when(mAudioModeManager).stopInterrupt(audioSourceId, onInformationActionListener);
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.VOICE);
    }

    /**
     * Method to test call is active or not.
     */
    @Test
    public void test_isCallActive() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsCallActive", true);
        assertTrue(mAlexaAudioModeManager.isCallActive());
    }

    /**
     * Method to test call is active or not.
     */
    @Test
    public void test_micListener() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsCallActive", true);
        AlexaAudioMicManager.IMicEventListener listener = (permissionStatus, audioSourceId) -> {

        };
        listener.onMicEvent(0);
        assertTrue(mAlexaAudioModeManager.isCallActive());
    }

    /**
     * Method to test sourceStateListener voice Call Start.
     */
    @Test
    public void test_sourceStateListener_voiceCallStart() {
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo stateInfo = new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC;
        stateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PAUSE;
        stateInfo.priorityType = AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT;
        AudioModeManager.AudioSourceStateInfo stateCallInfo = new AudioModeManager.AudioSourceStateInfo();
        stateCallInfo.priorityType = AudioModeManager.PRIORITY_TYPE_HFP;
        stateCallInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        stateCallInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL;
        stateCallInfo.audioSourceType = AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION;
        list.add(stateInfo);
        list.add(stateCallInfo);
        mSourceStateListener.onAudioSourceStateChanged(list);
        assertTrue(mAlexaAudioModeManager.isCallActive());
    }

    /**
     * Method to test sourceStateListener voice Call End.
     */
    @Test
    public void test_sourceStateListener_voiceCallEnd() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsCallActive", false);
        mSourceStateListener = Whitebox.getInternalState(mAlexaAudioModeManager, "mSourceStateListener");
        List<AudioModeManager.AudioSourceStateInfo> list = new ArrayList<>();
        AudioModeManager.AudioSourceStateInfo stateInfo = new AudioModeManager.AudioSourceStateInfo();
        stateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC;
        stateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
        stateInfo.priorityType = AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT;
        list.add(stateInfo);
        mSourceStateListener.onAudioSourceStateChanged(list);
        assertFalse(mAlexaAudioModeManager.isCallActive());
    }

    /**
     * Method to test test_releaseAudioOutput.
     */
    @Test
    public void test_releaseAudioOutput_voice() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId", AUDIOSOURCE_ID_INF_ALEXA_VR);
        when(serviceManager.getMicSource()).thenReturn(AlexaAdapterManager.VOICE);
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        verify(mAudioModeManager).stopInterrupt(AUDIOSOURCE_ID_INF_ALEXA_VR, mInformationActionListener);
        verify(mAlexaAudioMicManager).releaseMic(AUDIOSOURCE_ID_INF_ALEXA_VR);
        verify(mAlexaAudioMicManager, never()).requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
    }

    /**
     * Method to test test_releaseAudioOutput voice vr audio source.
     */
    @Test
    public void test_releaseAudioOutput_voiceAudioSourceTomTomVr() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioSourceId",
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR);
        when(serviceManager.getMicSource()).thenReturn(AlexaAdapterManager.WUW);
        mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        verify(mAudioModeManager).stopInterrupt(AUDIOSOURCE_ID_INF_ALEXA_VR, mInformationActionListener);
        verify(mAlexaAudioMicManager, never()).releaseMic(anyInt());
        verify(mAlexaAudioMicManager, never())
                .requestMic(anyInt());
    }

    /**
     * Method to test test_requestAudioSource in requestForceSourceChangeStart.
     */
    @Test
    public void test_requestAudioSourceForceChange() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsSwitchAtStartUp", true);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.MEDIA);
        verify(mAudioModeManager).requestForceSourceChangeStart(anyInt(), any());
    }

    /**
     * Method to test test_requestAudioSource.
     */
    @Test
    public void test_requestAudioSource() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsSwitchAtStartUp", false);
        mAlexaAudioModeManager.requestAudioSource(AlexaAdapterManager.MEDIA);
        verify(mAudioModeManager).requestSourceChangeStart(anyInt(), any());
    }

    /**
     * Method test resetWuwState.
     */
    @Test
    public void test_resetWuwState() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsWuWEnabled", true);
        mAlexaAudioModeManager.resetWuwState();
        assertFalse(mAlexaAudioModeManager.isIsWuWEnabled());
    }

    /**
     * Method test switchSourceOnStartup.
     */
    @Test
    public void test_switchSourceOnStartup() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        doAnswer(invocation -> {
            AudioModeManager.Callback<Integer> callback = invocation.getArgument(0);
            callback.onResponse(mock(Throwable.class), AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC);
            return null;
        }).when(mAudioModeManager).requestLastAudio(any());
        mAlexaAudioModeManager.switchSourceOnStartup();
        verify(serviceManager).play();
    }

    /**
     * Method test switchSourceOnStartup source fm.
     */
    @Test
    public void test_switchSourceOnStartup_sourceFm() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", mAudioModeManager);
        doAnswer(invocation -> {
            AudioModeManager.Callback<Integer> callback = invocation.getArgument(0);
            callback.onResponse(mock(Throwable.class), AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM);
            return null;
        }).when(mAudioModeManager).requestLastAudio(any());
        mAlexaAudioModeManager.switchSourceOnStartup();
        verify(serviceManager, never()).play();
    }

    /**
     * Method test switchSourceOnStartup mode manager null.
     */
    @Test
    public void test_switchSourceOnStartup_audioModeManagerNull() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mAudioModeManager", (Object) null);
        mAlexaAudioModeManager.switchSourceOnStartup();
        verify(mAudioModeManager, never()).requestLastAudio(any());
        verify(serviceManager, never()).play();
    }

    /**
     * Method to test release audio output mic source
     */
    @Test
    public void test_releaseAudioOutput_micSource() {
        when(serviceManager.getMicSource())
                .thenReturn(AlexaAdapterManager.VOICE);
        mAlexaAudioModeManager.releaseAudioOutput(AlexaAdapterManager.VOICE);
        verify(mAlexaAudioMicManager).releaseMic(anyInt());
        verify(mAudioModeManager).stopInterrupt(anyInt(), any());
    }

    /**
     * Method executed after the test case.
     */
    @After
    public void after() {
        Whitebox.setInternalState(mAlexaAudioModeManager, "mIsAlexaSourceActive", false);
        sAudioModeManager = null;
        mSourceStateListener = null;
        mHandler = null;
        mCheckAudioModeManagerBinderAction = null;
        mContext = null;
        mAudioManager = null;
        mAudioModeManager = null;
        mAlexaAudioModeManager = null;
        mAlexaAudioMicManager = null;
        mIAlexaAudioListener = null;
        mInformationActionListener = null;
    }
}

