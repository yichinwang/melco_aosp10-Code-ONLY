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
public class FileListItem {
    private @NonNull FolderFileListItem.Id mFolderFileListItemId;     // Fileを一意に特定するID

    private @NonNull String mPathWithoutMountPath;                   //ファイルパス（マウントパス除去）

    private @DiffScanStatus int mDiffScanStatus;                    //差分スキャン状態

    /**
     * コンストラクタ.
     *
     * @param folderFileListItemId Fileを一意に特定するID
     * @param pathWithoutMountPath ファイルパス（マウントパス除去）
     * @param diffScanStatus       差分スキャン状態
     */
    FileListItem(@NonNull FolderFileListItem.Id folderFileListItemId,
                 @NonNull String pathWithoutMountPath,
                 @DiffScanStatus int diffScanStatus) {
        this.mFolderFileListItemId = folderFileListItemId;
        this.mPathWithoutMountPath = pathWithoutMountPath;
        this.mDiffScanStatus = diffScanStatus;
    }

    /**
     * Folder/File ID取得.
     *
     * @return Folder/File ID
     */
    public @NonNull FolderFileListItem.Id getFolderFileListItemId() {
        return mFolderFileListItemId;
    }

    /**
     * File Path(マウントパス除く)取得.
     *
     * @return File Path(マウントパス除く)
     */
    public @NonNull String getPathWithoutMountPath() {
        return mPathWithoutMountPath;
    }

    /**
     * 差分スキャン状態取得.
     *
     * @return 差分スキャン状態
     */
    @DiffScanStatus
    public int getDiffScanStatus() {
        return mDiffScanStatus;
    }
}




