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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.android.os.*;

/**
 * HAL⇒FW間の値を変換するためのクラス
 * <p>
 * {@code XXXToHal} FrameworkからHALへの変換
 * {@code XXXFromHal} HALからFrameworkへの変換
 */
class Convert {

    /**
     * Errorのthrow
     * <p>
     * HALより通知された結果をもとにエクセプションを発生させる
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-throwErrorResult-V01#
     * @param action    [in] 処理内容
     * @param result    [in] 結果
     */
    public static void throwErrorResult(String action, int result) {
        switch (result) {
            case e_MeResult.E_ME_OK:
                return;
            case e_MeResult.E_ME_UNKNOWN_ERROR:
                throw new ParcelableException(action + ": UNKNOWN_ERROR");
            case e_MeResult.E_ME_INTERNAL_ERROR:
                throw new ParcelableException(action + ": INTERNAL_ERROR");
            case e_MeResult.E_ME_INVALID_ARGUMENTS:
                throw new IllegalArgumentException(action + ": INVALID_ARGUMENTS");
            case e_MeResult.E_ME_INVALID_STATE:
                throw new IllegalStateException(action + ": INVALID_STATE");
            case e_MeResult.E_ME_NOT_SUPPORTED:
                throw new UnsupportedOperationException(action + ": NOT_SUPPORTED");
            case e_MeResult.E_ME_TIMEOUT:
                throw new ParcelableException(action + ": TIMEOUT");
            default:
                throw new ParcelableException(action + ": unknown error (" + result + ")");
        }
    }

    /**
     * Framework用APIの結果に変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-resultFromHal-V01#
     * @return {@link RadioCommon.Status}
     * @param result    [in] APIの結果
     */
    public static @RadioCommon.Status int resultFromHal(int result) {
        switch (result) {
            case e_MeResult.E_ME_OK:
                return RadioCommon.STATUS_OK;
            case e_MeResult.E_ME_UNKNOWN_ERROR:
                return RadioCommon.STATUS_ERROR;
            case e_MeResult.E_ME_INTERNAL_ERROR:
                return RadioCommon.STATUS_ERROR;
            case e_MeResult.E_ME_INVALID_ARGUMENTS:
                return RadioCommon.STATUS_BAD_VALUE;
            case e_MeResult.E_ME_INVALID_STATE:
                return RadioCommon.STATUS_INVALID_OPERATION;
            case e_MeResult.E_ME_NOT_SUPPORTED:
                return RadioCommon.STATUS_UNSUPPORTED;
            case e_MeResult.E_ME_TIMEOUT:
                return RadioCommon.STATUS_TIMED_OUT;
            default:
                LogUtil.HwLog.w(LogUtil.RADIO_LOG_ID_HAL_CONVERT, "unknown error : " + result);
                return RadioCommon.STATUS_ERROR;
        }
    }

    /**
     * HALより受け取ったVenderInfoをMapに変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-vendorInfoFromHal-V01#
     * @return Map<String, String>
     * @param info  [in] Vender情報
     */
    public static @NonNull Map<String, String> vendorInfoFromHal(@Nullable List<t_MeVendorKeyValue> info) {
        if (info == null) {
            return Collections.emptyMap();
        }

        Map<String, String> map = new HashMap<>();
        for (t_MeVendorKeyValue kvp : info) {
            if (kvp.key == null || kvp.value == null) {
                LogUtil.HwLog.w(LogUtil.RADIO_LOG_ID_HAL_CONVERT, "VendorKeyValue contains null pointers");
                continue;
            }
            map.put(kvp.key, kvp.value);
        }

        return map;
    }

    /**
     * Framework用Deemphasisに変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-fmDeemphasisFromHal-V01#
     * @return {@link RadioStandard.Deemphasis}
     * @param type  [in] Deemphasis
     */
    private static @RadioStandard.Deemphasis int fmDeemphasisFromHal(int type) {

        if((type & e_MeDeemphasis.E_ME_D50) != 0){
            return RadioStandard.DEEMPHASIS_D50;
        }

        if((type & e_MeDeemphasis.E_ME_D75) != 0){
            return RadioStandard.DEEMPHASIS_D75;
        }

        return RadioStandard.DEEMPHASIS_UNKOWN;
    }

    /**
     * Framework用RDS種別に変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-fmRdsFromHal-V01#
     * @return {@link RadioStandard.RdsType}
     * @param type  [in] RDS種別
     */
    private static @RadioStandard.RdsType int fmRdsFromHal(int type) {

        if((type & e_MeRds.E_ME_RDS) != 0){
            return RadioStandard.RDS_TYPE_RDS;
        }

        if((type & e_MeRds.E_ME_RBDS) != 0){
            return RadioStandard.RDS_TYPE_RBDS;
        }

        return RadioStandard.RDS_TYPE_NONE;
    }

    /**
     * HALより受け取ったRegionConfigからBandDescriptorに変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-bandConfigToBandDescriptors-V01#
     * @return RadioManager.BandDescriptor
     * @param bandsSupported    [in] サポートしているBand
     * @param amFmconfig        [in] AM/FM Config
     * @param dabConfig         [in] DAB Config
     */
    private static @NonNull RadioManager.BandDescriptor[] bandConfigToBandDescriptors(
        @Nullable List<Integer> bandsSupported,
        t_MeAmFmRegionConfig amFmconfig,  @Nullable List<t_MeDabTableEntry> dabConfig) {

        // 有効なBandのチェック
        boolean fmEnable = false;
        boolean amEnable = false;
        boolean dabEnable = false;
        boolean tiEnable = false;
        List<Integer> aryBands;
        if(bandsSupported == null) {
            aryBands = new ArrayList<>();
        } else if(bandsSupported.size() == 0) {
            aryBands = new ArrayList<>();
        } else {
            aryBands = bandsSupported;
        }

        // フェールセーフ処理:不正なデータを受け取った場合はFM/AMのみ有効にする
        if(aryBands.size() == 0) {
            aryBands.add(e_MeBand.E_ME_FM);
            aryBands.add(e_MeBand.E_ME_AM);
        }

        if(aryBands.size() != 0) {

            for(Integer hwBand : aryBands) {

                switch(hwBand) {
                    case e_MeBand.E_ME_FM:
                    case e_MeBand.E_ME_FM_HD:
                        fmEnable = true;
                        break;
                    case e_MeBand.E_ME_AM:
                    case e_MeBand.E_ME_AM_HD:
                        amEnable = true;
                        break;
                    case e_MeBand.E_ME_TI:
                        tiEnable = true;
                        break;
                    case e_MeBand.E_ME_DAB:
                        dabEnable = true;
                        break;
                    case e_MeBand.E_ME_BAND_OFF:
                    default:
                        // NOP
                        break;
                }
            }
        }

        // FM/AM/DABは必ず入れる
        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        //TODO HD-Radio(FM)かどうかわからないためBand種別をHALより通知してもらう必要がある
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    amFmconfig.fmRanges.lowerBound,
                    amFmconfig.fmRanges.upperBound,
                    amFmconfig.fmRanges.spacing,
                    amFmconfig.fmRanges.scanSpacing,
                    fmEnable,
                    fmDeemphasisFromHal(amFmconfig.fmDeemphasis),
                    fmRdsFromHal(amFmconfig.fmRds)
        ));

        // AMのBandDescriptor作成
        //TODO HD-Radio(AM)かどうかわからないためBand種別をHALより通知してもらう必要がある
        //TODO TI機能のサポートは市販作成時に検討が必要
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    amFmconfig.amRanges.lowerBound,
                    amFmconfig.amRanges.upperBound,
                    amFmconfig.amRanges.spacing,
                    amFmconfig.amRanges.scanSpacing,
                    amEnable,
                    tiEnable,               // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));

        // DABのBandDescriptor作成
        t_MeDabTableEntry dabInfo = null;
        int dabLowerBound = 0;
        int dabUpperBound = 0;
        int dabSpacing = 0;
        int dabScanSpacing = 0;
        List<t_MeDabTableEntry> aryDabChannelInfo = null;
        if(dabConfig == null) {
            // NOP
        } else if(dabConfig.size() == 0) {
            // 0を許容する
            aryDabChannelInfo = dabConfig;
        } else {
            aryDabChannelInfo = dabConfig;
        }

        // フェールセーフ処理:不正なデータを受け取った場合はEUのChannelLableを有効にする
        if(aryDabChannelInfo == null) {

            Map<String, Integer> map = new LinkedHashMap<>();
            map.put("5A", Integer.valueOf(174928));
            map.put("5B", Integer.valueOf(176640));
            map.put("5C", Integer.valueOf(178352));
            map.put("5D", Integer.valueOf(180064));
            map.put("6A", Integer.valueOf(181936));
            map.put("6B", Integer.valueOf(183648));
            map.put("6C", Integer.valueOf(185360));
            map.put("6D", Integer.valueOf(187072));
            map.put("7A", Integer.valueOf(188928));
            map.put("7B", Integer.valueOf(190640));
            map.put("7C", Integer.valueOf(192352));
            map.put("7D", Integer.valueOf(194064));
            map.put("8A", Integer.valueOf(195936));
            map.put("8B", Integer.valueOf(197648));
            map.put("8C", Integer.valueOf(199360));
            map.put("8D", Integer.valueOf(201072));
            map.put("9A", Integer.valueOf(202928));
            map.put("9B", Integer.valueOf(204640));
            map.put("9C", Integer.valueOf(206352));
            map.put("9D", Integer.valueOf(208064));
            map.put("10A", Integer.valueOf(209936));
            map.put("10B", Integer.valueOf(211648));
            map.put("10C", Integer.valueOf(213360));
            map.put("10D", Integer.valueOf(215072));
            map.put("10N", Integer.valueOf(210096));
            map.put("11A", Integer.valueOf(216928));
            map.put("11B", Integer.valueOf(218640));
            map.put("11C", Integer.valueOf(220352));
            map.put("11D", Integer.valueOf(222064));
            map.put("11N", Integer.valueOf(217088));
            map.put("12A", Integer.valueOf(223936));
            map.put("12B", Integer.valueOf(225648));
            map.put("12C", Integer.valueOf(227360));
            map.put("12D", Integer.valueOf(229072));
            map.put("12N", Integer.valueOf(224096));
            map.put("13A", Integer.valueOf(230784));
            map.put("13B", Integer.valueOf(232496));
            map.put("13C", Integer.valueOf(234208));
            map.put("13D", Integer.valueOf(235776));
            map.put("13E", Integer.valueOf(237488));
            map.put("13F", Integer.valueOf(239200));
            aryDabChannelInfo = dabChannelInfoToHal(map);
        }

        if(aryDabChannelInfo.size() == 0) {
            // NOP

        } else if(aryDabChannelInfo.size() == 1) {

            // この処理はフェールセーフ
            dabInfo = aryDabChannelInfo.get(0);
            dabLowerBound = dabInfo.frequency;
            dabUpperBound = dabLowerBound;
        } else {

            // 最小周波数
            dabInfo = aryDabChannelInfo.get(0);
            dabLowerBound = dabInfo.frequency;

            // 間隔
            t_MeDabTableEntry dabInfoNext = aryDabChannelInfo.get(1);
            dabSpacing = dabInfoNext.frequency - dabInfo.frequency;
            dabScanSpacing = dabSpacing;

            // 最大周波数
            dabInfo = aryDabChannelInfo.get(aryDabChannelInfo.size() - 1);
            dabUpperBound = dabInfo.frequency;
        }
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    dabLowerBound,
                    dabUpperBound,
                    dabSpacing,
                    dabScanSpacing,
                    dabEnable,
                    dabConfigFromHal(aryDabChannelInfo),
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        return bands.toArray(new RadioManager.BandDescriptor[bands.size()]);
    }

    /**
     * HALのDABのChannel情報をFrameworkの型に変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-dabConfigFromHal-V01#
     * @return 変換したDABのChannel情報
     * @param config    [in] DABのChannel情報
     */
    private static @Nullable Map<String, Integer> dabConfigFromHal(
            @Nullable List<t_MeDabTableEntry> config) {

        if (config == null) {
            return new HashMap<>();
        }
        if (config.size() == 0) {
            return new HashMap<>();
        }

        return config.stream().collect(Collectors.toMap(e -> e.label, e -> e.frequency));
    }

    /**
     * HALのTunerProperties情報をFrameworkの型に変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-tunerPropFromHal-V01#
     * @return 変換したTunerProperties情報
     * @param hwProp    [in] TunerProperties情報
     */
    private static RadioManager.TunerProperties tunerPropFromHal(t_MeTunerProperties hwProp) {

        RadioManager.TunerProperties fwProp = new RadioManager.TunerProperties(bandTypeFromHal(hwProp.band), tunerTypeFromHal(hwProp.type));
        return fwProp;
    }

    /**
     * Framework用TunerPropertyList変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryTunerPropFromHal-V01#
     * @return Framework用TunerPropertyList
     * @param hwList    [in] HAL用TunerProperties情報
     */
    private static @NonNull List<RadioManager.TunerProperties> aryTunerPropFromHal(@Nullable List<t_MeTunerProperties> hwList) {

        ArrayList<RadioManager.TunerProperties> list = new ArrayList<>();
        if(hwList == null){
            // フェールセーフ処理
            list.add(new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN));
            list.add(new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_SUB));
            list.add(new RadioManager.TunerProperties(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN));
            list.add(new RadioManager.TunerProperties(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_SUB));
            return list;
        }

        for (t_MeTunerProperties item : hwList) {
            try {
                list.add(tunerPropFromHal(item));
            } catch (UnsupportedOperationException ex) {
                // NOP
            }
        }

        return list;
    }
    /**
     * HALのpropertiesをFrameworkの型に変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-propertiesFromHal-V01#
     * @return 変換したModuleProperties
     * @param id            [in] Module ID
     * @param serviceName   [in] ServiceName
     * @param prop          [in] HALから取得したproperty
     * @param tunerProp     [in] Tunerのproperty
     * @param bands         [in] サポートしているBand
     * @param amfmConfig    [in] AM/FM設定
     * @param dabConfig     [in] DAB設定
     */
    public static @NonNull RadioManager.ModuleProperties
    propertiesFromHal(int id, @NonNull String serviceName,
            @NonNull t_MeProperties prop,
            @Nullable List<t_MeTunerProperties> tunerProp,
            @Nullable List<Integer> bands,
            @Nullable t_MeAmFmRegionConfig amfmConfig,
            @Nullable List<t_MeDabTableEntry> dabConfig
            ) {
        Objects.requireNonNull(serviceName);
        Objects.requireNonNull(prop);

        int[] supportedIdentifierTypes = prop.supportedIdentifierTypes.stream().
                mapToInt(Integer::intValue).toArray();

        return new RadioManager.ModuleProperties(
                id,
                serviceName,

                prop.maker,
                prop.product,
                prop.version,
                prop.serial,

                bandConfigToBandDescriptors(bands, amfmConfig, dabConfig),
                supportedIdentifierTypes,
                vendorInfoFromHal(prop.vendorInfo),
                aryTunerPropFromHal(tunerProp)
        );
    }

    /**
     * HAL用にBand種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-bandTypeToHal-V01#
     * @return HAL用Band
     * @param band  [in] WaveBand種別({@link RadioStandard.Band})
     * @throws UnsupportedOperationException 値がサポートしていない場合
     */
    public static int bandTypeToHal(@RadioStandard.Band int band) {

        switch(band) {
            case RadioStandard.BAND_OFF:
                return e_MeBand.E_ME_BAND_OFF;
            case RadioStandard.BAND_AM:
                return e_MeBand.E_ME_AM;
            case RadioStandard.BAND_FM:
                return e_MeBand.E_ME_FM;
            case RadioStandard.BAND_FM_HD:
                return e_MeBand.E_ME_FM_HD;
            case RadioStandard.BAND_AM_HD:
                return e_MeBand.E_ME_AM_HD;
            case RadioStandard.BAND_DAB:
                return e_MeBand.E_ME_DAB;
            case RadioStandard.BAND_TI:
                return e_MeBand.E_ME_TI;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + band);
        }
    }

    /**
     * HAL用ProgramIdentifier変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-programIdentifierToHal-V01#
     * @return HAL用ProgramIdentifier
     * @param id    [in] ProgramSelector.Identifier
     */
    public static @NonNull t_MeProgramIdentifier programIdentifierToHal(
            @NonNull ProgramSelector.Identifier id) {
        t_MeProgramIdentifier hwId = new t_MeProgramIdentifier();
        programIdentifierToHal(hwId, id);
        return hwId;
    }

    /**
     * HAL用ProgramIdentifier変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-programIdentifierToHal-V01#
     * @param hwId  [in] HAL用ProgramIdentifier
     * @param id    [in] ProgramSelector.Identifier
     */
    public static void programIdentifierToHal(@NonNull t_MeProgramIdentifier hwId, @NonNull ProgramSelector.Identifier id) {
        hwId.type = id.getType();
        hwId.value = id.getValue();
    }

    /**
     * HAL用ProgramSelector変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-programSelectorToHal-V01#
     * @return HAL用ProgramSelector
     * @param sel   [in] ProgramSelector
     */
    public static @NonNull t_MeProgramSelector programSelectorToHal(@NonNull ProgramSelector sel) {

        t_MeProgramSelector hwSel = new t_MeProgramSelector();

        // Band
        hwSel.band = bandTypeToHal(sel.getBand());

        // PrimaryId
        programIdentifierToHal(hwSel.primaryId, sel.getPrimaryId());

        // SecondaryId
        Arrays.stream(sel.getSecondaryIds()).map(Convert::programIdentifierToHal).
                forEachOrdered(hwSel.secondaryIds::add);

        return hwSel;
    }

    /**
     * Framework用にBand種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-bandTypeFromHal-V01#
     * @return Framework用Band({@link RadioStandard.Band})
     * @param hwBand    [in] HAL用Band種別
     */
    public static @RadioStandard.Band int bandTypeFromHal(int hwBand) {

        switch(hwBand) {
            case e_MeBand.E_ME_BAND_OFF:
                return RadioStandard.BAND_OFF;
            case e_MeBand.E_ME_AM:
                return RadioStandard.BAND_AM;
            case e_MeBand.E_ME_FM:
                return RadioStandard.BAND_FM;
            case e_MeBand.E_ME_FM_HD:
                return RadioStandard.BAND_FM_HD;
            case e_MeBand.E_ME_AM_HD:
                return RadioStandard.BAND_AM_HD;
            case e_MeBand.E_ME_DAB:
                return RadioStandard.BAND_DAB;
            case e_MeBand.E_ME_TI:
                return RadioStandard.BAND_TI;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED");
        }
    }

    /**
     * Framework用ProgramSelector.Identifier変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-programIdentifierFromHal-V01#
     * @return Framework用ProgramSelector.Identifier
     * @param hwId  [in] HAL用ProgramIdentifie
     */
    public static @Nullable ProgramSelector.Identifier programIdentifierFromHal(
            @NonNull t_MeProgramIdentifier hwId) {

        // INVALIDの場合は0埋めで返却
        if (hwId.type == e_MeIdentifierType.E_ME_INVALID) {
            return new ProgramSelector.Identifier(0, 0);
        }

        return new ProgramSelector.Identifier(hwId.type, hwId.value);
    }

    /**
     * Framework用ProgramSelector変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-programSelectorFromHal-V01#
     * @return Framework用ProgramSelector
     * @param hwSel     [in] HAL用ProgramSelector
     */
    public static @NonNull ProgramSelector programSelectorFromHal(@NonNull t_MeProgramSelector hwSel) {

        // Band
        @RadioStandard.Band int band = bandTypeFromHal(hwSel.band);

        // PrimaryId
        ProgramSelector.Identifier primaryId= programIdentifierFromHal(hwSel.primaryId);

        // SecondaryId
        ProgramSelector.Identifier[] secondaryIds = hwSel.secondaryIds.stream().
                map(Convert::programIdentifierFromHal).map(Objects::requireNonNull).
                toArray(ProgramSelector.Identifier[]::new);

        return new ProgramSelector(
            band, primaryId, secondaryIds
        );
    }

    /**
     * HAL用MetaDataの通知種別
     */
    private enum MetadataType {
        INT, STRING
    }

    /**
     * Framework用MetaData変換定義
     */
    private static class MetaDataTable {
        private MetadataType type;
        private String key;

        /**
         * Constructor
         * @param type  [in] Meta種別
         * @param key   [in] Key
         */
        private MetaDataTable(MetadataType type, String key) {
            this.type = type;
            this.key = key;
        }
    }

    /**
     * MetaData変換テーブル(HalToFramework)
     */
    private static final Map<Integer, MetaDataTable> metadataKeys;
    static {
        metadataKeys = new HashMap<>();
        metadataKeys.put(e_MeMetadataKey.E_ME_RDS_PS,                           new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_RDS_PS));
        metadataKeys.put(e_MeMetadataKey.E_ME_RDS_PTY,                          new MetaDataTable(MetadataType.INT,    RadioMetadata.METADATA_KEY_RDS_PTY));
        metadataKeys.put(e_MeMetadataKey.E_ME_RBDS_PTY,                         new MetaDataTable(MetadataType.INT,    RadioMetadata.METADATA_KEY_RBDS_PTY));
        metadataKeys.put(e_MeMetadataKey.E_ME_RDS_RT,                           new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_RDS_RT));
        metadataKeys.put(e_MeMetadataKey.E_ME_SONG_TITLE,                       new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_TITLE));
        metadataKeys.put(e_MeMetadataKey.E_ME_SONG_ARTIST,                      new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ARTIST));
        metadataKeys.put(e_MeMetadataKey.E_ME_SONG_ALBUM,                       new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ALBUM));
        metadataKeys.put(e_MeMetadataKey.E_ME_STATION_ICON,                     new MetaDataTable(MetadataType.INT,    RadioMetadata.METADATA_KEY_ICON));
        metadataKeys.put(e_MeMetadataKey.E_ME_ALBUM_ART,                        new MetaDataTable(MetadataType.INT,    RadioMetadata.METADATA_KEY_ART));
        metadataKeys.put(e_MeMetadataKey.E_ME_PROGRAM_NAME,                     new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_STATION_NAME));
        metadataKeys.put(e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME,                new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME));
        metadataKeys.put(e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME_SHORT,          new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT));
        metadataKeys.put(e_MeMetadataKey.E_ME_DAB_SERVICE_NAME,                 new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME));
        metadataKeys.put(e_MeMetadataKey.E_ME_DAB_SERVICE_NAME_SHORT,           new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME_SHORT));
        metadataKeys.put(e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME,               new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME));
        metadataKeys.put(e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME_SHORT,         new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT));
        metadataKeys.put(e_MeMetadataKey.E_ME_DAB_PTY,                          new MetaDataTable(MetadataType.INT,    RadioMetadata.METADATA_KEY_DAB_PTY));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_TRACKNUMBER,                 new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_TRACKNUMBER));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_COMPOSITION,                 new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_COMPOSITION));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_MOVEMENT,                    new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_MOVEMENT));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_CONDUCTOR,                   new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_CONDUCTOR));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_COMPOSER,                    new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_COMPOSER));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_BAND,                        new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_BAND));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_COMMENT,                     new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_COMMENT));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_GENRE,                       new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_GENRE));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_NEWS,                        new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_NEWS));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_NEWS_LOCAL,                  new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_NEWS_LOCAL));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_STOCKMARKET,                 new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_STOCKMARKET));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_SPORT,                       new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_SPORT));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_LOTTERY,                     new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_LOTTERY));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_HOROSCOPE,                   new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_HOROSCOPE));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_DAILY_DIVERSION,             new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_DAILY_DIVERSION));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_HEALTH,                      new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_HEALTH));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_EVENT,                       new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_EVENT));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_SCENE,                       new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_SCENE));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_CINEMA,                      new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_CINEMA));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_TV,                          new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_TV));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_DATE_TIME,                   new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_DATE_TIME));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_WEATHER,                     new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_WEATHER));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_TRAFFIC,                     new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_TRAFFIC));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_ALARM,                       new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_ALARM));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_ADVERTISEMENT,               new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_ADVERTISEMENT));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_URL,                         new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_URL));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_OTHER,                       new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_OTHER));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_SHORT,                       new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_SHORT));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_LONG,                        new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_LONG));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_NOW,                         new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_NOW));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_NEXT,                        new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_NEXT));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_PART,                        new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_PART));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_HOST,                        new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_HOST));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_EDITIORIAL_STAFF,            new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_EDITIORIAL_STAFF));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_FREUENCY,                    new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_FREUENCY));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_HOMEPAGE,                    new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_HOMEPAGE));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_SUBCHANNEL,                  new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_SUBCHANNEL));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_PHONE_HOTLINE,               new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_PHONE_HOTLINE));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_PHONE_STUDIO,                new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_PHONE_STUDIO));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_PHONE_OTHER,                 new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_PHONE_OTHER));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_SMS_STUDIO,                  new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_SMS_STUDIO));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_SMS_OTHER,                   new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_SMS_OTHER));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_EMAIL_HOTLINE,               new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_EMAIL_HOTLINE));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_EMAIL_STUDIO,                new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_EMAIL_STUDIO));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_EMAIL_OTHER,                 new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_EMAIL_OTHER));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_MMS_OTHER,                   new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_MMS_OTHER));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_CHAT,                        new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_CHAT));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_CHRT_CENTRE,                 new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_CHITEM_CENTRE));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_VOTE_QUESTION,               new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_VOTE_QUESTION));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_VOTE_CENTRE,                 new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_VOTE_CENTRE));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_PLACE,                       new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_PLACE));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_APPOINTMENT,                 new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_APPOINTMENT));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_IDENTIFIER,                  new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_IDENTIFIER));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_PURCHASE,                    new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_PURCHASE));
        metadataKeys.put(e_MeMetadataKey.E_ME_ITEM_GET_DATA,                    new MetaDataTable(MetadataType.STRING, RadioMetadata.METADATA_KEY_ITEM_GET_DATA));
    }

    /**
     * Framework用MetaData変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-metadataFromHal-V01#
     * @return Framework用MetaData
     * @param meta  [in] HAL用MetaData
     */
    private static @NonNull RadioMetadata metadataFromHal(@NonNull ArrayList<t_MeMetadata> meta) {
        RadioMetadata.Builder builder = new RadioMetadata.Builder();

        for (t_MeMetadata entry : meta) {

            MetaDataTable keyDef = metadataKeys.get(entry.key);

            if (keyDef == null) {
                LogUtil.HwLog.i(LogUtil.RADIO_LOG_ID_HAL_CONVERT, "Ignored unknown metadata entry: " + e_MeMetadataKey.toString(entry.key));
                continue;
            }

            if (keyDef.type == MetadataType.STRING) {
                builder.putString(keyDef.key, entry.stringValue);
            } else if (keyDef.type == MetadataType.INT) {
                /* Current java API use 32-bit values for int metadata,
                 * but we might change it in the future */
                builder.putInt(keyDef.key, (int)entry.intValue);
            } else {
                LogUtil.HwLog.i(LogUtil.RADIO_LOG_ID_HAL_CONVERT, "unknown type: " + e_MeMetadataKey.toString(entry.key));
                continue;
            }
        }

        return builder.build();
    }

    /**
     * MetaData変換テーブル(HalToFramework)
     */
    private static final Map<String, Integer> HAL_KEY_MAPPING;
    static {
        HAL_KEY_MAPPING = new HashMap<String, Integer>();
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_RDS_PS                           , e_MeMetadataKey.E_ME_RDS_PS);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_RDS_PTY                          , e_MeMetadataKey.E_ME_RDS_PTY);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_RBDS_PTY                         , e_MeMetadataKey.E_ME_RBDS_PTY);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_RDS_RT                           , e_MeMetadataKey.E_ME_RDS_RT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_TITLE                            , e_MeMetadataKey.E_ME_SONG_TITLE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ARTIST                           , e_MeMetadataKey.E_ME_SONG_ARTIST);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ALBUM                            , e_MeMetadataKey.E_ME_SONG_ALBUM);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ICON                             , e_MeMetadataKey.E_ME_STATION_ICON);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ART                              , e_MeMetadataKey.E_ME_ALBUM_ART);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_STATION_NAME                     , e_MeMetadataKey.E_ME_PROGRAM_NAME);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME          , e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT    , e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME_SHORT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME           , e_MeMetadataKey.E_ME_DAB_SERVICE_NAME);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME_SHORT     , e_MeMetadataKey.E_ME_DAB_SERVICE_NAME_SHORT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME         , e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT   , e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME_SHORT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_PTY                          , e_MeMetadataKey.E_ME_DAB_PTY);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_TRACKNUMBER                 , e_MeMetadataKey.E_ME_ITEM_TRACKNUMBER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_COMPOSITION                 , e_MeMetadataKey.E_ME_ITEM_COMPOSITION);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_MOVEMENT                    , e_MeMetadataKey.E_ME_ITEM_MOVEMENT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_CONDUCTOR                   , e_MeMetadataKey.E_ME_ITEM_CONDUCTOR);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_COMPOSER                    , e_MeMetadataKey.E_ME_ITEM_COMPOSER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_BAND                        , e_MeMetadataKey.E_ME_ITEM_BAND);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_COMMENT                     , e_MeMetadataKey.E_ME_ITEM_COMMENT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_GENRE                       , e_MeMetadataKey.E_ME_ITEM_GENRE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_NEWS                        , e_MeMetadataKey.E_ME_ITEM_NEWS);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_NEWS_LOCAL                  , e_MeMetadataKey.E_ME_ITEM_NEWS_LOCAL);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_STOCKMARKET                 , e_MeMetadataKey.E_ME_ITEM_STOCKMARKET);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SPORT                       , e_MeMetadataKey.E_ME_ITEM_SPORT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_LOTTERY                     , e_MeMetadataKey.E_ME_ITEM_LOTTERY);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_HOROSCOPE                   , e_MeMetadataKey.E_ME_ITEM_HOROSCOPE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_DAILY_DIVERSION             , e_MeMetadataKey.E_ME_ITEM_DAILY_DIVERSION);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_HEALTH                      , e_MeMetadataKey.E_ME_ITEM_HEALTH);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_EVENT                       , e_MeMetadataKey.E_ME_ITEM_EVENT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SCENE                       , e_MeMetadataKey.E_ME_ITEM_SCENE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_CINEMA                      , e_MeMetadataKey.E_ME_ITEM_CINEMA);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_TV                          , e_MeMetadataKey.E_ME_ITEM_TV);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_DATE_TIME                   , e_MeMetadataKey.E_ME_ITEM_DATE_TIME);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_WEATHER                     , e_MeMetadataKey.E_ME_ITEM_WEATHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_TRAFFIC                     , e_MeMetadataKey.E_ME_ITEM_TRAFFIC);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_ALARM                       , e_MeMetadataKey.E_ME_ITEM_ALARM);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_ADVERTISEMENT               , e_MeMetadataKey.E_ME_ITEM_ADVERTISEMENT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_URL                         , e_MeMetadataKey.E_ME_ITEM_URL);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_OTHER                       , e_MeMetadataKey.E_ME_ITEM_OTHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SHORT                       , e_MeMetadataKey.E_ME_ITEM_SHORT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_LONG                        , e_MeMetadataKey.E_ME_ITEM_LONG);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_NOW                         , e_MeMetadataKey.E_ME_ITEM_NOW);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_NEXT                        , e_MeMetadataKey.E_ME_ITEM_NEXT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PART                        , e_MeMetadataKey.E_ME_ITEM_PART);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_HOST                        , e_MeMetadataKey.E_ME_ITEM_HOST);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_EDITIORIAL_STAFF            , e_MeMetadataKey.E_ME_ITEM_EDITIORIAL_STAFF);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_FREUENCY                    , e_MeMetadataKey.E_ME_ITEM_FREUENCY);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_HOMEPAGE                    , e_MeMetadataKey.E_ME_ITEM_HOMEPAGE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SUBCHANNEL                  , e_MeMetadataKey.E_ME_ITEM_SUBCHANNEL);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PHONE_HOTLINE               , e_MeMetadataKey.E_ME_ITEM_PHONE_HOTLINE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PHONE_STUDIO                , e_MeMetadataKey.E_ME_ITEM_PHONE_STUDIO);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PHONE_OTHER                 , e_MeMetadataKey.E_ME_ITEM_PHONE_OTHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SMS_STUDIO                  , e_MeMetadataKey.E_ME_ITEM_SMS_STUDIO);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SMS_OTHER                   , e_MeMetadataKey.E_ME_ITEM_SMS_OTHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_EMAIL_HOTLINE               , e_MeMetadataKey.E_ME_ITEM_EMAIL_HOTLINE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_EMAIL_STUDIO                , e_MeMetadataKey.E_ME_ITEM_EMAIL_STUDIO);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_EMAIL_OTHER                 , e_MeMetadataKey.E_ME_ITEM_EMAIL_OTHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_MMS_OTHER                   , e_MeMetadataKey.E_ME_ITEM_MMS_OTHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_CHAT                        , e_MeMetadataKey.E_ME_ITEM_CHAT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_CHITEM_CENTRE               , e_MeMetadataKey.E_ME_ITEM_CHRT_CENTRE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_VOTE_QUESTION               , e_MeMetadataKey.E_ME_ITEM_VOTE_QUESTION);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_VOTE_CENTRE                 , e_MeMetadataKey.E_ME_ITEM_VOTE_CENTRE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PLACE                       , e_MeMetadataKey.E_ME_ITEM_PLACE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_APPOINTMENT                 , e_MeMetadataKey.E_ME_ITEM_APPOINTMENT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_IDENTIFIER                  , e_MeMetadataKey.E_ME_ITEM_IDENTIFIER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PURCHASE                    , e_MeMetadataKey.E_ME_ITEM_PURCHASE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_GET_DATA                    , e_MeMetadataKey.E_ME_ITEM_GET_DATA);
    }

    /**
     * Framework用metaDataKey変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-metaDataKeyToHal-V01#
     * @return Framework用metaDataKey
     * @param hwInfo    [in] HAL用metaDataKey
     */
    private static int metaDataKeyToHal(String hwInfo) {
        return HAL_KEY_MAPPING.get(hwInfo);
    }

    /**
     * Framework用ProgramInfoList変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryMetaDataKeyToHal-V01#
     * @return Framework用ProgramInfoList
     * @param hwList    [in] HAL用ProgramInfoList
     */
    public static ArrayList<Integer> aryMetaDataKeyToHal(List<String> hwList) {

        if(hwList == null){
            return new ArrayList<>();
        }

        ArrayList<Integer> list = new ArrayList<>();
        for (String item : hwList) {
            try {
                list.add(metaDataKeyToHal(item));
            } catch (NullPointerException ex) {
                // NOP
            }
        }

        return list;
    }

    /**
     * Framework用BroadcastinfoFlags変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-infoFlagsFromHal-V01#
     * @return Framework用BroadcastinfoFlags
     * @param hwFlg     [in] HAL用BroadcastinfoFlags
     */
    private static int infoFlagsFromHal(int hwFlg) {
        int flg = 0;

        if((hwFlg & e_MeProgramInfoFlags.E_ME_LIVE) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_LIVE;
        }

        if((hwFlg & e_MeProgramInfoFlags.E_ME_MUTED) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_MUTED;
        }

        if((hwFlg & e_MeProgramInfoFlags.E_ME_TRAFFIC_PROGRAM) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_TRAFFIC_PROGRAM;
        }

        if((hwFlg & e_MeProgramInfoFlags.E_ME_TRAFFIC_ANNOUNCEMENT) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT;
        }

        if((hwFlg & e_MeProgramInfoFlags.E_ME_TUNED) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_TUNED;
        }

        if((hwFlg & e_MeProgramInfoFlags.E_ME_STEREO) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_STEREO;
        }

        if((hwFlg & e_MeProgramInfoFlags.E_ME_DAB_IMPLICIT_LINK) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_DAB_IMPLICIT_LINK;
        }

        if((hwFlg & e_MeProgramInfoFlags.E_ME_DAB_EXPLICIT_HARD_LINK) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_DAB_EXPLICIT_HARD_LINK;
        }

        if((hwFlg & e_MeProgramInfoFlags.E_ME_DAB_EXPLICIT_SOFT_LINK) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_DAB_EXPLICIT_SOFT_LINK;
        }

        if((hwFlg & e_MeProgramInfoFlags.E_ME_FM_IMPLICIT_LINK) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_FM_IMPLICIT_LINK;
        }

        if((hwFlg & e_MeProgramInfoFlags.E_ME_FM_IMPLICIT_REG_LINK) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_FM_IMPLICIT_REG_LINK;
        }

        if((hwFlg & e_MeProgramInfoFlags.E_ME_FM_EXPLICIT_LINK) != 0) {
            flg |= RadioManager.BROADCASTINFO_FLAG_FM_EXPLICIT_LINK;
        }

        return flg;
    }

    /**
     * Framework用ProgramInfo変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-programInfoFromHal-V01#
     * @return Framework用ProgramInfo
     * @param hwInfo    [in] HAL用ProgramSelector
     */
    static @NonNull RadioManager.ProgramInfo programInfoFromHal(@NonNull t_MeProgramInfo hwInfo) {

        // relatedContent
        Collection<ProgramSelector.Identifier> relatedContent = hwInfo.relatedContent.stream().
                map(id -> Objects.requireNonNull(programIdentifierFromHal(id))).
                collect(Collectors.toList());

        return new RadioManager.ProgramInfo(
                programSelectorFromHal(hwInfo.selector),
                programIdentifierFromHal(hwInfo.logicallyTunedTo),
                programIdentifierFromHal(hwInfo.physicallyTunedTo),
                relatedContent,
                infoFlagsFromHal(hwInfo.infoFlags),
                hwInfo.signalQuality,
                metadataFromHal(hwInfo.metadata),
                vendorInfoFromHal(hwInfo.vendorInfo)
        );
    }

    /**
     * Framework用ProgramInfoList変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryProgramInfoFromHal-V01#
     * @return Framework用ProgramInfoList
     * @param hwList    [in] HAL用ProgramInfoList
     */
    public static List<RadioManager.ProgramInfo> aryProgramInfoFromHal(List<t_MeProgramInfo> hwList) {

        if(hwList == null){
            return new ArrayList<>();
        }

        ArrayList<RadioManager.ProgramInfo> list = new ArrayList<>();
        for (t_MeProgramInfo item : hwList) {
            try {
                list.add(programInfoFromHal(item));
            } catch (UnsupportedOperationException ex) {
                // NOP
            }
        }

        return list;
    }

    /**
     * Framework用StationList.Chunk変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-stationListChunkFromHal-V01#
     * @return Framework用StationList.Chunk
     * @param hwChunk   [in] HAL用StationListChunk
     */
    static @NonNull StationList.Chunk stationListChunkFromHal(@NonNull t_MeProgramListChunk hwChunk) {

        // added
        Set<RadioManager.ProgramInfo> added = hwChunk.added.stream().
                map(info -> programInfoFromHal(info)).collect(Collectors.toSet());

        // modified
        Set<RadioManager.ProgramInfo> modified = hwChunk.modified.stream().
        map(info -> programInfoFromHal(info)).collect(Collectors.toSet());

        // removed
        Set<ProgramSelector.Identifier> removed = hwChunk.removed.stream().
                map(id -> Objects.requireNonNull(programIdentifierFromHal(id))).
                collect(Collectors.toSet());

        return new StationList.Chunk(hwChunk.purge, hwChunk.complete, added, modified, removed);
    }

    /**
     * Framework用AnnouncementType変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-announcementTypeFromHal-V01#
     * @return Framework用AnnouncementType
     * @param type  [in] HAL用AnnouncementType
     * @throws UnsupportedOperationException 値がサポートしていない場合
     */
    private static @RadioAnnouncement.Type int announcementTypeFromHal(int type) {

        switch(type) {
            case e_MeAnnouncementType.E_ME_RDS_EMERGENCY:
                return RadioAnnouncement.TYPE_RDS_PTY_ALARM;
            case e_MeAnnouncementType.E_ME_RDS_NEWS:
                return RadioAnnouncement.TYPE_RDS_PTY_NEWS;
            case e_MeAnnouncementType.E_ME_RDS_SPORT:
                return RadioAnnouncement.TYPE_RDS_PTY_SPORTS;
            case e_MeAnnouncementType.E_ME_RDS_WEATHER:
                return RadioAnnouncement.TYPE_RDS_PTY_WEATHER;
            case e_MeAnnouncementType.E_ME_RDS_MISC:
                return RadioAnnouncement.TYPE_RDS_PTY_OTHER;
            case e_MeAnnouncementType.E_ME_RDS_TRAFFIC:
                return RadioAnnouncement.TYPE_RDS_TRAFFIC;
            case e_MeAnnouncementType.E_ME_DAB_EMERGENCY:
                return RadioAnnouncement.TYPE_DAB_ALARM;
            case e_MeAnnouncementType.E_ME_DAB_ROAD_TRAFFIC_FLASH:
                return RadioAnnouncement.TYPE_DAB_ROAD_TRAFFIC_FLASH;
            case e_MeAnnouncementType.E_ME_DAB_TRANSPORT_FLASH:
                return RadioAnnouncement.TYPE_DAB_TRANSPORT_FLASH;
            case e_MeAnnouncementType.E_ME_DAB_WARNING:
                return RadioAnnouncement.TYPE_DAB_WARNING_AND_SERVICE;
            case e_MeAnnouncementType.E_ME_DAB_NEWS:
                return RadioAnnouncement.TYPE_DAB_NEWS_FLASH;
            case e_MeAnnouncementType.E_ME_DAB_WEATHER:
                return RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH;
            case e_MeAnnouncementType.E_ME_DAB_EVENT_ANNOUNCEMENT:
                return RadioAnnouncement.TYPE_DAB_EVENT_ANNOUNCEMENTS;
            case e_MeAnnouncementType.E_ME_DAB_SPECIAL_EVENT:
                return RadioAnnouncement.TYPE_DAB_SPECIAL_EVENT;
            case e_MeAnnouncementType.E_ME_DAB_PROGRAM_INFORMATION:
                return RadioAnnouncement.TYPE_DAB_PROGRAM_INFORMATION;
            case e_MeAnnouncementType.E_ME_DAB_SPORTS_REPORT:
                return RadioAnnouncement.TYPE_DAB_SPORT_REPORT;
            case e_MeAnnouncementType.E_ME_DAB_FIANANCIAL_REPORT:
                return RadioAnnouncement.TYPE_DAB_FIANANCIAL_REPORT;
            case e_MeAnnouncementType.E_ME_DAB_MISC:
                return RadioAnnouncement.TYPE_DAB_OTHER;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }

    }

    /**
     * Framework用Announcement変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-announcementFromHal-V01#
     * @return Framework用Announcement
     * @param hwAnnouncement    [in] HAL用Announcement
     */
    public static @NonNull RadioAnnouncement announcementFromHal(@NonNull t_MeAnnouncement hwAnnouncement) {

        return new RadioAnnouncement(
            programSelectorFromHal(hwAnnouncement.selector),
            announcementTypeFromHal(hwAnnouncement.type),
            vendorInfoFromHal(hwAnnouncement.vendorInfo)
        );
    }

    /**
     * ListをArrayListに変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-listToArrayList-V01#
     * @return ArrayList
     * @param list  [in] 変換元のList
     */
    static <T> ArrayList<T> listToArrayList(@Nullable List<T> list) {
        if (list == null) {
            return new ArrayList<>();
        }

        if (list instanceof ArrayList) {
            return (ArrayList<T>) list;
        }

        return new ArrayList<>(list);
    }

    /**
     * HAL用に変換(Announcement.Type)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-announcementTypeToHal-V01#
     * @return Announcement.Type
     * @param type  [in] {@link RadioAnnouncement.Type}
     * @throws UnsupportedOperationenabledListException 値がサポートしていない場合
     */
    public static byte announcementTypeToHal(@RadioAnnouncement.Type int type) {
        switch(type) {
            case RadioAnnouncement.TYPE_RDS_PTY_ALARM:
                return e_MeAnnouncementType.E_ME_RDS_EMERGENCY;
            case RadioAnnouncement.TYPE_RDS_PTY_NEWS:
                return e_MeAnnouncementType.E_ME_RDS_NEWS;
            case RadioAnnouncement.TYPE_RDS_PTY_SPORTS:
                return e_MeAnnouncementType.E_ME_RDS_SPORT;
            case RadioAnnouncement.TYPE_RDS_PTY_WEATHER:
                return e_MeAnnouncementType.E_ME_RDS_WEATHER;
            case RadioAnnouncement.TYPE_RDS_PTY_OTHER:
                return e_MeAnnouncementType.E_ME_RDS_MISC;
            case RadioAnnouncement.TYPE_RDS_TRAFFIC:
                return e_MeAnnouncementType.E_ME_RDS_TRAFFIC;
            case RadioAnnouncement.TYPE_DAB_ALARM:
                return e_MeAnnouncementType.E_ME_DAB_EMERGENCY;
            case RadioAnnouncement.TYPE_DAB_ROAD_TRAFFIC_FLASH:
                return e_MeAnnouncementType.E_ME_DAB_ROAD_TRAFFIC_FLASH;
            case RadioAnnouncement.TYPE_DAB_TRANSPORT_FLASH:
                return e_MeAnnouncementType.E_ME_DAB_TRANSPORT_FLASH;
            case RadioAnnouncement.TYPE_DAB_WARNING_AND_SERVICE:
                return e_MeAnnouncementType.E_ME_DAB_WARNING;
            case RadioAnnouncement.TYPE_DAB_NEWS_FLASH:
                return e_MeAnnouncementType.E_ME_DAB_NEWS;
            case RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH:
                return e_MeAnnouncementType.E_ME_DAB_WEATHER;
            case RadioAnnouncement.TYPE_DAB_EVENT_ANNOUNCEMENTS:
                return e_MeAnnouncementType.E_ME_DAB_EVENT_ANNOUNCEMENT;
            case RadioAnnouncement.TYPE_DAB_SPECIAL_EVENT:
                return e_MeAnnouncementType.E_ME_DAB_SPECIAL_EVENT;
            case RadioAnnouncement.TYPE_DAB_PROGRAM_INFORMATION:
                return e_MeAnnouncementType.E_ME_DAB_PROGRAM_INFORMATION;
            case RadioAnnouncement.TYPE_DAB_SPORT_REPORT:
                return e_MeAnnouncementType.E_ME_DAB_SPORTS_REPORT;
            case RadioAnnouncement.TYPE_DAB_FIANANCIAL_REPORT:
                return e_MeAnnouncementType.E_ME_DAB_FIANANCIAL_REPORT;
            case RadioAnnouncement.TYPE_DAB_OTHER:
                return e_MeAnnouncementType.E_ME_DAB_MISC;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * HAL用に変換(AnnouncementType配列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryAnnouncementTypeToHal-V01#
     * @return HAL用AnnouncementType配列
     * @param enabledTypes  [in] Framework用AnnouncementType配列
     */
    public static ArrayList<Byte> aryAnnouncementTypeToHal(@NonNull int[] enabledTypes) {
        ArrayList<Byte> enabledList = new ArrayList<>();
        for (int type : enabledTypes) {
            enabledList.add(announcementTypeToHal(type));
        }
        return enabledList;
    }

    /**
     * HAL用に変換(Announcement)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-announcementToHal-V01#
     * @return Announcement
     * @param selector  [in] 選局先のselector
     * @param type      [in] {@link StationList.FilterType}
     */
    public static t_MeAnnouncement announcementToHal(ProgramSelector selector, @RadioAnnouncement.Type int type) {
        t_MeAnnouncement hwAnnouncement = new t_MeAnnouncement();

        // selector
        if(hwAnnouncement.selector != null){

            // Band
            hwAnnouncement.selector.band = bandTypeToHal(selector.getBand());

            // PrimaryId
            programIdentifierToHal(hwAnnouncement.selector.primaryId, selector.getPrimaryId());

            // SecondaryId
            Arrays.stream(selector.getSecondaryIds()).map(Convert::programIdentifierToHal).
                    forEachOrdered(hwAnnouncement.selector.secondaryIds::add);
        }

        // type
        hwAnnouncement.type = announcementTypeToHal(type);

        // vendorは何もしない

        return hwAnnouncement;
    }

    /**
     * HAL用に変換(stationListFilterType)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-stationListFilterTypeToHal-V01#
     * @return stationListFilterType
     * @param type  [in] {@link StationList.FilterType}
     * @throws UnsupportedOperationException 値がサポートしていない場合
     */
    public static byte stationListFilterTypeToHal(@StationList.FilterType int type) {
        switch(type) {
            case StationList.FILTER_TYPE_PTYCODE:
                return e_MeFilterType.E_ME_FILTER_TYPE_GENRE;
            case StationList.FILTER_TYPE_ENSAMBLEID:
                return e_MeFilterType.E_ME_FITER_TYPE_ENSAMBLEID;
            case StationList.FILTER_TYPE_MFN:
                return e_MeFilterType.E_ME_FITER_TYPE_MFN;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * HAL用に変換(stationListFilter)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-stationListFilterToHal-V01#
     * @return stationListFilter
     * @param filter [in] {@link StationList.Filter}
     * @throws UnsupportedOperationException 値がサポートしていない場合
     */
    public static t_MeStationListFilter stationListFilterToHal(StationList.Filter filter) {
        t_MeStationListFilter hwFilter = new t_MeStationListFilter();
        hwFilter.filterType = stationListFilterTypeToHal(filter.getFilterType());
        hwFilter.intValue = filter.getValue();
        return hwFilter;
    }

    /**
     * HAL用に変換(stationListFilter配列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryStationListFilterToHal-V01#
     * @return HAL用stationListFilter配列
     * @param list  [in] Framework用stationListFilter配列
     */
    public static @NonNull ArrayList<t_MeStationListFilter> aryStationListFilterToHal(List<StationList.Filter> list) {
        if(list == null){
            return new ArrayList<>();
        }

        ArrayList<t_MeStationListFilter> hwList = new ArrayList<>();
        for (StationList.Filter item : list) {
            try {
                hwList.add(stationListFilterToHal(item));
            } catch (UnsupportedOperationException ex) {
                // NOP
            }
        }

        return hwList;
    }

    /**
     * HAL用Deemphasis変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-fmDeemphasisToHal-V01#
     * @return HAL用FM Deemphasis
     * @param type  [in] {@link RadioStandard.Deemphasis}
     */
    private static byte fmDeemphasisToHal(@RadioStandard.Deemphasis int type) {

        switch(type){
            case RadioStandard.DEEMPHASIS_UNKOWN:
                return 0;
            case RadioStandard.DEEMPHASIS_D50:
                return e_MeDeemphasis.E_ME_D50;
            case RadioStandard.DEEMPHASIS_D75:
                return e_MeDeemphasis.E_ME_D75;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * HAL用RDS種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-fmRdsToHal-V01#
     * @return HAL用RDS種別
     * @param type  [in] {@link RadioStandard.RdsType}
     */
    private static byte fmRdsToHal(@RadioStandard.RdsType int type) {

        switch(type){
            case RadioStandard.RDS_TYPE_NONE:
                return e_MeRds.E_ME_NORDS;
            case RadioStandard.RDS_TYPE_RDS:
                return e_MeRds.E_ME_RDS;
            case RadioStandard.RDS_TYPE_RBDS:
                return e_MeRds.E_ME_RBDS;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * FM/AM設定情報変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-bandDescriptorToHalAmFmConfig-V01#
     * @return HAL用FM/AM設定情報
     * @param am    [in] AM設定
     * @param fm    [in] FM設定
     */
    public static t_MeAmFmRegionConfig bandDescriptorToHalAmFmConfig(RadioManager.AmBandDescriptor am, RadioManager.FmBandDescriptor fm) {

        t_MeAmFmRegionConfig hwConfig = new t_MeAmFmRegionConfig();

        // AM
        hwConfig.amRanges.lowerBound    = am.getLowerLimit();
        hwConfig.amRanges.upperBound    = am.getUpperLimit();
        hwConfig.amRanges.spacing       = am.getSpacing();
        hwConfig.amRanges.scanSpacing   = am.getScanSpacing();

        // FM
        hwConfig.fmRanges.lowerBound    = fm.getLowerLimit();
        hwConfig.fmRanges.upperBound    = fm.getUpperLimit();
        hwConfig.fmRanges.spacing       = fm.getSpacing();
        hwConfig.fmRanges.scanSpacing   = fm.getScanSpacing();
        hwConfig.fmDeemphasis           = fmDeemphasisToHal(fm.getDeemphasis());
        hwConfig.fmRds                  = fmRdsToHal(fm.getRdsType());

        return hwConfig;
    }

    /**
     * DABのChannel情報変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-dabChannelInfoToHal-V01#
     * @return HAL用DABのChannel情報
     * @param info  [in] DABのChannel情報
     */
    public static @NonNull ArrayList<t_MeDabTableEntry> dabChannelInfoToHal(@Nullable Map<String, Integer> info) {

        if (info == null) {
            return new ArrayList<>();
        }

        ArrayList<t_MeDabTableEntry> hwList = new ArrayList<>();
        for (Iterator<Map.Entry<String, Integer>> iterator = info.entrySet().iterator(); iterator.hasNext();) {

            Map.Entry<String, Integer> entry = iterator.next();
            t_MeDabTableEntry elem = new t_MeDabTableEntry();
            elem.label = entry.getKey();
            elem.frequency = entry.getValue();
            if (elem.label == null || elem.frequency == 0) {
                LogUtil.HwLog.w(LogUtil.RADIO_LOG_ID_HAL_CONVERT, "DabChannel contains null pointers or zero");
                continue;
            }
            hwList.add(elem);
        }

        return hwList;
    }

    /**
     * DAB設定情報変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-bandDescriptorToHalDabConfig-V01#
     * @return HAL用DAB設定情報
     * @param dab   [in] DAB設定
     */
    public static ArrayList<t_MeDabTableEntry> bandDescriptorToHalDabConfig(RadioManager.DabBandDescriptor dab) {
        return dabChannelInfoToHal(dab.getChannelInfo());

    }

    /**
     * HAL用Cancel種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-cancelTypeToHal-V01#
     * @return HAL用Cancel種別
     * @param type  [in] {@link RadioManager.CancelType}
     */
    public static byte cancelTypeToHal(@RadioManager.CancelType int type) {

        switch(type){
            case RadioManager.CANCEL_TYPE_CANCEL:
                return e_MeCancelType.E_ME_CANCEL;
            case RadioManager.CANCEL_TYPE_STOP:
                return e_MeCancelType.E_ME_STOP;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * HAL用Direction種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-directionToHal-V01#
     * @return HAL用Direction種別
     * @param type  [in] {@link RadioCommon.Direction}
     */
    public static boolean directionToHal(@RadioCommon.Direction int type) {

        switch(type){
            case RadioCommon.DIRECTION_UP:
                return true;
            case RadioCommon.DIRECTION_DOWN:
                return false;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * HAL用Mute種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-muteTypeToHal-V01#
     * @return HAL用Mute種別
     * @param type  [in] {@link RadioCommon.MuteType}
     */
    public static byte muteTypeToHal(@RadioCommon.MuteType int type) {

        switch(type){
            case RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF:
                return e_MeAudioMuteType.E_ME_AUDIOMUTE_OFF;
            case RadioCommon.MUTE_TYPE_AUDIOMUTE_ON:
                return e_MeAudioMuteType.E_ME_AUDIOMUTE_ON;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * HAL用SortOrder種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-orderModeToHal-V01#
     * @return HAL用SortOrder種別
     * @param type  [in] {@link RadioCommon.SortOrder}
     */
    public static byte orderModeToHal(@RadioCommon.SortOrder int type) {

        switch(type){
            case RadioCommon.SORT_ORDER_ASCENDING:
                return e_MeSortOrder.E_ME_SORT_ORDER_ASC;
            case RadioCommon.SORT_ORDER_DESCENDING:
                return e_MeSortOrder.E_ME_SORT_ORDER_DESC;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * HAL用ProgramIdentifier変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-frequencyProgramIdentifierToHal-V01#
     * @return HAL用ProgramIdentifier
     * @param frequency [in] 周波数
     */
    public static t_MeProgramIdentifier frequencyProgramIdentifierToHal(int frequency) {
        t_MeProgramIdentifier hwId = new t_MeProgramIdentifier();
        hwId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        hwId.value = frequency;
        return hwId;
    }

    /**
     * HAL用リセット種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-resetTypeToHal-V01#
     * @return HAL用リセット種別
     * @param type  [in] {@link RadioManager.ResetType}
     */
    public static byte resetTypeToHal(@RadioManager.ResetType int type) {

        switch(type){
            case RadioManager.RESET_TYPE_FACTORY:
                return e_MeFactorySetType.E_ME_FACTORYSET_NORML;
            case RadioManager.RESET_TYPE_USERDATARESET:
                return e_MeFactorySetType.E_ME_USERDATA_RESET;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * HAL用SortMode種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-sortModeToHal-V01#
     * @return HAL用SortMode種別
     * @param type  [in] {@link RadioCommon.SortMode}
     */
    public static byte sortModeToHal(@RadioCommon.SortMode int type) {

        switch(type){
            case RadioCommon.SORT_MODE_FREQUENCY:
                return e_MeSortMode.E_ME_SORT_FREQUENCY;
            case RadioCommon.SORT_MODE_SERVICENAME:
                return e_MeSortMode.E_ME_SORT_NAME;
            case RadioCommon.SORT_MODE_PTYCODE:
                return e_MeSortMode.E_ME_SORT_GENRE;
            case RadioCommon.SORT_MODE_SERVICEID:
                return e_MeSortMode.E_ME_SORT_SVID;
            case RadioCommon.SORT_MODE_SIGNALSTRENGTH:
                return e_MeSortMode.E_ME_SORT_LEVEL;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * HAL用TunerScan種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-tunerScanTypeToHal-V01#
     * @return HAL用TunerScan種別
     * @param type  [in] {@link RadioCommon.TunerScan}
     */
    public static byte tunerScanTypeToHal(@RadioCommon.TunerScanType int type) {

        switch(type){
            case RadioCommon.TUNER_SCAN_TYPE_FORETUNER:
                return e_MeScanTuner.E_ME_SCAN_FORETUNER;
            case RadioCommon.TUNER_SCAN_TYPE_BCAKTUNER:
                return e_MeScanTuner.E_ME_SCAN_BACKTUNER;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * Framework用TunerStatus種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-tunerStatusFromHal-V01#
     * @return {@link RadioManager.TunerStatus}
     * @param type  [in] HAL用TunerStatus種別
     */
    public static @RadioManager.TunerStatus int tunerStatusFromHal(int type) {

        switch(type){
            case e_MeTunerState.E_ME_TUNER_STATE_IDLE:
                return RadioManager.TUNER_STATUS_IDLE;
            case e_MeTunerState.E_ME_TUNER_STATE_SEEK:
                return RadioManager.TUNER_STATUS_SEEK;
            case e_MeTunerState.E_ME_TUNER_STATE_SCAN:
                return RadioManager.TUNER_STATUS_SCAN;
            case e_MeTunerState.E_ME_TUNER_STATE_FACTORYSETTING:
                return RadioManager.TUNER_STATUS_FACTORYRESET;
            case e_MeTunerState.E_ME_TUNER_NOAF:
                // NOAFのルートはこの関数前にチェックするため、通常あり得ないケース
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * Framework用Antenna種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-antennaTypeFromHal-V01#
     * @return {@link RadioCommon.AntennaType}
     * @param type  [in] HAL用Antenna種別
     */
    public static @RadioCommon.AntennaType int antennaTypeFromHal(int type) {

        switch(type){
            case  e_MeTunerType.E_ME_MAIN_TUNER:
                return RadioCommon.ANTENNA_TYPE_MAIN;
            case  e_MeTunerType.E_ME_SUB_TUNER:
                return RadioCommon.ANTENNA_TYPE_SUB;
            case  e_MeTunerType.E_ME_PD_TUNER:
                return RadioCommon.ANTENNA_TYPE_PHASEDIVER;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * Framework用AntennaStatus種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-antennaStatusFromHal-V01#
     * @return {@link RadioCommon.AntennaStatus}
     * @param type  [in] HAL用AntennaStatus種別
     */
    public static @RadioCommon.AntennaStatus int antennaStatusFromHal(int type) {

        switch(type){
            case e_MeAntennaStatus.E_ME_ANTENNA_NOMAL:
                return RadioCommon.ANTENNA_STATUS_NOMAL;
            case e_MeAntennaStatus.E_ME_ANTENNA_OPEN:
                return RadioCommon.ANTENNA_STATUS_OPEN;
            case e_MeAntennaStatus.E_ME_ANTENNA_SHORT_GROUND:
                return RadioCommon.ANTENNA_STATUS_SHORT_GROUND;
            case e_MeAntennaStatus.E_ME_ANTENNA_SHORT_BATTERY:
                return RadioCommon.ANTENNA_STATUS_SHORT_BATTERY;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * Framework用DiagAntennaStatus情報変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-diagAntennaStatusFromHal-V01#
     * @return {@link RadioManager.DiagAntennaStatus}
     * @param hwStatus  [in] HAL用DiagAntennaStatus情報
     */
    public static RadioManager.DiagAntennaStatus diagAntennaStatusFromHal(t_MeAntennaStatus hwStatus) {

        return new RadioManager.DiagAntennaStatus(
            hwStatus.frequency,
            antennaTypeFromHal(hwStatus.type),
            hwStatus.phantomSupplyVoltage,
            hwStatus.phantomSupplyCurrent,
            antennaStatusFromHal(hwStatus.antennaStatus)
        );
    }

    /**
     * Framework用に変換(DiagAntennaStatus配列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryDiagAntennaStatusFromHal-V01#
     * @return Framework用DiagAntennaStatus配列
     * @param hwList    [in] HAL用DiagAntennaStatus配列
     */
    public static @NonNull ArrayList<RadioManager.DiagAntennaStatus> aryDiagAntennaStatusFromHal(List<t_MeAntennaStatus> hwList) {
        if(hwList == null){
            return new ArrayList<>();
        }

        ArrayList<RadioManager.DiagAntennaStatus> list = new ArrayList<>();
        for (t_MeAntennaStatus item : hwList) {
            try {
                list.add(diagAntennaStatusFromHal(item));
            } catch (UnsupportedOperationException ex) {
                // NOP
            }
        }

        return list;
    }

    /**
     * Framework用DiagHistoricalData情報変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-diagHistoricalDataFromHal-V01#
     * @return {@link RadioManager.DiagHistoricalData}
     * @param hwData    [in] HAL用DiagHistoricalData情報
     */
    public static RadioManager.DiagHistoricalData diagHistoricalDataFromHal(t_MeRadioHistoricalData hwData) {

        return new RadioManager.DiagHistoricalData(
            bandTypeFromHal(hwData.band),
            hwData.totalUsageTime
        );
    }

    /**
     * Framework用に変換(DiagHistoricalData配列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryHistoricalDataFromHal-V01#
     * @return Framework用DiagHistoricalData配列
     * @param hwList [in] HAL用DiagHistoricalData配列
     */
    public static @NonNull ArrayList<RadioManager.DiagHistoricalData> aryHistoricalDataFromHal(List<t_MeRadioHistoricalData> hwList) {
        if(hwList == null){
            return new ArrayList<>();
        }

        ArrayList<RadioManager.DiagHistoricalData> list = new ArrayList<>();
        for (t_MeRadioHistoricalData item : hwList) {
            try {
                list.add(diagHistoricalDataFromHal(item));
            } catch (UnsupportedOperationException ex) {
                // NOP
            }
        }

        return list;
    }

    /**
     * Framework用DiagAmSignalQuality情報変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-diagAmSignalQualityFromHal-V01#
     * @return {@link RadioManager.DiagAmSignalQuality}
     * @param hwQuality [in] HAL用DiagAmSignalQuality情報
     */
    public static RadioManager.DiagAmSignalQuality diagAmSignalQualityFromHal(t_MeAMSignalQuality hwQuality) {

        return new RadioManager.DiagAmSignalQuality(
            hwQuality.frequency,
            hwQuality.level,
            hwQuality.adjacent,
            hwQuality.ifValue,
            hwQuality.coChannel,
            hwQuality.mod,
            hwQuality.inputAGC,
            hwQuality.feadbackAGC
        );
    }

    /**
     * Framework用に変換(DiagAmSignalQuality配列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryDiagAmSignalQualityFromHal-V01#
     * @return Framework用DiagAmSignalQuality配列
     * @param hwList    [in] HAL用DiagAmSignalQuality配列
     */
    public static @NonNull ArrayList<RadioManager.DiagAmSignalQuality> aryDiagAmSignalQualityFromHal(List<t_MeAMSignalQuality> hwList) {
        if(hwList == null){
            return new ArrayList<>();
        }

        ArrayList<RadioManager.DiagAmSignalQuality> list = new ArrayList<>();
        for (t_MeAMSignalQuality item : hwList) {
            try {
                list.add(diagAmSignalQualityFromHal(item));
            } catch (UnsupportedOperationException ex) {
                // NOP
            }
        }

        return list;
    }

    /**
     * Framework用Tuner種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-tunerTypeFromHal-V01#
     * @return {@link RadioCommon.TunerType}
     * @param type  [in] HAL用Tuner種別
     */
    public static @RadioCommon.TunerType int tunerTypeFromHal(int type) {

        switch(type){
            case  e_MeTunerType.E_ME_MAIN_TUNER:
                return RadioCommon.TUNER_TYPE_MAIN;
            case  e_MeTunerType.E_ME_SUB_TUNER:
                return RadioCommon.TUNER_TYPE_SUB;
            case  e_MeTunerType.E_ME_PD_TUNER:
                return RadioCommon.TUNER_TYPE_PHASEDIVER;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * Framework用DiagFmSignalQuality情報変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-diagFmSignalQualityFromHal-V01#
     * @return {@link RadioManager.DiagFmSignalQuality}
     * @param hwQuality [in] HAL用DiagFmSignalQuality情報
     */
    public static RadioManager.DiagFmSignalQuality diagFmSignalQualityFromHal(t_MeFMSignalQuality hwQuality) {

        return new RadioManager.DiagFmSignalQuality(
            tunerTypeFromHal(hwQuality.type),
            hwQuality.frequency,
            hwQuality.level,
            hwQuality.multipath,
            hwQuality.usn,
            hwQuality.ifValue,
            hwQuality.bw,
            hwQuality.mod,
            hwQuality.inputAGC,
            hwQuality.feadbackAGC,
            hwQuality.levelMain,
            hwQuality.levelSub,
            hwQuality.qLevel
        );
    }

    /**
     * Framework用に変換(DiagFmSignalQuality配列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryDiagFmSignalQualityFromHal-V01#
     * @return Framework用DiagFmSignalQuality配列
     * @param hwList    [in] HAL用DiagFmSignalQuality配列
     */
    public static @NonNull ArrayList<RadioManager.DiagFmSignalQuality> aryDiagFmSignalQualityFromHal(List<t_MeFMSignalQuality> hwList) {
        if(hwList == null){
            return new ArrayList<>();
        }

        ArrayList<RadioManager.DiagFmSignalQuality> list = new ArrayList<>();
        for (t_MeFMSignalQuality item : hwList) {
            try {
                list.add(diagFmSignalQualityFromHal(item));
            } catch (UnsupportedOperationException ex) {
                // NOP
            }
        }

        return list;
    }

    /**
     * Framework用DiagDabSignalQuality情報変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-diagDabSignalQualityFromHal-V01#
     * @return {@link RadioManager.DiagDabSignalQuality}
     * @param hwQuality [in] HAL用DiagDabSignalQuality情報
     */
    public static RadioManager.DiagDabSignalQuality diagDabSignalQualityFromHal(t_MeDABSignalQuality hwQuality) {

        return new RadioManager.DiagDabSignalQuality(
            tunerTypeFromHal(hwQuality.type),
            hwQuality.frequency,
            hwQuality.level,
            hwQuality.leveldbm,
            hwQuality.sn,
            hwQuality.berSignificant,
            hwQuality.berExponent,
            hwQuality.ensembleId,
            hwQuality.ecc,
            hwQuality.sid,
            hwQuality.decodingStatus,
            hwQuality.audioTuner
        );
    }

    /**
     * Framework用に変換(DiagDabSignalQuality配列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryDiagDabSignalQualityFromHal-V01#
     * @return Framework用DiagDabSignalQuality配列
     * @param hwList    [in] HAL用DiagDabSignalQuality配列
     */
    public static @NonNull ArrayList<RadioManager.DiagDabSignalQuality> aryDiagDabSignalQualityFromHal(List<t_MeDABSignalQuality> hwList) {
        if(hwList == null){
            return new ArrayList<>();
        }

        ArrayList<RadioManager.DiagDabSignalQuality> list = new ArrayList<>();
        for (t_MeDABSignalQuality item : hwList) {
            try {
                list.add(diagDabSignalQualityFromHal(item));
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_CONVERT, "Exception:" + ex);
            }
        }

        return list;
    }

    /**
     * HAL用DiagMode種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-diagModeToHal-V01#
     * @return HAL用DiagMode種別
     * @param type  [in] {@link RadioManager.DiagMode}
     */
    public static byte diagModeToHal(@RadioManager.DiagMode int type) {

        switch(type){
            case  RadioManager.DIAG_MODE_DIAG:
                return e_MeDiagMode.E_ME_DIAGMODE_DIAG;
            case  RadioManager.DIAG_MODE_ENGINEERINGMODE:
                return e_MeDiagMode.E_ME_DIAGMODE_ENG;

            case  RadioManager.DIAG_MODE_DEALERMODE:
                // DEALERMODEはHALと協議の結果、EngModeとして扱う
                return e_MeDiagMode.E_ME_DIAGMODE_ENG;
            case  RadioManager.DIAG_MODE_FIRMWAREUPDATE:
                return e_MeDiagMode.E_ME_DIAGMODE_FIRMWAREUPDATE;
            case  RadioManager.DIAG_MODE_OFF:
                // OFFは内部の定義のため非サポート
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * HAL用tunerType種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-tunerTypeToHal-V01#
     * @return HAL用DtunerType種別
     * @param type  [in] {@link RadioCommon.TunerType}
     */
    public static byte tunerTypeToHal(@RadioCommon.TunerType int type) {

        switch(type){
            case  RadioCommon.TUNER_TYPE_MAIN:
                return e_MeTunerType.E_ME_MAIN_TUNER;
            case  RadioCommon.TUNER_TYPE_SUB:
                return e_MeTunerType.E_ME_SUB_TUNER;
            case  RadioCommon.TUNER_TYPE_PHASEDIVER:
                return e_MeTunerType.E_ME_PD_TUNER;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * Framework用RadioManager.DeviceReadDataクラス変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-deviceReadDataFromHal-V01#
     * @return {@link RadioManager.DeviceReadData}
     * @param hwResult      [in] {@link RadioCommon.TunerType}
     * @param hwLength      [in] 読み込むデータの長さ(最大サイズ65535)
     * @param hwReadData    [in] 読み込むデータ
     */
    public static RadioManager.DeviceReadData deviceReadDataFromHal(int hwResult, int hwLength, @Nullable String hwReadData) {

        int fwResult = resultFromHal(hwResult);

        if(hwReadData == null) {
            return new RadioManager.DeviceReadData(fwResult, hwLength, "");
        } else {
            return new RadioManager.DeviceReadData(fwResult, hwLength, hwReadData);
        }
    }

    /**
     * Framework用に変換(Announcement集合)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryAnnouncementTypeFromHal-V01#
     * @return Framework用Announcement集合
     * @param hwEnableds    [in] HAL用AnouncementType配列
     */
    public static int[] aryAnnouncementTypeFromHal(ArrayList<Byte> hwEnableds) {
        if(hwEnableds == null){
            return new int[0];
        }

        int[] fwEnableds = new int[hwEnableds.size()];
        for (int i=0; i < fwEnableds.length; i++) {
            try {
                fwEnableds[i] = announcementTypeFromHal(hwEnableds.get(i));
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_CONVERT, "Exception:" + ex);
            }
        }
        return fwEnableds;
    }

    /**
     * HAL用に変換(Band配列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryBandTypeToHal-V01#
     * @return HAL用Band配列
     * @param enabledBandTypes  [in] Framework用Band配列
     */
    public static ArrayList<Integer> aryBandTypeToHal(@NonNull int[] enabledBandTypes) {
            ArrayList<Integer> enabledList = new ArrayList<>();
            for (@RadioStandard.Band int band : enabledBandTypes) {
                enabledList.add(bandTypeToHal(band));
            }
            return enabledList;
    }

    /**
     * HAL用に変換(TunerProperties)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-tunerPropertiesToHal-V01#
     * @return HAL用TunerProperties
     * @param prop  [in] Framework用TunerProperties
     */
    public static t_MeTunerProperties tunerPropertiesToHal(RadioManager.TunerProperties prop) {

        t_MeTunerProperties hwProp = new t_MeTunerProperties();

        // Band
        hwProp.band = bandTypeToHal(prop.getBand());

        // Type
        hwProp.type = tunerTypeToHal(prop.getType());

        return hwProp;
    }

    /**
     * HAL用に変換(TunerProperties配列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryTunerPropertiesToHal-V01#
     * @return HAL用TunerProperties配列
     * @param fwSet [in] Framework用TunerProperties配列
     */
    public static @NonNull ArrayList<t_MeTunerProperties> aryTunerPropertiesToHal(List<RadioManager.TunerProperties> fwSet) {
        if(fwSet == null){
            return new ArrayList<>();
        }

        ArrayList<t_MeTunerProperties> hwList = new ArrayList<>();
        for (RadioManager.TunerProperties item : fwSet) {
            try {
                hwList.add(tunerPropertiesToHal(item));
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_CONVERT, "Exception:" + ex);
            }
        }

        return hwList;
    }

    /**
     * HAL用PhaseDiversity種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-phaseDiversityTypeToHal-V01#
     * @return HAL用PhaseDiversity種別
     * @param type  [in] {@link RadioCommon.PhaseDiversityType}
     */
    public static byte phaseDiversityTypeToHal(@RadioCommon.PhaseDiversityType int type) {

        switch(type){
            case RadioCommon.PHASEDIVERSITY_TYPE_OFF:
                return e_MePDSetType.E_ME_PD_SET_TYPE_OFF;
            case RadioCommon.PHASEDIVERSITY_TYPE_ON:
                return e_MePDSetType.E_ME_PD_SET_TYPE_ON;
            case RadioCommon.PHASEDIVERSITY_TYPE_AUTO:
                return e_MePDSetType.E_ME_PD_SET_TYPE_AUTO;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED : " + type);
        }
    }

    /**
     * Framework用にStatus種別変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-tunerUseStatusTypeFromHal-V01#
     * @return Framework用Band({@link RadioCommon.TunerUserStatusType})
     * @param hwStatus    [in] HAL用Band種別
     */
    public static @RadioCommon.TunerUseStatusType int tunerUseStatusTypeFromHal(int hwStatus) {

        switch(hwStatus) {
            case e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_NON:
                return RadioCommon.TUNER_USESTATUS_TYPE_NONE;
            case e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_AM:
                return RadioCommon.TUNER_USESTATUS_TYPE_AM;
            case e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_NOPD:
                return RadioCommon.TUNER_USESTATUS_TYPE_FM_NOPD;
            case e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_PD:
                return RadioCommon.TUNER_USESTATUS_TYPE_FM_PD;
            case e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_BGS:
                return RadioCommon.TUNER_USESTATUS_TYPE_FM_BGS;
            case e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_AF:
                return RadioCommon.TUNER_USESTATUS_TYPE_FM_AF;
            case e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_LINK:
                return RadioCommon.TUNER_USESTATUS_TYPE_FM_LINK;
            case e_MeTunerUseStatus.E_ME_DABTUNER_USESTATUS_DAB:
                return RadioCommon.TUNER_USESTATUS_TYPE_DAB;
            case e_MeTunerUseStatus.E_ME_DABTUNER_USESTATUS_DAB_BGS:
                return RadioCommon.TUNER_USESTATUS_TYPE_DAB_BGS;
            case e_MeTunerUseStatus.E_ME_DABTUNER_USESTATUS_DAB_LINK:
                return RadioCommon.TUNER_USESTATUS_TYPE_DAB_LINK;
            default:
                throw new UnsupportedOperationException("NOT_SUPPORTED");
        }
    }

    /**
     * Framework用TunerUseState情報変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-tunerUseStatusFromHal-V01#
     * @return {@link RadioManager.TunerUseStatus}
     * @param hwStatus [in] HAL用TunerUseStatus情報
     */
    public static RadioManager.TunerUseStatus tunerUseStatusFromHal(t_MeTunerUseStatus hwStatus) {

        return new RadioManager.TunerUseStatus(
            bandTypeFromHal(hwStatus.band),
            tunerTypeFromHal(hwStatus.type),
            tunerUseStatusTypeFromHal(hwStatus.tunerUseStatus)
        );
    }

    /**
     * Framework用に変換(TunerUseStatus配列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryTunerUseStatusFromHal-V01#
     * @return Framework用TunerUseStatus配列
     * @param hwList    [in] HAL用TunerUseStatus配列
     */
    public static @NonNull ArrayList<RadioManager.TunerUseStatus> aryTunerUseStatusFromHal(List<t_MeTunerUseStatus> hwList) {
        if(hwList == null){
            return new ArrayList<>();
        }

        ArrayList<RadioManager.TunerUseStatus> list = new ArrayList<>();
        for (t_MeTunerUseStatus item : hwList) {
            try {
                list.add(tunerUseStatusFromHal(item));
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_CONVERT, "Exception:" + ex);
            }
        }

        return list;
    }

    /**
     * Framework用に変換(String)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryVendorStatusFromHal-V01#
     * @return Framework用String配列
     * @param hwList    [in] HAL用String配列
     */
    public static @NonNull ArrayList<String> aryVendorStatusFromHal(List<String> hwList){
        if(hwList == null){
            return new ArrayList<>();
        }
        ArrayList<String> fwList = new ArrayList<>(hwList);
        return fwList;
    }

    /**
     * Framework用に変換(EpgCalender)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-EpgCalenderFromHal-V01#
     * @param hwEpgTime [in] HAL用EpgCalender
     * @return RadioManager.EpgCalender <BR> Framework用EpgCalender
     */
    public static RadioManager.EpgCalendar EpgCalenderFromHal(t_MeEpgTime hwEpgTime) {
        return new RadioManager.EpgCalendar(
            hwEpgTime.year,
            hwEpgTime.month,
            hwEpgTime.day,
            hwEpgTime.hour,
            hwEpgTime.minute,
            hwEpgTime.sec,
            hwEpgTime.ltoSign,
            hwEpgTime.ltoOffset
        );
    }

    /**
     * Framework用に変換(EpgInfo)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-EpgInfoFromHal-V01#
     * @return RadioManager.Epginfo Framework用 EpgInfo
     * @param hwEpg [in] HAL用 EpgInfo
     */
    public static RadioManager.EpgInfo EpgInfoFromHal(t_MeEpgInfo hwEpg) {

        return new RadioManager.EpgInfo(
            EpgCalenderFromHal(hwEpg.startTime),
            EpgCalenderFromHal(hwEpg.endTime),
            hwEpg.programShortName,
            hwEpg.programMediumName,
            hwEpg.programLongName,
            hwEpg.programDetail,
            hwEpg.genre
        );
    }

  /**
   * Framework用に変換(EpgInfo配列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-Convert-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-Convert-aryEpgInfoFromHal-V01#
   * @return Framework用 EpgList
   * @param hwEpgList [in] HAL用 EpgList
   */
    public static @NonNull ArrayList<RadioManager.EpgInfo> aryEpgInfoFromHal(List<t_MeEpgInfo> hwEpgList) {
        if(hwEpgList == null){
            return new ArrayList<>();
        }
        ArrayList<RadioManager.EpgInfo> fwEpgList = new ArrayList<>();
        for (t_MeEpgInfo info : hwEpgList) {
            fwEpgList.add(EpgInfoFromHal(info));
        }

        return fwEpgList;
    }

}
