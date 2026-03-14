/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
/**
 * Copyright (C) 2017 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import android.annotation.NonNull;
import android.hidl.manager.V1_0.IServiceManager;
import android.os.RemoteException;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * BroadcastRadioServiceクラス
 * <p>
 * BroadcastRadioServiceのPortingクラス
 */
public class BroadcastRadioService {

    /**
     * RadioTunerModule
     * <p>
     * 複数保持可能だが、1つだけとなる予定
     */
    private final Map<Integer, RadioTunerModule> mModules = new HashMap<>();

    /**
     * TunerSession
     */
    private final Map<Integer, Tuner> mSessions = new HashMap<>();

    /**
     * HALのInterface名を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-getkInterfaceName-V01#
     * @return HALのInterface名
     */
    public @NonNull String getkInterfaceName() {
        return IMelcoBroadcastRadio.kInterfaceName;
    }

    /**
     * エラー状態の送信
     * <p>
     * 最新のSessionにエラーを通知する
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-sendErrorStatus-V01#
     * @param status    [in] ErrorStatus
     */
    public void sendErrorStatus(int id, int status) {

        // 該当しないModuleのSessionが存在しない場合は送信しない
        Tuner session = mSessions.get(id);
        if (session == null) {
            return;
        }

        // すでにクローズ済みの場合も送信しない
        if(session.isClosed() == true) {
            return;
        }

        // エラーステータスをSessionのCallbackに送信
        session.sendErrorStatus(status);
    }

    /**
     * HIDLのServiceListを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-listByInterface-V01#
     * @return Interface一覧取得
     * @param fqName ServiceName
     */
    private static @NonNull List<String> listByInterface(@NonNull String fqName) {
        try {
            IServiceManager manager = IServiceManager.getService();
            if (manager == null) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_LOADRADIOTUNERMODULES, 0);
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "Failed to get HIDL Service Manager");
                return Collections.emptyList();
            }

            List<String> list = manager.listByInterface(fqName);
            if (list == null) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_LOADRADIOTUNERMODULES, 1);
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "Didn't get interface list from HIDL Service Manager");
                return Collections.emptyList();
            }
            return list;
        } catch (RemoteException ex) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_LOADRADIOTUNERMODULES, 2);
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "Failed fetching interface list:" + ex);
            return Collections.emptyList();
        }
    }

    /**
     * RadioModuleのロード
     * <p>
     * 互換性を考慮して複数のモジュールを取得できるようにする<BR>
     * 通常は1つしかとれない想定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-loadRadioTunerModules-V01#
     * @return RadioModuleの情報
     * @param idx   [in] Module Id
     */
    public @NonNull Collection<RadioManager.ModuleProperties> loadRadioTunerModules(int idx) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "loadRadioTunerModules(" + idx + ")");

        for (String serviceName : listByInterface(getkInterfaceName())) {
            LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "checking service: " + serviceName);

            RadioTunerModule module = RadioTunerModule.tryLoadingRadioTunerModule(idx, serviceName);
            if (module != null) {
                LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "loaded broadcast radio module " + idx + ": " +
                        serviceName + " (HAL 2.0)");
                mModules.put(idx, module);
                ++idx;
            }
        }

        return mModules.values().stream().map(module -> module.mProperties).
                collect(Collectors.toList());
    }

    /**
     * Moduleが存在するか？
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-hasRadioTunerModule-V01#
     * @return {@code true}
     * {@code false}
     * @param id    [in] Module Id
     */
    public boolean hasRadioTunerModule(int id) {
        return mModules.containsKey(id);
    }

    /**
     * ITunerのSessionをオープン
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-openSession-V01#
     * @return Instance Of {@link ITuner}
     * @param moduleId  [in] モジュールId
     * @param callback  [in] Instance Of {@link ITunerCallback}
     * @throws IllegalArgumentException callbackがNULL
     */
    public ITuner openSession(int moduleId, @NonNull ITunerCallback callback) throws RemoteException {
        Objects.requireNonNull(callback);

        RadioTunerModule module = mModules.get(moduleId);
        if (module == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_OPENSESSION, 0);
            throw new IllegalArgumentException("Invalid module ID");
        }

        Tuner session = null;
        try {
            session = module.openSession(callback);
        } catch (RemoteException ex) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_OPENSESSION, 1);
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "Failed to openSession:" + ex);
            return null;
        }

        // 最新のSessionを保存
        mSessions.put(moduleId, session);

        return session;
    }

    /**
     * ITunerDiagのSessionをオープン
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-openDiagSession-V01#
     * @return Instance Of {@link ITuner}
     * @param moduleId  [in] モジュールId
     * @param callback  [in] Instance Of {@link ITunerDiagCallback}
     * @throws IllegalArgumentException callbackがNULL
     */
    public ITunerDiag openDiagSession(int moduleId, @NonNull ITunerDiagCallback callback) throws RemoteException {
        Objects.requireNonNull(callback);

        RadioTunerModule module = mModules.get(moduleId);
        if (module == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_OPENDIAGSESSION, 0);
            throw new IllegalArgumentException("Invalid module ID");
        }

        TunerDiag session = null;
        try {
            session = module.openDiagSession(callback);
        } catch (RemoteException ex) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_OPENDIAGSESSION, 1);
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "Failed to openDiagSession:" + ex);
            return null;
        }

        return session;
    }

    /**
     * factoryReset
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-factoryReset-V01#
     * @return {@link RadioCommon.Status}
     * @param moduleId      [in] モジュールId
     * @param resetType     [in] {@link RadioManager.ResetType}
     */
    public @RadioCommon.Status int factoryReset(int moduleId, @RadioManager.ResetType int resetType) {

        RadioTunerModule module = mModules.get(moduleId);
        if (module == null) {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "Invalid module ID");
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_FACTORYRESET, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        }

        try {
            return module.factoryReset(resetType);
        } catch (RemoteException ex) {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "Failed to factoryReset:" + ex);
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_FACTORYRESET, 1);
            return RadioCommon.STATUS_ERROR;
        }
    }

    /**
     * 割り込みlistenerの設定
     * <p>
     * 新しく設定をコールする場合、既存の設定が上書きされるので注意
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-setAnnouncementListener-V01#
     * @return IRadioCloseHandle
     * @param moduleId      [in] モジュールId
     * @param enabledTypes  [in] 有効にする割り込み種別({@link Announcement.Type})
     * @param listener      [in] {@link IRadioAnnouncementListener}
     * @throws IllegalArgumentException enabledTypesがNULL
     */
    public IRadioCloseHandle setAnnouncementListener(int moduleId, @NonNull int[] enabledTypes,
            @NonNull IRadioAnnouncementListener listener) {
        RadioAnnouncementTransporter aggregator = new RadioAnnouncementTransporter(listener);

        RadioTunerModule module = mModules.get(moduleId);
        if (module == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_SETANNOUNCEMENTLISTENER, 0);
            throw new IllegalArgumentException("Invalid module ID");
        }

        try {
            aggregator.watchRadioTunerModule(module, enabledTypes);
            return aggregator;
        } catch (IllegalStateException ex){
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "Failed to add announcement listener:" + ex);
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_SETANNOUNCEMENTLISTENER, 1);
            return null;
        }
    }

    /**
     * Announcement種別の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-getAnnouncementType-V01#
     * @return AnnouncementType
     * @param moduleId  [in] モジュールId
     */
    public int[] getAnnouncementType(int moduleId) {

        RadioTunerModule module = mModules.get(moduleId);
        if (module == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_GETANNOUNCEMENTTYPE, 0);
            throw new IllegalArgumentException("Invalid module ID");
        }

        try {
            return module.getAnnouncementType();
        } catch (IllegalArgumentException ex) {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "Faild to getAnnouncementType:" + ex);
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_GETANNOUNCEMENTTYPE, 1);
            return new int[0];
        }
    }

    /**
     * サポートするBand種別の設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-setBroadcastProperties-V01#
     * @return {@link RadioCommon.Status}
     * @param moduleId          [in] モジュールId
     * @param enabledBandTypes  [in] Band種別
     */
    public @RadioCommon.Status int setBroadcastProperties(int moduleId, int[] enabledBandTypes) {

        RadioTunerModule module = mModules.get(moduleId);
        if (module == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_SETBROADCASTPROPERTIES, 0);
            throw new IllegalArgumentException("Invalid module ID");
        }

        try {
            return module.setBroadcastProperties(enabledBandTypes);
        } catch (RemoteException ex) {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "Failed to setBroadcastProperties:" + ex);
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_SETBROADCASTPROPERTIES, 1);
            return RadioCommon.STATUS_ERROR;
        }
    }

    /**
     * サポートするTuner種別の設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-PortingBroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-PortingBroadcastRadioService-setTunerProperties-V01#
     * @return {@link RadioCommon.Status}
     * @param moduleId          [in] モジュールId
     * @param enabledTunerTypes [in] Tuner種別
     */
    public @RadioCommon.Status int setTunerProperties(int moduleId, List<RadioManager.TunerProperties> enabledTunerTypes) {

        RadioTunerModule module = mModules.get(moduleId);
        if (module == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_SETTUNERPROPERTIES, 0);
            throw new IllegalArgumentException("Invalid module ID");
        }

        try {
            return module.setTunerProperties(enabledTunerTypes);
        } catch (RemoteException ex) {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE, "Failed to setTunerProperties:" + ex);
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_SETTUNERPROPERTIES, 1);
            return RadioCommon.STATUS_ERROR;
        }
    }
}