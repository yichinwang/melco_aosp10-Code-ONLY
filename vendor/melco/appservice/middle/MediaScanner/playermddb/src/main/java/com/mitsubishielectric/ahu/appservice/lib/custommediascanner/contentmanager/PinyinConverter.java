/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.icu.text.Transliterator;

import java.text.BreakIterator;

/**
 * PINYIN変換を行うクラス.
 */
public class PinyinConverter {
    private static final Transliterator HAN_LATIN_TRANSLITERATOR = Transliterator.getInstance("Han-Latin");
    private static final Transliterator LATIN_ASCII_TRANSLITERATOR = Transliterator.getInstance("Latin-ASCII");

    /**
     * PINYIN変換.
     *
     * @param input 入力文字列
     * @return PINYIN
     */
    public static Pinyin convertToPinyin(String input) {
        StringBuilder pinYinBuilder = new StringBuilder();
        StringBuilder initialPinYinBuilder = new StringBuilder();

        BreakIterator bi = BreakIterator.getCharacterInstance();
        bi.setText(input);
        int startIndex = 0;
        int endIndex;
        while (bi.next() != BreakIterator.DONE) {
            endIndex = bi.current();
            String ascii = hanToAscii(input.substring(startIndex, endIndex));

            pinYinBuilder.append(ascii);
            if (ascii.length() > 0) {
                initialPinYinBuilder.append(ascii.charAt(0));
            }

            startIndex = endIndex;
        }

        Pinyin pinyin = new Pinyin();
        pinyin.mPinyinFull = pinYinBuilder.toString();
        pinyin.mPinyinInitial = initialPinYinBuilder.toString();
        return pinyin;
    }

    /**
     * 一文字をPINYIN変換.
     *
     * @param single 一文字
     * @return Pinyin読み
     */
    private static String hanToAscii(String single) {
        String latin = HAN_LATIN_TRANSLITERATOR.transliterate(single);
        return LATIN_ASCII_TRANSLITERATOR.transliterate(latin);
    }

    /**
     * PINYIN情報.
     */
    public static class Pinyin {
        public String mPinyinFull;
        public String mPinyinInitial;
    }
}
