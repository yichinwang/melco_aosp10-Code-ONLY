/**
 * @file       IpcManagerConstantsFor500Bev.java
 * @brief      IpcManagerConstantsFor500Bev  contains constance value for IPC Service manager
 *             for 500Bev vehicle model.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief IpcManagerConstants class contains the constant data for 500Bev vehicle model.
 */
public final class IpcManagerConstantsFor500Bev {

    /**
     * @brief Current time in minutes
     */
    @IntDef({
            CurrTimeMin.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CurrTimeMin {
        int SNA = 255;

    }

    /**
     * @brief Current time in sec
     */
    @IntDef({
            CurrTimeSec.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CurrTimeSec {
        int SNA = 63;
    }

    /**
     * @brief DLS values
     */
    @IntDef({
            Dls.NO_INFO,
            Dls.ARTIST,
            Dls.COMPOSER,
            Dls.CONDUCTER,
            Dls.BAND,
            Dls.COMMENT,
            Dls.TITLE,
            Dls.COMPOSITION,
            Dls.MOVEMENT,
            Dls.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Dls {
        int NO_INFO = 0;
        int ARTIST = 1;
        int COMPOSER = 2;
        int CONDUCTER = 3;
        int BAND = 4;
        int COMMENT = 5;
        int TITLE = 6;
        int COMPOSITION = 7;
        int MOVEMENT = 8;
        int SNA = 15;
    }

    /**
     * @brief PtyValue values
     */
    @IntDef({
            PresetNumber.NO_PRESET,
            PresetNumber.PRESET1,
            PresetNumber.PRESET2,
            PresetNumber.PRESET3,
            PresetNumber.PRESET4,
            PresetNumber.PRESET5,
            PresetNumber.PRESET6,
            PresetNumber.PRESET7,
            PresetNumber.PRESET8,
            PresetNumber.PRESET9,
            PresetNumber.PRESET10,
            PresetNumber.PRESET11,
            PresetNumber.PRESET12,
            PresetNumber.PRESET13,
            PresetNumber.PRESET14,
            PresetNumber.PRESET15,
            PresetNumber.PRESET16,
            PresetNumber.PRESET17,
            PresetNumber.PRESET18,
            PresetNumber.PRESET19,
            PresetNumber.PRESET20,
            PresetNumber.PRESET21,
            PresetNumber.PRESET22,
            PresetNumber.PRESET23,
            PresetNumber.PRESET24,
            PresetNumber.PRESET25,
            PresetNumber.PRESET26,
            PresetNumber.PRESET27,
            PresetNumber.PRESET28,
            PresetNumber.PRESET29,
            PresetNumber.PRESET30,
            PresetNumber.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PresetNumber {
        int NO_PRESET = 0;
        int PRESET1 = 1;
        int PRESET2 = 2;
        int PRESET3 = 3;
        int PRESET4 = 4;
        int PRESET5 = 5;
        int PRESET6 = 6;
        int PRESET7 = 7;
        int PRESET8 = 8;
        int PRESET9 = 9;
        int PRESET10 = 10;
        int PRESET11 = 11;
        int PRESET12 = 12;
        int PRESET13 = 13;
        int PRESET14 = 14;
        int PRESET15 = 15;
        int PRESET16 = 16;
        int PRESET17 = 17;
        int PRESET18 = 18;
        int PRESET19 = 19;
        int PRESET20 = 20;
        int PRESET21 = 21;
        int PRESET22 = 22;
        int PRESET23 = 23;
        int PRESET24 = 24;
        int PRESET25 = 25;
        int PRESET26 = 26;
        int PRESET27 = 27;
        int PRESET28 = 28;
        int PRESET29 = 29;
        int PRESET30 = 30;
        int SNA = 31;
    }

    /**
     * @brief Presets value
     */
    @IntDef({
            Presets.NO,
            Presets.YES
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Presets {
        int NO = 0;
        int YES = 1;
    }

    /**
     * @brief RadioText value
     */
    @IntDef({
            ProgressBarPerc.NOT_PRESSED,
            ProgressBarPerc.PRESSED
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ProgressBarPerc {
        int NOT_PRESSED = 0;
        int PRESSED = 1;
    }

    /**
     * @brief PTY values
     */
    @IntDef({
            PtyValue.NO_PROGRAM,
            PtyValue.NEWS,
            PtyValue.CURRENT_AFFAIRS,
            PtyValue.INFORMATION,
            PtyValue.SPORTS,
            PtyValue.EDUCATION,
            PtyValue.DRAMA,
            PtyValue.CULTURE,
            PtyValue.SCIENCE,
            PtyValue.VARIED,
            PtyValue.POP_MUSIC,
            PtyValue.ROCK_MUSIC,
            PtyValue.EASY_LISTENING,
            PtyValue.LIGHT_CLASSICAL,
            PtyValue.SERIOUS_CLASSICAL,
            PtyValue.OTHER_MUSIC,
            PtyValue.WEATHER,
            PtyValue.FINANCE,
            PtyValue.CHILDRENS_PROGRAMS,
            PtyValue.SOCIAL_AFFAIRS,
            PtyValue.RELIGION,
            PtyValue.PHONE_IN,
            PtyValue.TRAVEL,
            PtyValue.LEISURE,
            PtyValue.JAZZ_MUSIC,
            PtyValue.COUNTRY_MUSIC,
            PtyValue.NATIONAL_MUSIC,
            PtyValue.OLDIES_MUSIC,
            PtyValue.FOLK_MUSIC,
            PtyValue.DOCUMENTRY,
            PtyValue.ALARM_TEST,
            PtyValue.ALARM
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PtyValue {
        int NO_PROGRAM = 0;
        int NEWS = 1;
        int CURRENT_AFFAIRS = 2;
        int INFORMATION = 3;
        int SPORTS = 4;
        int EDUCATION = 5;
        int DRAMA = 6;
        int CULTURE = 7;
        int SCIENCE = 8;
        int VARIED = 9;
        int POP_MUSIC = 10;
        int ROCK_MUSIC = 11;
        int EASY_LISTENING = 12;
        int LIGHT_CLASSICAL = 13;
        int SERIOUS_CLASSICAL = 14;
        int OTHER_MUSIC = 15;
        int WEATHER = 16;
        int FINANCE = 17;
        int CHILDRENS_PROGRAMS = 18;
        int SOCIAL_AFFAIRS = 19;
        int RELIGION = 20;
        int PHONE_IN = 21;
        int TRAVEL = 22;
        int LEISURE = 23;
        int JAZZ_MUSIC = 24;
        int COUNTRY_MUSIC = 25;
        int NATIONAL_MUSIC = 26;
        int OLDIES_MUSIC = 27;
        int FOLK_MUSIC = 28;
        int DOCUMENTRY = 29;
        int ALARM_TEST = 30;
        int ALARM = 31;
    }


    /**
     * @brief RadioText value
     */
    @IntDef({
            RadioText.NO_INFO,
            RadioText.ARTIST,
            RadioText.COMPOSER,
            RadioText.CONDUCTER,
            RadioText.BAND,
            RadioText.COMMENT,
            RadioText.TITLE,
            RadioText.COMPOSITION,
            RadioText.MOVEMENT,
            RadioText.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioText {
        int NO_INFO = 0;
        int ARTIST = 1;
        int COMPOSER = 2;
        int CONDUCTER = 3;
        int BAND = 4;
        int COMMENT = 5;
        int TITLE = 6;
        int COMPOSITION = 7;
        int MOVEMENT = 8;
        int SNA = 15;
    }

    /**
     * @brief Total duration in minutes
     */
    @IntDef({
            TotalDurationMin.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TotalDurationMin {
        int SNA = 255;

    }

    /**
     * @brief Total duration in sec
     */
    @IntDef({
            TotalDurationSec.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TotalDurationSec {
        int SNA = 63;
    }

    /**
     * @brief Traffic announcement in sec
     */
    @IntDef({
            TrafficAnnouncement.NO_INFO,
            TrafficAnnouncement.DISABLED,
            TrafficAnnouncement.ENABLED,
            TrafficAnnouncement.ACTIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrafficAnnouncement {
        int NO_INFO = 0;
        int DISABLED = 1;
        int ENABLED = 2;
        int ACTIVE = 3;
    }

}
