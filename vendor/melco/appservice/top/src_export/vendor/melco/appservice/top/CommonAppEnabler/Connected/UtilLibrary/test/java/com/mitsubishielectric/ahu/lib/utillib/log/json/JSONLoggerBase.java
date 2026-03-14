/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.log.json;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.Before;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Iterator;

@PrepareForTest({LogdogCyclic.class, JSONLogger.class, JSONLoggerWithDelay.class,
        JSONLoggerWithErrorStatusCheck.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic"})
public class JSONLoggerBase {

    private static final String KEY_VAL_DELIMITER = " : ";
    private static final String ARR_LEFT_DELIMITER = "[";
    private static final String ARR_RIGHT_DELIMITER = "]";

    protected static final String KEY_1 = "key1";
    protected static final String KEY_2 = "key2";
    protected static final String KEY_3 = "key3";
    protected static final String VALUE_1 = "key1";
    protected static final String VALUE_2 = "key1";
    protected static final String ARR_VALUE_1 = "arrVal1";
    protected static final String ARR_VALUE_2 = "arrVal2";

    protected static final String TAG_STRING = "tag";
    protected static final String EMPTY_STRING = "";

    protected final static int FUNC_ID = 1;
    protected final static int LOG_MESSAGE_ID = 2;
    protected final static int EXCEPTION_LOG_MESSAGE_ID = 3;

    @Mock protected LogdogCyclic mLogdogCyclicMock;
    @Mock protected LogdogCyclicData mLogdogCyclicDataMock;

    @Mock private Thread mThreadMock;

    @Before
    public void setup() throws Exception {
        mockStatic(LogdogCyclic.class);
        mockStatic(Thread.class);

        setupStartNewThread();

        whenNew(LogdogCyclicData.class).withAnyArguments().thenReturn(mLogdogCyclicDataMock);

        when(LogdogCyclic.getInstance(anyInt())).thenReturn(mLogdogCyclicMock);
        when(mLogdogCyclicDataMock.put(anyInt(), anyString())).thenReturn(mLogdogCyclicDataMock);
    }

    private void setupStartNewThread() throws Exception {
        whenNew(Thread.class).withAnyArguments().thenAnswer(invocation -> {
            Runnable lambda = invocation.getArgument(0, Runnable.class);

            if (lambda != null) {
                lambda.run();
            }

            return mThreadMock;
        });
    }

    protected void verifyJsonWasLogged(JSONObject obj, String tag) throws Exception {
        int putCounter = 0;

        for (Iterator<String> entry = obj.keys(); entry.hasNext();) {
            String key = entry.next();
            Object val = obj.get(key);

            if (val instanceof JSONArray) {
                int arrSize = ((JSONArray)val).length();
                for (int i = 0; i < arrSize; i++) {
                    String logMsg = (tag.isEmpty() ? key : tag + KEY_VAL_DELIMITER + key) +
                            ARR_LEFT_DELIMITER + i + ARR_RIGHT_DELIMITER +
                            KEY_VAL_DELIMITER + ((JSONArray)val).get(i);
                    verify(mLogdogCyclicDataMock).put(logMsg.length(), logMsg);
                    putCounter++;
                }
             } else {
                String logMsg = (tag.isEmpty() ? key + KEY_VAL_DELIMITER :
                        tag + KEY_VAL_DELIMITER + key + KEY_VAL_DELIMITER) + val;
                verify(mLogdogCyclicDataMock).put(logMsg.length(), logMsg);
                putCounter++;
            }
        }

        verify(mLogdogCyclicMock, times(putCounter)).
                write(any(), eq(LogdogConstants.LOG_LEVEL_INFO));
    }
}
