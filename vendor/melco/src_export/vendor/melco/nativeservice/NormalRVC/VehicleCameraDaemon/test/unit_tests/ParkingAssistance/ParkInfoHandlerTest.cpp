/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ParkingAssistance/ParkInfoHandler.h"
#include "ParkingAssistance/MockIParkInfoListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
std::vector<uint8_t> PAYLOAD(PARK_INFO_DATA_SIZE);
}  // namespace

class ParkInfoHandlerTest : public ::testing::Test {
protected:
    MockIParkInfoListener mListener;

    ParkInfoHandler mParkInfoHandler{mListener};
};

TEST_F(ParkInfoHandlerTest, get_command_test)
{
    EXPECT_EQ(mParkInfoHandler.getCommand(), PARK_INFO_STATUS_NOTIFICATION);
}

TEST_F(ParkInfoHandlerTest, get_request_command_test)
{
    EXPECT_EQ(mParkInfoHandler.getRequestCommand(), PARK_INFO_STATUS_REQUEST);
}

TEST_F(ParkInfoHandlerTest, process_empty_payload_test)
{
    EXPECT_CALL(mListener, onParkInfo(::testing::_)).Times(0);
    EXPECT_FALSE(mParkInfoHandler.process({}));
}

TEST_F(ParkInfoHandlerTest, process_valid_payload)
{
    EXPECT_CALL(mListener, onParkInfo(PAYLOAD)).Times(1);
    EXPECT_TRUE(mParkInfoHandler.process(PAYLOAD));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
