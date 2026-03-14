/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerdrm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.os.Bundle;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.saver.RestoreApplicationSaver;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({RestoreApplicationSaver.class, DRMProperties.class, AppManagerDRM.class,
        AppManagerService.class, GetDrmAsyncTask.class})
@RunWith(PowerMockRunner.class)
public class GetDrmAsyncTaskTest extends DrmAsyncTaskBase {

    private final static String PACKAGE_NAME = "package";
    private final static String DRM_PROPERTIES_RAW = "DRMPropertiesRaw";
    private final static String DRM_HASH = "hash";
    private final static String EMPTY_STRING = "";
    private final static String GRANT_INFO_STR = "grant info";

    @Mock private Context mContextMock;
    @Mock private RestoreApplicationSaver mRestoreApplicationSaverMock;
    @Mock private DRMProperties mDrmPropertiesMock;
    @Mock private DRMProperties.GrantInfo mGrantInfoMock;

    @Before
    public void setup() throws Exception {
        super.setupBase();

        mockStatic(AppManagerService.class);

        whenNew(AppManagerDRM.class).withAnyArguments().thenReturn(mAppManagerDrmMock);

        when(AppManagerService.getContext()).thenReturn(mContextMock);
    }

    @Test
    public void REF_30728_UT_001_doInBackground_resOk_drmGetMultiple() throws Exception {
        setupLoadDrmPropertiesHash(DRM_HASH);
        setupGetHashOfDrmPropertiesRaw(DRM_HASH);

        Answer answer = new GetDrmAsyncTask(REQUEST_CODE, mMessengerMock, null).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_OK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NONE);
        assertEquals(answer.getData(), DRM_PROPERTIES_RAW);
    }

    @Test
    public void REF_30728_UT_002_doInBackground_resOk_drmGetRestoring() throws Exception {
        setupLoadDrmPropertiesHash(DRM_HASH);
        setupGetHashOfDrmPropertiesRaw(EMPTY_STRING);

        when(mAppManagerDrmMock.getDRMProperties()).thenReturn(mDrmPropertiesMock);

        Answer answer = new GetDrmAsyncTask(REQUEST_CODE, mMessengerMock, null).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_OK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NONE);
        assertEquals(answer.getData(), DRM_PROPERTIES_RAW);
    }

    @Test
    public void REF_30728_UT_003_doInBackground_resNok_drmGetRestoring_noDrm() throws Exception {
        setupLoadDrmPropertiesHash(DRM_HASH);
        setupGetHashOfDrmPropertiesRaw(EMPTY_STRING);

        when(mAppManagerDrmMock.getDRMProperties()).thenReturn(null);

        Answer answer = new GetDrmAsyncTask(REQUEST_CODE, mMessengerMock, null).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_NOK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NO_DRM);
        assertNull(answer.getData());
    }

    @Test
    public void REF_30728_UT_004_doInBackground_resNok_noDrm() {
        setupGetDrmPropertiesGrantInfo(null, null);

        Answer answer =
                new GetDrmAsyncTask(REQUEST_CODE, mMessengerMock, PACKAGE_NAME).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_NOK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NO_DRM);
        assertNull(answer.getData());
    }

    @Test
    public void REF_30728_UT_005_doInBackground_resNok_noDrmGrantInfo() {
        setupGetDrmPropertiesGrantInfo(mDrmPropertiesMock, null);

        when(mAppManagerDrmMock.getDRMProperties()).thenReturn(mDrmPropertiesMock);
        when(mDrmPropertiesMock.appsDRMGrantInfo(PACKAGE_NAME)).thenReturn(null);

        Answer answer =
                new GetDrmAsyncTask(REQUEST_CODE, mMessengerMock, PACKAGE_NAME).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_NOK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NO_DRM);
        assertNull(answer.getData());
    }

    @Test
    public void REF_30728_UT_006_doInBackground_resOk() {
        setupGetDrmPropertiesGrantInfo(mDrmPropertiesMock, mGrantInfoMock);

        when(mGrantInfoMock.toJsonString()).thenReturn(GRANT_INFO_STR);

        Answer answer =
                new GetDrmAsyncTask(REQUEST_CODE, mMessengerMock, PACKAGE_NAME).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_OK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NONE);
        assertEquals(answer.getData(), GRANT_INFO_STR.substring(1, GRANT_INFO_STR.length() - 1));
    }

    @Test
    public void REF_30728_UT_007_onPostExecute_answerDataNull() {
        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM);

        new GetDrmAsyncTask(REQUEST_CODE, mMessengerMock, PACKAGE_NAME).onPostExecute(answer);

        verifyOnPostExecute(answer);
    }

    @Test
    public void REF_30728_UT_008_onPostExecute_answerDataNonNull() throws Exception {
        whenNew(Bundle.class).withAnyArguments().thenReturn(mBundleMock);

        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM, DATA);

        new GetDrmAsyncTask(REQUEST_CODE, mMessengerMock, PACKAGE_NAME).onPostExecute(answer);

        verifyOnPostExecute(answer);
    }

    @Test
    public void REF_30728_UT_009_onPostExecute_callbackNull() {
        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM, DATA);

        new GetDrmAsyncTask(REQUEST_CODE, null, PACKAGE_NAME).onPostExecute(answer);

        verifyOnPostExecuteFailed();
    }

    @Test
    public void REF_30728_UT_010_onPostExecute_answerNull() {
        new GetDrmAsyncTask(REQUEST_CODE, mMessengerMock, PACKAGE_NAME).onPostExecute(null);

        verifyOnPostExecuteFailed();
    }

    private void setupLoadDrmPropertiesHash(String hash) throws Exception {
        whenNew(RestoreApplicationSaver.class).withAnyArguments().
                thenReturn(mRestoreApplicationSaverMock);

        when(mRestoreApplicationSaverMock.loadDrmPropertiesHash()).thenReturn(hash);
    }

    private void setupGetHashOfDrmPropertiesRaw(String hash) {
        when(mAppManagerDrmMock.getDRMPropertiesRaw(AppManagerDRM.DRM_FILE_NAME)).
                thenReturn(DRM_PROPERTIES_RAW);

        when(Utils.getStringHash(DRM_PROPERTIES_RAW)).thenReturn(hash);
    }

    private void setupGetDrmPropertiesGrantInfo(DRMProperties props, DRMProperties.GrantInfo info) {
        when(mAppManagerDrmMock.getDRMProperties()).thenReturn(props);
        when(mDrmPropertiesMock.appsDRMGrantInfo(PACKAGE_NAME)).thenReturn(info);
    }
}
