/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.language;

import android.util.Log;

import java.util.Locale;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
enum Language {

    ITALIAN(0, 3, "it"),
    GERMAN(1, 0, "de"),
    UK_ENGLISH(2, 8, "en_GB"),
    SPANISH(3, 4, "es"),
    NA_SPANISH(3, 4, "es"),
    FRENCH(4, 2, "fr"),
    NA_FRENCH(4, 2, "fr"),
    PORTUGUESE(5, 6, "pt_PT"),
    POLISH(6, 14, "pl"),
    DUTCH(7, 7, "nl"),
    BRAZILIAN(8, 13, "pt_BR"),
    TURKISH(9, 16, "tr"),
    MEXICAN(10, 1, "es_419"),
    NA_ENGLISH(11, 1, "en_US"),
    CANADIAN(12, 1, "fr_CA"),
    RUSSIAN(13, 10, "ru"),
    CHINESE(14, 9, "zh"),
    JAPANESE(15, 5, "ja"),
    KOREAN(16, 11, "ko"),
    ARABIC(17, 12, "ar"),
    HINDI(-1, 15, "hi"),
    CZECH(-1, -1, "cs"),
    HUNGARIAN(-1, -1, "hu"),
    SLOVAK(-1, -1, "sk");

    private static final String TAG = Language.class.getSimpleName();

    private int mAtlantisId;
    private int mPnetId;
    private String mLocale;

    Language(final int atlantisId, final int pnetId, final String locale) {
        mAtlantisId = atlantisId;
        mPnetId = pnetId;
        mLocale = locale;
    }

    static Language createFromAtlantisId(int atlantisId) {
        String logString = String.format(Locale.US, "createFromAtlantisId(%d)", atlantisId);
        Log.d(TAG, logString);

        switch (atlantisId) {
            case 0: return ITALIAN;
            case 1: return GERMAN;
            case 2: return UK_ENGLISH;
            case 3: return SPANISH;
            case 4: return FRENCH;
            case 5: return PORTUGUESE;
            case 6: return POLISH;
            case 7: return DUTCH;
            case 8: return BRAZILIAN;
            case 9: return TURKISH;
            case 10: return MEXICAN;
            case 11: return NA_ENGLISH;
            case 12: return CANADIAN;
            case 13: return RUSSIAN;
            case 14: return CHINESE;
            case 15: return JAPANESE;
            case 16: return KOREAN;
            case 17: return ARABIC;
            default: return NA_ENGLISH;
        }
    }

    int getAtlantisId() {
        return mAtlantisId;
    }

    String getLocale() {
        return mLocale;
    }
}
