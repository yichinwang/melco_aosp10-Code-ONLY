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

package jp.co.omronsoft.openwnnja;

import android.content.Context;
import android.content.res.AssetManager;

import jp.co.omronsoft.iwnnime.ml.iwnn.IWnnNative;

/**
 * The implementation class of WnnDictionary interface (JNI wrapper class).
 *
 * @author Copyright (C) 2008, 2009 OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public class OpenWnnDictionaryImpl implements WnnDictionary {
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

    /** The name of Japanese dictionaries set configuration file */
    private static final String DIC_CONF_PATH = "@iwnnime@/lib_dic_ja_JP.conf.so";
    /** The language number of Japanese defined in iWnn native library */
    private static final int LANG_NUM_JAPANESE = 0;

    /** The type of user dictionary */
    private static final int DICTIONARY_TYPE_USER = 3;

    /*
     * DEFINITION OF PRIVATE FIELD
     */
    /** Internal work area for the dictionary search library */
    protected long mWnnWork = 0;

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
    }

    /**
     * The finalizer of this class.
     * Destroy the internal work area for the search engine.
     */
    public void finalize() {
        if ( this.mWnnWork != 0 ) {
            /* Save the learning dictionary */
            IWnnNative.WriteOutDictionary(mWnnWork, 2 /*learn dic*/);
            /* Free the internal work area */
            IWnnNative.destroy(mWnnWork);
            this.mWnnWork = 0;
        }
    }

    /**
     * Start up and initializing process
     * @param context Application Context
     * @return {@code true} if success, {@code false} failed
     */
    public boolean startUp(Context context) {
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
        ret = IWnnNative.setdicByConf(mWnnWork, DIC_CONF_PATH, LANG_NUM_JAPANESE, 0, null, 0, assetManager);
        if (ret == 0) {
            /* Error check */
            return false;
        }

        /* To call iWnn native API : setFlexibleCharset (for Katakana Conversion) */
        ret = IWnnNative.setFlexibleCharset(mWnnWork, 0, 1);
        if (ret == 0) {
            /* Error check */
            return false;
        }

        /* To call iWnn native API : setActiveLang */
        ret = IWnnNative.setActiveLang(mWnnWork, LANG_NUM_JAPANESE, 0);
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

    /**
     * @see jp.co.omronsoft.openwnnja.WnnDictionary#isActive
     */
    public boolean isActive() {
        return (this.mWnnWork != 0);
    }
    
    /**
     * @see jp.co.omronsoft.openwnnja.WnnDictionary#learnWord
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
        String str = IWnnNative.getWordStroke(mWnnWork, 0, index);
        if (str == null) {
            /* Error check */
            return null;
        }
        result.stroke = str;

        /* To call iWnn native API : getWordString */
        str = IWnnNative.getWordString(mWnnWork, 0, index);
        if (str == null) {
            /* Error check */
            return null;
        }
        result.candidate = str;

        result.id = index;
        return result;
    }

    /**
     * Add word to user dictionary.
     *
     * @param dicType type of dictionary.
     * @param reading reading of word.
     * @param word word notation.
     * @return Success:0 Failure:less than 0
     */
    public int addWord(int dicType, String reading, String word) {
        /* To set type of dictionary. */
        int result = setDictionaryType(dicType);
        if (result != 0) {
            return result;
        }
        /* To Register words. */
        result = IWnnNative.addWord(mWnnWork, reading, word, 0, 0, 0, 0);
        finishAPI(result);
        return result;
    }

    /**
     * Delete word from user dictionary.
     *
     * @param dicType type of dictionary.
     * @param reading reading of word.
     * @param word word notation.
     * @return Success:0 Failure:less than 0
     */
    public int deleteWord(int dicType, String reading, String word) {
        /* To set type of dictionary. */
        int result = setDictionaryType(dicType);
        if (result != 0) {
            return result;
        }

        /* To search all words from user dictionary. */
        result = searchWord("");
        if (result < 0) {
            finishAPI(result);
            return result;
        }

        WnnWord item;
        int index = -1;
        /* To search matching word from user dictionary. */
        while ((item = getWnnWord(index)) != null) {
            index++;
            if (reading.equals(item.stroke) && word.equals(item.candidate)) {
                /* Save index of user dictionary when match word from user dictionary. */
                break;
            }
        }

        if (index == -1 || item ==  null) {
            return IOpenWnnDictionaryService.WNN_ERROR_DELETE_UNREGISTERD;
        }

        /* To delete registered word. */
        result = IWnnNative.deleteWord(mWnnWork, index);
        if (result >= 0) {
            result = 0;
        }
        finishAPI(result);
        return result;
    }

    /**
     * Delete all words of user dictionary.
     *
     * @param dicType type of dictionary.
     * @return Success:0 Failure:less than 0
     */
    public int deleteAllWord(int dicType) {
        /* To delete all registered words. */
        int result  = IWnnNative.deleteDictionary(mWnnWork, 2, 0, dicType);
        if (result == 0) {
            IWnnNative.WriteOutDictionary(mWnnWork, DICTIONARY_TYPE_USER);
        }
        return result;
    }

    /**
     * Set OpenWnn dictionary Info.
     */
    public void getInfo() {
        this.mWnnWork = IWnnNative.getInfo();
    }

    /**
     * Close OpenWnn dictionary.
     */
    public void close() {
        /* Free the internal work area */
        IWnnNative.destroy(mWnnWork);
        this.mWnnWork = 0;
    }

    /**
     * End processing to call when each api is finished.
     *
     * @param result result of each API(add or delete or deleteAll)
     */
    private void finishAPI(int result) {
        /* To write the data in memory to the dictionary file. */
        if (result == 0) {
            IWnnNative.WriteOutDictionary(mWnnWork, DICTIONARY_TYPE_USER);
        }
        /* To return dictionary type to normal. */
        setDictionaryType(0);
    }

    /**
     * Set dictionary type.
     *
     * @param dicType    Type of dictionary
     * @return          Success:0 Failure:less than 0
     */
    public int setDictionaryType(int dicType) {
        /* To set the dictionary of the obtained argument dicType. */
        int ret = IWnnNative.setBookshelf(mWnnWork, dicType);
        if (ret == 0) {
            return IOpenWnnDictionaryService.WNN_ERROR_ADD_OTHER;
        }
        return 0;
    }

    /**
     * Search words from user dictionary.
     *
     * @param reading reading of word.
     * @return Success:0 Failure:less than 0
     */
    private int searchWord(String reading) {
        if (IWnnNative.setInput(mWnnWork, reading) < 0) {
            return IOpenWnnDictionaryService.WNN_ERROR_DELETE_OTHER;
        }
        /* To search words from user dictionary.*/
        return IWnnNative.searchWord(mWnnWork, 1,1);
    }

    /**
     * Get WnnWord from user dictionary.
     *
     * @return Success:instance of WnnWord Failure:null
     */
    private WnnWord getWnnWord(int index) {
        /* To specify by index and get the reading. */
        String stroke = IWnnNative.getWord(mWnnWork, index+1, 0);

        /* To specify by index and get the word. */
        String candidate = IWnnNative.getWord(mWnnWork, index+1, 1);
        if (stroke == null || candidate == null) {
            return null;
        }
        WnnWord word = new WnnWord(candidate, stroke);
        return word;
    }
}
