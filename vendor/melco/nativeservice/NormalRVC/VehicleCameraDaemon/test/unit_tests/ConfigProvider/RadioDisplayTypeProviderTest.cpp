/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/RadioDisplayTypeProvider.h"
#include "ConfigProvider/Config.h"

#include <mock/mock_VehicleConfigReader.h>

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_RADIO_DISPLAY_TYPE{"PROXI_RADIO_DISPLAY_TYPE"};
}

class RadioDisplayTypeProviderTest : public ::testing::TestWithParam<ERadioDisplayType> {
public:
    RadioDisplayTypeProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<RadioDisplayTypeProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<RadioDisplayTypeProvider> mProvider;
};

TEST_F(RadioDisplayTypeProviderTest, returnUndefinedResolution)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_RADIO_DISPLAY_TYPE, _))
        .WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), ERadioDisplayType::UNDEFINED);
}

TEST_P(RadioDisplayTypeProviderTest, receiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PROXI_RADIO_DISPLAY_TYPE, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(RadioDisplayTypeProviderTestBatch,
                        RadioDisplayTypeProviderTest,
                        testing::Values(ERadioDisplayType::UNDEFINED,
                                        ERadioDisplayType::ABSENT,
                                        ERadioDisplayType::TYPE_1,
                                        ERadioDisplayType::TYPE_2,
                                        ERadioDisplayType::TYPE_3,
                                        ERadioDisplayType::TYPE_4,
                                        ERadioDisplayType::TYPE_5,
                                        ERadioDisplayType::TYPE_6,
                                        ERadioDisplayType::TYPE_7,
                                        ERadioDisplayType::TYPE_8));

}  // namespace com::mitsubishielectric::ahu::normalrvc
