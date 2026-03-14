/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static org.junit.Assert.*;

import org.junit.Test;

public class TextNormalizerTest {

    @Test
    public void normalizeString() {
        String input;
        String output;

        input = "abcss";
        output = TextNormalizer.normalizeString(input);
        assertEquals("abcss",output);

        input = "ÆæØøßẞŁłﾞﾟ 　ЙйÑñ";
        output = TextNormalizer.normalizeString(input);
        assertEquals("AaOossSSLl 　ЙйÑñ",output);

        input = "ﬁ"; // 合字fi
        output = TextNormalizer.normalizeString(input);
        assertEquals("f",output);

        input = "Œ"; // フランス語OE
        output = TextNormalizer.normalizeString(input);
        assertEquals("Œ",output);

        input = "Ĳ/ĳ"; // オランダ語IJ
        output = TextNormalizer.normalizeString(input);
        assertEquals("I/i",output);

        input = "ÅÄåä"; // リング・ウムラウト
        output = TextNormalizer.normalizeString(input);
        assertEquals("AAaa",output);

        input = "ぱんだ"; // 濁音・半濁音
        output = TextNormalizer.normalizeString(input);
        assertEquals("はんた",output);
    }
}
