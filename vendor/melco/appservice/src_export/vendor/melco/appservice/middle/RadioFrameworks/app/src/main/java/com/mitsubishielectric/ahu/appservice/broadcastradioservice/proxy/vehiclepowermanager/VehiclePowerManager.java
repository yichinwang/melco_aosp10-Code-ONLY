/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.vehiclepowermanager;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * VehiclePowerManager
 * <p>
 * VehiclePowerManagerのWrapperクラス
 * <p>
 * for framework use only
 */
public class VehiclePowerManager {

    /**
     * VehiclePowerManager接続用コールバック
     */
    public interface IVehiclePowerCallback {

        /**
         * アプリの開始通知
         */
        void onAppStart();

        /**
         * アプリの再開始通知
         */
        void onAppRestart();

        /**
         * アプリの停止通知
         */
        void onAppStop();

        /**
         * アプリの再開通知
         */
        void onAppResume();
    }
    /**
     * Callback
     */
    private IVehiclePowerCallback mCallback = null;

    /** ServiceName */
    public static final String SERVICENAME = Const.VEHICLE_POWER_SERVICE;

    /** ClassName */
    public static final String CLASSNAME = "com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService";

    /**
     * VehiclePowerServiceManager
     */
    private VehiclePowerServiceManager mVehiclePowerManager = null;

    /**
     * Singleton
     */
    private static final VehiclePowerManager mManager = new VehiclePowerManager();

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-VehiclePowerManager-V01#
     */
    private void VehiclePowerManager() {
        // NOP
    }

    /**
     * IVehiclePowerServiceListenerの実装部
     */
    private IVehiclePowerServiceListener mVehiclePowerServiceListener = new
            IVehiclePowerServiceListener.Stub() {
        /**
         * アプリの開始通知
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-VehiclePowerManager-Stub-onAppStart-V01#
         */
        @Override
        public void onAppStart() {

            CyclicLog.onAppStart();

            // Callback通知
            if (mCallback != null) {
                mCallback.onAppStart();
            }
        }

        /**
         * アプリの再開始通知
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-VehiclePowerManager-Stub-onAppRestart-V01#
         */
        @Override
        public void onAppRestart() {

            CyclicLog.onAppRestart();

            // Callback通知
            if (mCallback != null) {
                mCallback.onAppRestart();
            }

        }

        /**
         * アプリの停止通知
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-VehiclePowerManager-Stub-onAppStop-V01#
         */
        @Override
        public void onAppStop() {

            CyclicLog.onAppStop();

            // Callback通知
            if (mCallback != null) {
                mCallback.onAppStop();
            }
        }

        /**
         * アプリの再開通知
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-VehiclePowerManager-Stub-onAppResume-V01#
         */
        @Override
        public void onAppResume() {

            CyclicLog.onAppResume();

            // Callback通知
            if (mCallback != null) {
                mCallback.onAppResume();
            }
        }
    };

    /**
     * Managerの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-setManager-V01#
     * @param manager   [in] VehiclePowerServiceManager
     */
    private void setManager(@NonNull VehiclePowerServiceManager manager) {
        CyclicLog.setManager();
        mVehiclePowerManager = manager;

    }

    /**
     * Instanceの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-getInstance-V01#
     * @param iBinder   [in] 拡張ServiceManagerのBinder
     * @return Instance / 失敗の場合はnull
     */
    public static @Nullable VehiclePowerManager getInstance(@NonNull IBinder iBinder) {
        if(iBinder == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_GETINSTANCE, 0, 0);
            return null;
        }

        CyclicLog.getInstance(iBinder);

        // VehiclePowerServiceManagerのinstance取得
        VehiclePowerServiceManager.setBinder(iBinder);
        VehiclePowerServiceManager manager = VehiclePowerServiceManager.getInstance();
        CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_GETINSTANCE);
        if(manager == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_GETINSTANCE, 0);
            return null;
        }

        // Managerを保持
        mManager.setManager(manager);

        return mManager;
    }

    /**
     * Managerへのsubscribe
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-subscribe-V01#
     * @return {@link RadioCommon.Status}
     * @param callback  [in] コールバック
     */
    public @RadioCommon.Status int subscribe(@NonNull IVehiclePowerCallback callback) {
        if(mVehiclePowerManager == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_SUBSCRIBE, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;

        }
        if(callback == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_SUBSCRIBE, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLog.subscribe();

        // Callbackを登録
        mCallback = callback;

        try {
            mVehiclePowerManager.subscribeApp(mVehiclePowerServiceListener, CLASSNAME);
            CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_SUBSCRIBE);
        } catch (RemoteException e) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_SUBSCRIBE, 1);
        }
        return RadioCommon.STATUS_OK;
    }

    /**
     * サービス開始完了通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-startComplete-V01#
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int startComplete() {
        if(mVehiclePowerManager == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_STARTCOMPLETE, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        }

        CyclicLog.startComplete();
        try {
            mVehiclePowerManager.startComplete(CLASSNAME);
            CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_STARTCOMPLETE);
        } catch (RemoteException e) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_STARTCOMPLETE, 1);
        }

        return RadioCommon.STATUS_OK;
    }

    /**
     * サービス終了完了通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-stopComplete-V01#
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int stopComplete() {
        if(mVehiclePowerManager == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_STOPCOMPLETE, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        }

        CyclicLog.stopComplete();
        try {
            mVehiclePowerManager.stopCompleteApp(CLASSNAME);
            CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_STOPCOMPLETE);
        } catch (RemoteException e) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_STOPCOMPLETE, 1);
        }

        return RadioCommon.STATUS_OK;
    }

    /**
     * サービス再開完了通知(Restart)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-restartComplete-V01#
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int restartComplete() {
        if(mVehiclePowerManager == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_RESTARTCOMPLETE, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        }

        CyclicLog.restartComplete();
        try {
            mVehiclePowerManager.restartCompleteApp(CLASSNAME);
            CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_RESTARTCOMPLETE);
        } catch (RemoteException e) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_RESTARTCOMPLETE, 1);
        }

        return RadioCommon.STATUS_OK;
    }

    /**
     * サービス再開完了通知(Resume)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-resumeComplete-V01#
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int resumeComplete() {
        if(mVehiclePowerManager == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_RESUMECOMPLETE, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        }

        CyclicLog.resumeComplete();
        try {
            mVehiclePowerManager.resumeCompleteApp(CLASSNAME);
            CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_RESUMECOMPLETE);
        } catch (RemoteException e) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_RESUMECOMPLETE, 1);
        }

        return RadioCommon.STATUS_OK;
    }

}