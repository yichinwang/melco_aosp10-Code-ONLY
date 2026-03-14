/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib;

import android.os.RemoteException;

import org.junit.jupiter.api.Test;

import java.beans.Transient;
import java.lang.reflect.Field;

import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

/**
 * Tests for LogdogClassLib class The name of the function is defined as
 * YYY - The index number NNN - The original name of function
 *
 * @author Kyrylo Kravtsov
 * @created 02.07.2019
 */
class LogdogSerialExtTest extends LogdogSerialExt {}

class LogdogClassLibTest {

    @Test
    void UT_001() {
        LogdogSerialExtTest lgds = new LogdogSerialExtTest();
        lgds.d(1, "tag", "msg");
    }

    @Test
    void UT_002() {
        LogdogSerialExtTest lgds = new LogdogSerialExtTest();
        lgds.v(1, "tag", "msg");
    }

    @Test
    void UT_003() {
        LogdogSerialExtTest lgds = new LogdogSerialExtTest();
        lgds.e(1, "tag", "msg");
    }

    @Test
    void UT_004() {
        LogdogSerialExtTest lgds = new LogdogSerialExtTest();
        lgds.i(1, "tag", "msg");
    }

    @Test
    void UT_005() {
        LogdogSerialExtTest lgds = new LogdogSerialExtTest();
        lgds.w(1, "tag", "msg");
    }

    @Test
    void UT_006() {
        LogdogSerialExtTest lgds = new LogdogSerialExtTest();
        lgds.d(1, "tag", "msg", new RemoteException());
    }

    @Test
    void UT_007() {
        LogdogSerialExtTest lgds = new LogdogSerialExtTest();
        lgds.v(1, "tag", "msg", new RemoteException());
    }

    @Test
    void UT_008() {
        LogdogSerialExtTest lgds = new LogdogSerialExtTest();
        lgds.e(1, "tag", "msg", new RemoteException());
    }

    @Test
    void UT_009() {
        LogdogSerialExtTest lgds = new LogdogSerialExtTest();
        lgds.i(1, "tag", "msg", new RemoteException());
    }

    @Test
    void UT_010() {
        LogdogSerialExtTest lgds = new LogdogSerialExtTest();
        lgds.w(1, "tag", "msg", new RemoteException());
    }
}
