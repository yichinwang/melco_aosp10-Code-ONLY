/////////////////////////////////////////////////////////////////////////////////
/// Copyright (c) 2012-2018
/// All Rights Reserved by Thunder Software Technology Co., Ltd and its affiliates.
/// You may not use, copy, distribute, modify, transmit in any form this file
/// except in compliance with THUNDERSOFT in writing by applicable law.
///
/////////////////////////////////////////////////////////////////////////////////
/// @file     IAPServerMain.cpp
/// @brief    iap server
/// @details  Iap service main program
/// @version 1.0
/// @author  wangbaoli
/// @date    2019-01-20
/////////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-01-20               wangbaoli         Create.
/////////////////////////////////////////////////////////////////////////////////

#define LOG_TAG "vendor.ts.iapinterface.iap2service@1.0-service"

#include <hidl/LegacySupport.h>
#include <vendor/ts/iapinterface/iap2service/1.0/IIapInterface.h>
#include "./util/Iap2Log.h"
#include "IapInterface.h"
#include "MfiChipManager.h"


using android::hardware::defaultPassthroughServiceImplementation;
using vendor::ts::iapinterface::iap2service::V1_0::IIapInterface;
using vendor::ts::iapinterface::iap2service::V1_0::implementation::IapInterface;
using android::hardware::configureRpcThreadpool;
using android::hardware::joinRpcThreadpool;
using android::sp;
using android::status_t;
using android::OK;

int main() {
    Iap2Log::d("iapservice start! \n");
    try {
        // int n = defaultPassthroughServiceImplementation<IIapInterface>();
        android::MfiChipManager* mMfiChipManager = android::MfiChipManager::getInstance();

        sp<IIapInterface> service = new IapInterface();

        configureRpcThreadpool(1, true);

        status_t status = service->registerAsService();
        if (status == android::OK) {
            joinRpcThreadpool();
        }
    } catch (std::bad_alloc) {
        Iap2Log::d("iapservice  bad_alloc exit!!!!\n");
        return 1;
    }
    Iap2Log::d("iapservice exit!!!!\n");
    return 1;
}
