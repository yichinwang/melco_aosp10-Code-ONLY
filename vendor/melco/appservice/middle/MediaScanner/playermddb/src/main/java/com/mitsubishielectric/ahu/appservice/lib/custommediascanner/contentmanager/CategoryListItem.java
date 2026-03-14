/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Provide information on items to be displayed in the category list.
 *
 * <p class="japanese">カテゴリリストに表示するアイテムの情報を提供する。
 */
public class CategoryListItem {

    @NonNull private String mCoverArtPath;
    @NonNull private Id mId;
    @NonNull private String mTitle;

    /**
     * Constructor.
     *
     * @param id           ID of CategoryListItem
     * @param title        Title of CategoryListItem
     * @param coverArtPath CoverArtPath of CategoryListItem
     */
    CategoryListItem(@NonNull CategoryListItem.Id id, @NonNull String title, @NonNull String coverArtPath) {
        this.mId = id;
        this.mTitle = title;
        this.mCoverArtPath = coverArtPath;
    }

    /**
     * Return CoverArtPath.
     *
     * <p class="japanese">カバーアートパスを返却する。
     *
     * @return CoverArtPath. Not {@code null}. <font color="#aaaaaa">(カバーアートパス。非{@code null}。)</font>
     */
    public @NonNull String getCoverArtPath() {
        return mCoverArtPath;
    }

    /**
     * Return ID.
     *
     * <p class="japanese">IDを返却する。
     *
     * @return ID. Not {@code null}.  <font color="#aaaaaa">(ID。非{@code null}。)</font>
     */
    public @NonNull Id getId() {
        return mId;
    }

    /**
     * Return Title.
     *
     * <p class="japanese">タイトルを返却する。
     *
     * @return Title. Not {@code null}.  <font color="#aaaaaa">(タイトル。非{@code null}。)</font>
     */
    public @NonNull String getTitle() {
        return mTitle;
    }

    /**
     * ID that uniquely identifies the CategoryListItem.
     *
     * <p class="japanese">CategoryListItemを一意に識別するID。
     */
    public static class Id implements Serializable {
        /**
         * Serial version UID.
         *
         * <p class="japanese">シリアルバージョンUID
         */
        private static final long serialVersionUID = 1L;
        private @CategoryKind int mCategoryKind1;
        private @CategoryKind int mCategoryKind2;
        private @CategoryKind int mCategoryKind3;
        private @CategoryKind int mCategoryKind4;
        private long mId1;
        private long mId2;
        private long mId3;
        private long mId4;

        /**
         * Constructor.
         */
        Id() {
            mCategoryKind1 = CategoryKind.UNKNOWN;
            mCategoryKind2 = CategoryKind.UNKNOWN;
            mCategoryKind3 = CategoryKind.UNKNOWN;
            mCategoryKind4 = CategoryKind.UNKNOWN;
            mId1 = 0;
            mId2 = 0;
            mId3 = 0;
            mId4 = 0;
        }

        /**
         * Constructor.
         *
         * @param id1           第1階層のアイテムID
         * @param categoryKind1 第1階層のカテゴリ種別
         */
        Id(long id1, @CategoryKind int categoryKind1) {
            mCategoryKind1 = categoryKind1;
            mCategoryKind2 = CategoryKind.UNKNOWN;
            mCategoryKind3 = CategoryKind.UNKNOWN;
            mCategoryKind4 = CategoryKind.UNKNOWN;
            mId1 = id1;
            mId2 = 0;
            mId3 = 0;
            mId4 = 0;
        }

        /**
         * Constructor.
         *
         * @param id1           第1階層のアイテムID
         * @param categoryKind1 第1階層のカテゴリ種別
         * @param id2           第2階層のアイテムID
         * @param categoryKind2 第2階層のカテゴリ種別
         */
        Id(
            long id1,
            @CategoryKind int categoryKind1,
            long id2,
            @CategoryKind int categoryKind2) {
            mCategoryKind1 = categoryKind1;
            mCategoryKind2 = categoryKind2;
            mCategoryKind3 = CategoryKind.UNKNOWN;
            mCategoryKind4 = CategoryKind.UNKNOWN;
            mId1 = id1;
            mId2 = id2;
            mId3 = 0;
            mId4 = 0;
        }

        /**
         * Constructor.
         *
         * @param id1           第1階層のアイテムID
         * @param categoryKind1 第1階層のカテゴリ種別
         * @param id2           第2階層のアイテムID
         * @param categoryKind2 第2階層のカテゴリ種別
         * @param id3           第3階層のアイテムID
         * @param categoryKind3 第3階層のカテゴリ種別
         */
        Id(
            long id1,
            @CategoryKind int categoryKind1,
            long id2,
            @CategoryKind int categoryKind2,
            long id3,
            @CategoryKind int categoryKind3) {
            mCategoryKind1 = categoryKind1;
            mCategoryKind2 = categoryKind2;
            mCategoryKind3 = categoryKind3;
            mCategoryKind4 = CategoryKind.UNKNOWN;
            mId1 = id1;
            mId2 = id2;
            mId3 = id3;
            mId4 = 0;
        }

        /**
         * Constructor.
         *
         * @param id1           第1階層のアイテムID
         * @param categoryKind1 第1階層のカテゴリ種別
         * @param id2           第2階層のアイテムID
         * @param categoryKind2 第2階層のカテゴリ種別
         * @param id3           第3階層のアイテムID
         * @param categoryKind3 第3階層のカテゴリ種別
         * @param id4           第4階層のアイテムID
         * @param categoryKind4 第4階層のカテゴリ種別
         */
        Id(
            long id1,
            @CategoryKind int categoryKind1,
            long id2,
            @CategoryKind int categoryKind2,
            long id3,
            @CategoryKind int categoryKind3,
            long id4,
            @CategoryKind int categoryKind4) {
            mCategoryKind1 = categoryKind1;
            mCategoryKind2 = categoryKind2;
            mCategoryKind3 = categoryKind3;
            mCategoryKind4 = categoryKind4;
            mId1 = id1;
            mId2 = id2;
            mId3 = id3;
            mId4 = id4;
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
            Id id = (Id) o;
            return mCategoryKind1 == id.mCategoryKind1
                && mCategoryKind2 == id.mCategoryKind2
                && mCategoryKind3 == id.mCategoryKind3
                && mCategoryKind4 == id.mCategoryKind4
                && mId1 == id.mId1
                && mId2 == id.mId2
                && mId3 == id.mId3
                && mId4 == id.mId4;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public int hashCode() {

            return Objects.hash(mCategoryKind1, mCategoryKind2, mCategoryKind3, mCategoryKind4, mId1, mId2, mId3, mId4);
        }

        /**
         * 各階層のカテゴリ種別リストの取得.
         *
         * @return 各階層のカテゴリ種別リスト
         */
        @CategoryKind
        List<Integer> getCategories() {
            @CategoryKind List<Integer> list = new ArrayList<>();
            list.add(mCategoryKind1);
            list.add(mCategoryKind2);
            list.add(mCategoryKind3);
            list.add(mCategoryKind4);
            return list;
        }

        /**
         * 各階層のIDリストの取得.
         *
         * @return 各階層のIDリスト
         */
        List<Long> getIds() {
            List<Long> list = new ArrayList<>();
            list.add(mId1);
            list.add(mId2);
            list.add(mId3);
            list.add(mId4);
            return list;
        }

        /**
         * 当アイテムの階層移動パスの取得.
         *
         * @return 階層移動パス
         */
        List<NarrowDownCondition> getNarrowDownConditions() {
            List<NarrowDownCondition> narrowDownConditions = new ArrayList<>();
            narrowDownConditions.add(new NarrowDownCondition(mId1, mCategoryKind1));
            narrowDownConditions.add(new NarrowDownCondition(mId2, mCategoryKind2));
            narrowDownConditions.add(new NarrowDownCondition(mId3, mCategoryKind3));
            narrowDownConditions.add(new NarrowDownCondition(mId4, mCategoryKind4));
            return narrowDownConditions;
        }
    }
}
