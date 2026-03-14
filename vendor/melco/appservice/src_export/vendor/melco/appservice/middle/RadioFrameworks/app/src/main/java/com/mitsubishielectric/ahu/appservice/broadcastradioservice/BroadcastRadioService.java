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
package com.mitsubishielectric.ahu.appservice.broadcastradioservice;

import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.RemoteException;

import java.util.ArrayList;
import java.util.List;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.logdog.*;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.extendedservicemanager.*;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.vehiclepowermanager.*;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.hidlservicemanager.*;

/**
 * BroadcastRadioService
 * <p>
 * BroadcastRadioServiceのService実装部
 */
public class BroadcastRadioService extends Service implements
    ExtendedServiceManager.IServiceConnectionCallBack,
    VehiclePowerManager.IVehiclePowerCallback,
    HidlServiceManager.IServiceNotificationCallBack {

    /** Default */
    private static final int MODULE_ID_NOTUSED      = -1;
    /** Melco Hal */
    private static final int MODULE_ID_MELCOHAL     = 0;

    private final ServiceImpl mServiceImpl = new ServiceImpl();

    /**
     * BroadcastRadioService(Melco用)
     */
    private final com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService mMelcoHal =
            new com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService();

    private final Object mLock = new Object();
    private ArrayList<RadioManager.ModuleProperties> mModules = null;
    /**
     * Module Id
     * <p>
     * 複数モジュールは考慮しない
     */
    private int mModuleId = MODULE_ID_NOTUSED;

    /** ExtendedServiceManager */
    private ExtendedServiceManager mExtendedServiceManager = null;

    /** VehiclePowerManager */
    private VehiclePowerManager mVehiclePowerManager = null;

    /** LogDogManager */
    private LogDogManager mLogDogManager = null;

    /** HidlServiceManager */
    private HidlServiceManager mHidlServiceManager = null;

    /**
     * onCreate
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-onCreate-V01#
     */
    @Override
    public void onCreate() {
        CyclicLogCommon.initializeService();

        mLogDogManager = LogDogManager.getInstance();
        mLogDogManager.initialize();
        mLogDogManager.onCreate();

        super.onCreate();

        // ExtendedServiceManagerのinstance取得
        mExtendedServiceManager = ExtendedServiceManager.getInstance();
        if(mExtendedServiceManager != null) {

            // サービスのバインド
            mExtendedServiceManager.bindService(getApplicationContext(), this);
        }
    }

    /**
     * onBind
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-onBind-V01#
     * @param intent    [in] intent
     */
    @Override
    public IBinder onBind(Intent intent) {
        if(mLogDogManager != null)
        {
            mLogDogManager.onBind(intent);
        }
        return (IBinder)mServiceImpl;
    }

    /**
     * onStartCommand
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-onStartCommand-V01#
     * @param intent    [in] intent
     * @param flags     [in] flags
     * @param startId   [in] startId
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if(mLogDogManager != null)
        {
            mLogDogManager.onStartCommand(intent, flags, startId);
        }

        // ServiceがLow Memory Killer等によってKillされた場合、NULLが通知されるため専用ワーニングログを通知
        if(intent == null) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_RESTART, 0);
        }
        return Service.START_STICKY;
    }

    /**
     * onDestroy
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-onDestroy-V01#
     */
    @Override
    public void onDestroy() {
        if(mLogDogManager != null)
        {
            mLogDogManager.onDestroy();
        }
        CyclicLogCommon.terminateService();
        CyclicLogCommon.terminateManager();
        super.onDestroy();
    }

    /**
     * サービス接続通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-onServiceConnected-V01#
     * <p>
     * これ以降拡張サービスManagerからのIBinder取得が可能になります
     */
    @Override
    public void onServiceConnected() {
        if(mLogDogManager != null)
        {
            mLogDogManager.onServiceConnected();
        }

        // VehiclePowerManagerのinstance取得
        if(mExtendedServiceManager != null) {
            IBinder iBinder = mExtendedServiceManager.getService(VehiclePowerManager.SERVICENAME);

            if(iBinder == null) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "failed getService:" + VehiclePowerManager.SERVICENAME);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONSERVICECONNECTED, 0);
                return;
            }

            mVehiclePowerManager = VehiclePowerManager.getInstance(iBinder);
        } else {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONSERVICECONNECTED, 1);
            return;
        }

        // 起動完了通知とManagerへsubscribeを行う
        if(mVehiclePowerManager != null) {

            // 起動完了を通知
            @RadioCommon.Status int result = mVehiclePowerManager.startComplete();
            if(result != RadioCommon.STATUS_OK) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Failed to startComplete");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONSERVICECONNECTED, 2);
            }

            // Managerへのsubscribe
            result = mVehiclePowerManager.subscribe(this);
            if(result != RadioCommon.STATUS_OK) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Failed to VehiclePowerManager.subscribe");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONSERVICECONNECTED, 3);
            }

        } else {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "mVehiclePowerManager is null");
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONSERVICECONNECTED, 4);
        }

        // サービスのアンバインド
        @RadioCommon.Status int result = mExtendedServiceManager.unbindService(getApplicationContext());
        if(result != RadioCommon.STATUS_OK) {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Failed to unbindService");
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONSERVICECONNECTED, 5);
        }

        // HidlServiceManagerへsubscribe
        mHidlServiceManager = HidlServiceManager.getInstance();
        if(mHidlServiceManager != null) {

            result = mHidlServiceManager.subscribe(mMelcoHal.getkInterfaceName(), this);
            if(result != RadioCommon.STATUS_OK) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Failed to HidlServiceManager.subscribe");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONSERVICECONNECTED, 6);
            }
        }
    }

    /**
     * サービスの切断通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-onServiceDisconnected-V01#
     */
    @Override
    public void onServiceDisconnected() {
        if(mLogDogManager != null)
        {
            mLogDogManager.onServiceDisconnected();
        }

        //サービスの切断通知が行われたら、ワーニングログを通知
        CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONSERVICEDISCONNECTED, 0);
    }

    /**
     * アプリの開始通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-onAppStart-V01#
     */
    @Override
    public void onAppStart() {
        // NOP
    }

    /**
     * アプリの再開始通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-onAppRestart-V01#
     */
    @Override
    public void onAppRestart() {

        if(mVehiclePowerManager != null) {
            @RadioCommon.Status int result = mVehiclePowerManager.restartComplete();
            if(result != RadioCommon.STATUS_OK) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Failed to onAppRestart");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONAPPRESTART, 0);
            }
        } else {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "mVehiclePowerManager is null");
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONAPPRESTART, 1);
        }
    }

    /**
     * アプリの停止通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-onAppStop-V01#
     */
    @Override
    public void onAppStop() {

        if(mVehiclePowerManager != null) {
            @RadioCommon.Status int result = mVehiclePowerManager.stopComplete();
            if(result != RadioCommon.STATUS_OK) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Failed to onAppStop");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONAPPSTOP, 0);
            }
        } else {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "mVehiclePowerManager is null");
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONAPPSTOP, 1);
        }
    }

    /**
     * アプリの再開通知通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-onAppResume-V01#
     */
    @Override
    public void onAppResume() {

        if(mVehiclePowerManager != null) {
            @RadioCommon.Status int result = mVehiclePowerManager.resumeComplete();
            if(result != RadioCommon.STATUS_OK) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Failed to onAppResume");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONAPPRESUME, 0);
            }
        } else {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "mVehiclePowerManager is null");
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ONAPPRESUME, 1);
        }
    }

    /**
     * HALサービスの登録通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-onRegistration-V01#
     * @param fqName        [in] HALのモジュール名
     * @param serviceName   [in] サービス名
     * @param preexisting   [in] Serviceがすでに起動しているか？
     */
    @Override
    public void onRegistration(String fqName, String serviceName, boolean preexisting) {

        // Serviceが再起動した場合はpreexistingがfalseで通知される
        if(preexisting == false) {

            // 現在Sessionが開かれている場合は再開を通知する
            mMelcoHal.sendErrorStatus(mModuleId, RadioTuner.ERROR_HARDWARE_RESTART);
        }
    }

    /**
     * モジュールの再読み込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-relaodRadioTunerModules-V01#
     */
    private void relaodRadioTunerModules() {

        // 拡張FWでは複数のHALを許可しない
        if(mModules == null){
            mModules = new ArrayList<>();
        } else {
            mModules.clear();
        }

        // MelcoHALのみ許可
        mModuleId = MODULE_ID_MELCOHAL;
        mModules.addAll(mMelcoHal.loadRadioTunerModules(mModuleId));
    }

    /**
     * モジュールのチェック
     * <p>
     * モジュールが読み込まれていない場合は読み込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-BroadcastRadioService-checkLoadedRadioTunerModules-V01#
     */
    private void checkLoadedRadioTunerModules() {

        // 拡張FWでは複数のHALを許可しない
        if(mModules == null){
            mModules = new ArrayList<>();

            // MelcoHALのみ許可
            mModuleId = MODULE_ID_MELCOHAL;
            mModules.addAll(mMelcoHal.loadRadioTunerModules(mModuleId));
        }
    }

    /**
     * IRadioServiceの実装部
     */
    private class ServiceImpl extends IRadioService.Stub {
        /**
         * Permission権限チェック
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-BroadcastRadioService-enforcePolicyAccess-V01#
         * @throws SecurityException Permission権限がない場合
         */
        private void enforcePolicyAccess() {
            if (PackageManager.PERMISSION_GRANTED != checkCallingOrSelfPermission(
                    RadioManager.PERMISSION)) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_ENFORCEPOLICYACCESS, 0);
                throw new SecurityException("permission not granted");
            }
        }

        /**
         * モジュールプロパティの取得
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-BroadcastRadioService-getProperties-V01#
         * @return モジュールプロパティ
         */
        @Override
        public RadioManager.ModuleProperties getProperties() {

            enforcePolicyAccess();

            synchronized (mLock) {

                checkLoadedRadioTunerModules();

                return mModules.get(mModuleId);
            }
        }

        /**
         * ITunerのSessionをオープン
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-BroadcastRadioService-openSession-V01#
         * @return Instance Of {@link ITuner}
         * @param callback  [in] Instance Of {@link ITunerCallback}
         * @throws SecurityException Radio以外からコール
         * @throws UnsupportedOperationException 対象のModuleが未サポート ※通常あり得ないケース
         * @throws IllegalArgumentException callbackがNULL
         */
        @Override
        public ITuner openSession(ITunerCallback callback) throws RemoteException {

            enforcePolicyAccess();

            if (callback == null) {
                CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_OPENSESSION, 1, 0);
                throw new IllegalArgumentException("Callback must not be empty");
            }

            synchronized (mLock) {

                try {
                    // モジュールの再読み込み
                    relaodRadioTunerModules();

                    if (mMelcoHal.hasRadioTunerModule(mModuleId)) {
                        return mMelcoHal.openSession(mModuleId, callback);
                    } else {
                        CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_OPENSESSION, 1);
                        throw new UnsupportedOperationException("Unsupported Target ModuleId");
                    }
                } catch (RemoteException ex) {
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_OPENSESSION, 2);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Failed to openSession:" + ex);
                    return null;
                } catch (IllegalArgumentException ex){
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_OPENSESSION, 3);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Invalid module ID" + ex);
                    return null;
                }
            }
        }

        /**
         * ITunerDiagのSessionをオープン
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-BroadcastRadioService-openDiagSession-V01#
         * @return Instance Of {@link TunerDiag}
         * @param callback  [in] Instance Of {@link ITunerDiagCallback}
         * @throws SecurityException Radio以外からコール
         * @throws UnsupportedOperationException 対象のModuleが未サポート ※通常あり得ないケース
         * @throws IllegalArgumentException callbackがNULL
         */
        @Override
        public ITunerDiag openDiagSession(ITunerDiagCallback callback) throws RemoteException {

            enforcePolicyAccess();

            if (callback == null) {
                CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_OPENDIAGSESSION, 1, 0);
                throw new IllegalArgumentException("Callback must not be empty");
            }

            synchronized (mLock) {

                checkLoadedRadioTunerModules();

                try {
                    if (mMelcoHal.hasRadioTunerModule(mModuleId)) {
                        return mMelcoHal.openDiagSession(mModuleId, callback);
                    } else {
                        CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_OPENDIAGSESSION, 1);
                        throw new UnsupportedOperationException("Unsupported Target ModuleId");
                    }
                } catch (RemoteException ex) {
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_OPENDIAGSESSION, 2);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Failed to openDiagSession:" + ex);
                    return null;
                } catch (IllegalArgumentException ex) {
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_OPENDIAGSESSION, 3);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Invalid module ID:" + ex);
                    return null;
                }
            }
        }

        /**
         * factoryReset
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-BroadcastRadioService-factoryReset-V01#
         * @return {@link RadioCommon.Status}
         * @param factoryResetType [in] {@link RadioManager.ResetType}
         * @throws SecurityException Radio以外からコール
         */
        @Override
        public int factoryReset(@RadioManager.ResetType int factoryResetType) {

            enforcePolicyAccess();

            synchronized (mLock) {

                checkLoadedRadioTunerModules();

                try {
                    if (mMelcoHal.hasRadioTunerModule(mModuleId)) {
                        return mMelcoHal.factoryReset(mModuleId, factoryResetType);
                    } else {
                        CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_FACTORYRESET, 0);
                        LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "UnSupported Module Id:" + mModuleId);
                        return RadioCommon.STATUS_UNSUPPORTED;
                    }
                } catch (IllegalArgumentException ex){
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_FACTORYRESET, 1);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Invalid module ID:" + ex);
                    return RadioCommon.STATUS_ERROR;
                }
            }
        }

        /**
         * 割り込みlistenerの設定
         * <p>
         * 新しく設定をコールする場合、既存の設定が上書きされるので注意
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-BroadcastRadioService-setAnnouncementListener-V01#
         * @return IRadioCloseHandle
         * @param enabledTypes  [in] 有効にする割り込み種別({@link Announcement.Type})
         * @param listener      [in] {@link IRadioAnnouncementListener}
         * @throws IllegalArgumentException enabledTypesがNULL
         */
        @Override
        public IRadioCloseHandle setAnnouncementListener(int[] enabledTypes, IRadioAnnouncementListener listener) {

            enforcePolicyAccess();
            if (enabledTypes == null) {
                CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_SETANNOUNCEMENTLISTENER, 1, 0);
                throw new IllegalArgumentException("enabledTypes is null");
            }
            if (listener == null) {
                CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_SETANNOUNCEMENTLISTENER, 2, 0);
                throw new IllegalArgumentException("listener is null");
            }

            synchronized (mLock) {

                checkLoadedRadioTunerModules();

                try {
                    if (mMelcoHal.hasRadioTunerModule(mModuleId)) {
                        return mMelcoHal.setAnnouncementListener(mModuleId, enabledTypes, listener);
                    } else {
                        CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_SETANNOUNCEMENTLISTENER, 3);
                        LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "UnSupported Module Id:" + mModuleId);
                        return null;
                    }
                } catch (IllegalArgumentException ex){
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_SETANNOUNCEMENTLISTENER, 4);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Invalid module ID:" + ex);
                    return null;
                }
            }
        }

        /**
         * Announcement種別の取得
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-BroadcastRadioService-getAnnouncementType-V01#
         * @return AnnouncementType
         */
        @Override
        public int[] getAnnouncementType() {

            enforcePolicyAccess();

            synchronized(mLock){

                checkLoadedRadioTunerModules();

                try {
                    if (mMelcoHal.hasRadioTunerModule(mModuleId)){
                        return mMelcoHal.getAnnouncementType(mModuleId);
                    } else {
                        CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_GETANNOUNCEMENTTYPE, 0);
                        LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "UnSupported Module Id:" + mModuleId);
                        return new int[0];
                    }
                } catch (IllegalArgumentException ex) {
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_GETANNOUNCEMENTTYPE, 1);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Invalid module ID:" + ex);
                    return new int[0];
                }
            }
        }

        /**
         * サポートするBand種別の設定
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-BroadcastRadioService-setBroadcastProperties-V01#
         * @return {@link RadioCommon.Status}
         * @param enabledBandTypes  [in] Band種別
         */
        @Override
        public int setBroadcastProperties(int[] enabledBandTypes) {

            enforcePolicyAccess();

            if (enabledBandTypes == null) {
                CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_SETBROADCASTPROPERTIES, 1, 0);
                return RadioCommon.STATUS_BAD_VALUE;
            }

            synchronized (mLock) {

                checkLoadedRadioTunerModules();

                try {
                    if (mMelcoHal.hasRadioTunerModule(mModuleId)){
                        return mMelcoHal.setBroadcastProperties(mModuleId, enabledBandTypes);
                    } else {
                        CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_SETBROADCASTPROPERTIES, 1);
                        LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "UnSupported Module Id:" + mModuleId);
                        return RadioCommon.STATUS_UNSUPPORTED;
                    }
                } catch (IllegalArgumentException ex) {
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_SETBROADCASTPROPERTIES, 2);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Invalid module ID:" + ex);
                    return RadioCommon.STATUS_ERROR;
                }
            }
        }

        /**
         * サポートするTuner種別の設定
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-BroadcastRadioService-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-BroadcastRadioService-setTunerProperties-V01#
         * @return {@link RadioCommon.Status}
         * @param enabledTunerTypes [in] Tuner種別
         */
        @Override
        public int setTunerProperties(List<RadioManager.TunerProperties> enabledTunerTypes) {

            enforcePolicyAccess();

            if (enabledTunerTypes == null) {
                CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_SETTUNERPROPERTIES, 0, 0);
                return RadioCommon.STATUS_BAD_VALUE;
            }

            synchronized (mLock) {

                checkLoadedRadioTunerModules();

                try {
                    if (mMelcoHal.hasRadioTunerModule(mModuleId)){
                        return mMelcoHal.setTunerProperties(mModuleId, enabledTunerTypes);
                    } else {
                        CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_SETTUNERPROPERTIES, 1);
                        LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "UnSupported Module Id:" + mModuleId);
                        return RadioCommon.STATUS_UNSUPPORTED;
                    }
                } catch (IllegalArgumentException ex) {
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_SETTUNERPROPERTIES, 2);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "Invalid module ID:" + ex);
                    return RadioCommon.STATUS_ERROR;
                }
            }
        }
    }
}
