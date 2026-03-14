/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

/**
 * Created by c2465 on 2018/07/19.
 */

class NarrowDownCondition {
    long mId;
    @CategoryKind int mCategoryKind;

    /**
     * Constructor.
     *
     * @param id アイテムID
     * @param categoryKind アイテムカテゴリ種別
     */
    NarrowDownCondition(long id, int categoryKind) {
        this.mId = id;
        this.mCategoryKind = categoryKind;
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

        NarrowDownCondition that = (NarrowDownCondition) o;

        return mId == that.mId && mCategoryKind == that.mCategoryKind;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        int result = (int) (mId ^ (mId >>> 32));
        result = 31 * result + mCategoryKind;
        return result;
    }

    /**
     * アイテムID取得.
     *
     * @return アイテムID
     */
    long getId() {
        return mId;
    }

    /**
     * アイテムカテゴリ種別取得.
     *
     * @return アイテムカテゴリ種別
     */
    int getCategoryKind() {
        return mCategoryKind;
    }
}
