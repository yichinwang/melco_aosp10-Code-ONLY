/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/CanNode27Provider.h"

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
const std::string PROXI_CAN_NODE_27{"PROXI_CAN_NODE_27"};
}

class CanNode27ProviderTest : public ::testing::TestWithParam<AirSuspensionValidity> {
public:
    CanNode27ProviderTest()
        : mConfigReader{}
        , mProvider(std::make_unique<CanNode27Provider>(mConfigReader))
    {
    }

    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<CanNode27Provider> mProvider;
};

TEST_F(CanNode27ProviderTest, errFailedWhileConfigReading)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_CAN_NODE_27, _))
        .WillOnce(DoAll(SetArgReferee<1>(1), Return(Error::ERR_FAILED)));

    ASSERT_EQ(mProvider->receiveParameter(), AirSuspensionValidity::UNDEFINED);
}

TEST_P(CanNode27ProviderTest, checkReceiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PROXI_CAN_NODE_27, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(CanNode27ProviderTestBatch,
                        CanNode27ProviderTest,
                        testing::Values(AirSuspensionValidity::ABSENT,
                                        AirSuspensionValidity::PRESENT,
                                        AirSuspensionValidity::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
