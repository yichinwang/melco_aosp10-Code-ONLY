/**
 * COPYRIGHT (C) 2018-2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog;

import java.lang.reflect.Constructor;
import java.util.ArrayList;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.test.TestUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class CyclicLogTunerDiagCallback_UnitTest {

    /**
     * UnitTest_CyclicLogTunerDiagCallback_1
     */
    @Test
    public void UnitTest_CyclicLogTunerDiagCallback_1() throws Exception {

        Class<?> asClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogTunerDiagCallback");
        Constructor<?> constructor = asClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object object = constructor.newInstance();
        CyclicLogTunerDiagCallback log = (CyclicLogTunerDiagCallback)object;

        assertEquals(true, log instanceof CyclicLogTunerDiagCallback);
    }

    /**
     * UnitTest_onCurrentProgramInfoChangedForDiag_1
     */
    @Test
    public void UnitTest_onCurrentProgramInfoChangedForDiag_1() {
        RadioManager.ProgramInfo fwInfo = TestUtils.getSampleProgramInfo();

        try {
            CyclicLogTunerDiagCallback.onCurrentProgramInfoChangedForDiag(fwInfo);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onTunerStateChangedForDiag_1
     */
    @Test
    public void UnitTest_onTunerStateChangedForDiag_1() {
        byte state = 0;

        try {
            CyclicLogTunerDiagCallback.onTunerStateChangedForDiag(state);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onTunerUseStateChangedForDiag_1
     */
    @Test
    public void UnitTest_onTunerUseStateChangedForDiag_1() {
        ArrayList<RadioManager.TunerUseStatus> useStatus = new ArrayList<>();
        RadioManager.TunerUseStatus status = new RadioManager.TunerUseStatus(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.TUNER_USESTATUS_TYPE_FM_BGS);
        useStatus.add(status);

        try {
            CyclicLogTunerDiagCallback.onTunerUseStateChangedForDiag(useStatus);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onVendorStatusChangedForDiag_1
     */
    @Test
    public void UnitTest_onVendorStatusChangedForDiag_1() {
        int type = 0;
        ArrayList<String> params = new ArrayList<>();
        params.add(new String("Test1"));

        try {
            CyclicLogTunerDiagCallback.onVendorStatusChangedForDiag(type, params);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }
}