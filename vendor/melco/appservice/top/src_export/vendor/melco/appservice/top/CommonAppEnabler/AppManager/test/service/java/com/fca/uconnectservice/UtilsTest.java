/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import static android.content.ClipDescription.MIMETYPE_TEXT_URILIST;

import static com.fca.uconnectservice.Utils.CREATE_HANDLER;
import static com.fca.uconnectservice.Utils.CREATE_MESSAGE;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;

import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

@PrepareForTest({
        Binder.class,
        Bundle.class,
        Handler.class,
        Message.class,
        MessageDigest.class,
        Messenger.class,
        MLog.class,
        PackageManagerApi.class,
        Utils.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
public class UtilsTest {

    private static final String SHA_256 = "SHA-256";

    private static final String EMPTY_STRING = "";

    private static final String SOME_STRING = "someString";

    private final static String SHA_256_OF_SOME_STRING =
            "6F0416D8003DE967A2AF13A93F47AAEDED2885E4B6911690D84C384B80A6E56F";

    private final static String SHA_256_OF_AN_EMPTY_INPUT =
            "E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855";

    private final static String TEST_FILE_PATH = "build/testFile.tst";

    private final static String PACKAGE_NAME = "packageName";

    /**
     * This hash was calculated for file of size 65536 which first bytes
     * are content of "someString" and other ones are zeroes.
     * Such approach was used to satisfy
     * a hash calculation issue in {@link com.fca.uconnectservice.Utils#getFileHash(String)}.
     * TODO: See MRL-76970 for details.
     * As the actual test file contains only "someString" its hash should be equal to
     * "someString"'s one.
     */
    private final static String SHA_256_OF_TEST_FILE =
            "5A7D6322D0BD6FBF887DEDC6EC8E40363CDC19ABC6718F00AC24ECD973BC2CBA";

    private static final int REQUEST_CODE = 42;

    private static final int REQUEST_CODE_NEGATIVE = REQUEST_CODE * -1;

    private static final int ARG_1 = 12345;

    private static final int ARG_2 = 54321;

    @Mock private PackageManagerApi mPackageManagerApiMock;

    @Mock private Messenger mMessengerMock;

    @Mock private Message mMessageMock;

    private Bundle mBundleMock;

    @Mock private Handler mHandlerMock;

    @Mock private Context mContextMock;

    @Mock private PackageManager mPackageManagerMock;

    private File mTestFile;

    @Before
    public void before() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Bundle.class));

        mBundleMock = mock(Bundle.class);

        mockStatic(MLog.class);

        whenNew(Message.class).withNoArguments().thenReturn(mMessageMock);
        whenNew(PackageManagerApi.class).withNoArguments().thenReturn(mPackageManagerApiMock);
        whenNew(Handler.class).withNoArguments().thenReturn(mHandlerMock);
        when(mHandlerMock.obtainMessage(anyInt())).thenReturn(mMessageMock);
        when(mContextMock.getPackageManager()).thenReturn(mPackageManagerMock);

        mTestFile = createTestFile(SOME_STRING);
    }

    @After
    public void after() {
        mTestFile.delete();
    }

    @Test
    public void REF_30228_UT_001_getFileContentRaw_file_does_not_exist() {
        mTestFile.delete();

        assertNull(Utils.getFileContentRaw(mTestFile));
    }

    @Test
    public void REF_30228_UT_002_getFileContentRaw ()  {
        // Utils#getFileContentRaw(File) appends '\n' to each line it has read.
        assertEquals(SOME_STRING + '\n', Utils.getFileContentRaw(mTestFile));
    }

    @Test
    public void REF_30228_UT_003_getFileContentRaw_securityException() {
        setupGetFileContentRawToThrow(SecurityException.class);

        assertNull(Utils.getFileContentRaw(mTestFile));
    }

    @Test
    public void REF_30228_UT_004_getFileContentRaw_ioException() {
        setupGetFileContentRawToThrow(IOException.class);

        assertNull(Utils.getFileContentRaw(mTestFile));
    }

    @Test
    public void REF_30228_UT_005_sendMessage_create_handler_data_is_null() {
        verifySendMessage(mMessengerMock, null, REQUEST_CODE, ARG_1, ARG_2, CREATE_HANDLER);
    }

    @Test
    public void REF_30228_UT_006_sendMessage_create_message_data_is_null() {
        verifySendMessage(mMessengerMock, null, REQUEST_CODE, ARG_1, ARG_2, CREATE_MESSAGE);
    }

    @Test
    public void REF_30228_UT_007_sendMessage_create_message() {
        verifySendMessage(mMessengerMock, mBundleMock, REQUEST_CODE, ARG_1, ARG_2, CREATE_MESSAGE);
    }

    @Test
    public void REF_30228_UT_008_sendMessage_create_handler() {
        verifySendMessage(mMessengerMock, mBundleMock, REQUEST_CODE, ARG_1, ARG_2, CREATE_HANDLER);
    }

    @Test
    public void REF_30228_UT_009_sendMessage_unknown_flag() {
        verifySendMessage(mMessengerMock, mBundleMock, REQUEST_CODE, ARG_1, ARG_2,
                Integer.MIN_VALUE);
    }

    @Test
    public void REF_30228_UT_010_sendMessage_create_message_both_args_are_same() {
        verifySendMessage(mMessengerMock, mBundleMock, REQUEST_CODE, ARG_2, ARG_2, CREATE_MESSAGE);
    }

    @Test
    public void REF_30228_UT_011_sendMessage_create_handler_both_args_are_same() {
        verifySendMessage(mMessengerMock, mBundleMock, REQUEST_CODE, ARG_2, ARG_2, CREATE_HANDLER);
    }

    @Test
    public void REF_30228_UT_012_sendMessage_create_message_negative_request_code() {
        verifySendMessage(mMessengerMock, mBundleMock, REQUEST_CODE_NEGATIVE, ARG_1, ARG_2,
                CREATE_MESSAGE);
    }

    @Test
    public void REF_30228_UT_013_sendMessage_create_handler_negative_request_code() {
        verifySendMessage(mMessengerMock, mBundleMock, REQUEST_CODE_NEGATIVE, ARG_1, ARG_2,
                CREATE_HANDLER);
    }

    @Test
    public void REF_30228_UT_014_sendMessage_create_message_remoteException()
            throws RemoteException {
        doThrow(new RemoteException()).when(mMessengerMock).send(mMessageMock);

        Utils.sendMessage(mMessengerMock, mBundleMock, REQUEST_CODE, ARG_1, ARG_2, CREATE_MESSAGE);

        /*
         * If we got here, the verification part is passed, as no RemoteException was propagated
         * from Utils.sendMessage to here.
         */
    }

    @Test
    public void REF_30228_UT_015_sendMessage_create_handler_remoteException()
            throws RemoteException {
        doThrow(new RemoteException()).when(mMessengerMock).send(mMessageMock);

        Utils.sendMessage(mMessengerMock, mBundleMock, REQUEST_CODE, ARG_1, ARG_2, CREATE_HANDLER);

        /*
         * If we got here, the verification part is passed, as no RemoteException was propagated
         * from Utils.sendMessage to here.
         */
    }

    @Test
    public void REF_30228_UT_016_getFileHash() throws IOException {
        assertEquals(SHA_256_OF_TEST_FILE, Utils.getFileHash(TEST_FILE_PATH));
    }

    @Test
    public void REF_30228_UT_017_getFileHash_ioException() throws Exception {
        FileInputStream iStreamMock = mock(FileInputStream.class);
        whenNew(FileInputStream.class).withAnyArguments().thenReturn(iStreamMock);
        when(iStreamMock.read(any(byte[].class))).thenThrow(IOException.class);

        assertEquals(EMPTY_STRING, Utils.getFileHash(TEST_FILE_PATH));
    }

    @Test
    public void REF_30228_UT_018_getFileHash_noSuchAlgorithmException() {
        try {
            mockStatic(MessageDigest.class);
            when(MessageDigest.getInstance(SHA_256)).thenThrow(NoSuchAlgorithmException.class);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }

        assertEquals(EMPTY_STRING, Utils.getFileHash(TEST_FILE_PATH));
    }

    @Test
    public void REF_30228_UT_019_getFileHash_file_does_not_exist() {
        mTestFile.delete();

        assertEquals(EMPTY_STRING, Utils.getFileHash(TEST_FILE_PATH));
    }

    @Test
    public void REF_30228_UT_020_getFileHash_file_is_empty() throws NoSuchAlgorithmException {
        mTestFile = createTestFile("");

        assertEquals(SHA_256_OF_AN_EMPTY_INPUT, Utils.getFileHash(TEST_FILE_PATH));
    }

    @Test
    public void REF_30228_UT_021_getFileHash_bytes_overload() {
        byte[] input = new byte[] {0x01, 0x02, 0x03, 0x04, 0x0A, 0x0B, 0x0C, 0x0E, 0x0F};
        String expected = "010203040A0B0C0E0F";

        assertEquals(expected, Utils.getFileHash(input));
    }

    @Test
    public void REF_30228_UT_022_getFileHash_bytes_overload_empty_arg() {
        assertEquals(EMPTY_STRING, Utils.getFileHash(new byte[] {}));
    }

    @Test
    public void REF_30228_UT_023_apkHashMatch_true() {
        when(mPackageManagerApiMock.launchingApkPath(PACKAGE_NAME)).thenReturn(TEST_FILE_PATH);

        // TODO: see the MRL-76970; resolving the ticket may require replacing SHA_256_OF_TEST_FILE
        // with SHA_256_OF_SOME_STRING
        assertTrue(Utils.apkHashMatch(PACKAGE_NAME, SHA_256_OF_TEST_FILE));
    }

    @Test
    public void REF_30228_UT_024_apkHashMatch_path_is_empty() {
        when(mPackageManagerApiMock.launchingApkPath(PACKAGE_NAME)).thenReturn(EMPTY_STRING);

        assertFalse(Utils.apkHashMatch(PACKAGE_NAME, SHA_256_OF_TEST_FILE));
    }

    @Test
    public void REF_30228_UT_025_apkHashMatch_path_is_null() {
        when(mPackageManagerApiMock.launchingApkPath(PACKAGE_NAME)).thenReturn(null);

        assertFalse(Utils.apkHashMatch(PACKAGE_NAME, SHA_256_OF_TEST_FILE));
    }

    @Test
    public void REF_30228_UT_026_apkHashMatch_hash_is_null() {
        when(mPackageManagerApiMock.launchingApkPath(PACKAGE_NAME)).thenReturn(TEST_FILE_PATH);

        assertFalse(Utils.apkHashMatch(PACKAGE_NAME, null));
    }

    @Test
    public void REF_30228_UT_027_apkHashMatch_false() {
        when(mPackageManagerApiMock.launchingApkPath(PACKAGE_NAME)).thenReturn(TEST_FILE_PATH);

        assertFalse(Utils.apkHashMatch(PACKAGE_NAME, SOME_STRING));
    }

    @Test
    public void REF_30228_UT_028_getStringHash_noSuchAlgorithmException() {
        try {
            mockStatic(MessageDigest.class);
            when(MessageDigest.getInstance(SHA_256)).thenThrow(NoSuchAlgorithmException.class);

            assertEquals(EMPTY_STRING, Utils.getStringHash(SOME_STRING));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void REF_30228_UT_029_getStringHash_nulled_arg() {
        assertEquals(EMPTY_STRING, Utils.getStringHash(null));
    }

    @Test
    public void REF_30228_UT_030_getStringHash_empty_arg() {
        assertEquals(SHA_256_OF_AN_EMPTY_INPUT, Utils.getStringHash(EMPTY_STRING));
    }

    @Test
    public void REF_30228_UT_031_getStringHash() {
        assertEquals(SHA_256_OF_SOME_STRING, Utils.getStringHash(SOME_STRING));
    }

    @Test
    public void REF_30228_UT_032_getCallingPackage() {
        when(mPackageManagerMock.getNameForUid(anyInt())).thenReturn(PACKAGE_NAME);

        assertEquals(PACKAGE_NAME, Utils.getCallingPackage(mContextMock));
    }

    @Test
    public void REF_30228_UT_033_getCallingPackage_nulled_uid_name() {
        when(mPackageManagerMock.getNameForUid(anyInt())).thenReturn(null);

        assertEquals("null", Utils.getCallingPackage(mContextMock));
    }

    @Test
    public void REF_30228_UT_034_getCallingPackage_empty_uid_name() {
        when(mPackageManagerMock.getNameForUid(anyInt())).thenReturn(EMPTY_STRING);

        assertEquals(EMPTY_STRING, Utils.getCallingPackage(mContextMock));
    }

    @Test
    public void REF_30228_UT_035_isClipDataEmpty_nulled_clipData() {
        assertTrue(Utils.isClipDataEmpty(null));
    }

    @Test
    public void REF_30228_UT_036_isClipDataEmpty_empty_clipData() {
        ClipData clipData = new ClipData(
                new ClipDescription(SOME_STRING, new String[] {MIMETYPE_TEXT_URILIST}),
                new ArrayList<ClipData.Item>());

        assertTrue(Utils.isClipDataEmpty(clipData));
    }

    @Test
    public void REF_30228_UT_037_isClipDataEmpty_not_empty_clipData() {
        ClipData clipData = new ClipData(
                new ClipDescription(SOME_STRING, new String[] {MIMETYPE_TEXT_URILIST}),
                new ArrayList<ClipData.Item>() {{
                    add(new ClipData.Item(Uri.EMPTY));
                }});

        assertFalse(Utils.isClipDataEmpty(clipData));
    }

    @Test
    public void REF_30228_UT_038_constructor() {
        assertNotNull(new Utils());
    }

    private void verifySendMessage(Messenger messenger, Bundle data, int requestCode, int arg1,
            int arg2, int flag) {
        Utils.sendMessage(messenger, data, requestCode, arg1, arg2, flag);

        try {
            if (flag == CREATE_HANDLER) {
                verify(mHandlerMock).obtainMessage(requestCode);
            } else if (flag == CREATE_MESSAGE) {
                assertEquals(requestCode, mMessageMock.what);
            } else {
                verify(messenger, never()).send(mMessageMock);
                return;
            }

            if (data == null) {
                verify(mMessageMock, never()).setData(any());
            } else {
                verify(mMessageMock).setData(data);
            }

            assertEquals(arg1, mMessageMock.arg1);
            assertEquals(arg2, mMessageMock.arg2);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    private File createTestFile(String fileContent) {
        File testFile;
        FileOutputStream oStream;
        try {
            testFile = new File(TEST_FILE_PATH);
            testFile.createNewFile();
            oStream = new FileOutputStream(testFile);
            oStream.write(fileContent.getBytes());
            oStream.close();
            return testFile;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void setupGetFileContentRawToThrow(Class<? extends Throwable> clazz) {
        try {
            FileReader fileReaderMock = mock(FileReader.class);
            whenNew(FileReader.class).withArguments(mTestFile).thenReturn(fileReaderMock);
            BufferedReader bufferedReaderMock = mock(BufferedReader.class);
            when(bufferedReaderMock.readLine()).thenThrow(clazz);
            whenNew(BufferedReader.class).withArguments(fileReaderMock)
                    .thenReturn(bufferedReaderMock);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
