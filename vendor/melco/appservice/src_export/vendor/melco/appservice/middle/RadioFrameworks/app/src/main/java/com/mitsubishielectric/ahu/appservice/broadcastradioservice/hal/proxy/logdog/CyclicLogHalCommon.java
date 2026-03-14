/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog;

import android.annotation.NonNull;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

import java.util.List;

/**
 * HAL用共通サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLogHalCommon {

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogHalCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogHalCommon-CyclicLogHalCommon-V01#
     */
    private CyclicLogHalCommon() {
    }

    /** StationListの最大書き出し件数 */
    public static final int STATIONLIST_WRITE_RECORD_SIZE = 128;

    /**
     * ログ用Announcement種別の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogHalCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogHalCommon-getAnnouncementType-V01#
     * @param hwTypes   [in] 種別
     * @return ログ用Announcement種別
     */
    public static int getAnnouncementType(@NonNull int[] hwTypes) {

        int flgTypes = 0x00;
        for (int type : hwTypes) {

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

        return flgTypes;
    }

    /**
     * EPG情報の書き出し
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogHalCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogHalCommon-wirteEpgList-V01#
     * @param cyclicId          [in] LogId
     * @param ProgramSelector   [in] selector
     * @param list              [in] EPG情報
     */
    public static void wirteEpgList(@LogConstId.RadioCyclicId int cyclicId, @NonNull ProgramSelector selector, @NonNull List<RadioManager.EpgInfo> epgs) {

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        if (epgs.size() > 0) {
            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(cyclicId);

            // セレクターからSreviceIdを作成してログに出力
            RadioManager.ServiceId serviceId = RadioManager.ServiceId.createSelectorServiceId(selector);
            CyclicLogRadioManager.putServiceId(cyclicData, serviceId);

            // EPGListをログに出力
            CyclicLogHalCommon.putEpgList(cyclicData, epgs);

            // ログデータを書き出し
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

        }else {

            // サイズが0の場合はルートログのみ出力
            RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicId);
        }
    }

    /**
     * EPGListの書き込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogHalCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogHalCommon-putEpgList-V01#
     * <p>
     * EPGのリスト情報を書き込み<BR>
     * サイズは1件以上のデータであること
     * @param cyclicData    [in] 書き込み先
     * @param epgs          [in] EPG情報
     */
    private static void putEpgList(@NonNull RadioCyclicLog.RadioCyclicData cyclicData, @NonNull List<RadioManager.EpgInfo> epgs)
    {
        // 件数書き出し
        cyclicData.put(epgs.size());

        // 1件目のデータを書き込み
        RadioManager.EpgInfo info = epgs.get(0);
        RadioManager.EpgCalendar startTime = info.getStartTime();
        cyclicData.put((short)startTime.getYear());
        cyclicData.put((byte)startTime.getMonth());
        cyclicData.put((byte)startTime.getDayOfMonth());
        cyclicData.put((byte)startTime.getHourOfDay());
        cyclicData.put((byte)startTime.getSecond());
        cyclicData.put((byte)startTime.getLtoSign());
        cyclicData.put((byte)startTime.getLtoOffset());
        cyclicData.putString16Byte(info.getProgramMediumName());

        if(epgs.size() != 1) {

            // 2件目のデータを書き込み
            info = epgs.get(1);
            startTime = info.getStartTime();
            cyclicData.put((short)startTime.getYear());
            cyclicData.put((byte)startTime.getMonth());
            cyclicData.put((byte)startTime.getDayOfMonth());
            cyclicData.put((byte)startTime.getHourOfDay());
            cyclicData.put((byte)startTime.getSecond());
            cyclicData.put((byte)startTime.getLtoSign());
            cyclicData.put((byte)startTime.getLtoOffset());
            cyclicData.putString16Byte(info.getProgramMediumName());
        } else {

            // 2件目のデータを書き込み(ダミー)
            cyclicData.put((short)0);
            cyclicData.put((byte)0);
            cyclicData.put((byte)0);
            cyclicData.put((byte)0);
            cyclicData.put((byte)0);
            cyclicData.put((byte)0);
            cyclicData.put((byte)0);
            cyclicData.putString16Byte("Dummy Data");
        }
    }
}
