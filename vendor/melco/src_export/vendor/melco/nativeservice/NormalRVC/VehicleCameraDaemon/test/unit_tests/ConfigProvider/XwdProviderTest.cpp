/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/XwdProvider.h"

#include <mock/mock_VehicleConfigReader.h>

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_DRIVE_CONFIGURATION{"PNET_PROXI_DRIVE_CONFIGURATION"};
}  // namespace

class XwdProviderTest : public ::testing::TestWithParam<EXwd> {
public:
    XwdProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<XwdProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<XwdProvider> mProvider;
};

TEST_F(XwdProviderTest, returnUndefinedXwd)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_DRIVE_CONFIGURATION, _))
        .WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), EXwd::UNDEFINED);
}

TEST_P(XwdProviderTest, receiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PROXI_DRIVE_CONFIGURATION, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(
    XwdProviderTestBatch,
    XwdProviderTest,
    testing::Values(EXwd::XWD_2FT, EXwd::XWD_2RR, EXwd::XWD_ALLWD, EXwd::XWD_4WD, EXwd::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
