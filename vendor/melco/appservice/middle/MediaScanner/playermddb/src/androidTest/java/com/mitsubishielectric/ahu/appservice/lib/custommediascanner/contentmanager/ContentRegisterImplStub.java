/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.graphics.Bitmap;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.test.InstrumentationRegistry;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ContentRegisterImplStub implements ContentRegister {

    private static final String ROOT_DIR = InstrumentationRegistry.getTargetContext().getFilesDir().getPath();
    public ArrayList<MetaDataContent> m_metaDataContents = new ArrayList<>();
    public ArrayList<FolderFileContent> mFolderList = new ArrayList<>();
    public ArrayList<FolderFileContent> mFileList = new ArrayList<>();
    public ArrayList<MetaDataAlbumEntityStub> mMetaDataAlbumEntity = new ArrayList<>();
    public ArrayList<MetaDataAlbumEntityStub> mMetaDataAlbumResult = new ArrayList<>();
    public ArrayList<Bitmap> mBitmap = new ArrayList<>();

    public boolean mContentNumLimitReached = false;
    public @ScanStatus int mScanStatus = ScanStatus.UNEXECUTE;
    public boolean mRetAddFolderFileContents = true;
    ContentManagerImpl mContentManagerImpl = new ContentManagerImpl();

    public void setRetValAddFolderFileContents(boolean ret) {
        mRetAddFolderFileContents = ret;
    }

    public void resetParam() {
        mFolderList.clear();
        mFileList.clear();
        m_metaDataContents.clear();
        mMetaDataAlbumEntity.clear();

        mContentNumLimitReached = false;
        mRetAddFolderFileContents = true;
        mScanStatus = ScanStatus.UNEXECUTE;
    }

    @Override
    public @AddVolumeResult int addVolume(
        @NonNull String volumeId,
        @NonNull String volumeName,
        @MediaKind int mediaKind,
        @NonNull String mountPath,
        @NonNull String portNo,
        @NonNull String serialNo) {
        return AddVolumeResult.SUCCESS;
    }

    @Override
    public void removeVolume(@NonNull String volumeId) {
    }

    @Override
    public void updateScanStatus(@NonNull String volumeId, @ScanStatus int scanStatus) {
        mScanStatus = scanStatus;
    }

    @Override
    public void updateUnScannedContentToNotExist(@NonNull String volumeId, @ContentKind int contentKind) {
    }

    @Override
    public int addFolderFileContents(@NonNull String volumeId, @NonNull List<FolderFileContent> files, boolean isContentNumLimitReached) {
        if (!mRetAddFolderFileContents) {
            return RegistResult.FAILED;
        }

        for (FolderFileContent item : files) {
            if (FolderFileKind.FOLDER == item.getFolderFileKind()) {
                mFolderList.add(item);
            } else {
                mFileList.add(item);
            }
        }

        mContentNumLimitReached = isContentNumLimitReached;

        return RegistResult.SUCCESS;
    }

    @Override
    @RegistResult
    public int addPlaylistContent(@NonNull String volumeId,
                                  @NonNull String playlistName,
                                  @Nullable String playlistNamePinyinFull,
                                  @Nullable String playlistNamePinyinInitial,
                                  @NonNull List<Long> playlistEntryIds,
                                  long playlistFileId,
                                  @DiffScanStatus int scanStatus) {
        return RegistResult.FAILED;
    }

    @Override
    public int addMetaDataContents(@NonNull String volumeId, @NonNull List<MetaDataContent> metaDataContents) {

        long albumId = 1;
        for (MetaDataContent item : metaDataContents) {
            m_metaDataContents.add(item);

            boolean newAlbum = true;
            for (MetaDataAlbumEntityStub entry : mMetaDataAlbumEntity) {
                if (item.getAlbumName().equals(entry.getAlbumName())) {
                    newAlbum = false;
                }
            }

            if (newAlbum) {
                MetaDataAlbumEntityStub entry = new MetaDataAlbumEntityStub(item.getAlbumName());
                entry.setAlbumId(albumId);
                mMetaDataAlbumEntity.add(entry);
                albumId++;
            }
        }
        return RegistResult.SUCCESS;
    }

    @Override
    public int findFileNumForMetaDataScan(@NonNull String volumeId) {
        return mFileList.size();
    }

    @Override
    public List<FilePath> findFilePathsForMetaDataScan(@NonNull String volumeId, int offset, int limit) {
        //戻り値にパラメータを設定する
        List<FilePath> filePathLists = new ArrayList<>();

        for (int i = 0; i < mFileList.size(); i++) {
            String fullPath = "";
            if ((0 == i) || (0 == mFolderList.size())) {
                fullPath = ROOT_DIR + "/" + mFileList.get(i).getFolderFileName();
            } else {
                fullPath = ROOT_DIR + mFolderList.get(i - 1).getPathWithoutMountPath() + "/" + mFileList.get(i).getFolderFileName();
            }
            FolderFileListItem.Id id = new FolderFileListItem.Id(i);
            FilePath filePath = new FilePath(id, fullPath, DiffScanStatus.NEW);
            filePathLists.add(filePath);
        }
        return filePathLists;
    }

    @Override
    public long findTrackIdByFilePathWithoutMountPath(@NonNull String volumeId, @NonNull String filePathWithoutMountPath) {
        return 0;
    }

    @Override
    public List<FileAlbumPath> findFilePathListOfFirstTrackInAlbum(@NonNull String volumeId) {
        //戻り値にパラメータを設定する
        List<FileAlbumPath> filePathLists = new ArrayList<>();

        int loopCount = mMetaDataAlbumEntity.size();

        for (int i = 0; i < loopCount; i++) {
            MetaDataAlbumEntityStub entry = mMetaDataAlbumEntity.get(i);

            int position = 0;
            for (; position < m_metaDataContents.size(); position++) {
                MetaDataContent content = m_metaDataContents.get(position);
                if (content.getAlbumName() == entry.getAlbumName()) {
                    break;
                }
            }
            if (position == m_metaDataContents.size()) {
                continue;
            }

            String fullPath = "";
            if ((0 == i) || (0 == mFolderList.size())) {
                fullPath = ROOT_DIR + "/" + mFileList.get(position).getFolderFileName();
            } else {
                fullPath = ROOT_DIR + mFolderList.get(position - 1).getPathWithoutMountPath() + "/" + mFileList.get(position).getFolderFileName();
            }

            FolderFileListItem.Id id = new FolderFileListItem.Id(i);
            FileAlbumPath filePath = new FileAlbumPath(id, entry.getAlbumId(), fullPath);
            filePathLists.add(filePath);
        }

        return filePathLists;
    }

    @Override
    public void deleteContentInfoAfterFolderFileScan(@NonNull String volumeId) {

    }

    @Override
    public void deleteContentInfoAfterMetaDataScan(@NonNull String volumeId) {

    }

    @Override
    public int updateAlbumCoverArt(@NonNull String volumeId, long albumId, long folderFileID, Bitmap coverArtData) {
        String albumName = "";
        for (MetaDataAlbumEntityStub entry : mMetaDataAlbumEntity) {
            if (albumId == entry.getAlbumId()) {
                albumName = entry.getAlbumName();
                break;
            }
        }
        MetaDataAlbumEntityStub set = new MetaDataAlbumEntityStub(albumName);
        set.setAlbumId(albumId);
        String coverArtName = String.format("%08x", albumId);
        Path coverArtPath = Paths.get(ROOT_DIR, coverArtName + ".jpg");
        set.setCoverArtPath(coverArtPath.toString());
        mMetaDataAlbumResult.add(set);
        mBitmap.add(coverArtData);

        return RegistResult.SUCCESS;
    }

    @Override
    public List<PlaylistFilePath> findFilePathsListForPlaylistScan(@NonNull String volumeId, int offset, int limit) {
        return Collections.emptyList();
    }

    @Override
    public boolean addPlaylistFileContent(@NonNull String volumeId, @NonNull List<File> files) {
        return true;
    }

    @Override
    public void systemReset() {
    }

    @Override
    public int getScanStatus(@NonNull String volumeId) {
        return ScanStatus.UNEXECUTE;
    }

    @Override
    public void updateIsContentNumLimitReached(@NonNull String volumeId, boolean isContentNumLimitReached) {
    }
}
