/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/OffRoadProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_OFF_ROAD_CAPABLE{"PNET_PROXI_OFF_ROAD_CAPABLE"};
}  // namespace

class OffRoadProviderTest : public ::testing::TestWithParam<EOffRoad> {
public:
    OffRoadProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<OffRoadProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<OffRoadProvider> mProvider;
};

TEST_F(OffRoadProviderTest, returnUndefinedOnReadFail)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_OFF_ROAD_CAPABLE, _))
        .WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), EOffRoad::UNDEFINED);
}

TEST_P(OffRoadProviderTest, receiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PROXI_OFF_ROAD_CAPABLE, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(OffRoadProviderTestBatch,
                        OffRoadProviderTest,
                        testing::Values(EOffRoad::NOT_PRESENT,
                                        EOffRoad::PRESENT,
                                        EOffRoad::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
