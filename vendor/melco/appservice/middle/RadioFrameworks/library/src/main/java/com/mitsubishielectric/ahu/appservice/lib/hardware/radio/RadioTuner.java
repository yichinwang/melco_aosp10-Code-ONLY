/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
/*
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

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.graphics.Bitmap;

import java.util.List;

/**
 * ラジオチューナー制御クラス<BR>
 * Radio Tuner Control Class
 * <p>
 * デバイス上のラジオチューナーを制御するインタフェースを提供する<BR>
 * Provide interface which controls Radio Tuner on Device.<BR>
 * このクラスのインスタンスを受け取るためにはopenSession(RadioTuner.Callback, Handler)を呼び出す必要があります。<BR>
 * Need to call out openSession(RadioTuner.Callback, Handler) in order to receive an instance at this class.<BR>
 * <p>
 * RadioServiceはこのインターフェイスを使用すること<BR>
 * RadioService shall use this interface.
 */
public abstract class RadioTuner {

    /**
     * チューナー終了<BR>
     * Tuner Ending
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-close-V01#
     * <p>
     * Radioの機能が不要になった場合にこのインターフェースをコールしてください。このinterfaceがコールされると、HW resouceを他の機能が使うことができます。<BR>
     * Call this interface when Radio function is not needed anymore. After this interface is called, other function can use Hardware resource.
     * @throws none
     */
    public abstract void close();

    /**
     * FM/AMのBandDescriptor設定<BR>
     * FM/AM BandDescriptor setting
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-setAmFmRegionConfig-V01#
     * <p>
     * FMの仕向け設定を変更します<BR>
     * Change Variant setting for FM.<BR>
     * 設定変更後、次のバスサイクルから設定が反映されます<BR>
     * After change, the new setting is reflected from the next bass-cycle.
     * @return {@link RadioCommon.Status}
     * @param am    [in] AmBandDescriptor情報<BR>[in] AmBandDescriptorData
     * @param fm    [in] FmBandDescriptor情報<BR>[in] FmBandDescriptorData
     */
    public abstract @RadioCommon.Status int setAmFmRegionConfig(RadioManager.AmBandDescriptor am, RadioManager.FmBandDescriptor fm);

    /**
     * DABのBandDescriptor設定<BR>
     * DABのBandDescriptorSetting
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-setDabRegionConfig-V01#
     * <p>
     * DABの仕向け設定を変更します<BR>
     * Change the variant setting for DAB.<BR>
     * 設定変更後、次のバスサイクルから設定が反映されます。<BR>
     * After change, the new setting is reflected from the next bass-cycle.
     * @return {@link RadioCommon.Status}
     * @param dab   [in] BandDescriptor情報<BR>[in] BandDescriptorData
     */
    public abstract @RadioCommon.Status int setDabRegionConfig(RadioManager.DabBandDescriptor dab);

    /**
     * Step選局<BR>
     * Step tuning
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-step-V01#
     * <p>
     * 1チャンネル分UP/DOWN方向に移動する。<BR>
     * Tune UP/DOWN for 1 Channel
     * @return {@link RadioCommon.Status}
     * @param direction         [in] Step方向({@link RadioCommon.Direction})<BR> [in] step direction
     * @param skipSubChannel    [in] サブチャンネル無視(trueの場合はサブチャンネルを無視する ※HDの場合のみ有効)<BR>
     * [in] Subchannel skip(if it is "true", skip subchannel. * this is valid only in case of HD)
     * indicates to skip sub channels when the configuration currently selected supports sub channel (e.g HD Radio). N/A otherwise.
     * @param startFrequencyKhz [in] 開始周波数(KHz)<BR>Sart Frequency(KHz)
     */
    public abstract @RadioCommon.Status int step(
        @RadioCommon.Direction int direction,
        boolean skipSubChannel, int startFrequencyKhz);

    /**
     * Step選局(ステップサイズあり)<BR>
     * Step tuning
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-step-2-V01#
     * <p>
     * ステップのサイズ分UP/DOWN方向に移動する。<BR>
     * Tune UP/DOWN by size of step
     * @return {@link RadioCommon.Status}
     * @param direction         [in] Step方向({@link RadioCommon.Direction})<BR> [in] step direction
     * @param skipSubChannel    [in] サブチャンネル無視(trueの場合はサブチャンネルを無視する ※HDの場合のみ有効)<BR>
     * [in] Subchannel skip(if it is "true", skip subchannel. * this is valid only in case of HD)
     * indicates to skip sub channels when the configuration currently selected supports sub channel (e.g HD Radio). N/A otherwise.
     * @param startFrequencyKhz [in] 開始周波数(KHz)<BR>Sart Frequency(KHz)
     * @param stepSize          [in] ステップサイズ<BR>Step size
     */
    public abstract @RadioCommon.Status int step(
        @RadioCommon.Direction int direction,
        boolean skipSubChannel, int startFrequencyKhz, int stepSize);

    /**
     * Scan選局<BR>
     * Scan tuning
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-scan-V01#
     * <p>
     * 指定されたband, TunerのScanを開始する<BR>
     * Start Tuner Scanning for the specified band.
     * @return {@link RadioCommon.Status}
     * @param band          [in] Waveband種別({@link RadioStandard.Band}) <BR>[in] WavebandType({@link RadioStandard.Band})
     * @param tunerScanType [in] tuner種別({@link RadioCommon.TunerScanType})<BR>[in] tunerType({@link RadioCommon.TunerScanType})
     */
    public abstract @RadioCommon.Status int scan(
        @RadioStandard.Band int band,
        @RadioCommon.TunerScanType int tunerScanType);

    /**
     * Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-seek-V01#
     * <p>
     * 次の受信可能局へのUP/DOWN方向ルにのseekを開始する。<BR>
     * Start seek UP/DOWN in a direction to the next available channel.
     * @return {@link RadioCommon.Status}
     * @param direction         [in] Seek方向({@link RadioCommon.Direction})<BR> [in] Seek Direction({@link RadioCommon.Direction})
     * @param skipSubChannel    [in] サブチャンネル無視(trueの場合はサブチャンネルを無視する ※HDの場合のみ有効)<BR>
     * [in] Subchannel skip(if it is "true", skip subchannel. * this is valid only in case of HD)
     * indicates to skip sub channels when the configuration currently selected supports sub channel (e.g HD Radio). N/A otherwise.
     * @param startFrequencyKhz [in] 開始周波数(KHz)<BR>[in] Start Frequency(KHz)
     */
    public abstract @RadioCommon.Status int seek(
        @RadioCommon.Direction int direction,
        boolean skipSubChannel,
        int startFrequencyKhz);

    /**
     * 選局(周波数指定)<BR>
     * Tuning(specified frequency)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-tune-V01#
     * <p>
     * 指定された放送規格,周波数で選局する<BR>
     * Tuning according to the frequency and broadcast standard specified.
     * @return {@link RadioCommon.Status}
     * @param band          [in] Waveband種別({@link RadioStandard.Band})<BR>[in] WavebandType({@link RadioStandard.Band})
     * @param frequency     [in] 周波数(kHz)<BR>[in] Frequency(kHz)
     * @param muteType      [in] ミュート種別({@link RadioCommon.MuteType})<BR>[in] Mute Type({@link RadioCommon.MuteType})
     */
    public abstract @RadioCommon.Status int tune(
        @RadioStandard.Band int band,
        int frequency,
        @RadioCommon.MuteType int muteType);

    /**
     * 選局(周波数指定、サブチャンネルあり)<BR>
     * Tuning (frequency specified, subchannel available)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-tune-2-V01#
     * <p>
     * 指定された放送規格,周波数,サブチャンネルで選局する<BR>
     * Tuning by the specified broadcasting standard, frequency and subchannel.<BR>
     * Waveband種別がHD-Radioでない場合はtune(int, int, int)を使用使用してください<BR>
     * In case where Waveband type is not HD-Radio, use tune(int, int, int)
     * @return {@link RadioCommon.Status}
     * @param band          [in] Waveband種別({@link RadioStandard.Band})<BR>[in] Waveband Type({@link RadioStandard.Band})
     * @param frequency     [in] 周波数(kHz)<BR>[in] Frequency(kHz)
     * @param subChannel    [in] サブチャンネル(HD-Radioのみ, {@link RadioStandard.HdRadioSubChannel})<BR> [in]Subchannel(only HD-Radio,{@link RadioStandard.HdRadioSubChannel})<BR>
     * HD-Radioでない場合は{@link RadioStandard#HDRADIO_SUBCHANNEL_OFF}を指定すること<BR>
     * When it is not HD-Radio, specify {@link RadioStandard#HDRADIO_SUBCHANNEL_OFF}
     * @param muteType      [in] ミュート種別({@link RadioCommon.MuteType})<BR>[in] Mute Type({@link RadioCommon.MuteType})
     */
    public abstract @RadioCommon.Status int tune(
        @RadioStandard.Band int band, int frequency,
        @RadioStandard.HdRadioSubChannel int subChannel,
        @RadioCommon.MuteType int muteType);

    /**
     * 選局(Service識別子指定)<BR>
     * Tuning (Service Identifier specified)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-tune-3-V01#
     * <p>
     * 指定されたService識別子に選局する<BR>
     * Tuning to the specified Service Identifier
     * @return {@link RadioCommon.Status}
     * @param serviceId [in] Service識別子<BR> [in] Service Identifier
     * @param muteType  [in] ミュート種別({@link RadioCommon.MuteType})<BR> [in] Mute Type({@link RadioCommon.MuteType})
     */
    public abstract @RadioCommon.Status int tune(
        RadioManager.ServiceId serviceId,
        @RadioCommon.MuteType int muteType);

    /**
     * 選局(ProgramSelector)<BR>
     * Tuning(ProgramSelector)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-tune-4-V01#
     * <p>
     * 指定されたProgramSelectorに選局する<BR>
     * Tuning to the specified ProgramSelector<BR>
     * このinterfaceはCallしないでください。<BR>
     * Do not call this interface.<BR>
     * frameworkのためのinterfaceです。<BR>
     * This is the interface for Framework.
     * @return {@link RadioCommon.Status}
     * @param selector  [in] 放送局のIDセット <BR>[in] Broadcast station ID set
     * @param muteType  [in] ミュート種別({@link RadioCommon.MuteType})<BR> [in] Mute type({@link RadioCommon.MuteType})
     * @throws IllegalArgumentException if the provided selector is invalid
     * <p>
     * for framework use only
     */
    public abstract @RadioCommon.Status int tune(@NonNull ProgramSelector selector, @RadioCommon.MuteType int muteType);

    /**
     * 割り込み選局<BR>
     * Interrupt Tuning
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-tuneInterruptAnnouncement-V01#
     * <p>
     * 指定されたService識別子に割り込み選局する<BR>
     * Interrupt Tuning to the specified Service Identifier<BR>
     * この選局ではV-CPUはラストの選局情報を保持しません<BR>
     * With this type of tuning, V-CPU does not keep the last tuned station information.
     * @return {@link RadioCommon.Status}
     * @param serviceId     [in] Service識別子 <BR>[in] Service Identifier
     * @param type          [in] {@link RadioAnnouncement.Type}
     */
    public abstract @RadioCommon.Status int tuneInterruptAnnouncement(RadioManager.ServiceId serviceId, @RadioAnnouncement.Type int type);

    /**
     * 選局キャンセル<BR>
     * Tuning Cancel
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-cancel-V01#
     * <p>
     * scan()・step()・seek()による動作をキャンセルする<BR>
     * Cancel the behavior by scan()/step()/seek()<BR>
     * このinterfaceはCallしないでください。frameworkのためのinterfaceです。<BR>
     * Do not call this interface. This is the interface for Framework.<BR>
     * {@code CANCEL_TYPE_CANCEL}SeekをやめてSeek開始前のStationに現在のStationを変更します。<BR>
     * Cancel Seek and the current station is changed to the last station tuned before Seek started
     * {@code CANCEL_TYPE_STOP} Seekをやめます。キャンセルと異なり、現在のStation は変更されません。<BR>
     * Stop Seek. Different from "cancel", the current station is not changed.
     * @return {@link RadioCommon.Status}
     * @param cancelType [in] cancel種別({@link RadioManager.CancelType})<BR>[in] cancel type({@link RadioManager.CancelType})
     * <p>
     * for framework use only
     */
    public abstract @RadioCommon.Status int cancel(@RadioManager.CancelType int cancelType);

    /**
     * announcementキャンセル<BR>
     * announcement cancel
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-cancelAnnouncement-V01#
     * <p>
     * 割り込み中のannouncementのキャンセルを行う<BR>
     * Cancel the interrupting announcement<BR>
     * cancelAnnouncement()の呼び出しと実際のannouncementが完了するまでの間に競合状態が存在するため、<BR>
     * due to the contention state between a call of cancelAnnouncement()  and actual announcement processing completion<BR>
     * コールバックを適切に排他する必要がある<BR>
     * Need to exclude a callback properly
     * @return {@link RadioCommon.Status}
     * if the binder transaction to the native service fails,
     * @param serviceId     [in] Service識別子 <BR>[in] Service Identifier
     * @param type          [in] {@link RadioAnnouncement.Type}
     * @throws RuntimeException RemoteExceptionをcatchした場合<BR>
     * When "RuntimeException RemoteException" is catched.
     */
    public abstract @RadioCommon.Status int cancelAnnouncement(RadioManager.ServiceId serviceId, @RadioAnnouncement.Type int type);

    /**
     * カレント放送局情報取得<BR>
     * Get current station information.
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getProgramInformation-V01#
     * <p>
     * カレント放送局情報の取得を行う<BR>
     * Get the current broadcast station information
     * @return {@link RadioCommon.Status}
     * @param info [out] カレント放送局情報<BR> [out] Current broadcast station information
     * @deprecated Use {@link Callback#onCurrentProgramInfoChanged(com.mitsubishielectric.ahu.fw.hardware.radio.RadioManager.ProgramInfo)} callback instead.
     */
    @Deprecated
    public abstract @RadioCommon.Status int getProgramInformation(RadioManager.ProgramInfo[] info);

    /**
     * カレント放送局のServiceLink元の取得<BR>
     * Acquisition of Station before ServiceLink Infomation
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getLinkProgramInformation-V01#
     * <p>
     * カレント放送局のServiceLink元の放送局情報を取得します。<BR>
     * Get the station information of ServiceLink original of the current station.<BR>
     * ServiceLinkを行っていない場合はカレント放送局の情報を返却します。<BR>
     * If ServiceLink has not been performed, information on the current station will be returned.
     * @return ServiceLink前の放送局情報<BR>The station before ServiceLink
     */
    public abstract @Nullable RadioManager.ProgramInfo getLinkProgramInformation();

    /**
     * カレント放送局の代替局一覧取得<BR>
     * Acquisition of alternative station list of current broadcasting station
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getLinkProgramList-V01#
     * <p>
     * カレント放送局の代替局一覧を取得します。<BR>
     * Acquisition of lists of alternative stations for the current station.<BR>
     * リストの数字が若いほどリンク優先度が高くなります。<BR>
     * The lower the number on the list, the higher the link priority.
     * @return alternative station list
     */
    public abstract @Nullable List<RadioManager.ProgramInfo> getLinkProgramList();

    /**
     * StationLogo取得<BR>
     * Get StationLogo
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getStationLogoImage-V01#
     * <p>
     * 放送波より取得したStationLogoをストレージより取得する<BR>
     * This interface gets StationLogo from storage<BR>
     * 更新されたイメージIDは{@link Callback#onCurrentProgramInfoChanged(com.mitsubishielectric.ahu.fw.hardware.radio.RadioManager.ProgramInfo)}で通知される<BR>
     * The updated imageID  is notified by {@link Callback#onCurrentProgramInfoChanged(com.mitsubishielectric.ahu.fw.hardware.radio.RadioManager.ProgramInfo)}<BR>
     * このinterfaceで取得した画像データをアプリケーションはキャッシュしてください。<BR>
     * Application shall cache the image data acquired by this interface.<BR>
     * 取得した画像が有効でない場合(例えば放送波によって破棄が通知される等)はnullを返却します<BR>
     * When the acquired image is not valid(e.g. cancellation is notified depending on the broadcast wave), null is returned.
     * @return 画像情報<BR>A Bitmap or null.<BR>
     * Image Data<BR>A Bitmap or null.
     * @param id   [in] 画像ID <BR>[in] Image ID
     * @throws IllegalArgumentException idが0の場合<BR>
     * When "@throws IllegalArgumentException" id is "0"
     */
    public abstract @Nullable Bitmap getStationLogoImage(int id);

    /**
     * AlbumArt取得 <BR>
     * Get AlbumArt
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getAlbumArtImage-V01#
     * <p>
     * 放送波より取得したAlbumArtを共有メモリより取得する<BR>
     * This interface gets AlbumArt from the common memory.<BR>
     * 更新されたイメージIDは{@link Callback#onMetadataChanged(com.mitsubishielectric.ahu.fw.hardware.radio.RadioManager.ProgramInfo)}で通知される<BR>
     * The updated image ID is notified by {@link Callback#onMetadataChanged(com.mitsubishielectric.ahu.fw.hardware.radio.RadioManager.ProgramInfo)}<BR>
     * 取得したデータはアプリケーション側で画像情報をキャッシュすること<BR>
     * Application shall cache the image data of the acquired data.<BR>
     * 取得した画像が有効でない場合(例えば放送波によって破棄が通知される等)はnullを返却します<BR>
     * When the acquired image is not valid(e.g. cancellation is notified depending on the broadcast wave), null is returned.
     * @return 画像情報<BR>A Bitmap or null.<BR>
     * Image data<BR>A Bitmap or null.
     * @param id   [in] 画像ID<BR>[in] ImageID
     * @throws IllegalArgumentException idが0の場合<BR>
     * id is "0"
     * <p>
     */
    public abstract @Nullable Bitmap getAlbumArtImage(int id);

    /**
     * StationListの取得<BR>
     * Get StationList
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getStationList-V01#
     * <p>
     * 放送波より取得したStationのListをRadioDBより取得する<BR>
     * This interface gets the Station list from RadioDB.<BR>
     * 受信できないCurrentStationはこのListには含まれません<BR>
     * When the current Station has not been received, the List acquired by this interface does not include the current station.<BR>
     * このinterfaceはCallしないでください。frameworkのためのinterfaceです。<BR>
     * Do not call this interface. This is the interface for Framework.
     * @return List or null.
     * @param filters   [in] フィルタ条件<BR> [in] Filter condition
     * @param band      [in] Waveband種別({@link RadioStandard.Band})<BR> [in] Waveband Type({@link RadioStandard.Band})
     * @param sortMode  [in] ソート種別({@link RadioCommon.SortMode})<BR>[in] Sort Type({@link RadioCommon.SortMode})
     * @param orderMode [in] オーダー種別({@link RadioCommon.SortOrder})<BR>[in] Order Type({@link RadioCommon.SortOrder})
     * @throws IllegalArgumentException band, sortMode, orderModeが不正な値の場合<BR>
     * When "@throws IllegalArgumentException band, sortMode, orderMode" shows an incorrect value.
     * <p>
     * for framework use only
     */
    public abstract @Nullable List<RadioManager.ProgramInfo> getStationList(
        @Nullable List<StationList.Filter>filters,
        @RadioStandard.Band int band,
        @RadioCommon.SortMode int sortMode,
        @RadioCommon.SortOrder int orderMode);

    /**
     * StationListの取得<BR>
     * Get StationList
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getStationList-2-V01#
     * <p>
     * 放送波より取得したStationのListをRadioDBより取得する<BR>
     * This interface gets Station List from RadioDB.<BR>
     * 受信できないCurrentStationはこのListには含まれません<BR>
     * If the current station has not been received, the List acquired by this interface does not include the current station.
     * @return List or null.
     * @param band          [in] Waveband種別({@link RadioStandard.Band})<BR>[in] Waveband Type({@link RadioStandard.Band})
     * @param sortMode      [in] ソート種別({@link RadioCommon.SortMode})<BR>[in] Sort Type({@link RadioCommon.SortMode})
     * @param orderMode     [in] オーダー種別({@link RadioCommon.SortOrder})<BR>[in] Order Type({@link RadioCommon.SortOrder})
     * @param combine       [in] 代替局を結合するか？<BR>[in] combine alternative stations?
     * @throws IllegalArgumentException band, sortMode, orderModeが不正な値の場合<BR>
     * When "@throws IllegalArgumentException band, sortMode, orderMode " shows an incorrect value.
     */
    public abstract @Nullable List<RadioManager.ProgramInfo> getStationList(
        @RadioStandard.Band int band,
        @RadioCommon.SortMode int sortMode,
        @RadioCommon.SortOrder int orderMode,
        boolean combine);

    /**
     * StationListの取得(PTYCodeフィルタ)<BR>
     * Get StationList(PTYCode Filter)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getStationListOnFilterByPty-V01#
     * <p>
     * このinterfaceはRadioDB からPTYCodeでフィルタリングしたListを取得する。<BR>
     * This interface gets the List filtered by PTYCode from RadioDB.<BR>
     * CurrentStationが受信できていない場合、このinterfaceにより取得したListに含まれません。<BR>
     * If the current station has not been received, the List acquired by this interface does not include the current station.
     * @return List or null.
     * @param band          [in] Waveband種別({@link RadioStandard.Band})<BR>[in] Waveband Type({@link RadioStandard.Band})
     * @param ptyCode       [in] PtyCode({@link RadioStandard.RdsPty} or {@link RadioStandard.RbdsPty})<BR>[in] PtryCode({@link RadioStandard.RdsPty} or {@link RadioStandard.RbdsPty})
     * @param sortMode      [in] ソート種別({@link RadioCommon.SortMode})<BR>[in] Sort Type({@link RadioCommon.SortMode})
     * @param orderMode     [in] オーダー種別({@link RadioCommon.SortOrder})<BR>[in] Order Type({@link RadioCommon.SortOrder})
     * @param combine       [in] 代替局を結合するか？<BR>[in] combine alternative stations?
     * @throws IllegalArgumentException band, ptyCode, sortMode, orderModeが不正な値の場合<BR>
     * When "@throws IllegalArgumentException band, ptyCode, sortMode, orderMode" shows incorrect value.
     */
    public abstract @Nullable List<RadioManager.ProgramInfo> getStationListOnFilterByPty(
        @RadioStandard.Band int band,
        int ptyCode,
        @RadioCommon.SortMode int sortMode,
        @RadioCommon.SortOrder int orderMode,
        boolean combine);

    /**
     * StationListの取得(Ensembleフィルタ)<BR>
     * Get StationList (Ensemble Filter)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getStationListOnFilterByEnsemble-V01#
     * <p>
     * このinterfaceはRadioDBからEnsembleIDでフィルタリングしたリストを取得します。<BR>
     * This interface gets the list filtered by EnsembleId from Radio DB.<BR>
     * CurrentStationが受信できていない場合、このinterfaceにより取得したListに含まれません。<BR>
     * If the current station has not been received, the List acquired by this interface does not include the current station.
     * @return List or null.
     * @param band          [in] Waveband種別({@link RadioStandard.Band})<BR>[in] Waveband Type({@link RadioStandard.Band})
     * @param ensembleId    [in] EnsembleId
     * @param sortMode      [in] ソート種別({@link RadioCommon.SortMode})<BR>[in] Sort Type({@link RadioCommon.SortMode})
     * @param orderMode     [in] オーダー種別({@link RadioCommon.SortOrder})<BR>[in] Order Type({@link RadioCommon.SortOrder})
     * @param combine       [in] 代替局を結合するか？<BR>[in] combine alternative stations?
     * @throws IllegalArgumentException band, sortMode, orderModeが不正な値の場合<BR>
     * When "@throws IllegalArgumentException band, sortMode, orderMode" shows an incorrect value.
     */
    public abstract @Nullable List<RadioManager.ProgramInfo> getStationListOnFilterByEnsemble(
        @RadioStandard.Band int band,
        int ensembleId,
        @RadioCommon.SortMode int sortMode,
        @RadioCommon.SortOrder int orderMode,
        boolean combine);

    /**
     * Af設定の取得<BR>
     * Get Af setting
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getAf-V01#
     * @return Af設定({@link RadioStandard.AfType})<BR>Af setting({@link RadioStandard.AfType})
     * @throws RuntimeException RemoteExceptionをcatchした場合<BR>
     * When "@throws RuntimeException RemoteException" is catched.
     */
   public abstract @RadioStandard.AfType int getAf();

    /**
     * HD-Radio設定の取得<BR>
     * Get HD-Radio Setting
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getHdRadio-V01#
     * @return HD-Radio設定({@link RadioStandard.HdRadioType})<BR>HD-Radio Setting({@link RadioStandard.HdRadioType})
     * @throws RuntimeException RemoteExceptionをcatchした場合 <BR>
     * When "@throws RuntimeException RemoteException" is catched.
     */
    public abstract @RadioStandard.HdRadioType int getHdRadio();

    /**
     * ServiceLink設定の取得 <BR>
     * Get ServiceLink Setting.
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getServiceLink-V01#
     * @return ServiceLink設定({@link RadioStandard.ServiceLinkType})<BR> ServiceLink setting({@link RadioStandard.ServiceLinkType})
     * @throws RuntimeException RemoteExceptionをcatchした場合<BR>
     * When "@throws RuntimeException RemoteException" is catched.
     */
    public abstract @RadioStandard.ServiceLinkType int getServiceLink();

    /**
     * 現在局のEpgListの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getCurrentEpgList-V01#
     * @return 現在局のEpgリスト<BR> Current epg list
     */
    public abstract RadioManager.EpgList getCurrentEpgList();

    /**
     * Af設定 <BR>
     * Af setting
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-setAf-V01#
     * @return {@link RadioCommon.Status}
     * @param afMode [in] Af設定{@link RadioStandard.AfType}<BR>[in] Af Setting
     */
    public abstract @RadioCommon.Status int setAf(@RadioStandard.AfType int afMode);

    /**
     * HD-Radio設定 <BR>
     * HD-Radio setting
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-setHdRadio-V01#
     * @return {@link RadioCommon.Status}
     * @param hdRadioMode [in] ({@link RadioStandard.HdRadioType})
     */
    public abstract @RadioCommon.Status int setHdRadio(@RadioStandard.HdRadioType int hdRadioMode);

    /**
     * ServiceLink設定 <BR>
     * ServiceLink setting
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-setServiceLink-V01#
     * @return {@link RadioCommon.Status}
     * @param serviceLinkMode [in] ServiceLink設定({@link RadioStandard.ServiceLinkType})<BR>
     * [in] ServiceLink Setting({@link RadioStandard.ServiceLinkType})
     */
    public abstract @RadioCommon.Status int setServiceLink(@RadioStandard.ServiceLinkType int serviceLinkMode);

    /**
     * Variantcodingの取得<BR>
     * Get Variantcoding
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getVariantCoding-V01#
     * @return 取得したVariantcoding<BR>The value of the acquired variant coding
     * @deprecated Use {@link RadioManager.ModuleProperties.getVariantCoding} callback instead.
     */
    @Deprecated
    public abstract @NonNull RadioManager.VariantCoding getVariantCoding();

    /**
     * Bandの取得<BR>
     * Get Band
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-getBand-V01#
     * @return WaveBand種別({@link RadioStandard.Band})<BR> WaveBand Type({@link RadioStandard.Band})
     * @throws RuntimeException RemoteExceptionをcatchした場合<BR>
     * When "@throws RuntimeException RemoteExceptio" is catched
     */
    public abstract @RadioStandard.Band int getBand();

    /**
     * Bandの設定 <BR>
     * Band setting
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-setBand-V01#
     * <p>
     * {@link RadioStandard#BAND_OFF}を指定した場合はMuteされます<BR>
     * This interface is muted when {@link RadioStandard#BAND_OFF} is specified.<BR>
     * Radio以外のアプリケーションに切り替える場合に{@link RadioStandard#BAND_OFF}を指定下さい。<BR>
     * {@link RadioStandard#BAND_OFF} shall be specified when switching over to Application except Radio.
     * @return {@link RadioCommon.Status}
     * @param band  [in] WaveBand種別({@link RadioStandard.Band}) <BR>[in] WaveBand Type({@link RadioStandard.Band})
     */
      public abstract @RadioCommon.Status int setBand(@RadioStandard.Band int band);

    /**
     * MetaData Filter
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-setMetaDataFilter-V01#
     * <p>
     * 受信を有効にするメタデータのフィルタリング設定<BR>
     * Metadata filtering setting to enable reception
     * 使用するメタデータは限られており、パフォーマンスのために表示に必要なメタデータのみを指定する<BR>
     * Metadata to be used is limited and specify only metadata needed to display for performance.<BR>
     * このInterfaceは{@link Callback#onMetadataChanged(com.mitsubishielectric.ahu.fw.hardware.radio.RadioManager.ProgramInfo)}の通知に影響を与えます<BR>
     * This Interface gives an influence on a notification of {@link Callback#onMetadataChanged(com.mitsubishielectric.ahu.fw.hardware.radio.RadioManager.ProgramInfo)}
     * @return {@link RadioCommon.Status}
     * @param keys  [in] フィルタリングを有効にするメタデータキー<BR>
     * [in] Metadata Key to enable Filtering
     */
    public abstract @RadioCommon.Status int setMetaDataFilter(@Nullable List<String> keys);

    /**
     * PhaseDiversity設定 <BR>
     * PhaseDiversity setting
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-setPhaseDiversity-V01#
     * @return {@link RadioCommon.Status}
     * @param phaseDiversityMode [in] PhaseDiversity設定({@link RadioCommon.PhaseDiversityType})<BR>
     * [in] PhaseDiversity setting({@link RadioCommon.PhaseDiversityType})
     */
    public abstract @RadioCommon.Status int setPhaseDiversity(@RadioCommon.PhaseDiversityType int phaseDiversityMode);

    /**
     * アンテナ接続状態取得 <BR>
     * Get Antenna connection status
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-isAntennaConnected-V01#
     * @return {@code true} アンテナ接続中 <BR> Antenna connected
     * {@code false} アンテナ未接続 <BR> Antenna disconnected
     * @deprecated Use {@link Callback#onAntennaStateChange(boolean)} callback instead
     */
    @Deprecated
    public abstract boolean isAntennaConnected();

    /**
     * チューナーを制御しているか？<BR>
     * Tuner is controlled?
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTuner-hasControl-V01#
     * <p>
     * クライアントが実際にチューナーを制御しているかどうかを示す<BR>
     * Indicate whether the cliant is actually controling Tuner or not.<BR>
     * この値が有効な場合に各APIがコールできます<BR>
     * When this value is valid, each API can call.
     * @return {@code true} 制御が可能 <BR> Control is possible
     * {@code false} 制御できない<BR> Cannot control
     */
    public abstract boolean hasControl();

    /**
     * RadioのICまたはドライバーの障害を示します。<BR>
     * Indicates a failure of radio IC or driver.<BR>
     * アプリケーションは{@link #ERROR_HARDWARE_RESTART}の通知後、現在のSessionをクローズしてオープンしなおす必要があります<BR>
     * The application should close and reopen the current session after a {@link #ERROR_HARDWARE_RESTART} notification
     */
    public static final int ERROR_HARDWARE_FAILURE = 0;

    /**
     * RadioのICまたはドライバーの復帰を示します。<BR>
     * Indicates the return of Radio IC or driver.<BR>
     * アプリケーションは{@link #ERROR_HARDWARE_RESTART}の通知後、現在のSessionをクローズしてオープンしなおす必要があります<BR>
     * The application should close and reopen the current session after a {@link #ERROR_HARDWARE_RESTART} notification
     */
    public static final int ERROR_HARDWARE_RESTART = 1000;

    /**
     * Callbackクラス<BR> Callback class
     * <p>
     * このクラスは各インターフェースの応答や通知を受信するためのコールバッククラスです<BR>
     * This class is a callback class for receiving response and notification of each interface.
     */
    public static abstract class Callback {

        /**
         * エラー通知<BR>
         * Hardware error notification
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onError-V01#
         * <p>
         * onError()は、ハードウェアまたはシステムサービスで問題が発生したときの非同期操作の実行中にエラーが発生したときに呼び出されます。
         * onError() is called when an error occured while performing an asynchronous operation of when the hardware or system service experiences a problem.
         * status is one of {@link #ERROR_HARDWARE_FAILURE}, {@link #ERROR_HARDWARE_RESTART},
         * @param status    [in] ErrorStatus
         */
        public void onError(int status) {}

        /**
         * カレント放送局情報更新通知 <BR>
         * Current broadcast station information update notification
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onCurrentProgramInfoChanged-V01#
         * <p>
         * 選局や代替周波数への切り替えなどによってCurrentStationが切り替わるときに通知されます。<BR>
         * This interface is notified when Current Station is switching by tuning or switching over to alternative frequency etc.<BR>
         * この情報にMeta情報は古い場合があるため使用しないでください。<BR>
         * Meta data in this information shall not be used because it is sometimes too old.
         * @param info  [in] カレント放送局情報 <BR>[in] Current broadcast station information
         * @throws none
         */
        public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo info) {}

        /**
         * メタデータ更新通知<BR>
         * Metadata update notification
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onMetadataChanged-V01#
         * <p>
         * CurrentStationの情報が更新されるたびに通知されます。<BR>
         * This interface is notified everytime Current Station information is updated.<BR>
         * 通知される情報は多岐にわたるためsetMetaDataFilterを使用して通知を制限ください<BR>
         * As the notified information is full of varieties, limit the notification by using  setMetaDataFilter.
         * @param info  [in] カレント放送局情報<BR> [in] Current Broadcast station information
         * @throws none
         */
        public void onMetadataChanged(RadioManager.ProgramInfo info) {}

        /**
         * アンテナ接続状態変化通知<BR>
         * Antenna connection status change notification
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onAntennaStateChange-V01#
         * <p>
         * アンテナ接続状態が変化したときに通知する <BR>
         * when Antenna connection status is changed, this interface is notified.
         * @param connected [in] {@code true} アンテナ接続中<BR> Antenna connected
         * {@code false} アンテナ未接続 <BR> Antenna disconnected
         * @throws none
         */
        public void onAntennaStateChange(boolean connected) {}

        /**
         * 放送局リスト更新通知<BR>
         * Broadcast station list update notification
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onStationListUpdated-V01#
         * <p>
         * 放送局リストの更新を通知する<BR>
         * Notify update of the broadcast station list<BR>
         * 放送局リストを取得するにはgetStationList(int, int, int)を使用すること<BR>
         * In order to get the station list, getStationList(int, int, int) shall be used.
         * @throws none
         */
        public void onStationListUpdated() {}

        /**
         * 放送局リスト更新通知<BR>
         * Broadcast station list update notification
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onStationListUpdatedItem-V01#
         * <p>
         * 放送局リストの項目更新を通知する<BR>
         * Notify update of item in the Station list<BR>
         * この通知があった場合はgetStationList(int, int, int)を使用するのではなく<BR>
         * When this notification is received, do not use getStationList(int, int, int) but<BR>
         * アプリケーションが保持している情報を更新して下さい<BR>
         * Update the information kept within the Application<BR>
         * この機能はStationLogo等、Listの一部分を更新するために用意されています。<BR>
         * This interface is implemented in order to update a part of List like Station Logo etc.
         * @param lists [in] 更新されたList情報<BR> [in] updated list information
         * @throws none
         */
        public void onStationListUpdatedItem(List<RadioManager.ProgramInfo> lists) {}

        /**
         * 放送局リストの未受信通知<BR>
         * StationList unreceived notification
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onStationListNoReceived-V01#
         * <p>
         * Scan実施後、Stationが受信できなかった場合に通知されます。<BR>
         * After scanning, you will be notified when the station cannot receive.
         * @throws none
         */
        public void onStationListNoReceived() {}

        /**
         * Serviceの切り替え通知
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onServiceChanged-V01#
         * <p>
         * 受信状態の悪化を受けて、代替局が切り替え可能なStationが見つかった場合に通知される<BR>
         * この通知を受け取るためにはsetAf(int)/setServiceLink(int)が有効になっている必要があります。
         * @param info  [in] カレント放送局情報
         * @throws none
         */
        public void onServiceChanged(RadioManager.ProgramInfo info) {}

        /**
         * Scanの進捗状況通知
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onScanProgress-V01#
         * <p>
         * scan(int, int)をコール後、内部でTuningが呼ばれるたびに通知されます<BR>
         * Scan中のonStationListUpdated/onStationListUpdatedIte/が通知されますが、<BR>
         * これらはパフォーマンスを考慮してScanの完了後に放送局リストを取得してください
         * @param progress  [in] 進捗状況
         */
        public void onScanProgress(int progress) {}

        /**
         * TunerのStatus変更通知
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onTunerStateChanged-V01#
         * <p>
         * SeekやScan等をHALに要求した際や完了した際などTunerの状態が更新されるたびに通知されます
         * @param tunerStatus   [in] TunerのStatus({@link RadioManager.TunerStatus})
         */
        public void onTunerStateChanged(@RadioManager.TunerStatus int tunerStatus) {}

        /**
         * Serviceの切り替え失敗通知
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onFailedServiceChanged-V01#
         * <p>
         * 受信状態の悪化を受けて、代替局が切り替え可能なStationが見つからなかった場合に通知されます
         * @throws none
         */
        public void onFailedServiceChanged() {}

        /**
         * Epg情報の更新通
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTuner-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTuner-Callback-onCurrentEpgChanged-V01#
         * <p>
         * 画面にEPGが表示されている時はHMIの更新はしません。
         * @param selector [in] Selector
         * @param epgs     [in] Epg情報 <BR> [in] Epg list
         */
        public void onCurrentEpgChanged(ProgramSelector selector, List<RadioManager.EpgInfo> epgs){}
    }
}

