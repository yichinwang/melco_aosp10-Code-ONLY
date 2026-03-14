/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/IgnitionStatusHandler.h"
#include "CpuComInteraction/CpuCommands.h"
#include "CpuComInteraction/MockIIgnitionListener.h"

#include <gtest/gtest.h>

#include <vector>

using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
vector<uint8_t> PAYLOAD(IGNITION_STATUS_INDEX + 1, static_cast<uint8_t>(EIgnition::IGN_LK));
vector<uint8_t> WRONG_PAYLOAD(IGNITION_STATUS_INDEX + 1,
                              static_cast<uint8_t>(EIgnition::IGN_LK) + 100);
}  // namespace

class IgnitionStatusHandlerTest : public ::testing::Test {
protected:
    IgnitionStatusHandler<EIgnition> mIgnitionStatusHandler{};
    MockIIgnitionListener<EIgnition> mListener;
};

TEST_F(IgnitionStatusHandlerTest, getCommand_test)
{
    EXPECT_EQ(mIgnitionStatusHandler.getCommand(), IGNITION_STATUS_NOTIFICATION);
}

TEST_F(IgnitionStatusHandlerTest, getRequestCommand_test)
{
    EXPECT_EQ(mIgnitionStatusHandler.getRequestCommand(), IGNITION_STATUS_REQUEST);
}

TEST_F(IgnitionStatusHandlerTest, process_empty_payload_test)
{
    mIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(testing::_)).Times(0);
    EXPECT_FALSE(mIgnitionStatusHandler.process({}));
}

TEST_F(IgnitionStatusHandlerTest, process_wrong_payload_test)
{
    mIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(testing::_)).Times(0);
    EXPECT_FALSE(mIgnitionStatusHandler.process(WRONG_PAYLOAD));
}

TEST_F(IgnitionStatusHandlerTest, process_valid_test)
{
    mIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(testing::_)).Times(1);
    EXPECT_TRUE(mIgnitionStatusHandler.process(PAYLOAD));
}

TEST_F(IgnitionStatusHandlerTest, process_same_payload)
{
    PAYLOAD[IGNITION_STATUS_INDEX] = static_cast<uint8_t>(EIgnition::RUN);
    mIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(EIgnition::RUN)).Times(2);

    EXPECT_TRUE(mIgnitionStatusHandler.process(PAYLOAD));
    EXPECT_TRUE(mIgnitionStatusHandler.process(PAYLOAD));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
