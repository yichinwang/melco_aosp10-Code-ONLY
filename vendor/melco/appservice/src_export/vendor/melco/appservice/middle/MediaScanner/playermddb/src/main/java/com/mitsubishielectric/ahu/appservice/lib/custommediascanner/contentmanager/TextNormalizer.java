/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

import java.text.Normalizer;

/**
 * Normalize character strings and characters.
 *
 * <p class="japanese">文字列、及び文字を正規化する。
 */
class TextNormalizer {

    private static final char[] CHAR_BEFORE =
        {'Æ', 'æ', 'Ø', 'ø', 'ß', 'ẞ', 'Ł', 'ł', 'ﾞ', 'ﾟ', ' ', '　', 'Й', 'й', 'Ñ', 'ñ'};
    private static final String[] CHAR_AFTER =
        {"A", "a", "O", "o", "ss", "SS", "L", "l", "", "", " ", "　", "Й", "й", "Ñ", "ñ"};

    /**
     * 文字列の正規化実施.
     *
     * @param s 正規化前の文字列
     * @return 正規化後の文字列
     */
    static @NonNull String normalizeString(@NonNull String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            sb.append(normalizeChar(c));
        }
        return sb.toString();
    }

    /**
     * 文字の正規化実施.
     *
     * @param c 正規化前の文字
     * @return 正規化後の文字
     */
    private static @NonNull String normalizeChar(char c) {
        // 受領したサンプルコードの構造ベースで作成している。
        for (int i = 0; i < CHAR_BEFORE.length; i++) {
            if (CHAR_BEFORE[i] == c) {
                return CHAR_AFTER[i];
            }
        }

        String outputText = Normalizer.normalize(Character.toString(c), Normalizer.Form.NFKD);
        // NFKDでは濁点やウムラウトやリングが残るため、先頭一文字以外は捨てる。
        if (outputText.length() > 1) {
            outputText = outputText.substring(0, 1);
        }

        return outputText;
    }
}
