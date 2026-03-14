/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootMarkerDecorator.h"
#include "IScreenHandlerMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace ::testing;

class BootMarkerDecoratorTest : public ::testing::Test {
public:
    BootMarkerDecoratorTest()
        : mBootMarkerDecorator(mScreenHandlerMock)
    {
    }

protected:
    IScreenHandlerMock mScreenHandlerMock;
    BootMarkerDecorator mBootMarkerDecorator;
};

TEST_F(BootMarkerDecoratorTest, boot_marker_decorator_bs_test)
{
    EXPECT_CALL(mScreenHandlerMock, showBlackScreen()).Times(1);
    mBootMarkerDecorator.showBlackScreen();
}

TEST_F(BootMarkerDecoratorTest, boot_marker_decorator_splash_test)
{
    EXPECT_CALL(mScreenHandlerMock, showSplash()).Times(1);
    mBootMarkerDecorator.showSplash();
}

TEST_F(BootMarkerDecoratorTest, boot_marker_decorator_splash_last_frame_test)
{
    EXPECT_CALL(mScreenHandlerMock, showSplashLastFrame()).Times(1);
    mBootMarkerDecorator.showSplashLastFrame();
}

TEST_F(BootMarkerDecoratorTest, boot_marker_decorator_animation_test)
{
    EXPECT_CALL(mScreenHandlerMock, showStartupAnimation()).Times(1);
    mBootMarkerDecorator.showStartupAnimation();
}

TEST_F(BootMarkerDecoratorTest, trigger_all_destructors_test)
{
    std::make_unique<BootMarkerDecorator>(mScreenHandlerMock);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
