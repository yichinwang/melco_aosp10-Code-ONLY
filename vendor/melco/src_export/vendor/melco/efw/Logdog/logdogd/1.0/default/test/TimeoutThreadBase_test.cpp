/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "common/TimeoutThreadBase.h"
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

class TimeoutThreadBaseTest : public ::testing::Test
{
protected:
    TimeoutAbortThread* timeout_abort_thread_obj;
    void SetUp() override
    {
        timeout_abort_thread_obj = new TimeoutAbortThread("TimeoutAbortThread", 5, nullptr);
    }

    void TearDown() override
    {
        delete timeout_abort_thread_obj;
    }
};

TEST_F(TimeoutThreadBaseTest, destructor)
{
    std::cerr << "TimeoutThreadBaseTest_0" << std::endl;
    /* There is no way to call code section which stops TimeoutThread (Abth_)
  in destructor because it stops anyway inside run() function*/
    // TimeoutThreadBase *timeout_thread_obj  = new TimeoutThreadBase(1);
    // timeout_thread_obj->threadStart();
}

TEST_F(TimeoutThreadBaseTest, getExecResult)
{
    timeout_abort_thread_obj->getExecResult();
}

TEST_F(TimeoutThreadBaseTest, isTimeout)
{
    timeout_abort_thread_obj->isTimeout();
}

TEST_F(TimeoutThreadBaseTest, startThread)
{
    /* ExecResult must be empty to provide execution of the code section
  inside run() function */
    TimeoutAbortThread* obj = new TimeoutAbortThread("TimeoutAbortThread", 1, nullptr);
    obj->setExecResult("");
    obj->threadStart();

    /* Pre virtual function called */
    // delete obj;
    std::cerr << "TimeoutThreadBaseTest_1" << std::endl;
}
