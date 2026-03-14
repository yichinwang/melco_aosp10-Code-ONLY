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

#include "LogdogDaemonVpdIf.h"
#include "externalif/RequestChecker.h"

namespace
{

using mitsubishielectric::ahu::logdogd::V1_0::implementation::
    LogdogDaemonVpdIf;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::RequestChecker;

LogdogDaemonVpdIf* obj = nullptr;

TEST(LogdogDaemonVpdIfTest, getLogSavingState)
{
    std::cerr << "LogdogDaemonVpdIfTest_0" << std::endl;
    obj = LogdogDaemonVpdIf::getInstance();

    obj->getLogSavingState();

    RequestChecker::setGetLogSavingState(false);
    RequestChecker::setIsLogSavingStateValue(true);
    obj->getLogSavingState();
    std::cerr << "LogdogDaemonVpdIfTest_1" << std::endl;
}

TEST(LogdogDaemonVpdIfTest, struct_LogdogDaemonVpdIf)
{
    LogdogDaemonVpdIf* obj2 = new LogdogDaemonVpdIf;
    delete obj2;
}

} // namespace
