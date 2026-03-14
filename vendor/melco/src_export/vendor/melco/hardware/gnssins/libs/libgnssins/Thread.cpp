// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "LocSvcMe_Thread"

#include "Thread.h"
#include "log/Macros.h"

namespace libgnssins {

/*
 * *WIP*
 * duplicated codes.. :-<
 */

ThreadTiming::ThreadTiming(const ::android::sp<ContextTiming>& context) :
    ::android::Thread(false),
    mContext(context)
{
}

ThreadTiming::~ThreadTiming()
{
    // *FIXME*
    // shoule be done by the thread loop?
    mContext->tearDown();
}

::android::status_t
ThreadTiming::readyToRun()
{
    if (mContext == nullptr) {
        return ::android::INVALID_OPERATION;
    }

    int ret = 1;
    while (ret > 0) {
        ret = mContext->setup(exitPending());
        if (ret < 0) {
            return ::android::INVALID_OPERATION;
        }
    }

    return ::android::NO_ERROR;
}

bool
ThreadTiming::threadLoop()
{
    if (mContext == nullptr) {
        return false;
    }

    int ret = mContext->execute(exitPending());
    if (ret < 0) {
        return false;
    }

    return true;
}


/*
 * *WIP*
 * duplicated codes.. :-<
 */

ThreadImu::ThreadImu(const ::android::sp<ContextImu>& context) :
    ::android::Thread(false),
    mContext(context),
    mSensorsDeathRecipient(nullptr)
{
}

ThreadImu::~ThreadImu()
{
    // *FIXME*
    // shoule be done by the thread loop?
    tearDown();
}

::android::status_t
ThreadImu::run(
    const char* name, int32_t priority, size_t stack)
{
    mSensorsDeathRecipient = new SensorsDeathRecipient(this);

    return Thread::run(name, priority, stack);
}

int
ThreadImu::tearDown()
{
    if (mContext == nullptr) {
        return ::android::INVALID_OPERATION;
    }

    int ret = mContext->tearDown(mSensorsDeathRecipient);
    mSensorsDeathRecipient = nullptr;

    return ret;
}

::android::status_t
ThreadImu::readyToRun()
{
    if (mContext == nullptr) {
        return ::android::INVALID_OPERATION;
    }

    int ret = 1;
    while (ret > 0) {
        ret = mContext->setup(exitPending(), mSensorsDeathRecipient);
        if (ret < 0) {
            return ::android::INVALID_OPERATION;
        }
    }

    return ::android::NO_ERROR;
}

bool
ThreadImu::threadLoop()
{
    if (mContext == nullptr) {
        return false;
    }

    int ret = mContext->execute(exitPending());
    if (ret < 0) {
        return false;
    }

    return true;
}

void
ThreadImu::serviceDied(
    uint64_t /* cookie */,
    const ::android::wp<::android::hidl::base::V1_0::IBase>& /* who */)
{
    LOC_LOGE("%s]: RESTART", __func__);
    requestExitAndWait();
    mContext->tearDown(mSensorsDeathRecipient);
    run("ContextImu");
}


/*
 * *WIP*
 * duplicated codes.. :-<
 */

ThreadIns::ThreadIns(const ::android::sp<ContextIns>& context) :
    ::android::Thread(false),
    mContext(context)
{
}

ThreadIns::~ThreadIns()
{
    // *FIXME*
    // shoule be done by the thread loop?
    mContext->tearDown();
}

::android::status_t
ThreadIns::readyToRun()
{
    if (mContext == nullptr) {
        return ::android::INVALID_OPERATION;
    }

    int ret = 1;
    while (ret > 0) {
        ret = mContext->setup(exitPending());
        if (ret < 0) {
            return ::android::INVALID_OPERATION;
        }
    }

    return ::android::NO_ERROR;
}

bool
ThreadIns::threadLoop()
{
    if (mContext == nullptr) {
        return false;
    }

    int ret = mContext->execute(exitPending());
    if (ret < 0) {
        return false;
    }

    return true;
}


}  // namespace libgnssins
