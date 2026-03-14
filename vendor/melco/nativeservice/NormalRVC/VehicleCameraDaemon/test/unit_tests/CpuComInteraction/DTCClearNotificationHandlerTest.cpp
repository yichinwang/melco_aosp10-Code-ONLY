/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTC/DTCClearNotificationHandler.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "DTC/DTCManager/MockIDTCRequestListener.h"

#include <gtest/gtest.h>

#include <vector>

using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint8_t DTC_CLEAR_TYPE_ALL_CLEAR = 0x01;
const uint8_t DTC_WRONG_DATA = 0xFF;
}  // namespace

class DTCClearNotificationHandlerTest : public ::testing::Test {
protected:
    MockIDTCRequestListener mDTCRequestListener;
    DTCClearNotificationHandler mDTCClearNotificationHandler;

    void SetUp() override { mDTCClearNotificationHandler.addListener(mDTCRequestListener); }
};

TEST_F(DTCClearNotificationHandlerTest, get_command_test)
{
    EXPECT_EQ(mDTCClearNotificationHandler.getCommand(), DTC_CLEAR_NOTIFICATION);
}

TEST_F(DTCClearNotificationHandlerTest, get_request_command_test)
{
    EXPECT_EQ(mDTCClearNotificationHandler.getRequestCommand(), NA_REQUEST);
}

TEST_F(DTCClearNotificationHandlerTest, process_empty_payload_test)
{
    EXPECT_CALL(mDTCRequestListener, onDTCClearRequest()).Times(0);

    EXPECT_FALSE(mDTCClearNotificationHandler.process({}));  // empty payload
}

TEST_F(DTCClearNotificationHandlerTest, process_wrong_payload_test)
{
    EXPECT_CALL(mDTCRequestListener, onDTCClearRequest()).Times(1);

    EXPECT_TRUE(mDTCClearNotificationHandler.process(
        {DTC_CLEAR_TYPE_ALL_CLEAR, DTC_WRONG_DATA, DTC_WRONG_DATA, DTC_WRONG_DATA}));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
