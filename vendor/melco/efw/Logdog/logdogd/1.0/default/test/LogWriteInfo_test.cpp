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

#include "LogWriteInfo.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::LogWriteInfo;

TEST(LogWriteInfoTest, test)
{
    std::cerr << "LogWriteInfoTest_0" << std::endl;
    LogWriteInfo* obj = new LogWriteInfo();
    obj->clear();
    delete obj;
    std::cerr << "LogWriteInfoTest_1" << std::endl;
}

TEST(LogWriteInfoTest, error_test)
{
    LogWriteInfo* obj = new LogWriteInfo();
    obj->clear();
    obj->getWritePostions(-1);
    obj->getWriteOrigins(-1);
    obj->getDataAddresses(-1);
    obj->getWriteSizes(-1);
    delete obj;
}

} // namespace
