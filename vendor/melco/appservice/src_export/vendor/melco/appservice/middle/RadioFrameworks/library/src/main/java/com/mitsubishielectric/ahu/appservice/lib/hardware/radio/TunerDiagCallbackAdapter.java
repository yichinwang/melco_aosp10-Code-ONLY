/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.Handler;
import android.os.Looper;
import java.util.List;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * TunerDiagCallbackAdapterクラス
 * <p>
 * 受け取った通知を{@link RadioTunerDiag.Callback}へ転送する
 */
class TunerDiagCallbackAdapter extends ITunerDiagCallback.Stub {
    /**
     * Exclusive object
     */
    private final Object mLock = new Object();

    /**
     * Instance By Callback
     */
    @NonNull private final RadioTunerDiag.Callback mCallback;

    /**
     * Instance By Handler
     */
    @NonNull private final Handler mHandler;

    /**
     * チューナー終了状態
     */
    private boolean mIsClosed = false;

    /**
     * コンストラクタ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallbackAdapter-TunerDiagCallbackAdapter-V01#
     * @param callback  [in] Instance By Callback
     * @param handler   [in] Instance By Handler
     * @throws none
     */
    TunerDiagCallbackAdapter(@NonNull RadioTunerDiag.Callback callback, @Nullable Handler handler) {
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
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallbackAdapter-close-V01#
     * <p>
     * for framework use only
     * @throws none
     */
    public void close() {

        CyclicLogTunerDiagCallbackAdapter.close();

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }

            mIsClosed = true;
        }
    }

    /**
     * カレント放送局情報更新通知<BR>
     * Called when program info for the current program has changed.
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallbackAdapter-onCurrentProgramInfoChanged-V01#
     * <p>
     * 選局や代替周波数への切り替えなどによってCurrentStationが切り替わるときに通知されます。
     * @param info  [in] カレント放送局情報
     * @throws none
     */
    @Override
    public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo info) {
        if (info == null) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "ProgramInfo must not be null");
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_ONCURRENTPROGRAMINFOCHANGED, 0);
            return;
        }

        CyclicLogTunerDiagCallbackAdapter.onCurrentProgramInfoChanged(info);

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> {
            mCallback.onCurrentProgramInfoChanged(info);
        });
    }

    /**
     * TunerのStatus変更通知<BR>
     * Called when the state of the tuner changes.
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallbackAdapter-onTunerStateChanged-V01#
     * <p>
     * SeekやScan等をHALに要求した際や完了した際などTunerの状態が更新されるたびに通知されます
     * @param tunerStatus   [in] TunerのStatus({@link RadioManager.TunerStatus})
     */
    @Override
    public void onTunerStateChanged(@RadioManager.TunerStatus int tunerStatus) {

        CyclicLogTunerDiagCallbackAdapter.onTunerStateChanged(tunerStatus);

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onTunerStateChanged(tunerStatus));
    }

    /**
     * TunerUseStatusの変更通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallbackAdapter-onTunerUseStateChanged-V01#
     * <p>
     * Tunerのステータスに変化があった場合に通知されます。<BR>
     * このI/Fはハードウェア調整のツールで使用されます。
     * @param tuners Tunerの使用状態
     */
    @Override
    public void onTunerUseStateChanged(List<RadioManager.TunerUseStatus> tuners) {

        if (tuners == null) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "TunerUseStatus must not be null");
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_ONTUNERUSESTATECHANGED, 0);
            return;
        }

        CyclicLogTunerDiagCallbackAdapter.onTunerUseStateChanged(tuners);

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onTunerUseStateChanged(tuners));
    }

    /**
     * Vendorの状態変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallbackAdapter-onVendorStatusChanged-V01#
     * <p>
     * Vendor情報に変化があった場合に通知されます。<BR>
     * このI/Fはハードウェア調整のツールで使用されます。
     * @param type      [in] Vendor Status type
     * @param params    [in] Parameter
     */
    @Override
    public void onVendorStatusChanged(int type, List<String> params){

        if (params == null) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "VendrStatus must not be null");
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_ONVENDORSTATUSCHANGED, 0);
            return;
        }

        CyclicLogTunerDiagCallbackAdapter.onVendorStatusChanged(type, params);

        synchronized (mLock) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "Tuner is already closed");
                return;
            }
        }

        mHandler.post(() -> mCallback.onVendorStatusChanged(type, params));
    }
}