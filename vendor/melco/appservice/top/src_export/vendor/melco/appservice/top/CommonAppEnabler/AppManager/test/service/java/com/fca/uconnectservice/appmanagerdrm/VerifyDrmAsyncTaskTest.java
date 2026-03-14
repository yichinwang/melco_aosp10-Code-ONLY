/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerdrm;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.Bundle;

import com.fca.uconnect.appmanager.AppManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({AppManagerDRM.class, VerifyDrmAsyncTask.class})
@RunWith(PowerMockRunner.class)
public class VerifyDrmAsyncTaskTest extends DrmAsyncTaskBase {

    private final static String PACKAGE_NAME = "package";

    @Before
    public void setup() {
        super.setupBase();
    }

    @Test
    public void REF_30215_UT_001_doInBackground_resOk() throws Exception {
        setupCheckDrm(PACKAGE_NAME, AppManager.ERROR_NONE);

        Answer answer =
                new VerifyDrmAsyncTask(REQUEST_CODE, PACKAGE_NAME, mMessengerMock).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_OK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NONE);
    }

    @Test
    public void REF_30215_UT_002_doInBackground_resNok() throws Exception {
        setupCheckDrm(PACKAGE_NAME, AppManager.ERROR_DRM_GRANTLIST);

        Answer answer =
                new VerifyDrmAsyncTask(REQUEST_CODE, PACKAGE_NAME, mMessengerMock).doInBackground();

        assertEquals(answer.getResult(), AppManager.RESULT_NOK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_DRM_GRANTLIST);
    }

    @Test
    public void REF_30215_UT_003_onPostExecute_answerDataNonNull() throws Exception {
        whenNew(Bundle.class).withAnyArguments().thenReturn(mBundleMock);

        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM, DATA);

        new VerifyDrmAsyncTask(REQUEST_CODE, PACKAGE_NAME, mMessengerMock).onPostExecute(answer);

        verifyOnPostExecute(answer);
    }

    @Test
    public void REF_30215_UT_004_onPostExecute_answerDataNull() {
        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM);

        new VerifyDrmAsyncTask(REQUEST_CODE, PACKAGE_NAME, mMessengerMock).onPostExecute(answer);

        verifyOnPostExecute(answer);
    }

    @Test
    public void REF_30215_UT_005_onPostExecute_callbackNull() {
        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM);

        new VerifyDrmAsyncTask(REQUEST_CODE, PACKAGE_NAME, null).onPostExecute(answer);

        verifyOnPostExecuteFailed();
    }

    @Test
    public void REF_30215_UT_006_onPostExecute_answerNull() {
        new VerifyDrmAsyncTask(REQUEST_CODE, PACKAGE_NAME, mMessengerMock).onPostExecute(null);

        verifyOnPostExecuteFailed();
    }

    private void setupCheckDrm(String packageName, int errorCode) throws Exception {
        whenNew(AppManagerDRM.class).withAnyArguments().thenReturn(mAppManagerDrmMock);

        when(mAppManagerDrmMock.checkDRM(packageName)).thenReturn(errorCode);
    }
}
