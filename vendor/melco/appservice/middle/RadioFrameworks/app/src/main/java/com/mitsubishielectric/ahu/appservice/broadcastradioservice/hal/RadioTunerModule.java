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
import android.annotation.Nullable;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.RemoteException;
import android.util.MutableInt;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.*;

/**
 * RadioTunerModuleクラス
 * <p>
 * IMelcoBroadcastRadioのインターフェイスを持ち、HAL側と通信を行うためのクラス
 */
class RadioTunerModule {

    /**
     * RadioServiceのinstance
     */
    @NonNull private final IMelcoBroadcastRadio mService;
    /**
     * Moduleの情報
     */
    @NonNull public final RadioManager.ModuleProperties mProperties;

    /**
     * Moduleの情報の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-getProperties-V01#
     * <p>
     * このAPIはLog出力用です
     * @return Moduleの情報
     */
    public @NonNull RadioManager.ModuleProperties getProperties() {
        return mProperties;
    }

    /**
     * Serviceの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-getService-V01#
     * <p>
     * @return Service
     */
    public @NonNull IMelcoBroadcastRadio getService() {
        return mService;
    }

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-RadioTunerModule-V01#
     * @param service       [in] HALのService
     * @param properties    [in] Moduleの情報
     */
    private RadioTunerModule(@NonNull IMelcoBroadcastRadio service,
            @NonNull RadioManager.ModuleProperties properties) {
        mProperties = Objects.requireNonNull(properties);
        mService = Objects.requireNonNull(service);
    }

    /**
     * HalのModuleをロード
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-tryLoadingRadioTunerModule-V01#
     * @param idx       [in] Module番号
     * @param fqName    [in] HALのService名
     */
    public static @Nullable RadioTunerModule tryLoadingRadioTunerModule(int idx, @NonNull String fqName) {
        try {
            IMelcoBroadcastRadio service = IMelcoBroadcastRadio.getService(fqName);
            if (service == null) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_TRYLOADINGRADIOTUNERMODULE, 0);
                return null;
            }

            MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);

            // HALとの協議により引数は未使用のためfalseにする
            LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "getAmFmRegionConfig");
            MutableObject<t_MeAmFmRegionConfig> amfmConfig = new MutableObject<>();
            service.getAmFmRegionConfig(false, (result, config) -> {
                halResult.value = result;
                amfmConfig.value = config;
            });
            if(halResult.value != e_MeResult.E_ME_OK) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_TRYLOADINGRADIOTUNERMODULE, 1);
                return null;
            }

            LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "getDabRegionConfig");
            MutableObject<List<t_MeDabTableEntry>> dabConfig = new MutableObject<>();
            service.getDabRegionConfig((result, config) -> {
                halResult.value = result;
                dabConfig.value = config;
            });
            if(halResult.value != e_MeResult.E_ME_OK) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_TRYLOADINGRADIOTUNERMODULE, 2);
                return null;
            }

            LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "getProperties");
            MutableObject<t_MeProperties> moduleProperties = new MutableObject<>();
            service.getProperties((result, properties) -> {
                halResult.value = result;
                moduleProperties.value = properties;
            });
            if(halResult.value != e_MeResult.E_ME_OK) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_TRYLOADINGRADIOTUNERMODULE, 3);
                return null;
            }

            LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "getBroadcastProperties");
            MutableObject<List<Integer>> broadcastProperties = new MutableObject<>();
            service.getBroadcastProperties((result, supportBand) -> {
                halResult.value = result;
                broadcastProperties.value = supportBand;
            });
            if(halResult.value != e_MeResult.E_ME_OK) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_TRYLOADINGRADIOTUNERMODULE, 4);
                return null;
            }

            LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "getTunerProperties");
            MutableObject<List<t_MeTunerProperties>> tunerProperties = new MutableObject<>();
            service.getTunerProperties((result, properties) -> {
                halResult.value = result;
                if (halResult.value == e_MeResult.E_ME_OK) {
                    tunerProperties.value = properties;
                }
            });
            if(halResult.value != e_MeResult.E_ME_OK) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_TRYLOADINGRADIOTUNERMODULE, 5);
                return null;
            }

            LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "propertiesFromHal:"
                + "idx:" + idx
                + ", fqName:" + fqName
            );

            RadioManager.ModuleProperties prop = Convert.propertiesFromHal(idx, fqName,
                moduleProperties.value, tunerProperties.value, broadcastProperties.value, amfmConfig.value, dabConfig.value);

            RadioTunerModule module = new RadioTunerModule(service, prop);
            CyclicLogRadioTunerModule.tryLoadingRadioTunerModule(prop);

            return module;
        } catch (RemoteException ex) {
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "failed to load module " + fqName + "," + ex);
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_TRYLOADINGRADIOTUNERMODULE, 6);
            return null;
        }
    }

    /**
     * Sessionのオープン
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-openSession-V01#
     * @return openしたSession
     * @param userCb    [in] コールバッククライアント
     * @throws RemoteException Sessionのオープンに失敗した場合
     */
    public @NonNull Tuner openSession(@NonNull ITunerCallback userCb)
            throws RemoteException {
        TunerCallback cb = new TunerCallback(Objects.requireNonNull(userCb));
        MutableObject<IMelcoTunerSession> hwSession = new MutableObject<>();
        MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);

        synchronized (mService) {

            CyclicLogRadioTunerModule.openSession(userCb);

            mService.openSession(cb, (result, session) -> {
                hwSession.value = session;
                halResult.value = result;
            });

            CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_OPENSESSION);
        }

        try {
            Convert.throwErrorResult("openSession", halResult.value);
        } catch (RuntimeException ex){
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Hal Result is Bad value:" + ex);
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_OPENSESSION, 0);
            return null;
        }
        Objects.requireNonNull(hwSession.value);

        // Sessionの初期化に失敗した場合はnullを返却する
        Tuner session = new Tuner(this, hwSession.value, cb);
        @RadioCommon.Status int result = session.initialize();
        if(result != RadioCommon.STATUS_OK) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_OPENSESSION, 1);
            return null;
        }

        return session;
    }

    /**
     * Sessionのオープン
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-openDiagSession-V01#
     * @return openしたSession
     * @param userCb    [in] コールバッククライアント
     * @throws RemoteException Sessionのオープンに失敗した場合
     */
    public @NonNull TunerDiag openDiagSession(@NonNull ITunerDiagCallback userCb)
            throws RemoteException {
        TunerDiagCallback cb = new TunerDiagCallback(Objects.requireNonNull(userCb));
        MutableObject<IMelcoTunerDiag> hwSession = new MutableObject<>();
        MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);

        synchronized (mService) {

            CyclicLogRadioTunerModule.openDiagSession(userCb);

            mService.openDiagSession(cb, (result, session) -> {
                hwSession.value = session;
                halResult.value = result;
            });

            CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_OPENDIAGSESSION);
        }

        try {
            Convert.throwErrorResult("openDiagSession", halResult.value);
        } catch (RuntimeException ex){
            LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Hal Result is Bad value:" + ex);
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_OPENDIAGSESSION, 0);
            return null;
        }
        Objects.requireNonNull(hwSession.value);

        return new TunerDiag(this, hwSession.value, cb);
    }

    /**
     * factoryReset
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-factoryReset-V01#
     * @return {@link RadioCommon.Status}
     * @param resetType     [in] {@link RadioManager.ResetType}
     */
    public @RadioCommon.Status int factoryReset(@RadioManager.ResetType int resetType) throws RemoteException {

        synchronized (mService) {

            try {

                byte hwResetType = Convert.resetTypeToHal(resetType);

                CyclicLogRadioTunerModule.factoryReset(hwResetType);

                int halResult = mService.factorySetting(hwResetType);

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_FACTORYRESET, halResult);

                Convert.throwErrorResult("factoryReset", halResult);
                return RadioCommon.STATUS_OK;
            } catch (UnsupportedOperationException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Not Supported to factory Reset:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_FACTORYRESET, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            } catch (RuntimeException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_FACTORYRESET, 1);
                return RadioCommon.STATUS_ERROR;
            }
        }
    }

    /**
     * 割り込みlistenerの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-setAnnouncementListener-V01#
     * <p>
     * 新しく設定をコールする場合、既存の設定が上書きされるので注意
     * @return IRadioCloseHandle
     * @param enabledTypes  [in] 有効にする割り込み種別({@link Announcement.Type})
     * @param listener      [in] {@link IRadioAnnouncementListener}
     * @throws IllegalArgumentException enabledTypesがNULL
     */
    public com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioCloseHandle setAnnouncementListener(@NonNull int[] enabledTypes,
            @NonNull com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioAnnouncementListener listener) throws RemoteException {

        MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
        MutableObject<IMelcoCloseHandle> hwCloseHandle = new MutableObject<>();

        /**
         * 割り込みlistener(HAL)
         */
        IMelcoAnnouncementListener hwListener = new IMelcoAnnouncementListener.Stub() {
            /**
             * 割り込み通知
             * <p>
             * AnnouncementList（現在実行中のAnnouncement）が変化時に通知する
             * <p>
             * Trace tag #SRC-IF-RAD-onListUpdated-V01#
             * @param hwAnnouncements   [in] 割り込み情報
             */
            public void onListUpdated(ArrayList<t_MeAnnouncement> hwAnnouncements)
                    throws RemoteException {
                synchronized (mService) {

                    CyclicLogRadioTunerModule.onListUpdated(hwAnnouncements);

                    listener.onAnnouncementUpdated(hwAnnouncements.stream().
                        map(a -> Convert.announcementFromHal(a)).collect(Collectors.toList()));
                }
            }
        };

        // HAL側にlistenerを登録
        synchronized (mService) {

            ArrayList<Byte> hwEnabledTypes = Convert.aryAnnouncementTypeToHal(enabledTypes);

            CyclicLogRadioTunerModule.registerAnnouncementListener(hwEnabledTypes, hwListener);

            mService.registerAnnouncementListener(hwEnabledTypes, hwListener, (result, closeHnd) -> {
                halResult.value = result;
                hwCloseHandle.value = closeHnd;
            });

            CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_REGISTERANNOUNCEMENTLISTENER, halResult.value);
        }
        Convert.throwErrorResult("addAnnouncementListener", halResult.value);

        // CloseHanldeを生成して返却
        return new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioCloseHandle.Stub() {
            public void close() {
                try {

                    CyclicLogRadioTunerModule.close();

                    if(hwCloseHandle != null) {
                        hwCloseHandle.value.close();
                    }
                } catch (RemoteException ex) {
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_CLOSE, 0);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Failed closing announcement listener:" + ex);
                }
            }
        };
    }

    /**
     * Announcement種別の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-getAnnouncementType-V01#
     * @return AnnouncementType
     */
    public int[] getAnnouncementType() {

        synchronized(mService) {

            try {
                CyclicLogRadioTunerModule.getAnnouncementType();

                int[] fwEnabled = Convert.aryAnnouncementTypeFromHal(mService.getAnnouncementType());

                CyclicLogRadioTunerModule.getAnnouncementTypeForResult(fwEnabled);

                return fwEnabled;
            } catch (RemoteException ex) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_GETANNOUNCEMENTTYPE, 0);
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Faild to getAnnouncementType:" + ex);
                return new int[0];
            }
        }
    }

    /**
     * サポートするBand種別の設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-setBroadcastProperties-V01#
     * @return {@link RadioCommon.Status}
     * @param enabledBandTypes  [in] Band種別
     */
    public @RadioCommon.Status int setBroadcastProperties(int[] enabledBandTypes) throws RemoteException {

        synchronized (mService) {

            try {

                ArrayList<Integer> hwEnabledTypes = Convert.aryBandTypeToHal(enabledBandTypes);

                CyclicLogRadioTunerModule.setBroadcastProperties(hwEnabledTypes);

                int halResult = mService.setBroadcastProperties(hwEnabledTypes);

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETBROADCASTPROPERTIES, halResult);

                Convert.throwErrorResult("setBroadcastProperties", halResult);
                return RadioCommon.STATUS_OK;
            } catch (UnsupportedOperationException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Not Supported to setBroadcastProperties:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETBROADCASTPROPERTIES, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            } catch (RuntimeException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETBROADCASTPROPERTIES, 1);
                return RadioCommon.STATUS_ERROR;
            }
        }
    }

    /**
     * サポートするTuner種別の設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-setTunerProperties-V01#
     * @return {@link RadioCommon.Status}
     * @param enabledTunerTypes [in] Tuner種別
     */
    public @RadioCommon.Status int setTunerProperties(List<RadioManager.TunerProperties> enabledTunerTypes) throws RemoteException {

        synchronized (mService) {

            try {

                ArrayList<t_MeTunerProperties> hwEnabledTypes = Convert.aryTunerPropertiesToHal(enabledTunerTypes);

                CyclicLogRadioTunerModule.setTunerProperties(hwEnabledTypes);

                int halResult = mService.setTunerProperties(hwEnabledTypes);

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETTUNERPROPERTIES, halResult);

                Convert.throwErrorResult("setTunerProperties", halResult);
                return RadioCommon.STATUS_OK;
            } catch (UnsupportedOperationException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Not Supported to setTunerProperties:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETTUNERPROPERTIES, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            } catch (RuntimeException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_SETTUNERPROPERTIES, 1);
                return RadioCommon.STATUS_ERROR;
            }
        }
    }

    /**
     * 画像データの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerModule-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerModule-getImage-V01#
     * @return Bitmap
     */
    public Bitmap getImage(int id) {

        synchronized(mService) {

            try {
                CyclicLogRadioTunerModule.getImage(id);

                ArrayList<Byte> hwImage = mService.getImage(id);
                if(hwImage == null) {
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_GETIMAGE, 0);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Faild to getImage: hwImage is null");
                    return null;
                }
                if(hwImage.size() == 0) {
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_GETIMAGE, 1);
                    LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Faild to getImage: size 0");
                    return null;
                }

                CyclicLogRadioTunerModule.getImageForResult(hwImage);

                byte[] rawImage = new byte[hwImage.size()];
                for(int i=0; i < hwImage.size(); i++){
                    rawImage[i] = hwImage.get(i);
                }

                return BitmapFactory.decodeByteArray(rawImage, 0, rawImage.length);
            } catch (OutOfMemoryError ex) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_GETIMAGE, 2);
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Faild to getImage:" + ex);
                return null;
            } catch (RemoteException ex) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOTUNERMODULE_GETIMAGE, 3);
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE, "Faild to getImage:" + ex);
                return null;
            }
        }
    }
}