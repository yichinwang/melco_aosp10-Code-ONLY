/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShutdownAnimationRequestReceiver.h"
#include "CpuCommands.h"
#include "MockIEventReceiver.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::StrictMock;
using ::testing::Test;

using common::InBootdEvent;

static const uint8_t CPU_CMD = 0x71;

class ShutdownAnimationRequestReceiverTest : public Test {
protected:
    ~ShutdownAnimationRequestReceiverTest();

    StrictMock<MockIEventReceiver> mMockEventReceiver;
    ShutdownAnimationRequestReceiver mShutdownAnimationRequestReceiver{mMockEventReceiver};
};

ShutdownAnimationRequestReceiverTest::~ShutdownAnimationRequestReceiverTest() {}

TEST_F(ShutdownAnimationRequestReceiverTest, trigger_all_destructors)
{
    auto shutdownAnimationRequestReceiver{
        std::make_unique<ShutdownAnimationRequestReceiver>(mMockEventReceiver)};
}

TEST_F(ShutdownAnimationRequestReceiverTest, onReceiveWithInvalidCmd)
{
    CpuCommand INVALID_CMD{0x00, 0x00};

    EXPECT_CALL(mMockEventReceiver, onEventReceived(_)).Times(0);

    mShutdownAnimationRequestReceiver.onReceive(INVALID_CMD, {});
}

TEST_F(ShutdownAnimationRequestReceiverTest, onReceiveWithInvalidSubCmd)
{
    CpuCommand INVALID_CMD{CPU_CMD, 0x00};

    EXPECT_CALL(mMockEventReceiver, onEventReceived(_)).Times(0);

    mShutdownAnimationRequestReceiver.onReceive(INVALID_CMD, {});
}

TEST_F(ShutdownAnimationRequestReceiverTest, onReceiveDisplayShutdownAnimationRequest)
{
    EXPECT_CALL(mMockEventReceiver, onEventReceived(InBootdEvent::displayShutdownAnimationRequest))
        .Times(1);

    mShutdownAnimationRequestReceiver.onReceive(DISPLAY_SHUTDOWN_ANIMATION_REQUEST, {});
}

TEST_F(ShutdownAnimationRequestReceiverTest, onReceiveHideShutdownAnimationRequest)
{
    EXPECT_CALL(mMockEventReceiver, onEventReceived(InBootdEvent::cancelShutdownAnimationRequest))
        .Times(1);

    mShutdownAnimationRequestReceiver.onReceive(CANCEL_SHUTDOWN_ANIMATION_REQUEST, {});
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
