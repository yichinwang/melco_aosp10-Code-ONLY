package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.MESSAGE_NOT_FOUND;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.MESSAGES;

public class PppUtils {

    private PppUtils() {}

    public static String toStringOrNull(Object object) {
        return object == null ? "null" : object.toString();
    }

    public static String getLogdogMessageById(int logId) {
        return MESSAGES.getOrDefault((Integer) logId, MESSAGE_NOT_FOUND + logId);
    }
}
