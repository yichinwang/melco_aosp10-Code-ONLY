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

/**
 * The interface of dictionary searcher used by {@link OpenWnn}.
 *
 * @author Copyright (C) 2008-2009, OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public interface WnnDictionary {
    /**
     * Whether this dictionary module is active.
     * @return {@code true} if this dictionary module is active; {@code false} if not.
     */
    public boolean isActive();
    
    /**
     * Learn the word.
     *
     * @param word      The word for learning
     * @return          0 if no error occur; <0 if an error occur
     */
    public int learnWord( WnnWord word );

    /**
     * Learn the word with connection.
     *
     * @param word              The word for learning
     * @param previousWord      The word for link learning
     * @return                  0 if no error occur; <0 if an error occur
     */
    public int learnWord( WnnWord word, WnnWord previousWord );

    /**
     * The finalizer of this class.
     * Destroy the internal work area for the search engine.
     */
    public void finalize();

    /**
     * Start up and initializing process
     * @param context Application Context
     * @return {@code true} if success, {@code false} failed
     */
    public boolean startUp(Context context);

    /**
     * Predict words/phrases.
     * @param input Input text
     * @return          0Plus value if there are candidates; 0 if there is no candidate; minus value if a error occurs.
     */
    public int predict(String input);

    /**
     * Get  word's information.
     * @param  index the index is subscript of table .
     * @return          Word's information.
     */
    public WnnWord getWord(int index);

    /**
     * Add word to user dictionary.
     *
     * @param reading reading of word.
     * @param word word notation.
     * @return Success:0 Failure:less than 0
     */
    public int addWord(int dicType, String reading, String word);

    /**
     * Delete word from user dictionary.
     *
     * @param dicType type of dictionary.
     * @param reading reading of word.
     * @param word word notation.
     * @return Success:0 Failure:less than 0
     */
    public int deleteWord(int dicType, String reading, String word);

    /**
     * Delete all words from user dictionary.
     *
     * @param dicType type of dictionary.
     * @return Success:0 Failure:less than 0
     */
    public int deleteAllWord(int dicType);

    /**
     * Get OpenWnn dictionary Info.
     */
    public void getInfo();

    /**
     * Close OpenWnn dictionary.
     */
    public void close();

    /**
     * Set dictionary type.
     *
     * @param dicType    Type of dictionary
     * @return          Success:0 Failure:less than 0
     */
    public int setDictionaryType(int dicType);
}

