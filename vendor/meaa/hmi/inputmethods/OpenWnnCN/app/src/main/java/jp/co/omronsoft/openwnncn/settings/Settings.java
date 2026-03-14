/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package jp.co.omronsoft.openwnncn.settings;

import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class Settings {

    public static final String FUZZY_PINYIN_KEY = "FuzzyPinyin";
    private static final String KEYBOARD_ENGLISH_KEY = "EnglishKeyboard";
    private static final String KEYBOARD_CHINESE_KEY = "ChineseKeyboard";
    private static final String KEYBOARD_CHINESE_HANDWRITING_KEY = "ChineseHandwritingKeyboard";

    private static Settings mInstance = null;

    private final SharedPreferences mSharedPref;
    private int mRefCount = 0;

    private boolean mEnglishKeyboardEnabled;
    private boolean mChineseKeyboardEnabled;
    private boolean mChineseHandwritingKeyboardEnabled;
    private boolean mFuzzyPinyinEnabled;

    private Settings(SharedPreferences pref) {
        mSharedPref = pref;
        initConfs();
    }

    public static Settings getInstance(SharedPreferences pref) {
        if (mInstance == null) {
            mInstance = new Settings(pref);
        }
        assert (pref == mInstance.mSharedPref);
        mInstance.mRefCount++;
        return mInstance;
    }

    public void writeBack() {
        Editor editor = mSharedPref.edit();

        editor.putBoolean(FUZZY_PINYIN_KEY, mFuzzyPinyinEnabled);
        editor.putBoolean(KEYBOARD_CHINESE_KEY, mChineseKeyboardEnabled);
        editor.putBoolean(KEYBOARD_ENGLISH_KEY, mEnglishKeyboardEnabled);
        editor.putBoolean(KEYBOARD_CHINESE_HANDWRITING_KEY, mChineseHandwritingKeyboardEnabled);

        editor.apply();
    }

    public void releaseInstance() {
        mRefCount--;
        if (mRefCount == 0) {
            mInstance = null;
        }
    }

    private void initConfs() {
        mFuzzyPinyinEnabled = mSharedPref.getBoolean(FUZZY_PINYIN_KEY, false);

        mChineseKeyboardEnabled = mSharedPref.getBoolean(KEYBOARD_CHINESE_KEY, true);
        mEnglishKeyboardEnabled = mSharedPref.getBoolean(KEYBOARD_ENGLISH_KEY, true);
        mChineseHandwritingKeyboardEnabled = mSharedPref.getBoolean(KEYBOARD_CHINESE_HANDWRITING_KEY, true);
    }

    public boolean isFuzzyPinyinEnabled() {
        return mFuzzyPinyinEnabled;
    }

    public void setFuzzyPinyinEnabled(boolean v) {
        if (mFuzzyPinyinEnabled == v) return;
        mFuzzyPinyinEnabled = v;
    }


    public boolean isChineseKeyboardEnabled() {
        return mChineseKeyboardEnabled;
    }

    public void setChineseKeyboardEnabled(boolean v) {
        if (mChineseKeyboardEnabled == v) return;
        mChineseKeyboardEnabled = v;
    }

    public boolean isEnglishKeyboardEnabled() {
        return mEnglishKeyboardEnabled;
    }

    public void setEnglishKeyboardEnabled(boolean v) {
        if (mEnglishKeyboardEnabled == v) return;
        mEnglishKeyboardEnabled = v;
    }

    public boolean isChineseHandwritingKeyboardEnabled() {
        return mChineseHandwritingKeyboardEnabled;
    }

    public void setChineseHandwritingKeyboardEnabled(boolean v) {
        if (mChineseHandwritingKeyboardEnabled == v) return;
        mChineseHandwritingKeyboardEnabled = v;
    }
}
