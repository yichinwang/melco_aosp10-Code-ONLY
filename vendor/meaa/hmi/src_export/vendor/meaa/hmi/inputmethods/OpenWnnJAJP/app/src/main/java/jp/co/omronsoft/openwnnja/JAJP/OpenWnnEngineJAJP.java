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

package jp.co.omronsoft.openwnnja.JAJP;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashMap;

import jp.co.omronsoft.openwnnja.ComposingText;
import jp.co.omronsoft.openwnnja.DefaultSoftKeyboard;
import jp.co.omronsoft.openwnnja.OpenWnn;
import jp.co.omronsoft.openwnnja.OpenWnnDictionaryImpl;
import jp.co.omronsoft.openwnnja.WnnDictionary;
import jp.co.omronsoft.openwnnja.WnnEngine;
import jp.co.omronsoft.openwnnja.WnnWord;

/**
 * The OpenWnn engine class for Japanese IME.
 * 
 * @author Copyright (C) 2009-2011 OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public class OpenWnnEngineJAJP implements WnnEngine {
    /** Current dictionary type */
    private int mDictType = DIC_LANG_INIT;
    /** Dictionary type (default) */
    public static final int DIC_LANG_INIT = 0;
    /** Dictionary type (Japanese standard) */
    public static final int DIC_LANG_JP = 0;

    /** Type of the keyboard */
    private int mKeyboardType = KEYBOARD_UNDEF;
    /** Keyboard type (not defined) */
    public static final int KEYBOARD_UNDEF = 0;
    /** Keyboard type (12-keys) */
    public static final int KEYBOARD_KEYPAD12 = 1;
    /** Keyboard type (Qwerty) */
    public static final int KEYBOARD_QWERTY = 2;

    /** Limitation of candidates one-line */
    public static final int LIMIT_OF_CANDIDATES_1LINE = 500;

    /** Type of application. */
    private static final int WNN_APP_TYPE_MEDIA = 30;
    private static final int WNN_APP_TYPE_PHONEBOOK = 31;

    /** Application package name */
    private static final String WNN_APP_PACKAGE_NAME_MEDIA = "jp.co.omronsoft.openwnnja.sampleapp.media";
    private static final String WNN_APP_PACKAGE_NAME_PHONEBOOK = "jp.co.omronsoft.openwnnja.sampleapp.phonebook";

    /** OpenWnn dictionary */
    private WnnDictionary mDictionaryJP;

    /** HashMap for checking duplicate word */
    private HashMap<String, WnnWord> mCandTable;

    /** Input string (Hiragana) */
    private String mInputHiragana;

    /** Input string (Romaji) */
    private String mInputRomaji;
    
    /** Number of output candidates */
    private int mOutputNum;
    
    /** Previously selected word */
    private WnnWord mPreviousWord;

    /** Keyboard Mode. */
    private int mKeyboardMode;

    /** Candidates list in English. */
    private ArrayList<WnnWord> mEnglishCandidateList = new ArrayList<WnnWord>();

    /**
     * Constructor
     */
    public OpenWnnEngineJAJP() {
        /* load Japanese dictionary library */
        mDictionaryJP = new OpenWnnDictionaryImpl();
        if (!mDictionaryJP.isActive()) {
            mDictionaryJP = new OpenWnnDictionaryImpl();
        }

        /* work buffers */
        mCandTable = new HashMap<String, WnnWord>();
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
        mInputHiragana = "";
        mEnglishCandidateList.clear();
    }

    /**
     * Set dictionary type.
     *
     * @param type      Type of dictionary
     * @return          {@code true} if the dictionary is changed; {@code false} if not.
     */
    public boolean setDictionary(int type) {
        /* To start up Japanese dictionary */
        mDictType = type;
        return mDictionaryJP.startUp(OpenWnn.getCurrentIme());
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
            mInputHiragana = "";
            mInputRomaji = "";
            return 0;
        }

        switch (mKeyboardMode) {
        case DefaultSoftKeyboardJAJP.KEYMODE_JA_FULL_HIRAGANA:
            mInputHiragana = input;
            break;
        case DefaultSoftKeyboard.KEYMODE_JA_ENGLISH_QWERTY:
        case DefaultSoftKeyboard.KEYMODE_JA_ENGLISH_ABC:
            mInputRomaji = input;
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

    /**
     * Set keyboard type.
     * 
     * @param keyboardType      Type of keyboard
     */
    public void setKeyboardType(int keyboardType) {
        mKeyboardType = keyboardType;
    }
    
    /***********************************************************************
     * WnnEngine's interface
     **********************************************************************/
    /** @see jp.co.omronsoft.openwnnja.WnnEngine#init */
    public void init() {
        clearPreviousWord();
        mEnglishCandidateList.clear();
    }

    /** @see jp.co.omronsoft.openwnnja.WnnEngine#close */
    public void close() {
        //no-op
    }

    /** @see jp.co.omronsoft.openwnnja.WnnEngine#predict */
    public int predict(ComposingText text, int minLen, int maxLen) {
        int result = 0;
        clearCandidates();
        if (text == null) { return result; }

        /* set mInputHiragana and mInputRomaji */
        setSearchKey(text, maxLen);

        if (mInputHiragana != "") {
            result = mDictionaryJP.predict(mInputHiragana);
        } else if(mInputRomaji != "") {
            result = makeCandidateListForEnglish(mInputRomaji);
        }

        return result;
    }

    /** @see jp.co.omronsoft.openwnnja.WnnEngine#searchWords */
    public int searchWords(String key) {
        clearCandidates();
        return 0;
    }

    /** @see jp.co.omronsoft.openwnnja.WnnEngine#searchWords */
    public int searchWords(WnnWord word) {
        clearCandidates();
        return 0;
    }

    /** @see jp.co.omronsoft.openwnnja.WnnEngine#getNextCandidate */
    public WnnWord getNextCandidate() {
        if (mInputHiragana == "" && mInputRomaji == "") {
            return null;
        }

        WnnWord word = null;

        switch (mKeyboardMode) {
        case DefaultSoftKeyboardJAJP.KEYMODE_JA_FULL_HIRAGANA:
            word = mDictionaryJP.getWord(mOutputNum);
            while (word != null) {
                mOutputNum++;
                if (addCandidate(word)) {
                    break;
                }
                word = mDictionaryJP.getWord(mOutputNum);
            }
            break;
        case DefaultSoftKeyboard.KEYMODE_JA_ENGLISH_QWERTY:
        case DefaultSoftKeyboard.KEYMODE_JA_ENGLISH_ABC:
            if (mOutputNum >= mEnglishCandidateList.size()) {
                return null;
            }

            word = mEnglishCandidateList.get(mOutputNum);
            while (word != null) {
                mOutputNum++;
                if (addCandidate(word)) {
                    break;
                }
                word = mEnglishCandidateList.get(mOutputNum);
            }
            break;
        default:
            break;
        }

        return word;
    }

    /** @see jp.co.omronsoft.openwnnja.WnnEngine#learn */
    public boolean learn(WnnWord word) {
        int ret = -1;

        switch (mKeyboardMode) {
        case DefaultSoftKeyboardJAJP.KEYMODE_JA_FULL_HIRAGANA:
            WnnDictionary dict = mDictionaryJP;
            if (mPreviousWord != null) {
                ret = dict.learnWord(word, mPreviousWord);
            } else {
                ret = dict.learnWord(word);
            }
            mPreviousWord = word;
            break;
        case DefaultSoftKeyboard.KEYMODE_JA_ENGLISH_QWERTY:
        case DefaultSoftKeyboard.KEYMODE_JA_ENGLISH_ABC:
        default:
            break;
        }

        return (ret == 0);
    }

    /** @see jp.co.omronsoft.openwnnja.WnnEngine#setPreferences */
    public void setPreferences(SharedPreferences pref) {}

    /** @see jp.co.omronsoft.openwnnja.WnnEngine#breakSequence */
    public void breakSequence()  {
        clearPreviousWord();
        mEnglishCandidateList.clear();
    }

    /* {@link WnnWord} comparator for listing up words in the user dictionary */
    private class WnnWordComparator implements java.util.Comparator {
        public int compare(Object object1, Object object2) {
            WnnWord wnnWord1 = (WnnWord) object1;
            WnnWord wnnWord2 = (WnnWord) object2;
            return wnnWord1.stroke.compareTo(wnnWord2.stroke);
        }
    }

    /**
     * Set Keyboard mode.
     * @param keymode keyboard mode
     */
    public void setKeyboardmode(int keymode) {
        mKeyboardMode = keymode;
    }

    /**
     * Make candidates list in English.
     *
     * @param text
     * @return
     */
    private int makeCandidateListForEnglish(String text) {
        int result = 0;

        if (text == null || text == "") {
            return result;
        }
        mEnglishCandidateList.clear();

        String lowerText = text.toLowerCase();
        String upperText = text.toUpperCase();

        /* id: 0 (input text) */
        mEnglishCandidateList.add(new WnnWord(0, text, text, 0, 0));
        /* id: 1 (half lowercase text) */
        mEnglishCandidateList.add(new WnnWord(1, lowerText, text, 0, 0));
        /* id: 2 (full lowercase text) */
        mEnglishCandidateList.add(new WnnWord(2, convertHalfToFull(lowerText), text, 0, 0));
        /* id: 3 (half uppercase text) */
        mEnglishCandidateList.add(new WnnWord(3, upperText, text, 0, 0));
        /* id: 4 (full uppercase text) */
        mEnglishCandidateList.add(new WnnWord(4, convertHalfToFull(upperText), text, 0, 0));
        if (text.length() > 1) {
            /* id: 5 (half first upper text) */
            mEnglishCandidateList.add(new WnnWord(5, convertFirstTextToUpperCase(lowerText), text, 0, 0));
            /* id: 6 (full first upper text) */
            mEnglishCandidateList.add(new WnnWord(6, convertHalfToFull(convertFirstTextToUpperCase(lowerText)), text, 0, 0));
        }

        return mEnglishCandidateList.size();
    }

    /**
     * Convert half to full in english.
     * @param text text.
     * @return full english text.
     */
    private String convertHalfToFull(String text) {
        StringBuilder sb = new StringBuilder(text);

        for (int i = 0; i < sb.length(); i++) {
            int ch = (int) sb.charAt(i);
            if ((ch >= 0x30 && ch <= 0x39) || (ch >= 0x41 && ch <= 0x5A) || (ch >= 0x61 && ch <= 0x7A)) {
                sb.setCharAt(i, (char) (ch + 0xFEE0));
            }
        }
        return sb.toString();
    }

    /**
     * Convert first text to uppercase.
     * @param text text
     * @return Uppercase character string.
     */
    private String convertFirstTextToUpperCase(String text) {
        return text.substring(0, 1).toUpperCase() + text.substring(1, text.length());
    }

    /**
     * Reset OpenWnn dictionary.
     */
    public void resetEngine() {
        mDictionaryJP.close();
        mDictionaryJP.getInfo();
    }

    /**
     * Check the application from which IME is started.
     */
    public void checkApplication() {
        String packageName = OpenWnn.getCurrentIme().getCurrentInputEditorInfo().packageName;
        if (packageName.equals(WNN_APP_PACKAGE_NAME_MEDIA)) {
            mDictionaryJP.setDictionaryType(WNN_APP_TYPE_MEDIA);
        } else if (packageName.equals(WNN_APP_PACKAGE_NAME_PHONEBOOK)) {
            mDictionaryJP.setDictionaryType(WNN_APP_TYPE_PHONEBOOK);
        } else {
            mDictionaryJP.setDictionaryType(0);
        }
        return;
    }
}
