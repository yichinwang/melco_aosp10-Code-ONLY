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

package jp.co.omronsoft.openwnnko;

import android.content.Context;
import android.content.res.AssetManager;

import jp.co.omronsoft.iwnnime.ml.iwnn.IWnnNative;

/**
 * The implementation class of WnnDictionary interface (JNI wrapper class).
 *
 * @author Copyright (C) 2008, 2009 OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public class OpenWnnDictionaryImpl {

    /*
     * DEFINITION FOR JNI
     */
    static {
        /* Load the dictionary search library */
        System.loadLibrary( "iwnn" );
    }

    /** The name of Korean dictionaries set configuration file */
    private static final String DIC_CONF_PATH = "@iwnnime@/lib_dic_lang.conf.so";
    /** The language number of Korean defined in iWnn native library */
    private static final int LANG_NUM_KOREAN = 21;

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
    public void close() {
        /* Free the internal work area */
        if( this.mWnnWork != 0 ) {
            IWnnNative.destroy(mWnnWork);
            this.mWnnWork = 0;
        }
    }

    /**
     * Start up and initializing process.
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
        ret = IWnnNative.setdicByConf(mWnnWork, DIC_CONF_PATH, LANG_NUM_KOREAN, 0, null, 0, assetManager);
        if (ret == 0) {
            /* Error check */
            return false;
        }

        /* To call iWnn native API : setActiveLang */
        ret = IWnnNative.setActiveLang(mWnnWork, LANG_NUM_KOREAN, 1);
        if (ret == 0) {
            /* Error check */
            return false;
        }

        return true;
    }

    /**
     * Check iWnn is active or not.
     * @return {@code true} active, {@code false} not active
     */
    public boolean isActive() {
        return (this.mWnnWork != 0);
    }

    /**
     * Convert input string.
     * @param input Inpout string
     * @return converted string
     */
    public String convert(String input) {
        /* To call iWnn native API : setInput */
        int ret = IWnnNative.setInput(mWnnWork, input);
        if (ret < 0) {
            /* Error check */
            return input;
        }

        /* To call iWnn native API : conv */
        ret = IWnnNative.conv(mWnnWork, 0);
        if (ret < 0) {
            /* Error check */
            return input;
        }

        StringBuffer result = new StringBuffer();
        for (int i = 0; i < ret; i++) {
            /* To call iWnn native API : getWordString */
            String str = IWnnNative.getWordString(mWnnWork, i, 0);
            if (str == null) {
                /* Error check */
                return input;
            }
            /* To connect converted segments */
            result.append(str);
        }

        /* To return connected string */
        return result.toString();
    }
}
