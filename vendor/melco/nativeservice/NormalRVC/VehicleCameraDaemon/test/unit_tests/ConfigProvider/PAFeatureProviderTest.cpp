/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/PAFeatureProvider.h"
#include <gtest/gtest.h>
#include <mock/mock_VehicleConfigReader.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using testing::_;
using testing::Return;
using testing::SetArgReferee;

class PAFeatureProviderTest : public ::testing::TestWithParam<EPAFeature> {
protected:
    vehicleconfig::mock_VehicleConfigReader mVehicleConfigReader;
    std::unique_ptr<PAFeatureProvider> mProvider{
        std::make_unique<PAFeatureProvider>(mVehicleConfigReader)};
};

TEST_P(PAFeatureProviderTest, checkReceiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_CAN_NODE_24, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(common::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(PAFeatureProviderTestBatch,
                        PAFeatureProviderTest,
                        testing::Values(EPAFeature::DISABLED,
                                        EPAFeature::ENABLED,
                                        EPAFeature::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
