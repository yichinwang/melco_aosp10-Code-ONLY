/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

/**
 * Provide information on a playlist file to be scanned.
 *
 * <p class="japanese">PlaylistScan対象となるFile情報を提供する。
 *
 * <p><b>Do not call this from others than MDDBPlayer.</b>
 *
 * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
 */
public class PlaylistFileItem {
    private long mPlaylistFileId;     // Fileを一意に特定するID
    private @NonNull String mPathWithoutMountPath;                   //ファイルパス（マウントパス除去）

    private @DiffScanStatus int mDiffScanStatus;                    //差分スキャン状態

    /**
     * コンストラクタ.
     *
     * @param playlistFileId       Fileを一意に特定するID
     * @param pathWithoutMountPath ファイルパス（マウントパス除去）
     * @param diffScanStatus       差分スキャン状態
     */
    PlaylistFileItem(long playlistFileId, @NonNull String pathWithoutMountPath, int diffScanStatus) {
        this.mPlaylistFileId = playlistFileId;
        this.mPathWithoutMountPath = pathWithoutMountPath;
        this.mDiffScanStatus = diffScanStatus;

    }

    /**
     * PlaylistFile ID取得.
     *
     * @return PlaylistFile ID
     */
    public long getPlaylistFileId() {
        return mPlaylistFileId;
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
     * 差分スキャン状態    取得.
     *
     * @return 差分スキャン状態
     */
    @DiffScanStatus
    public int getDiffScanStatus() {
        return mDiffScanStatus;
    }
}




