/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/DataAdapters/VehicleUpdate2Adapters/ASCMStatHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class ASCMStatHolderTest : public ::testing::Test {
protected:
    ASCMStatHolder mASCMStatHolder;
};

TEST_F(ASCMStatHolderTest, getASCMStat_testAllEnums)
{
    const std::vector<EAirSuspensionStatus> validAirSuspensionStatusHandlerValues = {
        EAirSuspensionStatus::NO_MESS, EAirSuspensionStatus::DUMP,   EAirSuspensionStatus::PARK,
        EAirSuspensionStatus::AERO,    EAirSuspensionStatus::NVL,    EAirSuspensionStatus::OR1,
        EAirSuspensionStatus::OR2,     EAirSuspensionStatus::EEHNA,  EAirSuspensionStatus::RAISE,
        EAirSuspensionStatus::LOWER,   EAirSuspensionStatus::RL_INT, EAirSuspensionStatus::SRVS,
        EAirSuspensionStatus::AERO2,   EAirSuspensionStatus::SNA};

    for (const auto& item : validAirSuspensionStatusHandlerValues) {
        mASCMStatHolder.onAirSuspensionStatusNotified(item);
        ASSERT_EQ(mASCMStatHolder.getASCMStat(), item);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
