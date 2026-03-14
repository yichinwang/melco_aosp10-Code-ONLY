/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/TrscmProvider.h"

#include <mock/mock_VehicleConfigReader.h>

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PNET_PROXI_TRSCM{"PNET_PROXI_TRSCM"};
const uint8_t DISABLED_VALUE{0};
const uint8_t ENABLED_VALUE{1};
}  // namespace

class TrscmProviderTest : public ::testing::TestWithParam<uint8_t> {
public:
    TrscmProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<TrscmProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<TrscmProvider> mProvider;
};

TEST_P(TrscmProviderTest, testReceiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_TRSCM, _))
        .WillOnce(DoAll(SetArgReferee<1>(value), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(TrscmProviderTestBatch,
                        TrscmProviderTest,
                        testing::Values(DISABLED_VALUE, ENABLED_VALUE));

}  // namespace com::mitsubishielectric::ahu::normalrvc
