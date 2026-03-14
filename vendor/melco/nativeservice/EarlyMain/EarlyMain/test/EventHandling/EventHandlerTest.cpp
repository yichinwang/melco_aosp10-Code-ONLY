/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventHandler.h"

#include "IEarlyMainEventListenerMock.h"
#include "IEventSourceMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::Return;
using ::testing::StrictMock;
using ::testing::Test;

class StopEventListenerMock : public IEarlyMainEventListenerMock {
public:
    void bootDaemonReady() override
    {
        mStopFunction();
        IEarlyMainEventListenerMock::bootDaemonReady();
    }

    void setStopFunc(std::function<void()> func) { mStopFunction = std::move(func); }

private:
    std::function<void()> mStopFunction;
};

class EventHandlerTest : public Test {
protected:
    EventHandlerTest()
        : mEventHandler{mEventSourceMock, mStopEventListenerMock} {};

    StrictMock<IEventSourceMock> mEventSourceMock;
    StrictMock<StopEventListenerMock> mStopEventListenerMock;

    EventHandler mEventHandler;
};

TEST_F(EventHandlerTest, trigger_all_destructors)
{
    auto eventHandler{std::make_unique<EventHandler>(mEventSourceMock, mStopEventListenerMock)};
}

TEST_F(EventHandlerTest, should_call_corresponding_method_from_listener)
{
    mStopEventListenerMock.setStopFunc([this]() { mEventHandler.stop(); });
    mEventHandler.addEventHandler(common::InEarlyMainEvent::bootDaemonReady,
                                  &IEarlyMainEventListener::bootDaemonReady);

    EXPECT_CALL(mEventSourceMock, getEvent())
        .WillOnce(Return(common::InEarlyMainEvent::bootDaemonReady));
    EXPECT_CALL(mStopEventListenerMock, bootDaemonReady()).Times(1);

    mEventHandler.start();
}

TEST_F(EventHandlerTest, should_NOT_call_unexpected_methods_if_tried_to_bound_wrong_event)
{
    mStopEventListenerMock.setStopFunc([this]() { mEventHandler.stop(); });
    mEventHandler.addEventHandler(common::InEarlyMainEvent::bootDaemonReady,
                                  &IEarlyMainEventListener::bootDaemonReady);

    EXPECT_CALL(mEventSourceMock, getEvent())
        .WillOnce(Return(common::InEarlyMainEvent::reverseGear_On))
        .WillOnce(Return(common::InEarlyMainEvent::bootDaemonReady));
    EXPECT_CALL(mStopEventListenerMock, bootDaemonReady()).Times(1);
    EXPECT_CALL(mStopEventListenerMock, reverseGearOn()).Times(0);

    mEventHandler.start();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
