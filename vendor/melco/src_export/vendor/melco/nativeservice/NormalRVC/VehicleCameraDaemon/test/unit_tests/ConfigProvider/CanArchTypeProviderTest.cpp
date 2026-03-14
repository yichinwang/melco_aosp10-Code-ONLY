/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/CanArchTypeProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string CAN_ARCHI_CONFIG_KEY{"CAN_ARCHI"};
const uint8_t MISMATCH_ENUM_VALUE{static_cast<uint8_t>(ECanArchType::PNET) + 1};
}  // namespace

class CanArchTypeProviderTest : public ::testing::TestWithParam<ECanArchType> {
public:
    CanArchTypeProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<CanArchTypeProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<CanArchTypeProvider> mProvider;
};

TEST_F(CanArchTypeProviderTest, returnUndefinedOnReadFail)
{
    EXPECT_CALL(mConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->getCanArchType(), ECanArchType::AtlLo);
}

TEST_F(CanArchTypeProviderTest, returnAtlLoOnMismatchEnumValue)
{
    EXPECT_CALL(mConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillOnce(DoAll(SetArgReferee<1>(MISMATCH_ENUM_VALUE), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->getCanArchType(), ECanArchType::AtlLo);
}

TEST_P(CanArchTypeProviderTest, getCanArchType)
{
    auto canArchType = GetParam();
    EXPECT_CALL(mConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(static_cast<uint8_t>(canArchType)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->getCanArchType(), canArchType);
}

INSTANTIATE_TEST_CASE_P(CanArchTypeProviderTestBatch,
                        CanArchTypeProviderTest,
                        testing::Values(ECanArchType::AtlLo,
                                        ECanArchType::AtlMi,
                                        ECanArchType::AtlHi,
                                        ECanArchType::PNET));

}  // namespace com::mitsubishielectric::ahu::normalrvc
