/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.cms.logdog;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

/** Class {@link LogdogCyclic} Wrapper */
public final class LogdogCMSImpl implements LogdogCMS {

    private static final int START_STRING_POINT = 0;
    private static final int MAX_STRING_SIZE = 128;
    private static boolean mLogdogEnabled = false;

    private final int mFileId;
    private int mClassId;

    /**
     * Public constructor. Receives Function ID which describes some particular log file and class
     * ID which describes logged class.
     *
     * @param fileID
     * @param classID
     */
    public LogdogCMSImpl(int fileID, int classID) {
        mFileId = fileID;
        mClassId = classID;
    }

    public static void enable() {
        mLogdogEnabled = true;
    }

    public static void disable() {
        mLogdogEnabled = false;
    }

    public <E extends Enum<E>> LogdogCMSImpl(@NonNull E clazz) {
        this(LogdogCMSConstants.CON_CMS_FUNC_ID, clazz.ordinal());
    }

    public LogdogCMSImpl(int classId) {
        this(LogdogCMSConstants.CON_CMS_FUNC_ID, classId);
    }

    @NonNull
    private String objToString(@Nullable Object object) {
        String str = object == null ? "null" : object.toString();
        return str.length() < MAX_STRING_SIZE
                ? str
                : str.substring(START_STRING_POINT, MAX_STRING_SIZE);
    }

    @NonNull
    private LogdogCyclicData makeLogdogData(int logId, @Nullable Object... objects) {
        LogdogCyclicData logdogData = new LogdogCyclicData(logId);
        if (objects != null) {
            for (Object obj : objects) {
                if (obj instanceof Integer) {
                    logdogData.put((int) obj);
                } else if (obj instanceof Float) {
                    logdogData.put((float) obj);
                } else if (obj instanceof Boolean) {
                    logdogData.put((boolean) obj);
                } else if (obj instanceof Throwable) {
                    Throwable t = (Throwable) obj;
                    String str = t.getClass().getSimpleName() + ":" + t.getMessage();
                    logdogData.put(str.length(), str);
                } else {
                    String str = objToString(obj);
                    logdogData.put(str.length(), str);
                }
            }
        }
        return logdogData.make();
    }

    private synchronized void write(int loglevel, int logId, @Nullable Object... objects) {
        if (mLogdogEnabled) {
            LogdogCyclicData data = makeLogdogData(logId, objects);
            LogdogCyclic.getInstance(mFileId).write(data, loglevel);
        }
    }

    private void writeI(int logId, @Nullable Object... objects) {
        write(LogdogConstants.LOG_LEVEL_INFO, logId, objects);
    }

    private void writeE(int logId, @Nullable Object... objects) {
        write(LogdogConstants.LOG_LEVEL_ERROR, logId, objects);
    }

    private void writeW(int logId, @Nullable Object... objects) {
        write(LogdogConstants.LOG_LEVEL_WARN, logId, objects);
    }

    @Override
    @NonNull
    public LogdogCMSImpl putMethodCall(int methodNum, @Nullable String value) {
        writeI(LogdogCMSConstants.CALL_METHOD_INT_LOG_ID + mClassId, mClassId, methodNum, value);
        return this;
    }

    @Override
    @NonNull
    public LogdogCMSImpl putMethodCall(int methodNum) {
        return putMethodCall(methodNum, "");
    }

    @Override
    @NonNull
    public <E extends Enum<E>> LogdogCMSImpl putMethodCall(
            @NonNull E method, @NonNull Object... objects) {
        int methodNum = method.ordinal();
        StringBuilder param = new StringBuilder();
        for (Object obj : objects) {
            param.append((param.length() > 0) ? "," : "").append(objToString(obj));
        }
        return putMethodCall(methodNum, param.toString());
    }

    @Override
    @NonNull
    public LogdogCMSImpl i(int methodNum, @Nullable Object obj) {
        writeI(LogdogCMSConstants.METHOD_RETURN_VALUE_LOG_ID + mClassId, mClassId, methodNum, obj);
        return this;
    }

    @Override
    @NonNull
    public LogdogCMSImpl w(int methodNum, @Nullable Object obj) {
        writeW(LogdogCMSConstants.METHOD_RETURN_VALUE_LOG_ID + mClassId, mClassId, methodNum, obj);
        return this;
    }

    @Override
    @NonNull
    public LogdogCMS e(int methodNum, @Nullable String message, @Nullable Throwable ex) {
        writeE(LogdogCMSConstants.ERROR_HEAD_LOG_ID + mClassId, mClassId, methodNum, message);
        if (ex != null) {
            for (StackTraceElement elem : ex.getStackTrace()) {
                writeE(LogdogCMSConstants.ERROR_BODY_LOG_ID, elem.getLineNumber(), elem.toString());
            }
        }
        return this;
    }

    @Override
    @NonNull
    public LogdogCMS e(int methodNum, @Nullable String message) {
        return e(methodNum, message, null);
    }

    @Override
    public void initialize() {
        LogdogCyclic.getInstance(mFileId).initialize();
        enable();
    }

    @Override
    public void terminate() {
        LogdogCyclic.getInstance(mFileId).terminate();
        disable();
    }
}
