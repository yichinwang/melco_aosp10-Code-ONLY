/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventQueue.h"

#include <atomic>
#include <chrono>
#include <thread>
#include <vector>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::Test;

class EventQueueTest : public Test {
protected:
    EventQueueTest();
    ~EventQueueTest();

    void writeQueueThread();
    void readQueueThread();

    static const int mEventsTotal = 11;
    std::vector<common::InEarlyMainEvent> mInData;
    std::vector<common::InEarlyMainEvent> mOutData;
    std::thread mWriteThread;
    std::thread mReadThread;
    std::atomic<int> mEventCounter;
    EventQueue mEventQueue;
};

EventQueueTest::EventQueueTest()
    : mEventCounter(0)
{
    mInData.reserve(mEventsTotal);
    mOutData.reserve(mEventsTotal);

    mInData.push_back(common::InEarlyMainEvent::bootDaemonSubscribed);
    mInData.push_back(common::InEarlyMainEvent::bootDaemonReady);
    mInData.push_back(common::InEarlyMainEvent::terminationRequest);
    mInData.push_back(common::InEarlyMainEvent::earlyCameraSubscribed);
    mInData.push_back(common::InEarlyMainEvent::earlyCameraReady);
    mInData.push_back(common::InEarlyMainEvent::userStatus_On);
    mInData.push_back(common::InEarlyMainEvent::userStatus_Off);
    mInData.push_back(common::InEarlyMainEvent::reverseGear_On);
    mInData.push_back(common::InEarlyMainEvent::reverseGear_Off);
    mInData.push_back(common::InEarlyMainEvent::splashTimeout);
    mInData.push_back(common::InEarlyMainEvent::startupAnimationDisplayed);

    mReadThread = std::thread(&EventQueueTest::readQueueThread, this);
    mWriteThread = std::thread(&EventQueueTest::writeQueueThread, this);
}

EventQueueTest::~EventQueueTest()
{
    if (mWriteThread.joinable()) {
        mWriteThread.join();
    }
    if (mReadThread.joinable()) {
        mReadThread.join();
    }
}

void EventQueueTest::writeQueueThread()
{
    for (int i = 0; i < mEventsTotal; i++) {
        std::this_thread::sleep_for(std::chrono::milliseconds(50));
        common::InEarlyMainEvent event = mInData[i];
        mEventQueue.onEventReceived(event);
    }
}

void EventQueueTest::readQueueThread()
{
    for (int i = 0; i < mEventsTotal; i++) {
        common::InEarlyMainEvent event = mEventQueue.getEvent();
        mOutData[i] = event;
        mEventCounter++;
    }
}

TEST_F(EventQueueTest, trigger_all_destructors) { auto eventQueue{std::make_unique<EventQueue>()}; }

/**
 * Verifies that EventQueue blocks the reader
 * while no events have been received.
 * And all received events can be obtained.
 */
TEST_F(EventQueueTest, ComparisonOfInputAndOutputEvents)
{
    while (mEventCounter.load() != mEventsTotal) {
        std::this_thread::sleep_for(std::chrono::milliseconds(100));
    }

    bool success = true;
    for (int i = 0; i < mEventsTotal; i++) {
        bool found = false;
        common::InEarlyMainEvent inEvent = mInData[i];
        for (int j = 0; j < mEventsTotal; j++) {
            if (mOutData[j] == inEvent) {
                found = true;
                break;
            }
        }
        if (found == false) {
            success = false;
            break;
        }
    }

    EXPECT_TRUE(success);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
