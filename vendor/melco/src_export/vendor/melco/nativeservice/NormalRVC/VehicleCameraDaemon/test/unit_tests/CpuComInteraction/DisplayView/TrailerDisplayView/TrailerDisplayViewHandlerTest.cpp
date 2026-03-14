/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/DisplayView/TrailerDisplayView/TrailerDisplayViewHandler.h"
#include "CpuComInteraction/DisplayView/MockITrailerDisplayNotificationListener.h"
#include "CpuComInteraction/DisplayView/MockITrailerInfoNotificationListener.h"

#include <gtest/gtest.h>

#include <vector>

using ::testing::_;
using ::testing::Invoke;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class TrailerDisplayViewHandlerTest : public ::testing::Test {
protected:
    TrailerDisplayViewHandlerTest()
    {
        mTrailerDisplayViewHandler.addTrailerDisplayNotificationListener(mTrailerDisplayListener);
        mTrailerDisplayViewHandler.addTrailerInfoNotificationListener(mTrailerInfoListener);
    }

    MockITrailerDisplayNotificationListener mTrailerDisplayListener;
    MockITrailerInfoNotificationListener mTrailerInfoListener;
    TrailerDisplayViewHandler mTrailerDisplayViewHandler{};
};

TEST_F(TrailerDisplayViewHandlerTest, get_command_test)
{
    EXPECT_EQ(mTrailerDisplayViewHandler.getCommand(), TRAILER_DISPLAY_VIEW_NOTIFICATION);
}

TEST_F(TrailerDisplayViewHandlerTest, get_request_command_test)
{
    EXPECT_EQ(mTrailerDisplayViewHandler.getRequestCommand(), TRAILER_DISPLAY_VIEW_REQUEST);
}

TEST_F(TrailerDisplayViewHandlerTest, empty_payload_test)
{
    EXPECT_FALSE(mTrailerDisplayViewHandler.process({}));  // empty payload
}

TEST_F(TrailerDisplayViewHandlerTest, wrong_payload_size)
{
    std::vector<uint8_t> wrong_payload{5, 0};
    EXPECT_FALSE(mTrailerDisplayViewHandler.process(wrong_payload));
}

TEST_F(TrailerDisplayViewHandlerTest, payload_notification)
{
    EXPECT_CALL(mTrailerDisplayListener, onTrailerDisplayNotification(_))
        .WillOnce(Invoke([](const TrailerDisplayViewData& data) {
            TrailerDisplayViewData expectedData{
                ETrailerInfo::PROGRAMMED, ETrailerDisplayView::VIEW_2, ETrailerImageDefeat::PRESSED,
                ETrailerMoreCamsSts::NOT_PRESSED};

            EXPECT_EQ(data, expectedData);
        }));

    EXPECT_CALL(mTrailerInfoListener, onTrailerInfoNotification(ETrailerInfo::PROGRAMMED)).Times(1);

    std::vector<uint8_t> payload{static_cast<uint8_t>(ETrailerInfo::PROGRAMMED),
                                 static_cast<uint8_t>(ETrailerDisplayView::VIEW_2),
                                 static_cast<uint8_t>(ETrailerImageDefeat::PRESSED),
                                 static_cast<uint8_t>(ETrailerMoreCamsSts::NOT_PRESSED)};

    EXPECT_TRUE(mTrailerDisplayViewHandler.process(payload));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
