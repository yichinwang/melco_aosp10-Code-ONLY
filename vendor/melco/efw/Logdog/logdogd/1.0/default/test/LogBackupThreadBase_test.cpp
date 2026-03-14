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

#include "LogBackupThreadBase.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::LogBackupThreadBase;

class LogBackupThreadBaseMock : public LogBackupThreadBase
{
public:
    void test()
    {
        LogBackupThreadBase::threadPostProcess();
    }

    bool isBackupTrigger()
    {
        return false;
    }

    bool logBackupExecute()
    {
        return false;
    }
};

TEST(LogBackupThreadBaseTest, test)
{
    std::cerr << "LogBackupThreadBaseTest_0" << std::endl;
    LogBackupThreadBaseMock* obj = new LogBackupThreadBaseMock();

    obj->initialize();
    obj->notifyBackupExecute();
    obj->test();
    delete obj;
    std::cerr << "LogBackupThreadBaseTest_1" << std::endl;
}
} // namespace
