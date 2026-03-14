/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/DuallyPresentProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_DRW{"PNET_PROXI_DUAL_REAR_WHEEL_DRW_VEHICLE_PRESENT"};
const uint8_t MISMATCH_ENUM_VALUE{static_cast<uint8_t>(EDuallyPrsnt::PRESENT) + 1};
}  // namespace

class DuallyPresentProviderTest : public ::testing::TestWithParam<EDuallyPrsnt> {
public:
    DuallyPresentProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<DuallyPresentProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<DuallyPresentProvider> mProvider;
};

TEST_F(DuallyPresentProviderTest, returnUndefinedOnReadFail)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_DRW, _)).WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), EDuallyPrsnt::UNDEFINED);
}

TEST_P(DuallyPresentProviderTest, receiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PROXI_DRW, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(DuallyPresentProviderTestBatch,
                        DuallyPresentProviderTest,
                        testing::Values(EDuallyPrsnt::NOT_PRESENT,
                                        EDuallyPrsnt::PRESENT,
                                        EDuallyPrsnt::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
