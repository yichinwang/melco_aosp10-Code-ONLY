/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.notNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doReturn;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;

import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioSignalProcessingMicMuteChangedCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioSignalProcessingService.class, IBinder.class,
        IAudioSignalProcessingService.class})
public class AudioSignalProcessingServiceTest {

    private IAudioSignalProcessingService mAudioSignalProcessingService = null;
    private IAudioSignalProcessingMicMuteChangedCallback
            mMicMuteChangedCallback = null;
    private AudioSignalProcessingService mInstance = null;

    @Mock
    private AudioSignalProcessingService.OnMicMuteStateChangedListener mMuteStateListenerMock;


    public static final int TEST_USECASE = AudioSignalProcessingService.USECASE_MIC_ONLY;
    public static final int TEST_SAMPLING = AudioSignalProcessingService.SAMPLING_16000;
    public static final String TEST_ID = "CONFIG_ID";

    @Before
    public void init() {
        IBinder iBinderMock = mock(IBinder.class);

        mAudioSignalProcessingService = mock(IAudioSignalProcessingService.class);

        mockStatic(IAudioSignalProcessingService.Stub.class);
        Mockito.when(IAudioSignalProcessingService.Stub.asInterface(iBinderMock)).thenReturn(
                mAudioSignalProcessingService);

        AudioSignalProcessingService.setBinder(iBinderMock);
        mInstance = spy(AudioSignalProcessingService.getInstance());
        mMicMuteChangedCallback = Whitebox.getInternalState(
                mInstance, TestConstants.MIC_MUTE_CHANGED_CALLBACK);
    }

    @Test
    public void MRL_2547_UT_001_test_getInstance() {
        AudioSignalProcessingService.setBinder(new Binder());
        AudioSignalProcessingService newInstance1 = AudioSignalProcessingService.getInstance();
        assertNotNull(newInstance1);
        AudioSignalProcessingService newInstance2 = AudioSignalProcessingService.getInstance();
        assertNotNull(newInstance2);
        assertEquals(newInstance1, newInstance2);
    }

    @Test(expected = IllegalStateException.class)
    public void MRL_2547_UT_005_test_ConstructorException() throws IllegalStateException {
        AudioSignalProcessingService.setBinder(null);
        AudioSignalProcessingService.getInstance();
    }

    @Test
    public void MRL_2163_UT_001_test_getMicMuteException() throws RemoteException {
        doThrow(new RemoteException()).when(mAudioSignalProcessingService).getMicMute();
        mInstance.getMicMute();
        verify(mAudioSignalProcessingService).getMicMute();
    }

    @Test
    public void MRL_2163_UT_002_test_getMicMute() throws RemoteException {
        doReturn(true).when(mAudioSignalProcessingService).getMicMute();
        assertTrue(mInstance.getMicMute());
        verify(mAudioSignalProcessingService).getMicMute();
    }

    @Test
    public void MRL_2163_UT_003_test_getMicGainException() throws RemoteException {
        doThrow(new RemoteException()).when(mAudioSignalProcessingService).getMicGain();
        mInstance.getMicGain();
        verify(mAudioSignalProcessingService).getMicGain();
    }

    @Test
    public void MRL_2163_UT_004_test_getMicGain() throws RemoteException {
        final int TEST_GAIN = 13;
        doReturn(TEST_GAIN).when(mAudioSignalProcessingService).getMicGain();
        assertEquals(TEST_GAIN, mInstance.getMicGain());
        verify(mAudioSignalProcessingService).getMicGain();
    }

    @Test
    public void MRL_2163_UT_005_test_enableException() throws RemoteException {
        doThrow(new RemoteException()).when(mAudioSignalProcessingService).enable();
        mInstance.enable();
        verify(mAudioSignalProcessingService).enable();
    }

    @Test
    public void MRL_2163_UT_006_test_disableException() throws RemoteException {
        doThrow(new RemoteException()).when(mAudioSignalProcessingService).disable();
        mInstance.disable();
        verify(mAudioSignalProcessingService).disable();
    }

    @Test
    public void MRL_2163_UT_007_test_setMicMute() throws RemoteException {
        mInstance.setMicMute(true);
        verify(mAudioSignalProcessingService).setMicMute(true);
    }

    @Test
    public void MRL_2163_UT_008_test_setMicMuteException() throws RemoteException {
        doThrow(new RemoteException()).when(mAudioSignalProcessingService).setMicMute(anyBoolean());
        mInstance.setMicMute(true);
        verify(mAudioSignalProcessingService).setMicMute(true);
    }

    @Test
    public void MRL_2163_UT_009_test_setMicGain() throws RemoteException {
        final int TEST_GAIN = 13;
        mInstance.setMicGain(TEST_GAIN);
        verify(mAudioSignalProcessingService).setMicGain(TEST_GAIN);
    }

    @Test
    public void MRL_2163_UT_010_test_setMicGainExceptionException() throws RemoteException {
        final int TEST_GAIN = 13;
        doThrow(new RemoteException()).when(mAudioSignalProcessingService).setMicGain(anyInt());
        mInstance.setMicGain(TEST_GAIN);
        verify(mAudioSignalProcessingService).setMicGain(TEST_GAIN);
    }

    @Test
    public void MRL_2163_UT_011_test_start() throws RemoteException {
        doThrow(new RemoteException()).when(mAudioSignalProcessingService).start(TEST_USECASE,
                TEST_SAMPLING, TEST_ID);
        mInstance.setMode(TEST_USECASE, TEST_SAMPLING);
        mInstance.setConfigData(TEST_ID);
        mInstance.start();
        verify(mAudioSignalProcessingService).start(TEST_USECASE, TEST_SAMPLING, TEST_ID);
    }

    @Test
    public void MRL_2163_UT_012_test_stopException() throws RemoteException {
        mInstance.setMode(TEST_USECASE, TEST_SAMPLING);
        doThrow(new RemoteException()).when(mAudioSignalProcessingService).stop(anyInt());
        mInstance.stop();
        verify(mAudioSignalProcessingService).stop(TEST_USECASE);
    }

    @Test
    public void MRL_2163_UT_013_test_start() throws RemoteException {
        mInstance.setMode(TEST_USECASE, TEST_SAMPLING);
        mInstance.setConfigData(TEST_ID);
        mInstance.start();
        verify(mAudioSignalProcessingService).start(TEST_USECASE, TEST_SAMPLING, TEST_ID);
    }

    @Test
    public void MRL_2163_UT_014_test_stop() throws RemoteException {
        mInstance.setMode(TEST_USECASE, TEST_SAMPLING);
        mInstance.stop();
        verify(mAudioSignalProcessingService).stop(TEST_USECASE);
    }

    @Test
    public void MRL_2163_UT_015_test_startAudioSignalProcessingDebugServiceException()
            throws RemoteException {
        doThrow(new RemoteException()).when(
                mAudioSignalProcessingService).startAudioSignalProcessingDebugService();
        mInstance.startAudioSignalProcessingDebugService();
        verify(mAudioSignalProcessingService).startAudioSignalProcessingDebugService();
    }

    @Test
    public void MRL_2163_UT_016_test_stopAudioSignalProcessingDebugServiceException()
            throws RemoteException {
        doThrow(new RemoteException()).when(
                mAudioSignalProcessingService).stopAudioSignalProcessingDebugService();
        mInstance.stopAudioSignalProcessingDebugService();
        verify(mAudioSignalProcessingService).stopAudioSignalProcessingDebugService();
    }

    @Test
    public void MRL_2163_UT_017_test_startAudioSignalProcessingDebugService()
            throws RemoteException {
        mInstance.startAudioSignalProcessingDebugService();
        verify(mAudioSignalProcessingService).startAudioSignalProcessingDebugService();
    }

    @Test
    public void MRL_2163_UT_018_test_stopAudioSignalProcessingDebugService()
            throws RemoteException {
        mInstance.stopAudioSignalProcessingDebugService();
        verify(mAudioSignalProcessingService).stopAudioSignalProcessingDebugService();
    }

    @Test
    public void MRL_2163_UT_019_test_enable() throws RemoteException {
        mInstance.enable();
        verify(mAudioSignalProcessingService).enable();
    }

    @Test
    public void MRL_2163_UT_020_test_disable() throws RemoteException {
        mInstance.disable();
        verify(mAudioSignalProcessingService).disable();
    }

    @Test
    public void MRL_13150_UT_05_test_OnMicMuteStateListener() throws Exception {
        mInstance.registerOnMicMuteStateListener(mMuteStateListenerMock);
        verify(mAudioSignalProcessingService).registerOnMicMuteStateListener(
                mMicMuteChangedCallback);
        mInstance.registerOnMicMuteStateListener(mMuteStateListenerMock);
        // check that manager didn't register listener if it is already registered
        verify(mAudioSignalProcessingService).registerOnMicMuteStateListener(
                mMicMuteChangedCallback);
        mMicMuteChangedCallback.onMicMuteStateChanged(
                AudioSignalProcessingService.MIC_MUTE_STATE_TOGGLE);
        // Was called for each listener
        verify(mMuteStateListenerMock, times(2)).onMicMuteStateChanged(anyInt());
        mInstance.unregisterOnMicMuteStateListener(mMuteStateListenerMock);
        verify(mAudioSignalProcessingService, never()).unregisterOnMicMuteStateListener(any());
        mInstance.unregisterOnMicMuteStateListener(mMuteStateListenerMock);
        verify(mAudioSignalProcessingService).unregisterOnMicMuteStateListener(any());
        mMicMuteChangedCallback.onMicMuteStateChanged(
                AudioSignalProcessingService.MIC_MUTE_STATE_OFF);
        // Invocation count is not changed from the previous time
        verify(mMuteStateListenerMock, times(2)).onMicMuteStateChanged(anyInt());
    }

    @Test(expected = Test.None.class /* no exception expected */)
    public void MRL_13150_UT_06_test_OnMicMuteStateListenerException() throws Exception {
        doThrow(new RuntimeException()).when(mMuteStateListenerMock).onMicMuteStateChanged(
                anyInt());

        mInstance.registerOnMicMuteStateListener(mMuteStateListenerMock);
        mMicMuteChangedCallback.onMicMuteStateChanged(
                AudioSignalProcessingService.MIC_MUTE_STATE_OFF);
        verify(mMuteStateListenerMock).onMicMuteStateChanged(
                AudioSignalProcessingService.MIC_MUTE_STATE_OFF);
    }

    @Test(expected = Test.None.class /* no exception expected */)
    public void MRL_13150_UT_07_test_remoteExceptionRegisterAndUnregisterOnMicMuteStateListener()
            throws Exception {
        doThrow(new RemoteException()).when(
                mAudioSignalProcessingService).registerOnMicMuteStateListener(
                notNull(IAudioSignalProcessingMicMuteChangedCallback.class));
        doThrow(new RemoteException()).when(
                mAudioSignalProcessingService).unregisterOnMicMuteStateListener(
                notNull(IAudioSignalProcessingMicMuteChangedCallback.class));
        mInstance.registerOnMicMuteStateListener(mMuteStateListenerMock);
        mInstance.unregisterOnMicMuteStateListener(mMuteStateListenerMock);
        verify(mAudioSignalProcessingService).registerOnMicMuteStateListener(
                notNull(IAudioSignalProcessingMicMuteChangedCallback.class));
        verify(mAudioSignalProcessingService).unregisterOnMicMuteStateListener(
                notNull(IAudioSignalProcessingMicMuteChangedCallback.class));
    }
}
