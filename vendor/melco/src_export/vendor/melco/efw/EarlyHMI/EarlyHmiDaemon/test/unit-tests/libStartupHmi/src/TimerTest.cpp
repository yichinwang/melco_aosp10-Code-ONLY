/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Timer.h"
#include <gtest/gtest.h>
#include <mutex>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

class Listener {
    int m_count;
    std::mutex m_mutex;

public:
    Listener()
        : m_count(0)
    {
    }

    void timeout()
    {
        std::lock_guard<std::mutex> lk(m_mutex);
        m_count++;
    }
    int getCount() { return m_count; }
};

TEST(libStartupHMI, testTimerNotInterate)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer = Timer::start(200, &Listener::timeout, listener, false);
    sleep(1);
    timer->stop();
    ASSERT_TRUE(listener->getCount() == 1);
}

TEST(libStartupHMI, testTimerNotInterateNoStop)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer = Timer::start(100, &Listener::timeout, listener, false);
    sleep(1);
    ASSERT_FALSE(timer->isIterate());
}

TEST(libStartupHMI, testTimerInterate)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer = Timer::start(500, &Listener::timeout, listener, true);
    sleep(2);
    timer->stop();
    ASSERT_TRUE(listener->getCount() >= 3);
}

TEST(libStartupHMI, testStopBeforeTimeout)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer = Timer::start(5000, &Listener::timeout, listener, true);
    sleep(2);
    timer->stop();
    ASSERT_TRUE(listener->getCount() == 0);
}

TEST(libStartupHMI, testStopImmediately)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer = Timer::start(1000, &Listener::timeout, listener, true);
    timer->stop();
    ASSERT_TRUE(listener->getCount() == 0);
}

TEST(libStartupHMI, testStartWithNegativeTimeValue)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer = Timer::start(-1, &Listener::timeout, listener, true);
    ASSERT_FALSE(timer);
}

TEST(libStartupHMI, testDestructor)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer = Timer::start(100, &Listener::timeout, listener, true);
    sleep(1);
    timer = nullptr;
    ASSERT_TRUE(listener->getCount() >= 9);
}

TEST(libStartupHMI, testTwoObjects)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer1 = Timer::start(100, &Listener::timeout, listener, true);
    std::shared_ptr<Timer> timer2 = Timer::start(100, &Listener::timeout, listener, true);
    sleep(5);
    timer1->stop();
    timer2->stop();
    ASSERT_TRUE(listener->getCount() >= 98);
}

TEST(libStartupHMI, testTwoObjectsWoStop)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer1 = Timer::start(100, &Listener::timeout, listener, true);
    std::shared_ptr<Timer> timer2 = Timer::start(100, &Listener::timeout, listener, true);
    sleep(5);
    ASSERT_TRUE(listener->getCount() >= 98);
}

TEST(libStartupHMI, testTwoObjectsTimeout)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer1 = Timer::start(100, &Listener::timeout, listener, false);
    std::shared_ptr<Timer> timer2 = Timer::start(5000, &Listener::timeout, listener, true);
    sleep(2);
    ASSERT_TRUE(listener->getCount() == 1);
}

TEST(libStartupHMI, testTimerGetMsec)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer = Timer::start(200, &Listener::timeout, listener, false);
    ASSERT_EQ(200, timer->getMsec());
}

TEST(libStartupHMI, testTimerGetListener)
{
    std::shared_ptr<Listener> listener = std::make_shared<Listener>();
    std::shared_ptr<Timer> timer = Timer::start(2000, &Listener::timeout, listener, false);
    auto listenerFunc = timer->getListener();
    timer->stop();
    listenerFunc();
    ASSERT_EQ(1, listener->getCount());
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
