/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name:CarlifeVehicle.cpp
 *
 *  Author:
 *      hanlang0802
 *  Date:
 *      2017/03/15
 *
 ******************************************************************/

#define LOG_NDEBUG 0
#define LOG_TAG "CarlifeVehicle"

#include "CarlifeVehicle.h"
#include <fcntl.h>
#include <sys/ioctl.h>
#include <sys/time.h>
#include <errno.h>
#include <linux/usbdevice_fs.h>
#include <cutils/properties.h>
#include <cstring>
#include <string>
#include "TTSTrack.h"
#include "ITrack.h"
#include "CCarLifeLibWrapper.h"
#include "CVirtualShell.h"
#include "CarlifeLog.h"

#define CARLIFE_HU_INFO_CUID "Thundersoft-1"
#define CARLIFE_HU_INFO_VERSION_NAME "1.1"
#define CARLIFE_HU_INFO_VERSION_CODE 1

#define CARLIFE_CONNECT_TYPE_EAP 1
#define CARLIFE_CONNECT_TYPE_AOA 2

// Channel for R-Car E2X
// #define CARLIFE_HU_INFO_CHANNEL_A06 "20492118"
// #define CARLIFE_HU_INFO_CHANNEL_A10 "20492116"
// #define CARLIFE_HU_INFO_CHANNEL_A32 "20492105"
// #define CARLIFE_HU_INFO_CHANNEL_A5H "20492110"
// #define CARLIFE_HU_INFO_CHANNEL_A16 "20492111"

// Channel for FCA
#define CARLIFE_HU_INFO_CHANNEL_M4_ED "20522116"

#define CARLIFE_HU_INFO_DEFAULT_CONNECTING_TIME 3
#define LIST_ROUTE_CMD "busybox route -n"
#define ROUTE_ADD_RTH0_CMD "busybox route add -net %s netmask 255.255.255.255 eth0"
#define LIST_PRODUCT_VERSION_CMD "getprop ro.product.ota.version"

#define CAR_DATA_GPS 0
#define CAR_DATA_VELOCITY 1
#define CAR_DATA_GYROSCOPE 2
#define CAR_DATA_ACCELERATION 3
#define CAR_DATA_GEAR 4
#define CAR_DATA_OIL 5

#define SUPPORT     1
#define NOT_SUPPORT     0
#define FREQUENCY   10   // times in 1 min
#define FREQUENCY_1   1
#define SUPPORT_MODULE_NUM  5

#define PROPERTY_NAME_CAR_DATA_GPS          "carlife.report.vehicle.data.car_data_gps"
#define PROPERTY_NAME_CAR_DATA_VELOCITY     "carlife.report.vehicle.data.car_data_velocity"
#define PROPERTY_NAME_CAR_DATA_GYROSCOPE    "carlife.report.vehicle.data.car_data_gyroscope"
#define PROPERTY_NAME_CAR_DATA_ACCELERATION "carlife.report.vehicle.data.car_data_acceleration"
#define PROPERTY_NAME_CAR_DATA_GEAR         "carlife.report.vehicle.data.car_data_gear"
#define PROPERTY_NAME_CAR_DATA_OIL          "carlife.report.vehicle.data.car_data_oil"

#define LAUNCH_MODE_NORMAL      0
#define LAUNCH_MODE_MAP         1
#define LAUNCH_MODE_MUSIC       2

#define INVALID_CODE            0

const int KEYCODE_MEDIA_START = 0x0000001F;
const int KEYCODE_MEDIA_STOP = 0x00000020;

using namespace android;
using namespace CCarLifeLibH; //NOLINT

enum {
    CONNECT_FAILURE,
    DISCONNECT,
    CONNECT_SUCCESS,
    APP_GO_DESKTOP,
    APP_GO_FOREGROUND,
    APP_GO_BACKGROUND,
    MD_BT_PAIR_INFO,
    BT_HFP_REQUEST,
    BT_HFP_STATUS_REQUEST,
    BT_IDENTIFY_RESULT,
    START_BT_AUTO_PAIR_REQUEST,
    TEL_STATE_CHANGE,
    CONNECT_EXCEPTION,
    MODULE_STATUS,
    ON_MEDIA_PROGRESS_CHANGED,
    ON_MEDIA_INFO_CHANGED,
    ON_MD_INFO,
    ON_TBT_INFO_CHANGED,
};

enum {
    CARLIFE_TEL_IDLE,
    CARLIFE_TEL_INCOMING,
    CARLIFE_TEL_OUTGOING,
    CARLIFE_TEL_INCALLING,
};

Mutex CarlifeVehicle::sLock;
sem_t CarlifeVehicle::mSemEvent;
sem_t CarlifeVehicle::mSemStatisticInfoEvent;
sem_t CarlifeVehicle::mSemAndroidVersionEvent;
sp<CarlifeVehicle> CarlifeVehicle::sInstance = NULL;
static bool mHasTtsInit = false;
static bool mIsSendTtsRunning = true;
static E_NAVI_STATE mNaviState = NAVI_STATUS_IDLE;
static int sdk_int = -1;

// static
sp<CarlifeVehicle> CarlifeVehicle::getInstance() {
    Mutex::Autolock lock(sLock);

    if (sInstance == NULL) {
        sInstance = new CarlifeVehicle();
    }

    return sInstance;
}

void CarlifeVehicle::clearInstance() {
    sInstance = NULL;
}

void* thread_video_heart_beat(void* argc) {
    pthread_detach(pthread_self());
    CarlifeLog::d("CarlifeVehicle::start thread_video_heart_beat!");
    struct timeval tv;
    u8 heartBeatPackage[12] = {0};
    heartBeatPackage[9] = 2;
    heartBeatPackage[11] = 2;
    CarlifeVehicle *carlifevehicle = static_cast<CarlifeVehicle *>(argc);
    while (carlifevehicle->isCarLifeConnected()) {
        gettimeofday(&tv, NULL);
        int64 timeStamp = (static_cast<int64>(tv.tv_sec)) * 1000 +
                static_cast<int64>(tv.tv_usec) / 1000;
        char *tmp = reinterpret_cast<char*>(&timeStamp);
        heartBeatPackage[4] = tmp[3] & 0x7f;
        heartBeatPackage[5] = tmp[2];
        heartBeatPackage[6] = tmp[1];
        heartBeatPackage[7] = tmp[0];
        int ret = CCarLifeLib::getInstance()->sendVideoHeartBeat(heartBeatPackage);
        usleep(1000*1000);
    }

    CarlifeLog::d("CarlifeVehicle::exit thread_video_heart_beat!");
    return NULL;
}

void CarlifeVehicle::setListener(const sp<CarlifeListener>& listener) {
    mListener = listener;
}

status_t CarlifeVehicle::setCarlifeVehicleListener(sp<CarlifeVehicleListener> listener) {
    mCarlifeVehicleListener = listener;
    return NO_ERROR;
}

void CarlifeVehicle::setHuInfo(const String8& manufacturer, const String8& model, const String8& release) {
    mManufacturer = manufacturer;
    mModel = model;
    mRelease = release;
    CarlifeLog::d("CarlifeVehicle::setHuInfo: mManufacturer:%s, mModel:%s, mRelease:%s",
                   mManufacturer.string(), mModel.string(), mRelease.string());
}

void CarlifeVehicle::notifyDisconnectErrorCode(int errorCode) {
    mErrorCode = errorCode;
    CarlifeLog::d("CarlifeVehicle::notifyDisconnectErrorCode: mErrorCode:%d", mErrorCode);
}

void CarlifeVehicle::startVideoHeartThread() {
    if (mIsCarLifeConnected && !isAOAConnect) {
        CarlifeLog::d("CarlifeVehicle::connected with eap,start MSG_VIDEO_HEARTBEAT");
        pthread_t id_thread_video_heart_beat;
        pthread_create(&id_thread_video_heart_beat, NULL,
                       thread_video_heart_beat, this);
    }
}

// static
void CarlifeVehicle::protocolVersionMatchStatusCb(
        CommonUtilH::S_PROTOCOL_VERSION_MATCH_SATUS *status) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]protocolVersionMatchStatusCb start!"
                    "protocol version matchStatus:%d", status->matchStatus);

    getInstance()->setProtocolVersionMatchStatus(status->matchStatus);
    sem_post(&CarlifeVehicle::mSemEvent);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]protocolVersionMatchStatusCb end!");
}

void CarlifeVehicle::setProtocolVersionMatchStatus(uint32_t matchStatus) {
    CarlifeLog::d("CarlifeVehicle::setProtocolVersionMatchStatus, matchStatus:%d", matchStatus);
    mMatchStatus = matchStatus;
}

uint32_t CarlifeVehicle::getProtocolVersionMatchStatus() {
    return mMatchStatus;
}

int CarlifeVehicle::getAndroidVersion() {
    return sdk_int;
}

// static
void CarlifeVehicle::mdInfoCb(S_MD_INFO *mdInfo) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]mdInfoCb start!");
    CarlifeLog::d("CarlifeVehicle::OS: %s", mdInfo->os.c_str());
    CarlifeLog::d("CarlifeVehicle::Board: %s", mdInfo->board.c_str());
    CarlifeLog::d("CarlifeVehicle::Bootloader: %s", mdInfo->bootloader.c_str());
    CarlifeLog::d("CarlifeVehicle::Brand: %s", mdInfo->brand.c_str());
    CarlifeLog::d("CarlifeVehicle::Cpu_abi: %s", mdInfo->cpu_abi.c_str());
    CarlifeLog::d("CarlifeVehicle::Cpu_abi2: %s", mdInfo->cpu_abi2.c_str());
    CarlifeLog::d("CarlifeVehicle::Device: %s", mdInfo->device.c_str());
    CarlifeLog::d("CarlifeVehicle::Display: %s", mdInfo->display.c_str());
    CarlifeLog::d("CarlifeVehicle::Fingerprint: %s", mdInfo->fingerprint.c_str());
    CarlifeLog::d("CarlifeVehicle::Hardware: %s", mdInfo->hardware.c_str());
    CarlifeLog::d("CarlifeVehicle::Host: %s", mdInfo->host.c_str());
    CarlifeLog::d("CarlifeVehicle::Cid: %s", mdInfo->cid.c_str());
    CarlifeLog::d("CarlifeVehicle::Manufacturer: %s", mdInfo->manufacturer.c_str());
    CarlifeLog::d("CarlifeVehicle::Model: %s", mdInfo->model.c_str());
    CarlifeLog::d("CarlifeVehicle::Product: %s", mdInfo->product.c_str());
    CarlifeLog::d("CarlifeVehicle::Serial: %s", mdInfo->serial.c_str());
    CarlifeLog::d("CarlifeVehicle::Codename: %s", mdInfo->codename.c_str());
    CarlifeLog::d("CarlifeVehicle::Incremental: %s", mdInfo->incremental.c_str());
    CarlifeLog::d("CarlifeVehicle::Release: %s", mdInfo->release.c_str());
    CarlifeLog::d("CarlifeVehicle::Sdk: %s", mdInfo->sdk.c_str());
    CarlifeLog::d("CarlifeVehicle::Sdk_int: %d", mdInfo->sdk_int);
    CarlifeLog::d("CarlifeVehicle::btaddress: %s", mdInfo->btaddress.c_str());

    sdk_int = mdInfo->sdk_int;
    sem_post(&CarlifeVehicle::mSemAndroidVersionEvent);
    getInstance()->notify(ON_MD_INFO, 0, 0, mdInfo);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]mdInfoCb end!");
}

// static
void CarlifeVehicle::cmdMediaInfo(S_MEDIA_INFO* info) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]cmdMediaInfo start!");
    CarlifeLog::d("CarlifeVehicle::cmdMediaInfo source= %s", info->source.c_str());
    CarlifeLog::d("CarlifeVehicle::cmdMediaInfo song= %s", info->song.c_str());
    CarlifeLog::d("CarlifeVehicle::cmdMediaInfo artist= %s", info->artist.c_str());
    CarlifeLog::d("CarlifeVehicle::cmdMediaInfo album= %s", info->album.c_str());
    CarlifeLog::d("CarlifeVehicle::cmdMediaInfo albumArt= %s", info->albumArt.c_str());
    CarlifeLog::d("CarlifeVehicle::cmdMediaInfo duration= %d", info->duration);
    CarlifeLog::d("CarlifeVehicle::cmdMediaInfo playlistNum= %d", info->playlistNum);
    CarlifeLog::d("CarlifeVehicle::cmdMediaInfo songId= %s", info->songId.c_str());
    CarlifeLog::d("CarlifeVehicle::cmdMediaInfo mode= %d", info->mode);
    getInstance()->notify(ON_MEDIA_INFO_CHANGED,
                          0,
                          0,
                          info);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]cmdMediaInfo end!");
}

// static
void CarlifeVehicle::cmdMediaProgressBar(S_MEDIA_PROGRESS_BAR *progressBar) {
    // CarlifeLog::d("CarlifeVehicle::cmdMediaInfo progressBar= %d", progressBar->progressBar);
    getInstance()->notify(ON_MEDIA_PROGRESS_CHANGED,
                          progressBar->progressBar,
                          0,
                          NULL);
}

// static 0x00010030
void CarlifeVehicle::cmdNaviNextTurnInfo(CommonUtilH::S_NAVI_NEXT_TURN_INFO* info) {
    // CarlifeLog::d("CarlifeVehicle::cmdNaviNextTurnInfo roadName= %s", info->roadName.c_str());
    // CarlifeLog::d("CarlifeVehicle::cmdNaviNextTurnInfo action= %d", info->action);
    // CarlifeLog::d("CarlifeVehicle::cmdNaviNextTurnInfo nextTurn= %d", info->nextTurn);
    // CarlifeLog::d("CarlifeVehicle::cmdNaviNextTurnInfo totalDistance= %d", info->totalDistance);
    // CarlifeLog::d("CarlifeVehicle::cmdNaviNextTurnInfo remainDistance= %d", info->remainDistance);
    // CarlifeLog::d("CarlifeVehicle::cmdNaviNextTurnInfo time= %d", info->time);
    getInstance()->notify(ON_TBT_INFO_CHANGED, 0, 0, info);
}

// static 0x00010044
void CarlifeVehicle::cmdCarLifeDataSubscribeDoneCb(CommonUtilH::S_SUBSCRIBE_MOBILE_CARLIFE_INFO_LIST* info) {
    S_SUBSCRIBE_MOBILE_CARLIFE_INFO_LIST* pList = new S_SUBSCRIBE_MOBILE_CARLIFE_INFO_LIST;
    if (pList != NULL) {
        memset(pList, 0, sizeof(S_SUBSCRIBE_MOBILE_CARLIFE_INFO_LIST));
        if (pList->pMobileCarLifeInfo == NULL) {
            pList->pMobileCarLifeInfo = new S_MOBILE_CARLIFE_INFO;
            if (pList->pMobileCarLifeInfo != NULL) {
                memset(pList->pMobileCarLifeInfo, 0, sizeof(S_MOBILE_CARLIFE_INFO));
            }
        }
    }
    if ((pList != NULL) && (pList->pMobileCarLifeInfo != NULL)) {
        pList->cnt = info->cnt;
        pList->pMobileCarLifeInfo->frequency = info->pMobileCarLifeInfo->frequency;
        pList->pMobileCarLifeInfo->moduleID = info->pMobileCarLifeInfo->moduleID;
        pList->pMobileCarLifeInfo->supportFlag = info->pMobileCarLifeInfo->supportFlag;
        pList->pMobileCarLifeInfo->pNext = info->pMobileCarLifeInfo->pNext;
        // CarlifeLog::d("CarlifeVehicle::cmdClDataSubscribeDoneCb fre = %d" + info->pMobileCarLifeInfo->frequency);
        // CarlifeLog::d("CarlifeVehicle::cmdClDataSubscribeDoneCb id = %d" + info->pMobileCarLifeInfo->moduleID);
        // CarlifeLog::d("CarlifeVehicle::cmdClDataSubscribeDoneCb flg = %d" + info->pMobileCarLifeInfo->supportFlag);
        CCarLifeLib::getInstance()->cmdCarLifeDataSubscribeStart(pList);
    }

    if (pList != NULL) {
        if (pList->pMobileCarLifeInfo != NULL) {
            delete pList->pMobileCarLifeInfo;
            pList->pMobileCarLifeInfo = NULL;
        }
        delete pList;
        pList = NULL;
    }
}

// static
void CarlifeVehicle::mdAuthenResultCb(CommonUtilH::S_MD_AUTHEN_RESULT *result) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]mdAuthenResultCb start!"
                    ", result:%d", result->authenResult);
    getInstance()->setAuthenResult(result->authenResult);
    sem_post(&CarlifeVehicle::mSemStatisticInfoEvent);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]mdAuthenResultCb end!");
}

void CarlifeVehicle::setAuthenResult(bool result) {
    CarlifeLog::d("CarlifeVehicle::setAuthenResult, result:%d", result);
    mAuthenResult = result;
}

bool CarlifeVehicle::getAuthenResult() {
    return mAuthenResult;
}

static S_FEATURE_CONFIG g_featureList[] = {
    {"VOICE_MIC", 0, NULL},                 // USE_VEHICLE_MIC
    {"VOICE_WAKEUP", 0, NULL},              // DISABLE
    {"BLUETOOTH_AUTO_PAIR", 0, NULL},       // DISABLE
    {"BLUETOOTH_INTERNAL_UI", 0, NULL},     // DISABLE CarLife INTERNAL BT PHONE
    {"FOCUS_UI", 1, NULL},                  // DISABLE
    {"MEDIA_SAMPLE_RATE", 0, NULL},         // ORIGINAL_SAMPLE_RATE
    {"AUDIO_TRANSMISSION_MODE", 0, NULL},   // INDEPENDENT_CHANNEL_MODE
};

// static
void CarlifeVehicle::featureConfigRequestCb() {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]featureConfigRequestCb start!");
    S_FEATURE_CONFIG_LIST mFeatureList;

    mFeatureList.cnt = 0;
    mFeatureList.pFeatureConfig = NULL;

    for (int index = 0; index < sizeof(g_featureList) / sizeof(g_featureList[0]);
             index++) {
        CarlifeLog::d("CarlifeVehicle::Add feature key %s value %d", g_featureList[index].key.c_str(),
              g_featureList[index].value);
        mFeatureList.cnt++;
        g_featureList[index].pNext = mFeatureList.pFeatureConfig;
        mFeatureList.pFeatureConfig = &g_featureList[index];
    }

    if (CCarLifeLib::getInstance()->cmdFeatureConfigResponse(&mFeatureList) != 0) {
        CarlifeLog::d("CarlifeVehicle::Can't set feature list to the phone");
    }
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]featureConfigRequestCb end!");
}

// static
void CarlifeVehicle::goToDesktopCb() {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]goToDesktopCb start!");
    getInstance()->notify(APP_GO_DESKTOP, 0, 0, NULL);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]goToDesktopCb end!");
}

// static
void CarlifeVehicle::foregroundCb() {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]foregroundCb start!");
    getInstance()->notify(APP_GO_FOREGROUND, 0, 0, NULL);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]foregroundCb end!");
}

// static
void CarlifeVehicle::backgroundCb() {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]backgroundCb start!");
    getInstance()->notify(APP_GO_BACKGROUND, 0, 0, NULL);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]backgroundCb end!");
}

// static
void CarlifeVehicle::moduleStatusListCb(
        CommonUtilH::S_MODULE_STATUS_LIST_MOBILE *moduleStatusList) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]moduleStatusListCb start!"
                    ", cnt:%d", moduleStatusList->cnt);
    getInstance()->notify(MODULE_STATUS, -1, -1, moduleStatusList);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]moduleStatusListCb end!");
}

// static
void CarlifeVehicle::mdBTPairInfroCb(CommonUtilH::S_BT_PAIR_INFO* status) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]mdBTPairInfroCb start!");
    getInstance()->notify(MD_BT_PAIR_INFO, 0, 0, status);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]mdBTPairInfroCb end!");
}

// static
void CarlifeVehicle::btHfpRequestCb(CommonUtilH::S_BT_HFP_REQUEST* status) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]btHfpRequestCb start!");
    getInstance()->notify(BT_HFP_REQUEST, 0, 0, status);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]btHfpRequestCb end!");
}

// static
void CarlifeVehicle::btHfpStatusRequestCb(CommonUtilH::S_BT_HFP_STATUS_REQUEST* status) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]btHfpStatusRequestCb start!");
    getInstance()->notify(BT_HFP_STATUS_REQUEST, 0, 0, status);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]btHfpStatusRequestCb end!");
}

// static
void CarlifeVehicle::btIdentifyResultCb(CommonUtilH::S_BT_INDENTIFY_RESULT_IND* status) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]btIdentifyResultCb start!");
    getInstance()->notify(BT_IDENTIFY_RESULT, 0, 0, status);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]btIdentifyResultCb end!");
}

// static
void CarlifeVehicle::startBtAutoPairRequestCb(CommonUtilH::S_BT_START_PAIR_REQ* status) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]startBtAutoPairRequestCb start!");
    getInstance()->notify(START_BT_AUTO_PAIR_REQUEST, 0, 0, status);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]startBtAutoPairRequestCb end!");
}

// static
void CarlifeVehicle::ttsInitCb(CommonUtilH::S_AUDIO_INIT_PARAMETER *param) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]ttsInitCb start!");
    mHasTtsInit = true;
    if (mNaviState == NAVI_STATUS_RUNNING && mIsSendTtsRunning == true) {
        CarlifeLog::d("CarlifeVehicle::tts send module state!");
        mIsSendTtsRunning = false;
        CommonUtilH::S_MODULE_STATUS_LIST_MOBILE moduleStatusList;
        CommonUtilH::S_MODULE_STATUS_MOBILE moduleStatus;
        moduleStatusList.cnt = 1;
        moduleStatus.moduleID = CARLIFE_NAVI_MODULE_ID;
        moduleStatus.statusID = MUSIC_STATUS_RUNNING;
        moduleStatus.next = NULL;
        moduleStatusList.moduleStatus = &moduleStatus;
        getInstance()->notify(MODULE_STATUS, -1, -1, &moduleStatusList);
    }
    TTSTrack::getSingleton()->ttsInit(param);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]ttsInitCb end!");
}

void CarlifeVehicle::ttsStopCb() {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]ttsStopCb start!");
    mHasTtsInit = false;
    TTSTrack::getSingleton()->ttsStop();
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]ttsStopCb end!");
}




void cmdCarDataSubscribeCb(S_VEHICLE_INFO_LIST*) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]cmdCarDataSubscribeCb start!");
    S_VEHICLE_INFO_LIST vehicleInfoList;

    S_VEHICLE_INFO gearInfo;
    S_VEHICLE_INFO gpsInfo;
    S_VEHICLE_INFO velocityInfo;
    S_VEHICLE_INFO accelerationInfo;
    S_VEHICLE_INFO gyroscopeInfo;

    vehicleInfoList.cnt = SUPPORT_MODULE_NUM;
    vehicleInfoList.pVehicleInfo = &gearInfo;

    gearInfo.moduleID = CAR_DATA_GEAR;
    gearInfo.flag = SUPPORT;
    gearInfo.frequency = FREQUENCY_1;
    gearInfo.pNext = &gpsInfo;

    gpsInfo.moduleID = CAR_DATA_GPS;
    gpsInfo.flag = SUPPORT;
    gpsInfo.frequency = FREQUENCY_1;
    gpsInfo.pNext = &velocityInfo;

    velocityInfo.moduleID = CAR_DATA_VELOCITY;
    velocityInfo.flag = SUPPORT;
    velocityInfo.frequency = FREQUENCY;
    velocityInfo.pNext = &accelerationInfo;

    accelerationInfo.moduleID = CAR_DATA_ACCELERATION;
    accelerationInfo.flag = SUPPORT;
    accelerationInfo.frequency = FREQUENCY;
    accelerationInfo.pNext = &gyroscopeInfo;

    gyroscopeInfo.moduleID = CAR_DATA_GYROSCOPE;
    gyroscopeInfo.flag = SUPPORT;
    gyroscopeInfo.frequency = FREQUENCY;
    gyroscopeInfo.pNext = NULL;

    int ret = CCarLifeLib::getInstance()->cmdCarDataSubscribeDone(&vehicleInfoList);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]cmdCarDataSubscribeDone end! ret[%d]", ret);
}

void cmdCarDataSubscribeStartCb(S_VEHICLE_INFO* vehicleInfo) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]cmdCarDataSubscribeStartCb start!");
    if (vehicleInfo == NULL) {
        CarlifeLog::d("CarlifeVehicle::vehicleInfo is NULL in cmdCarDataSubscribeStartCb");
    } else {
        CarlifeLog::d("CarlifeVehicle::vehicleInfo in cmdCarDataSubscribeStartCb[%d][%d][%d]",
                vehicleInfo->moduleID, vehicleInfo->flag, vehicleInfo->frequency);
        switch (vehicleInfo->moduleID) {
            case CAR_DATA_GPS:
                property_set(PROPERTY_NAME_CAR_DATA_GPS, "1");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb PROPERTY_NAME_CAR_DATA_GPS set to 1");
                break;
            case CAR_DATA_VELOCITY:
                property_set(PROPERTY_NAME_CAR_DATA_VELOCITY, "1");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb PROPERTY_NAME_CAR_DATA_VELOCITY set to 1");
                break;
            case CAR_DATA_GYROSCOPE:
                property_set(PROPERTY_NAME_CAR_DATA_GYROSCOPE, "1");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb PROPERTY_NAME_CAR_DATA_GYROSCOPE set to 1");
                break;
            case CAR_DATA_ACCELERATION:
                property_set(PROPERTY_NAME_CAR_DATA_ACCELERATION, "1");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb "
                                "PROPERTY_NAME_CAR_DATA_ACCELERATION set to 1");
                break;
            case CAR_DATA_GEAR:
                property_set(PROPERTY_NAME_CAR_DATA_GEAR, "1");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb PROPERTY_NAME_CAR_DATA_GEAR set to 1");
                break;
            case CAR_DATA_OIL:
                property_set(PROPERTY_NAME_CAR_DATA_OIL, "1");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb PROPERTY_NAME_CAR_DATA_OIL set to 1");
                break;
            default:
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb error moduleID");
                break;
        }
    }
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]cmdCarDataSubscribeStartCb end!");
}

void cmdCarDataSubscribeStopCb(S_VEHICLE_INFO* vehicleInfo) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]cmdCarDataSubscribeStopCb start!");
    if (vehicleInfo == NULL) {
        CarlifeLog::d("CarlifeVehicle::vehicleInfo is NULL in cmdCarDataSubscribeStopCb");
    } else {
        CarlifeLog::d("CarlifeVehicle::vehicleInfo in cmdCarDataSubscribeStopCb[%d][%d][%d]",
              vehicleInfo->moduleID, vehicleInfo->flag, vehicleInfo->frequency);
        switch (vehicleInfo->moduleID) {
            case CAR_DATA_GPS:
                property_set(PROPERTY_NAME_CAR_DATA_GPS, "0");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb PROPERTY_NAME_CAR_DATA_GPS set to 0");
                break;
            case CAR_DATA_VELOCITY:
                property_set(PROPERTY_NAME_CAR_DATA_VELOCITY, "0");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb PROPERTY_NAME_CAR_DATA_VELOCITY set to 0");
                break;
            case CAR_DATA_GYROSCOPE:
                property_set(PROPERTY_NAME_CAR_DATA_GYROSCOPE, "0");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb PROPERTY_NAME_CAR_DATA_GYROSCOPE set to 0");
                break;
            case CAR_DATA_ACCELERATION:
                property_set(PROPERTY_NAME_CAR_DATA_ACCELERATION, "0");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb "
                                "PROPERTY_NAME_CAR_DATA_ACCELERATION set to 0");
                break;
            case CAR_DATA_GEAR:
                property_set(PROPERTY_NAME_CAR_DATA_GEAR, "0");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb PROPERTY_NAME_CAR_DATA_GEAR set to 0");
                break;
            case CAR_DATA_OIL:
                property_set(PROPERTY_NAME_CAR_DATA_OIL, "0");
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb PROPERTY_NAME_CAR_DATA_OIL set to 0");
                break;
            default:
                CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStartCb error moduleID");
                break;
        }
    }
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]cmdCarDataSubscribeStopCb end!");

    // property_set(PROPERTY_NAME, "0");
    // CarlifeLog::d("CarlifeVehicle::cmdCarDataSubscribeStopCb PROPERTY_NAME set to 0");
}
// static
/*void CarlifeVehicle::telStateChangeIncomingCb() {
    CarlifeLog::d("CarlifeVehicle::telStateChangeIncomingCb");
    getInstance()->notify(TEL_STATE_CHANGE, CARLIFE_TEL_INCOMING, 0, NULL);
}*/

// static
/*void CarlifeVehicle::telStateChangeOutGoingCb() {
    CarlifeLog::d("CarlifeVehicle::telStateChangeOutGoingCb");
    getInstance()->notify(TEL_STATE_CHANGE, CARLIFE_TEL_OUTGOING, 0, NULL);
}*/

// static
/*void CarlifeVehicle::telStateChangeIdleCb() {
    CarlifeLog::d("CarlifeVehicle::telStateChangeIdleCb");
    getInstance()->notify(TEL_STATE_CHANGE, CARLIFE_TEL_IDLE, 0, NULL);

}*/

// static
/*void CarlifeVehicle::telStateChangeInCallingCb() {
    CarlifeLog::d("CarlifeVehicle::telStateChangeInCallingCb");
    getInstance()->notify(TEL_STATE_CHANGE, CARLIFE_TEL_INCALLING, 0, NULL);
}*/

// static
void CarlifeVehicle::connectExceptionCb(CommonUtilH::S_CONNECTION_EXCEPTION* exception) {
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]connectExceptionCb start!");
    getInstance()->notify(CONNECT_EXCEPTION, 0, 0, exception);
    CarlifeLog::d("CarlifeVehicle::[CCarLifeLibCB]connectExceptionCb end!");
}

CarlifeVehicle::CarlifeVehicle() {
    mCmdThreadStop      = false;
    mCmdThread          = -1;
    mMatchStatus        = -1;
    mAuthenResult       = false;
    isAOAConnect        = false;
    sdk_int             = -1;
    mHasTtsInit         = false;
    mNaviState          = NAVI_STATUS_IDLE;
    mListener           = NULL;
    mIsCarLifeConnected     = false;
    mErrorCode          = INVALID_CODE;
}

CarlifeVehicle::~CarlifeVehicle() {
    CarlifeLog::d("CarlifeVehicle::~CarlifeVehicle");

    mCmdThreadStop  = false;
    mCmdThread      = -1;
    mMatchStatus    = -1;
    isAOAConnect    = false;
    sdk_int         = -1;
    mAuthenResult   = false;
    mIsCarLifeConnected     = false;
    sem_destroy(&CarlifeVehicle::mSemEvent);
    sem_destroy(&CarlifeVehicle::mSemStatisticInfoEvent);
    sem_destroy(&CarlifeVehicle::mSemAndroidVersionEvent);
}

status_t CarlifeVehicle::connect(const String8& mIp) {
    CarlifeLog::d("CarlifeVehicle::connect connect, mIp:%s, isEmpty:%d", mIp.string(), mIp.isEmpty());

    int ret = -1;
    int reTryTimes = 0;
    mErrorCode = INVALID_CODE;

    sem_init(&CarlifeVehicle::mSemEvent, 0, 0);
    sem_init(&CarlifeVehicle::mSemStatisticInfoEvent, 0, 0);
    sem_init(&CarlifeVehicle::mSemAndroidVersionEvent, 0, 0);

    CCarLifeLib::getInstance()->carLifeLibInit();

    if (mIp == "AOA") {
        isAOAConnect = true;
        ret = CCarLifeLib::getInstance()->connectionSetup(CARLIFE_CONNECT_TYPE_AOA);
        CarlifeLog::d("CarlifeVehicle::call connectionSetup() AOA");
    } else if (mIp == "EAP") {
        isAOAConnect = false;
        ret = CCarLifeLib::getInstance()->connectionSetup(CARLIFE_CONNECT_TYPE_EAP);
        CarlifeLog::d("CarlifeVehicle::call connectionSetup() EAP");
    } else {
        CarlifeLog::d("CarlifeVehicle::call connectionSetup() with error mIp[%s]", mIp.string());
    }

    // if (mIp == "usbmuxd") {
    //     CarlifeLog::d("CarlifeVehicle::call connectionSetup() usbmuxd");
    //     ret = CCarLifeLib::getInstance()->connectionSetup(
    //        CARLIFE_CONNECT_TYPE_USBMUXD);
    // } else if (mIp == "AOA") {
    //     isAOAConnect = true;
    //     CarlifeLog::d("CarlifeVehicle::call connectionSetup() AOA");
    //     ret = CCarLifeLib::getInstance()->connectionSetup(
    //         CARLIFE_CONNECT_TYPE_AOA);
    // } else if (strstr(mIp, "172.") != NULL || strstr(mIp, "192.") != NULL) {
    //     CarlifeLog::d("CarlifeVehicle::call connectionSetup() wifi");
    //     ret = CCarLifeLib::getInstance()->connectionSetup(mIp.string());
    // } else {
    //     CarlifeLog::d("CarlifeVehicle::call execSocketForward() adb %s ", mIp.string());
    //     if (CCarLifeLib::getInstance()->execSocketForward(mIp.string())) {
    //         CarlifeLog::d("CarlifeVehicle::call connectionSetup() adb");
    //         ret = CCarLifeLib::getInstance()->connectionSetup();
    //     } else {
    //         CarlifeLog::d("CarlifeVehicle::execSocketForward() failed");
    //     }
    // }

    CarlifeLog::d("CarlifeVehicle::connectionSetup(%s), ret:%d", mIp.string(), ret);
    if (ret != 0) {
        return ret;
    }
    mIsCarLifeConnected = true;
    return ret;
}

#define PROTOCOL_NEGOTIATION_TIMEOUT_ERROR          -1
#define PROTOCOL_NEGOTIATION_VERSION_NOT_MATCH      -2
#define PROTOCOL_NEGOTIATION_AUTHEN_FAILED          -3
#define PROTOCOL_NEGOTIATION_LOWER_THAN_ANDROID_5   -4



status_t CarlifeVehicle::startProtocolNegotiation(const String8& cuid) {
    CarlifeLog::d("CarlifeVehicle::startProtocolNegotiation mErrorCode:%d", mErrorCode);
    S_HU_PROTOCOL_VERSION mPtotocolVersion = {1, 0};
    struct timespec ts;
    int time = 20;
    int ret = -1;

    while (time > 0 && mErrorCode == INVALID_CODE) {
        ret = CCarLifeLib::getInstance()->cmdHUProtoclVersion(&mPtotocolVersion);
        CarlifeLog::d("CarlifeVehicle::start send cmdHUProtoclVersion ret:%d", ret);
        time--;
        ret = clock_gettime(CLOCK_REALTIME, &ts);
        ts.tv_sec += 1;
        ret = sem_timedwait(&CarlifeVehicle::mSemEvent, &ts);
        if (ret == 0 || !mIsCarLifeConnected) {
            CarlifeLog::w("CarlifeVehicle::send the HU PtotocolVersion "
                        "break mIsCarLifeConnected[%d]", mIsCarLifeConnected);
            break;
        }
        CarlifeLog::w("CarlifeVehicle::send the HU PtotocolVersion failed and try again, time:%d, ret:%d, errno:%d, %s",
                time, ret, errno, strerror(errno));
    }

    if (ret != 0) {
        CarlifeLog::e("CarlifeVehicle::geting the mVersionMatch of mobile device timeout");
        return PROTOCOL_NEGOTIATION_TIMEOUT_ERROR;
    }

    if (getProtocolVersionMatchStatus() != 1) {
        CarlifeLog::e("CarlifeVehicle::carlife protocol version not match");
        return PROTOCOL_NEGOTIATION_VERSION_NOT_MATCH;
    }

    // CmdRet cmdResult;
    // memset(&cmdResult, 0, sizeof(cmdResult));
    // CVirtualShell::getInstance()->doCmdWithResult(LIST_PRODUCT_VERSION_CMD, &cmdResult);
    // CarlifeLog::d("CarlifeVehicle::product ota version is :%s", cmdResult.data);

    // Send statistics info of HU to the phone
    CarlifeLog::d("CarlifeVehicle::startProtocolNegotiation, send statistics info");
    S_STATISTICS_INFO mStatisticsInfo;
    mStatisticsInfo.cuid = cuid.string();
    mStatisticsInfo.versionName = CARLIFE_HU_INFO_VERSION_NAME;
    mStatisticsInfo.versionCode = CARLIFE_HU_INFO_VERSION_CODE;
    mStatisticsInfo.channel = CARLIFE_HU_INFO_CHANNEL_M4_ED;
    // if (strstr(reinterpret_cast<char *>(&cmdResult.data), "A06") != NULL) {
    //     mStatisticsInfo.channel = CARLIFE_HU_INFO_CHANNEL_A06;
    //     CarlifeLog::d("CarlifeVehicle::startProtocolNegotiation, send channel is A06");
    // } else if (strstr(reinterpret_cast<char *>(&cmdResult.data), "A10") != NULL) {
    //     mStatisticsInfo.channel = CARLIFE_HU_INFO_CHANNEL_A10;
    // } else if (strstr(reinterpret_cast<char *>(&cmdResult.data), "A32") != NULL) {
    //     mStatisticsInfo.channel = CARLIFE_HU_INFO_CHANNEL_A32;
    // } else if (strstr(reinterpret_cast<char *>(&cmdResult.data), "A5H") != NULL) {
    //     mStatisticsInfo.channel = CARLIFE_HU_INFO_CHANNEL_A5H;
    // } else if (strstr(reinterpret_cast<char *>(&cmdResult.data), "A16") != NULL) {
    //     mStatisticsInfo.channel = CARLIFE_HU_INFO_CHANNEL_A16;
    // } else {
    //     mStatisticsInfo.channel = CARLIFE_HU_INFO_CHANNEL_A06;
    //     CarlifeLog::d("CarlifeVehicle::mStatisticsInfo.channel is invalid!");
    // }
    mStatisticsInfo.connectCount = 0;
    mStatisticsInfo.connectSuccessCount = 1;
    mStatisticsInfo.connectTime = CARLIFE_HU_INFO_DEFAULT_CONNECTING_TIME;
    mStatisticsInfo.crashLog = "";

    time = 3;
    while (time > 0) {
        ret = CCarLifeLib::getInstance()->cmdStatisticInfo(&mStatisticsInfo);
        CarlifeLog::d("CarlifeVehicle::send the statisticInfo, ret:%d wait mSemStatisticInfoEvent", ret);
        time--;
        ret = clock_gettime(CLOCK_REALTIME, &ts);
        ts.tv_sec += 1;
        ret = sem_timedwait(&CarlifeVehicle::mSemStatisticInfoEvent, &ts);
        if (ret == 0 || !mIsCarLifeConnected) {
            CarlifeLog::w("CarlifeVehicle::send the statisticInfo break ret[%d],mIsCarLifeConnected[%d]",
                    ret, mIsCarLifeConnected);
            break;
        }

        CarlifeLog::w("CarlifeVehicle::send the statisticInfo failed and try again, time:%d, ret:%d, errno:%d, %s",
                time, ret, errno, strerror(errno));
    }

    if (ret != 0) {
        CarlifeLog::e("CarlifeVehicle::get authen result timeout");
        return PROTOCOL_NEGOTIATION_TIMEOUT_ERROR;
    }

    if (getAuthenResult() != true) {
        CarlifeLog::e("CarlifeVehicle::mobile device authen result failed");
        return PROTOCOL_NEGOTIATION_AUTHEN_FAILED;
    }

    // <------------wait the version of android from device, start
    if (isAOAConnect) {
        ret = clock_gettime(CLOCK_REALTIME, &ts);
        ts.tv_sec += 1;
        ret = sem_timedwait(&CarlifeVehicle::mSemAndroidVersionEvent, &ts);
        if (ret != 0) {
            CarlifeLog::e("CarlifeVehicle::get android version timeout");
            return PROTOCOL_NEGOTIATION_TIMEOUT_ERROR;
        }

        int androidVersion = getAndroidVersion();
        if (androidVersion != -1 && androidVersion < 21) {
            CarlifeLog::e("CarlifeVehicle::android version lower than 5.0(sdk21) return false");
            return PROTOCOL_NEGOTIATION_LOWER_THAN_ANDROID_5;
        }
    }
    // <------------wait the version of android from device, end

    CarlifeLog::d("CarlifeVehicle::startProtocolNegotiation, send HU info");
    // Send info of HU to the phone
    // TODO!!
    S_HU_INFO mHUInfo;
    mHUInfo.os = "Android 8.0.1 arm64";
    mHUInfo.board = "IMX6";
    mHUInfo.bootloader = "TS-Boot";
    mHUInfo.brand = "Legend";
    mHUInfo.cpu_abi = "armeabi-v7a";
    mHUInfo.cpu_abi2 = "armeabi";
    mHUInfo.device = "GAC";
    mHUInfo.display = "LCD";
    mHUInfo.fingerprint = "Legend";
    mHUInfo.hardware = "H002.cde";
    mHUInfo.host = "Android";
    mHUInfo.cid = "GAC Legend";
    mHUInfo.manufacturer = mManufacturer.string();
    mHUInfo.model = mModel.string();
    mHUInfo.product = "GAC";
    mHUInfo.serial = "0000000000";
    mHUInfo.codename = "C++";
    mHUInfo.incremental = "Plus";
    mHUInfo.release = mRelease.string();
    mHUInfo.sdk = "4.4.2";
    mHUInfo.sdk_int = 19;
    mHUInfo.token = "GAC";

    ret = CCarLifeLib::getInstance()->cmdHUInfro(&mHUInfo);
    CarlifeLog::d("CarlifeVehicle::send the info of HU to phone, ret:%d", ret);
    CarlifeLog::d("CarlifeVehicle::startProtocolNegotiation end");
    return ret;
}

status_t CarlifeVehicle::disconnect() {
    CarlifeLog::d("CarlifeVehicle::disconnect start");
    if (mIsCarLifeConnected == false) {
        CarlifeLog::d("CarlifeVehicle::mIsCarLifeConnected == false disconnect end");
        return NO_ERROR;
    }
    status_t ret    = NO_ERROR;
    mCmdThreadStop  = true;
    mMatchStatus    = -1;
    sdk_int         = -1;
    isAOAConnect    = false;
    mAuthenResult   = false;
    mListener       = NULL;

    CCarLifeLib::getInstance()->connectionDisconnect();

    ret = pthread_join(mCmdThread, NULL);
    mCmdThread = -1;

    if (mListener != NULL) {
        mListener.clear();
        mListener = NULL;
    }
    sInstance.clear();
    sInstance = NULL;
    mIsCarLifeConnected = false;
    CarlifeLog::d("CarlifeVehicle::disconnect end");
    return ret;
}

bool CarlifeVehicle::isCarLifeConnected() {
    return mIsCarLifeConnected;
}

void CarlifeVehicle::disconnectCarlifeLib() {
    CarlifeLog::d("CarlifeVehicle::disconnectCarlifeLib");
    // CCarLifeLib::getInstance()->disconnect();
}

status_t CarlifeVehicle::sendTouchEvent(int action, int x, int y) {
    S_TOUCH_ACTION touchAction;

    touchAction.action = action;
    touchAction.x = x;
    touchAction.y = y;

    int ret = CCarLifeLib::getInstance()->ctrlTouchAction(&touchAction);

    if (ret != 0) {
        CarlifeLog::d("CarlifeVehicle::CarlifeVehicle]sendTouchEvent , ret : %d", ret);
    }

    return ret;
}

status_t CarlifeVehicle::stopCarlifeNavi(int state) {
    CarlifeLog::d("CarlifeVehicle::stopCarlifeNavi, state:%d", state);
    S_MODULE_STATUS_CONTROL control;
    control.moduleID = CARLIFE_NAVI_MODULE_ID;
    control.statusID = state;
    int ret = CCarLifeLib::getInstance()->cmdModuleControl(&control);

    return ret;
}

status_t CarlifeVehicle::sendKeyEvent(int keyCode) {
    if (keyCode == KEYCODE_MEDIA_START || keyCode == KEYCODE_MEDIA_STOP) {
        S_MODULE_STATUS_CONTROL control;
        if (keyCode == KEYCODE_MEDIA_START) {
            control.moduleID = CARLIFE_MUSIC_MODULE_ID;
            control.statusID = MUSIC_STATUS_RUNNING;
        } else {
            control.moduleID = CARLIFE_MUSIC_MODULE_ID;
            control.statusID = MUSIC_STATUS_IDLE;
        }
        CarlifeLog::d("CarlifeVehicle::sendKeyCmd, statusID:%d", control.statusID);
        return CCarLifeLib::getInstance()->cmdModuleControl(&control);
    }
    S_TOUCH_CAR_HARD_KEY_CODE touchCarHardKeyCode;
    touchCarHardKeyCode.keycode = keyCode;

    int ret = CCarLifeLib::getInstance()->ctrlTouchCarHardKeyCode(&touchCarHardKeyCode);
    CarlifeLog::d("CarlifeVehicle::sendKeyEvent, keyCode:0x%08x ret[%d]", keyCode, ret);
    return ret;
}

status_t CarlifeVehicle::sendVehicleGear(int gear) {
    S_GEAR_INFO gearInfo;
    gearInfo.gear = gear;
    int ret = CCarLifeLib::getInstance()->cmdCarDataGear(&gearInfo);

        // CarlifeLog::d("CarlifeVehicle::sendVehicleGear\n" \
        // "    gear[%ld]\n" \
        // "ret[%d]" \
        // ,
        // gear,
        // ret);
    return ret;
}

status_t CarlifeVehicle::sendVehicleGPS(
    int antennaState,
    int latitude,
    int longitude,
    int altitude,
    int speed,
    int heading,
    int pdop,
    int satsUsed,
    int statsVisible
) {
    S_CAR_GPS gps;
    memset(&gps, 0, sizeof(S_CAR_GPS));
    gps.antennaState = antennaState;
    gps.latitude = latitude;
    gps.longitude = longitude;
    gps.height = altitude;
    gps.speed = speed;
    gps.heading = heading;
    gps.pdop = pdop;
    gps.satsUsed = satsUsed;
    gps.satsVisible = statsVisible;

    struct timeval tv;
    gettimeofday(&tv, NULL);
    int64 timeStamp = (static_cast<int64>(tv.tv_sec)) * 1000 +
            static_cast<int64>(tv.tv_usec) / 1000;
    gps.timeStamp = timeStamp;

    int ret = CCarLifeLib::getInstance()->cmdCarGPS(&gps);
    // CarlifeLog::d("CarlifeVehicle::sendVehicleGPS\n" \
    //           "    antennaState[%d]\n" \
    //           "    latitude[%d]\n" \
    //           "    longitude[%d]\n" \
    //           "    altitude[%d]\n" \
    //           "    speed[%d]\n" \
    //           "    heading[%d]\n" \
    //           "    pdop[%d]\n" \
    //           "    satsUsed[%d]\n" \
    //           "    statsVisible[%d]\n" \
    //           "    timeStamp[%ld]\n" \
    //           "ret[%d]" \
    //           ,
    //           antennaState,
    //           latitude,
    //           longitude,
    //           altitude,
    //           speed,
    //           heading,
    //           pdop,
    //           satsUsed,
    //           statsVisible,
    //           timeStamp,
    //           ret);
    return ret;
}

status_t CarlifeVehicle::sendVehicleVelocity(int velocity) {
    S_CAR_VELOCITY carVelocity;
    carVelocity.speed = velocity;

    struct timeval tv;
    gettimeofday(&tv, NULL);
    int64 timeStamp = (static_cast<int64>(tv.tv_sec)) * 1000 +
            static_cast<int64>(tv.tv_usec) / 1000;
    carVelocity.timeStamp = timeStamp;

    int ret = CCarLifeLib::getInstance()->cmdCarVelocity(&carVelocity);

    // CarlifeLog::d("CarlifeVehicle::sendVehicleVelocity\n"    \
    //           "    velocity[%d]\n"   \
    //           "    timeStamp[%ld]\n" \
    //           "ret[%d]" \
    //           ,
    //           velocity,
    //           timeStamp,
    //           ret);
    return ret;
}

status_t CarlifeVehicle::sendVehicleAcceleration(
    float accelerationX,
    float accelerationY,
    float accelerationZ
) {
    S_CAR_ACCELERATION acceleration;
    acceleration.accX = accelerationX;
    acceleration.accY = accelerationY;
    acceleration.accZ = accelerationZ;

    struct timeval tv;
    gettimeofday(&tv, NULL);
    int64 timeStamp = (static_cast<int64>(tv.tv_sec)) * 1000 +
            static_cast<int64>(tv.tv_usec) / 1000;
    acceleration.timeStamp = timeStamp;

    int ret = CCarLifeLib::getInstance()->cmdCarAcceleration(&acceleration);

    // CarlifeLog::d("CarlifeVehicle::sendVehicleAcceleration\n"    \
    //       "    accelerationX[%f]\n"   \
    //       "    accelerationY[%f]\n"   \
    //       "    accelerationZ[%f]\n"   \
    //       "    timeStamp[%ld]\n" \
    //       "ret[%d]" \
    //       ,
    //       accelerationX,
    //       accelerationY,
    //       accelerationZ,
    //       timeStamp,
    //       ret);
    return ret;
}

status_t CarlifeVehicle::sendVehicleGyroscope(
    int gyroType,
    float gyroX,
    float gyroY,
    float gyroZ
) {
    S_CAR_GYROSCOPE cyro;
    cyro.gyroType = gyroType;
    cyro.gyroX = gyroX;
    cyro.gyroY = gyroY;
    cyro.gyroZ = gyroZ;

    struct timeval tv;
    gettimeofday(&tv, NULL);
    int64 timeStamp = (static_cast<int64>(tv.tv_sec)) * 1000 +
            static_cast<int64>(tv.tv_usec) / 1000;
    cyro.timeStamp = timeStamp;

    int ret = CCarLifeLib::getInstance()->cmdCarGyroscope(&cyro);

    // CarlifeLog::d("CarlifeVehicle::sendVehicleGyroscope\n"    \
    //       "    gyroType[%d]\n"   \
    //       "    gyroX[%f]\n"   \
    //       "    gyroY[%f]\n"   \
    //       "    gyroZ[%f]\n"   \
    //       "    timeStamp[%ld]\n" \
    //       "ret[%d]" \
    //       ,
    //       gyroType,
    //       gyroX,
    //       gyroY,
    //       gyroZ,
    //       timeStamp,
    //       ret);
    return ret;
}

status_t CarlifeVehicle::sendVehicleOil(
    int level,
    int range,
    bool lowFullWarning
) {
    S_CAR_OIL oil;
    oil.level = level;
    oil.range = range;
    oil.lowFullWarning = lowFullWarning;

    int ret = CCarLifeLib::getInstance()->cmdCarOil(&oil);
    CarlifeLog::d("CarlifeVehicle::sendVehicleOil\n"
        "    level[%d]\n"
        "    range[%d]\n"
        "    lowFullWarning[%d]\n"
        "ret[%d]"
        ,
        level,
        range,
        lowFullWarning,
        ret);
    return ret;
}

status_t CarlifeVehicle::resetUsbDevice(String8& name) {
    const char *deviceName = name.string();
    CarlifeLog::d("CarlifeVehicle::resetUsbDevice  name:%s",  deviceName);
    int fd = open(deviceName, O_WRONLY);
    if (fd < 0) {
        CarlifeLog::d("CarlifeVehicle::native_resetUsbDevice, open failed:%d %d", fd, errno);
        return -1;
    }
    int ret = ioctl(fd, USBDEVFS_RESET, 0);
    CarlifeLog::d("CarlifeVehicle::native_resetUsbDevice, ioctl:%d %d", ret, errno);
    ret = close(fd);
    CarlifeLog::d("CarlifeVehicle::native_resetUsbDevice, close:%d %d", ret, errno);
    return NO_ERROR;
}

status_t CarlifeVehicle::launchMode(int mode) {
    CarlifeLog::d("CarlifeVehicle::LaunchMode mode[%d]", mode);
    switch (mode) {
        case LAUNCH_MODE_NORMAL:
            CCarLifeLib::getInstance()->cmdLaunchModeNormal();
            break;
        case LAUNCH_MODE_MAP:
            CCarLifeLib::getInstance()->cmdLaunchModeMap();
            break;
        case LAUNCH_MODE_MUSIC:
            CCarLifeLib::getInstance()->cmdLaunchModeMusic();
            break;
        default:
            CarlifeLog::d("CarlifeVehicle::LaunchMode error mode[%d]", mode);
            break;
    }

    return NO_ERROR;
}

status_t CarlifeVehicle::sendModuleControl(int moduleId, int statusID) {
    if (mIsCarLifeConnected) {
        S_MODULE_STATUS_CONTROL mModuleControl;
        mModuleControl.moduleID = moduleId;
        mModuleControl.statusID = statusID;
        CCarLifeLib::getInstance()->cmdModuleControl(&mModuleControl);
    } else {
        CarlifeLog::d("CarlifeVehicle::do not sendModuleControl CL is not connected");
    }

    return 0;
}

status_t CarlifeVehicle::sendBtIdentifyReq(String8& address, String8& name) {
    CarlifeLog::d("CarlifeVehicle::sendBtIdentifyReq, address:%s, name:%s", address.string(), name.string());
    S_BT_START_IDENTIFY_REQ mIdentifyReq;
    mIdentifyReq.address = address.string();

    CCarLifeLib::getInstance()->cmdBTStartIdentifyReq(&mIdentifyReq);

    return 0;
}

status_t CarlifeVehicle::sendHUBtPairInfo(String8& Address, String8& Uuid,
                                          String8& Name, int Status) {
    S_BT_PAIR_INFO mBtPairInfo;
    mBtPairInfo.address = Address.string();
    mBtPairInfo.hash = "";
    mBtPairInfo.name = Name.string();
    mBtPairInfo.passKey = "0000";
    mBtPairInfo.randomizer = "";
    mBtPairInfo.status = Status;
    mBtPairInfo.uuid = Uuid.string();

    CCarLifeLib::getInstance()->cmdHUBTPairInfro(&mBtPairInfo);

    return 0;
}

status_t CarlifeVehicle::sendBtHfpConnection(int state, String8& address, String8& name) {
    int ret;
    S_BT_HFP_CONNECTION mHfpConnection;

    mHfpConnection.state = state;
    mHfpConnection.address = address.string();
    mHfpConnection.name = name.string();

    ret = CCarLifeLib::getInstance()->cmdBtHfpConnection(&mHfpConnection);

    return ret;
}

status_t CarlifeVehicle::sendBtHfpResponse(int status, int command, int dtmfCode) {
    CarlifeLog::d("CarlifeVehicle::sendBtHfpResponse. status:%d, command:%d, dtmfCode:%d", status, command, dtmfCode);

    int ret;
    S_BT_HFP_RESPONSE mBtHfpResponse;

    mBtHfpResponse.status = status;
    mBtHfpResponse.cmd = command;
    mBtHfpResponse.dtmfCode = dtmfCode;

    ret = CCarLifeLib::getInstance()->cmdBTHfpResponse(&mBtHfpResponse);

    return ret;
}

status_t CarlifeVehicle::cmdGoToForeground() {
    int ret = CCarLifeLib::getInstance()->cmdGoToForeground();
    CarlifeLog::d("CarlifeVehicle::cmdGoToForeground == %d", ret);
    return ret;
}

status_t CarlifeVehicle::sendBtHfpIndication(int state, String8& phoneNum,
                                             String8& phoneName, String8& address) {
    CarlifeLog::d("CarlifeVehicle::sendBtHfpIndication, state:%d, phoneNum:%s, phoneName:%s, address:%s",
          state, phoneNum.string(), phoneNum.string(), address.string());
    int ret;
    S_BT_HFP_INDICATION mBtHfpIndication;

    mBtHfpIndication.address = address.string();
    mBtHfpIndication.name = phoneName.string();
    mBtHfpIndication.phoneNum = phoneNum.string();
    mBtHfpIndication.state = state;

    ret = CCarLifeLib::getInstance()->cmdBtHfpIndication(&mBtHfpIndication);

    return ret;
}

status_t CarlifeVehicle::sendBtHfpStatusRespone(int status, int type) {
    CarlifeLog::d("CarlifeVehicle::sendBtHfpStatusRespone, status:%d, type:%d", status, type);
    int ret;
    S_BT_HFP_STATUS_RESPONSE mBtHfpStatusResponse;

    mBtHfpStatusResponse.status = status;
    mBtHfpStatusResponse.type = type;

    ret = CCarLifeLib::getInstance()->cmdBTHfpStatusResponse(&mBtHfpStatusResponse);

    return ret;
}

int CarlifeVehicle::getCarLifeState() {
    CarlifeLog::d("CarlifeVehicle::getCarLifeState, mIsCarLifeConnected %d", mIsCarLifeConnected);
    if (mIsCarLifeConnected) {
        return 1;
    } else {
        return 0;
    }
}

status_t CarlifeVehicle::startCmdThread() {
    CarlifeLog::d("CarlifeVehicle::startCmdThread");

    int ret = -1;
    pthread_attr_t attr;

    mCmdThreadStop = false;

    pthread_attr_init(&attr);
    pthread_attr_setdetachstate(&attr, PTHREAD_CREATE_JOINABLE);
    ret = pthread_create(&mCmdThread, &attr, cmdThreadWrapper, this);
    pthread_attr_destroy(&attr);

    if (ret != 0) {
        CarlifeLog::e("CarlifeVehicle::create command thread failed");
        return -1;
    }
    return NO_ERROR;
}

void CarlifeVehicle::stopCmdThread() {
    mCmdThreadStop = true;
}

// static
void *CarlifeVehicle::cmdThreadWrapper(void *me) {
    CarlifeLog::d("CarlifeVehicle::cmdThreadWrapper: %p", me);

    CarlifeVehicle *carlifevehicle = static_cast<CarlifeVehicle *>(me);

    carlifevehicle->cmdThreadFunc();

    return NULL;
}

void CarlifeVehicle::cmdThreadFunc() {
    property_set(PROPERTY_NAME_CAR_DATA_GPS, "0");
    property_set(PROPERTY_NAME_CAR_DATA_VELOCITY, "0");
    property_set(PROPERTY_NAME_CAR_DATA_GYROSCOPE, "0");
    property_set(PROPERTY_NAME_CAR_DATA_ACCELERATION, "0");
    property_set(PROPERTY_NAME_CAR_DATA_GEAR, "0");
    property_set(PROPERTY_NAME_CAR_DATA_OIL, "0");
    CCarLifeLib::getInstance()->cmdRegisterProtocolVersionMatchStatus(
                CarlifeVehicle::protocolVersionMatchStatusCb);
    CCarLifeLib::getInstance()->cmdRegisterMDInfro(
                CarlifeVehicle::mdInfoCb);
    CCarLifeLib::getInstance()->cmdRegisterMdAuthenResult(
                CarlifeVehicle::mdAuthenResultCb);
    CCarLifeLib::getInstance()->cmdRegisterFeatureConfigRequest(
                CarlifeVehicle::featureConfigRequestCb);
    CCarLifeLib::getInstance()->cmdRegisterGoToDeskTop(
                CarlifeVehicle::goToDesktopCb);
    CCarLifeLib::getInstance()->cmdRegisterForeground(
                CarlifeVehicle::foregroundCb);
    CCarLifeLib::getInstance()->cmdRegisterBackground(
                CarlifeVehicle::backgroundCb);
    CCarLifeLib::getInstance()->cmdRegisterModuleStatus(
                CarlifeVehicle::moduleStatusListCb);
    CCarLifeLib::getInstance()->cmdRegisterConnectException(
                CarlifeVehicle::connectExceptionCb);

    // register BT callback function
    CCarLifeLib::getInstance()->cmdRegisterMDBTPairInfro(
                CarlifeVehicle::mdBTPairInfroCb);
    CCarLifeLib::getInstance()->cmdRegisterBtHfpRequest(
                CarlifeVehicle::btHfpRequestCb);
    CCarLifeLib::getInstance()->cmdRegisterBTHfpStatusRequest(
                CarlifeVehicle::btHfpStatusRequestCb);
    CCarLifeLib::getInstance()->cmdRegisterBTIdentifyResultInd(
                CarlifeVehicle::btIdentifyResultCb);
    CCarLifeLib::getInstance()->cmdRegisterStartBtAutoPairRequest(
                CarlifeVehicle::startBtAutoPairRequestCb);
    CCarLifeLib::getInstance()->ttsRegisterInit(
                CarlifeVehicle::ttsInitCb);
    CCarLifeLib::getInstance()->ttsRegisterStop(ttsStopCb);

    CCarLifeLib::getInstance()->cmdRegisterCarDataSubscribe(cmdCarDataSubscribeCb);
    CCarLifeLib::getInstance()->cmdRegisterCarDataSubscribeStart(cmdCarDataSubscribeStartCb);
    CCarLifeLib::getInstance()->cmdRegisterCarDataSubscribeStop(cmdCarDataSubscribeStopCb);
    /*CCarLifeLib::getInstance()->cmdRegisterTelStateChangeIncoming(CarlifeVehicle::telStateChangeIncomingCb);
    CCarLifeLib::getInstance()->cmdRegisterTelStateChangeOutGoing(CarlifeVehicle::telStateChangeOutGoingCb);
    CCarLifeLib::getInstance()->cmdRegisterTelStateChangeIdle(CarlifeVehicle::telStateChangeIdleCb);
    CCarLifeLib::getInstance()->cmdRegisterTelStateChangeInCalling(CarlifeVehicle::telStateChangeInCallingCb);*/
    CCarLifeLib::getInstance()->cmdRegisterMediaInfo(CarlifeVehicle::cmdMediaInfo);
    CCarLifeLib::getInstance()->cmdRegisterMediaProgressBar(CarlifeVehicle::cmdMediaProgressBar);

    //  register for TBT
    CCarLifeLib::getInstance()->cmdRegisterNaviNextTurnInfo(CarlifeVehicle::cmdNaviNextTurnInfo);
    CCarLifeLib::getInstance()->cmdRegisterCarLifeDataSubscribeDone(CarlifeVehicle::cmdCarLifeDataSubscribeDoneCb);

    while (!mCmdThreadStop) {
        if (-1 == CCarLifeLib::getInstance()->cmdReceiveOperation()) {
            CarlifeLog::e("CarlifeVehicle::cmd channel disconnect");
            mCmdThreadStop = true;
            break;
        }
    }

    // notify(DISCONNECT, 0, 0, NULL);

    CarlifeLog::w("CarlifeVehicle::cmdThreadFunc exit!");
}

void CarlifeVehicle::carLifeDataSubscribe() {
    S_SUBSCRIBE_MOBILE_CARLIFE_INFO_LIST pInfoList;
    pInfoList.cnt = 1;
    pInfoList.pMobileCarLifeInfo = new S_MOBILE_CARLIFE_INFO[1];
    if (pInfoList.pMobileCarLifeInfo != NULL) {
        pInfoList.pMobileCarLifeInfo->moduleID = 0;  //  CARLIFE_DATA_TURNBYTURN;
        pInfoList.pMobileCarLifeInfo->supportFlag = true;
        pInfoList.pMobileCarLifeInfo->frequency = 1;
        pInfoList.pMobileCarLifeInfo->pNext = NULL;
        CarlifeLog::d("CarlifeVehicle::carLifeDataSubscribe cmdCarLifeDataSubscribe");
        CCarLifeLib::getInstance()->cmdCarLifeDataSubscribe(&pInfoList);
    }
    if (pInfoList.pMobileCarLifeInfo != NULL) {
        delete[] pInfoList.pMobileCarLifeInfo;
        pInfoList.pMobileCarLifeInfo = NULL;
    }
}

void CarlifeVehicle::notify(int what, int ext1, int ext2, void *msg) {
    switch (what) {
        case CONNECT_FAILURE:
            CarlifeLog::d("CarlifeVehicle::mListener call onConnectFailure");
            mIsCarLifeConnected = false;
            if (mListener != NULL) {
                mListener->onConnectFailure();
            }
            break;
        case DISCONNECT:
            CarlifeLog::d("CarlifeVehicle::onDisconnect");
            mIsCarLifeConnected = false;
            if (mListener != NULL) {
                mListener->onDisconnect();
            }
            break;
        case CONNECT_SUCCESS:
            CarlifeLog::d("CarlifeVehicle::onConnectSuccess");
            mIsCarLifeConnected = true;
            if (mListener != NULL) {
                mListener->onConnectSuccess();
            }
            break;
        case APP_GO_FOREGROUND:
            CarlifeLog::d("CarlifeVehicle::APP_GO_FOREGROUND");
            if (mListener != NULL) {
                mListener->onAppGoForeground();
            }
            break;
        case APP_GO_BACKGROUND:
            CarlifeLog::d("CarlifeVehicle::APP_GO_BACKGROUND");
            if (mListener != NULL) {
                mListener->onAppGoBackground();
            }
            break;
        case APP_GO_DESKTOP:
            CarlifeLog::d("CarlifeVehicle::APP_GO_DESKTOP");
            if (mListener != NULL) {
                mListener->onGoToDesktop();
            }
            break;
        case MD_BT_PAIR_INFO: {
                // CommonUtilH::S_BT_PAIR_INFO* pairInfo = (CommonUtilH::S_BT_PAIR_INFO*)msg;
                // String8 address(pairInfo->address.c_str());
                // String8 passKey(pairInfo->passKey.c_str());
                // String8 hash(pairInfo->hash.c_str());
                // String8 randomizer(pairInfo->randomizer.c_str());
                // String8 uuid(pairInfo->uuid.c_str());
                // String8 name(pairInfo->name.c_str());
                // if (mListener != NULL) {
                //     mListener->onMdBtPairInfo(address, passKey, hash,
                //                             randomizer, uuid, name, pairInfo->status);
                // }
            } break;
        case BT_HFP_REQUEST: {
                CommonUtilH::S_BT_HFP_REQUEST* hfpRequest = (CommonUtilH::S_BT_HFP_REQUEST*)msg;
                int command = hfpRequest->command;
                String8 phoneNum(hfpRequest->phoneNum.c_str());
                int dtmfCode = hfpRequest->dtmfCode;
                CarlifeLog::d("CarlifeVehicle::BT_HFP_REQUEST, command:%d, phoneNum:%s, dtmfCode:%d",
                      command, phoneNum.string(), dtmfCode);
                if (mListener != NULL) {
                    mListener->onBtHfpRequest(command, phoneNum, dtmfCode);
                }
            } break;
        case BT_HFP_STATUS_REQUEST: {
                CommonUtilH::S_BT_HFP_STATUS_REQUEST* statusRequest =
                        (CommonUtilH::S_BT_HFP_STATUS_REQUEST*)msg;
                if (mListener != NULL) {
                    mListener->onBtHfpStatusRequest(statusRequest->type);
                }
            } break;
        case BT_IDENTIFY_RESULT: {
                CommonUtilH::S_BT_INDENTIFY_RESULT_IND* identifyResult =
                        (CommonUtilH::S_BT_INDENTIFY_RESULT_IND*)msg;
                int status = identifyResult->status;
                String8 address(identifyResult->address.c_str());
                if (mListener != NULL) {
                    mListener->onBtIdentifyResultInd(status, address);
                }
            } break;
        case START_BT_AUTO_PAIR_REQUEST: {
                CommonUtilH::S_BT_START_PAIR_REQ* pairReq = (CommonUtilH::S_BT_START_PAIR_REQ*)msg;
                int osType = pairReq->osType;
                String8 address(pairReq->address.c_str());
                if (mListener != NULL) {
                    mListener->onStartBtAutoPairRequest(osType, address);
                }
            } break;
        case TEL_STATE_CHANGE:
                if (mListener != NULL) {
                    mListener->onTelState(ext1);
                }
            break;
        case CONNECT_EXCEPTION: {
                mIsCarLifeConnected = false;
                CommonUtilH::S_CONNECTION_EXCEPTION* exception =
                        (CommonUtilH::S_CONNECTION_EXCEPTION*)msg;
                if (mListener != NULL) {
                    mListener->onConnectException(exception->exceptionType);
                }
            } break;
        case MODULE_STATUS: {
            CommonUtilH::S_MODULE_STATUS_LIST_MOBILE *moduleStatusList =
                    (CommonUtilH::S_MODULE_STATUS_LIST_MOBILE*)msg;
            int index = 0;
            int moduleID = 0;
            int statusID = -1;

            S_MODULE_STATUS_MOBILE *module = moduleStatusList->moduleStatus;
            while (module != NULL && index < moduleStatusList->cnt) {
                moduleID = module->moduleID;
                statusID = module->statusID;

                if (moduleID == 4) {
                    property_set("sys.carlife.vr_state", statusID == 1 ? "1" : "0");
                    CarlifeLog::d("CarlifeVehicle::set sys.carlife.vr_state === %d", statusID);
                }

                CarlifeLog::d("CarlifeVehicle::MODULE_STATUS, id:%d, status:%d, mHasTtsInit:%d",
                      moduleID, statusID, mHasTtsInit);
                if (moduleID == CARLIFE_NAVI_MODULE_ID) {
                    CarlifeLog::d("CarlifeVehicle::last mNaviState is:%d", mNaviState);
                    mNaviState = (E_NAVI_STATE) statusID;
                    if (statusID == NAVI_STATUS_IDLE) {
                        mHasTtsInit = false;
                        mIsSendTtsRunning = true;
                    }
                }
                if (mListener != NULL) {
                    mListener->onModuleStateChanged(moduleID, statusID);
                }

                if (mCarlifeVehicleListener != NULL) {
                    if (moduleID == CARLIFE_NAVI_MODULE_ID &&
                        statusID == NAVI_STATUS_RUNNING &&
                        mHasTtsInit == false) {
                        // do nothing
                        CarlifeLog::d("CarlifeVehicle::do not send navi state to mCarlifeVehicleListener");
                    } else {
                        mCarlifeVehicleListener->onModuleStateChanged(moduleID, statusID);
                    }
                }
                module = module->next;
                index++;
            }
        } break;
        case ON_MEDIA_PROGRESS_CHANGED: {
                int progress = ext1;
                if (mListener != NULL) {
                    mListener->onMediaProgressChanged(progress);
                }
        } break;
        case ON_MEDIA_INFO_CHANGED: {
            CommonUtilH::S_MEDIA_INFO *mediaInfo = (CommonUtilH::S_MEDIA_INFO *)msg;
            String8 source(mediaInfo->source.c_str());
            String8 song(mediaInfo->song.c_str());
            String8 artist(mediaInfo->artist.c_str());
            String8 album(mediaInfo->album.c_str());
            String8 albumArt(mediaInfo->albumArt.c_str(), mediaInfo->albumArt.length());
            String8 songId(mediaInfo->songId.c_str());
            int duration = mediaInfo->duration;
            int playlistNum = mediaInfo->playlistNum;
            int mode = mediaInfo->mode;
            if (mListener != NULL) {
                mListener->onMediaInfoChanged(source,
                                            song,
                                            artist,
                                            album,
                                            albumArt,
                                            songId,
                                            duration,
                                            playlistNum,
                                            mode);
            }
        } break;
        case ON_MD_INFO: {
            CommonUtilH::S_MD_INFO *mdInfo = (CommonUtilH::S_MD_INFO *)msg;
            String8 mdBtAddr(mdInfo->btaddress.c_str());
            CarlifeLog::d("CarlifeVehicle::onMdInfo, mdBtAddr:%s", mdBtAddr.string());
            if (mListener != NULL) {
                mListener->onMdInfo(mdBtAddr);
            }
        } break;
        case ON_TBT_INFO_CHANGED: {
            CommonUtilH::S_NAVI_NEXT_TURN_INFO *tbtInfo = (CommonUtilH::S_NAVI_NEXT_TURN_INFO *)msg;
            String8 roadName(tbtInfo->roadName.c_str());
            int action = tbtInfo->action;
            int nextTurn = tbtInfo->nextTurn;
            int totalDistance = tbtInfo->totalDistance;
            int remainDistance = tbtInfo->remainDistance;
            int time = tbtInfo->time;
            if (mListener != NULL) {
                mListener->onTbtInfoChanged(roadName,
                                            action,
                                            nextTurn,
                                            totalDistance,
                                            remainDistance,
                                            time);
            }
        } break;
        default:
            CarlifeLog::w("CarlifeVehicle::Unkown message");
            break;
    }
}

