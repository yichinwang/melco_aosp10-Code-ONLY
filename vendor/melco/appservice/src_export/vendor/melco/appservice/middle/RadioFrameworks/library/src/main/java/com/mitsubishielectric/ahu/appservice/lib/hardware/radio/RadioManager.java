/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
/**
 * Copyright (C) 2015 The Android Open Source Project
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

import android.annotation.IntDef;
import android.annotation.IntRange;
import android.annotation.NonNull;
import android.annotation.Nullable;
import android.annotation.RequiresPermission;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.Handler;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import android.text.TextUtils;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * RadioManagerクラス<BR>
 * RadioManager Class
 *<p>
 * RadioManager Class はデバイス上に存在するbroadcast radio Tunerの制御を可能にする。<BR>
 * The RadioManager class allows to control a broadcast radio Tuner present on the device.<BR>
 * それは利用可能なラジオモジュールの検索を行うデータ構造とメソッドを提供し、それらのプロパティ（属性）をリスト化し、
 * 非同期操作が完了した時、もしくはイベントが発生した時選局操作を制御し、コールバックを受信するインターフェースをオープンします。<BR>
 * It provides data structures and methods to query for available radio modules, list their
 * properties and open an interface to control tuning operations and receive callbacks when
 * asynchronous operations complete or events occur.
 */
public class RadioManager {

    /**
     * モノオーディオストリームを受信させる<BR>
     * Forces mono audio stream reception.<BR>
     * アナログ放送は、ステレオチャンネルを一つにつなげることで良くない受信状態を回復させることが可能です。<BR>
     * Analog broadcasts can recover poor reception conditions by jointing stereo channels into one.<BR>
     * 主にAM/FM間ですが、それに限定されません。<BR>
     * Mainly for, but not limited to AM/FM.
     */
    public static final int CONFIG_FLAG_FORCE_MONO = 1;
    /**
     * サポートしているラジオのテクノロジーのアナログ再生をさせる。<BR>
     * Forces the analog playback for the supporting radio technology.<BR>
     * この選択で、ユーザは、FM HDラジオもしくはハイブリッドFM/DABのデジタル再生を無効化できます。<BR>
     * User may disable digital playback for FM HD Radio or hybrid FM/DAB with this option. <BR>
     * これは純粋にユーザの選択であり、HALの実装側から管理されているデジタルアナログハンドオーバ状態を反映しません。<BR>
     * This is purely user choice, ie. does not reflect digital-analog handover state managed from the HAL implementation side.<BR>
     * これをサポートしないラジオテクノロジーもあります。例DAB.<BR>
     * Some radio technologies may not support this, ie. DAB.
     */
    public static final int CONFIG_FLAG_FORCE_ANALOG = 2;
    /**
     * サポートしているラジオテクノロジーのデジタル再生をさせる<BR>
     * Forces the digital playback for the supporting radio technology.<BR>
     * ユーザは弱受信で発生したデジタルーアナログ間ハンドオーバを無効化できます。<BR>
     * User may disable digital-analog handover that happens with poor reception conditions.<BR>
     * デジタル化すると、ラジオは利用可能になった場合、アナログチャンネルに切り替わらずに無音のままです。<BR>
     * With digital forced, the radio will remain silent instead of switching to analog channel if it's available.<BR>
     * これは純粋にユーザの選択であり、ハンドオーバの実際の状態を反映しません。<BR>
     * This is purely user choice, it does not reflect the actual state of handover.
     */
    public static final int CONFIG_FLAG_FORCE_DIGITAL = 3;
    /**
     * RDS 代替周波数<BR>
     * RDS Alternative Frequencies.<BR>
     * 設定された現在選局中のRDS局がマルチプルチャンネルで放送する場合、ラジオチューナは自動的に一番、利用可能な代替周波数に切り替わります。<BR>
     * If set and the currently tuned RDS station broadcasts on multiple
     * channels, radio Tuner automatically switches to the best available alternative.
     */
    public static final int CONFIG_FLAG_RDS_AF = 4;
    /**
     * RDS 地域指定プログラムロック・ダウン<BR>
     * RDS region-specific program lock-down.<BR>
     * ユーザが他の地域に移動するときユーザが現在の地域をロックすることを可能にする。<BR>
     * Allows user to lock to the current region as they move into the other region.
     */
    public static final int CONFIG_FLAG_RDS_REG = 5;
    /** DAB間のハードリンク及び間接的リンキングを有効にする（同じコンテンツ）<BR>*/
    /** Enables DAB-DAB hard- and implicit-linking (the same content). */
    public static final int CONFIG_FLAG_DAB_DAB_LINKING = 6;
    /** DAB-FM間のハードリンク及び間接的リンキングを有効にする（同じコンテンツ）<BR>*/
    /** Enables DAB-FM hard- and implicit-linking (the same content). */
    public static final int CONFIG_FLAG_DAB_FM_LINKING = 7;
    /** DAB間のソフトリンクを有効にする(関連コンテンツ)<BR>*/
    /** Enables DAB-DAB soft-linking (related content). */
    public static final int CONFIG_FLAG_DAB_DAB_SOFT_LINKING = 8;
    /** DAB-FM間のソフトリンクを有効にする（関連コンテンツ）<BR>*/
    /** Enables DAB-FM soft-linking (related content). */
    public static final int CONFIG_FLAG_DAB_FM_SOFT_LINKING = 9;

    @IntDef(prefix = { "CONFIG_FLAG_" }, value = {
        CONFIG_FLAG_FORCE_MONO,
        CONFIG_FLAG_FORCE_ANALOG,
        CONFIG_FLAG_FORCE_DIGITAL,
        CONFIG_FLAG_RDS_AF,
        CONFIG_FLAG_RDS_REG,
        CONFIG_FLAG_DAB_DAB_LINKING,
        CONFIG_FLAG_DAB_FM_LINKING,
        CONFIG_FLAG_DAB_DAB_SOFT_LINKING,
        CONFIG_FLAG_DAB_FM_SOFT_LINKING,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ConfigFlag {}
    /** Config Min for framework */
    public static final int CONFIG_FLAG_MIN    = CONFIG_FLAG_FORCE_MONO;
    /** Config Max for framework */
    public static final int CONFIG_FLAG_MAX    = CONFIG_FLAG_DAB_FM_SOFT_LINKING;

    /** FactoryReset */
    public static final int RESET_TYPE_FACTORY          = 0;
    /** UserDataReset */
    public static final int RESET_TYPE_USERDATARESET    = 1;
    @IntDef(prefix = { "RESET_TYPE_" }, value = {
        RESET_TYPE_FACTORY,
        RESET_TYPE_USERDATARESET,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ResetType {}

    /** Tuner Status idle */
    public static final int TUNER_STATUS_IDLE          = 0;
    /** Tuner Status seek */
    public static final int TUNER_STATUS_SEEK          = 1;
    /** Tuner Status scan */
    public static final int TUNER_STATUS_SCAN          = 2;
    /** Tuner Status factory Reset */
    public static final int TUNER_STATUS_FACTORYRESET  = 3;
    /** Tuner Status UserData Reset */
    public static final int TUNER_STATUS_USERDATARESET = 4;
    @IntDef(prefix = { "TUNER_STATUS_" }, value = {
        TUNER_STATUS_IDLE,
        TUNER_STATUS_SEEK,
        TUNER_STATUS_SCAN,
        TUNER_STATUS_FACTORYRESET,
        TUNER_STATUS_USERDATARESET,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TunerStatus {}
    /** Tuner Status Min */
    private static final int TUNER_STATUS_MIN    = TUNER_STATUS_IDLE;
    /** Tuner Status Max */
    private static final int TUNER_STATUS_MAX    = TUNER_STATUS_USERDATARESET;

    /** Mode Off for framework */
    public static final int DIAG_MODE_OFF               = -1;
    /** Diag Mode */
    public static final int DIAG_MODE_DIAG              = 0;
    /** Engineering Mode */
    public static final int DIAG_MODE_ENGINEERINGMODE   = 1;
    /** Dealer Mode */
    public static final int DIAG_MODE_DEALERMODE        = 2;
    /** Firmwere Update */
    public static final int DIAG_MODE_FIRMWAREUPDATE    = 3;
    @IntDef(prefix = { "DIAG_MODE_" }, value = {
        DIAG_MODE_OFF,
        DIAG_MODE_DIAG,
        DIAG_MODE_ENGINEERINGMODE,
        DIAG_MODE_DEALERMODE,
        DIAG_MODE_FIRMWAREUPDATE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DiagMode {}
    /** Diag Min */
    private static final int DIAG_MIN    = DIAG_MODE_OFF;
    /** Diag Max */
    private static final int DIAG_MAX    = DIAG_MODE_FIRMWAREUPDATE;

    /** Cancel */
    public static final int CANCEL_TYPE_CANCEL = 0;
    /** Stop */
    public static final int CANCEL_TYPE_STOP   = 1;
    @IntDef(prefix = { "CANCEL_TYPE_" }, value = {
        CANCEL_TYPE_CANCEL,
        CANCEL_TYPE_STOP,
    })
    @IntRange(from = CANCEL_TYPE_CANCEL, to = CANCEL_TYPE_STOP)
    @Retention(RetentionPolicy.SOURCE)
    public @interface CancelType {}
    /** Cancel Type Min */
    private static final int CANCEL_TYPE_MIN    = CANCEL_TYPE_CANCEL;
    /** Cancel Type Max */
    private static final int CANCEL_TYPE_MAX    = CANCEL_TYPE_STOP;

    /** StationLogo InValid */
    public static final int STATIONLOGO_INVALID_IMAGE   = 0;

    /** AlbumArt InValid */
    public static final int ALBUMART_INVALID_IMAGE      = 0;

    /**
     * ライブストリーム放送の状態<BR>
     * live stream program status
     */
    public static final int BROADCASTINFO_FLAG_LIVE = 1 << 0;
    /**
     * 受信可否の状態<BR>
     * reception status
     */
    public static final int BROADCASTINFO_FLAG_MUTED = 1 << 1;
    /**
     * TA送信の状態<BR>
     * TA transmission status
     */
    public static final int BROADCASTINFO_FLAG_TRAFFIC_PROGRAM = 1 << 2;
    /**
     * TAアクティブの状態<BR>
     * TA active status
     */
    public static final int BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT = 1 << 3;
    /**
     * 選局中<BR>
     * Tuned
     */
    public static final int BROADCASTINFO_FLAG_TUNED = 1 << 4;
    /**
     * ステレオ<BR>
     * Stereo
     */
    public static final int BROADCASTINFO_FLAG_STEREO = 1 << 5;
    /**
     * DAB Implicit Link
     */
    public static final int BROADCASTINFO_FLAG_DAB_IMPLICIT_LINK = 1 << 8;
    /**
     * DAB Explicit Hard link
     */
    public static final int BROADCASTINFO_FLAG_DAB_EXPLICIT_HARD_LINK = 1 << 9;
    /**
     * DAB Explicit Soft link
     */
    public static final int BROADCASTINFO_FLAG_DAB_EXPLICIT_SOFT_LINK = 1 << 10;
    /**
     * FM Implicit Link
     */
    public static final int BROADCASTINFO_FLAG_FM_IMPLICIT_LINK = 1 << 11;
    /**
     * FM Implicit Region Link
     */
    public static final int BROADCASTINFO_FLAG_FM_IMPLICIT_REG_LINK = 1 << 12;
    /**
     * FM Explicit link
     */
    public static final int BROADCASTINFO_FLAG_FM_EXPLICIT_LINK = 1 << 13;
    @IntDef(prefix = { "BROADCASTINFO_FLAG_" }, value = {
        BROADCASTINFO_FLAG_LIVE,
        BROADCASTINFO_FLAG_MUTED,
        BROADCASTINFO_FLAG_TRAFFIC_PROGRAM,
        BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT,
        BROADCASTINFO_FLAG_TUNED,
        BROADCASTINFO_FLAG_STEREO,
        BROADCASTINFO_FLAG_DAB_IMPLICIT_LINK,
        BROADCASTINFO_FLAG_DAB_EXPLICIT_HARD_LINK,
        BROADCASTINFO_FLAG_DAB_EXPLICIT_SOFT_LINK,
        BROADCASTINFO_FLAG_FM_IMPLICIT_LINK,
        BROADCASTINFO_FLAG_FM_IMPLICIT_REG_LINK,
        BROADCASTINFO_FLAG_FM_EXPLICIT_LINK,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface BroadcastinfoFlag {}

    /**
     * DAB Link Mask
     */
    private static final int BROADCASTINFO_FLAG_MASK_DAB_LINK =
    (
        BROADCASTINFO_FLAG_DAB_IMPLICIT_LINK |
        BROADCASTINFO_FLAG_DAB_EXPLICIT_HARD_LINK |
        BROADCASTINFO_FLAG_DAB_EXPLICIT_SOFT_LINK
    );
    /**
     * FM Link Mask
     */
    private static final int BROADCASTINFO_FLAG_MASK_FM_LINK =
    (
        BROADCASTINFO_FLAG_FM_IMPLICIT_LINK |
        BROADCASTINFO_FLAG_FM_IMPLICIT_REG_LINK |
        BROADCASTINFO_FLAG_FM_EXPLICIT_LINK
    );
    /**
     * Service Link Mask
     */
    private static final int BROADCASTINFO_FLAG_MASK_SERVICE_LINK =
    (
        BROADCASTINFO_FLAG_DAB_IMPLICIT_LINK |
        BROADCASTINFO_FLAG_DAB_EXPLICIT_HARD_LINK |
        BROADCASTINFO_FLAG_DAB_EXPLICIT_SOFT_LINK |
        BROADCASTINFO_FLAG_FM_IMPLICIT_LINK |
        BROADCASTINFO_FLAG_FM_IMPLICIT_REG_LINK |
        BROADCASTINFO_FLAG_FM_EXPLICIT_LINK
    );

    /** Extended Radio Framework Permission */
    public static final String PERMISSION = "com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO";

    /**
     * ModulePropertiesクラス<BR>
     * ModuleProperties Class
     * <p>
     * 実装されているTunerの情報を管理するためのクラス<BR>
     * Class to manage information of implemented Tuner
     */
    public static class ModuleProperties implements Parcelable {

        /**
         * native serviceから提供されるモジュールのID<BR>
         * Module ID provided by native service
         */
        private final int mId;
        /**
         * モジュールのservice name<BR>
         * Module service name
         */
        @NonNull private final String mServiceName;
        /**
         * 実装者の名前<BR>
         * implementor name
         */
        private final String mImplementor;
        /**
         * ラジオモジュール製品の名前<BR>
         * Radio Module product name
         */
        private final String mProduct;
        /**
         * ラジオモジュールのバージョン番号<BR>
         * Radio Module Version number
         */
        private final String mVersion;
        /**
         * ラジオモジュールのシリアル番号<BR>
         * Raduo Module Serial number
         */
        private final String mSerial;
        /**
         * バンドのディスクリプタリスト
         * Band Descriptor List
         */
        private final BandDescriptor[] mBands;
        /**
         * チューナがサポートするID種別<BR>
         * ID Type supported by Tuner
         */
        private final Set<Integer> mSupportedIdentifierTypes;
        /**
         * ベンダー特有の情報の記載領域<BR>
         * area for Vendor specific information
         */
        @NonNull private final Map<String, String> mVendorInfo;

        /**
         * Tuner Properties
         */
        @NonNull private final List<TunerProperties> mTunerProps;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-ModuleProperties-V01#
         * @param id                        [in] ative serviceから提供されるモジュールのID<BR> Module ID provided by active service
         * @param serviceName               [in] モジュールのservice name<BR> Module service name
         * @param implementor               [in] 実装者の名前 <BR> implementor name
         * @param product                   [in] ラジオモジュール製品の名前<BR> Radio Module product name
         * @param version                   [in] ラジオモジュールのバージョン番号<BR> Radio Module version number
         * @param serial                    [in] ラジオモジュールのシリアル番号<BR> Radio Module Serial number
         * @param bands                     [in] モジュールでサポートする全てのバンドのディスクリプタのリスト<BR> descriptor list for all of bands supported by Module
         * @param supportedIdentifierTypes  [in] チューナがサポートするID種別<BR> ID Type supported bt Tuner
         * @param vendorInfo                [in] ベンダー特有情報<BR> Vendor specific information
         * @param tunerProps                [in] Tuner Properties
         */
        public ModuleProperties(int id, String serviceName,
                String implementor, String product, String version, String serial,
                BandDescriptor[] bands, @ProgramSelector.IdentifierType int[] supportedIdentifierTypes,
                Map<String, String> vendorInfo,
                @NonNull List<TunerProperties> tunerProps
                ) {
            mId = id;
            mServiceName = serviceName;
            mImplementor = implementor;
            mProduct = product;
            mVersion = version;
            mSerial = serial;
            mBands = bands.clone();
            mSupportedIdentifierTypes = arrayToSet(supportedIdentifierTypes);
            mVendorInfo = (vendorInfo == null) ? new HashMap<>() : vendorInfo;
            mTunerProps = new ArrayList<>(tunerProps.size());
            for(TunerProperties prop : tunerProps) {
                mTunerProps.add(prop.cloneInstance());
            }
        }

        /**
         * 整数値配列を整数値Setに変換<BR>
         * Convert Integral value array into Integral value Set
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-arrayToSet-V01#
         * @return 整数値Set<BR> Integral value Set
         * @param arr   [in] 整数値配列<BR> [in]Integral value Array
         */
        private static Set<Integer> arrayToSet(int[] arr) {
            return Arrays.stream(arr).boxed().collect(Collectors.toSet());
        }

        /**
         * 整数値Setを整数値配列に変換<BR>
         * Convert Integral value Set into Integral value array
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-setToArray-V01#
         * @return 整数値配列<BR> integral value array
         * @param set   [in] 整数値Set <BR> [in] Integral value Set
         */
        private static int[] setToArray(Set<Integer> set) {
            return set.stream().mapToInt(Integer::intValue).toArray();
        }

        /**
         * native serviceから提供されるモジュールのID取得<BR>
         * Get Module ID provided by native service
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-getId-V01#
         * @return native serviceから提供されるモジュールのID<BR>
         * Module ID provided by native service
         */
        public int getId() {
            return mId;
        }

        /**
         * モジュールのservice name取得<BR>
         * Get Module service name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-getServiceName-V01#
         * @return モジュールのservice name <BR>Module service name
         */
        public @NonNull String getServiceName() {
            return mServiceName;
        }

        /**
         * 実装者の名前取得<BR> Get Implementor name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-getImplementor-V01#
         * @return 実装者の名前 <BR> @return Implementor name
         */
        public String getImplementor() {
            return mImplementor;
        }

        /**
         * ラジオモジュール製品の名前取得<BR> Get Radio Module product name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-getProduct-V01#
         * @return ラジオモジュール製品の名前 <BR> @return Radio Module product name
         */
        public String getProduct() {
            return mProduct;
        }

        /**
         * ラジオモジュールのバージョン番号取得<BR>
         * Get Radio Module version number
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-getVersion-V01#
         * @return ラジオモジュールのバージョン番号<BR>@return Radio Module version number
         */
        public String getVersion() {
            return mVersion;
        }

        /**
         * ラジオモジュールのシリアル番号取得<BR>
         * Get Radio Module Serial number
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-getSerial-V01#
         * <p>
         * この値はサブスクリプションサービスに使用可能<BR>
         * This value can be used for subscription service
         * @return ラジオモジュールのシリアル番号<BR>@return Radio Module Serial Number
         */
        public String getSerial() {
            return mSerial;
        }

        /**
         * ID種別サポート判定<BR>
         * Judging Support depending on ID Type
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-isProgramIdentifierSupported-V01#
         * <p>
         * 引数：type がメンバ変数：mSupportedIdentifierTypes に含まれているかを返却する<BR>
         * Argument:return whether Type is included in the variable number:mSupportedIdentifierTypes
         * @param type ID種別<BR> ID Type
         * @return {@code true} Support
         * {@code false} Not Support
         */
        public boolean isProgramIdentifierSupported(@ProgramSelector.IdentifierType int type) {
            return mSupportedIdentifierTypes.contains(type);
        }

        /**
         * ベンダー特有情報取得<BR> Vendor specific information
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-getVendorInfo-V01#
         * @return ベンダー特有情報<BR> vendor specific information
         */
        public @NonNull Map<String, String> getVendorInfo() {
            return mVendorInfo;
        }

        /**
         * バンドのディスクリプタのリスト取得<BR> Get a list of Band discriptor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-getBands-V01#
         * @return バンドのディスクリプタのリスト<BR> List of Band discriptor
         */
        public BandDescriptor[] getBands() {
            return mBands.clone();
        }

        /**
         * Tuner Properties
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-getTunerProperties-V01#
         * @return Tuner Properties
         */
        public List<TunerProperties> getTunerProperties() {

            ArrayList<TunerProperties> props = new ArrayList<>(mTunerProps.size());
            for(TunerProperties prop : mTunerProps) {
                props.add(prop.cloneInstance());
            }
            return props;
        }

        /**
         * Variantcodingの取得
         * Get Variantcoding
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-getVariantCoding-V01#
         * @return 取得したVariantcoding<BR>The value of the acquired variant coding
         */
        public VariantCoding getVariantCoding() {
            AmBandDescriptor am = null;
            FmBandDescriptor fm = null;
            DabBandDescriptor dab = null;
            for(BandDescriptor descriptor : mBands) {
                @RadioStandard.Band int band = descriptor.getType();
                switch (band) {
                    case RadioStandard.BAND_FM:
                    case RadioStandard.BAND_FM_HD:
                        fm = (FmBandDescriptor)descriptor;
                        break;
                    case RadioStandard.BAND_AM:
                    case RadioStandard.BAND_AM_HD:
                        am = (AmBandDescriptor)descriptor;
                        break;
                    case RadioStandard.BAND_DAB:
                        dab = (DabBandDescriptor)descriptor;
                        break;
                    default:
                        // NOP
                        break;
                }
            }

            return new VariantCoding(am, fm, dab);
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-ModuleProperties-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する <BR>
         * Recover a value of member variable from Parcel stored data.
         * @param in [in] Parcel保存データ<BR>[in] Parcel stored data
         */
        private ModuleProperties(Parcel in) {
            mId = in.readInt();
            String serviceName = in.readString();
            mServiceName = TextUtils.isEmpty(serviceName) ? "default" : serviceName;
            mImplementor = in.readString();
            mProduct = in.readString();
            mVersion = in.readString();
            mSerial = in.readString();

            // Sonarcubeの静的解析で検出されますが、修正しないでください
            // Androidの仕組み上、この箇所を修正するとExceptionが発生して正しく動作しません
            Parcelable[] tmp = in.readParcelableArray(BandDescriptor.class.getClassLoader());

            mBands = new BandDescriptor[tmp.length];
            for (int i = 0; i < tmp.length; i++) {
                mBands[i] = (BandDescriptor) tmp[i];
            }
            mSupportedIdentifierTypes = arrayToSet(in.createIntArray());
            mVendorInfo = RadioUtils.stringMapFromParcel(in);
            mTunerProps = in.createTypedArrayList(TunerProperties.CREATOR);
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<ModuleProperties> CREATOR
                = new Parcelable.Creator<ModuleProperties>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public ModuleProperties createFromParcel(Parcel in) {
                return new ModuleProperties(in);
            }

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public ModuleProperties[] newArray(int size) {
                return new ModuleProperties[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Write Parcel data
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
         @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mId);
            dest.writeString(mServiceName);
            dest.writeString(mImplementor);
            dest.writeString(mProduct);
            dest.writeString(mVersion);
            dest.writeString(mSerial);
            dest.writeParcelableArray(mBands, flags);
            dest.writeIntArray(setToArray(mSupportedIdentifierTypes));
            RadioUtils.parcelToStringMap(dest, mVendorInfo);
            dest.writeTypedList(mTunerProps);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return an object type included
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-toString-V01#
         * <p>
         * @return 生成したログ用文字列<BR> the generated charactor strings for log
         */
        @Override
        public String toString() {
            return "ModuleProperties [mId=" + mId
                    + ", mServiceName=" + mServiceName
                    + ", mImplementor=" + mImplementor
                    + ", mProduct=" + mProduct
                    + ", mVersion=" + mVersion
                    + ", mSerial=" + mSerial
                    + ", mSupportedIdentifierTypes=" + mSupportedIdentifierTypes
                    + ", mBands=" + Arrays.toString(mBands)
                    + ", mTunerProps=" + mTunerProps
                    + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash code generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate hash code from the member variable.
         * @return 生成したハッシュコード<BR>hash code generated
         */
        @Override
        public int hashCode() {
            return Objects.hash(
                mId, mServiceName,
                mImplementor, mProduct, mVersion, mSerial,
                mBands, mSupportedIdentifierTypes,
                mVendorInfo, mTunerProps);
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object equivalence check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-equals-V01#
         * @return オブジェクト等価チェック結果<BR> Object equivalence check result
         * @param obj   [in] オブジェクト <BR> [in] Object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }
            ModuleProperties other = (ModuleProperties) obj;

            if (mId != other.getId()) {
                return false;
            }
            if (!TextUtils.equals(mServiceName, other.mServiceName)) {
                return false;
            }
            if (!Objects.equals(mImplementor, other.mImplementor)) {
                return false;
            }
            if (!Objects.equals(mProduct, other.mProduct)) {
                return false;
            }
            if (!Objects.equals(mVersion, other.mVersion)) {
                return false;
            }
            if (!Objects.equals(mSerial, other.mSerial)) {
                return false;
            }
            if (!Objects.equals(mSupportedIdentifierTypes, other.mSupportedIdentifierTypes)) {
                return false;
            }
            if (!Arrays.equals(mBands, other.mBands)) {
                return false;
            }
            if (!Objects.equals(mVendorInfo, other.mVendorInfo)) {
                return false;
            }
            if (!Objects.equals(mTunerProps, other.mTunerProps)) {
                return false;
            }
            return true;
        }
    }

    /**
     * BandDescriptorクラス<BR>
     * bandDescriptor Class
     * <p>
     * 各放送規格共通の情報を管理するための基本クラス<BR>
     * Basic class to manage common information among broadcasting standards.
     */
    public static class BandDescriptor implements Parcelable {

        /**
         * バンド種別({@link RadioStandard.Band})<BR>
         * Band Type({@link RadioStandard.Band})
         */
        protected final @RadioStandard.Band int mType;
        /**
         * 下限(kHz)<BR>
         * lower limit
         **/
        protected final int mLowerLimit;
        /**
         * 上限(kHz)<BR>
         * Upper limit
         **/
        protected final int mUpperLimit;
        /**
         * チャンネル間隔(kHz)<BR>
         * Channel spacing
         **/
        protected final int mSpacing;
        /**
         * Scan時のチャンネル間隔(kHz)<BR>
         * Channel spacing during Scan
         **/
        protected final int mScanSpacing;
        /**
         * Supportしているか？<BR>
         * Supported?
         **/
        protected final boolean mSupported;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-BandDescriptor-V01#
         * @param type          [in] バンド種別({@link RadioStandard.Band})<BR> Band type({@link RadioStandard.Band})
         * @param lowerLimit    [in] バンド下限(kHz)<BR> lower limit of Band(kHz)
         * @param upperLimit    [in] バンド上限(kHz)<BR> Upper limit of Band(kHz)
         * @param spacing       [in] チャンネル間隔(kHz) <BR> Channel spacing(kHz)
         * @param scanSpacing   [in] Scan時のチャンネル間隔(kHz) <BR> Channel spacing during Scan(kHz)
         * @param supported     [in] Supportしているか？<BR> Supported?
         */
        BandDescriptor(@RadioStandard.Band int type,
            int lowerLimit, int upperLimit, int spacing, int scanSpacing, boolean supported) {

            mType = type;
            mLowerLimit = lowerLimit;
            mUpperLimit = upperLimit;
            mSpacing = spacing;
            mScanSpacing = scanSpacing;
            mSupported = supported;
        }

        /**
         * バンド種別取得 <BR> Get Band Type
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-getType-V01#
         * @return バンド種別({@link RadioStandard.Band})<BR> Band Type
         */
        public @RadioStandard.Band int getType() {
            return mType;
        }

        /**
         * バンド下限取得 <BR> Get the lower limit of Band
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-getLowerLimit-V01#
         * @return バンド下限(kHz)
         * @return the lower band limit.
         */
        public int getLowerLimit() {
            return mLowerLimit;
        }

        /**
         * バンド上限取得<BR> Get the Upper limit of Band
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-getUpperLimit-V01#
         * @return バンド上限(kHz)<BR> Band Upper limit(kHz)
         */
        public int getUpperLimit() {
            return mUpperLimit;
        }

        /**
         * チャンネル間隔取得<BR> Get Channel spacing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-getSpacing-V01#
         * @return チャンネル間隔(kHz)<BR> channel spacing
         */
        public int getSpacing() {
            return mSpacing;
        }

        /**
         * Scan時のチャンネル間隔取得 <BR> Get Channel spacing during Scan
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-getScanSpacing-V01#
         * @return Scan時のチャンネル間隔(kHz) <BR> channelspacing during scan
         */
        public int getScanSpacing() {
            return mScanSpacing;
        }

        /**
         * サポートしているか？<BR> Supported?
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-isSupported-V01#
         * @return {@code true} サポート<BR> Support
         * {@code false} 非サポート<BR> Unsupported
         */
        public boolean isSupported() {
            return mSupported;
        }

        /**
         * 周波数が有効か？ Is Frequency valid?
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-checkSupportedFrequency-V01#
         * @return {@code true} valid
         * {@code false} invalid
         */
        public boolean checkSupportedFrequency(int frequency) {

            if(frequency == mLowerLimit) {
                return true;
            }

            if(frequency < mLowerLimit){
                return false;
            }

            if(frequency > mUpperLimit){
                return false;
            }

            if(((frequency - mLowerLimit) % mSpacing) != 0){
                return false;
            }

            return true;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-BandDescriptor-2-V01#
         *
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         *
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private BandDescriptor(Parcel in) {
            mType = in.readInt();
            mLowerLimit = in.readInt();
            mUpperLimit = in.readInt();
            mSpacing = in.readInt();
            mScanSpacing = in.readInt();
            mSupported = in.readInt() == 1;
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<BandDescriptor> CREATOR
                = new Parcelable.Creator<BandDescriptor>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public BandDescriptor createFromParcel(Parcel in) {
                int type = in.readInt();
                switch (type) {
                    case RadioStandard.BAND_FM:
                    case RadioStandard.BAND_FM_HD:
                        return new FmBandDescriptor(in);
                    case RadioStandard.BAND_AM:
                    case RadioStandard.BAND_AM_HD:
                        return new AmBandDescriptor(in);
                    case RadioStandard.BAND_DAB:
                        return new DabBandDescriptor(in);
                    default:
                        throw new IllegalArgumentException("Unsupported band: " + type);
                }
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public BandDescriptor[] newArray(int size) {
                return new BandDescriptor[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel data writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel Stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mType);
            dest.writeInt(mLowerLimit);
            dest.writeInt(mUpperLimit);
            dest.writeInt(mSpacing);
            dest.writeInt(mScanSpacing);
            dest.writeInt(mSupported ? 1 : 0);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object Type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return the included object Type.
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor string for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-toString-V01#
         * @return 生成したログ用文字列<BR>Charactor String for log generated
         */
        @Override
        public String toString() {
            return "BandDescriptor [mType=" + mType
                    + ", mLowerLimit=" + mLowerLimit
                    + ", mUpperLimit=" + mUpperLimit
                    + ", mSpacing=" + mSpacing
                    + ", mScanSpacing=" + mScanSpacing
                    + ", mSupported=" + mSupported + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash Code Generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from member variable
         * @return 生成したハッシュコード<BR>Hash code generated
         */
        @Override
        public int hashCode() {
            final int prime = 31;
            int result = 1;
            result = prime * result + mType;
            result = prime * result + mLowerLimit;
            result = prime * result + mUpperLimit;
            result = prime * result + mSpacing;
            result = prime * result + mScanSpacing;
            if(mSupported == true) {
                result = prime * result + 1;
            } else {
                result = prime * result + 0;
            }
            return result;
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object Equivalence Check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-equals-V01#
         * @return オブジェクト等価チェック結果<BR>object Equivalence check result
         * @param obj   [in] オブジェクト<BR>[in] Object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }
            BandDescriptor other = (BandDescriptor) obj;
            if (mType != other.getType()) {
                return false;
            }
            if (mLowerLimit != other.getLowerLimit()) {
                return false;
            }
            if (mUpperLimit != other.getUpperLimit()) {
                return false;
            }
            if (mSpacing != other.getSpacing()) {
                return false;
            }
            if (mScanSpacing != other.getScanSpacing()) {
                return false;
            }
            if (mSupported != other.isSupported()) {
                return false;
            }
            return true;
        }
    }

    /**
     * FmBandDescriptorクラス<BR>
     * FmBandDescriptorClass
     * <p>
     * FMの情報を管理するためのクラス<BR>
     * Class to manage FM information
     */
    public static class FmBandDescriptor extends BandDescriptor {
        /**
         * FMディエンファシス種別({@link RadioStandard.Deemphasis})<BR>
         * FM Deemphasis Type ({@link RadioStandard.Deemphasis})
         */
        private final int mDeemphasis;
        /**
         * RDSサポート種別({@link RadioStandard.RdsType})<BR>
         * RDS Support Type({@link RadioStandard.RdsType})
         */
        private final int mRdsType;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-FmBandDescriptor-FmBandDescriptor-V01#
         * <p>
         * @param type          [in] バンド種別({@link RadioStandard.Band})<BR>[in] Band Type({@link RadioStandard.Band})
         * @param lowerLimit    [in] バンド下限<BR>[in] Band Lower Limit
         * @param upperLimit    [in] バンド上限<BR>[in] Band Upper Limit
         * @param spacing       [in] チャンネル間隔<BR>[in] Channel Spacing
         * @param scanSpacing   [in] Scan時のチャンネル間隔(kHz)<BR>[in] Channel Spacing during Scan(kHz)
         * @param supported     [in] Supportしているか？<BR>[in] Supported?
         * @param deemphasis    [in] FMディエンファシス種別({@link RadioStandard.Deemphasis})<BR>[in] FM Deemphasis Type ({@link RadioStandard.Deemphasis})
         * @param rdsType       [in] RDSサポート種別({@link RadioStandard.RdsType})<BR>[in] RDS Support Type({@link RadioStandard.RdsType})
         */
        public FmBandDescriptor(@RadioStandard.Band int type, int lowerLimit, int upperLimit, int spacing, int scanSpacing, boolean supported,
                @RadioStandard.Deemphasis int deemphasis, @RadioStandard.RdsType int rdsType) {
            super(type, lowerLimit, upperLimit, spacing, scanSpacing, supported);
            mDeemphasis = deemphasis;
            mRdsType = rdsType;
        }

        /**
         * FMディエンファシス種別<BR>
         * FM Deemphasis Type
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-FmBandDescriptor-getDeemphasis-V01#
         * @return ({@link RadioStandard.Deemphasis})
         */
        public int getDeemphasis()
        {
            return mDeemphasis;
        }

        /**
         * RDSサポート種別<BR>
         * RDS Support Type
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-FmBandDescriptor-getRdsType-V01#
         * @return ({@link RadioStandard.RdsType})
         */
        public int getRdsType()
        {
            return mRdsType;
        }

        /**
         * HD-Radio Supportの取得<BR>
         * Get HD-Radio Support
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-FmBandDescriptor-isHdRadioSupport-V01#
         * <p>
         * 北米仕向けのみ<BR>
         * Only for North America variant
         * @return {@code true} 有効<BR>Enable{@code false} 無効<BR>Disable
         */
        public boolean isHdRadioSupport() {
            if(mType == RadioStandard.BAND_FM_HD){
                return true;
            }
            return false;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-FmBandDescriptor-FmBandDescriptor-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private FmBandDescriptor(Parcel in) {
            super(in);
            mDeemphasis = in.readInt();
            mRdsType = in.readInt();
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<FmBandDescriptor> CREATOR
                = new Parcelable.Creator<FmBandDescriptor>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public FmBandDescriptor createFromParcel(Parcel in) {
                return new FmBandDescriptor(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-BandDescriptor-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public FmBandDescriptor[] newArray(int size) {
                return new FmBandDescriptor[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel Data Writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-FmBandDescriptor-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR>[in] Parcel Stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            super.writeToParcel(dest, flags);
            dest.writeInt(mDeemphasis);
            dest.writeInt(mRdsType);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object Type retrun
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-FmBandDescriptor-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return the included Object Type
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-FmBandDescriptor-toString-V01#
         * @return 生成したログ用文字列<BR>Charactor string for log generated.
         */
        @Override
        public String toString() {
            return "FmBandDescriptor [ "+ super.toString()
                    + ", mDeemphasis=" + mDeemphasis
                    + ", mRdsType =" + mRdsType + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash Code Generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-FmBandDescriptor-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from member variable
         * @return 生成したハッシュコード<BR>Hash code generated.
         */
        @Override
        public int hashCode() {
            final int prime = 31;
            int result = super.hashCode();
            result = prime * result + mDeemphasis;
            result = prime * result + mRdsType;
            return result;
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object Equivalence Check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-FmBandDescriptor-equals-V01#
         * @return オブジェクト等価チェック結果<BR>Object Equivalence Check result
         * @param obj   [in] オブジェクト<BR>[in] Object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!super.equals(obj)) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            FmBandDescriptor other = (FmBandDescriptor) obj;
            if (mDeemphasis != other.getDeemphasis()) {
                return false;
            }
            if (mRdsType != other.getRdsType()) {
                return false;
            }
            return true;
        }
    }

    /**
     * AmBandDescriptorクラス<BR>
     * AmBandDescriptor Class
     * <p>
     * AMの情報を管理するためのクラス<BR>
     * Class to manage AM information
     * //TODO TIについては予約設計<BR>
     * Reservation design for TI.
     */
    public static class AmBandDescriptor extends BandDescriptor {

        /** TI Support (Reserved) */
        @Deprecated
        private final boolean mTiSupport;
        /** TI Announcement Support (Reserved) */
        @Deprecated
        private final boolean mTiAnnouncementSupport;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-AmBandDescriptor-V01#
         * @param type                  [in] バンド種別({@link RadioStandard.Band})<BR> [in] Band Type
         * @param lowerLimit            [in] バンド下限<BR> [in] Band Lower Limit
         * @param upperLimit            [in] バンド上限<BR> [in] Band Upper Limit
         * @param spacing               [in] チャンネル間隔<BR> [in] Channel Spacing
         * @param scanSpacing           [in] Scan時のチャンネル間隔(kHz)<BR> [in] Channel  Spacing during Scan
         * @param supported             [in] Supportしているか？<BR> [in] Is Supported?
         * @param tiSupport             [in] TI Support (japan only)
         * @param tiAnnouncementSupport [in] TI Announcement Support (japan only)
         */
        public AmBandDescriptor(@RadioStandard.Band int type, int lowerLimit, int upperLimit, int spacing, int scanSpacing, boolean supported,
                boolean tiSupport, boolean tiAnnouncementSupport) {
            super(type, lowerLimit, upperLimit, spacing, scanSpacing, supported);
            mTiSupport = tiSupport;
            mTiAnnouncementSupport = tiAnnouncementSupport;
        }

        /**
         * TI Supportの取得<BR>
         * Get TI Support
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-isTiSupport-V01#
         * <p>
         * 日本仕向けのみ(予約設計)<BR>
         * Only for Japan variant(reservation design)
         * @return {@code true} 有効<BR>Enable{@code false} 無効<BR>Disable
         */
        public boolean isTiSupport() {
            return mTiSupport;
        }

        /**
         * TI 割り込みSupportの取得<BR>
         * Get TI Announcement Support
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-isTiAnnouncementSupport-V01#
         * <p>
         * 日本仕向けのみ(予約設計)<BR>
         * Only for Japan variant(reservation setting)
         * @return {@code true} 有効<BR>Enable{@code false} 無効<BR>Disable
         */
        public boolean isTiAnnouncementSupport() {
            return mTiAnnouncementSupport;
        }

        /**
         * HD-Radio Supportの取得<BR>
         * Get HD-Radio Support
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-isHdRadioSupport-V01#
         * <p>
         * 北米仕向けのみ<BR>
         * Only for North America variant
         * @return {@code true} 有効<BR>Enable{@code false} 無効<BR>Disable
         */
        public boolean isHdRadioSupport() {
            if(mType == RadioStandard.BAND_AM_HD){
                return true;
            }
            return false;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-AmBandDescriptor-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private AmBandDescriptor(Parcel in) {
            super(in);
            mTiSupport = in.readInt() == 1;
            mTiAnnouncementSupport = in.readInt() == 1;
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<AmBandDescriptor> CREATOR
                = new Parcelable.Creator<AmBandDescriptor>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public AmBandDescriptor createFromParcel(Parcel in) {
                return new AmBandDescriptor(in);
            }

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public AmBandDescriptor[] newArray(int size) {
                return new AmBandDescriptor[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel Data writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            super.writeToParcel(dest, flags);
            dest.writeInt(mTiSupport ? 1 : 0);
            dest.writeInt(mTiAnnouncementSupport ? 1 : 0);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object Type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return the included object type
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-toString-V01#
         * @return 生成したログ用文字列<BR>Charactor string for log generated
         */
        @Override
        public String toString() {
            return "AmBandDescriptor [ "+ super.toString()
            + " mTiSupport=" + mTiSupport
            + " mTiAnnouncementSupport=" + mTiAnnouncementSupport + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash Code Generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from member variable
         * @return 生成したハッシュコード<BR>Hash Code generated
         */
        @Override
        public int hashCode() {
            final int prime = 31;
            int result = super.hashCode();
            result = prime * result + (mTiSupport ? 1 : 0);
            result = prime * result + (mTiAnnouncementSupport ? 1 : 0);
            return result;
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object Equivalence check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-AmBandDescriptor-equals-V01#
         * @return オブジェクト等価チェック結果<BR>Object Equivalence check result
         * @param obj   [in] オブジェクト<BR> [in] Object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!super.equals(obj)) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            AmBandDescriptor other = (AmBandDescriptor) obj;
            if (mTiSupport != other.isTiSupport()) {
                return false;
            }
            if (mTiAnnouncementSupport != other.isTiAnnouncementSupport()) {
                return false;
            }
            return true;
        }
    }

    /**
     * DabBandDescriptorクラス<BR>
     * DabBandDescriptor Class
     * <p>
     * DABの情報を管理するためのクラス<BR>
     * Class to manage DAB information
     * //TODO 予約設計<BR>Reservation design
     */
    public static class DabBandDescriptor extends BandDescriptor {

        /**
         * Channel情報(Label, Frequency)<BR>
         * ChannelInformation(Label, Frequency)
         */
        private final @Nullable Map< String, Integer> mChannelInfo;

        /**
         * SupportしているServiceLink種別(予約設計)<BR>
         * Supported ServiceLink Type(Reserved)
         */
        @Deprecated
        private final @RadioStandard.ServiceLinkType int mServiceLinkType;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DabBandDescriptor-DabBandDescriptor-V01#
         * <p>
         * @param type              [in] バンド種別({@link RadioStandard.Band})<BR>[in]Band Type({@link RadioStandard.Band})
         * @param lowerLimit        [in] バンド下限<BR>[in]Band lower Limit
         * @param upperLimit        [in] バンド上限<BR>[in]Band Upper Limit
         * @param spacing           [in] チャンネル間隔<BR>[in] Channel spacing
         * @param scanSpacing       [in] Scan時のチャンネル間隔(kHz)<BR>[in] Channel Spacing during Scan
         * @param supported         [in] Supportしているか？<BR>[in] Supported
         * @param channelInfo       [in] Channel情報(Label, Frequency)<BR>[in]Channel information
         * @param serviceLinkType   [in] SupportしているServiceLink種別<BR>[in]Supported ServiceLink Type
         */
        public DabBandDescriptor(int type, int lowerLimit, int upperLimit, int spacing, int scanSpacing, boolean supported,
                @Nullable Map< String, Integer> channelInfo,
                @RadioStandard.ServiceLinkType int serviceLinkType) {
            super(type, lowerLimit, upperLimit, spacing, scanSpacing, supported);
            mChannelInfo = channelInfo;
            mServiceLinkType = serviceLinkType;
        }

        /**
         * DABのChannel情報取得<BR>
         * Get DAB Channel information
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DabBandDescriptor-getChannelInfo-V01#
         * @return DABのChannel情報(Label, Frequency)<BR>
         * DAB Channel information(Label, Frequency)
         */
        public @Nullable Map< String, Integer> getChannelInfo(){
            return mChannelInfo;
        }

        /**
         * SupportしているserviceLinkの種別<BR>
         * Supported ServiceLink Type
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DabBandDescriptor-getServiceLinkType-V01#
         * @return SupportしているserviceLinkの種別<BR>
         * Supported serviceLink Type
         */
        public @RadioStandard.ServiceLinkType int getServiceLinkType() {
            return mServiceLinkType;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DabBandDescriptor-DabBandDescriptor-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>
         * Parcel stored data
         */
        private DabBandDescriptor(Parcel in) {
            super(in);
            mChannelInfo = RadioUtils.stringIntMapFromParcel(in);
            mServiceLinkType = in.readInt();
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<DabBandDescriptor> CREATOR
                = new Parcelable.Creator<DabBandDescriptor>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DabBandDescriptor-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DabBandDescriptor createFromParcel(Parcel in) {
                return new DabBandDescriptor(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DabBandDescriptor-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DabBandDescriptor[] newArray(int size) {
                return new DabBandDescriptor[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel Data Writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DabBandDescriptor-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR>
         * [in] Parcel Stored Data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            super.writeToParcel(dest, flags);
            RadioUtils.parcelToStringIntMap(dest, mChannelInfo);
            dest.writeInt(mServiceLinkType);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object Type Return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DabBandDescriptor-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return the included Object Type.
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DabBandDescriptor-toString-V01#
         * @return 生成したログ用文字列<BR>
         * Charactor string for log generated.
         */
        @Override
        public String toString() {
            return "DabBandDescriptor [ "+ super.toString()
                + " mChannelInfo=" + mChannelInfo.toString()
                + " mServiceLinkType=" + mServiceLinkType + "]";
        }

        /**
         * ハッシュコード生成
         * Hash Code Generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DabBandDescriptor-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する
         * @return 生成したハッシュコード
         * @return  Hash Code generated.
         */
        @Override
        public int hashCode() {
            final int prime = 31;
            int result = super.hashCode();
            result = prime * result + mChannelInfo.hashCode();
            result = prime * result + mServiceLinkType;
            return result;
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object Equivalence Check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DabBandDescriptor-equals-V01#
         * @return オブジェクト等価チェック結果<BR>
         * Object Equivalence Check Result
         * @param obj   [in] オブジェクト<BR>[in] Object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!super.equals(obj)) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            DabBandDescriptor other = (DabBandDescriptor) obj;
            if (!Objects.equals(mChannelInfo, other.getChannelInfo())) {
                return false;
            }
            if (mServiceLinkType != other.getServiceLinkType()) {
                return false;
            }
            return true;
        }
    }

    /**
     * Tuner Propertiesクラス<BR>
     * Tuner Properties Class
     * <p>
     * サポートしているTunerを管理するためのクラス<BR>
     * Classes for managing supported Tuner
     */
    public static class TunerProperties implements Parcelable {
        /**
         * {@link RadioStandard.Band}
         */
        private final @RadioStandard.Band int mBand;
        /**
         * {@link RadioCommon.TunerType}
         */
        private final @RadioCommon.TunerType int mType;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-TunerProperties-V01#
         * @param band  [in] {@link RadioStandard.Band}
         * @param type  [in] {@link RadioCommon.TunerType}
         */
        public TunerProperties(@RadioStandard.Band int band, @RadioCommon.TunerType int type) {
            mBand = band;
            mType = type;
        }

        /**
         * Wavebandの取得<BR>
         * Get Waveband
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-getBand-V01#
         * @return {@link RadioStandard.Band}
         */
        public @RadioStandard.Band int getBand() {
            return mBand;
        }

        /**
         * TunerTypeの取得<BR>
         * Get TunerType
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-getType-V01#
         * @return {@link RadioCommon.TunerType}
         */
        public @RadioCommon.TunerType int getType() {
            return mType;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-TunerProperties-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>
         * Parcel stored data
         */
        private TunerProperties(Parcel in) {
            mBand = in.readInt();
            mType = in.readInt();
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<TunerProperties> CREATOR
                = new Parcelable.Creator<TunerProperties>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public TunerProperties createFromParcel(Parcel in) {
                return new TunerProperties(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public TunerProperties[] newArray(int size) {
                return new TunerProperties[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel Data Writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mBand);
            dest.writeInt(mType);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return the included object type
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-toString-V01#
         * @return 生成したログ用文字列<BR>
         * Charactor string for log generated,
         */
        @Override
        public String toString() {
            return "TunerPro:"
            + "Band=" + mBand
            + ", Type=" + mType;
        }

        /**
         * ハッシュコード生成<BR>
         * Hash Code Generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-hashCode-V01#
         * @return 生成したハッシュコード<BR>
         * Hash code generated
         */
        @Override
        public int hashCode() {
            return Objects.hash(mBand, mType);
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object Equivalence Check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-equals-V01#
         * @return オブジェクト等価チェック結果<BR>
         * Object Equivalence Check result
         * @param obj   [in] オブジェクト<BR>[in] object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            TunerProperties other = (TunerProperties) obj;

            if (!Objects.equals(mBand, other.getBand())) {
                return false;
            }
            if (!Objects.equals(mType, other.getType())) {
                return false;
            }

            return true;
        }

        /**
         * clone
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerProperties-cloneInstance-V01#
         * @return TunerProperties
         */
        public TunerProperties cloneInstance() {
            return new TunerProperties(mBand, mType);
        }
    }

    /**
     * ProgramInfoクラス<BR>
     * ProgramInfo Class
     * <p>
     * 受信しているProgram(Station)を管理するためのクラス<BR>
     * Class to manage the receiving Program(Station)<BR>
     * 既存のI/Fはわかりずらいので新しくI/Fを提供する<BR>
     * Provide new I/F because current I/F is not clear
     * //TODO HD-Radioは実装時に検討する<BR>
     * HD-Radio will be designed when it's included in the development scope.
     */
    public static class ProgramInfo implements Parcelable {

        /**
         * 放送局のID<BR>
         * Broadcast Station ID
         */
        @NonNull private final ProgramSelector mSelector;

        /**
         * 選局時の論理識別情報<BR>
         * Logical Identification information at tuning
         */
        @Nullable private final ProgramSelector.Identifier mLogicalId;

        /**
         * 選局時の物理識別情報<BR>
         * Physical Identification Information at Tuning
         */
        @Nullable private final ProgramSelector.Identifier mPhysicalId;

        /**
         * 関連放送局の識別情報<BR>
         * Identification information of Related broadcast Station
         */
        @NonNull private final Collection<ProgramSelector.Identifier> mServiceLinkId;

        /**
         * 放送局情報ビット({@link BroadcastinfoFlag})<BR>
         * Broadcast Station information bit({@link BroadcastinfoFlag})
         */
        private final int mBroadcastInfoFlags;

        /**
         * 受信品質<BR>
         * Reception Signal Quality
         */
        private final int mSignalQuality;

        /**
         * 現在受信中のメタデータ<BR>
         * Current receiving MetaData
         */
        @Nullable private final RadioMetadata mMetadata;

        /**
         * vender依存のパラメータ領域<BR>
         * Parameter Area depending on Vendor
         */
        @NonNull private final Map<String, String> mVendorInfo;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-ProgramInfo-V01#
         * @param selector              [in] 放送局のID <BR>[in] Broadcast Station ID
         * @param logicalId             [in] 論理識別情報 <BR>[in] Logical Identification information
         * @param physicalId            [in] 物理識別情報 <BR>[in] Physical Identification information
         * @param serviceLinkId         [in] 関連放送局の識別情報 <BR>[in] Identification information of Related broadcast station
         * @param broadcastInfoFlags    [in] 放送局情報ビット({@link BroadcastinfoFlag}) <BR>[in] Broadcast station information bit({@link BroadcastinfoFlag})
         * @param signalQuality         [in] 受信品質 <BR>[in] signal reception Quality
         * @param metadata              [in] 現在受信中のメタデータ <BR>[in] Current receiving Metadata
         * @param vendorInfo            [in] vender依存のパラメータ領域 <BR>[in] Parameter area depending on Vendor
         */
        public ProgramInfo(@NonNull ProgramSelector selector,
                @Nullable ProgramSelector.Identifier logicalId,
                @Nullable ProgramSelector.Identifier physicalId,
                @Nullable Collection<ProgramSelector.Identifier> serviceLinkId,
                int broadcastInfoFlags, int signalQuality, @Nullable RadioMetadata metadata,
                @Nullable Map<String, String> vendorInfo) {
            mSelector = Objects.requireNonNull(selector);
            mLogicalId = logicalId;
            mPhysicalId = physicalId;
            if (serviceLinkId == null) {
                mServiceLinkId = Collections.emptyList();
            } else {
                RadioUtils.checkCollectionElementsNotNull(serviceLinkId, "serviceLinkId");
                mServiceLinkId = new ArrayList<ProgramSelector.Identifier>(serviceLinkId.size());
                for(ProgramSelector.Identifier id : serviceLinkId) {
                    mServiceLinkId.add(id.cloneInstance());
                }
            }
            mBroadcastInfoFlags = broadcastInfoFlags;
            mSignalQuality = signalQuality;
            mMetadata = metadata;
            mVendorInfo = (vendorInfo == null) ? new HashMap<>() : vendorInfo;
        }

        /**
         * WaveBand取得<BR>
         * Get WaveBand
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getBand-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-getBand-V01#
         * @return Band種別({@link RadioStandard.Band})<BR>
         * Band Type({@link RadioStandard.Band})
         */
        public @RadioStandard.Band int getBand() {
            return mSelector.getBand();
        }

        /**
         * 選局識別子情報の取得<BR>
         * Get tuning identifier information
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getServiceId-V01#
         * <P>
         * 現在の情報からServiceIdを生成する<BR>
         * Generate ServiceId from the current information
         * @return 選局識別子情報<BR>Tuning Identifier information
         */
        public ServiceId getServiceId() {

            int logicalIdType = 0;
            int physicalIdType = 0;
            long logicalId = 0;
            long physicalId = 0;

            if(mLogicalId != null) {
                logicalId = mLogicalId.getValue();
                logicalIdType = mLogicalId.getType();
            }

            if(mPhysicalId != null) {
                physicalId = mPhysicalId.getValue();
                physicalIdType = mPhysicalId.getType();
            }

            return new ServiceId(
                mSelector.getBand(),
                logicalId,
                logicalIdType,
                physicalId,
                physicalIdType
            );
        }

        /**
         * 放送局ID取得<BR>
         * Get Broadcast Station ID
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getSelector-V01#
         * @return 放送局ID<BR>Broadcast station ID
         */
        public @NonNull ProgramSelector getSelector() {
            return mSelector;
        }

        /**
         * 論理識別情報の取得<BR>
         * Get Logical identification information
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getLogicalId-V01#
         * @return 論理識別情報<BR>
         * Logial identification information
         */
        public @Nullable ProgramSelector.Identifier getLogicalId() {
            return mLogicalId;
        }

        /**
         * 物理識別情報の取得<BR>
         * Get Physical identification information
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getPhysicalId-V01#
         * @return 物理識別情報<BR>
         * Physical Identification information
         */
        public @Nullable ProgramSelector.Identifier getPhysicalId() {
            return mPhysicalId;
        }

        /**
         * 関連放送局の識別情報の取得<BR>
         * Get identification information of related broadcast station.
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getServiceLinkId-V01#
         * @return 関連放送局の識別情報<BR>
         * Identification information of Related broadcast station
         */
        public @Nullable Collection<ProgramSelector.Identifier> getServiceLinkId() {

            ArrayList<ProgramSelector.Identifier> linkIds = new ArrayList<ProgramSelector.Identifier>(mServiceLinkId.size());
            for(ProgramSelector.Identifier id : mServiceLinkId) {
                linkIds.add(id.cloneInstance());
            }
            return linkIds;
        }

        /**
         * BroadcastId
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getBroadcastId-V01#
         * {@code Analog FM/AM/TI} 0 only
         * {@code FM RDS/RBDS} PiCode
         * {@code DAB} SID
         * {@code HD-Radio} StationId
         * @return BroadcastId
         */
        public int getBroadcastId() {
            try {
                switch(mSelector.getBand()){
                    case RadioStandard.BAND_AM:
                    case RadioStandard.BAND_TI:
                        return 0;
                    case RadioStandard.BAND_FM:
                        if(isRds() == false) {
                            return 0;
                        }
                        return (int) getPiCode();
                    case RadioStandard.BAND_AM_HD:
                    case RadioStandard.BAND_FM_HD:
                        // TODO HD-Radioは実装時に検討する
                        return (int) (mSelector.getFirstId(ProgramSelector.IDENTIFIER_TYPE_HD_STATION_ID_EXT) & 0xFFFF);
                    case RadioStandard.BAND_DAB:
                        return (int) (mSelector.getSId());
                    default:
                        LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "UnSupported type = " + mSelector.getBand());
                        return 0;
                }
            } catch (IllegalArgumentException ex) {
                return 0;
            }
        }

        /**
         * 周波数の取得<BR>
         * Get frequency
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getFrequency-V01#
         * <p>
         * IllegalArgumentExceptionをcatchした場合や不正なBandの場合は0を返却する<BR>
         * If IllegalArgumentException is caught or Brand is incorrect, return "0".
         * @return 周波数(KHz)<BR>frequency(KHz)
         */
        public int getFrequency() {
            try {
                switch(mSelector.getBand()){
                    case RadioStandard.BAND_AM:
                    case RadioStandard.BAND_FM:
                    case RadioStandard.BAND_AM_HD:
                    case RadioStandard.BAND_FM_HD:
                        return (int) mSelector.getFirstId(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);
                    case RadioStandard.BAND_TI:
                        return (int) mSelector.getFirstId(ProgramSelector.IDENTIFIER_TYPE_VENDOR_TI_FREQUENCY);
                    case RadioStandard.BAND_DAB:
                        return (int) mSelector.getFirstId(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY);
                    default:
                        LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Not an AM/FM program");
                        return 0;
                }
            } catch (IllegalArgumentException ex) {
                LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Not an AM/FM program");
                return 0;
            }
        }

        /**
         * サブチャネル取得<BR>
         * Get Subchannel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getSubChannel-V01#
         * <p>
         * IllegalArgumentExceptionをcatchした場合、0を返却する<BR>
         * If IllegalArgumentException is caught, return "0".
         * @return サブチャネル({@link RadioStandard.HdRadioSubChannel})<BR>
         * Subchannel({@link RadioStandard.HdRadioSubChannel})
         */
        @SuppressWarnings("deprecation")
        public int getSubChannel() {
            try {
                return (int) mSelector.getFirstId(
                        ProgramSelector.IDENTIFIER_TYPE_HD_SUBCHANNEL) + 1;
            } catch (IllegalArgumentException ex) {
                // this is a normal behavior for analog AM/FM selector
                return 0;
            }
        }

        /**
         * PiCodeの取得<BR>
         * Get PI Code
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getPiCode-V01#
         * <p>
         * RDSを受信していない場合は0を返却する<BR>
         * If RDS is not received, return "0".
         * @return PiCode
         */
        public int getPiCode() {

            try {
                return (int) mSelector.getFirstId(
                        ProgramSelector.IDENTIFIER_TYPE_RDS_PI);
            } catch (IllegalArgumentException ex) {
                // NOP
            }

            if(mLogicalId == null) {
                return 0;
            }

            // mSelectorに入っていないケースを救うためにLogicalIdもチェックする(fail-safe)
            if(mLogicalId.getType() == ProgramSelector.IDENTIFIER_TYPE_RDS_PI) {
                return (int) mLogicalId.getValue();
            }

            return 0;
        }

        /**
         * PtyCodeの取得<BR>
         * Get Pty Code
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getPtyCode-V01#
         * <p>
         * RDSを受信していない場合は0を返却します
         * @return {@code true}受信済み
         * //TODO HD-Radioは実装時に検討する
         */
        public int getPtyCode() {
            if(mMetadata == null) {
                return RadioStandard.RDS_PTY_NONE;
            }
            try {
                switch(mSelector.getBand()){
                    case RadioStandard.BAND_AM:
                    case RadioStandard.BAND_TI:
                        return RadioStandard.RDS_PTY_NONE;
                    case RadioStandard.BAND_FM:
                        {
                            if(isRds() == false) {
                                return RadioStandard.RDS_PTY_NONE;
                            }

                            // PICode受信済みの場合RDSからGenreを取得する
                            int ptycode = mMetadata.getInt(RadioMetadata.METADATA_KEY_RDS_PTY);
                            if(ptycode != RadioStandard.RDS_PTY_NONE) {
                                return ptycode;
                            }

                            // RDSのPtyCodeが取得できない場合はRBDSから取得する
                            ptycode = mMetadata.getInt(RadioMetadata.METADATA_KEY_RBDS_PTY);
                            return ptycode;
                        }
                    case RadioStandard.BAND_DAB:
                        return mMetadata.getInt(RadioMetadata.METADATA_KEY_DAB_PTY);
                    case RadioStandard.BAND_AM_HD:
                    case RadioStandard.BAND_FM_HD:
                        return RadioStandard.RDS_PTY_NONE;
                    default:
                        LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "UnSupported type = " + mSelector.getBand());
                        return RadioStandard.RDS_PTY_NONE;
                }
            } catch (IllegalArgumentException ex) {
                return RadioStandard.RDS_PTY_NONE;
            }
        }

        /**
         * 規格共通のGenreを取得する<BR>
         * Get Genre
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getGenre-V01#
         * <p>
         * TODO HD-Radioは実装時に検討する
         * @return {@link RadioStandard.Genre}
         * @param ptyType   [in] ptyType
         */
        public int getGenre(@RadioStandard.PtyType int ptyType) {
            if(mMetadata == null) {
                return RadioStandard.GENRE_NONE;
            }
            try {
                switch(mSelector.getBand()){
                    case RadioStandard.BAND_AM:
                    case RadioStandard.BAND_TI:
                        return RadioStandard.GENRE_NONE;
                    case RadioStandard.BAND_FM:
                        {
                            if(isRds() == false) {
                                return RadioStandard.GENRE_NONE;
                            }

                            // PICode受信済みの場合RDSからGenreを取得する
                            int ptycode = mMetadata.getInt(RadioMetadata.METADATA_KEY_RDS_PTY);
                            if(ptycode != RadioStandard.RDS_PTY_NONE) {
                                return RadioStandard.getGenre(ptyType, ptycode);
                            }

                            // RDSのPtyCodeが取得できない場合はRBDSから取得する
                            ptycode = mMetadata.getInt(RadioMetadata.METADATA_KEY_RBDS_PTY);
                            return RadioStandard.getGenre(ptyType, ptycode);
                        }
                    case RadioStandard.BAND_DAB:
                        {
                            int ptycode = mMetadata.getInt(RadioMetadata.METADATA_KEY_DAB_PTY);
                            return RadioStandard.getGenre(ptyType, ptycode);
                        }
                    case RadioStandard.BAND_AM_HD:
                    case RadioStandard.BAND_FM_HD:
                        return RadioStandard.GENRE_NONE;
                    default:
                        LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "UnSupported type = " + mSelector.getBand());
                        return RadioStandard.GENRE_NONE;
                }
            } catch (IllegalArgumentException ex) {
                return RadioStandard.GENRE_NONE;
            }
        }

        /**
         * Service Nameの取得<BR>
         * Get Service Name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getServiceName-V01#
         * <p>
         * StationList/Preset等表示を留め得おく必要のある場所で使用すること<BR>
         * リアルタイムに表示更新が必要な場合は{@link RadioMetadata#METADATA_KEY_STATION_NAME}の値を使用すること<BR>
         * if a fixed value needs to be used some Names are changing in real time, The value of {@link RadioMetadata#METADATA_KEY_STATION_NAME} shall be used.
         * {@code FM} PSName<BR>
         * {@code HD-Radio} SIS<BR>
         * {@code DAB} ServiceLabel<BR>
         * //TODO HD-Radioは実装時に検討する
         */
        public String getServiceName() {
            if(mMetadata == null) {
                return "";
            }
            try {
                switch(mSelector.getBand()){
                    case RadioStandard.BAND_AM:
                    case RadioStandard.BAND_TI:
                        return "";
                    case RadioStandard.BAND_FM:
                        if(isRds() == false) {
                            return "";
                        }
                        String psName = mMetadata.getString(RadioMetadata.METADATA_KEY_RDS_PS);
                        if(psName != null) {
                            return psName;
                        }
                        return "";
                    case RadioStandard.BAND_DAB:
                        String serviceLabel = mMetadata.getString(RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME);
                        if(serviceLabel != null) {
                            return serviceLabel;
                        }
                        return "";
                    case RadioStandard.BAND_AM_HD:
                    case RadioStandard.BAND_FM_HD:
                        return "";
                    default:
                        LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "UnSupported type = " + mSelector.getBand());
                        return "";
                }
            } catch (IllegalArgumentException ex) {
                return "";
            }
        }

        /**
         * Service Name Shortの取得<BR>
         * Get Service Name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getServiceShortName-V01#
         * <p>
         * StationList/Preset等表示を留め得おく必要のある場所で使用すること<BR>
         * リアルタイムに表示更新が必要な場合は{@link RadioMetadata#METADATA_KEY_STATION_NAME}の値を使用すること<BR>
         * if a fixed value needs to be used some Names are changing in real time, The value of {@link RadioMetadata#METADATA_KEY_STATION_NAME} shall be used.
         * {@code FM} PSName<BR>
         * {@code HD-Radio} SIS<BR>
         * {@code DAB} ServiceLabel<BR>
         * //TODO HD-Radioは実装時に検討する
         */
        public String getServiceShortName() {
            if(mMetadata == null) {
                return "";
            }
            try {
                switch(mSelector.getBand()){
                    case RadioStandard.BAND_AM:
                    case RadioStandard.BAND_TI:
                        return "";
                    case RadioStandard.BAND_FM:
                        if(isRds() == false) {
                            return "";
                        }
                        String psName = mMetadata.getString(RadioMetadata.METADATA_KEY_RDS_PS);
                        if(psName != null) {
                            return psName;
                        }
                        return "";
                    case RadioStandard.BAND_DAB:
                        String serviceLabel = mMetadata.getString(RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME_SHORT);
                        if(serviceLabel != null) {
                            return serviceLabel;
                        }
                        return "";
                    case RadioStandard.BAND_AM_HD:
                    case RadioStandard.BAND_FM_HD:
                        return "";
                    default:
                        LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "UnSupported type = " + mSelector.getBand());
                        return "";
                }
            } catch (IllegalArgumentException ex) {
                return "";
            }
        }

        /**
         * Ensemble Nameの取得<BR>
         * Get Ensemble Name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getEnsembleName-V01#
         * <p>
         * Ensemble名の取得<BR>
         * Acquisition of Ensemble name<BR>
         * BandがDAB/DMB以外の場合は空を返却します<BR>
         * If Band is other than DAB / DMB, return empty
         * @return Ensemble Name
         */
        public String getEnsembleName() {
            if(mMetadata == null) {
                return "";
            }

            if(mSelector.getBand() != RadioStandard.BAND_DAB) {
                return "";
            }

            String ensembleName = mMetadata.getString(RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME);
            if(ensembleName != null) {
                return ensembleName;
            }
            return "";
        }
        /**
         * Ensemble Short Nameの取得<BR>
         * Get Ensemble Short Name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getEnsemblShorteName-V01#
         * <p>
         * EnsembleShortNameの取得
         * Acquisition of Ensemble Short name<BR>
         * BandがDAB/DMB以外の場合は空を返却します<BR>
         * If Band is other than DAB / DMB, return empty
         * @return Ensemble Short Name
         */
        public String getEnsemblShorteName() {
            if(mMetadata == null) {
                return "";
            }

            if(mSelector.getBand() != RadioStandard.BAND_DAB) {
                return "";
            }

            String ensembleName = mMetadata.getString(RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT);
            if(ensembleName != null) {
                return ensembleName;
            }
            return "";
        }
        /**
         * Ensemble Idの取得<BR>
         * Get Ensemble Id
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getEnsembleId-V01#
         * <p>
         * Ensemble Idの取得<BR>
         * Acquisition of Ensemble Id<BR>
         * BandがDAB/DMB以外の場合は0を返却します<BR>
         * If Band is other than DAB / DMB, return 0
         * @return Ensemble Id
         */
        public int getEnsembleId() {

            try {
                return (int) mSelector.getFirstId(
                        ProgramSelector.IDENTIFIER_TYPE_DAB_ENSEMBLE);
            } catch (IllegalArgumentException ex) {
                // NOP
            }

            return 0;
        }
        /**
         * Extended Country Codeの取得<BR>
         * Get Extended Country Code
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getExtendedCountryCode-V01#
         * <p>
         * Extended Country Codeの取得<BR>
         * Acquisition of Extended Country Code<BR>
         * BandがDAB/DMB以外の場合は0を返却します<BR>
         * If Band is other than DAB / DMB, return 0
         * @return Extended Country Code
         */
        public int getExtendedCountryCode() {

            int ecc = (int)mSelector.getEcc();
            if(ecc != 0) {
                return ecc;
            }

            if(mLogicalId == null) {
                return 0;
            }

            // mSelectorに入っていないケースを救うためにLogicalIdもチェックする(fail-safe)
            return (int)ProgramSelector.getEccFromIdentifier(mLogicalId);
        }
        /**
         * SCIdSの取得<BR>
         * Get SCIdS
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getSCIdS-V01#
         * <p>
         * SCIdSの取得<BR>
         * Acquisition of SCIdS<BR>
         * この値が0の場合はPrimary Componentであること示しています<BR>
         * When this value is 0, it indicates that it is a Primary Component<BR>
         * BandがDAB/DMB以外の場合は0を返却します<BR>
         * If Band is other than DAB / DMB, return 0
         * @return SCIdS
         */
        public int getSCIdS() {

            int sCIdS = (int)mSelector.getSCIdS();
            if(sCIdS != 0) {
                return sCIdS;
            }

            if(mLogicalId == null) {
                return 0;
            }

            // mSelectorに入っていないケースを救うためにLogicalIdもチェックする(fail-safe)
            return (int)ProgramSelector.getSCIdSFromIdentifier(mLogicalId);
        }

        /**
         * SCIdSの種別取得<BR>
         * Get SCIdS type
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getDabSCIdSType-V01#
         * <p>
         * コンポーネントの種別を返却します。<BR>
         * Returns the component type.<BR>
         * このAPIを使用することでPrimaryとSecondaryのどちらのコンポーネントなのかの特定とPrimary ComponentにSecondary Componentが含まれているかを判断するために使用します。<BR>
         * By using this API it is used to determine whether it is a component of Primary or Secondary and whether Secondary Component is included in Primary Component.
         * @return {@link RadioStandard.DabSCIdSType}
         */
        public @RadioStandard.DabSCIdSType int getDabSCIdSType() {

            // SCIdSをSelectorから取得
            int sCIdS = (int)mSelector.getSCIdS();
            if(sCIdS == 0) {

                if(mLogicalId == null) {
                    return RadioStandard.DAB_SCIDS_TYPE_PRIMARY;
                }

                // mSelectorに入っていないケースを救うためにLogicalIdもチェックする(fail-safe)
                sCIdS = (int)ProgramSelector.getSCIdSFromIdentifier(mLogicalId);
            }

            switch (sCIdS) {
                case 0:
                    // SecondaryComponentを保持しているかを確認
                    boolean flgHasSecondary = mSelector.hasSecondaryComponent();
                    if(flgHasSecondary == false) {

                        // mSelectorに入っていないケースを救うためにLogicalIdもチェックする(fail-safe)
                        flgHasSecondary = ProgramSelector.hasSecondaryComponentFromIdentifier(mLogicalId);
                    }

                    // SecondaryComponentを持つPrimaryComponentは別定義を返却
                    if(flgHasSecondary == true) {
                        return RadioStandard.DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY;
                    } else {
                        return RadioStandard.DAB_SCIDS_TYPE_PRIMARY;
                    }
                default:
                    return sCIdS;
            }
        }

        /**
         * PrimaryComponentのServiceIdを取得<BR>
         * Get ServiceId of PrimaryComponent
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getPrimaryServiceId-V01#
         * <p>
         * DABでない場合はエクセプションを返却する<BR>
         * If it is not DAB, we will return the exception
         * @return ServiceId of PrimaryComponent
         * @throws UnsupportedOperationException Band other than DAB
         */
        public ServiceId getPrimaryServiceId() {

            // PrimaryのSelectorを取得
            ProgramSelector primarySelector = ProgramSelector.createPrimaryComponentSelector(mSelector);
            if(primarySelector == null) {

                if(mPhysicalId == null) {
                    throw new UnsupportedOperationException("ProgramInfo is notSupport : PhysicalId is null");
                }

                if(mLogicalId == null) {
                    throw new UnsupportedOperationException("ProgramInfo is notSupport : LogicalId is null");
                }

                // mSelectorに入っていないケースを救うためにProgramInfoの情報もチェックする(fail-safe)
                primarySelector = ProgramSelector.createPrimaryComponentSelectorFromProgramInfo(
                    mSelector.getBand(),
                    mPhysicalId,
                    mLogicalId);
                if(primarySelector == null) {
                    throw new UnsupportedOperationException("ProgramInfo is notSupport");
                }
            }

            // SelectorをServiceIdに変換
            ServiceId primaryServiceId = ServiceId.createSelectorServiceId(primarySelector);

            return primaryServiceId;
        }

        /**
         * 放送局受信状態取得<BR>
         * Get Broadcast station reception status
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-isTuned-V01#
         * @return 放送局受信状態(true：有効な放送局選局中 / false：放送未受<BR>
         * broadcast station reception status(true: receivable broadcast station is tuned / false: broadcast station is not received.)
         */
        public boolean isTuned() {
            return (mBroadcastInfoFlags & BROADCASTINFO_FLAG_TUNED) != 0;
        }

        /**
         * 受信放送ステレオ状態取得<BR>
         * Get receiving broadcast Stereo status
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-isStereo-V01#
         * @return 受信放送ステレオ状態(true：ステレオ / false：モノラル)<BR>
         * receiving broadcast Stereo status(true: Stereo/ false: monaural)
         */
        public boolean isStereo() {
            return (mBroadcastInfoFlags & BROADCASTINFO_FLAG_STEREO) != 0;
        }

        /**
         * 受信放送デジタル放送状態取得<BR>
         * Get digital broadcast reception status
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-isDigital-V01#
         * <p>
         * HD-RadioなどDigital情報を受信している場合、Trueが返却されます<BR>
         * If digital information like HD-Radio etc. is receiving, True is returned.
         * @return 受信放送デジタル放送状態(true：デジタル / false：アナログ)<BR>
         * Digital broadcast reception status(true: digital / false: Analog)
         */
        public boolean isDigital() {
            ProgramSelector.Identifier id = mLogicalId;
            if (id == null) {
                id = mSelector.getPrimaryId();
            }

            int type = id.getType();
            return (type != ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY
                && type != ProgramSelector.IDENTIFIER_TYPE_RDS_PI
                && type != ProgramSelector.IDENTIFIER_TYPE_VENDOR_TI_FREQUENCY);
        }

        /**
         * ライブストリーム放送判定<BR>
         * Judging live stream broadcast
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-isLive-V01#
         * @return ライブストリーム放送状態(true：ライブストリーム放送中 / false：ライブストリーム未放送)<BR>
         * live stream broadcast status(true: live stream on air / false: live stream not on air)
         */
        public boolean isLive() {
            return (mBroadcastInfoFlags & BROADCASTINFO_FLAG_LIVE) != 0;
        }

        /**
         * 受信可否判定<BR>
         * Judging signal availability
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-isMuted-V01#
         * <p>
         * 受信状態等の悪化により音声が出力できない場合、Trueが返却されます<BR>
         * If Audio is not output due to poor signal reception status, True is returned.
         * @return 受信可否状態(true：ライブストリーム未再生 / false：ライブストリーム再生中)<BR>
         * signal reception status(true: live stream non-replay / false: live stream play)
         */
        public boolean isMuted() {
            return (mBroadcastInfoFlags & BROADCASTINFO_FLAG_MUTED) != 0;
        }

        /**
         * TA送信状態判定(TP)<BR>
         * Judging TA transmission status(TP)
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-isTrafficProgram-V01#
         * @return TA送信状態(true：TA送信あり / false：TA送信なし)<BR>
         * TA Transmission status(true:TA transmission / false: No TA Transmission )
         */
        public boolean isTrafficProgram() {
            return (mBroadcastInfoFlags & BROADCASTINFO_FLAG_TRAFFIC_PROGRAM) != 0;
        }

        /**
         * TAアクティブ状態判定(TA)<BR>
         * Judging TA Active status(TA)
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-isTrafficAnnouncementActive-V01#
         * @return TAアクティブ状態(true：TAアクティブ / false：TA非アクティブ)<BR>
         * TA Active status(true: TA Active / false: TA inactive
         */
        public boolean isTrafficAnnouncementActive() {
            return (mBroadcastInfoFlags & BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT) != 0;
        }

        /**
         * ServiceLinking状態判定<BR>
         * Judging ServiceLink Status
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-isServiceLink-V01#
         * <p>
         * サービスは代替ステーションとリンクしているか？<BR>
         * Is Service in Linking with Alternative Station？
         * @return true / false
         */
        public boolean isServiceLink() {

            if((mBroadcastInfoFlags & BROADCASTINFO_FLAG_MASK_SERVICE_LINK) != 0) {
                return true;
            } else {
                return false;
            }
        }

        /**
         * DABとLink状態か？<BR>
         * Judging DabLink Status
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-isDabLink-V01#
         * <p>
         * サービスはDABとリンクしているか？<BR>
         * Is the service Linking to DAB？
         * @return true / false
         */
        public boolean isDabLink() {

            if((mBroadcastInfoFlags & BROADCASTINFO_FLAG_MASK_DAB_LINK) != 0) {
                return true;
            } else {
                return false;
            }
        }

        /**
         * FMとLink状態か？<BR>
         * Judging FmLink Status
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-isFmLink-V01#
         * <p>
         * サービスはFMとリンクしているか？<BR>
         * Is the service Linking to FM？
         * @return true / false
         */
        public boolean isFmLink() {

            if((mBroadcastInfoFlags & BROADCASTINFO_FLAG_MASK_FM_LINK) != 0) {
                return true;
            } else {
                return false;
            }
        }

        /**
         * ServiceLink状態の取得<BR>
         * Get ServiceLink
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getServiceLinkStatus-V01#
         * @return status
         */
        public int getServiceLinkStatus() {
            return (mBroadcastInfoFlags & BROADCASTINFO_FLAG_MASK_SERVICE_LINK);
        }

        /**
         * 放送局情報ビットの取得<BR>BroadcastinfoFlag
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getBroadcastInfoFlags-V01#
         * <p>
         * このAPIはログのために用意されています<BR>
         * This API is provided for logging
         * @return 放送局情報ビット({@link BroadcastinfoFlag})
         * for framework use only
         */
        public int getBroadcastInfoFlags() {
            return mBroadcastInfoFlags;
        }

        /**
         * RDSを受信しているか？
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-isRds-V01#
         * @return {@code true}受信
         * {@code false}未受信
         */
        public boolean isRds() {

            // Selectorの中にIDENTIFIER_TYPE_RDS_PIが存在すればRDSありとする
            try {
                mSelector.getFirstId(ProgramSelector.IDENTIFIER_TYPE_RDS_PI);
                return true;
            } catch (IllegalArgumentException ex) {
                // NOP
            }

            // LogicalIdが存在しない場合はRDSなしにする
            if(mLogicalId == null) {
                return false;
            }

            // mSelectorに入っていないケースを救うためにLogicalIdもチェックする(fail-safe)
            if(mLogicalId.getType() == ProgramSelector.IDENTIFIER_TYPE_RDS_PI) {
                return true;
            }

            // SelectorおよびLogicalIdが存在しない場合はRDSなしにする
            return false;
        }

        /**
         * 受信強度取得<BR>
         * Get signal strength level
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getSignalStrength-V01#
         * @return 受信強度(0(信号なし)～100(優秀))<BR>
         * signal strength level(0(no signal)-100(excellent))
         */
        public int getSignalStrength() {
            return mSignalQuality;
        }

        /**
         * 現在受信中のメタデータ取得<BR>
         * Get the current receiving metadata
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getMetadata-V01#
         * @return 現在受信中のメタデータ<BR>
         * current receiving metadata
         */
        public RadioMetadata getMetadata() {
            return mMetadata;
        }

        /**
         * ベンダー特有情報取得<BR>
         * Get Vendor specific information
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-getVendorInfo-V01#
         * <p>
         * ベンダー固有の拡張情報はこの値から取得する<BR>
         * Get Vendor specific information from this value
         * @return ベンダー特有情報<BR>
         * Vendor specific information
         */
        public @NonNull Map<String, String> getVendorInfo() {
            return mVendorInfo;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-ProgramInfo-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>
         * Parcel stored data
         */
        private ProgramInfo(Parcel in) {
            mSelector = Objects.requireNonNull(in.readTypedObject(ProgramSelector.CREATOR));
            mLogicalId = in.readTypedObject(ProgramSelector.Identifier.CREATOR);
            mPhysicalId = in.readTypedObject(ProgramSelector.Identifier.CREATOR);
            mServiceLinkId = in.createTypedArrayList(ProgramSelector.Identifier.CREATOR);
            mBroadcastInfoFlags = in.readInt();
            mSignalQuality = in.readInt();
            mMetadata = in.readTypedObject(RadioMetadata.CREATOR);
            mVendorInfo = RadioUtils.stringMapFromParcel(in);
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<ProgramInfo> CREATOR
                = new Parcelable.Creator<ProgramInfo>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public ProgramInfo createFromParcel(Parcel in) {
                return new ProgramInfo(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public ProgramInfo[] newArray(int size) {
                return new ProgramInfo[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel Data Writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeTypedObject(mSelector, flags);
            dest.writeTypedObject(mLogicalId, flags);
            dest.writeTypedObject(mPhysicalId, flags);
            RadioUtils.writeParcelToTypedCollection(dest, mServiceLinkId);
            dest.writeInt(mBroadcastInfoFlags);
            dest.writeInt(mSignalQuality);
            dest.writeTypedObject(mMetadata, flags);
            RadioUtils.parcelToStringMap(dest, mVendorInfo);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return the included object type
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-toString-V01#
         * @return 生成したログ用文字列<BR>
         * Charactor string for log generated,
         * //TODO HD-Radioは実装時に検討する
         */
        @Override
        public String toString() {
            switch(mSelector.getBand()){
                case RadioStandard.BAND_FM:
                {
                    if(isRds() == true) {
                        return "PInfo"
                                + " [Band=" + mSelector.getBand()
                                + ", L=" + Objects.toString(mLogicalId)
                                + ", P=" + Objects.toString(mPhysicalId)
                                + ", Links=" + mServiceLinkId.size()
                                + ", SigQ=" + mSignalQuality
                                + ", Flg=" + mBroadcastInfoFlags
                                + ", Link=" + getServiceLinkStatus()
                                + ", Name=" + getServiceName()
                                + ", PI=" + getBroadcastId()
                                + ", Pty=" + getPtyCode()
                                + "]";
                    }
                    return "PInfo"
                            + " [Band=" + mSelector.getBand()
                            + ", L=" + Objects.toString(mLogicalId)
                            + ", P=" + Objects.toString(mPhysicalId)
                            + ", Links=" + mServiceLinkId.size()
                            + ", SigQ=" + mSignalQuality
                            + ", Flg=" + mBroadcastInfoFlags
                            + "]";
                }
                case RadioStandard.BAND_DAB:
                {
                    return "PInfo"
                            + " [Band=" + mSelector.getBand()
                            + ", L=" + Objects.toString(mLogicalId)
                            + ", P=" + Objects.toString(mPhysicalId)
                            + ", Links=" + mServiceLinkId.size()
                            + ", SigQ=" + mSignalQuality
                            + ", Flg=" + mBroadcastInfoFlags
                            + ", Link=" + getServiceLinkStatus()
                            + ", Name=" + getServiceName()
                            + ", SId=" + getBroadcastId()
                            + ", EId=" + getEnsembleId()
                            + ", Pty=" + getPtyCode()
                            + "]";
                }
                case RadioStandard.BAND_AM:
                case RadioStandard.BAND_TI:
                case RadioStandard.BAND_AM_HD:
                case RadioStandard.BAND_FM_HD:
                default:
                {
                    return "PInfo"
                        + " [Band=" + mSelector.getBand()
                        + ", L=" + Objects.toString(mLogicalId)
                        + ", P=" + Objects.toString(mPhysicalId)
                        + ", Links=" + mServiceLinkId.size()
                        + ", SigQ=" + mSignalQuality
                        + ", Flg=" + mBroadcastInfoFlags
                        + "]";
                }
            }
        }

        /**
         * ハッシュコード生成<BR>
         * Hash Code Generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-hashCode-V01#
         * @return 生成したハッシュコード<BR>
         * Hash code generated
         */
        @Override
        public int hashCode() {
            return Objects.hash(mSelector, mLogicalId, mPhysicalId,
                mServiceLinkId, mBroadcastInfoFlags, mSignalQuality, mMetadata, mVendorInfo);
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object Equivalence Check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-equals-V01#
         * @return オブジェクト等価チェック結果<BR>
         * Object Equivalence Check result
         * @param obj   [in] オブジェクト<BR>[in] object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            ProgramInfo other = (ProgramInfo) obj;

            if (!Objects.equals(mSelector, other.mSelector)) {
                return false;
            }
            if (!Objects.equals(mLogicalId, other.mLogicalId)) {
                return false;
            }
            if (!Objects.equals(mPhysicalId, other.mPhysicalId)) {
                return false;
            }
            if (!Objects.equals(mServiceLinkId, other.mServiceLinkId)) {
                return false;
            }
            if (mBroadcastInfoFlags != other.mBroadcastInfoFlags) {
                return false;
            }
            if (mSignalQuality != other.mSignalQuality) {
                return false;
            }
            if (!Objects.equals(mMetadata, other.mMetadata)) {
                return false;
            }
            if (!Objects.equals(mVendorInfo, other.mVendorInfo)) {
                return false;
            }

            return true;
        }

        /**
         * clone
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ProgramInfo-cloneInstance-V01#
         * @return ProgramInfo
         */
        public ProgramInfo cloneInstance() {
            return new ProgramInfo(
                mSelector, mLogicalId, mPhysicalId, mServiceLinkId, mBroadcastInfoFlags, mSignalQuality, mMetadata, mVendorInfo);
        }
    }

    /**
     * Service識別クラス<BR>
     * Service Identification Class
     */
    public static class ServiceId implements Parcelable {

        /** WaveBand({@link RadioStandard.Band}) */
        private final int   mBand;
        /**
         * 論理Id <BR>
         * LogicalId
         */
        private final long  mLogicalId;
        /**
         * 論理Id種別({@link ProgramSelector.IdentifierType})<BR>
         * Logical ID Type({@link ProgramSelector.IdentifierType})
         */
        private final int   mLogicalIdType;
        /**
         * 物理Id<BR>
         * PhysicalId
         */
        private final long  mPhysicalId;
        /**
         * 物理Id種別({@link ProgramSelector.IdentifierType}) <BR>
         * PhysicalIdType({@link ProgramSelector.IdentifierType})
         */
        private final int   mPhysicalIdType;

        /**
         * コンストラクタ<BR>constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-ServiceId-V01#
         * <p>
         * Service識別情報<BR>
         * Service Identification information<BR>
         * この情報を使用するとHALはServiceを特定することが可能<BR>
         * This information enables HAL to identify Service
         * @param band              [in] Waveband({@link RadioStandard.Band})
         * @param logicalId         [in] 論理Id <BR>[in]Logical Id
         * @param logicalIdType     [in] 論理Id種別({@link ProgramSelector.IdentifierType})<BR>[in]Logical Id Type({@link ProgramSelector.IdentifierType})
         * @param physicalId        [in] 物理Id<BR>[in]Physical Id
         * @param physicalIdType    [in] 物理Id種別({@link ProgramSelector.IdentifierType})<BR>[in]Physical Id Type({@link ProgramSelector.IdentifierType})
         */
        public ServiceId(
            @RadioStandard.Band int band,
            long logicalId, @ProgramSelector.IdentifierType int logicalIdType,
            long physicalId, @ProgramSelector.IdentifierType int physicalIdType){
                mBand = band;
                mLogicalId = logicalId;
                mLogicalIdType = logicalIdType;
                mPhysicalId = physicalId;
                mPhysicalIdType = physicalIdType;
        }

        /**
         * 周波数情報からServiceIdを作成
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-createFrequencyServiceId-V01#
         * @param band       [in] {@link RadioStandard.Band}
         * @param frequency  [in] frequency(KHz)
         * @param subChannel    [in] HD Radio subchannel({@link RadioStandard.HdRadioSubChannel})
         */
        @SuppressWarnings("deprecation")
        public static ServiceId createFrequencyServiceId(
            @RadioStandard.Band int band, int frequency, @RadioStandard.HdRadioSubChannel int subChannel) {

                long logicalId = 0;
                long physicalId = (long)frequency;
                @ProgramSelector.IdentifierType int logicalIdType = ProgramSelector.IDENTIFIER_TYPE_INVALID;
                @ProgramSelector.IdentifierType int physicalIdType;

                switch (band){
                    case RadioStandard.BAND_AM:
                    case RadioStandard.BAND_FM:
                        physicalIdType = ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY;
                        break;
                    case RadioStandard.BAND_DAB:
                        physicalIdType = ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY;
                        break;
                    case RadioStandard.BAND_TI:
                        physicalIdType = ProgramSelector.IDENTIFIER_TYPE_VENDOR_TI_FREQUENCY;
                        break;
                    case RadioStandard.BAND_AM_HD:
                    case RadioStandard.BAND_FM_HD:
                        physicalIdType = ProgramSelector.IDENTIFIER_TYPE_HD_STATION_ID_EXT;
                        break;
                    default:
                        //フェールセーフとしてdefaultもIDENTIFIER_TYPE_AMFM_FREQUENCYに設定
                        physicalIdType = ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY;
                        break;
                }

                if((band == RadioStandard.BAND_FM_HD) || (band == RadioStandard.BAND_AM_HD)) {
                    if(RadioStandard.HDRADIO_SUBCHANNEL_OFF != subChannel){
                        logicalIdType = ProgramSelector.IDENTIFIER_TYPE_HD_SUBCHANNEL;

                        // HD-RadioのSubChannelは0オリジンなので-1する
                        logicalId = logicalId - 1;
                    }
                }

                return new ServiceId(band, logicalId, logicalIdType, physicalId, physicalIdType);
        }

        /**
         * ProgramSelectorからServiceIdを作成
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-createSelectorServiceId-V01#
         * @param selector  [in] ProgramSelector
         */
        public static ServiceId createSelectorServiceId(@NonNull ProgramSelector selector) {

            ProgramSelector.Identifier physical = selector.getPrimaryId();
            ProgramSelector.Identifier logical = selector.getSecondaryIds()[0];

            return new ServiceId(selector.getBand(), logical.getValue(), logical.getType(), physical.getValue(), physical.getType());
        }

        /**
         * Wavebandの取得<BR>
         * Get Waveband
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-getBand-V01#
         * @return Waveband種別<BR>Waveband type
         */
        public int getBand(){
            return mBand;
        }


        /**
         * 論理Id<BR>
         * LogicalId
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-getLogicalId-V01#
         * @return 論理Id<BR>LogicalId
         */
        public long getLogicalId(){
            return mLogicalId;
        }

        /**
         * 論理Id種別の取得<BR>
         * Get Logical Id Type
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-getLogicalIdType-V01#
         * @return 論理Id種別({@link ProgramSelector.IdentifierType})<BR>
         * Logical Id Type({@link ProgramSelector.IdentifierType})
         */
        public @ProgramSelector.IdentifierType int getLogicalIdType(){
            return mLogicalIdType;
        }

        /**
         * 物理Id<BR>
         * Pysical Id
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-getPhysicalId-V01#
         * @return 物理Id<BR>
         * Physical Id
         */
        public long getPhysicalId(){
            return mPhysicalId;
        }

        /**
         * 物理Id種別の取得<BR>
         * Get Physical Id Type
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-getPhysicalIdType-V01#
         * @return 物理Id種別({@link ProgramSelector.IdentifierType})<BR>
         * PhysicalId Type({@link ProgramSelector.IdentifierType})
         */
        public @ProgramSelector.IdentifierType int getPhysicalIdType(){
            return mPhysicalIdType;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-ServiceId-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>
         * Parcel stored data
         */
        private ServiceId(Parcel in) {
            mBand = in.readInt();
            mLogicalId = in.readLong();
            mLogicalIdType = in.readInt();
            mPhysicalId = in.readLong();
            mPhysicalIdType = in.readInt();
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<ServiceId> CREATOR
                = new Parcelable.Creator<ServiceId>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public ServiceId createFromParcel(Parcel in) {
                return new ServiceId(in);
            }

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-newArray-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public ServiceId[] newArray(int size) {
                return new ServiceId[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel Data Writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR>Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mBand);
            dest.writeLong(mLogicalId);
            dest.writeInt(mLogicalIdType);
            dest.writeLong(mPhysicalId);
            dest.writeInt(mPhysicalIdType);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return the included object type
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-toString-V01#
         * @return 生成したログ用文字列<BR>
         * Charactor string for log generated,
         */
        @Override
        public String toString() {
            return "ServiceId [mBand=" + mBand
            + ", mLogicalId=" + mLogicalId
            + ", mLogicalIdType=" + mLogicalIdType
            + ", mPhysicalId=" + mPhysicalId
            + ", mPhysicalIdType=" + mPhysicalIdType + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash Code Generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-hashCode-V01#
         * @return 生成したハッシュコード<BR>
         * Hash code generated
         */
        @Override
        public int hashCode() {
            return Objects.hash(mBand, mLogicalId, mLogicalIdType, mPhysicalId, mPhysicalIdType);
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object Equivalence Check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-ServiceId-equals-V01#
         * @return オブジェクト等価チェック結果<BR>
         * Object Equivalence Check result
         * @param obj   [in] オブジェクト<BR>[in] object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            ServiceId other = (ServiceId) obj;

            if(mBand != other.getBand()){
                return false;
            }
            if(mLogicalId != other.getLogicalId()){
                return false;
            }
            if(mLogicalIdType != other.getLogicalIdType()){
                return false;
            }
            if(mPhysicalId != other.getPhysicalId()){
                return false;
            }
            if(mPhysicalIdType != other.getPhysicalIdType()){
                return false;
            }

            return true;
        }
    }

    /**
     * バリアントコードクラス<BR>
     * Variant Code class
     */
    public static class VariantCoding implements Parcelable {
        /** AM */
        private final RadioManager.AmBandDescriptor   mAm;
        /** FM */
        private final RadioManager.FmBandDescriptor   mFm;
        /** DAB */
        private final RadioManager.DabBandDescriptor  mDab;

        /**
         * コンストラクタ<BR>
         * constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-VariantCoding-V01#
         * <p>
         * バリアントコード情報<BR>
         * Variant Code Information
         * @param am        [in] AM
         * @param fm        [in] FM
         * @param dab       [in] DAB
         */
        public VariantCoding(
            RadioManager.AmBandDescriptor am,
            RadioManager.FmBandDescriptor fm,
            RadioManager.DabBandDescriptor dab
        ){
            mAm = am;
            mFm = fm;
            mDab = dab;
        }

        /**
         * AMの取得<BR>
         * Get AM
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-getAm-V01#
         * @return AM
         */
        public RadioManager.AmBandDescriptor getAm(){
            return mAm;
        }

        /**
         * FMの取得<BR>
         * Get FM
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-getFm-V01#
         * @return FM
         */
        public RadioManager.FmBandDescriptor getFm(){
            return mFm;
        }

        /**
         * DABの取得<BR>
         * Get DAB
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-getDab-V01#
         * @return DAB
         */
        public RadioManager.DabBandDescriptor getDab(){
            return mDab;
        }

        /**
         * Bandチェック
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-isSupportedBand-V01#
         * <p>
         * 有効なBandかチェックする<BR>
         * 仕向けにより有効なBandかこの関数を使ってチェックすること
         * <p>
         * Trace tag #SRC-IF-RAD-isSupportedBand-V01#
         * @return {@code true}
         * {@code false}
         * @param band  [in] {@link RadioStandard.Band}
         */
        public boolean isSupportedBand(@RadioStandard.Band int band){
            switch(band) {
                case RadioStandard.BAND_AM:
                {
                    return mAm.isSupported();
                }
                case RadioStandard.BAND_AM_HD:
                {
                    // Bandが有効かつHD-Radio有効な場合にのみ有効
                    if(mAm.isSupported() == true){
                        return mAm.isHdRadioSupport();
                    }
                    return false;
                }
                case RadioStandard.BAND_TI:
                {
                    // Bandが有効かつTI有効な場合にのみ有効
                    if(mAm.isSupported() == true){
                        return mAm.isTiSupport();
                    }
                    return false;
                }
                case RadioStandard.BAND_FM:
                {
                    return mFm.isSupported();
                }
                case RadioStandard.BAND_FM_HD:
                {
                    // Bandが有効かつHD-Radio有効な場合にのみ有効
                    if(mFm.isSupported() == true){
                        return mFm.isHdRadioSupport();
                    }
                    return false;
                }
                case RadioStandard.BAND_DAB:
                    return mDab.isSupported();
                case RadioStandard.BAND_OFF:
                    // Band OFFは常に有効
                    return true;
                default:
                    return false;
            }
        }

        /**
         * 周波数チェック
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-isSupportedFrequency-V01#
         * <p>
         * 周波数、サブチャンネルの値が有効かチェックする<BR>
         * 仕向けにより有効な周波数が異なるためこの関数を使ってチェックすること
         * <p>
         * Trace tag #SRC-IF-RAD-isSupportedFrequency-V01#
         * @return {@code true}
         * {@code false}
         * @param band       [in] {@link RadioStandard.Band}
         * @param frequency  [in] frequency(KHz)
         */
        public boolean isSupportedFrequency(@RadioStandard.Band int band, int frequency){
            switch(band){
                case RadioStandard.BAND_AM_HD:
                case RadioStandard.BAND_AM:
                case RadioStandard.BAND_TI:
                    return mAm.checkSupportedFrequency(frequency);
                case RadioStandard.BAND_FM:
                case RadioStandard.BAND_FM_HD:
                return mFm.checkSupportedFrequency(frequency);
                case RadioStandard.BAND_DAB:
                return mDab.checkSupportedFrequency(frequency);
                case RadioStandard.BAND_OFF:
                default:
                    return false;
            }
        }

        /**
         * SubChannelをサポートしているか？
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-isSupportedSubChannel-V01#
         * <p>
         * SubChannelが有効なチェックする
         * <p>
         * Trace tag #SRC-IF-RAD-isSupportedSubChannel-V01#
         * @return {@code true} 有効
         * {@code false} 無効
         * @param band  [in] {@link RadioStandard.Band}
         */
        boolean isSupportedSubChannel(@RadioStandard.Band int band) {
            switch(band){
                case RadioStandard.BAND_AM_HD:
                case RadioStandard.BAND_AM:
                case RadioStandard.BAND_TI:
                    return mAm.isHdRadioSupport();
                case RadioStandard.BAND_FM:
                case RadioStandard.BAND_FM_HD:
                    return mFm.isHdRadioSupport();
                case RadioStandard.BAND_DAB:
                case RadioStandard.BAND_OFF:
                default:
                    return false;
            }
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-VariantCoding-2-V01#
         * @param in Parcelオブジェクト<BR> in Parcel Object
         */
        private VariantCoding(Parcel in) {
            mAm = in.readTypedObject(RadioManager.AmBandDescriptor.CREATOR);
            mFm = in.readTypedObject(RadioManager.FmBandDescriptor.CREATOR);
            mDab = in.readTypedObject(RadioManager.DabBandDescriptor.CREATOR);
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<VariantCoding> CREATOR
                = new Parcelable.Creator<VariantCoding>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public VariantCoding createFromParcel(Parcel in) {
                return new VariantCoding(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public VariantCoding[] newArray(int size) {
                return new VariantCoding[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel data writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest  [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeTypedObject(mAm, flags);
            dest.writeTypedObject(mFm, flags);
            dest.writeTypedObject(mDab, flags);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object Type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return the included object type.
         * @return 0固定<BR>0 fixed
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する<BR>
         * Generate the charactor strings for log from the member variables.
         * @return 生成したログ用文字列<BR>
         * charactor string for log generated.
         */
        @Override
        public String toString() {
            return "VariantCoding"
                    + " [mAm=" + Objects.toString(mAm)
                    + ", mFm=" + Objects.toString(mFm)
                    + ", mDab=" + Objects.toString(mDab)
                    + "]";

        }

        /**
         * ハッシュコード生成<BR>
         * Hash code generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from member  variable
         * @return 生成したハッシュコード<BR>
         * Hash code generated.
         */
        @Override
        public int hashCode() {
            return Objects.hash(mAm, mFm, mDab);
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object equivalence check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-VariantCoding-equals-V01#
         * @return オブジェクト等価チェック結果<BR>
         * @return object equivalence check result
         * @param obj   [in] オブジェクト<BR>[in] Object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            VariantCoding other = (VariantCoding) obj;
            if (!Objects.equals(mAm, other.getAm())) {
                return false;
            }
            if (!Objects.equals(mFm, other.getFm())) {
                return false;
            }
            if (!Objects.equals(mDab, other.getDab())) {
                return false;
            }

            return true;
        }
    }

    /**
     * DiagFmSignalQuality
     */
    public static class DiagFmSignalQuality implements Parcelable {

        /** TypeTuner({@link RadioCommon.TunerType}) */
        private final int mTypeTuner;
        /** Frequency(KHz) */
        private final int mFrequency;
        /** Level */
        private final int mLevel;
        /** Multipath */
        private final int mMultipath;
        /** Usn */
        private final int mUsn;
        /** If */
        private final int mIfKHz;
        /** Bw */
        private final int mBw;
        /** Mod */
        private final int mMod;
        /** InputAgc */
        private final int mInputAgc;
        /** FeadbackAgc */
        private final int mFeadbackAgc;
        /** LevelMain */
        private final int mLevelMain;
        /** LevelSub */
        private final int mLevelSub;
        /** QLevel */
        private final int mQLevel;

        /**
         * コンストラクタ<BR>constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-DiagFmSignalQuality-V01#
         * <p>
         * DiagFmSignalQuality情報<BR>DiagFmSignalQuality information
         * この情報を使用するとHALはDiagFmSignalQualityを特定することが可能<BR>
         * this information enables HAL to identify DiagFmSignalQuality.
         * @param typeTuner          [in] TypeTuner({@link RadioCommon.TunerType}
         * @param frequency          [in] Frequency(KHz)
         * @param level              [in] Level
         * @param multipath          [in] Multipath
         * @param usn                [in] Usn
         * @param ifKHz              [in] IfKHz
         * @param bw                 [in] Bw
         * @param mod                [in] Mod
         * @param inputAgc           [in] InputAGC
         * @param feadbackAgc        [in] FeadAGC
         * @param levelMain          [in] LevelMain
         * @param levelSub           [in] LevelSub
         * @param qLevel             [in] QLevel
         */
        public DiagFmSignalQuality(@RadioCommon.TunerType int typeTuner, int frequency, int level, int multipath, int usn,
                                    int ifKHz, int bw, int mod, int inputAgc, int feadbackAgc, int levelMain,
                                    int levelSub, int qLevel)
        {
            mTypeTuner = typeTuner;
            mFrequency = frequency;
            mLevel = level;
            mMultipath = multipath;
            mUsn = usn;
            mIfKHz = ifKHz;
            mBw = bw;
            mMod = mod;
            mInputAgc = inputAgc;
            mFeadbackAgc = feadbackAgc;
            mLevelMain = levelMain;
            mLevelSub = levelSub;
            mQLevel = qLevel;
        }

        /**
         * TypeTunerの取得<BR>
         * Get TypeTuner
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getTypeTuner-V01#
         * @return TypeTuner({@link RadioCommon.TunerType}
         */
        public @RadioCommon.TunerType int getTypeTuner(){
            return mTypeTuner;
        }

        /**
         * Frequencyの取得<BR>
         * Get Frequency
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getFrequency-V01#
         * @return Frequency
         */
        public int getFrequency() {
            return mFrequency;
        }

        /**
         * Levelの取得<BR>
         * Get Level
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getLevel-V01#
         * @return Level
         */
        public int getLevel(){
            return mLevel;
        }

        /**
         * Multipathの取得<BR>
         * Get Multipath
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getMutipath-V01#
         * @return Multipath
         */
        public int getMutipath(){
            return mMultipath;
        }

        /**
         * Usnの取得<BR>
         * Get Usn
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getUsn-V01#
         * @return Usn
         */
        public int getUsn(){
            return mUsn;
        }

        /**
         * IfKHzの取得<BR>
         * Get IfKHz
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getIfKHz-V01#
         * @return ifKHz
         */
        public int getIfKHz(){
            return mIfKHz;
        }

        /**
         * Bwの取得<BR>
         * Get Bw
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getBw-V01#
         * @return Bw
         */
        public int getBw(){
            return mBw;
        }

        /**
         * Modの取得<BR>
         * Get Mod
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getMod-V01#
         * @return Mod
         */
        public int getMod(){
            return mMod;
        }

        /**
         * InputAGCの取得<BR>
         * Get inputAGC
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getInputAgc-V01#
         * @return InputAGC
         */
        public int getInputAgc(){
            return mInputAgc;
        }

        /**
         * FeadbackAGCの取得<BR>
         * Get FeadbackAGC
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getFeadbackAgc-V01#
         * @return FeadbackAGC
         */
        public int getFeadbackAgc(){
            return mFeadbackAgc;
        }

        /**
         * LevelMainの取得<BR>
         * Get LevelMain
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getLevelMain-V01#
         * @return LevelMain
         */
        public int getLevelMain(){
            return mLevelMain;
        }

        /**
         * LevelSubの取得<BR>
         * Get LevelSub
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getLevelSub-V01#
         * @return LevelSub
         */
        public int getLevelSub(){
            return mLevelSub;
        }

        /**
         * QLevelの取得<BR>
         * Get QLevel
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-getQLevel-V01#
         * @return QLevel
         */
        public int getQLevel(){
            return mQLevel;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-DiagFmSignalQuality-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private DiagFmSignalQuality(Parcel in) {
            mTypeTuner = in.readInt();
            mFrequency = in.readInt();
            mLevel = in.readInt();
            mMultipath = in.readInt();
            mUsn = in.readInt();
            mIfKHz = in.readInt();
            mBw = in.readInt();
            mMod = in.readInt();
            mInputAgc = in.readInt();
            mFeadbackAgc = in.readInt();
            mLevelMain = in.readInt();
            mLevelSub = in.readInt();
            mQLevel = in.readInt();
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
      public static final Parcelable.Creator<DiagFmSignalQuality> CREATOR
                = new Parcelable.Creator<DiagFmSignalQuality>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DiagFmSignalQuality createFromParcel(Parcel in) {
                return new DiagFmSignalQuality(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DiagFmSignalQuality[] newArray(int size) {
                return new DiagFmSignalQuality[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel data writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mTypeTuner);
            dest.writeInt(mFrequency);
            dest.writeInt(mLevel);
            dest.writeInt(mMultipath);
            dest.writeInt(mUsn);
            dest.writeInt(mIfKHz);
            dest.writeInt(mBw);
            dest.writeInt(mMod);
            dest.writeInt(mInputAgc);
            dest.writeInt(mFeadbackAgc);
            dest.writeInt(mLevelMain);
            dest.writeInt(mLevelSub);
            dest.writeInt(mQLevel);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * return the included object type
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * <p>
         * Generating the charactor strings for log
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する<BR>
         * Generate charactor strings for log  from member variable.
         * @return 生成したログ用文字列<BR>charactor string for log generated.
         */
        @Override
        public String toString() {
            return "DiagFmSignalQuality"
                    + " [mTuner=" + mTypeTuner
                    + ", mFreq=" + mFrequency
                    + ", mLv=" + mLevel
                    + ", mMultipath=" + mMultipath
                    + ", mUsn=" + mUsn
                    + ", mIfKHz=" + mIfKHz
                    + ", mBw=" + mBw
                    + ", mMod=" + mMod
                    + ", mInputAgc=" + mInputAgc
                    + ", mFeadbackAgc=" + mFeadbackAgc
                    + ", mLvMain=" + mLevelMain
                    + ", mLvSub=" + mLevelSub
                    + ", mQLv=" + mQLevel
                    + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash code generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from member variable.
         * @return 生成したハッシュコード
         * @return Hash code generated.
         */
        @Override
        public int hashCode() {
            return Objects.hash(mTypeTuner, mFrequency, mLevel, mMultipath, mUsn, mIfKHz, mBw, mMod, mInputAgc, mFeadbackAgc,
                                mLevelMain, mLevelSub, mQLevel);
        }

        /**
         * オブジェクト等価チェック
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagFmSignalQuality-equals-V01#
         * @return オブジェクト等価チェック結果
         * @param obj   [in] オブジェクト
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            DiagFmSignalQuality other = (DiagFmSignalQuality) obj;
            if (!Objects.equals(mTypeTuner, other.getTypeTuner())) {
                return false;
            }
            if (!Objects.equals(mFrequency, other.getFrequency())) {
                return false;
            }
            if (!Objects.equals(mLevel, other.getLevel())) {
                return false;
            }
            if (!Objects.equals(mMultipath, other.getMutipath())) {
                return false;
            }
            if (!Objects.equals(mIfKHz, other.getIfKHz())) {
                return false;
            }
            if (!Objects.equals(mBw, other.getBw())) {
                return false;
            }
            if (!Objects.equals(mMod, other.getMod())) {
                return false;
            }
            if (!Objects.equals(mInputAgc, other.getInputAgc())) {
                return false;
            }
            if (!Objects.equals(mFeadbackAgc, other.getFeadbackAgc())) {
                return false;
            }
            if (!Objects.equals(mLevelMain, other.getLevelMain())) {
                return false;
            }
            if (!Objects.equals(mLevelSub, other.getLevelSub())) {
                return false;
            }
            if (!Objects.equals(mQLevel, other.getQLevel())) {
                return false;
            }

            return true;
        }
    }

    /**
     * DiagAmSignalQuality
     */
    public static class DiagAmSignalQuality implements Parcelable {

        /** Frequency(KHz) */
        private final int mFrequency;
        /** level */
        private final int mLevel;
        /** adjacent */
        private final int mAdjacent;
        /** if */
        private final int mIfKHz;
        /** coChannel */
        private final int mCoChannel;
        /** Mod */
        private final int mMod;
        /** inputAgc */
        private final int mInputAgc;
        /** feadbackAgc */
        private final int mFeadbackAgc;

        /**
         * コンストラクタ<BR>constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-DiagAmSignalQuality-V01#
         * <p>
         * DiagAmSignalQuality情報<BR>
         * DiagAmSignalQuality information
         * この情報を使用するとHALはDiagAmSignalQualityを特定することが可能<BR>
         * This information enables HAL to identify DiagAmSignalWuality.
         * @param frequency          [in] Frequency(KHz)
         * @param level              [in] Level
         * @param adjacent           [in] Adjacent
         * @param ifKHz              [in] IfKHz
         * @param coChannel          [in] CoChannel
         * @param mod                [in] Mod
         * @param inputAgc           [in] InputAGC
         * @param feadbackAgc        [in] FeadbackAGC
         */
        public DiagAmSignalQuality(int frequency, int level, int adjacent, int ifKHz, int coChannel, int mod, int inputAgc, int feadbackAgc) {
            mFrequency = frequency;
            mLevel = level;
            mAdjacent = adjacent;
            mIfKHz = ifKHz;
            mCoChannel = coChannel;
            mMod = mod;
            mInputAgc = inputAgc;
            mFeadbackAgc = feadbackAgc;
        }

        /**
         * Frequencyの取得<BR>
         * Get Frequency
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-getFrequency-V01#
         * @return Frequency
         */
        public int getFrequency() {
            return mFrequency;
        }

        /**
         * Levelの取得<BR>
         * Get Level
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-getLevel-V01#
         * @return Level
         */
        public int getLevel(){
            return mLevel;
        }

        /**
         * Adjacentの取得<BR>
         * Get Adjacent
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-getAdjacent-V01#
         * @return Adjacent
         */
        public int getAdjacent(){
            return mAdjacent;
        }

        /**
         * IfKHzの取得<BR>
         * Get IfKHz
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-getIfKHz-V01#
         * @return IfKHz
         */
        public int getIfKHz(){
            return mIfKHz;
        }

        /**
         * CoChannelの取得<BR>
         * Get CoChannel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-getCoChannel-V01#
         * @return CoChannel
         */
        public int getCoChannel(){
            return mCoChannel;
        }

        /**
         * Modの取得<BR>
         * Get Mod
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-getMod-V01#
         * @return Mod
         */
        public int getMod(){
            return mMod;
        }

        /**
         * InputAGCの取得<BR>
         * Get InputAGC
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-getInputAgc-V01#
         * @return InputAGC
         */
        public int getInputAgc(){
            return mInputAgc;
        }

        /**
         * FeadbackAGCの取得<BR>
         * Get FeadbackAGC
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-getFeadbackAgc-V01#
         * @return FeadbackAGC
         */
        public int getFeadbackAgc(){
            return mFeadbackAgc;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-DiagAmSignalQuality-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private DiagAmSignalQuality(Parcel in) {
            mFrequency = in.readInt();
            mLevel = in.readInt();
            mAdjacent = in.readInt();
            mIfKHz = in.readInt();
            mCoChannel = in.readInt();
            mMod = in.readInt();
            mInputAgc = in.readInt();
            mFeadbackAgc = in.readInt();
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<DiagAmSignalQuality> CREATOR
                = new Parcelable.Creator<DiagAmSignalQuality>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DiagAmSignalQuality createFromParcel(Parcel in) {
                return new DiagAmSignalQuality(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DiagAmSignalQuality[] newArray(int size) {
                return new DiagAmSignalQuality[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Write Parcel data
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest  [in] Parcel保存データ<BR>[in] Parcel stored data
         * @param flags [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mFrequency);
            dest.writeInt(mLevel);
            dest.writeInt(mAdjacent);
            dest.writeInt(mIfKHz);
            dest.writeInt(mCoChannel);
            dest.writeInt(mMod);
            dest.writeInt(mInputAgc);
            dest.writeInt(mFeadbackAgc);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return the included object type
         * @return 0固定<BR>0 fixed
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する<BR>
         * Generate Charactor string for log from member variable
         * @return 生成したログ用文字列<BR>Charactor string for log generated
         */
        @Override
        public String toString() {
            return "DiagAmSignalQuality"
                    + " [mFreq=" + mFrequency
                    + ", mLv=" + mLevel
                    + ", mAdjacent=" + mAdjacent
                    + ", mIfKHz=" + mIfKHz
                    + ", mCoChannel=" + mCoChannel
                    + ", mMod=" + mMod
                    + ", mInputAgc=" + mInputAgc
                    + ", mFeadbackAgc=" + mFeadbackAgc
                    + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash Code Generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash Code from member variable
         * @return 生成したハッシュコード<BR>Hash Code generated
         */
        @Override
        public int hashCode() {
            return Objects.hash(
                mFrequency, mLevel, mAdjacent, mIfKHz, mCoChannel, mMod, mInputAgc, mFeadbackAgc
            );
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object Equivalence Check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAmSignalQuality-equals-V01#
         * @return オブジェクト等価チェック結果<BR>Obejct Equivalence Check Result
         * @param obj   [in] オブジェクト<BR>[in] object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            DiagAmSignalQuality other = (DiagAmSignalQuality) obj;
            if (!Objects.equals(mFrequency, other.getFrequency())) {
                return false;
            }
            if (!Objects.equals(mLevel, other.getLevel())) {
                return false;
            }
            if (!Objects.equals(mAdjacent, other.getAdjacent())) {
                return false;
            }
            if (!Objects.equals(mIfKHz, other.getIfKHz())) {
                return false;
            }
            if (!Objects.equals(mCoChannel, other.getCoChannel())) {
                return false;
            }
            if (!Objects.equals(mMod, other.getMod())) {
                return false;
            }
            if (!Objects.equals(mInputAgc, other.getInputAgc())) {
                return false;
            }
            if (!Objects.equals(mFeadbackAgc, other.getFeadbackAgc())) {
                return false;
            }

            return true;
        }
    }

    /**
     * DiagDabSignalQuality
     */
    public static class DiagDabSignalQuality implements Parcelable {

        /** TypeTuner({@link RadioCommon.TunerType}) */
        private final int mTypeTuner;
        /** Frequency(KHz) */
        private final int mFrequency;
        /** Level(dBµv) */
        private final int mLevel;
        /** Level(dBM) */
        private final int mLeveldbm;
        /** S/N比(dB)<BR>Signal-Noise Ratio(db) */
        private final int mSn;
        /** BER整数部<BR>Bit Error Rate Significant */
        private final int mBerSignificant;
        /** BER指数部<BR>Bit Error Rate Exponent */
        private final int mBerExponent;
        /** EnsembleId */
        private final int mEnsembleId;
        /** Ecc */
        private final int mEcc;
        /** Sid */
        private final int mSid;
        /** Audio Decode Status */
        private final int mDecodingStatus;
        /** Audio Tuner Availability */
        private final int mAudioTuner;

        /**
         * コンストラクタ<BR>constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-DiagDabSignalQuality-V01#
         * <p>
         * DiagDabSignalQuality情報<BR>DiagDabSignalQuality information
         * この情報を使用するとHALはDiagDabSignalQualityを特定することが可能<BR>
         * this information enables HAL to identify DiagDabSignalQuality.
         * @param typeTuner         [in] TypeTuner({@link RadioCommon.TunerType}
         * @param frequency         [in] Frequency
         * @param level             [in] Level(dBµv)
         * @param leveldBm          [in] Level(dBM)
         * @param sn                [in] S/N比(dB)<BR>Signal-Noise Ratio(db)
         * @param berSignificant    [in] BER整数部<BR>Bit Error Rate Significant
         * @param berExponent       [in] BER指数部<BR>Bit Error Rate Exponent
         * @param ensembleId        [in] EnsembleId
         * @param ecc               [in] Ecc
         * @param sid               [in] Sid
         * @param decodingStatus    [in] Audio Decode Status
         * @param audioTuner        [in] Audio Tuner Availability
         */
        public DiagDabSignalQuality(@RadioCommon.TunerType int typeTuner, int frequency, int level, int leveldBm,
                                    int sn, int berSignificant, int berExponent, int ensembleId, int ecc,
                                    int sid, int decodingStatus, int audioTuner)
        {
            mTypeTuner = typeTuner;
            mFrequency = frequency;
            mLevel = level;
            mLeveldbm = leveldBm;
            mSn = sn;
            mBerSignificant = berSignificant;
            mBerExponent = berExponent;
            mEnsembleId = ensembleId;
            mEcc = ecc;
            mSid = sid;
            mDecodingStatus = decodingStatus;
            mAudioTuner = audioTuner;
        }

        /**
         * TypeTunerの取得<BR>
         * Get TypeTuner
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getTypeTuner-V01#
         * @return TypeTuner({@link RadioCommon.TunerType}
         */
        public @RadioCommon.TunerType int getTypeTuner(){
            return mTypeTuner;
        }

        /**
         * Frequencyの取得<BR>
         * Get Frequency
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getFrequency-V01#
         * @return Frequency
         */
        public int getFrequency() {
            return mFrequency;
        }

        /**
         * Level(dBµv)の取得<BR>
         * Get Level(dBµv)
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getLevel-V01#
         * @return Level(dBµv)
         */
        public int getLevel(){
            return mLevel;
        }

        /**
         * Level(dBM)の取得<BR>
         * Get Leve(dBM)
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getLeveldbm-V01#
         * @return Leve(dBM)
         */
        public int getLeveldbm(){
            return mLeveldbm;
        }

        /**
         * S/N比(db)<BR>
         * Get Signal-Noise Ratio(db)
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getSn-V01#
         * @return S/N比(db)<BR>Signal-Noise Ratio(db)
         */
        public int getSn(){
            return mSn;
        }

        /**
         * BER整数部の取得<BR>
         * Get Bit Error Rate Significant
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getBerSignificant-V01#
         * @return BER整数部<BR>Bit Error Rate Significant
         */
        public int getBerSignificant() {
            return mBerSignificant;
        }

        /**
         * BER指数部の取得<BR>
         * Get Bit Error Rate Exponent
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getBerExponent-V01#
         * @return BER指数部<BR>Bit Error Rate Exponent
         */
        public int getBerExponent() {
            return mBerExponent;
        }

        /**
         * EnsembleIdの取得<BR>
         * Get EnsembleId
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getEnsembleId-V01#
         * @return EnsembleId
         */
        public int getEnsembleId(){
            return mEnsembleId;
        }

        /**
         * Eccの取得<BR>
         * Get Ecc
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getEcc-V01#
         * @return Ecc
         */
        public int getEcc(){
            return mEcc;
        }

        /**
         * Sidの取得<BR>
         * Get Sid
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getSid-V01#
         * @return Sid
         */
        public int getSid(){
            return mSid;
        }

        /**
         * DecodiongStatusの取得<BR>
         * Get DecodingStatus
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getDecodingStatus-V01#
         * @return DecodingStatus
         */
        public int getDecodingStatus(){
            return mDecodingStatus;
        }

        /**
         * AudioTunerの取得<BR>
         * Get AudioTuner
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-getAudioTuner-V01#
         * @return AudioTuner
         */
        public int getAudioTuner(){
            return mAudioTuner;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-DiagDabSignalQuality-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private DiagDabSignalQuality(Parcel in) {
            mTypeTuner = in.readInt();
            mFrequency = in.readInt();
            mLevel = in.readInt();
            mLeveldbm = in.readInt();
            mSn = in.readInt();
            mBerSignificant = in.readInt();
            mBerExponent = in.readInt();
            mEnsembleId = in.readInt();
            mEcc = in.readInt();
            mSid = in.readInt();
            mDecodingStatus = in.readInt();
            mAudioTuner = in.readInt();
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
      public static final Parcelable.Creator<DiagDabSignalQuality> CREATOR
                = new Parcelable.Creator<DiagDabSignalQuality>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DiagDabSignalQuality createFromParcel(Parcel in) {
                return new DiagDabSignalQuality(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DiagDabSignalQuality[] newArray(int size) {
                return new DiagDabSignalQuality[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel data writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-DiagDabSignalQuality-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mTypeTuner);
            dest.writeInt(mFrequency);
            dest.writeInt(mLevel);
            dest.writeInt(mLeveldbm);
            dest.writeInt(mSn);
            dest.writeInt(mBerSignificant);
            dest.writeInt(mBerExponent);
            dest.writeInt(mEnsembleId);
            dest.writeInt(mEcc);
            dest.writeInt(mSid);
            dest.writeInt(mDecodingStatus);
            dest.writeInt(mAudioTuner);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * return the included object type
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する<BR>
         * Generate charactor strings for log  from member variable.
         * @return 生成したログ用文字列<BR>charactor string for log generated.
         */
        @Override
        public String toString() {
            return "DiagDabSignalQuality"
                    + " [mTuner=" + mTypeTuner
                    + ", mFreq=" + mFrequency
                    + ", mLv=" + mLevel
                    + ", mLvdbm=" + mLeveldbm
                    + ", mSn=" + mSn
                    + ", mBerSignificant=" + mBerSignificant
                    + ", mBerExponent=" + mBerExponent
                    + ", mEId=" + mEnsembleId
                    + ", mEcc=" + mEcc
                    + ", mSid=" + mSid
                    + ", mDecodingStatus=" + mDecodingStatus
                    + ", mAudioTuner=" + mAudioTuner
                    + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash code generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from member variable.
         * @return 生成したハッシュコード
         * @return Hash code generated.
         */
        @Override
        public int hashCode() {
            return Objects.hash(mTypeTuner, mFrequency, mLevel, mLeveldbm,
            mSn, mBerSignificant, mBerExponent, mEnsembleId, mEcc, mSid,
            mDecodingStatus, mAudioTuner);
        }

        /**
         * オブジェクト等価チェック
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagDabSignalQuality-equals-V01#
         * @return オブジェクト等価チェック結果
         * @param obj   [in] オブジェクト
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            DiagDabSignalQuality other = (DiagDabSignalQuality) obj;
            if (!Objects.equals(mTypeTuner, other.getTypeTuner())) {
                return false;
            }
            if (!Objects.equals(mFrequency, other.getFrequency())) {
                return false;
            }
            if (!Objects.equals(mLevel, other.getLevel())) {
                return false;
            }
            if (!Objects.equals(mLeveldbm, other.getLeveldbm())){
                return false;
            }
            if (!Objects.equals(mSn, other.getSn())) {
                return false;
            }
            if (!Objects.equals(mBerSignificant, other.getBerSignificant())) {
                return false;
            }
            if (!Objects.equals(mBerExponent, other.getBerExponent())) {
                return false;
            }
            if (!Objects.equals(mEnsembleId, other.getEnsembleId())){
                return false;
            }
            if (!Objects.equals(mEcc, other.getEcc())){
                return false;
            }
            if (!Objects.equals(mSid, other.getSid())){
                return false;
            }
            if (!Objects.equals(mDecodingStatus, other.getDecodingStatus())){
                return false;
            }
            if (!Objects.equals(mAudioTuner, other.getAudioTuner())){
                return false;
            }

            return true;
        }
    }

    /**
     * DiagAntennaStatus
     */
    public static class DiagAntennaStatus implements Parcelable {

        /** frequency */
        private final int mFrequency;
        /** antenna({@link RadioCommon.AntennaType}) */
        private final int mAntenna;
        /** phantomSupplyVoltage */
        private final int mPhantomSupplyVoltage;
        /** phantomSupplyCurrent */
        private final int mPhantomSupplyCurrent;
        /** antennaStatus({@link RadioCommon.AntennaStatus}) */
        private final int mAntennaStatus;

        /**
         * コンストラクタ<BR>constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-DiagAntennaStatus-V01#
         * <p>
         * DiagAntennaStatus情報<BR> DiagAntennaStatus Information<BR>
         * この情報を使用するとHALはDiagAntennaStatusを特定することが可能<BR>
         * This information enables HAL to identify DiagAntennaStatus
         * @param frequency                 [in] Frequency
         * @param antenna                   [in] Antenna({@link RadioCommon.AntennaType})
         * @param phantomSupplyVoltage      [in] PhantomSupplyVoltage
         * @param phantomSupplyCurrent      [in] PhantomSupplyCurrent
         * @param antennaStatus             [in] PntennaStatus({@link RadioCommon.AntennaStatus})
         */
        public DiagAntennaStatus(int frequency, @RadioCommon.AntennaType int antenna,
            int phantomSupplyVoltage, int phantomSupplyCurrent, @RadioCommon.AntennaStatus int antennaStatus){
                mFrequency = frequency;
                mAntenna = antenna;
                mPhantomSupplyVoltage = phantomSupplyVoltage;
                mPhantomSupplyCurrent = phantomSupplyCurrent;
                mAntennaStatus = antennaStatus;
        }

        /**
         * Frequencyの取得<BR>
         * Get Frequency
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-getFrequency-V01#
         * @return Frequency
         */
        public int getFrequency(){
            return mFrequency;
        }

        /**
         * Antennaの取得({@link RadioCommon.AntennaType})<BR>
         * Get Antenna({@link RadioCommon.AntennaType})
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-getAntenna-V01#
         * @return Antenna
         */
        public @RadioCommon.AntennaType int getAntenna(){
            return mAntenna;
        }

        /**
         * PhantomSupplyVoltageの取得<BR>
         * Get PhantomSupplyVoltage
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-getPhantomSupplyVoltage-V01#
         * @return phantomSupplyVoltage
         */
        public int getPhantomSupplyVoltage(){
            return mPhantomSupplyVoltage;
        }

        /**
         * PhantomSupplyCurrentの取得<BR>
         * Get PhantomSupplyCurrent
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-getPhantomSupplyCurrent-V01#
         * @return PhantomSupplyCurrent
         */
        public int getPhantomSupplyCurrent(){
            return mPhantomSupplyCurrent;
        }

        /**
         * AntennaStatusの取得({@link RadioCommon.AntennaStatus})<BR>
         * Get AntennaStatus({@link RadioCommon.AntennaStatus})
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-getAntennaStatus-V01#
         * @return AntennaStatus
         */
        public @RadioCommon.AntennaStatus int getAntennaStatus(){
            return mAntennaStatus;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-DiagAntennaStatus-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private DiagAntennaStatus(Parcel in) {
            mFrequency = in.readInt();
            mAntenna = in.readInt();
            mPhantomSupplyVoltage = in.readInt();
            mPhantomSupplyCurrent = in.readInt();
            mAntennaStatus = in.readInt();
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<DiagAntennaStatus> CREATOR
                = new Parcelable.Creator<DiagAntennaStatus>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DiagAntennaStatus createFromParcel(Parcel in) {
                return new DiagAntennaStatus(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DiagAntennaStatus[] newArray(int size) {
                return new DiagAntennaStatus[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel data writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mFrequency);
            dest.writeInt(mAntenna);
            dest.writeInt(mPhantomSupplyVoltage);
            dest.writeInt(mPhantomSupplyCurrent);
            dest.writeInt(mAntennaStatus);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object Type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * return object type included.
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する<BR>
         * Generate character strings for log from member variable.
         * @return 生成したログ用文字列<BR>
         * charactor strings for log generated.
         */
        @Override
        public String toString() {
            return "AntennaStatus"
                    + " [mFreq=" + mFrequency
                    + ", mAntenna=" + mAntenna
                    + ", mPSV=" + mPhantomSupplyVoltage
                    + ", mPSC=" + mPhantomSupplyCurrent
                    + ", mStatus=" + mAntennaStatus
                    + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash code generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from member variable.
         * @return 生成したハッシュコード<BR>Hash code generated
         */
        @Override
        public int hashCode() {
            return Objects.hash(mFrequency, mAntenna, mPhantomSupplyVoltage, mPhantomSupplyCurrent, mAntennaStatus);
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object equivalence check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagAntennaStatus-equals-V01#
         * @return オブジェクト等価チェック結果<BR>
         * Object equivalence check result
         * @param obj   [in] オブジェクト <BR> [in] object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            DiagAntennaStatus other = (DiagAntennaStatus) obj;
            if (!Objects.equals(mFrequency, other.getFrequency())) {
                return false;
            }
            if (!Objects.equals(mAntenna, other.getAntenna())) {
                return false;
            }
            if (!Objects.equals(mPhantomSupplyVoltage, other.getPhantomSupplyVoltage())) {
                return false;
            }
            if (!Objects.equals(mPhantomSupplyCurrent, other.getPhantomSupplyCurrent())) {
                return false;
            }
            if (!Objects.equals(mAntennaStatus, other.getAntennaStatus())) {
                return false;
            }

            return true;
        }
    }

    /**
     * DiagHistoricalData
     */
    public static class DiagHistoricalData implements Parcelable {

        /** band({@link RadioStandard.Band}) */
        private final @RadioStandard.Band int mBand;
        /**
         * 累積使用時間(単位は15min)<BR>
         * Accumulated usage time(15min/unit)
         */
        private final int mTotalusagetime;

        /**
         * コンストラクタ<BR>constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagHistoricalData-DiagHistoricalData-V01#
         * <p>
         * DiagHistoricalData情報<BR> DiagHistrical Data information<BR>
         * この情報を使用するとHALはDiagHistoricalDataを特定することが可能<BR>
         * Usage of this information enables HAL to identify DiagHistricalData.
         * @param band                   [in] Band({@link RadioStandard.Band})
         * @param totalusagetime         [in] 累積使用時間(単位は15min) <BR> [in] accumulated usage time (15min/unit)
         */
        public DiagHistoricalData(@RadioStandard.Band int band, int totalusagetime){
            mBand = band;
            mTotalusagetime = totalusagetime;
        }

        /**
         * Bandの取得({@link RadioStandard.Band})<BR>
         * Get Band
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagHistoricalData-getBand-V01#
         * @return Band
         */
        public @RadioStandard.Band int getBand(){
            return mBand;
        }

        /**
         * 累積使用時間の取得<BR>
         * Get accumulated use time
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagHistoricalData-getTotalusagetime-V01#
         * @return 累積使用時間(単位は15min)<BR>
         * accumulated use time(15min/unit)
         */
        public int getTotalusagetime(){
            return mTotalusagetime;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagHistoricalData-DiagHistoricalData-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private DiagHistoricalData(Parcel in) {
            mBand = in.readInt();
            mTotalusagetime = in.readInt();
        }


        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<DiagHistoricalData> CREATOR
                = new Parcelable.Creator<DiagHistoricalData>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DiagHistoricalData-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DiagHistoricalData createFromParcel(Parcel in) {
                return new DiagHistoricalData(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DiagHistoricalData-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DiagHistoricalData[] newArray(int size) {
                return new DiagHistoricalData[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel data writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagHistoricalData-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR>[in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mBand);
            dest.writeInt(mTotalusagetime);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object Type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagHistoricalData-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return Object type included.
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagHistoricalData-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する<BR>
         * Generate the charactor strings from the member variable.
         * @return 生成したログ用文字列<BR>
         * the generated charactor strings for log.
         */
        @Override
        public String toString() {
            return "HistoricalData"
                    + " [mBand=" + mBand
                    + ", mTime=" + mTotalusagetime
                    + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash code generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagHistoricalData-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from the member variable
         * @return 生成したハッシュコード<BR>
         * Hash code generated
         */
        @Override
        public int hashCode() {
            return Objects.hash(mBand, mTotalusagetime);
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object equivalence check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DiagHistoricalData-equals-V01#
         * @return オブジェクト等価チェック結果<BR>
         * object equivalence check
         * @param obj   [in] オブジェクト<BR>[in]  object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            DiagHistoricalData other = (DiagHistoricalData) obj;
            if (!Objects.equals(mBand, other.getBand())) {
                return false;
            }
            if (!Objects.equals(mTotalusagetime, other.getTotalusagetime())) {
                return false;
            }

            return true;
        }
    }

    /**
     * DeviceReadData
     */
    public static class DeviceReadData implements Parcelable {

        /** Result({@link RadioCommon.Status}) */
        private final int mResult;
        /** Length */
        private final int mLength;
        /** Data */
        private final String mReadData;

       /**
        * コンストラクタ<BR>constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-DeviceReadData-V01#
        * <p>
        * DeviceReadData<BR>DeviceReadData information
        * この情報を使用するとHALはDeviceReadDataを特定することが可能<BR>
        * @param result          [in] Result({@link RadioCommon.Status})
        * @param length          [in] Level
        * @param readData        [in] ReadData
        */
        public DeviceReadData(@RadioCommon.Status int result, int length, @NonNull String readData) {
            mResult = result;
            mLength = length;
            mReadData = readData;
        }

        /**
         * Resultの取得<BR>
         * Get Result
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-getResult-V01#
         * @return ({@link RadioCommon.Status})
         */
        public @RadioCommon.Status int getResult() {
            return mResult;
        }

        /**
         * 読み込むデータの長さを取得<BR>
         * Get Length
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-getLength-V01#
         * @return Length
         */
        public int getLength() {
            return mLength;
        }

        /**
         * 読み込むデータを取得<BR>
         * Get ReadData
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-getReadData-V01#
         * @return ReadData
         */
        public String getReadData() {
            return mReadData;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-DeviceReadData-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private DeviceReadData(Parcel in) {
            mResult = in.readInt();
            mLength = in.readInt();
            mReadData = in.readString();
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<DeviceReadData> CREATOR
                = new Parcelable.Creator<DeviceReadData>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DeviceReadData createFromParcel(Parcel in) {
                return new DeviceReadData(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public DeviceReadData[] newArray(int size) {
                return new DeviceReadData[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Write Parcel data
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest  [in] Parcel保存データ<BR>[in] Parcel stored data
         * @param flags [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mResult);
            dest.writeInt(mLength);
            dest.writeString(mReadData);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * Return the included object type
         * @return 0固定<BR>0 fixed
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する<BR>
         * Generate Charactor string for log from member variable
         * @return 生成したログ用文字列<BR>Charactor string for log generated
         */
        @Override
        public String toString() {
            return "DeviceReadData"
                    + " [mResult=" + mResult
                    + ", mLength=" + mLength
                    + ", mData=" + mReadData
                    + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash Code Generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash Code from member variable
         * @return 生成したハッシュコード<BR>Hash Code generated
         */
        @Override
        public int hashCode() {
            return Objects.hash(
                mResult, mLength, mReadData
            );
        }

        /**
         * オブジェクト等価チェック<BR>
         * Object Equivalence Check
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-DeviceReadData-equals-V01#
         * @return オブジェクト等価チェック結果<BR>Obejct Equivalence Check Result
         * @param obj   [in] オブジェクト<BR>[in] object
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            DeviceReadData other = (DeviceReadData) obj;
            if (!Objects.equals(mResult, other.getResult())) {
                return false;
            }
            if (!Objects.equals(mLength, other.getLength())) {
                return false;
            }
            if (!Objects.equals(mReadData, other.getReadData())) {
                return false;
            }

            return true;
        }
    }

    /**
     * TunerUseStatus
     */
    public static class TunerUseStatus implements Parcelable {

        /** WaveBand({@link RadioStandard.Band}) */
        private final int mBand;

        /** TunerType({@link RadioCommon.TunerType}) */
        private final int mTuner;

        /** TunerUseStatusType({@link RadioCommon.TunerUseStatusType}) */
        private final int mStatus;

        /**
         * コンストラクタ<BR>constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-TunerUseStatus-V01#
         * <p>
         * Tunerのステータス情報<BR>Tuner Status information
         * @param band   [in] {@link RadioStandard.Band}
         * @param tuner  [in] {@link RadioCommon.TunerType}
         * @param status [in] {@link RadioCommon.TunerUseStatusType}
         */
        public TunerUseStatus(@RadioStandard.Band int band, @RadioCommon.TunerType int tuner, @RadioCommon.TunerUseStatusType int status) {
            mBand = band;
            mTuner = tuner;
            mStatus = status;
        }

        /**
         * Bandの取得<BR>
         * Get WaveBand
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-getBand-V01#
         * @return WaveBand({@link RadioStandard.Band})
         */
        public @RadioStandard.Band int getBand(){
            return mBand;
        }

        /**
         * TunerTypeの取得<BR>
         * Get TunerType
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-getTuner-V01#
         * @return TunerType({@link RadioCommon.TunerType}
         */
        public @RadioCommon.TunerType int getTuner(){
            return mTuner;
        }

        /**
         * TunerUseStatusTypeの取得<BR>
         * Get TunerUseStatusType
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-getStatus-V01#
         * @return TunerUseStatusType({@link RadioCommon.TunerUseStatusType})
         */
        public @RadioCommon.TunerUseStatusType int getStatus(){
            return mStatus;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-TunerUseStatus-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private TunerUseStatus(Parcel in) {
            mBand = in.readInt();
            mTuner = in.readInt();
            mStatus = in.readInt();
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<TunerUseStatus> CREATOR
                = new Parcelable.Creator<TunerUseStatus>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public TunerUseStatus createFromParcel(Parcel in) {
                return new TunerUseStatus(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public TunerUseStatus[] newArray(int size) {
                return new TunerUseStatus[size];
            }
        };

        /**
         * Parcelデータ書き込み<BR>
         * Parcel data writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mBand);
            dest.writeInt(mTuner);
            dest.writeInt(mStatus);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * return the included object type
         * @return 0
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する<BR>
         * Generate charactor strings for log  from member variable.
         * @return 生成したログ用文字列<BR>charactor string for log generated.
         */
        @Override
        public String toString() {
            return "TunerUseStatus"
                    + "[mBand=" + mBand
                    + ", mTuner=" + mTuner
                    + ", mStatus=" + mStatus
                    + "]";
        }

        /**
         * ハッシュコード生成<BR>
         * Hash code generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from member variable.
         * @return 生成したハッシュコード
         * @return Hash code generated.
         */
        @Override
        public int hashCode() {
            return Objects.hash(mBand, mTuner, mStatus);
        }

        /**
         * オブジェクト等価チェック
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-TunerUseStatus-equals-V01#
         * @return オブジェクト等価チェック結果
         * @param obj   [in] オブジェクト
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            TunerUseStatus other = (TunerUseStatus) obj;
            if (!Objects.equals(mBand, other.getBand())) {
                return false;
            }
            if (!Objects.equals(mTuner, other.getTuner())) {
                return false;
            }
            if (!Objects.equals(mStatus, other.getStatus())) {
                return false;
            }

            return true;
        }
    }

    /**
     * EPG Calendar
     */
    public static class EpgCalendar implements Parcelable {
        /** Year */
        private final int mYear;
        /** Month */
        private final int mMonth;
        /** Day of Month */
        private final int mDayOfMonth;
        /** Hour of day */
        private final int mHourOfDay;
        /** Minute */
        private final int mMinute;
        /** Second */
        private final int mSecond;
        /**
         * Direction of Offset
         * <p>
         * {@link RadioCommon.OffsetDirection}
         */
        private final int mLtoSign;

        /**
         * Time of Offset
         * <p>
         * Unit is 30 min
         */
        private final int mLtoOffset;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-EpgCalendar-V01#
         * @param year          [in] Year
         * @param month         [in] Month
         * @param dayOfMonth    [in] Day of Month
         * @param hourOfDay     [in] Hour of day
         * @param minute        [in] Minute
         * @param second        [in] Second
         * @param ltoSign       [in] Direction of Offset({@link RadioCommon.OffsetDirection})
         * @param ltoOffset     [in] Time of Offset
         */
        public EpgCalendar(int year,
                            int month,
                            int dayOfMonth,
                            int hourOfDay,
                            int minute,
                            int second,
                            int ltoSign,
                            int ltoOffset) {
            mYear = year;
            mMonth = month;
            mDayOfMonth = dayOfMonth;
            mHourOfDay = hourOfDay;
            mMinute = minute;
            mSecond = second;
            mLtoSign = ltoSign;
            mLtoOffset = ltoOffset;
        }

        /**
         * Get Year
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-getYear-V01#
         * @return Year
         */
        public int getYear() {
            return mYear;
        }

        /**
         * Get Month
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-getMonth-V01#
         * @return Month
         */
        public int getMonth() {
            return mMonth;
        }

        /**
         * Get Day of Month
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-getDayOfMonth-V01#
         * @return Day of Month
         */
        public int getDayOfMonth() {
            return mDayOfMonth;
        }

        /**
         * Get Hour of day
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-getHourOfDay-V01#
         * @return Hour of day
         */
        public int getHourOfDay() {
            return mHourOfDay;
        }

        /**
         * Get Minute
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-getMinute-V01#
         * @return Minute
         */
        public int getMinute() {
            return mMinute;
        }

        /**
         * Get Second
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-getSecond-V01#
         * @return Second
         */
        public int getSecond() {
            return mSecond;
        }

        /**
         * Get Direction of Offset
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-getLtoSign-V01#
         * @return Direction of Offset
         */
        public int getLtoSign() {
            return mLtoSign;
        }

        /**
         * Get Time of Offset
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-getLtoOffset-V01#
         * @return Time of Offset
         */
        public int getLtoOffset() {
            return mLtoOffset;
        }

        /**
         * ログ用文字列生成<BR>
         * Generating the charactor strings for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する<BR>
         * Generate charactor strings for log  from member variable.
         * @return 生成したログ用文字列<BR>charactor string for log generated.
         */
        @Override
        public String toString() {
            return "EpgCalendar"
                    + "[mYear="            + mYear
                    + ", mMonth="          + mMonth
                    + ", mDayOfMonth="     + mDayOfMonth
                    + ", mHourOfDay="      + mHourOfDay
                    + ", mMinute="         + mMinute
                    + ", mSecond="         + mSecond
                    + ", mLtoSign="        + mLtoSign
                    + ", mLtoOffset="      + mLtoOffset
                    + "]";
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-EpgCalendar-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private EpgCalendar(Parcel in) {
            mYear   = in.readInt();
            mMonth  = in.readInt();
            mDayOfMonth = in.readInt();
            mHourOfDay = in.readInt();
            mMinute = in.readInt();
            mSecond = in.readInt();
            mLtoSign = in.readInt();
            mLtoOffset = in.readInt();
        }

        /**
         * Parcelデータ書き込み<BR>
         * Parcel data writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         * @throws none
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mYear);
            dest.writeInt(mMonth);
            dest.writeInt(mDayOfMonth);
            dest.writeInt(mHourOfDay);
            dest.writeInt(mMinute);
            dest.writeInt(mSecond);
            dest.writeInt(mLtoSign);
            dest.writeInt(mLtoOffset);
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<EpgCalendar> CREATOR
                = new Parcelable.Creator<EpgCalendar>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public EpgCalendar createFromParcel(Parcel in) {
                return new EpgCalendar(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public EpgCalendar[] newArray(int size) {
                return new EpgCalendar[size];
            }
        };

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * return the included object type
         * @return 0
         * @throws none
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ハッシュコード生成<BR>
         * Hash code generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from member variable.
         * @return 生成したハッシュコード
         * @return Hash code generated.
         */
        @Override
        public int hashCode() {
            return Objects.hash(mYear,
                                mMonth,
                                mDayOfMonth,
                                mHourOfDay,
                                mMinute,
                                mSecond,
                                mLtoSign,
                                mLtoOffset);
        }

        /**
         * オブジェクト等価チェック
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-equals-V01#
         * @return オブジェクト等価チェック結果
         * @param obj   [in] オブジェクト
         * @throws none
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            EpgCalendar other = (EpgCalendar) obj;
            if (mYear != other.getYear()) {
                return false;
            }
            if (mMonth != other.getMonth()) {
                return false;
            }
            if (mDayOfMonth != other.getDayOfMonth()) {
                return false;
            }
            if (mHourOfDay != other.getHourOfDay()) {
                return false;
            }
            if (mMinute != other.getMinute()) {
                return false;
            }
            if (mSecond != other.getSecond()) {
                return false;
            }
            if (mLtoSign != other.getLtoSign()) {
                return false;
            }
            if (mLtoOffset != other.getLtoOffset()) {
                return false;
            }

            return true;
        }

        /**
         * clone
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgCalendar-cloneInstance-V01#
         * @return EpgCalendar
         */
        public EpgCalendar cloneInstance(){
            return new EpgCalendar(mYear,
                                mMonth,
                                mDayOfMonth,
                                mHourOfDay,
                                mMinute,
                                mSecond,
                                mLtoSign,
                                mLtoOffset);
        }
    }

    /**
     * EPG Info <BR>
     * TODO EndTime, ProgramLongName, ProgramDetail, Genre については予約設計 <BR>
     * Reservation design for EndTime, ProgramLongName, ProgramDetail, Genre.
     */
    public static class EpgInfo implements Parcelable{

        /** Start Time */
        private EpgCalendar mStartTime;

        /** End Time(reserved) */
        @Deprecated
        private EpgCalendar mEndTime;

        /** Program Short Name */
        private String mProgramShortName;

        /** Program Midium Name */
        private String mProgramMediumName;

        /** Program Long Name(reserved) */
        @Deprecated
        private String mProgramLongName;

        /** Program Detail(reserved) */
        @Deprecated
        private String mProgramDetail;

        /**  Genre Code(reserved) */
        @Deprecated
        private long mGenre;

        /**
         * EpgInfoコンストラクタ
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-EpgInfo-V01#
         * @param startTime     [in] 開始時刻<BR>Start Time
         * @param endTime       [in] 終了時刻<BR>End Time
         * @param shortName     [in] 簡易番組名<BR>Program Short Name
         * @param mediumName    [in] 番組名<BR>Program Name
         * @param longName      [in] 番組名詳細<BR>Program Long Name
         * @param detail        [in] 番組詳細<BR>Program Detail
         * @param genre         [in] ジャンルコード<BR>Genre Code
         */
        public EpgInfo (EpgCalendar startTime,
                        EpgCalendar endTime,
                        String shortName,
                        String mediumName,
                        String longName,
                        String detail,
                        long genre){
            mStartTime          = startTime;
            mEndTime            = endTime;
            mProgramShortName   = shortName;
            mProgramMediumName  = mediumName;
            mProgramLongName    = longName;
            mProgramDetail      = detail;
            mGenre              = genre;
        }

        /**
         * Get Start Time
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-getStartTime-V01#
         * @return Start Time
         */
        public EpgCalendar getStartTime() {
            return mStartTime;
        }
        /**
         * Get End Time
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-getEndTime-V01#
         * @return End Time
         */
        public EpgCalendar getEndTime() {
            return mEndTime;
        }
        /**
         * Get Program Short Name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-getProgramShortName-V01#
         * @return Program Short Name
         */
        public String getProgramShortName () {
            return mProgramShortName;
        }
        /**
         * Get Program Name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-getProgramMediumName-V01#
         * @return Program Name
         */
        public String getProgramMediumName() {
            return mProgramMediumName;
        }
        /**
         * Get Program Long Name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-getProgramLongName-V01#
         * @return Program Long Name
         */
        public String getProgramLongName() {
            return mProgramLongName;
        }
        /**
         * Get Program Detail
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-getProgramDetail-V01#
         * @return Program Detail
         */
        public String getProgramDetail() {
            return mProgramDetail;
        }
        /**
         * Get Genre
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-getGenre-V01#
         * @return Genre
         */
        public long getGenre() {
            return mGenre;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-EpgInfo-2-V01#
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private EpgInfo (Parcel in) {
            mStartTime = in.readTypedObject(RadioManager.EpgCalendar.CREATOR);
            mEndTime = in.readTypedObject(RadioManager.EpgCalendar.CREATOR);
            mProgramShortName = in.readString();
            mProgramMediumName = in.readString();
            mProgramLongName = in.readString();
            mProgramDetail = in.readString();
            mGenre = in.readLong();
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<EpgInfo> CREATOR
                = new Parcelable.Creator<EpgInfo>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public EpgInfo createFromParcel(Parcel in) {
                return new EpgInfo(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public EpgInfo[] newArray(int size) {
                return new EpgInfo[size];
            }
        };

        /**
         * ログ用文字列生成<BR>
         * String generation for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する<BR>
         * Generate log string from member variable
         * @return Log
         */
        @Override
        public String toString() {
            return "EpgInfo"
                    + "[mStartTime="         +mStartTime
                    + ", mEndTime="          +mEndTime
                    + ", mProgramShortName=" +mProgramShortName
                    + ", mProgramMediumName="+mProgramMediumName
                    + ", mProgramLongName="  +mProgramLongName
                    + ", mProgramDetail="    +mProgramDetail
                    + ", mGenre="            +mGenre
                    + "]";
        }

        /**
         * Parcelデータ書き込み<BR>
         * Parcel data writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         * @throws none
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeTypedObject(mStartTime, flags);
            dest.writeTypedObject(mEndTime, flags);
            dest.writeString(mProgramShortName);
            dest.writeString(mProgramMediumName);
            dest.writeString(mProgramLongName);
            dest.writeString(mProgramDetail);
            dest.writeLong(mGenre);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * return the included object type
         * @return 0
         * @throws none
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ハッシュコード生成<BR>
         * Hash code generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from member variable.
         * @return 生成したハッシュコード
         * @return Hash code generated.
         */
        @Override
        public int hashCode() {
            return Objects.hash(mStartTime,mEndTime, mProgramShortName,
             mProgramMediumName, mProgramLongName, mProgramDetail, mGenre);
        }

        /**
         * オブジェクト等価チェック
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-equals-V01#
         * @return オブジェクト等価チェック結果
         * @param obj   [in] オブジェクト
         * @throws none
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            EpgInfo other = (EpgInfo) obj;
            if (!Objects.equals(mStartTime, other.getStartTime())) {
                return false;
            }
            if (!Objects.equals(mEndTime, other.getEndTime())) {
                return false;
            }
            if (!Objects.equals(mProgramShortName, other.getProgramShortName())) {
                return false;
            }
            if (!Objects.equals(mProgramMediumName, other.getProgramMediumName())) {
                return false;
            }
            if (!Objects.equals(mProgramLongName, other.getProgramLongName())) {
                return false;
            }
            if (!Objects.equals(mProgramDetail, other.getProgramDetail())) {
                return false;
            }
            if (!Objects.equals(mGenre, other.getGenre())) {
                return false;
            }

            return true;
        }

        /**
         * clone
         * <p>
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgInfo-cloneInstance-V01#
         * @return EpgInfo
         */
        public EpgInfo cloneInstance(){
            return new EpgInfo(mStartTime.cloneInstance(),
                                mEndTime.cloneInstance(),
                                mProgramShortName,
                                mProgramMediumName,
                                mProgramLongName,
                                mProgramDetail,
                                mGenre);
        }
    }

    /**
     * EPG List<BR> EPG list
     */
    public static class EpgList implements Parcelable{

        /** Program selector */
        private ProgramSelector mSelector;

        /** Epg Info list */
        private List<EpgInfo> mEpgList;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgList-EpgList-V01#
         * <p>
         * @param selector  [in] Program selector
         * @param epgList   [in] getEpgList
         */
        public EpgList(ProgramSelector selector, List<EpgInfo> epgList) {
            mSelector = selector;
            mEpgList = new ArrayList<>(epgList.size());
            for (EpgInfo info : epgList) {
                mEpgList.add(info);
            }
        }

        /**
         * Get Program selector
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgList-getSelector-V01#
         * @return Program selector
         */
        public ProgramSelector getSelector() {
            return mSelector;
        }

        /**
         * Get EpgList
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgList-getEpgList-V01#
         * @return List<EpgList>
         */
        public List<EpgInfo> getEpgList() {
            ArrayList<EpgInfo> epglist = new ArrayList<EpgInfo>(mEpgList.size());
            for(EpgInfo info : mEpgList) {
                epglist.add(info.cloneInstance());
            }
            return epglist;
        }

        /**
         * Parcelを使ったコンストラクタ<BR>
         * Constructor using Parcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgList-EpgList-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する<BR>
         * Recover a value of member variable number from Parcel stored data.
         * @param in Parcel保存データ<BR>Parcel stored data
         */
        private EpgList(Parcel in) {
            mSelector = in.readTypedObject(ProgramSelector.CREATOR);
            mEpgList = in.createTypedArrayList(EpgInfo.CREATOR);
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<EpgList> CREATOR
                = new Parcelable.Creator<EpgList>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-EpgList-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public EpgList createFromParcel(Parcel in) {
                return new EpgList(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-RadioManager-EpgList-newArray-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public EpgList[] newArray(int size) {
                return new EpgList[size];
            }
        };

        /**
         * ログ用文字列生成<BR>
         * String generation for log
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgList-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する<BR>
         * Generate log string from member variable
         * @return Log
         */
        @Override
        public String toString() {
            return "EpgList"
                    + "[mSelector="     + mSelector
                    + ", mEpgList="     + mEpgList
                    + "]";
        }

        /**
         * Parcelデータ書き込み<BR>
         * Parcel data writing
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgList-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む<BR>
         * Write the member variable value as Parcel data.
         * @param dest      [in] Parcel保存データ<BR> [in] Parcel stored data
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ<BR>
         * [in] "0" to specify a method to write Parcel stored data or PARCELABLE_WRITE_RETURN_VALUEFlag
         * @throws none
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeTypedObject(mSelector, flags);
            dest.writeTypedList(mEpgList);
        }

        /**
         * オブジェクトの種類返却<BR>
         * Object type return
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgList-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する<BR>
         * return the included object type
         * @return 0
         * @throws none
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * ハッシュコード生成<BR>
         * Hash code generation
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgList-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する<BR>
         * Generate Hash code from member variable.
         * @return 生成したハッシュコード
         * @return Hash code generated.
         */
        @Override
        public int hashCode() {
            return Objects.hash(mSelector, mEpgList);
        }

        /**
         * オブジェクト等価チェック
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioManager-EpgList-equals-V01#
         * @return オブジェクト等価チェック結果
         * @param obj   [in] オブジェクト
         * @throws none
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if(this.getClass() != obj.getClass()) {
                return false;
            }

            EpgList other = (EpgList) obj;
            if (!Objects.equals(mSelector, other.getSelector())) {
                return false;
            }
            if (!Objects.equals(mEpgList, other.getEpgList())) {
                return false;
            }

            return true;
        }
    }

    /**
     * モジュールプロパティの取得<BR>
     * Get Module property
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-ModuleProperties-V01#
     * @return モジュールプロパティ<BR>Module property
     */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public ModuleProperties getProperties() {

        if(mService == null) {
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_GETPROPERTIES, 0);
            return null;
        }

        CyclicLogRadioManager.getProperties();

        try {
            return mService.getProperties();
        } catch (RemoteException | IllegalArgumentException ex) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to open tuner:" + ex);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_GETPROPERTIES, 1);
            return null;
        }
    }

   /**
    * RadioTunerのSessionをオープン<BR>
    * Open Radio Tuner Session
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-openSession-V01#
    * @return TunerAdapterのインスタンス<BR>Tuner Adapter instance
    * @param callback RadioTunerコールバックインスタンス<BR>RadioTuner callback instance
    * @param handler コールバックを受け取るHandlerインスタンス<BR>
    *  Handler instance to receive callback.
    * @throws IllegalArgumentException 引数：callbackもしくはhandlerがnullの場合<BR>
    * IllegalArgumentException argument：callback or when handler is null.
    */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public RadioTuner openSession(RadioTuner.Callback callback, Handler handler) {

        if(mService == null) {
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENSESSION, 0);
            return null;
        }

        if(callback == null){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENSESSION, 0, 0);
            throw new IllegalArgumentException("callback is null");
        }
        if(handler == null){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENSESSION, 1, 0);
            throw new IllegalArgumentException("handler is null");
        }
        CyclicLogRadioManager.openSession(callback, handler);

        // Sessionのオープン
        ITuner tuner = null;
        TunerCallbackAdapter halCallback = new TunerCallbackAdapter(callback, handler);
        try {
            tuner = mService.openSession(halCallback);
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENSESSION);
        } catch (RemoteException | IllegalArgumentException | UnsupportedOperationException ex) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to open session:" + ex);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENSESSION, 1);
            return null;
        }
        if (tuner == null) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to open session");
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENSESSION, 2);
            return null;
        }

        // ModulePropertiesの取得
        ModuleProperties moduleProperties  = null;
        moduleProperties = getProperties();
        if (moduleProperties == null) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to get properties");
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENSESSION, 3);
            return null;
        }

        // TunerAdapterのInstanceを生成して返却
        return new TunerAdapter(tuner, halCallback, moduleProperties.getBands());
    }

    /**
     * DiagSessionをオープン<BR>
     * DiagSession Open
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-openDiagSession-V01#
     * @return TunerDiagのインスタンス<BR>TunerDiag instance
     * @param callback TunerDiagコールバックインスタンス<BR>TunerDiag callback instance
     * @param handler コールバックを受け取るHandlerインスタンス<BR>Handler instance to receive callback.
     * @throws IllegalArgumentException 引数：callbackがnullの場合<BR>
     * IllegalArgumentException Argument：in case of callback or null
     */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public RadioTunerDiag openDiagSession(RadioTunerDiag.Callback callback, Handler handler) {

        if(mService == null) {
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENDIAGSESSION, 0);
            return null;
        }
        if(callback == null){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENDIAGSESSION, 0, 0);
            throw new IllegalArgumentException("callback is null");
        }
        if(handler == null){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENDIAGSESSION, 1, 0);
            throw new IllegalArgumentException("handler is null");
        }

        CyclicLogRadioManager.openDiagSession(callback, handler);

        // Sessionのオープン
        ITunerDiag tuner = null;
        TunerDiagCallbackAdapter halCallback = new TunerDiagCallbackAdapter(callback, handler);
        try {
            tuner = mService.openDiagSession(halCallback);
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENDIAGSESSION);
        } catch (RemoteException | IllegalArgumentException | UnsupportedOperationException ex) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to open session:" + ex);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENDIAGSESSION, 1);
            return null;
        }
        if (tuner == null) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to open session");
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENDIAGSESSION, 2);
            return null;
        }

        // ModulePropertiesの取得
        ModuleProperties moduleProperties  = null;
        moduleProperties = getProperties();
        if (moduleProperties == null) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to get properties");
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_OPENDIAGSESSION, 3);
            return null;
        }

        // TunerDiagAdapterのInstanceを生成して返却
        return new TunerDiagAdapter(tuner, halCallback, moduleProperties.getBands());
    }

    /**
     * factoryReset
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-factoryReset-V01#
     * @return {@link RadioCommon.Status}
     */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public @RadioCommon.Status int factoryReset() {

        if(mService == null) {
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_FACTORYRESET, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        }

        CyclicLogRadioManager.factoryReset();

        try {
            @RadioCommon.Status int result = mService.factoryReset(RESET_TYPE_FACTORY);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_RADIOMANAGER_FACTORYRESET, result);
            return result;
        } catch (RemoteException ex) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to factoryReset:" + ex);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_FACTORYRESET, 1);
            return RadioCommon.STATUS_ERROR;
        }
    }

    /**
     * userDataReset
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-userDataReset-V01#
     * @return {@link RadioCommon.Status}
     */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public @RadioCommon.Status int userDataReset() {

        if(mService == null) {
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_USERDATARESET, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        }

        CyclicLogRadioManager.userDataReset();

        try {
            @RadioCommon.Status int result = mService.factoryReset(RESET_TYPE_USERDATARESET);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_RADIOMANAGER_USERDATARESET, result);
            return result;
        } catch (RemoteException ex) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to userDataReset:" + ex);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_USERDATARESET, 1);
            return RadioCommon.STATUS_ERROR;
        }
    }

    /**
    * 割り込みlistenerの設定<BR>
    * Announcement Listener Setting
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-setAnnouncementListener-V01#
    * <p>
    * 新しく設定をコールする場合、既存の設定が上書きされるので注意<BR>
    * Be noted that the current setting will be overwritten in case of callling a setting anew,
    * @return {@link RadioCommon.Status}
    * @param enabledAnnouncementTypes   [in] 有効にする割り込み種別({@link RadioAnnouncement.Type})<BR>
    * [in] Announcement Type to be enabled.({@link RadioAnnouncement.Type})
    * @param listener                   [in] {@link IRadioAnnouncementListener}
    */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public @RadioCommon.Status int setAnnouncementListener(@NonNull Set<Integer> enabledAnnouncementTypes,
            @NonNull RadioAnnouncement.onAnnouncementUpdatedListener listener) {

        if(mService == null) {
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_SETANNOUNCEMENTLISTENER, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        }

        if(enabledAnnouncementTypes == null) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_RADIOMANAGER_SETANNOUNCEMENTLISTENER, 0, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }
        if(listener == null) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_RADIOMANAGER_SETANNOUNCEMENTLISTENER, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogRadioManager.setAnnouncementListener(enabledAnnouncementTypes, listener);

        return setAnnouncementListener(cmd -> cmd.run(), enabledAnnouncementTypes, listener);
    }

    /** IRadioCloseHandle for Announcement */
    private final ArrayList<IRadioCloseHandle> mCloseHandle = new ArrayList<IRadioCloseHandle>();

    /**
     * 割り込みlistenerの設定(executorあり)<BR>
     * Announcement Listener setting(executor available)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-setAnnouncementListener-V01#
     * @return {@link RadioCommon.Status}
     * @param executor                  [in] the executor
     * @param enabledAnnouncementTypes  [in] 有効にする割り込み種別({@link RadioAnnouncement.Type})<BR>
     * [in] Enabled Announcement Type
     * @param listener                  [in] {@link IRadioAnnouncementListener}
     * <p>
     * for framework use only
     */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public @RadioCommon.Status int setAnnouncementListener(@NonNull Executor executor,
            @NonNull Set<Integer> enabledAnnouncementTypes,
            @NonNull RadioAnnouncement.onAnnouncementUpdatedListener listener) {

        Objects.requireNonNull(executor);
        Objects.requireNonNull(listener);

        int[] types = enabledAnnouncementTypes.stream().mapToInt(Integer::intValue).toArray();
        IRadioAnnouncementListener listenerIface = new IRadioAnnouncementListener.Stub() {
            public void onAnnouncementUpdated(List<RadioAnnouncement> activeAnnouncements) {
                executor.execute(() -> listener.onAnnouncementUpdated(activeAnnouncements));
            }
        };
        synchronized (mCloseHandle) {

            // 既存のlistenerを破棄
            if(mCloseHandle.size() == 1) {
                IRadioCloseHandle oldCloseHandle = mCloseHandle.get(0);
                if (oldCloseHandle != null) {
                    RadioUtils.closeHandle(oldCloseHandle);
                }

                // 解放した要素を破棄
                mCloseHandle.clear();
            }

            // リスナーを追加
            IRadioCloseHandle closeHandle = null;
            try {
                closeHandle = mService.setAnnouncementListener(types, listenerIface);
                CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_RADIOMANAGER_SETANNOUNCEMENTLISTENER);
                if(closeHandle == null) {
                    CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_SETANNOUNCEMENTLISTENER, 1);
                    return RadioCommon.STATUS_ERROR;
                }
            } catch (RemoteException ex) {
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_SETANNOUNCEMENTLISTENER, 2);
                return RadioCommon.STATUS_ERROR;
            }
            Objects.requireNonNull(closeHandle);
            mCloseHandle.add(closeHandle);
        }

        return RadioCommon.STATUS_OK;
    }

    /**
     * Announcement種別の取得<BR>
     * Get Announcement Type
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-getAnnouncementType-V01#
     * @return AnnouncementType
     */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public Set<Integer> getAnnouncementType() {

        if(mService == null) {
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_GETANNOUNCEMENTTYPE, 0);
            return new HashSet<Integer>();
        }

        CyclicLogRadioManager.getAnnouncementType();

        int[] enableds = null;
        Set<Integer> setEnableds = new HashSet<Integer>();
        try {
            enableds = mService.getAnnouncementType();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_RADIOMANAGER_GETANNOUNCEMENTTYPE);
        } catch (RemoteException ex) {
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_GETANNOUNCEMENTTYPE, 1);
            return new HashSet<Integer>();
        }

        for(int i=0; i < enableds.length; i++) {
            setEnableds.add(enableds[i]);
        }
        return setEnableds;
    }

    /**
     * サポートする放送種別の設定<BR>
     * Support Band Settings
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-setBroadcastProperties-V01#
     * <p>
     * サポートするBand種別を設定します。<BR>
     * Set the supported band type.<BR>
     * 機種の設定によって特定の放送規格を無効にする場合に使用します。<BR>
     * Used to invalidate specific broadcast standards depending on model setting.
     * @return {@link RadioCommon.Status}
     * @param enabledBandTypes  [in] Band種別({@link RadioStandard.Band})<BR>[in] Band Types({@link RadioStandard.Band})
     */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public @RadioCommon.Status int setBroadcastProperties(@NonNull Set<Integer> enabledBandTypes) {

        if(mService == null) {
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_SETBROADCASTPROPERTIES, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        }

        if(enabledBandTypes == null) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_RADIOMANAGER_SETBROADCASTPROPERTIES, 0, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        int[] types = enabledBandTypes.stream().mapToInt(Integer::intValue).toArray();

        CyclicLogRadioManager.setBroadcastProperties(types);

        try {
            @RadioCommon.Status int result = mService.setBroadcastProperties(types);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_RADIOMANAGER_SETBROADCASTPROPERTIES, result);
            return result;
        } catch (RemoteException ex) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to enabledBandTypes:" + ex);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_SETBROADCASTPROPERTIES, 1);
            return RadioCommon.STATUS_ERROR;
        }
    }

    /**
     * サポートするTuner種別の設定<BR>
     * Support Tuner Type Settings
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-setTunerProperties-V01#
     * <p>
     * サポートするTuner種別を設定します。<BR>
     * Set the supported tuner type.<BR>
     * 機種の設定によって特定の放送規格を無効にする場合に使用します。<BR>
     * Used to invalidate specific tuner depending on model setting.
     * @return {@link RadioCommon.Status}
     * @param enabledTunerTypes  [in] Tuner種別<BR>[in] Tuner Types
     */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public @RadioCommon.Status int setTunerProperties(@NonNull List<TunerProperties> enabledTunerTypes) {

        if(mService == null) {
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_SETTUNERPROPERTIES, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        }

        if(enabledTunerTypes == null) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_RADIOMANAGER_SETTUNERPROPERTIES, 0, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogRadioManager.setTunerProperties(enabledTunerTypes);

        try {
            @RadioCommon.Status int result = mService.setTunerProperties(enabledTunerTypes);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_RADIOMANAGER_SETTUNERPROPERTIES, result);
            return result;
        } catch (RemoteException ex) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to setTunerProperties:" + ex);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_SETTUNERPROPERTIES, 1);
            return RadioCommon.STATUS_ERROR;
        }
    }

    /**
     * RadioServiceインタフェースのインスタンス<BR>
     * RadioService Interface instance
     */
    @NonNull private IRadioService mService;

    /**
     * Singleton
     */
    private static final RadioManager mManager = new RadioManager();

    /**
     * Logの作成フラグ
     * <p>
     * APIが呼び出し元のThreadで行われるため、getInstanceでログを生成しているが<BR>
     * リオープンの際に問題があるため1度のみ行うようにする
     */
    private boolean mFlgCreateLog = false;

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-RadioManager-V01#
     */
    private RadioManager() {
    }

    /**
     * serviceのBind
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-bindService-V01#
     * @return {@link RadioCommon.Status}
     * @param context           [in] context
     * @param serviceConnection [in] serviceConnection
     */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public @RadioCommon.Status int bindService(Context context, ServiceConnection serviceConnection) {
        if(context == null) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_RADIOMANAGER_BINDSERVICE, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;

        }
        if(serviceConnection == null) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_RADIOMANAGER_BINDSERVICE, 2, 0);
            return RadioCommon.STATUS_BAD_VALUE;

        }

        CyclicLogRadioManager.bindService(context, serviceConnection);

        // BroadcastRadioServiceのBind
        Intent intentBroadcastRadioService = new Intent () ;
        intentBroadcastRadioService.setClassName("com.mitsubishielectric.ahu.appservice.broadcastradioservice" ,
            "com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService") ;
        boolean bResult = context.bindService(intentBroadcastRadioService, serviceConnection, Context.BIND_AUTO_CREATE);
        if(bResult == false) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to bindService");
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_BINDSERVICE, 1);
            return RadioCommon.STATUS_ERROR;
        }

        CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_RADIOMANAGER_BINDSERVICE, RadioCommon.STATUS_OK);
        return RadioCommon.STATUS_OK;
    }

    /**
     * Binderの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-setBinder-V01#
     * @return {@link RadioCommon.Status}
     * @param iBinder   [in] IBinder
     */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public @RadioCommon.Status int setBinder(IBinder iBinder) {
        if(iBinder == null) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_RADIOMANAGER_SETBINDER, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;

        }

        CyclicLogRadioManager.setBinder(iBinder);

        try {
            mService = IRadioService.Stub.asInterface(iBinder);
        } catch (ClassCastException ex) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "Failed to setBinder:" + ex);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_RADIOMANAGER_SETBINDER, 1);
            return RadioCommon.STATUS_ERROR;
        }

        CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_RADIOMANAGER_SETBINDER, RadioCommon.STATUS_OK);
        return RadioCommon.STATUS_OK;
    }

    /**
     * RadioManagerの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-getInstance-V01#
     * <p>
     * iBinderの設定がない場合はnullを返却します
     * @return {@link RadioManager} or null
     */
    @RequiresPermission("com.mitsubishielectric.ahu.appservice.broadcastradioservice.permission.ACCESS_BROADCAST_RADIO")
    public static RadioManager getInstance() {

        mManager.initializeManagerLog();
        CyclicLogRadioManager.getInstance();
        return mManager;
    }

    /**
     * RadioManager用Logの初期化
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-initializeManagerLog-V01#
     */
    public void initializeManagerLog() {

        // 以降Managerのサイクリックログを有効にする(1度だけ動作するようにする)
        if(mFlgCreateLog == false) {
            mFlgCreateLog = true;
            CyclicLogCommon.initializeManager();
        }

    }

    /**
     * ConfigFlagパラメータチェック<BR>ConfigFlag parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-checkConfigFlag-V01#
     * @param value [in] 値<BR>[in] value
     * @return {@code true}
     * {@code false}
     */
    public static boolean checkConfigFlag(@ConfigFlag int value){
        if((CONFIG_FLAG_MIN <= value) && (value <= CONFIG_FLAG_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * TunerStatusパラメータチェック<BR> parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-checkTunerStatus-V01#
     * @param value [in] 値<BR>[in] value
     * @return {@code true}
     * {@code false}
     */
    public static boolean checkTunerStatus(@TunerStatus int value){
        if((TUNER_STATUS_MIN <= value) && (value <= TUNER_STATUS_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * DiagModeパラメータチェック<BR>DiagMode parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-checkDiagMode-V01#
     * @param value [in] 値<BR>[in] value
     * @return {@code true}
     * {@code false}
     */
    public static boolean checkDiagMode(@DiagMode int value){
        if((DIAG_MIN <= value) && (value <= DIAG_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * CancelTypeパラメータチェック<BR> Cancel Type parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioManager-checkCancelType-V01#
     * @param value [in] 値<BR>[in] value
     * @return {@code true}
     * {@code false}
     */
    public static boolean checkCancelType(@CancelType int value){
        if((CANCEL_TYPE_MIN <= value) && (value <= CANCEL_TYPE_MAX)) {
            return true;
        }
        return false;
    }
}