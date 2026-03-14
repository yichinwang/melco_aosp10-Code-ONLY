/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     Iap2MediaSqlite.cpp
/// @brief    iPod media database operations
/// @details  iPod media database operations
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-06-20
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-20               wangbaoli         Create.
/////////////////////////////////////////////////////////////////

#include <memory.h>
#include <stdio.h>
#include <sys/stat.h>
#include <errno.h>
#include <string>
#include <utility>
#include <vector>

#include "../util/StringTool.h"
#include "../util/pinyin.h"
#include "Iap2MediaSqlite.h"

#ifdef __cplusplus
extern "C" {
#endif /* __cplusplus */

static const char *ITEM_TITLE_SORT = ITEM_TITLE_SORT_EN;
static const char *ITEM_ALBUM_SORT = ITEM_ALBUM_SORT_EN;
static const char *ITEM_ARTIST_SORT = ITEM_ARTIST_SORT_EN;
static const char *ITEM_GENRE_SORT = ITEM_GENRE_SORT_EN;
static const char *ITEM_COMPOSER_SORT = ITEM_COMPOSER_SORT_EN;
static const char *PLAYLIST_NAME_SORT = PLAYLIST_NAME_SORT_EN;

namespace android {

Iap2MediaSqlite::Iap2MediaSqlite() {
    m_Handle = nullptr;
    m_DevHandle = nullptr;
    mIsMediaBeginTransactionFlag = false;
    mIsDevBeginTransactionFlag = false;
    resetCheckCondition();
    pthread_mutex_init(&m_SqliteMutex, nullptr);
    pthread_mutex_init(&m_DevSqliteMutex, nullptr);
}

Iap2MediaSqlite::~Iap2MediaSqlite() {
    pthread_mutex_destroy(&m_SqliteMutex);
    pthread_mutex_destroy(&m_DevSqliteMutex);
}

int Iap2MediaSqlite::setSortLanguage(int type) {
    // check is chinese
    if (type == CHINESE_LANGUAGE) {
        ITEM_TITLE_SORT = ITEM_TITLE_SORT_ZH;
        ITEM_ALBUM_SORT = ITEM_ALBUM_SORT_ZH;
        ITEM_ARTIST_SORT = ITEM_ARTIST_SORT_ZH;
        ITEM_GENRE_SORT = ITEM_GENRE_SORT_ZH;
        ITEM_COMPOSER_SORT = ITEM_COMPOSER_SORT_ZH;
        PLAYLIST_NAME_SORT = PLAYLIST_NAME_SORT_ZH;
    } else if (type == KOREAN_LANGUAGE) {  // korean
        ITEM_TITLE_SORT = ITEM_TITLE_SORT_KO;
        ITEM_ALBUM_SORT = ITEM_ALBUM_SORT_KO;
        ITEM_ARTIST_SORT = ITEM_ARTIST_SORT_KO;
        ITEM_GENRE_SORT = ITEM_GENRE_SORT_KO;
        ITEM_COMPOSER_SORT = ITEM_COMPOSER_SORT_KO;
        PLAYLIST_NAME_SORT = PLAYLIST_NAME_SORT_KO;
    } else {  // other language used english
        ITEM_TITLE_SORT = ITEM_TITLE_SORT_EN;
        ITEM_ALBUM_SORT = ITEM_ALBUM_SORT_EN;
        ITEM_ARTIST_SORT = ITEM_ARTIST_SORT_EN;
        ITEM_GENRE_SORT = ITEM_GENRE_SORT_EN;
        ITEM_COMPOSER_SORT = ITEM_COMPOSER_SORT_EN;
        PLAYLIST_NAME_SORT = PLAYLIST_NAME_SORT_EN;
    }
    return 0;
}

int Iap2MediaSqlite::open(std::string path) {
    int ret = 0;

    if (path.empty()) {
        Iap2Log::e("Iap2MediaSqlite::open, the path is nullptr!\n");
        return -1;
    }
    // delete old db file
    char buf[128] = {0};
    snprintf(buf, sizeof(buf), "%s/%s", path.c_str(), MEDIA_LIBRARY_NAME);
    Iap2Log::d("Iap2MediaSqlite::open,delete old db file! str = %s\n", buf);
    if (remove(buf) < 0) {
        Iap2Log::e("IpodMediaManager::open 1 errno:%d, [%s]", errno, strerror(errno));
    }
    snprintf(buf, sizeof(buf), "%s/%s", path.c_str(), DEVICE_LIST_NAME);
    Iap2Log::d("Iap2MediaSqlite::open,delete old db file! str = %s\n", buf);
    if (remove(buf) < 0) {
        Iap2Log::e("IpodMediaManager::open 2 errno:%d, [%s]", errno, strerror(errno));
    }

    pthread_mutex_lock(&m_SqliteMutex);
    // mkdir
    if (mkdir(path.c_str(), S_IRWXU | S_IRWXG | S_IRWXO) < 0) {
        Iap2Log::d("Iap2MediaSqlite::mkdir %s exists or faild\n", path.c_str());
    }
    char libraryPath[128];
    char devDatabasePath[BUFFER_SIZE_128] = {0};
    snprintf(libraryPath, sizeof(libraryPath), "%s/%s", path.c_str(), MEDIA_LIBRARY_NAME);
    mDBFilePath = libraryPath;

    if (sqlite3_open_v2(libraryPath, &m_Handle,
                        SQLITE_OPEN_READWRITE | SQLITE_OPEN_CREATE | SQLITE_CONFIG_MULTITHREAD,
                        nullptr) != SQLITE_OK) {
        Iap2Log::e("Iap2MediaSqlite::open, open db err:%s! The path is:%s\n",
                   sqlite3_errmsg(m_Handle), libraryPath);
        ret = -1;
        goto exit;
    }

    if (sqlite3_exec(m_Handle, "PRAGMA synchronous = OFF; ", 0, 0, 0) != SQLITE_OK) {
        Iap2Log::e("Iap2MediaSqlite::open, PRAGMA synchronous err:%s!\n", sqlite3_errmsg(m_Handle));
        ret = -1;
        goto exit;
    }

    Iap2Log::i("Iap2MediaSqlite::open, m_Handle = %p, path = %s\n", m_Handle, path.data());
    char sql[1024];
    // mediaitem
    snprintf(sql, sizeof(sql),
             "create table if not exists %s("
             "%s TEXT PRIMARY KEY, "      // ITEM_PID
             "%s INTEGER, "               // ITEM_DEVICE_ID
             "%s TEXT, "                  // ITEM_TITLE
             "%s TEXT COLLATE NOCASE, "   // ITEM_TITLE_SORT_EN
             "%s TEXT COLLATE NOCASE, "   // ITEM_TITLE_SORT_ZH
             "%s TEXT COLLATE NOCASE, "   // ITEM_TITLE_SORT_KO
             "%s INTEGER, "               // ITEM_TYPE
             "%s INTEGER, "               // ITEM_ALBUM_TRACK_NO
             "%s TEXT, "                  // ITEM_ALBUM_PID
             "%s TEXT, "                  // ITEM_ALBUM
             "%s TEXT COLLATE NOCASE, "   // ITEM_ALBUM_SORT_EN
             "%s TEXT COLLATE NOCASE, "   // ITEM_ALBUM_SORT_ZH
             "%s TEXT COLLATE NOCASE, "   // ITEM_ALBUM_SORT_KO
             "%s TEXT, "                  // ITEM_ARTIST_PID
             "%s TEXT, "                  // ITEM_ARTIST
             "%s TEXT COLLATE NOCASE, "   // ITEM_ARTIST_SORT_EN
             "%s TEXT COLLATE NOCASE, "   // ITEM_ARTIST_SORT_ZH
             "%s TEXT COLLATE NOCASE, "   // ITEM_ARTIST_SORT_KO
             "%s TEXT, "                  // ITEM_GENRE_PID
             "%s TEXT, "                  // ITEM_GENRE
             "%s TEXT COLLATE NOCASE, "   // ITEM_GENRE_SORT_EN
             "%s TEXT COLLATE NOCASE, "   // ITEM_GENRE_SORT_ZH
             "%s TEXT COLLATE NOCASE, "   // ITEM_GENRE_SORT_KO
             "%s TEXT, "                  // ITEM_COMPOSER_PID
             "%s TEXT, "                  // ITEM_COMPOSER
             "%s TEXT COLLATE NOCASE, "   // ITEM_COMPOSER_SORT_EN
             "%s TEXT COLLATE NOCASE, "   // ITEM_COMPOSER_SORT_ZH
             "%s TEXT COLLATE NOCASE) ",  // ITEM_COMPOSER_SORT_KO
             ITEM_TABLE,
             ITEM_PID, ITEM_DEVICE_ID, ITEM_TITLE, ITEM_TITLE_SORT_EN, ITEM_TITLE_SORT_ZH,
             ITEM_TITLE_SORT_KO, ITEM_TYPE, ITEM_ALBUM_TRACK_NO, ITEM_ALBUM_PID, ITEM_ALBUM,
             ITEM_ALBUM_SORT_EN, ITEM_ALBUM_SORT_ZH, ITEM_ALBUM_SORT_KO, ITEM_ARTIST_PID,
             ITEM_ARTIST, ITEM_ARTIST_SORT_EN, ITEM_ARTIST_SORT_ZH, ITEM_ARTIST_SORT_KO,
             ITEM_GENRE_PID, ITEM_GENRE, ITEM_GENRE_SORT_EN, ITEM_GENRE_SORT_ZH, ITEM_GENRE_SORT_KO,
             ITEM_COMPOSER_PID, ITEM_COMPOSER, ITEM_COMPOSER_SORT_EN, ITEM_COMPOSER_SORT_ZH,
             ITEM_COMPOSER_SORT_KO);

    if (sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr) != SQLITE_OK) {
        Iap2Log::e("Iap2MediaSqlite::open, create item table failed!\n");
        Iap2Log::d("Iap2MediaSqlite::open sql = %s\n", sql);
        ret = -1;
        goto exit;
    }

    // mediaplaylist
    memset(sql, 0, sizeof(sql));
    snprintf(sql, sizeof(sql),
             "create table if not exists %s("
             "%s TEXT PRIMARY KEY, "     // PLAYLIST_PID
             "%s INTEGER, "              // PLAYLIST_DEVICE_ID
             "%s TEXT, "                 // PLAYLIST_NAME
             "%s TEXT COLLATE NOCASE, "  // PLAYLIST_NAME_SORT_EN
             "%s TEXT COLLATE NOCASE, "  // PLAYLIST_NAME_SORT_ZH
             "%s TEXT COLLATE NOCASE, "  // PLAYLIST_NAME_SORT_KO
             "%s INTEGER, "              // PLAYLIST_IS_ITUNES_RADIO_STATION
             "%s TEXT) ",                // PLAYLIST_ITEMS
             PLAYLIST_TABLE,
             PLAYLIST_PID, PLAYLIST_DEVICE_ID, PLAYLIST_NAME, PLAYLIST_NAME_SORT_EN,
             PLAYLIST_NAME_SORT_ZH, PLAYLIST_NAME_SORT_KO, PLAYLIST_IS_ITUNES_RADIO_STATION,
             PLAYLIST_ITEMS);

    if (sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr) != SQLITE_OK) {
        Iap2Log::e("Iap2MediaSqlite::open, create playlist table failed!\n");
        Iap2Log::d("Iap2MediaSqlite::open sql = %s\n", sql);
        ret = -1;
        goto exit;
    }

    // create device database
    snprintf(devDatabasePath, sizeof(devDatabasePath), "%s/%s", path.c_str(), DEVICE_LIST_NAME);
    if (sqlite3_open_v2(devDatabasePath, &m_DevHandle,
                        SQLITE_OPEN_READWRITE | SQLITE_OPEN_CREATE | SQLITE_CONFIG_MULTITHREAD,
                        nullptr) != SQLITE_OK) {
        Iap2Log::e("Iap2MediaSqlite::open, open db err:%s! The path is:%s\n",
                   sqlite3_errmsg(m_DevHandle), devDatabasePath);
        ret = -1;
        goto exit;
    }
    if (sqlite3_exec(m_DevHandle, "PRAGMA synchronous = OFF; ", 0, 0, 0) != SQLITE_OK) {
        Iap2Log::e("Iap2MediaSqlite::open, PRAGMA synchronous = OFF failed!\n");
        ret = -1;
        goto exit;
    }
    // librevision
    memset(sql, 0, sizeof(sql));
    snprintf(sql, sizeof(sql),
             "create table if not exists %s("
             "%s INTEGER PRIMARY KEY AUTOINCREMENT, "  // REV_ID
             "%s TEXT, "                               // REV_LIBID
             "%s TEXT, "                               // REV_LIBNAME
             "%s TEXT, "                               // REV_DEVICE_SERIAL_NUM
             "%s INTEGER, "                            // REV_LIB_TYPE
             "%s INTEGER, "                            // REV_LAST_UPDATE_PROGRESS
             "%s TEXT) ",                              // REV_LIB_REVISION
             REV_LIB_TABLE,
             REV_ID, REV_LIBID, REV_LIBNAME, REV_DEVICE_SERIAL_NUM, REV_LIB_TYPE,
             REV_LAST_UPDATE_PROGRESS, REV_LIB_REVISION);

    if (sqlite3_exec(m_DevHandle, sql, nullptr, nullptr, nullptr) != SQLITE_OK) {
        Iap2Log::e("Iap2MediaSqlite::open, create librevision table failed!\n");
        Iap2Log::d("Iap2MediaSqlite::open sql = %s\n", sql);
        ret = -1;
        goto exit;
    }
    // create table index
    if (!createTableIndex()) {
        Iap2Log::e("Iap2MediaSqlite::open createTableIndex failed!");
        ret = -1;
        goto exit;
    }
    // 创建排序规则
    // sqlite3_create_collation(m_Handle, PINYIN_NAME, SQLITE_UTF8, 0, Pinyin::binCollFuncUtf8);
    resetCheckCondition();
    Iap2Log::i("Iap2MediaSqlite::open ok!");

exit:
    pthread_mutex_unlock(&m_SqliteMutex);
    return ret;
}

bool Iap2MediaSqlite::createTableIndex() {
    Iap2Log::d("Iap2MediaSqlite::createTableIndex called!");
    char sql[BUFFER_SIZE_1024] = {0};
    memset(sql, 0, sizeof(sql));
    if (m_Handle != nullptr) {
        // create item index album
        snprintf(sql, sizeof(sql), "create index item_idx_album on %s(%s,%s,%s);", ITEM_TABLE,
                 ITEM_DEVICE_ID, ITEM_TYPE, ITEM_ARTIST_PID);
        if (sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr) != SQLITE_OK) {
            Iap2Log::e("Iap2MediaSqlite::open, create item_idx_album on table failed!\n");
            Iap2Log::d("Iap2MediaSqlite::open sql = %s\n", sql);
            return false;
        }
        // create item index songs by album
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "create index item_idx_songsbyalbum on %s(%s,%s,%s);",
                 ITEM_TABLE, ITEM_DEVICE_ID, ITEM_TYPE, ITEM_ALBUM_PID);
        if (sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr) != SQLITE_OK) {
            Iap2Log::e("Iap2MediaSqlite::open, create item_idx_songsbyalbum on table failed!\n");
            Iap2Log::d("Iap2MediaSqlite::open sql = %s\n", sql);
            return false;
        }
        // create item index artistbygenre
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "create index item_idx_artistbygenre on %s(%s,%s,%s,%s);",
                 ITEM_TABLE, ITEM_DEVICE_ID, ITEM_TYPE, ITEM_GENRE_PID, ITEM_ARTIST);
        if (sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr) != SQLITE_OK) {
            Iap2Log::e("Iap2MediaSqlite::open, create item_idx_artistbygenre on table failed!\n");
            Iap2Log::d("Iap2MediaSqlite::open sql = %s\n", sql);
            return false;
        }
        // create item index albumbycomposer
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "create index item_idx_albumbycomposer on %s(%s,%s,%s);",
                 ITEM_TABLE, ITEM_DEVICE_ID, ITEM_TYPE, ITEM_COMPOSER_PID);
        if (sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr) != SQLITE_OK) {
            Iap2Log::e("Iap2MediaSqlite::open, create item_idx_albumbycomposer on table failed!\n");
            Iap2Log::d("Iap2MediaSqlite::open sql = %s\n", sql);
            return false;
        }
        // create item index albumbygenreartist
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "create index item_idx_albumbygenreartist on %s(%s,%s,%s,%s);",
                 ITEM_TABLE, ITEM_DEVICE_ID, ITEM_TYPE, ITEM_GENRE_PID, ITEM_ARTIST_PID);
        if (sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr) != SQLITE_OK) {
            Iap2Log::e("Iap2MediaSqlite::open, create idx_albumbygenreartist on table failed!\n");
            Iap2Log::d("Iap2MediaSqlite::open sql = %s\n", sql);
            return false;
        }
        // create item index songsbyartistalbum
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "create index item_idx_songsbyartistalbum on %s(%s,%s,%s,%s);",
                 ITEM_TABLE, ITEM_DEVICE_ID, ITEM_TYPE, ITEM_ARTIST_PID, ITEM_ALBUM_PID);
        if (sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr) != SQLITE_OK) {
            Iap2Log::e("Iap2MediaSqlite::open, create idx_songsbyartistalbum on table failed!\n");
            Iap2Log::d("Iap2MediaSqlite::open sql = %s\n", sql);
            return false;
        }
        // create  playlist table index
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "create index playlist_idx on %s(%s,%s);", PLAYLIST_TABLE,
                 PLAYLIST_DEVICE_ID, PLAYLIST_PID);
        if (sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr) != SQLITE_OK) {
            Iap2Log::e("Iap2MediaSqlite::open, create playlist_idx on table failed!\n");
            Iap2Log::d("Iap2MediaSqlite::open sql = %s\n", sql);
            return false;
        }
    }
    return true;
}

int Iap2MediaSqlite::close() {
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        ret = sqlite3_close(m_Handle);
        m_Handle = nullptr;
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::close media DB result = %d\n", ret);
    pthread_mutex_lock(&m_DevSqliteMutex);
    if (m_DevHandle != nullptr) {
        ret = sqlite3_close(m_DevHandle);
        m_DevHandle = nullptr;
    }
    pthread_mutex_unlock(&m_DevSqliteMutex);
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::beginTransaction() {
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        ret = sqlite3_exec(m_Handle, "begin transaction", nullptr, nullptr, nullptr);
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::commitTransaction() {
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        ret = sqlite3_exec(m_Handle, "commit transaction", nullptr, nullptr, nullptr);
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::beginDeviveLibTransaction() {
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_DevSqliteMutex);
    if (mIsDevBeginTransactionFlag) {
        pthread_mutex_unlock(&m_DevSqliteMutex);
        return 0;
    }

    if (m_Handle != nullptr) {
        ret = sqlite3_exec(m_DevHandle, "begin transaction", nullptr, nullptr, nullptr);
    }
    if (ret == SQLITE_OK) {
        mIsDevBeginTransactionFlag = true;
    }
    pthread_mutex_unlock(&m_DevSqliteMutex);

    return (ret == SQLITE_OK) ? 0 : -1;
}
int Iap2MediaSqlite::commitDeviceLibTransaction() {
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_DevSqliteMutex);
    if (!mIsDevBeginTransactionFlag) {
        pthread_mutex_unlock(&m_DevSqliteMutex);
        return 0;
    }

    if (m_Handle != nullptr) {
        ret = sqlite3_exec(m_DevHandle, "commit transaction", nullptr, nullptr, nullptr);
    }
    if (ret == SQLITE_OK) {
        mIsDevBeginTransactionFlag = false;
    }
    pthread_mutex_unlock(&m_DevSqliteMutex);

    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::insertMediaItem(IAP2MediaItem item) {
    // check maximum limit
    if (!checkRecordCountAndCacheSize()) {
        Iap2Log::e("Iap2MediaSqlite::insertMediaItem Exceeding the maximum limit!");
        return -1;
    }

    // Prevent current item from being inserted and unable to insert
    deleteMediaItem(item.itemPid);
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        char sql[BUFFER_SIZE_4096] = {0};
        char cmd[516] = {0};
        char itemPid[32] = {0};
        char albumID[32] = {0};
        char artistID[32] = {0};
        char genreID[32] = {0};
        char composerID[32] = {0};
        StringTool::uint64convert2char(item.itemPid, itemPid, sizeof(itemPid));
        StringTool::uint64convert2char(item.albumID, albumID, sizeof(albumID));
        StringTool::uint64convert2char(item.artistID, artistID, sizeof(artistID));
        StringTool::uint64convert2char(item.genreID, genreID, sizeof(genreID));
        StringTool::uint64convert2char(item.composerID, composerID, sizeof(composerID));
        snprintf(cmd, sizeof(cmd), "%s %s %s %s",
                 "insert into %s(%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s,%s, %s, %s, %s, %s, ",
                 "%s,%s, %s,%s, %s,%s, %s, %s,%s,%s,%s,%s)values('%s','%d','%s','%s','%s','%s', ",
                 "%d,%d,'%s','%s','%s','%s','%s','%s','%s','%s','%s','%s','%s','%s','%s','%s', ",
                 "'%s','%s','%s','%s','%s','%s')");
        snprintf(sql, sizeof(sql), cmd, ITEM_TABLE, ITEM_PID, ITEM_DEVICE_ID, ITEM_TITLE,
                 ITEM_TITLE_SORT_EN, ITEM_TITLE_SORT_ZH, ITEM_TITLE_SORT_KO, ITEM_TYPE,
                 ITEM_ALBUM_TRACK_NO, ITEM_ALBUM_PID, ITEM_ALBUM, ITEM_ALBUM_SORT_EN,
                 ITEM_ALBUM_SORT_ZH, ITEM_ALBUM_SORT_KO, ITEM_ARTIST_PID, ITEM_ARTIST,
                 ITEM_ARTIST_SORT_EN, ITEM_ARTIST_SORT_ZH, ITEM_ARTIST_SORT_KO, ITEM_GENRE_PID,
                 ITEM_GENRE, ITEM_GENRE_SORT_EN, ITEM_GENRE_SORT_ZH, ITEM_GENRE_SORT_KO,
                 ITEM_COMPOSER_PID, ITEM_COMPOSER, ITEM_COMPOSER_SORT_EN, ITEM_COMPOSER_SORT_ZH,
                 ITEM_COMPOSER_SORT_KO, itemPid, item.deviceID, modifyString(item.title),
                 modifyString(item.titleSort_en), modifyString(item.titleSort_zh),
                 modifyString(item.titleSort_ko), item.mediaType, item.albumTrackNo, albumID,
                 modifyString(item.album), modifyString(item.albumSort_en),
                 modifyString(item.albumSort_zh), modifyString(item.albumSort_ko), artistID,
                 modifyString(item.artist), modifyString(item.artistSort_en),
                 modifyString(item.artistSort_zh), modifyString(item.artistSort_ko), genreID,
                 modifyString(item.genre), modifyString(item.genreSort_en),
                 modifyString(item.genreSort_zh), modifyString(item.genreSort_ko), composerID,
                 modifyString(item.composer), modifyString(item.composerSort_en),
                 modifyString(item.composerSort_zh), modifyString(item.composerSort_ko));
        // Iap2Log::d("insertMediaItem sql =%s\n", sql);
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::insertMediaPlaylist(IAP2MediaPlaylist playlist) {
    Iap2Log::i("Iap2MediaSqlite::insertMediaPlaylist, --------------\n");
    Iap2Log::d("Iap2MediaSqlite::insertMediaPlaylist start!");
    // check maximum limit
    if (!checkRecordCountAndCacheSize()) {
        Iap2Log::e("Iap2MediaSqlite::insertMediaItem Exceeding the maximum limit!");
        return -1;
    }

    // Prevent current item from being inserted and unable to insert
    deleteMediaPlaylist(playlist.playlistPid);
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        char sql[BUFFER_SIZE_4096] = {0};
        char buf[32] = {0};
        snprintf(
            sql, sizeof(sql),
            "insert into %s(%s,%s,%s,%s,%s,%s,%s)values('%s','%d','%s','%s','%s','%s','%d')",
            PLAYLIST_TABLE, PLAYLIST_PID, PLAYLIST_DEVICE_ID, PLAYLIST_NAME, PLAYLIST_NAME_SORT_EN,
            PLAYLIST_NAME_SORT_ZH, PLAYLIST_NAME_SORT_KO, PLAYLIST_IS_ITUNES_RADIO_STATION,
            StringTool::uint64convert2char(playlist.playlistPid, buf, sizeof(buf)),
            playlist.deviceID, modifyString(playlist.playlistName),
            modifyString(playlist.playlistNameSort_en), modifyString(playlist.playlistNameSort_zh),
            modifyString(playlist.playlistNameSort_ko), playlist.iTunesRadioStation);
        // Iap2Log::d("insertMediaPlaylist sql =%s\n", sql);
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::insertMediaPlaylist end!");
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::insertMediaLibRevision(IAP2MediaLibRevision medialib) {
    Iap2Log::i("Iap2MediaSqlite::insertMediaLibRevision, --------------\n");
    Iap2Log::d("Iap2MediaSqlite::insertMediaLibRevision start!");

    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_DevSqliteMutex);

    if (m_DevHandle != nullptr) {
        char sql[BUFFER_SIZE_4096] = {0};
        snprintf(sql, sizeof(sql), "insert into %s( %s, %s, %s ,%s)values('%s', '%s', '%s', %d)",
                 REV_LIB_TABLE, REV_LIBID, REV_DEVICE_SERIAL_NUM, REV_LIB_REVISION,
                 REV_LAST_UPDATE_PROGRESS, modifyString(medialib.libId),
                 modifyString(medialib.deviceSerialNum), "", 0);
        // Iap2Log::d("insertMediaLibRevision sql = %s\n", sql);
        ret = sqlite3_exec(m_DevHandle, sql, nullptr, nullptr, nullptr);
    }

    pthread_mutex_unlock(&m_DevSqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::insertMediaLibRevision end!");
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::updateMediaLibRevision(IAP2MediaLibRevision medialib) {
    Iap2Log::i("Iap2MediaSqlite::updateMediaLibRevision, start--------------id=%d\n", medialib.id);

    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_DevSqliteMutex);
    char sql[BUFFER_SIZE_4096] = {0};

    if (m_DevHandle != nullptr) {
        snprintf(sql, sizeof(sql),
                 "update %s set %s ='%s',%s ='%s',%s =%d,%s =%d where %s =%d and %s ='%s' ",
                 REV_LIB_TABLE, REV_LIBNAME, modifyString(medialib.libName), REV_LIB_REVISION,
                 modifyString(medialib.libRevision), REV_LIB_TYPE, medialib.libType,
                 REV_LAST_UPDATE_PROGRESS, medialib.libUpdateProgress, REV_ID, medialib.id,
                 REV_LIBID, modifyString(medialib.libId));
        Iap2Log::d("updateMediaLibRevision sql = %s\n", sql);
        ret = sqlite3_exec(m_DevHandle, sql, nullptr, nullptr, nullptr);
    }

    pthread_mutex_unlock(&m_DevSqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::updateMediaLibRevision end!");
    return (ret == SQLITE_OK) ? 0 : -1;
}

bool Iap2MediaSqlite::getMediaDeviceIdBySerialNum(char *serialNum, char *libID, int *outDeviceId,
                                                  char *outlibrev) {
    if (serialNum == nullptr || libID == nullptr || outlibrev == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getMediaDeviceIdBySerialNum param is null!");
        return false;
    }
    commitDeviceLibTransaction();
    Iap2Log::d("Iap2MediaSqlite::getMediaDeviceIdBySerialNum start!");
    bool bExist = false;
    pthread_mutex_lock(&m_DevSqliteMutex);

    if (m_DevHandle != nullptr) {
        char sql[BUFFER_SIZE_1024] = {0};
        snprintf(sql, sizeof(sql), "select %s,%s from %s where %s = '%s' and %s = '%s' ", REV_ID,
                 REV_LIB_REVISION, REV_LIB_TABLE, REV_DEVICE_SERIAL_NUM, serialNum, REV_LIBID,
                 libID);
        Iap2Log::d("getMediaDeviceIdBySerialNum sql = %s\n", sql);
        sqlite3_stmt *stat = nullptr;
        sqlite3_prepare(m_DevHandle, sql, -1, &stat, 0);

        while (sqlite3_step(stat) == SQLITE_ROW) {
            *outDeviceId = sqlite3_column_int(stat, 0);
            const unsigned char *librev = sqlite3_column_text(stat, 1);
            Iap2Log::d("getMediaDeviceIdBySerialNum librev = %s\n", librev);
            if (librev != nullptr) {
                memcpy(outlibrev, reinterpret_cast<const char *>(librev),
                   strlen(reinterpret_cast<const char *>(librev)));
            }
            bExist = true;
            break;
        }

        sqlite3_finalize(stat);
    }

    pthread_mutex_unlock(&m_DevSqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::getMediaDeviceIdBySerialNum end!");
    return bExist;
}

bool Iap2MediaSqlite::getMediaIdByDeviceSerialNum(char *serialNum, int *id) {
    if (serialNum == nullptr || id == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getMediaIdByDeviceSerialNum param is null!");
        return false;
    }
    commitDeviceLibTransaction();
    Iap2Log::d("Iap2MediaSqlite::getMediaIdByDeviceSerialNum start serialNum = %s!", serialNum);
    bool bExist = false;
    pthread_mutex_lock(&m_DevSqliteMutex);

    if (m_DevHandle != nullptr) {
        char sql[BUFFER_SIZE_256] = {0};
        snprintf(sql, sizeof(sql), "select %s from %s where %s = '%s'", REV_ID, REV_LIB_TABLE,
                 REV_DEVICE_SERIAL_NUM, serialNum);
        Iap2Log::d("getMediaIdByDeviceSerialNum sql = %s\n", sql);
        sqlite3_stmt *stat = nullptr;
        sqlite3_prepare(m_DevHandle, sql, -1, &stat, 0);
        if (stat == nullptr) {
            Iap2Log::e("Iap2MediaSqlite::getMediaIdByDeviceSerialNum stat = null!\n");
            pthread_mutex_unlock(&m_DevSqliteMutex);
            return bExist;
        }
        while (sqlite3_step(stat) == SQLITE_ROW) {
            *id = sqlite3_column_int(stat, 0);
            bExist = true;
            break;
        }

        sqlite3_finalize(stat);
    }

    pthread_mutex_unlock(&m_DevSqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::getMediaIdByDeviceSerialNum end!");
    return bExist;
}

int Iap2MediaSqlite::getItemCountByLibId(char *libID) {
    if (libID == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getItemCountByLibId param is null!");
        return -1;
    }
    Iap2Log::d("Iap2MediaSqlite::getItemCountByLibId libID = %s\n", libID);
    int count = 0;
    pthread_mutex_lock(&m_DevSqliteMutex);

    if (m_DevHandle != nullptr) {
        char sql[BUFFER_SIZE_1024] = {0};
        snprintf(sql, sizeof(sql), "select count(*) from %s where %s = '%s' ", REV_LIB_TABLE,  REV_LIBID, libID);
        Iap2Log::d("Iap2MediaSqlite::getItemCountByLibId sql = %s\n", sql);
        sqlite3_stmt *stat = nullptr;
        sqlite3_prepare(m_DevHandle, sql, -1, &stat, 0);
        if (stat == nullptr) {
            Iap2Log::e("Iap2MediaSqlite::getItemCountByLibId stat = null!\n");
            pthread_mutex_unlock(&m_DevSqliteMutex);
            return count;
        }
        if (sqlite3_step(stat) == SQLITE_ROW) {
            count = sqlite3_column_int(stat, 0);
        }

        sqlite3_finalize(stat);
    }

    Iap2Log::d("Iap2MediaSqlite::getItemCountByLibId count = %d\n", count);
    pthread_mutex_unlock(&m_DevSqliteMutex);
    return count;
}

int Iap2MediaSqlite::deleteTheSameItem(char *libID) {
    if (libID == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::deleteTheSameItem param is null!");
        return -1;
    }
    Iap2Log::d("Iap2MediaSqlite::deleteTheSameItem libID = %s\n", libID);
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_DevSqliteMutex);

    if (m_DevHandle != nullptr) {
        char sql[BUFFER_SIZE_1024] = {0};
        snprintf(sql, sizeof(sql), "delete from %s where %s = '%s'",
            REV_LIB_TABLE, REV_LIBID, libID);
        Iap2Log::d("Iap2MediaSqlite::deleteTheSameItem sql = %s\n", sql);
        ret = sqlite3_exec(m_DevHandle, sql, nullptr, nullptr, nullptr);
    }

    Iap2Log::d("Iap2MediaSqlite::deleteTheSameItem ret = %d\n", ret);
    pthread_mutex_unlock(&m_DevSqliteMutex);
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::updateMediaPlaylist(uint64 id, uint64 *items, uint32 num) {
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_SqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::updateMediaPlaylist start!");
    if (m_Handle != nullptr) {
        int size = (num * BUFFER_SIZE_32) + BUFFER_SIZE_256;
        char *sql = new char[size];
        if (sql == nullptr) {
            Iap2Log::e("Iap2MediaSqlite::updateMediaPlaylist new buffer falied!");
            pthread_mutex_unlock(&m_SqliteMutex);
            return -1;
        }
        memset(sql, 0, size);
        char buf[32] = {0};
        char tmpBuf[50] = {0};
        std::string itemstr;

        for (int i = 0; i < num; i++) {
            StringTool::uint64convert2char(items[i], buf, sizeof(buf));
            snprintf(tmpBuf, sizeof(tmpBuf), "%s,", buf);
            itemstr += tmpBuf;
        }
        snprintf(sql, size, "update %s set %s = '%s' where %s = '%s'", PLAYLIST_TABLE,
                 PLAYLIST_ITEMS, itemstr.c_str(), PLAYLIST_PID,
                 StringTool::uint64convert2char(id, buf, sizeof(buf)));

        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
        delete[] sql;
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::updateMediaPlaylist end!");
    return (ret == SQLITE_DONE) ? 0 : -1;
}

int Iap2MediaSqlite::deleteMediaItem(uint64 id) {
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        char sql[BUFFER_SIZE_256] = {0};
        char buf[32] = {0};
        snprintf(sql, sizeof(sql), "delete from %s where %s= '%s'", ITEM_TABLE, ITEM_PID,
                 StringTool::uint64convert2char(id, buf, sizeof(buf)));
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::deleteMediaPlaylist(uint64 id) {
    Iap2Log::i("Iap2MediaSqlite::deleteMediaPlaylist, start id == %lu\n", id);
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        char sql[BUFFER_SIZE_256] = {0};
        char buf[32] = {0};
        snprintf(sql, sizeof(sql), "delete from %s where %s='%s'", PLAYLIST_TABLE, PLAYLIST_PID,
                 StringTool::uint64convert2char(id, buf, sizeof(buf)));
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::deleteMediaPlaylist end!");
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::deleteOutdatedMediaItem(int curLibID) {
    Iap2Log::i("Iap2MediaSqlite::deleteOutdatedMediaItem libid = %d, --------------\n", curLibID);

    if (curLibID < 0) {
        return reset();
    }

    int ret = SQLITE_ERROR;
    char sql[BUFFER_SIZE_128] = {0};
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        snprintf(sql, sizeof(sql), "delete from %s where %s != %d", ITEM_TABLE, ITEM_DEVICE_ID,
                 curLibID);
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "delete from %s where %s != %d", PLAYLIST_TABLE,
                 PLAYLIST_DEVICE_ID, curLibID);
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
        // sqlite3_exec(m_Handle, "VACUUM ; ", 0, 0, 0);
    }
    pthread_mutex_unlock(&m_SqliteMutex);
    pthread_mutex_lock(&m_DevSqliteMutex);
    if (m_DevHandle != nullptr) {
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "delete from %s where %s != %d", REV_LIB_TABLE, REV_ID,
                 curLibID);
        ret = sqlite3_exec(m_DevHandle, sql, nullptr, nullptr, nullptr);
    }
    pthread_mutex_unlock(&m_DevSqliteMutex);
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::reset() {
    Iap2Log::i("Iap2MediaSqlite::reset, start --------------\n");
    int ret = SQLITE_ERROR;
    char sql[BUFFER_SIZE_128] = {0};
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        snprintf(sql, sizeof(sql), "delete from %s", ITEM_TABLE);
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "delete from %s", PLAYLIST_TABLE);
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
        // sqlite3_exec(m_Handle, "VACUUM ; ", 0, 0, 0);
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    pthread_mutex_lock(&m_DevSqliteMutex);
    if (m_DevHandle != nullptr) {
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "delete from %s ", REV_LIB_TABLE);
        ret = sqlite3_exec(m_DevHandle, sql, nullptr, nullptr, nullptr);
    }
    pthread_mutex_unlock(&m_DevSqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::reset end!");
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::resetMediaData(int libid) {
    Iap2Log::i("Iap2MediaSqlite::resetMediaData, start -------------- id = %d\n", libid);
    int ret = SQLITE_ERROR;
    char sql[BUFFER_SIZE_128] = {0};
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        snprintf(sql, sizeof(sql), "delete from %s where %s = %d and %s != %d", ITEM_TABLE,
                 ITEM_DEVICE_ID, libid, ITEM_TYPE, IAP2MediaType::ITUNES_U);
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "delete from %s where %s = %d and %s != 1", PLAYLIST_TABLE,
                 PLAYLIST_DEVICE_ID, libid, PLAYLIST_IS_ITUNES_RADIO_STATION);
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);

        // sqlite3_exec(m_Handle, "VACUUM ; ", 0, 0, 0);
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    pthread_mutex_lock(&m_DevSqliteMutex);
    if (m_DevHandle != nullptr) {
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql),
                 "update %s set %s = "
                 ",%s = 0 where %s = %d ",
                 REV_LIB_REVISION, REV_LAST_UPDATE_PROGRESS, REV_LIB_TABLE, REV_ID, libid);
        ret = sqlite3_exec(m_DevHandle, sql, nullptr, nullptr, nullptr);
    }
    pthread_mutex_unlock(&m_DevSqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::resetMediaData end!");
    return (ret == SQLITE_OK) ? 0 : -1;
}

int Iap2MediaSqlite::resetRadioData(int libid) {
    Iap2Log::i("Iap2MediaSqlite::resetRadioData, start -------------- id = %d\n", libid);
    int ret = SQLITE_ERROR;
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        char sql[BUFFER_SIZE_128] = {0};
        snprintf(sql, sizeof(sql), "delete from %s where %s = %d and %s = %d", ITEM_TABLE,
                 ITEM_DEVICE_ID, libid, ITEM_TYPE, IAP2MediaType::ITUNES_U);
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
        memset(sql, 0, sizeof(sql));
        snprintf(sql, sizeof(sql), "delete from %s where %s = %d and %s = 1", PLAYLIST_TABLE,
                 PLAYLIST_DEVICE_ID, libid, PLAYLIST_IS_ITUNES_RADIO_STATION);
        ret = sqlite3_exec(m_Handle, sql, nullptr, nullptr, nullptr);
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::resetRadioData end!");
    return (ret == SQLITE_OK) ? 0 : -1;
}

bool Iap2MediaSqlite::isItemExist(IAP2MediaItem item) {
    int count = 0;
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        char sql[1024] = {0};
        char buf[32] = {0};
        snprintf(sql, sizeof(sql), "select count(*) from %s where %s = '%s' ", ITEM_TABLE, ITEM_PID,
                 StringTool::uint64convert2char(item.itemPid, buf, sizeof(buf)));
        sqlite3_stmt *stat = nullptr;
        sqlite3_prepare(m_Handle, sql, -1, &stat, 0);

        if (sqlite3_step(stat) == SQLITE_ROW) {
            count = sqlite3_column_int(stat, 0);
        }

        sqlite3_finalize(stat);
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    return (count > 0) ? true : false;
}

void Iap2MediaSqlite::getMeidaTypeByPid(uint64 pid, int *mediaType, int deviceID) {
    Iap2Log::d("Iap2MediaSqlite::getMeidaTypeByPid start!");
    pthread_mutex_lock(&m_SqliteMutex);

    if (m_Handle != nullptr) {
        char sql[BUFFER_SIZE_256] = {0};
        char buf[BUFFER_SIZE_32] = {0};
        snprintf(sql, sizeof(sql), "select %s from %s where %s == %d and %s = '%s' ", ITEM_TYPE,
                 ITEM_TABLE, ITEM_DEVICE_ID, deviceID, ITEM_PID,
                 StringTool::uint64convert2char(pid, buf, sizeof(buf)));
        Iap2Log::d("Iap2MediaSqlite::getMeidaTypeByPid sql = %s\n", sql);
        sqlite3_stmt *stat = nullptr;
        sqlite3_prepare(m_Handle, sql, -1, &stat, 0);

        if (sqlite3_step(stat) == SQLITE_ROW) {
            *mediaType = sqlite3_column_int(stat, 0);
            Iap2Log::d("Iap2MediaSqlite::getMeidaTypeByPid mediaType = %d\n", *mediaType);
        }

        sqlite3_finalize(stat);
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::getMeidaTypeByPid end!");
}

void Iap2MediaSqlite::getPlaylist(IAP2MediaList *mediaList, int deviceID) {
    char sql[1024] = {0};
    snprintf(sql, sizeof(sql),
             "select %s, %s, %s, %s from %s where %s = '%d' and %s != '' and %s = 0 order by %s ",
             PLAYLIST_PID, PLAYLIST_NAME, PLAYLIST_NAME_SORT, PLAYLIST_NAME_SORT_KO, PLAYLIST_TABLE, PLAYLIST_DEVICE_ID,
             deviceID, PLAYLIST_NAME, PLAYLIST_IS_ITUNES_RADIO_STATION, PLAYLIST_NAME_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getPlayListSubContents(IAP2MediaList *mediaList, IAP2MediaList *playlist,
                                             int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getPlayListSubContents deviceID = %d\n", deviceID);

    if (mediaList == nullptr || playlist == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getPlayListSubContents paramter is NULL!");
        return;
    }

    int count = playlist->count;

    for (int i = 0; i < count; i++) {
        IAP2MediaList source;
        getSongsByPlaylist(&source, playlist->items[i].id, deviceID);
        copyMediaList(mediaList, source);
    }
}

void Iap2MediaSqlite::getArtist(IAP2MediaList *mediaList, int deviceID) {
    char sql[1024] = {0};
    char cmd[200] = {0};
    snprintf(cmd, sizeof(cmd), "%s %s",
             "select %s, %s ,%s, %s from %s where %s != '' and %s == %d and %s == %d",
             "group by %s order by %s  ");
    snprintf(sql, sizeof(sql), cmd, ITEM_ARTIST_PID, ITEM_ARTIST, ITEM_ARTIST_SORT, ITEM_ARTIST_SORT_KO,
             ITEM_TABLE, ITEM_ARTIST, ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_DEVICE_ID, deviceID,
             ITEM_ARTIST_PID, ITEM_ARTIST_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getArtistSubContents(IAP2MediaList *mediaList, IAP2MediaList *artistList,
                                           int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getArtistSubContents deviceID = %d\n", deviceID);

    if (mediaList == nullptr || artistList == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getArtistSubContents paramter is NULL!");
        return;
    }

    int count = artistList->count;

    for (int i = 0; i < count; i++) {
        IAP2MediaList source;
        getAlbumByArtist(&source, artistList->items[i].id, deviceID);
        copyMediaList(mediaList, source);
    }
}

void Iap2MediaSqlite::getAlbum(IAP2MediaList *mediaList, int deviceID) {
    char sql[1024] = {0};
    char cmd[200] = {0};
    snprintf(cmd, sizeof(cmd), "%s %s",
             "select %s, %s, %s, %s from %s where %s != '' and %s == %d and %s == %d",
             "group by %s order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_ALBUM_PID, ITEM_ALBUM, ITEM_ALBUM_SORT, ITEM_ALBUM_SORT_KO,
             ITEM_TABLE, ITEM_ALBUM, ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_DEVICE_ID, deviceID, ITEM_ALBUM_PID,
             ITEM_ALBUM_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getAlbumSubContents(IAP2MediaList *mediaList, IAP2MediaList *albumList,
                                          int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getAlbumSubContents deviceID = %d\n", deviceID);

    if (mediaList == nullptr || albumList == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getAlbumSubContents paramter is NULL!");
        return;
    }

    int count = albumList->count;

    for (int i = 0; i < count; i++) {
        IAP2MediaList source;
        getSongsByAlbum(&source, albumList->items[i].id, deviceID);
        copyMediaList(mediaList, source);
    }
}

void Iap2MediaSqlite::getGenre(IAP2MediaList *mediaList, int deviceID) {
    char sql[1024] = {0};
    char cmd[200] = {0};
    snprintf(cmd, sizeof(cmd), "%s %s",
             "select %s, %s, %s, %s from %s where %s != '' and %s == %d and %s == %d ",
             " group by %s order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_GENRE_PID, ITEM_GENRE, ITEM_GENRE_SORT, ITEM_GENRE_SORT_KO,
             ITEM_TABLE, ITEM_GENRE, ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_DEVICE_ID, deviceID, ITEM_GENRE_PID,
             ITEM_GENRE_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getGenreSubContents(IAP2MediaList *mediaList, IAP2MediaList *genreList,
                                          int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getGenreSubContents deviceID = %d\n", deviceID);

    if (mediaList == nullptr || genreList == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getGenreSubContents paramter is NULL!");
        return;
    }

    int count = genreList->count;

    for (int i = 0; i < count; i++) {
        IAP2MediaList source;
        getArtistByGenre(&source, genreList->items[i].id, deviceID);
        copyMediaList(mediaList, source);
    }
}

void Iap2MediaSqlite::getSongs(IAP2MediaList *mediaList, int deviceID) {
    char sql[1024] = {0};
    snprintf(sql, sizeof(sql),
             "select %s, %s, %s, %s from %s where %s == %d and %s == %d  order by %s ", ITEM_PID,
             ITEM_TITLE, ITEM_TITLE_SORT, ITEM_TITLE_SORT_KO, ITEM_TABLE, ITEM_TYPE, IAP2MediaType::MUSIC,
             ITEM_DEVICE_ID, deviceID, ITEM_TITLE_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getComposer(IAP2MediaList *mediaList, int deviceID) {
    char sql[1024] = {0};
    char cmd[200] = {0};
    snprintf(cmd, sizeof(cmd), " %s %s",
             "select %s, %s, %s, %s from %s where %s != '' and %s == %d and %s == %d ",
             " group by %s order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_COMPOSER_PID, ITEM_COMPOSER, ITEM_COMPOSER_SORT, ITEM_COMPOSER_SORT_KO,
             ITEM_TABLE, ITEM_COMPOSER, ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_DEVICE_ID, deviceID,
             ITEM_COMPOSER_PID, ITEM_COMPOSER_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getComposerSubContents(IAP2MediaList *mediaList, IAP2MediaList *composerList,
                                             int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getComposerSubContents deviceID = %d\n", deviceID);

    if (mediaList == nullptr || composerList == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getComposerSubContents paramter is NULL!");
        return;
    }

    int count = composerList->count;

    for (int i = 0; i < count; i++) {
        IAP2MediaList source;
        getAlbumByComposer(&source, composerList->items[i].id, deviceID);
        copyMediaList(mediaList, source);
    }
}

void Iap2MediaSqlite::getAudioBook(IAP2MediaList *mediaList, int deviceID) {
    char sql[1024] = {0};
    char cmd[200] = {0};
    snprintf(cmd, sizeof(cmd), "%s %s",
             "select %s, %s, %s, %s  from %s where %s != '' and %s == %d and %s == %d  ",
             " group by %s order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_ALBUM_PID, ITEM_ALBUM, ITEM_ALBUM_SORT, ITEM_ALBUM_SORT_KO,
             ITEM_TABLE, ITEM_ALBUM, ITEM_TYPE, IAP2MediaType::AUDIOBOOK, ITEM_DEVICE_ID, deviceID,
             ITEM_ALBUM_PID, ITEM_ALBUM_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getPodcast(IAP2MediaList *mediaList, int deviceID) {
    char sql[1024] = {0};
    char cmd[200] = {0};
    snprintf(cmd, sizeof(cmd), "%s %s",
             "select %s, %s, %s, %s from %s where %s != '' and %s == %d and %s == %d ",
             "group by %s order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_ALBUM_PID, ITEM_ALBUM, ITEM_ALBUM_SORT, ITEM_ALBUM_SORT_KO,
             ITEM_TABLE, ITEM_ALBUM, ITEM_TYPE, IAP2MediaType::PODCAST, ITEM_DEVICE_ID, deviceID,
             ITEM_ALBUM_PID, ITEM_ALBUM_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getiTunesRadio(IAP2MediaList *mediaList, int deviceID) {
    char sql[1024] = {0};
    char cmd[200] = {0};
    snprintf(cmd, sizeof(cmd), "%s %s",
             "select %s, %s, %s, %s from %s where %s != '' and %s == 1 and %s == %d group by ",
             "%s order by %s ");
    snprintf(sql, sizeof(sql), cmd, PLAYLIST_PID, PLAYLIST_NAME, PLAYLIST_NAME_SORT, PLAYLIST_NAME_SORT_KO,
             PLAYLIST_TABLE, PLAYLIST_NAME, PLAYLIST_IS_ITUNES_RADIO_STATION, ITEM_DEVICE_ID, deviceID,
             PLAYLIST_PID, PLAYLIST_NAME_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getArtistByGenre(IAP2MediaList *mediaList, uint64 genreid, int deviceID) {
    char sql[1024] = {0};
    char cmd[200] = {0};
    char buf[32] = {0};
    snprintf(cmd, sizeof(cmd), "%s %s", "select %s, %s, %s, %s from %s where  %s == %d ",
             " and %s == %d and %s = '%s' and %s != '' group by %s order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_ARTIST_PID, ITEM_ARTIST, ITEM_ARTIST_SORT, ITEM_ARTIST_SORT_KO,
             ITEM_TABLE, ITEM_DEVICE_ID, deviceID, ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_GENRE_PID,
             StringTool::uint64convert2char(genreid, buf, sizeof(buf)), ITEM_ARTIST,
             ITEM_ARTIST_PID, ITEM_ARTIST_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getArtistSubContentsByGenre(IAP2MediaList *mediaList,
                                                  IAP2MediaList *artistList, uint64 genreid,
                                                  int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getArtistSubContentsByGenre deviceID = %d\n", deviceID);

    if (mediaList == nullptr || artistList == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getArtistSubContentsByGenre paramter is NULL!");
        return;
    }

    int count = artistList->count;

    for (int i = 0; i < count; i++) {
        IAP2MediaList source;
        getAlbumByGenreArtist(&source, genreid, artistList->items[i].id, deviceID);
        copyMediaList(mediaList, source);
    }
}

void Iap2MediaSqlite::getAlbumByArtist(IAP2MediaList *mediaList, uint64 artistid, int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getAlbumByArtist,-getAlbumByArtist-artistid == %lu\n", artistid);
    char sql[1024] = {0};
    char cmd[200] = {0};
    char buf[32] = {0};
    snprintf(cmd, sizeof(cmd), "%s %s",
             "select %s, %s, %s, %s from %s where  %s == %d and %s == %d and %s = '%s' ",
             "group by %s order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_ALBUM_PID, ITEM_ALBUM, ITEM_ALBUM_SORT, ITEM_ALBUM_SORT_KO,
             ITEM_TABLE, ITEM_DEVICE_ID, deviceID, ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_ARTIST_PID,
             StringTool::uint64convert2char(artistid, buf, sizeof(buf)), ITEM_ALBUM_PID,
             ITEM_ALBUM_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getAlbumSubContentsByArtist(IAP2MediaList *mediaList,
                                                  IAP2MediaList *albumList, uint64 artistid,
                                                  int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getAlbumSubContentsByArtist deviceID = %d\n", deviceID);

    if (mediaList == nullptr || albumList == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getAlbumSubContentsByArtist paramter is NULL!");
        return;
    }

    int count = albumList->count;

    for (int i = 0; i < count; i++) {
        IAP2MediaList source;
        getSongsByArtistAlbum(&source, artistid, albumList->items[i].id, deviceID);
        copyMediaList(mediaList, source);
    }
}

void Iap2MediaSqlite::getAlbumByGenreArtist(IAP2MediaList *mediaList, uint64 genreid,
                                            uint64 artistid, int deviceID) {
    char sql[1024] = {0};
    char cmd[200] = {0};
    char genreidStr[32] = {0};
    char artistidStr[32] = {0};
    StringTool::uint64convert2char(genreid, genreidStr, sizeof(genreidStr));
    StringTool::uint64convert2char(artistid, artistidStr, sizeof(artistidStr));
    snprintf(cmd, sizeof(cmd), "%s %s", "select %s, %s, %s, %s from %s where %s == %d ",
             " and %s == %d and %s ='%s' and %s ='%s'  group by %s order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_ALBUM_PID, ITEM_ALBUM, ITEM_ALBUM_SORT, ITEM_ALBUM_SORT_KO,
             ITEM_TABLE, ITEM_DEVICE_ID, deviceID, ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_GENRE_PID, genreidStr,
             ITEM_ARTIST_PID, artistidStr, ITEM_ALBUM_PID, ITEM_ALBUM_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getAlbumSubContentsByGenreArtist(IAP2MediaList *mediaList,
                                                       IAP2MediaList *albumList, uint64 genreid,
                                                       uint64 artistid, int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getAlbumSubContentsByGenreArtist deviceID = %d\n", deviceID);

    if (mediaList == nullptr || albumList == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getAlbumSubContentsByGenreArtist paramter is NULL!");
        return;
    }

    int count = albumList->count;

    for (int i = 0; i < count; i++) {
        IAP2MediaList source;
        getSongsByGenreArtistAlbum(&source, genreid, artistid, albumList->items[i].id, deviceID);
        copyMediaList(mediaList, source);
    }
}

void Iap2MediaSqlite::getAlbumByComposer(IAP2MediaList *mediaList, uint64 composerid,
                                         int deviceID) {
    char sql[1024] = {0};
    char cmd[200] = {0};
    char buf[32] = {0};
    snprintf(cmd, sizeof(cmd), "%s %s",
             "select %s, %s, %s, %s from %s where %s == %d and %s == %d and %s ='%s' ",
             "group by %s order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_ALBUM_PID, ITEM_ALBUM, ITEM_ALBUM_SORT, ITEM_ALBUM_SORT_KO,
             ITEM_TABLE, ITEM_DEVICE_ID, deviceID, ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_COMPOSER_PID,
             StringTool::uint64convert2char(composerid, buf, sizeof(buf)), ITEM_ALBUM_PID,
             ITEM_ALBUM_SORT);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getAlbumSubContentsByComposer(IAP2MediaList *mediaList,
                                                    IAP2MediaList *albumList, uint64 composerid,
                                                    int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getAlbumSubContentsByComposer deviceID = %d\n", deviceID);

    if (mediaList == nullptr || albumList == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getAlbumSubContentsByComposer paramter is NULL!");
        return;
    }

    int count = albumList->count;

    for (int i = 0; i < count; i++) {
        IAP2MediaList source;
        getSongsByComposerAlbum(&source, composerid, albumList->items[i].id, deviceID);
        copyMediaList(mediaList, source);
    }
}

void Iap2MediaSqlite::getSongsByPlaylist(IAP2MediaList *mediaList, uint64 playlistid,
                                         int deviceID) {
    Iap2Log::d("Iap2MediaSqlite::getSongsByPlaylist playlistid = %lu\n", playlistid);
    int count = 0;
    char sql[1024] = {0};
    char buf[32] = {0};
    snprintf(sql, sizeof(sql), "select %s from %s where %s='%s' and %s = '%d'", PLAYLIST_ITEMS,
             PLAYLIST_TABLE, PLAYLIST_PID,
             StringTool::uint64convert2char(playlistid, buf, sizeof(buf)), PLAYLIST_DEVICE_ID,
             deviceID);
    Iap2Log::d("getSongsByPlaylist sql = %s\n", sql);
    sqlite3_stmt *stat = nullptr;
    pthread_mutex_lock(&m_SqliteMutex);
    sqlite3_prepare(m_Handle, sql, -1, &stat, 0);

    while (sqlite3_step(stat) == SQLITE_ROW) {
        uint32 idNum = sqlite3_column_bytes(stat, 0) / sizeof(uint64);
        const unsigned char *ids = sqlite3_column_text(stat, 0);
        std::vector<std::string> strCache;

        if (ids == nullptr) {
            continue;
        }

        std::string src = reinterpret_cast<const char *>(ids);
        int n = stringSplit(src, ',', &strCache);

        if (n <= 0) {
            continue;
        }

        char nameBuffer[BUFFER_SIZE_1024] = {0};
        char sortBuffer[BUFFER_SIZE_1024] = {0};
        char konameBuffer[BUFFER_SIZE_1024] = {0};
        int nameSize = sizeof(nameBuffer);
        int sortSize = sizeof(sortBuffer);
        int konameSize = sizeof(konameBuffer);

        for (int i = 0; i < n; i++) {
            IPODMusicSource source;
            const char *ptr = strCache.at(i).c_str();
            sscanf(ptr, "%lu", &source.id);
            source.index = count;
            memset(nameBuffer, 0, sizeof(nameBuffer));
            memset(sortBuffer, 0, sizeof(sortBuffer));
            memset(konameBuffer, 0, sizeof(konameBuffer));
            nameSize = sizeof(nameBuffer);
            sortSize = sizeof(sortBuffer);
            konameSize = sizeof(konameBuffer);
            getItemName(source.id, nameBuffer, &nameSize, sortBuffer, &sortSize, konameBuffer, &konameSize);
            source.name = nameBuffer;
            source.sort = sortBuffer;
            source.koName = konameBuffer;
            Iap2Log::d("Iap2MediaSqlite::getSongsByPlaylist,index= %u,id = %lu,name = %s\n",
                       source.index, source.id, source.name.c_str());
            mediaList->items.insert(std::make_pair(source.index, source));
            count++;
        }
    }

    mediaList->count = count;
    sqlite3_finalize(stat);
    pthread_mutex_unlock(&m_SqliteMutex);
}

void Iap2MediaSqlite::getSongsByAlbum(IAP2MediaList *mediaList, uint64 albumid, int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getSongsByAlbum, ------ albumid == %lu\n", albumid);
    char sql[1024] = {0};
    char buf[32] = {0};
    snprintf(sql, sizeof(sql),
             "select %s, %s, %s, %s from %s where %s == %d and %s == %d and %s='%s' order by %s ",
             ITEM_PID, ITEM_TITLE, ITEM_TITLE_SORT, ITEM_TITLE_SORT_KO, ITEM_TABLE, ITEM_DEVICE_ID, deviceID,
             ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_ALBUM_PID,
             StringTool::uint64convert2char(albumid, buf, sizeof(buf)), ITEM_ALBUM_TRACK_NO);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getSongsByArtistAlbum(IAP2MediaList *mediaList, uint64 artistid,
                                            uint64 albumid, int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getSongsByArtistAlbum,------ albumid == %lu\n", albumid);
    char sql[1024] = {0};
    char cmd[200] = {0};
    char artistidStr[32] = {0};
    char albumidStr[32] = {0};
    StringTool::uint64convert2char(artistid, artistidStr, sizeof(artistidStr));
    StringTool::uint64convert2char(albumid, albumidStr, sizeof(albumidStr));
    snprintf(cmd, sizeof(cmd), "%s %s",
             "select %s, %s, %s, %s from %s where %s == %d and %s == %d and %s='%s' and %s='%s' ",
             "order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_PID, ITEM_TITLE, ITEM_TITLE_SORT, ITEM_TITLE_SORT_KO,
             ITEM_TABLE, ITEM_DEVICE_ID, deviceID, ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_ARTIST_PID,
             artistidStr, ITEM_ALBUM_PID, albumidStr, ITEM_ALBUM_TRACK_NO);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getSongsByGenreArtistAlbum(IAP2MediaList *mediaList, uint64 genreid,
                                                 uint64 artistid, uint64 albumid, int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getSongsByGenreArtistAlbum,------ artistid == %lu\n", artistid);
    char sql[1024] = {0};
    char cmd[200] = {0};
    char genreidStr[32] = {0};
    char artistidStr[32] = {0};
    char albumidStr[32] = {0};
    StringTool::uint64convert2char(genreid, genreidStr, sizeof(genreidStr));
    StringTool::uint64convert2char(artistid, artistidStr, sizeof(artistidStr));
    StringTool::uint64convert2char(albumid, albumidStr, sizeof(albumidStr));
    snprintf(cmd, sizeof(cmd), "%s %s",
             "select %s, %s, %s, %s from %s where %s == %d and %s == %d and %s='%s'  ",
             " and %s='%s' and %s='%s' order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_PID, ITEM_TITLE, ITEM_TITLE_SORT, ITEM_TITLE_SORT_KO,
             ITEM_TABLE, ITEM_DEVICE_ID, deviceID, ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_GENRE_PID, genreidStr,
             ITEM_ARTIST_PID, artistidStr, ITEM_ALBUM_PID, albumidStr, ITEM_ALBUM_TRACK_NO);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getSongsByComposerAlbum(IAP2MediaList *mediaList, uint64 composerid,
                                              uint64 albumid, int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getSongsByComposerAlbum,------ composerid == %lu\n", composerid);
    char sql[1024] = {0};
    char cmd[200] = {0};
    char composeridStr[32] = {0};
    char albumidStr[32] = {0};
    StringTool::uint64convert2char(composerid, composeridStr, sizeof(composeridStr));
    StringTool::uint64convert2char(albumid, albumidStr, sizeof(albumidStr));
    snprintf(cmd, sizeof(cmd), "%s %s",
             "select %s, %s,%s, %s from %s where %s == %d and %s == %d and %s='%s' and %s='%s' ",
             " order by %s ");
    snprintf(sql, sizeof(sql), cmd, ITEM_PID, ITEM_TITLE, ITEM_TITLE_SORT, ITEM_TITLE_SORT_KO,
             ITEM_TABLE, ITEM_DEVICE_ID, deviceID, ITEM_TYPE, IAP2MediaType::MUSIC, ITEM_COMPOSER_PID,
             composeridStr, ITEM_ALBUM_PID, albumidStr, ITEM_ALBUM_TRACK_NO);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getSongsByAudioBook(IAP2MediaList *mediaList, uint64 audiobookid,
                                          int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getSongsByAudioBook,------ audiobookid == %lu\n", audiobookid);
    char sql[1024] = {0};
    char audiobookidStr[32] = {0};
    StringTool::uint64convert2char(audiobookid, audiobookidStr, sizeof(audiobookidStr));
    snprintf(sql, sizeof(sql),
             "select %s, %s, %s, %s from %s where %s == %d and %s == %d and %s='%s' order by %s ",
             ITEM_PID, ITEM_TITLE, ITEM_TITLE_SORT, ITEM_TITLE_SORT_KO, ITEM_TABLE, ITEM_DEVICE_ID, deviceID,
             ITEM_TYPE, IAP2MediaType::AUDIOBOOK, ITEM_ALBUM_PID, audiobookidStr, ITEM_ALBUM_TRACK_NO);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getSongsByPodcast(IAP2MediaList *mediaList, uint64 podcastid, int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getSongsByPodcast,------ podcastid == %lu\n", podcastid);
    char sql[1024] = {0};
    char podcastidStr[32] = {0};
    StringTool::uint64convert2char(podcastid, podcastidStr, sizeof(podcastidStr));
    snprintf(sql, sizeof(sql),
             "select %s, %s, %s, %s from %s where %s == %d and %s == %d and %s='%s' order by %s ",
             ITEM_PID, ITEM_TITLE, ITEM_TITLE_SORT, ITEM_TITLE_SORT_KO, ITEM_TABLE, ITEM_DEVICE_ID, deviceID,
             ITEM_TYPE, IAP2MediaType::PODCAST, ITEM_ALBUM_PID, podcastidStr, ITEM_ALBUM_TRACK_NO);
    getSource(sql, mediaList);
}

void Iap2MediaSqlite::getSongsByPidList(IAP2MediaList *mediaList, uint64_t *pids, int count,
                                        int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getSongsByPidList,------ count == %d\n", count);
    if (mediaList == nullptr || pids == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::getSongsByPidList paramter is null!");
        return;
    }
    char sql[1024] = {0};
    char pidstr[32] = {0};

    for (int i = 0; i < count; i++) {
        memset(sql, 0, sizeof(sql));
        memset(pidstr, 0, sizeof(pidstr));
        StringTool::uint64convert2char(pids[i], pidstr, sizeof(pidstr));
        snprintf(sql, sizeof(sql),
                 "select %s,%s,%s, %s from %s where %s == %d and %s='%s' order by %s ", ITEM_PID,
                 ITEM_TITLE, ITEM_TITLE_SORT, ITEM_TITLE_SORT_KO, ITEM_TABLE, ITEM_DEVICE_ID, deviceID, ITEM_PID,
                 pidstr, ITEM_TITLE_SORT);
        IAP2MediaList source;
        getSource(sql, &source);
        if (source.count > 0) {
            copyMediaList(mediaList, source);
        } else {
            Iap2Log::e("Iap2MediaSqlite::getSongsByPidList No song information found, pid=%s\n",
                       pidstr);
        }
    }
}

int Iap2MediaSqlite::getMediaItemCount(int deviceID) {
    Iap2Log::i("Iap2MediaSqlite::getMediaItemCount, deviceID = %d\n", deviceID);
    int readCount = 0;
    pthread_mutex_lock(&m_SqliteMutex);
    if (m_Handle != nullptr) {
        char sql[512] = {0};
        snprintf(sql, sizeof(sql), "select count(*) from %s where %s = %d", ITEM_TABLE,
                 ITEM_DEVICE_ID, deviceID);
        Iap2Log::d("Iap2MediaSqlite::getMediaItemCount sql = %s\n", sql);
        sqlite3_stmt *stat = NULL;
        sqlite3_prepare(m_Handle, sql, -1, &stat, 0);
        if (sqlite3_step(stat) == SQLITE_ROW) {
            readCount = sqlite3_column_int(stat, 0);
        }
        sqlite3_finalize(stat);
    } else {
        Iap2Log::e("Iap2MediaSqlite::getMediaItemCount m_Handle is null!\n");
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::getMediaItemCount end! readCount = %d\n", readCount);
    return readCount;
}

int Iap2MediaSqlite::copyMediaList(IAP2MediaList *destList, IAP2MediaList srcList) {
    if (destList == nullptr) {
        Iap2Log::e("Iap2MediaSqlite::copyMediaList dest list is null!");
        return -1;
    }

    int index = destList->count;
    int count = srcList.count;

    for (int i = 0; i < count; i++) {
        destList->items.insert(std::make_pair(index + i, srcList.items[i]));
    }

    destList->count = index + count;
    return destList->count;
}

int Iap2MediaSqlite::getSource(const char *sql, IAP2MediaList *mediaList) {
    Iap2Log::i("Iap2MediaSqlite::getSource, sql = %s\n", sql);
    int count = 0;
    sqlite3_stmt *stat = nullptr;
    pthread_mutex_lock(&m_SqliteMutex);
    sqlite3_prepare(m_Handle, sql, -1, &stat, 0);

    while (sqlite3_step(stat) == SQLITE_ROW) {
        IPODMusicSource source;
        source.index = count;
        const unsigned char *id = sqlite3_column_text(stat, 0);
        if (id != nullptr) {
            source.id = StringTool::char2uint64(reinterpret_cast<const char *>(id));
        } else {
            source.id = 0;
        }
        const unsigned char *pName = sqlite3_column_text(stat, 1);
        if (pName != nullptr) {
            source.name = reinterpret_cast<const char *>(pName);
        } else {
            source.name = "";
        }
        const unsigned char *pSort = sqlite3_column_text(stat, 2);
        if (pSort != nullptr) {
            source.sort = reinterpret_cast<const char *>(pSort);
        } else {
            source.sort = "";
        }
        const unsigned char *pKoName = sqlite3_column_text(stat, 3);
        if (pKoName != nullptr) {
            source.koName = reinterpret_cast<const char *>(pKoName);
        } else {
            source.koName = "";
        }

        // Iap2Log::d("Iap2MediaSqlite::getSource,index= %lu,id = %llu,name = %s koName = %s\n", source.index,
        //            source.id, source.name.c_str(), source.koName.c_str());

        mediaList->items.insert(std::make_pair(source.index, source));
        count++;
        // The maximum number of detection records cannot exceed the upper limit.
        if (count >= MAX_DB_RECORD_COUNT) {
            Iap2Log::d("Iap2MediaSqlite::getSource Current record exceeds maximum online!!!\n");
            break;
        }
    }

    mediaList->count = count;
    sqlite3_finalize(stat);
    pthread_mutex_unlock(&m_SqliteMutex);
    return count;
}

const char *Iap2MediaSqlite::modifyString(std::string &str) {
    // 特殊字符的处理
    for (size_t i = 0; i < str.size(); i++) {
        if (str[i] == '\'') {
            str.insert(i, std::string("\'"));
            i++;
        }
    }

    return str.c_str();
}

bool Iap2MediaSqlite::isItemRemote(uint64 id) {
    bool hide = false;

    if (m_Handle != nullptr) {
        char sql[1024] = {0};
        // snprintf(sql, sizeof(sql), "select %s from %s where %s='%llu'",
        //          ITEM_IS_RESIDENT_ON_DEVICE,
        //          ITEM_TABLE, ITEM_PID, id);
        sqlite3_stmt *stat = nullptr;
        pthread_mutex_lock(&m_SqliteMutex);
        sqlite3_prepare(m_Handle, sql, -1, &stat, 0);

        if (sqlite3_step(stat) == SQLITE_ROW) {
            int ret = sqlite3_column_int(stat, 0);

            if (ret == 0) {
                hide = true;
            }
        }

        sqlite3_finalize(stat);
        pthread_mutex_unlock(&m_SqliteMutex);
    }

    return hide;
}

void Iap2MediaSqlite::getItemName(uint64 id, char *outName, int *outNameSize, char *outSort,
                                  int *outSortSize, char* outKoName, int* outKoNameSize) {
    sqlite3_stmt *stat = nullptr;
    char sql[1024] = {0};
    char idStr[32] = {0};
    StringTool::uint64convert2char(id, idStr, sizeof(idStr));
    snprintf(sql, sizeof(sql), "select %s, %s, %s from %s where %s ='%s'", ITEM_TITLE, ITEM_TITLE_SORT,
             ITEM_TITLE_SORT_KO, ITEM_TABLE, ITEM_PID, idStr);
    sqlite3_prepare(m_Handle, sql, -1, &stat, 0);
    int len = 0;
    Iap2Log::d("getItemName sql = %s\n", sql);

    while (sqlite3_step(stat) == SQLITE_ROW) {
        const unsigned char *tempName = sqlite3_column_text(stat, 0);
        if (tempName != nullptr) {
            len = strlen(reinterpret_cast<const char *>(tempName));
        } else {
            len = 0;
        }
        Iap2Log::d("getItemName name = %s,len = %d\n", tempName, len);

        if (*outNameSize < len) {
            *outNameSize = 0;
            Iap2Log::e("Iap2MediaSqlite::getItemName outName buffer size too less! name = %s",
                       tempName);
        } else {
            *outNameSize = len;
            strncpy(outName, reinterpret_cast<const char *>(tempName), len);
        }

        const unsigned char *tempsort = sqlite3_column_text(stat, 1);
        if (tempsort != nullptr) {
            len = strlen(reinterpret_cast<const char *>(tempsort));
        } else {
            len = 0;
        }
        Iap2Log::d("getItemName sort = %s,len = %d\n", tempsort, len);

        if (*outSortSize < len) {
            *outSortSize = 0;
            Iap2Log::e("Iap2MediaSqlite::getItemName outSort buffer size too less! name = %s",
                       tempsort);
        } else {
            *outSortSize = len;
            strncpy(outSort, reinterpret_cast<const char *>(tempsort), len);
        }

        const unsigned char *tempkoname = sqlite3_column_text(stat, 2);
        if (tempkoname != nullptr) {
            len = strlen(reinterpret_cast<const char *>(tempkoname));
        } else {
            len = 0;
        }
        Iap2Log::d("getItemName sort = %s,len = %d\n", tempkoname, len);

        if (*outKoNameSize < len) {
            *outKoNameSize = 0;
            Iap2Log::e("Iap2MediaSqlite::getItemName outSort buffer size too less! name = %s",
                       tempkoname);
        } else {
            *outKoNameSize = len;
            strncpy(outKoName, reinterpret_cast<const char *>(tempkoname), len);
        }
    }

    sqlite3_finalize(stat);
}

int Iap2MediaSqlite::stringSplit(std::string src, char c, std::vector<std::string> *outVec) {
    if (outVec == NULL || src.empty()) {
        Iap2Log::e("Iap2MediaSqlite::stringSplit paramter is NULL!");
        return -1;
    }

    int start = 0;
    int end = src.find(c, start);

    while (end != -1) {
        std::string str = src.substr(start, end);

        if (!str.empty()) {
            outVec->push_back(str);
        }

        start = end + 1;
        end = src.find(c, start);
    }

    return outVec->size();
}
//////////////////////////////////////////////////////////////////////////////
// check database file size and record max size
void Iap2MediaSqlite::resetCheckCondition() {
    mCurrentCheckRecordCount = -1;
    mNextCheckRecordRealVal = -1;
    mCurrentCheckFileSizeCount = -1;
    mNextCheckFileSizeRealVal = -1;
}
bool Iap2MediaSqlite::checkRecordCountAndCacheSize() {
    bool bResult = true;
    bResult = checkDBSize();

    if (!bResult) {
        Iap2Log::e("Iap2MediaSqlite>>> database file exceeds maximum limit!");
        return false;
    }

    // bResult = checkRecordCount();

    // if (!bResult) {
    //     Iap2Log::e("Iap2MediaSqlite>>> database records exceeds the maximum limit!");
    //     return false;
    // }

    return bResult;
}
bool Iap2MediaSqlite::checkDBSize() {
    bool bResult = true;
    mCurrentCheckFileSizeCount++;

    if (mCurrentCheckFileSizeCount >= mNextCheckFileSizeRealVal) {
        mCurrentCheckFileSizeCount = readDBFileSize(mDBFilePath);
        int step = CHECK_STEP_LEVEL_3;

        // check is less than CHECK_RECORD_COUNT_STAGE_3
        if (mCurrentCheckFileSizeCount <= CHECK_RECORD_COUNT_STAGE_3) {
            step = CHECK_STEP_LEVEL_3;
        } else if (mCurrentCheckFileSizeCount > CHECK_RECORD_COUNT_STAGE_3 &&
                   mCurrentCheckFileSizeCount < CHECK_RECORD_COUNT_STAGE_1) {
            // check more than CHECK_RECORD_COUNT_STAGE_3 and less than CHECK_RECORD_COUNT_STAGE_1
            step = CHECK_STEP_LEVEL_2;
        } else {
            // more than CHECK_RECORD_COUNT_STAGE_1
            step = CHECK_STEP_LEVEL_1;
        }

        // set next check val
        mNextCheckFileSizeRealVal = mCurrentCheckFileSizeCount + step;

        if (mNextCheckFileSizeRealVal >= MAX_DB_FILE_SIZE) {
            mNextCheckFileSizeRealVal = MAX_DB_FILE_SIZE;
        }
    }

    if (mCurrentCheckFileSizeCount >= MAX_DB_FILE_SIZE) {
        return false;
    }

    return true;
}
/*
bool Iap2MediaSqlite::checkRecordCount() {
    bool bResult = true;
    mCurrentCheckRecordCount++;

    if (mCurrentCheckRecordCount >= mNextCheckRecordRealVal) {
        mCurrentCheckRecordCount = readRecordCount();
        int step = CHECK_STEP_LEVEL_3;

        // check is less than CHECK_FILE_SIZE_STAGE_3
        if (mCurrentCheckRecordCount <= CHECK_FILE_SIZE_STAGE_3) {
            step = CHECK_STEP_LEVEL_3;
        } else if (mCurrentCheckRecordCount > CHECK_FILE_SIZE_STAGE_3 &&
                   mCurrentCheckRecordCount < CHECK_FILE_SIZE_STAGE_1) {
            // check more than CHECK_FILE_SIZE_STAGE_3 and less than CHECK_FILE_SIZE_STAGE_1
            step = CHECK_STEP_LEVEL_2;
        } else {
            // more than CHECK_FILE_SIZE_STAGE_1
            step = CHECK_STEP_LEVEL_1;
        }

        // set next check val
        mNextCheckRecordRealVal = mCurrentCheckRecordCount + step;

        if (mNextCheckRecordRealVal >= MAX_DB_RECORD_COUNT) {
            mNextCheckRecordRealVal = MAX_DB_RECORD_COUNT;
        }
    }

    if (mCurrentCheckRecordCount >= MAX_DB_RECORD_COUNT) {
        return false;
    }

    return true;
}
*/
int Iap2MediaSqlite::readRecordCount() {
    Iap2Log::d("Iap2MediaSqlite::readRecordCount start!");
    int readCount = -1;
    pthread_mutex_lock(&m_SqliteMutex);
    if (m_Handle != nullptr) {
        char sql[512] = {0};
        snprintf(sql, sizeof(sql), "select count(*) from %s ", ITEM_TABLE);
        Iap2Log::d("Iap2MediaSqlite::readRecordCount sql = %s\n", sql);
        sqlite3_stmt *stat = NULL;
        sqlite3_prepare(m_Handle, sql, -1, &stat, 0);
        if (sqlite3_step(stat) == SQLITE_ROW) {
            readCount = sqlite3_column_int(stat, 0);
        }
        sqlite3_finalize(stat);
    } else {
        Iap2Log::e("Iap2MediaSqlite::readRecordCount m_Handle is null!\n");
    }

    pthread_mutex_unlock(&m_SqliteMutex);
    Iap2Log::d("Iap2MediaSqlite::readRecordCount end!");
    return readCount;
}
int Iap2MediaSqlite::readDBFileSize(std::string path) {
    struct stat statbuf;
    int size = 0;
    if (stat(path.c_str(), &statbuf) < 0) {
        Iap2Log::e("Iap2MediaSqlite::stat faild errno:%d, [%s]", errno, strerror(errno));
        return size;
    }
    size = statbuf.st_size;
    return size;
}
}  // namespace android

#ifdef __cplusplus
}
#endif /* __cplusplus */
