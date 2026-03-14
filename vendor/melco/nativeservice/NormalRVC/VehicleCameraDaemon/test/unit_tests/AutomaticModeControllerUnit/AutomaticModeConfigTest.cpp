/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "AutomaticModeControllerUnit/AutomaticModeConfig.h"
#include "ConfigProvider/Config.h"

#include "ConfigProvider/MockITransmissionTypeChecker.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace AutomaticModeConfig;
using ::testing::Return;

class AutomaticModeConfigTest : public ::testing::Test {
};

TEST_F(AutomaticModeConfigTest, getMaxSpeedTest)
{
    EXPECT_EQ(sStopCameraSpeedConvertedFromMiles, getMaxSpeed(CarlineType::CL_WL));

    // fallback stop speed
    EXPECT_EQ(sStopCameraSpeed, getMaxSpeed(CarlineType::CL_UNDEFINED));
}

TEST_F(AutomaticModeConfigTest, getSpeedCheckerTest)
{
    EXPECT_TRUE(getSpeedChecker(CarlineType::CL_WL));
}

TEST_F(AutomaticModeConfigTest, getDelayAccordanceCheckerTest_AutomaticTransmission)
{
    MockITransmissionTypeChecker transmissionTypeChecker;

    EXPECT_CALL(transmissionTypeChecker, isManualTransmission()).WillRepeatedly(Return(false));

    EXPECT_TRUE(getDelayAccordanceChecker(CarlineType::CL_WL, transmissionTypeChecker));
}

TEST_F(AutomaticModeConfigTest, getStartDelayTest_AutomaticTransmission)
{
    MockITransmissionTypeChecker transmissionTypeChecker;

    EXPECT_CALL(transmissionTypeChecker, isManualTransmission()).WillRepeatedly(Return(false));

    // WL
    EXPECT_EQ(sStartDelayLong,
              getStartDelay(CarlineType::CL_WL, CamType::CT_DRVC, transmissionTypeChecker));
    EXPECT_EQ(sStartDelayLong,
              getStartDelay(CarlineType::CL_WL, CamType::CT_FFC, transmissionTypeChecker));
    EXPECT_EQ(sStartDelayLong,
              getStartDelay(CarlineType::CL_WL, CamType::CT_SVC, transmissionTypeChecker));
}

TEST_F(AutomaticModeConfigTest, getStopDelayTest) { EXPECT_EQ(sStopDelay, getStopDelay()); }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
