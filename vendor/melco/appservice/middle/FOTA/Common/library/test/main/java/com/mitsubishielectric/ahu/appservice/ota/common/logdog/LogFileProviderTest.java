/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.logdog;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static junit.framework.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.validateMockitoUsage;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Files.class, LogFileProvider.class, Path.class,
        Paths.class, CommonLog.class, Stream.class, Pattern.class, Matcher.class})
public class LogFileProviderTest {
    public static final String REDBEND_LOG_DIR_PATH = "/data/vendor/ota";
    public static final String LOGDOG_FILE_COLLECTION_DIR_PATH = "/dev/vendor/logdogcollect/wifiupdatelogger";
    @Rule public TemporaryFolder mTempFolder = new TemporaryFolder();
    @Mock private OnLogsWriteSuccessListener listener;
    @Mock private Path mockPath;
    @Mock private List<Path> mockList;
    @Mock private Stream<Path> mockListStream;
    @Mock private Path mockRootPath;
    @Mock private Path mockVdmPath;
    private String mRBLogsRootFolder;
    private String mLogdogDirPath;
    private LogFileProvider mLogFileProvider;
    private Pattern pattern = Pattern.compile("^vdm.*\\.log$");

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mockStatic(Paths.class);
        mockStatic(Files.class);
        mockStatic(CommonLog.class);
        mockStatic(Stream.class);
        PowerMockito.when(Paths.get(mRBLogsRootFolder)).thenReturn(mockRootPath);
        PowerMockito.when(Paths.get(mRBLogsRootFolder + "/vdm.log")).thenReturn(mockVdmPath);
        String mTestFolderRoot = mTempFolder.getRoot().getPath();
        mRBLogsRootFolder = mTestFolderRoot + REDBEND_LOG_DIR_PATH;
        mLogdogDirPath = mTestFolderRoot + LOGDOG_FILE_COLLECTION_DIR_PATH;
        mLogFileProvider = new LogFileProvider(mTestFolderRoot, listener);
    }

    @Test
    public void addFileToBackup(){
        Mockito.when(Paths.get(anyString())).thenReturn(mockPath);
        mockList.add(mockPath);
        verify(mockList).add(mockPath);
        validateMockitoUsage();
    }

    @Test
    public void copyLogs_with_addFile(){
        PowerMockito.when(Paths.get(mRBLogsRootFolder)).thenReturn(mockRootPath);
        PowerMockito.when(Paths.get(mRBLogsRootFolder + "/vdm.log")).thenReturn(mockVdmPath);
        mLogFileProvider.addFileToBackup(mRBLogsRootFolder + "/vdm.log");
        mLogFileProvider.copyLogs(0);
        verify(listener).onWriteSuccess(0);
        validateMockitoUsage();
    }


    @Test
    public void copyLogs_copyIOException(){
        PowerMockito.when(Paths.get(mRBLogsRootFolder + "/vdm.log")).thenReturn(mockVdmPath);
        mockStatic(StandardCopyOption.class);
        try {
            PowerMockito.when(Files.copy(any(Path.class), any(Path.class), any(StandardCopyOption.class))).thenThrow(new IOException());
        } catch (IOException e) {
            assertNotNull(e);
        }
        mLogFileProvider.addFileToBackup(mRBLogsRootFolder + "/vdm.log");
        mLogFileProvider.copyLogs(0);
        validateMockitoUsage();
    }

    @Test
    public void copy_createDirectoriesIOException(){
        try {
            Mockito.when(Files.createDirectories(any())).thenThrow(new IOException());
        } catch (IOException e) {
            assertNotNull(e);
        }
        mLogFileProvider.copyLogs(0);
        validateMockitoUsage();
    }

    @Test
    public void addFilesToBackupIOException(){
        PowerMockito.when(Paths.get(anyString())).thenReturn(mockPath);
        try {
            PowerMockito.when(Files.walk(mockPath,1)).thenThrow(new IOException());
        } catch (IOException e) {
            assertNotNull(e);
        }
        mLogFileProvider.addFilesToBackup(mRBLogsRootFolder, pattern);
        validateMockitoUsage();
    }

    @Test
    public void addFilesToBackup() throws Exception {

        //return mockRootPath path when we get dir path
        PowerMockito.when(Paths.get(mLogdogDirPath)).thenReturn(mockRootPath);

        //mockVdmPath when we get the file in base dir
        PowerMockito.when(Paths.get(mLogdogDirPath + "/vdm.log")).thenReturn(mockVdmPath);

        //create string mock object for pattern checking
        String regexPart = PowerMockito.mock(String.class);

        //return true when we check isRegularFile
        PowerMockito.when(Files.isRegularFile(mockVdmPath)).thenReturn(true);

        //path mocking from defining as path to string meaning
        when(mockVdmPath.getFileName()).thenReturn(mockPath);
        when(mockPath.toString()).thenReturn(regexPart);

        //create pattern and matcher mock objects for pattern checking
        Pattern pattern = PowerMockito.mock(Pattern.class);
        Matcher matcher = PowerMockito.mock(Matcher.class);

        //return mather and then true value after pattern checking
        when(pattern.matcher(regexPart)).thenReturn(matcher);
        when(matcher.matches()).thenReturn(true);
        Path path = Paths.get(mLogdogDirPath + "/vdm.log");

        //creating list of the paths for filter checking
        List<Path> list = Arrays.asList(path, path);
        Stream<Path> pathStream = list.stream();

        //return stream of path when we get all files in base dir with depth 1
        PowerMockito.when(Files.walk(Paths.get(mLogdogDirPath), 1)).thenReturn(pathStream);

        //return stream of paths when we are filtering first stream
        when(mockListStream.filter(any())).thenReturn(mockListStream);

        //run the addFilesToBackup function from the beginning
        mLogFileProvider.addFilesToBackup(mLogdogDirPath, pattern);
        validateMockitoUsage();
    }
}