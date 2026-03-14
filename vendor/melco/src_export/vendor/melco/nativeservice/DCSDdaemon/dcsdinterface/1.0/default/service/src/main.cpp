/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "../../DCSDNotifyer.h"
#include <android/log.h>
#include <hidl/HidlSupport.h>
#include <hidl/HidlTransportSupport.h>

using ::android::OK;
using ::android::sp;
using ::android::hardware::configureRpcThreadpool;
using ::android::hardware::joinRpcThreadpool;

namespace idcsd = com::mitsubishielectric::ahu::dcsdinterface::V1_0;
using idcsd::IDCSDNotifyer;
using idcsd::implementation::DCSDNotifyer;

int main()
{
    int res;
    android::sp<IDCSDNotifyer> srv = DCSDNotifyer::getInstance();
    configureRpcThreadpool(1, true /*callerWillJoin*/);
    if (srv != nullptr) {
        res = srv->registerAsService();
        if (res != 0) {
            ALOGE("Can't register instance of DCSDNotifyer, nullptr");
        }
    }
    else {
        ALOGE("Can't create instance of DCSDNotifyer, nullptr");
    }

    joinRpcThreadpool();
    return 0;
}
