/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class MLogTest {

    static {
        System.loadLibrary("logdogcommonjni");
    }

    private static native void setIsNativeMessageStartCalled(boolean value);
    private static native boolean getIsNativeMessageStartCalled();
    private static native void setIsNativeMessageEndCalled(boolean value);
    private static native boolean getIsNativeMessageEndCalled();
    private static native int getNativeMessageEndLogLevel();

    @Test
    void UT_000_constructor() {
        MLog log = new MLog();
    }

    @Test
    void UT_001_initializeMap() {

        int func = 1;
        Map<Integer, String> formats = new HashMap<Integer, String>();

        formats.put(1, "test1");

        MLog.initialize(func, formats);
    }

    @Test
    void UT_002_initializeFormats() {

        int func = 2;
        List<MLog.LogFormat> formats = new ArrayList<MLog.LogFormat>();
        List<MLog.DisplayType> params = new ArrayList<MLog.DisplayType>();

        params.add(new MLog.DisplayTypeDecInt("DisplayTypeDecInt"));
        params.add(new MLog.DisplayTypeHexInt("DisplayTypeHexInt"));
        params.add(new MLog.DisplayTypeString(32, "DisplayTypeString"));
        params.add(new MLog.DisplayTypeFloat("DisplayTypeFloat"));

        formats.add(new MLog.LogFormat(1, "test1"));
        formats.add(new MLog.LogFormat(2, "test2", params));

        MLog.initialize(func, formats);
    }

    @Test
    void UT_003_terminate() {
        MLog.terminate(1);
    }

    @Test
    void UT_004_dumpToCsv() {
        MLog.dumpToCsv(1, "/dev/null");
    }

    @Test
    void UT_010_fatal_Supported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;
        int nativeEndLogLevel = -1;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        try {
            MLog.f(1, 1, arg0, arg1, arg2);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();
        nativeEndLogLevel = getNativeMessageEndLogLevel();

        assertTrue(nativeStartCalled);
        assertTrue(nativeEndCalled);
        assertEquals(nativeEndLogLevel, 0);
        assertFalse(exceptionThrown);
    }

    @Test
    void UT_011_fatal_Unsupported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        Double arg3 = 0.0;
        long arg4 = 0;
        try {
            MLog.f(1, 1, arg0, arg1, arg2, arg3, arg4);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();

        assertFalse(nativeStartCalled);
        assertFalse(nativeEndCalled);
        assertTrue(exceptionThrown);
    }

    @Test
    void UT_020_error_Supported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;
        int nativeEndLogLevel = -1;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        try {
            MLog.e(1, 1, arg0, arg1, arg2);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();
        nativeEndLogLevel = getNativeMessageEndLogLevel();

        assertTrue(nativeStartCalled);
        assertTrue(nativeEndCalled);
        assertEquals(nativeEndLogLevel, 1);
        assertFalse(exceptionThrown);
    }

    @Test
    void UT_021_error_Unsupported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        Double arg3 = 0.0;
        long arg4 = 0;
        try {
            MLog.e(1, 1, arg0, arg1, arg2, arg3, arg4);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();

        assertFalse(nativeStartCalled);
        assertFalse(nativeEndCalled);
        assertTrue(exceptionThrown);
    }

    @Test
    void UT_030_warning_Supported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;
        int nativeEndLogLevel = -1;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        try {
            MLog.w(1, 1, arg0, arg1, arg2);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();
        nativeEndLogLevel = getNativeMessageEndLogLevel();

        assertTrue(nativeStartCalled);
        assertTrue(nativeEndCalled);
        assertEquals(nativeEndLogLevel, 2);
        assertFalse(exceptionThrown);
    }

    @Test
    void UT_031_warning_Unsupported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        Double arg3 = 0.0;
        long arg4 = 0;
        try {
            MLog.w(1, 1, arg0, arg1, arg2, arg3, arg4);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();

        assertFalse(nativeStartCalled);
        assertFalse(nativeEndCalled);
        assertTrue(exceptionThrown);
    }

    @Test
    void UT_040_info_Supported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;
        int nativeEndLogLevel = -1;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        try {
            MLog.i(1, 1, arg0, arg1, arg2);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();
        nativeEndLogLevel = getNativeMessageEndLogLevel();

        assertTrue(nativeStartCalled);
        assertTrue(nativeEndCalled);
        assertEquals(nativeEndLogLevel, 3);
        assertFalse(exceptionThrown);
    }

    @Test
    void UT_041_info_Unsupported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        Double arg3 = 0.0;
        long arg4 = 0;
        try {
            MLog.i(1, 1, arg0, arg1, arg2, arg3, arg4);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();

        assertFalse(nativeStartCalled);
        assertFalse(nativeEndCalled);
        assertTrue(exceptionThrown);
    }

    @Test
    void UT_050_debug_Supported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;
        int nativeEndLogLevel = -1;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        try {
            MLog.d(1, 1, arg0, arg1, arg2);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();
        nativeEndLogLevel = getNativeMessageEndLogLevel();

        assertTrue(nativeStartCalled);
        assertTrue(nativeEndCalled);
        assertEquals(nativeEndLogLevel, 4);
        assertFalse(exceptionThrown);
    }

    @Test
    void UT_051_debug_Unsupported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        Double arg3 = 0.0;
        long arg4 = 0;
        try {
            MLog.d(1, 1, arg0, arg1, arg2, arg3, arg4);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();

        assertFalse(nativeStartCalled);
        assertFalse(nativeEndCalled);
        assertTrue(exceptionThrown);
    }

    @Test
    void UT_060_verbose_Supported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;
        int nativeEndLogLevel = -1;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        try {
            MLog.v(1, 1, arg0, arg1, arg2);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();
        nativeEndLogLevel = getNativeMessageEndLogLevel();

        assertTrue(nativeStartCalled);
        assertTrue(nativeEndCalled);
        assertEquals(nativeEndLogLevel, 5);
        assertFalse(exceptionThrown);
    }

    @Test
    void UT_061_verbose_Unsupported() {
        boolean exceptionThrown = false;
        boolean nativeStartCalled = false;
        boolean nativeEndCalled = false;

        setIsNativeMessageStartCalled(false);
        setIsNativeMessageEndCalled(false);

        int arg0 = 0;
        float arg1 = 0;
        String arg2 = "0";
        Double arg3 = 0.0;
        long arg4 = 0;
        try {
            MLog.v(1, 1, arg0, arg1, arg2, arg3, arg4);
        } catch (IllegalArgumentException ex) {
            exceptionThrown = true;
        }
        nativeStartCalled = getIsNativeMessageStartCalled();
        nativeEndCalled = getIsNativeMessageStartCalled();

        assertFalse(nativeStartCalled);
        assertFalse(nativeEndCalled);
        assertTrue(exceptionThrown);
    }
}
