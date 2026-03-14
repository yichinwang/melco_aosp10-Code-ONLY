/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Task.h"
#include "IDisplayControllerMock.h"
#include "IEventReceiverMock.h"
#include "IExecutorMock.h"
#include "InEarlyMainEvent.h"
#include "MockIAnimation.h"
#include "ScreenHandlerState.h"

#include <chrono>
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace ::testing;

class TaskTest : public ::testing::Test {
public:
protected:
    NiceMock<IExecutorMock> mIExecutorMock;
    NiceMock<IEventReceiverMock> mIEventReceiverMock;
    NiceMock<IDisplayControllerMock> mIDisplayControllerMock;
    NiceMock<MockIAnimation> mMockIAnimation;
};

TEST_F(TaskTest, task_start_test)
{
    const auto earlyEvent = common::InEarlyMainEvent::blackScreenDisplayed;
    const auto frameUpdateTime = 0;
    Header header;
    header.numOfFrames = 1;
    ON_CALL(mMockIAnimation, getHeader()).WillByDefault(ReturnRef(header));
    Task task{mIExecutorMock, mIEventReceiverMock, mIDisplayControllerMock,
              earlyEvent,     mMockIAnimation,     frameUpdateTime};
    EXPECT_CALL(mIExecutorMock, execute(_)).Times(1);
    task.start();
}

TEST_F(TaskTest, task_executed_work_test)
{
    const auto earlyEvent = common::InEarlyMainEvent::blackScreenDisplayed;
    const auto frameUpdateTime = 0;
    std::function<void(void)> work;
    std::promise<void> pr;
    Header header;
    header.numOfFrames = 1;
    ON_CALL(mMockIAnimation, getHeader()).WillByDefault(ReturnRef(header));
    Task task{mIExecutorMock, mIEventReceiverMock, mIDisplayControllerMock,
              earlyEvent,     mMockIAnimation,     frameUpdateTime};
    EXPECT_CALL(mIExecutorMock, execute(_))
        .WillOnce(DoAll(SaveArg<0>(&work), Return(ByMove(pr.get_future()))));
    EXPECT_CALL(mIDisplayControllerMock, prepareFrame(_, _)).Times(2);
    EXPECT_CALL(mIDisplayControllerMock, showBackBuffer()).Times(1);
    EXPECT_CALL(mIEventReceiverMock, onEventReceived(earlyEvent)).Times(1);
    task.start();
    work();
}

TEST_F(TaskTest, frame_delay_test)
{
    const auto earlyEvent = common::InEarlyMainEvent::blackScreenDisplayed;
    const auto frameUpdateTime = 30;
    std::function<void(void)> work;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    Header header;
    header.numOfFrames = 1;
    ON_CALL(mMockIAnimation, getHeader()).WillByDefault(ReturnRef(header));
    Task task{mIExecutorMock, mIEventReceiverMock, mIDisplayControllerMock,
              earlyEvent,     mMockIAnimation,     frameUpdateTime};
    EXPECT_CALL(mIExecutorMock, execute(_))
        .WillOnce(DoAll(SaveArg<0>(&work), Return(ByMove(std::move(future)))));
    EXPECT_CALL(mIDisplayControllerMock, prepareFrame(_, _)).Times(2);
    EXPECT_CALL(mIDisplayControllerMock, showBackBuffer()).Times(1);
    EXPECT_CALL(mIEventReceiverMock, onEventReceived(earlyEvent)).Times(1);
    task.start();
    work();
}

TEST_F(TaskTest, external_interupt_not_last_frame_test)
{
    const auto earlyEvent = common::InEarlyMainEvent::blackScreenDisplayed;
    const auto frameUpdateTime = 30;
    std::function<void(void)> work;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    Header header;
    header.numOfFrames = 2;
    ON_CALL(mMockIAnimation, getHeader()).WillByDefault(ReturnRef(header));
    Task task{mIExecutorMock, mIEventReceiverMock, mIDisplayControllerMock,
              earlyEvent,     mMockIAnimation,     frameUpdateTime};
    EXPECT_CALL(mIExecutorMock, execute(_))
        .WillOnce(DoAll(SaveArg<0>(&work), Return(ByMove(std::move(future)))));
    EXPECT_CALL(mIDisplayControllerMock, prepareFrame(_, _)).Times(2);
    EXPECT_CALL(mIDisplayControllerMock, showBackBuffer()).Times(1);
    task.start();
    std::thread th(work);
    std::this_thread::sleep_for(std::chrono::milliseconds(frameUpdateTime / 2));
    task.stop();
    th.join();
}

TEST_F(TaskTest, external_interupt_last_frame_test)
{
    const auto earlyEvent = common::InEarlyMainEvent::blackScreenDisplayed;
    const auto frameUpdateTime = 30;
    std::function<void(void)> work;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    Header header;
    header.numOfFrames = 1;
    ON_CALL(mMockIAnimation, getHeader()).WillByDefault(ReturnRef(header));
    Task task{mIExecutorMock, mIEventReceiverMock, mIDisplayControllerMock,
              earlyEvent,     mMockIAnimation,     frameUpdateTime};
    EXPECT_CALL(mIExecutorMock, execute(_))
        .WillOnce(DoAll(SaveArg<0>(&work), Return(ByMove(std::move(future)))));
    EXPECT_CALL(mIDisplayControllerMock, prepareFrame(_, _)).Times(2);
    EXPECT_CALL(mIDisplayControllerMock, showBackBuffer()).Times(1);
    task.start();
    std::thread th(work);
    std::this_thread::sleep_for(std::chrono::milliseconds(frameUpdateTime / 2));
    task.stop();
    th.join();
}

TEST_F(TaskTest, task_stop_without_future_test)
{
    const auto earlyEvent = common::InEarlyMainEvent::blackScreenDisplayed;
    const auto frameUpdateTime = 0;
    Task task{mIExecutorMock, mIEventReceiverMock, mIDisplayControllerMock,
              earlyEvent,     mMockIAnimation,     frameUpdateTime};
    task.stop();
}

TEST_F(TaskTest, trigger_all_destructors_test)
{
    const auto earlyEvent = common::InEarlyMainEvent::blackScreenDisplayed;
    const auto frameUpdateTime = 0;
    std::make_unique<Task>(mIExecutorMock, mIEventReceiverMock, mIDisplayControllerMock, earlyEvent,
                           mMockIAnimation, frameUpdateTime);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
