/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/DTVFeatureProvider.h"
#include <gtest/gtest.h>
#include <mock/mock_VehicleConfigReader.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using testing::_;
using testing::Return;
using testing::SetArgReferee;

class DTVFeatureProviderTest : public ::testing::TestWithParam<EDtvFeature> {
protected:
    vehicleconfig::mock_VehicleConfigReader mVehicleConfigReader;
    std::unique_ptr<DTVFeatureProvider> mProvider{
        std::make_unique<DTVFeatureProvider>(mVehicleConfigReader)};
};

TEST_F(DTVFeatureProviderTest, checkUndefinedOnReadFail)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_DTV_FEATURE, _))
        .WillOnce(Return(common::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), EDtvFeature::UNDEFINED);
}

TEST_P(DTVFeatureProviderTest, checkReceiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_DTV_FEATURE, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(common::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(DTVFeatureProviderTestBatch,
                        DTVFeatureProviderTest,
                        testing::Values(EDtvFeature::DISABLED,
                                        EDtvFeature::ENABLED,
                                        EDtvFeature::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
