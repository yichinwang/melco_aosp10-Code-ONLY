/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package jp.co.omronsoft.openwnnko.preferences;


import android.content.SharedPreferences;
import android.util.Log;

import java.util.Locale;

import static jp.co.omronsoft.openwnnko.DefaultSoftKeyboard.LANG_EN;
import static jp.co.omronsoft.openwnnko.DefaultSoftKeyboard.LANG_INVALID;
import static jp.co.omronsoft.openwnnko.DefaultSoftKeyboard.LANG_KO;


/**
 * Created by Tymofii Ostafiev (tymofii.ostafiev@globallogic.com)
 */
public class Preferences {
    private static final String TAG = Preferences.class.getSimpleName();
    private static final String SAVED_LANGUAGE = "SAVED_LANGUAGE";

    private static final Preferences sInstance = new Preferences();
    private SharedPreferences mSharedPreferences;


    public static Preferences getInstance() {
        sInstance.checkInitialized();
        return sInstance;
    }

    public static void init(final SharedPreferences prefs) {
        sInstance.initInternal(prefs);
    }

    private void initInternal(final SharedPreferences prefs) {
        if (isInitialized()) {
            return;
        }
        mSharedPreferences = prefs;
    }

    private void checkInitialized() {
        if (!isInitialized()) {
            Log.d(TAG, "Preferences is used before initialization");
        }
    }

    private boolean isInitialized() {
        return mSharedPreferences != null;
    }

    private int initSavedLanguage() {
        int savedLanguage;
        if (Locale.getDefault().getLanguage().equals(Locale.KOREAN.getLanguage())) {
            savedLanguage = LANG_KO;
        } else {
            savedLanguage = LANG_EN;
        }
        mSharedPreferences.edit().putInt(SAVED_LANGUAGE, savedLanguage).apply();
        return savedLanguage;
    }

    public int getSavedLanguage() {
        int savedLanguage = mSharedPreferences.getInt(SAVED_LANGUAGE, LANG_INVALID);
        if (savedLanguage == LANG_INVALID) {
            savedLanguage = initSavedLanguage();
        }

        return savedLanguage;
    }

    public void saveLanguage(int language) {
        if (language == LANG_KO || language == LANG_EN) {
            mSharedPreferences.edit().putInt(SAVED_LANGUAGE, language).apply();
        } else {
            Log.d(TAG, "Illegal argument in saveLanguage(language:" + language + ")");
        }
    }

}
