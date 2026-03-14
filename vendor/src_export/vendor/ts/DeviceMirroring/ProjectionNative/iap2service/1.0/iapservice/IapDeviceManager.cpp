/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     IAPDeviceManager.cpp
/// @brief    iap device manager
/// @details  iap device manager
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-07-6
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-07-6               wangbaoli         Create.
/////////////////////////////////////////////////////////////////

#include "IapDeviceManager.h"
#include <cutils/properties.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <unistd.h>
#include <vendor/ts/iapinterface/iap2service/1.0/types.h>
#include <iostream>
#include <list>
#include <string>
#include <vector>
#include "../../common/TypeConvert.h"
#include "./IpodAudioControl/IpodAudioControl.h"
#include "./util/Iap2Log.h"
#include "IpodMedia/IpodMediaManager.h"
#include "IapServiceClient.h"

namespace android {

#define PRODUCT_PLAN_UUID "8f5adf3b"
#define PRODUCT_PLAN_UUID_099 "842d017a"    // for 500BEV
#define PRODUCT_PLAN_UUID_102 "e34d04db"    // for M1/MP/M4/M6/MV
#define PRODUCT_PLAN_UUID_103 "23921ccf-529e-4a2a-8809-d78f322e9508"    // ToroMCA8.4/ToroMCA7.0/Renegade/Tipo
#define PRODUCT_PLAN_UUID_106 "4dbed3ea"    // ToroMCA10.1/GCherokee/Ducato
#define PRODUCT_PLAN_UUID_107 "6fbaff7b"    // for ArgoX/376/598/ToroMCA10.1/ToroMCA8.4/ToroMCA7.0/Renegade/
#define PRODUCT_PLAN_UUID_108 "6b0bb1d6"    // for DT/DJ/D2/DS/RU
#define PRODUCT_PLAN_UUID_101630 "46812be35129496b"    // for 637
#define PRODUCT_PLAN_UUID_222286 "bc3bc51264f644f4"    // for GEN4 DT/DJ/D2/RU/DT25

#define USB_REAR_PORT 2

#define FEATURE_SUPPORT 1

// the number of usb port form cms
#define HUB_PORT_NUM_1 1
#define HUB_PORT_NUM_2 2
#define HUB_PORT_NUM_3 3
#define HUB_PORT_NUM_4 4

#define RETRY_COUNT_MAX 5
#define RETRY_SLEEP_TIME 50000

#define SUPPORT_ROUTE_GUIDANCE "1"

IAPDeviceManager *IAPDeviceManager::gInstance = nullptr;
Mutex IAPDeviceManager::gLock;
int IAPDeviceManager::gAutoIncreaseDeviceID = 0;
IapServiceClient *pServiceClientInstance = nullptr;

int gTimeZoneMinute = 0;

CarPlayRecentList gCarPlayRecentList;
CarPlayFavoriteList gCarPlayFavoriteList;

std::map<uint32, IAP2MediaList> mapFTP2Info;

IAPDeviceManager::IAPDeviceManager() {}

IAPDeviceManager::~IAPDeviceManager() {}

static void nativeService_death() {
    Iap2Log::d("IAPDeviceManager::nativeService_death!");
    IAPDeviceManager::getInstance()->destroyAllDevice();
}

IAPDeviceManager *IAPDeviceManager::getInstance() {
    if (gInstance != nullptr) {
        return gInstance;
    }

    Mutex::Autolock lock(gLock);

    if (gInstance == nullptr) {
        gInstance = new IAPDeviceManager();
    }

    if (pServiceClientInstance == nullptr) {
        pServiceClientInstance = new IapServiceClient();
        pServiceClientInstance->setNativeDeathListener(nativeService_death);
    }

    return gInstance;
}

int IAPDeviceManager::IAP2_createDevice(const IAPConfig_H &deviceCfg,
                                        const sp<IIapInterfaceCallback> &callback) {
    Mutex::Autolock lock(gLock);
    DeviceConfig *pDeviceConfig = new DeviceConfig();
    pDeviceConfig->mIapConfig.accessoryInfo = new AccessoryInfo_t();
    pDeviceConfig->mIapConfig.vehicle = new VehicleInfo_t();
    pDeviceConfig->mIapConfig.notifyCB = Iap2CallbackManager::IapInfoNotifyCallback;
    pDeviceConfig->mIapConfig.EAPCallback = Iap2CallbackManager::IapEapRecvDataCallBack;
    pDeviceConfig->mIapConfig.mediaLibCB = IpodMediaManager::iPodMediaLibCallback;
    pDeviceConfig->mIapConfig.getMediaLibRevCB = IpodMediaManager::iPodMediaLibRevCallback;
    Iap2Log::d("IAPDeviceManager::IAP2_createDevice typeConvert bengin!");
    int eapNum = deviceCfg.eapInfoNum;
    if (eapNum > 0) {
        pDeviceConfig->mIapConfig.eapInfo = new EAPInfo_t[eapNum];

        if (pDeviceConfig->mIapConfig.eapInfo == nullptr) {
            Iap2Log::d("IAPDeviceManager::IAP2_createDevice new EAPInfo_t failed!count=%d", eapNum);
            return -1;
        }
    } else {
        pDeviceConfig->mIapConfig.eapInfo = nullptr;
    }

    /**
     * CACDF-40032/CACAQ-9483/CACAQ-9484.
     * Set PPID for different vehicle type.
     */
    char vehicleType[100] = {0};
    char vehicleYear[100] = {0};
    char vehicleScreenSize[100] = {0};
    char vehicleMode[100] = {0};
    char vehicleNaviPresence[100] = {0};
    char vehicleSupportRouteGuidance[100] = {0};
    int proxiModeYear = 0;
    property_get("debug.vehicle.type", vehicleType, NULL);
    property_get("debug.vehicle.dmm.year", vehicleYear, NULL);
    property_get("debug.vehicle.dmm.mode", vehicleMode, NULL);
    property_get("debug.hu.configurarion", vehicleScreenSize, NULL);
    property_get("debug.vehicle.nav.presence", vehicleNaviPresence, NULL);
    property_get("debug.hu.support.route.guidance", vehicleSupportRouteGuidance, NULL);
    proxiModeYear = atoi(vehicleYear);
    Iap2Log::d("IAPDeviceManager::IAP2_createDevice vehicleType = %s\n", vehicleType);
    Iap2Log::d("IAPDeviceManager::IAP2_createDevice vehicleMode = %s\n", vehicleMode);
    Iap2Log::d("IAPDeviceManager::IAP2_createDevice vehicleYear = %s\n", vehicleYear);
    Iap2Log::d("IAPDeviceManager::IAP2_createDevice vehicleScreenSize = %s\n", vehicleScreenSize);
    Iap2Log::d("IAPDeviceManager::IAP2_createDevice vehicleNaviPresence = %s\n", vehicleNaviPresence);

    /**
     * CACSS-11594.
     * Declared support RouteGuidanceUpdate only in HU support.
     */
    if (strncmp(vehicleSupportRouteGuidance,
            SUPPORT_ROUTE_GUIDANCE, strlen(SUPPORT_ROUTE_GUIDANCE)) == 0) {
        Iap2Log::d("Support Route guidance!");
        pDeviceConfig->mIapConfig.routeGuidanceInfo = new RouteGuidanceDisplayInfo_t();
        pDeviceConfig->mIapConfig.routeGuidanceCB = Iap2CallbackManager::IapRouteGuidanceCallBack;
        pDeviceConfig->mIapConfig.routeGuidanceInfo->uMaxGuidanceManeuverCapacity = 10;
    } else {
        Iap2Log::d("Not Support Route guidance!");
        pDeviceConfig->mIapConfig.routeGuidanceInfo = nullptr;
        pDeviceConfig->mIapConfig.routeGuidanceCB = nullptr;
    }
    typeConvert(deviceCfg, pDeviceConfig);

    // check usb port and set AvailableCurrentForDevice in PowerSourceUpdate
    if ((deviceCfg.connectMode == IPOD_CONNECT_USB_DEV)
            && (deviceCfg.iapPortNum == USB_REAR_PORT)
            && (deviceCfg.transport == IAP_TRANSPORT_TYPE_USB)
            && false) {
        // do not access this branch for gen2
        Iap2Log::d("IAPDeviceManager::IAP2_createDevice connect ipod as rear port!");
        pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_1000;
    } else {
        if (strncmp(vehicleType, "500BEV", strlen("500BEV")) == 0) {
            pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_2100;
            Iap2Log::d("IAPDeviceManager::IAP2_createDevice set power 2100");
        } else if ((strncmp(vehicleType, "CompassMX", strlen("CompassMX")) == 0) ||
            (strncmp(vehicleType, "TOROMCA", strlen("TOROMCA")) == 0) ||
            (strncmp(vehicleType, "598", strlen("598")) == 0) ||
            (strncmp(vehicleType, "ArgoX", strlen("ArgoX")) == 0)||
            (strncmp(vehicleType, "376", strlen("376")) == 0) ||
            // CACAQ-17078, change maximum current available to charge device value for 637.
            // USB TypeA 2400mA -> USB TypeA 2100mA, USB TypeC 3000mA
            (strncmp(vehicleType, "Promaster", strlen("Promaster")) == 0)) {
            if (deviceCfg.hubPortNum == HUB_PORT_NUM_3) {
                pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_3000;
                Iap2Log::d("IAPDeviceManager::IAP2_createDevice TYPE C set power 3000");
            } else {
                pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_2100;
                Iap2Log::d("IAPDeviceManager::IAP2_createDevice TYPE A set power 2100");
            }
        } else if ((strncmp(vehicleType, "RAM1500", strlen("RAM1500")) == 0) ||
            (strncmp(vehicleType, "RAM2500", strlen("RAM2500")) == 0) ||
            (strncmp(vehicleType, "RAM3500", strlen("RAM3500")) == 0) ||
            (strncmp(vehicleType, "Voyage", strlen("Voyage")) == 0) ||
            (strncmp(vehicleType, "HDCC", strlen("HDCC")) == 0)) {
            // CACAQ-14408/CACAQ-16957, Add Maximum current info for GEN3
            if ((deviceCfg.hubPortNum == HUB_PORT_NUM_1) ||
                (deviceCfg.hubPortNum == HUB_PORT_NUM_3)) {
                pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_3000;
                Iap2Log::d("IAPDeviceManager::IAP2_createDevice TYPE C set power 3000");
            } else if ((deviceCfg.hubPortNum == HUB_PORT_NUM_2) ||
                (deviceCfg.hubPortNum == HUB_PORT_NUM_4)) {
                pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_1500;
                Iap2Log::d("IAPDeviceManager::IAP2_createDevice TYPE A set power 1500");
            }
        } else if (strncmp(vehicleType, "GCherokee", strlen("GCherokee")) == 0) {
            // CACAQ-14408, Add Maximum current info for GEN3
            if ((deviceCfg.hubPortNum == HUB_PORT_NUM_1) ||
                (deviceCfg.hubPortNum == HUB_PORT_NUM_3)) {
                pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_3000;
                Iap2Log::d("IAPDeviceManager::IAP2_createDevice TYPE C set power 3000");
            } else if ((deviceCfg.hubPortNum == HUB_PORT_NUM_2) ||
                (deviceCfg.hubPortNum == HUB_PORT_NUM_4)) {
                pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_2100;
                Iap2Log::d("IAPDeviceManager::IAP2_createDevice TYPE A set power 2100");
            }
        } else if (strncmp(vehicleType, "RAM-Classic", strlen("RAM-Classic")) == 0) {
            if ((deviceCfg.hubPortNum == HUB_PORT_NUM_3) ||
                (deviceCfg.hubPortNum == HUB_PORT_NUM_4)) {
                pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_2100;
                Iap2Log::d("IAPDeviceManager::IAP2_createDevice TYPE C set power 2100");
            }
        } else if (strncmp(vehicleType, "Renegade", strlen("Renegade")) == 0) {
                if (proxiModeYear >= 2022) {
                    if (deviceCfg.hubPortNum == HUB_PORT_NUM_3) {
                        pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_3000;
                        Iap2Log::d("IAPDeviceManager::IAP2_createDevice TYPE C set power 3000");
                } else {
                    pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_2100;
                    Iap2Log::d("IAPDeviceManager::IAP2_createDevice TYPE A set power 2100");
                }
            } else {
                  pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_2100;
                  Iap2Log::d("IAPDeviceManager::IAP2_createDevice TYPE A  power 2100");
            }
        } else if ((strncmp(vehicleType, "Tipo", strlen("Tipo")) == 0) ||
            (strncmp(vehicleType, "Ducato", strlen("Ducato")) == 0)) {
                pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_2400;
                Iap2Log::d("IAPDeviceManager::IAP2_createDevice TYPE A set power 2400");
        } else {
            pDeviceConfig->mIapConfig.accessoryInfo->maxCurrent = IPOD_AVAIL_CURRENT_2400;
            Iap2Log::d("IAPDeviceManager::IAP2_createDevice set power 2400");
        }
    }
    memset(pDeviceConfig->mIapConfig.ppUuid, 0, IPOD_MAX_PP_UUID_LEN + 1);
    if (strncmp(vehicleType, "500BEV", strlen("500BEV")) == 0) {
        memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_099, strlen(PRODUCT_PLAN_UUID_099));
        Iap2Log::d("IAPDeviceManager::IAP2_createDevice vehicleType is 500BEV");
    } else if (strncmp(vehicleType, "Tipo", strlen("Tipo")) == 0) {
        memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_103, strlen(PRODUCT_PLAN_UUID_103));
    } else if (strncmp(vehicleType, "CompassMX", strlen("CompassMX")) == 0) {
        // CACDF-114971 changed the PPUID by checking the vehicle model
        // and PROXI_NAV_PRESENCE for M1-Navi.
        if (strncmp(vehicleMode, "86", strlen("86")) == 0) {
            if (strncmp(vehicleNaviPresence, "1", strlen("1")) == 0) {
                memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_107, strlen(PRODUCT_PLAN_UUID_107));
            } else {
                memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_102, strlen(PRODUCT_PLAN_UUID_102));
            }
        } else {
            memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_102, strlen(PRODUCT_PLAN_UUID_102));
        }
    } else if ((strncmp(vehicleType, "GCherokee", strlen("GCherokee")) == 0)
        || (strncmp(vehicleType, "Ducato", strlen("Ducato")) == 0)) {
        memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_106, strlen(PRODUCT_PLAN_UUID_106));
    } else if (strncmp(vehicleType, "TOROMCA", strlen("TOROMCA")) == 0) {
        if ((strncmp(vehicleScreenSize, "MP_1024", strlen("MP_1024")) == 0)
        || (strncmp(vehicleScreenSize, "TORO_1280", strlen("TORO_1280")) == 0)) {
            // 8.4/7.0 inch TOROMCA
            if (strncmp(vehicleYear, "2022", strlen("2022")) == 0) {
                memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_107, strlen(PRODUCT_PLAN_UUID_107));
            } else {
                memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_103, strlen(PRODUCT_PLAN_UUID_103));
            }
        } else if (strncmp(vehicleScreenSize, "TORO_1200", strlen("TORO_1200")) == 0) {
            // 10.1 inch TOROMCA PPID
            if (strncmp(vehicleYear, "2022", strlen("2022")) == 0) {
                memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_106, strlen(PRODUCT_PLAN_UUID_107));
            } else {
                memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_106, strlen(PRODUCT_PLAN_UUID_106));
            }
        }
    } else if (strncmp(vehicleType, "Renegade", strlen("Renegade")) == 0) {
        if (strncmp(vehicleYear, "2022", strlen("2022")) == 0) {
            memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_107, strlen(PRODUCT_PLAN_UUID_107));
        } else {
            memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_103, strlen(PRODUCT_PLAN_UUID_103));
        }
    } else if ((strncmp(vehicleType, "ArgoX", strlen("ArgoX")) == 0)
        || (strncmp(vehicleType, "376", strlen("376")) == 0)
        || (strncmp(vehicleType, "598", strlen("598")) == 0)) {
            memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_107, strlen(PRODUCT_PLAN_UUID_107));
    } else if ((strncmp(vehicleType, "RAM1500", strlen("RAM1500")) == 0)
          || (strncmp(vehicleType, "RAM2500", strlen("RAM2500")) == 0)
          || (strncmp(vehicleType, "RAM3500", strlen("RAM3500")) == 0)
          || (strncmp(vehicleType, "Voyage", strlen("Voyage")) == 0)
          || (strncmp(vehicleType, "HDCC", strlen("HDCC")) == 0)) {
        memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_222286, strlen(PRODUCT_PLAN_UUID_222286));
    } else if (strncmp(vehicleType, "RAM-Classic", strlen("RAM-Classic")) == 0) {
        memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_108, strlen(PRODUCT_PLAN_UUID_108));
    } else if (strncmp(vehicleType, "Promaster", strlen("Promaster")) == 0) {
        memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID_101630, strlen(PRODUCT_PLAN_UUID_101630));
    } else {
        memcpy(pDeviceConfig->mIapConfig.ppUuid, PRODUCT_PLAN_UUID, strlen(PRODUCT_PLAN_UUID));
    }
    pDeviceConfig->mBinderCalback = callback;
    pServiceClientInstance->setIapBinder(callback);

    // CACSS-11594, add support track list for all Gen4 Carline
    bool isGen4Carline = false;
    if ((strncmp(vehicleType, "CompassMX", strlen("CompassMX")) == 0)
        || (strncmp(vehicleType, "RAM1500", strlen("RAM1500")) == 0)
        || (strncmp(vehicleType, "RAM2500", strlen("RAM2500")) == 0)
        || (strncmp(vehicleType, "RAM3500", strlen("RAM3500")) == 0)
        || (strncmp(vehicleType, "Voyage", strlen("Voyage")) == 0)
        || (strncmp(vehicleType, "HDCC", strlen("HDCC")) == 0)
        || (strncmp(vehicleType, "GCherokee", strlen("GCherokee")) == 0)) {
        isGen4Carline = true;
    }

    bool isSupportVehicleStatus = false;
    if (strncmp(vehicleType, "CompassMX", strlen("CompassMX")) == 0 ||
        strncmp(vehicleType, "GCherokee", strlen("GCherokee")) == 0) {
        isSupportVehicleStatus = true;
    }

    if (deviceCfg.transport == TRANSPORT_TYPE_USB_CP) {
        if (strncmp(vehicleMode, "124", strlen("124")) == 0) {
            pDeviceConfig->mIapConfig.supportNewOob = 0;
            pDeviceConfig->mIapConfig.supportOldOob = 1;
        } else {
            pDeviceConfig->mIapConfig.supportNewOob = 0;
            pDeviceConfig->mIapConfig.supportOldOob = 1;
        }
        Iap2Log::d("IAPDeviceManager supportNewOob: %d", pDeviceConfig->mIapConfig.supportNewOob);
        Iap2Log::d("IAPDeviceManager supportOldOob: %d", pDeviceConfig->mIapConfig.supportOldOob);
    }

    /**
     * CACDF-63844.
     * Support call list and initialize call for all Gen2 CarLine.
     * As all Gen2 CarLine support PhoneWidget except 500BEV.
     */
    if ((deviceCfg.transport == TRANSPORT_TYPE_USB_CP)
            || (deviceCfg.transport == TRANSPORT_TYPE_WIFI)) {
        if (strncmp(vehicleType, "500BEV", strlen("500BEV")) == 0) {
            Iap2Log::d("IAPDeviceManager::IapInfoNotifyCallback not register recent/favorite");
            pDeviceConfig->mIapConfig.supportListUpdate = false;
            pDeviceConfig->mIapConfig.supportInitCall = false;
            pDeviceConfig->mIapConfig.supportVehicleStatus = false;
            pDeviceConfig->mIapConfig.supportMediaLibAccess = 0x00;
            pDeviceConfig->mIapConfig.supportSetNowPlayingInfo = 0x00;
            pDeviceConfig->mIapConfig.supportPlayMediaItem = 0x00;
            pDeviceConfig->mIapConfig.supportPlayMediaCollection = 0x00;
            pDeviceConfig->mIapConfig.vehicleComponent = nullptr;
            pDeviceConfig->mIapConfig.vehicle->EngineSize = 1;
        } else if (((strncmp(vehicleType, "TOROMCA", strlen("TOROMCA")) == 0)
            && (strncmp(vehicleScreenSize, "TORO_1200", strlen("TORO_1200")) == 0))
            || isGen4Carline) {
            Iap2Log::d("IAPDeviceManager::IapInfoNotifyCallback register update MediaLib");
            pDeviceConfig->mIapConfig.supportListUpdate = true;
            pDeviceConfig->mIapConfig.supportInitCall = true;
            if (isSupportVehicleStatus) {
                pDeviceConfig->mIapConfig.supportVehicleStatus = true;
                pDeviceConfig->mIapConfig.vehicleComponent = new VechicleStatusComponent_t();
                pDeviceConfig->mIapConfig.vehicleComponent->bRangeWarning = 1;
                pDeviceConfig->mIapConfig.vehicleComponent->bRangeWarningGasoline = 0;
                pDeviceConfig->mIapConfig.vehicleComponent->bRangeWarningDiesel = 0;
                pDeviceConfig->mIapConfig.vehicleComponent->bRangeWarningElectric = 0;
                pDeviceConfig->mIapConfig.vehicleComponent->bRangeWarningCNG = 0;
                pDeviceConfig->mIapConfig.vehicleComponent->bRange = 0;
                pDeviceConfig->mIapConfig.vehicleComponent->bOutsideTemperature = 0;
                pDeviceConfig->mIapConfig.vehicleComponent->bRangeGasoline = 0;
                pDeviceConfig->mIapConfig.vehicleComponent->bRangeDiesel = 0;
                pDeviceConfig->mIapConfig.vehicleComponent->bRangeElectric = 0;
                pDeviceConfig->mIapConfig.vehicleComponent->bRangeCNG = 0;
                if (pDeviceConfig->mIapConfig.vehicle->EngineType[0] == ENGINE_TYPE_Gasoline) {
                    pDeviceConfig->mIapConfig.vehicleComponent->bRangeWarningGasoline = 1;
                } else if (pDeviceConfig->mIapConfig.vehicle->EngineType[0] == ENGINE_TYPE_Diesel) {
                    pDeviceConfig->mIapConfig.vehicleComponent->bRangeWarningDiesel = 1;
                } else if (pDeviceConfig->mIapConfig.vehicle->EngineType[0] == ENGINE_TYPE_Electric) {
                    pDeviceConfig->mIapConfig.vehicleComponent->bRangeWarningElectric = 1;
                } else if (pDeviceConfig->mIapConfig.vehicle->EngineType[0] == ENGINE_TYPE_CNG) {
                    pDeviceConfig->mIapConfig.vehicleComponent->bRangeWarningCNG = 1;
                }
                pDeviceConfig->mIapConfig.vehicle->EngineSize = 1;
            } else {
                pDeviceConfig->mIapConfig.supportVehicleStatus = false;
                pDeviceConfig->mIapConfig.vehicleComponent = nullptr;
                pDeviceConfig->mIapConfig.vehicle->EngineSize = 1;
            }
            // CACAQ-15502 add supportMediaLibAccess for 226 10.1 inch and Gen3 Carline
            pDeviceConfig->mIapConfig.supportMediaLibAccess = 0x01;
            // CACDF-94937 add SetNowPlayingInformation for 226 10.1 inch and Gen3 Carline
            pDeviceConfig->mIapConfig.supportSetNowPlayingInfo = 0x01;
            if (isGen4Carline) {
                pDeviceConfig->mIapConfig.supportPlayMediaItem = 0x01;
                pDeviceConfig->mIapConfig.supportPlayMediaCollection = 0x01;
            } else {
                pDeviceConfig->mIapConfig.supportPlayMediaItem = 0x00;
                pDeviceConfig->mIapConfig.supportPlayMediaCollection = 0x00;
            }
        } else {
            Iap2Log::d("IAPDeviceManager::IapInfoNotifyCallback register update recent/favorite");
            pDeviceConfig->mIapConfig.supportListUpdate = true;
            pDeviceConfig->mIapConfig.supportInitCall = true;
            pDeviceConfig->mIapConfig.supportVehicleStatus = false;
            pDeviceConfig->mIapConfig.supportMediaLibAccess = 0x00;
            pDeviceConfig->mIapConfig.supportSetNowPlayingInfo = 0x00;
            pDeviceConfig->mIapConfig.supportPlayMediaItem = 0x00;
            pDeviceConfig->mIapConfig.supportPlayMediaCollection = 0x00;
            pDeviceConfig->mIapConfig.vehicleComponent = nullptr;
            pDeviceConfig->mIapConfig.vehicle->EngineSize = 1;
        }
        if (deviceCfg.accessoryInfo.Model == "RU") {
            pDeviceConfig->mIapConfig.vehicle->EngineSize = -1;
            Iap2Log::d("IAPDeviceManager::EngineSize = -1");
        }
        pDeviceConfig->mIapConfig.isCarPlay = 0x01;
        pDeviceConfig->mIapConfig.startUpStartNowPlayingUpdates = 0x00;
        pDeviceConfig->mIapConfig.supportEndCall = 0x01;
        pDeviceConfig->mIapConfig.supportCommUpdate = 0x01;
        Iap2Log::d("supportCommUpdate is %d\n", pDeviceConfig->mIapConfig.supportCommUpdate);
        Iap2Log::d("supportEndCall is %d\n", pDeviceConfig->mIapConfig.supportEndCall);
        Iap2Log::d("supportSetNowPlayingInfo is %d\n", pDeviceConfig->mIapConfig.supportSetNowPlayingInfo);
    } else {
        Iap2Log::d("IAPDeviceManager::IapInfoNotifyCallback not register update recent/favorite");
        pDeviceConfig->mIapConfig.supportListUpdate = false;
        pDeviceConfig->mIapConfig.supportInitCall = false;
        pDeviceConfig->mIapConfig.supportEndCall = 0x00;
        pDeviceConfig->mIapConfig.supportCommUpdate = 0x00;
        pDeviceConfig->mIapConfig.isCarPlay = 0x00;
        pDeviceConfig->mIapConfig.startUpStartNowPlayingUpdates = 0x00;
        // Need Ipod to doublce check
        if (deviceCfg.transport == TRANSPORT_TYPE_USB) {
            pDeviceConfig->mIapConfig.supportMediaLibAccess = 0x01;
        } else {
            pDeviceConfig->mIapConfig.supportMediaLibAccess = 0x00;
        }
    }
    Iap2Log::d("IAPDeviceManager::IAP2_createDevice iPod_Create bengin!");
    void *deviceHandler = NULL;
    deviceHandler = iPod_Create(&(pDeviceConfig->mIapConfig));
    Iap2Log::d("IAPDeviceManager::IAP2_createDevice iPod_Create deviceHandler = %p", deviceHandler);
    if (deviceHandler == NULL) {
        Iap2Log::d("IAPDeviceManager::IAP2_createDevice iPod_Create deviceHandler failed,start retry");
        int count = 0;
        while (count < RETRY_COUNT_MAX) {
            Iap2Log::d("IAPDeviceManager::IAP2_createDevice iPod_Create retry count = %d", count);
            usleep(RETRY_SLEEP_TIME);
            deviceHandler = iPod_Create(&(pDeviceConfig->mIapConfig));
            if (deviceHandler != NULL) {
                Iap2Log::d("IAPDeviceManager::IAP2_createDevice iPod_Create get devicehandler!");
                break;
            }
            count++;
        }
    }
    if (deviceHandler == NULL) {
        Iap2Log::d("IAPDeviceManager::IAP2_createDevice iPod_Create devicehandler failed!");
        delete pDeviceConfig;
        pDeviceConfig = NULL;
        return -1;
    }
    pDeviceConfig->mHandler = deviceHandler;
    pDeviceConfig->mIsDeinitFalg = false;
    pDeviceConfig->mDeviceID = gAutoIncreaseDeviceID++;
    Iap2Log::d("IAPDeviceManager::IAP2_createDevice iPod_Create end! device handle = %d",
               pDeviceConfig->mDeviceID);
    // get callback manager
    Iap2CallbackManager *pCallback = Iap2CallbackManager::getInstance();
    pCallback->addDevice(pDeviceConfig);
    return pDeviceConfig->mDeviceID;
}

IAP_ReturnType IAPDeviceManager::IAP2_DeviceDestroy(int deviceHandler) {
    Mutex::Autolock lock(gLock);
    Iap2Log::i("IAPDeviceManager::IAP2_DeviceDestroy deviceHandler = %d\n", deviceHandler);
    Iap2CallbackManager *pCallBack = Iap2CallbackManager::getInstance();
    DeviceConfig *deviceConfig = pCallBack->getDeviceConfigByDeviceId(deviceHandler);
    if (deviceConfig == nullptr) {
        Iap2Log::e("IAPDeviceManager::IAP2_DeviceDestroy get device config is null!");
        return IAP_RET_FAILED;
    }

    if (deviceConfig->mIsDeinitFalg) {
        Iap2Log::e("IAPDeviceManager::IAP2_DeviceDestroy device is destroy handle = %d\n",
                   deviceHandler);
        return IAP_RET_FAILED;
    }

    Iap2Log::i("IAPDeviceManager::IAP2_DeviceDestroy mTransportMode = %d\n",
        deviceConfig->mTransportMode);
    if ((deviceConfig->mTransportMode == TRANSPORT_TYPE_WIFI)
        || (deviceConfig->mTransportMode == TRANSPORT_TYPE_USB_CP)) {
        // CACAQ-14408, Modify support iap features for Gen3, get support info from iap
        bool supportCommUpdate = deviceConfig->mIapConfig.supportCommUpdate;
        bool supportListUpdate = deviceConfig->mIapConfig.supportListUpdate;
        /**
         * CACDF-81493.
         * Support Communication Update except 521/226MCA/WL.
         */
        if (supportCommUpdate) {
            Iap2Log::d("IAP2_DeviceDestroy for usb and wifi mode,stop communicationupdate!");
            iPod_StopCommunicationsUpdates(deviceConfig->mHandler);
        }
        /**
         * CACDF-63844.
         * Support Call List and initialize call for all Gen2 CarLines.
         * Because all Gen2 CarLines support PhoneWidget except 500BEV.
         */
        if (supportListUpdate) {
            Iap2Log::d("IAPDeviceManager::IapInfoNotifyCallback stop update recent/favorite");
            iPod_StopListUpdates(deviceConfig->mHandler);
        }
        // CACSS-11594, Stop route guidance when iap deinit.
        if (deviceConfig->mIapConfig.routeGuidanceInfo != NULL) {
            iPod_StopRouteGuidanceUpdates(deviceConfig->mHandler);
            Iap2Log::d("Stop Route guidance!");
        }
    }
    int supportMediaLibAccess = deviceConfig->mIapConfig.supportMediaLibAccess;
    Iap2Log::d("IPOD_INFO_TYPE_INIT_STATUS supportMediaLibAccess:%d", supportMediaLibAccess);
    if (supportMediaLibAccess == FEATURE_SUPPORT) {
        iPod_StopMediaLibraryAccess(deviceConfig->mHandler);
    }

    // set deinit status
    pCallBack->setDeviceDestroyStatus(deviceHandler, true);
    // call iap lib deinit
    Iap2Log::d("iPod_DeInit iaplib deinit start!\n");
    int nRet = iPod_DeInit(deviceConfig->mHandler);
    Iap2Log::d("iPod_DeInit result = %d\n", nRet);
    // call iap lib destroy
    nRet = iPod_Destroy(deviceConfig->mHandler);
    Iap2Log::d("iPod_Destroy result = %d\n", nRet);
    /// add for CACDF-77917 reconnect ipod Notify App media updata progress event
    IpodMediaManager::resetlastProgress();
    pCallBack->removeDevice(deviceHandler);
    return (IAP_ReturnType)nRet;
}

bool IAPDeviceManager::IAP2_isCreateDevice(const char *devnode, uint8_t connectMode,
                                           uint8_t transport) {
    Mutex::Autolock lock(gLock);
    Iap2CallbackManager *pCallBack = Iap2CallbackManager::getInstance();

    if (pCallBack != nullptr) {
        return pCallBack->isAddDevice(devnode, connectMode, transport);
    }

    return false;
}

void *IAPDeviceManager::IAP2_getDeviceHandler(int deviceID) {
    Iap2CallbackManager *pCallBack = Iap2CallbackManager::getInstance();

    if (pCallBack != nullptr) {
        return pCallBack->getDeviceHandlerById(deviceID);
    }

    return nullptr;
}

DeviceConfig *IAPDeviceManager::IAP2_getDeviceConfig(int deviceID) {
    Iap2CallbackManager *pCallBack = Iap2CallbackManager::getInstance();

    if (pCallBack != nullptr) {
        return pCallBack->getDeviceConfigByDeviceId(deviceID);
    }

    return nullptr;
}

bool IAPDeviceManager::isExistNowPlayingList(int deviceID) {
    Iap2CallbackManager *pCallBack = Iap2CallbackManager::getInstance();

    if (pCallBack != nullptr) {
        return pCallBack->isExistNowPlayingList(deviceID);
    }

    return false;
}

int IAPDeviceManager::getNowPlayingListByDeviceId(int deviceID, int startIndex, int count,
    IPODMusicList *cpList) {
    Iap2CallbackManager *pCallBack = Iap2CallbackManager::getInstance();

    if (pCallBack != nullptr) {
        return pCallBack->getNowPlayingListByDeviceId(deviceID, startIndex, count, cpList);
    }

    return 0;
}

void IAPDeviceManager::clearDevice() {
    Iap2CallbackManager *pCallBack = Iap2CallbackManager::getInstance();

    if (pCallBack != nullptr) {
        pCallBack->clearDevice();
    }
}

void IAPDeviceManager::destroyAllDevice() {
    Iap2CallbackManager *pCallBack = Iap2CallbackManager::getInstance();

    if (pCallBack != nullptr) {
        pCallBack->destroyAllDevice();
    }
}

void IAPDeviceManager::usbRoleSwitch(USBMODE mode) {
    int ret = 0;
    switch (mode) {
        case USB_MODE_DEVICE: {
            ret = property_set("sys.otg.mode", "peripheral");
            Iap2Log::d("set sys.otg.mode returns %d\n", ret);
            break;
        }
        case USB_MODE_HOST: {
            ret = property_set("sys.otg.mode", "host");
            Iap2Log::d("set sys.otg.mode returns %d\n", ret);
            break;
        }
        default: {
            return;
        }
    }
#if 0
    char cmd[100] = {0};

    switch (mode) {
        case USB_MODE_DEVICE: {
            snprintf(cmd, sizeof(cmd), "echo peripheral > /sys/devices/soc/6a00000.ssusb/mode");
        } break;

        case USB_MODE_HOST: {
            snprintf(cmd, sizeof(cmd), "echo host > /sys/devices/soc/6a00000.ssusb/mode");
        } break;

        default: { return; }
    }

    execShellCmd(cmd);
#endif
}

bool IAPDeviceManager::getCurUsbMode(USBMODE *mode) {
    std::vector<std::string> recvResult;
    const char *cmd = "cat /sys/devices/soc/6a00000.ssusb/mode";
    int n = execShellCmd(cmd, &recvResult);

    if (n < 0) {
        return false;
    }

    std::string result = recvResult[0];
    Iap2Log::d("getCurUsbMode result = %s \n", result.c_str());

    if (strstr(result.c_str(), "host") != nullptr) {
        *mode = USB_MODE_HOST;
    } else if (strstr(result.c_str(), "peripheral") != nullptr) {
        *mode = USB_MODE_DEVICE;
    } else {
        recvResult.clear();
        return false;
    }

    recvResult.clear();
    return true;
}

void IAPDeviceManager::execShellCmd(const char *cmd) {
    if (cmd == nullptr) {
        Iap2Log::e("IAPDeviceManager::execShellCmd cmd is null!");
        return;
    }

    FILE *pp = popen(cmd, "r");  // create pipe

    if (!pp) {
        Iap2Log::e("IAPDeviceManager::execShellCmd popen failed! cmd = %s\n", cmd);
        return;
    }

    pclose(pp);  // close pipe
}

int IAPDeviceManager::execShellCmd(const char *cmd, std::vector<std::string> *resvec) {
    if (cmd == nullptr || resvec == nullptr) {
        Iap2Log::e("IAPDeviceManager::execShellCmd cmd is null!");
        return -1;
    }

    resvec->clear();

    /**
     * Do some commands by code rather than by running scripts
     */
    if (strncmp(cmd, "MFI_RESET:", strlen("MFI_RESET:")) == 0) {
        // Reset MFI
        char value[128];
        int preLen = strlen("MFI_RESET:");
        char propValue[100];

        property_get("mfi.gpio", propValue, "");
        snprintf(value, sizeof(value), "%s 100 %s", propValue, &cmd[preLen]);
        Iap2Log::d("execShellCmd MFI_RESET %s", value);

        FILE *fp = fopen("/sys/devices/platform/gpio-ctrl/gpio_pulse", "w");
        if (fp != NULL) {
            fwrite(value, 1, strlen(value) + 1, fp);
            fclose(fp);
        } else {
            Iap2Log::e("execShellCmd: can't open /sys/devices/platform/gpio-ctrl/gpio_pulse");
        }
    } else {
        // Run scripts directly
        FILE *pp = popen(cmd, "r");  // create pipe

        if (!pp) {
            Iap2Log::e("IAPDeviceManager::execShellCmd popen failed! cmd = %s\n", cmd);
            return -2;
        }

        // Temporarily read a row of cache
        char tmp[1024] = {0};

        while (fgets(tmp, sizeof(tmp), pp) != NULL) {
            if (strlen(tmp) > 0 && tmp[strlen(tmp) - 1] == '\n') {
                tmp[strlen(tmp) - 1] = '\0';  // Remove line breaks
            }

            resvec->push_back(tmp);
            memset(tmp, 0, sizeof(tmp));
        }

        pclose(pp);  // close pipe
    }
    return resvec->size();
}

int IAPDeviceManager::startInfoUpdate(uint32_t devicehandle) {
    Iap2Log::d("startInfoUpdate devicehandle:%d", devicehandle);
    Iap2CallbackManager *pCallBack = Iap2CallbackManager::getInstance();
    DeviceConfig *pDeviceConfig = pCallBack->getDeviceConfigByDeviceId(devicehandle);

    if (pDeviceConfig == NULL) {
        Iap2Log::d("startInfoUpdate pDeviceConfig failed!");
        return 0;
    }

    int supportMediaLibAccess = pDeviceConfig->mIapConfig.supportMediaLibAccess;
    Iap2Log::d("startInfoUpdate supportMediaLibAccess:%d", supportMediaLibAccess);
    if (supportMediaLibAccess == FEATURE_SUPPORT) {
        Iap2Log::d("startInfoUpdate start update media database!");
        iPod_StartMediaLibraryAccess(pDeviceConfig->mHandler);
    }
    char vehicleType[100] = {0};
    property_get("debug.vehicle.type", vehicleType, NULL);
    Iap2Log::d("startInfoUpdate vehicleType = %s \n", vehicleType);
    // CACAQ-14408,  get support info from iap
    bool supportCommUpdate = pDeviceConfig->mIapConfig.supportCommUpdate;
    /**
     * CACDF-81493 / CACAQ-14408
     * Call Start Communication Update only when supportCommUpdate.
     */
    if (supportCommUpdate) {
        Iap2Log::d("startInfoUpdate start communicationupdate!");
        iPod_StartCommunicationsUpdates(pDeviceConfig->mHandler);
    }
    /**
     * CACDF-63844.
     * Support Call List and initialize call for all Gen2 CarLines.
     * Because all Gen2 CarLines support PhoneWidget except 500BEV.
     */
    if (strncmp(vehicleType, "500BEV", strlen("500BEV")) != 0) {
        Iap2Log::d("startInfoUpdate start update recent/favorite");
        iPod_StartListUpdates(pDeviceConfig->mHandler);
    }
    /**
     * CACSS-11594.
     * Support TurnByTurn information carline : Gen4 M1 with Navi.
     */
    if (pDeviceConfig->mIapConfig.routeGuidanceInfo != NULL) {
        iPod_StartRouteGuidanceUpdates(pDeviceConfig->mHandler);
        Iap2Log::d("Start Route guidance!");
    }
    iPod_StartNowPlayingUpdates(pDeviceConfig->mHandler);
    return 0;
}

int IAPDeviceManager::getCarPlayRecentList(void *handle, int startIndex, int count,
                                    CarPlayRecentList *recentlist) {
    Iap2Log::i("IAPDeviceManager::getCarPlayRecentList startIndex = %d,count = %d\n",
               startIndex, count);

    recentlist->size = count;
    recentlist->totalnum = gCarPlayRecentList.totalnum;
    recentlist->start = startIndex;
    recentlist->end = startIndex + count - 1;

    int i = 0;
    std::list<CarPlayRecentSource>::iterator ita = gCarPlayRecentList.elements.begin();
    for (; ita != gCarPlayRecentList.elements.end(); ita++) {
        if ((i >= startIndex) && i < (startIndex + count)) {
            recentlist->elements.push_back(*ita);
        }
        i++;
    }
    Iap2Log::i("IpodMediaManager::getCarPlayRecentList end! count = %d\n", count);
    return (recentlist->elements.size() < count) ? recentlist->elements.size() : count;
}

int IAPDeviceManager::getCarPlayFavoriteList(void *handle, int startIndex, int count,
                                    CarPlayFavoriteList *favoritelist) {
    Iap2Log::i("IAPDeviceManager::getCarPlayFavoriteList startIndex = %d,count = %d\n",
               startIndex, count);

    favoritelist->size = count;
    favoritelist->totalnum = gCarPlayFavoriteList.totalnum;
    favoritelist->start = startIndex;
    favoritelist->end = startIndex + count - 1;

    int i = 0;
    std::list<CarPlayFavoriteSource>::iterator ita = gCarPlayFavoriteList.elements.begin();
    for (; ita != gCarPlayFavoriteList.elements.end(); ita++) {
        if ((i >= startIndex) && i < (startIndex + count)) {
            favoritelist->elements.push_back(*ita);
        }
        i++;
    }
    Iap2Log::i("IpodMediaManager::getCarPlayFavoriteList end! count = %d\n", count);
    return (favoritelist->elements.size() < count) ? favoritelist->elements.size() : count;
}

void IAPDeviceManager::typeConvert(const IAPConfig_H inData, DeviceConfig *outData) {
    if (outData == nullptr) {
        Iap2Log::e("IAPDeviceManager::typeConvert paramter failed!");
        return;
    }

    outData->mIapConfig.devNode = vecConvertHeapBuffer(inData.devNode);
    outData->mDeviceSerialNum = reinterpret_cast<char *>(vecConvertHeapBuffer(inData.serialNum));

    Iap2Log::i("IAPDeviceManager::inData.transport = %d\n", inData.transport);
    // convert local transport mode to iap stack transport mode.
    if ((inData.transport == TRANSPORT_TYPE_USB_CP) || (inData.transport == TRANSPORT_TYPE_USB_CL)) {
        outData->mIapConfig.transport = IAP_TRANSPORT_TYPE_USB;
    } else {
        outData->mIapConfig.transport = inData.transport;
    }
    outData->mTransportMode = inData.transport;

    outData->mIapConfig.connectMode = inData.connectMode;
    outData->mIapConfig.iapPortNum = inData.iapPortNum;
    outData->mIapConfig.eapInfoNum = inData.eapInfoNum;
    outData->mIapConfig.isWirelessCarPlayActive = inData.isWirelessCarPlayActive;
    Iap2Log::i("IAPDeviceManager::mIapConfig devNode = %s\n", outData->mIapConfig.devNode);
    Iap2Log::i("IAPDeviceManager::mIapConfig serialNum = %s\n", outData->mDeviceSerialNum);
    Iap2Log::i("IAPDeviceManager::mIapConfig transport = %d\n", outData->mIapConfig.transport);
    Iap2Log::i("IAPDeviceManager::mIapConfig connectMode = %d\n", outData->mIapConfig.connectMode);
    Iap2Log::i("IAPDeviceManager::mIapConfig isWirelessCarPlayActive = % d\n ",
               outData->mIapConfig.isWirelessCarPlayActive);
    Iap2Log::i("IAPDeviceManager::mIapConfig iapPortNum = %d\n", outData->mIapConfig.iapPortNum);
    Iap2Log::i("IAPDeviceManager::mIapConfig eapInfoNum = %d\n", outData->mIapConfig.eapInfoNum);

    // Analysis accessoryInfo
    outData->mIapConfig.accessoryInfo->Name = stringVonvertHeapBuffer(inData.accessoryInfo.Name);
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->Name = %s\n",
               outData->mIapConfig.accessoryInfo->Name);
    outData->mIapConfig.accessoryInfo->Model = stringVonvertHeapBuffer(inData.accessoryInfo.Model);
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->Model = %s\n",
               outData->mIapConfig.accessoryInfo->Model);
    outData->mIapConfig.accessoryInfo->Manufacturer =
        stringVonvertHeapBuffer(inData.accessoryInfo.Manufacturer);
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->Manufacturer = %s\n",
               outData->mIapConfig.accessoryInfo->Manufacturer);
    outData->mIapConfig.accessoryInfo->SerialNumber =
        stringVonvertHeapBuffer(inData.accessoryInfo.SerialNumber);
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->SerialNumber = %s\n",
               outData->mIapConfig.accessoryInfo->SerialNumber);
    outData->mIapConfig.accessoryInfo->fw_ver.major = inData.accessoryInfo.fw_ver.major;
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->fw_ver.major = %d\n",
               outData->mIapConfig.accessoryInfo->fw_ver.major);
    outData->mIapConfig.accessoryInfo->fw_ver.minor = inData.accessoryInfo.fw_ver.minor;
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->fw_ver.minor = %d\n",
               outData->mIapConfig.accessoryInfo->fw_ver.minor);
    outData->mIapConfig.accessoryInfo->fw_ver.revision = inData.accessoryInfo.fw_ver.revision;
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->fw_ver.revision = %d\n",
               outData->mIapConfig.accessoryInfo->fw_ver.revision);
    outData->mIapConfig.accessoryInfo->fw_ver.version =
        stringVonvertHeapBuffer(inData.accessoryInfo.fw_ver.version);
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->fw_ver.version = %s\n",
               outData->mIapConfig.accessoryInfo->fw_ver.version);
    outData->mIapConfig.accessoryInfo->hw_ver.major = inData.accessoryInfo.hw_ver.major;
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->hw_ver.major = %d\n",
               outData->mIapConfig.accessoryInfo->hw_ver.major);
    outData->mIapConfig.accessoryInfo->hw_ver.minor = inData.accessoryInfo.hw_ver.minor;
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->hw_ver.minor = %d\n",
               outData->mIapConfig.accessoryInfo->hw_ver.minor);
    outData->mIapConfig.accessoryInfo->hw_ver.revision = inData.accessoryInfo.hw_ver.revision;
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->hw_ver.revision = %d\n",
               outData->mIapConfig.accessoryInfo->hw_ver.revision);
    outData->mIapConfig.accessoryInfo->hw_ver.version =
        stringVonvertHeapBuffer(inData.accessoryInfo.hw_ver.version);
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo->hw_ver.version = %s\n",
               outData->mIapConfig.accessoryInfo->hw_ver.version);
    outData->mIapConfig.accessoryInfo->vid = inData.accessoryInfo.vid;
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo.vid = %d\n",
               outData->mIapConfig.accessoryInfo->vid);
    outData->mIapConfig.accessoryInfo->pid = inData.accessoryInfo.pid;
    Iap2Log::i("IAPDeviceManager::mIapConfig accessoryInfo.pid = %d\n",
               outData->mIapConfig.accessoryInfo->pid);

    // Analysis eapinfo
    if (inData.eapInfoNum > 0) {
        for (int i = 0; i < inData.eapInfoNum; i++) {
            outData->mIapConfig.eapInfo[i].EAPID = inData.eapInfo[i].EAPID;
            outData->mIapConfig.eapInfo[i].NativeTransportID = inData.eapInfo[i].NativeTransportID;
            outData->mIapConfig.eapInfo[i].EAPMatchAction = inData.eapInfo[i].EAPMatchAction;
            outData->mIapConfig.eapInfo[i].IsIAP2orNative = inData.eapInfo[i].IsIAP2orNative;
            outData->mIapConfig.eapInfo[i].SupportCarPlay = inData.eapInfo[i].SupportCarPlay;
            outData->mIapConfig.eapInfo[i].EAPName =
                stringVonvertHeapBuffer(inData.eapInfo[i].EAPName);
        }
    }

    // Analysis vehicleInfo
        outData->mIapConfig.vehicle->EngineType[0] = inData.vehicle.EngineType;
        Iap2Log::i("IAPDeviceManager::mIapConfig vehicle->EngineType = %d\n",
                   outData->mIapConfig.vehicle->EngineType[0]);
        outData->mIapConfig.vehicle->DisplayName = stringVonvertHeapBuffer(inData.vehicle.DisplayName);
        Iap2Log::i("IAPDeviceManager::mIapConfig vehicle->DisplayName = %s\n",
                   outData->mIapConfig.vehicle->DisplayName);

    // Analysis routeGuidanceInfo
    if (inData.isHaveRouteGuidanceInfo) {
        outData->mIapConfig.routeGuidanceInfo->uMaxCurrentRoadNameLength =
            inData.routeGuidanceInfo.uMaxCurrentRoadNameLength;
        outData->mIapConfig.routeGuidanceInfo->uMaxDestinationNameLength =
            inData.routeGuidanceInfo.uMaxDestinationNameLength;
        outData->mIapConfig.routeGuidanceInfo->uMaxAfterManeuverRoadNameLength =
            inData.routeGuidanceInfo.uMaxAfterManeuverRoadNameLength;
        outData->mIapConfig.routeGuidanceInfo->uMaxManeuverDescriptionLength =
            inData.routeGuidanceInfo.uMaxManeuverDescriptionLength;
        outData->mIapConfig.routeGuidanceInfo->uMaxGuidanceManeuverCapacity =
            inData.routeGuidanceInfo.uMaxGuidanceManeuverCapacity;
        int len = strlen(inData.routeGuidanceInfo.sName.c_str());
        memcpy(outData->mIapConfig.routeGuidanceInfo->sName, inData.routeGuidanceInfo.sName.c_str(),
               len);
    }
}

/**
 * @brief  get heap buffer
 * @note
 * @param  *ptr:
 * @param  len:
 * @retval
 */
uint8_t *IAPDeviceManager::getHeapBuffer(char *ptr, int len) {
    if (ptr == NULL || len <= 0) {
        return NULL;
    }

    uint8_t *buf = new uint8_t[len + 1];

    if (buf == NULL) {
        Iap2Log::e("getStackBuffer new failed!");
        return NULL;
    }

    memset(buf, 0, len + 1);
    memcpy(buf, ptr, len);
    return buf;
}

uint8_t *IAPDeviceManager::vecConvertHeapBuffer(hidl_vec<uint8_t> data) {
    int len = data.size();
    uint8_t *buf = new uint8_t[len + 1];
    if (buf == NULL) {
        Iap2Log::e("vecConvertHeapBuffer new failed!");
        return NULL;
    }
    memset(buf, 0, len + 1);
    for (int i = 0; i < len; i++) {
        buf[i] = data[i];
    }
    return buf;
}
uint8_t *IAPDeviceManager::stringVonvertHeapBuffer(hidl_string data) {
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

Mutex Iap2CallbackManager::gLock;
Iap2CallbackManager *Iap2CallbackManager::gInstance = nullptr;

Iap2CallbackManager *Iap2CallbackManager::getInstance() {
    if (gInstance != nullptr) {
        return gInstance;
    }

    Mutex::Autolock lock(gLock);

    if (gInstance == nullptr) {
        gInstance = new Iap2CallbackManager();
    }

    return gInstance;
}

void Iap2CallbackManager::IapServiceNotifyApp(void *pHandler, IAP_NOTIFY_INFO_TYPE infoType,
                                              const uint32_t infoData1, const uint32_t infoData2) {
    Iap2CallbackManager *pthis = Iap2CallbackManager::getInstance();
    DeviceConfig *pDeviceConfig = pthis->getDeviceConfigByDeviceHanlder(pHandler);
    Iap2Log::d("Iap2CallbackManager::IapServiceNotifyApp type = %d\n", infoType);

    if (pDeviceConfig != nullptr) {
        int deviceID = pDeviceConfig->mDeviceID;
        Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
            deviceID, (uint32_t)infoType, infoData1, infoData2);
        if (!val.isOk()) {
            Iap2Log::e("IapServiceNotifyApp msg=%d transaction failed!", infoType);
            return;
        }
    }
}

static hidl_vec<uint8_t> gTempVec;
static hidl_vec<uint8_t> gArtworkTempVec;
static hidl_vec<uint8_t> gCarPlayArtworkTempVec;
static int64_t gLastNotifyPlayPosition = -1;

// call state event.
static hidl_vec<uint8_t> gCallRemoteIdTempVec;
static hidl_vec<uint8_t> gCallDisplayNameTempVec;
static hidl_vec<uint8_t> gCallUuidTempVec;

void Iap2CallbackManager::IapInfoNotifyCallback(void *pHandler, IPOD_NOTIFY_INFO_TYPE infoType,
                                                const uint32_t infoData1,
                                                const uint32_t infoData2) {
    Iap2CallbackManager *pthis = Iap2CallbackManager::getInstance();
    DeviceConfig *pDeviceConfig = pthis->getDeviceConfigByDeviceHanlder(pHandler);
    Iap2Log::i("Iap2CallbackManager::IapInfoNotifyCallback type = %d, data1 = %x, data2 = %x\n",
            infoType, infoData1, infoData2);
    if (pDeviceConfig != nullptr && pHandler != NULL) {
        Iap2Log::i("Iap2CallbackManager::IapInfoNotifyCallback transport = %d\n",
            pDeviceConfig->mTransportMode);
        int deviceID = pDeviceConfig->mDeviceID;
        switch (infoType) {
            case IPOD_INFO_TYPE_ARTWORK_COMPLETE: {
                bool isForCarPlay = false;
                if ((pDeviceConfig->mTransportMode == TRANSPORT_TYPE_WIFI)
                    || (pDeviceConfig->mTransportMode == TRANSPORT_TYPE_USB_CP)) {
                    Iap2Log::d("Iap2CallbackManager::IPOD_INFO_TYPE_ARTWORK_COMPLETE for CarPlay");
                    isForCarPlay = true;
                }

                if (!isForCarPlay) {
                    // check artwork size
                    if (infoData1 <= 0) {
                        Iap2Log::d(
                            "Iap2CallbackManager::IapInfoNotifyCallback artwork size = 0!!!!");

                        // remove old artwork file
                        IpodMediaManager::getInstance()->removeArtworkFile();
                        gArtworkTempVec.resize(0);
                        Return<void> val = pDeviceConfig->mBinderCalback->onIpodEvent(
                            deviceID, (uint32_t)IAP_INFO_TYPE_ARTWORK_COMPLETE, gArtworkTempVec, 0);
                        if (!val.isOk()) {
                            Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                            return;
                        }
                        return;
                    }
                    IPOD_ARTWORK_ST artworkInfo;
                    artworkInfo.DataSize = infoData1;
                    artworkInfo.pData = reinterpret_cast<uint8_t *>(malloc(infoData1));

                    if (artworkInfo.pData == NULL) {
                        Iap2Log::e("IPOD_INFO_TYPE_ARTWORK_COMPLETE malloc buffer is NULL!");
                        return;
                    }

                    memset(artworkInfo.pData, 0, infoData1);
                    int ret = iPod_GetArtwork(pHandler, 0, &artworkInfo);

                    if (ret != IPOD_RET_OK) {
                        Iap2Log::e("IPOD_INFO_TYPE_ARTWORK_COMPLETE iPod_GetArtwork failed!");
                        free(artworkInfo.pData);
                        return;
                    }

                    // save file
                    char path[128] = {0};
                    bool bRet = IpodMediaManager::getInstance()->saveArtworkToFile(
                        artworkInfo.pData, artworkInfo.DataSize, path);

                    if (!bRet) {
                        Iap2Log::e("IPOD_INFO_TYPE_ARTWORK_COMPLETE saveArtworkToFile failed!");
                        return;
                    }
                    free(artworkInfo.pData);
                    artworkInfo.pData = nullptr;
                    // binder callback onIpodEvent
                    int len = strlen(path);
                    TypeConvert::charToVecInt8(path, len, gArtworkTempVec);
                    Iap2Log::d("ARTWORK path length = %d, path = %s, outsize = %lu\n", len, path,
                               gArtworkTempVec.size());

                    Return<void> val = pDeviceConfig->mBinderCalback->onIpodEvent(
                        deviceID, (uint32_t)IAP_INFO_TYPE_ARTWORK_COMPLETE, gArtworkTempVec, len);
                    if (!val.isOk()) {
                        Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                        return;
                    }
                } else {
                    // check artwork size
                    if (infoData1 <= 0) {
                        Iap2Log::d(
                            "Iap2CallbackManager::IapInfoNotifyCallback cp artwork size = 0!!!!");

                        // remove old artwork file
                        IpodMediaManager::getInstance()->removeCarPlayArtworkFile();
                        gCarPlayArtworkTempVec.resize(0);

                        Return<void> val = pDeviceConfig->mBinderCalback->onIpodEvent(
                            deviceID, (uint32_t)IAP_INFO_TYPE_CARPLAY_ARTWORK_COMPLETE,
                            gCarPlayArtworkTempVec, 0);
                        if (!val.isOk()) {
                            Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                            return;
                        }
                        return;
                    }

                    IPOD_ARTWORK_ST artworkInfo;
                    artworkInfo.DataSize = infoData1;
                    artworkInfo.pData = reinterpret_cast<uint8_t *>(malloc(infoData1));

                    if (artworkInfo.pData == NULL) {
                        Iap2Log::e("IPOD_INFO_TYPE_ARTWORK_COMPLETE malloc buffer is NULL!");
                        return;
                    }

                    memset(artworkInfo.pData, 0, infoData1);
                    int ret = iPod_GetArtwork(pHandler, 0, &artworkInfo);

                    if (ret != IPOD_RET_OK) {
                        Iap2Log::e("IPOD_INFO_TYPE_ARTWORK_COMPLETE iPod_GetArtwork failed!");
                        free(artworkInfo.pData);
                        return;
                    }

                    // save file
                    char path[128] = {0};
                    bool bRet = IpodMediaManager::getInstance()->saveCarPlayArtworkToFile(
                        artworkInfo.pData, artworkInfo.DataSize, path);

                    if (!bRet) {
                        Iap2Log::e("IPOD_INFO_TYPE_ARTWORK_COMPLETE saveArtworkToFile failed!");
                        return;
                    }
                    free(artworkInfo.pData);
                    artworkInfo.pData = nullptr;
                    // binder callback onIpodEvent
                    int len = strlen(path);
                    TypeConvert::charToVecInt8(path, len, gCarPlayArtworkTempVec);
                    Iap2Log::d("cp ARTWORK path len = %d, path = %s, outsize = %lu\n", len, path,
                               gCarPlayArtworkTempVec.size());

                    Return<void> val = pDeviceConfig->mBinderCalback->onIpodEvent(
                        deviceID, (uint32_t)IAP_INFO_TYPE_CARPLAY_ARTWORK_COMPLETE,
                        gCarPlayArtworkTempVec, len);
                    if (!val.isOk()) {
                        Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                        return;
                    }
                }
            } break;

            case IPOD_INFO_TYPE_SAMPLERATE: {
            } break;

            case IPOD_INFO_TYPE_DEVICE_TRANSPORTIDENTIFIER: {
                uint8_t *usbTxID = nullptr;

                // USBTransportIdentifier
                if (infoData1 == 1) {
                    iPod_GetDeviceUSBTransportIdentifier(pHandler, &usbTxID);
                    int lenUID = 0;
                    if (usbTxID != nullptr) {
                        lenUID = strlen(reinterpret_cast<char *>(usbTxID));
                    }

                    Iap2Log::d("iPod_GetDeviceUSBTransportIdentifier data = %s, lenUID = %d\n",
                               usbTxID, lenUID);
                    TypeConvert::charToVecInt8(reinterpret_cast<char *>(usbTxID), lenUID, gTempVec);
                    Return<void> val = pDeviceConfig->mBinderCalback->onIpodEvent(
                        deviceID, (uint32_t)IAP_INFO_TYPE_DEVICE_USB_TRANSPORTIDENTIFIER, gTempVec,
                        lenUID);
                    if (!val.isOk()) {
                        Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                        return;
                    }
                } else {
                    iPod_GetDeviceBTTransportIdentifier(pHandler, &usbTxID);
                    int lenUID = 0;
                    if (usbTxID != nullptr) {
                        lenUID = strlen(reinterpret_cast<char *>(usbTxID));
                    }
                    Iap2Log::d("iPod_GetDeviceBTTransportIdentifier data = %s, len = %d\n", usbTxID,
                               lenUID);
                    TypeConvert::charToVecInt8(reinterpret_cast<char *>(usbTxID), lenUID, gTempVec);
                    Return<void> val = pDeviceConfig->mBinderCalback->onIpodEvent(
                        deviceID, (uint32_t)IAP_INFO_TYPE_DEVICE_BLUETOOTH_TRANSPORTIDENTIFIER,
                        gTempVec, lenUID);
                    if (!val.isOk()) {
                        Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                        return;
                    }
                }
            } break;

            case IPOD_INFO_TYPE_DEVICE_WIRELESSCARPLAYSTATUS: {
                Iap2Log::e("IPOD_INFO_TYPE_DEVICE_WIRELESSCARPLAYSTATUS status=%d", infoData1);
                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)IPOD_INFO_TYPE_DEVICE_WIRELESSCARPLAYSTATUS, infoData1,
                    infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            } break;

            case IPOD_INFO_TYPE_CONNECTED_FOR_CARPLAY: {
                Iap2Log::e("IPOD_INFO_TYPE_CONNECTED_FOR_CARPLAY donothing");
            } break;

            case IPOD_INFO_TYPE_DEVICE_TIME_UPDATE: {
                Iap2Log::e("IPOD_INFO_TYPE_DEVICE_TIME_UPDATE");

                uint64_t secsEpoch = 0;
                int16_t tzOffset = 0;
                int8_t dstOffset = 0;

                int deviceTime = iPod_GetDeviceTime(pHandler, &secsEpoch, &tzOffset, &dstOffset);
                Iap2Log::i("IAPInterface::Iap_GetDeviceTime called, secsEpoch = %lu\n", secsEpoch);
                gTimeZoneMinute = tzOffset;

                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)IAP_INFO_TYPE_DEVICE_TIME_UPDATE, (secsEpoch >> 32),
                    (secsEpoch & 0xFFFFFFFF));
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            } break;

            case IPOD_INFO_TYPE_INIT_STATUS: {
                int ret = static_cast<int>(infoData1);
                int supportMediaLibAccess = pDeviceConfig->mIapConfig.supportMediaLibAccess;
                Iap2Log::d("IPOD_INFO_TYPE_INIT_STATUS supportMediaLibAccess:%d", supportMediaLibAccess);
                if ((pDeviceConfig->mIapConfig.connectMode == IPOD_CONNECT_USB_DEV)
                    && (ret == IPOD_INIT_OK)) {
                    Iap2Log::d("IPOD_INFO_TYPE_INIT_STATUS ipod mode,start update media database!");
                    iPod_StartMediaLibraryAccess(pHandler);
                    Iap2Log::d("IPOD_INFO_TYPE_INIT_STATUS ipod mode,start update BT connect!");
                    iPod_StartBTConnectionUpdates(pHandler);
                }
                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)infoType, infoData1, infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            } break;
            case IPOD_INFO_TYPE_POSITION_MS: {
                if (abs(infoData1 - gLastNotifyPlayPosition) < ONE_SECOND) {
                    Iap2Log::d("ignore update play progress within one second! last = %ld\n",
                               gLastNotifyPlayPosition);
                    gLastNotifyPlayPosition = infoData1 - (infoData1 % ONE_SECOND);
                    break;
                }
                // Take seconds to prevent jumps from being incoherent
                gLastNotifyPlayPosition = infoData1 - (infoData1 % ONE_SECOND);
                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)infoType, infoData1, infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            } break;
            case IPOD_INFO_TYPE_CONNECTED_FOR_IPOD: {
                // the infoType is need to change, because the 0xee is using in IpodIapNotifyInfoType
                Iap2Log::d("IPOD_INFO_TYPE_CONNECTED_FOR_IPOD deviceID = %d\n", deviceID);
                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(deviceID,
                        (uint32_t)IAP_INFO_TYPE_CONNECTED_FOR_IPOD, infoData1, infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            }
            break;
            case IPOD_INFO_TYPE_DEINIT_STATUS: {
                Iap2Log::d("IPOD_INFO_TYPE_DEINIT_STATUS deviceID = %d\n", deviceID);
                std::map<uint32, IAP2MediaList> ::iterator iter = mapFTP2Info.find(deviceID);
                if (iter != mapFTP2Info.end()) {
                    mapFTP2Info.erase(iter);
                    Iap2Log::d("IPOD_INFO_TYPE_DEINIT_STATUS delete deviceID = %d info\n", deviceID);
                }
                Iap2Log::d("mapFTP2Info size = %lu", mapFTP2Info.size());
                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)IPOD_INFO_TYPE_DEINIT_STATUS, infoData1, infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            }
            break;
            case IPOD_INFO_TYPE_NOWPLAY_PLAYBACK_LIST_UPDATE: {
                Iap2Log::d("IPOD_INFO_TYPE_NOWPLAY_PLAYBACK_LIST_UPDATE deviceID = %d check infoData1 first", deviceID);
                if (infoData1 == 0) {
                    Iap2Log::e("IPOD_INFO_TYPE_NOWPLAY_PLAYBACK_LIST_UPDATE infoData1 = %d return", infoData1);
                    return;
                }
                uint64_t highData = infoData1;
                highData = highData << 32;
                uint64_t lowData = infoData2;
                uint64_t data = highData | lowData;

                int *pData = reinterpret_cast<int *>(data);
                NowPlayingPBListUpdate_t *pNowPlayingPBListUpdate = reinterpret_cast<NowPlayingPBListUpdate_t *>(pData);
                if (pNowPlayingPBListUpdate != NULL) {
                    Iap2Log::d("pNowPlayingPBListUpdate->mediaItemCount = %d",
                        pNowPlayingPBListUpdate->mediaItemCount);
                    Iap2Log::d("pNowPlayingPBListUpdate->mediaItemStartIndex = %d",
                        pNowPlayingPBListUpdate->mediaItemStartIndex);
                    MediaItem_t *pMediaItemList = pNowPlayingPBListUpdate->pList;
                    Iap2Log::d("pMediaItemList = %p", pMediaItemList);
                    if (pMediaItemList != NULL) {
                        std::map<uint32, IAP2MediaList> ::iterator iter = mapFTP2Info.find(deviceID);
                        bool isExist = false;
                        if (pNowPlayingPBListUpdate->mediaItemStartIndex == 0) {
                            if (iter != mapFTP2Info.end()) {
                                (iter->second).items.clear();
                                Iap2Log::d("exist current deviceID info");
                                isExist = true;
                            }
                        }
                        IAP2MediaList tmpList;
                        int start = pNowPlayingPBListUpdate->mediaItemStartIndex;
                        int iNowGettingIndex = 0;
                        while (start < pNowPlayingPBListUpdate->mediaItemCount) {
                            IPODMusicSource source;
                            if (pMediaItemList->bTitleValid == 1) {
                                source.index = iNowGettingIndex;
                                source.id = pMediaItemList->pid;
                                source.name = reinterpret_cast<char *>(pMediaItemList->title);
                                source.sort = source.name;
                                source.koName = source.name;
                                // Iap2Log::d("pNowPlayingPBListUpdate source.name= %s", source.name.c_str());
                            } else {
                                source.index = iNowGettingIndex;
                                source.id = pMediaItemList->pid;
                                source.name = "";
                                source.sort = source.name;
                                source.koName = source.name;
                            }
                            if (isExist) {
                                (iter->second).items.insert(std::make_pair(source.index, source));
                            } else {
                                tmpList.items.insert(std::make_pair(source.index, source));
                            }
                            iNowGettingIndex++;
                            start++;
                            pMediaItemList++;
                        }
                        if (isExist) {
                            (iter->second).count = iNowGettingIndex;
                        } else {
                            tmpList.count = iNowGettingIndex;
                            mapFTP2Info.insert(std::make_pair(deviceID, tmpList));
                        }
                        Iap2Log::d("pNowPlayingPBListUpdate now got count = %d", iNowGettingIndex);
                        Iap2Log::d("pNowPlayingPBListUpdate finish");
                        Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(deviceID,
                                (uint32_t)IAP_INFO_TYPE_NOWPLAY_PLAYBACK_LIST_UPDATE, iNowGettingIndex , 0);
                        if (!val.isOk()) {
                            Iap2Log::e("onIpodEvent msg=%d transaction failed!", infoType);
                            return;
                        }
                    }
                }
            }
            break;
            case IPOD_INFO_TYPE_CALL_STATE_UPDATE: {
                uint64_t highData = infoData1;
                highData = highData << 32;
                uint64_t lowData = infoData2;
                uint64_t data = highData | lowData;

                int *pData = reinterpret_cast<int *>(data);

                Iap2Log::d("IPOD_INFO_TYPE_CALL_STATE_UPDATE! %p = ", pData);
                CallStateUpdateInfo_t *pCallState =
                    reinterpret_cast<CallStateUpdateInfo_t *>(pData);

                Iap2Log::d("uStatus = %d", pCallState->uStatus);
                Iap2Log::d("uStartTimestamp = %ld", pCallState->uStartTimestamp);

                uint32_t remoteIdLen = 0;
                uint32_t displayNameLen = 0;
                uint32_t uuidLen = 0;

                if (pCallState->bRemoteIDValid == 1) {
                    Iap2Log::d("sRemoteID = %s", pCallState->sRemoteID);

                    remoteIdLen = strlen(reinterpret_cast<char *>(pCallState->sRemoteID));

                    Iap2Log::d("sRemoteID len = %d", remoteIdLen);
                    TypeConvert::charToVecInt8(reinterpret_cast<char *>(pCallState->sRemoteID),
                                               remoteIdLen, gCallRemoteIdTempVec);
                }

                if (pCallState->bDisplayNameValid == 1) {
                    Iap2Log::d("sDisplayName = %s", pCallState->sDisplayName);

                    displayNameLen = strlen(reinterpret_cast<char *>(pCallState->sDisplayName));

                    Iap2Log::d("sDisplayName len = %d", displayNameLen);
                    TypeConvert::charToVecInt8(reinterpret_cast<char *>(pCallState->sDisplayName),
                                               displayNameLen, gCallDisplayNameTempVec);
                }

                if (pCallState->bCallUUIDValid == 1) {
                    Iap2Log::d("sCallUUID = %s", pCallState->sCallUUID);

                    uuidLen = strlen(reinterpret_cast<char *>(pCallState->sCallUUID));

                    Iap2Log::d("sCallUUID len = %d", uuidLen);
                    TypeConvert::charToVecInt8(reinterpret_cast<char *>(pCallState->sCallUUID),
                                               uuidLen, gCallUuidTempVec);
                }

                bool isConferenced = false;
                if (pCallState->bIsConferencedValid == 1) {
                    Iap2Log::d("isConferenced = %d", pCallState->bIsConferenced);
                    if (pCallState->bIsConferenced == 1) {
                        isConferenced = true;
                    }
                }

                Return<void> val = pDeviceConfig->mBinderCalback->onCallStateEvent(
                    deviceID, pCallState->uStatus, gCallRemoteIdTempVec, remoteIdLen,
                    gCallDisplayNameTempVec, displayNameLen, gCallUuidTempVec, uuidLen,
                    pCallState->uStartTimestamp, isConferenced);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                }
            } break;
            case IPOD_INFO_TYPE_RECENTS_LIST_AVAIL: {
                Iap2Log::d("IPOD_INFO_TYPE_RECENTS_LIST_AVAIL!");

                if (infoData1 == 1) {
                    Iap2Log::d("Recents list is avail, total count is %d", infoData2);

                    // new recents list available, clear current list.
                    gCarPlayRecentList.elements.clear();
                    gCarPlayRecentList.size = 0;
                    gCarPlayRecentList.totalnum = infoData2;

                    // there is no recent list update notification,
                    // when recent list is null.
                    // so, notify recent list is null to java.
                    if (infoData2 == 0) {
                        Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                            deviceID, IAP_INFO_TYPE_CARPLAY_RECENT_LIST_UPDATED,
                            0, 0);
                        if (!val.isOk()) {
                            Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                            return;
                        }
                    }
                } else {
                    return;
                }
            } break;
            case IPOD_INFO_TYPE_RECENTS_LIST_UPDATE: {
                Iap2Log::d("IPOD_INFO_TYPE_RECENTS_LIST_UPDATE!");
                Iap2Log::d("gCarPlayRecentList current size = %d", gCarPlayRecentList.size);

                uint64_t highData = infoData1;
                highData = highData << 32;
                uint64_t lowData = infoData2;
                uint64_t data = highData | lowData;

                int *pData = reinterpret_cast<int *>(data);
                RecentsListUpdate_t *pRecentsListUpdate =
                    reinterpret_cast<RecentsListUpdate_t *>(pData);
                Iap2Log::d("pRecentsListUpdate->uCount = %d", pRecentsListUpdate->uCount);

                RecentsList_t *pRecentsList = pRecentsListUpdate->pList;
                int i = 0;
                int validCount = 0;
                while (i < pRecentsListUpdate->uCount) {
                    CarPlayRecentSource source;
                    TypeConvert::InitCarplayRecentSource(source);
                    if (pRecentsList->bIndexValid == 1) {
                        source.index = pRecentsList->uIndex;
                    } else {
                        i++;
                        pRecentsList++;
                        gCarPlayRecentList.totalnum--;
                        continue;
                    }

                    if (pRecentsList->bRemoteIDValid == 1) {
                        source.phoneNumber = reinterpret_cast<char *>(pRecentsList->sRemoteID);
                    } else {
                        i++;
                        pRecentsList++;
                        gCarPlayRecentList.totalnum--;
                        continue;
                    }


                    if (pRecentsList->bDisplayNameValid == 1) {
                        source.name = reinterpret_cast<char *>(pRecentsList->sDisplayName);
                        Iap2Log::d("pRecentsList-->sDisplayName = %s", pRecentsList->sDisplayName);
                    } else {
                        i++;
                        pRecentsList++;
                        gCarPlayRecentList.totalnum--;
                        continue;
                    }

                    if (pRecentsList->bTypeValid == 1) {
                        source.type = pRecentsList->eType;
                    } else {
                        i++;
                        pRecentsList++;
                        gCarPlayRecentList.totalnum--;
                        continue;
                    }

                    if (pRecentsList->bLabelValid == 1) {
                        source.label = reinterpret_cast<char *>(pRecentsList->sLabel);
                    } else {
                        source.label = "";
                    }

                    if (pRecentsList->bAddressBookIDValid == 1) {
                        source.addressBookID = reinterpret_cast<char *>(pRecentsList->sAddressBookID);
                    } else {
                        source.addressBookID = "";
                    }

                    if (pRecentsList->bServiceValid == 1) {
                        source.service = pRecentsList->eService;
                    } else {
                        source.service = 0;
                    }

                    if (pRecentsList->bUnixTimestampValid == 1) {
                        source.unixTimestamp = pRecentsList->uUnixTimestamp;
                        // CACDF-88794 Make unixTimestamp consistent with the phone time.
                        source.unixTimestamp = source.unixTimestamp + (gTimeZoneMinute * 60);
                    }

                    if (pRecentsList->bDurationValid == 1) {
                        source.duration = pRecentsList->uDuration;
                    }

                    if (pRecentsList->bOccurrencesValid == 1) {
                        source.occurrences = pRecentsList->uOccurrences;
                    }

                    validCount++;
                    gCarPlayRecentList.elements.push_back(source);

                    i++;
                    pRecentsList++;
                }

                Iap2Log::d("validCount = %d", validCount);
                gCarPlayRecentList.size = gCarPlayRecentList.size + validCount;

                if (gCarPlayRecentList.size == gCarPlayRecentList.totalnum) {
                    Iap2Log::d("start onIapEventNotify IPOD_INFO_TYPE_RECENTS_LIST_UPDATE");
                    Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                        deviceID, IAP_INFO_TYPE_CARPLAY_RECENT_LIST_UPDATED, gCarPlayRecentList.totalnum, 0);
                    if (!val.isOk()) {
                        Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                        return;
                    }
                }
            } break;
            case IPOD_INFO_TYPE_FAVORITES_LIST_AVAIL: {
                Iap2Log::d("IPOD_INFO_TYPE_FAVORITES_LIST_AVAIL!");

                if (infoData1 == 1) {
                    Iap2Log::d("Favorite list is avail, total count is %d", infoData2);

                    // new favorite list available, clear current list.
                    gCarPlayFavoriteList.elements.clear();
                    gCarPlayFavoriteList.size = 0;
                    gCarPlayFavoriteList.totalnum = infoData2;

                    // there is no favorite list update notification,
                    // when favorite list is null.
                    // so, notify favorite list is null to java.
                    if (infoData2 == 0) {
                        Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                            deviceID, IAP_INFO_TYPE_CARPLAY_FAVORITE_LIST_UPDATED,
                            0, 0);
                        if (!val.isOk()) {
                            Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                            return;
                        }
                    }
                } else {
                    return;
                }
            } break;
            case IPOD_INFO_TYPE_FAVORITES_LIST_UPDATE: {
                Iap2Log::d("IPOD_INFO_TYPE_FAVORITES_LIST_UPDATE!");
                Iap2Log::d("gCarPlayFavoriteList current size = %d", gCarPlayFavoriteList.size);

                uint64_t highData = infoData1;
                highData = highData << 32;
                uint64_t lowData = infoData2;
                uint64_t data = highData | lowData;

                int *pData = reinterpret_cast<int *>(data);
                FavoritesListUpdate_t *pFavoritesListUpdate =
                    reinterpret_cast<FavoritesListUpdate_t *>(pData);
                Iap2Log::d("pFavoritesListUpdate->uCount = %d", pFavoritesListUpdate->uCount);

                FavoritesList_t *pFavoritesList = pFavoritesListUpdate->pList;

                int i = 0;
                int validCount = 0;
                while (i < pFavoritesListUpdate->uCount) {
                    CarPlayFavoriteSource source;

                    if (pFavoritesList->bIndexValid == 1) {
                        source.index = pFavoritesList->uIndex;
                    } else {
                        i++;
                        pFavoritesList++;
                        gCarPlayFavoriteList.totalnum--;
                        continue;
                    }

                    if (pFavoritesList->bRemoteIDValid == 1) {
                        source.phoneNumber = reinterpret_cast<char *>(pFavoritesList->sRemoteID);
                    } else {
                        i++;
                        pFavoritesList++;
                        gCarPlayFavoriteList.totalnum--;
                        continue;
                    }


                    if (pFavoritesList->bDisplayNameValid == 1) {
                        source.name = reinterpret_cast<char *>(pFavoritesList->sDisplayName);
                        Iap2Log::d("pFavoritesList->sDisplayName = %s", pFavoritesList->sDisplayName);
                    } else {
                        i++;
                        pFavoritesList++;
                        gCarPlayFavoriteList.totalnum--;
                        continue;
                    }

                    if (pFavoritesList->bLabelValid == 1) {
                        source.label = reinterpret_cast<char *>(pFavoritesList->sLabel);
                    } else {
                        source.label = "";
                    }

                    if (pFavoritesList->bAddressBookIDValid == 1) {
                        source.addressBookID = reinterpret_cast<char *>(pFavoritesList->sAddressBookID);
                    } else {
                        source.addressBookID = "";
                    }

                    if (pFavoritesList->bServiceValid == 1) {
                        source.service = pFavoritesList->eService;
                    } else {
                        source.service = 0;
                    }

                    gCarPlayFavoriteList.elements.push_back(source);
                    validCount++;

                    i++;
                    pFavoritesList++;
                }

                Iap2Log::d("validCount = %d", validCount);
                gCarPlayFavoriteList.size = gCarPlayFavoriteList.size + validCount;

                if (gCarPlayFavoriteList.size == gCarPlayFavoriteList.totalnum) {
                    Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                         deviceID, IAP_INFO_TYPE_CARPLAY_FAVORITE_LIST_UPDATED,
                         gCarPlayFavoriteList.totalnum, 0);
                    if (!val.isOk()) {
                        Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                        return;
                    }
                }
            } break;
            case IPOD_INFO_TYPE_TRANSPORT_ERROR: {
                Iap2Log::d("IPOD_INFO_TYPE_TRANSPORT_ERROR!");

                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)IAP_INFO_TYPE_CARPLAY_TRANSPORT_POLL_ERROR, infoData1,
                    infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            } break;
            case IPOD_INFO_TYPE_THREAD_EXIT_BLOCK: {
                Iap2Log::d("IPOD_INFO_TYPE_THREAD_EXIT_BLOCK!");

                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)IAP_INFO_TYPE_CARPLAY_THREAD_EXIT_BLOCK, infoData1,
                    infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            } break;
            case IPOD_INFO_TYPE_CARPLAY_AVAILABILITY_WIRED: {
                Iap2Log::d("IPOD_INFO_TYPE_CARPLAY_AVAILABILITY_WIRED!");

                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)IAP_INFO_TYPE_CARPLAY_AVAILABILITY_WIRED, infoData1,
                    infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            } break;
            case IPOD_INFO_TYPE_USB_TRANSPORT_IDENTIFIER: {
                Iap2Log::d("IPOD_INFO_TYPE_USB_TRANSPORT_IDENTIFIER!");

                /*Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)IAP_INFO_TYPE_USB_TRANSPORT_IDENTIFIER, infoData1,
                    infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }*/
            } break;
            case IPOD_INFO_TYPE_CARPLAY_AVAILABILITY_WIRELESS: {
                Iap2Log::d("IPOD_INFO_TYPE_CARPLAY_AVAILABILITY_WIRELESS!");

                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)IAP_INFO_TYPE_CARPLAY_AVAILABILITY_WIRELESS, infoData1,
                    infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            } break;
            case IPOD_INFO_TYPE_BT_TRANSPORT_IDENTIFIER: {
                Iap2Log::d("IPOD_INFO_TYPE_BT_TRANSPORT_IDENTIFIER!");

                /*Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)IAP_INFO_TYPE_BT_TRANSPORT_IDENTIFIER, infoData1,
                    infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }*/
            } break;
            case IPOD_INFO_TYPE_START_VEHICLE_STATUS: {
                Iap2Log::d("IPOD_INFO_TYPE_START_VEHICLE_STATUS!");
                uint8_t rangeTypeValid = 0;
                uint64_t highData = infoData1;
                highData = highData << 32;
                uint64_t lowData = infoData2;
                uint64_t data = highData | lowData;

                int *pData = reinterpret_cast<int *>(data);
                VehicleStatusUpdate_t *pVechicleStatus =
                    reinterpret_cast<VehicleStatusUpdate_t *>(pData);
                Iap2Log::d("IPOD_INFO_TYPE_START_VEHICLE_STATUS bRangeWarningValid:%d", pVechicleStatus->bRangeWarningValid);
                if (pDeviceConfig->mIapConfig.vehicle->EngineType[0] == ENGINE_TYPE_Gasoline) {
                    Iap2Log::d("IPOD_INFO_TYPE_START_VEHICLE_STATUS bRangeGasolineValid:%d", pVechicleStatus->bRangeGasolineValid);
                    rangeTypeValid = pVechicleStatus->bRangeGasolineValid;
                } else if (pDeviceConfig->mIapConfig.vehicle->EngineType[0] == ENGINE_TYPE_Diesel) {
                    Iap2Log::d("IPOD_INFO_TYPE_START_VEHICLE_STATUS bRangeDieselValid:%d", pVechicleStatus->bRangeDieselValid);
                    rangeTypeValid = pVechicleStatus->bRangeDieselValid;
                } else if (pDeviceConfig->mIapConfig.vehicle->EngineType[0] == ENGINE_TYPE_Electric) {
                    Iap2Log::d("IPOD_INFO_TYPE_START_VEHICLE_STATUS bRangeElectricValid:%d", pVechicleStatus->bRangeElectricValid);
                    rangeTypeValid = pVechicleStatus->bRangeElectricValid;
                } else if (pDeviceConfig->mIapConfig.vehicle->EngineType[0] == ENGINE_TYPE_CNG) {
                    Iap2Log::d("IPOD_INFO_TYPE_START_VEHICLE_STATUS bRangeCNGValid:%d", pVechicleStatus->bRangeCNGValid);
                    rangeTypeValid = pVechicleStatus->bRangeCNGValid;
                }

                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)IAP_INFO_TYPE_START_VEHICLE_STATUS, pVechicleStatus->bRangeWarningValid,
                    rangeTypeValid);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            } break;
            case IPOD_INFO_TYPE_STOP_VEHICLE_STATUS: {
                Iap2Log::d("IAP_INFO_TYPE_STOP_VEHICLE_STATUS!");

                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)IAP_INFO_TYPE_STOP_VEHICLE_STATUS, infoData1,
                    infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            } break;
            case IPOD_INTO_TYPE_STARTBLUETOOTHPAIRING: {
                Iap2Log::d("IPOD_INTO_TYPE_STARTBLUETOOTHPAIRING!");
            } break;
            case IPOD_INTO_TYPE_STOPBLUETOOTHPAIRING: {
                Iap2Log::d("IPOD_INTO_TYPE_STOPBLUETOOTHPAIRING!");
            } break;
            default: {
                // binder callback onIapEventNotify
                Return<void> val = pDeviceConfig->mBinderCalback->onIapEventNotify(
                    deviceID, (uint32_t)infoType, infoData1, infoData2);
                if (!val.isOk()) {
                    Iap2Log::e("onIapEventNotify msg=%d transaction failed!", infoType);
                    return;
                }
            }
        }
    }
}

static hidl_vec<uint8_t> gEapRevcTempVec;

void Iap2CallbackManager::IapEapRecvDataCallBack(void *pHandler, uint16_t sessionID, uint8_t *data,
                                                 uint32_t datalen) {
    Iap2Log::i("Iap2CallbackManager::IapEapRecvDataCallBack sessionID = %d\n", sessionID);
    Iap2CallbackManager *pthis = Iap2CallbackManager::getInstance();
    DeviceConfig *pDeviceConfig = pthis->getDeviceConfigByDeviceHanlder(pHandler);

    if (pDeviceConfig != nullptr) {
        int deviceID = pDeviceConfig->mDeviceID;
        // binder callback onEapRecvDataNotift
        TypeConvert::charToVecInt8(reinterpret_cast<char *>(data), datalen, gEapRevcTempVec);
        Return<void> val = pDeviceConfig->mBinderCalback->onEapRecvDataNotify(
            deviceID, sessionID, gEapRevcTempVec, datalen);
        if (!val.isOk()) {
            Iap2Log::e("IapEapRecvDataCallBack msg=%d transaction failed!", sessionID);
            return;
        }
    }
}

// route guidance event
static hidl_vec<uint8_t> gCurrentRoadNameVec;
static hidl_vec<uint8_t> gDistanceBetweenManeuverDisplayStringVec;

void Iap2CallbackManager::IapRouteGuidanceCallBack(void *pHandler, IPOD_ROUTEGUIDANCE_TYPE type,
                                                   void *data) {
    Iap2Log::i("Iap2CallbackManager::IapRouteGuidanceCallBack type = %d\n", type);
    Iap2CallbackManager *pthis = Iap2CallbackManager::getInstance();
    DeviceConfig *pDeviceConfig = pthis->getDeviceConfigByDeviceHanlder(pHandler);

    if (data == nullptr) {
        return;
    }

    if (pDeviceConfig != nullptr) {
        switch (type) {
            case IPOD_ROUTEGUIDANCE_TYPE_UPDATE: {
                RouteGuidanceUpdate_t *pRouteGuidance =
                    reinterpret_cast<RouteGuidanceUpdate_t *>(data);

                uint32_t currentRoadNameLen = 0;
                uint32_t distanceToNextManeuverDisplayStrLen = 0;

                Iap2Log::d("eState = %d eManeuverState = %d eDisplayUnits = %d",
                    pRouteGuidance->eState, pRouteGuidance->eManeuverState,
                    pRouteGuidance->eDistanceToNextManeuverDisplayUnits);

                if (pRouteGuidance->bCurrentRoadNameValid == 1) {
                    currentRoadNameLen = strlen(reinterpret_cast<char *>(pRouteGuidance->sCurrentRoadName));
                    TypeConvert::charToVecInt8(reinterpret_cast<char *>(pRouteGuidance->sCurrentRoadName),
                                               currentRoadNameLen, gCurrentRoadNameVec);
                }
                int deviceID = pDeviceConfig->mDeviceID;
                Return<void> val = pDeviceConfig->mBinderCalback->onRouteGuidanceEvent(
                    deviceID, pRouteGuidance->eState, pRouteGuidance->uManeuverCount,
                    gCurrentRoadNameVec, currentRoadNameLen);
                if (!val.isOk()) {
                    Iap2Log::e("onRouteGuidanceEvent msg=%d transaction failed!", type);
                }
            } break;
            case IPOD_ROUTEGUIDANCE_TYPE_MANEUVER_UPDATE: {
                RouteGuidanceManeuverUpdate_t *pRouteGuidanceManeuver =
                    reinterpret_cast<RouteGuidanceManeuverUpdate_t *>(data);
                uint32_t distanceBetweenManeuverDisplayStringLen = 0;

                Iap2Log::d("eManeuverType = %d eDrivingSide = %d ExitAngle = %d DisplayUnits = %d",
                    pRouteGuidanceManeuver->eManeuverType,
                    pRouteGuidanceManeuver->eDrivingSide,
                    pRouteGuidanceManeuver->iJunctionElementExitAngle,
                    pRouteGuidanceManeuver->eDistanceBetweenManeuverDisplayUnits);

                if (pRouteGuidanceManeuver->bDistanceBetweenManeuverDisplayStrValid ==1) {
                    distanceBetweenManeuverDisplayStringLen =
                        strlen(reinterpret_cast<char *>(pRouteGuidanceManeuver->
                            sDistanceBetweenManeuverDisplayStr));

                    Iap2Log::d("sDistanceBetweenManeuverDisplayStringLen len = %d",
                                                distanceBetweenManeuverDisplayStringLen);
                    TypeConvert::charToVecInt8(reinterpret_cast<char *>(
                                                pRouteGuidanceManeuver->sDistanceBetweenManeuverDisplayStr),
                                                distanceBetweenManeuverDisplayStringLen,
                                                gDistanceBetweenManeuverDisplayStringVec);
                }
                int deviceID = pDeviceConfig->mDeviceID;
                Return<void> val = pDeviceConfig->mBinderCalback->onRouteGuidanceManeuverEvent(
                    deviceID,
                    pRouteGuidanceManeuver->eManeuverType,
                    gDistanceBetweenManeuverDisplayStringVec,
                    distanceBetweenManeuverDisplayStringLen,
                    pRouteGuidanceManeuver->eDistanceBetweenManeuverDisplayUnits,
                    pRouteGuidanceManeuver->eDrivingSide,
                    pRouteGuidanceManeuver->iJunctionElementExitAngle);
                if (!val.isOk()) {
                    Iap2Log::e("onRouteGuidanceManeuverEvent msg=%d transaction failed!", type);
                }
            } break;
            default: {
                    Iap2Log::e("IapRouteGuidanceCallBack default", type);
                    break;
            }
        }
    }
}

DeviceConfig *Iap2CallbackManager::getDeviceConfigByDeviceHanlder(void *handler) {
    int count = mIapDeviceConfigList.size();

    if (count <= 0) {
        return nullptr;
    }

    Mutex::Autolock lock(gLock);
    std::list<DeviceConfig *>::iterator outData = mIapDeviceConfigList.begin();

    for (outData = mIapDeviceConfigList.begin(); outData != mIapDeviceConfigList.end(); outData++) {
        if ((*outData)->mHandler == handler) {
            return *outData;
        }
    }

    return nullptr;
}

DeviceConfig *Iap2CallbackManager::getDeviceConfigByDeviceId(int deviceID) {
    int count = mIapDeviceConfigList.size();

    if (count <= 0) {
        return nullptr;
    }

    Mutex::Autolock lock(gLock);
    std::list<DeviceConfig *>::iterator outData;

    for (outData = mIapDeviceConfigList.begin(); outData != mIapDeviceConfigList.end(); outData++) {
        if ((*outData)->mDeviceID == deviceID) {
            return *outData;
        }
    }

    return nullptr;
}

void Iap2CallbackManager::addDevice(DeviceConfig *deviceConfig) {
    if (deviceConfig == nullptr) {
        return;
    }

    Mutex::Autolock lock(gLock);
    // check is exist
    bool bRet = checkIsExist(deviceConfig);

    if (bRet) {
        Iap2Log::d("Iap2CallbackManager::addDevice is exist!");
        return;
    }

    mIapDeviceConfigList.push_back(deviceConfig);
    Iap2Log::d("Iap2CallbackManager::addDevice is ok! handle = %d", deviceConfig->mDeviceID);
}

void Iap2CallbackManager::removeDevice(int deviceId) {
    int count = mIapDeviceConfigList.size();

    if (count <= 0) {
        return;
    }

    Mutex::Autolock lock(gLock);
    std::list<DeviceConfig *>::iterator outData = mIapDeviceConfigList.begin();

    while (outData != mIapDeviceConfigList.end()) {
        if ((*outData)->mDeviceID == deviceId) {
            DeviceConfig *pDevice = *outData;
            mIapDeviceConfigList.remove(*outData);
            Iap2Log::d("Iap2CallbackManager::removeDevice is ok! handle = %d", pDevice->mDeviceID);
            release((pDevice));
            return;
        }

        outData++;
    }
}

void Iap2CallbackManager::destroyAllDevice() {
    int count = mIapDeviceConfigList.size();
    Iap2Log::d("destroyAllDevice start! list size =%d\n", count);

    if (count <= 0) {
        return;
    }

    std::list<DeviceConfig *> iapDeviceConfigListTemp;
    {
        Mutex::Autolock lock(gLock);
        std::list<DeviceConfig *>::iterator outData = mIapDeviceConfigList.begin();
        while (outData != mIapDeviceConfigList.end()) {
            iapDeviceConfigListTemp.push_back((*outData));
            outData++;
        }
    }

    std::list<DeviceConfig *>::iterator outDataTemp = iapDeviceConfigListTemp.begin();
    while (outDataTemp != iapDeviceConfigListTemp.end()) {
        // call iap lib deinit
        Iap2Log::d("destroyAllDevice outData->handle: %d\n", (*outDataTemp)->mDeviceID);
        int nRet = iPod_DeInit((*outDataTemp)->mHandler);
        Iap2Log::d("destroyAllDevice iPod_DeInit result = %d\n", nRet);
        // call iap lib destroy
        nRet = iPod_Destroy((*outDataTemp)->mHandler);
        Iap2Log::d("destroyAllDevice result = %d\n", nRet);
        outDataTemp++;
    }
    iapDeviceConfigListTemp.clear();

    {
        Mutex::Autolock lock(gLock);
        std::list<DeviceConfig *>::iterator outData = mIapDeviceConfigList.begin();
        while (outData != mIapDeviceConfigList.end()) {
            release((*outData));
            outData++;
        }
        mIapDeviceConfigList.clear();
    }
    Iap2Log::d("destroyAllDevice exit!\n");
}

void Iap2CallbackManager::clearDevice() {
    int count = mIapDeviceConfigList.size();

    if (count <= 0) {
        return;
    }

    std::list<DeviceConfig *>::iterator outData = mIapDeviceConfigList.begin();

    while (outData != mIapDeviceConfigList.end()) {
        release((*outData));
        outData++;
    }

    mIapDeviceConfigList.clear();
}

bool Iap2CallbackManager::isAddDevice(const char *devnode, uint8_t connectMode, uint8_t transport) {
    if (devnode == nullptr) {
        return false;
    }

    int count = mIapDeviceConfigList.size();

    if (count <= 0) {
        return false;
    }

    Mutex::Autolock lock(gLock);
    std::list<DeviceConfig *>::iterator outData;

    for (outData = mIapDeviceConfigList.begin(); outData != mIapDeviceConfigList.end(); outData++) {
        const char *tmpStr = reinterpret_cast<const char *>((*outData)->mIapConfig.devNode);

        // CACDF-53979.
        // As transport define between java and iaplib is different.
        // Java define is record in mTransportMode.
        if ((strcmp(tmpStr, devnode) == 0) && (*outData)->mIapConfig.connectMode == connectMode &&
            (*outData)->mTransportMode == transport) {
            return true;
        }
    }

    return false;
}

void *Iap2CallbackManager::getDeviceHandlerById(int deviceID) {
    int count = mIapDeviceConfigList.size();

    if (count <= 0) {
        return nullptr;
    }

    Mutex::Autolock lock(gLock);
    std::list<DeviceConfig *>::iterator outData;

    for (outData = mIapDeviceConfigList.begin(); outData != mIapDeviceConfigList.end(); outData++) {
        if ((*outData)->mDeviceID == deviceID) {
            return (*outData)->mHandler;
        }
    }

    return nullptr;
}
bool Iap2CallbackManager::setDeviceDestroyStatus(int deviceID, bool isDeinit) {
    int count = mIapDeviceConfigList.size();

    if (count <= 0) {
        return false;
    }

    Mutex::Autolock lock(gLock);
    std::list<DeviceConfig *>::iterator outData;
    for (outData = mIapDeviceConfigList.begin(); outData != mIapDeviceConfigList.end(); outData++) {
        if ((*outData)->mDeviceID == deviceID) {
            (*outData)->mIsDeinitFalg = isDeinit;
            return true;
        }
    }
    return false;
}

bool Iap2CallbackManager::checkIsExist(DeviceConfig *deviceConfig) {
    if (deviceConfig == nullptr) {
        Iap2Log::d("Iap2CallbackManager::checkIsExist deviceConfig = null!");
        return true;
    }

    int count = mIapDeviceConfigList.size();

    if (count <= 0) {
        return false;
    }

    const char *devNode = reinterpret_cast<const char *>(deviceConfig->mIapConfig.devNode);
    std::list<DeviceConfig *>::iterator outData;
    Iap2Log::d("Iap2CallbackManager::checkIsExist devNode = %s\n", devNode);

    for (outData = mIapDeviceConfigList.begin(); outData != mIapDeviceConfigList.end(); outData++) {
        const char *tmpStr = reinterpret_cast<const char *>((*outData)->mIapConfig.devNode);

        if (strcmp(tmpStr, devNode) == 0 &&
            deviceConfig->mTransportMode == (*outData)->mTransportMode) {
            return true;
        }
    }

    return false;
}

DeviceConfig *Iap2CallbackManager::getDeviceConfigById(int deviceid, void *handler) {
    int count = mIapDeviceConfigList.size();

    if (count <= 0) {
        return nullptr;
    }

    Mutex::Autolock lock(gLock);
    std::list<DeviceConfig *>::iterator outData;

    for (outData = mIapDeviceConfigList.begin(); outData != mIapDeviceConfigList.end(); outData++) {
        if ((*outData)->mDeviceID == deviceid && (*outData)->mHandler == handler) {
            return *outData;
        }
    }

    return nullptr;
}

bool Iap2CallbackManager::isExistNowPlayingList(int deviceID) {
    Iap2Log::d("Iap2CallbackManager::isExistNowPlayingList deviceID = %d!", deviceID);
    Mutex::Autolock lock(gLock);
    std::map<uint32, IAP2MediaList> ::iterator iter = mapFTP2Info.find(deviceID);
    if (iter == mapFTP2Info.end()) {
        Iap2Log::d("Iap2CallbackManager::isExistNowPlayingList source has not found");
        return false;
    }
    return true;
}

int Iap2CallbackManager::getNowPlayingListByDeviceId(int deviceID, int startIndex, int count,
    IPODMusicList *cpList) {
    Iap2Log::d("Iap2CallbackManager::getNowPlayingListByDeviceId deviceID = %d!", deviceID);
    Mutex::Autolock lock(gLock);
    std::map<uint32, IAP2MediaList> ::iterator iter = mapFTP2Info.find(deviceID);
    if (iter == mapFTP2Info.end()) {
        Iap2Log::d("Iap2CallbackManager::getNowPlayingListByDeviceId source has not found");
        return -1;
    }

    int actualCount = (iter->second).count;
    int i = 0;
    int tmpCount = 0;
    if ((startIndex < actualCount) && ((startIndex + count) <= actualCount)) {
        i = startIndex;
        tmpCount = count;
    } else if ((startIndex < actualCount) && ((startIndex + count) > actualCount)) {
        i = startIndex;
        tmpCount = (actualCount - startIndex);
    } else if (startIndex >= actualCount) {
        return -1;
    }
    Iap2Log::d("Iap2CallbackManager::getNowPlayingListByDeviceId i = %d tmpCount = %d", i, tmpCount);
    for ( ; i < (startIndex + tmpCount); i++) {
        IPODMusicSource source;
        source.index = i;
        source.id = (iter->second).items[i].id;
        if ((iter->second).items[i].name.empty()) {
            source.name = "Unknown";
            source.sort = "Unknown";
            source.koName = "Unknown";
        } else {
            source.name = (iter->second).items[i].name;
            source.sort = (iter->second).items[i].sort;
            source.koName = (iter->second).items[i].koName;
        }

        cpList->elements.push_back(source);
    }
    cpList->size = tmpCount;
    cpList->start = startIndex;
    cpList->end = startIndex + cpList->size - 1;
    cpList->categorytype = (iter->second).category;
    cpList->totalnum = tmpCount;
    cpList->level = -1;
    cpList->subcontents = 0;
    Iap2Log::i("IAPDeviceManager::getCpNowPlayingList cpList->size = %d\n", cpList->size);
    return cpList->size;
}

void Iap2CallbackManager::release(DeviceConfig *deviceConfig) {
    if (deviceConfig == nullptr) {
        return;
    }

    Iap2Log::d("Iap2CallbackManager::release begin!");

    if (deviceConfig->mIapConfig.devNode != nullptr) {
        Iap2Log::d("Iap2CallbackManager::release begin! mIapConfig.devNode 1");
        delete[] deviceConfig->mIapConfig.devNode;
        deviceConfig->mIapConfig.devNode = nullptr;
        Iap2Log::d("Iap2CallbackManager::release begin! mIapConfig.devNode 2");
    }

    // release accessoryInfo
    if (deviceConfig->mIapConfig.accessoryInfo != nullptr) {
        Iap2Log::d("Iap2CallbackManager::release begin! mIapConfig.accessoryInfo begin!");

        if (deviceConfig->mIapConfig.accessoryInfo->Name != nullptr) {
            delete[] deviceConfig->mIapConfig.accessoryInfo->Name;
            deviceConfig->mIapConfig.accessoryInfo->Name = nullptr;
        }

        if (deviceConfig->mIapConfig.accessoryInfo->Model != nullptr) {
            delete[] deviceConfig->mIapConfig.accessoryInfo->Model;
            deviceConfig->mIapConfig.accessoryInfo->Model = nullptr;
        }

        if (deviceConfig->mIapConfig.accessoryInfo->Manufacturer != nullptr) {
            delete[] deviceConfig->mIapConfig.accessoryInfo->Manufacturer;
            deviceConfig->mIapConfig.accessoryInfo->Manufacturer = nullptr;
        }

        if (deviceConfig->mIapConfig.accessoryInfo->SerialNumber != nullptr) {
            delete[] deviceConfig->mIapConfig.accessoryInfo->SerialNumber;
            deviceConfig->mIapConfig.accessoryInfo->SerialNumber = nullptr;
        }

        if (deviceConfig->mIapConfig.accessoryInfo->fw_ver.version != nullptr) {
            delete[] deviceConfig->mIapConfig.accessoryInfo->fw_ver.version;
            deviceConfig->mIapConfig.accessoryInfo->fw_ver.version = nullptr;
        }

        if (deviceConfig->mIapConfig.accessoryInfo->hw_ver.version != nullptr) {
            delete[] deviceConfig->mIapConfig.accessoryInfo->hw_ver.version;
            deviceConfig->mIapConfig.accessoryInfo->hw_ver.version = nullptr;
        }

        delete deviceConfig->mIapConfig.accessoryInfo;
        deviceConfig->mIapConfig.accessoryInfo = nullptr;
    }

    // release vehicle
    if (deviceConfig->mIapConfig.vehicle != nullptr) {
        Iap2Log::d("Iap2CallbackManager::release begin! mIapConfig.vehicle begin!");

        if (deviceConfig->mIapConfig.vehicle->DisplayName != nullptr) {
            delete[] deviceConfig->mIapConfig.vehicle->DisplayName;
            deviceConfig->mIapConfig.vehicle->DisplayName = nullptr;
        }

        delete deviceConfig->mIapConfig.vehicle;
        deviceConfig->mIapConfig.vehicle = nullptr;
    }

    // release eapInfo
    if (deviceConfig->mIapConfig.eapInfoNum > 0) {
        for (int i = 0; i < deviceConfig->mIapConfig.eapInfoNum; i++) {
            if (deviceConfig->mIapConfig.eapInfo[i].EAPName != nullptr) {
                delete[] deviceConfig->mIapConfig.eapInfo[i].EAPName;
                deviceConfig->mIapConfig.eapInfo[i].EAPName = nullptr;
            }
        }

        delete[] deviceConfig->mIapConfig.eapInfo;
        deviceConfig->mIapConfig.eapInfo = nullptr;
    }

    delete deviceConfig;
    deviceConfig = nullptr;
}

}  //  namespace android
