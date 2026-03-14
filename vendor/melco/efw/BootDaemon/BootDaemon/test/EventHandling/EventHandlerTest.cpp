/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventHandler.h"

#include "IBootdEventListenerMock.h"
#include "IEventReceiverMock.h"
#include "IEventSourceMock.h"

#include <condition_variable>
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::Return;
using ::testing::StrictMock;

class StopEventListenerMock : public IBootdEventListenerMock {
public:
    ~StopEventListenerMock() override;

    void earlyHmiReady() override
    {
        mStopFunction();
        IBootdEventListenerMock::earlyHmiReady();
    }

    void setStopFunc(std::function<void()> func) { mStopFunction = std::move(func); }

private:
    std::function<void()> mStopFunction;
};

StopEventListenerMock::~StopEventListenerMock() {}

class EventHandlerTest : public ::testing::Test {
protected:
    EventHandlerTest()
        : mEventHandler{mEventSourceMock, mEventReceiverMock, mStopEventListenerMock}
    {
    }
    ~EventHandlerTest() override;

    StrictMock<IEventSourceMock> mEventSourceMock;
    StrictMock<IEventReceiverMock> mEventReceiverMock;
    StrictMock<StopEventListenerMock> mStopEventListenerMock;

    std::mutex mMutex;
    std::condition_variable mCondVar;

    EventHandler mEventHandler;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
EventHandlerTest::~EventHandlerTest() {}

TEST_F(EventHandlerTest, trigger_all_destructors)
{
    auto eventHandler{std::make_unique<EventHandler>(mEventSourceMock, mEventReceiverMock,
                                                     mStopEventListenerMock)};
}

/**
 * This test verifies that start() method calls getEvent() method from EventSource object and calls
 * correcponding method from BootdEventHandler.
 * In this case we are binding to event stop()-method, so if method from BootdEventHandler will not
 * be called, this test will work in endless loop
 */
TEST_F(EventHandlerTest, should_call_corresponding_method_from_listener)
{
    mStopEventListenerMock.setStopFunc([this]() { mCondVar.notify_all(); });
    mEventHandler.addEventHandler(common::InBootdEvent::notifyEarlyHmiReady,
                                  &IBootdEventListener::earlyHmiReady);
    mEventHandler.addEventHandler(common::InBootdEvent::cameraReady,
                                  &IBootdEventListener::cameraReady);

    EXPECT_CALL(mEventSourceMock, getEvent())
        .WillOnce(Return(common::InBootdEvent::cameraReady))  // to check correct function call
        .WillOnce(Return(common::InBootdEvent::notifyEarlyHmiReady))  // to stop function call
        .WillRepeatedly(Return(common::InBootdEvent::commonTermination));
    EXPECT_CALL(mStopEventListenerMock, earlyHmiReady()).Times(1);
    EXPECT_CALL(mStopEventListenerMock, cameraReady()).Times(1);
    EXPECT_CALL(mEventReceiverMock, onEventReceived(common::InBootdEvent::commonTermination))
        .Times(1);  // on stop() calling

    std::thread testThread([this]() { mEventHandler.start(); });
    std::unique_lock<std::mutex> lock{mMutex};
    mCondVar.wait(lock);
    mEventHandler.stop();
    if (testThread.joinable()) {
        testThread.join();
    }
}

/**
 * This test verifies that start() method does not call unexpected methods from BootdEventHandler
 * if event was not bound
 */
TEST_F(EventHandlerTest, should_NOT_call_unexpected_methods_if_event_was_not_bound)
{
    mStopEventListenerMock.setStopFunc([this]() { mCondVar.notify_all(); });
    mEventHandler.addEventHandler(common::InBootdEvent::notifyEarlyHmiReady,
                                  &IBootdEventListener::earlyHmiReady);

    EXPECT_CALL(mEventSourceMock, getEvent())
        .WillOnce(Return(common::InBootdEvent::cameraReady))
        .WillOnce(Return(common::InBootdEvent::notifyEarlyHmiReady))
        .WillRepeatedly(Return(common::InBootdEvent::commonTermination));
    EXPECT_CALL(mStopEventListenerMock, earlyHmiReady()).Times(1);
    EXPECT_CALL(mEventReceiverMock, onEventReceived(common::InBootdEvent::commonTermination))
        .Times(1);  // on stop() calling

    std::thread testThread([this]() { mEventHandler.start(); });
    std::unique_lock<std::mutex> lock{mMutex};
    mCondVar.wait(lock);
    mEventHandler.stop();
    if (testThread.joinable()) {
        testThread.join();
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
