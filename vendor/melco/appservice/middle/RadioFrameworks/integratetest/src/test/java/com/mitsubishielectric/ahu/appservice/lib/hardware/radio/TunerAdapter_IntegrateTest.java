package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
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
public class TunerAdapter_IntegrateTest {

    @BeforeClass
    public static void setup() throws Exception {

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
     * IntegrateTest_getVariantCoding_1
     * AM BandDescriptor
     */

    @Test
    @SuppressWarnings("deprecation")
    public void IntegrateTest_getVariantCoding_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        RadioManager.VariantCoding variantCoding = adapter.getVariantCoding();

        //mType
        assertEquals(RadioStandard.BAND_AM, variantCoding.getAm().getType());
        //mLowerLimit
        assertEquals(522, variantCoding.getAm().getLowerLimit());
        //mUpperLimit
        assertEquals(1629, variantCoding.getAm().getUpperLimit());
        //mSpacing
        assertEquals(9, variantCoding.getAm().getSpacing());
        //mScanSpacing
        assertEquals(9, variantCoding.getAm().getScanSpacing());
        //mSupported
        assertEquals(true, variantCoding.getAm().isSupported());
        //mTiSupport
        assertEquals(true, variantCoding.getAm().isTiSupport());
        //mTiAnnouncementSupport
        assertEquals(false, variantCoding.getAm().isTiAnnouncementSupport());
    }

    /*
     * IntegrateTest_getVariantCoding_2
     * FM BandDescriptor
     */

    @Test
    @SuppressWarnings("deprecation")
    public void IntegrateTest_getVariantCoding_2() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();
        RadioManager.VariantCoding variantCoding = adapter.getVariantCoding();


        //mType
        assertEquals(RadioStandard.BAND_FM, variantCoding.getFm().getType());
        //mLowerLimit
        assertEquals(76000, variantCoding.getFm().getLowerLimit());
        //mUpperLimit
        assertEquals(95000, variantCoding.getFm().getUpperLimit());
        //mSpacing
        assertEquals(100, variantCoding.getFm().getSpacing());
        //mScanSpacing
        assertEquals(100, variantCoding.getFm().getScanSpacing());
        //mSupported
        assertEquals(true, variantCoding.getFm().isSupported());
        //mTiSupport
        assertEquals(RadioStandard.DEEMPHASIS_UNKOWN, variantCoding.getFm().getDeemphasis());
        //mTiAnnouncementSupport
        assertEquals(RadioStandard.RDS_PTY_NONE, variantCoding.getFm().getRdsType());
    }

    /*
     * IntegrateTest_getVariantCoding_3
     * DAB BandDescriptor
     */

    @Test
    @SuppressWarnings("deprecation")
    public void IntegrateTest_getVariantCoding_3() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();
        RadioManager.VariantCoding variantCoding = adapter.getVariantCoding();
        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        //mType
        assertEquals(RadioStandard.BAND_DAB, variantCoding.getDab().getType());
        //mLowerLimit
        assertEquals(0, variantCoding.getDab().getLowerLimit());
        //mUpperLimit
        assertEquals(0, variantCoding.getDab().getUpperLimit());
        //mSpacing
        assertEquals(0, variantCoding.getDab().getSpacing());
        //mScanSpacing
        assertEquals(0, variantCoding.getDab().getScanSpacing());
        //mSupported
        assertEquals(false, variantCoding.getDab().isSupported());
        //mTiSupport
        assertEquals(map, variantCoding.getDab().getChannelInfo());
        //mTiAnnouncementSupport
        assertEquals(RadioStandard.SERVICELINK_TYPE_ON, variantCoding.getDab().getServiceLinkType());

    }

    /*
     * IntegrateTest_tune_1
     * tune (HD-AM)
     */

    @Ignore
    @Test
    public void IntegrateTest_tune_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getHdTunerAdapter();

        int status = adapter.tune(BAND_AM_HD, 650, HDRADIO_SUBCHANNEL_MPS, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_tune_2
     * tune (HD-FM)
     */

    @Test
    public void IntegrateTest_tune_2() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getHdTunerAdapter();

        int status = adapter.tune(BAND_FM_HD, 90000, HDRADIO_SUBCHANNEL_MPS, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_tune_3
     * tune (AM)※HD_Radio未対応
     */

    @Test
    public void IntegrateTest_tune_3() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.tune(BAND_AM, 650, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_tune_4
     * tune (AM)※HD_Radio未対応
     * 周波数範囲外
     */

    @Test
    public void IntegrateTest_tune_4() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.tune(BAND_AM, 1700, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_BAD_VALUE, status);
    }

    /*
     * IntegrateTest_tune_5
     * tune (FM)※HD_Radio未対応
     */

    @Test
    public void IntegrateTest_tune_5() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.tune(BAND_FM, 87500, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_tune_6
     * tune (FM)※HD_Radio未対応
     * 周波数範囲外
     */

    @Test
    public void IntegrateTest_tune_6() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.tune(BAND_FM, 97000, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_BAD_VALUE, status);
    }

    /*
     * IntegrateTest_tune_7
     * tune (TI)
     */

    @Test
    public void IntegrateTest_tune_7() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.tune(BAND_TI, 1620, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_tune_8
     * tune (TI)
     */

    @Test
    public void IntegrateTest_tune_8() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.tune(BAND_TI, 1619, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_BAD_VALUE, status);
    }

    /*
     * IntegrateTest_tune_9
     * tune (FM ServiceId選局)
     */

    @Test
    public void IntegrateTest_tune_9() throws Exception {

        //RadioManager.ServiceId
        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(BAND_FM, 37138, ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
                90000, ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.tune(serviceId, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_setMetaDataFilter_1
     * メタデータのフィルタリング設定
     */

    @Test
    public void IntegrateTest_setMetaDataFilter_1() throws Exception {

        List<String> keys = new ArrayList<>();
        keys.add(RadioMetadata.METADATA_KEY_RDS_PS);
        keys.add(RadioMetadata.METADATA_KEY_RDS_PTY);
        keys.add(RadioMetadata.METADATA_KEY_RBDS_PTY);

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.setMetaDataFilter(keys);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_programList_1
     * StationListの取得(PTYCodeフィルタ)
     * Frameworkではソートを行わないのでHal側から値が取得できるかテストする。
     */

    @Test
    public void IntegrateTest_programList_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();
        List<RadioManager.ProgramInfo> programInfoList = adapter.getStationListOnFilterByPty(RadioStandard.BAND_FM, RadioStandard.RDS_PTY_NONE,
                RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING, true);

        for(int i=0 ; i<programInfoList.size(); i++) {
            assertEquals(true, programInfoList.get(i) instanceof RadioManager.ProgramInfo);
        }
    }

    /*
     * IntegrateTest_programList_2
     * StationListの取得(Emsambleフィルタ)
     * Frameworkではソートを行わないのでHal側から値が取得できるかテストする。
     */

    @Test
    public void IntegrateTest_programList_2() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();
        List<RadioManager.ProgramInfo> programInfoList = adapter.getStationListOnFilterByEnsemble(RadioStandard.BAND_FM, 100,
                RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING, true);

        for(int i=0 ; i<programInfoList.size(); i++) {
            assertEquals(true, programInfoList.get(i) instanceof RadioManager.ProgramInfo);
        }
    }

    /*
     * IntegrateTest_programList_3
     * フィルターなしでstationListの取得
     * LADIR-1528対応
     */

//    @Test
//    public void IntegrateTest_programList_3() throws Exception {
//
//        // TunerAdapter インスタンス取得
//        TunerAdapter adapter = getTunerAdapter();
//        List<RadioManager.ProgramInfo> programInfoList = adapter.getStationList(RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY,
//                RadioCommon.SORT_ORDER_ASCENDING);
//
//        for(int i=0; i<programInfoList.size(); i++) {
//            assertEquals(true, programInfoList.get(i) instanceof RadioManager.ProgramInfo);
//        }
//
//    }

    /*
     * IntegrateTest_close_1
     * チューナーの取得
     */

    @Test
    public void IntegrateTest_close_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();
        adapter.close();

        int status = adapter.tune(RadioStandard.BAND_FM, 87500, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, status);
    }

    /*
     * IntegrateTest_setBand_1
     * Band切り替え
     */

    @Test
    public void IntegrateTest_setBand_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.setBand(RadioStandard.BAND_FM);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_getBand_1
     * Band取得(FMをセット)
     */

    @Test
    @SuppressWarnings("deprecation")
    public void IntegrateTest_getBand_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        // TunerCallbackAdapter インスタンス取得
        Field field = TunerAdapter.class.getDeclaredField("mCallback");
        field.setAccessible(true);
        TunerCallbackAdapter tunerCallbackAdapter = (TunerCallbackAdapter) field.get(adapter);

        //RadioManager.ProgramInfo生成
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        tunerCallbackAdapter.onCurrentProgramInfoChanged(programInfo);

        int band = adapter.getBand();
        assertEquals(RadioStandard.BAND_FM, band);
    }

    /*
     * IntegrateTest_seek_1
     * FM SeekUp、skipSubChannel 無効
     */

    @Test
    public void IntegrateTest_seek_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.seek(RadioCommon.DIRECTION_UP, false, 90000);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_seek_2
     * FM SeekDown、skipSubChannel 無効
     */

    @Test
    public void IntegrateTest_seek_2() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.seek(RadioCommon.DIRECTION_DOWN, false, 90000);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_seek_3
     * AM SeekUp、skipSubChannel 無効
     */

    @Test
    public void IntegrateTest_seek_3() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.seek(RadioCommon.DIRECTION_UP, false, 650);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_seek_4
     * AM SeekDown、skipSubChannel 無効
     */

    @Test
    public void IntegrateTest_seek_4() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.seek(RadioCommon.DIRECTION_DOWN, false, 650);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_seek_5
     * FM SeekUp、skipSubChannel 有効
     */

    @Test
    public void IntegrateTest_seek_5() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getHdTunerAdapter();

        int status = adapter.seek(RadioCommon.DIRECTION_UP, true, 90000);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_seek_6
     * FM SeekDown、skipSubChannel 有効
     */

    @Test
    public void IntegrateTest_seek_6() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getHdTunerAdapter();

        int status = adapter.seek(RadioCommon.DIRECTION_DOWN, true, 90000);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_seek_7
     * AM SeekUp、skipSubChannel 有効
     */

    @Test
    public void IntegrateTest_seek_7() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getHdTunerAdapter();

        int status = adapter.seek(RadioCommon.DIRECTION_UP, true, 650);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_seek_8
     * AM SeekDown、skipSubChannel 有効
     */

    @Test
    public void IntegrateTest_seek_8() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getHdTunerAdapter();

        int status = adapter.seek(RadioCommon.DIRECTION_DOWN, true, 650);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_getProgramInformation_1
     */

    @Test
    @SuppressWarnings("deprecation")
    public void IntegrateTest_getProgramInformation_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        //RadioManager.Programinfo作成
        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);
        RadioManager.ProgramInfo[] programInfos = { programInfo };

        int status = adapter.getProgramInformation(programInfos);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_1
     * FM StepUp skipSubChannel 無効
     */

    @Test
    public void IntegrateTest_step_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_UP, false, 92000);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_2
     * FM StepDown skipSubChannel 無効
     */

    @Test
    public void IntegrateTest_step_2() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_DOWN, false, 92000);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_3
     * AM StepUp skipSubChannel 無効
     */

    @Test
    public void IntegrateTest_step_3() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_UP, false, 650);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_4
     * AM StepDown skipSubChannel 無効
     */

    @Test
    public void IntegrateTest_step_4() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_DOWN, false, 650);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_5
     * FM StepUp skipSubChannel 有効
     */

    @Test
    public void IntegrateTest_step_5() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_UP, true, 92000);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_6
     * FM StepDown skipSubChannel 有効
     */

    @Test
    public void IntegrateTest_step_6() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_DOWN, true, 92000);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_7
     * FM StepDown skipSubChannel 有効
     */

    @Test
    public void IntegrateTest_step_7() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_UP, true, 650);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_8
     * FM StepDown skipSubChannel 有効
     */

    @Test
    public void IntegrateTest_step_8() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_DOWN, true, 650);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_scan_1
     * scan FM
     */

    @Test
    public void IntegrateTest_scan_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.scan(RadioStandard.BAND_FM, RadioCommon.TUNER_SCAN_TYPE_FORETUNER);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_scan_2
     * scan AM
     */

    @Test
    public void IntegrateTest_scan_2() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.scan(RadioStandard.BAND_AM, RadioCommon.TUNER_SCAN_TYPE_FORETUNER);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_cancel_1
     * cancelSeek Seekのキャンセル
     * LADIR-1529対応
     */

//    @Test
//    public void IntegrateTest_cancel_1() throws Exception {
//
//        // TunerAdapter インスタンス取得
//        TunerAdapter adapter = getTunerAdapter();
//
//        int status = adapter.cancelSeek(RadioManager.CANCEL_TYPE_CANCEL);
//        assertEquals(RadioCommon.STATUS_OK, status);
//    }

    /*
     * IntegrateTest_cancel_2
     * cancelScan Scanのキャンセル
     * LADIR-1529対応
     */

//    @Test
//    public void IntegrateTest_cancel_2() throws Exception {
//
//        // TunerAdapter インスタンス取得
//        TunerAdapter adapter = getTunerAdapter();
//
//        int status = adapter.cancelScan(RadioManager.CANCEL_TYPE_CANCEL);
//        assertEquals(RadioCommon.STATUS_OK, status);
//    }

    /*
     * IntegrateTest_cancel_3
     * cancelStep Stepのキャンセル
     * LADIR-1529対応
     */

//    @Test
//    public void IntegrateTest_cancel_3() throws Exception {
//
//        // TunerAdapter インスタンス取得
//        TunerAdapter adapter = getTunerAdapter();
//
//        int status = adapter.cancelStep(RadioManager.CANCEL_TYPE_CANCEL);
//        assertEquals(RadioCommon.STATUS_OK, status);
//    }

    /*
     * IntegrateTest_tuneInterruptAnnouncement_1
     */

    @Test
    public void IntegrateTest_tuneInterruptAnnouncement_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        // RadioManager.ServiceId生成
        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(BAND_FM, 37138, ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
                102900, ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);

        int status = adapter.tuneInterruptAnnouncement(serviceId, RadioAnnouncement.TYPE_RDS_PTY_SPORTS);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_cancelAnnouncement_1
     */

    @Test
    public void IntegrateTest_cancelAnnouncement_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        // RadioManager.ServiceId生成
        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(BAND_FM, 37138, ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
                102900, ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);

        int status = adapter.cancelAnnouncement(serviceId, RadioAnnouncement.TYPE_RDS_PTY_SPORTS);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_setAf_1
     */

    @Test
    public void IntegrateTest_setAf_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.setAf(RadioStandard.AF_TYPE_ON);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_setServiceLink_1
     */

    @Test
    public void IntegrateTest_setServiceLink_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.setServiceLink(RadioStandard.SERVICELINK_TYPE_ON);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_setHdRadio_1
     * 現時点では非サポート
     */

    @Test
    @Ignore("HD-Radioは非サポートなので後ほど行う")
    public void IntegrateTest_setHdRadio_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.setHdRadio(RadioStandard.HDRADIO_TYPE_ON);
        assertEquals(RadioCommon.STATUS_UNSUPPORTED, status);
    }

    /*
     * IntegrateTest_getAf_1
     * Halから値が取得できているか確認する
     * ※AF_TYPE_REGIONの変換ミス。R10の修正コードで確認
     */

    @Test
    public void IntegrateTest_getAf_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.setAf(RadioStandard.AF_TYPE_REGION);
        int statusAf = adapter.getAf();
        assertEquals(RadioStandard.AF_TYPE_REGION, statusAf);
    }

    /*
     * IntegrateTest_getServiceLink_1
     * Halから値が取得できているか確認する
     */

    @Test
    public void IntegrateTest_getServiceLink_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.setServiceLink(RadioStandard.SERVICELINK_TYPE_ON);
        int statusServiceLink = adapter.getServiceLink();
        assertEquals(RadioStandard.SERVICELINK_TYPE_ON, statusServiceLink);
    }

    /*
     * IntegrateTest_getHdRadio_1
     */

    @Test
    @Ignore("HD-Radioは非サポートなので後ほど行う")
    public void IntegrateTest_getHdRadio_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.getServiceLink();
        assertEquals(0, status);
    }

    /*
     * IntegrateTest_setAmFmRegionConfig_1
     */

    @Test
    public void IntegrateTest_setAmFmRegionConfig_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        // RadioManager.AmBandDescriptor作成
        RadioManager.AmBandDescriptor amBandDescriptor = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_AM,
                530,
                1710,
                10,
                10,
                true,                   // 必ずAMはサポート
                false,                  // TI Support (japan only)
                false
        );

        // RadioManager.FmBandDescriptor作成
        RadioManager.FmBandDescriptor fmBandDescriptor = new RadioManager.FmBandDescriptor(
                RadioStandard.BAND_FM,
                87500,
                107900,
                200,
                200,
                true,    // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D75,
                RadioStandard.RDS_TYPE_RDS
        );

        int status = adapter.setAmFmRegionConfig(amBandDescriptor, fmBandDescriptor);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_setDabRegionConfig_1
     */

    @Test
    public void IntegrateTest_setDabRegionConfig_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        //channelInfo
        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        // RadioManager.DabBandDescriptor作成
        RadioManager.DabBandDescriptor dabBandDescriptor = new RadioManager.DabBandDescriptor(
                RadioStandard.BAND_DAB,
                0,
                0,
                0,
                0,
                false,                              // 必ずDABは非サポート
                map,
                RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        );

        int status = adapter.setDabRegionConfig(dabBandDescriptor);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_17
     * FM StepUp skipSubChannel 無効 stepSizeあり
     */

    @Test
    public void IntegrateTest_step_17() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_UP, false, 92000, 1);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_18
     * FM Stepdown skipSubChannel 無効 stepSizeあり
     */

    @Test
    public void IntegrateTest_step_18() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_DOWN, false, 92000, 1);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_19
     * AM Stepdown skipSubChannel 無効 stepSizeあり
     */

    @Test
    public void IntegrateTest_step_19() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_UP, false, 650, 1);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_20
     * AM Stepdown skipSubChannel 無効 stepSizeあり
     */

    @Test
    public void IntegrateTest_step_20() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_DOWN, false, 650, 1);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_21
     * FM StepUp skipSubChannel 無効 stepSizeあり
     */

    @Test
    public void IntegrateTest_step_21() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_UP, true, 92000, 1);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_22
     * FM Stepdown skipSubChannel 無効 stepSizeあり
     */

    @Test
    public void IntegrateTest_step_22() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_DOWN, true, 92000, 1);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_23
     * FM Stepdown skipSubChannel 無効 stepSizeあり
     */

    @Test
    public void IntegrateTest_step_23() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_UP, true, 650, 1);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_step_24
     * FM Stepdown skipSubChannel 無効 stepSizeあり
     */

    @Test
    public void IntegrateTest_step_24() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.step(RadioCommon.DIRECTION_DOWN, true, 650, 1);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_setPhaseDiversity_1
     * PhaseDiversityの設定
     */

    @Test
    public void IntegrateTest_setPhaseDiversity_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        int status = adapter.setPhaseDiversity(RadioCommon.PHASEDIVERSITY_TYPE_ON);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_progrmaList_4
     * フィルターなしでstationListの表示
     * LADIR-1528対応
     */

//    @Test
//    public void IntegrateTest_progrmaList_4() throws Exception {
//
//        // TunerAdapter インスタンス取得
//        TunerAdapter adapter = getTunerAdapter();
//
//        List<RadioManager.ProgramInfo> programInfoList = adapter.getStationList(RadioStandard.BAND_FM,
//                RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING);
//
//        for (int i=0; i< programInfoList.size(); i++){
//            RadioManager.ProgramInfo programInfo = programInfoList.get(i);
//            assertEquals(true, programInfo instanceof RadioManager.ProgramInfo);
//        }
//    }

    /*
     * IntegrateTest_getLinkProgramInformation_1
     * カレント放送局のServiceLink元の取得
     * PInfo [Band=1, Logical=Id(2, 57345), Physical=Id(1, 98100), linkNum=0, SignalQ=0, Flg=2, Name=, Id=57345, Pty=0]
     */

    @Test
    public void IntegrateTest_getLinkProgramInformation_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        RadioManager.ProgramInfo info = adapter.getLinkProgramInformation();

        System.out.println("getLinkProgramInformation\n" + info);

    }

    /*
     * IntegrateTest_getLinkProgramList_1
     * カレント放送局の代替局一覧を取得
     */

    @Test
    public void IntegrateTest_getLinkProgramList_1() throws Exception {

        // TunerAdapter インスタンス取得
        TunerAdapter adapter = getTunerAdapter();

        List<RadioManager.ProgramInfo> infoList = adapter.getLinkProgramList();

        for(int i=0; i<infoList.size(); i++) {
            assertEquals(true, infoList.get(i) instanceof RadioManager.ProgramInfo);
        }
    }



    //HD_Radio未対応プロパティ
    public static TunerAdapter getTunerAdapter() throws Exception {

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

        return (TunerAdapter) radioManager.openSession(new RadioCallbackStub(), new Handler());

    }

    //HD_Radio対応プロパティ
    public static TunerAdapter getHdTunerAdapter() throws Exception {

        // mode_modules = 0 or 1 (カバレッジ対応用、通るパスが変わる)
        int mode_modules = 1;

        // hal\BroadcastRadioServiceのインスタンス取得
        BroadcastRadioService_Prepare broadcastRadioService_prepare = new BroadcastRadioService_Prepare();
        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService melcoHal = broadcastRadioService_prepare.getMelcoHal();
        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService melcoHalSpy = Mockito.spy(melcoHal);

        // hal\BroadcastRadioServiceのloadRadioTunerModulesをスタブ化
        RadioManager.ModuleProperties moduleProperties = TestUtils.getHdSampleModuleProperties();
        ArrayList<RadioManager.ModuleProperties> modules = new ArrayList<>();
        modules.add(moduleProperties);
        Mockito.doReturn(modules).when(melcoHalSpy).loadRadioTunerModules(ArgumentMatchers.anyInt());

        // melco\BroadcastRadioService$ServiceImplのインスタンスを取得
        Object serviceImpl = getHdServiceImpl(mode_modules, melcoHalSpy);

        RadioManager radioManager = RadioManager.getInstance();

        // メンバ変数のスタブ化
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, serviceImpl);

        return (TunerAdapter) radioManager.openSession(new RadioCallbackStub(), new Handler());

    }

    //HD_Radio未対応プロパティ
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
        }

        // メンバ変数を、hal\BroadcastRadioServiceのインスタンスに置き換え
        Field fieldMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        fieldMelcoHal.setAccessible(true);
        fieldMelcoHal.set(broadcastRadioService, melcoHal);

        return target;
    }

    //HD_Radio対応プロパティ
    public static Object getHdServiceImpl(int mode_modules, com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService melcoHal) throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        // 内部クラスの取得
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);

        if(mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getHdSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);
        }

        // メンバ変数を、hal\BroadcastRadioServiceのインスタンスに置き換え
        Field fieldMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        fieldMelcoHal.setAccessible(true);
        fieldMelcoHal.set(broadcastRadioService, melcoHal);

        return target;
    }

    //CallBack用のインスタンスを生成するためにITunerを取得
    public static ITuner getITuner() throws Exception {

        TunerAdapter adapter = getTunerAdapter();
        Field field = TunerAdapter.class.getDeclaredField("mTuner");
        field.setAccessible(true);
        ITuner tuner = (ITuner) field.get(adapter);
        return tuner;
    }
}