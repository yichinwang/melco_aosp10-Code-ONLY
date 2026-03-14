// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@1.0-service"

#include <vendor/mitsubishielectric/ahu/hardware/gnss/1.0/IGnss.h>
#ifdef GNSS_V1_0_SERVICE_QTI_GNSS_INTERFACES
#include <vendor/qti/gnss/1.0/ILocHidlGnss.h>
#endif

#include <hidl/LegacySupport.h>

#include "SignalReceiver.h"

using ::android::hardware::registerPassthroughServiceImplementation;
using ::android::hardware::configureRpcThreadpool;
using ::android::hardware::joinRpcThreadpool;
using ::android::status_t;
using ::android::OK;

int
main(int /* argc */, char* /* argv */ [])
{
    ALOGI("%s]:", __func__);

    int ret = 0;

    SignalReceiver signalReceiver;

    ret = signalReceiver.setUp();
    if (ret != 0) {
        ALOGW("%s]: SignalReceiver::setUp: Error(%d)", __func__, ret);
    }

    configureRpcThreadpool(1 /* maxThreads */, true /* callerWillJoin */);

    status_t status;

    status = registerPassthroughServiceImplementation<
        ::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::IGnss>();
    if (status != OK) {
        ALOGE("%s]: failed to register "
              "::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::IGnss"
              ": %d",
              __func__, status);
        return status;
    }

#ifdef GNSS_V1_0_SERVICE_QTI_GNSS_INTERFACES
    status = registerPassthroughServiceImplementation<
        ::vendor::qti::gnss::V1_0::ILocHidlGnss>("gnss_vendor");
    if (status != OK) {
        ALOGI("%s]: not registered: "
              "::vendor::qti::gnss::V1_0::ILocHidlGnss"
              ": %d",
              __func__, status);
    }
#endif

    ret = signalReceiver.start();
    if (ret != 0) {
        ALOGW("%s]: SignalReceiver::start: Error(%d)", __func__, ret);
    }

    joinRpcThreadpool();

    // not reached. joinRpcThreadpool should never return.

    ret = signalReceiver.tearDown();
    if (ret != 0) {
        ALOGW("%s]: SignalReceiver::tearDown: Error(%d)", __func__, ret);
    }

    return 0;
}
