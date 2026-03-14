/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "exlogger/ExLoggerSendResultTimeoutThread.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::ExLoggerSendResultTimeoutThread;

ExLoggerSendResultTimeoutThread* obj = nullptr;

TEST(ExLoggerSendResultTimeoutThreadTest, initializeAndStartThread)
{
    std::cerr << "ExLoggerSendResultTimeoutThreadtest_0" << std::endl;

    obj = new ExLoggerSendResultTimeoutThread(5);

    obj->threadStart();
    sleep(1);

    obj->notifyComplete();
    obj->setSendResult(5);
}

TEST(ExLoggerSendResultTimeoutThreadTest, stopAndDeleteThread)
{
    obj->threadAbort();
    obj->threadJoin();
    delete obj;
    std::cerr << "ExLoggerSendResultTimeoutThreadTest_1" << std::endl;
}

} // namespace
