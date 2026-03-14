/**
 * COPYRIGHT (C) 2018-2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog;

import java.util.ArrayList;
import java.util.HashSet;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.test.TestUtils;

import org.junit.Test;
import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class CyclicLogTunerCallback_UnitTest {

    /**
     * UnitTest_CyclicLogTunerCallback_1
     */
    @Test
    public void UnitTest_CyclicLogTunerCallback_1() throws Exception {

        Class<?> asClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogTunerCallback");
        Constructor<?> constructor = asClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object object = constructor.newInstance();
        CyclicLogTunerCallback log = (CyclicLogTunerCallback)object;

        assertEquals(true, log instanceof CyclicLogTunerCallback);
    }

    /**
     * UnitTest_onError_1
     */
    @Test
    public void UnitTest_onError_1() {
        int status = 0;

        try {
            CyclicLogTunerCallback.onError(status);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onTuneFailed_1
     */
    @Test
    public void UnitTest_onTuneFailed_1() {
        int result = 0;
        t_MeProgramSelector selector = new t_MeProgramSelector();

        try {
            CyclicLogTunerCallback.onTuneFailed(result, selector);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onCurrentProgramInfoChanged_1
     */
    @Test
    public void UnitTest_onCurrentProgramInfoChanged_1() {
        RadioManager.ProgramInfo fwInfo = TestUtils.getSampleProgramInfo();

        try {
            CyclicLogTunerCallback.onCurrentProgramInfoChanged(fwInfo);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onProgramListUpdated_1
     */
    @Test
    public void UnitTest_onProgramListUpdated_1() {
        boolean cleared = false;
        boolean completed = false;
        HashSet<RadioManager.ProgramInfo> added = new HashSet<>();
        added.add(TestUtils.getSampleProgramInfo());
        HashSet<RadioManager.ProgramInfo> updated = new HashSet<>();
        updated.add(TestUtils.getSampleProgramInfo());
        HashSet<ProgramSelector.Identifier> deleted = new HashSet<>();
        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        StationList.Chunk cnvChunk = new StationList.Chunk(cleared, completed, added, updated, deleted);

        try {
            CyclicLogTunerCallback.onProgramListUpdated(cnvChunk);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onAntennaStateChange_1
     */
    @Test
    public void UnitTest_onAntennaStateChange_1() {
        boolean connected = false;

        try {
            CyclicLogTunerCallback.onAntennaStateChange(connected);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onScanProgress_1
     */
    @Test
    public void UnitTest_onScanProgress_1() {
        int progress = 0;

        try {
            CyclicLogTunerCallback.onScanProgress(progress);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onTunerStateChanged_1
     */
    @Test
    public void UnitTest_onTunerStateChanged_1() {
        byte state = 0;

        try {
            CyclicLogTunerCallback.onTunerStateChanged(state);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onAfSwitch_1
     */
    @Test
    public void UnitTest_onAfSwitch_1() {
        RadioManager.ProgramInfo fwInfo = TestUtils.getSampleProgramInfo();

        try {
            CyclicLogTunerCallback.onAfSwitch(fwInfo);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onCurrentEpgChanged_1
     */
    @Test
    public void UnitTest_onCurrentEpgChanged_1() {
        ProgramSelector fwSelector = TestUtils.createTestProgramSelector();
        ArrayList<RadioManager.EpgInfo> fwEpgs = new ArrayList<>();
        fwEpgs.add(TestUtils.getSampleEpginfo());

        try {
            CyclicLogTunerCallback.onCurrentEpgChanged(fwSelector, fwEpgs);
        } catch (Exception e) {
            fail(e.getMessage());
        }
   }
}
