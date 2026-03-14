package com.siriusxm.emma.platform.log.utils;

import com.siriusxm.emma.platform.log.CclLogger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogMessage {
    private LocalDateTime mTime;
    private String mMessage;
    private String mTag;
    private int mPriority;

    public LogMessage(LocalDateTime time, String message, String tag, int priority){
        mTime = time;
        mMessage = message;
        mTag = tag;
        mPriority = priority;
    }

    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(mTime.format(DateTimeFormatter.ofPattern("MM-dd kk:mm:ss.SSS  ")));

        switch (mPriority) {
            case CclLogger.PRIORITY_ERROR :
                stringBuilder.append("E");
                break;
            case CclLogger.PRIORITY_WARNING :
                stringBuilder.append("W");
                break;
            case CclLogger.PRIORITY_INFO :
                stringBuilder.append("I");
                break;
            case CclLogger.PRIORITY_DEBUG :
                stringBuilder.append("D");
                break;
            case CclLogger.PRIORITY_VERBOSE :
                stringBuilder.append("V");
                break;
            default : break;
        }

        stringBuilder.append(" " + mTag + " : " + mMessage + "\n");
        return stringBuilder.toString();
    }
}
