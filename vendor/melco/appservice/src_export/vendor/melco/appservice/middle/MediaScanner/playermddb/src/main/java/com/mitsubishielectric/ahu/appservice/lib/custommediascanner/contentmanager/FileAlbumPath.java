/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

/**
 * Provide CoverArtScan's target Album and File information to acquire CoverArt.
 *
 * <p class="japanese">CoverArtScan対象となるAlbumとCoverArtを取得するFile情報を提供する。
 *
 * <p><b>Do not call this from others than MDDBPlayer.</b>
 *
 * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
 */
public class FileAlbumPath {
    @NonNull
    private FolderFileListItem.Id mFileId;   // Fileを一意に特定するID
    private long mAlbumId;                  // Albumを一意に特定するID
    @NonNull
    private String mPath;  // FileのFull Path

    /**
     * Constructor.
     *
     * @param fileId  Fileを一意に特定するID
     * @param albumId Fileを一意に特定するID
     * @param path    FileのFull Path
     */
    FileAlbumPath(@NonNull FolderFileListItem.Id fileId, long albumId, @NonNull String path) {
        this.mFileId = fileId;
        this.mAlbumId = albumId;
        this.mPath = path;
    }

    /**
     * IDを返却する.
     *
     * @return ID
     */
    public FolderFileListItem.Id getFileId() {
        return mFileId;
    }

    /**
     * IDを返却する.
     *
     * @return ID
     */
    public long getAlbumId() {
        return mAlbumId;
    }

    /**
     * Full Pathを返却する.
     *
     * @return Full Path
     */
    public String getPath() {
        return mPath;
    }
}
