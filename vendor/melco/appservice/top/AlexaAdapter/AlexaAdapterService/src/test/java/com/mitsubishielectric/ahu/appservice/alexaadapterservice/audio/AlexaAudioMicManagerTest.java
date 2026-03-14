/**
 * @file        AlexaAudioMicManagerTest.java
 * Class used to test audio mic manager.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio;

import android.os.Handler;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.*;

/**
 * Class used to test audio mic manager.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, LogdogCyclicData.class, ExtSrvManager.class,
        AlexaAudioMicManager.class, AudioMicManager.class})
public class AlexaAudioMicManagerTest {

    /**
     * Variable to store the object of Handler.
     */
    @Mock
    private Handler mMicHandler;

    /**
     * Variable to store the object of Runnable.
     */
    private Runnable mCheckAudioMicBinderAction;

    /**
     * Variable to store the object of AlexaAdapterLog.
     */
    private AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the object of AudioMicManager.
     */
    @Mock
    public AudioMicManager mAudioMicManager;

    /**
     * Variable to store the object of AlexaAudioMicManager.
     */
    private AlexaAudioMicManager mAlexaAudioMicManager;

    /**
     * Method to setup test app.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(AudioMicManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        mLogUtility = PowerMockito.mock(AlexaAdapterLog.class);
        mAlexaAudioMicManager = AlexaAudioMicManager.getInstance();
        Whitebox.setInternalState(mAlexaAudioMicManager,
                "mLogUtility", mLogUtility);
        Whitebox.setInternalState(mAlexaAudioMicManager,
                "mAudioMicManager", mAudioMicManager);
        Whitebox.setInternalState(mAlexaAudioMicManager,
                "mMicHandler", mMicHandler);
        mCheckAudioMicBinderAction = Whitebox.getInternalState(mAlexaAudioMicManager,
                "mCheckAudioMicBinderAction");
        PowerMockito.when(AlexaAdapterLog.getLogInstance())
                .thenReturn(mLogUtility);
    }

    /**
     * Method to test setBinder binderNull.
     */
    @Test
    public void testSetBinder_binderNull() {
        mAlexaAudioMicManager.setBinder(null);
        verifyNoMoreInteractions(mAudioMicManager);
        verify(mMicHandler).postDelayed(mCheckAudioMicBinderAction,
                Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
    }

    /**
     * Method to test setBinder binderNullHandler.
     */
    @Test
    public void testSetBinder_binderNullHandler() {
        Whitebox.setInternalState(mAlexaAudioMicManager, "mMicHandler", (Object) null);
        mAlexaAudioMicManager.setBinder(null);
        verifyNoMoreInteractions(mAudioMicManager);
        verify(mMicHandler, never()).postDelayed(mCheckAudioMicBinderAction,
                Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
    }

    /**
     * Method to test setBinder binderNotNull.
     */
    @Test
    public void testSetBinder_binderNotNull() {
        IBinder manager = mock(IBinder.class);
        mAlexaAudioMicManager.setBinder(manager);
        verifyNoMoreInteractions(mAudioMicManager);
        verify(mMicHandler).removeCallbacks(any());
    }

    /**
     * Method to test releaseMic.
     */
    @Test
    public void test_releaseMic() {
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        AudioMicManager.OnMicEventListener onMicEventListener
                = Whitebox.getInternalState(mAlexaAudioMicManager, "mOnMicEventListener");
        mAlexaAudioMicManager.releaseMic(alexaVr);
        verify(mAudioMicManager).releaseMic(anyInt(), any());
        doThrow(IllegalStateException.class).when(mAudioMicManager).releaseMic(alexaVr, onMicEventListener);
        mAlexaAudioMicManager.releaseMic(alexaVr);
    }

    /**
     * Method to test releaseMic_micMgrNull.
     */
    @Test
    public void test_releaseMic_micMgrNull() {
        Whitebox.setInternalState(mAlexaAudioMicManager, "mAudioMicManager",
                (Object) null);
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        mAlexaAudioMicManager.releaseMic(alexaVr);
        verify(mAudioMicManager, never()).releaseMic(anyInt(), any());
    }

    /**
     * Method to test requestMic.
     */
    @Test
    public void test_requestMic() {
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        mAlexaAudioMicManager.requestMic(alexaVr);
        verify(mAudioMicManager).requestMic(anyInt(), any());
    }

    /**
     * Method to test requestMic_micMgrNull.
     */
    @Test
    public void test_requestMic_micMgrNull() {
        Whitebox.setInternalState(mAlexaAudioMicManager, "mAudioMicManager",
                (Object) null);
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        mAlexaAudioMicManager.requestMic(alexaVr);
        verify(mAudioMicManager, never()).requestMic(anyInt(), any());
    }

    /**
     * Method to test setTransientState.
     */
    @Test
    public void test_setTransientState() {
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        mAlexaAudioMicManager.setTransientState(alexaVr);
        verify(mAudioMicManager).setTransient(anyInt(), anyBoolean());
    }

    /**
     * Method to test setTransientState_micMgrNull.
     */
    @Test
    public void test_setTransientState_micMgrNull() {
        Whitebox.setInternalState(mAlexaAudioMicManager, "mAudioMicManager",
                (Object) null);
        int alexaVr = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        mAlexaAudioMicManager.setTransientState(alexaVr);
        verify(mAudioMicManager, never()).setTransient(anyInt(), anyBoolean());
    }

    /**
     * Method to test checkSignalProcessBinderAction.
     */
    @Test
    public void test_checkSignalProcessBinderAction() {
        mCheckAudioMicBinderAction = Whitebox.getInternalState(mAlexaAudioMicManager,
                "mCheckAudioMicBinderAction");
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(extSrvManager);
        mCheckAudioMicBinderAction.run();
        verify(extSrvManager).getService(Const.AUDIO_MIC_SERVICE);
    }

    /**
     * Method to test checkSignalProcessBinderAction_esmNull.
     */
    @Test
    public void test_checkSignalProcessBinderAction_esmNull() {
        mCheckAudioMicBinderAction = Whitebox.getInternalState(mAlexaAudioMicManager,
                "mCheckAudioMicBinderAction");
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(null);
        mCheckAudioMicBinderAction.run();
        verify(extSrvManager, never()).getService(Const.AUDIO_MIC_SERVICE);
    }

    /**
     * Method to test init.
     */
    @Test
    public void test_init() {
        Whitebox.setInternalState(mAlexaAudioMicManager, "mIsInitialized",
                false);
        AlexaAudioMicManager.IMicEventListener micEventListener
                = mock(AlexaAudioMicManager.IMicEventListener.class);
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(extSrvManager);
        mAlexaAudioMicManager.init(micEventListener);
        verify(extSrvManager).getService(Const.AUDIO_MIC_SERVICE);
    }

    /**
     * Method to test init_extNull.
     */
    @Test
    public void test_init_extNull() {
        Whitebox.setInternalState(mAlexaAudioMicManager, "mIsInitialized",
                false);
        AlexaAudioMicManager.IMicEventListener micEventListener
                = mock(AlexaAudioMicManager.IMicEventListener.class);
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(null);
        mAlexaAudioMicManager.init(micEventListener);
        verify(extSrvManager, never()).getService(Const.AUDIO_MIC_SERVICE);
    }

    /**
     * Method to test init_serviceInitialized.
     */
    @Test
    public void test_init_serviceInitialized() {
        Whitebox.setInternalState(mAlexaAudioMicManager, "mIsInitialized",
                true);
        AlexaAudioMicManager.IMicEventListener micEventListener
                = mock(AlexaAudioMicManager.IMicEventListener.class);
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(extSrvManager);
        mAlexaAudioMicManager.init(micEventListener);
        verify(extSrvManager, never()).getService(Const.AUDIO_MIC_SERVICE);
    }

    /**
     * Method to test init_micPermission.
     */
    @Test
    public void test_init_micPermission() throws Exception {
        Whitebox.setInternalState(mAlexaAudioMicManager, "mIsInitialized",
                false);
        AlexaAudioMicManager.IMicEventListener micEventListener
                = mock(AlexaAudioMicManager.IMicEventListener.class);
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(extSrvManager);
        mAlexaAudioMicManager.init(micEventListener);
        Object listener = Whitebox.getInternalState(mAlexaAudioMicManager, "mOnMicEventListener");
        Whitebox.invokeMethod(listener, "onMicEvent", AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
        Whitebox.invokeMethod(listener, "onMicEvent", AudioMicManager.EVENT_GRANTED);
        verify(micEventListener).onMicEvent(AudioMicManager.EVENT_GRANTED);
        verify(micEventListener).onMicEvent(AudioMicManager.EVENT_GRANTED,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR);
    }
}