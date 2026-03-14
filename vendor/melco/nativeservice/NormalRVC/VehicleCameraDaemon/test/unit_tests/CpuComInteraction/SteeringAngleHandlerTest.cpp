/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/SteeringAngleHandler.h"
#include "LVDS/DataAdapters/VehicleUpdate2Adapters/MockISteeringAngleListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const uint16_t SNA_STEERING_ANGLE = 65535;

class SteeringAngleHandlerTest : public ::testing::Test {
protected:
    SteeringAngleHandler mSteeringAngleHandler;
    MockISteeringAngleListener mMockISteeringAngleListener;

    SteeringAngleHandlerTest() { mSteeringAngleHandler.addListener(mMockISteeringAngleListener); }
};

TEST_F(SteeringAngleHandlerTest, putValidValueInProcess)
{
    uint8_t highByte = 10;
    uint8_t lowByte = 10;

    EXPECT_CALL(mMockISteeringAngleListener, onSteeringAngleNotified(2570));
    ASSERT_TRUE(mSteeringAngleHandler.process({highByte, lowByte}));
}

TEST_F(SteeringAngleHandlerTest, putInvalidValueInProcess)
{
    EXPECT_CALL(mMockISteeringAngleListener, onSteeringAngleNotified(25700));
    ASSERT_TRUE(mSteeringAngleHandler.process({100, 100}));
}

TEST_F(SteeringAngleHandlerTest, putEmptyValueInProcess)
{
    EXPECT_CALL(mMockISteeringAngleListener, onSteeringAngleNotified(SNA_STEERING_ANGLE));
    ASSERT_FALSE(mSteeringAngleHandler.process({}));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
