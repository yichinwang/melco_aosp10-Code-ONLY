package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import android.os.Handler;
import android.os.RemoteException;

import static com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.*;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService_Prepare;
import com.test.IBinderStub;
import com.test.TestUtils;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 27)
public class TunerDiagAdapter_IntegrateTest {

    @BeforeClass
    public static void setup()  throws Exception {

        try {
            ClassPool cp = ClassPool.getDefault();
            CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
            CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");
            cmEnforcePolicyAccess.setBody("{return;}");
            ccServiceImpl.writeFile("build\\classes");
            ccServiceImpl.toClass();
            ccServiceImpl.defrost();
        } catch (Exception e) {
        }
    }

    /*
     * IntegrateTest_close_1
     * チューナーの終了
     */

    @Test
    public void IntegrateTest_close_1() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        diagAdapter.close();
        int status = diagAdapter.tune(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, 87500, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, status);
    }

    /*
     * IntegrateTest_startDiagEngineeringMode_1
     * DiagMode開始
     */

    @Test
    public void IntegrateTest_startDiagEngineeringMode_1() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int status = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_startDiagEngineeringMode_2
     * EngineeringMode開始
     */

    @Test
    public void IntegrateTest_startDiagEngineeringMode_2() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int status = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_startDiagEngineeringMode_3
     * EngineeringMode開始後にDiagMode開始
     * STATUS_INVALID_OPERATIONが返却されることを確認
     */

    @Test
    public void IntegrateTest_startDiagEngineeringMode_3() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int EngModestatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, status);
    }

    /*
     * IntegrateTest_startDiagEngineeringMode_4
     * EngineeringMode開始後にDiagMode開始
     */

    @Test
    public void IntegrateTest_startDiagEngineeringMode_4() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int status = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_FIRMWAREUPDATE);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_endDiagEngineeringMode_1
     * DiagMode終了
     */

    @Test
    public void IntegrateTest_endDiagEngineeringMode_1() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        int status = diagAdapter.endDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_endDiagEngineeringMode_2
     * EngineeringMode終了
     */

    @Test
    public void IntegrateTest_endDiagEngineeringMode_2() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.endDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_endDiagEngineeringMode_3
     * EngineeringMode終了
     */

        @Test
        public void IntegrateTest_endDiagEngineeringMode_3() throws Exception {

            // TunerDiagAdapter インスタンス取得
            TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int endStatus = diagAdapter.endDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int tuneStatus = diagAdapter.tune(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, 89500, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, tuneStatus);
    }

    /*
     * IntegrateTest_endDiagEngineeringMode_4
     * FirmwareUpdate終了
     */

    @Test
    public void IntegrateTest_endDiagEngineeringMode_4() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_FIRMWAREUPDATE);
        int status = diagAdapter.endDiagEngineeringMode(RadioManager.DIAG_MODE_FIRMWAREUPDATE);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_getSignalQualityFm_1
     * FM受信品質取得
     * IMelcoTunerDiagStubに以下のパラメータを準備
     * DiagFmSignalQuality [mTuner=RadioCommon.ANTENNA_TYPE_MAIN, mLv=50, mMultipath=60, mUsn=70,
     * mIfKHz=80, mBw=85, mMod=90, mInputAgc=95, mFeadbackAgc=100, mLvMain=150, mLvSub=200, mQLv=100]
     */

    @Test
    public void IntegrateTest_getSignalQualityFm_1() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        List<RadioManager.DiagFmSignalQuality> fmSignalQualities = diagAdapter.getSignalQualityFm();
        RadioManager.DiagFmSignalQuality testFmSignalQualities = fmSignalQualities.get(0);

        //mTypeTuner
        assertEquals(RadioCommon.ANTENNA_TYPE_MAIN, testFmSignalQualities.getTypeTuner());
        //mLevel
        assertEquals(50, testFmSignalQualities.getLevel());
        //mMultipath
        assertEquals(60, testFmSignalQualities.getMutipath());
        //mUsn
        assertEquals(70, testFmSignalQualities.getUsn());
        //mIfKHz
        assertEquals(80, testFmSignalQualities.getIfKHz());
        //mBw
        assertEquals(85, testFmSignalQualities.getBw());
        //mMod
        assertEquals(90, testFmSignalQualities.getMod());
        //mInputAgc
        assertEquals(95, testFmSignalQualities.getInputAgc());
        //mFeadbackAgc
        assertEquals(100, testFmSignalQualities.getFeadbackAgc());
        //mLvMain
        assertEquals(150, testFmSignalQualities.getLevelMain());
        //mLvSub
        assertEquals(200, testFmSignalQualities.getLevelSub());
        //mQLv
        assertEquals(100, testFmSignalQualities.getQLevel());
    }

    /*
     * IntegrateTest_getSignalQualityAm_1
     * AM受信品質取得
     * IMelcoTunerDiagStubに以下のパラメータを準備
     * DiagAmSignalQuality [mLv=50, mAdjacent=55, mIfKHz=60, mCoChannel=65, mMod=70, mInputAgc=75, mFeadbackAgc=80]
     */

    @Test
    public void IntegrateTest_getSignalQualityAm_1() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        List<RadioManager.DiagAmSignalQuality> amSignalQualities = diagAdapter.getSignalQualityAm();
        RadioManager.DiagAmSignalQuality testAmSignalQuality = amSignalQualities.get(0);

        //mLv
        assertEquals(50, testAmSignalQuality.getLevel());
        //mAdjacent
        assertEquals(55, testAmSignalQuality.getAdjacent());
        //mIfKHz
        assertEquals(60, testAmSignalQuality.getIfKHz());
        //mCoChannel
        assertEquals(65, testAmSignalQuality.getCoChannel());
        //mMod
        assertEquals(70, testAmSignalQuality.getMod());
        //mInputAgc
        assertEquals(75, testAmSignalQuality.getInputAgc());
        //mFeadbackAgc
        assertEquals(80, testAmSignalQuality.getFeadbackAgc());
    }

    /*
     * IntegrateTest_getAntennaStatus_1
     * アンテナ品質取得
     * IMelcoTunerDiagStubに以下のパラメータを準備
     * ProgramInfo [mFreq=98500, mAntenna=0, mPSV=30, mPSC=80, mStatus=RadioCommon.ANTENNA_STATUS_OPEN]
     */

    @Test
    public void IntegrateTest_getAntennaStatus_1() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        List<RadioManager.DiagAntennaStatus> antennaStatus = diagAdapter.getAntennaStatus();
        RadioManager.DiagAntennaStatus testAntennaStatus = antennaStatus.get(0);

        //mFreq
        assertEquals(98500, testAntennaStatus.getFrequency());
        //mAntenna
        assertEquals(0, testAntennaStatus.getAntenna());
        //mAntenna
        assertEquals(30, testAntennaStatus.getPhantomSupplyVoltage());
        //mAntenna
        assertEquals(80, testAntennaStatus.getPhantomSupplyCurrent());
        //mAntenna
        assertEquals(RadioCommon.ANTENNA_STATUS_OPEN, testAntennaStatus.getAntennaStatus());
    }

    /*
     * IntegrateTest_getRadioHistoricalData_1
     * 受信時間取得
     * IMelcoTunerDiagStubに以下のパラメータを準備
     * DiagHistoricalData
     */

    @Test
    public void IntegrateTest_getRadioHistoricalData_1() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        List<RadioManager.DiagHistoricalData> historicalData = diagAdapter.getRadioHistoricalData();
        RadioManager.DiagHistoricalData testHistoricalDataFm = historicalData.get(0);
        RadioManager.DiagHistoricalData testHistoricalDataAm = historicalData.get(1);

        //mBand FM
        assertEquals(RadioStandard.BAND_FM, testHistoricalDataFm.getBand());
        //mTime FM
        assertEquals(15, testHistoricalDataFm.getTotalusagetime());

        //mBand AM
        assertEquals(RadioStandard.BAND_AM, testHistoricalDataAm.getBand());
        //mTime AM
        assertEquals(30, testHistoricalDataAm.getTotalusagetime());
    }

    /*
     * IntegrateTest_tune_6
     * Diag/Eng用tune選局 (FM、MainTuner指定)
     */

    @Test
    public void IntegrateTest_tune_6() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.tune(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, 87500, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_tune_7
     * Diag/Eng用tune選局 (AM、MainTuner指定)
     */

    @Test
    public void IntegrateTest_tune_7() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.tune(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN, 560, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_tune_8
     * Diag/Eng用tune選局 (FM、SubTuner指定)
     */

    @Test
    public void IntegrateTest_tune_8() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.tune(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_SUB, 87500, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_tune_9
     * Diag/Eng用tune選局 (AM、SubTuner指定)
     */

    @Test
    public void IntegrateTest_tune_9() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.tune(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_SUB, 560, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_9
     * FM TuneUp (MainTuner指定)
     */

    @Test
    public void IntegrateTest_step_9() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.step(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_UP);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_10
     * FM TuneDown (MainTuner指定)
     */

    @Test
    public void IntegrateTest_step_10() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.step(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_DOWN);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_11
     * AM TuneUp (MainTuner指定)
     */

    @Test
    public void IntegrateTest_step_11() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.step(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_UP);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_12
     * AM TuneDown (MainTuner指定)
     */

    @Test
    public void IntegrateTest_step_12() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.step(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_DOWN);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_13
     * FM TuneUp (SubTuner指定)
     */

    @Test
    public void IntegrateTest_step_13() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.step(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_SUB, RadioCommon.DIRECTION_UP);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_14
     * FM TuneDown (SubTuner指定)
     */

    @Test
    public void IntegrateTest_step_14() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.step(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_SUB, RadioCommon.DIRECTION_DOWN);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_15
     * AM TuneDown (SubTuner指定)
     */

    @Test
    public void IntegrateTest_step_15() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.step(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_DOWN);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_16
     * AM TuneUp (SubTuner指定)
     */

    @Test
    public void IntegrateTest_step_16() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.step(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_UP);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_cancel_3
     * cancelSeek
     */

    @Test
    public void IntegrateTest_cancel_3() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.cancelSeek();
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_cancel_4
     * stopSeek
     */

    @Test
    public void IntegrateTest_cancel_4() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.stopSeek();
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_cancel_5
     * cancelStep
     */

    @Test
    public void IntegrateTest_cancel_5() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.cancelStep();
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_cancel_6
     * stopStep
     */

    @Test
    public void IntegrateTest_cancel_6() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.stopStep();
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_setBand_2
     * AMバンド切り替え
     */

    @Test
    public void IntegrateTest_setBand_2() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.setBand(RadioStandard.BAND_AM);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_setBand_3
     * FMバンド切り替え
     */

    @Test
    public void IntegrateTest_setBand_3() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.setBand(RadioStandard.BAND_FM);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_setBand_4
     * TIバンド切り替え
     */

    @Test
    public void IntegrateTest_setBand_4() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.setBand(RadioStandard.BAND_TI);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_getProgramInformation_2
     * カレント放送局情報取得
     * IMelcoTunerDiagに以下のパラメータを準備
     * PInfo [Band=1, Logical=Id(2, 57345), Physical=Id(1, 98100), linkNum=0, SignalQ=0, Flg=2, Name=, Id=57345, Pty=0]
     */

    @Test
    public void IntegrateTest_getProgramInformation_2() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        RadioManager.ProgramInfo programInfo = diagAdapter.getProgramInformation();
        assertEquals(true, programInfo instanceof RadioManager.ProgramInfo);


    }

    /*
     * IntegrateTest_writeDevice_1
     * TunerICレジスタWrite
     */

    @Test
    public void IntegrateTest_writeDevice_1() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        int status = diagAdapter.writeDevice(18, "wd380c00f1476c0dba");
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_readDevice_1
     * TunerICレジスタRead
     * IMelcoTunerDiagStubに以下のパラメータをセット
     * readDevice
     */

    @Test
    public void IntegrateTest_readDevice_1() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        RadioManager.DeviceReadData readData = diagAdapter.readDevice(18, "rd3800120000000001");

        //result
        assertEquals(RadioCommon.STATUS_OK, readData.getResult());
        //length
        assertEquals(4,readData.getLength());
        //readAddress
        assertEquals("0dba", readData.getReadData());
    }

    /*
     * IntegrateTest_getSignalQualityDab_1
     * DAB受信品質取得
     * IMelcoTunerDiagStubに以下のパラメータを準備
     * DiagAmSignalQuality [mTypeTuner=RadioCommon.ANTENNA_TYPE_MAIN, mFrequency=174928, mLevel=60, mSn=70,
     * mBerSignificant=80, mBerExponent=85]
     */

    @Test
    public void IntegrateTest_getSignalQualityDab_1() throws Exception {

        // TunerDiagAdapter インスタンス取得
        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();

        int startStatus = diagAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE);
        List<RadioManager.DiagDabSignalQuality> dabSignalQualities = diagAdapter.getSignalQualityDab();
        RadioManager.DiagDabSignalQuality testDabSignalQuality = dabSignalQualities.get(0);

        //mTypeTuner
        assertEquals(RadioCommon.ANTENNA_TYPE_MAIN, testDabSignalQuality.getTypeTuner());
        //mFrequency
        assertEquals(174928, testDabSignalQuality.getFrequency());
        //mLevel
        assertEquals(60, testDabSignalQuality.getLevel());
        //mSn
        assertEquals(70, testDabSignalQuality.getSn());
        //mBerSignificant
        assertEquals(80, testDabSignalQuality.getBerSignificant());
        //mBerExponent
        assertEquals(85, testDabSignalQuality.getBerExponent());
    }



    //TunerDiag用プロパティ
    public static TunerDiagAdapter getTunerDiagAdapter() throws Exception {

        // mode_modules = 0 or 1 (カバレッジ対応用、通るパスが変わる)
        int mode_modules = 1;

        // hal\BroadcastRadioServiceのインスタンス取得
        BroadcastRadioService_Prepare broadcastRadioService_prepare = new BroadcastRadioService_Prepare();
        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService melcoHal = broadcastRadioService_prepare.getMelcoHal();
        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService melcoHalSpy = Mockito.spy(melcoHal);

        // hal\BroadcastRadioServiceのloadRadioTunerModulesをスタブ化
        RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
        ArrayList<RadioManager.ModuleProperties> modules = new ArrayList<>();
        modules.add(moduleProperties);
        Mockito.doReturn(modules).when(melcoHalSpy).loadRadioTunerModules(ArgumentMatchers.anyInt());


        // melco\BroadcastRadioService$ServiceImplのインスタンスを取得
        Object serviceImpl = getServiceImpl(mode_modules, melcoHalSpy);

        RadioManager radioManager = RadioManager.getInstance();

        // メンバ変数のスタブ化
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, serviceImpl);

        return (TunerDiagAdapter) radioManager.openDiagSession(new RadioDiagCallbackStub(), new Handler());

    }

    public static Object getServiceImpl(int mode_modules, com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService melcoHal) throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        // 内部クラスの取得
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);

        if(mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 0);
        }

        // メンバ変数を、hal\BroadcastRadioServiceのインスタンスに置き換え
        Field fieldMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        fieldMelcoHal.setAccessible(true);
        fieldMelcoHal.set(broadcastRadioService, melcoHal);

        return target;
    }

    //CallBack用のインスタンスを生成するためにITunerDiagを取得
    public static ITunerDiag getITunerDiag() throws Exception {

        TunerDiagAdapter diagAdapter = getTunerDiagAdapter();
        Field field = TunerDiagAdapter.class.getDeclaredField("mTuner");
        field.setAccessible(true);
        ITunerDiag tunerDiag = (ITunerDiag) field.get(diagAdapter);
        return tunerDiag;
    }


}
