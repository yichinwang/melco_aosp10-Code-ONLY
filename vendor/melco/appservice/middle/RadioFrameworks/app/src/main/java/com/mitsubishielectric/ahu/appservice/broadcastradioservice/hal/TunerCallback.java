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
import android.os.RemoteException;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

import com.android.internal.annotations.GuardedBy;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.*;

/**
 * ITunerCallback(HIDL)の実装部
 * <p>
 * このファイルはHIDLのITunerCallbackの通知の受信する<BR>
 * AIDLのITunerCallbackではないので注意
 */
class TunerCallback extends IMelcoTunerCallback.Stub {

    /** 排他オブジェクト */
    private final Object mLock = new Object();

    /** 通知先のコールバックインスタンス */
    @GuardedBy("mLock")
    private final com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback mClientCb;

    /** Exception Interface */
    interface RunnableThrowingRemoteException {
        void run() throws RemoteException;
    }

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallback-TunerCallback-V01#
     * @param clientCallback    [in] 通知先のコールバックインスタンス
     */
    TunerCallback(@NonNull com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback clientCallback) {
        mClientCb = Objects.requireNonNull(clientCallback);
    }

    /**
     * Eventのディスパッチ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallback-dispatch-V01#
     * @param func  [in] コールするメソッド
     */
    static void dispatch(RunnableThrowingRemoteException func) {
        try {
            func.run();
        } catch (RemoteException ex) {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_CALLBACK, "callback call failed:" + ex);
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_DISPATCH, 0);
        }
    }

    /**
     * エラー通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallback-onError-V01#
     * <p>
     * この通知はFWが自発的に通知するCallbackです<BR>
     * onError()は、ハードウェアまたはシステムサービスで問題が発生したときの非同期操作の実行中にエラーが発生したときに呼び出されます。
     * @param status    [in] ErrorStatus
     */
    public void onError(int status) {
        CyclicLogTunerCallback.onError(status);

        synchronized (mLock) {
            dispatch(() -> mClientCb.onError(status));
        }
    }

    /**
     * step(), scan(), tune()のコマンド失敗通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallback-onTuneFailed-V01#
     * <p>
     * step(), scan(), tune()のコマンド失敗を通知する
     * @param result    [in] 結果
     * @param selector  [in] 選局先のSelector
     */
    @Override
    public void onTuneFailed(int result, t_MeProgramSelector selector) {

        CyclicLogTunerCallback.onTuneFailed(result, selector);
    }

    /**
     * カレント放送局情報更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallback-onCurrentProgramInfoChanged-V01#
     * <p>
     * 現在のProgram情報（MetaData含）が更新されたことを通知する。
     * @param info  [in] カレント放送局情報
     */
    @Override
    public void onCurrentProgramInfoChanged(t_MeProgramInfo info) {
        RadioManager.ProgramInfo fwInfo = Convert.programInfoFromHal(info);

        CyclicLogTunerCallback.onCurrentProgramInfoChanged(fwInfo);

        synchronized (mLock) {
            dispatch(() -> mClientCb.onCurrentProgramInfoChanged(fwInfo));
        }
    }

    /**
     * StationList変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallback-onProgramListUpdated-V01#
     * <p>
     * 現在のProgram情報（MetaData含）が更新されたことを通知する。<BR>
     * 周期的な変化がある場合は、更新周期を抑える必要がある<BR>
     * 大きなリストは分割する必要がある。500KBを超えてはいけない
     * @param chunk [in] StationListChunk
     */
    @Override
    public void onProgramListUpdated(t_MeProgramListChunk chunk) {
        StationList.Chunk cnvChnuk = Convert.stationListChunkFromHal(chunk);

        // Listの項目の更新
        CyclicLogTunerCallback.onProgramListUpdated(cnvChnuk);

        if(cnvChnuk.isChangedListSize() == true) {

            synchronized (mLock) {
                dispatch(() -> mClientCb.onStationListUpdated());
            }
        } else if(cnvChnuk.isChangedListItem() == true) {

            List<RadioManager.ProgramInfo> list = new ArrayList<>(cnvChnuk.getUpdated());

            synchronized (mLock) {
                dispatch(() -> mClientCb.onStationListUpdatedItem(list));
            }
        } else {

            synchronized (mLock) {
                dispatch(() -> mClientCb.onStationListNoReceived());
            }
        }
    }

    /**
     * アンテナ接続変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallback-onAntennaStateChange-V01#
     * <p>
     * アンテナ接続状態の変化を通知する。
     * @param connected [in] {@code true}接続
     * {@code false}未接続
     */
    @Override
    public void onAntennaStateChange(boolean connected) {
        CyclicLogTunerCallback.onAntennaStateChange(connected);

        synchronized (mLock) {
            dispatch(() -> mClientCb.onAntennaStateChange(connected));
        }
    }

    /**
     * スキャンの進捗通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallback-onScanProgress-V01#
     * <p>
     * スキャンの進捗率を通知する
     * @param progress  [in] 進捗率
     */
    @Override
    public void onScanProgress(int progress) {
        CyclicLogTunerCallback.onScanProgress(progress);

        synchronized (mLock) {
            dispatch(() -> mClientCb.onScanProgress(progress));
        }
    }

    /**
     * Tunerの状態変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallback-onTunerStateChanged-V01#
     * <p>
     * RadioHALの状態の変化を通知する
     * @param state [in] Tunerの状態
     */
    @Override
    public void onTunerStateChanged(byte state) {
        CyclicLogTunerCallback.onTunerStateChanged(state);

        synchronized (mLock) {
            if(state != e_MeTunerState.E_ME_TUNER_NOAF) {
                dispatch(() -> mClientCb.onTunerStateChanged(Convert.tunerStatusFromHal((int)state)));
            } else {
                dispatch(() -> mClientCb.onFailedServiceChanged());
            }
        }
    }

    /**
     * Af変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallback-onAfSwitch-V01#
     * <p>
     * AF LINKによる選局の発生を通知する。
     * @param info  [in] カレント放送局情報
     */
    @Override
    public void onAfSwitch(t_MeProgramInfo info) {
        RadioManager.ProgramInfo fwInfo = Convert.programInfoFromHal(info);

        CyclicLogTunerCallback.onAfSwitch(fwInfo);

        synchronized (mLock) {
            dispatch(() -> mClientCb.onServiceChanged(fwInfo));
        }
    }

    /**
     * EPG更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallback-onCurrentEpgChanged-V01#
     * @param selector [in] Selector
     * @param epgs     [in] Epg情報 <BR> [in] Epg list
     */
    @Override
    public void onCurrentEpgChanged(t_MeProgramSelector selector, ArrayList<t_MeEpgInfo> epgs) {
        ProgramSelector fwSelector = Convert.programSelectorFromHal(selector);
        List<RadioManager.EpgInfo> fwEpgInfo = Convert.aryEpgInfoFromHal(epgs);

        CyclicLogTunerCallback.onCurrentEpgChanged(fwSelector, fwEpgInfo);

        synchronized (mLock) {
            dispatch(() -> mClientCb.onCurrentEpgChanged(fwSelector, fwEpgInfo));
        }
    }

}
