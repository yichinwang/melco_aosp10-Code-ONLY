/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

import android.icu.text.Transliterator;

import java.util.regex.Pattern;

class HangulSearcher {
    private static final String SEPARATOR = "\uFFFF";
    private static final Transliterator TURKMEN_LATIN_TRANSLITERATOR = Transliterator.getInstance("Turkmen-Latin/BGN");
    private static final String NEED_ESCAPE = "\\*+.?{}()[]^$-|/";

    /**
     * 検索対象の検索用文字列を構築する.
     * 文字ごとに区切りを入れる(ハングルは字母に分解する)。
     *
     * @param target 検索対象文字列
     * @return 検索用文字列
     */
    static String constructSearchString(@NonNull String target) {
        // Normalizer相当の正規化はTransLiterator内で実施されるため、行っていない。
        // 独自の正規化ルールに関しては、韓国向けでは入力少ないとし、処理速度を優先する。

        StringBuilder sb = new StringBuilder();
        for (char c : target.toCharArray()) {
            // 字母に分解
            String jamos = toJamos(Character.toString(c));
            // 文字ごとに区切り文字挿入
            sb.append(jamos).append(SEPARATOR);
        }
        return sb.toString();
    }

    /**
     * 字母分解.
     *
     * @param s 文字列
     * @return 分解された字母
     */
    static String toJamos(String s) {
        return TURKMEN_LATIN_TRANSLITERATOR.transliterate(s);
    }

    /**
     * キーワードに対する正規表現パターンを作成する.
     * 子音(初声)が入力された場合、その初声を持つハングル文字にマッチさせる.
     *
     * @param keyword 検索文字列(子音(初声)の入力も可能)
     * @return パターン
     */
    static Pattern buildKeywordPattern(@NonNull String keyword) {
        // Normalizer相当の正規化はTransLiterator内で実施されるため、行っていない。
        // 独自の正規化ルールに関しては、韓国向けでは入力少ないとし、処理速度を優先する。

        StringBuilder sb = new StringBuilder();
        for (char c : keyword.toCharArray()) {
            char initial = toInitial(c);
            String escaped = escapeForRegex(initial);
            String jamos = toJamos(escaped);
            sb.append(jamos);
            if (isInitialConsonants(jamos)) {
                sb.append("[^").append(SEPARATOR).append("]*");
            }
            sb.append(SEPARATOR);
        }
        return Pattern.compile(sb.toString(), Pattern.CASE_INSENSITIVE);
    }

    private static String escapeForRegex(char c) {
        int index = NEED_ESCAPE.indexOf(c);
        if (index > 0) {
            return "\\" + c;
        }
        return Character.toString(c);
    }

    private static char toInitial(char c) {
        switch (c) {
            case 0x3131:
                return 0x1100;
            case 0x3132:
                return 0x1101;
            case 0x3134:
                return 0x1102;
            case 0x3137:
                return 0x1103;
            case 0x3138:
                return 0x1104;
            case 0x3139:
                return 0x1105;
            case 0x3141:
                return 0x1106;
            case 0x3142:
                return 0x1107;
            case 0x3143:
                return 0x1108;
            case 0x3145:
                return 0x1109;
            case 0x3146:
                return 0x110a;
            case 0x3147:
                return 0x110b;
            case 0x3148:
                return 0x110c;
            case 0x3149:
                return 0x110d;
            case 0x314A:
                return 0x110e;
            case 0x314B:
                return 0x110f;
            case 0x314C:
                return 0x1110;
            case 0x314D:
                return 0x1111;
            case 0x314E:
                return 0x1112;
            default:
                return c;
        }
    }

    private static boolean isInitialConsonants(@NonNull String s) {
        // ᄀ (0x1100) ～ ᄒ (0x1112)
        return s.matches("[ᄀ-ᄒ]");
    }
}
