/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerdrm;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.launcher.Launcher;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

@PrepareForTest({NewDrmAsyncTask.class, ContentResolver.class, AppManagerDRM.class, Launcher.class,
        AppManagerService.class})
@SuppressStaticInitializationFor({"android.content.ContentResolver"})
@RunWith(PowerMockRunner.class)
public class NewDrmAsyncTaskTest extends DrmAsyncTaskBase {

    private final static int NEGATIVE_REQUEST_CODE = -1;

    private final static String DRM_JAR_FILE_NAME = "drm.jar";

    @Mock private Context mContextMock;
    @Mock private Uri mUriMock;
    @Mock private ContentResolver mContentResolverMock;
    @Mock private FileOutputStream mFileOutputStreamMock;
    @Mock private File mFileMock;
    @Mock private InputStream mInputStreamMock;
    @Mock private Launcher mLauncherMock;

    @Before
    public void setup() {
        super.setupBase();

        mockStatic(AppManagerService.class);

        when(AppManagerService.getContext()).thenReturn(mContextMock);
    }

    @Test
    public void REF_30724_UT_001_doInBackground_resOk() throws Exception {
        setupOpeningStreams();
        setupProcessNewDrmProperties(AppManager.ERROR_NONE);
        setupDrmFileDelete(false, true);

        whenNew(Launcher.class).withAnyArguments().thenReturn(mLauncherMock);

        Answer answer =
                new NewDrmAsyncTask(REQUEST_CODE, mMessengerMock, mUriMock).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_OK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NONE);
        verifyDelayedAppsWasLaunched();
    }

    @Test
    public void REF_30724_UT_002_doInBackground_resNok() throws Exception {
        setupOpeningStreams();
        setupProcessNewDrmProperties(AppManager.ERROR_DRM_GRANTLIST);
        setupDrmFileDelete(true, true);

        Answer answer =
                new NewDrmAsyncTask(REQUEST_CODE, mMessengerMock, mUriMock).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_NOK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_DRM_GRANTLIST);
        verifyDelayedAppsWasNeverLaunched();
    }

    @Test
    public void REF_30724_UT_003_doInBackground_resOk_drmJarFileNotDeleted() throws Exception {
        setupOpeningStreams();
        setupProcessNewDrmProperties(AppManager.ERROR_NONE);
        setupDrmFileDelete(true, false);

        whenNew(Launcher.class).withAnyArguments().thenReturn(mLauncherMock);

        Answer answer =
                new NewDrmAsyncTask(REQUEST_CODE, mMessengerMock, mUriMock).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_OK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NONE);
        verifyDelayedAppsWasLaunched();
    }

    @Test
    public void REF_30724_UT_004_doInBackground_resNok_writeByteThrowException() throws Exception {
        setupOpeningStreams();
        setupDrmFileDelete(false, false);

        doThrow(IOException.class).when(mFileOutputStreamMock).write(any(), anyInt(), anyInt());

        Answer answer =
                new NewDrmAsyncTask(REQUEST_CODE, mMessengerMock, mUriMock).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_NOK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NO_DRM);
        verifyDelayedAppsWasNeverLaunched();
    }

    @Test
    public void REF_30724_UT_005_doInBackground_resNok_uriNull() {
        Answer answer = new NewDrmAsyncTask(REQUEST_CODE, mMessengerMock, null).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_NOK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NO_DRM);
        verifyDelayedAppsWasNeverLaunched();
    }

    @Test
    public void REF_30724_UT_006_onPostExecute_answerDataNull() {
        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM);

        new NewDrmAsyncTask(REQUEST_CODE, mMessengerMock, mUriMock).onPostExecute(answer);

        verifyOnPostExecute(answer);
    }

    @Test
    public void REF_30724_UT_007_onPostExecute_answerDataNonNull() throws Exception {
        whenNew(Bundle.class).withAnyArguments().thenReturn(mBundleMock);

        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM, DATA);

        new NewDrmAsyncTask(REQUEST_CODE, mMessengerMock, mUriMock).onPostExecute(answer);

        verifyOnPostExecute(answer);
    }

    @Test
    public void REF_30724_UT_008_onPostExecute_callbackNull() {
        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM, DATA);

        new NewDrmAsyncTask(REQUEST_CODE, null, mUriMock).onPostExecute(answer);

        verifyOnPostExecuteFailed();
    }

    @Test
    public void REF_30724_UT_009_onPostExecute_answerNull() {
        new NewDrmAsyncTask(REQUEST_CODE, mMessengerMock, mUriMock).onPostExecute(null);

        verifyOnPostExecuteFailed();
    }

    @Test
    public void REF_30724_UT_010_doInBackground_negativeRequestCode_resOk() throws Exception {
        setupOpeningStreams();
        setupProcessNewDrmProperties(AppManager.ERROR_NONE);
        setupDrmFileDelete(false, true);

        whenNew(Launcher.class).withAnyArguments().thenReturn(mLauncherMock);

        Answer answer = new NewDrmAsyncTask(
                NEGATIVE_REQUEST_CODE, mMessengerMock, mUriMock).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_OK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NONE);
        verifyDelayedAppsWasLaunched();
    }

    private void setupOpeningStreams() throws Exception {
        when(mContextMock.getContentResolver()).thenReturn(mContentResolverMock);
        when(mContentResolverMock.openInputStream(mUriMock)).thenReturn(mInputStreamMock);

        when(mContextMock.openFileOutput(DRM_JAR_FILE_NAME, Context.MODE_PRIVATE)).
                thenReturn(mFileOutputStreamMock);

        setupReadBytes();
    }

    private void setupReadBytes() throws Exception {
        when(mInputStreamMock.read(any())).thenAnswer(new org.mockito.stubbing.Answer<Integer>() {
            private int count = 3;

            @Override
            public Integer answer(InvocationOnMock invocation) throws Throwable {
                return count--;
            }
        });
    }

    private void setupProcessNewDrmProperties(int error) throws Exception {
        whenNew(AppManagerDRM.class).withAnyArguments().thenReturn(mAppManagerDrmMock);
        when(mContextMock.getFileStreamPath(anyString())).thenReturn(mFileMock);
        when(mAppManagerDrmMock.processNewDRMProperties(mFileMock)).thenReturn(error);
    }

    private void setupDrmFileDelete(boolean isExists, boolean isDeleted) {
        when(mContextMock.getFileStreamPath(anyString())).thenReturn(mFileMock);

        when(mFileMock.exists()).thenReturn(isExists);
        when(mFileMock.delete()).thenReturn(isDeleted);
    }

    private void verifyDelayedAppsWasLaunched() {
        verify(mLauncherMock).launchDelayedApps();
    }

    private void verifyDelayedAppsWasNeverLaunched() {
        verify(mLauncherMock, never()).launchDelayedApps();
    }

}
