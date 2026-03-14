/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/MarketAreaProvider.h"

#include "ConfigProvider/Config.h"
#include <mock/mock_VehicleConfigReader.h>

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_MARKET_AREA{"PROXI_MARKET_AREA"};
}

class MarketAreaProviderTest : public ::testing::TestWithParam<EMarketArea> {
public:
    MarketAreaProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<MarketAreaProvider>(mConfigReader)}
    {
    }

    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<MarketAreaProvider> mProvider;
};

TEST_F(MarketAreaProviderTest, returnUndefinedMarkerArea)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_MARKET_AREA, _)).WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), EMarketArea::UNDEFINED);
}

TEST_P(MarketAreaProviderTest, receiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PROXI_MARKET_AREA, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));
    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(MarketAreaProviderTestBatch,
                        MarketAreaProviderTest,
                        testing::Values(EMarketArea::APAC,
                                        EMarketArea::EMEA,
                                        EMarketArea::NAFTA,
                                        EMarketArea::LATAM,
                                        EMarketArea::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
