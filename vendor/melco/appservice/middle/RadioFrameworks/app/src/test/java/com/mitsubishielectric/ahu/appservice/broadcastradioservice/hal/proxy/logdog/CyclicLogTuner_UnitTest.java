/**
 * COPYRIGHT (C) 2018-2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog;

import java.util.ArrayList;
import java.util.List;

import android.hardware.broadcastradio.melco.V1_0.*;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.test.TestUtils;

import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import org.junit.Test;

public class CyclicLogTuner_UnitTest {

    /**
     * UnitTest_CyclicLogTuner_1
     */
    @Test
    public void UnitTest_CyclicLogTuner_1() throws Exception {

        Class<?> asClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogTuner");
        Constructor<?> constructor = asClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object object = constructor.newInstance();
        CyclicLogTuner log = (CyclicLogTuner)object;

        assertEquals(true, log instanceof CyclicLogTuner);
    }

    /**
     * UnitTest_initialize_1
     */
    @Test
    public void UnitTest_initialize_1() {
        try {
            CyclicLogTuner.initialize();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_close_1
     */
    @Test
    public void UnitTest_close_1() {
        try {
            CyclicLogTuner.close();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_sendErrorStatus_1
     */
    @Test
    public void UnitTest_sendErrorStatus_1() {
        int status = 0;

        try {
            CyclicLogTuner.sendErrorStatus(status);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_serviceDied_1
     */
    @Test
    public void UnitTest_serviceDied_1() {
        long cookie = 0;

        try {
            CyclicLogTuner.serviceDied(cookie);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_setAmFmRegionConfig_1
     */
    @Test
    public void UnitTest_setAmFmRegionConfig_1() {
        t_MeAmFmRegionConfig hwConfig = new t_MeAmFmRegionConfig();

        try {
            CyclicLogTuner.setAmFmRegionConfig(hwConfig);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_setDabRegionConfig_1
     */
    @Test
    public void UnitTest_setDabRegionConfig_1() {
        ArrayList<t_MeDabTableEntry> hwDab = new ArrayList<>();
        try {
            CyclicLogTuner.setDabRegionConfig(hwDab);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_isClosed_1
     */
    @Test
    public void UnitTest_isClosed_1() {
        boolean flg = false;

        try {
            CyclicLogTuner.isClosed(flg);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_step_1
     */
    @Test
    public void UnitTest_step_1() {
        boolean hwDirection = false;
        boolean skipSubChannel = false;
        t_MeProgramIdentifier hwId = new t_MeProgramIdentifier();
        int stepSize = 0;

        try {
            CyclicLogTuner.step(hwDirection, skipSubChannel, hwId, stepSize);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_scan_1
     */
    @Test
    public void UnitTest_scan_1() {
        int hwBand = 0;
        byte hwScanType = 0;

        try {
            CyclicLogTuner.scan(hwBand, hwScanType);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_seek_1
     */
    @Test
    public void UnitTest_seek_1() {
        boolean hwDirection = false;
        boolean skipSubChannel = false;
        t_MeProgramIdentifier hwId = new t_MeProgramIdentifier();

        try {
            CyclicLogTuner.seek(hwDirection, skipSubChannel, hwId);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_tune_1
     */
    @Test
    public void UnitTest_tune_1() {
        t_MeProgramSelector hwSelector = new t_MeProgramSelector();
        byte hwMute = 0;

        try {
            CyclicLogTuner.tune(hwSelector, hwMute);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_tuneInterruptAnnouncement_1
     */
    @Test
    public void UnitTest_tuneInterruptAnnouncement_1() {
        t_MeAnnouncement hwAnnouncement = new t_MeAnnouncement();

        try {
            CyclicLogTuner.tuneInterruptAnnouncement(hwAnnouncement);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_cancel_1
     */
    @Test
    public void UnitTest_cancel_1() {
        byte hwCancelType = 0;

        try {
            CyclicLogTuner.cancel(hwCancelType);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_cancelAnnouncement_1
     */
    @Test
    public void UnitTest_cancelAnnouncement_1() {
        t_MeAnnouncement hwAnnouncement = new t_MeAnnouncement();

        try {
            CyclicLogTuner.cancelAnnouncement(hwAnnouncement);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getProgramInformation_1
     */
    @Test
    public void UnitTest_getProgramInformation_1() {
        try {
            CyclicLogTuner.getProgramInformation();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getProgramInformationForResult_1
     */
    @Test
    public void UnitTest_getProgramInformationForResult_1() {
        int result = 0;
        RadioManager.ProgramInfo info = TestUtils.getSampleProgramInfo();

        try {
            CyclicLogTuner.getProgramInformationForResult(result, info);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getLinkProgramInformation_1
     */
    @Test
    public void UnitTest_getLinkProgramInformation_1() {
        try {
            CyclicLogTuner.getLinkProgramInformation();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getLinkProgramInformationForResult_1
     */
    @Test
    public void UnitTest_getLinkProgramInformationForResult_1() {
        int result = 0;
        RadioManager.ProgramInfo info = TestUtils.getSampleProgramInfo();

        try {
            CyclicLogTuner.getLinkProgramInformationForResult(result, info);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getLinkProgramList_1
     */
    @Test
    public void UnitTest_getLinkProgramList_1() {
        try {
            CyclicLogTuner.getLinkProgramList();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getLinkProgramListForResult_1
     */
    @Test
    public void UnitTest_getLinkProgramListForResult_1() {
        List<RadioManager.ProgramInfo> list = new ArrayList<>();

        try {
            CyclicLogTuner.getLinkProgramListForResult(list);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getStationLogoImage_1
     */
    @Test
    public void UnitTest_getStationLogoImage_1() {
        int id = 1;

        try {
            CyclicLogTuner.getStationLogoImage(id);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getAlbumArtImage_1
     */
    @Test
    public void UnitTest_getAlbumArtImage_1() {
        int id = 1;

        try {
            CyclicLogTuner.getAlbumArtImage(id);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getStationList_1
     */
    @Test
    public void UnitTest_getStationList_1() {
        int hwBand = 0;
        byte hwSort = 0;
        byte hwOrder = 0;
        ArrayList<t_MeStationListFilter> hwFilters = new ArrayList<>();

        try {
            CyclicLogTuner.getStationList(hwBand, hwSort, hwOrder, hwFilters);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getStationListForResult_1
     */
    @Test
    public void UnitTest_getStationListForResult_1() {
        List<RadioManager.ProgramInfo> list = new ArrayList<>();
        for(int i = 0; i < 257; i++) {
            list.add(TestUtils.getSampleProgramInfo());
        }

        try {
            CyclicLogTuner.getStationListForResult(list);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getConfigFlg_1
     */
    @Test
    public void UnitTest_getConfigFlg_1() {
        int programBit = 0;

        try {
            CyclicLogTuner.getConfigFlg(programBit);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getConfigFlgForResult_1
     */
    @Test
    public void UnitTest_getConfigFlgForResult_1() {
        int result = 0;
        boolean flg = false;
        int programBit = 0;

        try {
            CyclicLogTuner.getConfigFlgForResult(result, flg, programBit);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_setConfigFlag_1
     */
    @Test
    public void UnitTest_setConfigFlag_1() {
        int programBit = 0;
        boolean flg = false;

        try {
            CyclicLogTuner.setConfigFlag(programBit, flg);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_setConfigFlagForResult_1
     */
    @Test
    public void UnitTest_setConfigFlagForResult_1() {
        int result = 0;
        int programBit = 0;

        try {
            CyclicLogTuner.setConfigFlagForResult(result, programBit);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_setBand_1
     */
    @Test
    public void UnitTest_setBand_1() {
        int hwBand = 0;

        try {
            CyclicLogTuner.setBand(hwBand);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_setMetaDataFilter_1
     */
    @Test
    public void UnitTest_setMetaDataFilter_1() {
        ArrayList<Integer> hwKeys = new ArrayList<>();
        hwKeys.add(e_MeMetadataKey.E_ME_RDS_PS);
        hwKeys.add(e_MeMetadataKey.E_ME_RDS_PTY);
        hwKeys.add(e_MeMetadataKey.E_ME_RBDS_PTY);
        hwKeys.add(e_MeMetadataKey.E_ME_DAB_PTY);
        hwKeys.add(e_MeMetadataKey.E_ME_RDS_RT);
        hwKeys.add(e_MeMetadataKey.E_ME_SONG_TITLE);
        hwKeys.add(e_MeMetadataKey.E_ME_SONG_ARTIST);
        hwKeys.add(e_MeMetadataKey.E_ME_SONG_ALBUM);
        hwKeys.add(e_MeMetadataKey.E_ME_STATION_ICON);
        hwKeys.add(e_MeMetadataKey.E_ME_ALBUM_ART);
        hwKeys.add(e_MeMetadataKey.E_ME_PROGRAM_NAME);
        hwKeys.add(e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME);
        hwKeys.add(e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME_SHORT);
        hwKeys.add(e_MeMetadataKey.E_ME_DAB_SERVICE_NAME);
        hwKeys.add(e_MeMetadataKey.E_ME_DAB_SERVICE_NAME_SHORT);
        hwKeys.add(e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME);
        hwKeys.add(e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME_SHORT);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_TRACKNUMBER);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_COMPOSITION);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_MOVEMENT);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_CONDUCTOR);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_COMPOSER);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_BAND);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_COMMENT);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_GENRE);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_NEWS);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_NEWS_LOCAL);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_STOCKMARKET);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_SPORT);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_LOTTERY);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_HOROSCOPE);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_DAILY_DIVERSION);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_HEALTH);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_EVENT);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_SCENE);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_CINEMA);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_TV);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_DATE_TIME);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_WEATHER);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_TRAFFIC);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_ALARM);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_ADVERTISEMENT);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_URL);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_OTHER);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_SHORT);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_LONG);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_NOW);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_NEXT);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_PART);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_HOST);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_EDITIORIAL_STAFF);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_FREUENCY);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_HOMEPAGE);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_SUBCHANNEL);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_PHONE_HOTLINE);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_PHONE_STUDIO);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_PHONE_OTHER);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_SMS_STUDIO);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_SMS_OTHER);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_EMAIL_HOTLINE);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_EMAIL_STUDIO);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_EMAIL_OTHER);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_MMS_OTHER);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_CHAT);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_CHRT_CENTRE);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_VOTE_QUESTION);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_VOTE_CENTRE);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_PLACE);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_APPOINTMENT);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_IDENTIFIER);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_PURCHASE);
        hwKeys.add(e_MeMetadataKey.E_ME_ITEM_GET_DATA);

        try {
            CyclicLogTuner.setMetaDataFilter(hwKeys);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_setPhaseDiversity_1
     */
    @Test
    public void UnitTest_setPhaseDiversity_1() {
        int hwPhaseDiversity = 0;

        try {
            CyclicLogTuner.setPhaseDiversity(hwPhaseDiversity);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getCurrentEpgList_1
     */
    @Test
    public void UnitTest_getCurrentEpgList_1() {
        try {
            CyclicLogTuner.initialize();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getCurrentEpgListForResult_1
     */
    @Test
    public void UnitTest_getCurrentEpgListForResult_1(){
        ProgramSelector selector = TestUtils.createTestProgramSelector();
        ArrayList<RadioManager.EpgInfo> list = new ArrayList<>();

        try {
            CyclicLogTuner.getCurrentEpgListForResult(selector, list);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }
}
