package com.siriusxm.emma.platform.log.utils;

import java.util.List;
import java.util.Vector;

public class LogMessageCollector {
    List<LogMessage> mLogMessages = new Vector<LogMessage>();

    public List<LogMessage> getLogMessages() {
        List<LogMessage> copy;

        synchronized(mLogMessages) {
            copy = new Vector<LogMessage>(mLogMessages);
            mLogMessages.clear();
        }

        return copy;
    }

    public void addLogMessage(LogMessage message) {
        synchronized(mLogMessages) {
            mLogMessages.add(message);
        }
    }
}
