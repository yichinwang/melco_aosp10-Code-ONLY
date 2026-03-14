/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.extendedservicemanager;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.IBinder;
import android.content.Intent;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.ComponentName;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * ExtendedServiceManager
 * <p>
 * ExtendedServiceManagerのWrapperクラス<BR>
 * このClassで取得したIBinderを使用するAPIをコールする場合は排他すること
 * <p>
 * for framework use only
 */
public class ExtendedServiceManager {

    /**
     * サービス接続用コールバック
     */
    public interface IServiceConnectionCallBack {
        /**
         * サービス接続通知
         * <p>
         * これ以降サービスのIBinder取得が可能になります
         */
        void onServiceConnected();

        /**
         * サービスの切断通知
         * <p>
         * これ以降サービスのIBinder取得が不可能になります
         */
        void onServiceDisconnected();
    }

    /**
     * Callback
     */
    private IServiceConnectionCallBack mCallback = null;

    /**
     * ExtSrvManager
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Singleton
     */
    private static final ExtendedServiceManager mManager = new ExtendedServiceManager();

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-ExtendedServiceManager-V01#
     */
    private void ExtendedServiceManager() {
        // NOP
    }

    /**
     * Instanceの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-getInstance-V01#
     * @return Instance
     */
    public static ExtendedServiceManager getInstance() {
        CyclicLog.getInstance();
        return mManager;
    }

    /**
     * サービスのバインド
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-bindService-V01#
     * @param context   [in] context
     * @param callback  [in] 通知先のCallback
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int bindService(@NonNull Context context, @NonNull IServiceConnectionCallBack callback) {
        if(context == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_BINDSERVICE, 0, 0);
            return RadioCommon.STATUS_BAD_VALUE;

        }
        if(callback == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_BINDSERVICE, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;

        }

        CyclicLog.bindService(context, callback);

        // Callbackを登録
        mCallback = callback;

        // 拡張ServiceをBind
        Intent intent = new Intent(Const.ESM_PACKAGE);
        intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        context.bindService(intent, mServiceConnection, Context.BIND_AUTO_CREATE);
        CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_BINDSERVICE);

        return RadioCommon.STATUS_OK;

    }

    /**
     * サービスのアンバインド
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-unbindService-V01#
     * @param context   [in] context
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int unbindService(@NonNull Context context) {
        if(context == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_UNBINDSERVICE, 0, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLog.unbindService(context);

        // 拡張ServiceのBindを解除
        context.unbindService(mServiceConnection);
        CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_UNBINDSERVICE);

        return RadioCommon.STATUS_OK;
    }

    /**
     * サービスコネクション
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * サービス接続
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ExtendedServiceManager-ServiceConnection-onServiceConnected-V01#
         * @param name      [in] Service名
         * @param service   [in] ServiceのBinder
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {

            CyclicLog.onServiceConnected(name, service);

            // 拡張ServiceManagerを保存
            ExtSrvManager.setBinder(service);
            mExtSrvManager = ExtSrvManager.getInstance();
            CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_ONSERVICECONNECTED);
            if(mExtSrvManager != null) {

                // Callback通知
                if (mCallback != null) {
                    mCallback.onServiceConnected();
                }
            } else {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_ONSERVICECONNECTED, 0);
            }
        }

        /**
         * サービス接続の切断
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ExtendedServiceManager-ServiceConnection-onServiceDisconnected-V01#
         * @param name      [in] Service名
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {

            CyclicLog.onServiceDisconnected(name);

            // Callback通知
            if (mCallback != null) {
                mCallback.onServiceDisconnected();
            }

            // 拡張ServiceManagerを破棄
            mExtSrvManager = null;
        }
    };

    /**
     * サービスのIBinder取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-getService-V01#
     * @param serviceName   [in] サービス名
     * @return IBinder / 失敗の場合はnull
     */
    public @Nullable IBinder getService(@NonNull String serviceName) {
        if(serviceName == null) {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_GETSERVICE, 0, 0);
            return null;
        }

        if(mExtSrvManager == null){
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_GETSERVICE, 1);
            return null;
        }

        CyclicLog.getService(serviceName);

        // Binderを返却
        return mExtSrvManager.getService(serviceName);
    }
}