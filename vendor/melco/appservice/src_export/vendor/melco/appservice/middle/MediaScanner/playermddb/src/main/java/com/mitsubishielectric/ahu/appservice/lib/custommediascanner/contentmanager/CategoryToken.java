/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * It is information that uniquely identifies a category.
 *
 * <p class="japanese">カテゴリを一意に識別する情報である。
 */
class CategoryToken {

    // StorageVolumeのID
    @NonNull
    private final StorageVolumeInfo.Id mStorageVolumeInfoId;

    // カテゴリID
    @NonNull
    private final CategoryListItem.Id mCategoryListItemId;

    // カテゴリ種別
    @CategoryKind
    private final int mCategoryKind;

    /**
     * Constructor.
     *
     * @param storageVolumeInfoId StorageVolumeのID
     * @param categoryListItemId カテゴリID
     * @param categoryKind カテゴリ種別
     */
    CategoryToken(
            @NonNull StorageVolumeInfo.Id storageVolumeInfoId,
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
        CategoryToken categoryToken = (CategoryToken) o;
        return mStorageVolumeInfoId == categoryToken.mStorageVolumeInfoId
                && mCategoryListItemId == categoryToken.mCategoryListItemId
                && mCategoryKind == categoryToken.mCategoryKind;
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
        return "Token{"
                + "mStorageVolumeInfoId=" + mStorageVolumeInfoId
                + ", mCategoryListItemId=" + mCategoryListItemId
                + ", mCategoryKind=" + mCategoryKind
                + '}';
    }
}
