/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.log.json;

import com.mitsubishielectric.ahu.lib.utillib.log.json.JSONLogger;

/* In addition to the JSONLogger functionality, it manages requests to LogdogCyclic.
 * If logging was unsuccessful due to a buffer overflow in the Logdog driver, it executes
 * logging commands with the given sleep. As a result, it prevents buffer of the Logdog driver
 * from overflowing with input data, making the input data stream stretched in time.
 */
public class JSONLoggerWithErrorStatusCheck extends JSONLogger {

    private static final long LOGGING_SLEEP_MS_DEFAULT = 10;

    private final long mLoggingSleep;

    /**
     * This class requires LogdogCyclic identifiers to output the unparsed data correctly.
     *
     * @param funcId FunctionID that is initialized by a user of this class.
     * @param logMessageId MessageID in the scope of the specified FunctionID that is used to
     *                     output log entries. It must be declared in LogdogFormat as a log entry
     *                     with a single parameter - String (512 bytes)
     * @param exceptionLogMessageId it is used to log extra debug info when JSONExceptions occur.
     *                              LogdogFormat - String (256 bytes)
     */
    public JSONLoggerWithErrorStatusCheck(int funcId, int logMessageId, int exceptionLogMessageId) {
        super(funcId, logMessageId, exceptionLogMessageId);
        mLoggingSleep = LOGGING_SLEEP_MS_DEFAULT;
    }

    /**
     * This class requires LogdogCyclic identifiers to output the unparsed data correctly
     * with sleep parameter.
     *
     * @param funcId FunctionID that is initialized by a user of this class.
     * @param logMessageId MessageID in the scope of the specified FunctionID that is used to
     *                     output log entries. It must be declared in LogdogFormat as a log entry
     *                     with a single parameter - String (512 bytes)
     * @param exceptionLogMessageId it is used to log extra debug info when JSONExceptions occur.
     *                              LogdogFormat - String (256 bytes)
     * @param sleep a sleep in milliseconds that is taken between requests to Logdog.
     */

    public JSONLoggerWithErrorStatusCheck(int funcId, int logMessageId,
            int exceptionLogMessageId, long sleep) {
        super(funcId, logMessageId, exceptionLogMessageId);
        mLoggingSleep = sleep;
    }

    @Override
    protected boolean doLog(String logMsg) {
        boolean res = super.doLog(logMsg);
        try {
            if (!res) {
                do {
                    Thread.sleep(mLoggingSleep);
                } while (!super.doLog(logMsg));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return res;
    }
}
