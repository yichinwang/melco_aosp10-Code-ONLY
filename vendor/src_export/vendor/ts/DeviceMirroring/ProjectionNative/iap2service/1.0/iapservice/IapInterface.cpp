/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     IapInterface.cpp
/// @brief
/// @details
/// @version 1.0
/// @author  wangbaoli
/// @date    2019-01-28
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2019-01-28               wangbaoli         Create.
/////////////////////////////////////////////////////////////////

#include <binder/IPCThreadState.h>
#include <binder/Parcel.h>
#include <cutils/properties.h>
#include <sys/socket.h>
#include <arpa/inet.h>

#include <linux/if.h>
#include <linux/fib_rules.h>
#include <linux/in6.h>
#include <linux/in.h>

#include <unistd.h>
#include <stdio.h>
#include <stdlib.h>
#include <utils/Atomic.h>
#include <utils/Log.h>
#include <utils/String16.h>
#include <utils/Trace.h>
#include <utils/threads.h>
#include <cstring>
#include <string>
#include <vector>
#include <iostream>
#include <exception>
extern "C" {
#include <iproute.h>
}

#include "IapInterface.h"

#include "../../common/TypeConvert.h"
#include "./IpodAudioControl/IpodAudioControl.h"
#include "./IpodMedia/IpodMediaManager.h"
#include "IapDeviceManager.h"
#include "MfiChipManager.h"

using namespace android;

#define ERROR_STATUS 1
#define ERROR_FAIL_EXIST -17

#define NET_CARD_UP 1
#define NET_CARD_DOWN 0

namespace vendor {
namespace ts {
namespace iapinterface {
namespace iap2service {
namespace V1_0 {
namespace implementation {

static int iproute_del(char* port) {
    int ret = -1;

    Iap2Log::d("iproute_del Methods enter port = %s", port);

    struct netlink_manager netl = {};

    netl.fd = -1;

    ret = bind_netlink_total(&netl, 0);
    if (ret < 0) {
        Iap2Log::d("iproute_del open_rtnl failed %d, %d", ret, errno);
        return -1;
    }

    init_map(&netl);

    struct {
        struct nlmsghdr nlms;
        struct rtmsg rtm;
        char buf[1024];
    } req = {};
    req.nlms.nlmsg_len = NLMSG_LENGTH(sizeof(struct rtmsg));
    req.nlms.nlmsg_flags = NLM_F_REQUEST;
    req.nlms.nlmsg_type = RTM_DELROUTE;
    req.rtm.rtm_family = AF_INET6;
    req.rtm.rtm_table = RT_TABLE_MAIN;
    req.rtm.rtm_scope = RT_SCOPE_NOWHERE;

    do {
        int idx;
        if ((idx = from_name_get_index(port)) == 0) {
            Iap2Log::d("iproute_del from_name_get_index failed %d", errno);
            ret = -1;
        }
        Iap2Log::d("iproute_del idx:%d", idx);

        add_attribute_u32(&req.nlms, sizeof(req), RTA_OIF, idx);
        ret = talk_to_rtnetlink(&netl, &req.nlms, NULL, 0);
        if (ret < 0) {
            Iap2Log::d("iproute_del talk_to_rtnetlink RTA_OIF failed ret = %d, %d",
                ret, errno);
        } else {
            Iap2Log::d("iproute_del talk_to_rtnetlink RTA_OIF success");
        }
    } while (false);

    close_netlink(&netl);
    return ret;
}

static int iproute_add(char* port) {
    int ret = -1;

    Iap2Log::d("iproute_add Methods enter port = %s", port);

    struct netlink_manager netl = {};

    netl.fd = -1;

    ret = bind_netlink_total(&netl, 0);
    if (ret < 0) {
        Iap2Log::d("iproute_add bind_netlink_total failed ret = %d, %d",
            ret, errno);
        return -1;
    }

    init_map(&netl);

    struct {
        struct nlmsghdr nlms;
        struct rtmsg rtm;
        char buf[1024];
    } req = {};
    req.nlms.nlmsg_len = NLMSG_LENGTH(sizeof(struct rtmsg));
    req.nlms.nlmsg_flags = NLM_F_REQUEST | NLM_F_CREATE | NLM_F_EXCL;
    req.nlms.nlmsg_type = RTM_NEWROUTE;
    req.rtm.rtm_family = AF_INET6;
    req.rtm.rtm_table = RT_TABLE_MAIN;
    req.rtm.rtm_scope = RT_SCOPE_UNIVERSE;
    req.rtm.rtm_protocol = RTPROT_BOOT;
    req.rtm.rtm_type = RTN_UNICAST;
    req.rtm.rtm_dst_len = 0;
    req.rtm.rtm_src_len = 0;

    do {
        int index;
        if ((index = from_name_get_index(port)) == 0) {
            Iap2Log::d("iproute_add from_name_get_index failed %d", errno);
            ret = -1;
            break;
        }

        Iap2Log::d("iproute_add idx:%d", index);

        add_attribute_u32(&req.nlms, sizeof(req), RTA_OIF, index);

        ret = talk_to_rtnetlink(&netl, &req.nlms, NULL, 0);
        if (ret < 0) {
            int errCode = errno;
            Iap2Log::d("iproute_add talk_to_rtnetlink RTA_OIF failed ret = %d, %d", ret, errCode);
            if (errCode == 17) {
                ret = ERROR_FAIL_EXIST;
            }
            break;
        } else {
            Iap2Log::d("iproute_add talk_to_rtnetlink RTA_OIF success");
        }

        memset(&req, 0, sizeof(req));
        req.nlms.nlmsg_type = RTM_NEWRULE;
        req.nlms.nlmsg_len = NLMSG_LENGTH(sizeof(struct rtmsg));
        req.nlms.nlmsg_flags = NLM_F_REQUEST | NLM_F_CREATE | NLM_F_EXCL;
        req.rtm.rtm_family = AF_INET6;
        req.rtm.rtm_protocol = RTPROT_BOOT;
        req.rtm.rtm_table = RT_TABLE_MAIN;
        req.rtm.rtm_scope = RT_SCOPE_UNIVERSE;
        req.rtm.rtm_type = RTN_UNICAST;

        add_attribute_Specific(&req.nlms, sizeof(req), FRA_OIFNAME, port, 5);

        ret = talk_to_rtnetlink(&netl, &req.nlms, NULL, 0);
        if (ret < 0) {
            Iap2Log::d("iproute_add talk_to_rtnetlink FRA_OIFNAME failed ret = %d, %d", ret, errno);
        } else {
            Iap2Log::d("iproute_add talk_to_rtnetlink FRA_OIFNAME success");
        }
    } while (false);

    close_netlink(&netl);

    return ret;
}



// Methods from IIapInterface follow.
Return<uint32_t> IapInterface::Iap_CreateDevice(const IAPConfig_H& deviceCfg,
                                                const sp<IIapInterfaceCallback>& callback) {
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    int nRet = pDeviceManager->IAP2_createDevice(deviceCfg, callback);
    return nRet;
}

Return<uint32_t> IapInterface::Iap_Destroy(int32_t Devicehandle) {
    Iap2Log::i("IapInterface::Iap_Destroy Devicehandle = %d\n", Devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    return pDeviceManager->IAP2_DeviceDestroy(Devicehandle);
}

Return<bool> IapInterface::Iap_isCreateDevice(const hidl_vec<uint8_t>& devnode, uint8_t connectMode,
                                              uint8_t portID) {
    Iap2Log::i("IAPInterface::Iap_isCreateDevice called! mode = %d,transport = %d\n", connectMode,
               portID);
    int len = devnode.size();
    char* ptr = new char[len + 1];
    if (ptr == nullptr) {
        Iap2Log::e("IAPInterface::Iap_isCreateDevice new buffer err!!!");
        return false;
    }
    memset(ptr, 0, len + 1);
    TypeConvert::vecInt8ToChar(devnode, ptr, len);
    Iap2Log::d("IAPInterface::Iap_isCreateDevice devnode = %s\n", ptr);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    bool bret = pDeviceManager->IAP2_isCreateDevice(ptr, connectMode, portID);
    delete[] ptr;
    return bret;
}

Return<uint32_t> IapInterface::Iap_RegisterCallback(const sp<IIapInterfaceCallback>& callback) {
    Iap2Log::d("IAPInterface::Iap_RegisterCallback unsupport!");
    return 0;
}

Return<uint8_t> IapInterface::Iap_GetiAPVersion(int32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_GetiAPVersion called, handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetiAPVersion not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_GetiAPVersion(handle);
}

Return<uint32_t> IapInterface::Iap_Init(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_Init called, handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Init not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_Init(handle);
}

Return<uint32_t> IapInterface::Iap_Init_Auth(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_Init_Auth called, handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Init_Auth not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_Init_Auth(handle);
}

Return<uint32_t> IapInterface::Iap_Init_Play(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_Init_Play called, handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Init_Play not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_Init_Play(handle);
}

Return<uint32_t> IapInterface::Iap_DeInit(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_DeInit called, handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();

    if (pDeviceManager == nullptr) {
        Iap2Log::e("IAPInterface::Iap_DeInit IAPDeviceManager is NULL!");
        return ERROR_STATUS;
    }

    return pDeviceManager->IAP2_DeviceDestroy(devicehandle);
}

static uint8_t g_DeviceNameBuffer[TMP_CACHE_SIZE] = {0};

Return<void> IapInterface::Iap_GetDeviceName(uint32_t devicehandle, Iap_GetDeviceName_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_GetDeviceName called, handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetDeviceName not find device handle!=%d\n", devicehandle);
        hidl_string data;
        _hidl_cb(ERROR_STATUS, data);
        return Void();
    }
    memset(g_DeviceNameBuffer, 0, sizeof(g_DeviceNameBuffer));
    unsigned char* pname = nullptr;
    int ret = iPod_GetiPodName(handle, reinterpret_cast<unsigned char**>(&pname));
    if (pname != nullptr) {
        int len = strlen(reinterpret_cast<char*>(pname));
        strncpy(reinterpret_cast<char*>(g_DeviceNameBuffer), reinterpret_cast<char*>(pname), len);
    }
    hidl_string vecbuf = reinterpret_cast<char*>(g_DeviceNameBuffer);
    Iap2Log::i("IAPInterface::Iap_GetDeviceName device name = %s\n", g_DeviceNameBuffer);
    _hidl_cb(ret, vecbuf);
    return Void();
}

Return<uint32_t> IapInterface::Iap_PlayControl(uint32_t devicehandle, IAP_KEY_TYPE_H KeyValue) {
    Iap2Log::i("IAPInterface::Iap_PlayControl called, handle = %d, key = %d\n", devicehandle,
               KeyValue);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_PlayControl not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_PlayControl(handle, (IPOD_KEY_TYPE)KeyValue);
}

Return<uint32_t> IapInterface::Iap_PlaySong(uint32_t devicehandle, uint32_t trackIndex) {
    Iap2Log::i("IAPInterface::Iap_PlaySong called, handle = %d, index = %d\n", devicehandle,
               trackIndex);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_PlaySong not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_PlaySong(handle, trackIndex);
}

Return<uint32_t> IapInterface::Iap_PlaySongList(uint32_t devicehandle, uint32_t trackIndex,
                                                const hidl_vec<uint64_t>& trackList) {
    Iap2Log::i("IAPInterface::Iap_PlaySongList called, handle = %d, index = %d, count= %lu\n",
               devicehandle, trackIndex, trackList.size());
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_PlaySongList not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    int size = trackList.size();
    uint64* itemIDs = new uint64[size];

    for (int i = 0; i < size; i++) {
        itemIDs[i] = trackList[i];
        // Iap2Log::i("Iap_PlaySongList pid = %llu\n", itemIDs[i]);
    }

    int ret = iPod_PlaySongbyPID(handle, trackIndex, 0, itemIDs, size);

    if (ret != IPOD_RET_OK) {
        Iap2Log::e("iPod_PlaySongbyPID failed! err = %d\n", ret);
    }

    delete[] itemIDs;
    return (IAP_ReturnType)ret;
}

Return<uint32_t> IapInterface::Iap_PlayCurrentAllSongs(uint32_t devicehandle, bool bChangeMode) {
    Iap2Log::i("IAPInterface::Iap_PlayCurrentAllSongs called, handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_PlayCurrentAllSongs not find device handle!=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    IpodMediaManager* pMediaManager = IpodMediaManager::getInstance();
    int n = pMediaManager->playCurrentAllSongs(handle, bChangeMode);
    return n >= 0 ? 0 : 1;
}

Return<uint32_t> IapInterface::Iap_ShufflePlayCurrentAllSongs(uint32_t devicehandle,
                                                              bool bChangeMode) {
    Iap2Log::i("IAPInterface::Iap_ShufflePlayCurrentAllSongs called, handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_ShufflePlayCurrentAllSongs not find device handle!=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    IpodMediaManager* pMediaManager = IpodMediaManager::getInstance();
    int n = pMediaManager->shufflePlayCurrentAllSongs(handle, bChangeMode);
    return n >= 0 ? 0 : 1;
}

static IPODMusicList_H gIpodMediaListCache;

Return<void> IapInterface::Iap_GetSubContentsAllMediaItems(
    uint32_t devicehandle, uint32_t startIndex, uint32_t conunt,
    Iap_GetSubContentsAllMediaItems_cb _hidl_cb) {
    Iap2Log::i(
        "IAPInterface::Iap_GetSubContentsAllMediaItems called, handle = %d, index = %d, count = "
        "%d\n",
        devicehandle, startIndex, conunt);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetSubContentsAllMediaItems not find device handle!=%d\n",
                   devicehandle);
        IPODMusicList_H data;
        TypeConvert::InitIpodMusicList(data);
        _hidl_cb(ERROR_STATUS, data);
        return Void();
    }
    IPODMusicList musiclist;
    IpodMediaManager* pMediaManager = IpodMediaManager::getInstance();
    if (conunt > MAX_GET_MEDIA_COUNT) {
        conunt = MAX_GET_MEDIA_COUNT;
        Iap2Log::d(
            "IAPInterface::Iap_GetSubContentsAllMediaItems count exceeding the maximum limit, "
            "count = %d\n",
            conunt);
    }
    int n = pMediaManager->getSubContentsAllMediaItems(handle, startIndex, conunt, &musiclist);
    TypeConvert::IpodMusicListToHidlStru(musiclist, gIpodMediaListCache);
    musiclist.elements.clear();
    uint32_t res = n >= 0 ? IAP_RET_OK : IAP_RET_FAILED;
    _hidl_cb(res, gIpodMediaListCache);
    return Void();
}

Return<uint32_t> IapInterface::Iap_GetSampleRate(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_GetSampleRate called, handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_PlaySong not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return static_cast<uint32_t>(iPod_GetSampleRate(handle));
}

Return<uint32_t> IapInterface::Iap_SetSampleRate(uint32_t devicehandle, uint32_t SampleRate) {
    Iap2Log::i("IAPInterface::Iap_GetSampleRate called, handle = %d, samplerate = %d\n",
               devicehandle, SampleRate);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_SetSampleRate not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    // return (IAP_ReturnType)iPod_SetSampleRate(handle, (uint16_t)SampleRate);
    return IAP_RET_OK;
}

Return<void> IapInterface::Iap_SetPlayPosition(uint32_t devicehandle, uint32_t PlayTime) {
    Iap2Log::i("IAPInterface::Iap_SetPlayPosition called, handle = %d, PlayTime = %d\n",
               devicehandle, PlayTime);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_SetPlayPosition not find device handle!=%d\n", devicehandle);
        return Void();
    }
    iPod_SetPlayPosition(handle, PlayTime);
    return Void();
}

Return<uint32_t> IapInterface::Iap_GetPlayPosition(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_GetPlayPosition called, handle = %d,\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetPlayPosition not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_GetPlayPosition(handle);
}

Return<uint32_t> IapInterface::Iap_GetSongDuration(uint32_t devicehandle) {
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetSongDuration not find device handle!=%d\n", devicehandle);
        return 0;
    }

    unsigned int duration = iPod_GetSongDuration(handle);
    Iap2Log::i("IAPInterface::Iap_GetSongDuration called, handle = %d, duration = %u\n",
               devicehandle, duration);
    return duration;
}

Return<uint32_t> IapInterface::Iap_GetChapterIndex(uint32_t devicehandle) {
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetChapterIndex not find device handle!=%d\n", devicehandle);
        return 0;
    }

    uint32_t index = iPod_GetChapterIndex(handle);
    Iap2Log::i("IAPInterface::Iap_GetChapterIndex called, handle = %d, index = %u\n", devicehandle,
               index);
    return index;
}

Return<uint32_t> IapInterface::Iap_GetChapterCount(uint32_t devicehandle) {
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetChapterCount not find device handle!=%d\n", devicehandle);
        return 0;
    }

    uint32_t count = iPod_GetChapterCount(handle);
    Iap2Log::i("IAPInterface::Iap_GetChapterCount called, handle = %d, count = %u\n", devicehandle,
               count);
    return count;
}

Return<void> IapInterface::Iap_GetPBText(uint32_t devicehandle, uint32_t index,
                                         Iap_GetPBText_cb _hidl_cb) {
    hidl_vec<uint8_t> data;
    _hidl_cb(ERROR_STATUS, data);
    return Void();
}

Return<uint32_t> IapInterface::Iap_GetNowPlayingTrackIndex(uint32_t devicehandle) {
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetNowPlayingTrackIndex not find device handle!=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    uint32_t index = iPod_GetNowPlayingTrackIndex(handle);
    Iap2Log::d("IAPInterface::Iap_GetNowPlayingTrackIndex index = %d\n", index);
    return index;
}

Return<uint32_t> IapInterface::Iap_GetNumPlayingTracks(uint32_t devicehandle) {
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetNumPlayingTracks not find device handle!=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    uint32_t counts = iPod_GetNumPlayingTracks(handle);
    Iap2Log::d("IAPInterface::Iap_GetNumPlayingTracks counts = %d\n", counts);
    return counts;
}

Return<void> IapInterface::Iap_GetTrackInfo(uint32_t devicehandle, uint32_t TrackIndex,
                                            Iap_GetTrackInfo_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_GetTrackInfo called,handle=%d, index = %d\n", devicehandle,
               TrackIndex);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetTrackInfo not find device handle!=%d\n", devicehandle);
        IAP_TAG_ST_H data;
        TypeConvert::InitIapTagSt(data);
        _hidl_cb(ERROR_STATUS, data);
        return Void();
    }
    IPOD_TAG_ST TrackInfo;
    int ret = iPod_GetTrackInfo(handle, TrackIndex, &TrackInfo);
    IAP_TAG_ST tmpStru;
    memcpy(&tmpStru, &TrackInfo, sizeof(IAP_TAG_ST));
    IAP_TAG_ST_H resultStru;
    TypeConvert::IapTagStruToHidlStru(tmpStru, &resultStru);
    _hidl_cb(ret, resultStru);
    return Void();
}

Return<void> IapInterface::Iap_GetCurrentTrackPid(uint32_t devicehandle,
                                                  Iap_GetCurrentTrackPid_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_GetCurrentTrackPid called,handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    DeviceConfig* config = pDeviceManager->IAP2_getDeviceConfig(devicehandle);

    if (config == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetCurrentTrackPid not find device config!=%d\n",
                   devicehandle);
        hidl_string data1;
        hidl_string data2;
        _hidl_cb(ERROR_STATUS, 0, 0, data1, data2);
        return Void();
    }

    uint64 curPid = iPod_GetNowPlayingPID(config->mHandler);
    Iap2Log::d("IapInterface::Iap_GetCurrentTrackPid iPod_GetNowPlayingPID pid = %lu\n", curPid);
    int32_t mediaType = 0;
    IpodMediaManager* pMediaManager = IpodMediaManager::getInstance();
    pMediaManager->getMediaTypeByTrackPid(config->mHandler, config->mDeviceSerialNum, curPid,
                                          &mediaType);
    uint8_t appName[TMP_CACHE_SIZE] = {0};
    uint8_t appBundleID[TMP_CACHE_SIZE] = {0};
    unsigned char* pAppName = reinterpret_cast<unsigned char*>(iPod_GetAppName(config->mHandler));
    unsigned char* pAppBundleID = reinterpret_cast<unsigned char*>(iPod_GetAppBundleID(config->mHandler));
    if (pAppName != nullptr) {
        int len = strlen(reinterpret_cast<char*>(pAppName));
        len = (len < TMP_CACHE_SIZE ? len : TMP_CACHE_SIZE);
        strncpy(reinterpret_cast<char*>(appName), reinterpret_cast<char*>(pAppName), len);
    }
    if (pAppBundleID != nullptr) {
        int len = strlen(reinterpret_cast<char*>(pAppBundleID));
        len = (len < TMP_CACHE_SIZE ? len : TMP_CACHE_SIZE);
        strncpy(reinterpret_cast<char*>(appBundleID), reinterpret_cast<char*>(pAppBundleID), len);
    }
    Iap2Log::d("IAPInterface::Iap_GetCurrentTrackPid strAppName = %s strAppBundleID = %s\n",
                        reinterpret_cast<char*>(appName),
                        reinterpret_cast<char*>(appBundleID));
    Iap2Log::d("IAPInterface::Iap_GetCurrentTrackPid nowPlayingPid = %llu, mediaType = %d\n",
               curPid, mediaType);
    hidl_string vecAppName = reinterpret_cast<char*>(appName);
    hidl_string vecAppBundleID = reinterpret_cast<char*>(appBundleID);
    uint32_t ret = IAP_RET_OK;
    _hidl_cb(ret, curPid, mediaType, vecAppName, vecAppBundleID);
    return Void();
}

Return<uint32_t> IapInterface::Iap_SetShuffle(uint32_t devicehandle,
                                              IAP_PLAY_MODE_SHUFFLE_H playmode_shuffle) {
    Iap2Log::i("IAPInterface::Iap_SetShuffle called, handle=%d, playmode_shuffle = %d\n",
               devicehandle, playmode_shuffle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_SetShuffle not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_SetShuffle(handle, (IPOD_PLAY_MODE_SHUFFLE)playmode_shuffle);
}

Return<void> IapInterface::Iap_GetShuffle(uint32_t devicehandle, Iap_GetShuffle_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_GetShuffle called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetShuffle not find device handle!=%d\n", devicehandle);
        _hidl_cb(ERROR_STATUS, IAP_PLAY_MODE_SHUFFLE_H::IAP_PLAY_MODE_SHUFFLE_OFF);
        return Void();
    }
    IPOD_PLAY_MODE_SHUFFLE playmode_shuffle;
    uint32_t ret = iPod_GetShuffle(handle, &playmode_shuffle);
    _hidl_cb(ret, (IAP_PLAY_MODE_SHUFFLE_H)playmode_shuffle);
    return Void();
}

Return<uint32_t> IapInterface::Iap_SetRepeat(uint32_t devicehandle,
                                             IAP_PLAY_MODE_REPEAT_H playmode_repeat) {
    Iap2Log::i("IAPInterface::Iap_SetRepeat called, handle=%d, playmode_repeat = %d\n",
               devicehandle, playmode_repeat);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetShuffle not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_SetRepeat(handle, (IPOD_PLAY_MODE_REPEAT)playmode_repeat);
}

Return<void> IapInterface::Iap_GetRepeat(uint32_t devicehandle, Iap_GetRepeat_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_GetRepeat called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetRepeat not find device handle!=%d\n", devicehandle);
        _hidl_cb(ERROR_STATUS, (IAP_PLAY_MODE_REPEAT_H)IAP_PLAY_MODE_REPEAT_OFF);
        return Void();
    }
    IPOD_PLAY_MODE_REPEAT playmode_repeat;
    uint32_t ret = iPod_GetRepeat(handle, &playmode_repeat);
    _hidl_cb(ret, (IAP_PLAY_MODE_REPEAT_H)playmode_repeat);
    return Void();
}

Return<void> IapInterface::Iap_GetArtwork(uint32_t devicehandle, uint32_t TrackIndex,
                                          Iap_GetArtwork_cb _hidl_cb) {
    IAP_ARTWORK_ST_H data;
    _hidl_cb(ERROR_STATUS, data);
    return Void();
}

Return<uint32_t> IapInterface::Iap_GetArtworkSize(uint32_t devicehandle, uint32_t TrackIndex) {
    Iap2Log::i("IAPInterface::Iap_GetArtworkSize called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);
    DeviceConfig* pDeviceConfig = pDeviceManager->IAP2_getDeviceConfig(devicehandle);

    if ((handle == nullptr) || (pDeviceConfig == nullptr)) {
        Iap2Log::e("IAPInterface::Iap_GetArtworkSize not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    bool isForCarPlay = false;
    if ((pDeviceConfig->mIapConfig.transport == IAP_TRANSPORT_TYPE_WIFI)
        || ((pDeviceConfig->mIapConfig.transport == IAP_TRANSPORT_TYPE_USB)
        && (pDeviceConfig->mIapConfig.connectMode == IPOD_CONNECT_USB_HOST))) {
        isForCarPlay = true;
    }

    if (isForCarPlay) {
        Iap2Log::d("IapInterface::Iap_GetArtworkSize for CarPlay");
        int size = iPod_GetArtworkSize(handle, TrackIndex);
        // check size and update artwork info
        IpodMediaManager* pMediaManager = IpodMediaManager::getInstance();
        if (size == 0) {
            pMediaManager->removeCarPlayArtworkFile();
        } else {
            IPOD_ARTWORK_ST artworkInfo;
            artworkInfo.DataSize = size;
            artworkInfo.pData = reinterpret_cast<uint8_t*>(malloc(size));
            if (artworkInfo.pData == NULL) {
                Iap2Log::e("IAPInterface::Iap_GetArtworkSize malloc buffer is NULL!");
                return size;
            }
            memset(artworkInfo.pData, 0, size);
            int ret = iPod_GetArtwork(handle, 0, &artworkInfo);

            if (ret != IPOD_RET_OK) {
                Iap2Log::e("IAPInterface::Iap_GetArtworkSize iPod_GetArtwork failed!");
                free(artworkInfo.pData);
                return size;
            }
            // update and save file
            char path[BUFFER_SIZE_128] = {0};
            bool bRet = pMediaManager->saveCarPlayArtworkToFile(artworkInfo.pData, artworkInfo.DataSize, path);

            if (!bRet) {
                Iap2Log::e("IAPInterface::Iap_GetArtworkSize saveArtworkToFile failed!");
            }
            free(artworkInfo.pData);
            artworkInfo.pData = nullptr;
        }
        return size;
    }

    Iap2Log::d("IapInterface::Iap_GetArtworkSize not for CarPlay");
    int size = iPod_GetArtworkSize(handle, TrackIndex);
    // check size and update artwork info
    IpodMediaManager* pMediaManager = IpodMediaManager::getInstance();
    if (size == 0) {
        pMediaManager->removeArtworkFile();
    } else {
        IPOD_ARTWORK_ST artworkInfo;
        artworkInfo.DataSize = size;
        artworkInfo.pData = reinterpret_cast<uint8_t*>(malloc(size));
        if (artworkInfo.pData == NULL) {
            Iap2Log::e("IAPInterface::Iap_GetArtworkSize malloc buffer is NULL!");
            return size;
        }
        memset(artworkInfo.pData, 0, size);
        int ret = iPod_GetArtwork(handle, 0, &artworkInfo);

        if (ret != IPOD_RET_OK) {
            Iap2Log::e("IAPInterface::Iap_GetArtworkSize iPod_GetArtwork failed!");
            free(artworkInfo.pData);
            return size;
        }
        // update and save file
        char path[BUFFER_SIZE_128] = {0};
        bool bRet = pMediaManager->saveArtworkToFile(artworkInfo.pData, artworkInfo.DataSize, path);

        if (!bRet) {
            Iap2Log::e("IAPInterface::Iap_GetArtworkSize saveArtworkToFile failed!");
        }
        free(artworkInfo.pData);
        artworkInfo.pData = nullptr;
    }
    return size;
}

Return<void> IapInterface::Iap_ResetMediaList(uint32_t devicehandle,
                                              Iap_ResetMediaList_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_ResetMediaList called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_ResetMediaList not find device handle!=%d\n", devicehandle);
        _hidl_cb(ERROR_STATUS, 0);
        return Void();
    }
    uint32 num = 0;
    IpodMediaManager* pMediaManager = IpodMediaManager::getInstance();
    int n = pMediaManager->resetMediaList(handle, &num);
    n = n == 0 ? IAP_RET_OK : IAP_RET_FAILED;
    _hidl_cb(n, num);
    return Void();
}

Return<void> IapInterface::Iap_SelectMediaList(uint32_t devicehandle, int32_t index, int32_t level,
                                               Iap_SelectMediaList_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_SelectMediaList called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    DeviceConfig* config = pDeviceManager->IAP2_getDeviceConfig(devicehandle);

    if (config == nullptr) {
        Iap2Log::e("IAPInterface::Iap_SelectMediaList not find device config!=%d\n", devicehandle);
        _hidl_cb(ERROR_STATUS, 0);
        return Void();
    }
    uint32_t num = 0;
    IpodMediaManager* pMediaManager = IpodMediaManager::getInstance();
    int n = pMediaManager->selectMeidaList(config->mHandler, config->mDeviceSerialNum, index, level,
                                           &num);
    n = n >= 0 ? IAP_RET_OK : IAP_RET_FAILED;
    _hidl_cb(n, num);
    return Void();
}

Return<void> IapInterface::Iap_GetMediaList(uint32_t devicehandle, uint32_t startIndex,
                                            uint32_t conunt, Iap_GetMediaList_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_GetMediaList called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetMediaList not find device handle!=%d\n", devicehandle);
        IPODMusicList_H data;
        TypeConvert::InitIpodMusicList(data);
        _hidl_cb(ERROR_STATUS, data);
        return Void();
    }
    IPODMusicList musiclist;
    IpodMediaManager* pMediaManager = IpodMediaManager::getInstance();
    if (conunt > MAX_GET_MEDIA_COUNT) {
        conunt = MAX_GET_MEDIA_COUNT;
        Iap2Log::d("IAPInterface::Iap_GetMediaList count exceeding the maximum limit, count = %d\n",
                   conunt);
    }
    int n = pMediaManager->getMediaListRecord(handle, startIndex, conunt, &musiclist);
    n = n >= 0 ? IAP_RET_OK : IAP_RET_FAILED;
    TypeConvert::IpodMusicListToHidlStru(musiclist, gIpodMediaListCache);
    musiclist.elements.clear();
    _hidl_cb((uint32_t)n, gIpodMediaListCache);
    return Void();
}

Return<void> IapInterface::Iap_GetNowPlayingList(uint32_t devicehandle, uint32_t startIndex,
                                                 uint32_t conunt, Iap_GetMediaList_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_GetNowPlayingList called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    DeviceConfig* config = pDeviceManager->IAP2_getDeviceConfig(devicehandle);

    if (config == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetMediaList not find device handle!=%d\n", devicehandle);
        IPODMusicList_H data;
        TypeConvert::InitIpodMusicList(data);
        _hidl_cb(ERROR_STATUS, data);
        return Void();
    }
    IPODMusicList musiclist;
    int n = 0;
    if (pDeviceManager->isExistNowPlayingList(devicehandle)) {
        Iap2Log::i("IAPInterface::Iap_GetNowPlayingList called, getNowPlayingListByDeviceId\n");
        n = pDeviceManager->getNowPlayingListByDeviceId(devicehandle, startIndex, conunt, &musiclist);
    } else {
        Iap2Log::i("IAPInterface::Iap_GetNowPlayingList called, getNowPlayingList\n");
        IpodMediaManager* pMediaManager = IpodMediaManager::getInstance();
        n = pMediaManager->getNowPlayingList(config->mHandler, config->mDeviceSerialNum, startIndex,
                                                 conunt, &musiclist);
    }
    n = n >= 0 ? IAP_RET_OK : IAP_RET_FAILED;
    TypeConvert::IpodMusicListToHidlStru(musiclist, gIpodMediaListCache);
    musiclist.elements.clear();
    _hidl_cb((uint32_t)n, gIpodMediaListCache);
    return Void();
}

Return<void> IapInterface::Iap_StartUSBDeviceModeAudio(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_StartUSBDeviceModeAudio called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StartUSBDeviceModeAudio not find device handle!=%d\n",
                   devicehandle);
        return Void();
    }

    iPod_StartUSBDeviceModeAudio(handle);
    return Void();
}

Return<void> IapInterface::Iap_StopUSBDeviceModeAudio(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_StopUSBDeviceModeAudio called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StopUSBDeviceModeAudio not find device handle!=%d\n",
                   devicehandle);
        return Void();
    }

    iPod_StopUSBDeviceModeAudio(handle);
    return Void();
}

Return<void> IapInterface::Iap_StartMediaLibraryAccess(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_StartMediaLibraryAccess called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StartMediaLibraryAccess not find device handle!=%d\n",
                   devicehandle);
        return Void();
    }

    iPod_StartMediaLibraryAccess(handle);
    return Void();
}

Return<void> IapInterface::Iap_StopMediaLibraryAccess(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_StopMediaLibraryAccess called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StopMediaLibraryAccess not find device handle!=%d\n",
                   devicehandle);
        return Void();
    }

    iPod_StopMediaLibraryAccess(handle);
    return Void();
}

Return<void> IapInterface::Iap_BTComponentInfo(uint32_t devicehandle, uint32_t enabled) {
    Iap2Log::i("IAPInterface::Iap_BTComponentInfo called, handle=%d, enabled = %d\n", devicehandle,
               enabled);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_BTComponentInfo not find device handle!=%d\n", devicehandle);
        return Void();
    }

    iPod_BTComponentInfo(handle, enabled);
    return Void();
}

Return<void> IapInterface::Iap_StartBTConnectionUpdates(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_StartBTConnectionUpdates called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StartBTConnectionUpdates not find device handle!=%d\n",
                   devicehandle);
        return Void();
    }

    iPod_StartBTConnectionUpdates(handle);
    return Void();
}

Return<void> IapInterface::Iap_StopBTConnectionUpdates(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_StopBTConnectionUpdates called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StopBTConnectionUpdates not find device handle!=%d\n",
                   devicehandle);
        return Void();
    }

    iPod_StopBTConnectionUpdates(handle);
    return Void();
}

Return<uint32_t> IapInterface::Iap_SetAccessoryInfo(uint32_t devicehandle,
                                                    const hidl_vec<uint8_t>& accessoryName,
                                                    const hidl_vec<uint8_t>& accessoryModel,
                                                    const hidl_vec<uint8_t>& accessoryManufacturer,
                                                    const hidl_vec<uint8_t>& accessorySerialNumber,
                                                    const IAP_VERSION_INFO_H& fw_ver,
                                                    const IAP_VERSION_INFO_H& hw_ver) {
    Iap2Log::i("IAPInterface::Iap_SetAccessoryInfo unsupport!");

    return ERROR_STATUS;
}

Return<uint32_t> IapInterface::Iap_SetAccessoryBTMACAddress(uint32_t devicehandle,
                                                            const hidl_vec<uint8_t>& btAddr,
                                                            uint32_t AddressSize) {
    Iap2Log::i("IAPInterface::Iap_SetAccessoryBTMACAddress called, handle=%d,addrsize = %d\n",
               devicehandle, AddressSize);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_SetAccessoryBTMACAddress not find device handle!=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }
    int len = btAddr.size();
    unsigned char* ptr = new unsigned char[len + 1];
    if (ptr == nullptr) {
        Iap2Log::e("IAPInterface::Iap_SetAccessoryBTMACAddress new buffer failed!!!\n");
        return ERROR_STATUS;
    }
    memset(ptr, 0, len + 1);
    TypeConvert::vecInt8ToChar(btAddr, reinterpret_cast<char*>(ptr), len);
    int result = iPod_SetAccessoryBTMACAddress(handle, ptr, len);
    delete[] ptr;
    return result;
}

Return<uint8_t> IapInterface::Iap_GetA2DPConnectionStatus(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_GetA2DPConnectionStatus called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetA2DPConnectionStatus not find device handle!=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    return iPod_GetA2DPConnectionStatus(handle);
}

Return<uint8_t> IapInterface::Iap_GetHFPConnectionStatus(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_GetHFPConnectionStatus called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetHFPConnectionStatus not find device handle!=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    return iPod_GetHFPConnectionStatus(handle);
}

Return<uint32_t> IapInterface::Iap_GetBTProfile(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_GetBTProfile called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetHFPConnectionStatus not find device handle!=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    return iPod_GetBTProfile(handle);
}

Return<uint32_t> IapInterface::Iap_GetPlayStatus(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_GetPlayStatus called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetPlayStatus not find device handle!=%d\n", devicehandle);
        return IAP_PLAY_STATE::IAP_PLAY_STATUS_UNKNOWN;
    }

    int32_t status = (int32_t)iPod_GetPlayStatus(handle);
    return status;
}

Return<void> IapInterface::Iap_GetCertificationData(Iap_GetCertificationData_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_GetCertificationData called!\n");
    uint8_t certData[1024] = {0};
    uint16_t certDataLen = 0;

    MfiChipManager* pMfiChipManager = MfiChipManager::getInstance();

    int result = pMfiChipManager->Iap_GetCertificationData(certData, &certDataLen);

    hidl_vec<uint8_t> outData;
    TypeConvert::charToVecInt8(reinterpret_cast<char*>(certData), static_cast<int>(certDataLen),
                               outData);
    _hidl_cb(result, outData, certDataLen);
    return Void();
}

Return<void> IapInterface::Iap_GetSigData(uint32_t devicehandle, const hidl_vec<uint8_t>& inSigData,
                                          Iap_GetSigData_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_GetSigData called!\n");
    int len = inSigData.size();
    uint8_t* buffer = new uint8_t[len + 1];
    if (buffer == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetSigData new buffer failed!!!");
        hidl_vec<uint8_t> data;
        _hidl_cb(ERROR_STATUS, data, 0);
        return Void();
    }
    memset(buffer, 0, len + 1);
    TypeConvert::vecInt8ToChar(inSigData, buffer, len);
    uint8_t outBuffer[TMP_CACHE_SIZE] = {0};
    uint16_t outSize = 0;

    MfiChipManager* pMfiChipManager = MfiChipManager::getInstance();

    int ret = pMfiChipManager->Iap_GetSigData(len, buffer, outBuffer, &outSize);

    hidl_vec<uint8_t> outSigData;
    outSigData.resize(outSize);
    TypeConvert::charToVecInt8(reinterpret_cast<char*>(outBuffer), outSize, outSigData);
    delete[] buffer;
    _hidl_cb(ret, outSigData, outSize);
    return Void();
}

Return<uint32_t> IapInterface::Iap_SetLocationInfo(uint32_t devicehandle,
                                                   const hidl_vec<uint8_t>& sentence,
                                                   int32_t sentenceLen) {
    Iap2Log::i("IAPInterface::Iap_SetLocationInfo called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_SetLocationInfo not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }
    uint8_t* buffer = new uint8_t[sentenceLen + 1];
    if (buffer == nullptr) {
        Iap2Log::e("IapInterface::Iap_SetLocationInfo new buffer failed!!!");
        return 0;
    }
    memset(buffer, 0, sentenceLen + 1);
    TypeConvert::vecInt8ToChar(sentence, buffer, sentenceLen);
    int ret = iPod_SetLocationInfo(handle, buffer, sentenceLen);
    delete[] buffer;
    return ret;
}

Return<uint32_t> IapInterface::Iap_StartInfoUpdate(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_StartInfoUpdate called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StartInfoUpdate not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }
    pDeviceManager->startInfoUpdate(devicehandle);
    return 0;
}

Return<uint32_t> IapInterface::Iap_StartTelephony(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_StartTelephony called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StartTelephony not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_StartCallStateUpdates(handle);
}

Return<uint32_t> IapInterface::Iap_StopTelephony(uint32_t devicehandle) {
    Iap2Log::i("IAPInterface::Iap_StopTelephony called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StopTelephony not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return (IAP_ReturnType)iPod_StopCallStateUpdates(handle);
}

Return<void> IapInterface::Iap_Tele_GetRemoteID(uint32_t devicehandle,
                                                Iap_Tele_GetRemoteID_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_Tele_GetRemoteID called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);
/*
    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Tele_GetRemoteID not find device handle!=%d\n", devicehandle);
        hidl_vec<uint8_t> data;
        _hidl_cb(ERROR_STATUS, data, 0);
        return Void();
    }
    uint8_t remoteID[TMP_CACHE_SIZE] = {0};
    uint16_t remoteIDLen = 0;
    int ret = iPod_Call_GetRemoteID(handle, remoteID, &remoteIDLen);
    hidl_vec<uint8_t> vecbuffer;
    TypeConvert::charToVecInt8(reinterpret_cast<char*>(remoteID), remoteIDLen, vecbuffer);
    _hidl_cb(ret, vecbuffer, remoteIDLen);*/
    return Void();
}

Return<void> IapInterface::Iap_Tele_GetDisplayName(uint32_t devicehandle,
                                                   Iap_Tele_GetDisplayName_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_Tele_GetDisplayName called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);
/*
    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Tele_GetDisplayName not find device handle!=%d\n",
                   devicehandle);
        hidl_vec<uint8_t> data;
        _hidl_cb(ERROR_STATUS, data, 0);
        return Void();
    }
    uint8_t displayName[TMP_CACHE_SIZE] = {0};
    uint16_t displayNameLen = 0;
    int ret = iPod_Call_GetDisplayName(handle, displayName, &displayNameLen);
    hidl_vec<uint8_t> vecbuffer;
    TypeConvert::charToVecInt8(reinterpret_cast<char*>(displayName), displayNameLen, vecbuffer);
    _hidl_cb(ret, vecbuffer, displayNameLen);*/
    return Void();
}

Return<void> IapInterface::Iap_Tele_GetCallUUID(uint32_t devicehandle,
                                                Iap_Tele_GetCallUUID_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_Tele_GetCallUUID called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);
/*
    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Tele_GetCallUUID not find device handle!=%d\n", devicehandle);
        hidl_vec<uint8_t> data;
        _hidl_cb(ERROR_STATUS, data, 0);
        return Void();
    }
    uint8_t UUID[TMP_CACHE_SIZE] = {0};
    uint16_t UUIDLen = 0;
    int ret = iPod_Call_GetCallUUID(handle, UUID, &UUIDLen);
    hidl_vec<uint8_t> vecbuffer;
    TypeConvert::charToVecInt8(reinterpret_cast<char*>(UUID), UUIDLen, vecbuffer);
    _hidl_cb(ret, vecbuffer, UUIDLen);*/
    return Void();
}

Return<void> IapInterface::Iap_Tele_GetLabel(uint32_t devicehandle, Iap_Tele_GetLabel_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_Tele_GetLabel called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);
/*
    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Tele_GetLabel not find device handle!=%d\n", devicehandle);
        hidl_vec<uint8_t> data;
        _hidl_cb(ERROR_STATUS, data, 0);
        return Void();
    }
    uint8_t buffer[TMP_CACHE_SIZE] = {0};
    uint16_t outlen = 0;
    int ret = iPod_Call_GetLabel(handle, buffer, &outlen);
    hidl_vec<uint8_t> vecbuffer;
    TypeConvert::charToVecInt8(reinterpret_cast<char*>(buffer), outlen, vecbuffer);
    _hidl_cb(ret, vecbuffer, outlen);*/
    return Void();
}

Return<void> IapInterface::Iap_Tele_GetCarrierName(uint32_t devicehandle,
                                                   Iap_Tele_GetCarrierName_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_Tele_GetCarrierName called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Tele_GetCarrierName not find device handle!=%d\n",
                   devicehandle);
        hidl_vec<uint8_t> data;
        _hidl_cb(ERROR_STATUS, data, 0);
        return Void();
    }
    uint8_t buffer[TMP_CACHE_SIZE] = {0};
    uint16_t outlen = 0;
    int ret = iPod_Tele_GetCarrierName(handle, buffer, &outlen);
    hidl_vec<uint8_t> vecbuffer;
    TypeConvert::charToVecInt8(reinterpret_cast<char*>(buffer), outlen, vecbuffer);
    _hidl_cb(ret, vecbuffer, outlen);
    return Void();
}

Return<uint32_t> IapInterface::Iap_EAP_SendData(uint32_t devicehandle, uint16_t sessionID,
                                                const hidl_vec<uint8_t>& data, uint16_t datalen) {
    Iap2Log::i("IAPInterface::Iap_EAP_SendData called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Tele_GetCarrierName not find device handle!=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }
    uint8_t* buffer = new uint8_t[datalen + 1];
    if (buffer == nullptr) {
        Iap2Log::e("IapInterface::Iap_EAP_SendData new buffer failed!!!");
        return ERROR_STATUS;
    }
    memset(buffer, 0, datalen + 1);
    TypeConvert::vecInt8ToChar(data, buffer, datalen);
    int ret = iPod_EAP_SendData(handle, sessionID, buffer, datalen);
    delete[] buffer;
    return ret;
}

Return<uint32_t> IapInterface::Iap_StartIpodAudio(uint32_t devicehandle, uint32_t cardid) {
    Iap2Log::d("IAPInterface::Iap_StartIpodAudio start! handle = %d, cardID = %d\n", devicehandle,
               cardid);
    bool bRet = IpodAudioControl::getInstance()->startAudioPlay(cardid);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StartIpodAudio not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    iPod_StartUSBDeviceModeAudio(handle);
    return bRet ? 0 : 1;
}

Return<uint32_t> IapInterface::Iap_StopIpodAudio(uint32_t devicehandle) {
    Iap2Log::d("IAPInterface::Iap_StopIpodAudio called! handle = %d\n", devicehandle);
    bool bRet = IpodAudioControl::getInstance()->stopAudioPlay();
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StopIpodAudio not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    iPod_StopUSBDeviceModeAudio(handle);
    return bRet ? 0 : 1;
}

Return<void> IapInterface::Iap_UsbRoleSwitch(uint32_t mode) {
    Iap2Log::d("IAPInterface::Iap_UsbRoleSwitch mode = %d\n", mode);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    pDeviceManager->usbRoleSwitch(USBMODE(mode));
    return Void();
}

Return<void> IapInterface::Iap_execShellCmd(const hidl_vec<uint8_t>& cmd) {
    Iap2Log::d("IAPInterface::Iap_execShellCmd cmd size = %lu\n", cmd.size());
    std::vector<std::string> resvec;
    int size = cmd.size();
    char* buf = new char[size + 1];
    if (buf == nullptr) {
        Iap2Log::e("IAPInterface::Iap_execShellCmd new buffer failed!!!\n");
        return Void();
    }
    memset(buf, 0, size + 1);
    TypeConvert::vecInt8ToChar(cmd, buf, size);
    Iap2Log::d("IAPInterface::Iap_execShellCmd cmd = %s\n", buf);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    pDeviceManager->execShellCmd(buf, &resvec);
    int count = resvec.size();

    for (int i = 0; i < count; i++) {
        Iap2Log::d("IAPInterface::Iap_execShellCmd result = %s\n", resvec[i].c_str());
    }
    delete[] buf;
    return Void();
}

Return<uint32_t> IapInterface::Iap_OobSetAccessoryBtDevClass(uint32_t devicehandle,
                                                             uint32_t devClass) {
    Iap2Log::d("IAPInterface::Iap_OobSetAccessoryBtDevClass devClass = %x\n", devClass);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_OobSetAccessoryBtDevClass not find device handle!=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    return iPod_OOBBTPairing_AccessoryInformation(handle, devClass);
}

Return<int32_t> IapInterface::Iap_OobSetCompletionInfo(uint32_t devicehandle, uint32_t compRes) {
    Iap2Log::d("IAPInterface::Iap_OobSetAccessoryBtDevClass compRes = %d\n", compRes);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_OobSetAccessoryBtDevClass not find device handle!=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    return iPod_OOBBTPairing_CompletionInformation(handle, compRes);
}

Return<void> IapInterface::Iap_OobGetLinkKey(uint32_t devicehandle, Iap_OobGetLinkKey_cb _hidl_cb) {
    Iap2Log::d("IAPInterfacdde::Iap_OobGetLinkKey \n");
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_OobGetLinkKey not find device handle!=%d\n", devicehandle);
        OOBBTPairingInfo_H data;
        TypeConvert::InitOobBtPairingInfo(data);
        _hidl_cb(ERROR_STATUS, data);
        return Void();
    }
    OOBBTPairingInfo_t info;
    int ret = iPod_OOBBTPairing_GetLinkKeyInformation(handle, &info);
    OOBBTPairingInfo_H outInfo;
    Iap2Log::d("IAPInterfacdde::Iap_OobGetLinkKey linkKeyLen = %d,macAddrLen = %d\n",
               info.linkKeyLen, info.macAddrLen);
    TypeConvert::OOBBTPairingInfoConvertStruct(info, &outInfo);
    _hidl_cb(ret, outInfo);
    return Void();
}

Return<void> IapInterface::Iap_upCarPlayNetInf(uint32_t isWifiConnected, uint32_t usbPort) {
    Iap2Log::d("IAPInterfacdde::Iap_upCarPlayNetInf isWifiConnected = %d\n", isWifiConnected);
    mUsbPort = usbPort;

    // USBNetCardConfig(true);
    bool isUp = true;
    Iap2Log::d("USBNetCardConfig up fixed mac adress");

    int sockfd = 0;
    int on = 0;
    int off = 0;
    struct ifreq ifre;

    unsigned char hwaddr[6] = {0x5a, 0xfd, 0xc3, 0xfc, 0xc5, 0xbe};

    if (isUp) {
        on = IFF_UP | IFF_RUNNING | IFF_POINTOPOINT;
        off = 0;
    } else {
        on = 0;
        off = IFF_UP;
    }

    char portBuf[10] = {0};
    memset(portBuf, 0, sizeof(portBuf));
    snprintf(portBuf, sizeof(portBuf), "usb%d", usbPort);
    Iap2Log::e("USBNetCardConfig upCarPlayNetInf usbPort = %s", portBuf);

    // CACDF-43596.
    // get ncm usb name from cms.
    sockfd = socket(AF_INET, SOCK_DGRAM, 0);
    if (sockfd < 0) {
        Iap2Log::e("USBNetCardConfig socket errno:%d, [%s]", errno, strerror(errno));
        return Void();
    }
    memset(&ifre, 0, sizeof(struct ifreq));
    strncpy(ifre.ifr_name, portBuf, strlen(portBuf));
    memcpy(ifre.ifr_hwaddr.sa_data, hwaddr, 6);

    // make sure sys.otg.mode mode changed to device mode
    char otg_mode[100] = "\0";
    unsigned int retryTimes = 0;

    do {
        memset(otg_mode, 0x0, 32);
        property_get("sys.otg.mode", otg_mode, NULL);
        retryTimes++;
        Iap2Log::e("USBNetCardConfig roleswitch is not success, wait 20ms and %s", otg_mode);
        usleep(20 * 1000);
    } while (strcmp(otg_mode, "peripheral") != 0 && retryTimes < 50);

    retryTimes = 0;

    while (ioctl(sockfd, SIOCGIFFLAGS, &ifre) < 0) {
        Iap2Log::e("%s is not exist, wait 20ms", portBuf);
        if (retryTimes++ == 50) {
            break;
        }
        usleep(20 * 1000);
    }

    if (isUp) {
        ioctl(sockfd, SIOCSIFHWADDR, &ifre);
    }

    ioctl(sockfd, SIOCGIFFLAGS, &ifre);
    ifre.ifr_flags &= ~(off);
    ifre.ifr_flags |= (on);
    ioctl(sockfd, SIOCSIFFLAGS, &ifre);
    Iap2Log::d("USBNetCardConfig and check the ifre.ifr_flags: %d ", ifre.ifr_flags);

    int ret = property_set("vendor.iap.net.update", "stop");
    if (ret < 0) {
        Iap2Log::w("Can't set vendor.iap.net.update property to stop %d", ret);
    }
    ret = property_set("vendor.iap.net.if", portBuf);
    if (ret < 0) {
        Iap2Log::w("Can't set vendor.iap.net.if property to %s %d", portBuf, ret);
    }
    ret = property_set("vendor.iap.net.update", "start");
    if (ret < 0) {
        Iap2Log::w("Can't set vendor.iap.net.update property to start %d", ret);
    }

#if 0
#if 0
    char sysbuf[100] = {0};
    memset(sysbuf, 0, sizeof(sysbuf));
    snprintf(sysbuf, sizeof(sysbuf), "echo 0 > /proc/sys/net/ipv6/conf/%s/accept_dad", portBuf);
    system(sysbuf);
#else
    char sysbuf[100] = {0};
    memset(sysbuf, 0, sizeof(sysbuf));
    snprintf(sysbuf, sizeof(sysbuf), "/proc/sys/net/ipv6/conf/%s/accept_dad", portBuf);
    int acceptDadFd = open(sysbuf, O_RDWR | O_TRUNC);
    if (acceptDadFd > 0) {
        Iap2Log::d("accept_dad file open success!");
        char* data = "0";
        ssize_t ret = write(acceptDadFd, data, strlen(data));
        Iap2Log::d("accept_dad file write ret = %d", ret);
        close(acceptDadFd);
    } else {
        Iap2Log::d("accept_dad file open failed!");
    }
#endif

#if 0
    memset(sysbuf, 0, sizeof(sysbuf));
    snprintf(sysbuf, sizeof(sysbuf), "echo 0 > /proc/sys/net/ipv6/conf/%s/accept_ra", portBuf);
    system(sysbuf);
#else
    memset(sysbuf, 0, sizeof(sysbuf));
    snprintf(sysbuf, sizeof(sysbuf), "/proc/sys/net/ipv6/conf/%s/accept_ra", portBuf);
    int acceptRaFd = open(sysbuf, O_RDWR | O_TRUNC);
    if (acceptRaFd > 0) {
        Iap2Log::d("accept_ra file open success!");
        char* data = "0";
        ssize_t ret = write(acceptRaFd, data, strlen(data));
        Iap2Log::d("accept_ra file write ret = %d", ret);
        close(acceptRaFd);
    } else {
        Iap2Log::d("accept_ra file open failed!");
    }
#endif

#if 0
    memset(sysbuf, 0, sizeof(sysbuf));
    snprintf(sysbuf, sizeof(sysbuf), "echo 100 > /proc/sys/net/ipv6/neigh/%s/retrans_time_ms", portBuf);
    system(sysbuf);
#else
    memset(sysbuf, 0, sizeof(sysbuf));
    snprintf(sysbuf, sizeof(sysbuf), "/proc/sys/net/ipv6/neigh/%s/retrans_time_ms", portBuf);
    int retransFd = open(sysbuf, O_RDWR | O_TRUNC);
    if (retransFd > 0) {
        Iap2Log::d("retrans_time_ms file open success!");
        char* data = "100";
        ssize_t ret = write(retransFd, data, strlen(data));
        Iap2Log::d("retrans_time_ms file write ret = %d", ret);
        close(retransFd);
    } else {
        Iap2Log::d("retrans_time_ms file open failed!");
    }
#endif

#if 0
    system("echo 5242880 > /proc/sys/net/core/rmem_max");
#else
    char* memMaxPath = "/proc/sys/net/core/rmem_max";
    int memMaxFd = open(memMaxPath, O_RDWR | O_TRUNC);
    if (memMaxFd > 0) {
        Iap2Log::d("rmem_max file open success!");
        char* data = "5242880";
        ssize_t ret = write(memMaxFd, data, strlen(data));
        Iap2Log::d("rmem_max file write ret = %d", ret);
        close(memMaxFd);
    } else {
        Iap2Log::d("rmem_max file open failed!");
    }
#endif
#endif

    unsigned int value = IPV6_PREFER_SRC_TMP;
    if (setsockopt(sockfd, IPPROTO_IPV6, IPV6_ADDR_PREFERENCES, &value, sizeof(value)) < 0) {
        Iap2Log::d("setsockopt IPV6_ADDR_PREFERENCES failed");
    }

    Iap2Log::d("set IPV6_PREFER_SRC_TMP");
    close(sockfd);

    for (int i = 0; i < 5; i++) {
        int ret = iproute_add(portBuf);
        if (ret < 0) {
            if (ret == ERROR_FAIL_EXIST) {
                iproute_del(portBuf);
            }
            usleep(10000);
        } else {
            break;
        }
    }
#if 0
    Iap2Log::d("Iap_upCarPlayNetInf change route by setting properies");
    ret = property_set("vendor.iap.net.route", "delete");
    if (ret < 0) {
        Iap2Log::w("Can't set vendor.iap.net.route property to delete %d", ret);
    }
    ret = property_set("vendor.iap.net.route", "add");
    if (ret < 0) {
        Iap2Log::w("Can't set vendor.iap.net.route property to add %d", ret);
    }
#endif
    return Void();
}

Return<int32_t> IapInterface::Iap_setAccWifiInfo(uint32_t devicehandle,
                                                 const hidl_vec<uint8_t>& ssid, uint16_t ssidLen,
                                                 const hidl_vec<uint8_t>& passwd,
                                                 uint16_t passwdLen, uint8_t securityType,
                                                 uint8_t channel) {
    Iap2Log::d("IAPInterfacdde::Iap_setAccWifiInfo \n");
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_setAccWifiInfo not find device handle!=%d\n", devicehandle);
        return ERROR_STATUS;
    }
    uint8_t* ssidbuf = new uint8_t[ssidLen + 1];
    if (ssidbuf == nullptr) {
        Iap2Log::e("IapInterface::Iap_setAccWifiInfo new ssid buffer failed!!!");
        return ERROR_STATUS;
    }
    memset(ssidbuf, 0, ssidLen + 1);
    uint8_t* passwdbuf = new uint8_t[passwdLen + 1];
    if (passwdbuf == nullptr) {
        Iap2Log::e("IapInterface::Iap_setAccWifiInfo new passwd buffer failed!!!");
        delete[] ssidbuf;
        return ERROR_STATUS;
    }
    memset(passwdbuf, 0, passwdLen + 1);
    TypeConvert::vecInt8ToChar(ssid, ssidbuf, ssidLen);
    TypeConvert::vecInt8ToChar(passwd, passwdbuf, passwdLen);
    Iap2Log::d("ssid = %s, len=%d\n", ssidbuf, ssidLen);
    int ret = iPod_AccWiFiConfigInfo(handle, ssidbuf, ssidLen + 1, passwdbuf, passwdLen + 1,
                                     securityType, channel);
    delete[] ssidbuf;
    delete[] passwdbuf;
    return ret;
}

Return<uint32_t> IapInterface::Iap_Call_InitiateCall(uint32_t devicehandle, uint8_t type,
                                                     const hidl_vec<uint8_t>& destinationID,
                                                     uint16_t destinationIDLen, uint8_t service,
                                                     const hidl_vec<uint8_t>& addressBookID,
                                                     uint16_t addressBookIDLen) {
    Iap2Log::d("IAPInterfacdde::Iap_Call_InitiateCall handle = %d,type = %d\n", devicehandle, type);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Call_InitiateCall not find device handle=%d\n", devicehandle);
        return ERROR_STATUS;
    }
    uint8_t* destinationIDbuf = new uint8_t[destinationIDLen + 1];
    if (destinationIDbuf == nullptr) {
        Iap2Log::e("IapInterface::Iap_setAccWifiInfo new destinationID buffer failed!!!");
        return ERROR_STATUS;
    }
    memset(destinationIDbuf, 0, destinationIDLen + 1);
    uint8_t* addressBookIDbuf = new uint8_t[addressBookIDLen + 1];
    if (addressBookIDbuf == nullptr) {
        Iap2Log::e("IapInterface::Iap_setAccWifiInfo new addressBookID buffer failed!!!");
        delete[] destinationIDbuf;
        return ERROR_STATUS;
    }
    memset(addressBookIDbuf, 0, addressBookIDLen + 1);
    TypeConvert::vecInt8ToChar(destinationID, destinationIDbuf, destinationIDLen);
    TypeConvert::vecInt8ToChar(addressBookID, addressBookIDbuf, addressBookIDLen);

    // For null-terminated
    ++destinationIDLen;
    ++addressBookIDLen;
    Iap2Log::e("destinationIDbuf %s", destinationIDbuf);
    Iap2Log::e("destinationIDLen %d", destinationIDLen);
    int ret = iPod_Call_InitiateCall(handle, type, destinationIDbuf, destinationIDLen, service,
                                     addressBookIDbuf, addressBookIDLen);
    delete[] destinationIDbuf;
    delete[] addressBookIDbuf;
    return ret;
}

Return<uint32_t> IapInterface::Iap_Call_AcceptCall(uint32_t devicehandle, uint8_t acceptAction,
                                                   const hidl_vec<uint8_t>& callUUID,
                                                   uint16_t callUUIDLen) {
    Iap2Log::d("IAPInterfacdde::Iap_Call_AcceptCall handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Call_AcceptCall not find device handle=%d\n", devicehandle);
        return ERROR_STATUS;
    }
    uint8_t* buffer = new uint8_t[callUUIDLen + 1];
    if (buffer == nullptr) {
        Iap2Log::e("IapInterface::Iap_Call_AcceptCall new buffer failed!!!");
        return ERROR_STATUS;
    }
    memset(buffer, 0, callUUIDLen + 1);
    TypeConvert::vecInt8ToChar(callUUID, buffer, callUUIDLen);

    int ret = iPod_Call_AcceptCall(handle, acceptAction, buffer, callUUIDLen);
    delete[] buffer;
    return ret;
}

Return<uint32_t> IapInterface::Iap_Call_EndCall(uint32_t devicehandle, uint8_t endAction,
                                                const hidl_vec<uint8_t>& callUUID,
                                                uint16_t callUUIDLen) {
    Iap2Log::d("IAPInterfacdde::Iap_Call_EndCall handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Call_EndCall not find device handle=%d\n", devicehandle);
        return ERROR_STATUS;
    }
    uint8_t* buffer = new uint8_t[callUUIDLen + 1];
    if (buffer == nullptr) {
        Iap2Log::e("IapInterface::Iap_Call_AcceptCall new buffer failed!!!");
        return ERROR_STATUS;
    }
    memset(buffer, 0, callUUIDLen + 1);
    TypeConvert::vecInt8ToChar(callUUID, buffer, callUUIDLen);
    int ret = iPod_Call_EndCall(handle, endAction, buffer, callUUIDLen);
    delete[] buffer;
    return ret;
}

Return<uint32_t> IapInterface::Iap_Call_SwapCalls(uint32_t devicehandle) {
    Iap2Log::d("IAPInterfacdde::Iap_Call_SwapCalls handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Call_SwapCalls not find device handle=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_Call_SwapCalls(handle);
}

Return<uint32_t> IapInterface::Iap_Call_MergeCalls(uint32_t devicehandle) {
    Iap2Log::d("IAPInterfacdde::Iap_Call_MergeCalls handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Call_MergeCalls not find device handle=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    return iPod_Call_MergeCalls(handle);
}

Return<uint32_t> IapInterface::Iap_Call_HoldStatusUpdate(uint32_t devicehandle, uint8_t holdStatus,
                                                         const hidl_vec<uint8_t>& callUUID,
                                                         uint16_t callUUIDLen) {
    Iap2Log::d("IAPInterfacdde::Iap_Call_HoldStatusUpdate handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Call_HoldStatusUpdate not find device handle=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    uint8_t* tmpBuff = new uint8_t[callUUIDLen + 1];
    if (tmpBuff == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Call_HoldStatusUpdate new buffer failed!!!\n");
        return ERROR_STATUS;
    }
    memset(tmpBuff, 0, callUUIDLen + 1);
    TypeConvert::vecInt8ToChar(callUUID, reinterpret_cast<char*>(tmpBuff), callUUIDLen);
    uint32_t result = iPod_Call_HoldStatusUpdate(handle, holdStatus, tmpBuff, callUUIDLen);
    delete[] tmpBuff;
    return result;
}

Return<uint32_t> IapInterface::Iap_Call_MuteStatusUpdate(uint32_t devicehandle,
                                                         uint8_t muteStatus) {
    Iap2Log::d("IAPInterfacdde::Iap_Call_MuteStatusUpdate handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Call_MuteStatusUpdate not find device handle=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    return iPod_Call_MuteStatusUpdate(handle, muteStatus);
}

Return<uint32_t> IapInterface::Iap_Call_SendDTMF(uint32_t devicehandle, uint8_t tone,
                                                 const hidl_vec<uint8_t>& callUUID,
                                                 uint16_t callUUIDLen) {
    Iap2Log::d("IAPInterfacdde::Iap_Call_SendDTMF handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Call_SendDTMF not find device handle=%d\n", devicehandle);
        return ERROR_STATUS;
    }
    uint8_t* buffer = new uint8_t[callUUIDLen + 1];
    if (buffer == nullptr) {
        Iap2Log::e("IapInterface::Iap_Call_SendDTMF new buffer failed!!!");
        return ERROR_STATUS;
    }
    memset(buffer, 0, callUUIDLen + 1);
    TypeConvert::vecInt8ToChar(callUUID, reinterpret_cast<char*>(buffer), callUUIDLen);
    int ret = iPod_Call_SendDTMF(handle, tone, buffer, callUUIDLen);
    delete[] buffer;
    return ret;
}

Return<uint32_t> IapInterface::Iap_StartVehicleStatus(uint32_t devicehandle, uint8_t engineType,
                    uint8_t isLowFuelWarning, uint8_t rangeWarningValid, uint8_t rangeTypeValid) {
    Iap2Log::d("IapInterface::Iap_StartVehicleStatus handle = %d\n", devicehandle);
    Iap2Log::d("Iap_StartVehicleStatus engineType = %d, isLowFuelWarning:%d \n",
        engineType, isLowFuelWarning);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);
    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_Call_SendDTMF not find device handle=%d\n", devicehandle);
        return ERROR_STATUS;
    }

    VehicleStatusUpdate_t vehicleStatus;

    vehicleStatus.bRangeValid = 0;
    vehicleStatus.uRange = 0;

    vehicleStatus.bOutsideTemperatureValid = 0;
    vehicleStatus.uOutsideTemperature = 0;

    vehicleStatus.bRangeGasolineValid = 0;
    vehicleStatus.uRangeGasoline = 0;

    vehicleStatus.bRangeDieselValid = 0;
    vehicleStatus.uRangeDiesel = 0;

    vehicleStatus.bRangeElectricValid = 0;
    vehicleStatus.uRangeElectric = 0;

    vehicleStatus.bRangeCNGValid = 0;
    vehicleStatus.uRangeCNG = 0;

    vehicleStatus.bRangeWarningValid = rangeWarningValid;
    vehicleStatus.bRangeWarningGasolineValid = 0;
    vehicleStatus.bRangeWarningDieselValid = 0;
    vehicleStatus.bRangeWarningElectricValid = 0;
    vehicleStatus.bRangeWarningCNGValid = 0;
    vehicleStatus.uRangeWarningGasoline = 0;
    vehicleStatus.uRangeWarningDiesel = 0;
    vehicleStatus.uRangeWarningElectric = 0;
    vehicleStatus.uRangeWarningCNG = 0;

    if (isLowFuelWarning) {
        vehicleStatus.uRangeWarning = 1;
    } else {
        vehicleStatus.uRangeWarning = 0;
    }

    if (engineType == ENGINE_TYPE_Gasoline) {
        vehicleStatus.bRangeWarningGasolineValid = rangeTypeValid;
        if (isLowFuelWarning) {
            vehicleStatus.uRangeWarning = 1;
            vehicleStatus.uRangeWarningGasoline = 1;
        }
    } else if (engineType == ENGINE_TYPE_Diesel) {
        vehicleStatus.bRangeWarningDieselValid = rangeTypeValid;
        if (isLowFuelWarning) {
            vehicleStatus.uRangeWarning = 1;
            vehicleStatus.uRangeWarningDiesel = 1;
        }
    } else if (engineType == ENGINE_TYPE_Electric) {
        vehicleStatus.bRangeWarningElectricValid = rangeTypeValid;
        if (isLowFuelWarning) {
            vehicleStatus.uRangeWarning = 1;
            vehicleStatus.uRangeWarningElectric = 1;
        }
    } else if (engineType == ENGINE_TYPE_CNG) {
        vehicleStatus.bRangeWarningCNGValid = rangeTypeValid;
        if (isLowFuelWarning) {
            vehicleStatus.uRangeWarning = 1;
            vehicleStatus.uRangeWarningCNG = 1;
        }
    }
    return iPod_VehicleStatusUpdate(handle, &vehicleStatus);
}

Return<uint32_t> IapInterface::Iap_StartCommunicationsUpdates(uint32_t devicehandle) {
    Iap2Log::d("IAPInterfacdde::Iap_StartCommunicationsUpdates handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StartCommunicationsUpdates not find device handle=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    return iPod_StartCommunicationsUpdates(handle);
}

Return<uint32_t> IapInterface::Iap_StopCommunicationsUpdates(uint32_t devicehandle) {
    Iap2Log::d("IAPInterfacdde::Iap_StopCommunicationsUpdates handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_StopCommunicationsUpdates not find device handle=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    return iPod_StopCommunicationsUpdates(handle);
}

Return<uint32_t> IapInterface::Iap_addRouteForWirrelessCarPlay(uint32_t devicehandle) {
    char portBuf[10] = {0};
    memset(portBuf, 0, sizeof(portBuf));
    snprintf(portBuf, sizeof(portBuf), "wlan1");
    int ret = iproute_add(portBuf);
    Iap2Log::d("Iap_addRouteForWirrelessCarPlay  portBuf = %s, ret:%d ", portBuf, ret);
    return ret;
}

Return<uint32_t> IapInterface::Iap_deleteRouteForWirrelessCarPlay(uint32_t devicehandle) {
    char portBuf[10] = {0};
    memset(portBuf, 0, sizeof(portBuf));
    snprintf(portBuf, sizeof(portBuf), "wlan1");
    int ret = iproute_del(portBuf);
    Iap2Log::d("Iap_deleteRouteForWirrelessCarPlay  portBuf = %s, ret:%d ", portBuf, ret);
    return ret;
}

std::string IapInterface::getLocalIP(bool isUsbconnected) {
    Iap2Log::d("getLocalIP isUsbconnected:%d", isUsbconnected);
    char returnData[64];
    std::string inet6 = "inet6";
    std::string delimiter  = "/";
    std::string ipaddress;
    FILE *fp;
    char ipv6[26];
    if (isUsbconnected) {
        Iap2Log::d("getLocalIP mUsbPort:%d", mUsbPort);
        if (isUsbconnected) {
            switch (mUsbPort) {
                case 0:
                    fp = popen("ifconfig usb0", "r");
                    break;
                case 1:
                    fp = popen("ifconfig usb1", "r");
                    break;
                case 2:
                    fp = popen("ifconfig usb2", "r");
                    break;
                case 3:
                    fp = popen("ifconfig usb3", "r");
                    break;
                case 4:
                    fp = popen("ifconfig usb4", "r");
                    break;
                default:
                    fp = popen("ifconfig usb0", "r");
                    break;
            }
        }
    } else {
        fp = popen("ifconfig wlan1", "r");
    }

    if (fp == NULL) {
        Iap2Log::d("getLocalIP fp is null return");
        return "";
    }

    while (fgets(returnData, 64, fp) != NULL) {
        std::string tmpdata = returnData;
        std::string::size_type start = tmpdata.find(inet6);
        std::string::size_type end = tmpdata.find(delimiter);
        if (start != std::string::npos) {
            int str_length = end - (start + 12);
            std::string tmp_ipaddress(tmpdata, start + 12, str_length);
            Iap2Log::d("tmp_ipaddress:%s", tmp_ipaddress.c_str());
            ipaddress = tmp_ipaddress;
            break;
        }
    }
    pclose(fp);
    if (ipaddress.length() > 0) {
        Iap2Log::d("ipaddress:%s", ipaddress.c_str());
    }
    return ipaddress;
}

Return<uint32_t> IapInterface::Iap_CarPlayStartSession(uint32_t devicehandle,
    const CarPlayStartSessionInfo_H& startInfo) {
    Iap2Log::d("IapInterface::Iap_CarPlayStartSession handle = %d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_CarPlayStartSession not find device handle=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }

    int ret = ERROR_STATUS;
    bool usbSession = false;
    if (startInfo.isUsbConnected != 0) {
        usbSession = true;
    }
    std::string localIP = startInfo.ipAddress;
    Iap2Log::d(" Iap_CarPlayStartSession passed localIP :%s", localIP.c_str());
    if ((localIP == "null") || (localIP.length() == 0)) {
        localIP = getLocalIP(usbSession);
    }
    if (usbSession) {
        WiredAttributes_t wiredAttributes;
        if (localIP.length() > 0) {
            wiredAttributes.IPAddress = stringVonvertHeapBuffer(localIP);
            wiredAttributes.port = startInfo.listenPort;
            wiredAttributes.DeviceIdentifier = stringVonvertHeapBuffer(startInfo.accessoryBtAddr);
            wiredAttributes.PublicKey = stringVonvertHeapBuffer(startInfo.publicKey);
            wiredAttributes.SourceVersion  = stringVonvertHeapBuffer(startInfo.version);
            ret = iPod_CarPlayStartSession(handle, &wiredAttributes, NULL);
            Iap2Log::d("IapInterface::Iap_CarPlayStartSession wired ret = %d\n", ret);
        }
    } else {
        WirelessAttributes_t wirelessAttributes;
        wirelessAttributes.WifiSSID = stringVonvertHeapBuffer(startInfo.wifissid);
        wirelessAttributes.Passphrase = stringVonvertHeapBuffer(startInfo.apPasswd);
        wirelessAttributes.IPAddress = stringVonvertHeapBuffer(localIP);
        wirelessAttributes.channel = startInfo.channel;
        wirelessAttributes.DeviceIdentifier = stringVonvertHeapBuffer(startInfo.accessoryBtAddr);
        wirelessAttributes.SourceVersion  = stringVonvertHeapBuffer(startInfo.version);
        wirelessAttributes.port = startInfo.listenPort;
        wirelessAttributes.PublicKey = stringVonvertHeapBuffer(startInfo.publicKey);
        wirelessAttributes.securityType = startInfo.securityType;
        Iap2Log::d(" Iap_CarPlayStartSession localIP :%s", localIP.c_str());
        Iap2Log::d(" Iap_CarPlayStartSession btaddress :%s", startInfo.accessoryBtAddr.c_str());
        Iap2Log::d(" Iap_CarPlayStartSession port :%d", startInfo.listenPort);
        Iap2Log::d(" Iap_CarPlayStartSession carplayStackVersion :%s", startInfo.version.c_str());
        Iap2Log::d(" Iap_CarPlayStartSession securityType :%d", startInfo.securityType);
        ret = iPod_CarPlayStartSession(handle, NULL, &wirelessAttributes);
        Iap2Log::d("IapInterface::Iap_CarPlayStartSession wireless ret = %d\n", ret);
    }
    return ret;
}

Return<uint32_t> IapInterface::Iap_RequestAppLaunch(uint32_t devicehandle,
                                                    const hidl_vec<uint8_t>& AppBundID,
                                                    uint16_t AppBundIDLen,
                                                    uint8_t AppLaunchMethod) {
    Iap2Log::d("IapInterface::Iap_RequestAppLaunch handle = %d\n", devicehandle);
    int testlen = AppBundID.size();
    Iap2Log::d("IAPInterfacdde::Iap_RequestAppLaunch testlen = %d\n", testlen);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);
    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_RequestAppLaunch not find device handle=%d\n",
                   devicehandle);
        return ERROR_STATUS;
    }
    uint8_t* buffer = new uint8_t[AppBundIDLen + 1];
    if (buffer == nullptr) {
        Iap2Log::e("IapInterface::Iap_RequestAppLaunch new buffer failed!!!");
        return ERROR_STATUS;
    }
    memset(buffer, 0, AppBundIDLen + 1);
    TypeConvert::vecInt8ToChar(AppBundID, buffer, AppBundIDLen);
    Iap2Log::d("IAPInterface::Iap_RequestAppLaunch buffer = %s\n", buffer);
    int ret = iPod_RequestAppLaunch(handle, buffer, AppBundIDLen, AppLaunchMethod);
    delete[] buffer;
    return ret;
}

static CARPLAYRecentList_H gCarPlayRecentListCache;
Return<void> IapInterface::Iap_GetCarPlayRecentList(uint32_t devicehandle, uint32_t startIndex,
                                            uint32_t conunt, Iap_GetCarPlayRecentList_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_GetCarPlayRecentList called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetCarPlayRecentList not find device handle!=%d\n", devicehandle);
        CARPLAYRecentList_H data;
        TypeConvert::InitCarplayRecentList(data);
        _hidl_cb(ERROR_STATUS, data);
        return Void();
    }
    if (conunt > MAX_GET_MEDIA_COUNT) {
        conunt = MAX_GET_MEDIA_COUNT;
        Iap2Log::d("IAPInterface::Iap_GetCarPlayRecentList count exceeding the maximum limit, count = %d\n",
                   conunt);
    }

    CarPlayRecentList recentlist;
    int n = pDeviceManager->getCarPlayRecentList(handle, startIndex, conunt, &recentlist);
    n = n >= 0 ? IAP_RET_OK : IAP_RET_FAILED;
    TypeConvert::CarPlayRecentListToHidlStru(recentlist, gCarPlayRecentListCache);

    recentlist.elements.clear();
    _hidl_cb((uint32_t)n, gCarPlayRecentListCache);
    return Void();
}

static CARPLAYFavoriteList_H gCarPlayFavoriteListCache;
Return<void> IapInterface::Iap_GetCarPlayFavoriteList(uint32_t devicehandle, uint32_t startIndex,
                                            uint32_t conunt, Iap_GetCarPlayFavoriteList_cb _hidl_cb) {
    Iap2Log::i("IAPInterface::Iap_GetCarPlayFavoriteList called, handle=%d\n", devicehandle);
    IAPDeviceManager* pDeviceManager = IAPDeviceManager::getInstance();
    void* handle = pDeviceManager->IAP2_getDeviceHandler(devicehandle);

    if (handle == nullptr) {
        Iap2Log::e("IAPInterface::Iap_GetCarPlayFavoriteList not find device handle!=%d\n", devicehandle);
        CARPLAYFavoriteList_H data;
        TypeConvert::InitCarplayFavoriteList(data);
        _hidl_cb(ERROR_STATUS, data);
        return Void();
    }
    if (conunt > MAX_GET_MEDIA_COUNT) {
        conunt = MAX_GET_MEDIA_COUNT;
        Iap2Log::d("IAPInterface::Iap_GetCarPlayFavoriteList count exceeding the maximum limit, count = %d\n",
                   conunt);
    }

    CarPlayFavoriteList favoritelist;
    int n = pDeviceManager->getCarPlayFavoriteList(handle, startIndex, conunt, &favoritelist);
    n = n >= 0 ? IAP_RET_OK : IAP_RET_FAILED;
    TypeConvert::CarPlayFavoriteListToHidlStru(favoritelist, gCarPlayFavoriteListCache);

    favoritelist.elements.clear();
    _hidl_cb((uint32_t)n, gCarPlayFavoriteListCache);
    return Void();
}
Return<uint32_t> IapInterface::Iap_UpdateSystemConfig(uint32_t devicehandle, uint32_t type,
                                            uint32_t data) {
    Iap2Log::d("IapInterface::Iap_UpdateSystemConfig handle = %d, type=%d, data=%d\n",
                devicehandle, type, data);
    // check is language config
    if (type == LANGUAGE_CONFIG) {
        IpodMediaManager* pMediaManager = IpodMediaManager::getInstance();
        pMediaManager->updateLanguageConfig(data);
    } else {
        Iap2Log::d("Iap_UpdateSystemConfig Other system settings are temporarily retained!\n");
    }
    return 0;
}

uint8_t *IapInterface::stringVonvertHeapBuffer(hidl_string data) {
    int len = data.size();
    uint8_t *buf = new uint8_t[len + 1];
    if (buf == NULL) {
        Iap2Log::e("arrayVonvertHeapBuffer new failed!");
        return NULL;
    }
    memset(buf, 0, len + 1);
    memcpy(buf, data.c_str(), len);
    return buf;
}

// Methods from ::android::hidl::base::V1_0::IBase follow.

IIapInterface* HIDL_FETCH_IIapInterface(const char* /* name */) { return new IapInterface(); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace iap2service
}  // namespace iapinterface
}  // namespace ts
}  // namespace vendor
