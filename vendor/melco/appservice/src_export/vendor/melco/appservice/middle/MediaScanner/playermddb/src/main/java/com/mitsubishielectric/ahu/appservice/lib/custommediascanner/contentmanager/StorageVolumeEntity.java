/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

class StorageVolumeEntity {
    @NonNull
    private StorageVolumeInfo.Id mVolumeId;
    private long mLastInsertedDate;

    private StorageVolumeInfo mStorageVolumeInfo;
    private @MountStatus int mMountStatus;
    private ScanInfo mScanInfo;
    private ContentInfo mFolderFileContentInfo;
    private ContentInfo mMetaDataContentInfo;
    private ContentInfo mCoverArtContentInfo;

    /**
     * StorageVolumeEntityビルダー用コンストラクタ.
     *
     * @param builder StorageVolumeEntityビルダー
     */
    StorageVolumeEntity(Builder builder) {
        this.mVolumeId = builder.mVolumeId;
        this.mLastInsertedDate = builder.mLastInsertedDate;
        this.mStorageVolumeInfo = builder.mStorageVolumeInfo;
        this.mMountStatus = builder.mMountStatus;
        this.mScanInfo = builder.mScanInfo;
        this.mFolderFileContentInfo = builder.mFolderFileContentInfo;
        this.mMetaDataContentInfo = builder.mMetaDataContentInfo;
        this.mCoverArtContentInfo = builder.mCoverArtContentInfo;
    }

    StorageVolumeEntity(@NonNull StorageVolumeInfo.Id volumeId, long lastInsertedDate) {
        this.mVolumeId = volumeId;
        this.mLastInsertedDate = lastInsertedDate;
    }

    @NonNull
    StorageVolumeInfo.Id getVolumeId() {
        return mVolumeId;
    }

    long getLastInsertedDate() {
        return mLastInsertedDate;
    }

    void setLastInsertedDate(long lastInsertedDate) {
        this.mLastInsertedDate = lastInsertedDate;
    }

    StorageVolumeInfo getStorageVolumeInfo() {
        return mStorageVolumeInfo;
    }

    void setStorageVolumeInfo(@NonNull StorageVolumeInfo storageVolumeInfo) {
        this.mStorageVolumeInfo = storageVolumeInfo;
    }

    ScanInfo getScanInfo() {
        return mScanInfo;
    }

    void setScanInfo(@NonNull ScanInfo scanInfo) {
        this.mScanInfo = scanInfo;
    }

    ContentInfo getContentInfo(@ContentKind int contentKind) {
        switch (contentKind) {
            case ContentKind.FOLDERFILE: {
                return mFolderFileContentInfo;
            }
            case ContentKind.METADATA: {
                return mMetaDataContentInfo;
            }
            case ContentKind.COVERART: {
                return mCoverArtContentInfo;
            }
            default: {
                return new ContentInfo(ContentKind.FOLDERFILE);
            }
        }
    }

    void setContentInfo(@ContentKind int contentKind, @NonNull ContentInfo contentInfo) {
        switch (contentKind) {
            case ContentKind.FOLDERFILE: {
                mFolderFileContentInfo = contentInfo;
                break;
            }
            case ContentKind.METADATA: {
                mMetaDataContentInfo = contentInfo;
                break;
            }
            case ContentKind.COVERART: {
                mCoverArtContentInfo = contentInfo;
                break;
            }
            default: {
                break;
            }
        }
    }

    @MountStatus int getMountStatus() {
        return mMountStatus;
    }

    void setMountStatus(@MountStatus int mountStatus) {
        this.mMountStatus = mountStatus;
    }

    static class Builder {
        private StorageVolumeInfo.Id mVolumeId;
        private long mLastInsertedDate;
        private StorageVolumeInfo mStorageVolumeInfo;
        private @MountStatus int mMountStatus;
        private ScanInfo mScanInfo;
        private ContentInfo mFolderFileContentInfo;
        private ContentInfo mMetaDataContentInfo;
        private ContentInfo mCoverArtContentInfo;

        public Builder volumeId(StorageVolumeInfo.Id volumeId) {
            this.mVolumeId = volumeId;
            return this;
        }

        public Builder lastInsertedData(long lastInsertedDate) {
            this.mLastInsertedDate = lastInsertedDate;
            return this;
        }

        public Builder storageVolumeInfo(@NonNull StorageVolumeInfo storageVolumeInfo) {
            this.mStorageVolumeInfo = storageVolumeInfo;
            return this;
        }

        public Builder mountStatus(int mountStatus) {
            this.mMountStatus = mountStatus;
            return this;
        }

        public Builder scanInfo(@NonNull ScanInfo scanInfo) {
            this.mScanInfo = scanInfo;
            return this;
        }

        public Builder folderFileContentInfo(@NonNull ContentInfo contentInfo) {
            this.mFolderFileContentInfo = contentInfo;
            return this;
        }

        public Builder metaDataContentInfo(@NonNull ContentInfo contentInfo) {
            this.mMetaDataContentInfo = contentInfo;

            return this;
        }

        public Builder coverArtContentInfo(@NonNull ContentInfo contentInfo) {
            this.mCoverArtContentInfo = contentInfo;
            return this;
        }

        StorageVolumeEntity build() {
            if (mVolumeId == null
                || mStorageVolumeInfo == null
                || mScanInfo == null
                || mFolderFileContentInfo == null
                || mMetaDataContentInfo == null
                || mCoverArtContentInfo == null) {
                throw new NullPointerException();
            }
            return new StorageVolumeEntity(this);
        }
    }
}
