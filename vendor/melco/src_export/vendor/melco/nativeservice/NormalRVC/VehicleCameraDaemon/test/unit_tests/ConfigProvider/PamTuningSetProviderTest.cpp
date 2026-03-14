/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/PamTuningSetProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_PAM_TUNING_SET{"PROXI_PAM_TUNING_SET"};
}

class PamTuningSetProviderTest : public ::testing::TestWithParam<EPamTuningSet> {
public:
    PamTuningSetProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<PamTuningSetProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<PamTuningSetProvider> mProvider;
};

TEST_F(PamTuningSetProviderTest, returnUndefinedOnReadFail)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_PAM_TUNING_SET, _))
        .WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), EPamTuningSet::UNDEFINED);
}

TEST_P(PamTuningSetProviderTest, returnValidValue)
{
    auto pamTuningSet = GetParam();

    EXPECT_CALL(mConfigReader, getByte(PROXI_PAM_TUNING_SET, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(pamTuningSet)),
                        Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), pamTuningSet);
}

INSTANTIATE_TEST_CASE_P(PamTuningSetProviderTestPack,
                        PamTuningSetProviderTest,
                        testing::Values(EPamTuningSet::NONE,
                                        EPamTuningSet::BASE,
                                        EPamTuningSet::REBEL,
                                        EPamTuningSet::TRX,
                                        EPamTuningSet::TUNGSTEN,
                                        EPamTuningSet::BIG_HORN_LONE_STAR,
                                        EPamTuningSet::REPB_BEV,
                                        EPamTuningSet::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
