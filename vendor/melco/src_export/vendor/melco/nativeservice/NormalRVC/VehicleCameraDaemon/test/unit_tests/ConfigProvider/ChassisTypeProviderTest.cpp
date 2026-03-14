/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/ChassisTypeProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_CHASSIS_TYPE{"PNET_PROXI_CHASSIS_TYPE"};
const uint8_t SOME_VALID_VALUE{10};
const uint8_t BOTTOM_EDGE{0};
const uint8_t TOP_EDGE{CHASSIS_TYPE_SNA - 1};
const uint8_t OUT_OF_RANGE_VALUE{CHASSIS_TYPE_SNA};
}  // namespace

class ChassisTypeProviderTest : public ::testing::Test {
public:
    ChassisTypeProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<ChassisTypeProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<ChassisTypeProvider> mProvider;
};

TEST_F(ChassisTypeProviderTest, returnChassisTypeSnaOnReadFail)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_CHASSIS_TYPE, _)).WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), CHASSIS_TYPE_SNA);
}

TEST_F(ChassisTypeProviderTest, returnChassisTypeSnaOnOutOfRangeValue)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_CHASSIS_TYPE, _))
        .WillOnce(DoAll(SetArgReferee<1>(OUT_OF_RANGE_VALUE), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), CHASSIS_TYPE_SNA);
}

TEST_F(ChassisTypeProviderTest, returnSomeValidValue)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_CHASSIS_TYPE, _))
        .WillOnce(DoAll(SetArgReferee<1>(SOME_VALID_VALUE), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), SOME_VALID_VALUE);
}

TEST_F(ChassisTypeProviderTest, returnBottomEdge)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_CHASSIS_TYPE, _))
        .WillOnce(DoAll(SetArgReferee<1>(BOTTOM_EDGE), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), BOTTOM_EDGE);
}

TEST_F(ChassisTypeProviderTest, returnTopEdge)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_CHASSIS_TYPE, _))
        .WillOnce(DoAll(SetArgReferee<1>(TOP_EDGE), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), TOP_EDGE);
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
