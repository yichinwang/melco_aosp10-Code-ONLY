/* ===========================================================================
 * Copyright (c) 2019 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 * =========================================================================== */

#include <utils/Log.h>
#include <utils/StrongPointer.h>
#include <hidl/HidlTransportSupport.h>
#include <hidl/LegacySupport.h>
#include <hidl/HidlSupport.h>
#include "ais_hidl_camera.h"

using vendor::qti::automotive::qcarcam::V1_0::IQcarCamera;
using namespace vendor::qti::automotive::qcarcam::V1_0::implementation;
using namespace android;

using android::hardware::configureRpcThreadpool;
using android::hardware::joinRpcThreadpool;

int main(){
    ALOGE("AIS HIDL service is starting");

    android::sp<IQcarCamera> service = new ais_hidl_camera();

    configureRpcThreadpool(1, true /* callerWillJoin */);

    const status_t status = service->registerAsService();
    LOG_ALWAYS_FATAL_IF(status != OK, "registerAsService() error: status=%d", status);
    if (status == OK)
    {
        ALOGD("AIS HIDL service service is ready.");
        joinRpcThreadpool();
    } else {
        ALOGE("Could not register AIS HIDL service (%d).", status);
    }

    // In normal operation, we don't expect the thread pool to exit
    ALOGE("AIS HIDL service is shutting down");
    return -1;
}
