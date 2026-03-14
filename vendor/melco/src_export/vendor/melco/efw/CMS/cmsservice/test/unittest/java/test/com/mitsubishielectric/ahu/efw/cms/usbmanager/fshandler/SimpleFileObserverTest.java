/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import com.mitsubishielectric.ahu.efw.cms.BaseIntegrationTest;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Objects;

public class SimpleFileObserverTest {

    static private final int ACTION_MASK = 0;
    private final IFileActionListener mListener = mock(IFileActionListener.class);
    private File mTestDir;
    private File mTestFile;

    @Before
    public void setUp() throws Exception {
        String testPath = Objects.requireNonNull(
                BaseIntegrationTest.class.getResource("/")).getPath();
        mTestDir = new File(testPath);
        mTestFile = new File(testPath + "testFile");
    }

    @Test
    public void onEventWithRegisteredListener() {
        SimpleFileObserver observer = new SimpleFileObserver(mTestDir, mTestFile, ACTION_MASK);
        observer.addListener(mListener);
        observer.onEvent(ACTION_MASK, mTestFile.getAbsolutePath());
        Mockito.verify(mListener).onEvent(ACTION_MASK);
    }

    @Test
    public void onEventWrongPath() {
        SimpleFileObserver observer = new SimpleFileObserver(mTestDir, mTestFile, ACTION_MASK);
        observer.addListener(mListener);
        observer.onEvent(ACTION_MASK, "");
        Mockito.verify(mListener, never()).onEvent(ACTION_MASK);
    }

    @Test
    public void onEventWithoutRegisteredListener() {
        SimpleFileObserver observer = new SimpleFileObserver(mTestDir, mTestFile, ACTION_MASK);
        observer.onEvent(ACTION_MASK, "");
        Mockito.verify(mListener, never()).onEvent(ACTION_MASK);
    }

    @Test
    public void fileExist() throws IOException {
        SimpleFileObserver observer = new SimpleFileObserver(mTestDir, mTestFile, ACTION_MASK);

        Files.createFile(mTestFile.toPath());
        assertTrue(observer.fileExists());

        Files.deleteIfExists(mTestFile.toPath());
        assertFalse(observer.fileExists());
    }

    @Test
    public void removeListener() {
        SimpleFileObserver observer = new SimpleFileObserver(mTestDir, mTestFile, ACTION_MASK);
        observer.addListener(mListener);
        observer.onEvent(ACTION_MASK, mTestFile.getAbsolutePath());
        Mockito.verify(mListener).onEvent(ACTION_MASK);
        observer.removeListener();
        observer.onEvent(ACTION_MASK, mTestFile.getAbsolutePath());
        Mockito.verify(mListener, times(1)).onEvent(ACTION_MASK);
    }
}