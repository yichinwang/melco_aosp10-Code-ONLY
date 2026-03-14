// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@2.0-service"

#include <vendor/mitsubishielectric/ahu/hardware/gnss/2.0/IGnss.h>
#include <android/hardware/gnss/2.0/IGnss.h>
#include <hidl/LegacySupport.h>
#include <loc_cfg.h>
#include <loc_misc_utils.h>
#include <dlfcn.h>

extern "C" {
#include <vndfwk-detect.h>
}

#include "SignalReceiver.h"

#ifdef ARCH_ARM_32
#define DEFAULT_HW_BINDER_MEM_SIZE 65536
#endif

using ::android::hardware::registerPassthroughServiceImplementation;
using ::android::hardware::configureRpcThreadpool;
using ::android::hardware::joinRpcThreadpool;
using ::android::status_t;
using ::android::OK;

typedef int vendorEnhancedServiceMain(int /* argc */, char* /* argv */ []);

#define GNSS_POWER_LIBNAME  "/vendor/lib64/libgnssauto_power.so"
typedef const void* (*gnssAutoPowerHandler)(void);

void initializeGnssPowerHandler() {

    void * handle = nullptr;
    const char* error = nullptr;
    gnssAutoPowerHandler getter = nullptr;

    getter = (gnssAutoPowerHandler) dlGetSymFromLib(handle, GNSS_POWER_LIBNAME,
                                                    "initGnssAutoPowerHandler");

    if (nullptr == getter) {
        /*may not be real problem for non-automotive products*/
        ALOGW("dlGetSymFromLib for getGnssAutoPowerHandler failed - may not be real problem.");
    } else {
        /*Initialize GnssAutoPowerHandler if available*/
        getter();
        ALOGI("GnssAutoPowerHandler Initialized!");
    }
}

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

    int vendorInfo = getVendorEnhancedInfo();
    bool vendorEnhanced = ( 1 == vendorInfo || 3 == vendorInfo );
    setVendorEnhanced(vendorEnhanced);

#ifdef ARCH_ARM_32
    android::hardware::ProcessState::initWithMmapSize((size_t)(DEFAULT_HW_BINDER_MEM_SIZE));
#endif
    configureRpcThreadpool(1 /* maxThreads */, true /* callerWillJoin */);

    status_t status;

    status = registerPassthroughServiceImplementation<
        ::vendor::mitsubishielectric::ahu::hardware::gnss::V2_0::IGnss>();
    if (status == OK) {
        if (vendorEnhanced) {
    #ifdef LOC_HIDL_VERSION
            #define VENDOR_ENHANCED_LIB "vendor.qti.gnss@" LOC_HIDL_VERSION "-service.so"

            void* libHandle = NULL;
            vendorEnhancedServiceMain* vendorEnhancedMainMethod = (vendorEnhancedServiceMain*)
                    dlGetSymFromLib(libHandle, VENDOR_ENHANCED_LIB, "main");
            if (NULL != vendorEnhancedMainMethod) {
                (*vendorEnhancedMainMethod)(0, NULL);
            }
    #else
            ALOGE("LOC_HIDL_VERSION not defined.");
    #endif
        } else {
            status = registerPassthroughServiceImplementation<
                ::android::hardware::gnss::V2_0::IGnss>("gnss_vendor");
            if (status != OK) {
                ALOGE("Error while registering gnss_vendor service: %d", status);
            }
        }

        initializeGnssPowerHandler();

        ret = signalReceiver.start();
        if (ret != 0) {
            ALOGW("%s]: SignalReceiver::start: Error(%d)", __func__, ret);
        }

        joinRpcThreadpool();

    } else {
        ALOGE("%s]: failed to register "
              "::vendor::mitsubishielectric::ahu::hardware::gnss::V2_0::IGnss"
              ": %d",
              __func__, status);
    }

    // not reached. joinRpcThreadpool should never return.

    ret = signalReceiver.tearDown();
    if (ret != 0) {
        ALOGW("%s]: SignalReceiver::tearDown: Error(%d)", __func__, ret);
    }

    return 0;
}
