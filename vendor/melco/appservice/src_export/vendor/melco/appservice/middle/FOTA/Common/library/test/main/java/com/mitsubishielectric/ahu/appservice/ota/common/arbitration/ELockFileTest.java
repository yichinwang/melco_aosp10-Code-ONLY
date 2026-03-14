/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.arbitration;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ELockFile.class})
public class ELockFileTest {
    @Mock private File mockFile;
    private ELockFile mLockFile;

    @Before
    public void setUp() throws Exception {
        PowerMockito.whenNew(File.class).withAnyArguments().thenReturn(mockFile);
        mLockFile = ELockFile.VCPU_RECOVERY_LOCK;
    }

    @Test
    public void lock() throws IOException {
        when(mockFile.createNewFile()).thenReturn(true);
        mLockFile.lock();
        verify(mockFile).createNewFile();
    }

    @Test
    public void lock_WithException() throws IOException {
        when(mockFile.createNewFile()).thenThrow(new IOException());
        mLockFile.lock();
        verify(mockFile).createNewFile();
    }

    @Test
    public void release() {
        when(mockFile.exists()).thenReturn(true);
        when(mockFile.delete()).thenReturn(true);
        mLockFile.release();
        verify(mockFile).exists();
        verify(mockFile).delete();
    }

    @Test
    public void release_isLocked() {
        when(mockFile.exists()).thenReturn(false);
        when(mockFile.delete()).thenReturn(true);
        mLockFile.release();
    }


    @Test
    public void release_FileIsNotDeleted() {
        when(mockFile.exists()).thenReturn(true);
        when(mockFile.delete()).thenReturn(false);
        mLockFile.release();
        verify(mockFile).exists();
        verify(mockFile).delete();
    }

    @Test
    public void isLocked() {
        when(mockFile.exists()).thenReturn(true);
        assertTrue(mLockFile.isLocked());
        verify(mockFile).exists();
    }
}
