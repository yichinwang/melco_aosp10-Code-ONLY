/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.logdog;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.RECORDS_PER_ITEM;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;

import android.net.LinkAddress;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeAvailableEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import java.util.Arrays;
import java.util.Iterator;

public class LogMessageBuilderImpl implements LogMessageBuilder {

    private static final int START_STRING_POINT = 0;
    private static final int MAX_STRING_SIZE = 128;

    private static final int TYPE_UINT_CODE = 0;
    private static final int TYPE_UHEX_CODE = 1;
    private static final int TYPE_INT_CODE = 3;
    private static final int TYPE_STRING_CODE = 7;

    private static final int ERROR_CODE_SUCCESS = 0;
    private static final int ERROR_PARAMETER_MISMATCH = 1;
    private static final int ERROR_LENGTH_MISMATCH = 2;

    private int mLogLevel;

    private int mLogId;

    private LogdogCyclicData mLogDogCyclicData;

    private Iterator<LogParameter> mLogParameterIter;

    private int mErrorCode;
    private final LogWrapper mLogWrapper;

    public LogMessageBuilderImpl(LogWrapper logWrapper, LogDogEvEnumInterface log, int logLevel) {
        mLogWrapper = logWrapper;
        mLogLevel = logLevel;
        makeOutputPreparations(log);
    }

    private void makeOutputPreparations(LogDogEvEnumInterface log) {
        mLogId = (log.ordinal() * RECORDS_PER_ITEM) + log.getShift();
        mLogParameterIter = Arrays.asList(log.getParameters()).iterator();
        mLogDogCyclicData = new LogdogCyclicData(mLogId);
        mErrorCode = ERROR_CODE_SUCCESS;
    }

    private String setDesiredStringSize(String text, int size) {
        String rz;
        if (text.length() >= size) {
            rz = text.substring(0, size);
        } else {
            rz = text + new String(new char[size - text.length()]).replace('\0', ' ');
        }
        return rz;
    }

    private LogParameter nextParam() {
        return mLogParameterIter.hasNext() ? mLogParameterIter.next() : null;
    }

    @Override
    public LogMessageBuilder add(int integer) {
        LogParameter logParameter;

        if ((logParameter = nextParam()) != null
                && (logParameter.getType() == TYPE_INT_CODE
                        || logParameter.getType() == TYPE_UHEX_CODE
                        || logParameter.getType() == TYPE_UINT_CODE)) {
            mLogDogCyclicData.put(integer);
        } else {
            mErrorCode = ERROR_PARAMETER_MISMATCH;
        }
        return this;
    }

    @Override
    public LogMessageBuilder add(boolean bool) {
        if (nextParam() != null) {
            add(bool ? "true" : "false", false);
        } else {
            mErrorCode = ERROR_LENGTH_MISMATCH;
        }
        return this;
    }

    @Override
    public LogMessageBuilder add(String string, boolean useCustomLength) {
        LogParameter logParameter;
        if ((logParameter = nextParam()) != null) {
            if (logParameter.getType() == TYPE_STRING_CODE) {
                int length = Math.min(MAX_STRING_SIZE, logParameter.getSize());
                if (string == null) {
                    string = "";
                } else {
                    if (string.length() > length) {
                        string = string.substring(START_STRING_POINT, length);
                    } else {
                        length = string.length();
                    }
                }
                mLogDogCyclicData.put(length, setDesiredStringSize(string, length));
            } else {
                mErrorCode = ERROR_PARAMETER_MISMATCH;
            }
        }
        return this;
    }

    @Override
    public LogMessageBuilder d(String string) {
        mLogDogCyclicData = new LogdogCyclicData(mLogId + 1);
        String stringToLog;
        if (string == null) {
            stringToLog = "";
        } else if (string.length() > MAX_STRING_SIZE) {
            stringToLog = string.substring(START_STRING_POINT, MAX_STRING_SIZE);
        } else {
            stringToLog = string;
        }
        mLogDogCyclicData.put(stringToLog.length(), stringToLog);
        return this;
    }

    @Override
    public LogMessageBuilder add(LinkAddress address) {
        addToString(address);
        return this;
    }

    @Override
    public LogMessageBuilder add(ParcelUuid uuid) {
        add(shortenUuid(uuid));
        return this;
    }

    @Override
    public LogMessageBuilder add(ResultCode code) {
        add(ResultCode.getStringRepresentationFor(code.getCode()), false);
        return this;
    }

    @Override
    public LogMessageBuilder add(NetworkDeviceInformation info) {
        addToString(info);
        return this;
    }

    @Override
    public LogMessageBuilder add(ChangeAvailableEvent event) {
        addToString(event);
        return this;
    }

    private void addHashToLog(Object o) {
        String msg = o == null ? "null" : Integer.toHexString(o.hashCode());
        add(msg, false);
    }

    private void addToString(Object o) {
        String msg = o == null ? "null" : o.toString();
        add(msg, false);
    }

    @Override
    public LogMessageBuilder add(Object o) {
        addHashToLog(o);
        return this;
    }

    @Override
    public int write() {
        mLogDogCyclicData.make();
        mLogWrapper.putMessage(new LogMessage(mLogDogCyclicData, mLogLevel));

        mErrorCode = ERROR_CODE_SUCCESS;
        return mErrorCode;
    }
}
