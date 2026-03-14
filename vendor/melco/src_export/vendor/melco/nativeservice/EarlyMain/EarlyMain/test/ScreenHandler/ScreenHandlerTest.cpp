/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ScreenHandler.h"

#include "IDisplayControllerMock.h"
#include "IEventReceiverMock.h"
#include "ITaskManagerMock.h"
#include "InEarlyMainEvent.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::NiceMock;
using ::testing::Test;

class ScreenHandlerTest : public ::testing::Test {
protected:
    ScreenHandlerTest()
        : mScreenHandler{mTaskManagerMock, mDisplayControllerMock}
    {
    }

    NiceMock<ITaskManagerMock> mTaskManagerMock;
    NiceMock<IDisplayControllerMock> mDisplayControllerMock;

    ScreenHandler mScreenHandler;
};

TEST_F(ScreenHandlerTest, black_screen_test)
{
    EXPECT_CALL(mTaskManagerMock, showBlackScreen()).Times(1);
    mScreenHandler.showBlackScreen();
}

TEST_F(ScreenHandlerTest, splash_ctor_not_valid_param_test)
{
    EXPECT_CALL(mTaskManagerMock, showSplash()).Times(1);
    mScreenHandler.showSplash();
}

TEST_F(ScreenHandlerTest, splash_ctor_valid_param_test)
{
    EXPECT_CALL(mTaskManagerMock, showSplashLastFrame()).Times(1);
    mScreenHandler.showSplashLastFrame();
}

TEST_F(ScreenHandlerTest, animation_ctor_not_valid_param_test)
{
    EXPECT_CALL(mTaskManagerMock, showStartupAnimation()).Times(1);
    mScreenHandler.showStartupAnimation();
}

TEST_F(ScreenHandlerTest, free_drm_resources_must_transfer_call_to_displayController)
{
    EXPECT_CALL(mDisplayControllerMock, freeDrmResources()).Times(1);
    mScreenHandler.freeDisplayResources();
}

TEST_F(ScreenHandlerTest, free_drm_resources_must_call_stop_displaying)
{
    EXPECT_CALL(mTaskManagerMock, stopDisplaying()).Times(1);
    mScreenHandler.freeDisplayResources();
}

TEST_F(ScreenHandlerTest, trigger_all_destructors_test)
{
    ITaskManagerMock taskManagerMock;
    IDisplayControllerMock displayControllerMock;
    std::make_unique<ScreenHandler>(mTaskManagerMock, displayControllerMock);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
