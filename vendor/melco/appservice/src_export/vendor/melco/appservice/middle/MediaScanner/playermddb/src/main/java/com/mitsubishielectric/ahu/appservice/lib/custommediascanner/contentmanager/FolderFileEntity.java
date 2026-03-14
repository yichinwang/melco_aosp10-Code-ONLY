/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

class FolderFileEntity {
    private int mFolderFileId;
    private Long mParentFolderFileId;
    private @FolderFileKind int mFolderFileKind;
    private @NonNull String mName;
    private @Nullable String mNamePinyinFull;
    private @Nullable String mNamePinyinInitial;
    private long mModDate;
    private long mFileSize;
    private String mPathWithoutMountPath;
    private @DiffScanStatus int mDiffScanStatus;

    /**
     * Constructor.
     *
     * @param parentFolderFileId   親フォルダID
     * @param folderFileKind       Folder/File種別
     * @param name                 Folder/File名
     * @param namePinyinFull       Folder/File名(PINYIN表記)
     * @param namePinyinInitial    Folder/File名(PINYIN頭文字表記)
     * @param modDate              更新日
     * @param fileSize             ファイルサイズ
     * @param pathWithoutMountPath ファイルパス(マウントパス除く)
     * @param diffScanStatus       差分スキャン状態
     */
    FolderFileEntity(@Nullable Long parentFolderFileId,
                     @FolderFileKind int folderFileKind,
                     @NonNull String name,
                     @Nullable String namePinyinFull,
                     @Nullable String namePinyinInitial,
                     long modDate,
                     long fileSize,
                     @NonNull String pathWithoutMountPath,
                     @DiffScanStatus int diffScanStatus) {
        this.mParentFolderFileId = parentFolderFileId;
        this.mFolderFileKind = folderFileKind;
        this.mName = name;
        this.mNamePinyinFull = namePinyinFull;
        this.mNamePinyinInitial = namePinyinInitial;
        this.mModDate = modDate;
        this.mFileSize = fileSize;
        this.mPathWithoutMountPath = pathWithoutMountPath;
        this.mDiffScanStatus = diffScanStatus;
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

        FolderFileEntity that = (FolderFileEntity) o;

        return mFolderFileId == that.mFolderFileId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return mFolderFileId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "FolderFileEntity{"
            + "mFolderFileId=" + mFolderFileId
            + ", mParentFolderFileId=" + mParentFolderFileId
            + ", mFolderFileKind=" + mFolderFileKind
            + ", mName='" + mName + '\''
            + ", mNamePinyinFull='" + mNamePinyinFull + '\''
            + ", mNamePinyinInitial='" + mNamePinyinInitial + '\''
            + ", mModDate=" + mModDate
            + ", mFileSize=" + mFileSize
            + ", mPathWithoutMountPath='" + mPathWithoutMountPath + '\''
            + ", mDiffScanStatus=" + mDiffScanStatus
            + "}";
    }

    int getFolderFileId() {
        return mFolderFileId;
    }

    void setFolderFileId(int folderFileId) {
        this.mFolderFileId = folderFileId;
    }

    Long getParentFolderFileId() {
        return mParentFolderFileId;
    }

    int getFolderFileKind() {
        return mFolderFileKind;
    }

    @NonNull String getName() {
        return mName;
    }

    @Nullable String getNamePinyinFull() {
        return mNamePinyinFull;
    }

    @Nullable String getNamePinyinInitial() {
        return mNamePinyinInitial;
    }

    long getModDate() {
        return mModDate;
    }

    long getFileSize() {
        return mFileSize;
    }

    String getPathWithoutMountPath() {
        return mPathWithoutMountPath;
    }

    int getDiffScanStatus() {
        return mDiffScanStatus;
    }

    void setDiffScanStatus(@DiffScanStatus int scanStatus) {
        this.mDiffScanStatus = scanStatus;
    }
}
