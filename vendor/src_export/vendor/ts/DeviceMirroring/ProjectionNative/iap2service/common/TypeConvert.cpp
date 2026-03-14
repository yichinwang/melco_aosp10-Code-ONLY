/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     TypeConvert.cpp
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

#include "TypeConvert.h"
#include <list>

TypeConvert::TypeConvert(/* args */) {}

TypeConvert::~TypeConvert() {}

int32_t TypeConvert::vecInt8ToChar(const hidl_vec<uint8_t>& data, char* buffer, int size) {
    if (buffer == nullptr || size <= 0) {
        return 0;
    }
    int count = data.size();
    count = size > count ? count : size;
    for (int i = 0; i < count; i++) {
        buffer[i] = static_cast<char>(data[i]);
    }
    return count;
}

int32_t TypeConvert::vecInt8ToChar(const hidl_vec<uint8_t>& data, uint8_t* buffer, int size) {
    if (buffer == nullptr || size <= 0) {
        return 0;
    }
    int count = data.size();
    count = size > count ? count : size;
    for (int i = 0; i < count; i++) {
        buffer[i] = data[i];
    }
    return count;
}

int32_t TypeConvert::charToVecInt8(char* buffer, int size, hidl_vec<uint8_t>& data) {
    if (buffer == nullptr || size <= 0) {
        return 0;
    }
    data.resize(size);
    for (int i = 0; i < size; i++) {
        data[i] = buffer[i];
    }

    return data.size();
}

int32_t TypeConvert::charToVecInt8(const char* buffer, int size, hidl_vec<uint8_t>& data) {
    if (buffer == nullptr || size <= 0) {
        return 0;
    }
    data.resize(size);
    for (int i = 0; i < size; i++) {
        data[i] = buffer[i];
    }

    return data.size();
}


void TypeConvert::IapConfigStruToHidlStru(IAPConfig_T& in, IAPConfig_H* out) {
    int tmplen = strlen(reinterpret_cast<char*>(in.devNode));
    charToVecInt8(reinterpret_cast<char*>(in.devNode), tmplen, out->devNode);
    tmplen = strlen(reinterpret_cast<char*>(in.serialNum));
    charToVecInt8(reinterpret_cast<char*>(in.serialNum), tmplen, out->serialNum);
    out->transport = in.transport;
    out->connectMode = in.connectMode;
    out->isWirelessCarPlayActive = in.isWirelessCarPlayActive;
    out->iapPortNum = in.iapPortNum;
    out->hubPortNum = in.hubPortNum;
    out->eapInfoNum = in.eapInfoNum;
    // accessory info
    if (in.accessoryInfo != nullptr) {
        out->accessoryInfo.Name = reinterpret_cast<char*>(in.accessoryInfo->Name);
        out->accessoryInfo.Model = reinterpret_cast<char*>(in.accessoryInfo->Model);
        out->accessoryInfo.Manufacturer = reinterpret_cast<char*>(in.accessoryInfo->Manufacturer);
        out->accessoryInfo.SerialNumber = reinterpret_cast<char*>(in.accessoryInfo->SerialNumber);
        out->accessoryInfo.vid = in.accessoryInfo->vid;
        out->accessoryInfo.pid = in.accessoryInfo->pid;
        out->accessoryInfo.fw_ver.major = in.accessoryInfo->fw_ver.major;
        out->accessoryInfo.fw_ver.minor = in.accessoryInfo->fw_ver.minor;
        out->accessoryInfo.fw_ver.revision = in.accessoryInfo->fw_ver.revision;
        if (in.accessoryInfo->fw_ver.version != nullptr) {
            out->accessoryInfo.fw_ver.version =
                reinterpret_cast<char*>(in.accessoryInfo->fw_ver.version);
        }

        out->accessoryInfo.hw_ver.major = in.accessoryInfo->hw_ver.major;
        out->accessoryInfo.hw_ver.minor = in.accessoryInfo->hw_ver.minor;
        out->accessoryInfo.hw_ver.revision = in.accessoryInfo->hw_ver.revision;
        if (in.accessoryInfo->hw_ver.version != nullptr) {
            out->accessoryInfo.hw_ver.version =
                reinterpret_cast<char*>(in.accessoryInfo->hw_ver.version);
        }
    }
    // eapinfo
    if (out->eapInfoNum > 0 && in.eapInfo != nullptr) {
        out->eapInfo.resize(out->eapInfoNum);
        for (int i = 0; i < out->eapInfoNum; i++) {
            out->eapInfo[i].EAPID = in.eapInfo[i].EAPID;
            out->eapInfo[i].NativeTransportID = in.eapInfo[i].NativeTransportID;
            out->eapInfo[i].EAPMatchAction = in.eapInfo[i].EAPMatchAction;
            out->eapInfo[i].IsIAP2orNative = in.eapInfo[i].IsIAP2orNative;
            out->eapInfo[i].SupportCarPlay = in.eapInfo[i].SupportCarPlay;
            out->eapInfo[i].EAPName = reinterpret_cast<char*>(in.eapInfo[i].EAPName);
        }
    }
    // vehicle
    if (in.vehicle != nullptr) {
        out->vehicle.EngineType = in.vehicle->EngineType;
        out->vehicle.DisplayName = reinterpret_cast<char*>(in.vehicle->DisplayName);
    }
    // routeGuidanceInfo
    if (in.routeGuidanceInfo != nullptr) {
        out->isHaveRouteGuidanceInfo = true;
        out->routeGuidanceInfo.sName = reinterpret_cast<char*>(in.routeGuidanceInfo->sName);
        out->routeGuidanceInfo.uMaxCurrentRoadNameLength =
            in.routeGuidanceInfo->uMaxCurrentRoadNameLength;
        out->routeGuidanceInfo.uMaxDestinationNameLength =
            in.routeGuidanceInfo->uMaxDestinationNameLength;
        out->routeGuidanceInfo.uMaxAfterManeuverRoadNameLength =
            in.routeGuidanceInfo->uMaxAfterManeuverRoadNameLength;
        out->routeGuidanceInfo.uMaxManeuverDescriptionLength =
            in.routeGuidanceInfo->uMaxManeuverDescriptionLength;
        out->routeGuidanceInfo.uMaxGuidanceManeuverCapacity =
            in.routeGuidanceInfo->uMaxGuidanceManeuverCapacity;
    } else {
        out->isHaveRouteGuidanceInfo = false;
    }
}

void TypeConvert::StartInfoStruToHidlStru(CarPlayStartSessionInfo_T& in, CarPlayStartSessionInfo_H* out) {
    out->isUsbConnected = in.isUsbConnected;
    out->listenPort = in.listenPort;
    out->publicKey = reinterpret_cast<char*>(in.publicKey);
    out->accessoryBtAddr = reinterpret_cast<char*>(in.accessoryBtAddr);
    out->wifissid = reinterpret_cast<char*>(in.wifissid);
    out->apPasswd = reinterpret_cast<char*>(in.apPasswd);
    out->channel = in.channel;
    out->version = reinterpret_cast<char*>(in.version);
    out->ipAddress = reinterpret_cast<char*>(in.ipAddress);
    out->securityType = in.securityType;
}

void TypeConvert::IpodMusicListToHidlStru(IPODMusicList& inStru, IPODMusicList_H& outStru) {
    outStru.size = inStru.size;
    outStru.totalnum = inStru.totalnum;
    outStru.start = inStru.start;
    outStru.end = inStru.end;
    outStru.level = inStru.level;
    outStru.subcontents = inStru.subcontents;
    outStru.size = inStru.size;
    outStru.categorytype = inStru.categorytype;
    int count = inStru.elements.size();
    if (count <= 0) {
        return;
    }
    outStru.elements.resize(count);
    std::list<IPODMusicSource>::iterator outData = inStru.elements.begin();
    int i = 0;
    for (outData = inStru.elements.begin(); outData != inStru.elements.end(); outData++) {
        IPODMusicSource_H tmpStru;
        tmpStru.index = outData->index;
        tmpStru.id = outData->id;
        tmpStru.name = outData->name.c_str();
        if (outData->name == outData->sort) {
            tmpStru.sort = "";
        } else {
            tmpStru.sort = outData->sort.c_str();
        }
        tmpStru.koName = outData->koName;
        outStru.elements[i++] = tmpStru;
    }
}

void TypeConvert::HidlStruToIpodMusicList(const IPODMusicList_H& inStru, IPODMusicList* outStru) {
    outStru->size = inStru.size;
    outStru->totalnum = inStru.totalnum;
    outStru->start = inStru.start;
    outStru->end = inStru.end;
    outStru->level = inStru.level;
    outStru->subcontents = inStru.subcontents;
    outStru->categorytype = inStru.categorytype;
    int count = inStru.elements.size();
    for (int i = 0; i < count; i++) {
        IPODMusicSource source;
        source.index = inStru.elements[i].index;
        source.id = inStru.elements[i].id;
        source.name = inStru.elements[i].name.c_str();
        source.koName = inStru.elements[i].koName.c_str();
        if (inStru.elements[i].sort == "") {
            source.sort = source.name;
        } else {
            source.sort = inStru.elements[i].sort.c_str();
        }
        outStru->elements.push_back(source);
    }
}

void TypeConvert::CarPlayRecentListToHidlStru(CarPlayRecentList inStru, CARPLAYRecentList_H& outStru) {
    outStru.size = inStru.size;
    outStru.totalnum = inStru.totalnum;
    outStru.start = inStru.start;
    outStru.end = inStru.end;
    int count = inStru.elements.size();
    if (count <= 0) {
        return;
    }
    outStru.elements.resize(count);
    std::list<CarPlayRecentSource>::iterator outData = inStru.elements.begin();
    int i = 0;
    for (outData = inStru.elements.begin(); outData != inStru.elements.end(); outData++) {
        CARPLAYRecentSource_H tmpStru;
        tmpStru.index = outData->index;
        tmpStru.phoneNumber = outData->phoneNumber;
        tmpStru.name = outData->name.c_str();
        tmpStru.type = outData->type;
        tmpStru.label = outData->label;
        tmpStru.addressBookID = outData->addressBookID;
        tmpStru.service = outData->service;
        tmpStru.unixTimestamp = outData->unixTimestamp;
        tmpStru.duration = outData->duration;
        tmpStru.occurrences = outData->occurrences;
        outStru.elements[i++] = tmpStru;
    }
}

void TypeConvert::HidlStruToCarPlayRecentList(const CARPLAYRecentList_H& inStru, CarPlayRecentList* outStru) {
    int size;
    int totalnum;
    int start;
    int end;
    std::list<CarPlayRecentSource> elements;

    outStru->size = inStru.size;
    outStru->totalnum = inStru.totalnum;
    outStru->start = inStru.start;
    outStru->end = inStru.end;
    int count = inStru.elements.size();
    for (int i = 0; i < count; i++) {
        CarPlayRecentSource source;
        source.index = inStru.elements[i].index;
        source.phoneNumber = inStru.elements[i].phoneNumber;
        source.name = inStru.elements[i].name.c_str();
        source.type = inStru.elements[i].type;
        source.label = inStru.elements[i].label;
        source.addressBookID = inStru.elements[i].addressBookID;
        source.service = inStru.elements[i].service;
        source.unixTimestamp = inStru.elements[i].unixTimestamp;
        source.duration = inStru.elements[i].duration;
        source.occurrences = inStru.elements[i].occurrences;
        outStru->elements.push_back(source);
    }
}

void TypeConvert::CarPlayFavoriteListToHidlStru(CarPlayFavoriteList inStru, CARPLAYFavoriteList_H& outStru) {
    outStru.size = inStru.size;
    outStru.totalnum = inStru.totalnum;
    outStru.start = inStru.start;
    outStru.end = inStru.end;
    int count = inStru.elements.size();
    if (count <= 0) {
        return;
    }
    outStru.elements.resize(count);
    std::list<CarPlayFavoriteSource>::iterator outData = inStru.elements.begin();
    int i = 0;
    for (outData = inStru.elements.begin(); outData != inStru.elements.end(); outData++) {
        CARPLAYFavoriteSource_H tmpStru;
        tmpStru.index = outData->index;
        tmpStru.phoneNumber = outData->phoneNumber;
        tmpStru.name = outData->name.c_str();
        tmpStru.label = outData->label;
        tmpStru.addressBookID = outData->addressBookID;
        tmpStru.service = outData->service;
        outStru.elements[i++] = tmpStru;
    }
}

void TypeConvert::HidlStruToCarPlayFavoriteList(const CARPLAYFavoriteList_H& inStru, CarPlayFavoriteList* outStru) {
    int size;
    int totalnum;
    int start;
    int end;
    std::list<CarPlayFavoriteSource> elements;

    outStru->size = inStru.size;
    outStru->totalnum = inStru.totalnum;
    outStru->start = inStru.start;
    outStru->end = inStru.end;
    int count = inStru.elements.size();
    for (int i = 0; i < count; i++) {
        CarPlayFavoriteSource source;
        source.index = inStru.elements[i].index;
        source.phoneNumber = inStru.elements[i].phoneNumber;
        source.name = inStru.elements[i].name.c_str();
        source.label = inStru.elements[i].label;
        source.addressBookID = inStru.elements[i].addressBookID;
        source.service = inStru.elements[i].service;
        outStru->elements.push_back(source);
    }
}

void TypeConvert::OOBBTPairingInfoConvertStruct(OOBBTPairingInfo_t& in, OOBBTPairingInfo_H* out) {
    out->linkKeyLen = in.linkKeyLen;
    out->macAddrLen = in.macAddrLen;
    out->linkKey.resize(out->linkKeyLen);
    for (int i = 0; i < out->linkKeyLen; i++) {
        out->linkKey[i] = in.linkKey[i];
    }
    out->macAddr.resize(out->macAddrLen);
    for (int i = 0; i < out->macAddrLen; i++) {
        out->macAddr[i] = in.macAddr[i];
    }
}

void TypeConvert::HidlStruToOOBBTPairingInfo(const OOBBTPairingInfo_H& in,
                                             OOBBTPairingInfo_t* out) {
    out->linkKeyLen = in.linkKeyLen;
    out->macAddrLen = in.macAddrLen;
    for (int i = 0; i < out->linkKeyLen; i++) {
        out->linkKey[i] = in.linkKey[i];
    }

    for (int i = 0; i < out->macAddrLen; i++) {
        out->macAddr[i] = in.macAddr[i];
    }
}

void TypeConvert::IapTagStruToHidlStru(IAP_TAG_ST& inStru, IAP_TAG_ST_H* outStru) {
    outStru->Title = reinterpret_cast<char*>(inStru.Title);
    outStru->TitleSize = inStru.TitleSize;
    outStru->Album = reinterpret_cast<char*>(inStru.Album);
    outStru->AlbumSize = inStru.AlbumSize;
    outStru->Artist = reinterpret_cast<char*>(inStru.Artist);
    outStru->ArtistSize = inStru.ArtistSize;
    outStru->Genre = reinterpret_cast<char*>(inStru.Genre);
    outStru->GenreSize = inStru.GenreSize;
    outStru->Composer = reinterpret_cast<char*>(inStru.Composer);
    outStru->ComposerSize = inStru.ComposerSize;
}
void TypeConvert::HidlStruToIapTagStru(const IAP_TAG_ST_H& inStru, IAP_TAG_ST* outStru) {
    outStru->TitleSize = inStru.TitleSize;
    outStru->AlbumSize = inStru.AlbumSize;
    outStru->ArtistSize = inStru.ArtistSize;
    outStru->GenreSize = inStru.GenreSize;
    outStru->ComposerSize = inStru.ComposerSize;
    memcpy(outStru->Title, inStru.Title.c_str(), outStru->TitleSize);
    memcpy(outStru->Album, inStru.Album.c_str(), outStru->AlbumSize);
    memcpy(outStru->Artist, inStru.Artist.c_str(), outStru->ArtistSize);
    memcpy(outStru->Genre, inStru.Genre.c_str(), outStru->GenreSize);
    memcpy(outStru->Composer, inStru.Composer.c_str(), outStru->ComposerSize);
}

void TypeConvert::releaseIapConfigStru(IAPConfig_H* data) {
    if (data == NULL) {
        return;
    }
    data->devNode.resize(0);
    data->serialNum.resize(0);
    data->eapInfo.resize(0);
}

void TypeConvert::InitIpodMusicList(IPODMusicList_H& outStru) {
    outStru.size = 0;
    outStru.totalnum = 0;
    outStru.start = 0;
    outStru.end = 0;
    outStru.level = 0;
    outStru.subcontents = 0;
    outStru.categorytype = 0;
}

void TypeConvert::InitCarplayRecentList(CARPLAYRecentList_H& outStru) {
    outStru.size = 0;
    outStru.totalnum = 0;
    outStru.start = 0;
    outStru.end = 0;
    hidl_vec<CARPLAYRecentSource_H> tmpVec;
    outStru.elements = tmpVec;
}

void TypeConvert::InitMusicList(IPODMusicList* outStru) {
    outStru->size = 0;
    outStru->totalnum = 0;
    outStru->start = 0;
    outStru->end = 0;
    outStru->level = 0;
    outStru->subcontents = 0;
    outStru->elements.clear();
    outStru->categorytype = 0;
}

void TypeConvert::InitOobBtPairingInfo(OOBBTPairingInfo_H& outStru) {
    outStru.linkKey = {0};
    outStru.linkKeyLen = 0;
    outStru.macAddr = {0};
    outStru.macAddrLen = 0;
}

void TypeConvert::InitIapTagSt(IAP_TAG_ST_H& outStru) {
    outStru.Title = "";
    outStru.TitleSize = 0;
    outStru.Album = "";
    outStru.AlbumSize = 0;
    outStru.Artist = "";
    outStru.ArtistSize = 0;
    outStru.Genre = "";
    outStru.GenreSize = 0;
    outStru.Composer = "";
    outStru.ComposerSize = 0;
}

void TypeConvert::InitCarplayFavoriteList(CARPLAYFavoriteList_H& outStru) {
    outStru.size = 0;
    outStru.totalnum = 0;
    outStru.start = 0;
    outStru.end = 0;
    hidl_vec<CARPLAYFavoriteSource_H> tmpVec;
    outStru.elements = tmpVec;
}

void TypeConvert::InitCarplayRecentSource(CarPlayRecentSource& outStru) {
    outStru.index = 0;
    outStru.phoneNumber = "";
    outStru.name = "";
    outStru.label = "";
    outStru.addressBookID = "";
    outStru.service = 0;
    outStru.type = 0;
    outStru.unixTimestamp = 0;
    outStru.duration = 0;
    outStru.occurrences = 0;
}
