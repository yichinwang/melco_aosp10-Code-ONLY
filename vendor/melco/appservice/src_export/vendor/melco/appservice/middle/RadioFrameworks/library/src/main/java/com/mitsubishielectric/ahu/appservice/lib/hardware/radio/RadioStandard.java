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
import android.util.ArrayMap;

/**
 * Radioの放送規格に関する定義を管理するクラス<BR>
 * Class to manage the definition related to Radio broadcasting standard
 * <p>
 * Radioの各規格書に定義されている値などを管理するためのクラス<BR>
 * Class to manage values etc. defined in the Radio broadcasting standard,
 */
public final class RadioStandard {

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-RadioStandard-V01#
     */
    private RadioStandard() {
    }

    /*
     * 無効値<BR> Invalid value
     */
    public static final int BAND_INVALID = -1;
    /**
     * AM ラジオ Band (LW/MW/SW).<BR>
     * AM radio band (LW/MW/SW).
     */
    public static final int BAND_AM = 0;
    /**
     * FM ラジオ Band.<BR>
     * FM radio band.
     */
    public static final int BAND_FM = 1;
    /**
     * FM HD ラジオ or DRM Band.<BR>
     * FM HD radio or DRM band.
     */
    public static final int BAND_FM_HD = 2;
    /**
     * AM HD ラジオ or DRM Band.<BR>
     * AM HD radio or DRM band.
     */
    public static final int BAND_AM_HD = 3;

    /** Vender Start */
    public static final int BAND_VENDOR_START  = 1000;
    /** Band Off */
    public static final int BAND_OFF           = BAND_VENDOR_START + 1;
    /** Traffic Infomation */
    public static final int BAND_TI            = BAND_VENDOR_START + 2;
    /** DAB */
    public static final int BAND_DAB           = BAND_VENDOR_START + 3;
    /**
     * Digital Radio Mondiale
     */
    @Deprecated
    public static final int BAND_DRMO          = BAND_VENDOR_START + 4;
    /**
     * SiriusXM
     */
    @Deprecated
    public static final int BAND_SXM           = BAND_VENDOR_START + 5;
    /** Vender End */
    public static final int BAND_VENDOR_END    = 1999;
    /** Band Application Start */
    public static final int BAND_APPLICATION_START    = BAND_VENDOR_START;
    /** Band Application End */
    public static final int BAND_APPLICATION_END    = BAND_VENDOR_START;

    @IntDef(prefix = { "BAND_" }, value = {
        BAND_INVALID,
        BAND_AM,
        BAND_FM,
        BAND_AM_HD,
        BAND_FM_HD,
        BAND_OFF,
        BAND_TI,
        BAND_DAB,
        BAND_DRMO,
        BAND_SXM,
        BAND_APPLICATION_START,
        BAND_APPLICATION_END,
    })
    public @interface Band {}

    /**
     * SubChannnel OFF
     * <p>
     * HD-Radio以外サブチャンネルは存在しないためHD-Radio以外の規格で指定する。<BR>
     * Only HD-Radio has subchannel, specify with the Standard except for HD-Radio.
     */
    public static final int HDRADIO_SUBCHANNEL_OFF     = 0;
    /** MPS */
    public static final int HDRADIO_SUBCHANNEL_MPS     = 0;
    /** SPS 1 */
    public static final int HDRADIO_SUBCHANNEL_SPS1    = 1;
    /** SPS 2 */
    public static final int HDRADIO_SUBCHANNEL_SPS2    = 2;
    /** SPS 3 */
    public static final int HDRADIO_SUBCHANNEL_SPS3    = 3;
    /** SPS 4 */
    public static final int HDRADIO_SUBCHANNEL_SPS4    = 4;
    /** SPS 5 */
    public static final int HDRADIO_SUBCHANNEL_SPS5    = 5;
    /** SPS 6 */
    public static final int HDRADIO_SUBCHANNEL_SPS6    = 6;
    /** SPS 7 */
    public static final int HDRADIO_SUBCHANNEL_SPS7    = 7;
    @IntDef(prefix = { "HDRADIO_SUBCHANNEL_" }, value = {
        HDRADIO_SUBCHANNEL_OFF,
        HDRADIO_SUBCHANNEL_MPS,
        HDRADIO_SUBCHANNEL_SPS1,
        HDRADIO_SUBCHANNEL_SPS2,
        HDRADIO_SUBCHANNEL_SPS3,
        HDRADIO_SUBCHANNEL_SPS4,
        HDRADIO_SUBCHANNEL_SPS5,
        HDRADIO_SUBCHANNEL_SPS6,
        HDRADIO_SUBCHANNEL_SPS7,
    })
    @IntRange(from = HDRADIO_SUBCHANNEL_MPS, to = HDRADIO_SUBCHANNEL_SPS7)
    public @interface HdRadioSubChannel {}
    /** HdRadioSubChannel Min */
    private static final int HDRADIO_SUBCHANNEL_MIN    = HDRADIO_SUBCHANNEL_MPS;
    /** HdRadioSubChannel Max */
    private static final int HDRADIO_SUBCHANNEL_MAX    = HDRADIO_SUBCHANNEL_SPS7;

    /** Non RDS */
    public static final int RDS_TYPE_NONE  = 0;
    /** RDS */
    public static final int RDS_TYPE_RDS   = 1;
    /** RBDS */
    public static final int RDS_TYPE_RBDS  = 2;
    @IntDef(prefix = { "RDS_TYPE_" }, value = {
        RDS_TYPE_NONE,
        RDS_TYPE_RDS,
        RDS_TYPE_RBDS,
    })
    public @interface RdsType {}
    /** RDS Min */
    private static final int RDS_TYPE_MIN    = RDS_TYPE_NONE;
    /** RDS Max */
    private static final int RDS_TYPE_MAX    = RDS_TYPE_RBDS;

    /** Primary Component without Secondary Component */
    public static final int DAB_SCIDS_TYPE_PRIMARY              = 0;
    /** Secondary Component 1 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_1          = 1;
    /** Secondary Component 2 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_2          = 2;
    /** Secondary Component 3 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_3          = 3;
    /** Secondary Component 4 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_4          = 4;
    /** Secondary Component 5 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_5          = 5;
    /** Secondary Component 6 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_6          = 6;
    /** Secondary Component 7 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_7          = 7;
    /** Secondary Component 8 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_8          = 8;
    /** Secondary Component 9 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_9          = 9;
    /** Secondary Component 10 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_10         = 10;
    /** Secondary Component 11 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_11         = 11;
    /** Secondary Component 12 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_12         = 12;
    /** Secondary Component 13 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_13         = 13;
    /** Secondary Component 14 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_14         = 14;
    /** Secondary Component 15 */
    public static final int DAB_SCIDS_TYPE_SECONDARY_15         = 15;
    /** Primary Component with Secondary Component */
    public static final int DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY = -1;
    @IntDef(prefix = { "DAB_SCIDS_TYPE_" }, value = {
        DAB_SCIDS_TYPE_PRIMARY,
        DAB_SCIDS_TYPE_SECONDARY_1,
        DAB_SCIDS_TYPE_SECONDARY_2,
        DAB_SCIDS_TYPE_SECONDARY_3,
        DAB_SCIDS_TYPE_SECONDARY_4,
        DAB_SCIDS_TYPE_SECONDARY_5,
        DAB_SCIDS_TYPE_SECONDARY_6,
        DAB_SCIDS_TYPE_SECONDARY_7,
        DAB_SCIDS_TYPE_SECONDARY_8,
        DAB_SCIDS_TYPE_SECONDARY_9,
        DAB_SCIDS_TYPE_SECONDARY_10,
        DAB_SCIDS_TYPE_SECONDARY_11,
        DAB_SCIDS_TYPE_SECONDARY_12,
        DAB_SCIDS_TYPE_SECONDARY_13,
        DAB_SCIDS_TYPE_SECONDARY_14,
        DAB_SCIDS_TYPE_SECONDARY_15,
        DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY,
    })
    public @interface DabSCIdSType {}

    public static final int RDS_PTY_NONE        = 0;
    public static final int RDS_PTY_NEWS        = 1;
    public static final int RDS_PTY_AFFAIRS     = 2;
    public static final int RDS_PTY_INFO        = 3;
    public static final int RDS_PTY_SPORT       = 4;
    public static final int RDS_PTY_EDUCATE     = 5;
    public static final int RDS_PTY_DRAMA       = 6;
    public static final int RDS_PTY_CULTURE     = 7;
    public static final int RDS_PTY_SCIENCE     = 8;
    public static final int RDS_PTY_VARIED      = 9;
    public static final int RDS_PTY_POP_M       = 10;
    public static final int RDS_PTY_ROCK_M      = 11;
    public static final int RDS_PTY_EASY_M      = 12;
    public static final int RDS_PTY_LIGHT_M     = 13;
    public static final int RDS_PTY_CLASSICS    = 14;
    public static final int RDS_PTY_OTHER_M     = 15;
    public static final int RDS_PTY_WEATHER     = 16;
    public static final int RDS_PTY_FINANCE     = 17;
    public static final int RDS_PTY_CHILDREN    = 18;
    public static final int RDS_PTY_SOCIAL      = 19;
    public static final int RDS_PTY_RELIGION    = 20;
    public static final int RDS_PTY_PHONE_IN    = 21;
    public static final int RDS_PTY_TRAVEL      = 22;
    public static final int RDS_PTY_LEISURE     = 23;
    public static final int RDS_PTY_JAZZ        = 24;
    public static final int RDS_PTY_COUNTRY     = 25;
    public static final int RDS_PTY_NATION_M    = 26;
    public static final int RDS_PTY_OLDIES      = 27;
    public static final int RDS_PTY_FOLK        = 28;
    public static final int RDS_PTY_DOCUMENT    = 29;
    public static final int RDS_PTY_TEST        = 30;
    public static final int RDS_PTY_ALARM       = 31;
    @IntDef(prefix = { "RDS_PTY_" }, value = {
        RDS_PTY_NONE,
        RDS_PTY_NEWS,
        RDS_PTY_AFFAIRS,
        RDS_PTY_INFO,
        RDS_PTY_SPORT,
        RDS_PTY_EDUCATE,
        RDS_PTY_DRAMA,
        RDS_PTY_CULTURE,
        RDS_PTY_SCIENCE,
        RDS_PTY_VARIED,
        RDS_PTY_POP_M,
        RDS_PTY_ROCK_M,
        RDS_PTY_EASY_M,
        RDS_PTY_LIGHT_M,
        RDS_PTY_CLASSICS,
        RDS_PTY_OTHER_M,
        RDS_PTY_WEATHER,
        RDS_PTY_FINANCE,
        RDS_PTY_CHILDREN,
        RDS_PTY_SOCIAL,
        RDS_PTY_RELIGION,
        RDS_PTY_PHONE_IN,
        RDS_PTY_TRAVEL,
        RDS_PTY_LEISURE,
        RDS_PTY_JAZZ,
        RDS_PTY_COUNTRY,
        RDS_PTY_NATION_M,
        RDS_PTY_OLDIES,
        RDS_PTY_FOLK,
        RDS_PTY_DOCUMENT,
        RDS_PTY_TEST,
        RDS_PTY_ALARM,
    })
    public @interface RdsPty {}
    /** Rds Pty Min */
    private static final int RDS_PTY_MIN    = 0;
    /** Rds Pty Max */
    private static final int RDS_PTY_MAX    = 31;

    public static final int RBDS_PTY_NONE           = 0;
    public static final int RBDS_PTY_NEWS           = 1;
    public static final int RBDS_PTY_INFORM         = 2;
    public static final int RBDS_PTY_SPORTS         = 3;
    public static final int RBDS_PTY_TALK           = 4;
    public static final int RBDS_PTY_ROCK           = 5;
    public static final int RBDS_PTY_CLS_ROCK       = 6;
    public static final int RBDS_PTY_ADLT_HIT       = 7;
    public static final int RBDS_PTY_SOFT_RCK       = 8;
    public static final int RBDS_PTY_TOP_40         = 9;
    public static final int RBDS_PTY_COUNTRY        = 10;
    public static final int RBDS_PTY_OLDIES         = 11;
    public static final int RBDS_PTY_SOFT           = 12;
    public static final int RBDS_PTY_NOSTALGA       = 13;
    public static final int RBDS_PTY_JAZZ           = 14;
    public static final int RBDS_PTY_CLASSICL       = 15;
    public static final int RBDS_PTY_R_AND_B        = 16;
    public static final int RBDS_PTY_SOFT_R_AND_B   = 17;
    public static final int RBDS_PTY_LANGUAGE       = 18;
    public static final int RBDS_PTY_REL_MUSC       = 19;
    public static final int RBDS_PTY_REL_TALK       = 20;
    public static final int RBDS_PTY_PERSNLTY       = 21;
    public static final int RBDS_PTY_PUBLIC         = 22;
    public static final int RBDS_PTY_COLLEGE        = 23;
    public static final int RBDS_PTY_HABL_ESP       = 24;
    public static final int RBDS_PTY_MUSC_ESP       = 25;
    public static final int RBDS_PTY_HIP_HOP        = 26;
    public static final int RBDS_PTY_UNASSIGNED_1   = 27;
    public static final int RBDS_PTY_UNASSIGNED_2   = 28;
    public static final int RBDS_PTY_WEATHER        = 29;
    public static final int RBDS_PTY_TEST           = 30;
    public static final int RBDS_PTY_ALERT          = 31;
    @IntDef(prefix = { "RBDS_PTY_" }, value = {
        RBDS_PTY_NONE,
        RBDS_PTY_NEWS,
        RBDS_PTY_INFORM,
        RBDS_PTY_SPORTS,
        RBDS_PTY_TALK,
        RBDS_PTY_ROCK,
        RBDS_PTY_CLS_ROCK,
        RBDS_PTY_ADLT_HIT,
        RBDS_PTY_SOFT_RCK,
        RBDS_PTY_TOP_40,
        RBDS_PTY_COUNTRY,
        RBDS_PTY_OLDIES,
        RBDS_PTY_SOFT,
        RBDS_PTY_NOSTALGA,
        RBDS_PTY_JAZZ,
        RBDS_PTY_CLASSICL,
        RBDS_PTY_R_AND_B,
        RBDS_PTY_SOFT_R_AND_B,
        RBDS_PTY_LANGUAGE,
        RBDS_PTY_REL_MUSC,
        RBDS_PTY_REL_TALK,
        RBDS_PTY_PERSNLTY,
        RBDS_PTY_PUBLIC,
        RBDS_PTY_COLLEGE,
        RBDS_PTY_HABL_ESP,
        RBDS_PTY_MUSC_ESP,
        RBDS_PTY_HIP_HOP,
        RBDS_PTY_UNASSIGNED_1,
        RBDS_PTY_UNASSIGNED_2,
        RBDS_PTY_WEATHER,
        RBDS_PTY_TEST,
        RBDS_PTY_ALERT,
    })
    public @interface RbdsPty {}
    /** Rbds Pty Min */
    private static final int RBDS_PTY_MIN    = 0;
    /** Rbds Pty Max */
    private static final int RBDS_PTY_MAX    = 31;

    public static final int DAB_PTY_NONE        = 0;
    public static final int DAB_PTY_NEWS        = 1;
    public static final int DAB_PTY_AFFAIRS     = 2;
    public static final int DAB_PTY_INFO        = 3;
    public static final int DAB_PTY_SPORT       = 4;
    public static final int DAB_PTY_EDUCATE     = 5;
    public static final int DAB_PTY_DRAMA       = 6;
    public static final int DAB_PTY_ARTS        = 7;
    public static final int DAB_PTY_SCIENCE     = 8;
    public static final int DAB_PTY_TALK        = 9;
    public static final int DAB_PTY_POP         = 10;
    public static final int DAB_PTY_ROCK        = 11;
    public static final int DAB_PTY_EASY        = 12;
    public static final int DAB_PTY_CLASSICS1   = 13;
    public static final int DAB_PTY_CLASSICS2   = 14;
    public static final int DAB_PTY_OTHER_M     = 15;
    public static final int DAB_PTY_WEATHER     = 16;
    public static final int DAB_PTY_FINANCE     = 17;
    public static final int DAB_PTY_CHILDREN    = 18;
    public static final int DAB_PTY_FACTUAL     = 19;
    public static final int DAB_PTY_RELIGION    = 20;
    public static final int DAB_PTY_PHONE_IN    = 21;
    public static final int DAB_PTY_TRAVEL      = 22;
    public static final int DAB_PTY_LEISURE     = 23;
    public static final int DAB_PTY_JAZZ        = 24;
    public static final int DAB_PTY_COUNTRY     = 25;
    public static final int DAB_PTY_NATION_M    = 26;
    public static final int DAB_PTY_OLDIES      = 27;
    public static final int DAB_PTY_FOLK        = 28;
    public static final int DAB_PTY_DOCUMENT    = 29;
    public static final int DAB_PTY_NOTUSED1    = 30;
    public static final int DAB_PTY_NOTUSED2    = 31;
    @IntDef(prefix = { "DAB_PTY_" }, value = {
        DAB_PTY_NONE,
        DAB_PTY_NEWS,
        DAB_PTY_AFFAIRS,
        DAB_PTY_INFO,
        DAB_PTY_SPORT,
        DAB_PTY_EDUCATE,
        DAB_PTY_DRAMA,
        DAB_PTY_ARTS,
        DAB_PTY_SCIENCE,
        DAB_PTY_TALK,
        DAB_PTY_POP,
        DAB_PTY_ROCK,
        DAB_PTY_EASY,
        DAB_PTY_CLASSICS1,
        DAB_PTY_CLASSICS2,
        DAB_PTY_OTHER_M,
        DAB_PTY_WEATHER,
        DAB_PTY_FINANCE,
        DAB_PTY_CHILDREN,
        DAB_PTY_FACTUAL,
        DAB_PTY_RELIGION,
        DAB_PTY_PHONE_IN,
        DAB_PTY_TRAVEL,
        DAB_PTY_LEISURE,
        DAB_PTY_JAZZ,
        DAB_PTY_COUNTRY,
        DAB_PTY_NATION_M,
        DAB_PTY_OLDIES,
        DAB_PTY_FOLK,
        DAB_PTY_DOCUMENT,
        DAB_PTY_NOTUSED1,
        DAB_PTY_NOTUSED2,
    })
    public @interface DabPty {}
    /** Dab Pty Min */
    private static final int DAB_PTY_MIN    = 0;
    /** Dab Pty Max */
    private static final int DAB_PTY_MAX    = 31;

    /** PTY Type RDS */
    public static final int PTY_TYPE_RDS                    = 0;
    /** PTY Type RBDS */
    public static final int PTY_TYPE_RBDS                   = 1000;
    /** PTY Type DAB except for North America */
    public static final int PTY_TYPE_DAB                    = 2000;
    /** PTY Type DAB for North America */
    public static final int PTY_TYPE_DAB_NORTH_AMERICA      = 3000;
    @IntDef(prefix = { "PTY_TYPE_" }, value = {
        PTY_TYPE_RDS,
        PTY_TYPE_RBDS,
        PTY_TYPE_DAB,
        PTY_TYPE_DAB_NORTH_AMERICA,
    })
    public @interface PtyType {}

    /** No program type or undefined */
    public static final int GENRE_NONE                      = 0;
    /** News */
    public static final int GENRE_NEWS                      = 1;
    /** Current Affairs */
    public static final int GENRE_AFFAIRS                   = 2;
    /** Information */
    public static final int GENRE_INFO                      = 3;
    /** Sport */
    public static final int GENRE_SPORTS                    = 4;
    /** Education */
    public static final int GENRE_EDUCATE                   = 5;
    /** Drama */
    public static final int GENRE_DRAMA                     = 6;
    /** Culture */
    public static final int GENRE_CULTURE                   = 7;
    /** Science */
    public static final int GENRE_SCIENCE                   = 8;
    /** Varied */
    public static final int GENRE_VARIED                    = 9;
    /** Pop Music */
    public static final int GENRE_POP_M                     = 10;
    /** Rock Music */
    public static final int GENRE_ROCK_M                    = 11;
    /** Easy Listening Music */
    public static final int GENRE_EASY_M                    = 12;
    /** Light Classical Music */
    public static final int GENRE_LIGHT_CLASSICAL_M         = 13;
    /** Serious Classical Music */
    public static final int GENRE_SERIOUS_CLASSICAL_M       = 14;
    /** Other Music */
    public static final int GENRE_OTHER_M                   = 15;
    /** Weather/meteorology */
    public static final int GENRE_WEATHER                   = 16;
    /** Finance/Business */
    public static final int GENRE_FINANCE                   = 17;
    /** Children's Programmes */
    public static final int GENRE_CHILDREN                  = 18;
    /** Social Affairs */
    public static final int GENRE_SOCIAL                    = 19;
    /** Religion */
    public static final int GENRE_RELIGION                  = 20;
    /** Phone In */
    public static final int GENRE_PHONE_IN                  = 21;
    /** Travel */
    public static final int GENRE_TRAVEL                    = 22;
    /** Leisure */
    public static final int GENRE_LEISURE                   = 23;
    /** Jazz Music */
    public static final int GENRE_JAZZ                      = 24;
    /** Country Music */
    public static final int GENRE_COUNTRY                   = 25;
    /** National Music */
    public static final int GENRE_NATION_M                  = 26;
    /** Oldies Music */
    public static final int GENRE_OLDIES                    = 27;
    /** Folk Music */
    public static final int GENRE_FOLK                      = 28;
    /** Documentary */
    public static final int GENRE_DOCUMENT                  = 29;
    /** Alarm Test */
    public static final int GENRE_ALARM_TEST                = 30;
    /** Alarm */
    public static final int GENRE_ALARM                     = 31;
    /** Talk */
    public static final int GENRE_TALK                      = 32;
    /** Classic Rock */
    public static final int GENRE_CLS_ROCK                  = 33;
    /** Adult Hits */
    public static final int GENRE_ADLT_HIT                  = 34;
    /** Soft Rock */
    public static final int GENRE_SOFT_RCK                  = 36;
    /** Top 40 */
    public static final int GENRE_TOP_40                    = 37;
    /** Soft */
    public static final int GENRE_SOFT                      = 38;
    /** Nostalgia */
    public static final int GENRE_NOSTALGA                  = 39;
    /** Classical Music(for North America) */
    public static final int GENRE_CLASSICAL_M               = 40;
    /** Rhythm and Blues */
    public static final int GENRE_R_AND_B                   = 41;
    /** Soft Rhythm and Blues */
    public static final int GENRE_SOFT_R_AND_B              = 42;
    /** Foreign Language */
    public static final int GENRE_LANGUAGE                  = 43;
    /** Religious Music */
    public static final int GENRE_REL_MUSC                  = 44;
    /** Religious Talk */
    public static final int GENRE_REL_TALK                  = 45;
    /** Personality */
    public static final int GENRE_PERSNLTY                  = 46;
    /** Public */
    public static final int GENRE_PUBLIC                    = 47;
    /** College */
    public static final int GENRE_COLLEGE                   = 48;
    /** Spanish Talk */
    public static final int GENRE_HABL_ESP                  = 49;
    /** Spanish Music */
    public static final int GENRE_MUSC_ESP                  = 50;
    /** Hip-Hop */
    public static final int GENRE_HIP_HOP                   = 51;
    /** Emergency Test */
    public static final int GENRE_EMERGENCY_TEST            = 52;
    /** Emergency */
    public static final int GENRE_EMERGENCY                 = 53;
    /** Not used */
    public static final int GENRE_NOT_USED                  = 54;
    /** Unassigned */
    public static final int GENRE_UNASSIGNED                = 55;
    /** rfu(reserved for future use) */
    public static final int GENRE_RESERVED                  = 56;
    @IntDef(prefix = { "GENRE_" }, value = {
        GENRE_NONE,
        GENRE_NEWS,
        GENRE_AFFAIRS,
        GENRE_INFO,
        GENRE_SPORTS,
        GENRE_EDUCATE,
        GENRE_DRAMA,
        GENRE_CULTURE,
        GENRE_SCIENCE,
        GENRE_VARIED,
        GENRE_POP_M,
        GENRE_ROCK_M,
        GENRE_EASY_M,
        GENRE_LIGHT_CLASSICAL_M,
        GENRE_SERIOUS_CLASSICAL_M,
        GENRE_OTHER_M,
        GENRE_WEATHER,
        GENRE_FINANCE,
        GENRE_CHILDREN,
        GENRE_SOCIAL,
        GENRE_RELIGION,
        GENRE_PHONE_IN,
        GENRE_TRAVEL,
        GENRE_LEISURE,
        GENRE_JAZZ,
        GENRE_COUNTRY,
        GENRE_NATION_M,
        GENRE_OLDIES,
        GENRE_FOLK,
        GENRE_DOCUMENT,
        GENRE_ALARM_TEST,
        GENRE_ALARM,
        GENRE_TALK,
        GENRE_CLS_ROCK,
        GENRE_ADLT_HIT,
        GENRE_SOFT_RCK,
        GENRE_TOP_40,
        GENRE_SOFT,
        GENRE_NOSTALGA,
        GENRE_CLASSICAL_M,
        GENRE_R_AND_B,
        GENRE_SOFT_R_AND_B,
        GENRE_LANGUAGE,
        GENRE_REL_MUSC,
        GENRE_REL_TALK,
        GENRE_PERSNLTY,
        GENRE_PUBLIC,
        GENRE_COLLEGE,
        GENRE_HABL_ESP,
        GENRE_MUSC_ESP,
        GENRE_HIP_HOP,
        GENRE_EMERGENCY_TEST,
        GENRE_EMERGENCY,
        GENRE_NOT_USED,
        GENRE_UNASSIGNED,
        GENRE_RESERVED,
    })
    public @interface Genre {}

    /**
     * GenrePTYマップ
     */
    private static final ArrayMap<Integer, Integer> GENRE_PTY_MAPPING;

    /**
     * GenrePTYマップデータ
     */
    static {
        GENRE_PTY_MAPPING = new ArrayMap<Integer, Integer>();
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_NONE, GENRE_NONE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_NEWS, GENRE_NEWS);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_AFFAIRS, GENRE_AFFAIRS);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_INFO, GENRE_INFO);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_SPORT, GENRE_SPORTS);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_EDUCATE, GENRE_EDUCATE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_DRAMA, GENRE_DRAMA);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_CULTURE, GENRE_CULTURE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_SCIENCE, GENRE_SCIENCE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_VARIED, GENRE_VARIED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_POP_M, GENRE_POP_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_ROCK_M, GENRE_ROCK_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_EASY_M, GENRE_EASY_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_LIGHT_M, GENRE_LIGHT_CLASSICAL_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_CLASSICS, GENRE_SERIOUS_CLASSICAL_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_OTHER_M, GENRE_OTHER_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_WEATHER, GENRE_WEATHER);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_FINANCE, GENRE_FINANCE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_CHILDREN, GENRE_CHILDREN);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_SOCIAL, GENRE_SOCIAL);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_RELIGION, GENRE_RELIGION);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_PHONE_IN, GENRE_PHONE_IN);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_TRAVEL, GENRE_TRAVEL);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_LEISURE, GENRE_LEISURE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_JAZZ, GENRE_JAZZ);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_COUNTRY, GENRE_COUNTRY);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_NATION_M, GENRE_NATION_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_OLDIES, GENRE_OLDIES);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_FOLK, GENRE_FOLK);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_DOCUMENT, GENRE_DOCUMENT);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_TEST, GENRE_ALARM_TEST);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RDS + RDS_PTY_ALARM, GENRE_ALARM);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_NONE, GENRE_NONE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_NEWS, GENRE_NEWS);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_INFORM, GENRE_INFO);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_SPORTS, GENRE_SPORTS);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_TALK, GENRE_TALK);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_ROCK, GENRE_ROCK_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_CLS_ROCK, GENRE_CLS_ROCK);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_ADLT_HIT, GENRE_ADLT_HIT);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_SOFT_RCK, GENRE_SOFT_RCK);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_TOP_40, GENRE_TOP_40);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_COUNTRY, GENRE_COUNTRY);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_OLDIES, GENRE_OLDIES);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_SOFT, GENRE_SOFT);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_NOSTALGA, GENRE_NOSTALGA);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_JAZZ, GENRE_JAZZ);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_CLASSICL, GENRE_CLASSICAL_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_R_AND_B, GENRE_R_AND_B);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_SOFT_R_AND_B, GENRE_SOFT_R_AND_B);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_LANGUAGE, GENRE_LANGUAGE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_REL_MUSC, GENRE_REL_MUSC);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_REL_TALK, GENRE_REL_TALK);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_PERSNLTY, GENRE_PERSNLTY);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_PUBLIC, GENRE_PUBLIC);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_COLLEGE, GENRE_COLLEGE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_HABL_ESP, GENRE_HABL_ESP);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_MUSC_ESP, GENRE_MUSC_ESP);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_HIP_HOP, GENRE_HIP_HOP);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_UNASSIGNED_1, GENRE_UNASSIGNED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_UNASSIGNED_2, GENRE_UNASSIGNED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_WEATHER, GENRE_WEATHER);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_TEST, GENRE_EMERGENCY_TEST);
        GENRE_PTY_MAPPING.put(PTY_TYPE_RBDS + RBDS_PTY_ALERT, GENRE_EMERGENCY);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_NONE, GENRE_NONE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_NEWS, GENRE_NEWS);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_AFFAIRS, GENRE_AFFAIRS);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_INFO, GENRE_INFO);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_SPORT, GENRE_SPORTS);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_EDUCATE, GENRE_EDUCATE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_DRAMA, GENRE_DRAMA);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_ARTS, GENRE_CULTURE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_SCIENCE, GENRE_SCIENCE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_TALK, GENRE_VARIED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_POP, GENRE_POP_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_ROCK, GENRE_ROCK_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_EASY, GENRE_EASY_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_CLASSICS1, GENRE_LIGHT_CLASSICAL_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_CLASSICS2, GENRE_SERIOUS_CLASSICAL_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_OTHER_M, GENRE_OTHER_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_WEATHER, GENRE_WEATHER);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_FINANCE, GENRE_FINANCE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_CHILDREN, GENRE_CHILDREN);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_FACTUAL, GENRE_SOCIAL);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_RELIGION, GENRE_RELIGION);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_PHONE_IN, GENRE_PHONE_IN);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_TRAVEL, GENRE_TRAVEL);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_LEISURE, GENRE_LEISURE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_JAZZ, GENRE_JAZZ);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_COUNTRY, GENRE_COUNTRY);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_NATION_M, GENRE_NATION_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_OLDIES, GENRE_OLDIES);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_FOLK, GENRE_FOLK);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_DOCUMENT, GENRE_DOCUMENT);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_NOTUSED1, GENRE_NOT_USED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB + DAB_PTY_NOTUSED2, GENRE_NOT_USED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_NONE, GENRE_NONE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_NEWS, GENRE_NEWS);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_AFFAIRS, GENRE_INFO);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_INFO, GENRE_SPORTS);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_SPORT, GENRE_TALK);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_EDUCATE, GENRE_ROCK_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_DRAMA, GENRE_CLS_ROCK);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_ARTS, GENRE_ADLT_HIT);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_SCIENCE, GENRE_SOFT_RCK);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_TALK, GENRE_TOP_40);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_POP, GENRE_COUNTRY);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_ROCK, GENRE_OLDIES);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_EASY, GENRE_SOFT);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_CLASSICS1, GENRE_NOSTALGA);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_CLASSICS2, GENRE_JAZZ);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_OTHER_M, GENRE_CLASSICAL_M);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_WEATHER, GENRE_R_AND_B);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_FINANCE, GENRE_SOFT_R_AND_B);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_CHILDREN, GENRE_LANGUAGE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_FACTUAL, GENRE_REL_MUSC);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_RELIGION, GENRE_REL_TALK);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_PHONE_IN, GENRE_PERSNLTY);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_TRAVEL, GENRE_PUBLIC);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_LEISURE, GENRE_COLLEGE);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_JAZZ, GENRE_RESERVED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_COUNTRY, GENRE_RESERVED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_NATION_M, GENRE_RESERVED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_OLDIES, GENRE_RESERVED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_FOLK, GENRE_RESERVED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_DOCUMENT, GENRE_WEATHER);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_NOTUSED1, GENRE_NOT_USED);
        GENRE_PTY_MAPPING.put(PTY_TYPE_DAB_NORTH_AMERICA + DAB_PTY_NOTUSED2, GENRE_NOT_USED);
    }

    /** Unkown */
    public static final int DEEMPHASIS_UNKOWN  = 0;
    /** 50μsec（EU) */
    public static final int DEEMPHASIS_D50     = 1;
    /** 75μsec（US) */
    public static final int DEEMPHASIS_D75     = 2;
    @IntDef(prefix = { "DEEMPHASIS_" }, value = {
        DEEMPHASIS_UNKOWN,
        DEEMPHASIS_D50,
        DEEMPHASIS_D75,
    })
    public @interface Deemphasis {}
    /** Deemphasis Min */
    private static final int DEEMPHASIS_MIN    = DEEMPHASIS_UNKOWN;
    /** Deemphasis Max */
    private static final int DEEMPHASIS_MAX    = DEEMPHASIS_D75;

    /** Af PICode */
    public static final int AF_TYPE_AF      = 0x1;
    /** Af Region */
    public static final int AF_TYPE_REGION  = 0x2;
    /** Af Off */
    public static final int AF_TYPE_OFF     = 0x0;
    /** Af All On */
    public static final int AF_TYPE_ON      =
        (
            AF_TYPE_AF |
            AF_TYPE_REGION
        );
    @IntDef(prefix = { "AF_TYPE_" }, value = {
        AF_TYPE_AF,
        AF_TYPE_REGION,
        AF_TYPE_OFF,
        AF_TYPE_ON,
    })
    public @interface AfType {}
    /** Af Type Min */
    private static final int AF_TYPE_MIN    = AF_TYPE_OFF;
    /** Af Type Max */
    private static final int AF_TYPE_MAX    = AF_TYPE_ON;

    /** HD-Radio Off */
    public static final int HDRADIO_TYPE_OFF           = 0;
    /** HD-Radio On */
    public static final int HDRADIO_TYPE_ON            = 1;
    /** Analog Only for EngineeringMode */
    public static final int HDRADIO_TYPE_ANALOGONLY    = 2;
    /** Digital Only for EngineeringMode */
    public static final int HDRADIO_TYPE_DIGITALONLY   = 3;
    @IntDef(prefix = { "HDRADIO_TYPE_" }, value = {
        HDRADIO_TYPE_OFF,
        HDRADIO_TYPE_ON,
        HDRADIO_TYPE_ANALOGONLY,
        HDRADIO_TYPE_DIGITALONLY,
    })
    @IntRange(from = HDRADIO_TYPE_OFF, to = HDRADIO_TYPE_DIGITALONLY)
    public @interface HdRadioType {}
    /** HD-Radio Min */
    private static final int HDRADIO_TYPE_MIN    = HDRADIO_TYPE_OFF;
    /** HD-Radio Max */
    private static final int HDRADIO_TYPE_MAX    = HDRADIO_TYPE_DIGITALONLY;

    /** ServiceLink DAB-DAB HardLink */
    public static final int SERVICELINK_TYPE_HADRLINK_DAB_DAB  = 0x1;
    /** ServiceLink DAB-FM HardLink */
    public static final int SERVICELINK_TYPE_HADRLINK_DAB_FM   = 0x2;
    /** ServiceLink DAB-DAB SoftLink */
    public static final int SERVICELINK_TYPE_SOFTLINK_DAB_DAB  = 0x4;
    /** ServiceLink DAB-Fm SoftLink */
    public static final int SERVICELINK_TYPE_SOFTRLINK_DAB_FM  = 0x8;
    /** ServiceLink Off */
    public static final int SERVICELINK_TYPE_OFF               = 0x0;
    /** ServiceLink All On */
    public static final int SERVICELINK_TYPE_ON                =
        (
            SERVICELINK_TYPE_HADRLINK_DAB_DAB |
            SERVICELINK_TYPE_HADRLINK_DAB_FM |
            SERVICELINK_TYPE_SOFTLINK_DAB_DAB |
            SERVICELINK_TYPE_SOFTRLINK_DAB_FM
        );
    @IntDef(prefix = { "SERVICELINK_TYPE_" }, value = {
        SERVICELINK_TYPE_HADRLINK_DAB_DAB,
        SERVICELINK_TYPE_HADRLINK_DAB_FM,
        SERVICELINK_TYPE_SOFTLINK_DAB_DAB,
        SERVICELINK_TYPE_SOFTRLINK_DAB_FM,
        SERVICELINK_TYPE_OFF,
        SERVICELINK_TYPE_ON,
    })
    public @interface ServiceLinkType {}
    /** ServiceLink Min */
    private static final int SERVICELINK_TYPE_MIN    = SERVICELINK_TYPE_OFF;
    /** ServiceLink Max */
    private static final int SERVICELINK_TYPE_MAX    = SERVICELINK_TYPE_ON;

    /**
     * HdRadioSubChannelパラメータチェック<BR>
     * HdRadioSubChannel parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-checkHdRadioSubChannel-V01#
     * @param value [in] 値 <BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkHdRadioSubChannel(@HdRadioSubChannel int value){
        if((HDRADIO_SUBCHANNEL_MIN <= value) && (value <= HDRADIO_SUBCHANNEL_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * RdsTypeパラメータチェック<BR>
     * RdsType parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-checkRdsType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkRdsType(@RdsType int value){
        if((RDS_TYPE_MIN <= value) && (value <= RDS_TYPE_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * RdsPtyパラメータチェック<BR>
     * RdsPty parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-checkRdsPty-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkRdsPty(@RdsPty int value){
        if((RBDS_PTY_MIN <= value) && (value <= RBDS_PTY_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * RbdsPtyパラメータチェック<BR>
     * RbdsPty parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-checkRbdsPty-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkRbdsPty(@RbdsPty int value){
        if((RBDS_PTY_MIN <= value) && (value <= RBDS_PTY_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * DabPtyパラメータチェック<BR>
     * DabPty parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-checkDabPty-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkDabPty(@DabPty int value){
        if((DAB_PTY_MIN <= value) && (value <= DAB_PTY_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * PtyTypeパラメータチェック<BR>
     * PtyType parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-checkPtyType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkPtyType(@PtyType int value){
        switch(value){
            case PTY_TYPE_RDS:
            case PTY_TYPE_RBDS:
            case PTY_TYPE_DAB:
            case PTY_TYPE_DAB_NORTH_AMERICA:
                return true;
            default:
                return false;
        }
    }

    /**
     * Deemphasisパラメータチェック<BR>
     * Deemphasis parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-checkDeemphasis-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkDeemphasis(@Deemphasis int value){
        if((DEEMPHASIS_MIN <= value) && (value <= DEEMPHASIS_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * AfTypeパラメータチェック<BR>
     * AfType parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-checkAfType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkAfType(@AfType int value){
        if((AF_TYPE_MIN <= value) && (value <= AF_TYPE_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * HdRadioTypeパラメータチェック<BR>
     * HdRadioType parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-checkHdRadioType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkHdRadioType(@HdRadioType int value){
        if((HDRADIO_TYPE_MIN <= value) && (value <= HDRADIO_TYPE_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * ServiceLinkTypeパラメータチェック<BR>
     * ServiceLinkType parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-checkServiceLinkType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkServiceLinkType(@ServiceLinkType int value){
        if((SERVICELINK_TYPE_MIN <= value) && (value <= SERVICELINK_TYPE_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * Genreの取得<BR>
     * Get Genre
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioStandard-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioStandard-getGenre-V01#
     * <p>
     * PTYでマッピングされたGenreもしくは不正な値などを渡された場合は0を返却します<BR>
     * Returns 0 if passed a PTY mapped Genre or an invalid value etc.
     * @return {@link Genre}
     * @param type  [in] PtyType
     */
    public static @Genre int getGenre(@PtyType int type, int ptyCode) {

        if(RadioStandard.checkPtyType(type) == false) {
            return GENRE_NONE;
        }

        // Ptyは0～31までしかないので範囲外は不正値として扱う
        if(!((RDS_PTY_MIN <= ptyCode) && (ptyCode <= RDS_PTY_MAX))) {
            return GENRE_NONE;
        }

        int genre = GENRE_PTY_MAPPING.getOrDefault(type + ptyCode, GENRE_NONE);
        return genre;
    }
}

