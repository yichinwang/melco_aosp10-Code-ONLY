/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.eq;
import static org.mockito.Matchers.isA;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.media.AudioSystem;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioMicDispatcher;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioMicService;
import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Arrays;


@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioMicManager.class, IAudioMicService.Stub.class,
        IAudioMicDispatcher.Stub.class, IAudioMicDispatcher.class, DLog.class})
public class AudioMicManagerTest {
    private static final int TEST_SOURCE_ID = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL;
    private IAudioMicDispatcher mAudioMicDispatcher;
    private AudioMicManager mInstance;

    @Mock
    private IAudioMicService iAudioMicServiceMock;

    @Mock
    private AudioMicManager.OnMicEventListener mListenerMock;

    @Mock
    private DLog mLogMock;

    @Before
    public void init() {
        IBinder iBinderMock = mock(IBinder.class);
        //Stub the asInterface with mocked iBinder to return our mocked service
        mockStatic(IAudioMicService.Stub.class);
        when(IAudioMicService.Stub.asInterface(iBinderMock)).thenReturn(iAudioMicServiceMock);
        //Note: the powerMock call the real setBinder, and next return the stubbed
        // iAudioMicServiceMock
        AudioMicManager.setBinder(iBinderMock);
        mInstance = AudioMicManager.getInstance();
        mAudioMicDispatcher = Whitebox
                .getInternalState(mInstance, TestConstants.AUDIO_MIC_DISPATCHER);
        AudioSystem.reset();
        Whitebox.setInternalState(mInstance, TestConstants.M_DLOG, mLogMock);

    }

    @Test
    public void MRL_369_UT_001_test_requestMicServiceMethodCall() throws RemoteException {
        //Calling requestMic, which should call the stubbed realization of AudioMicService
        mInstance.requestMic(TEST_SOURCE_ID, mListenerMock);
        //Verify that stubbed realisation was called
        verify(iAudioMicServiceMock).requestMic(
                eq(TEST_SOURCE_ID), isA(IAudioMicDispatcher.class), anyInt());
    }

    @Test
    public void MRL_369_UT_002_test_releaseMicServiceMethodCall() throws RemoteException {
        mInstance.requestMic(TEST_SOURCE_ID, mListenerMock);
        mInstance.releaseMic(TEST_SOURCE_ID, mListenerMock);
        verify(iAudioMicServiceMock).releaseMic(
                eq(TEST_SOURCE_ID), isA(IAudioMicDispatcher.class), anyInt());
    }

    @Test(expected = IllegalStateException.class)
    public void MRL_369_UT_003_test_releaseMicIllegalStateExceptionCall() {
        //Try to release not requested Mic
        mInstance.releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL, mListenerMock);
    }

    @Test
    public void MRL_2547_UT_001_test_getInstance() {
        AudioMicManager.setBinder(new Binder());
        AudioMicManager newInstance1 = AudioMicManager.getInstance();
        assertNotNull(newInstance1);
        AudioMicManager newInstance2 = AudioMicManager.getInstance();
        assertNotNull(newInstance2);
        assertEquals(newInstance1, newInstance2);
    }

    @Test(expected = IllegalStateException.class)
    public void MRL_2547_UT_002_test_ConstructorBinderNull() {
        AudioMicManager.setBinder(null);
        AudioMicManager.getInstance();
    }

    private void testDispatchAudioMicChange(final int EVENT) throws Exception {
        mInstance.requestMic(TEST_SOURCE_ID, mListenerMock);
        assertNotNull(mListenerMock);
        String listenerString = Whitebox.invokeMethod(mInstance, TestConstants.MAKE_LISTENER_STRING,
                TEST_SOURCE_ID,  mListenerMock);
        int id = Whitebox.invokeMethod(
                mInstance, TestConstants.GET_ID_FOR_AUDIO_MIC_LISTENER, listenerString);
        mAudioMicDispatcher.dispatchAudioMicChange(EVENT, id, TEST_SOURCE_ID);
        verify(mListenerMock).onMicEvent(EVENT, TEST_SOURCE_ID);
    }

    @Test
    public void MRL_2547_UT_003_test_dispatchAudioMicChangeError() throws Exception {
        testDispatchAudioMicChange(AudioMicManager.EVENT_ERROR);
    }

    @Test
    public void MRL_2547_UT_004_test_dispatchAudioMicChangeNotGranted() throws Exception {
        testDispatchAudioMicChange(AudioMicManager.EVENT_NOT_GRANTED);
    }

    @Test
    public void MRL_2547_UT_005_test_dispatchAudioMicChangeGranted() throws Exception {
        testDispatchAudioMicChange(AudioMicManager.EVENT_GRANTED);
    }

    @Test
    public void MRL_2547_UT_006_test_dispatchAudioMicChangeRuntimeException() throws Exception {
        doThrow(new NullPointerException("Test msg")).when(mListenerMock).onMicEvent(anyInt());

        mInstance.requestMic(TEST_SOURCE_ID, mListenerMock);
        String listenerString = Whitebox.invokeMethod(mInstance, TestConstants.MAKE_LISTENER_STRING,
                TEST_SOURCE_ID,  mListenerMock);
        int id = Whitebox.invokeMethod(
                mInstance, TestConstants.GET_ID_FOR_AUDIO_MIC_LISTENER, listenerString);
        mAudioMicDispatcher.dispatchAudioMicChange(AudioMicManager.EVENT_GRANTED, id,
                TEST_SOURCE_ID);
        verify(iAudioMicServiceMock).requestMic(
                eq(TEST_SOURCE_ID), isA(IAudioMicDispatcher.class), anyInt());
        verify(mListenerMock).onMicEvent(AudioMicManager.EVENT_GRANTED, TEST_SOURCE_ID);
    }

    @Test(expected = Test.None.class /* no exception expected */)
    public void MRL_2547_UT_006_test_dispatchAudioMicChangeUnknownRequest() throws Exception {
        final int EVENT = AudioMicManager.EVENT_GRANTED;
        // Request with this id was not registered
        final int ID = 0;
        mAudioMicDispatcher.dispatchAudioMicChange(EVENT, ID, -1);
        verify(mListenerMock, never()).onMicEvent(EVENT);
    }

    @Test(expected = Test.None.class /* no exception expected */)
    public void MRL_2547_UT_008_test_requestMicException() throws RemoteException {
        doThrow(new RemoteException()).when(iAudioMicServiceMock).requestMic(
                eq(TEST_SOURCE_ID), eq(mAudioMicDispatcher), anyInt());
        mInstance.requestMic(TEST_SOURCE_ID, mListenerMock);
        verify(iAudioMicServiceMock).
                requestMic(eq(TEST_SOURCE_ID), eq(mAudioMicDispatcher), anyInt());
    }

    @Test(expected = Test.None.class /* no exception expected */)
    public void MRL_2547_UT_009_test_requestMicException() throws RemoteException {
        mInstance.requestMic(TEST_SOURCE_ID, mListenerMock);
        doThrow(new RemoteException()).when(iAudioMicServiceMock).releaseMic(
                eq(TEST_SOURCE_ID), eq(mAudioMicDispatcher), anyInt());
        mInstance.releaseMic(TEST_SOURCE_ID, mListenerMock);
        verify(iAudioMicServiceMock).
                releaseMic(eq(TEST_SOURCE_ID), eq(mAudioMicDispatcher), anyInt());
    }

    @Test
    public void MRL_2547_UT_010_test_inputStreamCheck() throws InterruptedException {
        assertFalse(mInstance.inputStreamCheck());
    }

    @Test
    public void MRL_2547_UT_011_test_inputStreamCheck() throws InterruptedException {
        AudioSystem.setParameters("AUDIO_SIGNAL_PROCESSING_MIC_OPEN=true");
        assertTrue(mInstance.inputStreamCheck());
    }

    @Test
    public void HAC_109_UT_001_test_setTransient() throws RemoteException {
        mInstance.setTransient(TEST_SOURCE_ID, true);
        verify(iAudioMicServiceMock).
                setTransient(eq(TEST_SOURCE_ID), eq(true));
    }

    @Test
    public void HAC_109_UT_002_test_setTransientRemoteException() throws RemoteException {
        doThrow(new RemoteException()).when(iAudioMicServiceMock).setTransient(
                eq(TEST_SOURCE_ID), eq(true));
        mInstance.setTransient(TEST_SOURCE_ID, true);
        verify(iAudioMicServiceMock).
                setTransient(eq(TEST_SOURCE_ID), eq(true));
    }

    @Test
    public void HAC_109_UT_003_testReleasePermanentDispatchAudioMic() throws Exception {
        mInstance.requestMic(TEST_SOURCE_ID, mListenerMock);
        assertNotNull(mListenerMock);
        String listenerString = Whitebox.invokeMethod(mInstance, TestConstants.MAKE_LISTENER_STRING,
                TEST_SOURCE_ID,  mListenerMock);
        int id = Whitebox.invokeMethod(
                mInstance, TestConstants.GET_ID_FOR_AUDIO_MIC_LISTENER, listenerString);
        mAudioMicDispatcher.dispatchReleaseMic(true, id);
        verify(mLogMock).d(eq(DLog.LOG_ID_AUDIOMICMANAGER_17006));
    }

    @Test
    public void HAC_109_UT_004_testReleaseTransientDispatchAudioMic() throws Exception {
        mInstance.requestMic(TEST_SOURCE_ID, mListenerMock);
        assertNotNull(mListenerMock);
        String listenerString = Whitebox.invokeMethod(mInstance, TestConstants.MAKE_LISTENER_STRING,
                TEST_SOURCE_ID,  mListenerMock);
        int id = Whitebox.invokeMethod(
                mInstance, TestConstants.GET_ID_FOR_AUDIO_MIC_LISTENER, listenerString);
        mAudioMicDispatcher.dispatchReleaseMic(false, id);
        verify(mLogMock, never()).d(eq(DLog.LOG_ID_AUDIOMICMANAGER_17006));
    }

    @Test
    public void HAC_109_UT_005_testReleasePermanentUnrequestedDispatchAudioMic() throws Exception {
        mAudioMicDispatcher.dispatchReleaseMic(true, 1);
        verify(mLogMock, never()).d(eq(DLog.LOG_ID_AUDIOMICMANAGER_17006));
    }

    @Test
    public void REF_25520_UT_01_CACDF_160811_micRequestIdShouldBeUnique() throws RemoteException {
        final int[] clientIdWUW = new int[1];

        doAnswer(invocation -> {
            mAudioMicDispatcher.dispatchAudioMicChange(AudioMicManager.EVENT_GRANTED,
                    (Integer) invocation.getArguments()[2], (Integer) invocation.getArguments()[0]);
            clientIdWUW[0] = (Integer) invocation.getArguments()[2];
            return null;
        }).when(iAudioMicServiceMock).requestMic(
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD),
                anyObject(), anyInt());

        doAnswer(invocation -> {
            mAudioMicDispatcher.dispatchAudioMicChange(AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                    clientIdWUW[0], (Integer) invocation.getArguments()[0]);
            mAudioMicDispatcher.dispatchAudioMicChange(AudioMicManager.EVENT_GRANTED,
                    (Integer) invocation.getArguments()[2], (Integer) invocation.getArguments()[0]);
            return null;
        }).when(iAudioMicServiceMock).requestMic(
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR),
                anyObject(), anyInt());

        doAnswer(invocation -> {
            mAudioMicDispatcher.dispatchReleaseMic(false, (Integer) invocation.getArguments()[2]);
            return null;
        }).when(iAudioMicServiceMock).releaseMic(
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD),
                anyObject(), anyInt());

        doAnswer(invocation -> {
            mAudioMicDispatcher.dispatchReleaseMic(true, (Integer) invocation.getArguments()[2]);
            mAudioMicDispatcher.dispatchAudioMicChange(AudioMicManager.EVENT_GRANTED,
                    clientIdWUW[0], AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD);
            return null;
        }).when(iAudioMicServiceMock).releaseMic(
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR),
                anyObject(), anyInt());

        AudioMicManager.OnMicEventListener listenerWUW = mock(
                AudioMicManager.OnMicEventListener.class);
        when(listenerWUW.toString()).thenReturn("AlexaAdapter");

        AudioMicManager.OnMicEventListener listenerVR = mock(
                AudioMicManager.OnMicEventListener.class);
        when(listenerVR.toString()).thenReturn("AlexaAdapter");

        // Standard Alexa WUW - Alexa VR sequence refer to REF-25520
        mInstance.setTransient(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD, true);
        mInstance.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD,
                listenerWUW);
        mInstance.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR, listenerVR);
        mInstance.releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD,
                listenerWUW);
        mInstance.releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR, listenerVR);

        verify(listenerWUW, times(2)).onMicEvent(
                eq(AudioMicManager.EVENT_GRANTED),
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD));
        verify(listenerWUW, times(1)).onMicEvent(
                eq(AudioMicManager.EVENT_RELEASE_NOTIFICATION),
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR));
        verify(listenerVR, times(1)).onMicEvent(
                eq(AudioMicManager.EVENT_GRANTED),
                eq(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR));
    }
}
