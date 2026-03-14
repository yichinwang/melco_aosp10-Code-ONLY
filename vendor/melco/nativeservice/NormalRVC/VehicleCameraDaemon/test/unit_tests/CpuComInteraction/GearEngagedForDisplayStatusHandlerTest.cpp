/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/GearEngagedForDisplayStatusHandler.h"
#include "test/stubs/internal/CpuComInteraction/MockIGearEngagedStatusListener.h"

#include <gtest/gtest.h>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class GearEngagedForDisplayStatusHandlerTest : public ::testing::Test {
public:
    void SetUp() override { mGearEngagedStatusHandler.addListener(mGearEngagedStatusListener); }

    void TearDown() override
    {
        mGearEngagedStatusHandler.removeListener(mGearEngagedStatusListener);
    }

protected:
    MockIGearEngagedStatusListener mGearEngagedStatusListener;
    GearEngagedForDisplayStatusHandler mGearEngagedStatusHandler;
};

TEST_F(GearEngagedForDisplayStatusHandlerTest, get_command_test)
{
    EXPECT_EQ(mGearEngagedStatusHandler.getCommand(), GEAR_ENGAGED_STATUS_NOTIFICATION);
}

TEST_F(GearEngagedForDisplayStatusHandlerTest, get_request_command_test)
{
    EXPECT_EQ(mGearEngagedStatusHandler.getRequestCommand(), GEAR_ENGAGED_STATUS_REQUEST);
}

TEST_F(GearEngagedForDisplayStatusHandlerTest, empty_payload_test)
{
    EXPECT_FALSE(mGearEngagedStatusHandler.process({}));
}

TEST_F(GearEngagedForDisplayStatusHandlerTest, wrong_payload_value)
{
    uint8_t wrongValue = static_cast<uint8_t>(EGearEngagedForDisplayStatus::SNA) + 1;
    std::vector<uint8_t> wrongPayload{wrongValue};

    EXPECT_FALSE(mGearEngagedStatusHandler.process(wrongPayload));
}

TEST_F(GearEngagedForDisplayStatusHandlerTest, payload_notification)
{
    std::vector<EGearEngagedForDisplayStatus> gearEngaged{
        EGearEngagedForDisplayStatus::INITIALIZE, EGearEngagedForDisplayStatus::GEAR_1,
        EGearEngagedForDisplayStatus::GEAR_2,     EGearEngagedForDisplayStatus::GEAR_3,
        EGearEngagedForDisplayStatus::GEAR_4,     EGearEngagedForDisplayStatus::GEAR_5,
        EGearEngagedForDisplayStatus::GEAR_6,     EGearEngagedForDisplayStatus::GEAR_7,
        EGearEngagedForDisplayStatus::GEAR_8,     EGearEngagedForDisplayStatus::GEAR_9,
        EGearEngagedForDisplayStatus::P,          EGearEngagedForDisplayStatus::N,
        EGearEngagedForDisplayStatus::R,          EGearEngagedForDisplayStatus::D,
        EGearEngagedForDisplayStatus::L,          EGearEngagedForDisplayStatus::M,
        EGearEngagedForDisplayStatus::S,          EGearEngagedForDisplayStatus::SNA};

    size_t vectorSize = gearEngaged.size();
    for (size_t i = 0; i < vectorSize; i++) {
        EXPECT_CALL(mGearEngagedStatusListener, onGearEngagedStatusChanged(gearEngaged[i]))
            .Times(1);
    }

    std::vector<uint8_t> payload{static_cast<uint8_t>(EGearEngagedForDisplayStatus::SNA)};

    for (size_t i = 0; i < vectorSize; i++) {
        payload[0] = static_cast<uint8_t>(gearEngaged[i]);
        EXPECT_TRUE(mGearEngagedStatusHandler.process(payload));
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
