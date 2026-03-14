/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/DualRearWheelsPresentProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_DUAL_REAR_WHEELS_PRESENT{"PROXI_DUAL_REAR_WHEELS_PRESENT"};
}

class DualRearWheelsPresentProviderTest : public ::testing::TestWithParam<EDuallyPrsnt> {
public:
    DualRearWheelsPresentProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<DualRearWheelsPresentProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<DualRearWheelsPresentProvider> mProvider;
};

TEST_F(DualRearWheelsPresentProviderTest, returnUndefinedOnReadFail)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_DUAL_REAR_WHEELS_PRESENT, _))
        .WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), EDuallyPrsnt::UNDEFINED);
}

TEST_P(DualRearWheelsPresentProviderTest, returnValidValue)
{
    EDuallyPrsnt drwPresent = GetParam();

    EXPECT_CALL(mConfigReader, getByte(PROXI_DUAL_REAR_WHEELS_PRESENT, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(static_cast<uint8_t>(drwPresent)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), drwPresent);
}

INSTANTIATE_TEST_CASE_P(DualRearWheelsPresentProviderTestPack,
                        DualRearWheelsPresentProviderTest,
                        testing::Values(EDuallyPrsnt::NOT_PRESENT,
                                        EDuallyPrsnt::PRESENT,
                                        EDuallyPrsnt::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
