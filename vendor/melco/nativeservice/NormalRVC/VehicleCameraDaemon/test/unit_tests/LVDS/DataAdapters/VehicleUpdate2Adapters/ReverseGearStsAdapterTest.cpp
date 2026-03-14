/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include <vector>

#include "CpuComInteraction/ReverseGearHandler.h"
#include "LVDS/DataAdapters/VehicleUpdate2Adapters/ReverseStatusAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class ReverseStatusAdapterTest : public ::testing::Test {
protected:
    ReverseGearHandler mReverseGearHandler;
    ReverseStatusAdapter mReverseStatusAdapter;

    ReverseStatusAdapterTest()
        : mReverseGearHandler{}
        , mReverseStatusAdapter{}
    {
        mReverseGearHandler.addListener(mReverseStatusAdapter);
    }
};

TEST_F(ReverseStatusAdapterTest, checkEReverseStatus_If_EReverseGearStatus_NOT_INSERTED)
{
    std::vector<uint8_t> payload{0b0000};
    mReverseGearHandler.process(payload);

    EXPECT_EQ(EReverseStatus::NOT_ACTIVE, mReverseStatusAdapter.getReverseStatus());
}

TEST_F(ReverseStatusAdapterTest, checkEReverseStatus_If_EReverseGearStatus_INSERTED)
{
    std::vector<uint8_t> payload{0b0001};
    mReverseGearHandler.process(payload);

    EXPECT_EQ(EReverseStatus::ACTIVE, mReverseStatusAdapter.getReverseStatus());
}

TEST_F(ReverseStatusAdapterTest, checkEReverseStatus_If_EReverseGearStatus_NOT_USED)
{
    std::vector<uint8_t> payload{0b0010};
    mReverseGearHandler.process(payload);

    EXPECT_EQ(EReverseStatus::NOT_ACTIVE, mReverseStatusAdapter.getReverseStatus());
}

TEST_F(ReverseStatusAdapterTest, checkEReverseStatus_If_EReverseGearStatus_SNA)
{
    std::vector<uint8_t> payload{0b0100};
    mReverseGearHandler.process(payload);

    EXPECT_EQ(EReverseStatus::NOT_ACTIVE, mReverseStatusAdapter.getReverseStatus());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
