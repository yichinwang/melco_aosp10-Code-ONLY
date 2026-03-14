/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/BodyStyleProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_BODY_STYLE{"PNET_PROXI_BODY_STYLE"};
}  // namespace

class BodyStyleProviderTest : public ::testing::TestWithParam<EBodyStyle> {
public:
    BodyStyleProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<BodyStyleProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<BodyStyleProvider> mProvider;
};

TEST_F(BodyStyleProviderTest, returnUndefinedOnReadFail)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_BODY_STYLE, _)).WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), EBodyStyle::UNDEFINED);
}

TEST_P(BodyStyleProviderTest, returnValidValue)
{
    EBodyStyle bodyStyle = GetParam();

    EXPECT_CALL(mConfigReader, getByte(PROXI_BODY_STYLE, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(static_cast<uint8_t>(bodyStyle)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), bodyStyle);
}

INSTANTIATE_TEST_CASE_P(BodyStyleProviderTestPack,
                        BodyStyleProviderTest,
                        testing::Values(EBodyStyle::BODY_SNA,
                                        EBodyStyle::BODY_NONE,
                                        EBodyStyle::BODY_4DS,
                                        EBodyStyle::BODY_2DS,
                                        EBodyStyle::BODY_CONV,
                                        EBodyStyle::BODY_WAGON,
                                        EBodyStyle::BODY_4DH,
                                        EBodyStyle::BODY_2DP,
                                        EBodyStyle::BODY_4DP,
                                        EBodyStyle::BODY_4DMP,
                                        EBodyStyle::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
