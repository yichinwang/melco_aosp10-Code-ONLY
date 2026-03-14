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
import android.annotation.IntDef;
import android.annotation.IntRange;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.ArrayMap;
import android.util.SparseArray;

import java.util.Set;

/**
 * メタデータ管理クラス
 * ラジオ番組に関するメタデータを管理する
 * Parameterを受信するためにはsetMetaDataFilterをコールすること
 */
public final class RadioMetadata implements Parcelable {
    /**
     * RDS番組識別コード<BR>
     * The RDS Program Information.<BR>
     * Not Supported.
     */
    @Deprecated
    public static final String METADATA_KEY_RDS_PI = "com.mitsubishielectric.ahu.fw.hardware.radio.RDS_PI";

    /**
     * RDS放送局名称<BR>
     * The RDS Program Service.
     */
    public static final String METADATA_KEY_RDS_PS = "com.mitsubishielectric.ahu.fw.hardware.radio.RDS_PS";

    /**
     * RDSジャンルコード<BR>
     * The RDS PTY.
     */
    public static final String METADATA_KEY_RDS_PTY = "com.mitsubishielectric.ahu.fw.hardware.radio.RDS_PTY";

    /**
     * RBDSジャンルコード<BR>
     * The RBDS PTY.
     */
    public static final String METADATA_KEY_RBDS_PTY = "com.mitsubishielectric.ahu.fw.hardware.radio.RBDS_PTY";

    /**
     * RDS文字情報 / DAB Dynamic Label<BR>
     * The RDS/RBDS Radio Text and The DAB Dynamic Label.
     */
    public static final String METADATA_KEY_RDS_RT = "com.mitsubishielectric.ahu.fw.hardware.radio.RDS_RT";

    /**
     * タイトル名称<BR>
     * The song title.
     */
    public static final String METADATA_KEY_TITLE = "com.mitsubishielectric.ahu.fw.hardware.radio.TITLE";

    /**
     * アーティスト名称<BR>
     * The artist name.
     */
    public static final String METADATA_KEY_ARTIST = "com.mitsubishielectric.ahu.fw.hardware.radio.ARTIST";

    /**
     * アルバム名称<BR>
     * The album name.
     */
    public static final String METADATA_KEY_ALBUM = "com.mitsubishielectric.ahu.fw.hardware.radio.ALBUM";

    /**
     * ジャンル名称<BR>
     * The music genre.
     * <p>
     * 拡張FrameworkではAOSPと異なりこのタグはサポートしています
     * Extended Framework supports this function differently from AOSP.
     */
    public static final String METADATA_KEY_GENRE = "com.mitsubishielectric.ahu.fw.hardware.radio.GENRE";

    /**
     * The radio station icon
     */
    public static final String METADATA_KEY_ICON = "com.mitsubishielectric.ahu.fw.hardware.radio.ICON";

    /**
     * Album art<BR>
     * The artwork for the song/album
     */
    public static final String METADATA_KEY_ART = "com.mitsubishielectric.ahu.fw.hardware.radio.ART";

    /**
     * The clock.<BR>
     * Not Supported.
     */
    @Deprecated
    public static final String METADATA_KEY_CLOCK = "com.mitsubishielectric.ahu.fw.hardware.radio.CLOCK";

    /**
     * Technology-independent program name (station name).
     */
    public static final String METADATA_KEY_STATION_NAME =
            "com.mitsubishielectric.ahu.fw.hardware.radio.STATION_NAME";

    /**
     * DAB ensemble name.
     */
    public static final String METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME =
            "com.mitsubishielectric.ahu.fw.hardware.radio.DAB_ENSEMBLE_LABEL_NAME";

    /**
     * DAB ensemble name - short version (up to 8 characters).
     */
    public static final String METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT =
            "com.mitsubishielectric.ahu.fw.hardware.radio.DAB_ENSEMBLE_LABEL_NAME_SHORT";

    /**
     * DAB service name.
     */
    public static final String METADATA_KEY_DAB_SERVICE_LABEL_NAME =
            "com.mitsubishielectric.ahu.fw.hardware.radio.DAB_SERVICE_LABEL_NAME";

    /**
     * DAB service name - short version (up to 8 characters).
     */
    public static final String METADATA_KEY_DAB_SERVICE_LABEL_NAME_SHORT =
            "com.mitsubishielectric.ahu.fw.hardware.radio.DAB_SERVICE_LABEL_NAME_SHORT";

    /**
     * DAB component name.
     */
    public static final String METADATA_KEY_DAB_COMPONENT_LABEL_NAME =
            "com.mitsubishielectric.ahu.fw.hardware.radio.DAB_COMPONENT_LABEL_NAME";

    /**
     * DAB component name.
     */
    public static final String METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT =
            "com.mitsubishielectric.ahu.fw.hardware.radio.DAB_COMPONENT_LABEL_NAME_SHORT";

    /**
     * The DAB PTY.
     */
    public static final String METADATA_KEY_DAB_PTY = "com.mitsubishielectric.ahu.fw.hardware.radio.DAB_PTY";

    /**
     * トラックナンバー(string)<BR>Trunk Number(string)
     */
    public static final String METADATA_KEY_ITEM_TRACKNUMBER = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_TRACKNUMBER";
    /**
     * コンポジション(string)<BR>Composition(string)
     */
    public static final String METADATA_KEY_ITEM_COMPOSITION = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_COMPOSITION";
    /**
     * ムーブメント(string)<BR>Movement(string)
     * <p>
     * A movement is a large division of a composition or musical form
     */
    public static final String METADATA_KEY_ITEM_MOVEMENT = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_MOVEMENT";
    /**
     * コンダクター(string)<BR>Conductor(string)
     * <p>
     * The artist(s) who performed the work.<BR>
     * In classical music this would be the conductor<BR>
     */
    public static final String METADATA_KEY_ITEM_CONDUCTOR = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_CONDUCTOR";
    /**
     * コンポーサー(string)<BR>Composer(string)
     * <p>
     * Name of the original composer/author
     */
    public static final String METADATA_KEY_ITEM_COMPOSER = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_COMPOSER";
    /**
     * バンド(string)<BR>Band(string)
     * <p>
     * Band/orchestra/accompaniment/musician<BR>
     * Not WaveBand
     */
    public static final String METADATA_KEY_ITEM_BAND = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_BAND";
    /**
     * コメント(string)<BR>Comment(string)
     * <p>
     * Any comment related to the content
     */
    public static final String METADATA_KEY_ITEM_COMMENT = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_COMMENT";
    /**
     * ジャンル(string)<BR>Genre(string)
     * <p>
     * The main genre of the audio, e.g. "classical", "hip-hop", "jazz", "oldies", "drama", etc.<BR>
     * Be careful as it is different from RDS program type.
     */
    public static final String METADATA_KEY_ITEM_GENRE = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_GENRE";
    /**
     * News(Message/Headline)(string)
     */
    public static final String METADATA_KEY_ITEM_NEWS = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_NEWS";
    /**
     * ローカルNews(string)
     */
    public static final String METADATA_KEY_ITEM_NEWS_LOCAL = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_NEWS_LOCAL";
    /**
     * Quote Informaiton(string)
     */
    public static final String METADATA_KEY_ITEM_STOCKMARKET = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_STOCKMARKET";
    /**
     * スポーツ結果(string)
     */
    public static final String METADATA_KEY_ITEM_SPORT = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_SPORT";
    /**
     * 抽選/宝くじ(string)
     */
    public static final String METADATA_KEY_ITEM_LOTTERY = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_LOTTERY";
    /**
     * 占い(string)
     */
    public static final String METADATA_KEY_ITEM_HOROSCOPE = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_HOROSCOPE";
    /**
     * Daily tip/diversion/joke(string)
     */
    public static final String METADATA_KEY_ITEM_DAILY_DIVERSION = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_DAILY_DIVERSION";
    /**
     * information of health(string)
     */
    public static final String METADATA_KEY_ITEM_HEALTH = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_HEALTH";
    /**
     * info abort event(string)
     */
    public static final String METADATA_KEY_ITEM_EVENT = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_EVENT";
    /**
     * information about scene(string)
     */
    public static final String METADATA_KEY_ITEM_SCENE = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_SCENE";
    /**
     * information about movies in cinema(string)
     */
    public static final String METADATA_KEY_ITEM_CINEMA = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_CINEMA";
    /**
     * information about TV-movies(string)
     */
    public static final String METADATA_KEY_ITEM_TV = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_TV";
    /**
     * information about date and time(string)
     */
    public static final String METADATA_KEY_ITEM_DATE_TIME = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_DATE_TIME";
    /**
     * information about weather(string)
     */
    public static final String METADATA_KEY_ITEM_WEATHER = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_WEATHER";
    /**
     * information about traffic(string)
     */
    public static final String METADATA_KEY_ITEM_TRAFFIC = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_TRAFFIC";
    /**
     * Alarm information(string)
     */
    public static final String METADATA_KEY_ITEM_ALARM = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_ALARM";
    /**
     * info about a advertisement(string)
     */
    public static final String METADATA_KEY_ITEM_ADVERTISEMENT = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_ADVERTISEMENT";
    /**
     * Link to URL(string)
     */
    public static final String METADATA_KEY_ITEM_URL = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_URL";
    /**
     * Other information(string)
     */
    public static final String METADATA_KEY_ITEM_OTHER = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_OTHER";
    /**
     * Name describing the radio station(string)
     */
    public static final String METADATA_KEY_ITEM_SHORT = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_SHORT";
    /**
     * Name describing the radio station(string)
     */
    public static final String METADATA_KEY_ITEM_LONG = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_LONG";
    /**
     * EPG info programme now(string)
     */
    public static final String METADATA_KEY_ITEM_NOW = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_NOW";
    /**
     * EPG info programme next(string)
     */
    public static final String METADATA_KEY_ITEM_NEXT = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_NEXT";
    /**
     * Part of the radio show being broadcast(string)
     */
    public static final String METADATA_KEY_ITEM_PART = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_PART";
    /**
     * Name of the host of radio show(string)
     */
    public static final String METADATA_KEY_ITEM_HOST = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_HOST";
    /**
     * Name of the editorial staff(string)
     */
    public static final String METADATA_KEY_ITEM_EDITIORIAL_STAFF = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_EDITIORIAL_STAFF";
    /**
     * Information abourt radio shows. A link towards another frequency with other content.(string)
     */
    public static final String METADATA_KEY_ITEM_FREUENCY = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_FREUENCY";
    /**
     * Link to radio station homepage(string)
     */
    public static final String METADATA_KEY_ITEM_HOMEPAGE = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_HOMEPAGE";
    /**
     * For so-caled multicastiong applications.(string)
     */
    public static final String METADATA_KEY_ITEM_SUBCHANNEL = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_SUBCHANNEL";
    /**
     * The telephone number of the radio station’s hotline(string)
     */
    public static final String METADATA_KEY_ITEM_PHONE_HOTLINE = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_PHONE_HOTLINE";
    /**
     * The telephone number of the radio station’s studio(string)
     */
    public static final String METADATA_KEY_ITEM_PHONE_STUDIO = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_PHONE_STUDIO";
    /**
     * Name and telephone number(string)
     */
    public static final String METADATA_KEY_ITEM_PHONE_OTHER = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_PHONE_OTHER";
    /**
     * The telephone number of the radio station’s studio(string)
     */
    public static final String METADATA_KEY_ITEM_SMS_STUDIO = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_SMS_STUDIO";
    /**
     * Name and SMS number(string)
     */
    public static final String METADATA_KEY_ITEM_SMS_OTHER = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_SMS_OTHER";
    /**
     * The email address of the raido station’s hotline(string)
     */
    public static final String METADATA_KEY_ITEM_EMAIL_HOTLINE = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_EMAIL_HOTLINE";
    /**
     * The email address of the radio station’s studio(string)
     */
    public static final String METADATA_KEY_ITEM_EMAIL_STUDIO = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_EMAIL_STUDIO";
    /**
     * Name and email address(string)
     */
    public static final String METADATA_KEY_ITEM_EMAIL_OTHER = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_EMAIL_OTHER";
    /**
     * Name and MMS number(string)
     */
    public static final String METADATA_KEY_ITEM_MMS_OTHER = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_MMS_OTHER";
    /**
     * chat content(string)
     */
    public static final String METADATA_KEY_ITEM_CHAT = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_CHAT";
    /**
     * Address, where replies to the chat shall be sent(string)
     */
    public static final String METADATA_KEY_ITEM_CHITEM_CENTRE = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_CHITEM_CENTRE";
    /**
     * A question which can be answered by ‘yes’ or ‘no’ or ‘1’ or ‘2’(string)
     */
    public static final String METADATA_KEY_ITEM_VOTE_QUESTION = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_VOTE_QUESTION";
    /**
     * url or sms number to send the answer to(string)
     */
    public static final String METADATA_KEY_ITEM_VOTE_CENTRE = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_VOTE_CENTRE";
    /**
     * Adds info about a location(string)
     */
    public static final String METADATA_KEY_ITEM_PLACE = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_PLACE";
    /**
     * Adds info about date and time(string)
     */
    public static final String METADATA_KEY_ITEM_APPOINTMENT = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_APPOINTMENT";
    /**
     * For music it is the inernational Standard Recording Code(string)
     */
    public static final String METADATA_KEY_ITEM_IDENTIFIER = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_IDENTIFIER";
    /**
     * Address where item can be purchased, can be url or an sms-number(string)
     */
    public static final String METADATA_KEY_ITEM_PURCHASE = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_PURCHASE";
    /**
     * retrieves either via an sms or url-link more data about the other RT+ message of the same RadioText message(string)
     */
    public static final String METADATA_KEY_ITEM_GET_DATA = "com.mitsubishielectric.ahu.fw.hardware.radio.ITEM_GET_DATA";

    /** 無効なメタデータ */
    private static final int METADATA_TYPE_INVALID = -1;
    /** 整数型のメタデータ */
    private static final int METADATA_TYPE_INT = 0;
    /** テキスト型のメタデータ */
    private static final int METADATA_TYPE_TEXT = 1;
    /** Bitmap型のメタデータ */
    @Deprecated
    private static final int METADATA_TYPE_BITMAP = 2;
    /** Clock型のメタデータ */
    @Deprecated
    private static final int METADATA_TYPE_CLOCK = 3;

    /**
     * メタデータマップ
     */
    private static final ArrayMap<String, Integer> METADATA_KEYS_TYPE;

    /**
     * メタデータマップ設定
     * <p>
     * <String, Integer>のマップを作成し、メンバ変数：{@link #METADATA_KEYS_TYPE}に設定する
     * メンバ変数：{@link #METADATA_KEYS_TYPE}にメタデータキー文字列と値の型のセットを登録する
     */
    static {
        METADATA_KEYS_TYPE = new ArrayMap<String, Integer>();
        METADATA_KEYS_TYPE.put(METADATA_KEY_RDS_PI, METADATA_TYPE_INT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_RDS_PS, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_RDS_PTY, METADATA_TYPE_INT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_RBDS_PTY, METADATA_TYPE_INT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_RDS_RT, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_TITLE, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ARTIST, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ALBUM, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_GENRE, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ICON, METADATA_TYPE_INT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ART, METADATA_TYPE_INT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_CLOCK, METADATA_TYPE_CLOCK);
        METADATA_KEYS_TYPE.put(METADATA_KEY_STATION_NAME, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_DAB_SERVICE_LABEL_NAME, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_DAB_SERVICE_LABEL_NAME_SHORT, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_DAB_COMPONENT_LABEL_NAME, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT, METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_DAB_PTY, METADATA_TYPE_INT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_TRACKNUMBER,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_COMPOSITION,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_MOVEMENT,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_CONDUCTOR,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_COMPOSER,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_BAND,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_COMMENT,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_GENRE,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_NEWS,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_NEWS_LOCAL,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_STOCKMARKET,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_SPORT,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_LOTTERY,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_HOROSCOPE,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_DAILY_DIVERSION,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_HEALTH,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_EVENT,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_SCENE,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_CINEMA,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_TV,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_DATE_TIME,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_WEATHER,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_TRAFFIC,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_ALARM,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_ADVERTISEMENT,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_URL,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_OTHER,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_SHORT,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_LONG,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_NOW,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_NEXT,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_PART,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_HOST,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_EDITIORIAL_STAFF,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_FREUENCY,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_HOMEPAGE,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_SUBCHANNEL,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_PHONE_HOTLINE,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_PHONE_STUDIO,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_PHONE_OTHER,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_SMS_STUDIO,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_SMS_OTHER,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_EMAIL_HOTLINE,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_EMAIL_STUDIO,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_EMAIL_OTHER,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_MMS_OTHER,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_CHAT,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_CHITEM_CENTRE,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_VOTE_QUESTION,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_VOTE_CENTRE,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_PLACE,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_APPOINTMENT,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_IDENTIFIER,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_PURCHASE,METADATA_TYPE_TEXT);
        METADATA_KEYS_TYPE.put(METADATA_KEY_ITEM_GET_DATA,METADATA_TYPE_TEXT);
    }

    //TODO radio_metadata.hはRadioの管轄外のファイルであり、現在同期がとれていない状態となっています。
    // radio_metadata.hと独自FWのため同期を取らない
    // keep in sync with: system/media/radio/include/system/radio_metadata.h
    /** ネイティブキー：無効 */
    public static final int NATIVE_KEY_INVALID                              = -1;
    /** ネイティブキー：RDS番組識別コード */
    public static final int NATIVE_KEY_RDS_PI                               = 0;
    /** ネイティブキー：RDS放送局名称 */
    public static final int NATIVE_KEY_RDS_PS                               = 1;
    /** ネイティブキー：RDSジャンルコード */
    public static final int NATIVE_KEY_RDS_PTY                              = 2;
    /** ネイティブキー：RBDSジャンルコード */
    public static final int NATIVE_KEY_RBDS_PTY                             = 3;
    /** ネイティブキー：RDS文字情報 */
    public static final int NATIVE_KEY_RDS_RT                               = 4;
    /** ネイティブキー：タイトル名称 */
    public static final int NATIVE_KEY_TITLE                                = 5;
    /** ネイティブキー：アーティスト名称 */
    public static final int NATIVE_KEY_ARTIST                               = 6;
    /** ネイティブキー：アルバム名称 */
    public static final int NATIVE_KEY_ALBUM                                = 7;
    /** ネイティブキー：ジャンル名称 */
    public static final int NATIVE_KEY_GENRE                                = 8;
    /** ネイティブキー：Station icon */
    public static final int NATIVE_KEY_ICON                                 = 9;
    /** ネイティブキー：Album art */
    public static final int NATIVE_KEY_ART                                  = 10;
    /** ネイティブキー：Clock */
    public static final int NATIVE_KEY_CLOCK                                = 11;
    public static final int NATIVE_KEY_STATION_NAME                         = 12;
    public static final int NATIVE_KEY_DAB_ENSEMBLE_LABEL_NAME              = 13;
    public static final int NATIVE_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT        = 14;
    public static final int NATIVE_KEY_DAB_SERVICE_LABEL_NAME               = 15;
    public static final int NATIVE_KEY_DAB_SERVICE_LABEL_NAME_SHORT         = 16;
    public static final int NATIVE_KEY_DAB_COMPONENT_LABEL_NAME             = 17;
    public static final int NATIVE_KEY_DAB_COMPONENT_LABEL_NAME_SHORT       = 18;
    public static final int NATIVE_KEY_DAB_PTY                              = 19;
    public static final int NATIVE_KEY_ITEM_TRACKNUMBER                     = 20;
    public static final int NATIVE_KEY_ITEM_COMPOSITION                     = 21;
    public static final int NATIVE_KEY_ITEM_MOVEMENT                        = 22;
    public static final int NATIVE_KEY_ITEM_CONDUCTOR                       = 23;
    public static final int NATIVE_KEY_ITEM_COMPOSER                        = 24;
    public static final int NATIVE_KEY_ITEM_BAND                            = 25;
    public static final int NATIVE_KEY_ITEM_COMMENT                         = 26;
    public static final int NATIVE_KEY_ITEM_GENRE                           = 27;
    public static final int NATIVE_KEY_ITEM_NEWS                            = 28;
    public static final int NATIVE_KEY_ITEM_NEWS_LOCAL                      = 29;
    public static final int NATIVE_KEY_ITEM_STOCKMARKET                     = 30;
    public static final int NATIVE_KEY_ITEM_SPORT                           = 31;
    public static final int NATIVE_KEY_ITEM_LOTTERY                         = 32;
    public static final int NATIVE_KEY_ITEM_HOROSCOPE                       = 33;
    public static final int NATIVE_KEY_ITEM_DAILY_DIVERSION                 = 34;
    public static final int NATIVE_KEY_ITEM_HEALTH                          = 35;
    public static final int NATIVE_KEY_ITEM_EVENT                           = 36;
    public static final int NATIVE_KEY_ITEM_SCENE                           = 37;
    public static final int NATIVE_KEY_ITEM_CINEMA                          = 38;
    public static final int NATIVE_KEY_ITEM_TV                              = 39;
    public static final int NATIVE_KEY_ITEM_DATE_TIME                       = 40;
    public static final int NATIVE_KEY_ITEM_WEATHER                         = 41;
    public static final int NATIVE_KEY_ITEM_TRAFFIC                         = 42;
    public static final int NATIVE_KEY_ITEM_ALARM                           = 43;
    public static final int NATIVE_KEY_ITEM_ADVERTISEMENT                   = 44;
    public static final int NATIVE_KEY_ITEM_URL                             = 45;
    public static final int NATIVE_KEY_ITEM_OTHER                           = 46;
    public static final int NATIVE_KEY_ITEM_SHORT                           = 47;
    public static final int NATIVE_KEY_ITEM_LONG                            = 48;
    public static final int NATIVE_KEY_ITEM_NOW                             = 49;
    public static final int NATIVE_KEY_ITEM_NEXT                            = 50;
    public static final int NATIVE_KEY_ITEM_PART                            = 51;
    public static final int NATIVE_KEY_ITEM_HOST                            = 52;
    public static final int NATIVE_KEY_ITEM_EDITIORIAL_STAFF                = 53;
    public static final int NATIVE_KEY_ITEM_FREUENCY                        = 54;
    public static final int NATIVE_KEY_ITEM_HOMEPAGE                        = 55;
    public static final int NATIVE_KEY_ITEM_SUBCHANNEL                      = 56;
    public static final int NATIVE_KEY_ITEM_PHONE_HOTLINE                   = 57;
    public static final int NATIVE_KEY_ITEM_PHONE_STUDIO                    = 58;
    public static final int NATIVE_KEY_ITEM_PHONE_OTHER                     = 59;
    public static final int NATIVE_KEY_ITEM_SMS_STUDIO                      = 60;
    public static final int NATIVE_KEY_ITEM_SMS_OTHER                       = 61;
    public static final int NATIVE_KEY_ITEM_EMAIL_HOTLINE                   = 62;
    public static final int NATIVE_KEY_ITEM_EMAIL_STUDIO                    = 63;
    public static final int NATIVE_KEY_ITEM_EMAIL_OTHER                     = 64;
    public static final int NATIVE_KEY_ITEM_MMS_OTHER                       = 65;
    public static final int NATIVE_KEY_ITEM_CHAT                            = 66;
    public static final int NATIVE_KEY_ITEM_CHITEM_CENTRE                   = 67;
    public static final int NATIVE_KEY_ITEM_VOTE_QUESTION                   = 68;
    public static final int NATIVE_KEY_ITEM_VOTE_CENTRE                     = 69;
    public static final int NATIVE_KEY_ITEM_PLACE                           = 70;
    public static final int NATIVE_KEY_ITEM_APPOINTMENT                     = 71;
    public static final int NATIVE_KEY_ITEM_IDENTIFIER                      = 72;
    public static final int NATIVE_KEY_ITEM_PURCHASE                        = 73;
    public static final int NATIVE_KEY_ITEM_GET_DATA                        = 74;
    @IntDef(prefix = { "NATIVE_KEY_" }, value = {
        NATIVE_KEY_INVALID,
        NATIVE_KEY_RDS_PI,
        NATIVE_KEY_RDS_PS,
        NATIVE_KEY_RDS_PTY,
        NATIVE_KEY_RBDS_PTY,
        NATIVE_KEY_RDS_RT,
        NATIVE_KEY_TITLE,
        NATIVE_KEY_ARTIST,
        NATIVE_KEY_ALBUM,
        NATIVE_KEY_GENRE,
        NATIVE_KEY_ICON,
        NATIVE_KEY_ART,
        NATIVE_KEY_CLOCK,
        NATIVE_KEY_STATION_NAME,
        NATIVE_KEY_DAB_ENSEMBLE_LABEL_NAME,
        NATIVE_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT,
        NATIVE_KEY_DAB_SERVICE_LABEL_NAME,
        NATIVE_KEY_DAB_SERVICE_LABEL_NAME_SHORT,
        NATIVE_KEY_DAB_COMPONENT_LABEL_NAME,
        NATIVE_KEY_DAB_COMPONENT_LABEL_NAME_SHORT,
        NATIVE_KEY_DAB_PTY,
        NATIVE_KEY_ITEM_TRACKNUMBER,
        NATIVE_KEY_ITEM_COMPOSITION,
        NATIVE_KEY_ITEM_MOVEMENT,
        NATIVE_KEY_ITEM_CONDUCTOR,
        NATIVE_KEY_ITEM_COMPOSER,
        NATIVE_KEY_ITEM_BAND,
        NATIVE_KEY_ITEM_COMMENT,
        NATIVE_KEY_ITEM_GENRE,
        NATIVE_KEY_ITEM_NEWS,
        NATIVE_KEY_ITEM_NEWS_LOCAL,
        NATIVE_KEY_ITEM_STOCKMARKET,
        NATIVE_KEY_ITEM_SPORT,
        NATIVE_KEY_ITEM_LOTTERY,
        NATIVE_KEY_ITEM_HOROSCOPE,
        NATIVE_KEY_ITEM_DAILY_DIVERSION,
        NATIVE_KEY_ITEM_HEALTH,
        NATIVE_KEY_ITEM_EVENT,
        NATIVE_KEY_ITEM_SCENE,
        NATIVE_KEY_ITEM_CINEMA,
        NATIVE_KEY_ITEM_TV,
        NATIVE_KEY_ITEM_DATE_TIME,
        NATIVE_KEY_ITEM_WEATHER,
        NATIVE_KEY_ITEM_TRAFFIC,
        NATIVE_KEY_ITEM_ALARM,
        NATIVE_KEY_ITEM_ADVERTISEMENT,
        NATIVE_KEY_ITEM_URL,
        NATIVE_KEY_ITEM_OTHER,
        NATIVE_KEY_ITEM_SHORT,
        NATIVE_KEY_ITEM_LONG,
        NATIVE_KEY_ITEM_NOW,
        NATIVE_KEY_ITEM_NEXT,
        NATIVE_KEY_ITEM_PART,
        NATIVE_KEY_ITEM_HOST,
        NATIVE_KEY_ITEM_EDITIORIAL_STAFF,
        NATIVE_KEY_ITEM_FREUENCY,
        NATIVE_KEY_ITEM_HOMEPAGE,
        NATIVE_KEY_ITEM_SUBCHANNEL,
        NATIVE_KEY_ITEM_PHONE_HOTLINE,
        NATIVE_KEY_ITEM_PHONE_STUDIO,
        NATIVE_KEY_ITEM_PHONE_OTHER,
        NATIVE_KEY_ITEM_SMS_STUDIO,
        NATIVE_KEY_ITEM_SMS_OTHER,
        NATIVE_KEY_ITEM_EMAIL_HOTLINE,
        NATIVE_KEY_ITEM_EMAIL_STUDIO,
        NATIVE_KEY_ITEM_EMAIL_OTHER,
        NATIVE_KEY_ITEM_MMS_OTHER,
        NATIVE_KEY_ITEM_CHAT,
        NATIVE_KEY_ITEM_CHITEM_CENTRE,
        NATIVE_KEY_ITEM_VOTE_QUESTION,
        NATIVE_KEY_ITEM_VOTE_CENTRE,
        NATIVE_KEY_ITEM_PLACE,
        NATIVE_KEY_ITEM_APPOINTMENT,
        NATIVE_KEY_ITEM_IDENTIFIER,
        NATIVE_KEY_ITEM_PURCHASE,
        NATIVE_KEY_ITEM_GET_DATA,
    })
    @IntRange(from = NATIVE_KEY_INVALID, to = NATIVE_KEY_ITEM_GET_DATA)
    public @interface NativeKey {}

    /**
     * ネイティブキーマップ
     */
    private static final SparseArray<String> NATIVE_KEY_MAPPING;

    /**
     * ネイティブキーマップ設定
     * <p>
     * <Integer, String>のマップを作成し、メンバ変数：{@link #NATIVE_KEY_MAPPING}に設定する
     * メンバ変数：{@link #NATIVE_KEY_MAPPING}にネイティブキーとメタデータキー文字列のセットを登録する
     */
    static {
        NATIVE_KEY_MAPPING = new SparseArray<String>();
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_RDS_PI ,METADATA_KEY_RDS_PI);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_RDS_PS ,METADATA_KEY_RDS_PS);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_RDS_PTY ,METADATA_KEY_RDS_PTY);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_RBDS_PTY ,METADATA_KEY_RBDS_PTY);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_RDS_RT ,METADATA_KEY_RDS_RT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_TITLE ,METADATA_KEY_TITLE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ARTIST ,METADATA_KEY_ARTIST);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ALBUM ,METADATA_KEY_ALBUM);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_GENRE ,METADATA_KEY_GENRE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ICON ,METADATA_KEY_ICON);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ART ,METADATA_KEY_ART);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_CLOCK ,METADATA_KEY_CLOCK);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_STATION_NAME ,METADATA_KEY_STATION_NAME);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_DAB_ENSEMBLE_LABEL_NAME ,METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT ,METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_DAB_SERVICE_LABEL_NAME ,METADATA_KEY_DAB_SERVICE_LABEL_NAME);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_DAB_SERVICE_LABEL_NAME_SHORT ,METADATA_KEY_DAB_SERVICE_LABEL_NAME_SHORT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_DAB_COMPONENT_LABEL_NAME ,METADATA_KEY_DAB_COMPONENT_LABEL_NAME);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_DAB_COMPONENT_LABEL_NAME_SHORT ,METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_DAB_PTY ,METADATA_KEY_DAB_PTY);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_TRACKNUMBER ,METADATA_KEY_ITEM_TRACKNUMBER);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_COMPOSITION ,METADATA_KEY_ITEM_COMPOSITION);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_MOVEMENT ,METADATA_KEY_ITEM_MOVEMENT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_CONDUCTOR ,METADATA_KEY_ITEM_CONDUCTOR);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_COMPOSER ,METADATA_KEY_ITEM_COMPOSER);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_BAND ,METADATA_KEY_ITEM_BAND);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_COMMENT ,METADATA_KEY_ITEM_COMMENT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_GENRE ,METADATA_KEY_ITEM_GENRE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_NEWS ,METADATA_KEY_ITEM_NEWS);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_NEWS_LOCAL ,METADATA_KEY_ITEM_NEWS_LOCAL);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_STOCKMARKET ,METADATA_KEY_ITEM_STOCKMARKET);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_SPORT ,METADATA_KEY_ITEM_SPORT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_LOTTERY ,METADATA_KEY_ITEM_LOTTERY);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_HOROSCOPE ,METADATA_KEY_ITEM_HOROSCOPE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_DAILY_DIVERSION ,METADATA_KEY_ITEM_DAILY_DIVERSION);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_HEALTH ,METADATA_KEY_ITEM_HEALTH);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_EVENT ,METADATA_KEY_ITEM_EVENT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_SCENE ,METADATA_KEY_ITEM_SCENE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_CINEMA ,METADATA_KEY_ITEM_CINEMA);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_TV ,METADATA_KEY_ITEM_TV);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_DATE_TIME ,METADATA_KEY_ITEM_DATE_TIME);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_WEATHER ,METADATA_KEY_ITEM_WEATHER);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_TRAFFIC ,METADATA_KEY_ITEM_TRAFFIC);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_ALARM ,METADATA_KEY_ITEM_ALARM);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_ADVERTISEMENT ,METADATA_KEY_ITEM_ADVERTISEMENT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_URL ,METADATA_KEY_ITEM_URL);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_OTHER ,METADATA_KEY_ITEM_OTHER);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_SHORT ,METADATA_KEY_ITEM_SHORT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_LONG ,METADATA_KEY_ITEM_LONG);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_NOW ,METADATA_KEY_ITEM_NOW);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_NEXT ,METADATA_KEY_ITEM_NEXT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_PART ,METADATA_KEY_ITEM_PART);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_HOST ,METADATA_KEY_ITEM_HOST);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_EDITIORIAL_STAFF ,METADATA_KEY_ITEM_EDITIORIAL_STAFF);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_FREUENCY ,METADATA_KEY_ITEM_FREUENCY);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_HOMEPAGE ,METADATA_KEY_ITEM_HOMEPAGE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_SUBCHANNEL ,METADATA_KEY_ITEM_SUBCHANNEL);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_PHONE_HOTLINE ,METADATA_KEY_ITEM_PHONE_HOTLINE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_PHONE_STUDIO ,METADATA_KEY_ITEM_PHONE_STUDIO);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_PHONE_OTHER ,METADATA_KEY_ITEM_PHONE_OTHER);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_SMS_STUDIO ,METADATA_KEY_ITEM_SMS_STUDIO);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_SMS_OTHER ,METADATA_KEY_ITEM_SMS_OTHER);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_EMAIL_HOTLINE ,METADATA_KEY_ITEM_EMAIL_HOTLINE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_EMAIL_STUDIO ,METADATA_KEY_ITEM_EMAIL_STUDIO);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_EMAIL_OTHER ,METADATA_KEY_ITEM_EMAIL_OTHER);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_MMS_OTHER ,METADATA_KEY_ITEM_MMS_OTHER);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_CHAT ,METADATA_KEY_ITEM_CHAT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_CHITEM_CENTRE ,METADATA_KEY_ITEM_CHITEM_CENTRE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_VOTE_QUESTION ,METADATA_KEY_ITEM_VOTE_QUESTION);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_VOTE_CENTRE ,METADATA_KEY_ITEM_VOTE_CENTRE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_PLACE ,METADATA_KEY_ITEM_PLACE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_APPOINTMENT ,METADATA_KEY_ITEM_APPOINTMENT);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_IDENTIFIER ,METADATA_KEY_ITEM_IDENTIFIER);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_PURCHASE ,METADATA_KEY_ITEM_PURCHASE);
        NATIVE_KEY_MAPPING.put(NATIVE_KEY_ITEM_GET_DATA ,METADATA_KEY_ITEM_GET_DATA);
    }

    /**
     * バンドル
     */
    private final Bundle mBundle;

    /**
     * コンストラクタ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-RadioMetadata-V01#
     * <p>
     * Bundleを生成し、メンバ変数：mBundle に設定する
     * @throws none
     */
    RadioMetadata() {
        mBundle = new Bundle();
    }

    /**
     * コンストラクタ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-RadioMetadata-2-V01#
     * <p>
     * 引数：bundle を用いBundleを生成し、メンバ変数：mBundle に設定する
     * @param bundle    [in] バンドル
     * @throws none
     */
    private RadioMetadata(Bundle bundle) {
        mBundle = new Bundle(bundle);
    }

    /**
     * Parcelを入力とするコンストラクタ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-RadioMetadata-3-V01#
     * <p>
     * Parcel保存データよりメンバ変数の値を復元する
     * @param in Parcel保存データ
     */
    private RadioMetadata(Parcel in) {
        mBundle = in.readBundle();
    }

    /**
     * Metadata内文字列チェック
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-containsKey-V01#
     * <p>
     * 引数：key を用いmBundle.containsKey()を呼び出す<BR>
     * Returns {@code true} if the given key is contained in the meta data
     * @return 文字列キーのチェック結果<BR>{@code true} if the key exists in this meta data, {@code false} otherwise
     * @param key   [in] 文字列キー<BR>a String key
     * @throws none
     */
    public boolean containsKey(String key) {
        return mBundle.containsKey(key);
    }

    /**
     * Metadata内文字列取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-getString-V01#
     * <p>
     * 引数：key を用いmBundle.getString()を呼び出す<BR>
     * Returns the text value associated with the given key as a String, or null<BR>
     * if the key is not found in the meta data.
     * @return 取得した文字列 (文字列キーが見つからなかった場合はnull)<BR>a String value, or null
     * @param key   [in] 文字列キー<BR>The key the value is stored under
     * @throws none
     */
    public String getString(String key) {
        return mBundle.getString(key);
    }

    /**
     * Metadata内整数値設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-putInt-V01#
     * <p>
     * 引数：key の種別が整数値、またはBitmapでない場合、IllegalArgumentExceptionを送出する
     * 引数：key, value を用いmBundle.putInt()を呼び出す
     * @param bundle    [in] バンドル
     * @param key       [in] 文字列キー
     * @param value     [in] 整数値
     * @throws IllegalArgumentException 引数：key の種別が整数値、またはBitmapでない場合
     */
    private static void putInt(Bundle bundle, String key, int value) {
        int type = METADATA_KEYS_TYPE.getOrDefault(key, METADATA_TYPE_INVALID);
        if (type != METADATA_TYPE_INT && type != METADATA_TYPE_BITMAP) {
            throw new IllegalArgumentException("The " + key + " key cannot be used to put an int");
        }
        bundle.putInt(key, value);
    }

    /**
     * Metadata内整数値取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-getInt-V01#
     * <p>
     * 引数：key を用いmBundle.getInt()を呼び出す<BR>
     * Returns the value associated with the given key, or 0 if the key is not found in the meta data.
     * @return 取得した値 (見つからなかった場合は0)<BR>an int value
     * @param key   [in] 文字列キー<BR>The key the value is stored under
     * @throws none
     */
    public int getInt(String key) {
        return mBundle.getInt(key, 0);
    }

    /**
     * Metadata内BitmapのID取得<BR>
     * Retrieves an identifier for a bitmap.
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-getBitmapId-V01#
     * <p>
     * 引数：key が{@link #METADATA_KEY_ICON}、{@link #METADATA_KEY_ART}、でない場合、0を返却する<BR>
     * 引数：key を用いgetInt()を呼び出す<BR>
     * The format of an identifier is opaque to the application,<BR>
     * with a special case of value 0 being invalid.<BR>
     * An identifier for a given image-Tuner pair is unique, so an application
     * may cache images and determine if there is a necessity to fetch them
     * again - if identifier changes, it means the image has changed.<BR>
     * <BR>
     * Only bitmap keys may be used with this method:<BR>
     * <ul>
     * <li>{@link #METADATA_KEY_ICON}</li>
     * <li>{@link #METADATA_KEY_ART}</li>
     * </ul>
     * @return 取得したBitmapのID (keyが{@link #METADATA_KEY_ICON}、{@link #METADATA_KEY_ART}、でない場合は0)<BR>
     * bitmap identifier or 0 if it's missing.
     * @param key   [in] 文字列キー<BR>The key the value is stored under.
     * @throws none
     * <p>
     * This API is not thoroughly elaborated yet
     */
    public int getBitmapId(@NonNull String key) {
        if (!METADATA_KEY_ICON.equals(key) && !METADATA_KEY_ART.equals(key)) {
            return 0;
        }

        return getInt(key);
    }

    /**
     * オブジェクトの種類返却
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-describeContents-V01#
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
     * Parcelデータ書き込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-writeToParcel-V01#
     * <p>
     * メンバ変数の値をParcelデータとして書き込む
     * @param dest      [in] Parcel保存データ
     * @param flags     [in] Parcel保存データの書き込み方法を指定する0または PARCELABLE_WRITE_RETURN_VALUEのフラグ
     * @throws none
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeBundle(mBundle);
    }

    /**
     * Metadataフィールド数取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-size-V01#
     * <p>
     * mBundle.size()を呼び出す<BR>
     * Returns the number of fields in this meta data.
     * @return Metadataフィールド数<BR>the number of fields in the meta data.
     * @throws none
     */
    public int size() {
        return mBundle.size();
    }

    /**
     * Metadata内キーセット取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-keySet-V01#
     * <p>
     * mBundle.keySet()を呼び出す<BR>
     * Returns a Set containing the Strings used as keys in this meta data.<BR>
     * @return 文字列キーセット<BR>a Set of String keys
     * @throws none
     */
    public Set<String> keySet() {
        return mBundle.keySet();
    }

    /**
     * ネイティブキーから文字列キー取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-getKeyFromNativeKey-V01#
     * <p>
     * 引数：nativeKey から{@link #NATIVE_KEY_MAPPING}に設定されている文字列キーを取得する<BR>
     * Helper for getting the String key used by {@link RadioMetadata} from the
     * corrsponding native integer key.
     * @return 文字列キー (マッピングされていないネイティブ整数キーが指定された場合はnull)<BR>the key used by this class or null if no mapping exists
     * @param nativeKey [in] ネイティブ整数キー<BR>The key used by the editor
     * @throws none
     * <p>
     * for framework use only
     */
    public static String getKeyFromNativeKey(int nativeKey) {
        return NATIVE_KEY_MAPPING.get(nativeKey, null);
    }

    /**
     * Parcelable.Creatorインターフェースの実装<BR>
     * Implementation of Parcelable.Creator Interface
     */
    public static final Parcelable.Creator<RadioMetadata> CREATOR = new Parcelable.Creator<RadioMetadata>() {

        /**
         * createFromParcel
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioMetadata-Creator-createFromParcel-V01#
         * @param in    [in] Parcel
         * @return Instance
         */
        @Override
        public RadioMetadata createFromParcel(Parcel in) {
            return new RadioMetadata(in);
        }

        /**
         * newArray
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioMetadata-Creator-newArray-V01#
         * @param size  [in] size
         * @return Instance
         */
        @Override
        public RadioMetadata[] newArray(int size) {
            return new RadioMetadata[size];
        }
    };

    /**
     * Builderクラス
     * <p>
     * {@link RadioMetadata}オブジェクトの構築に使用
     * Use to build RadioMetadata objects.
     */
    public static final class Builder {
        /**
         * バンドル
         */
        private final Bundle mBundle;

        /**
         * コンストラクタ
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioMetadata-Builder-Builder-V01#
         * <p>
         * 空のBuilderを生成し、メンバ変数：mBundle に設定する
         * Create an empty Builder. Any field that should be included in the
         * {@link RadioMetadata} must be added.
         * @throws none
         */
        public Builder() {
            mBundle = new Bundle();
        }

        /**
         * コンストラクタ
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioMetadata-Builder-Builder-2-V01#
         * <p>
         * {@link RadioMetadata}インスタンスでBuilderを作成し、メンバ変数：mBundle に設定する
         * Create a Builder using a {@link RadioMetadata} instance to set the initial values.<BR>
         * All fields in the source meta data will be included in the new meta data.<BR>
         * Fields can be overwritten by adding the same key.<BR>
         * @param source RadioMetadataインスタンス
         * @throws none
         */
        public Builder(RadioMetadata source) {
            mBundle = new Bundle(source.mBundle);
        }

        /**
         * Metadataへ文字列値設定
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioMetadata-Builder-putString-V01#
         * <p>
         * 引数：key がMETADATA_TYPE_TEXT以外の場合、IllegalArgumentExceptionを送出する
         * 引数：key, value を用いmBundle.putString()を呼び出す
         * @return Builderインスタンス<BR>the same Builder instance
         * @param key 文字列キー<BR>The key for referencing this value
         * @param value 文字列値<BR>The String value to store
         * @throws IllegalArgumentException 許容外の文字列キーを指定された場合
         */
        public Builder putString(String key, String value) {
            if (!METADATA_KEYS_TYPE.containsKey(key) ||
                    METADATA_KEYS_TYPE.get(key) == null ||
                        METADATA_KEYS_TYPE.get(key) != METADATA_TYPE_TEXT) {
                throw new IllegalArgumentException("The " + key
                        + " key cannot be used to put a String");
            }
            mBundle.putString(key, value);
            return this;
        }

        /**
         * Metadataへ整数値設定
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioMetadata-Builder-putInt-V01#
         * <p>
         * メンバ変数：mBundle、引数：key, value を用いRadioMetadata.putInt()を呼び出す<BR>
         * 引数：keyにはMETADATA_TYPE_INTの指定が可能(またはその識別子によって表される任意のBitmap)
         * @return Builderインスタンス<BR>the same Builder instance
         * @param key       [in] 文字列キー<BR>The key for referencing this value
         * @param value     [in] 整数値<BR>The int value to store
         * @throws none
         */
        public Builder putInt(String key, int value) {
            RadioMetadata.putInt(mBundle, key, value);
            return this;
        }

        /**
         * {@link RadioMetadata}インスタンス生成
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioMetadata-Builder-build-V01#
         * <p>
         * メンバ変数：mBundle を用い{@link RadioMetadata}を生成する<BR>
         * Creates a {@link RadioMetadata} instance with the specified fields.
         * @return {@link RadioMetadata}インスタンス<BR>a new {@link RadioMetadata} object
         * @throws none
         */
        public RadioMetadata build() {
            return new RadioMetadata(mBundle);
        }
    }

    /**
     * Metadata内整数値設定(ネイティブ整数キー)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-putIntFromNative-V01#
     * <p>
     * 引数：nativeKey を文字列キーに変換する<BR>
     * メンバ変数：mBundle、文字列キー、引数：value を用いputInt()を呼び出し、0を返却する<BR>
     * IllegalArgumentExceptionが発生した場合はcatchしログ出力を行い、-1を返却する
     * @return 0:成功/-1:失敗
     * @param nativeKey     [in] ネイティブ整数キー
     * @param value         [in] 整数値
     * @throws none
     */
    int putIntFromNative(int nativeKey, int value) {
        String key = getKeyFromNativeKey(nativeKey);
        try {
            putInt(mBundle, key, value);
            return 0;
        } catch (IllegalArgumentException ex) {
            return -1;
        }
    }

    /**
     * Metadataへ文字列値設定(ネイティブ整数キー)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioMetadata-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioMetadata-putStringFromNative-V01#
     * <p>
     * 引数：nativeKey を文字列キーに変換する<BR>
     * 文字列キーがMETADATA_TYPE_TEXT以外の場合、-1を返却する<BR>
     * 文字列キー, valueを用いmBundle.putString()を呼び出し、0を返却する
     * @return 0:成功/-1:失敗
     * @param nativeKey     [in] ネイティブ整数キー
     * @param value         [in] 文字列値
     * @throws none
     */
    int putStringFromNative(int nativeKey, String value) {
        String key = getKeyFromNativeKey(nativeKey);
        if (!METADATA_KEYS_TYPE.containsKey(key) ||
                METADATA_KEYS_TYPE.get(key) == null ||
                    METADATA_KEYS_TYPE.get(key) != METADATA_TYPE_TEXT) {
            return -1;
        }
        mBundle.putString(key, value);
        return 0;
    }
}
