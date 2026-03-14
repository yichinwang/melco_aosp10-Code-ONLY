/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog;

import android.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * CyclicLogRadioTunerModuleクラス
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLogRadioTunerModule {

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-CyclicLogRadioTunerModule-V01#
     */
    private CyclicLogRadioTunerModule() {
    }

    /**
     * HalのModuleをロード
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-tryLoadingRadioTunerModule-V01#
     * @param prop      [in] ModuleProperty
     */
    public static void tryLoadingRadioTunerModule(@NonNull RadioManager.ModuleProperties prop) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "tryLoadingRadioTunerModule:" + prop.toString());

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_TRYLOADINGRADIOTUNERMODULE);

        // HAL情報
        cyclicData.put((byte)prop.getId());
        cyclicData.putString16Byte(prop.getServiceName());
        cyclicData.putString16Byte(prop.getVersion());

        // Band情報
        RadioManager.BandDescriptor[] descriptors = prop.getBands();
        RadioManager.AmBandDescriptor am = null;
        RadioManager.FmBandDescriptor fm = null;
        RadioManager.DabBandDescriptor dab = null;
        for(RadioManager.BandDescriptor descriptor : descriptors) {
            @RadioStandard.Band int band = descriptor.getType();
            switch (band) {
                case RadioStandard.BAND_FM:
                case RadioStandard.BAND_FM_HD:
                    fm = (RadioManager.FmBandDescriptor)descriptor;
                    break;
                case RadioStandard.BAND_AM:
                case RadioStandard.BAND_AM_HD:
                    am = (RadioManager.AmBandDescriptor)descriptor;
                    break;
                case RadioStandard.BAND_DAB:
                    dab = (RadioManager.DabBandDescriptor)descriptor;
                    break;
                default:
                    break;
            }
        }
        if((am != null) && (fm != null)) {
            CyclicLogRadioManager.putAmFmRegionConfig(cyclicData, am, fm);
        }
        if(dab != null) {
            CyclicLogRadioManager.putDabRegionConfig(cyclicData, dab);
        }

        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

        // Config Log
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_CONFIG, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

        // TunerProperties
        List<RadioManager.TunerProperties> tunerProperties = prop.getTunerProperties();
        if(tunerProperties != null) {
            RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                    LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_TRYLOADINGRADIOTUNERMODULE, tunerProperties.size());

            for (RadioManager.TunerProperties info : tunerProperties) {
                RadioCyclicLog.RadioCyclicData cyclicDataProp = new RadioCyclicLog.RadioCyclicData(
                LogConstId.LOGID_COMMON_ARRAY_TUNERPROPERTIES);

                cyclicDataProp.put(info.getBand());         // 4Byte
                cyclicDataProp.put((byte)info.getType());   // 1Byte

                cyclicDataProp.make();
                RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicDataProp, RadioCyclicLog.LOG_LEVEL_INFO);

                // Config Log
                RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_CONFIG, cyclicDataProp, RadioCyclicLog.LOG_LEVEL_INFO);
            }

            RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                    LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_TRYLOADINGRADIOTUNERMODULE);
        }
    }

    /**
     * Sessionのオープン
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-openSession-V01#
     * @param cb    [in] コールバッククライアント
     */
    public static void openSession(@NonNull ITunerCallback cb) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "openSession:"
            + "cb:" + cb
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_OPENSESSION);
    }

    /**
     * Sessionのオープン
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-openDiagSession-V01#
     * @param cb    [in] コールバッククライアント
     */
    public static void openDiagSession(@NonNull ITunerDiagCallback cb) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "openDiagSession:"
            + "cb:" + cb
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_OPENDIAGSESSION);
    }

    /**
     * factoryReset
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-factoryReset-V01#
     * @param hwResetType   [in] reset種別
     */
    public static void factoryReset(byte hwResetType) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "factorySetting:"
            + "resetType:" + hwResetType
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
            LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_FACTORYRESET, (byte)hwResetType);
    }

    /**
     * 割り込みlistenerの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-registerAnnouncementListener-V01#
     * @param hwEnabledTypes    [in] 有効にする割り込み種別
     * @param hwListener        [in] Listener
     */
    public static void registerAnnouncementListener(@NonNull List<Byte> hwEnabledTypes, @NonNull IMelcoAnnouncementListener hwListener) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "registerAnnouncementListener:"
            + "enabledTypes:" + hwEnabledTypes.toString()
            + ", hwListener:" + hwListener
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        int flgTypes = 0x00;
        for (Byte type : hwEnabledTypes) {

            switch(type) {
                case e_MeAnnouncementType.E_ME_RDS_EMERGENCY:               flgTypes |= 0x00000001; break;
                case e_MeAnnouncementType.E_ME_RDS_NEWS:                    flgTypes |= 0x00000002; break;
                case e_MeAnnouncementType.E_ME_RDS_SPORT:                   flgTypes |= 0x00000004; break;
                case e_MeAnnouncementType.E_ME_RDS_WEATHER:                 flgTypes |= 0x00000008; break;
                case e_MeAnnouncementType.E_ME_RDS_MISC:                    flgTypes |= 0x00000010; break;
                case e_MeAnnouncementType.E_ME_RDS_TRAFFIC:                 flgTypes |= 0x00000020; break;
                case e_MeAnnouncementType.E_ME_DAB_EMERGENCY:               flgTypes |= 0x00000100; break;
                case e_MeAnnouncementType.E_ME_DAB_ROAD_TRAFFIC_FLASH:      flgTypes |= 0x00000200; break;
                case e_MeAnnouncementType.E_ME_DAB_TRANSPORT_FLASH:         flgTypes |= 0x00000400; break;
                case e_MeAnnouncementType.E_ME_DAB_WARNING:                 flgTypes |= 0x00000800; break;
                case e_MeAnnouncementType.E_ME_DAB_NEWS:                    flgTypes |= 0x00001000; break;
                case e_MeAnnouncementType.E_ME_DAB_WEATHER:                 flgTypes |= 0x00002000; break;
                case e_MeAnnouncementType.E_ME_DAB_EVENT_ANNOUNCEMENT:      flgTypes |= 0x00004000; break;
                case e_MeAnnouncementType.E_ME_DAB_SPECIAL_EVENT:           flgTypes |= 0x00008000; break;
                case e_MeAnnouncementType.E_ME_DAB_PROGRAM_INFORMATION:     flgTypes |= 0x00010000; break;
                case e_MeAnnouncementType.E_ME_DAB_SPORTS_REPORT:           flgTypes |= 0x00020000; break;
                case e_MeAnnouncementType.E_ME_DAB_FIANANCIAL_REPORT:       flgTypes |= 0x00040000; break;
                case e_MeAnnouncementType.E_ME_DAB_MISC:                    flgTypes |= 0x00080000; break;
                default:
                    // NOP
                    break;
            }
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(
            LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_REGISTERANNOUNCEMENTLISTENER);
        cyclicData.put(flgTypes);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * HALからの割り込み通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-onListUpdated-V01#
     * @param hwAnnouncements
     */
    public static void onListUpdated(@NonNull ArrayList<t_MeAnnouncement> hwAnnouncements) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "hwAnnouncements:"
            + "hwAnnouncements:" + hwAnnouncements.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_ONLISTUPDATED, hwAnnouncements.size());

        for (t_MeAnnouncement info : hwAnnouncements) {
            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(
                LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_ONLISTUPDATED);

                cyclicData.put((byte)info.type);                // 1Byte
                cyclicData.put(info.selector.band);             // 2Byte
                cyclicData.put(info.selector.primaryId.type);   // 4Byte
                cyclicData.put(info.selector.primaryId.value);  // 8Byte
                cyclicData.make();

            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_ONLISTUPDATED);
    }

    /**
     * リスナーのclose
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-close-V01#
     */
    public static void close() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "close");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
            LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_CLOSE);
    }

    /**
     * Announcement種別の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-getAnnouncementType-V01#
     */
    public static void getAnnouncementType() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "getAnnouncementType");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
            LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_GETANNOUNCEMENTTYPE);
    }

    /**
     * Announcement種別の取得の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-getAnnouncementTypeForResult-V01#
     * @param fwEnabled [in] 有効なAnnouncement種別
     */
    public static void getAnnouncementTypeForResult(@NonNull int[] fwEnabled) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "getAnnouncementTypeForResult:"
            + "fwEnabled:" + fwEnabled.length
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        int flgTypes = CyclicLogHalCommon.getAnnouncementType(fwEnabled);

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(
            LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_RESULT_GETANNOUNCEMENTTYPE);
        cyclicData.put(flgTypes);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * サポートするBand種別の設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-setBroadcastProperties-V01#
     * @param bands [in] Band種別
     */
    public static void setBroadcastProperties(List<Integer> bands) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "setBroadcastProperties:"
            + "bands:" + bands.size()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
            LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETBROADCASTPROPERTIES);

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETBROADCASTPROPERTIES, bands.size());

        for(Integer band : bands) {
            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_ARRAY_HW_BROADCASTPROPERTIES);
            cyclicData.put(band);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETBROADCASTPROPERTIES);
    }

    /**
     * サポートするTuner種別の設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-setTunerProperties-V01#
     * @param tunerProperties [in] TunerProperties
     */
    public static void setTunerProperties(List<t_MeTunerProperties> tunerProperties) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "setTunerProperties:"
            + "tunerProperties:" + tunerProperties.size()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
            LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETTUNERPROPERTIES);

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETTUNERPROPERTIES, tunerProperties.size());

        for(t_MeTunerProperties porp : tunerProperties) {
            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_ARRAY_HW_TUNERPROPERTIES);
            cyclicData.put(porp.band);
            cyclicData.put(porp.type);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETTUNERPROPERTIES);
    }

    /**
     * 画像データの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-getImage-V01#
     * @param id    [in] 画像ID
     */
    public static void getImage(int id) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "getImage:"
            + "id:" + id
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
            LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_GETIMAGE, id);
    }

    /** BMPデータの書き出しサイズ(最小値) */
    private static final int BMP_WRITE_SIZE_MIN = 12;
    /**
     * BMPデータの書き出しサイズ(最大値)<BR>
     * 規格の定義の450KBを最大値とし、それ以上はワーニングログを出力する
     */
    private static final int BMP_WRITE_SIZE_MAX = 460801;

    /**
     * 画像データの取得の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioTunerModule-getImageForResult-V01#
     * @param hwImage   [in] 画像データ
     */
    public static void getImageForResult(@NonNull ArrayList<Byte> hwImage) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "getImageForResult:"
            + "size:" + hwImage.size()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        // 12Byte書き出し
        if(hwImage.size() >= BMP_WRITE_SIZE_MIN) {
            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(
                LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_RESULT_GETIMAGE);

            // 規格の定義サイズを上回る場合はワーニングログを出力する
            if(hwImage.size() >= BMP_WRITE_SIZE_MAX) {

                // このルートを通る場合は不正なデータである可能性が高いためエラーログを出力
                LogUtil.HwLog.w(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "image size over:" + hwImage.size());
                CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_RESULT_GETIMAGE, 0, hwImage.size());
            }

            // 画像サイズ
            cyclicData.put(hwImage.size());

            // バイナリの一部
            for (int i =0; i < BMP_WRITE_SIZE_MIN; i++) {
                cyclicData.put(hwImage.get(i));
            }

            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        } else {

            // このルートを通る場合は不正なデータである可能性が高いためエラーログを出力
            LogUtil.HwLog.w(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "image broken");
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_RESULT_GETIMAGE, 0);

        }
    }
}
