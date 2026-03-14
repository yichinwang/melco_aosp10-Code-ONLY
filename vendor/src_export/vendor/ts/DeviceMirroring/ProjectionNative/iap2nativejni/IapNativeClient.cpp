/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     IapNativeClient.h
/// @brief    iap server binder client
/// @details  iap server binder client
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               wangbaoli         Create.
/////////////////////////////////////////////////////////////////

#include "IapNativeClient.h"
#include <stdio.h>
#include <utils/Log.h>
#include "../iap2service/common/IapStruDef.h"
#include "../iap2service/1.0/iapservice/util/Iap2Log.h"

static const char *TAG = "iap_nativeClient";
namespace android {

#define GET_SERVICE_RETRY_WAIT_TIME 500000

sp<IIapInterface> IapNativeClient::mIapBinder;
IapServiceDeathNotify IapNativeClient::serviceDeathNotify;
sp<IapNativeClient::DeathNotifier> IapNativeClient::sDeathNotifier;
bool IapNativeClient::mInit = false;

IapNativeClient::IapNativeClient() {
    mInit = false;
    mIapBinder = nullptr;
    serviceDeathNotify = nullptr;
}

IapNativeClient::~IapNativeClient() {}

bool IapNativeClient::isConnect() { return mInit; }

void IapNativeClient::setServiceDeathListener(IapServiceDeathNotify listener) {
    serviceDeathNotify = listener;
}

const sp<IIapInterface> IapNativeClient::getIapBinder() {
    if (mIapBinder == nullptr) {
        do {
            Iap2Log::d("IapNativeClient start IIapInterface::tryGetService");

            /*
             * When iap service not started, the calling getService() may blocked.
             * So changed to use tryGetService().
             */
            // mIapBinder = IIapInterface::getService();
            mIapBinder = IIapInterface::tryGetService();
            if (mIapBinder != nullptr) {
                Iap2Log::d("IapNativeClient IIapInterface::tryGetService != null");
                break;
            }

            Iap2Log::d("IIapInterface::getService not published, waiting...");
            usleep(GET_SERVICE_RETRY_WAIT_TIME);
        } while (true);

        if (mIapBinder == nullptr) {
            Iap2Log::d("IapNativeClient IIapInterface::getService == null");
        }

        if (sDeathNotifier == nullptr) {
            sDeathNotifier = new DeathNotifier();
        }

        if (mIapBinder != nullptr) {
            mIapBinder->linkToDeath(sDeathNotifier, 0);
        }
    }

    if (mIapBinder == nullptr) {
        Iap2Log::d("no iapservicebinder!!!");
        mInit = false;
    } else {
        Iap2Log::d("get iapservice binder ok!!!");
        mInit = true;
    }

    return mIapBinder;
}

IapNativeClient::DeathNotifier::~DeathNotifier() {
    Iap2Log::d("IapNativeClient::DeathNotifier::~DeathNotifier()");
    mIapBinder->unlinkToDeath(sDeathNotifier);
}

void IapNativeClient::DeathNotifier::serviceDied(uint64_t cookie, const wp<IBase> &who) {
    Iap2Log::d("IapNativeClient::serviceDied::binderDied! iapService dead!");

    if (serviceDeathNotify != nullptr) {
        mInit = false;
        mIapBinder = nullptr;
        (*serviceDeathNotify)();
    }
}

}  // namespace android
