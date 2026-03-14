package com.siriusxm.emma.platform.log.utils;

import java.util.List;
import java.lang.StringBuilder;

public class LogWriter implements Runnable {
    private LogMessageCollector mLogMessageCollector;
    private LogFileManager mLogFileManager;

    public LogWriter(LogMessageCollector collector, LogFileManager manager) {
        mLogMessageCollector = collector;
        mLogFileManager = manager;
    }

    @Override
    public void run() {
        List<LogMessage> logMessages = mLogMessageCollector.getLogMessages();
        if (logMessages.isEmpty()) return;

        StringBuilder logStrings = new StringBuilder();

        for (LogMessage message : logMessages) {
            logStrings.append(message.toString());
        }

        mLogFileManager.write(logStrings.toString());
    }
}
