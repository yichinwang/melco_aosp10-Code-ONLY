/**
 * @file        AudioBufferManagerTest.java
 * Class used to tes the audio buffer manager test.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.media.AudioRecord;
import android.os.SharedMemory;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.After;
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

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.concurrent.ScheduledExecutorService;

import static com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants.AUDIO_BUFFER_MIN_SIZE_640_SAMPLE_IN_SHORT;
import static com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants.KEY_TAIL_INDEX;
import static com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants.SHM_AUDIO_BUFFER_SIZE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class,
        LogdogCyclicData.class, SharedMemory.class})
/**
 * Class used to tes the audio buffer manager test.
 */
public class AudioBufferManagerTest {

    /**
     * Variable to store the object AudioRecord.
     */
    @Mock
    private AudioRecord mRecorder;

    /**
     * Variable to store the object ScheduledExecutorService.
     */
    @Mock
    private ScheduledExecutorService mScheduledExecutorService;

    /**
     * Variable to store the object ByteBuffer.
     */
    @Mock
    private ByteBuffer mBuffer;

    /**
     * Variable to store the object SharedMemory.
     */
    @Mock
    private SharedMemory mSharedMemory;

    /**
     * Variable to store the object Runnable.
     */
    private Runnable mReadSharedMemoryAction;

    /**
     * Variable to store the object AudioBufferManager.
     */
    private AudioBufferManager mAudioBufferManager;

    /**
     * Method to set up the audio buffer class.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        AlexaAdapterLog logUtility = mock(AlexaAdapterLog.class);
        PowerMockito.when(AlexaAdapterLog.getLogInstance())
                .thenReturn(logUtility);
        MockitoAnnotations.openMocks(this);
        mAudioBufferManager = AudioBufferManager.getInstance();
        Whitebox.setInternalState(mAudioBufferManager, "mLogUtility",
                logUtility);
        mReadSharedMemoryAction = Whitebox.getInternalState(mAudioBufferManager,
                "mReadSharedMemoryAction");
    }

    /**
     * Method to test_init.
     */
    @Test
    public void test_init() {
        SharedMemory sharedMemory = mock(SharedMemory.class);
        mAudioBufferManager.init(sharedMemory);
        mSharedMemory = Whitebox.getInternalState(mAudioBufferManager, "mSharedMemory");
        assertEquals(sharedMemory, mSharedMemory);
    }

    /**
     * Method to test_startRecord.
     */
    @Test
    public void test_startRecord() {
        Whitebox.setInternalState(mAudioBufferManager, "mScheduledExecutorService",
                mScheduledExecutorService);
        mAudioBufferManager.startRecording();
        verify(mScheduledExecutorService).submit(any(Runnable.class));
    }

    /**
     * Method to test_startRecord.
     */
    @Test
    public void test_startRecord_scheduledExecutorService() {
        Whitebox.setInternalState(mAudioBufferManager, "mScheduledExecutorService",
                (Object) null);
        mAudioBufferManager.startRecording();
        assertNotNull(Whitebox.getInternalState(mAudioBufferManager,
                "mScheduledExecutorService"));
    }

    /**
     * Method to test_startRecord recordingAlreadyStarted.
     */
    @Test
    public void test_startRecord_recordingAlreadyStarted() {
        Whitebox.setInternalState(mAudioBufferManager, "mScheduledExecutorService",
                mScheduledExecutorService);
        Whitebox.setInternalState(mAudioBufferManager, "mRecorder", mRecorder);
        Whitebox.setInternalState(mAudioBufferManager, "mIsRecording", true);
        mAudioBufferManager.startRecording();
        verify(mScheduledExecutorService, never()).submit(any(Runnable.class));
    }

    /**
     * Method to test_stopRecording.
     */
    @Test
    public void test_stopRecording() {
        Whitebox.setInternalState(mAudioBufferManager, "mScheduledExecutorService",
                mScheduledExecutorService);
        Whitebox.setInternalState(mAudioBufferManager, "mRecorder", mRecorder);
        mAudioBufferManager.stopRecording();
        verify(mScheduledExecutorService).shutdown();
    }

    /**
     * Method to test_stopRecording.
     */
    @Test
    public void test_stopRecording_recordingAlreadyStarted() {
        Whitebox.setInternalState(mAudioBufferManager, "mScheduledExecutorService",
                mScheduledExecutorService);
        Whitebox.setInternalState(mAudioBufferManager, "mRecorder", (Object) null);
        mAudioBufferManager.stopRecording();
        verify(mScheduledExecutorService, never()).shutdown();
    }

    /**
     * Method to test_readSharedMemoryAction_run.
     */
    @Test
    public void test_readSharedMemoryAction_run() {
        Whitebox.setInternalState(mAudioBufferManager, "mIsRecording", true);
        Whitebox.setInternalState(mAudioBufferManager, "mRecorder", mRecorder);
        Whitebox.setInternalState(mAudioBufferManager, "mBuffer", mBuffer);
        mReadSharedMemoryAction.run();
        verify(mRecorder, atLeastOnce()).read(any(short[].class), anyInt(), anyInt());
    }

    /**
     * Method to test_readSharedMemoryAction_writeTail check.
     */
    @Test
    public void test_readSharedMemoryAction_writeTail() {
        Whitebox.setInternalState(mAudioBufferManager, "mIsRecording", true);
        Whitebox.setInternalState(mAudioBufferManager, "mRecorder", mRecorder);
        Whitebox.setInternalState(mAudioBufferManager, "mBuffer", mBuffer);
        when(mBuffer.getInt(Constants.KEY_HEAD_INDEX)).thenReturn(0);
        when(mBuffer.getInt(KEY_TAIL_INDEX)).thenReturn(SHM_AUDIO_BUFFER_SIZE / 2 - 10);
        int readBufferSizeInShort = Constants.AUDIO_BUFFER_MIN_SIZE_640_SAMPLE_IN_SHORT;
        short[] readData = new short[readBufferSizeInShort];
        doAnswer(invocation -> {
            Arrays.fill(readData, (short) 1);
            return null;
        }).when(mRecorder).read(readData, 0, readBufferSizeInShort);
        mReadSharedMemoryAction.run();
        verify(mRecorder, atLeastOnce()).read(any(short[].class), anyInt(), anyInt());
    }

    /**
     * Method to test_readSharedMemoryAction_writeTail_odd check.
     */
    @Test
    public void test_readSharedMemoryAction_writeTail_odd() {
        Whitebox.setInternalState(mAudioBufferManager, "mIsRecording", true);
        Whitebox.setInternalState(mAudioBufferManager, "mRecorder", mRecorder);
        Whitebox.setInternalState(mAudioBufferManager, "mBuffer", mBuffer);
        when(mBuffer.getInt(Constants.KEY_HEAD_INDEX)).thenReturn(0);
        when(mBuffer.getInt(KEY_TAIL_INDEX)).thenReturn(SHM_AUDIO_BUFFER_SIZE / 2 - 11);
        int readBufferSizeInShort = AUDIO_BUFFER_MIN_SIZE_640_SAMPLE_IN_SHORT;
        short[] readData = new short[readBufferSizeInShort];
        doAnswer(invocation -> {
            readData[0] = 1;
            return null;
        }).when(mRecorder).read(readData, 0, readBufferSizeInShort);
        mReadSharedMemoryAction.run();
        verify(mRecorder, atLeastOnce()).read(any(short[].class), anyInt(), anyInt());
    }

    /**
     * Method unit test after.
     */
    @After
    public void after() {
        if (mAudioBufferManager != null) {
            Whitebox.setInternalState(mAudioBufferManager, "mIsRecording", false);
            Whitebox.setInternalState(mAudioBufferManager, "mRecorder", (Object) null);
            Whitebox.setInternalState(mAudioBufferManager, "mBuffer", (Object) null);
            mAudioBufferManager = null;
        }
    }
}