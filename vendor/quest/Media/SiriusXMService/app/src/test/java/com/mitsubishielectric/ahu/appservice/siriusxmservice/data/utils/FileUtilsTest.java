/*
 * @file      FileUtilsTest.java
 * @brief     SiriusXM testing class file for FileUtils.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener.UserDataServiceListener;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * @brief SiriusXM testing class file for FileUtils.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({UserDataServiceListener.class, FileOutputStream.class, FileUtils.class})
@PowerMockListener({AnnotationEnabler.class})
public class FileUtilsTest {

    /**
     * Member variable for keeping the FileUtils instance
     */
    @Mock
    FileUtils fileUtils;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception{
        PowerMockito.mockStatic(FileUtils.class);
    }

    /**
     * @brief Method to test verifiedListFiles.
     */
    @Test
    public void testVerifiedListFiles() {
        File file = PowerMockito.mock(File.class);
        PowerMockito.when(file.isDirectory()).thenReturn(true);
        FileUtils.verifiedListFiles(file);
    }

    /**
     * @brief Method to test forceDelete.
     */
    @Test
    public void testForceDelete() {
        File file = PowerMockito.mock(File.class);
        PowerMockito.when(file.isDirectory()).thenReturn(true);
        fileUtils.forceDelete(file);

    }

    /**
     * @brief Method to test forceDelete.
     */
    @Test
    public void testForceDeleteFalse() {
        File file = PowerMockito.mock(File.class);
        PowerMockito.when(file.isDirectory()).thenReturn(false);
        PowerMockito.when(file.delete()).thenReturn(false);
        fileUtils.forceDelete(file);
    }

    /**
     * @brief Method to test deleteDirectory.
     */
    @Test
    public void testDeleteDirectory() {
        File file = PowerMockito.mock(File.class);
        PowerMockito.when(file.isDirectory()).thenReturn(true);
        fileUtils.deleteDirectory(file);
    }

    /**
     * @brief Method to test cleanDirectory.
     */
    @Test
    public void testCleanDirectoryNull() {
        FileUtils.cleanDirectory(PowerMockito.mock(File.class));
    }

    /**
     * @brief Method to test copyFileOrDirectory.
     */
    @Test
    public void testCopyFileOrDirectory() {
        File file = PowerMockito.mock(File.class);
        PowerMockito.when(file.isDirectory()).thenReturn(true);
        File file1 = PowerMockito.mock(File.class);
        PowerMockito.when(file1.isDirectory()).thenReturn(true);
        File src = new File("/vendor/app/MeaaSiriusXMService/sxmbaselines/");
        File dst = new File("/storage/emulated/0/sirius-xm/", src.getName());
        try {
            FileUtils.copyFileOrDirectory(src.getAbsolutePath(),dst.getAbsolutePath());
        } catch (IOException e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test copyFile.
     */
    @Test
    public void testCopyFile() throws Exception {
        File file = PowerMockito.mock(File.class);
        FileOutputStream fileOutputStream = PowerMockito.mock(FileOutputStream.class);
        PowerMockito.when(file.isDirectory()).thenReturn(true);
        File file1 = PowerMockito.mock(File.class);
        PowerMockito.when(file1.isDirectory()).thenReturn(true);
        PowerMockito.whenNew(FileOutputStream.class).withAnyArguments()
                .thenReturn(fileOutputStream);
        File src = new File("/vendor/app/MeaaSiriusXMService/sxmbaselines/");
        File dst = new File("/storage/emulated/0/sirius-xm/", src.getName());
        PowerMockito.when(file1.getParentFile()).thenReturn(file1);
        try {
            FileUtils.copyFile(src, dst);
        } catch (IOException e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test cleanDirectory.
     */
    @Test
    public void testCleanDirectory() {
        File file = PowerMockito.mock(File.class);
        PowerMockito.when(file.exists()).thenReturn(true);
        FileUtils.cleanDirectory(file);
    }

    /**
     * @brief Method to test cleanDirectory.
     */
    @Test
    public void testCleanDirectory_fileNotNull() {
        File file = PowerMockito.mock(File.class);
        PowerMockito.when(file.exists()).thenReturn(true);
        File[] fileN = new File[1];
        fileN[0] = file;
        FileUtils.cleanDirectory(file);
    }

    /**
     * @brief Method to test verifiedListFiles.
     */
    @Test
    public void testVerifiedListFilesFalse() {
        File file = PowerMockito.mock(File.class);
        PowerMockito.when(file.exists()).thenReturn(false);
        PowerMockito.when(file.isDirectory()).thenReturn(false);
        FileUtils.verifiedListFiles(file);
    }
}