/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/BodyTypesProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_BODY_TYPES{"PROXI_BODY_TYPES"};
}  // namespace

class BodyTypesProviderTest : public ::testing::TestWithParam<EBodyTypes> {
public:
    BodyTypesProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<BodyTypesProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<BodyTypesProvider> mProvider;
};

TEST_F(BodyTypesProviderTest, returnUndefinedOnReadFail)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_BODY_TYPES, _)).WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), EBodyTypes::UNDEFINED);
}

TEST_P(BodyTypesProviderTest, returnValidValue)
{
    EBodyTypes bodyType = GetParam();

    EXPECT_CALL(mConfigReader, getByte(PROXI_BODY_TYPES, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(static_cast<uint8_t>(bodyType)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), bodyType);
}

INSTANTIATE_TEST_CASE_P(BodyTypesProviderTestPack,
                        BodyTypesProviderTest,
                        testing::Values(EBodyTypes::ABSENT,
                                        EBodyTypes::TYPE_1,
                                        EBodyTypes::TYPE_2,
                                        EBodyTypes::TYPE_3,
                                        EBodyTypes::TYPE_4,
                                        EBodyTypes::TYPE_5,
                                        EBodyTypes::TYPE_6,
                                        EBodyTypes::TYPE_7,
                                        EBodyTypes::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
