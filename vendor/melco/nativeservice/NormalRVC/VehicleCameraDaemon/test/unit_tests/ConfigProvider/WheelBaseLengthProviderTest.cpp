/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/WheelBaseLengthProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PNET_PROXI_WHEEL_BASE_LENGTH{"PNET_PROXI_WHEEL_BASE_LENGTH"};
}  // namespace

class WheelBaseLengthProviderTest : public ::testing::TestWithParam<EWhlBaseLength> {
public:
    WheelBaseLengthProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<WheelBaseLengthProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<WheelBaseLengthProvider> mProvider;
};

TEST_F(WheelBaseLengthProviderTest, returnUndefinedOnReadFail)
{
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_WHEEL_BASE_LENGTH, _))
        .WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), EWhlBaseLength::UNDEFINED);
}

TEST_P(WheelBaseLengthProviderTest, receiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_WHEEL_BASE_LENGTH, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(WheelBaseLengthProviderTestBatch,
                        WheelBaseLengthProviderTest,
                        testing::Values(EWhlBaseLength::NotUsed,
                                        EWhlBaseLength::Length1,
                                        EWhlBaseLength::Length2,
                                        EWhlBaseLength::Length3,
                                        EWhlBaseLength::Length4,
                                        EWhlBaseLength::Length5,
                                        EWhlBaseLength::Length6,
                                        EWhlBaseLength::Length7,
                                        EWhlBaseLength::Length8,
                                        EWhlBaseLength::Length9,
                                        EWhlBaseLength::Length10,
                                        EWhlBaseLength::Length11,
                                        EWhlBaseLength::Length12,
                                        EWhlBaseLength::Length13,
                                        EWhlBaseLength::Length14,
                                        EWhlBaseLength::Length15,
                                        EWhlBaseLength::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
