/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice.utils;

import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;

import org.junit.jupiter.api.Test;


public final class LoggerTest {

    private final String tag = "TAG";
    private final String msg = "MESSAGE";
    private final RuntimeException e = new RuntimeException("THROWABLE");

    @Test
    void UT_001_testLogging() {
       Logger.v(tag, msg);
       Logger.v(tag, msg, e);
       Logger.i(tag, msg);
       Logger.i(tag, msg, e);
       Logger.d(tag, msg);
       Logger.d(tag, msg, e);
       Logger.e(tag, msg);
       Logger.e(tag, msg, e);
    }

    @Test
    void UT_001_testLogCreation() {
        Log log = new Log();
    }
}
