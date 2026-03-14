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

#include "exlogger/ExLoggerReconnectTimeoutThread.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::ExLoggerReconnectTimeoutThread;

ExLoggerReconnectTimeoutThread* obj = nullptr;

TEST(ExLoggerReconnectTimeoutThreadTest, initializeAndStartThread)
{
    std::cerr << "ExLoggerReconnectTimeoutThreadTest_0" << std::endl;

    obj = new ExLoggerReconnectTimeoutThread(5);

    obj->threadStart();
    sleep(1);

    obj->notifyComplete();
}

TEST(ExLoggerReconnectTimeoutThreadTest, stopAndDeleteThread)
{
    obj->threadAbort();
    obj->threadJoin();
    delete obj;
    std::cerr << "ExLoggerReconnectTimeoutThreadTest_1" << std::endl;
}

} // namespace
