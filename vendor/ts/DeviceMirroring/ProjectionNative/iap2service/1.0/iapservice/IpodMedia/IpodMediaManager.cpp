/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     IpodMediaManager.cpp
/// @brief    iPod media manager
/// @details  iPod media manager
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-06-28
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-20               wangbaoli         Create.
/////////////////////////////////////////////////////////////////

#include "IpodMediaManager.h"
#include <cutils/properties.h>
#include <locale.h>
#include <stdio.h>
#include <stdlib.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <utils/threads.h>
#include <list>
#include <map>
#include <random>
#include <string>
#include <utility>
#include <vector>
#include <algorithm>
#include "../IapDeviceManager.h"
#include "../util/Chinese2Pinyin.h"
#include "../util/Korean.h"
#include "../util/pinyin.h"

#define IPOD_ITEM_DEFAULT_NAME_ENGLISH "Unknown"  // 空字串默认名称
#define MEDIA_TOP_LIST_SIZE 9

#define MITSUBISHI_CUSTOMERS  // 三菱客户特殊的需求，与通用的需求区分

#define MAX_MEIDA_LIST_COUNT 8000  // 设置播放列表最大个数

#define SYSTEM_LOCALE_NAME "persist.sys.locale"

namespace android {

const char *MEDIA_TOP_LIST_ENGLISH[] = {
    "Playlists", "Artists",    "Albums",   "Genres",       "Songs",
    "Composers", "Audiobooks", "Podcasts", "iTunes Radio",
};

const uint8 JPG_HEADER[] = {0xFF, 0xD8};
const uint8 PNG_HEADER[] = {0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};
const uint8 BMP_HEADER[] = {0x42, 0x4D};

Mutex IpodMediaManager::gLock;

IpodMediaManager *IpodMediaManager::gInstance = nullptr;
void *IpodMediaManager::mLastDeviceHandle = nullptr;
int IpodMediaManager::mLastDeviceID = 0;
int IpodMediaManager::mlastProgress = -1;

IpodMediaManager::IpodMediaManager() {
    mCurrentSystemLanguage = -1;
    mIap2MediaSqlite = new Iap2MediaSqlite();
    mIap2MediaSqlite->open(IPOD_CACHE_PATH);
    updateLanguageConfig(0);
    pthread_mutex_init(&mLock, NULL);
    int err = sem_init(&mSem, 0, 0);

    if (err < 0) {
        Iap2Log::e("IpodMediaManager::IpodMediaManager sem_init failed! err = %d\n", err);
    }

    mRecvMediaDatabaseStatus = -1;
    startMediaInfoUpdateThread();
}

IpodMediaManager::~IpodMediaManager() {
    if (mIap2MediaSqlite != NULL) {
        mIap2MediaSqlite->close();
        delete mIap2MediaSqlite;
        mIap2MediaSqlite = NULL;
    }

    stopMediaInfoUpdateThread();
    sem_destroy(&mSem);
    pthread_mutex_destroy(&mLock);
}

IpodMediaManager *IpodMediaManager::getInstance() {
    if (gInstance != nullptr) {
        return gInstance;
    }

    Mutex::Autolock lock(gLock);

    if (gInstance == nullptr) {
        gInstance = new IpodMediaManager();
    }

    return gInstance;
}

/**
 * get system language config.
 * @brief
 * @note
 * @retval None
 */
void IpodMediaManager::updateLanguageConfig(int type) {
    int language = type;
    if (type <= 0) {
        language = getSystemLanguage();
    }
    if (mCurrentSystemLanguage != language) {
        mCurrentSystemLanguage = language;
        mIap2MediaSqlite->setSortLanguage(mCurrentSystemLanguage);
    }
}

// get system language config.
int IpodMediaManager::getSystemLanguage() {
    char locale[BUFFER_SIZE_128] = {0};
    property_get(SYSTEM_LOCALE_NAME, locale, NULL);
    Iap2Log::d("IpodMediaManager::getSystemLanguage locale name = %s\n", locale);
    int language = ENGLISH_LANGUAGE;
    if (strncmp(locale, "zh", 2) == 0) {
        language = CHINESE_LANGUAGE;
    } else if (strncmp(locale, "ko", 2) == 0) {
        language = KOREAN_LANGUAGE;
    } else {
        language = ENGLISH_LANGUAGE;
    }
    return language;
}

Iap2MediaSqlite *IpodMediaManager::getMediaSqlite() { return mIap2MediaSqlite; }

void IpodMediaManager::startMediaInfoUpdateThread() {
    Iap2Log::i("IpodMediaManager::startMediaInfoUpdateThread");
    mExitMediaUpdateThreadFlag = false;
    pthread_attr_t attr;
    pthread_attr_init(&attr);
    pthread_attr_setdetachstate(&attr, PTHREAD_CREATE_JOINABLE);
    int policy;
    int status, rr_max_priority;
    status = pthread_attr_setschedpolicy(&attr, SCHED_RR);
    rr_max_priority = sched_get_priority_max(SCHED_RR);
    struct sched_param thread_param;
    pthread_attr_getschedparam(&attr, &thread_param);

    thread_param.sched_priority = rr_max_priority;
    Iap2Log::d("IpodMediaManager::startMediaInfoUpdateThread getschedparam val = %d\n",
               thread_param.sched_priority);
    pthread_attr_setschedparam(&attr, &thread_param);
    status_t ret = pthread_create(&mUpdatMediaThreadID, NULL, operateMediaInfoThread, NULL);

    if (ret != 0) {
        Iap2Log::d("startMediaInfoUpdateThread failed:%d \n", ret);
    }

    pthread_attr_destroy(&attr);
}

void IpodMediaManager::stopMediaInfoUpdateThread() {
    Iap2Log::i("IpodMediaManager::stopMediaInfoUpdateThread");
    mExitMediaUpdateThreadFlag = true;
    sem_post(&mSem);

    if (mUpdatMediaThreadID != -1) {
        Iap2Log::d("Wait MediaInfo Update Thread exit");
        pthread_join(mUpdatMediaThreadID, NULL);
        mUpdatMediaThreadID = -1;
    }
}

void *IpodMediaManager::operateMediaInfoThread(void *param) {
    Iap2Log::i("IpodMediaManager::operateMediaInfoThread");
    IpodMediaManager *pMediaManager = IpodMediaManager::getInstance();
    Iap2MediaSqlite *pMediaSqlite = pMediaManager->getMediaSqlite();
    iPod_MediaItem_st *pMediaItem = NULL;
    iPod_Playlist_st *playlist = NULL;
    iPod_PlaylistItems_st *playlistItems = NULL;
    int errCount = 0;

    while (!pMediaManager->mExitMediaUpdateThreadFlag) {
        MEDIASTRU mediainfo;

        if (!pMediaManager->getMediaInfoFromCacheList(&mediainfo)) {
            Iap2Log::e("getMediaInfoFromCacheList failed!");
            errCount++;

            if (errCount > MAX_ERR_COUNT) {
                break;
            }

            continue;
        }

        // check is exit
        if (pMediaManager->mExitMediaUpdateThreadFlag) {
            break;
        }

        errCount = 0;
        int type = mediainfo.type;
        void *data = mediainfo.data;
        uint64_t pidVal = mediainfo.val;
        int deviceID = mediainfo.deviceID;

        switch (type) {
            case IPOD_MEDIALIB_RESET: {
                // Iap2Log::d("operateMediaInfoThread type = IPOD_MEDIALIB_RESET");
                pMediaSqlite->resetMediaData(deviceID);
            } break;

            case IPOD_MEDIALIB_NEW_ITEM: {
                // Iap2Log::d("operateMediaInfoThread type = IPOD_MEDIALIB_NEW_ITEM");
                pMediaItem = reinterpret_cast<iPod_MediaItem_st *>(data);
                iPod_MediaItem_st ipodMediaTableFields;
                memcpy(&ipodMediaTableFields, data, sizeof(iPod_MediaItem_st));
                IAP2MediaItem mediaItem;
                pMediaManager->mediaItemConvert(ipodMediaTableFields, &mediaItem);
                mediaItem.deviceID = deviceID;
                pMediaSqlite->insertMediaItem(mediaItem);
                if (pMediaItem != NULL) {
                    delete pMediaItem;
                    pMediaItem = NULL;
                }
            } break;

            case IPOD_MEDIALIB_DEL_MEDIAITEM: {
                // Iap2Log::d("operateMediaInfoThread type = IPOD_MEDIALIB_DEL_MEDIAITEM");
                pMediaSqlite->deleteMediaItem(pidVal);
            } break;

            case IPOD_MEDIALIB_ITUNERADIO_RESET: {
                // Iap2Log::d("operateMediaInfoThread type = IPOD_MEDIALIB_ITUNERADIO_RESET");
                pMediaSqlite->resetRadioData(deviceID);
            } break;

            case IPOD_MEDIALIB_NEW_PLAYLIST: {
                // Iap2Log::d("operateMediaInfoThread type = IPOD_MEDIALIB_NEW_PLAYLIST");
                playlist = reinterpret_cast<iPod_Playlist_st *>(data);
                iPod_Playlist_st ipodPlaylistTableFields;
                memcpy(&ipodPlaylistTableFields, data, sizeof(iPod_Playlist_st));
                iPod_Playlist_st *test = reinterpret_cast<iPod_Playlist_st *>(data);
                // Iap2Log::i("playlist callback data pid = %llu, title = %s", test->PlaylistPID,
                //            test->PlaylistName);
                // Iap2Log::i("insert playlist table pid = %llu, name = %s",
                //            ipodPlaylistTableFields.PlaylistPID,
                //            ipodPlaylistTableFields.PlaylistName);
                IAP2MediaPlaylist playListItem;
                pMediaManager->mediaItemConvert(ipodPlaylistTableFields, &playListItem);
                playListItem.deviceID = deviceID;
                pMediaSqlite->insertMediaPlaylist(playListItem);
                if (playlist != NULL) {
                    delete playlist;
                    playlist = NULL;
                }
            } break;

            case IPOD_MEDIALIB_PLAYLIST_ITEMS: {
                // Iap2Log::d("operateMediaInfoThread type = IPOD_MEDIALIB_PLAYLIST_ITEMS");
                playlistItems = reinterpret_cast<iPod_PlaylistItems_st *>(data);
                if (playlistItems == NULL) {
                    Iap2Log::d("operateMediaInfoThread playlistItems is NULL\n");
                    break;
                }
                pMediaSqlite->updateMediaPlaylist(playlistItems->PlaylistPID,
                                                  playlistItems->PlaylistContainedItems,
                                                  playlistItems->PlaylistContainedItemsSize);
                delete[] playlistItems->PlaylistContainedItems;
                delete playlistItems;
                playlistItems = NULL;
            } break;

            case IPOD_MEDIALIB_PLAYLIST_DEL_PID: {
                // Iap2Log::d("operateMediaInfoThread type = IPOD_MEDIALIB_PLAYLIST_DEL_PID");
                pMediaSqlite->deleteMediaPlaylist(pidVal);
            } break;

            case IPOD_MEDIALIB_INFO_UPDATE: {
                // Iap2Log::d("operateMediaInfoThread type = IPOD_MEDIALIB_INFO_UPDATE");
                iPod_MediaLibInfo_st *info = reinterpret_cast<iPod_MediaLibInfo_st *>(data);
                if (info == NULL) {
                    Iap2Log::d("operateMediaInfoThread MediaLibInfo is NULL\n");
                    break;
                }
                Iap2Log::i("[iPod] %s: Revision: %s Progress: %d\n", __func__, info->mediaLibRev,
                           info->mediaLibLastUpdateProgress);
                int count = 0;
                if (info->mediaLibLastUpdateProgress == 100) {
                    pMediaManager->mRecvMediaDatabaseStatus = 1;
                    count = pMediaSqlite->getMediaItemCount(deviceID);
                    Iap2Log::d("operateMediaInfoThread Progress = 100, get count = %d\n", count);
                    pMediaSqlite->commitDeviceLibTransaction();
                } else {
                    pMediaManager->mRecvMediaDatabaseStatus = 0;
                    pMediaSqlite->beginDeviveLibTransaction();
                }

                IAP2MediaLibRevision medialibRevision;
                medialibRevision.libName = reinterpret_cast<char *>(info->mediaLibName);
                medialibRevision.libId = reinterpret_cast<char *>(info->mediaLibID);
                medialibRevision.libRevision = reinterpret_cast<char *>(info->mediaLibRev);
                medialibRevision.libType = info->mediaLibType;
                medialibRevision.libUpdateProgress = info->mediaLibLastUpdateProgress;
                medialibRevision.id = deviceID;
                pMediaSqlite->updateMediaLibRevision(medialibRevision);
                // notify app update media progress
                if (mlastProgress != info->mediaLibLastUpdateProgress) {
                    Iap2CallbackManager::IapServiceNotifyApp(
                        mediainfo.handle, IAP_INFO_TYPE_MEDIA_UPDATEPROGRESS,
                        info->mediaLibLastUpdateProgress, count);
                    mlastProgress = info->mediaLibLastUpdateProgress;
                    Iap2Log::d("operateMediaInfoThread mlastProgress = %d\n", mlastProgress);
                }

                delete info;
                info = NULL;
            } break;
        }
        // CACDF-163304 The CPU usage is too high, and every message needs to sleep.
        // When the phone has 20000 songs, sleep will take 30s.
        usleep(300);
    }

    pMediaManager->mUpdatMediaThreadID = -1;
    Iap2Log::d("IpodMediaManager::operateMediaInfoThread exit!");
    return NULL;
}

void IpodMediaManager::resetlastProgress() {
    Iap2Log::d("IpodMediaManager mlastProgress reset  !");
    mlastProgress = -1;
    return;
}

void IpodMediaManager::addMediaInfoToCacheList(MEDIASTRU info) {
    pthread_mutex_lock(&mLock);
    m_MediaCache.push_back(info);
    pthread_mutex_unlock(&mLock);
    sem_post(&mSem);
}

bool IpodMediaManager::getMediaInfoFromCacheList(MEDIASTRU *data) {
    // wait semaphore
    if (sem_wait(&mSem) != 0) {
        Iap2Log::e("getMediaInfoFromCacheList sem_wait failed!");
        return false;
    }

    int result = false;
    pthread_mutex_lock(&mLock);

    if (m_MediaCache.size() > 0) {
        *data = m_MediaCache.front();
        m_MediaCache.pop_front();
        result = true;
    }

    pthread_mutex_unlock(&mLock);
    return result;
}

void IpodMediaManager::iPodMediaLibRevCallback(void *pHandler, uint8_t *mediaLibID,
                                               uint8_t mediaLibIDSize, uint8_t *mediaLibRev,
                                               uint8_t *mediaLibRevSize) {
    Iap2Log::d("IpodMediaManager::iPodMediaLibRevCallback meidalibid = %s,size = %d,bufsize=%d\n",
               mediaLibID, mediaLibIDSize, *mediaLibRevSize);
    IpodMediaManager *pMediaManager = IpodMediaManager::getInstance();
    Iap2MediaSqlite *pMediaSqlite = pMediaManager->getMediaSqlite();
    Iap2CallbackManager *pCallbackManager = Iap2CallbackManager::getInstance();
    DeviceConfig *deviceConfig = pCallbackManager->getDeviceConfigByDeviceHanlder(pHandler);

    if (deviceConfig == NULL) {
        Iap2Log::e("iPodMediaLibRevCallback deiceconfig failed!");
        return;
    }

    char *libid = new char[mediaLibIDSize + 1];

    if (libid == nullptr) {
        Iap2Log::e("iPodMediaLibRevCallback new libid failed!");
        return;
    }

    char *librev = new char[TMP_CACHE_SIZE];

    if (librev == nullptr) {
        Iap2Log::e("iPodMediaLibRevCallback new librev failed!");
        delete[] libid;
        return;
    }
    Mutex::Autolock lock(gLock);
    memset(librev, 0, TMP_CACHE_SIZE);
    memset(libid, 0, mediaLibIDSize + 1);
    strncpy(libid, reinterpret_cast<char *>(mediaLibID), static_cast<int>(mediaLibIDSize));
    if (pMediaSqlite->getItemCountByLibId(libid) > 1) {
        pMediaSqlite->deleteTheSameItem(libid);
    }
    bool bExistFlag = pMediaSqlite->getMediaDeviceIdBySerialNum(deviceConfig->mDeviceSerialNum,
                                                                libid, &mLastDeviceID, librev);
    Iap2Log::d("getMediaDeviceeIdBySerialNum mDeviceSerialNum = %s, libid = %s\n", deviceConfig->mDeviceSerialNum,
               libid);
    Iap2Log::d("getMediaDeviceeIdBySerialNum bExist = %d, deviceID = %d, librev = %s\n", bExistFlag,
               mLastDeviceID, librev);
    memset(mediaLibRev, 0, *mediaLibRevSize);
    *mediaLibRevSize = 0;
    if (!bExistFlag) {
        Iap2Log::d("IpodMediaManager::iPodMediaLibRevCallback medialib not exist! \n");
        // inset medialib table
        IAP2MediaLibRevision medialibRevision;
        medialibRevision.libId = libid;
        if (deviceConfig->mDeviceSerialNum != NULL) {
            medialibRevision.deviceSerialNum = deviceConfig->mDeviceSerialNum;
            pMediaSqlite->insertMediaLibRevision(medialibRevision);
        }

        bool bRet = pMediaSqlite->getMediaIdByDeviceSerialNum(deviceConfig->mDeviceSerialNum,
                                                              &mLastDeviceID);

        if (!bRet) {
            Iap2Log::e("IpodMediaManager::iPodMediaLibRevCallback getMediaIdByDeviceSerialNum err");
            if (libid != nullptr) {
                delete[] libid;
                libid = nullptr;
            }

            if (librev != nullptr) {
                delete[] librev;
                librev = nullptr;
            }
            return;
        }
    } else {
        int len = strlen(librev);
        if (len == 0) {
            Iap2Log::d("IpodMediaManager::iPodMediaLibRevCallback reset media data!\n");
            pMediaSqlite->resetMediaData(mLastDeviceID);
            pMediaSqlite->resetRadioData(mLastDeviceID);
        } else {
            strncpy(reinterpret_cast<char *>(mediaLibRev), librev, len);
            Iap2Log::d("IpodMediaManager::iPodMediaLibRevCallback revison = %s ,len = %d\n",
                       mediaLibRev, len);
            *mediaLibRevSize = len + 1;  // add \0 iaplib required
        }
        // pMediaSqlite->resetMediaData(mLastDeviceID);
        // pMediaSqlite->resetRadioData(mLastDeviceID);
    }

    mLastDeviceHandle = pHandler;
    pMediaManager->mRecvMediaDatabaseStatus = 0;

    if (libid != nullptr) {
        delete[] libid;
    }

    if (librev != nullptr) {
        delete[] librev;
    }
}

void IpodMediaManager::iPodMediaLibCallback(void *pHandler, IPOD_MEDIALIB type, void *data) {
    IpodMediaManager *pMediaManager = IpodMediaManager::getInstance();
    Mutex::Autolock lock(gLock);
    if (mLastDeviceHandle != pHandler) {
        Iap2CallbackManager *pCallbackManager = Iap2CallbackManager::getInstance();
        DeviceConfig *deviceConfig = pCallbackManager->getDeviceConfigByDeviceHanlder(pHandler);
        Iap2MediaSqlite *pMediaSqlite = pMediaManager->getMediaSqlite();

        if (deviceConfig == NULL) {
            Iap2Log::d("iPodMediaLibCallback pDeviceConfig failed!");
            return;
        }
        bool bRet = pMediaSqlite->getMediaIdByDeviceSerialNum(deviceConfig->mDeviceSerialNum,
                                                              &mLastDeviceID);

        if (!bRet) {
            Iap2Log::e("IpodMediaManager::iPodMediaLibCallback getMediaIdByDeviceSerialNum err!");
            return;
        }
    }

    mLastDeviceHandle = pHandler;
    MEDIASTRU mediastru;
    mediastru.deviceID = mLastDeviceID;
    mediastru.handle = pHandler;
    if (IPOD_MEDIALIB_NEW_ITEM != type
        && IPOD_MEDIALIB_INFO_UPDATE != type) {
        // if the type is insert item or delete item, donot print the log
        Iap2Log::d("IpodMediaManager::iPodMediaLibCallback IPOD_MEDIALIB type = %d,device id = %d\n",
               type, mLastDeviceID);
    }
    switch (type) {
        case IPOD_MEDIALIB_RESET: {
            // Iap2Log::d("iPodMediaLibCallback type = IPOD_MEDIALIB_RESET");
            mediastru.type = IPOD_MEDIALIB_RESET;
            pMediaManager->addMediaInfoToCacheList(mediastru);
        } break;

        case IPOD_MEDIALIB_NEW_ITEM: {
            // Iap2Log::d("iPodMediaLibCallback type = IPOD_MEDIALIB_NEW_ITEM");
            iPod_MediaItem_st *mediaItem = new iPod_MediaItem_st();
            memcpy(mediaItem, data, sizeof(iPod_MediaItem_st));
            mediastru.type = IPOD_MEDIALIB_NEW_ITEM;
            mediastru.data = reinterpret_cast<void *>(mediaItem);
            pMediaManager->addMediaInfoToCacheList(mediastru);
        } break;

        case IPOD_MEDIALIB_DEL_MEDIAITEM: {
            // Iap2Log::d("iPodMediaLibCallback type = IPOD_MEDIALIB_DEL_MEDIAITEM");
            uint64_t *mediaItemPid = reinterpret_cast<uint64_t *>(data);
            mediastru.type = IPOD_MEDIALIB_DEL_MEDIAITEM;
            mediastru.val = *mediaItemPid;
            pMediaManager->addMediaInfoToCacheList(mediastru);
        } break;

        case IPOD_MEDIALIB_ITUNERADIO_RESET: {
            // Iap2Log::d("iPodMediaLibCallback type = IPOD_MEDIALIB_ITUNERADIO_RESET");
            mediastru.type = IPOD_MEDIALIB_ITUNERADIO_RESET;
            pMediaManager->addMediaInfoToCacheList(mediastru);
        } break;

        case IPOD_MEDIALIB_NEW_PLAYLIST: {
            // Iap2Log::d("iPodMediaLibCallback type = IPOD_MEDIALIB_NEW_PLAYLIST");
            iPod_Playlist_st *playlist = new iPod_Playlist_st();
            memcpy(playlist, data, sizeof(iPod_Playlist_st));
            mediastru.type = IPOD_MEDIALIB_NEW_PLAYLIST;
            mediastru.data = reinterpret_cast<void *>(playlist);
            pMediaManager->addMediaInfoToCacheList(mediastru);
        } break;

        case IPOD_MEDIALIB_PLAYLIST_ITEMS: {
            // Iap2Log::d("iPodMediaLibCallback type = IPOD_MEDIALIB_PLAYLIST_ITEMS");
            iPod_PlaylistItems_st *playlistItems = new iPod_PlaylistItems_st();
            iPod_PlaylistItems_st *datainfo = reinterpret_cast<iPod_PlaylistItems_st *>(data);
            uint64_t *items = new uint64_t[datainfo->PlaylistContainedItemsSize];
            int len = sizeof(uint64_t) * datainfo->PlaylistContainedItemsSize;
            memcpy(items, datainfo->PlaylistContainedItems, len);
            playlistItems->PlaylistPID = datainfo->PlaylistPID;
            playlistItems->PlaylistContainedItemsSize = datainfo->PlaylistContainedItemsSize;
            playlistItems->PlaylistContainedItems = items;
            mediastru.type = IPOD_MEDIALIB_PLAYLIST_ITEMS;
            mediastru.data = reinterpret_cast<void *>(playlistItems);
            pMediaManager->addMediaInfoToCacheList(mediastru);
        } break;

        case IPOD_MEDIALIB_PLAYLIST_DEL_PID: {
            // Iap2Log::d("iPodMediaLibCallback type = IPOD_MEDIALIB_PLAYLIST_DEL_PID");
            uint64_t *playListPid = reinterpret_cast<uint64_t *>(data);
            mediastru.type = IPOD_MEDIALIB_PLAYLIST_DEL_PID;
            mediastru.val = *playListPid;
            pMediaManager->addMediaInfoToCacheList(mediastru);
        } break;

        case IPOD_MEDIALIB_INFO_UPDATE: {
            // Iap2Log::d("iPodMediaLibCallback type = IPOD_MEDIALIB_INFO_UPDATE");
            iPod_MediaLibInfo_st *medialibInfo = new iPod_MediaLibInfo_st();
            memcpy(medialibInfo, data, sizeof(iPod_MediaLibInfo_st));
            mediastru.type = IPOD_MEDIALIB_INFO_UPDATE;
            mediastru.data = reinterpret_cast<void *>(medialibInfo);
            pMediaManager->addMediaInfoToCacheList(mediastru);
        } break;
    }
}

int IpodMediaManager::resetMediaList(void *handle, uint32 *num) {
    Iap2Log::i("IpodMediaManager:: resetMediaList\n");

    if (handle == NULL || num == NULL) {
        Iap2Log::e("IpodMediaManager::resetMediaList paramter failed!");
        return -1;
    }

    m_MediaLists.clear();
    m_SubMediaLists.clear();
    IAP2MediaList mediaList;
    mediaList.category = IPODCategoryType::ALL;
    mediaList.count = MEDIA_TOP_LIST_SIZE;

    for (uint32 i = 0; i < mediaList.count; i++) {
        IPODMusicSource source;
        source.index = i + 1;
        source.id = i + 1;
        source.name = MEDIA_TOP_LIST_ENGLISH[i];
        source.sort = source.name;
        source.koName = source.name;
        mediaList.items.insert(std::make_pair(i, source));
    }

    m_SubContentsMedia.items.clear();
    m_SubContentsMedia.count = 0;
    m_SubContentsMedia.category = IPODCategoryType::ALL;
    m_SubContentsMedia.subcontents = 0;
    m_SubContentsMedia.parentID = 0;
    m_SubMediaLists.push_back(m_SubContentsMedia);
    mediaList.subcontents = 0;
    m_MediaLists.push_back(mediaList);
    *num = mediaList.count;
    return 0;
}

int IpodMediaManager::selectMeidaList(void *handle, char *serialNum, int index, int level,
                                      uint32 *num) {
    Iap2Log::i("IpodMediaManager:: selectMeidaList serialNum = %s, index = %d,level = %d\n",
               serialNum, index, level);

    if (num == NULL) {
        Iap2Log::e("IpodMediaManager:: selectMeidaList num paramter is NULL!");
        return -1;
    }

    Iap2MediaSqlite *pMediaSqlite = getMediaSqlite();
    int deviceID = 0;
    bool bRet = pMediaSqlite->getMediaIdByDeviceSerialNum(serialNum, &deviceID);

    if (!bRet) {
        Iap2Log::e("IpodMediaManager::selectMeidaList  getMediaIdByDeviceSerialNum failed!");
        return -1;
    }

    if (index == -1) {
        // check is top
        if (m_MediaLists.size() == 0) {
            resetMediaList(handle, num);
        } else {
            if (m_MediaLists.size() > 1) {
                m_MediaLists.pop_back();
                if (m_SubMediaLists.size() > 1) {
                    m_SubMediaLists.pop_back();
                }
            }
            std::list<IAP2MediaList>::reverse_iterator sub = m_SubMediaLists.rbegin();
            if (sub != m_SubMediaLists.rend()) {
                m_SubContentsMedia.count = sub->count;
                m_SubContentsMedia.category = sub->category;
                m_SubContentsMedia.subcontents = 0;
                m_SubContentsMedia.parentID = 0;
                m_SubContentsMedia.items.clear();
                m_SubContentsMedia.items = sub->items;
            }

            std::list<IAP2MediaList>::reverse_iterator iter = m_MediaLists.rbegin();

            if (iter != m_MediaLists.rend()) {
                *num = iter->count;
            }
        }
    } else {
        if (level > static_cast<int32>(m_MediaLists.size() - 1)) {
            Iap2Log::e("IpodMediaManager::selectMeidaList,%s, m_MediaLists.size = %lu\n",
                       "this level has not been created!", m_MediaLists.size());
            return -1;
        } else {
            int32 selectLevel;

            if (level == -1) {
                selectLevel = (m_MediaLists.size() == 0) ? 0 : m_MediaLists.size() - 1;
            } else {
                selectLevel = level;
            }

            // reset sub contentsmedia cache
            m_SubContentsMedia.items.clear();
            m_SubContentsMedia.count = 0;
            m_SubContentsMedia.category = IPODCategoryType::ALL;
            m_SubContentsMedia.subcontents = 0;
            m_SubContentsMedia.parentID = 0;
            Iap2Log::i("IpodMediaManager::selectMeidaList, select level %d\n", selectLevel);

            if (selectLevel == 0) {
                resetMediaList(handle, num);
                IAP2MediaList mediaList;
                mediaList.parentID = index + 1;
                Iap2Log::d("IpodMediaManager::selectMeidaList, mediaList.parentID = %lu\n",
                           mediaList.parentID);
                switch (mediaList.parentID) {
                    case IPODCategoryType::ALL:  // 正在播放
                        Iap2Log::i("IpodMediaManager::selectMeidaList,is now playing select!\n");
                        return -1;

                    case IPODCategoryType::PLAYLIST:  // 播放列表
                        mediaList.category = IPODCategoryType::PLAYLIST;
                        pMediaSqlite->getPlaylist(&mediaList, deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                        m_SubContentsMedia.category = IPODCategoryType::SONGS;
                        pMediaSqlite->getPlayListSubContents(&m_SubContentsMedia, &mediaList,
                                                             deviceID);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                        break;

                    case IPODCategoryType::ARTIST:  // 表演者
                        mediaList.category = IPODCategoryType::ARTIST;
                        pMediaSqlite->getArtist(&mediaList, deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                        m_SubContentsMedia.category = IPODCategoryType::ALBUM;
                        pMediaSqlite->getArtistSubContents(&m_SubContentsMedia, &mediaList,
                                                           deviceID);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                        break;

                    case IPODCategoryType::ALBUM:  // 专辑
                        mediaList.category = IPODCategoryType::ALBUM;
                        pMediaSqlite->getAlbum(&mediaList, deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                        m_SubContentsMedia.category = IPODCategoryType::SONGS;
                        pMediaSqlite->getAlbumSubContents(&m_SubContentsMedia, &mediaList,
                                                          deviceID);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                        break;

                    case IPODCategoryType::GENRE:  // 风格
                        mediaList.category = IPODCategoryType::GENRE;
                        pMediaSqlite->getGenre(&mediaList, deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                        m_SubContentsMedia.category = IPODCategoryType::ARTIST;
                        pMediaSqlite->getGenreSubContents(&m_SubContentsMedia, &mediaList,
                                                          deviceID);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                        break;

                    case IPODCategoryType::SONGS:  // 歌曲
                        mediaList.category = IPODCategoryType::SONGS;
                        pMediaSqlite->getSongs(&mediaList, deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                        m_SubContentsMedia.category = IPODCategoryType::SONGS;
                        copyMediaList(&m_SubContentsMedia, &mediaList);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                        break;

                    case IPODCategoryType::COMPOSER:  // 作曲者
                        mediaList.category = IPODCategoryType::COMPOSER;
                        pMediaSqlite->getComposer(&mediaList, deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                        m_SubContentsMedia.category = IPODCategoryType::ALBUM;
                        pMediaSqlite->getComposerSubContents(&m_SubContentsMedia, &mediaList,
                                                             deviceID);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                        break;

                    case IPODCategoryType::AUDIOBOOK:  // 有声读物
                        mediaList.category = IPODCategoryType::AUDIOBOOK;
                        pMediaSqlite->getAudioBook(&mediaList, deviceID);
                        mediaList.subcontents = 0;
                        break;

                    case IPODCategoryType::PODCAST:  // 播客
                        mediaList.category = IPODCategoryType::PODCAST;
                        pMediaSqlite->getPodcast(&mediaList, deviceID);
                        mediaList.subcontents = 0;
                        break;

                    case IPODCategoryType::RADIO:  // 电台
                        mediaList.category = IPODCategoryType::RADIO;
                        pMediaSqlite->getiTunesRadio(&mediaList, deviceID);
                        mediaList.subcontents = 0;
                        break;

                    default:
                        Iap2Log::d(
                            "IpodMediaManager::selectMeidaList failed! index = %d,level = "
                            "%d,category = %lu\n",
                            index, selectLevel, mediaList.parentID);
                        break;
                }

#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                mediaList.subcontents = m_SubContentsMedia.count;
                Iap2Log::d("IpodMediaManager::selectMeidaList sub contents = %d\n",
                           mediaList.subcontents);
                sortMediaList(&m_SubContentsMedia);
                m_SubMediaLists.push_back(m_SubContentsMedia);
#else
                mediaList.subcontents = 0;
#endif
                *num = mediaList.count;
                m_MediaLists.push_back(mediaList);
            } else if (selectLevel == 1) {
                while (m_MediaLists.size() > 2) {
                    m_MediaLists.pop_back();
                    if (m_SubMediaLists.size() > 2) {
                        m_SubMediaLists.pop_back();
                    }
                }

                IAP2MediaList mediaList;
                std::list<IAP2MediaList>::reverse_iterator iter = m_MediaLists.rbegin();

                if (iter != m_MediaLists.rend()) {
                    mediaList.parentID = iter->items[index].id;
                    Iap2Log::d("IpodMediaManager::selectMeidaList, iter->category = %d\n",
                               iter->category);
                    switch (iter->category) {
                        case IPODCategoryType::ALL:
                            return -1;

                        case IPODCategoryType::PLAYLIST:
                            mediaList.category = IPODCategoryType::SONGS;
                            pMediaSqlite->getSongsByPlaylist(&mediaList, mediaList.parentID,
                                                             deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                            m_SubContentsMedia.category = IPODCategoryType::SONGS;
                            copyMediaList(&m_SubContentsMedia, &mediaList);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                            break;

                        case IPODCategoryType::ARTIST:
                            mediaList.category = IPODCategoryType::ALBUM;
                            pMediaSqlite->getAlbumByArtist(&mediaList, mediaList.parentID,
                                                           deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                            m_SubContentsMedia.category = IPODCategoryType::SONGS;
                            pMediaSqlite->getAlbumSubContentsByArtist(
                                &m_SubContentsMedia, &mediaList, mediaList.parentID, deviceID);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                            break;

                        case IPODCategoryType::ALBUM:
                            mediaList.category = IPODCategoryType::SONGS;
                            pMediaSqlite->getSongsByAlbum(&mediaList, mediaList.parentID, deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                            m_SubContentsMedia.category = IPODCategoryType::SONGS;
                            copyMediaList(&m_SubContentsMedia, &mediaList);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                            break;

                        case IPODCategoryType::GENRE:
                            mediaList.category = IPODCategoryType::ARTIST;
                            pMediaSqlite->getArtistByGenre(&mediaList, mediaList.parentID,
                                                           deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                            m_SubContentsMedia.category = IPODCategoryType::ALBUM;
                            pMediaSqlite->getArtistSubContentsByGenre(
                                &m_SubContentsMedia, &mediaList, mediaList.parentID, deviceID);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                            break;

                        case IPODCategoryType::SONGS: {
                            sendMusicListToDevice(handle, *iter, index, false);
                            *num = iter->count;
                            mediaList.subcontents = 0;
                            return 0;
                        }

                        case IPODCategoryType::COMPOSER:
                            mediaList.category = IPODCategoryType::ALBUM;
                            pMediaSqlite->getAlbumByComposer(&mediaList, mediaList.parentID,
                                                             deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                            m_SubContentsMedia.category = IPODCategoryType::SONGS;
                            pMediaSqlite->getAlbumSubContentsByComposer(
                                &m_SubContentsMedia, &mediaList, mediaList.parentID, deviceID);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                            break;

                        case IPODCategoryType::AUDIOBOOK:
                            mediaList.category = IPODCategoryType::SONGS;
                            pMediaSqlite->getSongsByAudioBook(&mediaList, mediaList.parentID,
                                                              deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                            m_SubContentsMedia.category = IPODCategoryType::SONGS;
                            copyMediaList(&m_SubContentsMedia, &mediaList);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                            break;

                        case IPODCategoryType::PODCAST:
                            mediaList.category = IPODCategoryType::SONGS;
                            pMediaSqlite->getSongsByPodcast(&mediaList, mediaList.parentID,
                                                            deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                            m_SubContentsMedia.category = IPODCategoryType::SONGS;
                            copyMediaList(&m_SubContentsMedia, &mediaList);
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                            break;

                        case IPODCategoryType::RADIO:
                            sendMusicListToDevice(handle, *iter, index, true);
                            *num = iter->count;
                            // playMediaLibraryCollection(m_MusicRadioLibrary.id,
                            //   mediaList.parentID, IAP2MediaCollectionType::PLAYLIST, 0);
                            return 0;

                        default:
                            Iap2Log::d(
                                "IpodMediaManager::selectMeidaList failed! index = %d,level = "
                                "%d,type = %d\n",
                                index, selectLevel, iter->category);
                            break;
                    }

#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                    mediaList.subcontents = m_SubContentsMedia.count;
                    Iap2Log::d("IpodMediaManager::selectMeidaList sub contents = %d\n",
                               mediaList.subcontents);
                    sortMediaList(&m_SubContentsMedia);
                    m_SubMediaLists.push_back(m_SubContentsMedia);
#else
                    mediaList.subcontents = 0;
#endif
                    *num = mediaList.count;
                    m_MediaLists.push_back(mediaList);
                }
            } else if (selectLevel == 2) {
                while (m_MediaLists.size() > 3) {
                    m_MediaLists.pop_back();
                    if (m_SubMediaLists.size() > 3) {
                        m_SubMediaLists.pop_back();
                    }
                }

                std::list<IAP2MediaList>::reverse_iterator iter = m_MediaLists.rbegin();

                if (iter != m_MediaLists.rend()) {
                    Iap2Log::d("IpodMediaManager::selectMeidaList, iter->category = %d\n",
                               iter->category);
                    if (iter->category == IPODCategoryType::ARTIST) {
                        IAP2MediaList mediaList;
                        mediaList.parentID = iter->items[index].id;
                        mediaList.category = IPODCategoryType::ALBUM;
                        pMediaSqlite->getAlbumByGenreArtist(&mediaList, iter->parentID,
                                                            mediaList.parentID, deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                        m_SubContentsMedia.category = IPODCategoryType::SONGS;
                        pMediaSqlite->getAlbumSubContentsByGenreArtist(
                            &m_SubContentsMedia, &mediaList, iter->parentID, mediaList.parentID,
                            deviceID);
                        mediaList.subcontents = m_SubContentsMedia.count;
                        Iap2Log::d("IpodMediaManager::selectMeidaList sub contents = %d\n",
                                   mediaList.subcontents);
                        sortMediaList(&m_SubContentsMedia);
                        m_SubMediaLists.push_back(m_SubContentsMedia);
#else
                        mediaList.subcontents = 0;
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                        *num = mediaList.count;
                        m_MediaLists.push_back(mediaList);
                    } else if (iter->category == IPODCategoryType::ALBUM) {
                        IAP2MediaList mediaList;
                        mediaList.category = IPODCategoryType::SONGS;
                        mediaList.parentID = iter->items[index].id;
                        uint64 parentID = iter->parentID;
                        iter++;

                        if (iter->category == IPODCategoryType::ARTIST) {
                            pMediaSqlite->getSongsByArtistAlbum(&mediaList, parentID,
                                                                mediaList.parentID, deviceID);
                        } else if (iter->category == IPODCategoryType::COMPOSER) {
                            pMediaSqlite->getSongsByComposerAlbum(&mediaList, parentID,
                                                                  mediaList.parentID, deviceID);
                        }

#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                        m_SubContentsMedia.category = IPODCategoryType::SONGS;
                        copyMediaList(&m_SubContentsMedia, &mediaList);
                        mediaList.subcontents = m_SubContentsMedia.count;
                        Iap2Log::d("IpodMediaManager::selectMeidaList sub contents = %d\n",
                                   mediaList.subcontents);
                        sortMediaList(&m_SubContentsMedia);
                        m_SubMediaLists.push_back(m_SubContentsMedia);
#else
                        mediaList.subcontents = 0;
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                        *num = mediaList.count;
                        m_MediaLists.push_back(mediaList);
                    } else if (iter->category == IPODCategoryType::SONGS) {
                        sendMusicListToDevice(handle, *iter, index, false);
                        *num = iter->count;
                        return 0;
                    } else {
                        Iap2Log::d(
                            "IpodMediaManager::selectMeidaList failed! index = %d,level = "
                            "%d,category = %d\n",
                            index, selectLevel, iter->category);
                    }
                }
            } else if (selectLevel == 3) {
                while (m_MediaLists.size() > 4) {
                    m_MediaLists.pop_back();
                    if (m_SubMediaLists.size() > 4) {
                        m_SubMediaLists.pop_back();
                    }
                }

                std::list<IAP2MediaList>::reverse_iterator iter = m_MediaLists.rbegin();

                if (iter != m_MediaLists.rend()) {
                    Iap2Log::d("IpodMediaManager::selectMeidaList, iter->category = %d\n",
                               iter->category);
                    if (iter->category == IPODCategoryType::ALBUM) {
                        IAP2MediaList mediaList;
                        mediaList.parentID = iter->items[index].id;
                        mediaList.category = IPODCategoryType::SONGS;
                        uint64 album_id = mediaList.parentID;
                        uint64 artist_id = iter->parentID;
                        iter++;
                        uint64 genre_id = iter->parentID;
                        pMediaSqlite->getSongsByGenreArtistAlbum(&mediaList, genre_id, artist_id,
                                                                 album_id, deviceID);
#ifdef SUPPORT_SUB_CONTENTS_CONTROL
                        m_SubContentsMedia.category = IPODCategoryType::SONGS;
                        copyMediaList(&m_SubContentsMedia, &mediaList);
                        mediaList.subcontents = m_SubContentsMedia.count;
                        Iap2Log::d("IpodMediaManager::selectMeidaList sub contents = %d\n",
                                   mediaList.subcontents);
                        sortMediaList(&m_SubContentsMedia);
                        m_SubMediaLists.push_back(m_SubContentsMedia);
#else
                        mediaList.subcontents = 0;
#endif  // SUPPORT_SUB_CONTENTS_CONTROL
                        *num = mediaList.count;
                        m_MediaLists.push_back(mediaList);
                    } else if (iter->category == IPODCategoryType::SONGS) {
                        sendMusicListToDevice(handle, *iter, index, false);
                        *num = iter->count;
                        return 0;
                    } else {
                        Iap2Log::d(
                            "IpodMediaManager::selectMeidaList failed! index = %d,level = "
                            "%d,category = %d\n",
                            index, selectLevel, iter->category);
                    }
                }
            } else if (selectLevel == 4) {
                std::list<IAP2MediaList>::reverse_iterator iter = m_MediaLists.rbegin();

                if (iter != m_MediaLists.rend()) {
                    sendMusicListToDevice(handle, *iter, index, false);
                    *num = iter->count;
                    return 0;
                }
            }
        }
    }

    return 0;
}

bool compareMusicSource(const IPODMusicSource &pl, const IPODMusicSource &pr) {
    // Ascending
    return pl.sort < pr.sort;
}

void IpodMediaManager::sortMediaList(IAP2MediaList *source) {
    Iap2Log::i("IpodMediaManager::sortMediaList()");
    if (source == nullptr) {
        Iap2Log::e("IpodMediaManager::sortMediaList paramter is null!");
        return;
    }
    std::vector<IPODMusicSource> tmpVector;
    int count = source->items.size();
    for (int i = 0; i < count; i++) {
        tmpVector.push_back(source->items[i]);
    }
    std::sort(tmpVector.begin(), tmpVector.end(), compareMusicSource);
    for (int i = 0; i < count; i++) {
        source->items[i] = tmpVector[i];
    }
}

void IpodMediaManager::copyMediaList(IAP2MediaList *des, IAP2MediaList *src) {
    des->count = src->count;
    des->category = src->category;
    des->items.clear();
    des->items = src->items;
}

void IpodMediaManager::getMediaTypeByTrackPid(void *handle, char *serialNum, uint64 pid,
                                              int *mediaType) {
    Iap2Log::i("IpodMediaManager::getMediaTypeByTrackPid pid = %llu", pid);
    if (mRecvMediaDatabaseStatus != 1) {
        *mediaType = 0;
        Iap2Log::d("IpodMediaManager::getMediaTypeByTrackPid media is loading... media tyep = 0\n");
        return;
    }
    Iap2MediaSqlite *pMediaSqlite = getMediaSqlite();
    int deviceID = 0;
    bool bRet = pMediaSqlite->getMediaIdByDeviceSerialNum(serialNum, &deviceID);
    pMediaSqlite->getMeidaTypeByPid(pid, mediaType, deviceID);
}

int IpodMediaManager::getMediaListRecord(void *handle, int startIndex, int conunt,
                                         IPODMusicList *musiclist) {
    Iap2Log::i("IpodMediaManager::getMediaListRecord startIndex = %d,conunt = %d\n", startIndex,
               conunt);

    if (musiclist == NULL) {
        Iap2Log::i("IpodMediaManager::getMediaListRecord, musiclist is null!\n");
        return PARAMTER_ERR;
    }

    std::list<IAP2MediaList>::reverse_iterator iter = m_MediaLists.rbegin();

    if (iter != m_MediaLists.rend()) {
        if (startIndex > iter->count) {
            Iap2Log::e("IpodMediaManager::getMediaListRecord, %s\n",
                       "startIndex is greater than top list size!");
            return EXEC_ERR;
        }

        if (startIndex + conunt > iter->count) {
            conunt = iter->count - startIndex;
        }

        for (uint32 i = 0; i < conunt; i++) {
            IPODMusicSource source;
            source.index = iter->items[i + startIndex].index;
            source.id = iter->items[i + startIndex].id;

            if (iter->items[i + startIndex].name.empty()) {
                source.name = IPOD_ITEM_DEFAULT_NAME_ENGLISH;
                source.sort = IPOD_ITEM_DEFAULT_NAME_ENGLISH;
                source.koName = IPOD_ITEM_DEFAULT_NAME_ENGLISH;
            } else {
                source.name = iter->items[i + startIndex].name;
                source.sort = iter->items[i + startIndex].sort;
                source.koName = iter->items[i + startIndex].koName;
            }

            musiclist->elements.push_back(source);
        }

        musiclist->size = conunt;
        musiclist->start = startIndex;
        musiclist->end = startIndex + musiclist->size - 1;
        musiclist->categorytype = iter->category;
        musiclist->totalnum = iter->count;
        musiclist->level = m_MediaLists.size() - 1;
        musiclist->subcontents = iter->subcontents;
    }

    Iap2Log::i("IpodMediaManager::getMediaListRecord, startIndex = %d, readCount = %d\n",
               startIndex, conunt);
    return conunt;
}

int IpodMediaManager::getNowPlayingList(void *handle, char *serialNum, int startIndex, int count,
                                        IPODMusicList *musiclist) {
    Iap2Log::i("IpodMediaManager::getNowPlayingList startIndex = %d,count = %d\n", startIndex,
               count);

    if (musiclist == NULL) {
        Iap2Log::i("IpodMediaManager::getNowPlayingList, musiclist is null!\n");
        return PARAMTER_ERR;
    }
    uint64_t *itemIDs = new uint64_t[count];
    if (itemIDs == nullptr) {
        Iap2Log::e("IpodMediaManager::getNowPlayingList new buffer failed!");
        return ERR;
    }
    int ret = iPod_GetPlaybackList(handle, startIndex, startIndex + count, itemIDs);
    if (ret != IPOD_RET_OK) {
        Iap2Log::e("IpodMediaManager::getNowPlayingList iPod_GetPlaybackList failed! err=%d", ret);
        return ERR;
    }
    IAP2MediaList medialist;
    Iap2MediaSqlite *pMediaSqlite = getMediaSqlite();
    int deviceID = 0;
    bool bRet = pMediaSqlite->getMediaIdByDeviceSerialNum(serialNum, &deviceID);
    if (!bRet) {
        Iap2Log::e("IpodMediaManager::getNowPlayingList  getMediaIdByDeviceSerialNum failed!");
        return -1;
    }
    Iap2Log::d("IpodMediaManager::getNowPlayingList, device id = %d\n", deviceID);
    pMediaSqlite->getSongsByPidList(&medialist, itemIDs, count, deviceID);

    for (int i = 0; i < medialist.count; i++) {
        IPODMusicSource source;
        if (startIndex == 0) {
            source.index = i;
        } else {
            source.index = startIndex + i;
        }
        source.id = medialist.items[i].id;
        if (medialist.items[i].name.empty()) {
            source.name = IPOD_ITEM_DEFAULT_NAME_ENGLISH;
            source.sort = IPOD_ITEM_DEFAULT_NAME_ENGLISH;
            source.koName = IPOD_ITEM_DEFAULT_NAME_ENGLISH;
        } else {
            source.name = medialist.items[i].name;
            source.sort = medialist.items[i].sort;
            source.koName = medialist.items[i].koName;
        }

        musiclist->elements.push_back(source);
    }
    musiclist->size = medialist.count;
    musiclist->start = startIndex;
    musiclist->end = startIndex + musiclist->size - 1;
    musiclist->categorytype = medialist.category;
    musiclist->totalnum = medialist.count;
    musiclist->level = -1;
    musiclist->subcontents = 0;
    Iap2Log::d("IpodMediaManager::getNowPlayingList, count = %d\n", musiclist->size);
    return musiclist->size;
}

bool IpodMediaManager::checkSubContentsCanPlay() {
    if (m_SubContentsMedia.count <= 0) {
        return false;
    }

    if (m_SubContentsMedia.category == IPODCategoryType::SONGS) {
        return true;
    }

    return false;
}

int IpodMediaManager::playCurrentAllSongs(void *handle, bool bChangeMode) {
    Iap2Log::i("IpodMediaManager::playCurrentAllSongs bchange mode = %d\n", bChangeMode);

    if (!checkSubContentsCanPlay()) {
        Iap2Log::i("IpodMediaManager::playCurrentAllSongs Cannot execute.category = %d,count=%d\n",
                   m_SubContentsMedia.category, m_SubContentsMedia.count);
        return ERR;
    }

    if (bChangeMode) {
        // get Current platy mode
        IPOD_PLAY_MODE_SHUFFLE mode;
        int ret = iPod_GetShuffle(handle, &mode);

        if (ret != IPOD_RET_OK) {
            Iap2Log::e("IpodMediaManager::playCurrentAllSongs get shuffle failed! ret = %d\n", ret);
            return ERR;
        }

        if (mode != IPOD_PLAY_MODE_SHUFFLE_OFF) {
            iPod_SetShuffle(handle, IPOD_PLAY_MODE_SHUFFLE_OFF);
        }
    }

    Iap2Log::i("IpodMediaManager::playCurrentAllSongs mediacount = %d\n", m_SubContentsMedia.count);
    sendMusicListToDevice(handle, m_SubContentsMedia, 0, false);
    return 0;
}

int IpodMediaManager::shufflePlayCurrentAllSongs(void *handle, bool bChangeMode) {
    Iap2Log::i("IpodMediaManager::shufflePlayCurrentAllSongs bchange mode = %d\n", bChangeMode);

    if (!checkSubContentsCanPlay()) {
        Iap2Log::i("IpodMediaManager::shufflePlayCurrentAllSongs Cannot execute.type=%d,count=%d\n",
                   m_SubContentsMedia.category, m_SubContentsMedia.count);
        return ERR;
    }

    if (bChangeMode) {
        // get Current platy mode
        IPOD_PLAY_MODE_SHUFFLE mode;
        int ret = iPod_GetShuffle(handle, &mode);

        if (ret != IPOD_RET_OK) {
            Iap2Log::e("IpodMediaManager::shufflePlayCurrentAllSongs get shuffle failed!ret = %d\n",
                       ret);
            return ERR;
        }

        if (mode == IPOD_PLAY_MODE_SHUFFLE_OFF) {
            iPod_SetShuffle(handle, IPOD_PLAY_MODE_SHUFFLE_TRACKS);
        }
    }

    Iap2Log::i("IpodMediaManager::playCurrentAllSongs mediacount = %d\n", m_SubContentsMedia.count);
    IAP2MediaList *tmpMusicList = new IAP2MediaList();

    if (tmpMusicList == nullptr) {
        Iap2Log::e("IpodMediaManager::shufflePlayCurrentAllSongs new medialist failed!");
        return ERR;
    }

    copyMediaList(tmpMusicList, &m_SubContentsMedia);
    shuffleRandomMediaList(tmpMusicList);
    sendMusicListToDevice(handle, *tmpMusicList, 0, false);
    tmpMusicList->items.clear();
    delete tmpMusicList;
    return 0;
}

void IpodMediaManager::shuffleRandomMediaList(IAP2MediaList *medialist) {
    Iap2Log::i("IpodMediaManager::shuffleRandomMediaList");

    if (medialist == nullptr) {
        Iap2Log::e("IpodMediaManager::shuffleRandomMediaList paramter is null!");
        return;
    }

    int count = medialist->items.size();
    std::vector<int> v(count);

    for (int i = 0; i < count; i++) {
        v[i] = i;
    }

    std::random_device rd;
    std::mt19937 g(rd());

    std::shuffle(v.begin(), v.end(), g);
    std::map<uint32, IPODMusicSource> items;
    items = medialist->items;
    medialist->items.clear();

    for (int i = 0; i < count; i++) {
        medialist->items.insert(std::make_pair(i, items[v[i]]));
    }

    items.clear();
}

int IpodMediaManager::getSubContentsAllMediaItems(void *handle, int startIndex, int conunt,
                                                  IPODMusicList *musiclist) {
    Iap2Log::i("IpodMediaManager::getSubContentsAllMediaItems startIndex = %d,conunt = %d\n",
               startIndex, conunt);

    if (musiclist == NULL) {
        Iap2Log::i("IpodMediaManager::getSubContentsAllMediaItems, musiclist is null!\n");
        return PARAMTER_ERR;
    }

    if (startIndex > m_SubContentsMedia.count) {
        Iap2Log::e("IpodMediaManager::getSubContentsAllMediaItems, %s\n",
                   "startIndex is greater than m_SubContentsMedia size!");
        return EXEC_ERR;
    }

    if (startIndex + conunt > m_SubContentsMedia.count) {
        conunt = m_SubContentsMedia.count - startIndex;
    }

    for (uint32 i = 0; i < conunt; i++) {
        IPODMusicSource source;
        source.index = m_SubContentsMedia.items[i + startIndex].index;
        source.id = m_SubContentsMedia.items[i + startIndex].id;
        // 处理名字为空的数据
        if (m_SubContentsMedia.items[i + startIndex].name.empty()) {
            source.name = IPOD_ITEM_DEFAULT_NAME_ENGLISH;
            source.sort = IPOD_ITEM_DEFAULT_NAME_ENGLISH;
            source.koName = IPOD_ITEM_DEFAULT_NAME_ENGLISH;
        } else {
            source.name = m_SubContentsMedia.items[i + startIndex].name;
            source.sort = m_SubContentsMedia.items[i + startIndex].sort;
            source.koName = m_SubContentsMedia.items[i + startIndex].koName;
        }

        musiclist->elements.push_back(source);
    }

    musiclist->size = conunt;
    musiclist->start = startIndex;
    musiclist->end = startIndex + musiclist->size - 1;
    musiclist->categorytype = m_SubContentsMedia.category;
    musiclist->totalnum = m_SubContentsMedia.count;
    musiclist->level = m_MediaLists.size() - 1;
    musiclist->subcontents = m_SubContentsMedia.subcontents;
    Iap2Log::i("IpodMediaManager::getSubContentsAllMediaItems end! count = %d\n", conunt);
    return conunt;
}

bool IpodMediaManager::saveArtworkToFile(uint8_t *data, int len, char *outPath) {
    Iap2Log::i("IpodMediaManager::saveArtworkToFile");

    if (data == NULL || outPath == NULL) {
        Iap2Log::e("IpodMediaManager::saveArtworkToFile paramter is NULL!");
        return false;
    }

    // delete old file
    char buf[128] = {0};
    char path[128] = {0};
    // 不需要删除,每次重新写时会清除上一次的数据
    // snprintf(buf, sizeof(buf), "rm -rf %s/album_artwork.*", IPOD_CACHE_PATH);
    // system(buf);
    if (mkdir(IPOD_CACHE_PATH, S_IRWXU) < 0) {
        Iap2Log::d("IpodMediaManager::mkdir %s exists or faild\n", IPOD_CACHE_PATH);
    }

    // save file
    if (memcmp(data, JPG_HEADER, sizeof(JPG_HEADER)) == 0) {
        snprintf(path, sizeof(path), "%s/album_artwork.jpg", IPOD_CACHE_PATH);
    } else if (memcmp(data, PNG_HEADER, sizeof(PNG_HEADER)) == 0) {
        snprintf(path, sizeof(path), "%s/album_artwork.png", IPOD_CACHE_PATH);
    } else if (memcmp(data, BMP_HEADER, sizeof(BMP_HEADER)) == 0) {
        snprintf(path, sizeof(path), "%s/album_artwork.bmp", IPOD_CACHE_PATH);
    } else {
        snprintf(path, sizeof(path), "%s/album_artwork.jpg", IPOD_CACHE_PATH);
    }

    FILE *file = fopen(path, "wb+");

    if (file != NULL) {
        fwrite(data, len, 1, file);
        fclose(file);
    } else {
        Iap2Log::e("IpodMediaManager::saveArtworkToFile open path failed! path = %s\n", path);
        return false;
    }

    memcpy(outPath, path, strlen(path));
    return true;
}

bool IpodMediaManager::saveCarPlayArtworkToFile(uint8_t *data, int len, char *outPath) {
    Iap2Log::i("IpodMediaManager::saveCarPlayArtworkToFile");

    if (data == NULL || outPath == NULL) {
        Iap2Log::e("IpodMediaManager::saveCarPlayArtworkToFile paramter is NULL!");
        return false;
    }

    // delete old file
    char buf[128] = {0};
    char path[128] = {0};
    if (mkdir(IPOD_CACHE_PATH, S_IRWXU) < 0) {
        Iap2Log::d("IpodMediaManager::mkdir %s exists or faild\n", IPOD_CACHE_PATH);
    }

    // save file
    if (memcmp(data, JPG_HEADER, sizeof(JPG_HEADER)) == 0) {
        snprintf(path, sizeof(path), "%s/carplay_album_artwork.jpg", IPOD_CACHE_PATH);
    } else if (memcmp(data, PNG_HEADER, sizeof(PNG_HEADER)) == 0) {
        snprintf(path, sizeof(path), "%s/carplay_album_artwork.png", IPOD_CACHE_PATH);
    } else if (memcmp(data, BMP_HEADER, sizeof(BMP_HEADER)) == 0) {
        snprintf(path, sizeof(path), "%s/carplay_album_artwork.bmp", IPOD_CACHE_PATH);
    } else {
        snprintf(path, sizeof(path), "%s/carplay_album_artwork.jpg", IPOD_CACHE_PATH);
    }

    FILE *file = fopen(path, "wb+");

    if (file != NULL) {
        fwrite(data, len, 1, file);
        fclose(file);
    } else {
        Iap2Log::e("IpodMediaManager::saveCarPlayArtworkToFile open path failed! path = %s\n",
                   path);
        return false;
    }

    memcpy(outPath, path, strlen(path));
    return true;
}

void IpodMediaManager::removeArtworkFile() {
    char path[BUFFER_SIZE_128] = {0};
    snprintf(path, sizeof(path), "%s/album_artwork.jpg", IPOD_CACHE_PATH);
    Iap2Log::d("IpodMediaManager::removeArtworkFile path = %s\n", path);
    if (remove(path) < 0) {
        Iap2Log::e("IpodMediaManager::removeArtworkFile errno:%d, [%s]", errno, strerror(errno));
    }
}

void IpodMediaManager::removeCarPlayArtworkFile() {
    char path[BUFFER_SIZE_128] = {0};
    snprintf(path, sizeof(path), "%s/carplay_album_artwork.jpg", IPOD_CACHE_PATH);
    Iap2Log::d("IpodMediaManager::removeCarPlayArtworkFile path = %s\n", path);
    if (remove(path) < 0) {
        Iap2Log::e("IpodMediaManager::removeCarPlayArtworkFile errno:%d, [%s]", errno, strerror(errno));
    }
}

int IpodMediaManager::sendMusicListToDevice(void *handle, IAP2MediaList musiclist, int playindex,
                                            bool isRadio) {
    Iap2Log::i("IpodMediaManager::sendMusicListToDevice playindex = %d, isRadio = %d,count = %d\n",
               playindex, isRadio, musiclist.count);
    int count = musiclist.count;
    int startIndex = 0;
    int index = playindex;
    // 超过最大歌曲数时，只取当前索引的附近的8000首歌曲发送
    if (count > MAX_MEIDA_LIST_COUNT) {
        startIndex = playindex - (MAX_MEIDA_LIST_COUNT / 2);
        int endIndex = playindex + (MAX_MEIDA_LIST_COUNT / 2);
        if (startIndex < 0) {
            endIndex += abs(startIndex);
            startIndex = 0;
        }
        if (endIndex > count) {
            startIndex -= (endIndex - count);
        }
        count = MAX_MEIDA_LIST_COUNT;
        index = playindex - startIndex;
        Iap2Log::d("IpodMediaManager::sendMusicListToDevice limit MAX, strat = %d,index = %d\n",
                   startIndex, index);
    }
    uint64 *itemIDs = new uint64[count];

    if (itemIDs == NULL) {
        Iap2Log::e("sendMusicListToDevice new  buffer fialed! \n");
        return -1;
    }

    for (uint32 i = 0; i < count; i++) {
        itemIDs[i] = musiclist.items[i + startIndex].id;
    }
    int ret = iPod_PlaySongbyPID(handle, index, (uint8_t)isRadio, itemIDs, count);

    if (ret != IPOD_RET_OK) {
        Iap2Log::e("iPod_PlaySongbyPID failed! err = %d\n", ret);
    }

    delete[] itemIDs;
    return musiclist.count;
}

void IpodMediaManager::convertEncodingFormat(const std::string &srcStr, std::string &enStr,
                                             std::string &zhStr, std::string &koStr) {
    if (srcStr.size() <= 0) {
        return;
    }
    // chinese encoding format
    Chinese2Pinyin::Chinese2PinyinComplete(srcStr, zhStr);
    // english
    enStr = srcStr;
    // korean
    Korean::Korean2InitialSortString(srcStr, koStr);
}

CODE_FORMAT IpodMediaManager::getCodeFormat(char *code, int len, char *out, int *outsize) {
    if (code == nullptr) {
        Iap2Log::e("IpodMediaManager::getCodeFormat paramter failed!");
        return UNKNOWN_CODE;
    }

    // Iap2Log::i("IpodMediaManager::getCodeFormat code = %s\n", code);
    bool bRet = false;
    // check is english
    bRet = isEnglishFormat(code, len);

    if (bRet) {
        *outsize = len;
        memcpy(out, code, len);
        // Iap2Log::i("getCodeFormat is ENGLISH_CODE!");
        return ENGLISH_CODE;
    }

    // check is chinese
    // bRet = isChineseFormat(code, len, out, outsize);
    // if (bRet) {
    //     Iap2Log::i("getCodeFormat is CHINESE_CODE!");
    //     return CHINESE_CODE;
    // }
    // other language
    *outsize = len;
    memcpy(out, code, len);
    // Iap2Log::i("getCodeFormat is OTHER_CODE!");
    return OTHER_CODE;
}

bool IpodMediaManager::isEnglishFormat(char *code, int len) {
    if (code == nullptr) {
        Iap2Log::e("IpodMediaManager::isEnglishFormat paramter failed!");
        return false;
    }

    if ((code[0] >= 'A' && code[0] <= 'Z') || (code[0] >= 'a' && code[0] <= 'z')) {
        return true;
    }

    return false;
}

bool IpodMediaManager::isChineseFormat(char *code, int len, char *out, int *outsize) {
    if (code == nullptr || out == nullptr) {
        Iap2Log::e("IpodMediaManager::isChineseFormat paramter failed!");
        return false;
    }

    // Iap2Log::i("IpodMediaManager::isChineseFormat code = %s\n", code);
    bool isChineseFlag = true;
    wchar_t *WStr = nullptr;
    // setlocale(LC_ALL, "en_GB");
    int size = strlen(code) + 1;
    WStr = new wchar_t[size];
    int ret = mbstowcs(WStr, code, size);

    if (ret <= 0) {
        isChineseFlag = false;
    }

    // setlocale(LC_ALL, "");
    // check is chinese
    Pinyin pinyin;

    if (isChineseFlag && pinyin.IsChinese(WStr[0])) {
        std::vector<std::string> pinyincode = pinyin.GetPinyins(WStr[0]);
        Iap2Log::d("isChineseFormat pinyincode.size =%lu", pinyincode.size());
        *outsize = pinyincode[0].size();
        memcpy(out, pinyincode[0].c_str(), *outsize);
        isChineseFlag = true;
    } else {
        isChineseFlag = false;
    }

    delete[] WStr;
    return isChineseFlag;
}

void IpodMediaManager::mediaItemConvert(iPod_MediaItem_st inData, IAP2MediaItem *outData) {
    if (outData == nullptr) {
        Iap2Log::e("IpodMediaManager::mediaItemConvert IAP2MediaItem paramter is null!");
        return;
    }
    std::string enStr, zhStr, koStr;
    // id
    outData->itemPid = inData.PID;
    // type
    outData->mediaType = inData.Type;
    // album track no
    outData->albumTrackNo = inData.AlbumTrackNo;
    // title
    outData->title = reinterpret_cast<char *>(inData.Title);
    // title sort
    convertEncodingFormat(outData->title, enStr, zhStr, koStr);
    outData->titleSort = mCurrentSystemLanguage == CHINESE_LANGUAGE ? zhStr : enStr;
    outData->titleSort_en = enStr;
    outData->titleSort_zh = zhStr;
    outData->titleSort_ko = koStr;
    // albumID
    outData->albumID = inData.AlbumPID;
    // album
    outData->album = reinterpret_cast<char *>(inData.Album);
    // album sort
    enStr.clear();
    zhStr.clear();
    koStr.clear();
    convertEncodingFormat(outData->album, enStr, zhStr, koStr);
    outData->albumSort = mCurrentSystemLanguage == CHINESE_LANGUAGE ? zhStr : enStr;
    outData->albumSort_en = enStr;
    outData->albumSort_zh = zhStr;
    outData->albumSort_ko = koStr;
    // ArtistPID
    outData->artistID = inData.ArtistPID;
    // Artist
    outData->artist = reinterpret_cast<char *>(inData.Artist);
    // artist sort
    enStr.clear();
    zhStr.clear();
    koStr.clear();
    convertEncodingFormat(outData->artist, enStr, zhStr, koStr);

#ifdef MITSUBISHI_CUSTOMERS
    // 客户的需求，Artist排序的时候去掉"The "之后在进行排序
    char *pFilterStr1 = "The ";
    char *pFilterStr2 = "the ";
    char *pFilterStr3 = "THE ";
    int tempLen = strlen(pFilterStr1);
    if (strncmp(enStr.c_str(), pFilterStr1, tempLen) == 0 ||
        strncmp(enStr.c_str(), pFilterStr2, tempLen) == 0 ||
        strncmp(enStr.c_str(), pFilterStr3, tempLen) == 0) {
        outData->artistSort =
            mCurrentSystemLanguage == CHINESE_LANGUAGE ? zhStr : enStr.substr(tempLen);
        outData->artistSort_en = enStr.substr(tempLen);
        outData->artistSort_ko = outData->artistSort_en;
        outData->artistSort_zh = zhStr;
    } else {
        outData->artistSort = mCurrentSystemLanguage == CHINESE_LANGUAGE ? zhStr : enStr;
        outData->artistSort_en = enStr;
        outData->artistSort_zh = zhStr;
        outData->artistSort_ko = koStr;
    }
#else
    outData->artistSort_en = enStr;
    outData->artistSort_zh = zhStr;
    outData->artistSort_ko = koStr;
#endif  // DEBUG

    // GenrePID
    outData->genreID = inData.GenrePID;
    // Genre
    outData->genre = reinterpret_cast<char *>(inData.Genre);
    // genre sort
    enStr.clear();
    zhStr.clear();
    koStr.clear();
    convertEncodingFormat(outData->genre, enStr, zhStr, koStr);
    outData->genreSort = mCurrentSystemLanguage == CHINESE_LANGUAGE ? zhStr : enStr;
    outData->genreSort_en = enStr;
    outData->genreSort_zh = zhStr;
    outData->genreSort_ko = koStr;
    // ComposerPID
    outData->composerID = inData.ComposerPID;
    // Composer
    outData->composer = reinterpret_cast<char *>(inData.Composer);
    // compose sort
    enStr.clear();
    zhStr.clear();
    koStr.clear();
    convertEncodingFormat(outData->composer, enStr, zhStr, koStr);
    outData->composerSort = mCurrentSystemLanguage == CHINESE_LANGUAGE ? zhStr : enStr;
    outData->composerSort_en = enStr;
    outData->composerSort_zh = zhStr;
    outData->composerSort_ko = koStr;
}

void IpodMediaManager::mediaItemConvert(iPod_Playlist_st inData, IAP2MediaPlaylist *outData) {
    if (outData == nullptr) {
        Iap2Log::e("IpodMediaManager::mediaItemConvert IAP2MediaPlaylist paramter is null!");
        return;
    }

    std::string enStr, zhStr, koStr;
    // PlaylistPID
    outData->playlistPid = inData.PlaylistPID;
    // PlaylistName
    outData->playlistName = reinterpret_cast<char *>(inData.PlaylistName);
    // playlistname sort
    convertEncodingFormat(outData->playlistName, enStr, zhStr, koStr);
    outData->playlistNameSort = mCurrentSystemLanguage == CHINESE_LANGUAGE ? zhStr : enStr;
    outData->playlistNameSort_en = enStr;
    outData->playlistNameSort_zh = zhStr;
    outData->playlistNameSort_ko = koStr;
    // IsAppleMusicRadioStation
    outData->iTunesRadioStation = inData.IsAppleMusicRadioStation == 1 ? true : false;
}

}  // namespace android
