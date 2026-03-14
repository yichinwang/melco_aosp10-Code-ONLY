/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_CMG;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;

import java.util.Collections;
import java.util.List;

public class MetaDataDaoAccessor {

    /**
     * Entities取得.
     *
     * @param metaDataDao        メタデータDAO
     * @param categoryListItemId カテゴリリストID
     * @param narrowDownType     絞り込み条件
     * @return Entities
     */
    @NonNull
    public static List<? extends MetaDataEntity> getEntities(
        @NonNull MetaDataDao metaDataDao,
        @NonNull CategoryListItem.Id categoryListItemId,
        @NarrowDownType int narrowDownType) {

        // カテゴリリストID取得
        List<Long> ids = categoryListItemId.getIds();

        // カテゴリ種別ごとに全件リスト取得
        switch (narrowDownType) {
            case NarrowDownType.ALBUM:
                // 全Albumデータ取得
                return metaDataDao.loadAlbumsAllNoLimit();
            case NarrowDownType.ALBUM_IN_ARTIST:
                // 指定Artist配下の全Albumデータ取得
                return metaDataDao.loadAlbumsInArtistNoLimit(ids.get(0));
            case NarrowDownType.ARTIST:
                // 全Artistデータ取得
                return metaDataDao.loadArtistsAllNoLimit();
            case NarrowDownType.GENRE:
                // 全Artistデータ取得
                return metaDataDao.loadGenresAllNoLimit();
            case NarrowDownType.PLAYLIST:
                // 全Playlistデータ取得
                return metaDataDao.loadPlaylistsAllNoLimit();
            case NarrowDownType.TRACK:
                // 全Trackデータ取得
                return metaDataDao.loadTracksAllNoLimit();
            case NarrowDownType.TRACK_IN_ALBUM:
                // 指定Album配下の全Trackデータ取得
                return metaDataDao.loadTracksInAlbumNoLimit(ids.get(0));
            case NarrowDownType.TRACK_IN_ALBUM_IN_ARTIST:
                // 指定Artist(第一階層)配下の指定Album(第二階層)配下の全Trackデータ取得
                return metaDataDao.loadTracksInAlbumInArtistNoLimit(ids.get(0), ids.get(1));
            case NarrowDownType.TRACK_IN_ARTIST:
                // 指定Artist配下の全Trackデータ取得
                return metaDataDao.loadTracksInArtistNoLimit(ids.get(0));
            case NarrowDownType.TRACK_IN_GENRE:
                // 指定Genre配下の全Trackデータ取得
                return metaDataDao.loadTracksInGenreNoLimit(ids.get(0));
            case NarrowDownType.TRACK_IN_PLAYLIST:
                // 指定Playlist配下の全Trackデータ取得
                return metaDataDao.loadTracksInPlaylist(ids.get(0), 1, 0);
            case NarrowDownType.NONE:
            case NarrowDownType.UNKNOWN:
            default:
                MLogger.error(log(LOG_KIND_PDB_CMG, "[MetaDataDaoAccessor][ERROR] getEntities "
                    + "Impossible of transition to specified CategoryKind."));
                return Collections.emptyList();
        }
    }
}
