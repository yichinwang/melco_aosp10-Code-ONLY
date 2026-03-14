/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

class MetaDataPlaylistEntity implements MetaDataEntity {
    private final @NonNull String mPlaylistName;
    private final @Nullable String mPlaylistNamePinyinFull;
    private final @Nullable String mPlaylistNamePinyinInitial;
    private @Nullable String mHangulSearchString = null;
    private long mPlaylistId;
    private byte[] mTrackIds;
    private long mPlaylistFileId;

    /**
     * Constructor.
     *
     * @param playlistName              Playlist名称
     * @param playlistNamePinyinFull    Playlist名称(PINYIN表記)
     * @param playlistNamePinyinInitial Playlist名称(PINYIN頭文字表記)
     */
    MetaDataPlaylistEntity(
        @NonNull String playlistName,
        @Nullable String playlistNamePinyinFull,
        @Nullable String playlistNamePinyinInitial) {
        this.mPlaylistName = playlistName;
        this.mPlaylistNamePinyinFull = playlistNamePinyinFull;
        this.mPlaylistNamePinyinInitial = playlistNamePinyinInitial;
        this.mTrackIds = null;
    }

    /**
     * Playlist ID取得.
     *
     * @return Playlist ID
     */
    long getPlaylistId() {
        return mPlaylistId;
    }

    /**
     * Playlist ID設定.
     *
     * @param playlistId Playlist ID
     */
    void setPlaylistId(long playlistId) {
        this.mPlaylistId = playlistId;
    }

    /**
     * Playlist名称取得.
     *
     * @return Playlist名称
     */
    @NonNull String getPlaylistName() {
        return mPlaylistName;
    }

    @Nullable String getPlaylistNamePinyinFull() {
        return mPlaylistNamePinyinFull;
    }

    @Nullable String getPlaylistNamePinyinInitial() {
        return mPlaylistNamePinyinInitial;
    }

    /**
     * Playlistに紐づくTrack ID一覧取得.
     *
     * @return Track ID一覧
     */
    byte[] getTrackIds() {
        return mTrackIds;
    }

    /**
     * Playlistに紐づくTrack ID設定.
     *
     * @param trackIds Track ID一覧
     */
    void setTrackIds(byte[] trackIds) {
        this.mTrackIds = trackIds;
    }

    /**
     * PlaylistFile ID取得.
     *
     * @return PlaylistFile ID
     */
    long getPlaylistFileId() {
        return mPlaylistFileId;
    }

    /**
     * PlaylistFile ID設定.
     *
     * @param playlistFileId PlaylistFile ID
     */
    void setPlaylistFileId(long playlistFileId) {
        this.mPlaylistFileId = playlistFileId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getId() {
        return getPlaylistId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull public String getName() {
        return mPlaylistName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull
    public String getNameForSort() {
        return mPlaylistName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialName() {
        return mPlaylistNamePinyinInitial;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialNameForSort() {
        return mPlaylistNamePinyinInitial;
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
        mHangulSearchString = HangulSearcher.constructSearchString(mPlaylistName);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull public String getCoverArtPath() {
        return "";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getIndex() {
        return 0;
    }
}
