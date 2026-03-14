/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.logdog;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import org.awaitility.Awaitility;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;

public class LogWrapperImplTest {

    private static final int ENS_LOG_FUNC_ID = 10000;

    private final FixedLogdogCyclic mLogdogCyclic = FixedLogdogCyclic.getInstance(ENS_LOG_FUNC_ID);

    @After
    public void tearDown() {
        mLogdogCyclic.clearLastData();
    }

    @Test
    public void testWriteToLogdogCyclic() {
        LogWrapper logWrapper = LogWrapperImpl.getLogWrapper();
        int logLevel = LogdogConstants.LOG_LEVEL_DEBUG;
        int logId = 0x1;
        LogdogCyclicData logdogCyclicData = new LogdogCyclicData(logId);
        LogMessage logMessage = new LogMessage(logdogCyclicData, logLevel);

        logWrapper.putMessage(logMessage);
        Awaitility.await()
                .atMost(100, TimeUnit.MILLISECONDS)
                .with()
                .pollDelay(10, TimeUnit.MILLISECONDS)
                .until(mLogdogCyclic::getLastWrittenData, Predicate.isEqual(logdogCyclicData));
        Awaitility.await()
                .atMost(100, TimeUnit.MILLISECONDS)
                .with()
                .pollDelay(10, TimeUnit.MILLISECONDS)
                .until(mLogdogCyclic::getLastUsedLogLevel, Predicate.isEqual(logLevel));
    }

    @Test
    public void testLoggingStopped() {
        LogWrapperImpl logWrapper = (LogWrapperImpl) LogWrapperImpl.getLogWrapper();
        int logLevel = LogdogConstants.LOG_LEVEL_DEBUG;
        int logId = 0x1;
        LogdogCyclicData logdogCyclicData = new LogdogCyclicData(logId);
        LogMessage logMessage = new LogMessage(logdogCyclicData, logLevel);

        logWrapper.stopLogging();
        logWrapper.putMessage(logMessage);
        Assert.assertNull(mLogdogCyclic.getLastWrittenData());
    }
}
