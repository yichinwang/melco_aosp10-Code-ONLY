/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerdrm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.fca.uconnect.appmanager.AppManager;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class AnswerTest {

    private final static String DATA = "data";

    @Test
    public void REF_30742_UT_001_constructor_withoutData() {
        Answer answer = new Answer(AppManager.RESULT_OK, AppManager.ERROR_NONE);

        assertEquals(answer.getResult(), AppManager.RESULT_OK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NONE);
        assertNull(answer.getData());
    }

    @Test
    public void REF_30742_UT_002_constructor_withData() {
        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM, DATA);

        assertEquals(answer.getResult(), AppManager.RESULT_NOK);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NO_DRM);
        assertEquals(answer.getData(), DATA);
    }

    @Test
    public void REF_30742_UT_003_setData_getData() {
        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM);
        assertNull(answer.getData());

        answer.setData(DATA);
        assertEquals(answer.getData(), DATA);

        answer.setData(null);
        assertNull(answer.getData());
    }

    @Test
    public void REF_30742_UT_004_setResult_getResult() {
        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM);
        assertEquals(answer.getResult(), AppManager.RESULT_NOK);

        answer.setResult(AppManager.RESULT_OK);
        assertEquals(answer.getResult(), AppManager.RESULT_OK);

        answer.setResult(AppManager.RESULT_UNKNOWN);
        assertEquals(answer.getResult(), AppManager.RESULT_UNKNOWN);
    }

    @Test
    public void REF_30742_UT_005_setErrorCode_getErrorCode() {
        Answer answer = new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_NO_DRM);

        answer.setErrorCode(AppManager.ERROR_DRM_GRANTLIST);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_DRM_GRANTLIST);

        answer.setErrorCode(AppManager.ERROR_IO);
        assertEquals(answer.getErrorCode(), AppManager.ERROR_IO);
    }
}
