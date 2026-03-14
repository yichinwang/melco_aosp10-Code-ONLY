/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "EventQueue.h"

#include <atomic>
#include <chrono>
#include <thread>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class EventQueueTest : public testing::Test {
public:
    EventQueueTest();
    ~EventQueueTest();

    void writeQueueThread();
    void readQueueThread();

    static const int mEventsTotal = 24;
    std::vector<common::InBootdEvent> mInData;
    std::vector<common::InBootdEvent> mOutData;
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

    mInData.push_back(common::InBootdEvent::earlyHmiSubscribed);
    mInData.push_back(common::InBootdEvent::notifyEarlyHmiReady);
    mInData.push_back(common::InBootdEvent::disclaimerReadyToEnd);
    mInData.push_back(common::InBootdEvent::splashscreenReadyToEnd);
    mInData.push_back(common::InBootdEvent::shutdownScreenDisplayEnd);
    mInData.push_back(common::InBootdEvent::vpsReady);
    mInData.push_back(common::InBootdEvent::endEarlyHmi);
    mInData.push_back(common::InBootdEvent::forcedCompletionEarlyServices);
    mInData.push_back(common::InBootdEvent::cameraDaemonSubscribed);
    mInData.push_back(common::InBootdEvent::cameraReady);
    mInData.push_back(common::InBootdEvent::rvcDisplayCompleted);
    mInData.push_back(common::InBootdEvent::rvcCancelation);
    mInData.push_back(common::InBootdEvent::displayShutdownAnimationRequest);
    mInData.push_back(common::InBootdEvent::cancelShutdownAnimationRequest);
    mInData.push_back(common::InBootdEvent::switchOnStatus_true);
    mInData.push_back(common::InBootdEvent::switchOnStatus_false);
    mInData.push_back(common::InBootdEvent::userStatus_on);
    mInData.push_back(common::InBootdEvent::userStatus_off);
    mInData.push_back(common::InBootdEvent::earlyServicesFinished);
    mInData.push_back(common::InBootdEvent::earlyServicesFinishedStartupAnimDisplayed);
    mInData.push_back(common::InBootdEvent::earlyServicesFinishedStartupAndSplash);
    mInData.push_back(common::InBootdEvent::earlyCamera_On);
    mInData.push_back(common::InBootdEvent::earlyCamera_Off);
    mInData.push_back(common::InBootdEvent::surfaceflingerAvaliable);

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
        common::InBootdEvent event = mInData[i];
        mEventQueue.onEventReceived(event);
    }
}

void EventQueueTest::readQueueThread()
{
    for (int i = 0; i < mEventsTotal; i++) {
        common::InBootdEvent event = mEventQueue.getEvent();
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
        common::InBootdEvent inEvent = mInData[i];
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
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
