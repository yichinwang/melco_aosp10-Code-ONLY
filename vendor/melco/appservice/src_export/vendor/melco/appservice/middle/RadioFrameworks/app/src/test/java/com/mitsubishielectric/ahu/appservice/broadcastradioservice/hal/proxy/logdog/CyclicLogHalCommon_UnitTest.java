/**
 * COPYRIGHT (C) 2018-2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog;

import android.annotation.NonNull;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;
import com.test.TestUtils;

import org.junit.Ignore;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class CyclicLogHalCommon_UnitTest {

    /**
     * UnitTest_CyclicLogHalCommon_1
     */
    @Test
    public void UnitTest_CyclicLogHalCommon_1() throws Exception {

        Class<?> asClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogHalCommon");
        Constructor<?> constructor = asClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object object = constructor.newInstance();
        CyclicLogHalCommon log = (CyclicLogHalCommon)object;

        assertEquals(true, log instanceof CyclicLogHalCommon);
    }

    /**
     * UnitTest_getAnnouncementType_1
     */
    @Test
    public void UnitTest_getAnnouncementType_1() {
        int[] hwTypes = new int[18];
        hwTypes[ 0] = e_MeAnnouncementType.E_ME_RDS_EMERGENCY;
        hwTypes[ 1] = e_MeAnnouncementType.E_ME_RDS_NEWS;
        hwTypes[ 2] = e_MeAnnouncementType.E_ME_RDS_SPORT;
        hwTypes[ 3] = e_MeAnnouncementType.E_ME_RDS_WEATHER;
        hwTypes[ 4] = e_MeAnnouncementType.E_ME_RDS_MISC;
        hwTypes[ 5] = e_MeAnnouncementType.E_ME_RDS_TRAFFIC;
        hwTypes[ 6] = e_MeAnnouncementType.E_ME_DAB_EMERGENCY;
        hwTypes[ 7] = e_MeAnnouncementType.E_ME_DAB_ROAD_TRAFFIC_FLASH;
        hwTypes[ 8] = e_MeAnnouncementType.E_ME_DAB_TRANSPORT_FLASH;
        hwTypes[ 9] = e_MeAnnouncementType.E_ME_DAB_WARNING;
        hwTypes[10] = e_MeAnnouncementType.E_ME_DAB_NEWS;
        hwTypes[11] = e_MeAnnouncementType.E_ME_DAB_WEATHER;
        hwTypes[12] = e_MeAnnouncementType.E_ME_DAB_EVENT_ANNOUNCEMENT;
        hwTypes[13] = e_MeAnnouncementType.E_ME_DAB_SPECIAL_EVENT;
        hwTypes[14] = e_MeAnnouncementType.E_ME_DAB_PROGRAM_INFORMATION;
        hwTypes[15] = e_MeAnnouncementType.E_ME_DAB_SPORTS_REPORT;
        hwTypes[16] = e_MeAnnouncementType.E_ME_DAB_FIANANCIAL_REPORT;
        hwTypes[17] = e_MeAnnouncementType.E_ME_DAB_MISC;

        try {
            CyclicLogHalCommon.getAnnouncementType(hwTypes);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_wirteEpgList_1
     */
    @Test
    public void UnitTest_wirteEpgList_1() {
        int cyclicId = 0;
        ProgramSelector selector = TestUtils.createTestProgramSelector();
        ArrayList<RadioManager.EpgInfo> epgs = new ArrayList<>();
        epgs.add(TestUtils.getSampleEpginfo());
        epgs.add(TestUtils.getSampleEpginfo());

        try {
            CyclicLogHalCommon.wirteEpgList(cyclicId, selector, epgs);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_putEpgList_1
     */
    @Test
    @Ignore("private method access")
    public void UnitTest_putEpgList_1() {
        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(0);
        ArrayList<RadioManager.EpgInfo> epgs = new ArrayList<>();
        epgs.add(TestUtils.getSampleEpginfo());
        epgs.add(TestUtils.getSampleEpginfo());

        try {
//            CyclicLogHalCommon.putEpgList(cyclicData, epgs);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }
}
