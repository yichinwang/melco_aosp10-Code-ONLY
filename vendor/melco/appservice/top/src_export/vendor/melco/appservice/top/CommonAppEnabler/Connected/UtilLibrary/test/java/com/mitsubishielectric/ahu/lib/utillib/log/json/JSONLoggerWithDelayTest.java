/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.log.json;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import org.json.JSONObject;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@RunWith(PowerMockRunner.class)
public class JSONLoggerWithDelayTest extends JSONLoggerBase {

    private final static String EXECUTOR_FIELD_NAME = "mPeriodicLoggingExecutor";

    private final static int EXECUTOR_TIMEOUT = 1000;

    private JSONLoggerWithDelay mJSONLoggerWithDelay;

    @Test
    public void REF_30314_UT_001_JSONLoggerWithDelay_logJson_defaultDelay() throws Exception {
        JSONObject obj = new JSONObject();
        obj.put(KEY_1, VALUE_1).put(KEY_2, VALUE_2);

        mJSONLoggerWithDelay =
                new JSONLoggerWithDelay(FUNC_ID, LOG_MESSAGE_ID, EXCEPTION_LOG_MESSAGE_ID);
        mJSONLoggerWithDelay.logJson(TAG_STRING, obj);

        waitForTheExecutorToStop();

        verifyJsonWasLogged(obj, TAG_STRING);
    }

    @Test
    public void REF_30314_UT_002_JSONLoggerWithDelay_logJson_customDelay_executorAlreadyInit()
            throws Exception {
        int customTimeout = 1;
        JSONObject obj  = new JSONObject();
        obj.put(KEY_1, VALUE_1);

        mJSONLoggerWithDelay = new JSONLoggerWithDelay(FUNC_ID, LOG_MESSAGE_ID,
                EXCEPTION_LOG_MESSAGE_ID, customTimeout);
        mJSONLoggerWithDelay.logJson(TAG_STRING, obj);
        mJSONLoggerWithDelay.logJson(TAG_STRING, obj);

        waitForTheExecutorToStop();

        // coverage when the executor is shutdown
        mJSONLoggerWithDelay.logJson(TAG_STRING, obj);
        waitForTheExecutorToStop();

        verify(mLogdogCyclicMock, times(3)).
                write(any(), eq(LogdogConstants.LOG_LEVEL_INFO));
    }

    private void waitForTheExecutorToStop() throws Exception {
        ScheduledExecutorService executorService =
                Whitebox.getInternalState(mJSONLoggerWithDelay, EXECUTOR_FIELD_NAME);

        if (executorService != null && !executorService.isShutdown()) {
            executorService.awaitTermination(EXECUTOR_TIMEOUT, TimeUnit.MILLISECONDS);
        }
    }

}