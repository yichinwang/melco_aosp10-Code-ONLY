/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/CameraDisplayModeNotifier.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "CpuComInteraction/MockICpuComClient.h"
#include "test/stubs/internal/ServiceProvider/TrgLockOutPopUpSubscription/MockTrgLockOutPopUpSubscription.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::Return;

namespace {
const std::vector<uint8_t> PAYLOAD_FOR_PRESS_BUTTON_STATUS{
    static_cast<uint8_t>(ETgwCameraDispStat::SNA), static_cast<uint8_t>(ECameraDisplaySts::VIEW_1)};

const std::vector<uint8_t> PAYLOAD_FOR_PRESS_BUTTON_STATUS_WITH_TGW_STATUS_CHANGE{
    static_cast<uint8_t>(ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA),
    static_cast<uint8_t>(ECameraDisplaySts::VIEW_1)};
}  // namespace

class CameraDisplayModeNotifierTest : public ::testing::Test {
protected:
    CameraDisplayModeNotifierTest()
        : mMockICpuComClient()
        , mTrgLockOutPopUpSubscription()
        , mCameraDisplayModeNotifier{mMockICpuComClient, mTrgLockOutPopUpSubscription}
    {
    }

    MockICpuComClient mMockICpuComClient;
    MockTrgLockOutPopUpSubscription mTrgLockOutPopUpSubscription;
    CameraDisplayModeNotifier mCameraDisplayModeNotifier;
};

TEST_F(CameraDisplayModeNotifierTest, successWhileSendCommandToVCpu)
{
    EXPECT_CALL(mMockICpuComClient,
                sendCommand(CAMERA_DISPLAY_MODE_NOTIFICATION, PAYLOAD_FOR_PRESS_BUTTON_STATUS))
        .WillOnce(Return(true));

    EXPECT_CALL(mTrgLockOutPopUpSubscription, onTgwCameraDispStatChange()).Times(0);

    ASSERT_TRUE(mCameraDisplayModeNotifier.notifyCameraDisplayMode(
        {static_cast<uint8_t>(ETgwCameraDispStat::SNA),
         static_cast<uint8_t>(ECameraDisplaySts::VIEW_1)}));
}

TEST_F(CameraDisplayModeNotifierTest, successWhileSendCommandToVCpuWithTgwStatusChange)
{
    EXPECT_CALL(mMockICpuComClient,
                sendCommand(CAMERA_DISPLAY_MODE_NOTIFICATION,
                            PAYLOAD_FOR_PRESS_BUTTON_STATUS_WITH_TGW_STATUS_CHANGE))
        .WillOnce(Return(true));

    EXPECT_CALL(mTrgLockOutPopUpSubscription, onTgwCameraDispStatChange()).Times(1);

    ASSERT_TRUE(mCameraDisplayModeNotifier.notifyCameraDisplayMode(
        {static_cast<uint8_t>(ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA),
         static_cast<uint8_t>(ECameraDisplaySts::VIEW_1)}));
}

TEST_F(CameraDisplayModeNotifierTest, errorWhileSendCommandToVCpu)
{
    EXPECT_CALL(mMockICpuComClient,
                sendCommand(CAMERA_DISPLAY_MODE_NOTIFICATION, PAYLOAD_FOR_PRESS_BUTTON_STATUS))
        .WillOnce(Return(false));

    ASSERT_FALSE(mCameraDisplayModeNotifier.notifyCameraDisplayMode(
        {static_cast<uint8_t>(ETgwCameraDispStat::SNA),
         static_cast<uint8_t>(ECameraDisplaySts::VIEW_1)}));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
