/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import java.text.BreakIterator;

/**
 * DB格納文字列のサイズ制限を実施する.
 */
class StringSizeCutter {
    private static final int DEFAULT_LIMIT = 50; // Unicode単位指定
    private final int mLimit;

    /**
     * コンストラクタ.
     */
    StringSizeCutter() {
        this.mLimit = DEFAULT_LIMIT;
    }

    /**
     * コンストラクタ.
     *
     * @param limit サイズ制限[Unicode単位指定]
     */
    StringSizeCutter(int limit) {
        this.mLimit = limit;
    }

    /**
     * 入力文字の先頭からサイズ制限までの部分文字列を切り出す.
     *
     * @param input 入力文字列
     * @return サイズ制限内の部分文字列
     */
    String cut(String input) {
        if (input.length() <= mLimit) {
            return input;
        }

        BreakIterator bi = BreakIterator.getCharacterInstance();
        bi.setText(input);
        int endIndex = bi.preceding(mLimit + 1);
        return input.substring(0, endIndex);
    }
}
