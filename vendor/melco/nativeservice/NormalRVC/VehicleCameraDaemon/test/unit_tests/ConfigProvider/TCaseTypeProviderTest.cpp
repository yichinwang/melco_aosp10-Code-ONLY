/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/TCaseTypeProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_TCASE_TYPE{"PNET_PROXI_T_CASE_TYPE"};
}  // namespace

class TCaseTypeProviderTest : public ::testing::TestWithParam<ETCaseType> {
public:
    TCaseTypeProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<TCaseTypeProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<TCaseTypeProvider> mProvider;
};

TEST_F(TCaseTypeProviderTest, returnUndefinedOnReadFail)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_TCASE_TYPE, _)).WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), ETCaseType::UNDEFINED);
}

TEST_P(TCaseTypeProviderTest, receiveParameter)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PROXI_TCASE_TYPE, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(TCaseTypeProviderTestBatch,
                        TCaseTypeProviderTest,
                        testing::Values(ETCaseType::NOT_PRESENT,
                                        ETCaseType::UNDEFINED,
                                        ETCaseType::TYPE_1,
                                        ETCaseType::TYPE_2,
                                        ETCaseType::TYPE_3,
                                        ETCaseType::TYPE_4,
                                        ETCaseType::TYPE_5,
                                        ETCaseType::TYPE_6,
                                        ETCaseType::TYPE_7,
                                        ETCaseType::TYPE_8,
                                        ETCaseType::TYPE_9,
                                        ETCaseType::TYPE_10,
                                        ETCaseType::TYPE_11,
                                        ETCaseType::TYPE_12,
                                        ETCaseType::TYPE_13,
                                        ETCaseType::TYPE_14,
                                        ETCaseType::TYPE_15));

}  // namespace com::mitsubishielectric::ahu::normalrvc
