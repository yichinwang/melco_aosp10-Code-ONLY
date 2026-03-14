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

public class CyclicLogTunerDiag_UnitTest {

    /**
     * UnitTest_CyclicLogTunerDiag_1
     */
    @Test
    public void UnitTest_CyclicLogTunerDiag_1() throws Exception {

        Class<?> asClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogTunerDiag");
        Constructor<?> constructor = asClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object object = constructor.newInstance();
        CyclicLogTunerDiag log = (CyclicLogTunerDiag)object;

        assertEquals(true, log instanceof CyclicLogTunerDiag);
    }

    /**
     * UnitTest_close_1
     */
    @Test
    public void UnitTest_close_1() {
            try {
                CyclicLogTunerDiag.close();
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
            CyclicLogTunerDiag.isClosed(flg);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_startDiagEngineeringMode_1
     */
    @Test
    public void UnitTest_startDiagEngineeringMode_1() {
        byte hwDiagMode = 0;

        try {
            CyclicLogTunerDiag.startDiagEngineeringMode(hwDiagMode);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_endDiagEngineeringMode_1
     */
    @Test
    public void UnitTest_endDiagEngineeringMode_1() {
        @RadioManager.DiagMode int diagMode = RadioManager.DIAG_MODE_DIAG;

        try {
            CyclicLogTunerDiag.endDiagEngineeringMode(diagMode);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getSignalQualityFm_1
     */
    @Test
    public void UnitTest_getSignalQualityFm_1() {
        try {
            CyclicLogTunerDiag.getSignalQualityFm();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getSignalQualityFmForResult_1
     */
    @Test
    public void UnitTest_getSignalQualityFmForResult_1() {
        int result = 0;
        ArrayList<RadioManager.DiagFmSignalQuality> qualitys = new ArrayList<>();
        RadioManager.DiagFmSignalQuality quality = new RadioManager.DiagFmSignalQuality(
                RadioCommon.TUNER_TYPE_MAIN,
                87500,
                50,0,
                0,0,0,0,0, 0,0, 0,0
        );
        qualitys.add(quality);

        try {
            CyclicLogTunerDiag.getSignalQualityFmForResult(result, qualitys);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getSignalQualityAm_1
     */
    @Test
    public void UnitTest_getSignalQualityAm_1() {
        try {
            CyclicLogTunerDiag.getSignalQualityAm();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getSignalQualityAmForResult_1
     */
    @Test
    public void UnitTest_getSignalQualityAmForResult_1() {
        int result = 0;
        ArrayList<RadioManager.DiagAmSignalQuality> qualitys = new ArrayList<>();
        RadioManager.DiagAmSignalQuality quality = new RadioManager.DiagAmSignalQuality(
                1620,
                50,0,0,0,0,0,0
        );
        qualitys.add(quality);

        try {
            CyclicLogTunerDiag.getSignalQualityAmForResult(result, qualitys);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getSignalQualityDab_1
     */
    @Test
    public void UnitTest_getSignalQualityDab_1() {
        try {
            CyclicLogTunerDiag.getSignalQualityDab();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getSignalQualityDabForResult_1
     */
    @Test
    public void UnitTest_getSignalQualityDabForResult_1() {
        int result = 0;
        ArrayList<RadioManager.DiagDabSignalQuality> qualitys = new ArrayList<>();
        RadioManager.DiagDabSignalQuality quality = new RadioManager.DiagDabSignalQuality(
                RadioCommon.TUNER_TYPE_MAIN,
                174928,0,0,0,0,0,
                0xD300, 0xFF, 0x3D313, 0, 0
        );
        qualitys.add(quality);

        try {
            CyclicLogTunerDiag.getSignalQualityDabForResult(result, qualitys);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getAntennaStatus_1
     */
    @Test
    public void UnitTest_getAntennaStatus_1() {
        try {
            CyclicLogTunerDiag.getAntennaStatus();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getAntennaStatusForResult_1
     */
    @Test
        public void UnitTest_getAntennaStatusForResult_1() {
        int result = 0;
        ArrayList<RadioManager.DiagAntennaStatus> statuses = new ArrayList<>();
        RadioManager.DiagAntennaStatus status = new RadioManager.DiagAntennaStatus(
                RadioCommon.ANTENNA_STATUS_NOMAL, 0,0,0,0
        );
        statuses.add(status);

        try {
            CyclicLogTunerDiag.getAntennaStatusForResult(result, statuses);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getRadioHistoricalData_1
     */
    @Test
    public void UnitTest_getRadioHistoricalData_1() {
        try {
            CyclicLogTunerDiag.getRadioHistoricalData();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getRadioHistoricalDataForResult_1
     */
    @Test
    public void UnitTest_getRadioHistoricalDataForResult_1() {
        int result = 0;
        ArrayList<RadioManager.DiagHistoricalData> dataes = new ArrayList<>();
        RadioManager.DiagHistoricalData data = new RadioManager.DiagHistoricalData(
                RadioStandard.BAND_FM, 0
        );
        dataes.add(data);

        try {
            CyclicLogTunerDiag.getRadioHistoricalDataForResult(result, dataes);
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
        byte hwTunerType = 0;
        byte hwMute = 0;

        try {
            CyclicLogTunerDiag.tune(hwSelector, hwTunerType, hwMute);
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
        int hwBand = 0;
        byte hwTunerType = 0;

        try {
            CyclicLogTunerDiag.seek(hwDirection, skipSubChannel, hwBand, hwTunerType);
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
        int hwBand = 0;
        byte hwTunerType = 0;

        try {
            CyclicLogTunerDiag.step(hwDirection, skipSubChannel, hwBand, hwTunerType);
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
            CyclicLogTunerDiag.cancel(hwCancelType);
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
            CyclicLogTunerDiag.setBand(hwBand);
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
            CyclicLogTunerDiag.getProgramInformation();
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
            CyclicLogTunerDiag.getProgramInformationForResult(result, info);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_writeDevice_1
     */
    @Test
    public void UnitTest_writeDevice_1() {
        int length = 0;
        String writeData = "Test";

        try {
            CyclicLogTunerDiag.writeDevice(length, writeData);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_readDevice_1
     */
    @Test
    public void UnitTest_readDevice_1() {
        int length = 0;
        String readData = "Test";

        try {
            CyclicLogTunerDiag.readDevice(length, readData);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_readDeviceForResult_1
     */
    @Test
    public void UnitTest_readDeviceForResult_1() {
        int result = 0;
        int length = 0;
        String readData = "Test";

        try {
            CyclicLogTunerDiag.readDeviceForResult(result, length, readData);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getTunerUseState_1
     */
    @Test
    public void UnitTest_getTunerUseState_1() {
        try {
            CyclicLogTunerDiag.getTunerUseState();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getTunerUseStateResult_1
     */
    @Test
    public void UnitTest_getTunerUseStateResult_1() {
        int result = 0;
        ArrayList<RadioManager.TunerUseStatus> useStatus = new ArrayList<>();
        RadioManager.TunerUseStatus status = new RadioManager.TunerUseStatus(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.TUNER_USESTATUS_TYPE_FM_BGS);
        useStatus.add(status);

        try {
            CyclicLogTunerDiag.getTunerUseStateResult(result, useStatus);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getVendorStatus_1
     */
    @Test
    public void UnitTest_getVendorStatus_1(){
        int type = 0;

        try {
            CyclicLogTunerDiag.getVendorStatus(type);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }
}
