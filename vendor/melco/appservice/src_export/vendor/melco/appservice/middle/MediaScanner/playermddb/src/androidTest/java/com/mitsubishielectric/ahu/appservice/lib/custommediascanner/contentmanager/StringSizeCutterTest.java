/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import org.junit.Test;

import static org.junit.Assert.*;

public class StringSizeCutterTest {

    @Test
    public void cut() {
        StringSizeCutter ssl = new StringSizeCutter(5);

        String input = "";
        String output = ssl.cut(input);
        assertEquals("", output);

        input = "abc";
        output = ssl.cut(input);
        assertEquals("abc", output);

        input = "abcde";
        output = ssl.cut(input);
        assertEquals("abcde", output);

        input = "0123456789";
        output = ssl.cut(input);
        assertEquals("01234", output);

        input = "abcd" + "efg";
        output = ssl.cut(input);
        assertEquals("abcde", output);

        input = "abcd" + "\uD840\uDC00"; // 4byte
        output = ssl.cut(input);
        assertEquals("abcd", output);

        input = "\uD840\uDC00" + "a" + "\uD840\uDC00" + "a" + "\uD840\uDC00";
        output = ssl.cut(input);
        assertEquals("\uD840\uDC00" + "a" + "\uD840\uDC00", output);

        input = "abcd" + "\uD840\uDC00";
        output = ssl.cut(input);
        assertEquals("abcd", output);

        input = "\u845B\uDB40\uDD01" + "abc" ; // 6byte文字
        output = ssl.cut(input);
        assertEquals("\u845B\uDB40\uDD01" + "ab", output);

        input = "abc" + "\u845B\uDB40\uDD01";
        output = ssl.cut(input);
        assertEquals("abc", output);

        input = "\uD842\uDF9F\uDB40\uDD00" + "abc" ; // 8byte文字
        output = ssl.cut(input);
        assertEquals("\uD842\uDF9F\uDB40\uDD00" + "a", output);

        input = "abc" + "\uD842\uDF9F\uDB40\uDD00";
        output = ssl.cut(input);
        assertEquals("abc", output);
    }
    @Test
    public void cutDefaultSize() {
        StringSizeCutter ssl = new StringSizeCutter();

        String input1 = "0123456789"
                + "\uD842\uDF9F\uDB40\uDD00" + "\uD842\uDF9F\uDB40\uDD00" + "\uD842\uDF9F\uDB40\uDD00"
                + "\u845B\uDB40\uDD01" + "\u845B\uDB40\uDD01" + "\u845B\uDB40\uDD01" + "\u845B\uDB40\uDD01" + "\u845B\uDB40\uDD01"
                + "\uD840\uDC00" + "\uD840\uDC00" + "\uD840\uDC00" + "\uD840\uDC00"  + "\uD840\uDC00"
                + "abc";
        String input2 = "def";
        String output = ssl.cut(input1+input2);
        assertEquals(input1, output);
    }

    @Test
    public void cut4Unit() {
        StringSizeCutter ssl = new StringSizeCutter(8);

        String input = "\uD842\uDF9F\uDB40\uDD00" + "\uD842\uDF9F\uDB40\uDD00" + "\uD842\uDF9F\uDB40\uDD00";
        String output = ssl.cut(input);
        assertEquals("\uD842\uDF9F\uDB40\uDD00" + "\uD842\uDF9F\uDB40\uDD00", output);

        input = "\uD842\uDF9F\uDB40\uDD00" + "\uD842\uDF9F\uDB40\uDD00";
        output = ssl.cut(input);
        assertEquals("\uD842\uDF9F\uDB40\uDD00" + "\uD842\uDF9F\uDB40\uDD00", output);
    }
}
