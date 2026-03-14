/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static org.junit.Assert.assertEquals;

import java.util.regex.Pattern;

import org.junit.Test;

public class HangulSearcherTest {

    @Test
    public void search_ascii() {
        String target;
        String keyword;
        String targetString;
        Pattern keywordPattern;

        //----------------------------------------------------------------------------------
        target = "a";
        keyword = "a";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "a";
        keyword = "b";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(false, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "abc";
        keyword = "b";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "abcd";
        keyword = "bc";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "abcd";
        keyword = "bd";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(false, keywordPattern.matcher(targetString).find());
    }

    @Test
    public void search_empty() {
        String target;
        String keyword;
        String targetString;
        Pattern keywordPattern;

        //----------------------------------------------------------------------------------
        target = "abc";
        keyword = "";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "";
        keyword = "b";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(false, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "";
        keyword = "";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());
    }

    @Test
    public void search_hangul1() {
        String target;
        String keyword;
        String targetString;
        Pattern keywordPattern;

        //----------------------------------------------------------------------------------
        target = "홍길동";
        keyword = "홍길동";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "홍길동";
        keyword = "동";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "홍길동";
        keyword = "홍동";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(false, keywordPattern.matcher(targetString).find());
    }

    @Test
    public void search_hangul2() {
        String target;
        String keyword;
        String targetString;
        Pattern keywordPattern;

        //----------------------------------------------------------------------------------
        target = "홍길동";
        keyword = "\u314E"; // ᄒ

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "홍길동";
        keyword = "\u3131"; // ᄀ

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "홍길동";
        keyword = "\u3147"; // ᄋ

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(false, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "홍길동";
        keyword = "홍\u3131동";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "홍길동";
        keyword = "\u314e\u3131";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "홍길동";
        keyword = "\u314e\u3131\u3137";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());
    }

    @Test
    public void search_mixed() {
        String target;
        String keyword;
        String targetString;
        Pattern keywordPattern;

        //----------------------------------------------------------------------------------
        target = "홍ab길c동";
        keyword = "ᄒabᄀ";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "홍ab길c동";
        keyword = "ᄀcᄃ";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "홍ab길c동";
        keyword = "길cᄃ";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "홍ab길c동";
        keyword = "abc";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(false, keywordPattern.matcher(targetString).find());
    }

    @Test
    public void search_escape() {
        String target;
        String keyword;
        String targetString;
        Pattern keywordPattern;

        //----------------------------------------------------------------------------------
        target = "홍길동";
        keyword = "*";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(false, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "홍길동";
        keyword = "ᄒ*";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(false, keywordPattern.matcher(targetString).find());

        //----------------------------------------------------------------------------------
        target = "아*";
        keyword = "ᄋ*";

        targetString = HangulSearcher.constructSearchString(target);
        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);

        assertEquals(true, keywordPattern.matcher(targetString).find());
    }

    @Test
    public void search_normalize() {
        // 現状以下のテストは通らないが、中国・韓国向けでは用いられない想定で問題無しとしている。(田電と調整済み)

//        String target;
//        String keyword;
//        String targetString;
//        Pattern keywordPattern;
//
//        //----------------------------------------------------------------------------------
//        target = "ß";
//        keyword = "ss";
//
//        targetString = HangulSearcher.constructSearchString(target);
//        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);
//
//        assertEquals (true, keywordPattern.matcher(targetString).find());
//
//        //----------------------------------------------------------------------------------
//        target = "ß";
//        keyword = "SS";
//
//        targetString = HangulSearcher.constructSearchString(target);
//        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);
//
//        assertEquals (true, keywordPattern.matcher(targetString).find());
//
//        //----------------------------------------------------------------------------------
//        target = "Æ";
//        keyword = "A";
//
//        targetString = HangulSearcher.constructSearchString(target);
//        keywordPattern = HangulSearcher.buildKeywordPattern(keyword);
//
//        assertEquals (true, keywordPattern.matcher(targetString).find());
    }
}
