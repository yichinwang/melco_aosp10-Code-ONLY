/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.Objects;

/**
 * Provide information on items to be displayed in the Folder/File list.
 *
 * <p class="japanese">Folder/Fileリストに表示するアイテムの情報を提供する。
 */
public class FolderFileListItem implements IDisplayItem {
    private final @NonNull String mTitle;
    private final @Nullable String mTitlePinyinInitial;
    private final @FolderFileKind int mFolderFileKind;
    private final @NonNull FolderFileListItem.Id mFolderFileListItemId;
    private @Nullable String mHangulSearchString = null;

    /**
     * Constructor.
     *
     * @param folderFileListItemId ID of Folder/File
     * @param title                Title of Folder/File
     * @param titlePinyinInitial   Folder/File名(PINYIN頭文字表記)
     * @param folderFileKind       Kind of Folder/File
     */
    FolderFileListItem(@NonNull FolderFileListItem.Id folderFileListItemId,
                       @NonNull String title,
                       @Nullable String titlePinyinInitial,
                       @FolderFileKind int folderFileKind) {
        this.mFolderFileListItemId = folderFileListItemId;
        this.mFolderFileKind = folderFileKind;
        this.mTitle = title;
        this.mTitlePinyinInitial = titlePinyinInitial;
    }

    /**
     * Return FolderFile class.
     *
     * <p class="japanese">FolderFile種別を返却する
     *
     * @return FolderFile class  <span class="japanese">(種別)</span>
     */
    public @FolderFileKind int getFolderFileKind() {
        return mFolderFileKind;
    }

    /**
     * Return ID.
     *
     * <p class="japanese">IDを返却する。
     *
     * @return ID. Not {@code null}.  <span class="japanese">(return ID。非{@code null}。)</span>
     */
    public @NonNull Id getFolderFileListItemId() {
        return mFolderFileListItemId;
    }

    /**
     * Return Title.
     *
     * <p class="japanese">タイトルを返却する
     *
     * @return Title string. Not {@code null}.  <span class="japanese">(タイトル文字列。非{@code null}。)</span>
     */
    public @NonNull String getTitle() {
        return mTitle;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull
    public String getName() {
        return mTitle;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull
    public String getNameForSort() {
        return mTitle;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialName() {
        return mTitlePinyinInitial;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialNameForSort() {
        return mTitlePinyinInitial;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getHangulSearchString() {
        return mHangulSearchString;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void constructHangulSearchString() {
        mHangulSearchString = HangulSearcher.constructSearchString(mTitle);
    }

    /**
     * ID that uniquely identifies the FolderFileListItem.
     *
     * <p class="japanese">FolderFileListItemを一意に識別するID。
     */
    public static class Id implements Serializable {
        /**
         * Serial version UID.
         *
         * <p class="japanese">シリアルバージョンUID
         */
        private static final long serialVersionUID = 1L;
        private long mId;

        /**
         * Constructor.
         *
         * <p class="japanese">コンストラクタ
         *
         * @param id ID of Folder/File
         */
        public Id(long id) {
            this.mId = id;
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
            Id id = (Id) o;
            return mId == id.mId;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public int hashCode() {
            return Objects.hash(mId);
        }

        /**
         * Return ID.<br>
         *
         * <p>IDを返却する<br></p>
         *
         * @return ID
         */
        public long getId() {
            return mId;
        }
    }
}
