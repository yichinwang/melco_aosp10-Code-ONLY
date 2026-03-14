/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog;

import android.annotation.NonNull;

import java.util.List;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * RadioAnnouncementTransporter用サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLogRadioAnnouncementTransporter {

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioAnnouncementTransporter-CyclicLogRadioAnnouncementTransporter-V01#
     */
    private CyclicLogRadioAnnouncementTransporter() {
    }

    /**
     * 割り込み通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioAnnouncementTransporter-onAnnouncementUpdated-V01#
     */
    public static void onAnnouncementUpdated() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_ANNOUNCEMENT, "onAnnouncementUpdated");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,  LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_ONANNOUNCEMENTUPDATED);
    }

    /**
     * 許可する割り込み種別を設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioAnnouncementTransporter-watchRadioTunerModule-V01#
     * @param properties    [in] Module Properties
     * @param enabledTypes  [in] 有効にする種別
     */
    public static void watchRadioTunerModule(@NonNull RadioManager.ModuleProperties properties, @NonNull int[] enabledTypes) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_ANNOUNCEMENT, "watchRadioTunerModule:"
            + "properties:" + properties.toString()
            + ", enabledTypes:" + enabledTypes.length
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(
            LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHRADIOTUNERMODULE);

        cyclicData.put((byte)properties.getId());
        cyclicData.putString16Byte(properties.getServiceName());
        cyclicData.putString16Byte(properties.getVersion());

        int flgTypes = CyclicLogHalCommon.getAnnouncementType(enabledTypes);
        cyclicData.put(flgTypes);

        cyclicData.make();
    }

    /**
     * 割り込み許可の終了
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioAnnouncementTransporter-close-V01#
     */
    public static void close() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_ANNOUNCEMENT, "close");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,  LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_CLOSE);
    }

    /**
     * Binderの破棄
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioAnnouncementTransporter-binderDied-V01#
     */
    public static void binderDied() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_ANNOUNCEMENT, "binderDied");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,  LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_BINDERDIED);
    }

    /**
     * 割り込み通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioAnnouncementTransporter-onAnnouncementUpdatedForWatcher-V01#
     * @param actives   [in] 通知された割り込み
     */
    public static void onAnnouncementUpdatedForWatcher(@NonNull List<RadioAnnouncement> actives) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_ANNOUNCEMENT, "AnnouncementWatcher.onAnnouncementUpdated");

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHER_ONANNOUNCEMENTUPDATED, actives.size());

        for (RadioAnnouncement active : actives) {

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(
                LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHER_ONANNOUNCEMENTUPDATED);

            cyclicData.put(active.getType());
            CyclicLogRadioManager.putServiceId(cyclicData, RadioManager.ServiceId.createSelectorServiceId(active.getSelector()));
            cyclicData.make();

            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHER_ONANNOUNCEMENTUPDATED);
    }
    /**
     * closeするHandleの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioAnnouncementTransporter-setCloseHandleForWatcher-V01#
     */
    public static void setCloseHandleForWatcher() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_ANNOUNCEMENT, "AnnouncementWatcher.setCloseHandle");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,  LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHER_SETCLOSEHANDLE);
    }
    /**
     * クローズ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogRadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogRadioAnnouncementTransporter-closeForWatcher-V01#
     */
    public static void closeForWatcher() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_ANNOUNCEMENT, "AnnouncementWatcher.close");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,  LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHER_CLOSE);
    }
}
