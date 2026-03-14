/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.Destination;

/**
 * Provide information on Folder/File to be registered in the database.
 *
 * <p class="japanese">DBに登録するFolder/File情報を提供する。
 *
 * <p><b>Do not call this from others than MDDBPlayer.</b>
 *
 * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
 */
public class FolderFileContent implements Comparable<FolderFileContent> {
    private @NonNull String mFolderFileName;
    private @Nullable String mFolderFileNamePinyinFull;
    private @Nullable String mFolderFileNamePinyinInitial;
    private String mPathWithoutMountPath;
    private @FolderFileKind int mFolderFileKind;
    private long mModDate;
    private long mFileSize; // 機能上利用しないデータ(削除可能)
    private String mParentPath;

    /**
     * Constructor.
     * テストコードからのみ呼び出し可.通常はBuilderを利用すること.
     *
     * @param folderFileKind       Folder/Files種別
     * @param folderFileName       Folder/File名
     * @param modDate              Mod Date
     * @param fileSize             ファイルサイズ
     * @param pathWithoutMountPath ファイルパス(マウントパス除く)
     * @param parentPath           親パス
     */
    public FolderFileContent(int folderFileKind,
                             @NonNull String folderFileName,
                             long modDate,
                             long fileSize,
                             String pathWithoutMountPath,
                             String parentPath) {
        this(folderFileKind,
            folderFileName,
            null,
            null,
            modDate,
            fileSize,
            pathWithoutMountPath,
            parentPath);
    }

    /**
     * Constructor.
     *
     * @param folderFileKind              Folder/Files種別
     * @param folderFileName              Folder/File名
     * @param folderFileNamePinyinFull    Folder/File名(PINYIN表記)
     * @param folderFileNamePinyinInitial Folder/File名(PINYIN頭文字表記)
     * @param modDate                     Mod Date
     * @param fileSize                    ファイルサイズ
     * @param pathWithoutMountPath        ファイルパス(マウントパス除く)
     * @param parentPath                  親パス
     */
    private FolderFileContent(int folderFileKind,
                              @NonNull String folderFileName,
                              @Nullable String folderFileNamePinyinFull,
                              @Nullable String folderFileNamePinyinInitial,
                              long modDate,
                              long fileSize,
                              String pathWithoutMountPath,
                              String parentPath) {
        this.mFolderFileName = folderFileName;
        this.mFolderFileNamePinyinFull = folderFileNamePinyinFull;
        this.mFolderFileNamePinyinInitial = folderFileNamePinyinInitial;
        this.mPathWithoutMountPath = pathWithoutMountPath;
        this.mFolderFileKind = folderFileKind;
        this.mModDate = modDate;
        this.mFileSize = fileSize;
        this.mParentPath = parentPath;
    }

    /**
     * Folder/File名を返却する.
     *
     * @return Folder/File名
     */
    @NonNull String getFolderFileName() {
        return mFolderFileName;
    }

    /**
     * Folder/File名(PINYIN表記)を返却する.
     *
     * @return Folder/File名(PINYIN表記)
     */
    @Nullable String getFolderFileNamePinyinFull() {
        return mFolderFileNamePinyinFull;
    }

    /**
     * Folder/File名(PINYIN頭文字表記)を返却する.
     *
     * @return Folder/File名(PINYIN頭文字表記)
     */
    @Nullable String getFolderFileNamePinyinInitial() {
        return mFolderFileNamePinyinInitial;
    }

    /**
     * ファイルパス(マウントパス除く)を返却する.
     *
     * @return ファイルパス(マウントパス除く)
     */
    public String getPathWithoutMountPath() {
        return mPathWithoutMountPath;
    }

    /**
     * Folder/Files種別を返却する.
     *
     * @return Folder/File種別
     */
    public int getFolderFileKind() {
        return mFolderFileKind;
    }

    /**
     * Mod Dateを返却する.
     *
     * @return Mod date
     */
    public long getModDate() {
        return mModDate;
    }

    /**
     * ファイルサイズを返却する.
     *
     * @return ファイルサイズ
     */
    public long getFileSize() {
        return mFileSize;
    }

    /**
     * 親フォルダのパスを返却する.
     *
     * @return 親フォルダのパス
     */
    public String getParentPath() {
        return mParentPath;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int compareTo(@NonNull FolderFileContent folderFileContent) {
        if (this.mFolderFileKind < folderFileContent.mFolderFileKind) {
            return -1;
        } else if (this.mFolderFileKind > folderFileContent.mFolderFileKind) {
            return 1;
        } else {
            return mFolderFileName.compareTo(folderFileContent.mFolderFileName);
        }
    }

    /**
     * FolderFileContent Builder.
     *
     * <p><b>Do not call this from others than MDDBPlayer.</b>
     *
     * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
     */
    public static class Builder {
        private String mFolderFileName;
        private String mPathWithoutMountPath;
        private @FolderFileKind int mFolderFileKind = FolderFileKind.UNKNOWN;
        private long mModDate = 0;
        private long mFileSize = 0;
        private String mParentPath;

        public Builder folderFileName(@NonNull String folderFileName) {
            this.mFolderFileName = folderFileName;
            return this;
        }

        public Builder pathWithoutMountPath(@NonNull String pathWithoutMountPath) {
            this.mPathWithoutMountPath = pathWithoutMountPath;
            return this;
        }

        public Builder folderFileKind(@FolderFileKind int folderFileKind) {
            this.mFolderFileKind = folderFileKind;
            return this;
        }

        public Builder modDate(long modDate) {
            this.mModDate = modDate;
            return this;
        }

        public Builder fileSize(long fileSize) {
            this.mFileSize = fileSize;
            return this;
        }

        public Builder parentPath(@NonNull String parentPath) {
            this.mParentPath = parentPath;
            return this;
        }

        /**
         * MetaDataContentビルダーの生成.
         *
         * @return MetaDataContentビルダー
         */
        public FolderFileContent build() {
            if (null == mFolderFileName
                || null == mPathWithoutMountPath
                || null == mParentPath) {
                throw new NullPointerException();
            }

            String pinyinFull = null;
            String pinyinInitial = null;
            if (Destination.forChina()) {
                PinyinConverter.Pinyin pyTrack = PinyinConverter.convertToPinyin(mFolderFileName);
                pinyinFull = pyTrack.mPinyinFull;
                pinyinInitial = pyTrack.mPinyinInitial;
            }
            return new FolderFileContent(mFolderFileKind,
                mFolderFileName,
                pinyinFull,
                pinyinInitial,
                mModDate,
                mFileSize,
                mPathWithoutMountPath,
                mParentPath);
        }
    }
}
