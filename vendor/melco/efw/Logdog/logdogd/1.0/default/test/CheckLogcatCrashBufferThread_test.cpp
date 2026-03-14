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

#include "CheckLogcatCrashBufferThread.h"

#include <functional>
#include <iostream>

#include "epoll_mock.h"
#include "fcntl_mock.h"
#include "inotify_mock.h"
#include "stat_mock.h"
#include "unistd_mock.h"

namespace
{

using namespace std::placeholders;
using mitsubishielectric::ahu::logdogdaemon::CheckLogcatCrashBufferThread;

/* ************************************************************************** */

void notifyBackupRequestCallback_test(int a, int b, int c, int d, std::string e)
{
    return;
}

CheckLogcatCrashBufferThread* thread_obj = nullptr;

class CheckLogcatCrashBufferThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions

        // create thread object for the first call
        if (thread_obj == nullptr)
        {
            thread_obj = new CheckLogcatCrashBufferThread();
        }
        else
        {
            // restart thread before each test (except the first one)
            thread_obj->threadRestart();
            // do not put anything after sleep
            sleep(1);
        }
    }

    void TearDown() override
    {
    }
};

TEST_F(CheckLogcatCrashBufferThreadTest, initializeAndStartThread)
{
    std::cerr << "CheckLogcatCrashBufferThread_0" << std::endl;
    thread_obj->initialize();

    auto f = std::bind(&notifyBackupRequestCallback_test, _1, _2, _3, _4, _5);
    thread_obj->addNotifyBackupRequestCallback(f);

    thread_obj->threadStart();
    sleep(1);
}

TEST_F(CheckLogcatCrashBufferThreadTest, checkLogcatCrashBuffer_private)
{
    thread_obj->checkLogcatCrashBuffer();
}

TEST_F(CheckLogcatCrashBufferThreadTest, checkSkipList_private)
{
    bool rtn;
    std::string process1 = "test";
    std::string process2 = "com.android.messaging";
    std::string process3 = "/system/bin/adbd";
    int crash_type;

    crash_type = mitsubishielectric::ahu::logdogdaemon::LDD_JAVA_APPLICATION_CRASH;
    rtn = thread_obj->checkSkipList(process1, crash_type);
    EXPECT_EQ(false, rtn);

    crash_type = mitsubishielectric::ahu::logdogdaemon::LDD_NATIVE_APPLICATION_CRASH;
    rtn = thread_obj->checkSkipList(process1, crash_type);
    EXPECT_EQ(false, rtn);

    crash_type = mitsubishielectric::ahu::logdogdaemon::LDD_JAVA_APPLICATION_CRASH;
    rtn = thread_obj->checkSkipList(process2, crash_type);
    EXPECT_EQ(true, rtn);

    crash_type = mitsubishielectric::ahu::logdogdaemon::LDD_NATIVE_APPLICATION_CRASH;
    rtn = thread_obj->checkSkipList(process3, crash_type);
    EXPECT_EQ(true, rtn);
}

TEST_F(CheckLogcatCrashBufferThreadTest, isNeedNotifyByLogcatMessage_private)
{
    bool rtn;
    mitsubishielectric::ahu::logdogdaemon::LogcatEntry entry;
    std::string processName = "test";
    std::string processName_empty = "";

    entry.prio = ANDROID_LOG_ERROR;
    entry.tag = "AndroidRuntime  ";
    entry.tagLen = 16;
    entry.msg = "FATAL EXCEPTION: Process: test, PID: 123  ";
    entry.msgLen = 42;
    rtn = thread_obj->isNeedNotifyByLogcatMessage(entry, processName);
    EXPECT_EQ(true, rtn);

    entry.prio = ANDROID_LOG_ERROR;
    entry.tag = "AndroidRuntime  ";
    entry.tagLen = 16;
    entry.msg = "*** FATAL EXCEPTION IN SYSTEM PROCESS: test ";
    entry.msgLen = 44;
    rtn = thread_obj->isNeedNotifyByLogcatMessage(entry, processName);
    EXPECT_EQ(true, rtn);

    entry.prio = ANDROID_LOG_FATAL;
    entry.tag = "libc    ";
    entry.tagLen = 8;
    entry.msg = "Fatal signal 456 (AAA), code 789 (BBB CCC)DDD in tid 012 (EEE), pid 123 (test)  ";
    entry.msgLen = 80;
    rtn = thread_obj->isNeedNotifyByLogcatMessage(entry, processName);
    EXPECT_EQ(false, rtn);

    entry.prio = ANDROID_LOG_FATAL;
    entry.tag = "DEBUG   ";
    entry.tagLen = 8;
    entry.msg = "pid: 123, tid: 012, name: test  >>> test <<<\n";
    entry.msgLen = 45;
    rtn = thread_obj->isNeedNotifyByLogcatMessage(entry, processName);
    EXPECT_EQ(true, rtn);

    entry.prio = ANDROID_LOG_FATAL;
    entry.tag = "libc    ";
    entry.tagLen = 8;
    entry.msg = "Fatal signal 456 (AAA), code 789 (BBB CCC)DDD in tid 012 (EEE), pid 123 (test)  ";
    entry.msgLen = 80;
    rtn = thread_obj->isNeedNotifyByLogcatMessage(entry, processName);
    EXPECT_EQ(false, rtn);

    entry.prio = ANDROID_LOG_FATAL;
    entry.tag = "DEBUG   ";
    entry.tagLen = 8;
    entry.msg = "pid: 123, tid: 012, name: test  >>>         \n";
    entry.msgLen = 45;
    rtn = thread_obj->isNeedNotifyByLogcatMessage(entry, processName_empty);
    EXPECT_EQ(true, rtn);
}

TEST_F(CheckLogcatCrashBufferThreadTest, StopAndDeleteThread)
{
    thread_obj->threadAbort();
    thread_obj->threadJoin();
    // delete thread_obj;
    std::cerr << "CheckLogcatCrashBufferThread_1" << std::endl;
}

} // namespace
