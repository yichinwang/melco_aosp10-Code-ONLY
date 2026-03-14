/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/AWDStatusHandler.h"
#include "CpuComInteraction/MockIAWDStatusListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class AWDStatusHandlerTest : public ::testing::Test {
protected:
    AWDStatusHandler mHandler;
    MockIAWDStatusListener mListener;
    AWDStatusHandlerTest() { mHandler.addListener(mListener); }
};

TEST_F(AWDStatusHandlerTest, empty_payload_test)
{
    EXPECT_CALL(mListener, onAWDStatusChanged(::testing::_)).Times(0);

    EXPECT_FALSE(mHandler.process({}));
}

TEST_F(AWDStatusHandlerTest, valid_status_test)
{
    std::vector<uint8_t> payload(AWD_STATUS_DATA_SIZE);
    payload[AWD_STATUS_DATA_INDEX] = static_cast<uint8_t>(EAWDStatus::HI_4);

    EXPECT_CALL(mListener, onAWDStatusChanged(EAWDStatus::HI_4)).Times(1);
    EXPECT_TRUE(mHandler.process(payload));
}

TEST_F(AWDStatusHandlerTest, invalid_awd_status_test)
{
    uint8_t invalidStatus{9};
    std::vector<uint8_t> payload(AWD_STATUS_DATA_SIZE);
    payload[AWD_STATUS_DATA_INDEX] = invalidStatus;

    EXPECT_CALL(mListener, onAWDStatusChanged(::testing::_)).Times(0);

    EXPECT_FALSE(mHandler.process(payload));
}

TEST_F(AWDStatusHandlerTest, same_status_test)
{
    std::vector<uint8_t> payload(AWD_STATUS_DATA_SIZE);
    payload[AWD_STATUS_DATA_INDEX] = static_cast<uint8_t>(EAWDStatus::HI_4);
    EXPECT_TRUE(mHandler.process(payload));

    EXPECT_CALL(mListener, onAWDStatusChanged(::testing::_)).Times(0);

    EXPECT_TRUE(mHandler.process({static_cast<uint8_t>(EAWDStatus::HI_4)}));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
