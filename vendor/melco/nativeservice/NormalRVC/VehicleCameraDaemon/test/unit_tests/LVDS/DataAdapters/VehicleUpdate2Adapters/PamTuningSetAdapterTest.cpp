/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LVDS/DataAdapters/VehicleUpdate2Adapters/PamTuningSetAdapter.h"
#include "ConfigProvider/PamTuningSetProvider.h"

#include "ConfigProvider/MockIConfigProvider.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

class PamTuningSetAdapterTest : public ::testing::TestWithParam<EPamTuningSet> {
protected:
    MockIConfigProvider<EPamTuningSet> mPamTuningSetProvider;
};

TEST_P(PamTuningSetAdapterTest, test)
{
    EXPECT_CALL(mPamTuningSetProvider, receiveParameter()).WillOnce(Return(GetParam()));
    PamTuningSetAdapter mPamTuningSetAdapter{mPamTuningSetProvider};
    ASSERT_EQ(mPamTuningSetAdapter.getPamTuningSet(),
              ((GetParam() != EPamTuningSet::UNDEFINED) ? GetParam() : EPamTuningSet::BASE));
}

INSTANTIATE_TEST_CASE_P(PamTuningSetAdapterTestPack,
                        PamTuningSetAdapterTest,
                        testing::Values(EPamTuningSet::NONE,
                                        EPamTuningSet::BASE,
                                        EPamTuningSet::REBEL,
                                        EPamTuningSet::TRX,
                                        EPamTuningSet::TUNGSTEN,
                                        EPamTuningSet::BIG_HORN_LONE_STAR,
                                        EPamTuningSet::REPB_BEV,
                                        EPamTuningSet::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
