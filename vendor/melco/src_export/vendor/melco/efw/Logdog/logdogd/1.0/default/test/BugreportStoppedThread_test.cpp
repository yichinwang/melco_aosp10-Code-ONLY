/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "BugreportStoppedTimeoutThread.h"
#include "android-base/properties.h"
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public
#include <unistd.h>

namespace mitsubishielectric
{
namespace ahu
{
namespace logdogdaemon
{
    TEST(BugreportStoppedTimeoutThreadTest, threadStart)
    {
        std::cerr << "BugreportStoppedTimeoutThreadTest_0" << std::endl;
        android::base::SetProperty("logdog.bugreport", "running");

        ThreadBase* obj = new BugreportStoppedTimeoutThread(1);
        obj->threadStart();
        android::base::SetProperty("logdog.bugreport", "stopped");
        sleep(1);

        obj->threadAbort();
        obj->threadJoin();

        delete obj;
        std::cerr << "BugreportStoppedTimeoutThreadTest_1" << std::endl;
    }
} // namespace logdogdaemon
} // namespace ahu
} // namespace mitsubishielectric
