/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.hidlservicemanager;

import android.annotation.NonNull;
import android.os.RemoteException;

import android.hidl.manager.V1_0.IServiceManager;
import android.hidl.manager.V1_0.IServiceNotification;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * HidlServiceManager
 * <p>
 * android.hidl.manager.V1_0のWrapperクラス
 * <p>
 * for framework use only
 */
public class HidlServiceManager {

    /**
     * サービス通知用コールバック
     */
    public interface IServiceNotificationCallBack {
        /**
         * HALサービスの登録通知
         * @param fqName        [in] HALのモジュール名
         * @param serviceName   [in] サービス名
         * @param preexisting   [in] Serviceがすでに起動しているか？
         */
        void onRegistration(String fqName, String serviceName, boolean preexisting);
    }

    /**
     * Callback
     */
    private IServiceNotificationCallBack mCallback = null;

    /**
     * Singleton
     */
    private static final HidlServiceManager mManager = new HidlServiceManager();

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-HidlServiceManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-HidlServiceManager-HidlServiceManager-V01#
     */
    private void HidlServiceManager() {
        // NOP
    }

    /**
     * Instanceの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-HidlServiceManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-HidlServiceManager-getInstance-V01#
     * @return Instance
     */
    public static @NonNull HidlServiceManager getInstance() {
        CyclicLog.getInstance();
        return mManager;
    }

    /**
     * Managerへのsubscribe
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-HidlServiceManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-HidlServiceManager-subscribe-V01#
     * @return {@link RadioCommon.Status}
     * @param hwServiceName [in] サービス名
     * @param callback      [in] コールバック
     */
    public @RadioCommon.Status int subscribe(@NonNull String hwServiceName, @NonNull IServiceNotificationCallBack callback) {

        if(hwServiceName == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_HIDLSERVICEMANAGER_SUBSCRIBE, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }
        if(callback == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_HIDLSERVICEMANAGER_SUBSCRIBE, 2, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLog.subscribe(hwServiceName);

        // Callbackを登録
        mCallback = callback;

        // HIDLのServiceManagerからServiceの登録を受け取る
        try {

            IServiceManager hidlServiceManager = IServiceManager.getService();
            if (hidlServiceManager == null) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HIDLSERVICEMANAGER_SUBSCRIBE, 0);
                return RadioCommon.STATUS_ERROR;
            }

            hidlServiceManager.registerForNotifications(hwServiceName, "", mServiceNotificationImpl);

        } catch (RemoteException ex) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HIDLSERVICEMANAGER_SUBSCRIBE, 1);
            return RadioCommon.STATUS_ERROR;
        }

        CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_HIDLSERVICEMANAGER_SUBSCRIBE);

        return RadioCommon.STATUS_OK;
    }

    /**
     * IServiceNotification実装部
     */
    private IServiceNotification.Stub mServiceNotificationImpl = new IServiceNotification.Stub() {

        /**
         * HALサービスの登録通知
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-HidlServiceManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-HidlServiceManager-Stub-onRegistration-V01#
         * @param fqName        [in] HALのモジュール名
         * @param serviceName   [in] サービス名
         * @param preexisting   [in] Serviceがすでに起動しているか？
         */
        @Override
        public void onRegistration(String fqName, String serviceName, boolean preexisting) {

            CyclicLog.onRegistration(fqName, serviceName, preexisting);

            // Callback通知
            if (mCallback != null) {
                mCallback.onRegistration(fqName, serviceName, preexisting);
            }
        }
    };
}