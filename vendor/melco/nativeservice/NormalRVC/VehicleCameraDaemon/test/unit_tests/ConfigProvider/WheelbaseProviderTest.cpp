/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/WheelbaseProvider.h"

#include "ConfigProvider/Config.h"
#include <mock/mock_VehicleConfigReader.h>

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_WHEELBASE{"PROXI_WHEELBASE"};
}  // namespace

class WheelbaseProviderTest : public ::testing::TestWithParam<Wheelbase> {
public:
    WheelbaseProviderTest()
        : mConfigReader{}
        , mProvider(std::make_unique<WheelbaseProvider>(mConfigReader))
    {
    }

    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<WheelbaseProvider> mProvider;
};

TEST_F(WheelbaseProviderTest, errFailedWhileConfigReading)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_WHEELBASE, _)).WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), Wheelbase::UNDEFINED);
}

TEST_P(WheelbaseProviderTest, receiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PROXI_WHEELBASE, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(WheelbaseProviderTestBatch,
                        WheelbaseProviderTest,
                        testing::Values(Wheelbase::TYPE_1,
                                        Wheelbase::TYPE_2,
                                        Wheelbase::TYPE_3,
                                        Wheelbase::TYPE_4,
                                        Wheelbase::INVALID,
                                        Wheelbase::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
