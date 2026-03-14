/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

class PlaylistFileEntity {
    private int mPlaylistFileId;
    private long mModDate;
    private String mPathWithoutMountPath;
    private @DiffScanStatus int mDiffScanStatus;

    /**
     * Constructor.
     *
     * @param modDate 更新日
     * @param pathWithoutMountPath ファイルパス(マウントパス除く)
     * @param diffScanStatus スキャン状態
     */
    PlaylistFileEntity(
                            long modDate,
                            @NonNull String pathWithoutMountPath,
                            int diffScanStatus) {
        this.mModDate = modDate;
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

        PlaylistFileEntity that = (PlaylistFileEntity) o;

        return mPlaylistFileId == that.mPlaylistFileId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return mPlaylistFileId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "PlaylistFileEntity{"
                + "mPlaylistFileId=" + mPlaylistFileId
                + ", mModDate=" + mModDate
                + ", mPathWithoutMountPath='" + mPathWithoutMountPath + '\''
                + ", mDiffScanStatus=" + mDiffScanStatus
                + "}";
    }

    int getPlaylistFileId() {
        return mPlaylistFileId;
    }

    void setPlaylistFileId(int playlistFileId) {
        this.mPlaylistFileId = playlistFileId;
    }


    long getModDate() {
        return mModDate;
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
