/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.logdog;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;

public class LogWrapperImpl implements LogWrapper {

    private static final int ENS_LOG_FUNC_ID = 10000;

    private static LogWrapper sLogdogInstance = null;

    private static final Logger mLog =
            new Logger(LogWrapperImpl.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    private final Queue<LogMessage> mMessageQueue = new LinkedList<>();
    private boolean mLogging = true;

    public void stopLogging() {
        mLogging = false;
    }

    private LogWrapperImpl() {
        FixedLogdogCyclic.getInstance(ENS_LOG_FUNC_ID).initialize();
    }

    @Override
    public LogMessageBuilder i(LogDogEvEnumInterface log, String string) {
        return new LogMessageBuilderImpl(this, log, LogdogConstants.LOG_LEVEL_INFO);
    }

    @Override
    public LogMessageBuilder d(LogDogEvEnumInterface log) {
        return new LogMessageBuilderImpl(this, log, LogdogConstants.LOG_LEVEL_DEBUG);
    }

    @Override
    public LogMessageBuilder d(LogDogEvEnumInterface log, String string) {
        return new LogMessageBuilderImpl(this, log, LogdogConstants.LOG_LEVEL_DEBUG).d(string);
    }

    @Override
    public LogMessageBuilder e(LogDogEvEnumInterface log, String string) {
        return new LogMessageBuilderImpl(this, log, LogdogConstants.LOG_LEVEL_ERROR).d(string);
    }

    @Override
    public LogMessageBuilder w(LogDogEvEnumInterface log, String string) {

        return new LogMessageBuilderImpl(this, log, LogdogConstants.LOG_LEVEL_WARN).d(string);
    }

    @Override
    public LogMessageBuilder e(LogDogEvEnumInterface log, String string, Exception ex) {

        StringBuilder text = new StringBuilder(string + "\n");
        Arrays.asList(ex.getStackTrace())
                .forEach(
                        i ->
                                text.append(i.getClassName())
                                        .append("::")
                                        .append(i.getMethodName())
                                        .append(" ")
                                        .append(i.getLineNumber())
                                        .append("\n"));
        return new LogMessageBuilderImpl(this, log, LogdogConstants.LOG_LEVEL_ERROR)
                .d(text.toString());
    }

    @Override
    public void putMessage(LogMessage logMessage) {
        synchronized (mMessageQueue) {
            mMessageQueue.add(logMessage);
            mMessageQueue.notifyAll();
        }
    }

    @Override
    public void write() {
        while (mLogging) {
            LogMessage logMessage;
            synchronized (mMessageQueue) {
                logMessage = mMessageQueue.poll();
                if (logMessage == null) {
                    try {
                        mMessageQueue.wait();
                    } catch (InterruptedException e) {
                        mLog.e(e.getMessage());
                        Thread.currentThread().interrupt();
                    }
                    continue;
                }
            }

            FixedLogdogCyclic.getInstance(ENS_LOG_FUNC_ID)
                    .write(logMessage.getLogDogCyclicData(), logMessage.getLogLevel());
        }
    }

    public static synchronized LogWrapper getLogWrapper() {
        if (sLogdogInstance == null) {
            sLogdogInstance = new LogWrapperImpl();
            new Thread(sLogdogInstance::write).start();
        }
        return sLogdogInstance;
    }
}
