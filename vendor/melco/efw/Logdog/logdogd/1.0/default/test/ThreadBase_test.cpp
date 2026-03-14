/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "common/ThreadBase.h"
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

class TestThread : public ThreadBase
{
public:

    TestThread(const std::string &name)
        :ThreadBase(name)
    {
    }

    virtual ~TestThread() {};

    void test_protected_methods()
    {
        ThreadBase::wait_for(1);
        ThreadBase::isSetNotifyEnabled();
        ThreadBase::isNotify();
    }

protected:
    void threadProc()
    {
        return;
    }
};

class ThreadBaseTest : public ::testing::Test
{
protected:
    ThreadBase* thread_obj;
    void SetUp() override
    {
        thread_obj = new TestThread("ThreadBaseTest");
    }

    void TearDown() override
    {
        delete thread_obj;
    }
};

TEST_F(ThreadBaseTest, setBeforeRunSleepTime)
{
    std::cerr << "ThreadBaseTest_0" << std::endl;
    thread_obj->setBeforeRunSleepTime(1);
}

TEST_F(ThreadBaseTest, isAbort) { thread_obj->isAbort(); }

TEST_F(ThreadBaseTest, threadStart)
{
    ThreadBase* obj = new TestThread("ThreadBaseTest");
    obj->setBeforeRunSleepTime(1);
    obj->setSleepTime(0);
    obj->setNotifyEnabled(true);
    obj->threadStart();

    obj->threadAbort();
    obj->threadStart();
    delete obj;
}

TEST_F(ThreadBaseTest, threadJoin)
{
    ThreadBase* obj = new TestThread("ThreadBaseTest");
    obj->threadJoin();
    delete obj;
}

TEST_F(ThreadBaseTest, threadRestart)
{
    ThreadBase* obj = new TestThread("ThreadBaseTest");
    obj->setSleepTime(0);
    obj->threadRestart();
    delete obj;
}

TEST_F(ThreadBaseTest, setNotify) { thread_obj->setNotify(true); }

TEST_F(ThreadBaseTest, test_protected_methods)
{
    TestThread obj("TestThread");
    obj.setSleepTime(0);
    obj.test_protected_methods();
    std::cerr << "ThreadBaseTest_1" << std::endl;
}
