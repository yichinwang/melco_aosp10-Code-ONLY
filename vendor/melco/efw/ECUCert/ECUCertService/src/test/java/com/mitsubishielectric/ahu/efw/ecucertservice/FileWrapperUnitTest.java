/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({FileWrapper.class, FileDescriptor.class})
public class FileWrapperUnitTest {
    FileWrapper fileWrapper;
    @Mock File mFile;

    @Before
    public void init() {
        fileWrapper = new FileWrapper();
    }

    @Test
    public void write() throws Exception {
        FileOutputStream fileOutputStream = mock(FileOutputStream.class);
        FileDescriptor mFileDescriptor = mock(FileDescriptor.class);
        whenNew(FileOutputStream.class).withArguments(mFile).thenReturn(fileOutputStream);
        when(fileOutputStream.getFD()).thenReturn(mFileDescriptor);
        assertEquals(Boolean.TRUE, fileWrapper.write(mFile, 1));
    }

    @Test
    public void writeIOException() throws Exception {
        FileOutputStream fileOutputStream = mock(FileOutputStream.class);
        whenNew(FileOutputStream.class).withArguments(mFile).thenReturn(fileOutputStream);
        doThrow(new IOException()).when(fileOutputStream).write(1);
        assertEquals(Boolean.FALSE, fileWrapper.write(mFile, 1));
    }

    @Test
    public void read() throws Exception {
        FileInputStream mFileInputStream = mock(FileInputStream.class);
        whenNew(FileInputStream.class).withArguments(mFile).thenReturn(mFileInputStream);
        when(mFileInputStream.read()).thenReturn(1);
        assertEquals(1, fileWrapper.read(mFile));
    }

    @Test
    public void readIOException() throws Exception {
        FileInputStream mFileInputStream = mock(FileInputStream.class);
        whenNew(FileInputStream.class).withArguments(mFile).thenReturn(mFileInputStream);
        when(mFileInputStream.read()).thenThrow(IOException.class);
        assertEquals(-1, fileWrapper.read(mFile));
    }
}
