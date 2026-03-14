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
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.Handler;
import android.os.Looper;

import java.util.List;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * ITunerCallbackの実装
 * <p>
 * 受け取った通知を{@link RadioTuner.Callback}へ転送する
 */
class TunerCallbackAdapter extends ITunerCallback.Stub {
    /** 排他オブジェクト */
    private final Object mLock = new Object();

    /** コールバックインスタンス */
    @NonNull private final RadioTuner.Callback mCallback;

    /** Handlerインスタンス */
    @NonNull private final Handler mHandler;

    /** アンテナの接続状態 */
    private boolean mIsAntennaConnected = true;

    /** カレント放送局情報 */
    private @Nullable RadioManager.ProgramInfo mCurrentProgramInfo;

    /**
     * チューナー終了状態
     */
    private boolean mIsClosed = false;

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-TunerCallbackAdapter-V01#
     * @param callback  [in] RadioTunerコールバックインスタンス
     * @param handler   [in]  Handlerインスタンス
     * @throws none
     */
    TunerCallbackAdapter(@NonNull RadioTuner.Callback callback, @Nullable Handler handler) {
        mCallback = callback;
        if (handler == null) {
            mHandler = new Handler(Looper.getMainLooper());
        } else {
            mHandler = handler;
        }
    }

    /**
     * Close Adapter
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-close-V01#
     * <p>
     * for framework use only
     * @throws none
     */
    public void close() {

        CyclicLogTunerCallbackAdapter.close();

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }

            mIsClosed = true;
        }
    }

    /**
     * CurrentProgramInfoの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-getCurrentProgramInfo-V01#
     * <p>
     * このインターフェイスは{@link onCurrentProgramInfoChanged}によって通知された値を返却します
     * @return CurrentProgramInfo
     */
    public @Nullable RadioManager.ProgramInfo getCurrentProgramInfo() {

        synchronized (mLock) {
            CyclicLogTunerCallbackAdapter.getCurrentProgramInfo();

            return mCurrentProgramInfo;
        }
    }

    /**
     * アンテナの接続状態を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-isAntennaConnected-V01#
     * <p>
     * このインターフェイスは{@link onAntennaStateChange}によって通知された値を返却します
     * @return {@code true} Antenna Connected
     * {@code false} Antenna DisConnected
     */
    public boolean isAntennaConnected() {

        CyclicLogTunerCallbackAdapter.isAntennaConnected();

        return mIsAntennaConnected;
    }

    /**
     * エラー通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-onError-V01#
     * <p>
     * onError()は、ハードウェアまたはシステムサービスで問題が発生したときの非同期操作の実行中にエラーが発生したときに呼び出されます。<BR>
     * <p>
     * @param status    [in] ErrorStatus
     */
    public void onError(int status) {

        CyclicLogTunerCallbackAdapter.onError(status);

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onError(status));
    }

    /**
     * カレント放送局情報更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-onCurrentProgramInfoChanged-V01#
     * <p>
     * 選局や代替周波数への切り替えなどによってCurrentStationが切り替わるときに通知される
     * @param info  [in] カレント放送局情報
     * @throws none
     */
    @Override
    public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo info) {
        if (info == null) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "ProgramInfo must not be null");
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONCURRENTPROGRAMINFOCHANGED, 0);
            return;
        }

        CyclicLogTunerCallbackAdapter.onCurrentProgramInfoChanged(info);

        synchronized (mLock) {
            mCurrentProgramInfo = info;

            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> {
            mCallback.onCurrentProgramInfoChanged(info);

            RadioMetadata metadata = info.getMetadata();
            if (metadata != null) {
                mCallback.onMetadataChanged(info);
            }
        });
    }

    /**
     * アンテナ接続状態変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-onAntennaStateChange-V01#
     * <p>
     * アンテナ接続状態が変化したときに通知される
     * @param connected [in] {@code true}接続中
     * {@code false}未接続
     * @throws none
     */
    public void onAntennaStateChange(boolean connected) {

        CyclicLogTunerCallbackAdapter.onAntennaStateChange(connected);

        mIsAntennaConnected = connected;

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onAntennaStateChange(connected));
    }

    /**
     * 放送局リスト更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-onStationListUpdated-V01#
     * <p>
     * 放送局リストが変化したとき通知される
     * @throws none
     */
    @Override
    public void onStationListUpdated() {

        CyclicLogTunerCallbackAdapter.onStationListUpdated();

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onStationListUpdated());
    }

    /**
     * 放送局リスト更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-onStationListUpdatedItem-V01#
     * <p>
     * 現在受信済みの放送局のリストの内容に変化があった時に通知される<BR>
     * この機能はStationLogo等、Listの一部分を更新するために用意されています。
     * @param lists [in] 更新されたList情報
     * @throws none
     */
    @Override
    public void onStationListUpdatedItem(List<RadioManager.ProgramInfo> lists) {

        CyclicLogTunerCallbackAdapter.onStationListUpdatedItem(lists);

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onStationListUpdatedItem(lists));
    }

    /**
     * 放送局リストの未受信通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-onStationListNoReceived-V01#
     * <p>
     * Scan実施後、Stationが受信できなかった場合に通知されます。
     * @throws none
     */
    @Override
    public void onStationListNoReceived() {

        CyclicLogTunerCallbackAdapter.onStationListNoReceived();

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onStationListNoReceived());
    }

    /**
     * Serviceの切り替え通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-onServiceChanged-V01#
     * <p>
     * 受信状態の悪化を受けて、代替局が切り替え可能なStationが見つかった場合に通知される<BR>
     * この通知を受け取るためには{@link ITuner.setAf}/{@link ITuner.setServiceLink}が有効になっている必要があります。
     * @param info  [in] カレント放送局情報
     * @throws none
     */
    @Override
    public void onServiceChanged(RadioManager.ProgramInfo info) {

        CyclicLogTunerCallbackAdapter.onServiceChanged(info);

        synchronized (mLock) {
            mCurrentProgramInfo = info;

            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onServiceChanged(info));
    }

    /**
     * Scanの進捗状況通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-onScanProgress-V01#
     * <p>
     * {@link ITuner.scan}をコール後、内部でTuningが呼ばれるたびに通知されます<BR>
     * Scan中のonStationListUpdated/onStationListUpdatedIte/が通知されますが、<BR>
     * これらはパフォーマンスを考慮してScanの完了後に放送局リストを取得してください
     * @param progress  [in] 進捗状況
     */
    @Override
    public void onScanProgress(int progress) {

        CyclicLogTunerCallbackAdapter.onScanProgress(progress);

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onScanProgress(progress));
    }

    /**
     * TunerのStatus変更通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-onTunerStateChanged-V01#
     * <p>
     * SeekやScan等をHALに要求した際や完了した際などTunerの状態が更新されるたびに通知されます
     * @param tunerStatus   [in] TunerのStatus({@link RadioManager.TunerStatus})
     */
    @Override
    public void onTunerStateChanged(@RadioManager.TunerStatus int tunerStatus) {

        CyclicLogTunerCallbackAdapter.onTunerStateChanged(tunerStatus);

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onTunerStateChanged(tunerStatus));
    }

    /**
     * Serviceの切り替え失敗通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-onFailedServiceChanged-V01#
     * <p>
     * 受信状態の悪化を受けて、代替局が切り替え可能なStationが見つからなかった場合に通知されます<BR>
     * この通知を受け取るためには{@link ITuner.setAf}/{@link ITuner.setServiceLink}が有効になっている必要があります。
     * @throws none
     */
    @Override
    public void onFailedServiceChanged() {

        CyclicLogTunerCallbackAdapter.onFailedServiceChanged();

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onFailedServiceChanged());
    }

    /**
     * EpgListの更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerCallbackAdapter-onCurrentEpgChanged-V01#
     * <p>
     * Epgの情報が更新されたり、CurrentStationの状態が変更される場合に通知されます。
     * @param selector　[in] Selector
     * @param epgs　    [in] Epg情報 <BR> [in] Epg list
     */
    @Override
    public void onCurrentEpgChanged(ProgramSelector selector, List<RadioManager.EpgInfo> epgs) {
        CyclicLogTunerCallbackAdapter.onCurrentEpgChanged(epgs);

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onCurrentEpgChanged(selector, epgs));
    }
}
