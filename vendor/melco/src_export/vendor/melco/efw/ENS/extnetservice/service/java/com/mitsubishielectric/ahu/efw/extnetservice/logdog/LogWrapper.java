/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.logdog;

public interface LogWrapper {

    LogMessageBuilder i(LogDogEvEnumInterface log, String string);

    LogMessageBuilder d(LogDogEvEnumInterface log);

    LogMessageBuilder d(LogDogEvEnumInterface log, String string);

    LogMessageBuilder e(LogDogEvEnumInterface log, String string);

    LogMessageBuilder w(LogDogEvEnumInterface log, String string);

    LogMessageBuilder e(LogDogEvEnumInterface log, String string, Exception ex);

    void putMessage(LogMessage logMessage);

    void write();
}
