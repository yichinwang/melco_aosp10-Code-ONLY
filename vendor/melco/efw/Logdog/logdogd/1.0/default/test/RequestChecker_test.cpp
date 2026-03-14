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

#include "RequestChecker.h"

namespace
{

using mitsubishielectric::ahu::logdogd::V1_0::implementation::RequestChecker;

TEST(RequestCheckerTest, test)
{
    std::cerr << "RequestCheckerTest_0" << std::endl;
    RequestChecker::isGetLogSavingState();
    RequestChecker::setGetLogSavingState(true);
    RequestChecker::getIsLogSavingStateValue();
    RequestChecker::setIsLogSavingStateValue(true);
    std::cerr << "RequestCheckerTest_1" << std::endl;
}

} // namespace
