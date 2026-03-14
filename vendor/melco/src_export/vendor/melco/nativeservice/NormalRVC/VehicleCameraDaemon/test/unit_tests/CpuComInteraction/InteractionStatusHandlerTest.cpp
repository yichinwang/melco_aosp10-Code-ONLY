/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/InteractionStatusHandler.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "CpuComInteraction/EInteractionIgnition.h"
#include "CpuComInteraction/MockIIgnitionListener.h"

#include <gtest/gtest.h>
#include <vector>

using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
vector<uint8_t> PAYLOAD(2, static_cast<uint8_t>(EInteractionIgnition::OFF));
vector<uint8_t> WRONG_PAYLOAD(2, static_cast<uint8_t>(EInteractionIgnition::OFF) + 100);
const unsigned STATUS = INTERACTION_IGNITION_STATUS;
}  // namespace

class InteractionStatusHandlerTest : public ::testing::Test {
protected:
    InteractionStatusHandler mInteractionStatusHandler{};
    MockIIgnitionListener<EInteractionIgnition> mListener;
};

TEST_F(InteractionStatusHandlerTest, getCommand_test)
{
    EXPECT_EQ(mInteractionStatusHandler.getCommand(), INTERACTION_STATUS_NOTIFICATION);
}

TEST_F(InteractionStatusHandlerTest, getRequestCommand_test)
{
    EXPECT_EQ(mInteractionStatusHandler.getRequestCommand(), INTERACTION_STATUS_REQUEST);
}

TEST_F(InteractionStatusHandlerTest, process_empty_payload_test)
{
    mInteractionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(testing::_)).Times(0);
    EXPECT_FALSE(mInteractionStatusHandler.process({}));
}

TEST_F(InteractionStatusHandlerTest, process_wrong_payload_test)
{
    mInteractionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(testing::_)).Times(0);
    EXPECT_FALSE(mInteractionStatusHandler.process(WRONG_PAYLOAD));
}

TEST_F(InteractionStatusHandlerTest, process_valid_paylod_test)
{
    mInteractionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(testing::_)).Times(1);
    EXPECT_TRUE(mInteractionStatusHandler.process(PAYLOAD));
}

TEST_F(InteractionStatusHandlerTest, process_same_payload)
{
    PAYLOAD[INTERACTION_IGNITION_STATUS] = static_cast<uint8_t>(EInteractionIgnition::ON);
    mInteractionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(EInteractionIgnition::ON)).Times(2);

    EXPECT_TRUE(mInteractionStatusHandler.process(PAYLOAD));
    EXPECT_TRUE(mInteractionStatusHandler.process(PAYLOAD));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
