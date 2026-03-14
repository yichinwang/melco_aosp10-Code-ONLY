/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ParkingAssistance/StatusPamHandler.h"
#include "ParkingAssistance/MockIStatusPamListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
std::vector<uint8_t> PAYLOAD(STATUS_PAM_DATA_SIZE);
}  // namespace

class StatusPamHandlerTest : public ::testing::Test {
protected:
    MockIStatusPamListener mListener;

    StatusPamHandler mStatusPamHandler{mListener};
};

TEST_F(StatusPamHandlerTest, get_command_test)
{
    EXPECT_EQ(mStatusPamHandler.getCommand(), STATUS_PAM_STATUS_NOTIFICATION);
}

TEST_F(StatusPamHandlerTest, get_request_command_test)
{
    EXPECT_EQ(mStatusPamHandler.getRequestCommand(), STATUS_PAM_STATUS_REQUEST);
}

TEST_F(StatusPamHandlerTest, process_empty_payload_test)
{
    EXPECT_CALL(mListener, onStatusPam(::testing::_)).Times(0);
    EXPECT_FALSE(mStatusPamHandler.process({}));
}

TEST_F(StatusPamHandlerTest, process_valid_payload)
{
    EXPECT_CALL(mListener, onStatusPam(PAYLOAD)).Times(1);
    EXPECT_TRUE(mStatusPamHandler.process(PAYLOAD));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
