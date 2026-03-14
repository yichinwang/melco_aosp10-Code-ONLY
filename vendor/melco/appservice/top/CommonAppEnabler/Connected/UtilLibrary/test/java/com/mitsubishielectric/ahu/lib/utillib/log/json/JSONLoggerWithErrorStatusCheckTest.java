/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.log.json;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.doThrow;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import org.json.JSONObject;

@RunWith(PowerMockRunner.class)
public class JSONLoggerWithErrorStatusCheckTest extends JSONLoggerBase {

    @Test
    public void REF_30314_UT_001_JSONLoggerWithErrorStatusCheck_logJson_defaultTimeout_success()
            throws Exception {
        JSONObject obj = new JSONObject();
        obj.put(KEY_1, VALUE_1).put(KEY_2, VALUE_2);

        when(mLogdogCyclicMock.write(any(), eq(LogdogConstants.LOG_LEVEL_INFO))).thenReturn(true);

        new JSONLoggerWithErrorStatusCheck(FUNC_ID, LOG_MESSAGE_ID, EXCEPTION_LOG_MESSAGE_ID).
                logJson(TAG_STRING, obj);

        verifyJsonWasLogged(obj, TAG_STRING);
    }

    @Test
    public void REF_30314_UT_002_JSONLoggerWithErrorStatusCheck_logJson_customTimeout_failed()
            throws Exception {
        int customTimeout = 1;
        JSONObject obj  = new JSONObject();
        obj.put(KEY_1, VALUE_1);

        when(mLogdogCyclicMock.write(any(), eq(LogdogConstants.LOG_LEVEL_INFO))).
                thenReturn(false).thenReturn(false).thenReturn(true);

        new JSONLoggerWithErrorStatusCheck(FUNC_ID, LOG_MESSAGE_ID, EXCEPTION_LOG_MESSAGE_ID,
                customTimeout).logJson(TAG_STRING, obj);

        verify(mLogdogCyclicMock, times(3)).
                write(any(), eq(LogdogConstants.LOG_LEVEL_INFO));
    }

    @Test
    public void REF_30314_UT_003_JSONLoggerWithErrorStatusCheck_logJson_interruptedException()
            throws Exception {
        JSONObject obj = new JSONObject();
        obj.put(KEY_1, VALUE_1);

        when(mLogdogCyclicMock.write(any(), eq(LogdogConstants.LOG_LEVEL_INFO))).thenReturn(false);

        doThrow(new InterruptedException()).when(Thread.class);
        Thread.sleep(anyLong());

        new JSONLoggerWithErrorStatusCheck(FUNC_ID, LOG_MESSAGE_ID, EXCEPTION_LOG_MESSAGE_ID).
                logJson(TAG_STRING, obj);

        verify(mLogdogCyclicMock).write(any(), eq(LogdogConstants.LOG_LEVEL_INFO));
    }
}
