/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/AirSuspensionValidityProvider.h"

#include "ConfigProvider/Config.h"
#include <Error.h>
#include <gtest/gtest.h>
#include <mock/mock_VehicleConfigReader.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

using common::Error;

namespace {
const std::string PNET_PROXI_ASCM{"PNET_PROXI_ASCM"};
}

class AirSuspensionValidityProviderTest : public ::testing::TestWithParam<AirSuspensionValidity> {
public:
    AirSuspensionValidityProviderTest()
        : mConfigReader{}
        , mProvider(std::make_unique<AirSuspensionValidityProvider>(mConfigReader))
    {
    }

    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<AirSuspensionValidityProvider> mProvider;
};

TEST_F(AirSuspensionValidityProviderTest, errFailedWhileConfigReading)
{
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_ASCM, _))
        .WillOnce(DoAll(SetArgReferee<1>(1), Return(Error::ERR_FAILED)));

    ASSERT_EQ(mProvider->receiveParameter(), AirSuspensionValidity::UNDEFINED);
}

TEST_P(AirSuspensionValidityProviderTest, checkReceiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_ASCM, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(AirSuspensionValidityProviderTestBatch,
                        AirSuspensionValidityProviderTest,
                        testing::Values(AirSuspensionValidity::ABSENT,
                                        AirSuspensionValidity::PRESENT,
                                        AirSuspensionValidity::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
