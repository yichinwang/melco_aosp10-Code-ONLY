/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.persistfilelib;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.os.RemoteException;

import com.fca.uconnect.PersistFileException;
import com.fca.uconnect.managers.IPersistFileManager;
import com.mitsubishielectric.ahu.appservice.fcapersistfileserviceinterface.IFcaPersistFileService;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

@RunWith(PowerMockRunner.class)
@PrepareForTest(PersistFileManager.class)
public class PersistFileManagerTest {

    private static final String PACKAGE_NAME = "com.fca.ahu.lib.persistfilelib";
    private static final String DATA_FOLDER_NAME = "data";
    private static final String SLASH_SYMBOL = "/";
    private static final String PERSIST_DIRECTORY_PATH =
            DATA_FOLDER_NAME + SLASH_SYMBOL + PACKAGE_NAME;
    private static final String PERSIST_FILE_NAME = "test.txt";

    private static final byte[] DATA = {0x00, 0x01, 0x02};

    @Mock private Context mContextMock;
    @Mock private IFcaPersistFileService mIFcaPersistFileServiceMock;

    private PersistFileManager mPersistFileManager;

    /*
     * for valid execution of all tests, should remove the data directory from the root
     * of the Connected, if it exists
     */
    @BeforeClass
    public static void removeDataFolderIfExists() {
        File dataDir = new File(DATA_FOLDER_NAME);
        if (dataDir.exists()) {
            removeDataFolder(dataDir);
        }
    }

    @Before
    public void setup() {
        when(mContextMock.getPackageName()).thenReturn(PACKAGE_NAME);
        mPersistFileManager = new PersistFileManager(mIFcaPersistFileServiceMock, mContextMock);
    }

    private static void removeDataFolder(File path) {
        File[] allContents = path.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                removeDataFolder(file);
            }
        }

        path.delete();
    }

    private void createPersistFile() {
        removeDataFolder(new File(DATA_FOLDER_NAME));

        try {
            File dataFile = new File(PERSIST_DIRECTORY_PATH + SLASH_SYMBOL + PERSIST_FILE_NAME);
            File parent = new File(PERSIST_DIRECTORY_PATH);

            parent.mkdirs();
            dataFile.createNewFile();
        } catch (IOException | SecurityException ex) {
            fail("Can`t prepare persist file for test: " + ex.getMessage());
        }
    }

    private File mockFileConstructorBehavior(String filePath) throws Exception {
        File fileSpy = spy(new File(filePath));
        whenNew(File.class).withAnyArguments().thenReturn(fileSpy);
        return fileSpy;
    }

    @Test
    public void REF_8430_UT_001_getManagerVersion() {
        assertEquals(mPersistFileManager.getManagerVersion(), IPersistFileManager.version);
    }

    @Test
    public void REF_8430_UT_002_getPackageName() {
        assertEquals(mPersistFileManager.getPackageName(), PACKAGE_NAME);
    }

    @Test
    public void REF_8430_UT_003_writePersistFiles_success() throws Exception {
        createPersistFile();

        String[] arrAbsPath = {(PERSIST_DIRECTORY_PATH + SLASH_SYMBOL + PERSIST_FILE_NAME)};

        when(mIFcaPersistFileServiceMock.
                writePersistFiles(eq(PACKAGE_NAME), eq(arrAbsPath[0]), any())).thenReturn(true);

        assertTrue(mPersistFileManager.writePersistFiles(arrAbsPath));
    }

    @Test(expected = PersistFileException.class)
    public void REF_8430_UT_004_writePersistFiles_failOnServiceSide() throws Exception {
        createPersistFile();

        String[] arrAbsPath = {(PERSIST_DIRECTORY_PATH + SLASH_SYMBOL + PERSIST_FILE_NAME)};

        mockStatic(Files.class);
        PowerMockito.doThrow(new IOException()).when(Files.class);
        Files.readAllBytes(any());

        mPersistFileManager.writePersistFiles(arrAbsPath);
    }

    @Test(expected = PersistFileException.class)
    public void REF_8430_UT_005_writePersistFiles_failNotFound() throws Exception {
        createPersistFile();

        String[] arrAbsPath = {(PERSIST_DIRECTORY_PATH + PERSIST_FILE_NAME),
                (PERSIST_DIRECTORY_PATH + SLASH_SYMBOL + PERSIST_FILE_NAME), null};

        when(mIFcaPersistFileServiceMock.
                writePersistFiles(eq(PACKAGE_NAME), eq(arrAbsPath[1]), any())).thenReturn(true);

        mPersistFileManager.writePersistFiles(arrAbsPath);
    }

    @Test(expected = NullPointerException.class)
    public void REF_8430_UT_006_writePersistFiles_inputArrayIsNull() throws Exception {
        createPersistFile();

        String[] arrAbsPath = null;

        mPersistFileManager.writePersistFiles(arrAbsPath);
    }

    @Test
    public void REF_8430_UT_007_writePersistFiles_inputArrayIsEmpty() throws Exception {
        createPersistFile();

        String[] arrAbsPath = {};

        // this behaviour is not specified
        assertTrue(mPersistFileManager.writePersistFiles(arrAbsPath));
    }

    @Test(expected = PersistFileException.class)
    public void REF_8430_UT_008_writePersistFiles_throwRemoteException() throws Exception {
        createPersistFile();

        String[] arrAbsPath = {(PERSIST_DIRECTORY_PATH + SLASH_SYMBOL + PERSIST_FILE_NAME)};

        doThrow(RemoteException.class).when(mIFcaPersistFileServiceMock).
                writePersistFiles(eq(PACKAGE_NAME), eq(arrAbsPath[0]), any());

        mPersistFileManager.writePersistFiles(arrAbsPath);
    }

    @Test
    public void REF_8430_UT_009_retrievePersistFiles_fileAndDirAlreadyCreated() throws Exception {
        createPersistFile();
        String[] relFilePaths = {PERSIST_FILE_NAME};

        File file = mockFileConstructorBehavior(
                PERSIST_DIRECTORY_PATH + SLASH_SYMBOL + PERSIST_FILE_NAME);

        when(mIFcaPersistFileServiceMock.retrievePersistFiles(PACKAGE_NAME, PERSIST_FILE_NAME)).
                thenReturn(DATA);

        assertTrue(mPersistFileManager.retrievePersistFiles(relFilePaths));
        assertTrue(file.exists());
        assertArrayEquals(Files.readAllBytes(file.toPath()), DATA);
    }

    @Test
    public void REF_8430_UT_010_retrievePersistFiles_fileAndDirNotCreated() throws Exception {
        removeDataFolder(new File(DATA_FOLDER_NAME));
        String[] relFilePaths = {PERSIST_FILE_NAME};

        File file = mockFileConstructorBehavior(
                PERSIST_DIRECTORY_PATH + SLASH_SYMBOL + PERSIST_FILE_NAME);

        when(mIFcaPersistFileServiceMock.retrievePersistFiles(PACKAGE_NAME, PERSIST_FILE_NAME)).
                thenReturn(DATA);

        assertTrue(mPersistFileManager.retrievePersistFiles(relFilePaths));
        assertTrue(file.exists());
        assertArrayEquals(Files.readAllBytes(file.toPath()), DATA);
    }

    @Test(expected = PersistFileException.class)
    public void REF_8430_UT_011_retrievePersistFiles_remoteExceptoin() throws Exception {
        String[] relFilePaths = {PERSIST_FILE_NAME};

        doThrow(RemoteException.class).when(mIFcaPersistFileServiceMock).
                retrievePersistFiles(PACKAGE_NAME, PERSIST_FILE_NAME);

        mPersistFileManager.retrievePersistFiles(relFilePaths);
    }

    @Test(expected = PersistFileException.class)
    public void REF_8430_UT_012_retrievePersistFiles_failedCreateDir() throws Exception {
        String[] relFilePaths = {PERSIST_FILE_NAME};

        when(mIFcaPersistFileServiceMock.retrievePersistFiles(PACKAGE_NAME, PERSIST_FILE_NAME)).
                thenReturn(DATA);
        File fileMock = mock(File.class);
        File file = mockFileConstructorBehavior(
                PERSIST_DIRECTORY_PATH + SLASH_SYMBOL + PERSIST_FILE_NAME);
        when(file.getParentFile()).thenReturn(fileMock);
        when(fileMock.exists()).thenReturn(false);
        when(fileMock.mkdirs()).thenReturn(false);

        mPersistFileManager.retrievePersistFiles(relFilePaths);
    }

    @Test(expected = PersistFileException.class)
    public void REF_8430_UT_013_retrievePersistFiles_failedCreateNewFile() throws Exception {
        removeDataFolder(new File(DATA_FOLDER_NAME));
        String[] relFilePaths = {PERSIST_FILE_NAME};

        File file = mockFileConstructorBehavior(
                PERSIST_DIRECTORY_PATH + SLASH_SYMBOL + PERSIST_FILE_NAME);

        when(mIFcaPersistFileServiceMock.retrievePersistFiles(PACKAGE_NAME, PERSIST_FILE_NAME)).
                thenReturn(DATA);
        doReturn(false).when(file).createNewFile();

        mPersistFileManager.retrievePersistFiles(relFilePaths);
    }

    @Test(expected = PersistFileException.class)
    public void REF_8430_UT_014_retrievePersistFiles_throwIOException() throws Exception {
        removeDataFolder(new File(DATA_FOLDER_NAME));
        String[] relFilePaths = {PERSIST_FILE_NAME};

        File file = mockFileConstructorBehavior(
                PERSIST_DIRECTORY_PATH + SLASH_SYMBOL + PERSIST_FILE_NAME);

        when(mIFcaPersistFileServiceMock.retrievePersistFiles(PACKAGE_NAME, PERSIST_FILE_NAME)).
                thenReturn(DATA);
        doThrow(new IOException()).when(file).createNewFile();

        mPersistFileManager.retrievePersistFiles(relFilePaths);
    }

    @Test(expected = NullPointerException.class)
    public void REF_8430_UT_015_retrievePersistFiles_inputArrayIsNull() throws Exception {
        String[] relFilePaths = null;

        mPersistFileManager.retrievePersistFiles(relFilePaths);
    }

    @Test
    public void REF_8430_UT_016_retrievePersistFiles_inputArrayIsEmpty() throws Exception {
        String[] relFilePaths = {};

        // this behaviour is not specified
        assertTrue(mPersistFileManager.retrievePersistFiles(relFilePaths));
    }

    @Test
    public void REF_8430_UT_017_deletePersistFiles() throws Exception {
        when(mIFcaPersistFileServiceMock.deletePersistFiles(anyString(), any())).thenReturn(true);

        assertTrue(mPersistFileManager.deletePersistFiles(new String[0]));
    }

    @Test(expected = PersistFileException.class)
    public void REF_8430_UT_018_deletePersistFiles_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaPersistFileServiceMock).
                deletePersistFiles(anyString(), any());

        mPersistFileManager.deletePersistFiles(new String[0]);
    }

    @Test
    public void REF_8430_UT_019_getPersistFilesList() throws Exception {
        String[] strArr = new String[0];
        when(mIFcaPersistFileServiceMock.getPersistFilesList(anyString())).thenReturn(strArr);

        assertArrayEquals(mPersistFileManager.getPersistFilesList(), strArr);
    }

    @Test(expected = PersistFileException.class)
    public void REF_8430_UT_020_getPersistFilesList_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaPersistFileServiceMock).
                getPersistFilesList(anyString());

        mPersistFileManager.getPersistFilesList();
    }
}
