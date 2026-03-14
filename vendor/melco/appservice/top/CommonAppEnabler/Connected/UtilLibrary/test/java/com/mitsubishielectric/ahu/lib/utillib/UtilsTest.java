/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.StringWriter;
import java.io.PrintWriter;

@RunWith(PowerMockRunner.class)
public class UtilsTest {

    @Mock private Throwable mThrowableMock;

    @Test
    public void REF_28855_UT_001_getLastMethodFromThrowable_stackTraceNull() {
        when(mThrowableMock.getStackTrace()).thenReturn(null);

        assertEquals(Utils.getLastMethodFromThrowable(mThrowableMock), "");
    }

    @Test
    public void REF_28855_UT_002_getLastMethodFromThrowable_stackTraceEmpty() {
        StackTraceElement[] stackTraceElements = {};
        when(mThrowableMock.getStackTrace()).thenReturn(stackTraceElements);

        assertEquals(Utils.getLastMethodFromThrowable(mThrowableMock), "");
    }

    @Test
    public void REF_28855_UT_003_getLastMethodFromThrowable() {
        String nullStr = null;
        String expected = "";
        try {
            // the following instructions must be on the same line, because line number is saved in
            // the resulting string
            expected = new Exception().getStackTrace()[0].toString(); nullStr.isEmpty();
        } catch (Exception e) {
            assertEquals(Utils.getLastMethodFromThrowable(e), expected);
        }
    }

    @Test
    public void REF_28855_UT_004_getStackTraceFromThrowable() {
        String nullStr = null;
        String delimeter = " : ";

        try {
            nullStr.isEmpty();
        } catch (Exception e) {
            String message = e.getMessage();
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            String expected = message + delimeter + sw.toString();

            assertEquals(Utils.getStackTraceFromThrowable(e), expected);
        }
    }

    @Test
    public void REF_28855_UT_005_createClass() {
        Utils utils = new Utils();

        assertNotNull(utils);
    }
}
