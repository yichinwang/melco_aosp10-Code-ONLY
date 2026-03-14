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

import android.annotation.Nullable;
import android.annotation.NonNull;
import android.graphics.Bitmap;
import android.os.RemoteException;
import android.os.IHwBinder.DeathRecipient;
import android.util.MutableBoolean;
import android.util.MutableInt;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Collections;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.*;

/**
 * ITunerの実装部
 * <p>
 * NonRecommendedHideApi<BR>
 * このクラスはHide APIのIHwBinderクラスを使用しています。
 */
class Tuner extends ITuner.Stub {

    /** 排他オブジェクト */
    private final Object mLock = new Object();

    /** RadioTunerModule */
    private final RadioTunerModule mModule;

    /** Tuner Session(HAL) */
    private final IMelcoTunerSession mHwSession;

    /** コールバックインスタンス */
    private final TunerCallback mCallback;

    /** Tunerがcloseされているか？ */
    private boolean mIsClosed = false;

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-Tuner-V01#
     * @param module    [in] RadioTunerModule
     * @param hwSession [in] HALのSession
     * @param callback  [in] コールバックインスタンス
     */
    Tuner(@NonNull RadioTunerModule module, @NonNull IMelcoTunerSession hwSession,
            @NonNull TunerCallback callback) {
        mModule = Objects.requireNonNull(module);
        mHwSession = Objects.requireNonNull(hwSession);
        mCallback = Objects.requireNonNull(callback);
    }

    /**
     * Sessionの初期化処理
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-initialize-V01#
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int initialize() {

        try {
            CyclicLogTuner.initialize();

            // Serviceの死亡を検知
            int moduleId = mModule.getProperties().getId();
            mModule.getService().linkToDeath(mDeathRecipientImpl, (long)moduleId);

            CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_HAL_TUNER_INITIALIZE);

        } catch (RemoteException ex) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_INITIALIZE, 1);
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Failed to initialize:" + ex);
            return RadioCommon.STATUS_ERROR;
        }

        return RadioCommon.STATUS_OK;
    }

    /**
     * チューナー終了
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-close-V01#
     * <p>
     * ハードウェアリソースを他に割り当てるため、必要がなくなった場合に呼び出す必要がある
     * @throws RemoteException Closeに失敗
     */
    @Override
    public void close() throws RemoteException {
        synchronized (mLock) {
            if (mIsClosed) {
                return;
            }

            try {
                CyclicLogTuner.close();

                // Serviceの死亡を検知を解除
                mModule.getService().unlinkToDeath(mDeathRecipientImpl);

                // Sessionをクローズ
                mHwSession.close();
                mIsClosed = true;

                CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_HAL_TUNER_CLOSE);

            } catch (RemoteException e) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_CLOSE, 0);
                throw new RemoteException("failed to close");
            }
        }
    }

    /**
     * DeathRecipient実装部
     */
    private android.os.IHwBinder.DeathRecipient mDeathRecipientImpl = new android.os.IHwBinder.DeathRecipient() {

        /**
         * Serviceの死亡通知
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-Tuner-DeathRecipient-serviceDied-V01#
         * @param cookie    [in] Serviceを特定するためのID(RadioModlueId)
         */
        @Override
        public void serviceDied(long cookie) {

            CyclicLogTuner.serviceDied(cookie);

            // 現在Sessionが開かれている場合はエラーを通知する
            sendErrorStatus(RadioTuner.ERROR_HARDWARE_FAILURE);
        }
    };

    /**
     * エラー状態の送信
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-sendErrorStatus-V01#
     * <p>
     * この通知はFWが自発的に通知するCallbackです
     * onError()は、ハードウェアまたはシステムサービスで問題が発生したときの非同期操作の実行中にエラーが発生したときに呼び出されます。<BR>
     * @param status    [in] ErrorStatus
     */
    public void sendErrorStatus(int status) {

        synchronized (mLock) {

            if(mCallback != null) {

                CyclicLogTuner.sendErrorStatus(status);

                mCallback.onError(status);

                CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_HAL_TUNER_SENDERRORSTATUS);
            }
        }
    }

    /**
     * AM/FMのBandDescriptor設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-setAmFmRegionConfig-V01#
     * @return {@link RadioCommon.Status}
     * @param amDescriptor  [in] AMのBandDescriptor情報
     * @param fmDescriptor  [in] FMのBandDescriptor情報
     */
    @Override
    public @RadioCommon.Status int setAmFmRegionConfig(RadioManager.AmBandDescriptor amDescriptor,
        RadioManager.FmBandDescriptor fmDescriptor) throws RemoteException {

        if(amDescriptor == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_HAL_TUNER_SETAMFMREGIONCONFIG, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        if(fmDescriptor == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_HAL_TUNER_SETAMFMREGIONCONFIG, 1, 2);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        synchronized (mLock) {
            checkClosed();

            t_MeAmFmRegionConfig hwConfig = Convert.bandDescriptorToHalAmFmConfig(amDescriptor, fmDescriptor);

            CyclicLogTuner.setAmFmRegionConfig(hwConfig);

            int halResult = mHwSession.setAmFmRegionConfig(hwConfig);

            CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_SETAMFMREGIONCONFIG, halResult);

            return Convert.resultFromHal(halResult);
        }
    }

    /**
     * DABのBandDescriptor設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-setDabRegionConfig-V01#
     * @return {@link RadioCommon.Status}
     * @param dabDescriptor [in] DabのBandDescriptor情報
     */
    @Override
    public @RadioCommon.Status int setDabRegionConfig(RadioManager.DabBandDescriptor dabDescriptor) throws RemoteException {

        if(dabDescriptor == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_HAL_TUNER_SETDABREGIONCONFIG, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        synchronized (mLock) {
            checkClosed();

            ArrayList<t_MeDabTableEntry> hwDab = Convert.bandDescriptorToHalDabConfig(dabDescriptor);

            CyclicLogTuner.setDabRegionConfig(hwDab);

            int halResult = mHwSession.setDabRegionConfig(hwDab);

            CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_SETDABREGIONCONFIG, halResult);

            return Convert.resultFromHal(halResult);
        }
    }

    /**
     * closeされているか？
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-isClosed-V01#
     * @return {@code true} closeされている(Tunerが使用不可)
     * {@code true} closeされていない(Tunerが使用可能)
     */
    @Override
    public boolean isClosed() {

        CyclicLogTuner.isClosed(mIsClosed);

        return mIsClosed;
    }

    /**
     * closeされていないかのチェック
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-checkClosed-V01#
     * <p>
     * closeされている場合はIllegalStateExceptionをthrowする
     */
    private void checkClosed() {
        if (mIsClosed) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_CHECKCLOSED, 0);
            throw new IllegalStateException("Tuner is closed, no further operations are allowed");
        }
    }

    /**
     * Step選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-step-V01#
     * <p>
     * 1チャンネル分UP/DOWN方向に移動する。
     * @return {@link RadioCommon.Status}
     * @param direction         [in] {@link RadioCommon.Direction}
     * @param skipSubChannel    [in] サブチャンネルをSkipするか？(HD-Radioのみ有効)
     * @param startFrequencyKhz [in] 開始周波数(KHz)
     * @param stepSize          [in] ステップサイズ
     */
    @Override
    public @RadioCommon.Status int step(@RadioCommon.Direction int direction, boolean skipSubChannel, int startFrequencyKhz, int stepSize) throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            try {

                boolean hwDirection = Convert.directionToHal(direction);
                t_MeProgramIdentifier hwId = Convert.frequencyProgramIdentifierToHal(startFrequencyKhz);

                CyclicLogTuner.step(hwDirection, skipSubChannel, hwId, stepSize);

                //TODO HALのAPIがHD-Radioは考慮されていないのでskipSubChannelは渡さない
                int halResult = mHwSession.step(
                    hwDirection, hwId, stepSize
                    );

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_STEP, halResult);

                return Convert.resultFromHal(halResult);
            } catch (UnsupportedOperationException ex){
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER,"Not Spported to step:" + ex);
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_STEP, 0);
                    return RadioCommon.STATUS_UNSUPPORTED;
            }
        }
    }

    /**
     * Scan選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-scan-V01#
     * <p>
     * 指定されたband, TunerのScanを開始する
     * @return {@link RadioCommon.Status}
     * @param band          [in] {@link RadioStandard.Band}
     * @param tunerScanType [in] {@link RadioCommon.TunerScanType}
     */
    @Override
    public @RadioCommon.Status int scan(@RadioStandard.Band int band, @RadioCommon.TunerScanType int tunerScanType) throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            try {

                int hwBand = Convert.bandTypeToHal(band);
                byte hwScanType = Convert.tunerScanTypeToHal(tunerScanType);

                CyclicLogTuner.scan(hwBand, hwScanType);

                int halResult = mHwSession.scan(
                    hwBand, hwScanType);

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_SCAN, halResult);

                return Convert.resultFromHal(halResult);
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Not Spported to scan");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_SCAN, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }
        }
    }

    /**
     * Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-seek-V01#
     * <p>
     * 次の受信可能局へのUP/DOWN方向ルにのseekを開始する。
     * @return {@link RadioCommon.Status}
     * @param direction         [in] Seek方向(RadioManager.directionType)
     * @param skipSubChannel    [in] サブチャンネルをSkipするか？(HD-Radioのみ有効)
     * @param startFrequencyKhz [in] 開始周波数(KHz)<BR>Sart Frequency(KHz)
     */
    @Override
    public @RadioCommon.Status int seek(@RadioCommon.Direction int direction, boolean skipSubChannel, int startFrequencyKhz) throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            try {

                boolean hwDirection = Convert.directionToHal(direction);
                t_MeProgramIdentifier hwId = Convert.frequencyProgramIdentifierToHal(startFrequencyKhz);

                CyclicLogTuner.seek(hwDirection, skipSubChannel, hwId);

                int halResult = mHwSession.seek(
                    hwDirection,
                    skipSubChannel,
                    hwId);

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_SEEK, halResult);

                return Convert.resultFromHal(halResult);
            } catch (UnsupportedOperationException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Not Spported to seek");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_SEEK, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }
        }
    }

    /**
     * 選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-tune-V01#
     * <p>
     * 指定されたProgramSelectorに選局する
     * @return {@link RadioCommon.Status}
     * @param selector  [in] 放送局のIDセット
     * @param muteType  [in] ミュート種別({@link RadioCommon.MuteType})
     * @throws IllegalArgumentException selectorが有効な値でない場合
     */
    @Override
    public @RadioCommon.Status int tune(@NonNull ProgramSelector selector, @RadioCommon.MuteType int muteType) throws RemoteException {

        if(selector == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_HAL_TUNER_TUNE, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        synchronized (mLock) {
            checkClosed();

            try {

                t_MeProgramSelector hwSelector = Convert.programSelectorToHal(selector);
                byte hwMute = Convert.muteTypeToHal(muteType);

                CyclicLogTuner.tune(hwSelector, hwMute);

                int halResult = mHwSession.tune(
                    hwSelector,
                    hwMute);

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_TUNE, halResult);

                return Convert.resultFromHal(halResult);

            } catch (UnsupportedOperationException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Not Spported to tune");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_TUNE, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }
        }
    }

    /**
     * 割り込み選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-tuneInterruptAnnouncement-V01#
     * <p>
     * 指定されたService識別子に割り込み選局する<BR>
     * この選局ではV-CPUはラストの選局情報を保持しません
     * @return {@link RadioCommon.Status}
     * @param selector      [in] 放送局のIDセット
     * @param type          [in] {@link RadioAnnouncement.Type}
     */
    @Override
    public @RadioCommon.Status int tuneInterruptAnnouncement(ProgramSelector selector, @RadioAnnouncement.Type int type) throws RemoteException {

        if(selector == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_HAL_TUNER_TUNEINTERRUPTANNOUNCEMENT, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        synchronized (mLock) {
            checkClosed();

            int halResult = 0;
            try {

                t_MeAnnouncement hwAnnouncement;
                hwAnnouncement = Convert.announcementToHal(selector, type);

                CyclicLogTuner.tuneInterruptAnnouncement(hwAnnouncement);

                halResult = mHwSession.interruptTune(hwAnnouncement);

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_TUNEINTERRUPTANNOUNCEMENT, halResult);

            } catch (UnsupportedOperationException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Not Spported to tuneInterruptAnnouncement");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_TUNEINTERRUPTANNOUNCEMENT, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }

            return Convert.resultFromHal(halResult);

        }
    }

    /**
     * 選局キャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-cancel-V01#
     * <p>
     * scan()・step()・seek()による動作をキャンセルする<BR>
     * {@code CANCEL_TYPE_CANCEL} 処理開始前のStationにキャンセル<BR>
     * {@code CANCEL_TYPE_STOP} 現在のStationでキャンセル
     * @return {@link RadioCommon.Status}
     * @param cancelType [in] {@link RadioManager.CancelType}
     */
    @Override
    public @RadioCommon.Status int cancel(@RadioManager.CancelType int cancelType) throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            try {
                byte hwCancelType = Convert.cancelTypeToHal(cancelType);

                CyclicLogTuner.cancel(hwCancelType);

                mHwSession.cancel(hwCancelType);

                CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_HAL_TUNER_CANCEL);

            } catch (RemoteException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Failed to cancel" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_CANCEL, 0);
                return RadioCommon.STATUS_INVALID_OPERATION;
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Not Spported to cancel");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_CANCEL, 1);
                return RadioCommon.STATUS_UNSUPPORTED;
            }

            return RadioCommon.STATUS_OK;
        }
    }

    /**
     * announcementキャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-cancelAnnouncement-V01#
     * <p>
     * 割り込み中のannouncementのキャンセルを行う
     * cancelAnnouncement()の呼び出しと実際のannouncementが完了するまでの間に競合状態が存在するため、<BR>
     * コールバックを適切に排他する必要がある
     * @return {@link RadioCommon.Status}
     * @param selector      [in] 放送局のIDセット
     * @param type          [in] {@link RadioAnnouncement.Type}
     */
    @Override
    public @RadioCommon.Status int cancelAnnouncement(ProgramSelector selector, @RadioAnnouncement.Type int type) throws RemoteException {

        if(selector == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_HAL_TUNER_CANCELANNOUNCEMENT, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        synchronized (mLock) {
            checkClosed();

            int halResult = 0;
            try {

                t_MeAnnouncement hwAnnouncement;
                hwAnnouncement = Convert.announcementToHal(selector, type);

                CyclicLogTuner.cancelAnnouncement(hwAnnouncement);

                halResult = mHwSession.cancelAnnouncement(hwAnnouncement);

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_CANCELANNOUNCEMENT, halResult);

            } catch (UnsupportedOperationException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Not Spported to tuneInterruptAnnouncement");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_CANCELANNOUNCEMENT, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }

            return Convert.resultFromHal(halResult);
        }
    }

    /**
     * カレント放送局情報取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-getProgramInformation-V01#
     * <p>
     * カレント放送局情報の取得を行う
     * @return {@link RadioManager.ProgramInfo} or null
     */
    @Override
    public RadioManager.ProgramInfo getProgramInformation() throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            try {

                CyclicLogTuner.getProgramInformation();

                MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
                MutableObject<RadioManager.ProgramInfo> info = new MutableObject<>();
                mHwSession.getProgramInformation((result, hwInfo) -> {
                    halResult.value = result;
                    info.value = Convert.programInfoFromHal(hwInfo);
                });

                CyclicLogTuner.getProgramInformationForResult(halResult.value, info.value);

                Convert.throwErrorResult("getProgramInformation", halResult.value);

                return info.value;
            } catch (RuntimeException  ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, 0);
                return null;
            }
        }
    }

    /**
     * カレント放送局のServiceLink元の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-getLinkProgramInformation-V01#
     * <p>
     * カレント放送局のServiceLink元の放送局情報を取得します。<BR>
     * ServiceLinkを行っていない場合はカレント放送局の情報を返却します。
     * @return ServiceLink前の放送局情報
     */
    @Override
    public @Nullable RadioManager.ProgramInfo getLinkProgramInformation() throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            try {

                CyclicLogTuner.getLinkProgramInformation();

                MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
                MutableObject<RadioManager.ProgramInfo> info = new MutableObject<>();
                mHwSession.getLinkProgramInformation((result, hwInfo) -> {
                    halResult.value = result;
                    info.value = Convert.programInfoFromHal(hwInfo);
                });

                CyclicLogTuner.getLinkProgramInformationForResult(halResult.value, info.value);

                Convert.throwErrorResult("getLinkProgramInformation", halResult.value);

                return info.value;
            } catch (RuntimeException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_GETLINKPROGRAMINFORMATION, 0);
                return null;
            }
        }
    }

    /**
     * カレント放送局の代替局一覧取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-getLinkProgramList-V01#
     * <p>
     * カレント放送局の代替局一覧を取得します。<BR>
     * リストの数字が若いほどリンク優先度が高くなります。
     * @return alternative station list
     */
    @Override
    public @Nullable List<RadioManager.ProgramInfo> getLinkProgramList() throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            try {

                CyclicLogTuner.getLinkProgramList();

                List<RadioManager.ProgramInfo> list = Convert.aryProgramInfoFromHal(mHwSession.getLinkProgramList());

                CyclicLogTuner.getLinkProgramListForResult(list);

                return list;

            } catch (RemoteException e) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Failed to get ProgrameList:" + e);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_GETLINKPROGRAMLIST, 0);
                return Collections.emptyList();
            } catch (UnsupportedOperationException e){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Not Supported to get ProgrameList:" + e);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_GETLINKPROGRAMLIST, 1);
                return Collections.emptyList();
            }
        }
    }

    /**
     * StationLogo取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-getStationLogoImage-V01#
     * <p>
     * 非サポート
     * 放送波より取得したStationLogoをストレージより取得する<BR>
     * 更新されたイメージIDは{@link ITunerCallback.onCurrentProgramInfoChanged}で通知される<BR>
     * 取得したデータはアプリケーション側で画像情報をキャッシュすること<BR>
     * 取得した画像が有効でない場合(例えば放送波によって破棄が通知される等)はnullを返却します
     * @return 画像情報<BR>A Bitmap or null.
     * @param id   [in] 画像ID
     */
    @Override
    public @Nullable Bitmap getStationLogoImage(int id) {

        try {
            CyclicLogTuner.getStationLogoImage(id);
            return mModule.getImage(id);
        } catch(IllegalArgumentException ex) {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Faild to get StationListLogo Image");
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_GETSTATIONLOGOIMAGE, 0);
            return null;
        }
    }

    /**
     * AlbumArt取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-getAlbumArtImage-V01#
     * <p>
     * 放送波より取得したAlbumArtを共有メモリより取得する<BR>
     * 更新されたイメージIDは{@link ITunerCallback.onCurrentProgramInfoChanged}で通知される<BR>
     * 取得したデータはアプリケーション側で画像情報をキャッシュすること<BR>
     * 取得した画像が有効でない場合(例えば放送波によって破棄が通知される等)はnullを返却します
     * @return 画像情報<BR>A Bitmap or null.
     * @param id   [in] 画像ID
     */
    @Override
    public @Nullable Bitmap getAlbumArtImage(int id) {

        try {
            CyclicLogTuner.getAlbumArtImage(id);
            return mModule.getImage(id);
        } catch (IllegalArgumentException ex) {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Faild to get AlbumArt Image");
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_GETALBUMARTIMAGE, 0);
            return null;
        }
    }

    /**
     * StationListの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-getStationList-V01#
     * <p>
     * 放送波より取得したStationのListをRadioDBより取得する<BR>
     * 受信できないCurrentStationはこのListには含まれません
     * @return List or null.
     * @param filters   [in] フィルタ条件
     * @param band      [in] Waveband種別({@link RadioStandard.Band})
     * @param sortMode  [in] ソート種別({@link RadioCommon.SortMode})
     * @param orderMode [in] オーダー種別({@link RadioCommon.SortOrder})
     */
    @Override
    public @Nullable List<RadioManager.ProgramInfo> getStationList(
        @Nullable List<StationList.Filter>filters, int band, int sortMode, int orderMode) throws RemoteException {

        if(filters == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_HAL_TUNER_GETSTATIONLIST, 1, 0);
            return Collections.emptyList();
        }

        synchronized (mLock) {
            checkClosed();

            try {

                int hwBand = Convert.bandTypeToHal(band);
                byte hwSort = Convert.sortModeToHal(sortMode);
                byte hwOrder = Convert.orderModeToHal(orderMode);
                ArrayList<t_MeStationListFilter> hwFilters= Convert.aryStationListFilterToHal(filters);

                CyclicLogTuner.getStationList(hwBand, hwSort, hwOrder, hwFilters);

                List<RadioManager.ProgramInfo> list = Convert.aryProgramInfoFromHal(mHwSession.getProgramList(
                    hwBand,
                    hwSort,
                    hwOrder,
                    hwFilters));

                CyclicLogTuner.getStationListForResult(list);

                return list;

            } catch (RemoteException e) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Failed to get ProgrameList:" + e);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_GETSTATIONLIST, 0);
                return Collections.emptyList();
            } catch (UnsupportedOperationException e){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Not Supported to get ProgrameList:" + e);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_GETSTATIONLIST, 1);
                return Collections.emptyList();
            }
        }
    }

    /**
     * Af設定の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-getAf-V01#
     * <p>
     * 内部でgetConfigFlgをコールし関連フラグ取得
     * @return Af設定({@link RadioStandard.AfType})
     */
    @Override
    public @RadioStandard.AfType int getAf() {

        @RadioStandard.AfType int afMode = RadioStandard.AF_TYPE_OFF;
        boolean flg = false;

        // AF
        flg = getConfigFlg(e_MeConfigFlag.E_ME_RDS_AF);
        if(flg == true) {
            afMode |= RadioStandard.AF_TYPE_AF;
        }

        // REG
        flg = getConfigFlg(e_MeConfigFlag.E_ME_RDS_REG);
        if(flg == true) {
            afMode |= RadioStandard.AF_TYPE_REGION;
        }

        return afMode;
    }

    /**
     * HD-Radio設定の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-getHdRadio-V01#
     * <p>
     * 非サポート
     * @return HD-Radio設定({@link RadioStandard.HdRadioType})
     */
    @Override
    public @RadioStandard.HdRadioType int getHdRadio() {

        throw new UnsupportedOperationException("getHdRadio" + ": NOT_SUPPORTED");
    }

    /**
     * ServiceLink設定の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-getServiceLink-V01#
     * @return ServiceLink設定({@link RadioStandard.ServiceLinkType})
     */
    @Override
    public @RadioStandard.ServiceLinkType int getServiceLink() {

        @RadioStandard.ServiceLinkType int serviceLinkMode = RadioStandard.SERVICELINK_TYPE_OFF;
        boolean flg = false;

        // DAB DAB HardLink
        flg = getConfigFlg(e_MeConfigFlag.E_ME_DAB_DAB_LINKING);
        if(flg == true) {
            serviceLinkMode |= RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB;
        }

        // DAB FM HardLink
        flg = getConfigFlg(e_MeConfigFlag.E_ME_DAB_FM_LINKING);
        if(flg == true) {
            serviceLinkMode |= RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_FM;
        }

        // DAB DAB SoftLink
        flg = getConfigFlg(e_MeConfigFlag.E_ME_DAB_DAB_SOFT_LINKING);
        if(flg == true) {
            serviceLinkMode |= RadioStandard.SERVICELINK_TYPE_SOFTLINK_DAB_DAB;
        }

        // DAB FM SoftLink
        flg = getConfigFlg(e_MeConfigFlag.E_ME_DAB_FM_SOFT_LINKING);
        if(flg == true) {
            serviceLinkMode |= RadioStandard.SERVICELINK_TYPE_SOFTRLINK_DAB_FM;
        }

        return serviceLinkMode;
    }

    /**
     * ConfigFlgの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-getConfigFlg-V01#
     * @return true/false
     * @param config    [in] configFlg
     */
    private boolean getConfigFlg(int config) {
        synchronized (mLock) {
            checkClosed();

            MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
            MutableBoolean flagState = new MutableBoolean(false);
           try {

            CyclicLogTuner.getConfigFlg(config);
            mHwSession.isConfigFlagSet(config, (int result, boolean value) -> {
                halResult.value = result;
                flagState.value = value;
            });
            CyclicLogTuner.getConfigFlgForResult(halResult.value, flagState.value, config);
            Convert.throwErrorResult("config:" + config, halResult.value);
            return flagState.value;

            } catch (RemoteException ex){
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_GETCONFIGFLG, 0);
                return false;
            }
        }
    }

    /**
     * 現在局のEpgListの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-getCurrentEpgList-V01#
     * @return 現在局のEpgリスト<BR> Current epg list
     */
    @Override
    public @Nullable RadioManager.EpgList getCurrentEpgList() throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            try {

                CyclicLogTuner.getCurrentEpgList();

                MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);

                MutableObject<ProgramSelector> hwselector = new MutableObject<>();
                MutableObject<List<RadioManager.EpgInfo>> hwList = new MutableObject<>();
                mHwSession.getCurrentEpgList((result, selector, epgdata) -> {
                    halResult.value = result;
                    hwselector.value = Convert.programSelectorFromHal(selector);
                    hwList.value = Convert.aryEpgInfoFromHal(epgdata);
                });

                CyclicLogTuner.getCurrentEpgListForResult(hwselector.value, hwList.value);
                Convert.throwErrorResult("getCurrentEpgList", halResult.value);

                RadioManager.EpgList epgs = new RadioManager.EpgList(hwselector.value, hwList.value);

                return epgs;

            } catch (RemoteException e) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Failed to get CurrentEpgList:" + e);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_GETCURRENTEPGLIST, 0);
                return new RadioManager.EpgList(null, Collections.emptyList());
            } catch (UnsupportedOperationException e){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Not Supported to get CurrentEpgList:" + e);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_GETCURRENTEPGLIST, 1);
                return new RadioManager.EpgList(null, Collections.emptyList());
            }
        }
    }

    /**
     * Af設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-setAf-V01#
     * @return {@link RadioCommon.Status}
     * @param afMode [in] Af設定({@link RadioStandard.AfType})
     */
    @Override
    public @RadioCommon.Status int setAf(@RadioStandard.AfType int afMode) {

        boolean flg = false;

        // AF
        if((afMode & RadioStandard.AF_TYPE_AF) != 0){
            flg = true;
        } else {
            flg = false;
        }
        @RadioCommon.Status int resultAf = setConfigFlag(e_MeConfigFlag.E_ME_RDS_AF, flg);
        if(resultAf != RadioCommon.STATUS_OK) {
            return resultAf;
        }

        // REG
        if((afMode & RadioStandard.AF_TYPE_REGION) != 0){
            flg = true;
        } else {
            flg = false;
        }
        @RadioCommon.Status int resultReg = setConfigFlag(e_MeConfigFlag.E_ME_RDS_REG, flg);
        return resultReg;
    }

    /**
     * HD-Radio設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-setHdRadio-V01#
     * <p>
     * 非サポート
     * @return {@link RadioCommon.Status}
     * @param hdRadioMode [in] ({@link RadioStandard.HdRadioType})
     */
    @Override
    public @RadioCommon.Status int setHdRadio(@RadioStandard.HdRadioType int hdRadioMode) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "setHdRadio:"
            + "hdRadioMode:" + hdRadioMode
        );

        LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "setHdRadio" + ": NOT_SUPPORTED");
        return RadioCommon.STATUS_UNSUPPORTED;

    }

    /**
     * ServiceLink設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-setServiceLink-V01#
     * @return {@link RadioCommon.Status}
     * @param serviceLinkMode [in] ServiceLink設定({@link RadioStandard.ServiceLinkType})
     */
    @Override
    public @RadioCommon.Status int setServiceLink(@RadioStandard.ServiceLinkType int serviceLinkMode) {

        boolean flg = false;

        // DAB DAB HardLink
        if((serviceLinkMode & RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB) != 0){
            flg = true;
        } else {
            flg = false;
        }
        @RadioCommon.Status int resultHardLinkDabToDab = setConfigFlag(e_MeConfigFlag.E_ME_DAB_DAB_LINKING, flg);
        if(resultHardLinkDabToDab != RadioCommon.STATUS_OK) {
            return resultHardLinkDabToDab;
        }

        // DAB FM HardLink
        if((serviceLinkMode & RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_FM) != 0){
            flg = true;
        } else {
            flg = false;
        }
        @RadioCommon.Status int resultHardLinkDabToFm = setConfigFlag(e_MeConfigFlag.E_ME_DAB_FM_LINKING, flg);
        if(resultHardLinkDabToFm != RadioCommon.STATUS_OK) {
            return resultHardLinkDabToFm;
        }

        // DAB DAB SoftLink
        if((serviceLinkMode & RadioStandard.SERVICELINK_TYPE_SOFTLINK_DAB_DAB) != 0){
            flg = true;
        } else {
            flg = false;
        }
        @RadioCommon.Status int resultSoftLinkDabToDab = setConfigFlag(e_MeConfigFlag.E_ME_DAB_DAB_SOFT_LINKING, flg);
        if(resultSoftLinkDabToDab != RadioCommon.STATUS_OK) {
            return resultSoftLinkDabToDab;
        }

        // DAB FM SoftLink
        if((serviceLinkMode & RadioStandard.SERVICELINK_TYPE_SOFTRLINK_DAB_FM) != 0){
            flg = true;
        } else {
            flg = false;
        }
        @RadioCommon.Status int resultSoftLinkDabToFm = setConfigFlag(e_MeConfigFlag.E_ME_DAB_FM_SOFT_LINKING, flg);
        return resultSoftLinkDabToFm;
    }

    /**
     * ConfigFlgの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-setConfigFlag-V01#
     * @return {@link RadioCommon.Status}
     * @param config    [in] configFlg
     * @param flg       [in] true / false
     */
    private @RadioCommon.Status int setConfigFlag(int config, boolean flg) {
        synchronized (mLock) {
            checkClosed();

            try {
                CyclicLogTuner.setConfigFlag(config, flg);
                int halResult = mHwSession.setConfigFlag(config, flg);
                CyclicLogTuner.setConfigFlagForResult(halResult, config);
                return Convert.resultFromHal(halResult);

            } catch (RemoteException ex){
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_SETCONFIGFLG, 0);
                return RadioCommon.STATUS_ERROR;
            }
        }
    }

    /**
     * Bandの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-setBand-V01#
     * <p>
     * {@link RadioStandard.BAND_OFF}を指定した場合はMuteされます<BR>
     * Radio以外のアプリケーションに切り替える場合に{@link RadioStandard.BAND_OFF}を指定下さい。
     * @return {@link RadioCommon.Status}
     * @param band  [in] WaveBand種別({@link RadioStandard.Band})
     */
    @Override
    public @RadioCommon.Status int setBand(@RadioStandard.Band int band) throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            try {
                int hwBand = Convert.bandTypeToHal(band);

                CyclicLogTuner.setBand(hwBand);

                int halResult = mHwSession.setBand(hwBand);

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_SETBAND, halResult);

                return Convert.resultFromHal(halResult);
            } catch (UnsupportedOperationException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER, "Not Spported to setBand");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNER_SETBAND, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }
        }
    }

    /**
     * MetaData Filter
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Tuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Tuner-setMetaDataFilter-V01#
     * <p>
     * 受信を有効にするメタデータのフィルタリング設定<BR>
     * 使用するメタデータは限られており、パフォーマンスのために表示に必要なメタデータのみを指定する<BR>
     * このInterfaceは{@link RadioTuner.Callback.onMetadataChanged}の通知に影響を与えます
     * @return {@link RadioCommon.Status}
     * @param keys  [in] フィルタリングを有効にするメタデータキー
     */
    @Override
    public @RadioCommon.Status int setMetaDataFilter(@Nullable List<String> keys) throws RemoteException {

        if(keys == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_HAL_TUNER_SETMETADATAFILTER, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        synchronized (mLock) {
            checkClosed();

            ArrayList<Integer> hwKeys = Convert.aryMetaDataKeyToHal(keys);

            CyclicLogTuner.setMetaDataFilter(hwKeys);

            int halResult = mHwSession.setFilterMetadata(hwKeys);

            CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_SETMETADATAFILTER, halResult);

            return Convert.resultFromHal(halResult);
        }
    }

    /**
     * PhaseDiversity設定<BR>
     * <p>
     * Trace tag #SRC-IF-RAD-setPhaseDiversity-V01#
     * @return {@link RadioCommon.Status}
     * @param phaseDiversityMode [in] PhaseDiversity設定({@link RadioCommon.PhaseDiversityType})
     */
    @Override
    public @RadioCommon.Status int setPhaseDiversity(@RadioCommon.PhaseDiversityType int phaseDiversityMode) throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            byte hwPhaseDiversity = Convert.phaseDiversityTypeToHal(phaseDiversityMode);

            CyclicLogTuner.setPhaseDiversity(hwPhaseDiversity);

            int halResult = mHwSession.setPhaseDiversitySetting(hwPhaseDiversity);

            CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_SETPHASEDIVERSITY, halResult);

            return Convert.resultFromHal(halResult);
        }
    }
}
