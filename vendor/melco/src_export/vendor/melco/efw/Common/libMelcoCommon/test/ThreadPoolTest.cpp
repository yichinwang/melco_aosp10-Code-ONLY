/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ThreadPool.h"

#include "gtest/gtest.h"

#include <mutex>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

class ThreadPoolTest : public ::testing::Test {
public:
    bool CheckSequenceFunction(int taskNumber)
    {
        std::unique_lock<std::mutex> lock(m_sequenceMutex);
        return taskNumber == m_sequence++;
    }

    bool IncreaseCounterFunction()
    {
        std::unique_lock<std::mutex> lock(m_counterMutex);
        m_counter++;
        return true;
    }

    bool DelayFunction()
    {
        std::this_thread::sleep_for(std::chrono::milliseconds(500));
        std::unique_lock<std::mutex> lock(m_counterMutex);
        m_counter++;
        return true;
    }

protected:
    int m_counter;
    std::mutex m_counterMutex;
    int m_sequence;
    std::mutex m_sequenceMutex;
};

TEST_F(ThreadPoolTest, CheckingSequenceOneHundredTasksInOneThread)
{
    const int kNumberOfTasks = 100;
    m_sequence = 0;

    std::future<bool> result;
    std::unique_ptr<ThreadPool> m_threadpool(new ThreadPool());
    for (int taskNumber = 0; taskNumber < kNumberOfTasks; taskNumber++) {
        result = m_threadpool->push(
            std::bind(&ThreadPoolTest::CheckSequenceFunction, this, std::placeholders::_1),
            taskNumber);
    }
    result.wait();
    EXPECT_EQ(result.get(), true);
    EXPECT_EQ(m_sequence, kNumberOfTasks);
}

TEST_F(ThreadPoolTest, LaunchOneThousandTaskInFiveThreads)
{
    const int kNumberOfTasks = 1000;
    const int kNumberOfThreads = 5;
    m_counter = 0;
    std::vector<std::future<bool>> results(kNumberOfTasks);

    std::unique_ptr<ThreadPool> m_threadpool(new ThreadPool(kNumberOfThreads));
    for (int i = 0; i < kNumberOfTasks; i++) {
        results.at(i) =
            m_threadpool->push(std::bind(&ThreadPoolTest::IncreaseCounterFunction, this));
    }
    for (int i = 0; i < kNumberOfTasks; i++) {
        EXPECT_EQ(results.at(i).get(), true);
    }
    EXPECT_EQ(m_counter, kNumberOfTasks);
}

TEST_F(ThreadPoolTest, TerminateThreadPoolInTheMiddleOfJobs)
{
    const int kNumberOfTasks = 10;
    m_counter = 0;

    std::unique_ptr<ThreadPool> m_threadpool(new ThreadPool());
    {
        std::future<bool> result;
        for (int i = 0; i < kNumberOfTasks; i++) {
            result = m_threadpool->push(std::bind(&ThreadPoolTest::DelayFunction, this));
        }
    }
    m_threadpool.reset();
    EXPECT_LT(m_counter, kNumberOfTasks - 1);
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
