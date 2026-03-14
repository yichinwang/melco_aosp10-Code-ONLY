/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisconnectedDisplay.h"
#include "IEventReceiverMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace ::testing;

class DisconnectedDisplayTest : public ::testing::Test {
public:
    DisconnectedDisplayTest()
        : mDisconnectedDisplay(mIEventReceiverMock)
    {
    }

protected:
    NiceMock<IEventReceiverMock> mIEventReceiverMock;
    DisconnectedDisplay mDisconnectedDisplay;
};

TEST_F(DisconnectedDisplayTest, showBlackScreenTest)
{
    EXPECT_CALL(mIEventReceiverMock,
                onEventReceived(common::InEarlyMainEvent::blackScreenDisplayed))
        .Times(1);
    mDisconnectedDisplay.showBlackScreen();
}

TEST_F(DisconnectedDisplayTest, showSplashTest)
{
    EXPECT_CALL(mIEventReceiverMock, onEventReceived(common::InEarlyMainEvent::splashTimeout))
        .Times(1);
    mDisconnectedDisplay.showSplash();
}

TEST_F(DisconnectedDisplayTest, showSplashLastFrameTest)
{
    EXPECT_CALL(mIEventReceiverMock, onEventReceived(common::InEarlyMainEvent::splashTimeout))
        .Times(1);
    mDisconnectedDisplay.showSplashLastFrame();
}

TEST_F(DisconnectedDisplayTest, showStartupAnimationTest)
{
    EXPECT_CALL(mIEventReceiverMock,
                onEventReceived(common::InEarlyMainEvent::startupAnimationDisplayed))
        .Times(1);
    mDisconnectedDisplay.showStartupAnimation();
}

TEST_F(DisconnectedDisplayTest, freeDisplayResourcesTest)
{
    /*Just log info. So nothing to expect.*/
    mDisconnectedDisplay.freeDisplayResources();
}

TEST_F(DisconnectedDisplayTest, trigger_all_destructors_test)
{
    std::make_unique<DisconnectedDisplay>(mIEventReceiverMock);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
