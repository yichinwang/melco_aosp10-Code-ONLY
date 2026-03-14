/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

import java.util.Objects;

public class FolderFileKeywordSearchToken {
    @NonNull
    private final StorageVolumeInfo.Id mStorageVolumeInfoId;
    @NonNull
    private final FolderFileListItem.Id mFolderFileListItemId;
    @FolderFileKeywordSearchType
    private final int mType;

    /**
     * Constructor.
     *
     * @param storageVolumeInfoId  which has acquisition target list. Not {@code null}.
     *                             <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param folderFileListItemId Parent item ID which has acquisition target list under its control. Not {@code null}.
     *                             <span class="japanese">(取得対象リストを配下に持つ親アイテムのID。非{@code null}。)</span>
     * @param type                 Specified Folder/File list or All Song list.
     *                             <span class="japanese">(Folder/Fileリスト、あるいはAll Songリストを指定)</span>
     */
    FolderFileKeywordSearchToken(@NonNull StorageVolumeInfo.Id storageVolumeInfoId,
                                 @NonNull FolderFileListItem.Id folderFileListItemId,
                                 @FolderFileKeywordSearchType int type) {
        mStorageVolumeInfoId = storageVolumeInfoId;
        mFolderFileListItemId = folderFileListItemId;
        mType = type;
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
        FolderFileKeywordSearchToken that = (FolderFileKeywordSearchToken) o;
        return mType == that.mType
            && Objects.equals(mStorageVolumeInfoId, that.mStorageVolumeInfoId)
            && Objects.equals(mFolderFileListItemId, that.mFolderFileListItemId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {

        return Objects.hash(mStorageVolumeInfoId, mFolderFileListItemId, mType);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "FolderFileKeywordSearchToken{"
            + "mStorageVolumeInfoId=" + mStorageVolumeInfoId
            + ", mFolderFileListItemId=" + mFolderFileListItemId
            + ", mType=" + mType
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
     * Return FolderFileListItemId.
     *
     * @return FolderFileListItemId
     */
    @NonNull
    FolderFileListItem.Id getFolderFileListItemId() {
        return mFolderFileListItemId;
    }

    /**
     * Return whether the FolderFileKeywordSearchToken is Specified Folder/File list or All Song list.
     *
     * @return mType
     */
    @FolderFileKeywordSearchType
    int getType() {
        return mType;
    }
}
