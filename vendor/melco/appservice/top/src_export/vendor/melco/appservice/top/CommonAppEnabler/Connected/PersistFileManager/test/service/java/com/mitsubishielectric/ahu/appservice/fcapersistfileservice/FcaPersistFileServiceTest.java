/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcapersistfileservice;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Binder;

import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcapersistfileserviceinterface.IFcaPersistFileService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.MockRepository;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames =
        {"com.mitsubishielectric.ahu.appservice.fcapersistfileservice.FcaPersistFileService*",
        "com.mitsubishielectric.ahu.appservice.fcapersistfileserviceinterface.IFcaPersistFileService*"},
        value = {MLog.class, Binder.class, ContextWrapper.class, FcaPersistFileService.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FcaPersistFileServiceTest {

    private static final String CONTEXT_FIELD_NAME = "mContext";
    private static final String SAM_STATUS_FIELD_NAME = "mSamStatus";
    private static final String SAM_STATUS_RECEIVED_FIELD_NAME = "mSamStatusReceived";

    /*
     * To work with fs, should put this relative path FOLDER_NAME_PERSIST, since in the source
     * code the absolute path is specified, which is why we do not get permission to create
     * files by absolute path on the host
     */
    private static final String FOLDER_NAME_PERSIST = "data/vendor/persist-2nd-party-app/";
    private static final String PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.fcapersistfileservice";
    private static final String SLASH_SYMBOL = "/";
    private static final String PERSIST_FILE_NAME = "test.txt";
    private static final String EMPTY_STRING = "";

    private static final String DATA_FOLDER_NAME = "data";

    private static final byte[] DATA = {0x00, 0x00, 0x00, 0x00, 0x00};

    @Mock private Context mContextMock;
    @Mock private Intent mIntentMock;
    @Mock private IntentFilter mIntentFilterMock;

    @Captor private ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;

    private FcaPersistFileService mFcaPersistFileService;

    /*
     * for valid execution of all tests, should remove the data directory from the root
     * of the Connected, if it exists
     */
    @BeforeClass
    public static void removeDataFolderIfExists() {
        File dataDir = new File(DATA_FOLDER_NAME);
        if (dataDir.exists()) {
            recursivelyRemoveDataFolder(dataDir);
        }
    }

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructorsDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ContextWrapper.class));

        mockStatic(MLog.class);

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(IntentFilter.class).withAnyArguments().thenReturn(mIntentFilterMock);

        mFcaPersistFileService = new FcaPersistFileService();
    }

    private void verifyOnReceive(boolean samStatus, boolean samStatusReceived) {
        assertEquals(Whitebox.getInternalState(mFcaPersistFileService, SAM_STATUS_FIELD_NAME),
                samStatus);
        assertEquals(Whitebox.getInternalState(mFcaPersistFileService,
                SAM_STATUS_RECEIVED_FIELD_NAME), samStatusReceived);
    }

    private BroadcastReceiver captureOfBroadcastReceiver() {
        FcaPersistFileService serviceSpy = spy(mFcaPersistFileService);
        serviceSpy.onCreate();
        verify(serviceSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
        return mBroadcastReceiverCaptor.getValue();
    }

    private IFcaPersistFileService.Stub getBinder() {
        Whitebox.setInternalState(mFcaPersistFileService, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        return (IFcaPersistFileService.Stub)mFcaPersistFileService.onBind(mIntentMock);
    }

    private void removeDataFolder() {
        MockRepository.remove(File.class); // reset mock whenNew for File.class
        recursivelyRemoveDataFolder(new File(DATA_FOLDER_NAME));
    }

    private static void recursivelyRemoveDataFolder(File path) {
        File[] allContents = path.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                recursivelyRemoveDataFolder(file);
            }
        }

        path.delete();
    }

    private void writePersistFile(IFcaPersistFileService.Stub binder) throws Exception {
        final String absFilePath =
                FOLDER_NAME_PERSIST + PACKAGE_NAME + SLASH_SYMBOL + PERSIST_FILE_NAME;

        mockFileConstructorBehavior(absFilePath);

        binder.writePersistFiles(PACKAGE_NAME, absFilePath, DATA);
    }

    private void mockPathsBehavior() {
        Path path = Paths.get(FOLDER_NAME_PERSIST + PACKAGE_NAME);
        mockStatic(Paths.class);
        when(Paths.get(anyString())).thenReturn(path);
    }

    private File mockFileConstructorBehavior(String filePath) throws Exception {
        File fileSpy = spy(new File(filePath));
        whenNew(File.class).withAnyArguments().thenReturn(fileSpy);
        return fileSpy;
    }

    @Test
    public void REF_8431_UT_001_onBind() {
        FcaPersistFileService serviceSpy = spy(FcaPersistFileService.class);
        Whitebox.setInternalState(serviceSpy, CONTEXT_FIELD_NAME, mContextMock);

        assertNotNull(serviceSpy.onBind(mIntentMock));
        verify(serviceSpy).sendBroadcast(mIntentMock);
    }

    @Test
    public void REF_8431_UT_002_onBind_samStatusReceived() {
        FcaPersistFileService serviceSpy = spy(FcaPersistFileService.class);
        Whitebox.setInternalState(serviceSpy, SAM_STATUS_RECEIVED_FIELD_NAME, true);

        assertNotNull(mFcaPersistFileService.onBind(mIntentMock));
        verify(serviceSpy, never()).sendBroadcast(mIntentMock);
    }

    @Test
    public void REF_8431_UT_003_onBind_samStatusNotReceived_butContextIsNull() {
        FcaPersistFileService serviceSpy = spy(FcaPersistFileService.class);

        assertNotNull(mFcaPersistFileService.onBind(mIntentMock));
        verify(serviceSpy, never()).sendBroadcast(mIntentMock);
    }

    @Test
    public void REF_8431_UT_004_onStartCommand() {
        assertEquals(mFcaPersistFileService.onStartCommand(mIntentMock,
                Service.START_FLAG_RETRY, 0), Service.START_STICKY);
    }

    @Test
    public void REF_8431_UT_005_onCreate() {
        FcaPersistFileService serviceSpy = spy(FcaPersistFileService.class);
        serviceSpy.onCreate();

        verifyStatic(MLog.class);
        MLog.initialize(FcaPersistFileServiceLog.FUNC_ID,
                FcaPersistFileServiceLog.logMessageFormats);
        verify(serviceSpy).registerReceiver(any(), any(),
                eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
    }

    @Test
    public void REF_8431_UT_006_onDestroy() {
        FcaPersistFileService serviceSpy = spy(FcaPersistFileService.class);
        serviceSpy.onDestroy();

        verifyStatic(MLog.class);
        MLog.terminate(FcaPersistFileServiceLog.FUNC_ID);
        verify(serviceSpy).unregisterReceiver(any());
    }

    @Test
    public void REF_8431_UT_007_onReceive_hasExtra_samEnabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(true);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceive(true, true);
    }

    @Test
    public void REF_8431_UT_008_onReceive_hasExtra_samDisabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceive(false, true);
    }

    @Test
    public void REF_8431_UT_009_onReceive_hasNoExtra() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceive(false, false);
    }

    @Test
    public void REF_8431_UT_010_onReceive_intentNull() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        receiver.onReceive(null, null);

        verifyOnReceive(false, false);
    }

    @Test
    public void REF_8431_UT_011_writePersistFiles_success() throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        final String absFilePath =
                FOLDER_NAME_PERSIST + PACKAGE_NAME + SLASH_SYMBOL + PERSIST_FILE_NAME;

        File fileSpy = mockFileConstructorBehavior(absFilePath);

        assertTrue(binder.writePersistFiles(PACKAGE_NAME, absFilePath, DATA));
        // coverage when dir and file already created
        byte[] data1 = {0x01, 0x02};
        assertTrue(binder.writePersistFiles(PACKAGE_NAME, absFilePath, data1));

        assertTrue(fileSpy.exists());
        assertArrayEquals(Files.readAllBytes(fileSpy.toPath()), data1);

        removeDataFolder();
    }

    @Test
    public void REF_8431_UT_012_writePersistFiles_invalidRelativeFilePath_withoutFile()
            throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        final String absFilePath = FOLDER_NAME_PERSIST + PACKAGE_NAME + SLASH_SYMBOL;

        assertFalse(binder.writePersistFiles(PACKAGE_NAME, absFilePath, DATA));

        File file = new File(absFilePath);
        assertFalse(file.exists());
    }

    @Test
    public void REF_8431_UT_013_writePersistFiles_invalidRelativeFilePath_withoutPackage()
            throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        final String absFilePath = FOLDER_NAME_PERSIST;

        assertFalse(binder.writePersistFiles(PACKAGE_NAME, absFilePath, DATA));

        File file = new File(absFilePath);
        assertFalse(file.exists());
    }

    @Test
    public void REF_8431_UT_014_writePersistFiles_failedMkDir() throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        final String absFilePath =
                FOLDER_NAME_PERSIST + PACKAGE_NAME + SLASH_SYMBOL + PERSIST_FILE_NAME;

        File fileSpy = mockFileConstructorBehavior(SLASH_SYMBOL + absFilePath);
        File fileMock = mock(File.class);
        when(fileSpy.getParentFile()).thenReturn(fileMock);
        when(fileMock.exists()).thenReturn(false);
        when(fileMock.mkdirs()).thenReturn(false);

        assertFalse(binder.writePersistFiles(PACKAGE_NAME, absFilePath, DATA));
    }

    @Test
    public void REF_8431_UT_015_writePersistFiles_failedCreateNewFile() throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        final String absFilePath =
                FOLDER_NAME_PERSIST + PACKAGE_NAME + SLASH_SYMBOL + PERSIST_FILE_NAME;

        File fileSpy = mockFileConstructorBehavior(absFilePath);
        /*
         * mock because in the source code createNewFile never returns false
         * because it only returns false when the file already exists
         */
        doReturn(false).when(fileSpy).createNewFile();

        assertFalse(binder.writePersistFiles(PACKAGE_NAME, absFilePath, DATA));
        assertFalse(fileSpy.exists());

        removeDataFolder();
    }

    @Test
    public void REF_8431_UT_016_writePersistFiles_IOException() throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        final String absFilePath =
                FOLDER_NAME_PERSIST + PACKAGE_NAME + SLASH_SYMBOL + PERSIST_FILE_NAME;

        File fileSpy = mockFileConstructorBehavior(absFilePath);

        doThrow(IOException.class).when(fileSpy).createNewFile();

        assertFalse(binder.writePersistFiles(PACKAGE_NAME, absFilePath, DATA));
        assertFalse(fileSpy.exists());

        removeDataFolder();
    }

    @Test
    public void REF_8431_UT_017_retrievePersistFiles_success() throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        writePersistFile(binder);

        assertArrayEquals(binder.retrievePersistFiles(PACKAGE_NAME, PERSIST_FILE_NAME), DATA);
        removeDataFolder();
    }

    @Test
    public void REF_8431_UT_018_retrievePersistFiles_fileNotFound() throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        removeDataFolder();
        mockFileConstructorBehavior(FOLDER_NAME_PERSIST);

        assertNull(binder.retrievePersistFiles(PACKAGE_NAME, PERSIST_FILE_NAME));
    }

    @Test
    public void REF_8431_UT_019_retrievePersistFiles_IOException() throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        writePersistFile(binder);

        mockStatic(Files.class);
        PowerMockito.doThrow(new IOException()).when(Files.class);
        Files.readAllBytes(any());

        assertNull(binder.retrievePersistFiles(PACKAGE_NAME, PERSIST_FILE_NAME));

        removeDataFolder();
    }

    @Test
    public void REF_8431_UT_020_deletePersistFiles() throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        File file = new File(FOLDER_NAME_PERSIST + PACKAGE_NAME + SLASH_SYMBOL + PERSIST_FILE_NAME);

        String[] strArr = {PERSIST_FILE_NAME};

        writePersistFile(binder);
        assertTrue(file.exists());

        assertTrue(binder.deletePersistFiles(PACKAGE_NAME, strArr));
        assertFalse(file.exists());

        removeDataFolder();
    }

    @Test
    public void REF_8431_UT_021_deletePersistFiles_fileNotFound() throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        String[] strArr = {EMPTY_STRING};

        assertFalse(binder.deletePersistFiles(PACKAGE_NAME, strArr));
    }

    @Test
    public void REF_8431_UT_022_getPersistFilesList() throws Exception {
        FcaPersistFileService serviceSpy = spy(FcaPersistFileService.class);
        Whitebox.setInternalState(serviceSpy, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        IFcaPersistFileService.Stub binder =
                (IFcaPersistFileService.Stub)serviceSpy.onBind(mIntentMock);

        writePersistFile(binder);

        mockPathsBehavior();

        String[] expectedRes = {PERSIST_FILE_NAME};
        assertArrayEquals(binder.getPersistFilesList(PACKAGE_NAME), expectedRes);
        verify(serviceSpy).enforceCallingPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PERSISTFILE_READ_LOW",
                "getPersistFilesList()");

        removeDataFolder();
    }

    @Test
    public void REF_8431_UT_023_getPersistFilesList_persistDirIsEmpty() throws Exception {
        FcaPersistFileService serviceSpy = spy(FcaPersistFileService.class);
        Whitebox.setInternalState(serviceSpy, SAM_STATUS_FIELD_NAME, true);
        Whitebox.setInternalState(serviceSpy, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        IFcaPersistFileService.Stub binder =
                (IFcaPersistFileService.Stub)serviceSpy.onBind(mIntentMock);

        mockPathsBehavior();

        String[] expectedRes = {};
        assertArrayEquals(binder.getPersistFilesList(PACKAGE_NAME), expectedRes);
        verify(serviceSpy, never()).enforceCallingPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PERSISTFILE_READ_LOW",
                "getPersistFilesList()");
    }

    @Test
    public void REF_8431_UT_024_getPersistFilesList_IOException() throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        mockPathsBehavior();

        mockStatic(Files.class);
        PowerMockito.doThrow(new IOException()).when(Files.class);
        Files.walk(any());

        String[] expectedRes = {};
        assertArrayEquals(binder.getPersistFilesList(PACKAGE_NAME), expectedRes);
    }

    @Test
    public void REF_8431_UT_025_writePersistFiles_dataNull() throws Exception {
        IFcaPersistFileService.Stub binder = getBinder();

        assertFalse(binder.writePersistFiles(PACKAGE_NAME, DATA_FOLDER_NAME, null));
    }
}
