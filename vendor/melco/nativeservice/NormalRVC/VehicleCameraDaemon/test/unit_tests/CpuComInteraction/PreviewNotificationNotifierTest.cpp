/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "CpuComInteraction/PreviewNotificationNotifier.h"
#include "CpuComInteraction/MockICpuComClient.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::Return;

namespace {
const std::vector<uint8_t> PAYLOAD_CAMERA_STARTED{PREVIEW_STATUS_HEADER, 0x00, PREVIEW_ON};
const std::vector<uint8_t> PAYLOAD_CAMERA_STOPPED{PREVIEW_STATUS_HEADER, 0x00, PREVIEW_OFF};
}  // namespace

class PreviewNotificationNotifierTest : public ::testing::Test {
protected:
    PreviewNotificationNotifierTest()
        : mPreviewNotificationNotifier{mMockICpuComClient}
    {
    }

    MockICpuComClient mMockICpuComClient;
    PreviewNotificationNotifier mPreviewNotificationNotifier;
};

TEST_F(PreviewNotificationNotifierTest, onCameraEvent_CameraStarted)
{
    EXPECT_CALL(mMockICpuComClient,
                sendCommand(PREVIEW_STATUS_NOTIFICATION, PAYLOAD_CAMERA_STARTED))
        .Times(1)
        .WillOnce(Return(true));

    mPreviewNotificationNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}

TEST_F(PreviewNotificationNotifierTest, onCameraEvent_CameraStopped)
{
    EXPECT_CALL(mMockICpuComClient,
                sendCommand(PREVIEW_STATUS_NOTIFICATION, PAYLOAD_CAMERA_STOPPED))
        .Times(1)
        .WillOnce(Return(true));

    mPreviewNotificationNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
