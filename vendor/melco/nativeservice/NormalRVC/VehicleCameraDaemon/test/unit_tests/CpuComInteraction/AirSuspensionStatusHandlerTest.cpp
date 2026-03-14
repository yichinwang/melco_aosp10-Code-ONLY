/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/AirSuspensionStatusHandler.h"

#include "LVDS/DataAdapters/VehicleUpdate2Adapters/MockIASCMStatListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {
namespace {

const std::vector<EAirSuspensionStatus> ValidAirSuspensionStatusHandlerValues = {
    EAirSuspensionStatus::NO_MESS, EAirSuspensionStatus::DUMP,   EAirSuspensionStatus::PARK,
    EAirSuspensionStatus::AERO,    EAirSuspensionStatus::NVL,    EAirSuspensionStatus::OR1,
    EAirSuspensionStatus::OR2,     EAirSuspensionStatus::EEHNA,  EAirSuspensionStatus::RAISE,
    EAirSuspensionStatus::LOWER,   EAirSuspensionStatus::RL_INT, EAirSuspensionStatus::SRVS,
    EAirSuspensionStatus::AERO2,   EAirSuspensionStatus::SNA};
}

class AirSuspensionStatusHandlerTest : public ::testing::Test {
public:
    AirSuspensionStatusHandlerTest() { mHandler.addListener(mMockIASCMStatListener); }

protected:
    AirSuspensionStatusHandler mHandler;
    MockIASCMStatListener mMockIASCMStatListener;
};

TEST_F(AirSuspensionStatusHandlerTest, putValidValuesInDataConverter)
{
    for (const auto& currentValue : ValidAirSuspensionStatusHandlerValues) {
        EXPECT_CALL(mMockIASCMStatListener, onAirSuspensionStatusNotified(currentValue)).Times(1);
        mHandler.process({static_cast<uint8_t>(currentValue)});
    }
}

TEST_F(AirSuspensionStatusHandlerTest, putInvalidValueInDataConverter)
{
    EXPECT_CALL(mMockIASCMStatListener, onAirSuspensionStatusNotified(EAirSuspensionStatus::SNA))
        .Times(1);
    mHandler.process({16});
}

TEST_F(AirSuspensionStatusHandlerTest, putEmptyValueInDataConverter)
{
    EXPECT_CALL(mMockIASCMStatListener, onAirSuspensionStatusNotified(EAirSuspensionStatus::SNA))
        .Times(1);
    mHandler.process({});
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
