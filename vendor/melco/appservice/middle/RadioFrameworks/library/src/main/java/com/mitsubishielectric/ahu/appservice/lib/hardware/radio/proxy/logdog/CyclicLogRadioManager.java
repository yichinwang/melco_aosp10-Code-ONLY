/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.Handler;
import android.os.IBinder;
import android.content.Context;
import android.content.ServiceConnection;

import java.util.List;
import java.util.Set;
import java.util.HashMap;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;

/**
 * RadioManager用サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLogRadioManager {

    /**
     * 出力する拡張メタデータマップ
     */
    private static final HashMap<String, Integer> MAP_EXTENDED_METADATA;

    /**
     * 拡張メタデータマップ設定
     */
    static {
        MAP_EXTENDED_METADATA = new HashMap<String, Integer>();
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_RDS_RT,                            0x0001);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_TITLE,                             0x0002);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ARTIST,                            0x0004);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ALBUM,                             0x0008);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ICON,                              0x0010);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ART,                               0x0020);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME,          0x0040);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT,    0x0080);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ITEM_TRACKNUMBER,                  0x0100);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ITEM_COMPOSITION,                  0x0200);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ITEM_MOVEMENT,                     0x0400);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ITEM_CONDUCTOR,                    0x0800);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ITEM_COMPOSER,                     0x1000);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ITEM_BAND,                         0x2000);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ITEM_COMMENT,                      0x4000);
        MAP_EXTENDED_METADATA.put(RadioMetadata.METADATA_KEY_ITEM_GENRE,                        0x8000);
    }

    /* Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-CyclicLogRadioManager-V01# */
    private CyclicLogRadioManager() {
    }

    /**
     * Program情報の書き込みデータの作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-makePrgoramInfo-V01#
     * @param apiId [in] API Id(2BYTE)
     * @param info  [in] Program情報
     * @return RadioCyclicData
     */
    public static RadioCyclicLog.RadioCyclicData makePrgoramInfo(int apiId, @NonNull RadioManager.ProgramInfo info) {

        // TODO HD-Radioは実装時検討する

        // Bandごとで出力フォーマットを変える
        short functionId = 0;
        switch(info.getBand()){
            case RadioStandard.BAND_AM:
                {
                    functionId = LogConstId.LOGID_COMMON_PROGRAMINFO_AM;
                }
                break;
            case RadioStandard.BAND_FM:
                if(info.isRds() == false) {
                    functionId = LogConstId.LOGID_COMMON_PROGRAMINFO_FM_NORDS;
                } else {
                    functionId = LogConstId.LOGID_COMMON_PROGRAMINFO_FM;
                }
                break;
            case RadioStandard.BAND_AM_HD:
                {
                    functionId = LogConstId.LOGID_COMMON_PROGRAMINFO_AM_HD;
                }
                break;
            case RadioStandard.BAND_FM_HD:
                {
                    functionId = LogConstId.LOGID_COMMON_PROGRAMINFO_FM_HD;
                }
                break;
            case RadioStandard.BAND_DAB:
                {
                    functionId = LogConstId.LOGID_COMMON_PROGRAMINFO_DAB;
                }
                break;
            case RadioStandard.BAND_TI:
                {
                    functionId = LogConstId.LOGID_COMMON_PROGRAMINFO_TI;
                }
                break;
            default:
                {
                    // 不正なデータ
                    RadioCyclicLog.RadioCyclicData errCyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_ERRORROUTEP1);
                    errCyclicData.putApiId(apiId);
                    errCyclicData.put(info.getBand());
                    errCyclicData.make();
                    return errCyclicData;
                }
        }

        // ----------------------------------------
        // 共通情報書き込み
        // ----------------------------------------
        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(functionId);
        cyclicData.putApiId(apiId);

        // ServiceId
        ProgramSelector.Identifier logicalId = info.getLogicalId();
        ProgramSelector.Identifier physicalId = info.getPhysicalId();
        cyclicData.put(physicalId.getType());
        cyclicData.put(physicalId.getValue());
        cyclicData.put(logicalId.getType());
        cyclicData.put(logicalId.getValue());

        // flags
        cyclicData.put(info.getBroadcastInfoFlags());

        // 信号強度
        cyclicData.put((byte)info.getSignalStrength());

        // HashCode
        int hashCode = info.getServiceId().hashCode();
        cyclicData.put(hashCode);

        // 放送規格別情報
        switch(functionId){
            case LogConstId.LOGID_COMMON_PROGRAMINFO_AM:
            case LogConstId.LOGID_COMMON_PROGRAMINFO_FM_NORDS:
            case LogConstId.LOGID_COMMON_PROGRAMINFO_TI:
                {
                    // NOP
                }
                break;
            case LogConstId.LOGID_COMMON_PROGRAMINFO_FM:
                {
                    cyclicData.put((byte)info.getPtyCode());
                    cyclicData.putString8Byte(info.getServiceShortName());

                    RadioMetadata metaData = info.getMetadata();
                    int writeRds = CyclicLogRadioManager.getWriteMetaData(metaData);
                    cyclicData.put((short)writeRds);
                }
                break;
            case LogConstId.LOGID_COMMON_PROGRAMINFO_AM_HD:
                {
                    cyclicData.put((byte)info.getPtyCode());
                    cyclicData.putString8Byte(info.getServiceShortName());
                }
                break;
            case LogConstId.LOGID_COMMON_PROGRAMINFO_FM_HD:
                {
                    cyclicData.put((byte)info.getPtyCode());
                    cyclicData.putString8Byte(info.getServiceShortName());
                }
                break;
            case LogConstId.LOGID_COMMON_PROGRAMINFO_DAB:
                {
                    cyclicData.put((byte)info.getPtyCode());
                    cyclicData.putString16Byte(info.getServiceName());
                    cyclicData.put(info.getEnsembleId());

                    // DABのメタデータ
                    RadioMetadata metaData = info.getMetadata();
                    int writeRds = CyclicLogRadioManager.getWriteMetaData(metaData);
                    cyclicData.put((short)writeRds);
                }
                break;
            default:
                {
                    // 不正なデータ
                    RadioCyclicLog.RadioCyclicData errCyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_ERRORROUTEP1);
                    errCyclicData.putApiId(apiId);
                    errCyclicData.put(info.getBand());
                    errCyclicData.make();
                    return errCyclicData;
                }
        }

        // 作成したデータを返却
        cyclicData.make();
        return cyclicData;
    }

    /**
     * MetaDataの書き込みデータの作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-getWriteMetaData-V01#
     * @return 書き込みデータ
     * @param metaData  [in] MetaData
     */
    public static int getWriteMetaData(@Nullable RadioMetadata metaData) {

        // メタ情報が存在しない場合は出力しない
        if (metaData == null) {
            return 0;
        }
        if (metaData.size() == 0) {
            return 0;
        }

        // 拡張のメタ情報を検索する
        int writeRds = 0;
        for (String key : MAP_EXTENDED_METADATA.keySet()) {

            boolean hasKey = metaData.containsKey(key);
            if (hasKey == true) {
                writeRds = writeRds | MAP_EXTENDED_METADATA.get(key);
            }
        }

        return writeRds;
    }

    /**
     * FM/AMのBandDescriptor設定の書き込みデータの作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-putAmFmRegionConfig-V01#
     * @param cyclicData    [in] 書き込み先
     * @param am            [in] AmBandDescriptor情報
     * @param fm            [in] FmBandDescriptor情報
     */
    public static void putAmFmRegionConfig(@NonNull RadioCyclicLog.RadioCyclicData cyclicData, @NonNull RadioManager.AmBandDescriptor am, @NonNull RadioManager.FmBandDescriptor fm) {

        // AM設定
        cyclicData.put(am.getType());
        cyclicData.put(am.getLowerLimit());
        cyclicData.put(am.getUpperLimit());
        cyclicData.put(am.getSpacing());
        cyclicData.put(am.getScanSpacing());
        cyclicData.put(am.isSupported());
        cyclicData.put(am.isTiSupport());
        cyclicData.put(am.isTiAnnouncementSupport());

        // FM設定
        cyclicData.put(fm.getType());
        cyclicData.put(fm.getLowerLimit());
        cyclicData.put(fm.getUpperLimit());
        cyclicData.put(fm.getSpacing());
        cyclicData.put(fm.getScanSpacing());
        cyclicData.put(fm.isSupported());
        cyclicData.put(fm.getDeemphasis());
        cyclicData.put(fm.getRdsType());
    }

    /**
     * DABのBandDescriptor設定の書き込みデータの作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-putDabRegionConfig-V01#
     * @param cyclicData    [in] 書き込み先
     * @param dab           [in] DabBandDescriptor情報
     */
    public static void putDabRegionConfig(@NonNull RadioCyclicLog.RadioCyclicData cyclicData, @NonNull RadioManager.DabBandDescriptor dab) {

        // Dab設定
        cyclicData.put(dab.getType());
        cyclicData.put(dab.getLowerLimit());
        cyclicData.put(dab.getUpperLimit());
        cyclicData.put(dab.getSpacing());
        cyclicData.put(dab.getScanSpacing());
        cyclicData.put(dab.isSupported());
        cyclicData.put(dab.getServiceLinkType());
    }

    /**
     * ServiceIdの書き込みデータの作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-putServiceId-V01#
     * @param cyclicData    [in] 書き込み先
     * @param serviceId     [in] 書き込みデータ
     */
    public static void putServiceId(@NonNull RadioCyclicLog.RadioCyclicData cyclicData, @NonNull RadioManager.ServiceId serviceId) {

        cyclicData.put(serviceId.getBand());
        cyclicData.put(serviceId.getPhysicalIdType());
        cyclicData.put(serviceId.getPhysicalId());
        cyclicData.put(serviceId.getLogicalIdType());
        cyclicData.put(serviceId.getLogicalId());
    }

    /**
     * モジュールプロパティの取得<BR>
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-getProperties-V01#
     * Get Module property
     */
    public static void getProperties() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "getProperties");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_RADIOMANAGER_GETPROPERTIES);
    }

   /**
    * RadioTunerのSessionをオープン<BR>
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-openSession-V01#
    * Open Radio Tuner Session
    * @param callback RadioTunerコールバックインスタンス<BR>RadioTuner callback instance
    * @param handler コールバックを受け取るHandlerインスタンス<BR>
    *  Handler instance to receive callback.
    */
    public static void openSession(@NonNull RadioTuner.Callback callback, Handler handler) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "openSession:" + callback + "," + handler);
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_RADIOMANAGER_OPENSESSION);
    }

    /**
     * DiagSessionをオープン<BR>
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-openDiagSession-V01#
     * DiagSession Open<BR>
     * @param callback TunerDiagコールバックインスタンス<BR>TunerDiag callback instance
     * @param handler コールバックを受け取るHandlerインスタンス<BR>Handler instance to receive callback.
     */
    public static void openDiagSession(@NonNull RadioTunerDiag.Callback callback, Handler handler) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "openDiagSession:" + callback + "," + handler);
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_RADIOMANAGER_OPENDIAGSESSION);
    }

    /**
     * factoryReset
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-factoryReset-V01#
     */
    public static void factoryReset() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "factoryReset");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_RADIOMANAGER_FACTORYRESET);
    }

    /**
     * userDataReset
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-userDataReset-V01#
     */
    public static void userDataReset() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "userDataReset");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_RADIOMANAGER_USERDATARESET);
    }

    /**
    * 割り込みlistenerの設定<BR>
    * <p>
    * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
    * <p>
    * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-setAnnouncementListener-V01#
    * <p>
    * Announcement Listener Setting
    * <p>
    * 新しく設定をコールする場合、既存の設定が上書きされるので注意<BR>
    * Be noted that the current setting will be overwritten in case of callling a setting anew,
    * @param enabledAnnouncementTypes   [in] 有効にする割り込み種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement.Type})<BR>
    * [in] Announcement Type to be enabled.({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement.Type})
    * @param listener                   [in] {@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement.onAnnouncementUpdatedListener}
    */
    public static void setAnnouncementListener(@NonNull Set<Integer> enabledAnnouncementTypes,
            @NonNull RadioAnnouncement.onAnnouncementUpdatedListener listener) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "setAnnouncementListener:"
            + enabledAnnouncementTypes.toString()
            + ", " + listener
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        int flgRdsTypes = 0x00;
        int flgDab1Types = 0x00;
        int flgDab2Types = 0x00;
        int flgOtherTypes = 0x00;
        for (Integer type : enabledAnnouncementTypes) {

            switch(type) {
                case RadioAnnouncement.TYPE_RDS_PTY_ALARM:            flgRdsTypes |= 0x01; break;
                case RadioAnnouncement.TYPE_RDS_PTY_NEWS:             flgRdsTypes |= 0x02; break;
                case RadioAnnouncement.TYPE_RDS_PTY_SPORTS:           flgRdsTypes |= 0x04; break;
                case RadioAnnouncement.TYPE_RDS_PTY_WEATHER:          flgRdsTypes |= 0x08; break;
                case RadioAnnouncement.TYPE_RDS_PTY_OTHER:            flgRdsTypes |= 0x10; break;
                case RadioAnnouncement.TYPE_RDS_TRAFFIC:              flgRdsTypes |= 0x20; break;
                case RadioAnnouncement.TYPE_DAB_ALARM:                flgDab1Types |= 0x01; break;
                case RadioAnnouncement.TYPE_DAB_ROAD_TRAFFIC_FLASH:   flgDab1Types |= 0x02; break;
                case RadioAnnouncement.TYPE_DAB_TRANSPORT_FLASH:      flgDab1Types |= 0x04; break;
                case RadioAnnouncement.TYPE_DAB_WARNING_AND_SERVICE:  flgDab1Types |= 0x08; break;
                case RadioAnnouncement.TYPE_DAB_NEWS_FLASH:           flgDab1Types |= 0x10; break;
                case RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH:   flgDab1Types |= 0x20; break;
                case RadioAnnouncement.TYPE_DAB_EVENT_ANNOUNCEMENTS:  flgDab1Types |= 0x40; break;
                case RadioAnnouncement.TYPE_DAB_SPECIAL_EVENT:        flgDab1Types |= 0x80; break;
                case RadioAnnouncement.TYPE_DAB_PROGRAM_INFORMATION:  flgDab2Types |= 0x01; break;
                case RadioAnnouncement.TYPE_DAB_SPORT_REPORT:         flgDab2Types |= 0x02; break;
                case RadioAnnouncement.TYPE_DAB_FIANANCIAL_REPORT:    flgDab2Types |= 0x04; break;
                case RadioAnnouncement.TYPE_DAB_OTHER:                flgDab2Types |= 0x08; break;
                case RadioAnnouncement.TYPE_HDRADIO_TRANSPORTATION:   flgOtherTypes |= 0x01; break;
                case RadioAnnouncement.TYPE_AM_TRAFFIC_INFOMATION:    flgOtherTypes |= 0x02; break;
                default:
                    // NOP
                    break;
            }
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_RADIOMANAGER_SETANNOUNCEMENTLISTENER);
        cyclicData.put((byte)flgRdsTypes);
        cyclicData.put((byte)flgDab1Types);
        cyclicData.put((byte)flgDab2Types);
        cyclicData.put((byte)flgOtherTypes);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

        // Config Log
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_CONFIG, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Announcement種別の取得<BR>
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-getAnnouncementType-V01#
     * <p>
     * Get Announcement Type
     */
    public static void getAnnouncementType() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "getAnnouncementType");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_RADIOMANAGER_GETANNOUNCEMENTTYPE);
    }

    /**
     * サポートする放送種別の設定の書き込みデータの作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-setBroadcastProperties-V01#
     * <p>
     * @param enabledBandTypes  [in] サポートしているBand種別
     */
    public static void setBroadcastProperties(@NonNull int[] enabledBandTypes) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "setBroadcastProperties:"
            + "enabledBandTypes:" + enabledBandTypes.length
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_RADIOMANAGER_SETBROADCASTPROPERTIES);

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO,
            LogConstId.LOGID_FUNC_RADIOMANAGER_SETBROADCASTPROPERTIES, enabledBandTypes.length);

        for (int band : enabledBandTypes) {
            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(
                LogConstId.LOGID_COMMON_ARRAY_BROADCASTPROPERTIES);

            cyclicData.put(band);         // 4Byte
            cyclicData.make();

            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO,
                LogConstId.LOGID_FUNC_RADIOMANAGER_SETBROADCASTPROPERTIES);

    }

    /**
     * サポートするTuner種別の設定の書き込みデータの作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-setTunerProperties-V01#
     * @param enabledTunerTypes [in] サポートしているTuner種別
     */
    public static void setTunerProperties(@NonNull List<RadioManager.TunerProperties> enabledTunerTypes) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "setBroadcastProperties:"
            + "enabledTunerTypes:" + enabledTunerTypes.size()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_RADIOMANAGER_SETTUNERPROPERTIES);

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO,
            LogConstId.LOGID_FUNC_RADIOMANAGER_SETTUNERPROPERTIES, enabledTunerTypes.size());

        for (RadioManager.TunerProperties tuner : enabledTunerTypes) {
            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(
                LogConstId.LOGID_COMMON_ARRAY_TUNERPROPERTIES);

            cyclicData.put(tuner.getBand());         // 4Byte
            cyclicData.put((byte)tuner.getType());   // 1Byte
            cyclicData.make();

            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO,
                LogConstId.LOGID_FUNC_RADIOMANAGER_SETTUNERPROPERTIES);

    }


    /**
     * serviceのBind
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-bindService-V01#
     * @param context           [in] context
     * @param serviceConnection [in] serviceConnection
     */
    public static void bindService(Context context, ServiceConnection serviceConnection) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "bindService:"
            + context
            + ", " + serviceConnection
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_RADIOMANAGER_BINDSERVICE);
    }

    /**
     * Binderの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-setBinder-V01#
     * @param iBinder   [in] IBinder
     */
    public static void setBinder(IBinder iBinder) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "setBinder:"
            + iBinder
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_RADIOMANAGER_SETBINDER);
    }

    /**
     * RadioManagerの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioManager-getInstance-V01#
     * <p>
     * iBinderの設定がない場合はnullを返却します
     */
    public static void getInstance() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "getInstance:");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_RADIOMANAGER_GETINSTANCE);
    }
}
