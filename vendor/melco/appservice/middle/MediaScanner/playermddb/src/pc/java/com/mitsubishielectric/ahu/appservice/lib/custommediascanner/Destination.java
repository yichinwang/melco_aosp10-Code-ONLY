/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner;

/**
 * PCビルド用のダミークラス.
 * 実機用は[board\java\com\mitsubishielectric\ahu\lib\player]に存在
 */
public class Destination {
    private static boolean sChina = false;
    private static boolean sKorea = false;

    /**
     * 仕向地取得.
     */
    public static void setUp() {
    }

    /**
     * PC試験用、仕向地(中国)設定.
     *
     * @param mode モード
     */
    public static void setChina(boolean mode) {
        sChina = mode;
    }

    /**
     * 仕向地(中国) 判定.
     *
     * @return 仕向地が中国であるか
     */
    public static boolean forChina() {
        return sChina;
    }

    /**
     * PC試験用、仕向地(韓国)設定.
     *
     * @param mode モード
     */
    public static void setKorea(boolean mode) {
        sKorea = mode;
    }

    /**
     * 仕向地(韓国) 判定.
     *
     * @return 仕向地が韓国であるか
     */
    public static boolean forKorea() {
        return sKorea;
    }
}
