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

import android.annotation.IntDef;
import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.Parcel;
import android.os.Parcelable;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * 放送局を選局するために必要な識別子を管理するクラス
 * <p>
 * 放送局を選局するために必要な識別子のセットを管理する<BR>
 * 使用用途が多岐にわたっており使いにためアプリケーションには隠ぺいしたInterfaceを提供する
 */
public final class ProgramSelector implements Parcelable {

    /**
     * Invalid Id
     */
    public static final int IDENTIFIER_TYPE_INVALID = 0;
    /**
     * Frequency(kHz)
     */
    public static final int IDENTIFIER_TYPE_AMFM_FREQUENCY = 1;
    /**
     * PI(16bit)
     */
    public static final int IDENTIFIER_TYPE_RDS_PI = 2;
    /**
     * HD Radioの64bit ID<BR>
     * 64bit compound primary identifier for HD Radio.<BR>
     * <BR>
     * Consists of (from the LSB):<BR>
     * - 32bit: Station ID number;<BR>
     * - 4bit: HD_SUBCHANNEL;<BR>
     * - 18bit: AMFM_FREQUENCY.<BR>
     * The remaining bits should be set to zeros when writing on the chip side and ignored when read.
     */
    public static final int IDENTIFIER_TYPE_HD_STATION_ID_EXT = 3;
    /**
     * HD Radioサブチャネル(0-7)<BR>
     * HD Radio subchannel - a value of range 0-7.<BR>
     * <BR>
     * - 0:MPS<BR>
     * - 1-7:SPS<BR>
     * The subchannel index is 0-based (where 0 is MPS and 1..7 are SPS),<BR>
     * as opposed to HD Radio standard (where it's 1-based).<BR>
     * see {@link RadioStandard.HdRadioSubChannel}
     *
     * @deprecated use IDENTIFIER_TYPE_HD_STATION_ID_EXT instead
     */
    @Deprecated
    public static final int IDENTIFIER_TYPE_HD_SUBCHANNEL = 4;
    /**
     * 64bit additional identifier for HD Radio.<BR>
     * <BR>
     * Due to Station ID abuse, some HD_STATION_ID_EXT identifiers may be not globally unique.<BR>
     * To provide a best-effort solution, a short version of
     * station name may be carried as additional identifier and may be used
     * by the Tuner hardware to double-check tuning.<BR>
     * <BR>
     * The name is limited to the first 8 A-Z0-9 characters (lowercase letters
     * must be converted to uppercase). <BR>
     * Encoded in little-endian ASCII: the first character of the name is the LSB.<BR>
     * <BR>
     * For example: "Abc" is encoded as 0x434241.
     */
    public static final int IDENTIFIER_TYPE_HD_STATION_NAME = 10004;
    /**
     * DAB 24bit ID<BR>
     * - 16bit: SId<BR>
     * - 8bit: ECC code<BR>
     *
     * @deprecated use IDENTIFIER_TYPE_DAB_SID_EXT instead
     */
    @Deprecated
    public static final int IDENTIFIER_TYPE_DAB_SIDECC = 5;
    /**
     * DAB 29bit ID
     * <BR>
     * Consists of (from the LSB):<BR>
     * - 1bit: Secondary component owned flag
     * - 16bit: SId;<BR>
     * - 8bit: ECC code;<BR>
     * - 4bit: SCIdS.<BR>
     * <BR>
     * This definition has been updated from AOSP source code.
     */
    public static final int IDENTIFIER_TYPE_DAB_SID_EXT = IDENTIFIER_TYPE_DAB_SIDECC;
    /**
     * DAB Ensemble(16bit)
     */
    public static final int IDENTIFIER_TYPE_DAB_ENSEMBLE = 6;
    /**
     * DAB SCID(12bit)
     */
    public static final int IDENTIFIER_TYPE_DAB_SCID = 7;
    /**
     * DAB Frequency(kHz)
     */
    public static final int IDENTIFIER_TYPE_DAB_FREQUENCY = 8;
    /**
     * DRMO ServiceId(24bit)
     */
    public static final int IDENTIFIER_TYPE_DRMO_SERVICE_ID = 9;
    /**
     * DRMOFrequency(kHz)
     */
    public static final int IDENTIFIER_TYPE_DRMO_FREQUENCY = 10;
    /**
     * DRMO Modulation<BR>
     * 1: AM, 2:FM
     * @deprecated use IDENTIFIER_TYPE_DRMO_FREQUENCY instead
     */
    @Deprecated
    public static final int IDENTIFIER_TYPE_DRMO_MODULATION = 11;
    /**
     * SiriusXM ServiceId
     */
    public static final int IDENTIFIER_TYPE_SXM_SERVICE_ID = 12;
    /**
     * SiriusXM Channel Number (0-999 range)
     */
    public static final int IDENTIFIER_TYPE_SXM_CHANNEL = 13;

    /**
     * TI Frequency (kHz)
     */
    public static final int IDENTIFIER_TYPE_VENDOR_TI_FREQUENCY = IDENTIFIER_TYPE_AMFM_FREQUENCY;

    /**
     * ベンダ固有ID種別(開始値)<BR>
     * Primary identifier for vendor-specific radio technology.<BR>
     * The value format is determined by a vendor.<BR>
     * <BR>
     * It must not be used in any other programType than corresponding VENDOR
     * type between VENDOR_START and VENDOR_END<BR>
     * (eg. identifier type 1015 must not be used in any program type other than 1015).
     */
    public static final int IDENTIFIER_TYPE_VENDOR_START = 1000;
    /**
     * ベンダ固有ID種別(終了値)<BR>
     * see IDENTIFIER_TYPE_VENDOR_START
     */
    public static final int IDENTIFIER_TYPE_VENDOR_END = 1999;
    /**
     * @deprecated use IDENTIFIER_TYPE_VENDOR_START instead
     */
    @Deprecated
    public static final int IDENTIFIER_TYPE_VENDOR_PRIMARY_START = IDENTIFIER_TYPE_VENDOR_START;
    /**
     * @deprecated use IDENTIFIER_TYPE_VENDOR_END instead
     */
    @Deprecated
    public static final int IDENTIFIER_TYPE_VENDOR_PRIMARY_END = IDENTIFIER_TYPE_VENDOR_END;
    @IntDef(prefix = { "IDENTIFIER_TYPE_" }, value = {
        IDENTIFIER_TYPE_INVALID,
        IDENTIFIER_TYPE_AMFM_FREQUENCY,
        IDENTIFIER_TYPE_RDS_PI,
        IDENTIFIER_TYPE_HD_STATION_ID_EXT,
        IDENTIFIER_TYPE_HD_SUBCHANNEL,
        IDENTIFIER_TYPE_HD_STATION_NAME,
        IDENTIFIER_TYPE_DAB_SID_EXT,
        IDENTIFIER_TYPE_DAB_SIDECC,
        IDENTIFIER_TYPE_DAB_ENSEMBLE,
        IDENTIFIER_TYPE_DAB_SCID,
        IDENTIFIER_TYPE_DAB_FREQUENCY,
        IDENTIFIER_TYPE_DRMO_SERVICE_ID,
        IDENTIFIER_TYPE_DRMO_FREQUENCY,
        IDENTIFIER_TYPE_DRMO_MODULATION,
        IDENTIFIER_TYPE_SXM_SERVICE_ID,
        IDENTIFIER_TYPE_SXM_CHANNEL,
        IDENTIFIER_TYPE_VENDOR_TI_FREQUENCY,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IdentifierType {}

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXT用マスク<BR>
     * セカンダリコンポーネント保持フラグ取得<BR>
     * IDENTIFIER_TYPE_DAB_SID_EXTも参照ください。
     */
    private static final long DAB_SID_EXT_MASK_TYPE_HAS_SECONDARY      = 0x10000000;
    /**
     * IDENTIFIER_TYPE_DAB_SID_EXT用マスク<BR>
     * SID取得<BR>
     * IDENTIFIER_TYPE_DAB_SID_EXTも参照ください。
     */
    private static final long DAB_SID_EXT_MASK_TYPE_SID                = 0x0FFFF000;
    /**
     * IDENTIFIER_TYPE_DAB_SID_EXT用マスク<BR>
     * ECC取得<BR>
     * IDENTIFIER_TYPE_DAB_SID_EXTも参照ください。
     */
    private static final long DAB_SID_EXT_MASK_TYPE_ECC                = 0x00000FF0;
    /**
     * IDENTIFIER_TYPE_DAB_SID_EXT用マスク<BR>
     * SCIds取得<BR>
     * IDENTIFIER_TYPE_DAB_SID_EXTも参照ください。
     */
    private static final long DAB_SID_EXT_MASK_TYPE_SCIDS              = 0x0000000F;
    /**
     * IDENTIFIER_TYPE_DAB_SID_EXT用マスク<BR>
     * PrimaryID取得<BR>
     * IDENTIFIER_TYPE_DAB_SID_EXTも参照ください。
     */
    private static final long DAB_SID_EXT_MASK_TYPE_PRIMARY            = 0xFFFFFFF0;
    /**
     * IDENTIFIER_TYPE_DAB_SID_EXT用ビットシフト<BR>
     * セカンダリコンポーネント保持フラグ取得<BR>
     * IDENTIFIER_TYPE_DAB_SID_EXTも参照ください。
     */
    private static final long DAB_SID_EXT_BITSHIFT_TYPE_HAS_SECONDARY  = 28;
    /**
     * IDENTIFIER_TYPE_DAB_SID_EXT用ビットシフト<BR>
     * SID取得<BR>
     * IDENTIFIER_TYPE_DAB_SID_EXTも参照ください。
     */
    private static final long DAB_SID_EXT_BITSHIFT_TYPE_SID            = 12;
    /**
     * IDENTIFIER_TYPE_DAB_SID_EXT用ビットシフト<BR>
     * ECC取得<BR>
     * IDENTIFIER_TYPE_DAB_SID_EXTも参照ください。
     */
    private static final long DAB_SID_EXT_BITSHIFT_TYPE_ECC            = 4;

    /**
     * WaveBand種別({@link RadioStandard.Band})
     */
    private final @RadioStandard.Band int mBand;
    /**
     * Primary識別子
     */
    private final @NonNull Identifier mPrimaryId;
    /**
     * Secondary識別子のリスト
     */
    private final @NonNull Identifier[] mSecondaryIds;

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-ProgramSelector-V01#
     * <p>
     * 選局識別子の作成<BR>
     * 使用用途が多岐にわたっており使いにためアプリケーションには隠ぺいしたInterfaceを提供する
     * @param band      [in] WaveBand種別({@link RadioStandard.Band})
     * @param primaryId     [in] Primary識別子
     * {@code Frequency選局} Frequency(KHz)
     * {@code ServiceId選局} PhysicalId
     * @param secondaryIds  [in] Secondary識別子<BR>
     * 通常はこの値は1つだけ使用する
     * {@code Frequency選局} SubChannel
     * {@code ServiceId選局} LogicalId
     * @throws IllegalArgumentException セカンダリ放送局IDリストが不正の場合
     * @throws NullPointerException 放送局IDがnullの場合
     */
    public ProgramSelector(@RadioStandard.Band int band, @NonNull Identifier primaryId,
            @Nullable Identifier[] secondaryIds) {

        if (secondaryIds == null) {
            secondaryIds = new Identifier[0];
        }

        if (Stream.of(secondaryIds).anyMatch(id -> id == null)) {
            throw new IllegalArgumentException("secondaryIds list must not contain nulls");
        }
        mBand = band;
        mPrimaryId = Objects.requireNonNull(primaryId);
        mSecondaryIds = new Identifier[secondaryIds.length];
        for(int i = 0; i < secondaryIds.length; i++) {
            mSecondaryIds[i] = secondaryIds[i].cloneInstance();
        }
    }

    /**
     * WaveBand種別取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getBand-V01#
     * @return WaveBand種別({@link RadioStandard.Band})
     * @throws none
     */
    public @RadioStandard.Band int getBand() {
        return mBand;
    }

    /**
     * Primary識別子取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getPrimaryId-V01#
     * @return Primary識別子
     * @throws none
     */
    public @NonNull Identifier getPrimaryId() {
        return mPrimaryId;
    }

    /**
     * Secondary識別子のリスト取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getSecondaryIds-V01#
     * <p>
     * このインターフェイスで取得した値は変更しないでください
     * @return Secondary識別子のリスト
     * @throws none
     */
    public @NonNull Identifier[] getSecondaryIds() {

        Identifier[] secondaryIds = new Identifier[mSecondaryIds.length];
        for(int i = 0; i < mSecondaryIds.length; i++) {
            secondaryIds[i] = mSecondaryIds[i].cloneInstance();
        }
        return secondaryIds;
    }

    /**
     * 指定放送局ID種別の最初の値取得<BR>
     * Looks up an identifier of a given type (either primary or secondary).
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getFirstId-V01#
     * <p>
     * 引数：type がメンバ変数：mSecondaryIds 内の送局ID種別と一致する場合、最初に一致したID種別の値を返す<BR>
     * If there are multiple identifiers if a given type, then first in order (where primary id is
     * before any secondary) is selected.<BR>
     * 引数：type がメンバ変数：mPrimaryId の送局ID種別と一致する場合、メンバ変数：mPrimaryId の値を返す<BR>
     * 一致する放送局ID種別がない場合、IllegalArgumentExceptionを送出する
     * @return 放送局ID種別の値<BR>identifier value, if found.
     * @param type  [in] ID種別<BR>type type of identifier.
     * @throws IllegalArgumentException 一致する放送局ID種別がない場合
     * @throws IllegalArgumentException, if not found.
     */
    public long getFirstId(@IdentifierType int type) {
        if (mPrimaryId.getType() == type) {
            return mPrimaryId.getValue();
        }

        for (Identifier id : mSecondaryIds) {
            if (id.getType() == type) {
                return id.getValue();
            }
        }
        throw new IllegalArgumentException("Identifier " + type + " not found");
    }

    /**
     * 周波数選局用のProgramSelectorを作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-createFrequencySelector-V01#
     * @return ProgramSelector
     * @param band          [in] Band({@link RadioStandard.Band})
     * @param frequency     [in] frequency(KHz)
     * @param subChannel    [in] HD Radio subchannel({@link RadioStandard.HdRadioSubChannel})
     * <p>
     * for framework use only
     */
    public static @NonNull ProgramSelector createFrequencySelector(
            @RadioStandard.Band int band, int frequency, @RadioStandard.HdRadioSubChannel int subChannel) {

        // primary識別子生成
        Identifier primary;
        if(band == RadioStandard.BAND_DAB) {
            primary = new Identifier(IDENTIFIER_TYPE_DAB_FREQUENCY, frequency);
        } else {
            primary = new Identifier(IDENTIFIER_TYPE_AMFM_FREQUENCY, frequency);
        }

        // Secondary識別子生成
        Identifier[] secondary = null;
        if(RadioStandard.HDRADIO_SUBCHANNEL_OFF != subChannel){
            // HD-RadioのSubChannelは0オリジンなので-1する
            secondary = new Identifier[]{
                    new Identifier(IDENTIFIER_TYPE_HD_SUBCHANNEL, subChannel - 1L)};
        }

        return new ProgramSelector(band, primary, secondary);
    }

    /**
     * ServiceId用のProgramSelectorを作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-createServiceIdSelector-V01#
     * @return ProgramSelector
     * @param serviceId [in] serviceId
     * <p>
     * for framework use only
     */
    public static @NonNull ProgramSelector createServiceIdSelector(
        @NonNull RadioManager.ServiceId serviceId) {
        // Band取得
        @RadioStandard.Band int band = serviceId.getBand();

        // primary識別子生成
        Identifier primary = new Identifier(serviceId.getPhysicalIdType(), serviceId.getPhysicalId());

        // Secondary識別子生成
        Identifier[] secondary = new Identifier[]{
            new Identifier(serviceId.getLogicalIdType(), serviceId.getLogicalId())};

        return new ProgramSelector(band, primary, secondary);
    }

    /**
     * SelectorからPrimaryComponent用のSelectorの作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-createPrimaryComponentSelector-V01#
     * <p>
     * IDENTIFIER_TYPE_DAB_SID_EXTのSCIDsを0にしたSelectorを返却する
     * @return PrimaryComponent用のSelector or null
     * @param selctorSecondary  [in] SecondaryComponentのSelector
     * <p>
     * for framework use only
     */
    public static @Nullable ProgramSelector createPrimaryComponentSelector(
        @NonNull ProgramSelector selctorSecondary) {

        // Band
        @RadioStandard.Band int band = selctorSecondary.getBand();
        if(band != RadioStandard.BAND_DAB) {
            return null;
        }

        // primary識別子生成
        Identifier primaryIdOf2nd = selctorSecondary.getPrimaryId();
        if(primaryIdOf2nd == null) {
            return null;
        }
        @IdentifierType int type = primaryIdOf2nd.getType();
        long value = primaryIdOf2nd.getValue();
        Identifier primaryIdOf1st = new Identifier(type, value);

        // Secondary識別子生成
        Identifier[] secondaryIdsOf2nd = selctorSecondary.getSecondaryIds();
        if(secondaryIdsOf2nd.length == 0) {
            return null;
        }
        Identifier[] secondaryIdsOf1st = new Identifier[secondaryIdsOf2nd.length];
        for(int i = 0; i < secondaryIdsOf2nd.length; i++) {
            @IdentifierType int typeSecondary = secondaryIdsOf2nd[0].getType();
            long valueSecondary = ProgramSelector.getPrimaryComponentId(typeSecondary, secondaryIdsOf2nd[0].getValue());
            secondaryIdsOf1st[i] = new Identifier(typeSecondary, valueSecondary);
        }

        return new ProgramSelector(band, primaryIdOf1st, secondaryIdsOf1st);
    }

    /**
     * ProgramInfoの情報からPrimaryComponent用のSelectorの作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-createPrimaryComponentSelectorFromProgramInfo-V01#
     * @return PrimaryComponent用のSelector or null
     * @param band          [in] {@link RadioStandard.Band}
     * @param physicalId    [in] 物理情報(周波数)
     * @param logicalId     [in] 論理情報(SIDなど)
     * <p>
     * for framework use only
     */
    public static @Nullable ProgramSelector createPrimaryComponentSelectorFromProgramInfo(
        @RadioStandard.Band int band,
        @Nullable Identifier physicalId,
        @Nullable Identifier logicalId) {

        if(band != RadioStandard.BAND_DAB) {
            return null;
        }

        if(physicalId == null) {
            return null;
        }

        if(logicalId == null) {
            return null;
        }

        // primary識別子生成
        Identifier primaryIdOf1st = new Identifier(physicalId.getType(), physicalId.getValue());

        // Secondary識別子生成
        @IdentifierType int type = logicalId.getType();
        long value = ProgramSelector.getPrimaryComponentId(type, logicalId.getValue());
        Identifier[] secondaryIdsOf1st = new Identifier[]{
            new Identifier(type, value)};

        return new ProgramSelector(band, primaryIdOf1st, secondaryIdsOf1st);
    }

    /**
     * PrimaryComponentIdの値を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getPrimaryComponentId-V01#
     * @return PrimaryComponentの値
     * @param type      [in] ID種別({@link IdentifierType})
     * @param value     [in] IDに対応する値
     */
    private static long getPrimaryComponentId(int type, long value) {

        // IDENTIFIER_TYPE_DAB_SID_EXTでない場合はそのまま値を返却
        if(type != IDENTIFIER_TYPE_DAB_SID_EXT) {
            return value;
        }

        // SecondaryComponentの場合のみ処理する
        long newValue = value;
        if((newValue & DAB_SID_EXT_MASK_TYPE_SCIDS) != 0) {

            // SCIdsをマスク後、Secondary所持フラグを有効にする
            newValue = (newValue & DAB_SID_EXT_MASK_TYPE_PRIMARY) | DAB_SID_EXT_MASK_TYPE_HAS_SECONDARY;
        }

        return newValue;
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTのValueを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getIdentifierTypeDabSidExtValue-V01#
     * @return IDENTIFIER_TYPE_DAB_SID_EXTのValue / 取得できない場合は0
     */
    private long getIdentifierTypeDabSidExtValue() {

        // BandがDABでない場合は0
        if(mBand != RadioStandard.BAND_DAB) {
            return 0;
        }

        long sIdExt = 0;
        try {
            sIdExt = getFirstId(IDENTIFIER_TYPE_DAB_SID_EXT);

        } catch (IllegalArgumentException ex) {
            // NOP
        }

        return sIdExt;
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからセカンダリコンポーネントを所持しているか取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-hasSecondaryComponent-V01#
     * <p>
     * @return true / false
     * <p>
     * for framework use only
     */
    public boolean hasSecondaryComponent() {

        long sIdExt = getIdentifierTypeDabSidExtValue();
        return hasSecondaryComponentFromIdentifierValue(sIdExt);
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからセカンダリコンポーネントを所持しているか取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-hasSecondaryComponentFromIdentifier-V01#
     * <p>
     * @return true / false
     * @param id    [in] {@link Identifier}
     * <p>
     * for framework use only
     */
    public static boolean hasSecondaryComponentFromIdentifier(Identifier id) {

        // 意図しない種別はfalse
        if(id.getType() != IDENTIFIER_TYPE_DAB_SID_EXT) {
            return false;
        }

        return hasSecondaryComponentFromIdentifierValue(id.getValue());
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからセカンダリコンポーネントを所持しているか取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-hasSecondaryComponentFromIdentifierValue-V01#
     * <p>
     * @return true / false
     * @param value [in] Identifierの値
     */
    private static boolean hasSecondaryComponentFromIdentifierValue(long value) {

        // 0以下は不正値
        if(value <= 0) {
            return false;
        }

        long flg = (value & DAB_SID_EXT_MASK_TYPE_HAS_SECONDARY) >> DAB_SID_EXT_BITSHIFT_TYPE_HAS_SECONDARY;
        if(flg != 0) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからSIDを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getIdentifierTypeDabSidExtValue-V01#
     * <p>
     * @return SID
     * <p>
     * for framework use only
     */
    public long getSId() {

        long sIdExt = getIdentifierTypeDabSidExtValue();
        return getSIdFromIdentifierValue(sIdExt);
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからSIDを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getSIdFromIdentifier-V01#
     * <p>
     * @return SID
     * @param id    [in] {@link Identifier}
     * <p>
     * for framework use only
     */
    public static long getSIdFromIdentifier(Identifier id) {

        // 意図しない種別は0
        if(id.getType() != IDENTIFIER_TYPE_DAB_SID_EXT) {
            return 0;
        }

        return getSIdFromIdentifierValue(id.getValue());
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからSIDを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getSIdFromIdentifierValue-V01#
     * <p>
     * @return SID
     * @param value [in] Identifierの値
     */
    private static long getSIdFromIdentifierValue(long value) {

        // 0以下は不正値として0を返却する
        if(value <= 0) {
            return 0;
        }

        return (value & DAB_SID_EXT_MASK_TYPE_SID) >> DAB_SID_EXT_BITSHIFT_TYPE_SID;
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからECCを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getIdentifierTypeDabSidExtValue-V01#
     * <p>
     * @return ECC
     * <p>
     * for framework use only
     */
    public long getEcc() {

        long sIdExt = getIdentifierTypeDabSidExtValue();
        return getEccFromIdentifierValue(sIdExt);
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからECCを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getEccFromIdentifier-V01#
     * <p>
     * @return ECC
     * @param id    [in] {@link Identifier}
     * <p>
     * for framework use only
     */
    public static long getEccFromIdentifier(Identifier id) {

        // 意図しない種別はfalse
        if(id.getType() != IDENTIFIER_TYPE_DAB_SID_EXT) {
            return 0;
        }

        return getEccFromIdentifierValue(id.getValue());
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからECCを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getEccFromIdentifierValue-V01#
     * <p>
     * @return ECC
     * @param value [in] Identifierの値
     */
    private static long getEccFromIdentifierValue(long value) {

        // 0以下は不正値として0を返却する
        if(value <= 0) {
            return 0;
        }

        return (value & DAB_SID_EXT_MASK_TYPE_ECC) >> DAB_SID_EXT_BITSHIFT_TYPE_ECC;
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからSCIdSを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getSCIdS-V01#
     * <p>
     * @return SCIdS
     * <p>
     * for framework use only
     */
    public long getSCIdS() {

        long sIdExt = getIdentifierTypeDabSidExtValue();
        return getSCIdSFromIdentifierValue(sIdExt);
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからECCを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getSCIdSFromIdentifier-V01#
     * <p>
     * @return SCIdS
     * @param id    [in] {@link Identifier}
     * <p>
     * for framework use only
     */
    public static long getSCIdSFromIdentifier(Identifier id) {

        // 意図しない種別はfalse
        if(id.getType() != IDENTIFIER_TYPE_DAB_SID_EXT) {
            return 0;
        }

        return getSCIdSFromIdentifierValue(id.getValue());
    }

    /**
     * IDENTIFIER_TYPE_DAB_SID_EXTからECCを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-getSCIdSFromIdentifierValue-V01#
     * <p>
     * @return SCIdS
     * @param value [in] Identifierの値
     */
    private static long getSCIdSFromIdentifierValue(long value) {

        // 0以下は不正値として0を返却する
        if(value <= 0) {
            return 0;
        }

        return (value & DAB_SID_EXT_MASK_TYPE_SCIDS);
    }

    /**
     * ログ用文字列生成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-toString-V01#
     * <p>
     * メンバ変数よりログ用文字列を生成する
     * @return 生成したログ用文字列
     * @throws none
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("ProgramSelector(type=").append(mBand)
                .append(", primary=").append(mPrimaryId);
        for (Identifier id : mSecondaryIds) {
            sb.append(", secondary=").append(id);
        }
        sb.append(")");
        return sb.toString();
    }

    /**
     * ハッシュコード生成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-hashCode-V01#
     * <p>
     * メンバ変数よりハッシュコードを生成する<BR>
     * secondaryIdsは無視されます
     * @return 生成したハッシュコード
     * @throws none
     */
    @Override
    public int hashCode() {
        // secondaryIds is ignored for equality/hashing
        return Objects.hash(mBand, mPrimaryId);
    }

    /**
     * オブジェクト等価チェック
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-equals-V01#
     * <p>
     * 引数：obj の等価をチェックする<BR>
     * secondaryIdsは無視されます
     * @return オブジェクト等価チェック結果
     * @param obj   [in] オブジェクト
     * @throws none
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ProgramSelector)) {
            return false;
        }
        ProgramSelector other = (ProgramSelector) obj;
        // secondaryIds is ignored for equality/hashing
        if(other.getBand() != mBand){
            return false;
        }
        if(mPrimaryId.equals(other.getPrimaryId()) == false) {
            return false;
        }
        return true;
    }

    /**
     * Parcelを入力とするコンストラクタ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-ProgramSelector-2-V01#
     * <p>
     * Parcel保存データよりメンバ変数の値を復元するumentExceptionを送出する
     * @param in Parcel保存データ
     * @throws IllegalArgumentException セカンダリ放送局IDリストが不正の場合
     */
    private ProgramSelector(Parcel in) {
        mBand = in.readInt();
        mPrimaryId = in.readTypedObject(Identifier.CREATOR);
        mSecondaryIds = in.createTypedArray(Identifier.CREATOR);
        if (Stream.of(mSecondaryIds).anyMatch(id -> id == null)) {
            throw new IllegalArgumentException("secondaryIds list must not contain nulls");
        }
    }

    /**
     * Parcelデータ書き込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-writeToParcel-V01#
     * <p>
     * メンバ変数の値をParcelデータとして書き込む
     * @param dest      [in] Parcel保存データ
     * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ
     * @throws none
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mBand);
        dest.writeTypedObject(mPrimaryId, 0);
        dest.writeTypedArray(mSecondaryIds, 0);
    }

    /**
     * オブジェクトの種類返却
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ProgramSelector-describeContents-V01#
     * <p>
     * 内包されるオブジェクトの種類を返却する
     * @return 0
     * @throws none
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Parcelable.Creatorインターフェースの実装<BR>
     * Implementation of Parcelable.Creator Interface
     */
    public static final Parcelable.Creator<ProgramSelector> CREATOR =
            new Parcelable.Creator<ProgramSelector>() {

        /**
         * createFromParcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Creator-createFromParcel-V01#
         * @param in    [in] Parcel
         * @return Instance
         */
        public ProgramSelector createFromParcel(Parcel in) {
            return new ProgramSelector(in);
        }

        /**
         * newArray
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Creator-newArray-V01#
         * @param size  [in] size
         * @return Instance
         */
        public ProgramSelector[] newArray(int size) {
            return new ProgramSelector[size];
        }
    };

    /**
     * Identifierクラス<BR>
     * A single program identifier component, eg. frequency or channel ID.
     * <p>
     * valueフィールドはtypeに対応する形式の値が保持される<BR>
     * The long value field holds the value in format described in comments for IdentifierType constants.
     */
    public static final class Identifier implements Parcelable {
        /**
         * ID種別({@link IdentifierType})
         */
        private final @IdentifierType int mType;
        /**
         * ID種別に対応する値
         */
        private final long mValue;

        /**
         * コンストラクタ
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-Identifier-V01#
         * <p>
         * メンバ変数の初期化を行う<BR>
         * 引数：type をメンバ変数：mType に設定する<BR>
         * 引数：value をメンバ変数：mValue 設定する<BR>
         * @param type      [in] ID種別({@link IdentifierType})
         * @param value     [in] IDの値
         * @throws none
         */
        public Identifier(@IdentifierType int type, long value) {
            if (type == IDENTIFIER_TYPE_HD_STATION_NAME) {
                // see getType
                type = IDENTIFIER_TYPE_HD_SUBCHANNEL;
            }
            mType = type;
            mValue = value;
        }

        /**
         * ID種別取得<BR>
         * Type of an identifier.
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-getType-V01#
         * <p>
         * メンバ変数：mType を返す
         * @return ID種別<BR>type of an identifier.
         * @throws none
         */
        public @IdentifierType int getType() {
            if (mType == IDENTIFIER_TYPE_HD_SUBCHANNEL && mValue > 10) {
                /* HD_SUBCHANNEL and HD_STATION_NAME use the same identifier type, but they differ
                 * in possible values: sub channel is 0-7, station name is greater than ASCII space
                 * code (32).
                 */
                return IDENTIFIER_TYPE_HD_STATION_NAME;
            }
            return mType;
        }

        /**
         * ID種別に対応する値取得<BR>
         * Value of an identifier.
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-getValue-V01#
         * <p>
         * メンバ変数：mValue を返す<BR>
         * Its meaning depends on identifier type, ie. for IDENTIFIER_TYPE_AMFM_FREQUENCY type,
         * the value is a frequency in kHz.<BR>
         * <BR>
         * The range of a value depends on its type; it does not always require the whole long
         * range. Casting to necessary type (ie. int) without range checking is correct in front-end
         * code - any range violations are either errors in the framework or in the
         * HAL implementation. For example, IDENTIFIER_TYPE_AMFM_FREQUENCY always fits in int,
         * as Integer.MAX_VALUE would mean 2.1THz.
         * @return IDの値<BR>value of an identifier.
         * @throws none
         */
        public long getValue() {
            return mValue;
        }

        /**
         * ログ用文字列生成
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-toString-V01#
         * <p>
         * メンバ変数よりログ用文字列を生成する
         * @return 生成したログ用文字列
         * @throws none
         */
        @Override
        public String toString() {
            return "Id(" + mType + ", " + mValue + ")";
        }

        /**
         * ハッシュコード生成
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する
         * @return 生成したハッシュコード
         * @throws none
         */
        @Override
        public int hashCode() {
            return Objects.hash(mType, mValue);
        }

        /**
         * オブジェクト等価チェック
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-equals-V01#
         * <p>
         * 引数：obj の等価をチェックする
         * @return オブジェクト等価チェック結果
         * @param obj   [in] オブジェクト
         * @throws none
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof Identifier)) {
                return false;
            }
            Identifier other = (Identifier) obj;

            if (!Objects.equals(mType, other.getType())) {
                return false;
            }
            if (!Objects.equals(mValue, other.getValue())) {
                return false;
            }

            return true;
        }

        /**
         * clone
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-cloneInstance-V01#
         * <p>
         * @return Identifier
         */
        public Identifier cloneInstance() {
            return new Identifier(mType, mValue);
        }

        /**
         * Parcelを入力とするコンストラクタ
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-Identifier-2-V01#
         * <p>
         * Parcel保存データよりメンバ変数の値を復元する
         * @param in Parcel保存データ
         * @throws none
         */
        private Identifier(Parcel in) {
            mType = in.readInt();
            mValue = in.readLong();
        }

        /**
         * Parcelデータ書き込み
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-writeToParcel-V01#
         * <p>
         * メンバ変数の値をParcelデータとして書き込む
         * @param dest      [in] Parcel保存データ
         * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ
         * @throws none
         */
        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(mType);
            dest.writeLong(mValue);
        }

        /**
         * オブジェクトの種類返却
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-describeContents-V01#
         * <p>
         * 内包されるオブジェクトの種類を返却する
         * @return 0
         * @throws none
         */
        @Override
        public int describeContents() {
            return 0;
        }

        /**
         * Parcelable.Creatorインターフェースの実装<BR>
         * Implementation of Parcelable.Creator Interface
         */
        public static final Parcelable.Creator<Identifier> CREATOR = new Parcelable.Creator<Identifier>() {

            /**
             * createFromParcel
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-Creator-createFromParcel-V01#
             * @param in    [in] Parcel
             * @return Instance
             */
            public Identifier createFromParcel(Parcel in) {
                return new Identifier(in);
            }

            /**
             * newArray
             * <p>
             * Local Trace tag #SWUD-IF-RAD-FW-ProgramSelector-V01#
             * <p>
             * Trace tag #SRC-IF-RAD-ProgramSelector-Identifier-Creator-newArray-V01#
             * @param size  [in] size
             * @return Instance
             */
            public Identifier[] newArray(int size) {
                return new Identifier[size];
            }
        };
    }
}

