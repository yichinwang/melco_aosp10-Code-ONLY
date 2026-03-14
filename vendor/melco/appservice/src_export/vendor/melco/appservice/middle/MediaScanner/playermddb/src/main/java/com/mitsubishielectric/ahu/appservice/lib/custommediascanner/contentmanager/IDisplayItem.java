/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * 表示アイテムの持つインタフェース.
 * 主に、フォルダファイルブラウジングとメタデータブラウジングを同一ロジックで扱う際に用いる.
 */
public interface IDisplayItem {

    /**
     * 名称(表示、検索用)取得.
     *
     * @return 表示名称
     */
    @NonNull
    String getName();

    /**
     * 名称(ソート用)取得.
     *
     * @return 表示名称
     */
    @NonNull
    String getNameForSort();

    /**
     * PINYIN名称(検索用)取得.
     *
     * @return 表示名称(PINYIN) 仕向地中国でない場合、nullを返す。
     */
    @Nullable
    String getPinyinInitialName();

    /**
     * PINYIN名称(ソート・レターピック用)取得.
     *
     * @return 表示名称(PINYIN) 仕向地中国でない場合、nullを返す。
     */
    @Nullable
    String getPinyinInitialNameForSort();

    /**
     * ハングル子音検索用文字列取得.
     *
     * @return 名称(仕向地韓国以外の場合 、 nullを返す)
     */
    @Nullable
    String getHangulSearchString();

    /**
     * ハングル子音検索用文字列構築.
     */
    void constructHangulSearchString();
}
