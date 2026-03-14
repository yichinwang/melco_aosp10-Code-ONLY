/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/DisplayView/CameraDisplayView/CameraDisplayViewHandler.h"
#include "CpuComInteraction/DisplayView/MockICameraDisplayNotificationListener.h"

#include <gtest/gtest.h>

#include <vector>

using ::testing::_;
using ::testing::Invoke;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraDisplayViewHandlerTest : public ::testing::Test {
protected:
    CameraDisplayViewHandlerTest() { mCameraDisplayViewHandler.addListener(mListener); }

    MockICameraDisplayNotificationListener mListener;
    CameraDisplayViewHandler mCameraDisplayViewHandler{};
};

TEST_F(CameraDisplayViewHandlerTest, get_command_test)
{
    EXPECT_EQ(mCameraDisplayViewHandler.getCommand(), CAMERA_DISPLAY_VIEW_NOTIFICATION);
}

TEST_F(CameraDisplayViewHandlerTest, get_request_command_test)
{
    EXPECT_EQ(mCameraDisplayViewHandler.getRequestCommand(), CAMERA_DISPLAY_VIEW_REQUEST);
}

TEST_F(CameraDisplayViewHandlerTest, empty_payload_test)
{
    EXPECT_FALSE(mCameraDisplayViewHandler.process({}));  // empty payload
}

TEST_F(CameraDisplayViewHandlerTest, wrong_payload_size)
{
    // CAMERA_DISPLAY_VIEW_NOTIFICATION_MIN_SIZE{2}
    std::vector<uint8_t> wrong_payload{5};
    EXPECT_FALSE(mCameraDisplayViewHandler.process(wrong_payload));

    size_t maxPayloadSize = sizeof(CameraDisplayViewData);
    wrong_payload.resize(maxPayloadSize + 1);
    EXPECT_FALSE(mCameraDisplayViewHandler.process(wrong_payload));
}

TEST_F(CameraDisplayViewHandlerTest, payload_notification)
{
    EXPECT_CALL(mListener, onCameraDisplayNotification(_))
        .WillOnce(Invoke([](const CameraDisplayViewData& data) {
            CameraDisplayViewData expectedData{EDisplayView::VIEW_2, EImageDefeat::PRESSED,
                                               EImageMoreCamsSts::NOT_PRESSED};
            EXPECT_EQ(data, expectedData);
        }));

    std::vector<uint8_t> payload{static_cast<uint8_t>(EDisplayView::VIEW_2),
                                 static_cast<uint8_t>(EImageDefeat::PRESSED),
                                 static_cast<uint8_t>(EImageMoreCamsSts::NOT_PRESSED)};

    EXPECT_TRUE(mCameraDisplayViewHandler.process(payload));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
