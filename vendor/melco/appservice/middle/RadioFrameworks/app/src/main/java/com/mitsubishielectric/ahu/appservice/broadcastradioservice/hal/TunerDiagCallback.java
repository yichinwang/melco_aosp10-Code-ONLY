/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import android.annotation.NonNull;
import android.os.RemoteException;

import java.util.Objects;
import java.util.List;
import java.util.ArrayList;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.*;

/**
 * ITunerDiagCallback(HIDL)の実装部
 * <p>
 * このファイルはHIDLのITunerDiagCallbackの通知の受信する<BR>
 * AIDLのITunerDiagCallbackではないので注意
 */
class TunerDiagCallback extends IMelcoTunerDiagCallback.Stub {
    /**
     * Callback Client
     */
    private final com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiagCallback mClientCb;

    /**
     * RemoteException Interface
     */
    interface RunnableThrowingRemoteException {
        void run() throws RemoteException;
    }

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallback-TunerDiagCallback-V01#
     * @param clientCallback    [in] Callback Client
     */
    TunerDiagCallback(@NonNull com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiagCallback clientCallback) {
        mClientCb = Objects.requireNonNull(clientCallback);
    }

    /**
     * Dispatch
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallback-dispatch-V01#
     * @param func  [in] Dispatch for Method
     */
    static void dispatch(RunnableThrowingRemoteException func) {
        try {
            func.run();
        } catch (RemoteException ex) {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG_CALLBACK,  "callback call failed:" + ex);
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAGCALLBACK_DISPATCH, 0);
        }
    }

    /**
     * カレント放送局情報更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallback-onCurrentProgramInfoChangedForDiag-V01#
     * <p>
     * 選局や代替周波数への切り替えなどによってCurrentStationが切り替わるときに通知されます。
     * @param info  [in] カレント放送局情報
     */
    @Override
    public void onCurrentProgramInfoChangedForDiag(t_MeProgramInfo info) {
        RadioManager.ProgramInfo fwInfo = Convert.programInfoFromHal(info);

        CyclicLogTunerDiagCallback.onCurrentProgramInfoChangedForDiag(fwInfo);

        dispatch(() -> mClientCb.onCurrentProgramInfoChanged(fwInfo));
    }

    /**
     * Tunerの状態変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallback-onTunerStateChangedForDiag-V01#
     * <p>
     * RadioHALの状態の変化を通知する
     * @param state [in] Tunerの状態
     */
    @Override
    public void onTunerStateChangedForDiag(byte state) {
        CyclicLogTunerDiagCallback.onTunerStateChangedForDiag(state);

        dispatch(() -> mClientCb.onTunerStateChanged(Convert.tunerStatusFromHal((int)state)));
    }

    /**
     * TunerUseStatusの変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallback-onTunerUseStateChangedForDiag-V01#
     * <p>
     * Tunerの状態の変化を通知する
     * @param useTunerStatus    [in] TunerUseStatus
     */
    @Override
    public void onTunerUseStateChangedForDiag(ArrayList<t_MeTunerUseStatus> useTunerStatus) {

        List<RadioManager.TunerUseStatus> tunerUseStatus =  Convert.aryTunerUseStatusFromHal(useTunerStatus);

        CyclicLogTunerDiagCallback.onTunerUseStateChangedForDiag(tunerUseStatus);

        dispatch(() -> mClientCb.onTunerUseStateChanged(tunerUseStatus));
    }

    /**
     * Vendorの状態変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagCallback-onVendorStatusChangedForDiag-V01#
     * <p>
     * Vendor情報に変化があった場合に通知されます。<BR>
     * このI/Fはハードウェア調整のツールで使用されます。
     * @param type          [in] Vendor Status type
     * @param vendorStatus  [in] Parameter
     */
    @Override
    public void onVendorStatusChangedForDiag(int type, ArrayList<String> vendorStatus) {

        List<String> params =  Convert.aryVendorStatusFromHal(vendorStatus);

        CyclicLogTunerDiagCallback.onVendorStatusChangedForDiag(type, params);

        dispatch(() -> mClientCb.onVendorStatusChanged(type, params));
    }
}