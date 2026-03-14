/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Token to allow keyword search under Category List.
 *
 * <p>Specific conditions are as follows.
 * <ui>
 * <li>volumeId : which has acquisition target list.</li>
 * <li>categoryListItemId : Parent item ID which has acquisition target list.</li>
 * <li>categoryKind : Category class of acquisition target list. It is possible to set the following parameter.</li>
 * </ui>
 *
 * <p class="japanese">カテゴリリストにおけるキーワードサーチを許可するためのトークン。
 *
 * <p class="japanese">条件は以下の通り.
 * <ui class="japanese">
 * <li class="japanese">volumeId : キーワードサーチ対象のVolumeID.</li>
 * <li class="japanese">categoryListItemId : キーワードサーチ対象のCategoryListItemID.</li>
 * <li class="japanese">categoryKind : キーワードサーチ対象カテゴリ種別</li>
 * </ui>
 */
public class CategoryKeywordSearchToken {
    @NonNull
    private final StorageVolumeInfo.Id mStorageVolumeInfoId;
    @NonNull
    private final CategoryListItem.Id mCategoryListItemId;
    @CategoryKind
    private final int mCategoryKind;

    /**
     * Constructor.
     *
     * @param storageVolumeInfoId which has acquisition target list. Not {@code null}.
     *                            <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param categoryListItemId  Parent item ID which has acquisition target list under its control. Not {@code null}.
     *                            <span class="japanese">(取得対象リストを配下に持つ親アイテムのID。非{@code null}。)</span>
     * @param categoryKind        Category class of acquisition target list.
     *                            It is possible to set the following parameter.
     *                            <span class="japanese">(取得対象リストのカテゴリ種別。下表のパラメータを設定可能。)</span><br>
     *                            <table border="1" cellspacing="0" cellpadding="5" bordercolor="#000000"
     *                            style="border-collapse: collapse">
     *                            <tr><th>指定可能カテゴリ<th>説明</th></tr>
     *                            <tr><td>{@link CategoryKind#ALBUM}</td><td>AlbumList
     *                            <span class="japanese">(アルバムリスト)</span></td></tr>
     *                            <tr><td>{@link CategoryKind#ARTIST}</td><td>ArtistList
     *                            <span class="japanese">(アーティストリスト)</span></td></tr>
     *                            <tr><td>{@link CategoryKind#PLAYLIST}</td><td>PlayList
     *                            <span class="japanese">(プレイリスト)</span></td></tr>
     *                            <tr><td>{@link CategoryKind#SONG}</td><td>SongList
     *                            <span class="japanese">(ソングリスト)</span></td></tr>
     *                            <tr><td>{@link CategoryKind#GENRE}</td><td>GenreList
     *                            <span class="japanese">(ジャンルリスト)</span></td></tr>
     *                            </table>
     */
    CategoryKeywordSearchToken(@NonNull StorageVolumeInfo.Id storageVolumeInfoId,
                               @NonNull CategoryListItem.Id categoryListItemId,
                               @CategoryKind int categoryKind) {
        mStorageVolumeInfoId = storageVolumeInfoId;
        mCategoryListItemId = categoryListItemId;
        mCategoryKind = categoryKind;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CategoryKeywordSearchToken that = (CategoryKeywordSearchToken) o;
        return mCategoryKind == that.mCategoryKind
            && Objects.equals(mStorageVolumeInfoId, that.mStorageVolumeInfoId)
            && Objects.equals(mCategoryListItemId, that.mCategoryListItemId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {

        return Objects.hash(mStorageVolumeInfoId, mCategoryListItemId, mCategoryKind);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "CategoryKeywordSearchToken{"
            + "mStorageVolumeInfoId=" + mStorageVolumeInfoId
            + ", mCategoryListItemId=" + mCategoryListItemId
            + ", mCategoryKind=" + mCategoryKind
            + '}';
    }

    /**
     * Return StorageVolumeInfoId.
     *
     * @return StorageVolumeInfoId
     */
    @NonNull
    StorageVolumeInfo.Id getStorageVolumeInfoId() {
        return mStorageVolumeInfoId;
    }

    /**
     * Return CategoryListItemId.
     *
     * @return CategoryListItemId
     */
    @NonNull
    CategoryListItem.Id getCategoryListItemId() {
        return mCategoryListItemId;
    }

    /**
     * Return CategoryKind.
     *
     * @return CategoryKind
     */
    @CategoryKind int getCategoryKind() {
        return mCategoryKind;
    }
}
