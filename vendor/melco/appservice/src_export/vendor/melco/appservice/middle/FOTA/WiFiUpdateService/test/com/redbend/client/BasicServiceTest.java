package com.redbend.client;

import android.content.Context;
import android.content.res.AssetManager;
import android.os.Bundle;
import android.os.SystemProperties;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;

import org.junit.Before;
import org.junit.Test;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.mockito.BDDMockito;
import org.mockito.Mock;

import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static org.junit.Assert.*;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.doCallRealMethod;
import static org.powermock.api.mockito.PowerMockito.doReturn;
import static org.powermock.configuration.ConfigurationType.PowerMock;


@RunWith(PowerMockRunner.class)
@PrepareForTest({
        MelcoPL.class,
        BasicService.class,
        AssetManager.class
})
public class BasicServiceTest {
    @Rule
    public TemporaryFolder mTempFolder = new TemporaryFolder();

    @Rule
    public TemporaryFolder mTempAssetsFolder = new TemporaryFolder();

    @Mock
    private BasicService mockBasicService;

    @Mock
    protected Context mockContext;

    @Mock
    AssetManager mockAssetManager;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.mock(BasicService.class);
        PowerMockito.mock(Context.class);
        PowerMockito.mock(AssetManager.class);
    }

    private final UpdateTestFile[] NO_UPDATE_TEST_FILES = new UpdateTestFile[] {};
    private final UpdateTestFile[] NO_ASSERT_TEST_FILES = new UpdateTestFile[] {};

    final private String DELETE_FILES__METHOD_NAME = "deleteFiles";
    final private String ASSETS__METHOD_NAME = "m_assets";

    private String getAssetFilePath(String fname) {
        return mTempAssetsFolder.getRoot() + File.separator + fname;
    }

    private File getPathOnDevice() {
        return mTempFolder.getRoot();
    }

    private String getFilePathOnDevice(String fname) {
        return getPathOnDevice() + File.separator + fname;
    }

    private TemporaryFolder getTemporaryFolder(boolean bAssets) {
        return bAssets ? mTempAssetsFolder : mTempFolder;
    }

    private String getFilePath(String fname, boolean bAssets) {
        TemporaryFolder tmpFolder = getTemporaryFolder(bAssets);
        return tmpFolder.getRoot() + File.separator + fname;
    }

    private void do_init() {
        mockAssetManager = PowerMockito.mock(AssetManager.class);
        mockBasicService = PowerMockito.mock(BasicService.class);

        PowerMockito.when(MelcoPL.getFilesDir(mockContext)).thenReturn(getPathOnDevice());
    }

    private List<UpdateTestFile> _convertToUpdateTestFile(String[] files) {
        return _convertToUpdateTestFile(Arrays.asList(files));
    }

    private List<UpdateTestFile> _convertToUpdateTestFile(List<String> files) {
        ArrayList<UpdateTestFile> ret = new ArrayList<UpdateTestFile>();
        for (String file : files) {
            ret.add(new UpdateTestFile(file, ""));
        }
        return ret;
    }

    private boolean _createFiles(List<UpdateTestFile> files, boolean bAssets) {
        TemporaryFolder tmpFolder = getTemporaryFolder(bAssets);
        for (UpdateTestFile testFile : files) {
            try {
                File file = tmpFolder.newFile(testFile.mFileName);
                try(FileWriter writer = new FileWriter(file);) {
                    writer.append(testFile.mFileContent);
                    writer.append("\n");
                    writer.flush();
                }
                catch (IOException e) {
                    return false;
                }
            } catch (IOException e) {
                return false;
            }
        }
        return true;
    }

    private boolean _createAssetFiles(UpdateTestFile[] files) {
        List<UpdateTestFile> filesToCreateOnDevice = Arrays.asList(files);
        return _createFiles(filesToCreateOnDevice, true);
    }

    private boolean _createAssetFiles(List<UpdateTestFile> files) {
        return _createFiles(files, true);
    }

    private boolean _createFilesOnDevice(UpdateTestFile[] files) {
        List<UpdateTestFile> filesToCreateOnDevice = Arrays.asList(files);
        return _createFiles(filesToCreateOnDevice, false);
    }

    private boolean _createFilesOnDevice(List<UpdateTestFile> files) {
        return _createFiles(files, false);
    }

    private List<UpdateTestFile> _getFiles(boolean bAssets) {
        TemporaryFolder tmpFolder = getTemporaryFolder(bAssets);
        String[] testFiles = tmpFolder.getRoot().list();

        ArrayList<UpdateTestFile> ret = new ArrayList<UpdateTestFile>();

        for (String testFile : testFiles) {
            String fullFileName = getFilePath(testFile, bAssets);
            File file = new File(fullFileName);
            try (BufferedReader reader = new BufferedReader(new FileReader(file));) {
                String fileContent = reader.readLine();
                ret.add(new UpdateTestFile(testFile, fileContent));
            }
            catch (IOException e) {
                break;
            }
        }

        return ret;
    }

    private List<UpdateTestFile> _getFilesOnDevice() {
        return _getFiles(false);
    }

    private List<UpdateTestFile> _getAssetFiles() {
        return _getFiles(true);
    }

    private boolean _deleteFiles(File inDir, boolean FullCleanup) {
        do_init();
        BasicService service = new BasicService();
        try {
            Whitebox.invokeMethod(service, DELETE_FILES__METHOD_NAME, inDir, FullCleanup);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    private boolean _deleteFiles(boolean FullCleanup) {
        return _deleteFiles(mTempFolder.getRoot(), FullCleanup);
    }

    // { deleteFiles tests

    @Test
    public void deleteFiles_NullFolder_FullCleanUp() {
        assertTrue(_deleteFiles(null, true));
    }

    @Test
    public void deleteFiles_NullFolder_NotFullCleanUp() {
        assertTrue(_deleteFiles(null, false));
    }

    private boolean _deleteFiles_NoFilesWerePresentAndNoFilesRemoved(boolean FullCleanup) {
        List<UpdateTestFile> filesBefore = _getFilesOnDevice();
        if (!_deleteFiles(FullCleanup)) {
            return false;
        }
        List<UpdateTestFile> filesAfter = _getFilesOnDevice();
        boolean res = filesAfter.equals(filesBefore);
        return res; // nothing was changed (nothing to delete, folder was empty)
    }

    @Test
    public void deleteFiles_NoFilesWerePresentAndNoFilesRemoved_NotFullCleanUp() {
        assertTrue(_deleteFiles_NoFilesWerePresentAndNoFilesRemoved(false));
    }

    @Test
    public void deleteFiles_NoFilesWerePresentAndNoFilesRemoved_FullCleanUp() {
        assertTrue(_deleteFiles_NoFilesWerePresentAndNoFilesRemoved(true));
    }

    private boolean _deleteFiles_AllRequiredFilesWereRemoved(boolean FullCleanup) {
        do_init();

        List<UpdateTestFile> filesToCreateOnDevice = _convertToUpdateTestFile(BasicService.ASSET_FILES_FOR_DELETE);
        if (!_createFilesOnDevice(filesToCreateOnDevice)) {
            return false;
        }

        List<UpdateTestFile> filesForDelete = filesToCreateOnDevice;
        if (!_deleteFiles(FullCleanup)) {
            return false;
        }

        List<UpdateTestFile> filesAfterDelete = _getFilesOnDevice();
        for (UpdateTestFile fname : filesAfterDelete) {
            if (_contains(filesForDelete, fname)) {
                return false;
            }
        }
        return true;
    }

    @Test
    public void deleteFiles_AllRequiredFilesWereRemoved_NotFullCleanUp() {
        assertTrue(_deleteFiles_AllRequiredFilesWereRemoved(false));
    }

    @Test
    public void deleteFiles_AllRequiredFilesWereRemoved_FullCleanUp() {
        assertTrue(_deleteFiles_AllRequiredFilesWereRemoved(true));
    }

    private boolean _contains(List<UpdateTestFile> files, UpdateTestFile file) {
        boolean ret = files.stream().anyMatch(
                    o -> o.mFileName.equals(file.mFileName) && o.mFileContent.equals(file.mFileContent));
        return ret;
    }

    private boolean _checkFileDeleting(List<UpdateTestFile> filesAfterDelete, UpdateTestFile fn, boolean FullCleanup) {
        boolean res = _contains(filesAfterDelete, fn);
        return FullCleanup
                ? res == false // test file should be removed
                : res == true; // test file should be left
    }

    private boolean _deleteFiles_FileNotRequiredToBeDeletedWasNotRemovedAllRequredFilesWereRemoved(
            boolean FullCleanup) {
        do_init();

        UpdateTestFile fileNameMustBeLeftAfterDelete = new UpdateTestFile("test.txt");
        List<UpdateTestFile> filesToCreateOnDevice = _convertToUpdateTestFile(BasicService.ASSET_FILES_FOR_DELETE);
        filesToCreateOnDevice.add(fileNameMustBeLeftAfterDelete);
        if (!_createFilesOnDevice(filesToCreateOnDevice)) {
            return false;
        }

        List<UpdateTestFile> filesForDelete = _convertToUpdateTestFile(BasicService.ASSET_FILES_FOR_DELETE);
        if (!_deleteFiles(FullCleanup)) {
            return false;
        }

        List<UpdateTestFile> filesAfterDelete = _getFilesOnDevice();

        for (UpdateTestFile fname : filesAfterDelete) {
            boolean res = _contains(filesForDelete, fname);
            if (res) {
                return false;
            }
        }

        boolean res = _contains(filesAfterDelete, fileNameMustBeLeftAfterDelete);

        // test file should be deleted depends on FullCleanup value
        return _checkFileDeleting(filesAfterDelete, fileNameMustBeLeftAfterDelete, FullCleanup);
    }

    @Test
    public void deleteFiles_FileNotRequiredToBeDeletedWasNotRemovedAllRequredFilesWereRemoved_NotFullCleanUp() {
        assertTrue(_deleteFiles_FileNotRequiredToBeDeletedWasNotRemovedAllRequredFilesWereRemoved(false));
    }

    @Test
    public void deleteFiles_FileNotRequiredToBeDeletedWasNotRemovedAllRequredFilesWereRemoved_FullCleanUp() {
        assertTrue(_deleteFiles_FileNotRequiredToBeDeletedWasNotRemovedAllRequredFilesWereRemoved(true));
    }

    private boolean _deleteFiles_AllFilesNotRequiredToBeDeletedWereNotRemovedAllFilesRequredToBeDeletedWereRemoved(
            boolean FullCleanup) {
        do_init();

        UpdateTestFile fileNameMustBeLeftAfterDelete1 = new UpdateTestFile("test1.txt");
        UpdateTestFile fileNameMustBeLeftAfterDelete2 = new UpdateTestFile("test2.txt");
        List<UpdateTestFile> filesToCreateOnDevice = _convertToUpdateTestFile(BasicService.ASSET_FILES_FOR_DELETE);
        filesToCreateOnDevice.add(fileNameMustBeLeftAfterDelete1);
        filesToCreateOnDevice.add(fileNameMustBeLeftAfterDelete2);
        if (!_createFilesOnDevice(filesToCreateOnDevice)) {
            return false;
        }

        List<UpdateTestFile> filesForDelete = _convertToUpdateTestFile(BasicService.ASSET_FILES_FOR_DELETE);
        if (!_deleteFiles(FullCleanup)) {
            return false;
        }

        List<UpdateTestFile> filesAfterDelete = _getFilesOnDevice();
        for (UpdateTestFile fname : filesAfterDelete) {
            boolean res = _contains(filesForDelete, fname);
            if (res) {
                return false;
            }
        }

        // test file 1 should be deleted depends on FullCleanup value
        if (!_checkFileDeleting(filesAfterDelete, fileNameMustBeLeftAfterDelete1, FullCleanup)) {
            return false;
        }

        // test file 2 should be deleted depends on FullCleanup value
        if (!_checkFileDeleting(filesAfterDelete, fileNameMustBeLeftAfterDelete2, FullCleanup)) {
            return false;
        }
        return true;
    }

    @Test
    public void deleteFiles_AllFilesNotRequiredToBeDeletedWereNotRemovedAllFilesRequredToBeDeletedWereRemoved_FullCleanup() {
        assertTrue(_deleteFiles_AllFilesNotRequiredToBeDeletedWereNotRemovedAllFilesRequredToBeDeletedWereRemoved(true));
    }

    @Test
    public void deleteFiles_AllFilesNotRequiredToBeDeletedWereNotRemovedAllFilesRequredToBeDeletedWereRemoved_NotFullCleanup() {
        assertTrue(_deleteFiles_AllFilesNotRequiredToBeDeletedWereNotRemovedAllFilesRequredToBeDeletedWereRemoved(false));
    }
    // } deleteFiles tests

    // { createAssets tests

    private boolean _createAssets(UpdateTestFile[] assetsFiles) {

        Whitebox.setInternalState(mockBasicService, ASSETS__METHOD_NAME, mockAssetManager);

        if (!_createAssetFiles(assetsFiles)) {
            return false;
        }

        String[] assetsFileNames = new String[assetsFiles.length];
        try {
            for (int i = 0; i < assetsFiles.length; i++) {

                UpdateTestFile assetsFile = assetsFiles[i];
                assetsFileNames[i] = assetsFile.mFileName;

                final String assetsFilePath = getAssetFilePath(assetsFile.mFileName);
                final InputStream inputStream = new FileInputStream(assetsFilePath);
                PowerMockito.doReturn(inputStream).when(mockAssetManager).open(
                        BasicService.ASSETS_DIR + File.separator + assetsFile.mFileName);
            }
            PowerMockito.when(mockAssetManager.list(anyString())).thenReturn(assetsFileNames);
        } catch (IOException e) {
            return false;
        }

        return true;
    }

    private boolean _checkFilesOnDevice(List<UpdateTestFile> expectedfilesOnDevice) {
        List<UpdateTestFile> filesExistingOnDevice = _getFilesOnDevice();
        Collections.sort(expectedfilesOnDevice);
        Collections.sort(filesExistingOnDevice);
        return filesExistingOnDevice.equals(expectedfilesOnDevice);
    }

    private boolean _checkFilesOnDevice(UpdateTestFile[] expectedfilesOnDevice) {
        return _checkFilesOnDevice(Arrays.asList(expectedfilesOnDevice));
    }

    private boolean _invokeCreateAssets() {
        try {
            doCallRealMethod().when(mockBasicService).createAssets(anyObject());
            mockBasicService.createAssets(mockContext);
        } catch (IOException e) {
            return false;
        }

        return true;
    }

    // Tests according to plan CACAQ-14134_test_plan_Rev.C.xlsx

    @Test
    public void TestPlan_Test1() {
        do_init();

        // create asset files (no asset files)
        final UpdateTestFile[] assetsFiles = NO_ASSERT_TEST_FILES;
        assertTrue(_createAssets(assetsFiles));

        // create files on device (no files)
        final UpdateTestFile[] filesToCreateOnDevice = NO_UPDATE_TEST_FILES;
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device (no files is expected)
        final UpdateTestFile[] filesExpectedOnDevice = NO_UPDATE_TEST_FILES;
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test2() {
        do_init();

        // create asset files (no asset files)
        final UpdateTestFile[] assetsFiles = NO_ASSERT_TEST_FILES;
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "test.txt", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "test.txt", "2" )
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test3() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile( "test.txt", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "test.txt", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "test.txt", "1" )
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test4() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile( "test.txt", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device (no files)
        final UpdateTestFile[] filesToCreateOnDevice = NO_UPDATE_TEST_FILES;
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "test.txt", "1" )
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test5() {
        do_init();

        // create asset files (no asset files)
        final UpdateTestFile[] assetsFiles = NO_ASSERT_TEST_FILES;
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "tree.xml", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "tree.xml", "2" )
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test6() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile( "tree.xml", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "tree.xml", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "tree.xml", "2" )
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test7() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile( "tree.xml", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device (no files)
        final UpdateTestFile[] filesToCreateOnDevice = NO_UPDATE_TEST_FILES;
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "tree.xml", "1" )
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test8() {
        do_init();

        // create asset files (no asset files)
        final UpdateTestFile[] assetsFiles = NO_ASSERT_TEST_FILES;
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "test1.txt", "2"),
                new UpdateTestFile( "test2.txt", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "test1.txt", "2" ),
                new UpdateTestFile( "test2.txt", "2" )
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test9() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile( "test1.txt", "1"),
                new UpdateTestFile( "test2.txt", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "test1.txt", "2"),
                new UpdateTestFile( "test2.txt", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "test1.txt", "1" ),
                new UpdateTestFile( "test2.txt", "1" )
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }


    @Test
    public void TestPlan_Test10() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile( "test1.txt", "1"),
                new UpdateTestFile( "test2.txt", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device (no files)
        final UpdateTestFile[] filesToCreateOnDevice = NO_UPDATE_TEST_FILES;
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "test1.txt", "1" ),
                new UpdateTestFile( "test2.txt", "1" )
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test11() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile( "tree.xml.txt", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device (no files)
        final UpdateTestFile[] filesToCreateOnDevice = NO_UPDATE_TEST_FILES;
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = NO_UPDATE_TEST_FILES;
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test12() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile( "tree.xml.txt", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "tree.xml.txt", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = NO_UPDATE_TEST_FILES;
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test13() {
        do_init();

        // create asset files (no asset files)
        final UpdateTestFile[] assetsFiles = NO_ASSERT_TEST_FILES;
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
                new UpdateTestFile( "tree.xml.txt", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = NO_UPDATE_TEST_FILES;
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test14() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile("tree.xml", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
            new UpdateTestFile("L0.DEV_FCA_ROOT_CA.pem", "2"),
                    new UpdateTestFile("before_dm_conditions.xml", "2"),
                    new UpdateTestFile("cauth.bks", "2"),
                    new UpdateTestFile("dma_config.txt", "2"),
                    new UpdateTestFile("melcoca.bks", "2"),
                    new UpdateTestFile("tree.xml.txt", "2"),
                    new UpdateTestFile("tree.xml", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile("tree.xml", "2")
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test15() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile("L0.DEV_FCA_ROOT_CA.pem", "1"),
                new UpdateTestFile("before_dm_conditions.xml", "1"),
                new UpdateTestFile("cauth.bks", "1"),
                new UpdateTestFile("dma_config.txt", "1"),
                new UpdateTestFile("melcoca.bks", "1"),
                new UpdateTestFile("tree.xml.txt", "1"),
                new UpdateTestFile("tree.xml", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
                new UpdateTestFile("L0.DEV_FCA_ROOT_CA.pem", "2"),
                new UpdateTestFile("before_dm_conditions.xml", "2"),
                new UpdateTestFile("cauth.bks", "2"),
                new UpdateTestFile("dma_config.txt", "2"),
                new UpdateTestFile("melcoca.bks", "2"),
                new UpdateTestFile("tree.xml.txt", "2"),
                new UpdateTestFile("tree.xml", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile("L0.DEV_FCA_ROOT_CA.pem", "1"),
                new UpdateTestFile("before_dm_conditions.xml", "1"),
                new UpdateTestFile("cauth.bks", "1"),
                new UpdateTestFile("dma_config.txt", "1"),
                new UpdateTestFile("melcoca.bks", "1"),
                new UpdateTestFile("tree.xml", "2")
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test16() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile("L0.DEV_FCA_ROOT_CA.pem", "1"),
                new UpdateTestFile("before_dm_conditions.xml", "1"),
                new UpdateTestFile("cauth.bks", "1"),
                new UpdateTestFile("dma_config.txt", "1"),
                new UpdateTestFile("melcoca.bks", "1"),
                new UpdateTestFile("tree.xml.txt", "1"),
                new UpdateTestFile("tree.xml", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
                new UpdateTestFile("tree.xml", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile("L0.DEV_FCA_ROOT_CA.pem", "1"),
                new UpdateTestFile("before_dm_conditions.xml", "1"),
                new UpdateTestFile("cauth.bks", "1"),
                new UpdateTestFile("dma_config.txt", "1"),
                new UpdateTestFile("melcoca.bks", "1"),
                new UpdateTestFile("tree.xml", "2")
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    @Test
    public void TestPlan_Test17() {
        do_init();

        // create asset files
        final UpdateTestFile[] assetsFiles = new UpdateTestFile[] {
                new UpdateTestFile("dma_config.txt", "1"),
                new UpdateTestFile("L1.pem", "1"),
                new UpdateTestFile("L2.pem", "1")
        };
        assertTrue(_createAssets(assetsFiles));

        // create files on device
        final UpdateTestFile[] filesToCreateOnDevice = new UpdateTestFile[] {
                new UpdateTestFile("L0.DEV_FCA_ROOT_CA.pem", "2"),
                new UpdateTestFile("dma_config.txt", "2")
        };
        assertTrue(_createFilesOnDevice(filesToCreateOnDevice));

        // invoke real method for testing
        assertTrue(_invokeCreateAssets());

        // check existing files on the device
        final UpdateTestFile[] filesExpectedOnDevice = new UpdateTestFile[] {
                new UpdateTestFile("dma_config.txt", "1"),
                new UpdateTestFile("L1.pem", "1"),
                new UpdateTestFile("L2.pem", "1")
        };
        assertTrue(_checkFilesOnDevice(filesExpectedOnDevice));
    }

    // } createAssets tests

}