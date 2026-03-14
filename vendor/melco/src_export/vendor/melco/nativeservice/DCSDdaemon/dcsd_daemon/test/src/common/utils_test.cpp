/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "utils.h"
#include <gtest/gtest.h>
#include <thread>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

class U_MRL18426_GenericExceptionFactory : public ::testing::Test {
protected:
    U_MRL18426_GenericExceptionFactory()
        : prefix{"ExceptionFactoryTest-> "}
        , exception(prefix)
    {
    }
    void SetUp() override {}
    void TearDown() override {}
    std::string prefix;
    ExceptionFactory exception;
};

TEST_F(U_MRL18426_GenericExceptionFactory, TextExeption)
{
    try {
        throw exception("some text");
    }
    catch (std::logic_error& er) {
        EXPECT_STREQ(er.what(), std::string(prefix + "some text").c_str());
        EXPECT_STRNE(er.what(), prefix.c_str());
    }
    catch (...) {
        FAIL();
    }
}

TEST_F(U_MRL18426_GenericExceptionFactory, NumberException)
{
    int val = 0xAA;
    try {
        throw exception("some text, %d", val);
    }
    catch (std::logic_error& er) {
        std::array<char, 150> expected;
        std::sprintf(expected.data(), "%ssome text, %d", prefix.data(), val);
        EXPECT_STREQ(er.what(), expected.data());
    }
    catch (...) {
        FAIL();
    }
}

TEST_F(U_MRL18426_GenericExceptionFactory, NullException)
{
    try {
        throw exception(static_cast<const char*>(nullptr));
    }
    catch (std::invalid_argument&) {
        SUCCEED();
    }
    catch (...) {
        FAIL();
    }
}

static constexpr char expextedDataSet1[] = {'b', 'b', 'b', 'b', 'b', 'b', 'b', 'b', 'b', 'b',
                                            'a', 'a', 'a', 'a', 'a', 'a', 'a', 'a', 'a', 'a'};
static constexpr char expextedDataSet2[] = {'a', 'a', 'a', 'a', 'a', 'a', 'a', 'a', 'a', 'a',
                                            'b', 'b', 'b', 'b', 'b', 'b', 'b', 'b', 'b', 'b'};

class U_MRL18426_MutexSync : public ::testing::Test {
protected:
    U_MRL18426_MutexSync()
        : mutex(std::unique_ptr<MutexSync>(new MutexSync()))
        , cnt(0)
    {
    }
    void SetUp() override
    {
        cnt = 0;
        mutex->release();
    }
    void TearDown() override {}

    struct ThreadDescriptor {
        std::chrono::milliseconds threadSleepDelay;
        std::chrono::milliseconds mutexWaitTime;
        char pattern;
        ThreadDescriptor(std::chrono::milliseconds a, std::chrono::milliseconds b, char c)
            : threadSleepDelay(a)
            , mutexWaitTime(b)
            , pattern(c)
        {
        }
    };

    enum Delays { mutexWaitTime = 1000, fastThreadSleepTime = 1, slowThreadSleepTime = 2 };
    std::chrono::milliseconds time;
    char data[20];

public:
    void process(ThreadDescriptor desc)
    {
        auto start_time = std::chrono::high_resolution_clock::now();
        mutex->wait(desc.mutexWaitTime);
        auto end_time = std::chrono::high_resolution_clock::now();
        time = std::chrono::duration_cast<std::chrono::milliseconds>(end_time - start_time);

        for (int i = 0; i < 10; i++) {
            std::this_thread::sleep_for(desc.threadSleepDelay);
            data[cnt++] = desc.pattern;
        }
        if (desc.mutexWaitTime.count() == 0) {
            mutex->release();
        }
    }

private:
    std::unique_ptr<MutexSync> mutex;
    int cnt;
};

TEST_F(U_MRL18426_MutexSync, mutexWait)
{
    ThreadDescriptor helper1context(std::chrono::milliseconds(fastThreadSleepTime),
                                    std::chrono::milliseconds(mutexWaitTime), 'a');

    std::thread helper1(&U_MRL18426_MutexSync::process, this, helper1context);

    helper1.join();
    EXPECT_NEAR(time.count(), mutexWaitTime, 10);
}

TEST_F(U_MRL18426_MutexSync, manualRelease)
{
    ThreadDescriptor helper1context(std::chrono::milliseconds(fastThreadSleepTime),
                                    std::chrono::milliseconds(0), 'a');

    std::thread helper1(&U_MRL18426_MutexSync::process, this, helper1context);

    ThreadDescriptor helper2context(std::chrono::milliseconds(slowThreadSleepTime),
                                    std::chrono::milliseconds(0), 'b');

    std::thread helper2(&U_MRL18426_MutexSync::process, this, helper2context);

    helper1.join();
    EXPECT_LT(time.count(), 50);
    helper2.join();
    EXPECT_LT(time.count(), 50);

    std::cout << data << std::endl;
    bool res = (memcmp(data, expextedDataSet1, sizeof(data)) == 0) ||
               (memcmp(data, expextedDataSet2, sizeof(data)) == 0);
    EXPECT_TRUE(res);
}
