/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.graphics.Bitmap;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.util.List;

/**
 * Interface for registering media content information.
 *
 * <p class="japanese">メディアコンテンツを登録するためのインターフェース。
 *
 * <p><b>Do not call this from others than MDDBPlayer.</b>
 *
 * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
 */
public interface ContentRegister {

    /**
     * Register the specified volume when it is not registered.
     *
     * @param volumeId   Id of the volume.
     * @param volumeName Name of the volume.
     * @param mediaKind  Media type of the volume.
     * @param mountPath  Mount path of the volume.
     * @param portNo     Port Number of the volume.
     * @param serialNo   Serial Number of the volume.
     * @return 前回シャットダウン時にスキャン中か否か
     */
    @AddVolumeResult int addVolume(@NonNull String volumeId,
                                   @NonNull String volumeName,
                                   @MediaKind int mediaKind,
                                   @NonNull String mountPath,
                                   @NonNull String portNo,
                                   @NonNull String serialNo);

    /**
     * Notify volume with {@code volumeId} is mounted.
     *
     * @param volumeId Id of the volume.
     */
    void removeVolume(@NonNull String volumeId);

    /**
     * Update the current scan status of the specified Volume.
     *
     * @param volumeId   ID of the Volume whose state is updated
     * @param scanStatus Scan status of the specified volume.
     */
    void updateScanStatus(@NonNull String volumeId, @ScanStatus int scanStatus);

    /**
     * Update the current scan comlete of the specified Volume.
     *
     * @param volumeId    ID of the Volume whose state is updated
     * @param contentKind contentKind Kind of content
     */
    void updateUnScannedContentToNotExist(@NonNull String volumeId, @ContentKind int contentKind);

    /**
     * Update the maximum overrun information of content analysis.
     *
     * @param volumeId                 ID of the Volume whose state is updated
     * @param isContentNumLimitReached maximum overrun information of content analysis.
     */
    void updateIsContentNumLimitReached(@NonNull String volumeId, boolean isContentNumLimitReached);

    /**
     * Update Folder/File contents for one folder.
     *
     * @param volumeId           ID of the Volume whose Folder/File contents are updated
     * @param folderFileContents Folder/File contents to update
     * @return Success/Failure/MaxMddbData
     */
    @RegistResult int addFolderFileContents(@NonNull String volumeId,
                                            @NonNull List<FolderFileContent> folderFileContents,
                                            boolean isContentNumLimitReached);

    /**
     * Playlistを登録する.
     *
     * @param volumeId                  登録するPlaylistを持つVolumeのID
     * @param playlistName              Playlist名称
     * @param playlistNamePinyinFull    Playlist名称(PINYIN表記)
     * @param playlistNamePinyinInitial Playlist名称(PINYIN頭文字表記)
     * @param playlistEntryIds          PlaylistエントリのTrackId一覧
     * @param playlistFileId            PlaylistファイルのID
     * @param scanStatus                登録対象Playlistの差分スキャン状態
     * @return Success/Failure/MaxMddbData
     */
    @RegistResult int addPlaylistContent(@NonNull String volumeId,
                                         @NonNull String playlistName,
                                         @Nullable String playlistNamePinyinFull,
                                         @Nullable String playlistNamePinyinInitial,
                                         @NonNull List<Long> playlistEntryIds,
                                         long playlistFileId,
                                         @DiffScanStatus int scanStatus);

    /**
     * MetaDataを登録する.
     *
     * @param volumeId         MetaDataスキャン対象Fileを持つVolumeのID
     * @param metaDataContents 登録するMetaDataの一覧
     * @return Success/Failure/MaxMddbData
     */
    @RegistResult int addMetaDataContents(@NonNull String volumeId, @NonNull List<MetaDataContent> metaDataContents);

    /**
     * MetaDataスキャンする対象となるFile数を返却する.
     * addFolderFileContentにてフォルダファイル情報を登録した後に実行されることを期待する.
     *
     * @param volumeId MetaDataスキャン対象のFileを保持するVolumeのID
     * @return File数
     */
    int findFileNumForMetaDataScan(@NonNull String volumeId);

    /**
     * MetaDataスキャンする対象となるFileのFull Path情報一覧を返却する.
     * addFolderFileContentにてフォルダファイル情報を登録した後に実行されることを期待する.
     *
     * @param volumeId MetaDataスキャン対象Fileを持つVolumeのID
     * @param offset   返却するリストの開始位置.0オリジン.
     * @param limit    返却するリストの件数.
     * @return Full Pathリスト
     */
    List<FilePath> findFilePathsForMetaDataScan(@NonNull String volumeId, int offset, int limit);

    /**
     * 指定File Path(マウントパス除く)のTrackIDを返却する.
     *
     * @param volumeId                 VolumeのID
     * @param filePathWithoutMountPath 指定File Path(マウントパス除く)
     * @return 指定File PathがDBに登録済み : 1以上, 未登録 : 0
     */
    long findTrackIdByFilePathWithoutMountPath(@NonNull String volumeId, @NonNull String filePathWithoutMountPath);

    /**
     * CoverArtスキャン対象となるファイルパスを返却する.
     *
     * @param volumeId MetaDataスキャン対象Fileを持つVolumeのID
     * @return Full Pathリスト
     */
    List<FileAlbumPath> findFilePathListOfFirstTrackInAlbum(@NonNull String volumeId);

    /**
     * AlbumCoverArtを更新する.
     *
     * @param volumeId     MetaDataスキャン対象Fileを持つVolumeのID
     * @param albumId      アルバムID.
     * @param folderFileId カバーアート取得元のFileID.
     * @param coverArtData カバーアートデータ.
     * @return Success/Failure
     */
    @RegistResult int updateAlbumCoverArt(@NonNull String volumeId,
                                          long albumId,
                                          long folderFileId,
                                          Bitmap coverArtData);

    /**
     * PlaylistFileを登録する.
     *
     * @param volumeId 登録するPlaylistFileを持つVolumeのID
     * @param files    Playlistファイルリスト
     * @return Success/Failure
     */
    boolean addPlaylistFileContent(@NonNull String volumeId, @NonNull List<File> files);

    /**
     * Playlistスキャンする対象となるファイルのパス情報を返却する.
     *
     * @param volumeId 登録するPlaylistFileを持つVolumeのID
     * @param offset   返却するリストの開始位置.0オリジン.
     * @param limit    返却するリストの件数.
     * @return Full Pathリスト
     */
    List<PlaylistFilePath> findFilePathsListForPlaylistScan(@NonNull String volumeId, int offset, int limit);

    /**
     * 差分スキャンによる削除ファイルの調整(FolderFileScan実施後).
     *
     * @param volumeId 差分スキャンを行うVolumeのID
     */
    void deleteContentInfoAfterFolderFileScan(@NonNull String volumeId);

    /**
     * 差分スキャンによる削除ファイルの調整(MetaDataScan実施後).
     *
     * @param volumeId 差分スキャンを行うVolumeのID
     */
    void deleteContentInfoAfterMetaDataScan(@NonNull String volumeId);

    /**
     * システムリセット.
     * DBを初期化する.
     */
    void systemReset();

    /**
     * スキャンステータス取得.
     *
     * @param volumeId ボリュームID
     * @return スキャンステータス
     */
    int getScanStatus(@NonNull String volumeId);
}
