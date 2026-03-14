/*
 * Copyright (C) 2008-2012  OMRON SOFTWARE Co., Ltd.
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

package jp.co.omronsoft.openwnncn.ZHCN;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import jp.co.omronsoft.openwnncn.ComposingText;
import jp.co.omronsoft.openwnncn.OpenWnn;
import jp.co.omronsoft.openwnncn.OpenWnnDictionaryImpl;
import jp.co.omronsoft.openwnncn.WnnDictionary;
import jp.co.omronsoft.openwnncn.WnnEngine;
import jp.co.omronsoft.openwnncn.WnnWord;
import jp.co.omronsoft.openwnncn.settings.Settings;

/**
 * The OpenWnn engine class for Chinese IME.
 * 
 * @author Copyright (C) 2009-2011 OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public class OpenWnnEngineZHCN implements WnnEngine {
    /** Dictionary type (default) */
    public static final int DIC_LANG_INIT = 0;
    /** Dictionary type (Chinese standard) */
    public static final int DIC_LANG_CN = 0;

    /** Limitation of candidates one-line */
    public static final int LIMIT_OF_CANDIDATES_1LINE = 500;

    /** OpenWnn dictionary */
    private WnnDictionary mDictionaryCN;

    /** HashMap for checking duplicate word */
    private HashMap<String, WnnWord> mCandTable;

    /** Input string */
    private String mInputString;

    /** Number of output candidates */
    private int mOutputNum;

    /** Previously selected word */
    private WnnWord mPreviousWord;

    /** Keyboard Mode. */
    private int mKeyboardMode;

    /** Candidates list in English. */
    private ArrayList<WnnWord> mEnglishCandidateList = new ArrayList<>();

    private SharedPreferences mPref;
    private SharedPreferences.OnSharedPreferenceChangeListener mPrefListener;

    /**
     * Constructor
     */
    public OpenWnnEngineZHCN() {
        /* load Chinese dictionary library */
        mDictionaryCN = new OpenWnnDictionaryImpl();
        if (!mDictionaryCN.isActive()) {
            mDictionaryCN = new OpenWnnDictionaryImpl();
        }

        /* work buffers */
        mCandTable = new HashMap<>();
    }

    /**
     * Add a candidate to the conversion result buffer.
     * <br>
     * This method adds a word to the result buffer if there is not
     * the same one in the buffer.
     *
     * @param word      A word to be add
     * @return          {@code true} if the word added; {@code false} if not.
     */
    private boolean addCandidate(WnnWord word) {
        if (word.candidate == null || mCandTable.containsKey(word.candidate)) {
            return false;
        }
        mCandTable.put(word.candidate, word);
        return true;
    }

    /**
     * Clear work area that hold candidates information.
     */
    private void clearCandidates() {
        mCandTable.clear();
        mOutputNum = 0;
        mInputString = "";
        mEnglishCandidateList.clear();
    }

    /**
     * Set dictionary type.
     *
     * @param type      Type of dictionary
     * @return          {@code true} if the dictionary is changed; {@code false} if not.
     */
    public boolean setDictionary(int type, int recognitionMode) {
        /* To start up Chinese dictionary */
        boolean result = mDictionaryCN.startUp(OpenWnn.getCurrentIme());
        mDictionaryCN.changeRecognitionMode(OpenWnn.getCurrentIme(), recognitionMode);

        return result;
    }

    /**
     * Set the search key and the search mode from {@link ComposingText}.
     *
     * @param text      Input text
     * @param maxLen    Maximum length to convert
     * @return          Length of the search key
     */
    private int setSearchKey(ComposingText text, int maxLen) {
        String input = text.toString(ComposingText.LAYER1);
        if (0 <= maxLen && maxLen <= input.length()) {
            input = input.substring(0, maxLen);
        }

        if (input.length() == 0) {
            mInputString = "";
            return 0;
        }

        switch (mKeyboardMode) {
        case DefaultSoftKeyboardZHCN.KEYMODE_CN_QWERTY:
            mInputString = input;
            break;
        default:
            return 0;
        }

        return input.length();
    }

    /**
     * Clear the previous word's information.
     */
    public void clearPreviousWord() {
        mPreviousWord = null;
    }

    /***********************************************************************
     * WnnEngine's interface
     **********************************************************************/
    /** @see jp.co.omronsoft.openwnncn.WnnEngine#init */
    public void init() {
        clearPreviousWord();
        mEnglishCandidateList.clear();
    }

    /** @see jp.co.omronsoft.openwnncn.WnnEngine#close */
    public void close() {
        mDictionaryCN.finalize();
        unsubscribePrefListener();
    }

    /** @see jp.co.omronsoft.openwnncn.WnnEngine#predict */
    public int predict(ComposingText text, int minLen, int maxLen) {
        int result = 0;
        clearCandidates();
        if (text == null) { return result; }

        /* set mInputString */
        setSearchKey(text, maxLen);

        if (mInputString != "") {
            result = mDictionaryCN.predict(mInputString);
        }
        return result;
    }

    /** @see jp.co.omronsoft.openwnncn.WnnEngine#searchWords */
    public int searchWords(String key) {
        clearCandidates();
        return 0;
    }

    /** @see jp.co.omronsoft.openwnncn.WnnEngine#searchWords */
    public int searchWords(WnnWord word) {
        clearCandidates();
        return 0;
    }

    /** @see jp.co.omronsoft.openwnncn.WnnEngine#getNextCandidate */
    public WnnWord getNextCandidate() {
        if (mInputString == "") {
            return null;
        }

        WnnWord word = null;

        switch (mKeyboardMode) {
        case DefaultSoftKeyboardZHCN.KEYMODE_CN_QWERTY:
            word = mDictionaryCN.getWord(mOutputNum);
            while (word != null) {
                mOutputNum++;
                if (addCandidate(word)) {
                    break;
                }
                word = mDictionaryCN.getWord(mOutputNum);
            }
            break;
        default:
            break;
        }

        return word;
    }

    /** @see jp.co.omronsoft.openwnncn.WnnEngine#learn */
    public boolean learn(WnnWord word) {
        int ret = -1;

        switch (mKeyboardMode) {
        case DefaultSoftKeyboardZHCN.KEYMODE_CN_QWERTY:
            WnnDictionary dict = mDictionaryCN;
            if (mPreviousWord != null) {
                ret = dict.learnWord(word, mPreviousWord);
            } else {
                ret = dict.learnWord(word);
            }
            mPreviousWord = word;
            break;
        }

        return (ret == 0);
    }

    /** @see jp.co.omronsoft.openwnncn.WnnEngine#setPreferences */
    public void setPreferences(SharedPreferences pref) {
        mPref = pref;
        subscribePrefListener();
    }

    private void subscribePrefListener() {
        unsubscribePrefListener();
        mPrefListener = (sharedPreferences, key) -> {
            if(key.equals(Settings.FUZZY_PINYIN_KEY)) {
                mDictionaryCN.setFuzzyPinyinState(Settings.getInstance(mPref).isFuzzyPinyinEnabled());
            }
        };
        mPref.registerOnSharedPreferenceChangeListener(mPrefListener);
    }

    private void unsubscribePrefListener() {
        if (mPref != null && mPrefListener != null) {
            mPref.unregisterOnSharedPreferenceChangeListener(mPrefListener);
        }
    }

    /** @see jp.co.omronsoft.openwnncn.WnnEngine#breakSequence */
    public void breakSequence()  {
        clearPreviousWord();
        mEnglishCandidateList.clear();
    }

    /**
     * Set Keyboard mode.
     * @param keymode keyboard mode
     */
    public void setKeyboardmode(int keymode) {
        mKeyboardMode = keymode;
    }

    public void changeKeyboardMode(Context context, int mode) {
        mDictionaryCN.changeRecognitionMode(context, mode);
    }

    /**
     * Handwriting recognition and forecasting process
     * @param trace Handwriting trace data
     * @param str   Undetermined character(s)
     * @return Recognized character(s)
     */
    public String forecastByTrace(short[] trace, String str) {
        return mDictionaryCN.forecastByTrace(trace, str);
    }

    /**
     * Getting candidates string
     * @return Candidates string list
     */
    public List<String> getCandidates() {
        return mDictionaryCN.getCandidates();
    }
}
