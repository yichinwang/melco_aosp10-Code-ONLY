/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ime;

import android.content.Context;
import android.content.res.Configuration;
import android.os.UserHandle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.inputmethod.InputMethodManager;

import com.mitsubishielectric.ahu.hmi.MeaaHMI;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Locale;

/**
 * Created by Pavlo Markin (pavlo.markin@globallogic.com)
 * @Modified by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

/**
 * Class for setting a default input method editor,
 * basing on a current system locale.
 */
public final class ImeHMI extends MeaaHMI {
    private static final String TAG = ImeHMI.class.getSimpleName();

    // increase this number every time when input method added
    // required to pass CTS test
    private static final int AVAILABLE_LANGUAGES_COUNT = 4;
    private static final String ID_LATIN_IME = "com.android.inputmethod.latin/.LatinIME";
    private static final String ID_CHINESE_IME = "jp.co.omronsoft.openwnncn/.OpenWnnZHCN";
    private static final String ID_JAPANESE_IME = "jp.co.omronsoft.openwnnja/.OpenWnnJAJP";
    private static final String ID_KOREAN_IME = "jp.co.omronsoft.openwnnko/.OpenWnnKO";
    private static final String DEFAULT_LANGUAGE = Locale.ENGLISH.getLanguage();

    private static final int DEFAULT_LOCALE_INDEX = 0;
    public static final char SEPARATOR_CHAR = ':';

    private String mLanguageStr = DEFAULT_LANGUAGE;
    private String mImeId =  ID_LATIN_IME;
    private InputMethodManager mImm;
    private SettingsObserver mSettingsObserver;

    @Override
    public void start() {
        mImm = (InputMethodManager) mContext.getSystemService(Context.INPUT_METHOD_SERVICE);
        GLog.i(TAG,  "ImeHMI start= " + mImm);
        mSettingsObserver = new SettingsObserver(this);
        mSettingsObserver.registerContentObserverLocked(UserHandle.myUserId());

        String current = Settings.Secure.getString(mContext.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        GLog.i(TAG,  "ImeHMI started  settings current = " + current);
        writeImeToSettings(current);
    }

    @Override
    public void onUserChanged(int newUserId) {
        GLog.i(TAG,  "onUserChanged userId= " + newUserId);
        mSettingsObserver.registerContentObserverLocked(newUserId);
        setDefaultImeForCurrentLanguage(mContext.getResources().getConfiguration());
    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        GLog.i(TAG,  "onConfigurationChanged config= " + newConfig);
        setDefaultImeForCurrentLanguage(newConfig);
        setIme(getImeIdForLanguage(mLanguageStr));
    }

    /**
     * Returns the alpha-2 abbreviation of the current
     * system language.
     * The default language is English.
     *
     * @return alpha-2 language String
     */
    private String getCurrentSystemLanguageStr(Configuration configuration) {
        String currentSystemLanguageStr = configuration.getLocales().get(DEFAULT_LOCALE_INDEX).getLanguage();
        if (TextUtils.isEmpty(currentSystemLanguageStr)) {
            currentSystemLanguageStr = DEFAULT_LANGUAGE;
        }
        GLog.i(TAG,  "getCurrentSystemLanguageStr= " + currentSystemLanguageStr);
        return currentSystemLanguageStr;
    }

    private String getImeIdForLanguage(String language) {
        String result = ID_LATIN_IME;
        if (Locale.ENGLISH.getLanguage().equals(language)) {
            result = ID_LATIN_IME;
        } else if (Locale.CHINESE.getLanguage().equals(language)) {
            result = ID_CHINESE_IME;
        } else if (Locale.JAPANESE.getLanguage().equals(language)) {
            result = ID_JAPANESE_IME;
        } else if (Locale.KOREAN.getLanguage().equals(language)) {
            result = ID_KOREAN_IME;
        }
        return result;
    }


    /**
     * Sets the provided IME as a current.
     *
     * @param imeIdStr String representation of an IME id
     */
    void setIme(String imeIdStr) {

        String logString = String.format(Locale.US, "setIme(%s)",
                imeIdStr);
        GLog.d(TAG, logString);

        if (mImm != null && getEnabledImeIds().length == AVAILABLE_LANGUAGES_COUNT) {
            writeImeToSettings(imeIdStr);
            mImm.setInputMethod(null, imeIdStr);
        }
    }

    String getImeId() {
        return mImeId;
    }

    /**
     * Enables and sets a default input method editor,
     * basing on a current system language,
     * if the new language differs from the current.
     *
     */
    void setDefaultImeForCurrentLanguage(Configuration configuration) {
        GLog.i(TAG,  "setDefaultImeForCurrentLanguage");
        mLanguageStr = getCurrentSystemLanguageStr(configuration);
        writeImeFromLanguageToSettings(mLanguageStr);
        GLog.i(TAG,  "mLanguageStr =" + mLanguageStr);
    }

    /**
     * Writes a default input method editor,
     * basing on a provided language to AndroidSettings
     *
     * @param languageStr alpha-2 language String
     */
    private void writeImeFromLanguageToSettings(String languageStr) {
        GLog.i(TAG,  "setDefaultImeFromLanguage " + mImm + ",languageStr= " + languageStr);
        if (getEnabledImeIds().length == AVAILABLE_LANGUAGES_COUNT) {
            writeImeToSettings(getImeIdForLanguage(languageStr));
        }
    }

    /**
     * Writes ime to Android Settings
     * @param defaultImeId current IME
     */
    private void writeImeToSettings(final String defaultImeId) {
        if (defaultImeId == null) {
            return;
        }
        boolean status;
        final StringBuilder imeList = new StringBuilder();
        imeList.append(defaultImeId);

        switch (defaultImeId) {
            case ID_LATIN_IME:
                imeList.append(SEPARATOR_CHAR).append(ID_CHINESE_IME);
                imeList.append(SEPARATOR_CHAR).append(ID_JAPANESE_IME);
                imeList.append(SEPARATOR_CHAR).append(ID_KOREAN_IME);
                break;
            case ID_CHINESE_IME:
                imeList.append(SEPARATOR_CHAR).append(ID_JAPANESE_IME);
                imeList.append(SEPARATOR_CHAR).append(ID_KOREAN_IME);
                imeList.append(SEPARATOR_CHAR).append(ID_LATIN_IME);
                break;
            case ID_JAPANESE_IME:
                imeList.append(SEPARATOR_CHAR).append(ID_CHINESE_IME);
                imeList.append(SEPARATOR_CHAR).append(ID_KOREAN_IME);
                imeList.append(SEPARATOR_CHAR).append(ID_LATIN_IME);
                break;
            case ID_KOREAN_IME:
                imeList.append(SEPARATOR_CHAR).append(ID_CHINESE_IME);
                imeList.append(SEPARATOR_CHAR).append(ID_JAPANESE_IME);
                imeList.append(SEPARATOR_CHAR).append(ID_LATIN_IME);
                break;
        }
        GLog.i(TAG, "writeImeToSettings defaultImeId= " + defaultImeId + ", list=" + imeList.toString());

        status = Settings.Secure.putString(mContext.getContentResolver(), Settings.Secure.ENABLED_INPUT_METHODS,
                imeList.toString());
        GLog.i(TAG,  "writeImeToSettings list status= " + status);
        status =  Settings.Secure.putString(mContext.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD,
                defaultImeId);
        GLog.i(TAG,  "writeImeToSettings default status= " + status);
        mImeId = defaultImeId;
    }

    private String[] getEnabledImeIds() {
        return String.valueOf(
                Settings.Secure
                        .getString(mContext.getContentResolver(),
                                Settings.Secure.ENABLED_INPUT_METHODS)
        ).split(String.valueOf(ImeHMI.SEPARATOR_CHAR));
    }
}
