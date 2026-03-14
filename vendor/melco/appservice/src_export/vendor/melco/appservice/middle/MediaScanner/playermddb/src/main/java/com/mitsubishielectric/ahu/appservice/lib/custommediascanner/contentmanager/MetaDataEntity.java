/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

/**
 * It is an interface of the Entity class of each MetaData.
 *
 * <p class="japanese">各MetaDataのEntityクラスのインターフェースである。
 */
public interface MetaDataEntity extends IDisplayItem {

    /**
     * ID取得.
     *
     * @return ID
     */
    long getId();

    /**
     * 名称取得.
     *
     * @return 名称
     */
    @NonNull
    String getName();

    /**
     * ソート用名称取得.
     *
     * @return 名称
     */
    @NonNull
    String getNameForSort();

    /**
     * カバーアートパス取得.
     *
     * @return カバーアートパス
     */
    @NonNull
    String getCoverArtPath();

    /**
     * インデックス取得.
     *
     * @return インデックス
     */
    long getIndex();
}
