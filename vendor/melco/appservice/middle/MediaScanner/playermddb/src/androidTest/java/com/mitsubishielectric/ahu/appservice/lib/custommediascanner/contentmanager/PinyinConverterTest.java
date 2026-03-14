/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import org.junit.Test;

import static org.junit.Assert.*;

public class PinyinConverterTest {

    @Test
    public void convertToPinyin() {
        String input = "安静";
        PinyinConverter.Pinyin pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("aj", pinyin.mPinyinInitial);
        assertEquals("anjing", pinyin.mPinyinFull);

        input = "匆匆";
        pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("cc", pinyin.mPinyinInitial);
        assertEquals("congcong", pinyin.mPinyinFull);

        input = "聪聪";
        pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("cc", pinyin.mPinyinInitial);
        assertEquals("congcong", pinyin.mPinyinFull);

        input = "\uD840\uDC00"; // https://graphemica.com/%F0%A0%80%80
        pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("h", pinyin.mPinyinInitial);
        assertEquals("he", pinyin.mPinyinFull);

        input = "1967StrawBerry";
        pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("1967StrawBerry", pinyin.mPinyinInitial);
        assertEquals("1967StrawBerry", pinyin.mPinyinFull);

        input = "あした";
        pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("あした", pinyin.mPinyinInitial);
        assertEquals("あした", pinyin.mPinyinFull);

        input = "安静abc";
        pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("ajabc", pinyin.mPinyinInitial);
        assertEquals("anjingabc", pinyin.mPinyinFull);

        input = "欢迎"; // 簡体字
        pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("hy", pinyin.mPinyinInitial);
        assertEquals("huanying", pinyin.mPinyinFull);

        input = "歡迎"; // 繁体字
        pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("hy", pinyin.mPinyinInitial);
        assertEquals("huanying", pinyin.mPinyinFull);
    }
    @Test
    public void convertToPinyin2() {
        String input = "";
        PinyinConverter.Pinyin pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("", pinyin.mPinyinInitial);
        assertEquals("", pinyin.mPinyinFull);

        input = "\u845B"; // https://graphemica.com/%E8%91%9B
        pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("g", pinyin.mPinyinInitial);
        assertEquals("ge", pinyin.mPinyinFull);

        input = "\u845B\uDB40\uDD01"; // 葛(異体字)
        pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("g", pinyin.mPinyinInitial);
        assertEquals("ge", pinyin.mPinyinFull);

        input = "\uD842\uDF9F\uDB40\uDD00"; // https://graphemica.com/%F0%A0%AE%9F
        pinyin = PinyinConverter.convertToPinyin(input);
        assertEquals("c", pinyin.mPinyinInitial);
        assertEquals("chi", pinyin.mPinyinFull);
    }
}
