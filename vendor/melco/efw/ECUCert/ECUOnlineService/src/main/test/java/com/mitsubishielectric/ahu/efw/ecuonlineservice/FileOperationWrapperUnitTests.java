/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    FileOperationWrapper.class,
})
public class FileOperationWrapperUnitTests {
    private FileOperationWrapper mFileOperationWrapper;
    @Mock Path mPath;
    @Mock File mFile;
    @Mock FileInputStream mFileInputStream;
    @Mock DataInputStream mDataInputStream;
    @Mock DataOutputStream mDataOutputStream;
    @Mock FileOutputStream mFileOutputStream;

    @Before
    public void init() {
        mockStatic(Paths.class);
        mockStatic(Files.class);
        mFileOperationWrapper = new FileOperationWrapper("test");
    }

    @Test
    public void readDataIOException() throws Exception {
        String result = null;
        when(Paths.get("test")).thenReturn(mPath);
        when(mPath.toFile()).thenReturn(mFile);
        whenNew(FileInputStream.class).withArguments(mFile).thenReturn(mFileInputStream);
        when(mFileInputStream.read(any(byte[].class))).thenThrow(IOException.class);
        assertEquals(result, mFileOperationWrapper.readData());
    }

    @Test
    public void readData() throws Exception {
        String result = "test";
        when(Paths.get("test")).thenReturn(mPath);
        when(mPath.toFile()).thenReturn(mFile);
        whenNew(FileInputStream.class).withArguments(mFile).thenReturn(mFileInputStream);
        whenNew(String.class).withAnyArguments().thenReturn(result);
        assertEquals(result, mFileOperationWrapper.readData());
    }

    @Test
    public void readInt() throws Exception {
        when(Paths.get("test")).thenReturn(mPath);
        when(mPath.toFile()).thenReturn(mFile);
        whenNew(FileInputStream.class).withArguments("test").thenReturn(mFileInputStream);
        whenNew(DataInputStream.class).withArguments(mFileInputStream).thenReturn(mDataInputStream);
        when(mDataInputStream.readInt()).thenReturn(1);
        assertEquals(1, mFileOperationWrapper.readInt());
    }

    @Test
    public void readIntIOException() throws Exception {
        when(Paths.get("test")).thenReturn(mPath);
        when(mPath.toFile()).thenReturn(mFile);
        whenNew(FileInputStream.class).withArguments("test").thenReturn(mFileInputStream);
        whenNew(DataInputStream.class).withArguments(mFileInputStream).thenReturn(mDataInputStream);
        when(mDataInputStream.readInt()).thenThrow(IOException.class);
        assertEquals(0, mFileOperationWrapper.readInt());
    }

    @Test
    public void writeInt() throws Exception {
        when(Paths.get("test")).thenReturn(mPath);
        when(mPath.toFile()).thenReturn(mFile);
        whenNew(FileOutputStream.class).withArguments("test").thenReturn(mFileOutputStream);
        whenNew(DataOutputStream.class)
                .withArguments(mFileOutputStream)
                .thenReturn(mDataOutputStream);
        doNothing().when(mDataOutputStream).writeInt(1);
        assertEquals(true, mFileOperationWrapper.writeInt(1));
    }

    @Test
    public void writeIntIOException() throws Exception {
        when(Paths.get("test")).thenReturn(mPath);
        when(mPath.toFile()).thenReturn(mFile);
        whenNew(FileOutputStream.class).withArguments("test").thenReturn(mFileOutputStream);
        whenNew(DataOutputStream.class)
                .withArguments(mFileOutputStream)
                .thenReturn(mDataOutputStream);
        doThrow(new IOException()).when(mDataOutputStream).writeInt(1);
        assertEquals(false, mFileOperationWrapper.writeInt(1));
    }

    @Test
    public void exists() {
        when(Paths.get("test")).thenReturn(mPath);
        when(Files.exists(mPath)).thenReturn(true);
        assertEquals(true, mFileOperationWrapper.exists());
    }
}
