/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "CyclicDataFrame.h"
#include "CyclicSignalConfigProvider.h"
#include "MockICyclicConfigProvider.h"

#include <SignalNameConverter.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

static void ASSERT_FRAMEPARAMCONFIG_EQ(FrameParamConfig const& lhs, FrameParamConfig const& rhs)
{
    ASSERT_EQ(lhs.mName, rhs.mName);
    ASSERT_EQ(lhs.mSize, rhs.mSize);
    ASSERT_EQ(lhs.mStart, rhs.mStart);
    ASSERT_FLOAT_EQ(lhs.mFactor, rhs.mFactor);
    ASSERT_EQ(lhs.mOffset, rhs.mOffset);
}

class CyclicSignalConfigProviderTest : public Test {
protected:
    MockICyclicConfigProvider mMockICyclicConfigProvider;
    std::unique_ptr<CyclicSignalConfigProvider> mCyclicSignalConfigProvider;

    // Only this two list below we are actually use for testing
    std::vector<FrameParamConfig> mGivenFrameParamConfigVec{
        {"NAME1", 1, 3, 7, 15, ByteOrder::BigEndian},
        {"NAME2", 31, 63, 127, 255, ByteOrder::BigEndian},
        {"NAME3", 511, 1023, 2045, 4091, ByteOrder::BigEndian},
        {"NAME4", 4091, 2045, 1023, 511, ByteOrder::BigEndian},
        {"NAME5", 255, 127, 63, 31, ByteOrder::BigEndian},
        {"NAME6", 15, 7, 3, 1, ByteOrder::BigEndian}};

    std::list<CyclicDataFrame> mGivenCyclicDataFrame{
        {"",
         {mGivenFrameParamConfigVec[0], mGivenFrameParamConfigVec[1], mGivenFrameParamConfigVec[2]},
         {},
         {},
         ""},
        {"",
         {mGivenFrameParamConfigVec[3], mGivenFrameParamConfigVec[4], mGivenFrameParamConfigVec[5]},
         {},
         {},
         ""}};

    CyclicDataConfig mGivenCyclicDataConfig{{}, mGivenCyclicDataFrame, {}};

    void SetUp() override
    {
        ON_CALL(mMockICyclicConfigProvider, getCyclicConfig())
            .WillByDefault(Return(mGivenCyclicDataConfig));

        mCyclicSignalConfigProvider =
            std::make_unique<CyclicSignalConfigProvider>(mMockICyclicConfigProvider);
    }
};

TEST_F(CyclicSignalConfigProviderTest, getCyclicSignalConfig_mapSize)
{
    mCyclicSignalConfigProvider->load();
    auto const map = mCyclicSignalConfigProvider->getCyclicSignalConfig();

    ASSERT_EQ(mGivenFrameParamConfigVec.size(), map.size());
}

TEST_F(CyclicSignalConfigProviderTest, getCyclicSignalConfig_valueAssert)
{
    mCyclicSignalConfigProvider->load();
    auto& map = mCyclicSignalConfigProvider->getCyclicSignalConfig();

    for (unsigned long i = 0; i < mGivenFrameParamConfigVec.size(); ++i) {
        auto signalName{common::SignalNameConverter::assembleFullName(
            "", "", mGivenFrameParamConfigVec[i].mName)};
        ASSERT_FRAMEPARAMCONFIG_EQ(mGivenFrameParamConfigVec[i], map.at(signalName));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
