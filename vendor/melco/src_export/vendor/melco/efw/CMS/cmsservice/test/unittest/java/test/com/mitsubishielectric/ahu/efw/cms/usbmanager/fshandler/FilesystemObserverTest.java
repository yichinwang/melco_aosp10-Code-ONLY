/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static org.mockito.ArgumentMatchers.eq;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

public class FilesystemObserverTest {

    IFileActionListener mListener;
    SimpleFileObserver mObserver;

    @Test
    public void testStart() {
        FilesystemObserver fsObserver = getFilesystemObserver();
        fsObserver.start();
        verifyListeningStartup();
    }

    @Test
    public void testStop() {
        FilesystemObserver fsObserver = getFilesystemObserver();
        fsObserver.stop();
        verifyListeningStop();
    }

    private void verifyListeningStartup() {
        Mockito.verify(mObserver).startWatching();
        Mockito.verify(mObserver).addListener(eq(mListener));
    }

    private void verifyListeningStop() {
        Mockito.verify(mObserver).stopWatching();
        Mockito.verify(mObserver).removeListener();
    }

    private FilesystemObserver getFilesystemObserver() {
        mListener = Mockito.mock(IFileActionListener.class);
        mObserver = Mockito.mock(SimpleFileObserver.class);
        FilesystemObserver filesystemObserver = new FilesystemObserver(mListener);
        filesystemObserver.setFileObservers(Collections.singletonList(mObserver));
        return filesystemObserver;
    }
}