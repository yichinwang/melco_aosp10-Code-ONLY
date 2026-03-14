/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
/**
 * Copyright (C) 2018 The Android Open Source Project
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
import android.os.Parcel;
import android.os.Parcelable;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * Announcement管理クラス
 * <p>
 * 割り込みの情報を管理するためのクラス<BR>
 * 通知された種別({@link Type})と識別子({@link ProgramSelector})を使用してアプリケーションは割り込み先へ選局を行う
 */
public final class RadioAnnouncement implements Parcelable {

    /** RDS Announcement PTY = 31 */
    public static final int TYPE_RDS_PTY_ALARM              = 100;
    /** RDS Announcement PTY = 1 */
    public static final int TYPE_RDS_PTY_NEWS               = 101;
    /** RDS Announcement PTY = 4 */
    public static final int TYPE_RDS_PTY_SPORTS             = 102;
    /** RDS Announcement PTY = 29 */
    public static final int TYPE_RDS_PTY_WEATHER            = 103;
    /** RDS Announcement PTY != 1/4/29/31 */
    public static final int TYPE_RDS_PTY_OTHER              = 104;
    /** RDS Traffic Announcement(Group 0A) */
    public static final int TYPE_RDS_TRAFFIC                = 200;
    /** DAB Announcement bit0 */
    public static final int TYPE_DAB_ALARM                  = 1000;
    /** DAB Announcement bit1 */
    public static final int TYPE_DAB_ROAD_TRAFFIC_FLASH     = 1001;
    /** DAB Announcement bit2 */
    public static final int TYPE_DAB_TRANSPORT_FLASH        = 1002;
    /** DAB Announcement bit3 */
    public static final int TYPE_DAB_WARNING_AND_SERVICE    = 1003;
    /** DAB Announcement bit4 */
    public static final int TYPE_DAB_NEWS_FLASH             = 1004;
    /** DAB Announcement bit5 */
    public static final int TYPE_DAB_AREA_WEATHER_FLASH     = 1005;
    /** DAB Announcement bit6 */
    public static final int TYPE_DAB_EVENT_ANNOUNCEMENTS    = 1006;
    /** DAB Announcement bit7 */
    public static final int TYPE_DAB_SPECIAL_EVENT          = 1007;
    /** DAB Announcement bit8 */
    public static final int TYPE_DAB_PROGRAM_INFORMATION    = 1008;
    /** DAB Announcement bit9 */
    public static final int TYPE_DAB_SPORT_REPORT           = 1009;
    /** DAB Announcement bit10 */
    public static final int TYPE_DAB_FIANANCIAL_REPORT      = 1010;
    /** DAB Announcement bit11～15 */
    public static final int TYPE_DAB_OTHER                  = 1011;
    /** HD-Radio Transportation */
    public static final int TYPE_HDRADIO_TRANSPORTATION     = 2000;
    /** AM Traffic Infomation(1620/1629 KHz) */
    public static final int TYPE_AM_TRAFFIC_INFOMATION      = 3000;
    @IntDef(prefix = { "TYPE_" }, value = {
        TYPE_RDS_PTY_ALARM,
        TYPE_RDS_PTY_NEWS,
        TYPE_RDS_PTY_SPORTS,
        TYPE_RDS_PTY_WEATHER,
        TYPE_RDS_PTY_OTHER,
        TYPE_RDS_TRAFFIC,
        TYPE_DAB_ALARM,
        TYPE_DAB_ROAD_TRAFFIC_FLASH,
        TYPE_DAB_TRANSPORT_FLASH,
        TYPE_DAB_WARNING_AND_SERVICE,
        TYPE_DAB_NEWS_FLASH,
        TYPE_DAB_AREA_WEATHER_FLASH,
        TYPE_DAB_EVENT_ANNOUNCEMENTS,
        TYPE_DAB_SPECIAL_EVENT,
        TYPE_DAB_PROGRAM_INFORMATION,
        TYPE_DAB_SPORT_REPORT,
        TYPE_DAB_FIANANCIAL_REPORT,
        TYPE_DAB_OTHER,
        TYPE_HDRADIO_TRANSPORTATION,
        TYPE_AM_TRAFFIC_INFOMATION,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Type {}

    /**
     * Listener of Announcement list events.
     */
    public interface onAnnouncementUpdatedListener {
        /**
         * Announcement通知
         * <p>
         * Announcementによる割り込みを検知した場合に通知される<BR>
         * An event called whenever a list of active Announcements change.<BR>
         * The entire list is sent each time a new Announcement appears or any ends broadcasting.
         * @param activeAnnouncements a full list of active Announcements
         */
        void onAnnouncementUpdated(Collection<RadioAnnouncement> activeAnnouncements);
    }

    /**
     * Service識別子<BR>
     * A set of identifiers necessary to tune to a given station.
     */
    @NonNull private final ProgramSelector mSelector;

    /**
     * 割り込み種別({@link Type})
     */
    @Type private final int mType;

    /**
     * Vender Info
     */
    @NonNull private final Map<String, String> mVendorInfo;

    /**
     * コンストラクタ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncement-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncement-RadioAnnouncement-V01#
     * @param selector      [in] Service識別子
     * @param type          [in] 割り込み種別({@link Type})
     * @param vendorInfo    [in] Vender Info
     */
    public RadioAnnouncement(@NonNull ProgramSelector selector, @Type int type,
            @NonNull Map<String, String> vendorInfo) {
        mSelector = Objects.requireNonNull(selector);
        mType = Objects.requireNonNull(type);
        mVendorInfo = Objects.requireNonNull(vendorInfo);
    }

    /**
     * Parcelを入力とするコンストラクタ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncement-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncement-RadioAnnouncement-2-V01#
     * <p>
     * Parcel保存データよりメンバ変数の値を復元する
     * @param in Parcel保存データ
     */
    private RadioAnnouncement(@NonNull Parcel in) {
        mSelector = in.readTypedObject(ProgramSelector.CREATOR);
        mType = in.readInt();
        mVendorInfo = RadioUtils.stringMapFromParcel(in);
    }

    /**
     * Parcelデータ書き込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncement-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncement-writeToParcel-V01#
     * <p>
     * メンバ変数の値をParcelデータとして書き込む
     * @param dest      [in] Parcel保存データ
     * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ
     * @throws none
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeTypedObject(mSelector, 0);
        dest.writeInt(mType);
        RadioUtils.parcelToStringMap(dest, mVendorInfo);
    }

    /**
     * オブジェクトの種類返却
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncement-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncement-describeContents-V01#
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
     * ログ用文字列生成<BR>
     * Generating the charactor strings for log
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncement-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncement-toString-V01#
     * <p>
     * メンバ変数よりログ用文字列を生成する<BR>
     * Generate the charactor strings from the member variable.
     * @return 生成したログ用文字列<BR>
     * the generated charactor strings for log.
     */
    @Override
    public String toString() {
        return "RadioAnnouncement"
                + " [mSelector=" + mSelector
                + ", mType=" + mType
                + "]";
    }

    /**
     * Parcelable.Creatorインターフェースの実装<BR>
     * Implementation of Parcelable.Creator Interface
     */
    public static final Parcelable.Creator<RadioAnnouncement> CREATOR = new Parcelable.Creator<RadioAnnouncement>() {

        /**
         * createFromParcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncement-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioAnnouncement-Creator-createFromParcel-V01#
         * @param in    [in] Parcel
         * @return Instance
         */
        public RadioAnnouncement createFromParcel(Parcel in) {
            return new RadioAnnouncement(in);
        }

        /**
         * newArray
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncement-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioAnnouncement-Creator-newArray-V01#
         * @param size  [in] size
         * @return Instance
         */
        public RadioAnnouncement[] newArray(int size) {
            return new RadioAnnouncement[size];
        }
    };

    /**
     * Service識別子の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncement-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncement-getSelector-V01#
     * @return Service識別子
     */
    public @NonNull ProgramSelector getSelector() {
        return mSelector;
    }

    /**
     * 割り込み種別の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncement-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncement-getType-V01#
     * @return 割り込み種別({@link Type})
     */
    public @Type int getType() {
        return mType;
    }

    /**
     * Vender Infoの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncement-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncement-getVendorInfo-V01#
     * @return Vender Info
     */
    public @NonNull Map<String, String> getVendorInfo() {
        return mVendorInfo;
    }

    /**
     * Typeパラメータチェック<BR>
     * Type parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncement-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncement-checkType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkType(@Type int value){

        switch(value) {
            case TYPE_RDS_PTY_ALARM:
            case TYPE_RDS_PTY_NEWS:
            case TYPE_RDS_PTY_SPORTS:
            case TYPE_RDS_PTY_WEATHER:
            case TYPE_RDS_PTY_OTHER:
            case TYPE_RDS_TRAFFIC:
            case TYPE_DAB_ALARM:
            case TYPE_DAB_ROAD_TRAFFIC_FLASH:
            case TYPE_DAB_TRANSPORT_FLASH:
            case TYPE_DAB_WARNING_AND_SERVICE:
            case TYPE_DAB_NEWS_FLASH:
            case TYPE_DAB_AREA_WEATHER_FLASH:
            case TYPE_DAB_EVENT_ANNOUNCEMENTS:
            case TYPE_DAB_SPECIAL_EVENT:
            case TYPE_DAB_PROGRAM_INFORMATION:
            case TYPE_DAB_SPORT_REPORT:
            case TYPE_DAB_FIANANCIAL_REPORT:
            case TYPE_DAB_OTHER:
            case TYPE_HDRADIO_TRANSPORTATION:
            case TYPE_AM_TRAFFIC_INFOMATION:
                return true;

            default:
                return false;
        }
    }
}
