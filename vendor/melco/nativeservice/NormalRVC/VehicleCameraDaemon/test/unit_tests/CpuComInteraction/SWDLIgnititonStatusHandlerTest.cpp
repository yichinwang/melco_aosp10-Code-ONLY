/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/MockIIgnitionListener.h"
#include "CpuComInteraction/SWDLIgnitionStatusHandler.h"

#include <gtest/gtest.h>

#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
std::vector<uint8_t> PAYLOAD(1, static_cast<uint8_t>(ESWDLIgnition::Initialization));
std::vector<uint8_t> WRONG_PAYLOAD(1, static_cast<uint8_t>(ESWDLIgnition::SNA) + 100);
}  // namespace

class SWDLIgnitionStatusHandlerTest : public ::testing::Test {
protected:
    SWDLIgnitionStatusHandler<ESWDLIgnition> mSWDLIgnitionStatusHandler;
    MockIIgnitionListener<ESWDLIgnition> mListener;
};

TEST_F(SWDLIgnitionStatusHandlerTest, getCommand)
{
    EXPECT_EQ(mSWDLIgnitionStatusHandler.getCommand(), SWDL_IGNITION_STATUS_NOTIFICATION);
}

TEST_F(SWDLIgnitionStatusHandlerTest, getRequestCommand)
{
    EXPECT_EQ(mSWDLIgnitionStatusHandler.getRequestCommand(), SWDL_IGNITION_STATUS_REQUEST);
}

TEST_F(SWDLIgnitionStatusHandlerTest, process_empty_payload)
{
    mSWDLIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(testing::_)).Times(0);
    EXPECT_FALSE(mSWDLIgnitionStatusHandler.process({}));
}

TEST_F(SWDLIgnitionStatusHandlerTest, process_wrong_payload)
{
    mSWDLIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(testing::_)).Times(0);
    EXPECT_FALSE(mSWDLIgnitionStatusHandler.process(WRONG_PAYLOAD));
}

TEST_F(SWDLIgnitionStatusHandlerTest, process_valid)
{
    mSWDLIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(ESWDLIgnition::Initialization)).Times(1);
    EXPECT_TRUE(mSWDLIgnitionStatusHandler.process(PAYLOAD));
}

TEST_F(SWDLIgnitionStatusHandlerTest, process_same_payload)
{
    PAYLOAD[SWDL_IGNITION_POSITION] = static_cast<uint8_t>(ESWDLIgnition::RUN);
    mSWDLIgnitionStatusHandler.addListener(mListener);
    EXPECT_CALL(mListener, onIgnitionChanged(ESWDLIgnition::RUN)).Times(2);
    EXPECT_TRUE(mSWDLIgnitionStatusHandler.process(PAYLOAD));
    EXPECT_TRUE(mSWDLIgnitionStatusHandler.process(PAYLOAD));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
