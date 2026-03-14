/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/CameraLaunchButtonStatusHandler.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "CpuComInteraction/MockICameraLaunchButtonStatusListener.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint8_t WRONG_VALUE = 0xFF;
}  // namespace

class CameraLaunchButtonStatusHandlerTest : public testing::Test {
protected:
    CameraLaunchButtonStatusHandler mHandler;
    MockICameraLaunchButtonStatusHandler mMockListener;
};

TEST_F(CameraLaunchButtonStatusHandlerTest, GetCommandTest)
{
    EXPECT_EQ(mHandler.getCommand(), LAUNCH_BUTTON_STATUS_NOTIFICATION_WL);
}

TEST_F(CameraLaunchButtonStatusHandlerTest, GetRequestCommandTest)
{
    EXPECT_EQ(mHandler.getRequestCommand(), LAUNCH_BUTTON_STATUS_REQUEST_WL);
}

TEST_F(CameraLaunchButtonStatusHandlerTest, ProcessEmptyPayload)
{
    EXPECT_FALSE(mHandler.process({}));
}

TEST_F(CameraLaunchButtonStatusHandlerTest, ProcessWrongValuePayload)
{
    const std::vector<uint8_t> WRONG_PAYLOAD{WRONG_VALUE};
    EXPECT_FALSE(mHandler.process(WRONG_PAYLOAD));
}

TEST_F(CameraLaunchButtonStatusHandlerTest, ProcessPressedValue)
{
    mHandler.addListener(mMockListener);
    EXPECT_CALL(mMockListener, onCameraLaunchButton(ELaunchButtonStatus::PRESSED));
    EXPECT_TRUE(mHandler.process({static_cast<uint8_t>(ELaunchButtonStatus::PRESSED)}));
}

TEST_F(CameraLaunchButtonStatusHandlerTest, ProcessNotPressedValue)
{
    mHandler.addListener(mMockListener);
    EXPECT_CALL(mMockListener, onCameraLaunchButton(ELaunchButtonStatus::NOT_PRESSED));
    EXPECT_TRUE(mHandler.process({static_cast<uint8_t>(ELaunchButtonStatus::NOT_PRESSED)}));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
