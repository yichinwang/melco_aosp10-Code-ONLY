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
import android.graphics.Bitmap;
import android.os.RemoteException;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.Collections;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * RadioTunerの実装部
 * <p>
 * for framework use only
 */
class TunerAdapter extends RadioTuner {
    /**
     * ITunerインスタンス
     */
    @NonNull private final ITuner mTuner;

    /**
     * TunerCallbackAdapterインスタンス
     */
    @NonNull private final TunerCallbackAdapter mCallback;

    /**
     * variantcoding
     */
    private final RadioManager.VariantCoding mCodings;

    /**
     * チューナー終了状態
     */
    private boolean mIsClosed = false;

    /**
     * コンストラクタ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-TunerAdapter-V01#
     * @param tuner         [in] ITuner
     * @param callback      [in] TunerCallbackAdapterインスタンス
     * @param descriptors   [in] 各放送規格のBandDescriptor
     */
    TunerAdapter(@NonNull ITuner tuner, @NonNull TunerCallbackAdapter callback, RadioManager.BandDescriptor[] descriptors) {
        mTuner = Objects.requireNonNull(tuner);
        mCallback = Objects.requireNonNull(callback);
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
                    throw new IllegalArgumentException("Unsupported band: " + band);
            }
        }

        mCodings = new RadioManager.VariantCoding(am, fm, dab);
    }

    /**
     * チューナー終了
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-close-V01#
     * <p>
     * ハードウェアリソースを他に割り当てるため、必要がなくなった場合に呼び出す必要があります。
     * @throws none
     */
    @Override
    public void close() {

        CyclicLogTunerAdapter.close();

        synchronized (mTuner) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Tuner is already closed");
                return;
            }

            mIsClosed = true;
            mCallback.close();
        }
        try {
            mTuner.close();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERADAPTER_CLOSE);
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Exception trying to close tuner:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_CLOSE, 0);
        }
    }

    /**
     * FM/AMのBandDescriptor設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-setAmFmRegionConfig-V01#
     * <p>
     * FMの仕向け設定を変更します<BR>
     * 設定変更後、次のバスサイクルから設定が反映されます
     * @return {@link RadioCommon.Status}
     * @param am    [in] AmBandDescriptor情報
     * @param fm    [in] FmBandDescriptor情報
     */
    @Override
    public @RadioCommon.Status int setAmFmRegionConfig(@NonNull RadioManager.AmBandDescriptor am, @NonNull RadioManager.FmBandDescriptor fm) {

        if(am == null){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_SETAMFMREGIONCONFIG, 0, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        if(fm == null) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_SETAMFMREGIONCONFIG, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }
        CyclicLogTunerAdapter.setAmFmRegionConfig(am, fm);

        try {
            @RadioCommon.Status int result = mTuner.setAmFmRegionConfig(am, fm);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_SETAMFMREGIONCONFIG, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETAMFMREGIONCONFIG, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETAMFMREGIONCONFIG, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }

    }

    /**
     * DABのBandDescriptor設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-setDabRegionConfig-V01#
     * <p>
     * DABの仕向け設定を変更します<BR>
     * 設定変更後、次のバスサイクルから設定が反映されます
     * @return {@link RadioCommon.Status}
     * @param dab   [in] BandDescriptor情報
     */
    @Override
    public @RadioCommon.Status int setDabRegionConfig(@NonNull RadioManager.DabBandDescriptor dab) {

        if(dab == null){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_SETDABREGIONCONFIG, 0, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }
        Map< String, Integer>ChannelInfo = dab.getChannelInfo();
        if(ChannelInfo == null) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_SETDABREGIONCONFIG, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerAdapter.setDabRegionConfig(dab);

        try {
            @RadioCommon.Status int result = mTuner.setDabRegionConfig(dab);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_SETDABREGIONCONFIG, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETDABREGIONCONFIG, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETDABREGIONCONFIG, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * Step選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-step-V01#
     * <p>
     * 1チャンネル分UP/DOWN方向に移動する。
     * @return {@link RadioCommon.Status}
     * @param direction         [in] Step方向({@link RadioCommon.Direction})
     * @param skipSubChannel    [in] サブチャンネル無視(trueの場合はサブチャンネルを無視する ※HDの場合のみ有効)<BR>
     * indicates to skip sub channels when the configuration currently selected supports sub channel (e.g HD Radio). N/A otherwise.
     * @param startFrequencyKhz [in] 開始周波数(KHz)<BR>Sart Frequency(KHz)
     */
    @Override
    public @RadioCommon.Status int step(
        @RadioCommon.Direction int direction,
        boolean skipSubChannel, int startFrequencyKhz) {

            return step(direction, skipSubChannel, startFrequencyKhz, 1);
    }

    /**
     * Step選局(ステップサイズあり)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-step-2-V01#
     * <p>
     * ステップのサイズ分UP/DOWN方向に移動する。
     * @return {@link RadioCommon.Status}
     * @param direction         [in] Step方向({@link RadioCommon.Direction})
     * @param skipSubChannel    [in] サブチャンネル無視(trueの場合はサブチャンネルを無視する ※HDの場合のみ有効)<BR>
     * indicates to skip sub channels when the configuration currently selected supports sub channel (e.g HD Radio). N/A otherwise.
     * @param startFrequencyKhz [in] 開始周波数(KHz)<BR>Sart Frequency(KHz)
     * @param stepSize          [in] ステップサイズ<BR>Step size
     */
    @Override
    public @RadioCommon.Status int step(
        @RadioCommon.Direction int direction,
        boolean skipSubChannel, int startFrequencyKhz, int stepSize) {

            if(RadioCommon.checkDirection(direction) == false) {
                CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_STEP, 0, direction);
                return RadioCommon.STATUS_BAD_VALUE;
            }

            CyclicLogTunerAdapter.step(direction, skipSubChannel, startFrequencyKhz, stepSize);

            try {
                @RadioCommon.Status int result = mTuner.step(direction, skipSubChannel, startFrequencyKhz, stepSize);
                CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_STEP, result);
                return result;
            } catch (IllegalStateException e) {
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_STEP, 0);
                return RadioCommon.STATUS_INVALID_OPERATION;
            } catch (RemoteException e) {
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_STEP, 1);
                return RadioCommon.STATUS_DEAD_OBJECT;
            }
    }

    /**
     * Scan選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-scan-V01#
     * <p>
     * 指定されたband, TunerのScanを開始する
     * @return {@link RadioCommon.Status}
     * @param band          [in] Waveband種別({@link RadioStandard.Band})
     * @param tunerScanType [in] tuner種別({@link RadioCommon.TunerScanType})
     */
    @Override
    public @RadioCommon.Status int scan(
        @RadioStandard.Band int band,
        @RadioCommon.TunerScanType int tunerScanType) {

            if(RadioCommon.checkTunerScanType(tunerScanType) == false) {
                CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_SCAN, 1, tunerScanType);
                return RadioCommon.STATUS_BAD_VALUE;
            }

            CyclicLogTunerAdapter.scan(band, tunerScanType);

            try {
                @RadioCommon.Status int result = mTuner.scan(band, tunerScanType);
                CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_SCAN, result);
                return result;
            } catch (IllegalStateException e) {
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SCAN, 0);
                return RadioCommon.STATUS_INVALID_OPERATION;
            } catch (RemoteException e) {
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SCAN, 1);
                return RadioCommon.STATUS_DEAD_OBJECT;
            }
    }

    /**
     * Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-seek-V01#
     * <p>
     * 次の受信可能局へのUP/DOWN方向ルにのseekを開始する。
     * @return {@link RadioCommon.Status}
     * @param direction         [in] Seek方向({@link RadioCommon.Direction})
     * @param skipSubChannel    [in] サブチャンネル無視(trueの場合はサブチャンネルを無視する ※HDの場合のみ有効)<BR>
     * indicates to skip sub channels when the configuration currently selected supports sub channel (e.g HD Radio). N/A otherwise.
     * @param startFrequencyKhz [in] 開始周波数(KHz)<BR>Sart Frequency(KHz)
     */
    @Override
    public @RadioCommon.Status int seek(
        @RadioCommon.Direction int direction,
        boolean skipSubChannel,
        int startFrequencyKhz) {

            if(RadioCommon.checkDirection(direction) == false) {
                CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_SEEK, 0, direction);
                return RadioCommon.STATUS_BAD_VALUE;
            }

            CyclicLogTunerAdapter.seek(direction, skipSubChannel, startFrequencyKhz);

            try {
                @RadioCommon.Status int result = mTuner.seek(direction, skipSubChannel, startFrequencyKhz);
                CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_SEEK, result);
                return result;
            } catch (IllegalStateException e) {
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SEEK, 0);
                return RadioCommon.STATUS_INVALID_OPERATION;
            } catch (RemoteException e) {
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SEEK, 1);
                return RadioCommon.STATUS_DEAD_OBJECT;
            }
    }

    /**
     * 選局(周波数指定)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-tune-V01#
     * <p>
     * 指定された放送規格,周波数で選局する
     * @return {@link RadioCommon.Status}
     * @param band          [in] Waveband種別({@link RadioStandard.Band})
     * @param frequency     [in] 周波数(kHz)
     * @param muteType      [in] ミュート種別({@link RadioCommon.MuteType})
     */
    @Override
    public @RadioCommon.Status int tune(
        @RadioStandard.Band int band,
        int frequency,
        @RadioCommon.MuteType int muteType) {

            CyclicLogTunerAdapter.tune(band, frequency, muteType);

            ProgramSelector selector = ProgramSelector.createFrequencySelector(band, frequency, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
            return tune(selector, muteType);
    }

    /**
     * 選局(周波数指定、サブチャンネルあり)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-tune-2-V01#
     * <p>
     * 指定された放送規格,周波数,サブチャンネルで選局する<BR>
     * Waveband種別がHD-Radioでない場合はtune(int, int, int)を使用使用してください
     * @return {@link RadioCommon.Status}
     * @param band          [in] Waveband種別({@link RadioStandard.Band})
     * @param frequency     [in] 周波数(kHz)
     * @param subChannel    [in] サブチャンネル(HD-Radioのみ, {@link RadioStandard.HdRadioSubChannel})<BR>
     * HD-Radioでない場合は{@link RadioStandard.HDRADIO_SUBCHANNEL_OFF}を指定すること
     * @param muteType      [in] ミュート種別({@link RadioCommon.MuteType})
     */
    @Override
    public @RadioCommon.Status int tune(
        @RadioStandard.Band int band, int frequency,
        @RadioStandard.HdRadioSubChannel int subChannel,
        @RadioCommon.MuteType int muteType) {

            if(RadioStandard.checkHdRadioSubChannel(subChannel) == false) {
                CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNE_FREQ_HDRADIO, 2, subChannel);
                return RadioCommon.STATUS_BAD_VALUE;
            }

            CyclicLogTunerAdapter.tune(band, frequency, subChannel, muteType);

            ProgramSelector selector = ProgramSelector.createFrequencySelector(band, frequency, subChannel);
            return tune(selector, muteType);
        }

    /**
     * 選局(Service識別子指定)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-tune-3-V01#
     * <p>
     * 指定されたService識別子に選局する
     * @return {@link RadioCommon.Status}
     * @param serviceId [in] Service識別子
     * @param muteType  [in] ミュート種別({@link RadioCommon.MuteType})
     */
    @Override
    public @RadioCommon.Status int tune(
        @NonNull RadioManager.ServiceId serviceId,
        @RadioCommon.MuteType int muteType) {

            if(serviceId == null){
                CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNE_SERVICE, 0, 0);
                return RadioCommon.STATUS_BAD_VALUE;
            }

            CyclicLogTunerAdapter.tune(serviceId, muteType);

            ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
            return tune(selector, muteType);
    }

    /**
     * 選局(ProgramSelector)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-tune-4-V01#
     * <p>
     * 指定されたProgramSelectorに選局する<BR>
     * 互換および内部の選局用に使用
     * @return {@link RadioCommon.Status}
     * @param selector  [in] 放送局のIDセット
     * @param muteType  [in] ミュート種別({@link RadioCommon.MuteType})
     * @throws IllegalArgumentException if the provided selector is invalid
     * <p>
     * for framework use only
     */
    @Override
    public @RadioCommon.Status int tune(@NonNull ProgramSelector selector, @RadioCommon.MuteType int muteType) {

        if(RadioCommon.checkMuteType(muteType) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNE_SELECTOR, 0, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        try {
            @RadioCommon.Status int result = mTuner.tune(selector, muteType);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNE_SELECTOR, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNE_SELECTOR, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNE_SELECTOR, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * 割り込み選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-tuneInterruptAnnouncement-V01#
     * <p>
     * 指定されたService識別子に割り込み選局する<BR>
     * この選局ではV-CPUはラストの選局情報を保持しません
     * @return {@link RadioCommon.Status}
     * @param serviceId     [in] Service識別子
     * @param type          [in] {@link RadioAnnouncement.Type}
     */
    @Override
    public @RadioCommon.Status int tuneInterruptAnnouncement(@NonNull RadioManager.ServiceId serviceId, @RadioAnnouncement.Type int type) {

        if(serviceId == null){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNEINTERRUPTANNOUNCEMENT, 0, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        if(RadioAnnouncement.checkType(type) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNEINTERRUPTANNOUNCEMENT, 1, type);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerAdapter.tuneInterruptAnnouncement(serviceId, type);

        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        try {
            @RadioCommon.Status int result = mTuner.tuneInterruptAnnouncement(selector, type);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNEINTERRUPTANNOUNCEMENT, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNEINTERRUPTANNOUNCEMENT, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNEINTERRUPTANNOUNCEMENT, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * 選局キャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-cancel-V01#
     * <p>
     * scan()・step()・seek()による動作をキャンセルする<BR>
     * 互換および内部の選局用に使用<BR>
     * {@code CANCEL_TYPE_CANCEL} 処理開始前のStationにキャンセル<BR>
     * {@code CANCEL_TYPE_STOP} 現在のStationでキャンセル
     * @return {@link RadioCommon.Status}
     * @param cancelType [in] cancel種別({@link RadioManager.CancelType})
     * <p>
     * for framework use only
     */
    @Override
    public @RadioCommon.Status int cancel(@RadioManager.CancelType int cancelType) {

        if(RadioManager.checkCancelType(cancelType) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_CANCEL, 0, cancelType);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerAdapter.cancel(cancelType);

        try {
            @RadioCommon.Status int result = mTuner.cancel(cancelType);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_CANCEL, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_CANCEL, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_CANCEL, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * announcementキャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-cancelAnnouncement-V01#
     * <p>
     * 割り込み中のannouncementのキャンセルを行う<BR>
     * cancelAnnouncement()の呼び出しと実際のannouncementが完了するまでの間に競合状態が存在するため、<BR>
     * コールバックを適切に排他する必要がある
     * @return {@link RadioCommon.Status}
     * if the binder transaction to the native service fails,
     * @param serviceId     [in] Service識別子
     * @param type          [in] {@link RadioAnnouncement.Type}
     * @throws RuntimeException RemoteExceptionをcatchした場合
     */
    @Override
    public @RadioCommon.Status int cancelAnnouncement(RadioManager.ServiceId serviceId, @RadioAnnouncement.Type int type) {

        if(serviceId == null){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_CANCELANNOUNCEMENT, 0, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        if(RadioAnnouncement.checkType(type) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNEINTERRUPTANNOUNCEMENT, 1, type);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerAdapter.cancelAnnouncement(serviceId, type);

        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        try {
            @RadioCommon.Status int result = mTuner.cancelAnnouncement(selector, type);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_CANCELANNOUNCEMENT, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_CANCELANNOUNCEMENT, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_CANCELANNOUNCEMENT, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * カレント放送局情報取得<BR>
     * Get current station information.
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getProgramInformation-V01#
     * <p>
     * カレント放送局情報の取得を行う
     * @return {@link RadioCommon.Status}
     * @param info [out] カレント放送局情報
     * @deprecated Use {@link RadioTuner.Callback.onCurrentProgramInfoChanged} callback instead.
     */
    @Deprecated
    @Override
    public @RadioCommon.Status int getProgramInformation(RadioManager.ProgramInfo[] info) {

        if (info == null || info.length != 1) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_GETPROGRAMINFORMATION, 0, 0);
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "The argument must be an array of length 1");
            return RadioCommon.STATUS_BAD_VALUE;
        }

        RadioManager.ProgramInfo current = mCallback.getCurrentProgramInfo();
        if (current == null) {
            LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Didn't get program info yet");

            try {
                current = mTuner.getProgramInformation();
                CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERADAPTER_GETPROGRAMINFORMATION);
            } catch (IllegalStateException e) {
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETPROGRAMINFORMATION, 0);
                return RadioCommon.STATUS_INVALID_OPERATION;
            } catch (RemoteException e) {
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETPROGRAMINFORMATION, 1);
                return RadioCommon.STATUS_DEAD_OBJECT;
            }

            if(current == null) {
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETPROGRAMINFORMATION, 2);
                return RadioCommon.STATUS_INVALID_OPERATION;
            }
        }

        info[0] = current;
        return RadioCommon.STATUS_OK;
    }

    /**
     * カレント放送局のServiceLink元の取得<BR>
     * Acquisition of Station before ServiceLink Infomation
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getLinkProgramInformation-V01#
     * <p>
     * カレント放送局のServiceLink元の放送局情報を取得します。<BR>
     * Get the station information of ServiceLink original of the current station.<BR>
     * ServiceLinkを行っていない場合はカレント放送局の情報を返却します。<BR>
     * If ServiceLink has not been performed, information on the current station will be returned.
     * @return ServiceLink前の放送局情報<BR>The station before ServiceLink
     */
    @Override
    public @Nullable RadioManager.ProgramInfo getLinkProgramInformation() {

        CyclicLogTunerAdapter.getLinkProgramInformation();

        try {
            RadioManager.ProgramInfo info = mTuner.getLinkProgramInformation();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERADAPTER_GETLINKPROGRAMINFORMATION);
            return info;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETLINKPROGRAMINFORMATION, 0);
            return null;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETLINKPROGRAMINFORMATION, 1);
            return null;
        }
    }

    /**
     * カレント放送局の代替局一覧取得<BR>
     * Acquisition of alternative station list of current broadcasting station
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getLinkProgramList-V01#
     * <p>
     * カレント放送局の代替局一覧を取得します。<BR>
     * Acquisition of lists of alternative stations for the current station.<BR>
     * リストの数字が若いほどリンク優先度が高くなります。<BR>
     * The lower the number on the list, the higher the link priority.
     * @return alternative station list
     */
    @Override
    public @Nullable List<RadioManager.ProgramInfo> getLinkProgramList() {

        CyclicLogTunerAdapter.getLinkProgramList();

        try {
            List<RadioManager.ProgramInfo> list = mTuner.getLinkProgramList();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERADAPTER_GETLINKPROGRAMLIST);
            return list;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETLINKPROGRAMLIST, 0);
            return Collections.emptyList();
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETLINKPROGRAMLIST, 1);
            return Collections.emptyList();
        }
    }

    /**
     * StationLogo取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getStationLogoImage-V01#
     * <p>
     * 放送波より取得したStationLogoをストレージより取得する<BR>
     * 更新されたイメージIDは{@link RadioTuner.Callback.onCurrentProgramInfoChanged}で通知される<BR>
     * 取得したデータはアプリケーション側で画像情報をキャッシュすること<BR>
     * 取得した画像が有効でない場合(例えば放送波によって破棄が通知される等)はnullを返却します
     * @return 画像情報<BR>A Bitmap or null.
     * @param id   [in] 画像ID
     * @throws IllegalArgumentException idが0の場合
     */
    @Override
    public @Nullable Bitmap getStationLogoImage(int id) {

        if(id == RadioManager.STATIONLOGO_INVALID_IMAGE){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLOGOIMAGE, 0, id);
            throw new IllegalArgumentException("getStationLogoImage");
        }

        CyclicLogTunerAdapter.getStationLogoImage(id);

        try {
            Bitmap bitmap = mTuner.getStationLogoImage(id);
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLOGOIMAGE);
            return bitmap;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLOGOIMAGE, 0);
            return null;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLOGOIMAGE, 1);
            return null;
        } catch (UnsupportedOperationException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "not supported:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLOGOIMAGE, 2);
            return null;
        }
    }

    /**
     * AlbumArt取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getAlbumArtImage-V01#
     * <p>
     * 放送波より取得したAlbumArtを共有メモリより取得する<BR>
     * 更新されたイメージIDは{@link RadioTuner.Callback.onMetadataChanged}で通知される<BR>
     * 取得したデータはアプリケーション側で画像情報をキャッシュすること<BR>
     * 取得した画像が有効でない場合(例えば放送波によって破棄が通知される等)はnullを返却します
     * @return 画像情報<BR>A Bitmap or null.
     * @param id   [in] 画像ID
     * @throws IllegalArgumentException idが0の場合
     */
    @Override
    public @Nullable Bitmap getAlbumArtImage(int id) {

        if(id == RadioManager.ALBUMART_INVALID_IMAGE){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_GETALBUMARTIMAGE, 0, id);
            throw new IllegalArgumentException("getAlbumArtImage");
        }

        CyclicLogTunerAdapter.getAlbumArtImage(id);

        try {
            Bitmap bitmap = mTuner.getAlbumArtImage(id);
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERADAPTER_GETALBUMARTIMAGE);
            return bitmap;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETALBUMARTIMAGE, 0);
            return null;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETALBUMARTIMAGE, 1);
            return null;
        } catch (UnsupportedOperationException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "not supported:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETALBUMARTIMAGE, 2);
            return null;
        }
    }

    /**
     * StationListの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getStationList-V01#
     * <p>
     * 放送波より取得したStationのListをRadioDBより取得する<BR>
     * 受信できないCurrentStationはこのListには含まれません<BR>
     * 互換および内部のStationListの取得に使用します
     * @return List or null.
     * @param filters   [in] フィルタ条件
     * @param band      [in] Waveband種別({@link RadioStandard.Band})
     * @param sortMode  [in] ソート種別({@link RadioCommon.SortMode})
     * @param orderMode [in] オーダー種別({@link RadioCommon.SortOrder})
     * @throws IllegalArgumentException band, sortMode, orderModeが不正な値の場合
     * <p>
     * for framework use only
     */
    @Override
    public @Nullable List<RadioManager.ProgramInfo> getStationList(
        @Nullable List<StationList.Filter> filters,
        @RadioStandard.Band int band,
        @RadioCommon.SortMode int sortMode,
        @RadioCommon.SortOrder int orderMode) {

            if(RadioCommon.checkSortMode(sortMode) == false) {
                CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLIST_FILTER, 1, sortMode);
                throw new IllegalArgumentException("getStationList" + " : sortMode " + sortMode);
            }

            if(RadioCommon.checkSortOrder(orderMode) == false) {
                CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLIST_FILTER, 2, orderMode);
                throw new IllegalArgumentException("getStationList" + " : orderMode " + orderMode);
            }

            try {
                List<RadioManager.ProgramInfo> list = mTuner.getStationList(filters, band, sortMode, orderMode);
                CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLIST_FILTER);
                return list;
            } catch (RemoteException e) {
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLIST_FILTER, 0);
                return Collections.emptyList();
            }
    }


    /**
     * StationListの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getStationList-V01#
     * <p>
     * 放送波より取得したStationのListをRadioDBより取得する<BR>
     * 受信できないCurrentStationはこのListには含まれません
     * @return List or null.
     * @param band          [in] Waveband種別({@link RadioStandard.Band})
     * @param sortMode      [in] ソート種別({@link RadioCommon.SortMode})
     * @param orderMode     [in] オーダー種別({@link RadioCommon.SortOrder})
     * @param combine       [in] 代替局を結合するか？<BR>[in] combine alternative stations?
     */
    @Override
    public @Nullable List<RadioManager.ProgramInfo> getStationList(
        @RadioStandard.Band int band,
        @RadioCommon.SortMode int sortMode,
        @RadioCommon.SortOrder int orderMode,
        boolean combine) {

            CyclicLogTunerAdapter.getStationList(band, sortMode, orderMode, combine);

            // MFNフィルタ
            ArrayList<StationList.Filter>filters = new ArrayList<StationList.Filter>();
            long valueCombine = StationList.FILTER_VALUE_OFF;
            if(combine == true) {
                valueCombine = StationList.FILTER_VALUE_ON;
            }
            filters.add(
                new StationList.Filter(StationList.FILTER_TYPE_MFN, valueCombine)
            );

            try {
                return getStationList(filters, band, sortMode, orderMode);
            } catch (IllegalArgumentException e){
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLIST, 0);
                return Collections.emptyList();
            }
    }

    /**
     * StationListの取得(PTYCodeフィルタ)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getStationListOnFilterByPty-V01#
     * <p>
     * 放送波より取得したStationのListを該当のPTYCodeでフィルタリングしRadioDBより取得します<BR>
     * 受信できないCurrentStationはこのListには含まれません
     * @return List or null.
     * @param band          [in] Waveband種別({@link RadioStandard.Band})
     * @param ptyCode       [in] PtyCode({@link RadioStandard.RdsPty} or {@link RadioStandard.RbdsPty})
     * @param sortMode      [in] ソート種別({@link RadioCommon.SortMode})
     * @param orderMode     [in] オーダー種別({@link RadioCommon.SortOrder})
     * @param combine       [in] 代替局を結合するか？<BR>[in] combine alternative stations?
     */
    @Override
    public @Nullable List<RadioManager.ProgramInfo> getStationListOnFilterByPty(
        @RadioStandard.Band int band,
        int ptyCode,
        @RadioCommon.SortMode int sortMode,
        @RadioCommon.SortOrder int orderMode,
        boolean combine) {

            if(RadioStandard.checkRdsPty(ptyCode) == false){
                CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLISTONFILTERBYPTY, 2, ptyCode);
                throw new IllegalArgumentException("getStationList" + " : ptyCode " + ptyCode);
            }

            CyclicLogTunerAdapter.getStationListOnFilterByPty(band, ptyCode, sortMode, orderMode, combine);

            // PTYCodeフィルタ作成
            ArrayList<StationList.Filter>filters = new ArrayList<StationList.Filter>();
            filters.add(
                new StationList.Filter(StationList.FILTER_TYPE_PTYCODE, ptyCode)
            );

            // MFNフィルタ
            long valueCombine = StationList.FILTER_VALUE_OFF;
            if(combine == true) {
                valueCombine = StationList.FILTER_VALUE_ON;
            }
            filters.add(
                new StationList.Filter(StationList.FILTER_TYPE_MFN, valueCombine)
            );

            try {
                return getStationList(filters, band, sortMode, orderMode);
            } catch (IllegalArgumentException e){
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLISTONFILTERBYPTY, 0);
                return Collections.emptyList();
            }
    }

    /**
     * StationListの取得(Ensembleフィルタ)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getStationListOnFilterByEnsemble-V01#
     * <p>
     * 放送波より取得したStationのListを該当のEnsemble IdでフィルタリングしRadioDBより取得します<BR>
     * 受信できないCurrentStationはこのListには含まれません
     * @return List or null.
     * @param band          [in] Waveband種別({@link RadioStandard.Band})
     * @param ensembleId    [in] EnsembleId
     * @param sortMode      [in] ソート種別({@link RadioCommon.SortMode})
     * @param orderMode     [in] オーダー種別({@link RadioCommon.SortOrder})
     * @param combine       [in] 代替局を結合するか？<BR>[in] combine alternative stations?
     * @throws IllegalArgumentException band, sortMode, orderModeが不正な値の場合
     */
    @Override
    public @Nullable List<RadioManager.ProgramInfo> getStationListOnFilterByEnsemble(
        @RadioStandard.Band int band,
        int ensembleId,
        @RadioCommon.SortMode int sortMode,
        @RadioCommon.SortOrder int orderMode,
        boolean combine) {

            CyclicLogTunerAdapter.getStationListOnFilterByEnsemble(band, ensembleId, sortMode, orderMode, combine);

            // Ensembleフィルタ作成
            ArrayList<StationList.Filter>filters = new ArrayList<StationList.Filter>();
            filters.add(
                new StationList.Filter(StationList.FILTER_TYPE_ENSAMBLEID, ensembleId)
            );

            // MFNフィルタ
            long valueCombine = StationList.FILTER_VALUE_OFF;
            if(combine == true) {
                valueCombine = StationList.FILTER_VALUE_ON;
            }
            filters.add(
                new StationList.Filter(StationList.FILTER_TYPE_MFN, valueCombine)
            );

            try {
                return getStationList(filters, band, sortMode, orderMode);
            } catch (IllegalArgumentException e){
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLISTONFILTERBYENSEMBLE, 0);
                return Collections.emptyList();
            }
    }

    /**
     * Af設定の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getAf-V01#
     * @return Af設定({@link RadioStandard.AfType})
     * @throws RuntimeException RemoteExceptionをcatchした場合
     */
    @Override
    public @RadioStandard.AfType int getAf() {

        CyclicLogTunerAdapter.getAf();

        try {
            @RadioStandard.AfType int af = mTuner.getAf();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERADAPTER_GETAF);
            return af;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETAF, 0);
            return RadioStandard.AF_TYPE_OFF;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETAF, 1);
            return RadioStandard.AF_TYPE_OFF;
        }
    }

    /**
     * HD-Radio設定の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getHdRadio-V01#
     * @return HD-Radio設定({@link RadioStandard.HdRadioType})
     * @throws RuntimeException RemoteExceptionをcatchした場合
     */
    @Override
    public @RadioStandard.HdRadioType int getHdRadio() {

        CyclicLogTunerAdapter.getHdRadio();

        try {
            @RadioStandard.HdRadioType int hdRadio = mTuner.getHdRadio();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERADAPTER_GETHDRADIO);
            return hdRadio;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETHDRADIO, 0);
            return RadioStandard.HDRADIO_TYPE_OFF;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETHDRADIO, 1);
            return RadioStandard.HDRADIO_TYPE_OFF;
        } catch (UnsupportedOperationException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Not Supported:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETHDRADIO, 2);
            return RadioStandard.HDRADIO_TYPE_OFF;
        }
    }

    /**
     * ServiceLink設定の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getServiceLink-V01#
     * @return ServiceLink設定({@link RadioStandard.ServiceLinkType})
     * @throws RuntimeException RemoteExceptionをcatchした場合
     */
    @Override
    public @RadioStandard.ServiceLinkType int getServiceLink() {

        CyclicLogTunerAdapter.getServiceLink();

        try {
            @RadioStandard.ServiceLinkType int serviceLink = mTuner.getServiceLink();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSERVICELINK);
            return serviceLink;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSERVICELINK, 0);
            return RadioStandard.SERVICELINK_TYPE_OFF;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSERVICELINK, 1);
            return RadioStandard.SERVICELINK_TYPE_OFF;
        }
    }

    /**
     * 現在局のEpgListの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getCurrentEpgList-V01#
     * @return 現在局のEpgリスト<BR> Current epg list
     */
    @Override
    public RadioManager.EpgList getCurrentEpgList() {

        CyclicLogTunerAdapter.getCurrentEpgList();

        try{
            RadioManager.EpgList epgs = mTuner.getCurrentEpgList();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERADAPTER_GETCURRENTEPGLIST);
            return epgs;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETCURRENTEPGLIST, 0);
            return null;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETCURRENTEPGLIST, 1);
            return null;
        }
    }

    /**
     * Af設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-setAf-V01#
     * @return {@link RadioCommon.Status}
     * @param afMode [in] Af設定{@link RadioStandard.AfType}
     */
    @Override
    public @RadioCommon.Status int setAf(@RadioStandard.AfType int afMode) {

        if(RadioStandard.checkAfType(afMode) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_SETAF, 0, afMode);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerAdapter.setAf(afMode);

        try {
            @RadioCommon.Status int result = mTuner.setAf(afMode);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_SETAF, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETAF, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETAF, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * HD-Radio設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-setHdRadio-V01#
     * @return {@link RadioCommon.Status}
     * @param hdRadioMode [in] ({@link RadioStandard.HdRadioType})
     */
    @Override
    public @RadioCommon.Status int setHdRadio(@RadioStandard.HdRadioType int hdRadioMode) {

        if(RadioStandard.checkHdRadioType(hdRadioMode) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_SETHDRADIO, 0, hdRadioMode);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerAdapter.setHdRadio(hdRadioMode);

        try {
            @RadioCommon.Status int result = mTuner.setHdRadio(hdRadioMode);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_SETHDRADIO, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETHDRADIO, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETHDRADIO, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * ServiceLink設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-setServiceLink-V01#
     * @return {@link RadioCommon.Status}
     * @param serviceLinkMode [in] ServiceLink設定({@link RadioStandard.ServiceLinkType})
     */
    @Override
    public @RadioCommon.Status int setServiceLink(@RadioStandard.ServiceLinkType int serviceLinkMode) {

        if(RadioStandard.checkServiceLinkType(serviceLinkMode) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_SETSERVICELINK, 0, serviceLinkMode);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerAdapter.setServiceLink(serviceLinkMode);

        try {
            @RadioCommon.Status int result = mTuner.setServiceLink(serviceLinkMode);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_SETSERVICELINK, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETSERVICELINK, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETSERVICELINK, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * Variantcodingの取得<BR>
     * Get Variantcoding
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getVariantCoding-V01#
     * @return 取得したVariantcoding<BR>The value of the acquired variant coding
     * @deprecated Use {@link RadioManager.ModuleProperties.getVariantCoding} callback instead.
     */
    @Deprecated
    @Override
    public @NonNull RadioManager.VariantCoding getVariantCoding() {

        CyclicLogTunerAdapter.getVariantCoding();

        return new RadioManager.VariantCoding(mCodings.getAm(), mCodings.getFm(), mCodings.getDab());
    }

    /**
     * Bandの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-getBand-V01#
     * <p>
     * このAPIは原則使用しないこと
     * @return WaveBand種別({@link RadioStandard.Band})
     * @deprecated Use {@link RadioTuner.Callback.onCurrentProgramInfoChanged} callback instead.
     */
    @Deprecated
    @Override
    public @RadioStandard.Band int getBand() {

        CyclicLogTunerAdapter.getBand();

        RadioManager.ProgramInfo current = mCallback.getCurrentProgramInfo();
        if (current == null) {
            LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER,  "Didn't get program info yet");
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_GETBAND, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        }

        return current.getBand();
    }

    /**
     * Bandの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-setBand-V01#
     * <p>
     * {@link RadioStandard.BAND_OFF}を指定した場合はMuteされます<BR>
     * Radio以外のアプリケーションに切り替える場合に{@link RadioStandard.BAND_OFF}を指定下さい。
     * @return {@link RadioCommon.Status}
     * @param band  [in] WaveBand種別({@link RadioStandard.Band})
     */
    @Override
    public @RadioCommon.Status int setBand(@RadioStandard.Band int band) {

        CyclicLogTunerAdapter.setBand(band);

        try {
            @RadioCommon.Status int result = mTuner.setBand(band);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_SETBAND, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETBAND, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETBAND, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * MetaData Filter
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-setMetaDataFilter-V01#
     * <p>
     * 受信を有効にするメタデータのフィルタリング設定<BR>
     * 使用するメタデータは限られており、パフォーマンスのために表示に必要なメタデータのみを指定する<BR>
     * このInterfaceは{@link RadioTuner.Callback.onMetadataChanged}の通知に影響を与えます
     * @return {@link RadioCommon.Status}
     * @param keys  [in] フィルタリングを有効にするメタデータキー
     */
    @Override
    public @RadioCommon.Status int setMetaDataFilter(@Nullable List<String> keys) {

        CyclicLogTunerAdapter.setMetaDataFilter(keys);

        try {
            @RadioCommon.Status int result = mTuner.setMetaDataFilter(keys);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_SETMETADATAFILTER, result);
            return result;
        } catch (RemoteException ex) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Failed to userDataReset:" + ex);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETMETADATAFILTER, 0);
            return RadioCommon.STATUS_ERROR;
        }
    }

    /**
     * PhaseDiversity設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-setPhaseDiversity-V01#
     * @return {@link RadioCommon.Status}
     * @param phaseDiversityMode [in] PhaseDiversity設定({@link RadioCommon.PhaseDiversityType})
     */
    @Override
    public @RadioCommon.Status int setPhaseDiversity(@RadioCommon.PhaseDiversityType int phaseDiversityMode) {

        if(RadioCommon.checkPhaseDiversityType(phaseDiversityMode) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERADAPTER_SETPHASEDIVERSITY, 0, phaseDiversityMode);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerAdapter.setPhaseDiversity(phaseDiversityMode);

        try {
            @RadioCommon.Status int result = mTuner.setPhaseDiversity(phaseDiversityMode);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERADAPTER_SETPHASEDIVERSITY, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETPHASEDIVERSITY, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_SETPHASEDIVERSITY, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * アンテナ接続状態取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-isAntennaConnected-V01#
     * <p>
     * @return {@code true} アンテナ接続中
     * {@code false} アンテナ未接続
     * @deprecated Use {@link ITunerCallback.onAntennaStateChange} callback instead
     */
    @Deprecated
    @Override
    public boolean isAntennaConnected() {

        CyclicLogTunerAdapter.isAntennaConnected();

        return mCallback.isAntennaConnected();
    }

    /**
     * チューナー終了状態取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerAdapter-hasControl-V01#
     * <p>
     * クライアントが実際にチューナーを制御しているかどうかを示す<BR>
     * この値が有効な場合に各APIがコールできます
     * @return {@code true} 終了済み
     * {@code false} 稼働中
     */
    @Override
    public boolean hasControl() {

        CyclicLogTunerAdapter.hasControl();

        try {
            // don't rely on mIsClosed, as tuner might get closed internally
            return !mTuner.isClosed();
        } catch (RemoteException e) {
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERADAPTER_HASCONTROL, 0);
            return false;
        }
    }
}
