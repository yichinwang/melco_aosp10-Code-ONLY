// -*- C++ -*-
/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@1.0-impl"

#include "GnssIns-ubx.h"

#include <pthread.h>
#include <functional>

#include <log/log.h>

#include <libgnssins/libgnssins.h>

#include "BufferGnss-ubx.h"

namespace vendor {
namespace mitsubishielectric {
namespace ahu {
namespace hardware {
namespace gnss {
namespace V1_0 {
namespace implementation {
namespace ubx {

static pthread_mutex_t gMutex = PTHREAD_MUTEX_INITIALIZER;
static GnssIns gGnssIns{};

static int initialize(
    GnssIns& gnssIns,
    const libgnssins::InsInput& insInput,
    const libgnssins::InsReport& insReport);

static void finalize(GnssIns& gnssIns);

/*
 * This dtor should be called by __cxa_finalize()
 * on exit (the C runtime library) or early shared library unload (dlclose()).
 */
GnssIns::~GnssIns()
{
    pthread_mutex_lock(&gMutex);
    {
        finalize(*this);
    }
    pthread_mutex_unlock(&gMutex);
}

int
GnssIns::init(
    const libgnssins::InsInput& insInput,
    const libgnssins::InsReport& insReport,
    ::android::sp<libgnssins::Batch>& batch)
{
    int ret = 0;
    pthread_mutex_lock(&gMutex);
    {
        ret = initialize(gGnssIns, insInput, insReport);
        batch = gGnssIns.batch;
    }
    pthread_mutex_unlock(&gMutex);
    return ret;
}

static int
initialize(
    GnssIns& gnssIns,
    const libgnssins::InsInput& insInput,
    const libgnssins::InsReport& insReport)
{
    // ALOGD("%s]:", __func__);

    if (gnssIns.batch != nullptr) {
        ALOGW("%s]: already initialized", __func__);
        return 0;
    }

    libgnssins::log::initialize();

    ::android::sp<libgnssins::Batch> batch =
          new libgnssins::Batch(libgnssins::bufferAllocators<BufferGnss>());
    if (batch == nullptr) {
        ALOGE("%s]: new libgnssins::Batch() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<libgnssins::ContextTiming> contextTiming =
          new libgnssins::ContextTiming();
    if (contextTiming == nullptr) {
        ALOGE("%s]: new libgnssins::ContextTiming() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<libgnssins::ContextImu> contextImu =
          new libgnssins::ContextImu(
              batch, contextTiming, libgnssins::VclCmdF980::choose());
    if (contextImu == nullptr) {
        ALOGE("%s]: new libgnssins::ContextImu() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<libgnssins::ContextIns> contextIns =
          new libgnssins::ContextIns(
              batch, contextTiming, contextImu, insInput, insReport);
    if (contextIns == nullptr) {
        ALOGE("%s]: new libgnssins::ContextIns() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<libgnssins::ThreadTiming> threadTiming =
          new libgnssins::ThreadTiming(contextTiming);
    if (threadTiming == nullptr) {
        ALOGE("%s]: new libgnssins::ThreadTiming() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<libgnssins::ThreadImu> threadImu =
          new libgnssins::ThreadImu(contextImu);
    if (threadImu == nullptr) {
        ALOGE("%s]: new libgnssins::ThreadImu() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<libgnssins::ThreadIns> threadIns =
          new libgnssins::ThreadIns(contextIns);
    if (threadIns == nullptr) {
        ALOGE("%s]: new libgnssins::ThreadIns() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<VpdCallback> vpdCallback =
          new VpdCallback(batch);
    if (vpdCallback == nullptr) {
        ALOGW("%s]: new VpdCallback() returns nullptr", __func__);
    }

    gnssIns.batch = batch;
    gnssIns.threadIns = threadIns;
    gnssIns.threadImu = threadImu;
    gnssIns.threadTiming = threadTiming;
    gnssIns.vpdCallback = vpdCallback;

    threadIns->run("ContextIns");
    threadImu->run("ContextImu");
    threadTiming->run("ContextTiming");

    if (vpdCallback != nullptr) {
        vpdCallback->subscribe();
    }

    return 0;
}

static void
finalize(GnssIns& gnssIns)
{
    // ALOGD("%s]: ", __func__);

    if (gnssIns.batch == nullptr) {
        ALOGW("%s]: not initialized", __func__);
        return;
    }

    if (gnssIns.vpdCallback != nullptr) {
        gnssIns.vpdCallback->unsubscribe();
    }

    if (gnssIns.threadIns != nullptr) {
        ALOGD("%s]: threadIns->requestExit() / join()", __func__);
        gnssIns.batch->submitMsg({libgnssins::MSG_ID_STOP, {}});
        gnssIns.threadIns->requestExit();
        // ContextIns::execute() can still wait for Batch::transact().
        gnssIns.batch->submitMsg({libgnssins::MSG_ID_STOP, {}});
        gnssIns.threadIns->join();
    }

    if (gnssIns.threadImu != nullptr) {
        ALOGD("%s]: threadImu->requestExitAndWait()", __func__);
        gnssIns.threadImu->requestExitAndWait();
        gnssIns.threadImu->tearDown();
    }

    if (gnssIns.threadTiming != nullptr) {
        ALOGD("%s]: threadTiming->requestExitAndWait()", __func__);
        gnssIns.threadTiming->requestExitAndWait();
    }

    gnssIns.vpdCallback = nullptr;
    gnssIns.threadIns = nullptr;
    gnssIns.threadImu = nullptr;
    gnssIns.threadTiming = nullptr;
    gnssIns.batch = nullptr;

    libgnssins::log::finalize();

    ALOGD("%s]: gnssIns.batch == %p", __func__, gnssIns.batch.get());
}

}  // namespace ubx
}  // namespace implementation
}  // namespace V1_0
}  // namespace gnss
}  // namespace hardware
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace vendor
