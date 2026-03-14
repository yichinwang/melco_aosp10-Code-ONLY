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

package jp.co.omronsoft.openwnncn;

import android.content.Context;
import android.content.res.AssetManager;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import jp.co.omronsoft.iwnnime.ml.iwnn.IWnnNative;
import jp.co.omronsoft.iwnnime.ml.iwnn.IWnnXNative;

import static jp.co.omronsoft.openwnncn.Constants.CAND_CHARA_SPLIT_CODE;
import static jp.co.omronsoft.openwnncn.Constants.KEY_CODE_BACK_SPACE;
import static jp.co.omronsoft.openwnncn.Constants.KEY_CODE_ENTER;
import static jp.co.omronsoft.openwnncn.Constants.KEY_CODE_SPACE;
import static jp.co.omronsoft.openwnncn.Constants.KEY_CODE_TAB;
import static jp.co.omronsoft.openwnncn.Constants.MAX_CANDIDATES;

import android.util.Log;

/**
 * The implementation class of WnnDictionary interface (JNI wrapper class).
 *
 * @author Copyright (C) 2008, 2009 OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public class OpenWnnDictionaryImpl implements WnnDictionary {
    private static final String TAG = OpenWnnDictionaryImpl.class.getSimpleName();
    /*
     * DEFINITION FOR JNI
     */
    static {
        /* Load the dictionary search library */ 
        System.loadLibrary( "iwnn" );
    }

    /*
     * DEFINITION OF CONSTANTS
     */
    /** The maximum length of candidate */
    public static final int MAX_CANDIDATE_LENGTH    = 55;

    /** The mode of pinyin keyboard */
    public static final int PINYIN_MODE = 0;

    /** The mode of handwriting keyboard */
    public static final int HANDWRITING_MODE = 1;

    /** The name of Chinese dictionaries set configuration file */
    private static final String DIC_CONF_PATH = "@iwnnime@/lib_dic_lang.conf.so";

    /** The name of Handwriting dictionaries set configuration file */
    private static final String DIC_CONF_PATH_HANDWRITING = "@iwnnime@/conf/ZH_CN.conf";

    /** The name of Handwriting binary file */
    private static final String HANDWRITING_BIN_NAME = "@iwnnime@/bin/HW_REC_CN.bin";

    /** The language number of Chinese defined in iWnn native library */
    private static final int LANG_NUM_CHINESE = 14;

    /** The language number of Handwriting in iWnn native library */
    private static final int LANG_NUM_HANDWRITING = 5;

    /** Bit flag for fuzzy pinyin (off) */
    private static final int FUZZY_PINYIN_OFF = 0x0000;

    /** Bit flag for fuzzy pinyin (z = zh) */
    private static final int FUZZY_PINYIN_ON_Z_ZH = 0x0001;

    /** Bit flag for fuzzy pinyin (c = ch) */
    private static final int FUZZY_PINYIN_ON_C_CH = 0x0002;

    /** Bit flag for fuzzy pinyin (s = sh) */
    private static final int FUZZY_PINYIN_ON_S_SH = 0x0004;

    /** Bit flag for fuzzy pinyin (an = ang) */
    private static final int FUZZY_PINYIN_ON_AN_ANG = 0x0008;

    /** Bit flag for fuzzy pinyin (en = eng) */
    private static final int FUZZY_PINYIN_ON_EN_ENG = 0x0010;

    /** Bit flag for fuzzy pinyin (in = ing) */
    private static final int FUZZY_PINYIN_ON_IN_ING = 0x0020;

    /** Bit flag for fuzzy pinyin (l = n) */
    private static final int FUZZY_PINYIN_ON_L_N = 0x0040;

    /** Bit flag for fuzzy pinyin (f = h) */
    private static final int FUZZY_PINYIN_ON_F_H = 0x0080;

    /** Bit flag for fuzzy pinyin (r = l) */
    private static final int FUZZY_PINYIN_ON_R_L = 0x0100;

    /** Bit flag for fuzzy pinyin (k = g) */
    private static final int FUZZY_PINYIN_ON_K_G = 0x0200;

    /** Bit flag for fuzzy pinyin (ian = iang) */
    private static final int FUZZY_PINYIN_ON_IAN_IANG = 0x0400;

    /** Bit flag for fuzzy pinyin (uan = uang) */
    private static final int FUZZY_PINYIN_ON_UAN_UANG = 0x0800;

    /*
     * DEFINITION OF PRIVATE FIELD
     */
    /** Internal work area for the dictionary search library */
    protected long mWnnWork = 0;
    protected long mWnnXWork = 0;

    /** Current keyboard mode. */
    private int mMode = PINYIN_MODE;

    private final int mFuzzyPinyinOn;
    private final int mFuzzyPinyinOff;

    /*
     * DEFINITION OF METHODS
     */
    /**
     * The constructor of this class with writable dictionary.
     *
     * Create a internal work area and the writable dictionary for the search engine. It is allocated for each object.
     */
    public OpenWnnDictionaryImpl() {
        /* Create the internal work area */
        mWnnWork = IWnnNative.getInfo();
        mFuzzyPinyinOn = FUZZY_PINYIN_ON_Z_ZH | FUZZY_PINYIN_ON_C_CH | FUZZY_PINYIN_ON_S_SH | FUZZY_PINYIN_ON_AN_ANG | FUZZY_PINYIN_ON_EN_ENG
                | FUZZY_PINYIN_ON_IN_ING | FUZZY_PINYIN_ON_L_N | FUZZY_PINYIN_ON_F_H | FUZZY_PINYIN_ON_R_L | FUZZY_PINYIN_ON_K_G
                | FUZZY_PINYIN_ON_IAN_IANG | FUZZY_PINYIN_ON_UAN_UANG;
        mFuzzyPinyinOff = FUZZY_PINYIN_OFF;
    }

    /**
     * The finalizer of this class.
     * Destroy the internal work area for the search engine.
     */
    public void finalize() {
        closeHandwritingKeyboard();
        closePinyinKeyboard();
    }

    /**
     * Start up and initializing process
     * @param context Application Context
     * @return {@code true} if success, {@code false} failed
     */
    public boolean startUp(Context context) {
        Log.d(TAG, "startUp");

        closeHandwritingKeyboard();
        closePinyinKeyboard();

        return startPinyinKeyboard(context);
    }

    public int setFuzzyPinyinState(boolean isEnabled) {
        int state = isEnabled ? mFuzzyPinyinOn : mFuzzyPinyinOff;
        return IWnnNative.setFuzzyPinyinState(mWnnWork, state);
    }

    /**
     * @see jp.co.omronsoft.openwnncn.WnnDictionary#isActive
     */
    public boolean isActive() {
        return (this.mWnnWork != 0);
    }
    
    /**
     * @see jp.co.omronsoft.openwnncn.WnnDictionary#learnWord
     */
    public int learnWord( WnnWord word ) {
        return learnWord( word, null );
    }

    /**
     * Learn the word with connection.
     * 
     * @param word              The word to learn
     * @param previousWord      The word which is selected previously.
     * @return                  0 if success; minus value if fail.
     */
    public int learnWord( WnnWord word, WnnWord previousWord ) {
        if (word != null) {
            int mode = 0x01;
            if (previousWord != null) {
                mode |= 0x80;
            }

            /* To call iWnn native API : select */
            IWnnNative.select(mWnnWork, 0, word.id, mode);
        }

        /* If no writable dictionary exists, no error occurs. */
        return 0;
    }

    public int predict(String input) {
        /* To call iWnn native API : setInput */
        int ret = IWnnNative.setInput(mWnnWork, input);
        if (ret < 0) {
            /* Error check */
            return -1;
        }

        /* To call iWnn native API : forecast */
        ret = IWnnNative.forecast(mWnnWork, 0, MAX_CANDIDATE_LENGTH, 1, 1);
        if (ret < 0) {
            /* Error check */
            return -1;
        }

        return ret;
    }

    public WnnWord getWord(int index) {
        WnnWord result = new WnnWord();

        /* To call iWnn native API : getWordStroke */
        String str;
        if (mMode == HANDWRITING_MODE) {
            str = IWnnXNative.getWordStroke(mWnnXWork, 0, index);
        } else {
            str = IWnnNative.getWordStroke(mWnnWork, 0, index);
        }

        if (str == null) {
            /* Error check */
            return null;
        }
        result.stroke = str;

        /* To call iWnn native API : getWordString */
        if (mMode == HANDWRITING_MODE) {
            str = IWnnXNative.getWordString(mWnnXWork, 0, index);
        } else {
            str = IWnnNative.getWordString(mWnnWork, 0, index);
        }
        if (str == null) {
            /* Error check */
            return null;
        }
        result.candidate = str;

        result.id = index;
        return result;
    }

    /**
     * Change Keyboard mode.
     * (pinyin keyboard mode or handwriting keyboard mode)
     * @param  context Application Context
     * @param  newMode Select keyboard mode
     * @return Result to changing keyboard mode.
     */
    public boolean changeRecognitionMode(Context context, int newMode) {
        boolean result = false;

        if (newMode != PINYIN_MODE && newMode != HANDWRITING_MODE) {
            return false;
        }

        closeHandwritingKeyboard();
        closePinyinKeyboard();

        if (newMode == PINYIN_MODE) {
            result = startPinyinKeyboard(context);
        } else if (newMode == HANDWRITING_MODE) {
            result = startHandwritingKeyboard(context);
        }

        if (result) {
            mMode = newMode;
        }

        return result;
    }

    private boolean startPinyinKeyboard(Context context) {
        Log.d(TAG, "startPinyinKeyboard, mWnnWork = " + mWnnWork);
        mWnnWork = IWnnNative.getInfo();

        /* To get files directory path */
        String dir = context.getFilesDir().toString();
        /* To call iWnn native API : init */
        int ret = IWnnNative.init(mWnnWork, dir);
        if (ret == 0) {
            /* Error check */
            return false;
        }

        /* To get AssetManager instance of OpenWnn */
        AssetManager assetManager = context.getAssets();
        /* To call iWnn native API : setdicByConf */
        ret = IWnnNative.setdicByConf(mWnnWork, DIC_CONF_PATH, LANG_NUM_CHINESE, 1, null, 0, assetManager);
        if (ret == 0) {
            /* Error check */
            return false;
        }

        ret = setFuzzyPinyinState(true);
        if (ret == 0) {
            /* Error check */
            return false;
        }

        /* To call iWnn native API : setActiveLang */
        ret = IWnnNative.setActiveLang(mWnnWork, LANG_NUM_CHINESE, 1);
        if (ret == 0) {
            /* Error check */
            return false;
        }

        ret = IWnnNative.setBookshelf(mWnnWork, 0);
        if (ret == 0) {
            return false;
        }
        return true;
    }

    private boolean startHandwritingKeyboard(Context context) {
        Log.d(TAG, "startHandwritingKeyboard, mWnnXWork = " + mWnnXWork);
        mWnnXWork = IWnnXNative.getInfo();

        /* To get files directory path */
        String dir = context.getFilesDir().toString();
        /* To call iWnn native API : init */
        int ret = IWnnXNative.init(mWnnXWork, dir);
        if (ret == 0) {
            /* Error check */
            return false;
        }

        /* To get AssetManager instance of OpenWnn */
        AssetManager assetManager = context.getAssets();
        /* To call iWnn native API : setdicByConfHand */
        ret = IWnnXNative.setdicByConfHand(mWnnXWork, DIC_CONF_PATH_HANDWRITING, HANDWRITING_BIN_NAME, LANG_NUM_HANDWRITING, 1, 0, null, 0, assetManager);
        if (ret == 0) {
            /* Error check */
            return false;
        }

        /* To call iWnn native API : setActiveLang */
        ret = IWnnXNative.setActiveLang(mWnnXWork, LANG_NUM_HANDWRITING, 1);
        if (ret == 0) {
            /* Error check */
            return false;
        }

        ret = IWnnXNative.setBookshelf(mWnnXWork, 0);
        if (ret == 0) {
            return false;
        }
        return true;
    }

    private void closePinyinKeyboard() {
        Log.d(TAG, "closePinyinKeyboard: mWnnWork = " + mWnnWork);
        if( this.mWnnWork != 0 ) {
            /* Save the learning dictionary */
            IWnnNative.WriteOutDictionary(mWnnWork, 2 /*learn dic*/);
            /* Free the internal work area */
            IWnnNative.destroy(mWnnWork);
            this.mWnnWork = 0;
        }
    }

    private void closeHandwritingKeyboard() {
        Log.d(TAG, "closeHandwritingKeyboard: mWnnXWork = " + mWnnXWork);
        if( this.mWnnXWork != 0 ) {
            /* Save the learning dictionary */
            IWnnXNative.WriteOutDictionary(mWnnXWork, 2 /*learn dic*/);
            /* Free the internal work area */
            IWnnXNative.destroy(mWnnXWork);
            this.mWnnXWork = 0;
        }
    }

    /**
     * Handwriting recognition and forecasting process
     * @param trace Handwriting trace data
     * @param str   Undetermined character(s)
     * @return Recognized character(s)
     */
    public String forecastByTrace(short[] trace, String str) {
        String result = IWnnXNative.recognizeHandwriting(mWnnXWork, trace, str);
        if (result == null) {
            return null;
        }

        // Gesture inputting
        if (result.equals(KEY_CODE_ENTER) || result.equals(KEY_CODE_BACK_SPACE) || result.equals(KEY_CODE_SPACE) || result.equals(KEY_CODE_TAB)) {
            // In the case of Gesture inputting, needs to return here because forecast() returns null
            return result;
        }

        int ret = IWnnXNative.forecast(mWnnXWork, 0, -1, 1, 1);
        if (ret == 0) {
            return null;
        }

        // 3 candidates would return, which can be separated by CAND_CHARA_SPLIT_CODE
        String[] resultArray = result.split(CAND_CHARA_SPLIT_CODE, -1);

        // To return the first candidate
        return resultArray[0];
    }

    /**
     * Getting candidates string
     * @return Candidates string list
     */
    public List<String> getCandidates() {
        List<String> results = new ArrayList<>();

        for (int i = 0; i < MAX_CANDIDATES; i++) {
            String result = IWnnXNative.getWordString(mWnnXWork, 0, i);
            if (result == null) {
                break;
            }
            results.add(result);
        }

        // To remove duplicate candidates
        results = new ArrayList<>(new LinkedHashSet<>(results));

        return results;
    }
}
