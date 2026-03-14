/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

/**
 * Provide information on a file to be scanned.
 *
 * <p class="japanese">MetaDataScan対象となるFile情報を提供する。
 *
 * <p><b>Do not call this from others than MDDBPlayer.</b>
 *
 * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
 */
public class FilePath {
    @NonNull
    private FolderFileListItem.Id mId;   // Fileを一意に特定するID
    @NonNull
    private String mPath;                // FileのFull Path

    private @DiffScanStatus int mDiffScanStatus;   //差分スキャン状態

    /**
     * Constructor.
     *
     * @param id             Fileを一意に特定するID
     * @param path           FileのFull Path
     * @param diffScanStatus 差分スキャン状態
     */
    FilePath(@NonNull FolderFileListItem.Id id, @NonNull String path, int diffScanStatus) {
        this.mId = id;
        this.mPath = path;
        this.mDiffScanStatus = diffScanStatus;
    }

    /**
     * IDを返却する.
     *
     * @return ID
     */
    public FolderFileListItem.Id getId() {
        return mId;
    }

    /**
     * Full Pathを返却する.
     *
     * @return Full Path
     */
    public String getPath() {
        return mPath;
    }

    /**
     * 差分スキャン状態を返却する.
     *
     * @return 差分スキャン状態
     */
    public int getDiffScanStatus() {
        return mDiffScanStatus;
    }
}

