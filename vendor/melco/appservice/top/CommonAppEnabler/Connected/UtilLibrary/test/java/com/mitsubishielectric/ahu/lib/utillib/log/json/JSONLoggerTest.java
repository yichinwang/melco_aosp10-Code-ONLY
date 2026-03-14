/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.log.json;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

@RunWith(PowerMockRunner.class)
public class JSONLoggerTest extends JSONLoggerBase {

    private static final String JSON_EXCEPTION_PREFIX = "JSONException: ";

    @Mock private JSONArray mJsonArrayMock;

    @Test
    public void REF_30314_UT_001_JSONLogger_constructor() {
        assertNotNull(new JSONLogger(FUNC_ID, LOG_MESSAGE_ID, EXCEPTION_LOG_MESSAGE_ID));

        verify(mLogdogCyclicMock).initialize();
    }

    @Test
    public void REF_30314_UT_002_logJson() throws Exception {
        JSONArray arr  = new JSONArray();
        arr.put(ARR_VALUE_1).put(ARR_VALUE_2);

        JSONObject obj  = new JSONObject();
        obj.put(KEY_1, VALUE_1).put(KEY_2, VALUE_2).put(KEY_3, arr);

        new JSONLogger(FUNC_ID, LOG_MESSAGE_ID, EXCEPTION_LOG_MESSAGE_ID).logJson(TAG_STRING, obj);

        verifyJsonWasLogged(obj, TAG_STRING);
    }

    @Test
    public void REF_30314_UT_003_logJson_tagEmptyString() throws Exception {
        JSONArray arr  = new JSONArray();
        arr.put(ARR_VALUE_1).put(ARR_VALUE_2);

        JSONObject obj  = new JSONObject();
        obj.put(KEY_1, VALUE_1).put(KEY_2, arr);

        new JSONLogger(FUNC_ID, LOG_MESSAGE_ID, EXCEPTION_LOG_MESSAGE_ID).
                logJson(EMPTY_STRING, obj);

        verifyJsonWasLogged(obj, EMPTY_STRING);
    }

    @Test
    public void REF_30314_UT_004_logJson_JsonException() throws Exception {
        when(mJsonArrayMock.length()).thenReturn(1);
        when(mJsonArrayMock.get(anyInt())).thenThrow(JSONException.class);

        new JSONLogger(FUNC_ID, LOG_MESSAGE_ID, EXCEPTION_LOG_MESSAGE_ID).
                logJson(TAG_STRING, mJsonArrayMock);

        verifyJsonExceptionWasThrown(TAG_STRING);
    }

    private void verifyJsonExceptionWasThrown(String tag) {
        String logMsg = JSON_EXCEPTION_PREFIX + tag;
        verify(mLogdogCyclicDataMock).put(logMsg.length(), logMsg);
    }
}
