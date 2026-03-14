/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/CpuCommands.h"
#include "CpuComInteraction/IgnitionStatusHandler.h"
#include "CpuComInteraction/MockIIgnitionListener.h"

#include <gtest/gtest.h>

#include <vector>

using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
vector<uint8_t> PAYLOAD(IGNITION_STATUS_INDEX + 1, 0x00);
vector<uint8_t> WRONG_PAYLOAD(2, static_cast<uint8_t>(EIgnitionSR22::IGN_LK) + 100);
}  // namespace

class IgnitionSR22StatusHandlerTest : public ::testing::Test {
protected:
    IgnitionStatusHandler<EIgnitionSR22> mIgnitionStatusHandler{};
    MockIIgnitionListener<EIgnitionSR22> mListener;
};

TEST_F(IgnitionSR22StatusHandlerTest, getCommand_test)
{
    EXPECT_EQ(mIgnitionStatusHandler.getCommand(), IGNITION_STATUS_NOTIFICATION);
}

TEST_F(IgnitionSR22StatusHandlerTest, getRequestCommand_test)
{
    EXPECT_EQ(mIgnitionStatusHandler.getRequestCommand(), IGNITION_STATUS_REQUEST);
}

TEST_F(IgnitionSR22StatusHandlerTest, process_empty_payload_test)
{
    mIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(testing::_)).Times(0);
    EXPECT_FALSE(mIgnitionStatusHandler.process({}));
}

TEST_F(IgnitionSR22StatusHandlerTest, process_valid_test)
{
    mIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(testing::_)).Times(1);
    EXPECT_TRUE(mIgnitionStatusHandler.process(PAYLOAD));
}

TEST_F(IgnitionSR22StatusHandlerTest, process_same_payload)
{
    PAYLOAD[IGNITION_STATUS_INDEX] = static_cast<uint8_t>(EIgnitionSR22::RUN);
    mIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(EIgnitionSR22::RUN)).Times(2);

    EXPECT_TRUE(mIgnitionStatusHandler.process(PAYLOAD));
    EXPECT_TRUE(mIgnitionStatusHandler.process(PAYLOAD));
}

TEST_F(IgnitionSR22StatusHandlerTest, process_wrong_payload_test)
{
    mIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(testing::_)).Times(0);
    EXPECT_FALSE(mIgnitionStatusHandler.process(WRONG_PAYLOAD));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
