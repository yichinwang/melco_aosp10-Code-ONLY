/**
 * @file        ChineseToPinyinConverter.java
 * @brief       This class is used to convert chinese characters to its corresponding pinyin.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      AYSHA CN
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.icu.text.Transliterator;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is used convert chinese characters to its corresponding pinyin form.
 */
public class ChineseToPinyinConverter {

    /**
     * Instance of ChineseToPinyinConverter
     */
    private static ChineseToPinyinConverter sInstance;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogerInstance =
            LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Instance of Transliterator.
     */
    private Transliterator mPinyinTransliterator;

    /**
     * @brief Constructor of ChineseToPinyinConverter class.
     */
    private ChineseToPinyinConverter() {
        TraceLog.entryLog();
        //Pinyin transliterator is initialised in a separate thread to avoid delay.
        initThread();
        TraceLog.exitLog();
    }

    /**
     * @brief Static method to get ChineseToPinyinConverter instance
     * @return ChineseToPinyinConverter instance
     */
    public static synchronized ChineseToPinyinConverter getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new ChineseToPinyinConverter();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to invoke transliterator Thread.
     */
    private void initThread() {
        TraceLog.entryLog();
        Thread transliteratorThread = new Thread(() -> setPinyinTransliterator());
        transliteratorThread.start();
        TraceLog.entryLog();
    }

    /**
     * @brief Set Transliterator
     */
    public synchronized void setPinyinTransliterator() {
        TraceLog.entryLog();
        try {
            if (mPinyinTransliterator == null) {
                mPinyinTransliterator = Transliterator.getInstance(
                        PhoneServiceConstants.TRANSLITERATOR_STRING);
            }
        } catch (IllegalArgumentException exception) {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_EMPTY_STRING,
                    exception.getMessage(),
                    " ChineseToPinyinConverter IllegalArgumentException"
                            + exception);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "IllegalArgumentException"
                    + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check whether chinese transliterator is available or not.
     * @return boolean : pinyin transliterator.
     */
    public boolean hasChineseTransliterator() {
        TraceLog.entryLog();
        boolean status = false;
        if (mPinyinTransliterator != null) {
            status = true;
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to transliterate chinese characters.
     * @param input : chinese string
     * @return String : Pinyin string after conversion.
     */
    public String transliterate(final String input) {
        TraceLog.entryLog();
        String pinyinString = null;
        if (mPinyinTransliterator != null) {
            pinyinString = mPinyinTransliterator.transliterate(input);
            if (!hasChineseTransliterator() || TextUtils.isEmpty(input)) {
                pinyinString = null;
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "transliterate"  + pinyinString);

        TraceLog.exitLog();
        return pinyinString;
    }
}