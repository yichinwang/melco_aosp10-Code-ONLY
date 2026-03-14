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

package jp.co.omronsoft.openwnnko.KO;

import jp.co.omronsoft.openwnnko.ComposingText;
import jp.co.omronsoft.openwnnko.OpenWnn;
import jp.co.omronsoft.openwnnko.OpenWnnDictionaryImpl;
import jp.co.omronsoft.openwnnko.StrSegment;

/**
 * The OpenWnn engine class for Korean IME.
 * 
 * @author Copyright (C) 2009-2011 OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public class OpenWnnEngineKO {
    /** OpenWnn dictionary */
    private OpenWnnDictionaryImpl mDictionaryJP = null;

    /**
     * Constructor
     */
    public OpenWnnEngineKO() {
        /* load Korean dictionary library */
        mDictionaryJP = new OpenWnnDictionaryImpl();
        if (!mDictionaryJP.isActive()) {
            mDictionaryJP = new OpenWnnDictionaryImpl();
        }
    }

    /**
     * Set dictionary type.
     *
     * @return          {@code true} if the dictionary is changed; {@code false} if not.
     */
    public boolean setDictionary() {
        /* To start up Korean dictionary */
        mDictionaryJP.startUp(OpenWnn.getCurrentIme());
        return true;
    }

    /***********************************************************************
     * WnnEngine's interface
     **********************************************************************/
    public void init() {
    }

    /**
     * close process.
     */
    public void close() {
        /* Finalize process */
        if (mDictionaryJP.isActive()) {
            mDictionaryJP.close();
        }
        mDictionaryJP = null;
    }

    /**
     * Convert to Korean characters.
     *
     * @param text The input string.
     * @return  Korean characters.
     */
    public String getKoreanCharacter(ComposingText text) {
        /* To convert string of layer 0 to Korean characters */
        String input = text.toString(ComposingText.LAYER0);
        String koreanCharacter = mDictionaryJP.convert(input);
        return koreanCharacter;
    }
}
