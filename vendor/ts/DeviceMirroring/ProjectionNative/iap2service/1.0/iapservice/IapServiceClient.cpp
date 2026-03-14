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

#include "IapServiceClient.h"
#include <stdio.h>
#include <utils/Log.h>
#include "../../common/IapStruDef.h"
#include "./util/Iap2Log.h"

static const char *TAG = "IapServiceClient";
namespace android {

sp<IIapInterfaceCallback> IapServiceClient::mIapBinder;
IapNativeDeathNotify IapServiceClient::nativeDeathNotify;
sp<IapServiceClient::DeathNotifier> IapServiceClient::sDeathNotifier;
bool IapServiceClient::mInit = false;

IapServiceClient::IapServiceClient() {
    mInit = false;
    mIapBinder = nullptr;
    nativeDeathNotify = nullptr;
}

IapServiceClient::~IapServiceClient() {}

bool IapServiceClient::isConnect() { return mInit; }

void IapServiceClient::setNativeDeathListener(IapNativeDeathNotify listener) {
    nativeDeathNotify = listener;
}

void IapServiceClient::setIapBinder(sp<IIapInterfaceCallback> binder) {
    if (mIapBinder == nullptr) {
        mIapBinder = binder;

        if (mIapBinder == nullptr) {
            Iap2Log::d("IapNativeClient IIapInterfaceCallback::getService == null");
        }

        if (sDeathNotifier == nullptr) {
            sDeathNotifier = new DeathNotifier();
        }

        mIapBinder->linkToDeath(sDeathNotifier, 0);
    }

    if (mIapBinder == nullptr) {
        Iap2Log::d("no iapnativeservice binder!!!");
        mInit = false;
    } else {
        Iap2Log::d("get iapnativeservice binder ok!!!");
        mInit = true;
    }
}

IapServiceClient::DeathNotifier::~DeathNotifier() {
    Iap2Log::d("IapServiceClient::DeathNotifier::~DeathNotifier()");
    mIapBinder->unlinkToDeath(sDeathNotifier);
}

void IapServiceClient::DeathNotifier::serviceDied(uint64_t cookie, const wp<IBase> &who) {
    Iap2Log::d("IapServiceClient::serviceDied::binderDied! smartprojection dead!");

    if (nativeDeathNotify != nullptr) {
        mInit = false;
        mIapBinder = nullptr;
        (*nativeDeathNotify)();
    }
}

}  // namespace android
